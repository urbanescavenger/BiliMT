package com.kirin.mt.core.download

import android.net.Uri
import android.os.SystemClock
import android.util.Log
import com.kirin.mt.core.youtube.sabr.SabrStreamRegistry
import com.kirin.mt.core.youtube.sabr.media.SabrMediaFetcher
import com.kirin.mt.core.youtube.sabr.media.SabrSegmentRequest
import com.kirin.mt.core.youtube.sabr.media.SabrTerminalException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request

/** 单个分件下载的结果。 */
data class PartDownloadResult(
  /** true=已完整下载(可播);false=未完成(暂停/中断/失败,可续传)。 */
  val completed: Boolean,
  /** init 段是否已写入(供调用方落库 initDone)。 */
  val initDone: Boolean,
  val error: String?,
)

/**
 * 纯单分件下载器(无状态,不写库)。用 [OkHttpClient] 流式写本地文件。
 *
 * 支持 DASH(init 段 + media 段 Range 拼接成完整 on-demand fMP4)与 progressive(整文件连续流)。
 * 每请求带调用方传入的 headers(UA/Referer/Origin/Cookie,对齐 [com.kirin.mt.core.player.BiliMediaDataSourceFactory])。
 */
class DownloadEngine(
  private val client: OkHttpClient,
) {
  private val bufferSize = 64 * 1024

  /** 进度上报最小间隔(ms)。对齐 LibreTube 非逐 buffer 上报:逐块回调会让调用方(前台通知 +
   * Room 查询)占满共享 IO 线程池,饿死实际网络读——本地测试下载远慢于播放即此因。 */
  private val emitIntervalMs = 120L

  /** 分片下载块大小:媒体段按此拆多个 Range 短连接逐块写。对齐 LibreTube 分片下载——B站 CDN
   * 对长单连接限速(实测 ~60KB/s),播放走分片短连接拿满速;下载也分片绕开。 */
  private val chunkSize = 2L * 1024 * 1024

  /** 日志用脱敏 URL:只留 host + 末段路径,不带 query 签名/token。 */
  private fun safeUrl(url: String): String {
    val parsed = url.toHttpUrlOrNull() ?: return "<invalid-url>"
    val seg = parsed.pathSegments.lastOrNull { it.isNotBlank() }.orEmpty()
    return if (seg.isNotEmpty()) "${parsed.host}/$seg" else parsed.host
  }

  /** 探测 URL 总字节数:`Range: bytes=0-0`,解析 `Content-Range: bytes 0-0/<TOTAL>`。失败返回 -1。 */
  suspend fun probeLength(url: String, headers: Map<String, String>): Long = withContext(Dispatchers.IO) {
    val request = Request.Builder()
      .url(url)
      .apply { headers.forEach { (k, v) -> header(k, v) } }
      .header("Range", "bytes=0-0")
      .header("Accept-Encoding", "identity")
      .build()
    try {
      client.newCall(request).execute().use { response ->
        val code = response.code
        val contentRange = response.header("Content-Range")
        if (code != 200 && code != 206) {
          Log.w(LogTag, "probe ${safeUrl(url)} -> http $code")
          return@withContext -1L
        }
        if (code == 200) {
          // 200 = 服务端忽略 Range,没有 Content-Range 无法确认总长。
          Log.w(LogTag, "probe ${safeUrl(url)} -> http 200 (Range ignored), length unknown")
          return@withContext -1L
        }
        val total = contentRange?.substringAfter("/")?.trim()?.toLongOrNull() ?: -1L
        Log.i(LogTag, "probe ${safeUrl(url)} -> http $code contentRange=${contentRange ?: "-"} total=$total")
        total
      }
    } catch (e: IOException) {
      Log.w(LogTag, "probe ${safeUrl(url)} io error: ${e.javaClass.simpleName}: ${e.message}")
      -1L
    }
  }

  /**
   * 下载一个分件到 [file]。续传逻辑:
   * - DASH([part.initRange] 非空):先确保 init 段写入(不足则整段重下,init 小),再媒体段从
   *   `mediaStartOffset + (已下媒体字节)` 起按 [chunkSize] 分片下载(每块一个 Range 短连接)。
   * - Progressive:从 `file.length()` 起分片下载整资源。
   *
   * 进度经 [onProgress] 回调(带真实 partId/total)。未完成时:暂停(经 [shouldPause])→ error=null;
   * 中断/失败 → error 非空。
   */
  suspend fun downloadPart(
    part: DownloadItemEntity,
    file: File,
    headers: Map<String, String>,
    onProgress: (DownloadProgress) -> Unit,
    shouldPause: () -> Boolean,
  ): PartDownloadResult = withContext(Dispatchers.IO) {
    file.parentFile?.mkdirs()
    // P11-378:Pipe/MWEB SABR 分件——URL 形如 sabr://youtube/<sid>?stream=video&itag=N&videoId=..
    if (part.url.startsWith("sabr://")) {
      return@withContext downloadSabrPart(part, file, onProgress, shouldPause)
    }
    val initStart = part.initRange?.substringBefore("-")?.toLongOrNull()
    val initEnd = part.initRange?.substringAfter("-")?.toLongOrNull()
    val hasDash = initStart != null && initEnd != null
    // hasDash 保证 initStart/initEnd 非空;Kotlin 不透过 hasDash 智能转换,这里显式断言。
    val dashInitStart = initStart ?: 0L
    val dashInitEnd = initEnd ?: 0L

    // 分件下载完成后的目标文件长度(对齐 LibreTube 的 fileSize>=downloadSize 口径)。
    // DASH:init 段(0..initEnd)+ 媒体段(mediaStartOffset..EOF)拼成一个文件;progressive:整资源。
    // probe 的 part.totalSize 是整资源 Content-Length,DASH 只下其中一部分,需折算成实际应下文件长度,
    // 否则 completed 判定 finalLen>=total 永远不满足、进度条剩余显示「减不完」的残值。
    val targetTotal = if (hasDash && part.totalSize > 0L && part.totalSize > part.mediaStartOffset) {
      (dashInitEnd + 1L) + (part.totalSize - part.mediaStartOffset)
    } else {
      part.totalSize
    }

    Log.i(
      LogTag,
      "part start id=${part.id} dl=${part.downloadId} kind=${part.kind} host=${safeUrl(part.url)} " +
        "fileLen=${file.length()} totalSize=${part.totalSize} init=${part.initRange ?: "-"} " +
        "mediaStartOffset=${part.mediaStartOffset} targetTotal=$targetTotal initDone=${part.initDone}",
    )

    // 1) DASH init 段:必须占据文件开头 [0, b],需 init==0(标准 on-demand DASH 恒为 0)。
    var initDone = part.initDone
    if (hasDash && dashInitStart == 0L) {
      if (file.length() < dashInitEnd + 1) {
        val expectedInit = dashInitEnd - dashInitStart + 1
        val written = downloadRange(part, headers, start = dashInitStart, end = dashInitEnd, file = file, append = false, reportTotal = targetTotal, onProgress = onProgress, shouldPause = shouldPause)
        if (written != expectedInit) {
          val paused = shouldPause()
          val err = if (paused) null else "init failed(written=$written expected=$expectedInit)"
          Log.w(LogTag, "part init failed id=${part.id} dl=${part.downloadId} written=$written expected=$expectedInit paused=$paused")
          return@withContext PartDownloadResult(completed = false, initDone = false, error = err)
        }
        initDone = true
      } else {
        initDone = true
      }
    }

    // 文件已达目标长度(上次其实已下完,只是状态没落成 COMPLETED,例如旧续传错算/进程被杀)→ 直接完成,
    // 不再发任何网络请求。
    if (targetTotal > 0L && file.length() >= targetTotal && (!hasDash || initDone)) {
      Log.i(LogTag, "part already complete id=${part.id} dl=${part.downloadId} fileLen=${file.length()} target=$targetTotal")
      return@withContext PartDownloadResult(completed = true, initDone = initDone, error = null)
    }

    // 2) 媒体段:对齐 LibreTube 分片下载——按 chunkSize 拆多个 Range 短连接逐块追加写,绕开
    //    B站 CDN 对长单连接的限速(播放分片短连接拿满速,下载也分片)。块间复用 OkHttp 连接池。
    val fileLen = file.length()
    val mediaStart: Long
    val mediaTotal: Long
    if (hasDash) {
      mediaStart = part.mediaStartOffset + max(0L, fileLen - (dashInitEnd + 1))
      // 剩余待下媒体字节必须用「整资源末尾 - 当前起点」计算(扣除已下部分)。
      // 旧实现固定用 totalSize - mediaStartOffset(全量),续传时 endExclusive 会越过 EOF:
      // 最后一块收到字节数小于 expected → 判失败;文件其实已下完却永远 FAILED,再续传直接 416。
      mediaTotal = if (part.totalSize > 0L) (part.totalSize - mediaStart).coerceAtLeast(0L) else 0L
    } else {
      // progressive:整资源,续传从文件末尾起。
      mediaStart = fileLen
      mediaTotal = (part.totalSize - fileLen).coerceAtLeast(0L)
    }
    Log.i(
      LogTag,
      "part media id=${part.id} dl=${part.downloadId} mediaStart=$mediaStart remaining=$mediaTotal " +
        "chunk=$chunkSize totalSize=${part.totalSize}",
    )
    val ok = if (part.totalSize > 0L && mediaTotal > 0L) {
      downloadMediaChunked(part, headers, mediaStart, mediaTotal, file, targetTotal, onProgress, shouldPause)
    } else if (part.totalSize > 0L) {
      // totalSize 已知但已无可下字节(已到 EOF)。
      true
    } else {
      // totalSize 未知(probe 失败)→ 回退开区间读到 EOF。
      downloadOpenRange(part, headers, start = mediaStart, file = file, reportTotal = targetTotal, onProgress = onProgress, shouldPause = shouldPause) >= 0L
    }
    val finalLen = file.length()
    val completed = ok && (targetTotal <= 0L || finalLen >= targetTotal)
    if (completed) {
      Log.i(LogTag, "part done id=${part.id} dl=${part.downloadId} finalLen=$finalLen target=$targetTotal")
    } else {
      Log.w(LogTag, "part not completed id=${part.id} dl=${part.downloadId} ok=$ok finalLen=$finalLen target=$targetTotal")
    }
    PartDownloadResult(completed = completed, initDone = initDone, error = if (ok) null else "interrupted")
  }

  /** 分片下载媒体段:从 [start] 起共 [totalBytes] 字节,按 [chunkSize] 拆多个 Range 短连接逐块追加写。
   *  返回 true=全部块完整写完;任一块截断/失败返回 false(保留已写字节供续传)。 */
  private suspend fun downloadMediaChunked(
    part: DownloadItemEntity,
    headers: Map<String, String>,
    start: Long,
    totalBytes: Long,
    file: File,
    reportTotal: Long,
    onProgress: (DownloadProgress) -> Unit,
    shouldPause: () -> Boolean,
  ): Boolean {
    var offset = start
    val endExclusive = start + totalBytes
    while (offset < endExclusive) {
      if (shouldPause()) return false
      val chunkEnd = min(offset + chunkSize - 1, endExclusive - 1)
      val expected = chunkEnd - offset + 1
      val written = downloadRange(part, headers, start = offset, end = chunkEnd, file = file, append = true, reportTotal = reportTotal, onProgress = onProgress, shouldPause = shouldPause)
      if (written != expected) {
        Log.w(LogTag, "chunk failed id=${part.id} dl=${part.downloadId} range=$offset-$chunkEnd expected=$expected written=$written")
        return false
      }
      offset = chunkEnd + 1
    }
    return true
  }

  /** 下载闭区间 [start,end] 到 [file]。append=false 清空文件(用于 init)。返回本次实际写入字节数。 */
  private suspend fun downloadRange(
    part: DownloadItemEntity,
    headers: Map<String, String>,
    start: Long,
    end: Long,
    file: File,
    append: Boolean,
    reportTotal: Long,
    onProgress: (DownloadProgress) -> Unit,
    shouldPause: () -> Boolean,
  ): Long = streamBody(part, headers, start = start, endInclusive = end, file = file, append = append, reportTotal = reportTotal, onProgress = onProgress, shouldPause = shouldPause)

  /** 下载 [start] 起到 EOF 的开区间,追加到 [file] 末尾。返回本次实际写入字节数。 */
  private suspend fun downloadOpenRange(
    part: DownloadItemEntity,
    headers: Map<String, String>,
    start: Long,
    file: File,
    reportTotal: Long,
    onProgress: (DownloadProgress) -> Unit,
    shouldPause: () -> Boolean,
  ): Long = streamBody(part, headers, start = start, endInclusive = null, file = file, append = true, reportTotal = reportTotal, onProgress = onProgress, shouldPause = shouldPause)

  /**
   * 流式下载 [start]..[endInclusive](null=到 EOF)并追加/覆盖写入 [file]。返回本次实际写入字节数。
   *
   * Range 响应防线:
   * - 非 200/206 拒绝;
   * - 请求 start>0 却收到 200(服务端忽略 Range 回整包)→ 拒绝,绝不把从头数据追加到文件中部;
   * - 206 校验 Content-Range 起点与请求一致;
   * - 闭区间按 expected 截断读取,服务端多发也不多写/多读。
   */
  private suspend fun streamBody(
    part: DownloadItemEntity,
    headers: Map<String, String>,
    start: Long,
    endInclusive: Long?,
    file: File,
    append: Boolean,
    reportTotal: Long,
    onProgress: (DownloadProgress) -> Unit,
    shouldPause: () -> Boolean,
  ): Long {
    val range = if (endInclusive != null) "bytes=$start-$endInclusive" else "bytes=$start-"
    val expected = endInclusive?.let { it - start + 1 }
    val request = Request.Builder()
      .url(part.url)
      .apply { headers.forEach { (k, v) -> header(k, v) } }
      .header("Range", range)
      .header("Accept-Encoding", "identity")
      .build()
    val tag = "id=${part.id} dl=${part.downloadId} host=${safeUrl(part.url)} range=$range"
    return try {
      client.newCall(request).execute().use { response ->
        val code = response.code
        val contentRange = response.header("Content-Range")
        if (code != 200 && code != 206) {
          Log.w(LogTag, "req $tag -> http $code (abort)")
          return -1L
        }
        if (code == 200 && start > 0L) {
          Log.w(LogTag, "req $tag -> http 200 ignored Range (start>0, abort)")
          return -1L
        }
        val crStart = contentRange?.substringAfter("bytes ", "")?.substringBefore("-")?.trim()?.toLongOrNull()
        if (code == 206 && contentRange != null && crStart != null && crStart != start) {
          Log.w(LogTag, "req $tag -> content-range mismatch cr=$contentRange (abort)")
          return -1L
        }
        val body = response.body ?: return -1L
        java.io.FileOutputStream(file, append).buffered().use { output ->
          body.byteStream().use { input ->
            val buffer = ByteArray(bufferSize)
            val startLen = file.length()
            val limit = expected?.let { startLen + it }
            // 本地字节计数累加,避免逐块调 file.length()(每次 stat 系统调用)。
            // 进度/速率按 emitIntervalMs 聚合上报,而非逐 64KB——高频 onProgress 会带起调用方
            // 的 Room 查询 + 前台通知 binder 调用,占满共享 IO 线程池饿死实际网络读(对齐 LibreTube)。
            var written = startLen
            var lastEmitBytes = written
            var lastEmit = SystemClock.elapsedRealtime()
            while (true) {
              if (shouldPause()) {
                Log.i(LogTag, "req $tag paused at written=$written")
                return -1L
              }
              val remaining = if (limit != null) limit - written else bufferSize.toLong()
              if (remaining <= 0L) break
              val toRead = min(bufferSize.toLong(), remaining).toInt()
              val read = input.read(buffer, 0, toRead)
              if (read == -1) break
              output.write(buffer, 0, read)
              output.flush()
              written += read
              val now = SystemClock.elapsedRealtime()
              val dt = now - lastEmit
              if (dt >= emitIntervalMs) {
                val speed = if (dt > 0) ((written - lastEmitBytes).toDouble() / dt * 1000).toLong().coerceAtLeast(0L) else 0L
                lastEmitBytes = written
                lastEmit = now
                onProgress(DownloadProgress(part.downloadId, part.id, written, reportTotal, speed))
              }
            }
            // 流结束补发一次,保证末尾字节/速率也上报(进度条到 100%)。
            val endNow = SystemClock.elapsedRealtime()
            val endDt = endNow - lastEmit
            val endSpeed = if (endDt > 0) ((written - lastEmitBytes).toDouble() / endDt * 1000).toLong().coerceAtLeast(0L) else 0L
            onProgress(DownloadProgress(part.downloadId, part.id, written, reportTotal, endSpeed))
            val got = written - startLen
            Log.i(LogTag, "req $tag -> $code cr=${contentRange ?: "-"} got=$got expected=${expected ?: "-"} totalWritten=$written")
            // 本次实际写入字节数(供调用方校验块完整性)。
            got
          }
        }
      }
    } catch (e: IOException) {
      Log.w(LogTag, "req $tag io error: ${e.javaClass.simpleName}: ${e.message}")
      -1L
    }
  }

  /**
   * P11-378:Pipe/MWEB SABR 分件下载——复用播放同款 [SabrMediaFetcher] 逐段取数并按顺序写入本地文件
   * (init 段 + media 段 1..endSegmentNumber). 离线播放器用 ProgressiveMediaSource 读视频/音频两个文件,
   * 无需 ffmpeg 现场 mux。会话来自 [SabrStreamRegistry](resolveForDownload 时注册)。
   */
  private fun downloadSabrPart(
    part: DownloadItemEntity,
    file: File,
    onProgress: (DownloadProgress) -> Unit,
    shouldPause: () -> Boolean,
  ): PartDownloadResult {
    val uri = Uri.parse(part.url)
    val sid = uri.pathSegments.firstOrNull()
      ?: return PartDownloadResult(false, false, "SABR URL 缺少 sessionId")
    val entry = SabrStreamRegistry.get(sid)
      ?: return PartDownloadResult(false, false, "SABR 会话已失效，请重新下载")
    val session = entry.session
    val stream = uri.getQueryParameter("stream") ?: "video"
    val isAudio = stream == "audio"
    val videoItag = uri.getQueryParameter("itag")?.toIntOrNull()
    val targetFmt = if (isAudio) {
      session.audioFormatId
    } else {
      videoItag?.let { session.videoFormat(it) } ?: session.videoFormatId
    }
    val fetcher = SabrMediaFetcher(entry, client)
    // audio-only 分件只绑 audio(bitfield=1,避免服务端推大视频流);视频分件同时绑 audio+video
    // (MWEB 会话 bitfield=0 需要音轨参与,否则易触发 no_audio_selected;音频段被缓存忽略)。
    if (isAudio) fetcher.bindDownloadFormats(targetFmt, null) else fetcher.bindDownloadFormats(session.audioFormatId, targetFmt)
    Log.i(
      LogTag,
      "sabr part start id=${part.id} dl=${part.downloadId} stream=$stream itag=${targetFmt.itag} " +
        "videoId=${uri.getQueryParameter("videoId") ?: "?"} total=${part.totalSize}",
    )

    var downloaded = 0L
    var lastEmit = 0L
    var lastEmitBaseline = 0L
    var initWritten = false
    var out: FileOutputStream? = null
    fun emit(force: Boolean = false) {
      val now = SystemClock.elapsedRealtime()
      if (!force && now - lastEmit < emitIntervalMs) return
      val total = maxOf(part.totalSize, downloaded).takeIf { it > 0L } ?: -1L
      val speed = if (lastEmit > 0L && now > lastEmit) {
        (downloaded - lastEmitBaseline).coerceAtLeast(0L).toDouble().div(now - lastEmit).times(1000).toLong()
      } else 0L
      lastEmit = now
      lastEmitBaseline = downloaded
      onProgress(DownloadProgress(part.downloadId, part.id, downloaded, total, speed))
    }
    fun writeSegment(seg: com.kirin.mt.core.youtube.sabr.media.SabrSegment) {
      val streamOut = out ?: return
      for (chunk in seg.data) {
        if (chunk.isNotEmpty()) streamOut.write(chunk)
      }
      downloaded += seg.length()
    }

    try {
      if (shouldPause()) return PartDownloadResult(false, false, null)
      val initSeg = fetcher.getNextSegment(SabrSegmentRequest.initRequest(targetFmt.itag, 0L, 1f))
      out = FileOutputStream(file)
      initWritten = true
      writeSegment(initSeg)
      Log.i(
        LogTag,
        "sabr init id=${part.id} itag=${targetFmt.itag} bytes=${initSeg.length()} seq=${initSeg.sequenceNumber}",
      )
      val endSeq = fetcher.endSegmentNumber(targetFmt.itag)
      if (endSeq == null || endSeq < 0L) {
        Log.w(LogTag, "sabr part id=${part.id} itag=${targetFmt.itag} 未收到 FORMAT_INITIALIZATION_METADATA/endSegmentNumber")
        return PartDownloadResult(false, true, "SABR 未返回总段数")
      }
      Log.i(LogTag, "sabr endSegNum id=${part.id} itag=${targetFmt.itag} endSeq=$endSeq")
      emit(force = true)
      var startMs = 0L
      val buffered = ArrayList<Long>()
      buffered.add(0L)
      var seq = 1L
      while (seq <= endSeq) {
        if (shouldPause()) {
          Log.i(LogTag, "sabr part paused id=${part.id} itag=${targetFmt.itag} seq=$seq/$endSeq bytes=$downloaded")
          return PartDownloadResult(false, true, null)
        }
        val seg = fetcher.getNextSegment(
          SabrSegmentRequest(
            formatItag = targetFmt.itag,
            playerPositionMs = startMs,
            playbackSpeed = 1f,
            segment = seq,
            segmentStartTimeMs = startMs,
            bufferedSegments = ArrayList(buffered),
          ),
        )
        writeSegment(seg)
        if (seg.header.durationMs > 0L) startMs += seg.header.durationMs
        buffered.add(seq)
        if (seq % 20L == 0L || seq == endSeq) {
          Log.i(LogTag, "sabr progress id=${part.id} itag=${targetFmt.itag} seq=$seq/$endSeq bytes=$downloaded")
        }
        emit()
        seq++
      }
      out?.flush()
      emit(force = true)
      Log.i(LogTag, "sabr part done id=${part.id} itag=${targetFmt.itag} segs=$endSeq bytes=$downloaded fileLen=${file.length()}")
      return PartDownloadResult(true, true, null)
    } catch (e: SabrTerminalException) {
      Log.w(LogTag, "sabr part terminal id=${part.id} itag=${targetFmt.itag}: ${e.message}")
      return PartDownloadResult(false, initWritten, e.message ?: "SABR terminal")
    } catch (e: Exception) {
      Log.w(LogTag, "sabr part error id=${part.id} itag=${targetFmt.itag}: ${e.javaClass.simpleName}: ${e.message}")
      return PartDownloadResult(false, initWritten, "${e.javaClass.simpleName}: ${e.message}")
    } finally {
      runCatching { out?.close() }
    }
  }

  private companion object {
    const val LogTag = "BiliMT:Download"
  }
}
