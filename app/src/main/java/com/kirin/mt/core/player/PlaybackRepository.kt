package com.kirin.mt.core.player

import android.util.Log
import com.kirin.mt.core.auth.WbiKeyRepository
import com.kirin.mt.core.auth.WbiSigner
import com.kirin.mt.core.model.SourceHongguo
import com.kirin.mt.core.network.BiliApiClient
import com.kirin.mt.core.network.BiliApiEndpoints
import com.kirin.mt.core.network.BiliNetworkException
import com.kirin.mt.core.network.HongguoAppRepository
import com.kirin.mt.core.network.HongguoResolve
import com.kirin.mt.core.network.BiliNumberParser
import com.kirin.mt.core.network.PgcMappers
import com.kirin.mt.core.network.SpaceHttpSupport
import com.kirin.mt.core.network.TvboxRepository
import com.kirin.mt.core.network.asObjectOrNull
import com.kirin.mt.core.network.boolean
import com.kirin.mt.core.network.int
import com.kirin.mt.core.network.long
import com.kirin.mt.core.network.obj
import com.kirin.mt.core.network.requireBiliCodeOk
import com.kirin.mt.core.network.rootObject
import com.kirin.mt.core.network.string
import com.kirin.mt.core.storage.SessionStore
import com.kirin.mt.core.youtube.YoutubePlaybackResolver
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.HttpUrl.Companion.toHttpUrl

class PlaybackRepository(
  private val apiClient: BiliApiClient,
  private val wbiKeyRepository: WbiKeyRepository,
  private val wbiSigner: WbiSigner,
  private val sessionStore: SessionStore,
  private val codecCapabilityProbe: CodecCapabilityProbe,
  private val progressStore: PlaybackProgressStore,
  private val youtubePlaybackResolver: YoutubePlaybackResolver,
  private val tvboxRepository: TvboxRepository,
  private val hongguoAppRepository: HongguoAppRepository,
) {
  private val videoshotRepository = VideoshotRepository(
    apiClient = apiClient,
    sessionStore = sessionStore,
  )
  private val danmakuRepository = DanmakuRepository(
    apiClient = apiClient,
    sessionStore = sessionStore,
  )
  private val airJumpRepository = AirJumpRepository(apiClient)

  private val playbackCache = LinkedHashMap<PlaybackCacheKey, CachedPlaybackInfo>()

  suspend fun getPlaybackInfo(
    request: PlaybackRequest,
    codecPreference: PlaybackCodecPreference,
    qualityPreference: PlaybackQualityPreference,
    youtubeDefaultQuality: YoutubeDefaultQuality = YoutubeDefaultQuality.Auto,
    youtubeStartQuality: YoutubeStartQuality = YoutubeStartQuality.Q480,
    // P11-126:调用方(起播)给的绝对 deadline(`System.currentTimeMillis()` 基准),0 = 不限。
    // 只有 YouTube 分派会读它——resolver 据此算剩余预算,不够就不做注定失败的 WEB-SABR 优先、
    // 直接落 NewPipe 主链,并把它内部那两层 harvest 超时收敛进剩余预算。
    // 带默认值 ⇒ 所有既有调用点(含移动端)零改动、行为不变。
    deadlineMs: Long = 0L,
    // P11-131/P11-133:YouTube 专用解码器偏好(值域是 YouTube 自己的 [YoutubeCodecPreference],
    // 含 VP9)。默认 Auto ⇒ 不传的调用点(下载/测速)行为与拆分前一致。
    // **必须排在最后**:DownloadUrlResolver 与 MobileApp 有按位置传参的调用点,插在前面会重绑实参。
    youtubeCodecPreference: YoutubeCodecPreference = YoutubeCodecPreference.Auto,
  ): PlaybackInfo {
    // YouTube 播放：走 InnerTube /player（PO token + n/s 解密），不走 B 站 DASH playurl。
    // 传 codecCapability 让 resolver 过滤设备解不了的高清轨道（4K VP9/AV1 无硬解时回退）。
    // P11-133:YouTube 侧解码器独立于 B站 的 [codecPreference];选中的族若本机解不了则退回 Auto,
    // 否则会把代表轨钉在解不出的 codec 上 → 全档零帧黑屏(与 B站 侧 :94-98 同一套护栏思路)。
    if (request.isYoutube) {
      val capability = codecCapabilityProbe.probe()
      val effectiveYoutubeCodec = if (youtubeCodecPreference.isSupportedBy(capability)) {
        youtubeCodecPreference
      } else {
        Log.w(PlaybackLogTag, "youtube codec ${youtubeCodecPreference.key} unsupported by device → fallback Auto")
        YoutubeCodecPreference.Auto
      }
      return youtubePlaybackResolver.resolve(request, effectiveYoutubeCodec, capability, youtubeDefaultQuality, youtubeStartQuality, deadlineMs)
    }
    // TVBox(影视库)点播:MacCMS 采集站直链/懒解析线路 → 远程 HLS,走 VOD 播放器(P11-77 用户决策:
    // 参考 PGC/番剧路径,不进直播壳)。线路=清晰度档(preferredQualityId=线路索引),选档即重解析换线。
    // 红果(SourceHongguo)也走本路径,但 preferredQualityId=档位数值、清晰度面板=ladder 档位(P11-340)。
    if (request.isTvbox) {
      return getTvboxPlaybackInfo(request, qualityPreference)
    }
    val requestedQualityId = request.preferredQualityId ?: qualityPreference.requestedQualityId
    val cacheKey = PlaybackCacheKey(
      bvid = request.bvid,
      cid = request.cid,
      codecPreference = codecPreference,
      requestedQualityId = requestedQualityId,
    )
    cachedPlaybackInfo(cacheKey)?.let {
      Log.i(PlaybackLogTag, "playurl cache hit for bvid=${request.bvid} cid=${request.cid}")
      return it
    }

    val session = sessionStore.session.first()
    val sessData = session.sessData
    val biliJct = session.biliJct
    val mid = session.mid
    val codecCapability = codecCapabilityProbe.probe()
    val effectiveCodecPreference = when {
      codecPreference == PlaybackCodecPreference.H264 -> PlaybackCodecPreference.H264
      codecCapability.supports(codecPreference) -> codecPreference
      else -> PlaybackCodecPreference.Auto
    }
    val fnval = buildFnval(
      codecPreference = effectiveCodecPreference,
      codecCapability = codecCapability,
    )
    Log.i(
      PlaybackLogTag,
      "playurl codec requested=${codecPreference.key} effective=${effectiveCodecPreference.key} fnval=$fnval qn=$requestedQualityId",
    )
    val params = if (request.isPgc) {
      // PGC 复用与 UGC 相同的 SDR fnval（buildFnval：DASH+H265+AV1），不请求 HDR/杜比视界/8K/杜比音轨。
      // 原因：CodecCapabilityProbe 只探测 avc/hevc/av01，不探测 DV/HDR profile；fnval=4048 会让服务端给
      // 大会员返回顶部 HDR/DV 清晰度，设备声称支持 H.265 却渲染不了 HDR/DV → 黑屏无 onPlayerError。
      // 不声明 from_client / support_multi_audio，避免服务端返回 Web DRM 流或当前播放器无法处理的格式。
      mutableMapOf(
        "cid" to request.cid.toString(),
        "qn" to requestedQualityId.toString(),
        "fnval" to fnval.toString(),
        "fnver" to "0",
        "fourk" to "1",
      ).apply {
        if (request.epId > 0L) put("ep_id", request.epId.toString())
        if (request.bvid.isNotBlank()) put("bvid", request.bvid)
        if (request.aid > 0L) put("avid", request.aid.toString())
      }
    } else {
      mutableMapOf(
        "bvid" to request.bvid,
        "cid" to request.cid.toString(),
        "qn" to requestedQualityId.toString(),
        "fnval" to fnval.toString(),
        "fourk" to "1",
      )
    }
    val keys = wbiKeyRepository.ensureKeys(sessData)
    // PGC playurl 不 WBI 签名（对齐 BV）。UGC 走 wbiSigner.sign。
    val signedParams = when {
      request.isPgc -> params
      keys != null -> wbiSigner.sign(params, keys.imgKey, keys.subKey)
      else -> params
    }

    val headers = BiliPlaybackHeaders(sessData = sessData, biliJct = biliJct, mid = mid)
    val url = if (request.isPgc) BiliApiEndpoints.PgcPlayUrl else BiliApiEndpoints.PlayUrl
    val root = apiClient.getJsonWithHeaders(
      url = url,
      params = signedParams,
      headers = headers.asMap(),
    ).rootObject()
    root.requireBiliCodeOk("playurl")
    // 对齐 BV 的 BiliResponse.getResponseData()：UGC /x/player/playurl 的 payload 在 data 下，
    // 而 PGC /pgc/player/web/playurl v1 把整个 payload 包在根级 result 对象下（其内层 result 才是 "suee"）。
    // PGC 响应没有 data 字段，必须回退到 result，否则 dash 永远为空、PGC 起播黑屏。
    val data = root.obj("data") ?: root.obj("result") ?: JsonObject(emptyMap())
    if (request.isPgc) logPgcPlayUrlResponse(request, data)
    val info = parsePlaybackInfo(
      request = request,
      headers = headers,
      data = data,
      requestedQualityId = requestedQualityId,
      codecPreference = effectiveCodecPreference,
      codecCapability = codecCapability,
    )
    storeCachedPlaybackInfo(cacheKey, info)
    return info
  }

  /**
   * TVBox(影视库)点播播放信息(P11-77/77b):线路 = [PlaybackRequest.tvboxLines](每线路=一个
   * 采集站的完整分集列表),选集 = [PlaybackRequest.tvboxEpisodeIndex](线路内 index)。把
   * 「线路×选集」URL 解析成一条可播远程 HLS,走 VOD 播放器(参考 PGC/番剧路径,
   * [PlaybackInfo.remoteHlsManifestUrl] 即 alpha.90 的 HlsMediaSource 分支;dummy 视频轨只做
   * 路由,真实轨由 HLS playlist 自带)。
   *
   * 线路 = 清晰度档:`preferredQualityId` 存线路索引,选档即换线(保留当前集索引,越界按线路
   * 分集数钳制);解析顺序 = 请求线路优先,失败顺延其它线路(死线不硬扛,与 IPTV 镜像容灾同心智)。
   * 起播头不带 B站 Cookie/Referer/Origin(裸数据源,防第三方 CDN 防盗链误拒)。
   *
   * 红果例外(P11-340):`hongguo-app:<vid>` 分集不按线路解析,而是 v5 取流按清晰度上限选档;
   * 此时 `preferredQualityId` 存**档位数值**(如 720),`qualities` 填 ladder 档位而非线路列表。
   * 红果恒单线路,线路索引侧的 `coerceIn(0, lastIndex)` 会把 720 钳回 0,两种语义不冲突。
   */
  private suspend fun getTvboxPlaybackInfo(
    request: PlaybackRequest,
    qualityPreference: PlaybackQualityPreference,
  ): PlaybackInfo {
    val lines = request.tvboxLines
    if (lines.isEmpty()) {
      throw IllegalStateException("tvbox: 该影片无可用线路")
    }
    val lineIndex = (request.preferredQualityId ?: 0).coerceIn(0, lines.lastIndex)
    val order = buildList {
      add(lineIndex)
      addAll((0..lines.lastIndex).filter { it != lineIndex })
    }
    var resolvedUrl: String? = null
    var resolvedHongguo: HongguoResolve? = null
    var resolvedLine = lineIndex
    var resolvedEpisode = request.tvboxEpisodeIndex
    for (candidate in order) {
      val episodes = lines[candidate].episodes
      if (episodes.isEmpty()) continue
      val episode = episodes.getOrNull(resolvedEpisode)
        ?: episodes.get(resolvedEpisode.coerceIn(0, episodes.lastIndex))
      // 红果 App 端分集：`hongguo-app:<vid>` → v5 取流，播放器用 HongguoDataSource 边读边解；
      // 其余 URL 仍走 TVBox/网页的懒解析。
      val isHongguoApp = episode.url.startsWith(HongguoAppRepository.EpisodePrefix)
      val stream = if (isHongguoApp) {
        hongguoAppRepository.resolveStream(
          episode.url.removePrefix(HongguoAppRepository.EpisodePrefix),
          // 清晰度上限：手动选过档 → preferredQualityId 即档位数值；首播 → 全局默认画质
          // （与 B站 同一个设置项，hongguoMaxQuality() 做 qn→高度映射）。
          maxQuality = request.preferredQualityId?.takeIf { it > 0 }
            ?: qualityPreference.hongguoMaxQuality(),
        )
      } else {
        null
      }
      val resolved = stream?.stream?.url
        ?: if (!isHongguoApp) tvboxRepository.resolveLineUrl(episode.url) else null
      if (resolved != null) {
        // m3u8 存活预检(P11-81d):解析成功但 CDN 404 的死链(采集站老资源常态)也顺延下一线路。
        // 红果 App 流跳过这层裸 Range 探测：取流接口已成功，CDN 需要红果 UA/Referer，
        // 裸探测会误判死链；真正的读取由 HongguoDataSource 带着 UA/Referer 做。
        if (isHongguoApp || tvboxRepository.probePlayable(resolved)) {
          resolvedLine = candidate
          resolvedEpisode = episodes.indexOf(episode)
          resolvedUrl = resolved
          resolvedHongguo = stream
          break
        }
        Log.w(PlaybackLogTag, "tvbox line #$candidate episode#$resolvedEpisode m3u8 probe dead: $resolved")
      } else {
        Log.w(PlaybackLogTag, "tvbox line #$candidate episode#$resolvedEpisode resolve failed: ${episode.url}")
      }
    }
    val streamUrl = resolvedUrl
      ?: throw IllegalStateException("tvbox: 全部线路解析失败或 m3u8 已失效(${lines.size} 条线路)")
    val loggedUrl = if (request.source == SourceHongguo) "<hongguo-stream>" else streamUrl
    Log.i(PlaybackLogTag, "tvbox playback resolved line=#$resolvedLine/${lines.lastIndex} episode=#$resolvedEpisode url=$loggedUrl")
    // 红果：清晰度面板 = ladder 档位（B站 accept_quality 的角色）；红果恒单线路，线路列表
    // 只有一行、当档位展示没有意义。ladder 无 >0 档（纯自动档流）时退回线路列表保证面板不空。
    val hongguoOptions = resolvedHongguo?.qualityOptions.orEmpty()
    val qualities = if (hongguoOptions.isNotEmpty()) {
      hongguoOptions.map { q -> PlaybackQuality(id = q, description = "${q}P") }
    } else {
      lines.mapIndexed { index, line ->
        PlaybackQuality(index, line.name.ifBlank { "线路${index + 1}" })
      }
    }
    // 红果选中档 = ladder.select 实际选中的 rendition(≤上限最优);不在选项里(自动档边缘情况)
    // 时就近落一档,保证 HD 回显与面板高亮有落点。
    val chosenQuality = if (resolvedHongguo != null && hongguoOptions.isNotEmpty()) {
      qualities.firstOrNull { it.id == resolvedHongguo.stream.quality } ?: qualities.first()
    } else {
      qualities[resolvedLine]
    }
    // 红果短剧(P11-83)解析产物是明文 MP4 直链(HLS 之外的 progressive 流):
    // dummy 轨 segmentBase=null(isProgressive)→ 播放器走 ProgressiveMediaSource 分支单轨播放,
    // remoteHlsManifestUrl 必须置 null(isHlsManifest() 优先级高于 progressive 分支,置 null 才不截胡)。
    // 影视库(MacCMS)线路解析产物是 m3u8:remoteHlsManifestUrl=直链,isHlsManifest() 路由 HlsMediaSource。
    val isHongguo = request.source == SourceHongguo
    // dummy 视频轨:路由由 isHlsManifest()(remoteHlsManifestUrl!=null)/isProgressive 判定,非轨字段;
    // audioTracks 空(HLS playlist 自带 A/V;红果 MP4 自带 A/V)。对齐 YoutubePlaybackResolver 的 HLS 兜底形制。
    val dummyTrack = PlaybackTrack(
      id = 0,
      baseUrl = streamUrl,
      backupUrls = emptyList(),
      bandwidth = 0,
      codecs = "video/mp4",
      width = 0,
      height = 480,
      mimeType = "video/mp4",
      segmentBase = if (isHongguo) null else PlaybackSegmentBase("0-0", "0-0"),
    )
    return PlaybackInfo(
      bvid = request.bvid,
      cid = 0L,
      title = request.title,
      durationMs = 0L,
      qualities = qualities,
      selectedQuality = chosenQuality,
      videoTracks = listOf(dummyTrack),
      audioTracks = emptyList(),
      // 红果(P11-83 真机 403 修复):显式带红果域名 Referer/Origin——playback client 拦截器会给
      // 缺 Referer 的请求默认注入 B站 Referer(BiliHeaders.Referer),B站 Referer 打到字节系
      // qznovelvod CDN 触发防盗链 403(实测三态:裸 200/B站头 403/红果头 200)。显式非空头
      // 拦截器保留(asMap 非空即发)。TVBox 采集站实测吃 B站 Referer 不误拒,维持裸头不动。
      headers = if (isHongguo) {
        BiliPlaybackHeaders(sessData = null, biliJct = null, referer = "https://hongguoduanju.com/", origin = "https://hongguoduanju.com")
      } else {
        BiliPlaybackHeaders(sessData = null, biliJct = null, referer = "", origin = "")
      },
      remoteHlsManifestUrl = if (isHongguo) null else streamUrl,
      hongguoStream = resolvedHongguo?.stream,
    )
  }

  /**
   * 直播播放信息。走 xlive/web-room/v2/index/getRoomPlayInfo,返回单条可播流 URL
   * (HLS 优先,FLV 退化) + 可选清晰度。直播不走 DASH/合成 MPD,直接把 URL 喂给
   * HlsMediaSource 或 ProgressiveMediaSource。
   *
   * @param roomId 直播间 id
   * @param qn 目标清晰度(0=自动;首次起播用 10000 原画,服务端不可用会自动降级)
   */
  suspend fun getLivePlayInfo(roomId: Long, qn: Int): LivePlayInfo {
    val session = sessionStore.session.first()
    val sessData = session.sessData
    val biliJct = session.biliJct
    val mid = session.mid
    // v2 getRoomPlayInfo 是 public 非 WBI 端点(BV 源码证实 web-room 裸发即可),**不 WBI 签名**
    // ——给非 WBI 端点加 w_rid 反而触发 -352。buvid cookie + live Referer 叠加更稳。
    val (buvid3, buvid4) = SpaceHttpSupport.ensureBuvidCookies(sessionStore, apiClient)
    val apiHeaders = SpaceHttpSupport.liveHeaders(
      roomId = roomId.toString(),
      sessData = sessData,
      biliJct = biliJct,
      dedeUserId = mid,
      buvid3 = buvid3,
      buvid4 = buvid4,
    )
    val playParams = mapOf(
      "room_id" to roomId.toString(),
      "protocol" to "0,1",
      "format" to "0,1,2",
      "codec" to "0,1,2",
      "qn" to qn.toString(),
      "platform" to "web",
      "ptype" to "8",
    )
    val root = apiClient.getJsonWithHeaders(
      url = BiliApiEndpoints.LiveRoomPlayInfo,
      params = playParams,
      headers = apiHeaders,
    ).rootObject()
    root.requireBiliCodeOk("live playurl")
    // web-room/v2 规范 payload 在 data 下；防御性 fallback 到 result，防上游字段漂移。
    val data = root.obj("data") ?: root.obj("result") ?: JsonObject(emptyMap())

    val liveStatus = data.int("live_status")
    val isLocked = data.boolean("is_locked")
    val encrypted = data.boolean("encrypted")
    val specialType = data.int("special_type")
    val playurlInfo = data.obj("playurl_info")
    val playurl = playurlInfo?.obj("playurl")
    val streamArray = playurl?.get("stream") as? JsonArray
    val durlArray = playurl?.get("durl") as? JsonArray
    Log.i(
      PlaybackLogTag,
      "live playurl raw room=$roomId qn=$qn " +
        "code=${root.int("code")} message=${root.string("message")} " +
        "live_status=$liveStatus is_locked=$isLocked encrypted=$encrypted special_type=$specialType " +
        "hasPlayUrlInfo=${playurlInfo != null} streamCount=${streamArray?.size ?: 0} durlCount=${durlArray?.size ?: 0}",
    )

    when {
      isLocked -> throw IllegalStateException("直播间已被锁定")
      encrypted -> throw IllegalStateException("加密直播间，暂不支持")
      liveStatus != 1 -> throw IllegalStateException("直播间未开播(live_status=$liveStatus)")
    }

    if (playurl == null) {
      throw IllegalStateException("直播间无播放地址")
    }

    val qualities = (playurl.get("g_qn_desc") as? JsonArray ?: emptyList())
      .mapNotNull { it.asObjectOrNull() }
      .map { LiveQuality(qn = it.int("qn"), description = it.string("desc").ifBlank { it.string("description") }) }
      .filter { it.qn > 0 }

    val streams = streamArray ?: JsonArray(emptyList())
    val chosen = pickLiveStreamCandidate(streams)
      ?: pickLiveDurl(durlArray ?: JsonArray(emptyList()))
      ?: if (qn != 0) {
        Log.w(PlaybackLogTag, "live room=$roomId no stream for qn=$qn, retry with qn=0")
        return getLivePlayInfo(roomId, 0)
      } else {
        throw IllegalStateException("该直播间暂无可用视频流（可能为音频/付费/特殊协议直播间）")
      }

    // 流媒体 CDN(bilivideo.com)取流要 live.bilibili.com Referer,发 www 会被 403 → 取流失败卡住。
    val streamHeaders = BiliPlaybackHeaders(
      sessData = sessData,
      biliJct = biliJct,
      mid = mid,
      referer = "https://live.bilibili.com/$roomId",
      origin = "https://live.bilibili.com",
    )
    return LivePlayInfo(
      roomId = roomId,
      streamUrl = chosen.url,
      isHls = chosen.isHls,
      currentQn = chosen.qn,
      qualities = qualities.filter { it.qn in chosen.acceptQn },
      headers = streamHeaders,
    )
  }

  private data class LiveStreamCandidate(
    val url: String,
    val isHls: Boolean,
    val qn: Int,
    val acceptQn: List<Int>,
  )

  /**
   * v2 接口偶尔在 `playurl.durl` 直接返回 FLV 直链数组（无 stream[] 结构），兜底取第一条。
   */
  private fun pickLiveDurl(durlArray: JsonArray): LiveStreamCandidate? {
    val item = durlArray.firstOrNull()?.asObjectOrNull() ?: return null
    val url = item.string("url").takeIf { it.isNotBlank() } ?: return null
    return LiveStreamCandidate(
      url = url,
      isHls = false,
      qn = item.int("qn"),
      acceptQn = emptyList(),
    )
  }

  /**
   * 从 stream[] 里挑一条可播流。优先 HLS(http_hls + fmp4/ts + avc),退化 FLV(http_stream + flv)。
   * URL = url_info[0].host + base_url + url_info[0].extra。
   */
  private fun pickLiveStreamCandidate(streams: JsonArray): LiveStreamCandidate? {
    var best: LiveStreamCandidate? = null
    var bestScore = Int.MIN_VALUE
    for (streamEl in streams) {
      val stream = streamEl.asObjectOrNull() ?: continue
      val protocolName = stream.string("protocol_name")
      val isHls = protocolName == "http_hls"
      val isFlv = protocolName == "http_stream"
      if (!isHls && !isFlv) continue
      val formats = stream.get("format") as? JsonArray ?: continue
      for (formatEl in formats) {
        val format = formatEl.asObjectOrNull() ?: continue
        val formatName = format.string("format_name")
        val codecs = format.get("codec") as? JsonArray ?: continue
        for (codecEl in codecs) {
          val codec = codecEl.asObjectOrNull() ?: continue
          val baseUrl = codec.string("base_url")
          val urlInfos = codec.get("url_info") as? JsonArray ?: continue
          val urlInfo = urlInfos.firstOrNull()?.asObjectOrNull() ?: continue
          val host = urlInfo.string("host")
          val extra = urlInfo.string("extra")
          if (host.isBlank() || baseUrl.isBlank()) continue
          val url = host + baseUrl + extra
          val qn = codec.int("current_qn")
          val acceptQn = (codec.get("accept_qn") as? JsonArray ?: emptyList())
            .map { BiliNumberParser.toInt(it) }
            .filter { it > 0 }
          val codecScore = when (codec.string("codec_name")) {
            "avc" -> 3
            "hevc" -> 2
            "av1" -> 1
            else -> 0
          }
          val formatScore = when (formatName) {
            "fmp4" -> 3
            "ts" -> 2
            "flv" -> 1
            else -> 0
          }
          // HLS 整体优先于 FLV;同协议内按 codec 再 format 排序。
          val score = (if (isHls) 1000 else 0) + codecScore * 10 + formatScore
          if (score > bestScore) {
            bestScore = score
            best = LiveStreamCandidate(url, isHls, qn, acceptQn)
          }
        }
      }
    }
    return best
  }

  /**
   * Short-TTL in-memory cache for resolved playurl. The signed media URLs
   * returned by B 站 stay valid far longer than [PlaybackCacheTtlMs], so a
   * ~90s cache is safe and lets reopening a video (or flipping between
   * episodes) skip the 1–3s api.bilibili.com round-trip. codecCapability is
   * device-stable, so keying on the requested codec preference is sufficient.
   */
  private fun cachedPlaybackInfo(key: PlaybackCacheKey): PlaybackInfo? {
    synchronized(playbackCache) {
      val now = System.currentTimeMillis()
      playbackCache.entries.removeAll { it.value.expiresAt <= now }
      return playbackCache[key]?.info
    }
  }

  private fun storeCachedPlaybackInfo(key: PlaybackCacheKey, info: PlaybackInfo) {
    synchronized(playbackCache) {
      playbackCache[key] = CachedPlaybackInfo(
        info = info,
        expiresAt = System.currentTimeMillis() + PlaybackCacheTtlMs,
      )
    }
  }

  private data class PlaybackCacheKey(
    val bvid: String,
    val cid: Long,
    val codecPreference: PlaybackCodecPreference,
    val requestedQualityId: Int,
  )

  private data class CachedPlaybackInfo(
    val info: PlaybackInfo,
    val expiresAt: Long,
  )

  /**
   * P11-395:view 按真实 Web 客户端的身份发——WBI 签名 + dm_img 指纹参数 + buvid3/buvid4 cookie +
   * 完整浏览器头。原来这里是一条"零 cookie、无签名"的裸请求:干净出口能过,一旦出口 IP 处于
   * B站 Web 风控(2027-01-01 酒店 Wi-Fi 实测:同网络浏览器页面能开、App 裸请求 412)就会被拦。
   * 带登录态时仍只附 SESSDATA(对齐 BV),不额外塞 DedeUserID 等字段。
   * 命中 412 时退避 1.5s 再试一次(风控窗口通常几秒到 20s,一次短重试能覆盖瞬时抖动)。
   */
  private suspend fun fetchVideoView(
    bvid: String,
    sessData: String?,
  ): JsonObject {
    val params = mutableMapOf(
      "bvid" to bvid,
      // 与 space 接口同款指纹参数(web 客户端每次请求都带;space 主路径已验证这套值可用)。
      "dm_img_list" to "[]",
      "dm_img_str" to ViewDmImgStr,
      "dm_cover_img_str" to ViewDmImgStr,
    )
    val keys = runCatching { wbiKeyRepository.ensureKeys(sessData) }.getOrNull()
    val signedParams = if (keys != null) {
      wbiSigner.sign(params, keys.imgKey, keys.subKey)
    } else {
      params
    }
    val (buvid3, buvid4) = runCatching {
      SpaceHttpSupport.ensureBuvidCookies(sessionStore, apiClient)
    }.getOrDefault(null to null)
    val session = sessionStore.session.first()
    val headers = BiliPlaybackHeaders(
      sessData = sessData,
      biliJct = session.biliJct,
      mid = session.mid,
      referer = "https://www.bilibili.com/video/$bvid",
      origin = "https://www.bilibili.com",
      buvid3 = buvid3,
      buvid4 = buvid4,
      webApi = true,
    ).asMap()
    var attempt = 0
    while (true) {
      try {
        return apiClient.getJsonWithHeaders(
          url = BiliApiEndpoints.View,
          params = signedParams,
          headers = headers,
        ).rootObject()
      } catch (error: BiliNetworkException) {
        // 只对 412(风控页)做一次短退避;其它状态码/网络错误直接上抛。
        if (error.statusCode != 412 || attempt >= 1) throw error
        attempt += 1
        delay(1_500L)
      }
    }
  }

  suspend fun resolveCid(bvid: String): Long {
    if (bvid.isBlank()) {
      return 0L
    }
    val root = fetchVideoView(bvid = bvid, sessData = null)
    root.requireBiliCodeOk("view")
    val data = root.obj("data") ?: return 0L
    return data.long("cid").takeIf { it > 0L }
      ?: ((data["pages"] as? JsonArray)
        ?.firstOrNull()
        ?.asObjectOrNull()
        ?.long("cid") ?: 0L)
  }

  suspend fun getVideoMetadata(request: PlaybackRequest): PlaybackVideoMetadata {
    if (request.seasonId > 0L) {
      return getPgcVideoMetadata(request)
    }

    val sessData = sessionStore.sessData.first()
    val root = fetchVideoView(bvid = request.bvid, sessData = sessData)
    root.requireBiliCodeOk("view metadata")

    val data = root.obj("data") ?: JsonObject(emptyMap())
    val owner = data.obj("owner")
    val stat = data.obj("stat")
    val reqUser = data.obj("req_user")
    val pages = (data["pages"] as? JsonArray)
      ?.mapNotNull { element ->
        val page = element.asObjectOrNull() ?: return@mapNotNull null
        PlaybackEpisode(
          cid = page.long("cid"),
          page = page.int("page"),
          title = page.string("part").ifBlank { page.string("page_part") },
          durationSeconds = BiliNumberParser.parseDuration(page["duration"]),
        )
      }
      ?.filter { episode -> episode.cid > 0L }
      .orEmpty()

    val aid = data.long("aid")
    // req_user 状态作基线(B站 web view 对部分登录态不返回 req_user,不可靠)。
    val reqLiked = reqUser?.int("like") == 1
    val reqCoined = (reqUser?.int("coin") ?: 0) > 0
    val reqFaved = reqUser?.int("favorite") == 1
    // 登录态下用 3 个专门 check 端点(BV 在用,只需 SESSDATA)取权威状态,失败回退 req_user 基线。
    var liked = reqLiked
    var coined = reqCoined
    var faved = reqFaved
    if (!sessData.isNullOrBlank() && aid > 0L) {
      runCatching {
        coroutineScope {
          val l = async { runCatching { archiveHasLike(aid, sessData) }.getOrDefault(reqLiked) }
          val c = async { runCatching { archiveCoins(aid, sessData) }.getOrDefault(reqCoined) }
          val f = async { runCatching { archiveFavoured(aid, sessData) }.getOrDefault(reqFaved) }
          liked = l.await()
          coined = c.await()
          faved = f.await()
        }
      }
    }

    return PlaybackVideoMetadata(
      aid = aid,
      bvid = data.string("bvid").ifBlank { request.bvid },
      cid = request.cid.takeIf { it > 0L }
        ?: data.long("cid").takeIf { it > 0L }
        ?: pages.firstOrNull()?.cid
        ?: 0L,
      title = data.string("title").ifBlank { request.title },
      ownerName = owner?.string("name").orEmpty(),
      ownerFace = owner?.string("face").orEmpty(),
      ownerMid = owner?.long("mid") ?: 0L,
      viewCount = BiliNumberParser.toInt(stat?.get("view")),
      danmakuCount = BiliNumberParser.toInt(stat?.get("danmaku")),
      pubdate = data.long("pubdate"),
      pages = pages,
      desc = data.string("desc"),
      likeCount = BiliNumberParser.toInt(stat?.get("like")),
      coinCount = BiliNumberParser.toInt(stat?.get("coin")),
      favoriteCount = BiliNumberParser.toInt(stat?.get("favorite")),
      shareCount = BiliNumberParser.toInt(stat?.get("share")),
      liked = liked,
      coined = coined,
      faved = faved,
    )
  }

  // 已点赞:/x/web-interface/archive/has/like → data==1。不调 requireBiliCodeOk(未赞时可能非 0)。
  private suspend fun archiveHasLike(aid: Long, sessData: String): Boolean {
    val root = apiClient.getJson(
      url = BiliApiEndpoints.ArchiveHasLike,
      params = mapOf("aid" to aid.toString()),
      sessData = sessData,
    ).rootObject()
    return root.int("data") == 1
  }

  // 已投币:/x/web-interface/archive/coins → data.multiply != 0。
  private suspend fun archiveCoins(aid: Long, sessData: String): Boolean {
    val root = apiClient.getJson(
      url = BiliApiEndpoints.ArchiveCoins,
      params = mapOf("aid" to aid.toString()),
      sessData = sessData,
    ).rootObject()
    return (root.obj("data")?.int("multiply") ?: 0) != 0
  }

  // 已收藏:/x/v2/fav/video/favoured → data.favoured(boolean,兜底 int==1)。
  private suspend fun archiveFavoured(aid: Long, sessData: String): Boolean {
    val root = apiClient.getJson(
      url = BiliApiEndpoints.FavVideoFavoured,
      params = mapOf("aid" to aid.toString()),
      sessData = sessData,
    ).rootObject()
    val dataObj = root.obj("data")
    return dataObj?.boolean("favoured") ?: (dataObj?.int("favoured") == 1)
  }

  private suspend fun getPgcVideoMetadata(request: PlaybackRequest): PlaybackVideoMetadata {
    val sessData = sessionStore.sessData.first()
    val root = apiClient.getJson(
      url = BiliApiEndpoints.PgcSeasonView,
      params = mapOf("season_id" to request.seasonId.toString()),
      sessData = sessData,
    ).rootObject()
    root.requireBiliCodeOk("pgc season metadata")

    val data = root.obj("data") ?: root.obj("result") ?: JsonObject(emptyMap())
    val season = PgcMappers.fromSeasonData(data)
    val pages = season.episodes.mapIndexed { index, ep ->
      val shortTitle = ep.title.trim()
      PlaybackEpisode(
        cid = ep.cid,
        page = index + 1,
        title = ep.longTitle.ifBlank { ep.title },
        durationSeconds = ep.duration,
        epId = ep.id.toLong(),
        badge = ep.badge,
        // 短标题是纯数字(正片话数)→「第 N 话」标签;花絮/非数字短标题回落 P{page}。
        indexLabel = if (shortTitle.matches(Regex("\\d+"))) "第 $shortTitle 话" else "",
      )
    }.filter { it.cid > 0L }

    return PlaybackVideoMetadata(
      aid = request.aid,
      bvid = request.bvid,
      cid = request.cid.takeIf { it > 0L }
        ?: pages.firstOrNull()?.cid
        ?: 0L,
      title = season.title.ifBlank { request.title },
      ownerName = "",
      ownerFace = "",
      ownerMid = 0L,
      viewCount = season.viewCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
      danmakuCount = season.danmakuCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
      pubdate = 0L,
      pages = pages,
      desc = season.evaluate,
      seasonSubType = season.type,
    )
  }

  suspend fun getOnlineCount(aid: Long, cid: Long): String? {
    if (aid <= 0L || cid <= 0L) {
      return null
    }
    val sessData = sessionStore.sessData.first()
    val root = apiClient.getJson(
      url = BiliApiEndpoints.PlayerOnlineTotal,
      params = mapOf(
        "aid" to aid.toString(),
        "cid" to cid.toString(),
      ),
      sessData = sessData,
    ).rootObject()
    root.requireBiliCodeOk("player online total")

    val data = root.obj("data") ?: return null
    return data.string("total")
      .ifBlank { data.string("count") }
      .takeIf { count -> count.isNotBlank() }
  }

  suspend fun getVideoshot(bvid: String, cid: Long): VideoshotData? {
    return videoshotRepository.getVideoshot(bvid = bvid, cid = cid)
  }

  suspend fun getVideoshotImageBytes(url: String): ByteArray? {
    return videoshotRepository.getVideoshotImageBytes(url)
  }

  suspend fun getDanmaku(cid: Long): List<DanmakuEntry> {
    return danmakuRepository.getDanmaku(cid)
  }

  /** 红果定时弹幕（匿名只读）；按播放时间窗预取前 5 分钟。 */
  suspend fun getHongguoDanmaku(
    seriesId: String,
    episodeId: String,
    durationMs: Long = 0L,
  ): List<DanmakuEntry> {
    return hongguoAppRepository.timedDanmaku(seriesId, episodeId, durationMs)
  }

  /**
   * 发送弹幕(web /x/v2/dm/post)。镜像 likeVideoArchive 的 POST+csrf+buvid 风控范式,
   * 额外对 URL query 做 WBI 签名(w_rid/wts 只签 query,body 不参与签名)。
   *
   * 成功返回 [DanmakuPostResult](dmid + visible);B站 code!=0 抛
   * [com.kirin.mt.core.network.BiliApiCodeException](带 B站原始中文 message,如
   * "发送频率过快"/"等级不足"/"该视频禁止发送弹幕"),由 UI 层 catch 后 Toast。
   * 未登录(cid/bvid/msg 非法、sessData/biliJct 缺失)直接返回 null,不抛。
   *
   * @param progressMs 弹幕出现时间(毫秒),取当前播放位置。
   * @param mode 1=滚动 4=底部 5=顶部(最小可用固定 1)。
   * @param color 十进制 RGB888,默认 0xFFFFFF 白。
   * @param fontsize 默认 25(标准)。
   */
  suspend fun sendDanmaku(
    cid: Long,
    bvid: String,
    msg: String,
    progressMs: Long,
    mode: Int = 1,
    color: Int = 0xFFFFFF,
    fontsize: Int = 25,
  ): DanmakuPostResult? {
    if (cid <= 0L || bvid.isBlank() || msg.isBlank()) return null
    val session = sessionStore.session.first()
    val sessData = session.sessData ?: return null
    val biliJct = session.biliJct ?: return null
    val (buvid3, buvid4) = SpaceHttpSupport.ensureBuvidCookies(sessionStore, apiClient)

    // WBI 只签 URL query(w_rid/wts 加在这里);form body 不参与签名。
    val keys = wbiKeyRepository.ensureKeys(sessData)
    val queryMap = linkedMapOf("web_location" to "1315873", "csrf" to biliJct)
    val signedQuery = if (keys != null) {
      wbiSigner.sign(queryMap, keys.imgKey, keys.subKey)
    } else {
      queryMap
    }
    val urlBuilder = BiliApiEndpoints.DmPost.toHttpUrl().newBuilder()
    signedQuery.forEach { (key, value) -> urlBuilder.addQueryParameter(key, value) }
    val fullUrl = urlBuilder.build().toString()

    val body = mapOf(
      "type" to "1",
      "oid" to cid.toString(),
      "msg" to msg,
      // aid 与 bvid 二选一;PlaybackInfo 无 aid,故用 bvid。
      "bvid" to bvid,
      "progress" to progressMs.toString(),
      "mode" to mode.toString(),
      "color" to color.toString(),
      "fontsize" to fontsize.toString(),
      "pool" to "0",
      // rnd=时间戳×1000000:带此项冷却 5s,不带则 90s。
      "rnd" to (System.currentTimeMillis() * 1000L).toString(),
      "csrf" to biliJct,
    )

    val root = apiClient.postFormJson(
      url = fullUrl,
      params = body,
      sessData = sessData,
      biliJct = biliJct,
      buvid3 = buvid3,
      buvid4 = buvid4,
    ).rootObject()
    root.requireBiliCodeOk("send danmaku")
    val data = root.obj("data")
    val dmid = data?.string("dmid_str")?.takeIf { it.isNotBlank() }
      ?: data?.long("dmid")?.toString()
      ?: ""
    val visible = data?.boolean("visible") ?: true
    Log.i(PlaybackLogTag, "send danmaku ok dmid=$dmid visible=$visible cid=$cid progress=$progressMs")
    return DanmakuPostResult(dmid = dmid, visible = visible)
  }

  suspend fun getAirJumpSegments(bvid: String, cid: Long = 0L): List<AirJumpSegment> {
    return airJumpRepository.getAirJumpSegments(bvid = bvid, cid = cid)
  }

  suspend fun getSavedProgress(bvid: String, cid: Long): PlaybackProgress? {
    return progressStore.getProgress(bvid = bvid, cid = cid)
  }

  suspend fun getLatestSavedProgress(bvid: String): PlaybackProgress? {
    return progressStore.getLatestProgress(bvid = bvid)
  }

  suspend fun saveProgress(
    bvid: String,
    cid: Long,
    positionMs: Long,
    durationMs: Long,
  ) {
    progressStore.saveProgress(
      bvid = bvid,
      cid = cid,
      positionMs = positionMs,
      durationMs = durationMs,
    )
  }

  suspend fun reportProgress(
    bvid: String,
    cid: Long,
    progressSeconds: Int,
    epId: Long = 0L,
    seasonId: Long = 0L,
    subType: Int = 0,
    aid: Long = 0L,
  ): Boolean {
    if (cid <= 0L) return false
    val sessData = sessionStore.sessData.first()
    val biliJct = sessionStore.biliJct.first()
    if (sessData.isNullOrBlank() || biliJct.isNullOrBlank()) return false

    val isPgc = epId > 0L || seasonId > 0L
    // BV sendHeartbeat:avid/bvid 二选一必填。番剧历史续播入口无真实 bvid(卡片 bvid="ep{id}" 是
    // 网格 key),用 aid(该集 avid)满足;UGC 仍要求 bvid 非空。
    if (bvid.isBlank() && !(isPgc && aid > 0L)) return false
    val baseParams: Map<String, String> = buildMap {
      if (bvid.isNotBlank()) put("bvid", bvid)
      put("cid", cid.toString())
      put("played_time", progressSeconds.toString())
      put("real_played_time", progressSeconds.toString())
      put("start_ts", (System.currentTimeMillis() / 1000L).toString())
      put("csrf", biliJct)
    }
    val params = if (!isPgc) {
      baseParams
    } else {
      // 对齐 BV：PGC 复用 /x/click-interface/web/heartbeat，附 type=4 + epid/sid/sub_type/aid，
      // 服务端据此更新该季 user_status.progress.last_ep_id / last_time。
      baseParams + mapOf(
        "type" to "4",
        "epid" to epId.toString(),
        "sid" to seasonId.toString(),
        "sub_type" to subType.toString(),
        "aid" to aid.toString(),
      )
    }

    return runCatching {
      val root = apiClient.postJson(
        url = BiliApiEndpoints.PlayerHeartbeat,
        params = params,
        sessData = sessData,
        biliJct = biliJct,
      ).rootObject()
      root.requireBiliCodeOk("player heartbeat")
      true
    }.getOrDefault(false)
  }

  private fun logPgcPlayUrlResponse(request: PlaybackRequest, data: JsonObject) {
    val type = data.string("type")
    val result = data.string("result")
    val isDrm = data.boolean("is_drm")
    val hasPaid = data.boolean("has_paid")
    val isPreview = data.int("is_preview") == 1
    val quality = data.int("quality")
    val dash = data.obj("dash")
    val videoCount = (dash?.get("video") as? JsonArray)?.size ?: 0
    val audioCount = (dash?.get("audio") as? JsonArray)?.size ?: 0
    Log.i(
      PlaybackLogTag,
      "pgc playurl epId=${request.epId} cid=${request.cid} type=$type result=$result " +
        "quality=$quality drm=$isDrm paid=$hasPaid preview=$isPreview " +
        "videos=$videoCount audios=$audioCount",
    )
  }

  private fun parsePlaybackInfo(
    request: PlaybackRequest,
    headers: BiliPlaybackHeaders,
    data: JsonObject,
    requestedQualityId: Int,
    codecPreference: PlaybackCodecPreference,
    codecCapability: CodecCapability,
  ): PlaybackInfo {
    if (request.isPgc) {
      val type = data.string("type")
      val result = data.string("result")
      val isDrm = data.boolean("is_drm")
      val hasPaid = data.boolean("has_paid")
      val isPreview = data.int("is_preview") == 1
      if (type.isNotBlank() && type != "DASH") {
        throw BiliPlaybackException("PGC playurl returned type=$type, only DASH is supported")
      }
      if (isDrm) {
        // 对齐 BV：不请求 drm_tech_type / from_client，服务端对 fnval DASH 请求仍返回清晰流，
        // is_drm 只表示该标题「有 DRM 版本可用」。BV 直接忽略该标志播返回的 DASH，这里同样不拦截，
        // 让清晰 DASH 正常起播；播放器无 Widevine，若服务端真给加密流会在解码层失败（与 BV 一致）。
        Log.w(PlaybackLogTag, "pgc is_drm=true — proceeding with returned DASH (aligned with BV, no Widevine)")
      }
      if (isPreview) {
        throw BiliPlaybackException("PGC content requires purchase/preview only")
      }
      if (result.isNotBlank() && result !in PgcSuccessResults) {
        throw BiliPlaybackException("PGC playurl business result=$result")
      }
    }
    val dash = data.obj("dash")
    val videoTracks = (dash?.get("video") as? JsonArray)
      ?.mapNotNull { it.asObjectOrNull()?.toPlaybackTrack() }
      .orEmpty()
      .filter { track -> track.baseUrl.isNotBlank() }
    val audioTracks = (dash?.get("audio") as? JsonArray)
      ?.mapNotNull { it.asObjectOrNull()?.toPlaybackTrack() }
      .orEmpty()
      .filter { track -> track.baseUrl.isNotBlank() }
    val qualities = parseQualities(data)
    val selectedQuality = qualities.firstOrNull { quality -> quality.id == data.int("quality") }
      ?: qualities.firstOrNull()
      ?: PlaybackQuality(id = data.int("quality"), description = data.int("quality").toString())
    val acceptedVideoTracks = videoTracks.filter { track ->
      track.isPlayable(codecPreference = codecPreference, capability = codecCapability)
    }.ifEmpty {
      videoTracks.filter { track -> track.isPlayable(codecPreference = PlaybackCodecPreference.Auto, capability = codecCapability) }
    }.ifEmpty {
      videoTracks
    }
    val selectedQualityTracks = acceptedVideoTracks.filter { track -> track.id == selectedQuality.id }
      .ifEmpty { acceptedVideoTracks }
      .sortedWith(videoTrackComparator(codecPreference))
    val selectedVideo = selectedQualityTracks.firstOrNull()
    Log.i(
      PlaybackLogTag,
      "playurl ${if (request.isPgc) "pgc" else "ugc"} qn requested=$requestedQualityId returned=${selectedQuality.id} " +
        "selected=${selectedVideo?.codecs ?: "none"} mime=${selectedVideo?.mimeType.orEmpty()} " +
        "${selectedVideo?.width ?: 0}x${selectedVideo?.height ?: 0} " +
        "(accepted=${acceptedVideoTracks.size}/${videoTracks.size}) " +
        "tracks=${selectedQualityTracks.joinToString { "${it.id}:${it.width}x${it.height}:${it.codecs}" }}",
    )

    return PlaybackInfo(
      bvid = request.bvid,
      cid = request.cid,
      title = request.title,
      durationMs = (dash?.long("duration") ?: 0L) * 1000L,
      qualities = qualities,
      selectedQuality = selectedQuality,
      videoTracks = selectedQualityTracks,
      audioTracks = audioTracks.sortedByDescending(PlaybackTrack::bandwidth),
      headers = headers,
    )
  }

  private fun JsonObject.toPlaybackTrack(): PlaybackTrack {
    return PlaybackTrack(
      id = int("id"),
      baseUrl = string("baseUrl").ifBlank { string("base_url") },
      backupUrls = ((this["backupUrl"] ?: this["backup_url"]) as? JsonArray)
        ?.mapNotNull { element -> element.toString().trim('"').takeIf(String::isNotBlank) }
        .orEmpty(),
      bandwidth = int("bandwidth"),
      codecs = string("codecs"),
      width = int("width"),
      height = int("height"),
      mimeType = string("mimeType").ifBlank { string("mime_type") },
      segmentBase = PlaybackSegmentBase(
        initializationRange = obj("SegmentBase")?.rangeString("Initialization")
          ?: obj("segment_base")?.rangeString("initialization")
          ?: "0-0",
        indexRange = obj("SegmentBase")?.string("indexRange")
          ?: obj("segment_base")?.string("index_range")
          ?: "0-0",
      ),
    )
  }

  private fun JsonObject.rangeString(name: String): String? {
    return string(name).ifBlank {
      obj(name)?.string("range").orEmpty()
    }.takeIf { value -> value.isNotBlank() }
  }

  private fun parseQualities(data: JsonObject): List<PlaybackQuality> {
    val ids = (data["accept_quality"] as? JsonArray)
      ?.mapNotNull { element -> element.toString().toIntOrNull() }
      .orEmpty()
    val descriptions = (data["accept_description"] as? JsonArray)
      ?.map { element -> element.asString() }
      .orEmpty()

    return ids.mapIndexed { index, id ->
      PlaybackQuality(
        id = id,
        description = descriptions.getOrNull(index).orEmpty().ifBlank { id.toString() },
      )
    }
  }

  private fun JsonElement.asString(): String {
    return (this as? JsonPrimitive)?.contentOrNull ?: toString().trim('"')
  }

  private fun PlaybackTrack.isPlayable(
    codecPreference: PlaybackCodecPreference,
    capability: CodecCapability,
  ): Boolean {
    when (codecPreference) {
      PlaybackCodecPreference.H264 -> return isH264
      PlaybackCodecPreference.H265 -> return isH265
      PlaybackCodecPreference.Av1 -> return isAv1
      PlaybackCodecPreference.Auto -> Unit
    }
    return when {
      isAv1 -> capability.supportsAv1
      isH265 -> capability.supportsH265
      isH264 -> capability.supportsH264
      // 未知 codec（含杜比视界 dvhe/dvh1 等已落到此分支）一律判不可播，
      // 避免 fnval 万一仍带回高级流时把不可解轨道选进 manifest 导致黑屏。
      else -> false
    }
  }

  private fun videoTrackComparator(codecPreference: PlaybackCodecPreference): Comparator<PlaybackTrack> {
    return compareByDescending<PlaybackTrack> { track ->
      track.codecPriority(codecPreference)
    }.thenByDescending { track ->
      track.height
    }.thenByDescending { track ->
      track.bandwidth
    }
  }

  private fun PlaybackTrack.codecPriority(codecPreference: PlaybackCodecPreference): Int {
    return when (codecPreference) {
      PlaybackCodecPreference.H264 -> if (isH264) 1 else 0
      PlaybackCodecPreference.H265 -> if (isH265) 1 else 0
      PlaybackCodecPreference.Av1 -> if (isAv1) 1 else 0
      PlaybackCodecPreference.Auto -> when {
        isAv1 -> 3
        isH265 -> 2
        isH264 -> 1
        else -> 0
      }
    }
  }

  private fun PlaybackTrack.codecLabel(): String {
    return when {
      isAv1 -> "AV1"
      isH265 -> "H.265"
      isH264 -> "H.264"
      else -> codecs
    }
  }

  private fun buildFnval(codecPreference: PlaybackCodecPreference, codecCapability: CodecCapability): Int {
    var fnval = FnvalDash
    if (codecPreference != PlaybackCodecPreference.H264 && codecCapability.supportsH265) {
      fnval = fnval or FnvalH265
    }
    if (codecPreference == PlaybackCodecPreference.Auto && codecCapability.supportsAv1 ||
      codecPreference == PlaybackCodecPreference.Av1 && codecCapability.supportsAv1
    ) {
      fnval = fnval or FnvalAv1
    }
    return fnval
  }

  private companion object {
    const val FnvalDash = 16
    const val FnvalH265 = 64
    const val FnvalAv1 = 1024
    /**
     * 弃用：原 PGC 固定 fnval=4048（DASH+H265+HDR+4K+DolbyAudio+DolbyVision+8K）。
     * 现已改为 PGC 复用 buildFnval（仅 SDR DASH+H265+AV1），避免服务端返回设备渲染不了的
     * HDR/杜比视界流导致黑屏。保留此常量供未来在 CodecCapabilityProbe 加 DV/HDR 能力探测后重新启用。
     */
    const val PgcFnval = 4048
    /**
     * PGC playurl 业务成功标识。BV 只靠 code==0 + isPreview/is_drm 判定，不校验该字符串；
     * 这里宽松接受 b 站历史出现过的两种取值，避免误杀导致起播失败。
     */
    val PgcSuccessResults = setOf("suee", "success")
    const val PlaybackLogTag = "BiliMT:Playback"
    const val PlaybackCacheTtlMs = 90_000L
    /** Web 客户端请求 /x/web-interface/view 时携带的 dm_img 指纹参数(与 space 接口同款)。 */
    const val ViewDmImgStr = "V2ViR0wgMS4wIChPcGVuR0wgRVMgMi4wIENocm9taXVtKQ"
  }
}

class BiliPlaybackException(message: String) : Exception(message)
