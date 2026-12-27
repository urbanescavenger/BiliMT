package com.kirin.mt.core.youtube.sabr.media

import android.os.SystemClock
import android.util.Log
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import com.kirin.mt.core.youtube.sabr.ClientAbrStateInput
import com.kirin.mt.core.youtube.sabr.FormatId
import com.kirin.mt.core.youtube.sabr.SabrProto
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_FORMAT_INITIALIZATION_METADATA
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_MEDIA
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_MEDIA_END
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_MEDIA_HEADER
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_NEXT_REQUEST_POLICY
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_RELOAD_PLAYER_RESPONSE
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_SABR_CONTEXT_SENDING_POLICY
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_SABR_CONTEXT_UPDATE
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_SABR_ERROR
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_SABR_REDIRECT
import com.kirin.mt.core.youtube.sabr.SabrProto.PART_STREAM_PROTECTION_STATUS
import com.kirin.mt.core.youtube.sabr.SabrRequestInput
import com.kirin.mt.core.youtube.sabr.SabrSession
import com.kirin.mt.core.youtube.sabr.SabrStreamRegistry
import com.kirin.mt.core.youtube.sabr.StreamerContextInput
import com.kirin.mt.core.youtube.sabr.UmpReader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.ArrayDeque
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.max
import kotlin.math.min

/**
 * alpha.64(端口 LibreTube `parser/SabrClient`):**单流多段** SABR fetcher。
 *
 * 取代 alpha.27-63 的双流 [com.kirin.mt.core.youtube.sabr.SabrClient](两路独立 POST,video bitfield=2 /
 * audio bitfield=1,对方格式 fake-full Int.MAX)。本 fetcher 对齐 LibreTube:
 *  - 一次 POST 同时请求 A+V([selectedFormatIds]=全部已初始化格式,[bitfield]=0)→ 服务端单响应推多段。
 *  - [bufferedRanges] 全部真实(每格式 buildBufferedRanges 按 downloadedSegments/bufferedSegments 算),
 *    **从不发 Int.MAX fake-full**——这是 alpha.63 证伪双流后锁定的 60s 断崖真因修复。
 *  - 多段缓存进 [initializedFormats](per itag)的 downloadedSegments,[getNextSegment] 逐段取。
 *
 * A/V 在 [SabrMediaPeriod] 层拆成两个 ChunkSampleStream 共享**一个**本 fetcher(单会话/单 clientNumber),
 * 服务端 60s-per-session 窗口在单流下靠 cookie 轮换无缝续推跨 60s,不再边界软拒。
 *
 * 终端结果处理保留(对齐我们 alpha.41-62 的稳健模型,优于 LibreTube 直接 throw):
 *  - Backoff → fetchStreamData 起始 sleep(封顶 2.5s 防 stall watchdog)+ [getNextSegment] 内重试同请求。
 *  - SABR_REDIRECT → [SabrSession.applyRedirect] 写回 sabrUrl,重试同请求。
 *  - RELOAD_PLAYER_RESPONSE / InvalidPoToken(status3)/ SABR_ERROR → 抛 [SabrTerminalException]
 *    → [SabrDataSource] evict 会话 → 播放器 error-retry 走新 harvest。
 *
 * 线程安全(P11-315 后):
 *  - [getNextSegment] 仍用 runBlocking{withContext(loaderDispatcher){...}} 串行化,A/V 两路不会
 *    并发进重试/清表/retainActiveFormats。
 *  - 网络读循环移到会话级 [readerScope](单通道 [dispatcher]);同一时刻只有一笔响应。
 *  - [InitializedFormat.downloadedSegments]/[bufferedSegments] 已改 ConcurrentHashMap:
 *    reader 线程写、loader 线程读/取走。
 *  - 请求段 `MEDIA_END` 一到就交还 loader,margin 后继段由后台 drain 继续收完。
 *
 * 对齐 LibreTube `parser/SabrClient.kt`(MIT)。
 */
@OptIn(UnstableApi::class)
internal class SabrMediaFetcher(
  /**
   * alpha.66/67:整个会话 Entry(含 session/poTokenState/refreshPoToken)。改传 Entry 而非散参数,
   * 因 [poTokenState] 提升到会话级——切清晰度重建 fetcher 时新 fetcher 仍读已刷新的 token
   * (修 alpha.65 fetcher-instance currentPoToken 重建即丢的回归)。status=2 时在 [media] 的
   * readParts 后**同步**重铸 PO token(对齐 LibreTube,下个请求一定带新 token → status=3 不再出现)。
   */
  private val entry: SabrStreamRegistry.Entry,
  private val httpClient: OkHttpClient,
) {
  private val tag = "YtSabr"

  /**
   * P11-221(用户口径):**「有请求没有回复」单独成一类证据** —— 不混进 est。
   *
   * 与 `silenceHang` 的分工:那条只在 `SocketTimeoutException`(零字节读超时)时记;
   * 本计数器**与异常类型无关**:只要这一笔**一个媒体字节都没拿到**(200 但只回状态、或直接失败)就计一次。
   * 用途见 docs/youtube-sabr-abr-upshift-notes.md §40.5。
   */
  private val zeroReplyCount = java.util.concurrent.atomic.AtomicInteger()

  /**
   * P11-388:**连续**零字节笔数(中间只要有一笔拿到媒体就清零)。
   *
   * 与 [zeroReplyCount] 的区别:那个是会话累计(只用于日志),这个是「这一口气还能不能救」的证据。
   * 历史校核(389 份日志 / 433 次连续零字节串)按串长看「之后 30s 内同会话是否拿到真实媒体」:
   *
   * | 串长 | 次数 | 同会话原地恢复 | 重载/卡顿 | 日志内无结果 |
   * |---|---|---|---|---|
   * | 1 | 251 | 149 (59%) | 32 | 70 |
   * | 2 | 60 | 25 (42%) | 15 | 20 |
   * | 3 | 13 | 6 (46%) | 2 | 5 |
   * | ≥4 | 109 | **4 (4%)** | 5 | 100 |
   *
   * 即「撞到第 3~4 笔还是零字节」之后原地重试基本无望;而**换新 sid 后 20s 内拿到真实媒体占 85%**
   * (207 次)。更极端的现场:11-13 / 12-13 多份日志里同一会话连撞 56~94 次、跨 8~15 分钟,
   * 全程没有升级,最后靠 stall 整场重载。故把「连续 ≥3 笔零字节」接进会话判死([isSessionDegraded])。
   */
  @Volatile private var consecutiveZeroReplies = 0

  private fun noteZeroReply(itag: Int, gotBytes: Long, why: String) {
    val n = zeroReplyCount.incrementAndGet()
    val streak = ++consecutiveZeroReplies
    Log.w(
      tag,
      "zero-reply #$n itag=$itag 实读=${gotBytes}B ($why) —— 本笔没有任何媒体字节(P11-221)" +
        if (streak >= SessionHealthMinConsecutiveZeroReplies) " [连续 $streak 笔,P11-388 判坏会话]" else "",
    )
  }

  /** P11-221:本会话累计「有请求没回复」笔数(供判据/日志取用)。 */
  fun getZeroReplyCount(): Int = zeroReplyCount.get()

  /**
   * P11-166:SABR 请求专用的 client 克隆 —— **把「静默超时」与「整调用上限」分开**。
   *
   * 共享的 YouTube client([BiliHttpClientFactory.baseBuilder])是给**小 API 调用**定的
   * `connect/read/write = 15s`;而 SABR 是流式媒体请求。P11-160 曾把 `readTimeout` 直接抬到与
   * `callTimeout` 同值(18s/40s),方向对但**代价没被算进去** —— 真机 `logs_live_20260921_171235.log`:
   * 第 1 次尝试 `17:11:07.944 fetch rn=0` 发出 → **18 秒零字节** → timeout → evict → **`rn=1` 立刻重试
   * 4.3 秒就成了**(`REAL 5114720B 4349ms`)⇒ **那 18 秒是我们自己在等的**,重试明明只要 4 秒。
   *
   * OkHttp 的 `readTimeout` 语义 = **「多久没有新字节」**(每收到一字节即重置)——正是"零字节停顿"的判据,
   * 而慢滴下载(字节一直在来)不受影响。故:
   *   · `readTimeout` = [SabrSilenceTimeoutMs] **8s**(静默 8 秒即切、立刻重试);
   *   · `callTimeout` 仍按档高自适应(P11-153:≤1080p 18s / ≥1440p 40s),由 `call.timeout()` 每次设。
   * 依据分布:**成功的首笔总耗时 3.5~7.2s**,**零字节停顿的都 ≥16.5s** —— 8s 正落在空档里。
   *
   * 克隆与父 client 共享连接池/Dispatcher,lazy 预建,不进热路径分配。
   */
  private val sabrHttpClient: OkHttpClient by lazy {
    httpClient.newBuilder()
      .readTimeout(SabrSilenceTimeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
      .build()
  }
  /** 派生自 [entry](会话级,切清晰度重建 fetcher 时复用已刷新的 token)。 */
  private val session = entry.session
  private val poTokenState = entry.poTokenState

  /**
   * alpha.9X:本会话绑定的 videoId(透传 [entry.videoId])。供 [SabrDataSource.open] 在
   * RELOAD_PLAYER_RESPONSE 已发生(reloadCount>0)时快速失败判定,免得 ExoPlayer chunk load
   * 重试逐个白跑网络请求。
   */
  val videoId: String? get() = entry.videoId

  /**
   * 已初始化格式(itag → InitializedFormat)。FORMAT_INITIALIZATION_METADATA part 建表。
   * P11-274:改 ConcurrentHashMap —— 切档预判的 [hasRealSegment] 从 loader 线程读，而音频/视频
   * 两个 loader 的写发生在 fetcher 串行 dispatcher 上，普通 HashMap 存在读写竞争。
   */
  private val initializedFormats =
    java.util.concurrent.ConcurrentHashMap<Int, InitializedFormat>()

  // ── P11-274(切档 grace 缓存):切走的那一档只保留最近 3 段 ────────────────────────────────────
  // 目的:4K 升档被打回/回切时,新档请求的段已被服务端游标越过(只回 N+1/N+2),旧代码插空段占位
  // ⇒ 视频缺一段 + 解码器重配 = 5–10s 画面冻住音频照走(§60)。这里把旧档切换点附近的真实段单独留住,
  // 让 DefaultSabrChunkSource 在“新档还没供上”时先用旧档顶这一段,切换点顺延到新档真正能供的段。
  //
  // **刻意不放进 initializedFormats**:那会被 `selectedFormatIds` / `bufferedRanges` 重新编码进请求,
  // 回退 P11-92 的“旧档 bufferedRange 把服务端游标拖到旧档缓冲尾”死循环。这里只给本地播放用。
  private val graceLock = Any()
  private var graceItag: Int = 0
  private val graceSegments = LinkedHashMap<Long, SabrSegment>()

  // ── P11-281(降档无缝):切换进行中仍要能拉旧档的下一段 ──────────────────────────────────────
  // 真机 r2249(`logs_live_20261026_234019.log` 23:35:52):720→1080 试升 13s 后带宽不够,
  // `buffer-critical downgrade` 1080→720。旧档 303 还有 13.3s 缓冲,但 P11-274 在 selectFormat 时
  // 立刻 retainActiveFormats 把 303 整条丢掉,而 grace 只留了切换点 [33,34] 两段(当前要的是 38/39)
  // ⇒ resolveSwitchTarget 无旧档可顶,只能同步 warm 新档,新档首段 5.3s 才到 ⇒ 画面+位置双冻结 5s。
  // 这里把「正在切走的旧档」记为 graceSource:切换期间 retainActiveFormats 保它、请求 bufferedRanges
  // 排除它(P11-92 防线不变),让 chunk source 能继续拉旧档下一段顶住播放,新档在后台/后续请求里预热。
  @Volatile private var graceSourceItag: Int = -1

  /**
   * 2026-09-20(C1「跟着服务端走」):**服务端实际推来的视频 itag 集合**(FORMAT_INITIALIZATION_METADATA
   * 里出现过的,含被白名单跳过的)。
   *
   * 依据(r2019 真机):材料会话的供流格式**绑定在浏览器那一场会话上** —— 服务端只推 itag=251/396
   * (浏览器 Auto 选的),而我们选 140/315;两者不相交 ⇒ 我们的档从不被初始化 ⇒ `no seg 0 [fmt=null]`
   * 无限循环。**我们能选的只有服务端愿意给的**,所以选档必须在它推来的集合内进行。
   *
   * 自纠正:pot-less / 非材料会话里服务端推的就是我们的档 ⇒ 该集合≈我们的档 ⇒ 行为不变。
   */
  private val serverPushedVideoItags: MutableSet<Int> =
    java.util.concurrent.ConcurrentHashMap.newKeySet()

  /** C1:当前已知的「服务端推来的视频 itag」快照(空 = 还没收到任何 FORMAT_INIT)。 */
  fun serverServedVideoItags(): Set<Int> = serverPushedVideoItags

  /**
   * P11-130(升档预加载):下一档候选 itag —— 由 [DefaultSabrChunkSource] 在「下一档可负担 + 缓冲健康」
   * 时上报。生效期内本 fetcher 把该档一起写进请求的 `preferredVideoFormatIds`、**不报它的 bufferedRange**
   * (报"没有"=请把数据推给我)、并在清理非当前格式时保住它,让服务端把它的 init(+段)推回来缓存
   * ⇒ 切档那一刻 `getNextSegment` 直接命中缓存,不必现拉。
   * 动因(真机 2026-09-20):每次升档要 2.5–7.2s(新档 init 往返 + 新档首段 2.3–7.2MB),期间**视频轨**
   * 没数据、音频轨照播 ⇒ 用户看到「升档视频停顿、音频没断」。
   */
  @Volatile private var prefetchItag: Int? = null
  // 2026-09-20:@Volatile——写入方从此有两个(`prefetchFormat` 的 loading 线程 + `cancelPrefetch` 的
  // chunk-source 评估线程),而读取在请求构造线程;非 volatile 时撤销可能对下一笔请求不可见。
  @Volatile private var prefetchUntilMs = 0L

  /** P11-130:上报升档候选档(窗口期内有效;同一档重复上报不刷日志)。 */
  fun prefetchFormat(itag: Int) {
    val now = System.currentTimeMillis()
    val fresh = prefetchItag != itag || now >= prefetchUntilMs
    prefetchItag = itag
    prefetchUntilMs = now + PREFETCH_WINDOW_MS
    if (fresh) Log.i(tag, "prefetch: 候选档 itag$itag 随下一请求预取(窗口 ${PREFETCH_WINDOW_MS / 1000}s)")
  }

  /** P11-130:当前生效的预取档(null=无)。每次请求/清理时现读,窗口过期自动失效。 */
  private fun activePrefetchItag(): Int? =
    // 2026-09-20(A4a):材料会话整体停用预取 —— 请求不再发 preferred*(对齐浏览器的字段集),预取本就
    // 靠 preferred 第二位承载,留着它只会让 bufferedRanges 白剔一个格式 + retainAll 白保一份缓存。
    // 且预取本身已判定无效(P11-130 真机)并会抢响应预算(P11-136/137),停用只赚不亏。
    if (session.leadingClientAbrStateBytes != null) null
    else prefetchItag?.takeIf { System.currentTimeMillis() < prefetchUntilMs }

  /**
   * 2026-09-20(预取窗口撤销):让本窗口立刻失效。两个调用点、两条不同的证据链:
   *
   * ① **缓冲跌破撤销线**(DefaultSabrChunkSource.maybePrefetchNextTier)——语义"进入条件是持续条件"。
   * ② **本次请求的段没送达**(本类 `no seg` 重试路径)——语义"服务端把响应预算给了预取档,当次的段
   *    挤不进来"。这条是主钩子:水位那条挂在 `getNextChunk` 上,而 `no seg` 暴风期 loader 卡在重试
   *    循环里、`getNextChunk` 不被调用(r2006 实测 32s 只有 1 个评估点),那条路结构上够不着故障。
   *
   * 为什么必须能撤销:窗口(30s)此前是**进入时检查一次**就一路生效——真机三场播放到缓冲塌到 0 的
   * 全过程中,每个请求仍在 `preferredVideoFormatIds` 里点名要 1080p itag335,服务端照办(每笔响应
   * 7.6–7.9MB 全是 335),而白名单只认 `[140,698]` → 整段丢弃,且**当次请求的 698 段挤不进来** →
   * `no seg` → 6 连重试 → `terminal → evict` → 新会话(窗口还在)再问一次。r2006 实测量级:
   * 12 次 × ~7.6MB ≈ 91MB 全丢、`skip FORMAT_INIT itag=335` 14 次 == `no seg` 14 次、
   * 缓冲 29.5s → 5.8s → 2.6s 卡顿。撤销后请求不再点名它,当次段得以正常送达。
   *
   * 只清窗口,**不动**该档在 chunk source `prefetchedTiers` 里的记录:本会话不再重试该档,保持
   * 「同一档只报一次、不持续白吃带宽」的原意(该档能否重试需等白名单放行验证后再评估)。
   */
  fun cancelPrefetch(reason: String) {
    val cur = activePrefetchItag() ?: return
    prefetchItag = null
    prefetchUntilMs = 0L
    Log.i(tag, "prefetch canceled: itag$cur 撤销($reason) — 不再与正在播的格式抢响应预算")
  }

  // 2026-10-12(P11-250):原 `partialSegments` 是**这里的实例字段**,已删——见 [ResponseParseState]。
  // headerId 是**单笔响应内**的序号(服务端每笔从 0 重排,并按 0/1/2 小池滑动复用),而字段是
  // fetcher(会话)生命周期的 ⇒ 早停(P11-217/218)掐断响应后残留的段会跨响应存活,被下一笔
  // 「被白名单跳过的格式」的 MEDIA 负载灌进来(真机 2026-10-12:音频段 60 779B 变 2 478 617B
  // → `Skipping atom with length > 2147483647` → Source error → 连续重载)。详见 §53。

  /**
   * 当前选中的音频/视频 FormatId(由 [SabrMediaPeriod] selectTracks→[selectFormat] 设)。
   * 2026-08-31 A:videoFormat 加 @Volatile——[recordFetchGap] 在 fetcher IO 线程读它的 height
   * 判顶档滑行余量,而 selectFormat 在 loader 线程写,跨线程可见。
   */
  private var audioFormat: FormatId? = null
  @Volatile private var videoFormat: FormatId? = null

  /**
   * 2026-08-31(修续播重建窗口饿死):**在途段请求的 itag 集合**(getNextSegment 进入时加、返回/抛错时移除,
   * ConcurrentHashMap.newKeySet 因 loader 线程与 fetcher 并发)。processPart 的广告白名单必须包含它们——
   * 21:01 真机:重建后新选组初始档翻 302(videoFormat 变更),在途旧 chunk(298 seg=336)的响应数据
   * 全被 `skip ad/unrequested` 丢弃 → hasSegment 永假 → 六连重试(含一次 5.4s 慢响应)独占串行 fetcher
   * 8.5s → 新轨 init 排不上队 → 看门狗重载。白名单=当前选中+在途请求,广告防御语义不变(从没被请求
   * 过的 itag 照丢)。
   */
  private val pendingRequestItags: MutableSet<Int> =
    java.util.concurrent.ConcurrentHashMap.newKeySet()

  /** 请求序号(每次 POST 追加 &rn=,AtomicInt 防 A/V 两 loader 并发)。 */
  private val requestNumber = AtomicInteger(0)
  /** 上次请求墙钟(epoch ms,0=首次),算 elapsedWallTimeMs。 */
  private val lastRequestMs = AtomicLong(0L)

  /** 服务端 NextRequestPolicy 回传的 backoff(ms),下次 fetchStreamData 起始 sleep。 */
  @Volatile private var backoffTime: Int? = null
  /** SABR_REDIRECT 给的新 url(写回 session.sabrUrl)。 */
  @Volatile private var redirectUrl: String? = null
  @Volatile private var invalidPo = false
  @Volatile private var fatalError: String? = null
  @Volatile private var reloadPlayerDump: String? = null
  /**
   * alpha.67(对齐 LibreTube status=2 同步刷新):processPart 里 status=2 置位,media() 的 readParts
   * 之后同步重铸 PO token(阻塞 loader 线程 ~1s)。下个请求一定带新 token → status=3 不再出现。
   * 异步(alpha.66 maybeRefreshPoToken)有竞态:刷新晚一拍,请求带旧 token 撞 status=3 → 全量重载。
   */
  @Volatile private var needsPoTokenRefresh = false

  /** selectTracks 时间戳(由 [SabrMediaPeriod] 写,ClientAbrState timeSinceLast* 用)。 */
  @Volatile var lastSeekMs: Long? = null
  @Volatile var lastManualFormatSelectionMs: Long? = null
  @Volatile var lastActionMs: Long? = null

  private val dispatcher = Dispatchers.IO.limitedParallelism(1)

  // ── P11-315:响应读取移出 loader 调用栈 ────────────────────────────────────────────────
  // 现状:getNextSegment 在 loader 线程同步跑完整个读循环,请求段 MEDIA_END 之后还要等
  // margin 后继段,整笔响应结束才把段交还播放器(2026-11-10 4K 真机:请求段 4.2~6.7s 到手,
  // 整笔 9~13.7s,每次多等 3.6~7s → 缓冲见底卡顿)。
  // 这里把读循环放到会话级 [readerScope]:请求段一到 complete handoff,loader 立刻返回;
  // margin 后继段继续在后台读进缓存。服务端「同一会话同一时刻一条流」的语义由 [fetchMutex]
  // + drainJob.join() 保持(下一笔请求仍等上一笔 drain 结束)。
  private val readerScope = CoroutineScope(SupervisorJob() + dispatcher)
  private val fetchMutex = Mutex()
  @Volatile private var drainJob: Job? = null
  /**
   * loader 侧仍保持「同一时刻只有一个 getNextSegment 在跑」——A/V 两路的重试、清表、
   * retainActiveFormats 语义不用重审。它与 [dispatcher] 分开,避免等 handoff 时占住
   * 后台读的通道。
   */
  private val loaderDispatcher = Dispatchers.IO.limitedParallelism(1)

  /** 当前响应的 OkHttp call —— seek/释放时从别的线程 cancel,让阻塞读立刻退出。 */
  @Volatile private var activeCall: okhttp3.Call? = null
  /** 当前 drain 的请求,用于判断新请求是不是同轨的远距离 seek。 */
  @Volatile private var drainRequest: SabrSegmentRequest? = null
  /** 当前 drain 的启动时刻(elapsedRealtime),供「视频饥饿时抢占音频 drain」判断。 */
  @Volatile private var drainStartMs = 0L

  /** MediaSource 释放时取消后台读,避免播放结束后还在读 socket。 */
  fun release() {
    activeCall?.cancel()
    readerScope.cancel()
  }

  // alpha.9X(真实带宽判断机制):媒体3 DefaultBandwidthMeter 从 SabrDataSource 上报的样本波动离谱
  // (2026-08-24 真机 bw= 在 1M↔437M 之间 1000 倍跳变),effectiveBitrate 不可信 → AdaptiveTrackSelection 选档
  // 判定错误。这里直接从实际段下载采集真实吞吐。原实现是「分段采样→最近样本中位数」,但失败/卡死的段
  // 不产生样本 → 断流时刻带宽停留在历史高位,ABR 无降档依据,只能等看门狗整段重载。
  // 改为「滑动窗口累计」:带宽 = 窗口内累计下载量 / 窗口内累计耗时。**失败段也要计时间(下载量=0)**,
  // 卡死那段时间「分子不变、分母一直涨」→ 带宽自动下探,让 ABR 在缓冲耗尽前降档,而非静默丢弃失败。
  // 锁保护跨线程读写(getNextSegment 在 IO 线程、chunk source 在主 loader 线程)。
  private class RealBwSample(val bytes: Long, val timeMs: Long)

  private val realBandwidthLock = Any()
  private val realBwWindow = ArrayDeque<RealBwSample>()
  private var realBwBytes = 0L
  private var realBwTimeMs = 0L
  /** 2026-09-01 重填容量环(每次成功媒体请求一笔,无墙钟衰减),中位数喂升档判据。 */
  private val capacityWindow = ArrayDeque<RealBwSample>()
  // ── P11-320 M2(2026-11-11):会话重建后的首笔样本先暂存,等第二笔一起入账 ────────────────────
  // 重建后的首笔常带 0.5~1.5s TTFB 或服务端慢启动;窗口只有这一笔时 ABR 会在一两秒内直接
  // 720p→480p + 90s 冷却。暂存期间 getRealBitrateEstimate 返回 -1(证据不足),meter 回退
  // seed/last,不会把「证据不足」当「带宽为零」。两个字段都只在 realBandwidthLock 内读写。
  private var acceptedBwSampleCount = 0
  private var pendingStartupBwSample: RealBwSample? = null

  // ── P11-306(2026-11-02 TV 真机):服务端按档位供流(pacing)证据 ──────────────────────────────
  // 病根(§71):播放 1080p 时服务端只按 ~1080p 的节奏供流,est/sus/cap 全被钉在 6~10M,而手切
  // 1440/2160 实测 15~57M ⇒ 测量型闸看不到真管道。逐笔证据不看墙钟均值:只要**请求段每次都提前
  // 到手**(早停)+ 交付内容时长 ≥ 实际耗时,就说明「供给是被我们的请求窗口限住的,不是链路」。
  // 仅解除 P11-300-A 对试探的否决,不动容量闸/超容量闸/顶档不试探。
  private class PacingSample(
    val itag: Int,
    val wallMs: Long,
    val elapsedMs: Long,
    val mediaMs: Long,
    val satisfied: Boolean,
    val failed: Boolean,
  )

  private val pacingLock = Any()
  private val pacingSamples = ArrayDeque<PacingSample>()
  // 当前响应作用域:请求在 dispatcher 上串行,processPart/fetchStreamData 同线程 ⇒ 普通字段即可。
  private var respPacingItag: Int = 0
  private var respPacingSeg: Long = -1L
  private var respPacingMediaMs: Long = 0L
  private var respPacingRequestedDelivered: Boolean = false

  // 2026-08-30(实测消耗码率,升降档门槛换地基):声明码率在高码率源上虚高约 2×(真机 302 声明 11.25M
  // 实测 6.3M、303 声明 22.26M 实测 ~11.5M),声明×est 双失真让乘数门槛(1.25/1.1)连续两轮卡在临界。
  // 这里从 MEDIA_END 挂账(itag → bytes + 已计段数),实测消耗码率 = bytes×8000 / 段数×平均段时长
  // (INIT metadata duration/endSegmentNumber)。只按单调 seq 增量记账(重传旧段不重复计入);
  // <MEASURED_MIN_SEGS 段时证据不足返回 -1,调用方回退声明值,起播首 ~3 段维持旧行为。
  private class MeasuredTrack {
    var bytes = 0L
    var segs = 0L
    var maxCountedSeq = -1L
  }

  private val measuredLock = Any()
  private val measuredTracks = mutableMapOf<Int, MeasuredTrack>()
  /** P11-85 诊断:tf dt 探针每 itag 只打一次的日志去重集合。 */
  private val tfdtProbeLogged = mutableSetOf<Int>()

  // alpha.9Z(升档用「持续带宽」):滑动窗口只计传输活跃耗时,重填缓冲期间背靠背突发会把 est 冲到
  // 40-70M(2026-08-27 真机:一笔 74Mbps 突发把 est 从 16M 抬到 40M,恰好过 4K 门槛 → 升完必卡——
  // 服务端 pacing 把长期有效供给压回 16-20M)。持续带宽 = 过去 60s 墙钟内成功交付的媒体字节 / 墙钟
  // 时长(固定分母,空闲/pacing 全摊入),专供升档判定「这条管子长期扛不扛得住」;降档仍用滑动窗口
  // est(反应快)。
  // ── P11-258(2026-10-15):样本必须带**区间**而不只是记录时刻 ──────────────────────────────────
  // 病根(§56.9-B / §57.2):旧版把字节样本按「结束时刻」、空窗样本也按「记录时刻」各自滚出 60s 窗口,
  // 而空窗样本记的是 `[上次响应结束 → 本次请求发出]` 那段、记录时刻却是**本次请求完成**的时刻 ⇒
  // **它覆盖的空闲区间整体落在分母窗口起点之前**,于是「减掉了不在分母里的时间」。
  // 真机 `logs_live_20261014_212516.log` 21:16:07 实证:`sus=127204K` 而同一窗口字节÷墙钟只有
  // **38.4 Mbps**(逐笔在途 31~38M)—— 反推分母 17.9s,少掉的 41.4s 正是那笔 `raw=41189ms` 空窗,
  // 而它整体在窗口起点(21:15:07.8)之前。⇒ 38 Mbps 的管子上报 127 Mbps。
  // 不变量(修后):分子里每个字节都在 `[spanStart, now]` 内产生,分母里被扣的每一秒也都是该区间内
  // 无在途请求的秒。详见 docs §57。
  private class SustainedSample(val startWallMs: Long, val endWallMs: Long, val bytes: Long)
  private val sustainedSamples = ArrayDeque<SustainedSample>()
  private var sustainedBytes = 0L

  // 需求驱动空闲扣减(2026-08-30,sustained 分母修正):sustained 分母原为全墙钟跨度,满缓冲停闸的空窗(需求
  // 所致,管道容量与它无关)也摊进去 → pinned 低档时 sustained≈当前档消耗(定点死锁),永不满足高
  // 一档门槛。这里与 active est 的 gap 滑行量扣减同口径:满缓冲停闸部分不计入持续分母;真供给中断
  // (runway 小、滑行扣不掉)仍留在分母里,315 防卡意图不变。
  /** 需求驱动空闲的**区间**(P11-258):滑行段位于请求间隔的尾部 ⇒ `endWallMs` = 本次请求发出的墙钟,
   *  `startWallMs = endWallMs − ms`。扣减时按区间求交,只扣与分母窗口重叠的那部分(见 [getSustainedBitrateEstimate])。 */
  private class SustainedGapSample(val startWallMs: Long, val endWallMs: Long, val ms: Long)
  private val sustainedGapSamples = ArrayDeque<SustainedGapSample>()

  private fun addSustainedSample(bytes: Long, elapsedMs: Long) {
    val now = System.currentTimeMillis()
    synchronized(realBandwidthLock) {
      // start = 本次请求发出时刻(≈ now − 在途时长):这一笔字节是在 [start, now] 内交付的,
      // 窗口按 **start** 滚动,分母才不会短算掉最老样本自己的在途时长(P11-258)。
      sustainedSamples.addLast(SustainedSample(now - elapsedMs, now, bytes))
      sustainedBytes += bytes
      while (sustainedSamples.size > 1 && now - sustainedSamples.first().startWallMs > SUSTAINED_WINDOW_MS) {
        sustainedBytes -= sustainedSamples.removeFirst().bytes
      }
    }
  }

  private fun addSustainedGapSample(ms: Long, idleEndWallMs: Long) {
    if (ms <= 0L) return
    val now = System.currentTimeMillis()
    synchronized(realBandwidthLock) {
      sustainedGapSamples.addLast(SustainedGapSample(idleEndWallMs - ms, idleEndWallMs, ms))
      // 按**区间结束**滚出:结束时刻早于窗口起点的空窗不可能与窗口有交集,留着也只会白算。
      while (sustainedGapSamples.size > 1 && now - sustainedGapSamples.first().endWallMs > SUSTAINED_WINDOW_MS) {
        sustainedGapSamples.removeFirst()
      }
    }
  }

  /** 与 `[spanStartMs, nowMs]` 有交集的空闲量(逐条求交;各空窗区间互不相交)。调用方须持 [realBandwidthLock]。 */
  private fun idleInsideWindowLocked(spanStartMs: Long, nowMs: Long): Long {
    var sum = 0L
    for (g in sustainedGapSamples) {
      val from = maxOf(g.startWallMs, spanStartMs)
      val to = minOf(g.endWallMs, nowMs)
      if (to > from) sum += to - from
    }
    return sum
  }

  // alpha.9Z(gap 计时归总到带宽):样本分母原先只计「传输活跃耗时」,fetch 与 fetch 之间的空窗一律不计。
  // 2026-08-27 真机实证:GC 风暴把 loader 线程卡死 8s,期间管道交付速率=0,但 fetch 根本没发起——连
  // 失败样本都不产生,est 钉在传输期高位(83M),ABR 永不降档,只能等看门狗整段重载。改为:每次发 POST
  // 前算 gap=本次开始−上次 fetch 结束,超出「缓冲可滑行量(runway − 安全余量)」的部分作为 bytes=0 样本
  // 计入窗口;满缓冲主动停闸期间缓冲从高位滑行的时间被扣掉,不误杀正常 prefetch。seek/手动选档后的
  // gap 是操作开销非供给问题,跳过。runway 由视频 chunk source 每次 getNextChunk 喂(noteBufferedAheadMs),
  // 在上次 fetch 结束时快照(gap 开始时刻的缓冲水位)。
  @Volatile private var lastFetchEndMs = 0L
  // alpha.9Z 修正(2026-08-27 真机):lastFetchEndMs 必须用墙钟(System.currentTimeMillis)——
  // lastSeekMs/lastManualFormatSelectionMs 都是 epoch 值(Instant.now/System.currentTimeMillis),
  // 若用 elapsedRealtime(开机时长 ~1e6)比较,(prevSeekMs > prevFetchEndMs) 恒真 → gap 永远被判成
  // seek 后开销跳过,带宽计整场 0 条 gap 样本,升档后 est 钉突发速率 → 卡死→重载→爬档→再卡死死循环。
  // r1660 实证:4K pinned 60s 缓冲 16s→5.4s 一条 gap 都没记。
  @Volatile private var bufferedAheadNoteMs = -1L
  @Volatile private var bufferedAheadMsAtLastFetch = -1L

  // ── P11-301(2026-10-28 真机):会话质量判定 ──────────────────────────────────────────────────
  // 真机 2026-10-28 00:17:旧会话 peak 30Mbps → 18/13 → 18s/23s 两笔零交付超时 → 6Mbps,缓冲漏光重载;
  // 手切新会话 44–60Mbps。历史(10-25 20:50–21:02)又证明链路整体坏时重建无效、会变重载风暴。
  // 判定 = 「有峰值证据 + 最近两笔相对峰值塌陷 + 零交付超时 ≥2 + 缓冲在下漏 + 会话龄 >20s」;
  // 动作 = 整场重建(带续播);护栏 = SabrAbrMemory(冷却 3min / 重建后仍慢标 link-bad 10min)。
  private val sessionStartWallMs = System.currentTimeMillis()
  @Volatile private var sessionPeakBps = 0L
  @Volatile private var sessionTimeoutCount = 0
  private val recentSessionBps = ArrayDeque<Long>()

  /** P11-308:连续「缓冲见底」探针次数(缓冲回到 >1s 时清零)。 */
  private var lowBufferProbeStreak = 0
  /** P11-388:连续零字节判死的取证日志(每段连续串一次;拿到媒体后复位)。 */
  @Volatile private var consecutiveZeroReplyLogged = false
  private var postRebuildSamples = 0
  private var postRebuildBpsSum = 0L
  @Volatile private var sessionRebuildMarked = false

  /**
   * P11-173:本会话是否已交付过**真实媒体段**(≥ [REAL_BW_MIN_BYTES])。
   * 饥饿快切([SabrStarvingCallTimeoutMs])只在此之后生效 —— 起播时水位必然是 0,若不排除会把
   * bootstrap 首包上限砍半(真机 2026-09-23 实证,见 [fetchStreamData] 内注释)。
   */
  @Volatile private var deliveredRealMedia = false

  // ── P11-284(首包稳定性)────────────────────────────────────────────────────────────────────
  // 真机 alpha.4 手机场(`logs_live_20261027_011218.log` 01:07:52):新会话第一发视频请求
  // `timeout (fail=18003ms)` 零字节,重试 1.36s 就成功(3Mbps) —— 典型的服务端慢启动(P11-160:
  // 首笔成功总耗时 3.5~7.2s,零字节停顿都 ≥16.5s)。但那 18s 失败样本进了 active est 窗口,est 被
  // 砸到 223K ⇒ 01:08:12 `downgrade 480p → 144p` + `480p excluded 90s`,而随后几笔实测 2~8Mbps。
  // 判据(用户口径「1 要判的是首包稳定」):**首段真正交付前的第一次视频请求失败按慢启动处理,
  // 不计入 active est 窗口**;第二发及以后、或已交付过首段后的失败照常记账(真挂死仍会降档)。
  private val sessionVideoItags: Set<Int> = session.videoFormats.mapTo(HashSet()) { it.itag }
  /** 本会话是否已交付过**视频**真实段(≥ [REAL_BW_MIN_BYTES])。 */
  @Volatile private var firstVideoPacketDelivered = false
  /** 首段交付前的视频请求失败次数(第一次豁免,第二次起入账)。 */
  @Volatile private var preDeliveryVideoFailures = 0

  // ── P11-286(保留最后实际交付档)────────────────────────────────────────────────────────────
  // 真机 alpha.5 09:55:12.731:`cleanup dropped formats=[244] (video=303)` —— 把播放器仍在渲染的
  // 480p 源清掉(`playerState` 到 09:55:27 还是 videoFmt=244)⇒ 13s/19.8s 两次 BUFFERING。
  // `retainActiveFormats` 此前只保 ABR 选中档/pending/prefetch/graceSource,而播放器的实际轨道
  // 可能还没跟上 ABR。这里单独记「最后真正交付过视频 media 的档」,新档交付前一直保它。
  @Volatile private var lastDeliveredVideoItag: Int = -1

  /** 由视频 [DefaultSabrChunkSource] 每次 getNextChunk 喂:播放位置前方缓冲水位(ms)。仅视频轨喂(音频轨缓冲远超需求,会污染滑行量判定)。 */
  fun noteBufferedAheadMs(ms: Long) {
    bufferedAheadNoteMs = ms
    // P11-302:缓冲趋势喂给续拉门槛控制器(缓冲在掉 ⇒ 不空转,详 SabrAbrMemory.readAheadMinBufferUs)。
    SabrAbrMemory.noteBufferedAhead(ms)
  }

  /**
   * P11-225:**当前选中视频档的高度**——由视频 [DefaultSabrChunkSource] 每次 getNextChunk 喂。
   * 用途:[streamMargin] 按档位决定"一笔搬几段"。
   */
  @Volatile private var selectedVideoHeight = 0

  /** P11-232:当前选中视频档的 itag(-1/0 = 未知)—— [marginFor] 用它区分"视频档"与"音频/非选中档"。 */
  @Volatile private var selectedVideoItagNote = 0

  fun noteSelectedVideoHeight(height: Int) {
    selectedVideoHeight = height
  }

  /** P11-232:当前选中视频档的 itag(见 [marginFor])。 */
  fun noteSelectedVideoItag(itag: Int) {
    selectedVideoItagNote = itag
  }

  /**
   * 2026-09-20(材料会话的**位置锚**,见 fetchStreamData):由视频 [DefaultSabrChunkSource] 每次
   * getNextChunk 喂当前播放位置(ms)。
   *
   * 为什么需要:材料会话的 rn=0 是 init 请求,它自己的 `playerTimeMs` 按定义是 0,而材料那份 CAS 也是
   * `playerTimeMs=0` ⇒ 两边都说「我在 0」⇒ **服务端从 seg 0 起推**。续播到 402s 时我们要的是那附近,
   * 于是请求段与推送游标对不上 → `no seg` 6 连 → evict(r2017 真机:`MEDIA_END seq=0..4` 全是片子开头)。
   * 用真实播放位置替代那个 0,让服务端游标落在正确位置。仅材料会话生效。
   */
  @Volatile private var playbackPositionNoteMs = -1L

  fun notePlaybackPositionMs(ms: Long) {
    playbackPositionNoteMs = ms
  }

  /**
   * P11-215:**本次播放的续播位置**(ms,由 [SabrMediaPeriod.prepare] 的 `positionUs` 种入;
   * 未种过 = -1)。用途见 [fetchStreamData] 的位置锚 —— 会话的**第一个**请求(init/bootstrap)
   * 早于任何 `getNextChunk`,那时 [playbackPositionNoteMs] 还是 0(seek 未落定)⇒ 必须靠这个已知输入兜底。
   *
   * **用一次即失效**:只服务"会话首包",之后的 init(会话内换档)一律用实时播放头 [playbackPositionNoteMs]
   * —— 否则用户中途 seek 回开头后,一次换档的 init 会被锚到很久以前的续播点(反而更糟)。
   */
  @Volatile private var sessionStartPositionMs = -1L

  /**
   * **只接受正值**:0 或负值意味着"来源不知道续播点"(例如 media3 在 seek 落定前调 `prepare(positionUs=0)`,
   * 或本次就是从 0 开播),此时**不得覆盖**已知值 —— 否则又会退回"锚被 0 冲掉"的老坑。
   */
  fun noteSessionStartPositionMs(ms: Long) {
    if (ms > 0L) sessionStartPositionMs = ms
  }

  // ── P11-305(2026-11-01 TV 真机):在途视频段进度 —— 供 stall 看门狗判「慢滴是否快落地」──────────
  // 背景(见 docs §70):慢滴期间 loader 阻塞在 `SabrDataSource.open`,ABR 只在 `getNextChunk` 评估,
  // 8s stall 看门狗会先整场重载;而历史日志里 7/7 这类慢滴段都在 stall 后 ≤9s 落地 ⇒
  // 让路最多 12s 比整场重载(10~22s 黑屏)划算。
  @Volatile private var inFlightStartMs = 0L
  @Volatile private var inFlightReadBytes = 0L
  @Volatile private var inFlightLastByteMs = 0L
  /** P11-321:首个正文字节到达的墙钟 —— ETA 速率按「首字节→现在」算,不再把 TTFB 计进分母。 */
  @Volatile private var inFlightFirstByteMs = 0L
  /** 本笔响应里**第一个**非 init 视频段的 contentLength(请求段本身的字节数)。 */
  @Volatile private var inFlightVideoExpectedBytes = 0L
  /** 最近一笔请求结束的墙钟(用于「刚落地」2s 宽限,避免落地瞬间被看门狗判死)。 */
  @Volatile private var inFlightEndMs = 0L
  // ── P11-326(2026-11-14 TV 真机):局部断流证据 —— 供 ABR 在挂死期间主动降档 ──────────────
  // 背景(docs §76):ABR 只在 getNextChunk 评估,大段挂死时整个饥饿窗口零评估,只能等 8s 看门狗
  // 整场重载。Media3 的 reevaluateBuffer 在挂死期间仍会调 shouldCancelChunkLoad —— 但那里读不到
  // 「这笔请求到底还供不供得上」,故由 fetcher 暴露:首字节后静默时长、在途实测交付速率、
  // 以及最近一次「中途断流」的墙钟(升档稳定闸用)。
  /** 本笔在途请求**首字节后**观察到的最长静默(ms);ttfb 不计入(那是延迟不是中途断流)。 */
  @Volatile private var inFlightMaxSilenceMs = 0L
  /** 最近一笔在途请求的实测交付速率(bytes / 首字节→现在);请求结束后保留,供取消后的评估读。 */
  @Volatile private var lastInFlightDeliveryBps = -1L
  /** 最近一次「局部断流」的墙钟(0 = 从未发生):中途静默 ≥ [SUPPLY_GAP_SILENCE_MS] 或请求失败/超时。 */
  @Volatile private var lastSupplyGapWallMs = 0L
  /**
   * P11-330:本笔在途请求**本身**是不是视频请求(req.formatItag ∈ sessionVideoItags)。
   *
   * 音频请求的响应里常会**顺带推视频段**(SABR 服务端 pushed),旧口径用「响应里出现过视频
   * MEDIA_HEADER」判视频请求 ⇒ 音频请求被当成视频请求,音频静默 3s 就把**视频档位**降了。
   * 真机 dev.r2328 21:33:21:在途是 `itag=139`(音频),silence=3001ms/elapsed=3495ms,
   * 结果 720p 被 P11-321 用音频的 350K 选出 240p。
   */
  @Volatile private var inFlightRequestIsVideo = false

  private fun noteInFlightStart() {
    inFlightStartMs = SystemClock.elapsedRealtime()
    inFlightReadBytes = 0L
    inFlightLastByteMs = 0L
    inFlightFirstByteMs = 0L
    inFlightMaxSilenceMs = 0L
    lastInFlightDeliveryBps = -1L
    inFlightVideoExpectedBytes = 0L
    inFlightEndMs = 0L
  }

  private fun noteInFlightEnd() {
    val now = SystemClock.elapsedRealtime()
    // P11-326:保留「本笔实测交付速率」——取消在途段后的下一次 ABR 评估读它(此时 inFlightStartMs
    // 已清 0,实时 getter 会返回 -1)。速率按「首字节→请求结束」算,与 ETA 同口径。
    val firstByte = inFlightFirstByteMs
    // P11-330:只记视频请求的交付速率 / 断流 —— 音频请求的响应体常夹杂推送的视频段,不能拿来
    // 当「视频档位的供给」证据(真机 21:33:21 就是这样把 720p 降到 240p)。
    if (inFlightRequestIsVideo && firstByte > 0L && inFlightReadBytes > 0L) {
      val span = now - firstByte
      if (span > 0L) lastInFlightDeliveryBps = inFlightReadBytes * 8000L / span
    }
    // 中途静默 ≥ 阈值 = 一次局部断流(供升档稳定闸否决;满缓冲主动停拉不经过本路径,不会误记)。
    // 末尾这段静默没有后续 read,不会进 noteInFlightProgress ⇒ 在这里用「结束时刻−最后字节」补算。
    val lastByte = inFlightLastByteMs
    val trailingSilence = if (lastByte > 0L) (now - lastByte).coerceAtLeast(0L) else 0L
    if (inFlightRequestIsVideo && firstByte > 0L &&
      maxOf(inFlightMaxSilenceMs, trailingSilence) >= SUPPLY_GAP_SILENCE_MS
    ) {
      lastSupplyGapWallMs = System.currentTimeMillis()
    }
    inFlightEndMs = now
    inFlightStartMs = 0L
  }

  private fun noteInFlightProgress(readBytes: Long) {
    val now = SystemClock.elapsedRealtime()
    val lastByte = inFlightLastByteMs
    if (lastByte > 0L) {
      val silence = now - lastByte
      if (silence > inFlightMaxSilenceMs) inFlightMaxSilenceMs = silence
    }
    if (inFlightFirstByteMs <= 0L) inFlightFirstByteMs = now
    inFlightReadBytes = readBytes
    inFlightLastByteMs = now
  }

  /**
   * P11-328:累加本笔响应里**每个**非 init 视频段的 contentLen(原实现只记第一个)。
   *
   * `getInFlightVideoEtaMs()` 的语义是「还差多久读完本笔请求的目标字节」。早停目标是
   * 「请求段 + 后继段」(`streamNeedSatisfied` 要求 `want+1`),只记第一个会让请求段一到手就
   * `expected <= read` ⇒ ETA=0 ⇒ P11-305 让路误判「段快落地」,而后继段可能还要几十秒
   * (真机 2026-11-14 20:16:请求段 5MB 6s 到手,后继段 7.26MB 把单发槽占到 32.6s)。
   * 累加后 ETA 覆盖所有已宣告的段,后继段在途时不再归零。
   */
  private fun noteInFlightVideoSegment(itag: Int, contentLen: Long) {
    if (itag in sessionVideoItags && contentLen > 0L) {
      inFlightVideoExpectedBytes += contentLen
    }
  }

  /**
   * P11-305:在途视频请求还差多久落地(ms)。
   * -1 = 没有在途视频请求 / 证据不足(无字节、静默 >[IN_FLIGHT_ETA_MAX_SILENCE_MS] 等);
   * 0  = 请求段已到手,或请求刚结束 ≤[IN_FLIGHT_ETA_END_GRACE_MS](视为即将落地)。
   */
  fun getInFlightVideoEtaMs(): Long {
    // P11-330:音频请求(即使响应里顺带推了视频段)不参与视频 ETA。
    if (!inFlightRequestIsVideo) return -1L
    val now = SystemClock.elapsedRealtime()
    val start = inFlightStartMs
    if (start <= 0L) {
      val end = inFlightEndMs
      return if (end > 0L && now - end <= IN_FLIGHT_ETA_END_GRACE_MS) 0L else -1L
    }
    val elapsed = now - start
    if (elapsed < IN_FLIGHT_ETA_MIN_ELAPSED_MS) return -1L
    val lastByte = inFlightLastByteMs
    if (lastByte <= 0L || now - lastByte > IN_FLIGHT_ETA_MAX_SILENCE_MS) return -1L
    val read = inFlightReadBytes
    if (read < IN_FLIGHT_ETA_MIN_BYTES) return -1L
    val expected = inFlightVideoExpectedBytes
    // 本笔响应里还没出现视频段的 MEDIA_HEADER ⇒ 没有「视频段快落地」的证据(纯音频请求也算 -1)。
    if (expected <= 0L) return -1L
    if (expected <= read) return 0L
    // P11-321:速率分母改「首字节→现在」。旧口径从请求发出算,TTFB 1~4s 会把速率算低,
    // 21:19:17 真机在途 3.6s、已读 3.19/4.18MB(bwNow=4122K,ETA≈1s)却因 5s 门槛返回 -1。
    val rateElapsed = inFlightFirstByteMs.takeIf { it > 0L }?.let { now - it } ?: elapsed
    if (rateElapsed <= 0L) return -1L
    val rateBps = read * 8000L / rateElapsed
    if (rateBps <= 0L) return -1L
    return (expected - read) * 8000L / rateBps
  }

  /**
   * P11-326:在途视频请求**首字节后**的静默时长(ms)。-1 = 无在途/尚未收到首字节。
   * 与 [getInFlightVideoEtaMs] 互补:静默 > 3s 时 ETA 返回 -1(无速率证据),本值仍能量出「硬挂死」。
   */
  fun getInFlightVideoSilenceMs(): Long {
    val lastByte = inFlightLastByteMs
    if (inFlightStartMs <= 0L || inFlightFirstByteMs <= 0L || lastByte <= 0L) return -1L
    // 只认视频请求:音频挂死不该触发视频降档(本 fetcher 串行,同一时刻只有一笔在途)。
    // P11-330:必须看「请求本身」而非响应里有没有视频段头 —— 音频请求的响应常顺带推视频段。
    if (!inFlightRequestIsVideo) return -1L
    return (SystemClock.elapsedRealtime() - lastByte).coerceAtLeast(0L)
  }

  /**
   * P11-329:在途**视频**请求已持续多久(ms);-1 = 无在途/尚未出现视频段头。
   * ABR 用它给「强制降档」加最小观察窗口:请求刚发出 1~2s 时 TCP 还在慢启动,
   * 拿这段速率算 ETA 会严重高估(真机 dev.r2326:请求开始 1.6s 就判 ETA=29~77s →
   * 1440p/2160p 被误降到 480p,随后又爬回来)。
   */
  fun getInFlightVideoElapsedMs(): Long {
    val start = inFlightStartMs
    if (start <= 0L || !inFlightRequestIsVideo) return -1L
    return (SystemClock.elapsedRealtime() - start).coerceAtLeast(0L)
  }

  /**
   * P11-326:在途请求的实时交付速率(bps,首字节→现在);无在途时返回**最近一笔**的实测速率。
   * 用途:ABR 被强制取消后立即做降档决策——那刻实时窗口已关闭,不能用断流前的旧 est。
   */
  fun getInFlightVideoDeliveryBps(): Long {
    if (!inFlightRequestIsVideo) return -1L
    val start = inFlightStartMs
    if (start <= 0L) return lastInFlightDeliveryBps
    val firstByte = inFlightFirstByteMs
    if (firstByte <= 0L || inFlightReadBytes <= 0L) return -1L
    val span = SystemClock.elapsedRealtime() - firstByte
    if (span <= 0L) return -1L
    return inFlightReadBytes * 8000L / span
  }

  /**
   * P11-385:在途视频请求**本笔响应已宣告的媒体总字节**(所有非 init 视频段的 contentLen 之和)。
   * -1 = 无在途视频请求 / 尚未出现视频段头。与 [getInFlightVideoReadBytes] 一起给 ABR 算进度,
   * 用于「大段在途前几秒的速率不可信」的观察窗口延长(见 docs §85)。
   */
  fun getInFlightVideoExpectedBytes(): Long {
    if (!inFlightRequestIsVideo || inFlightStartMs <= 0L) return -1L
    val expected = inFlightVideoExpectedBytes
    return if (expected > 0L) expected else -1L
  }

  /** P11-385:在途视频请求**已读字节**(含服务端顺推的其他格式,与 ETA 同口径)。-1 = 无在途。 */
  fun getInFlightVideoReadBytes(): Long {
    if (!inFlightRequestIsVideo || inFlightStartMs <= 0L) return -1L
    return inFlightReadBytes
  }

  /**
   * P11-326:最近一次「局部断流」的墙钟(ms);0 = 从未发生。
   * 只记**在途中途**断流(首字节后静默 ≥ [SUPPLY_GAP_SILENCE_MS])与请求失败/超时——
   * 满缓冲主动停拉、服务端 NEXT_REQUEST_POLICY 睡眠都不经过这些路径,不会误记。
   */
  fun getLastSupplyGapWallMs(): Long = lastSupplyGapWallMs

  /**
   * 2026-08-31 A(顶档 sustained 分母收紧):当前视频档是否顶档(≥2160)——顶档在位时 [recordFetchGap]
   * 的 sustained 滑行扣减改用 20s 余量(见 TOP_TIER_GAP_RUNWAY_RESERVE_MS)。4K 的 SABR pacing 下
   * 请求间隔多为 fetcher 串行排队等待(23:24 真机:水位 16.4s 下 14.2s 间隔),旧 10s 余量把它扣成
   * 「合法滑行」→ sus 全看不见死亡行军(有效 ~16M vs 声明 26.6M,sus 反而读 30M+),冷却一到期 4K
   * 准入闸就被低档突发样本「合法通过」。20s 与 ABR 顶档水位急救阈值(HeightAware B1)同值同语义:
   * 水位 <20s 期间的间隔全额留在持续分母 → sus 塌到有效供给,顶档重准入被真证据挡住。
   * **只收 sustained,不收活跃 est**:est 侧若同步加严,千兆管道 4K 满缓冲滑行期(loader 停拉期间
   * 缓冲 48s→10s,每周期 ~10s 空档)也会被打成 0 供给样本 → 好管道的 4K 被误踢。est 保持突发口径,
   * 死亡行军的退出由 B1 水位急救(确定性,拉 180s 冷却)兜底,A 只负责「失败证据进 sus,防快速重进」。
   */
  private fun isTopTierVideoSelected(): Boolean =
    (videoFormat?.height ?: 0) >= TOP_TIER_GAP_RESERVE_MIN_HEIGHT

  /**
   * 记录上次 fetch 结束到本次发起之间的被迫空转。只有超出「滑行量」的部分算供给损失,计 bytes=0 样本
   * (窗口带宽下探);满缓冲滑行部分不惩罚。在每次 media() 发请求前调用。
   *
   * 2026-09-20(**服务端 backoff 睡眠剔除**):`NEXT_REQUEST_POLICY` 要求我们等的那段(上限
   * [MAX_BACKOFF_SLEEP_MS])发生在 [fetchStreamData] 开头,fetchStartMs 在它之后才取 → 全额落进
   * rawGapMs。但那是**服务端叫停**,不是链路供给不足也不需求驱动空闲——计进零供给样本等于自己拽低
   * est。真机 13:58:11 / 13:58:15 各 2010ms / 2015ms(coast=0,因为 runway 4305/172 < 10s 余量),
   * est 23752K→17926K→13836K。修:由 [serverBackoffSleepMs] 原样扣除后再算 coast/counted/sustained,
   * 扣除量既不计 0 供给样本、也不作需求空闲扣减(两边都不偏袒);日志保留 raw 与 backoff 供取证。
   */
  private fun recordFetchGap(
    prevFetchEndMs: Long,
    prevSeekMs: Long?,
    prevManualMs: Long?,
    runwayMs: Long,
    fetchStartMs: Long,
    serverBackoffSleepMs: Long = 0L,
  ) {
    if (prevFetchEndMs == 0L) return
    val rawGapMs = fetchStartMs - prevFetchEndMs
    if (rawGapMs <= 0L) return
    // 服务端要求的 backoff 睡眠 = 操作开销,从 gap 里原样剔除(coerce 防时钟跳变导致的负值)。
    val backoffMs = serverBackoffSleepMs.coerceIn(0L, rawGapMs)
    val gapMs = rawGapMs - backoffMs
    if (gapMs <= 0L) return
    val demandIdleMs: Long
    if ((prevSeekMs ?: 0L) > prevFetchEndMs || (prevManualMs ?: 0L) > prevFetchEndMs) {
      // seek/手动选档后的 gap 是操作开销非供给问题:不计 active est,也不计入持续带宽分母。
      demandIdleMs = gapMs
      // P11-151(a):同时把「刚发生过操作事件」告诉 ABR —— 紧随其后的降档不按「供给不足」惩罚
      // (否则一次 seek 就把源档锁 90~180 秒,画面钉在最低档;22:00:09 真机实证)。
      SabrAbrMemory.noteOperationEvent()
    } else {
      // 2026-08-30:runway 负值 = 快照滞后(1263-1265 真机 runway=-65),拿不到可靠滑行量 → 证据不足,
      // 全额当需求空闲处理:不惩罚 est(不计 0 供给样本),空窗照常进 sustained 分母扣除。
      val coastMs = if (runwayMs < 0L) gapMs
        else (runwayMs - BW_GAP_RUNWAY_RESERVE_MS).coerceAtLeast(0L)
      // ── P11-167:超长 gap **不是供给不足**,不许当零供给样本入账 ─────────────────────────────
      // 真机 `logs_live_20260921_214100.log`:用户**手动暂停**了 113 秒,于是
      //   `bw gap counted: 30000ms (raw=113358ms backoff=0ms coast=38366ms runway=48366)`
      // 即 `addRealBwSample(0L, 30_000L)` 往 active 窗口塞了一个「0 字节 / 30 秒」样本 ⇒ est 塌到 ≈0
      // ⇒ 紧接着 `downgrade 1440p → 144p: est=0K sus=-1 bufS=8s` **砸到最低档**,而且之后的请求都是
      // 144p 小段(59~132KB,多被 [REAL_BW_MIN_BYTES] 过滤)、est 长时间爬不回(1.1~1.7Mbps),就
      // 「卡在 144p」。**供给不足时 loader 会立刻再要下一笔**(gap 量级≈秒级),113 秒只可能是
      // 用户暂停/后台/切页 ⇒ 一律按需求空闲处理(不计 active est),并留一行日志与「供给停顿」区分。
      val countedMs = if (gapMs > BW_GAP_IGNORE_MS) {
        Log.i(
          tag,
          "bw gap ignored: raw=${rawGapMs}ms(> ${BW_GAP_IGNORE_MS}ms)→ 按需求空闲处理(用户暂停/后台)," +
            "不计 active est(否则 est 会被拽到 0 ⇒ 砸最低档)",
        )
        0L
      } else {
        (gapMs - coastMs).coerceIn(0L, BW_GAP_MAX_MS)
      }
      if (countedMs >= BW_GAP_MIN_MS) {
        // ── P11-221(用户口径):**空窗不再入 est** ────────────────────────────────────────────
        // 「两次请求之间不会产生新流量」——那段窗口里**没有在途请求**,它给不出任何链路证据;
        // 而旧口径把它按 `bytes=0` 注入 est(alpha.9Z 为"GC 卡死"加的补救),副作用是每次
        // **满缓冲停拉 / 降档后停拉**都被当成一次低带宽事件(P11-197 记过 `bufAhead≈9992~9994`
        // 那种踩点)。改为只记日志、不入账:见 [BW_GAP_FEED_EST]。
        if (BW_GAP_FEED_EST) addRealBwSample(0L, countedMs)
        Log.i(
          tag,
          "bw gap counted: ${countedMs}ms (raw=${rawGapMs}ms backoff=${backoffMs}ms " +
            "coast=${coastMs}ms runway=$runwayMs)" + if (BW_GAP_FEED_EST) "" else " [P11-221 不入 est]",
        )
      }
      // 需求驱动空闲扣减(2026-08-30):滑行部分(满缓冲主动停闸)= 需求驱动的管道空闲 → 记入持续分母扣除量。
      // 2026-08-31 A:顶档在位时持续分母的滑行扣减改用 20s 余量(见 isTopTierVideoSelected)——est 口径
      // 不变,只让 4K pacing 排队等待进 sus 分母。
      val sustainedCoastMs = if (runwayMs < 0L || gapMs > BW_GAP_IGNORE_MS) gapMs
        else if (isTopTierVideoSelected()) (runwayMs - TOP_TIER_GAP_RUNWAY_RESERVE_MS).coerceAtLeast(0L)
        else coastMs
      val countedForSustainedMs = (gapMs - sustainedCoastMs).coerceIn(0L, BW_GAP_MAX_MS)
      demandIdleMs = (gapMs - countedForSustainedMs).coerceAtLeast(0L)
    }
    // P11-258:空闲区间按「滑行段在请求间隔尾部」归集 —— 它的结束时刻就是本次请求发出的墙钟(fetchStartMs)。
    addSustainedGapSample(demandIdleMs, fetchStartMs)
  }

  /** P11-320 M2:首笔样本仍在暂存 ⇒ 会话处于「启动带宽未定」状态。 */
  fun isBandwidthStartupProvisional(): Boolean = synchronized(realBandwidthLock) {
    pendingStartupBwSample != null
  }

  /**
   * 记录一次真实段下载样本(fetchStreamData 成功时调用)。
   *
   * P11-320 M1(2026-11-11):分母用**正文时间**(首字节→末字节),不是整笔请求耗时。
   * 真机 r2309 的 244 笔成功请求里,整笔口径把 TTFB 算进带宽:<1MB 响应的 bodyRate
   * 中位数是总耗时的 **2.73 倍**(65% ≥2 倍),而 ≥1MB 只有 1.29 倍。重建后的首笔
   * 小响应因此把 est 从 9Mbps 压到 1.5~2.5Mbps,直接触发 720p→480p。
   * TTFB 是延迟证据,已经由 [noteRoundTrip] 和静默超时通道负责,不该重复算进带宽。
   *
   * 同时:**小于 [REAL_BW_MIN_BYTES] 的响应一律不进带宽账**。init / 纯音频段不代表
   * 链路容量;旧实现把「慢小响应」也入账(4KB init 耗时 2s ⇒ 极低样本),是重建后
   * est 被砸穿的第二个来源。真实供给中断由失败样本([recordRealBandwidthFailure])
   * 和静默超时负责。
   *
   * P11-320 M2:会话**第一笔**样本先暂存,等第二笔一起入账(见上文字段注释)。
   */
  fun recordRealBandwidthSample(bytes: Long, bodyMs: Long) {
    if (bodyMs <= 0L) return
    if (bytes < REAL_BW_MIN_BYTES) return
    synchronized(realBandwidthLock) {
      if (acceptedBwSampleCount == 0) {
        pendingStartupBwSample = RealBwSample(bytes, bodyMs)
        acceptedBwSampleCount = 1
        Log.i(
          tag,
          "bw startup sample held (M2): ${bytes}B/${bodyMs}ms → 等第二笔一起入账",
        )
        return
      }
      pendingStartupBwSample?.let { held ->
        addRealBwSample(held.bytes, held.timeMs)
        addSustainedSample(held.bytes, held.timeMs)
        addCapacitySample(held.bytes, held.timeMs)
        pendingStartupBwSample = null
      }
      acceptedBwSampleCount++
      addRealBwSample(bytes, bodyMs)
      addSustainedSample(bytes, bodyMs)
      addCapacitySample(bytes, bodyMs)
    }
  }

  /**
   * 2026-09-01 重填容量通道(修「Auto 满缓冲后结构性不升档」):活动 est(realBwWindow)含被迫空转
   * (alpha.9Z gap 入账),满缓冲停闸 30-40s 后衰减到 ≈播放消耗码率 → 当前档 playing 时 effective
   * 结构性 < 下一档声明码率,升档门(required > effective)被定点锁死(12:05 真机:720p 会话 sus
   * 顶 4.4M,1080p 需 5.5M;手动切 1440 实测 14-24Mbps 铁证管道富余)。本通道记**每次成功请求的
   * 瞬时吞吐**(bytes/HTTP 耗时,天然免疫墙钟空转——不发请求不产生样本,满缓冲期不衰减),取
   * 近 [CAPACITY_WINDOW_SAMPLES] 笔中位数(单笔 TCP 爬升/小段噪声被中位数抚平)。专供升档判据
   * (HeightAwareAdaptiveTrackSelection,仅 isUpgrade 用);降档仍走 [getRealBitrateEstimate]
   * (gap 入账语义不变,防「卡死不降档」复发);4K 顶档 sus×1.1 闸不变。
   */
  private fun addCapacitySample(bytes: Long, elapsedMs: Long) {
    synchronized(realBandwidthLock) {
      capacityWindow.addLast(RealBwSample(bytes, elapsedMs))
      while (capacityWindow.size > CAPACITY_WINDOW_SAMPLES) capacityWindow.removeFirst()
    }
  }

  /** 重填容量(bps)= 近 N 笔成功请求瞬时吞吐的中位数;样本 < 3 返回 -1(证据不足)。无墙钟衰减。 */
  fun getRefillCapacityBps(): Long {
    synchronized(realBandwidthLock) {
      if (capacityWindow.size < CAPACITY_MIN_SAMPLES) return -1L
      val sorted = capacityWindow.sortedBy { it.bytes * 8000L / it.timeMs.coerceAtLeast(1L) }
      return sorted[sorted.size / 2].bytes * 8000L / sorted[sorted.size / 2].timeMs.coerceAtLeast(1L)
    }
  }

  /**
   * 持续带宽(bps)= 过去 60s 墙钟内成功交付媒体字节 / 分母(墙钟跨度 − 需求驱动的停闸空闲,2026-08-30 修)。
   * 2026-08-30 真机实证:1080p 满缓冲 50s 后停闸 28s,全墙钟分母把空窗全摊入 → sustained≈8-10M 恒
   * <308 门槛 13.4M(手动切 1440 实测持续 20M+),升档被定点锁死。分母改为扣除滑行量(与 active est
   * 的 gap 扣减同口径)后,「管道空闲因为需求低」不再拉低估计,而 GC/断流/服务端 pacing 期间 runway
   * 低、滑行扣不掉,照旧压低 sustained → 防升高档后卡死的意图保留。证据 <10s(刚起播/暂停恢复,
   * 2026-08-31 15s→10s,见 SUSTAINED_MIN_SPAN_MS)返回 -1,由调用方回退活跃传输 est。专供升档判定,
   * 降档走 [getRealBitrateEstimate]。
   *
   * 2026-08-30 修 sus 垃圾尖峰(真机实测 500-635M 物理不可能):gap 扣减后跨度原被 coerceIn 夹到
   * 下限 1s,停闸空窗接近全跨度时(bytes/1s)直接爆炸。现改为:扣减后跨度不足 SUSTAINED_MIN_SPAN_MS
   * (证据不足)返回 -1,由调用方回退活跃 est,不再出垃圾值。
   *
   * ── P11-258(2026-10-15,**分母归属修正**)──────────────────────────────────────────────
   * 上面那条「不再出垃圾值」的修**没修全**:空窗样本与字节样本各自按自己的记录时刻滚出窗口,而空窗
   * 覆盖的区间落在窗口起点之前 ⇒ 减掉了不在分母里的时间,尖峰从 500M 降级成 100M 量级继续存在。
   * 真机 `logs_live_20261014_212516.log` 21:16:07:`sus=127204K` vs 同窗口字节÷墙钟 **38.4 Mbps**
   * (逐笔在途 31~38M),反推分母 17.9s,少掉的 41.4s 正是那笔 `raw=41189ms` 空窗(整体在窗口起点前)。
   * 现口径(不变量):分母窗口 = `[最老字节样本的**起始**时刻, now]`;分子每个字节都产生在该区间内,
   * 分母里被扣的每一秒也都是该区间内**无在途请求**的秒(`idleInsideWindowLocked` 逐条求交)。
   * 只改「空窗如何落进窗口」,**不改**「一个间隔里多少算滑行」(顶档 20s 余量那条不动)。
   * 取证:`susRaw=`(字节 ÷ 未扣减跨度)与 `sus=` 并排看,扣减量一眼可见。详见 docs §57。
   */
  /**
   * P11-258:把两串样本滚进 60s 窗口(单点定义,防两处口径漂移)。调用方须持 [realBandwidthLock]。
   * 字节样本按**起始**滚(它自己的在途时长也属于窗口内);空窗样本按**区间结束**滚(结束早于窗口起点的
   * 空窗不可能与窗口有交集,留着也只会白算)。
   */
  private fun trimSustainedWindowLocked(now: Long) {
    while (sustainedSamples.size > 1 && now - sustainedSamples.first().startWallMs > SUSTAINED_WINDOW_MS) {
      sustainedBytes -= sustainedSamples.removeFirst().bytes
    }
    while (sustainedGapSamples.size > 1 && now - sustainedGapSamples.first().endWallMs > SUSTAINED_WINDOW_MS) {
      sustainedGapSamples.removeFirst()
    }
  }

  fun getSustainedBitrateEstimate(): Long {
    synchronized(realBandwidthLock) {
      val now = System.currentTimeMillis()
      trimSustainedWindowLocked(now)
      if (sustainedSamples.isEmpty() || sustainedBytes <= 0L) return -1L
      val spanStartMs = sustainedSamples.first().startWallMs
      val rawSpanMs = now - spanStartMs
      if (rawSpanMs < SUSTAINED_MIN_SPAN_MS) return -1L
      val activeSpanMs = (rawSpanMs - idleInsideWindowLocked(spanStartMs, now)).coerceAtLeast(0L)
      if (activeSpanMs < SUSTAINED_MIN_SPAN_MS) return -1L
      return sustainedBytes * 8000L / activeSpanMs
    }
  }

  /**
   * P11-258 取证:`sus` 扣减前的**裸值**(字节 ÷ 未扣减墙钟跨度)。真机上与 `sus=` 并排看 ——
   * 扣减量为 0 时二者相等(空窗整体在窗口外),真滑行场次 `sus > susRaw`(扣减语义还在)。
   * 证据不足(< [SUSTAINED_MIN_SPAN_MS])返回 -1。仅诊断,不参与判决。
   */
  fun getSustainedRawBitrateEstimate(): Long {
    synchronized(realBandwidthLock) {
      val now = System.currentTimeMillis()
      trimSustainedWindowLocked(now)
      if (sustainedSamples.isEmpty() || sustainedBytes <= 0L) return -1L
      val rawSpanMs = (now - sustainedSamples.first().startWallMs).coerceAtMost(SUSTAINED_WINDOW_MS)
      if (rawSpanMs < SUSTAINED_MIN_SPAN_MS) return -1L
      return sustainedBytes * 8000L / rawSpanMs
    }
  }

  /** 记录一次失败/卡住段(fetchStreamData 异常时调用):下载量=0、耗时计满,让窗口带宽下探。 */
  fun recordRealBandwidthFailure(elapsedMs: Long) {
    if (elapsedMs <= 0) return
    addRealBwSample(0L, elapsedMs)
    // P11-326:失败/超时也是一次局部断流 —— 升档稳定闸据此在抖动期否决爬档。
    lastSupplyGapWallMs = System.currentTimeMillis()
  }

  /**
   * 2026-08-30 升档重锚(HeightAwareAdaptiveTrackSelection 升档时调用):清空活跃 est 窗口,种入
   * 「新档声明码率 × REAL_BW_RESEED_MS」的合成样本。升档前窗口里是旧档重填期的突发高估样本(真机
   * 60-70M),升档后新档供给不足时这些样本顶住「est < 声明码率」的降档门槛(4K 案例实际吞吐 27M vs
   * est 报 35-52M),缓冲 35s→4s 不降档。重锚后 est 从声明码率起步,真实样本平滑接管:够用就持平,
   * 不够(慢样本/失败样本入账)快速下探触发正常降档。仅升档调用;降档不需要(低档时 est 高估无害)。
   */
  fun reseedActiveWindow(bitrateBps: Long) {
    if (bitrateBps <= 0L) return
    val seedBytes = bitrateBps / 8000L * REAL_BW_RESEED_MS
    if (seedBytes <= 0L) return
    synchronized(realBandwidthLock) {
      realBwWindow.clear()
      realBwBytes = 0L
      realBwTimeMs = 0L
      // P11-320 M2:重锚属于旧窗口的收尾;暂存样本不再补入,后续样本直接入账。
      pendingStartupBwSample = null
      if (acceptedBwSampleCount < 2) acceptedBwSampleCount = 2
      addRealBwSample(seedBytes, REAL_BW_RESEED_MS)
    }
    Log.i(tag, "bw reseeded: active est baseline → ${bitrateBps / 1000}K (seed ${seedBytes}B/${REAL_BW_RESEED_MS}ms)")
  }

  /** 推进进滑动窗口;窗口累计耗时超 [REAL_BW_WINDOW_MS] 从前端滚出(至少留 1 个样本防除零)。 */
  private fun addRealBwSample(bytes: Long, timeMs: Long) {
    synchronized(realBandwidthLock) {
      realBwWindow.addLast(RealBwSample(bytes, timeMs))
      realBwBytes += bytes
      realBwTimeMs += timeMs
      while (realBwTimeMs > REAL_BW_WINDOW_MS && realBwWindow.size > 1) {
        val front = realBwWindow.removeFirst()
        realBwBytes -= front.bytes
        realBwTimeMs -= front.timeMs
      }
    }
  }

  /**
   * 实测消耗码率(itag 子流):MEDIA_END 挂账 bytes ÷ 段数×平均段时长。证据不足(段数 <3、
   * 尚无 INIT metadata)返回 -1。供升/降档门槛做声明码率的校准底座(HeightAwareAdaptiveTrackSelection)。
   */
  fun getMeasuredBitrateBps(itag: Int): Long {
    if (itag <= 0) return -1L
    val snapshot = synchronized(measuredLock) {
      val st = measuredTracks[itag] ?: return -1L
      if (st.segs < MEASURED_MIN_SEGS) return -1L
      Pair(st.bytes, st.segs)
    }
    val fmt = initializedFormats[itag] ?: return -1L
    if (fmt.duration <= 0L || fmt.endSegmentNumber <= 0L) return -1L
    val avgSegMs = fmt.duration / fmt.endSegmentNumber
    if (avgSegMs <= 0L) return -1L
    return snapshot.first * 8000L / (snapshot.second * avgSegMs)
  }

  /** 2026-08-30:实测已挂账段数(calib 成熟度地板用,决定门槛下限 0.65/0.5/0.35)。 */
  fun getMeasuredSegmentCount(itag: Int): Long {
    if (itag <= 0) return 0L
    return synchronized(measuredLock) { measuredTracks[itag]?.segs ?: 0L }
  }

  /** P11-306:段时长(ms)——优先 ChunkIndex 网格,缺失时取 INIT metadata 的平均段时长。 */
  private fun pacingSegmentDurationMs(fmt: InitializedFormat, seq: Long): Long {
    val grid = fmt.seqStartMsBySeq
    if (grid != null) {
      val i = (seq - 1).toInt()
      if (i >= 0 && i + 1 < grid.size) {
        val d = grid[i + 1] - grid[i]
        if (d > 0L) return d
      }
    }
    if (fmt.duration > 0L && fmt.endSegmentNumber > 0L) {
      return fmt.duration / fmt.endSegmentNumber
    }
    return 0L
  }

  private fun recordPacingSample(
    req: SabrSegmentRequest,
    elapsedMs: Long,
    mediaMs: Long,
    satisfied: Boolean,
    failed: Boolean,
  ) {
    if (req.segment <= 0L || req.formatItag !in sessionVideoItags) return
    val now = System.currentTimeMillis()
    synchronized(pacingLock) {
      pacingSamples.addLast(
        PacingSample(
          itag = req.formatItag,
          wallMs = now,
          elapsedMs = elapsedMs,
          mediaMs = mediaMs,
          satisfied = satisfied,
          failed = failed,
        )
      )
      while (pacingSamples.size > PACING_EVIDENCE_HISTORY_SAMPLES) pacingSamples.removeFirst()
    }
  }

  /**
   * P11-306:服务端按档位供流的证据 —— 当前选中视频档最近几笔请求是否「全部提前满足」。
   *
   * @return `mediaMs/elapsed` 的中位数(千分比,≥1000 即交付比实时快);-1 = 证据不足或窗口内有
   *   失败/未到手/段时长未知。调用方只用它解除「试探被 sustained 否决」这一条(见 docs §71.9)。
   */
  fun getServerPacedSpeedPermille(): Long {
    val itag = videoFormat?.itag ?: return -1L
    if (itag <= 0) return -1L
    val now = System.currentTimeMillis()
    val recent = synchronized(pacingLock) {
      pacingSamples
        .filter { it.itag == itag && now - it.wallMs <= PACING_EVIDENCE_WINDOW_MS }
        .takeLast(PACING_EVIDENCE_MAX_SAMPLES)
    }
    if (recent.size < PACING_EVIDENCE_MIN_SAMPLES) return -1L
    if (recent.any { it.failed || !it.satisfied || it.mediaMs <= 0L || it.elapsedMs <= 0L }) {
      return -1L
    }
    val speeds = recent.map { it.mediaMs * 1000L / it.elapsedMs }.sorted()
    val median = speeds[speeds.size / 2]
    return if (median >= PACING_EVIDENCE_MIN_SPEED_PERMILLE) median else -1L
  }

  /**
   * P11-301:本 SABR 会话是否「节点/会话可疑」——由播放器探针每 5s 调用一次(拿不到 fetcher 的
   * 选择类/UI 走 [SabrBandwidthMeter] 的 provider 通道)。
   *
   * 判据(见 docs §67.15 / §68.5,2026-11-02 按 P11-308 改):会话龄 >20s(排除慢启动)
   * + **缓冲见底(≤1s)** + 零交付超时 ≥2 + 在途视频段 ETA 不短。还有缓冲就不重建,
   * 交给 ABR 降档;8s stall 看门狗是硬重载兜底。
   * 原先的「最近吞吐 < 峰值×35%」已撤掉:服务端按当前档 pacing 供流,吞吐本来就随档位变化,
   * 峰值是突发/小响应撑出来的,不能当塌陷基线。
   * 历史 10-25 证明链路整体坏时换 host 也救不回来,所以这里只「判定」;
   * **动作与冷却/link-bad 护栏在调用方**(SabrAbrMemory)。
   */
  fun isSessionDegraded(bufferedAheadMs: Long): Boolean {
    if (sessionRebuildMarked) return false
    if (SabrAbrMemory.isLinkBad()) return false
    if (SabrAbrMemory.sessionRebuildCooldownRemainMs() > 0L) return false
    if (System.currentTimeMillis() - sessionStartWallMs < SessionHealthMinAgeMs) return false
    // ── P11-388:连续零字节快路径 —— 不看缓冲,只看「服务端还回不回」──────────────────────
    // 8s 读超时 × 3 笔 = 24s 空转;而真机 21:50:59~21:51:14 的三笔零字节期间缓冲还有 15s,
    // 走不到下面「缓冲见底 ≤1s」的判据,只能等缓冲漏光 → stall 整场重载。
    // 校核见 [consecutiveZeroReplies]:连续 ≥3 笔仍原地重试的成功率已降到 ~5%,换新会话 85% 能救。
    if (consecutiveZeroReplies >= SessionHealthMinConsecutiveZeroReplies) {
      if (!consecutiveZeroReplyLogged) {
        consecutiveZeroReplyLogged = true
        Log.w(
          tag,
          "session degraded criteria(P11-388 zero-reply streak): consecutive=$consecutiveZeroReplies " +
            "buf=${bufferedAheadMs}ms timeouts=$sessionTimeoutCount",
        )
      }
      return true
    }
    if (bufferedAheadMs > SessionHealthCriticalBufferMs) {
      lowBufferProbeStreak = 0
      return false
    }
    lowBufferProbeStreak++
    if (lowBufferProbeStreak < SessionHealthMinLowBufferProbes) return false
    if (sessionTimeoutCount < SessionHealthMinTimeouts) return false
    // 缓冲已经见底,但视频段正在路上(ETA 很短)⇒ 先等它落地,别把一次正常补货当成坏会话。
    val eta = getInFlightVideoEtaMs()
    if (eta in 0L..SessionHealthInFlightEtaDeferMs) return false
    // ── P11-308(2026-11-02 真机):塌陷判决改成**缓冲见底**,不再看吞吐峰值 ──────────────────
    // 吞吐由服务端按当前档 pacing 给(1080p/1440p/2160p 每档不同),一笔 1s 级快响应就能把
    // sessionPeakBps 抬到 60~70M;拿它×35% 当塌陷线,会把 1440p 正常补货 16~20M(实需 10.4M)
    // 判成塌陷。真正能回答「这个会话还撑不撑得住」的是缓冲:**见底**(≤1s)+ 已有 ≥2 次零交付
    // 超时,才重建;还有缓冲就交给 ABR 降档,8s stall 看门狗是硬重载兜底。缓冲见底但视频段
    // 正在路上(ETA 短)时先等落地,避免把正常补货当坏会话。
    Log.w(
      tag,
      "session degraded criteria(P11-308 buffer-end): buf=${bufferedAheadMs}ms " +
        "eta=$eta timeouts=$sessionTimeoutCount",
    )
    return true
  }

  /** P11-301:播放器决定整场重建时调用 —— 记 host 与冷却(跨重载),本会话不再重复判定。 */
  fun markSessionRebuild() {
    sessionRebuildMarked = true
    SabrAbrMemory.noteSessionRebuild(hostOf(session.sabrUrl))
  }

  private fun hostOf(url: String): String? {
    val scheme = url.indexOf("://")
    if (scheme < 0) return null
    return url.substring(scheme + 3).substringBefore('/').ifEmpty { null }
  }

  /** P11-301:成功/失败各记一笔会话样本;重建后的新会话前 3 笔仍慢 ⇒ 判链路坏。 */
  private fun noteSessionFetch(bytes: Long, elapsedMs: Long, success: Boolean) {
    if (!success) {
      sessionTimeoutCount++
      return
    }
    if (bytes <= 0L || elapsedMs <= 0L) return
    // P11-388:这一笔真的拿到媒体 ⇒ 「连续零字节」重新起算(取证日志也复位)。
    consecutiveZeroReplies = 0
    consecutiveZeroReplyLogged = false
    val bps = bytes * 8_000L / elapsedMs
    if (bps <= 0L) return
    synchronized(recentSessionBps) {
      if (bps > sessionPeakBps) sessionPeakBps = bps
      recentSessionBps.addLast(bps)
      while (recentSessionBps.size > SessionHealthRecentSamples) recentSessionBps.removeFirst()
      // 重建后校验:新会话前 3 笔的吞吐 < 5Mbps ⇒ 不是单节点问题,标 link-bad。
      val sinceRebuild = SabrAbrMemory.msSinceSessionRebuild()
      if (sinceRebuild in 0..SessionRebuildVerifyWindowMs && postRebuildSamples < SessionHealthRecentSamples) {
        postRebuildSamples++
        postRebuildBpsSum += bps
        if (postRebuildSamples == SessionHealthRecentSamples) {
          val avg = postRebuildBpsSum / SessionHealthRecentSamples
          if (avg < LinkBadBps) SabrAbrMemory.noteLinkBad()
        }
      }
    }
  }

  // ── P11-178:按 itag 记「零字节挂死」墙钟(供给证据,见 HeightAwareAdaptiveTrackSelection)──────────
  //
  // 需求(真机 logs_live_20260923_233549,TV 1440p):rn=27 对本档零字节静默 8s → 静默超时 → 重试
  // rn=28 **17.3s 才吐字节**;而评估只在 getNextChunk 发生,挂死期间一次都没有(23:34:30→23:34:52 零评估)
  // ⇒ 等重试成功,est 已被那笔 6.35Mbps 重新撑起、meas 也「够」了,挂死证据被抹平,下一次评估仍不降档。
  // 故把挂死时间记在这里,**跨评估周期存活**,由选择类读它(证据窗口见 SILENCE_HANG_EVIDENCE_MS)。
  private val silenceHangWallMsByItag = ConcurrentHashMap<Int, Long>()

  /** 记一笔「本 itag 的请求零字节挂死(静默超时/连不上)」——只记,不做决策。 */
  fun noteSilenceHang(itag: Int, wallMs: Long = System.currentTimeMillis()) {
    if (itag <= 0) return
    silenceHangWallMsByItag[itag] = wallMs
  }

  /** 该 itag 最近一次零字节挂死的墙钟(epoch ms);从未挂死返回 0。 */
  fun getLastSilenceHangWallMs(itag: Int): Long =
    if (itag <= 0) 0L else silenceHangWallMsByItag[itag] ?: 0L

  // ── P11-203:按 itag 记「最近一次请求往返耗时」(交付节奏证据,见 docs §39.12)────────────────────
  //
  // 需求(真机 logs_live_20261006_164353,TV 4K):带宽闸(P11-168/177/200)按「平均带宽够不够」判
  // 「低水位是不是真饿」,但 4K 档单次往返 4.6~7.4s 而水位只有 3s ⇒ 下一段结构性来不及,**平均带宽
  // 够 ≠ 供得上**。闸需要一手「交付节奏」证据:本档自己的请求从发出到拿到字节要多久。
  // 记法与 silenceHang 同分工:fetcher 只记(按请求的 itag),窗口与判据在选择类里。
  // 失败/超时记**计满时长**(最坏情况)——它正是「本档这批数据没供上」的证据。
  private class RoundTripSample(val elapsedMs: Long, val wallMs: Long)

  private val lastRoundTripByItag = ConcurrentHashMap<Int, RoundTripSample>()

  /** 记一笔本 itag 的往返耗时(成功=实际下载耗时,失败=计满到超时/异常)。 */
  private fun noteRoundTrip(itag: Int, elapsedMs: Long, wallMs: Long = System.currentTimeMillis()) {
    if (itag <= 0 || elapsedMs <= 0L) return
    lastRoundTripByItag[itag] = RoundTripSample(elapsedMs, wallMs)
  }

  /**
   * 该 itag 最近一次往返耗时(ms);无样本或样本过期(见 [ROUND_TRIP_EVIDENCE_MS])返回 -1。
   * 语义是「现在再向这一档要一段,大概多久能到手」——过期样本对当下没有解释力,故视同无样本。
   */
  fun getLastRoundTripMs(itag: Int): Long {
    if (itag <= 0) return -1L
    val sample = lastRoundTripByItag[itag] ?: return -1L
    if (System.currentTimeMillis() - sample.wallMs > ROUND_TRIP_EVIDENCE_MS) return -1L
    return sample.elapsedMs
  }

  /** 真实带宽估计(bps)= 窗口内累计下载量/累计耗时(含卡住与被迫空转)。无样本返回 -1;窗口内全是空转(量=0)返回 0,不回退底层高估。 */
  /**
   * P11-167:估计值打日志用 —— **-1 原样显示为 `-1`**,不要走 `-1 / 1000`(Kotlin 整除得 0,
   * 会把「证据不足」印成「0K」——本仓已踩过同一个坑,见 `sus` 字段注释)。
   */
  private fun fmtEstForLog(bps: Long): String = if (bps >= 0L) "${bps / 1000L}K" else "-1"

  fun getRealBitrateEstimate(): Long {
    synchronized(realBandwidthLock) {
      if (realBwTimeMs <= 0L) return -1L
      // ── P11-167:**「无字节证据」不是「实测带宽为零」** ────────────────────────────────────────
      // 原实现此处 `return 0L`,于是窗口里只剩零字节样本(如 P11-167 那个 30s 空转样本)时,
      // est 被报成 0 ⇒ 降档判据读到 `est=0K` ⇒ 直接砸最低档(真机 21:40:05
      // `downgrade 1440p → 144p: est=0K`)。这与本仓已记过的同类坑一模一样(sus 的 -1 曾被
      // `-1/1000` 打成 `0K`,把「证据不足」误读成「证据为零」)。
      // 改为返回 -1(证据不足)⇒ [SabrBandwidthMeter.getBitrateEstimate] 回落 delegate
      // (media3 默认计,天然免疫空转),而不是把 0 当结论用。
      if (realBwBytes <= 0L) return -1L
      return realBwBytes * 8000L / realBwTimeMs
    }
  }

  /**
   * 由 [SabrMediaPeriod] 选轨时调用,按 mimeType 分 audio/video(对齐 LibreTube selectFormat)。
   * 重复设同 Representation 直接返回(幂等)。
   */
  fun selectFormat(representation: Representation) {
    val mime = representation.format.containerMimeType
    if (MimeTypes.isAudio(mime)) {
      if (audioFormat != representation.formatId) audioFormat = representation.formatId
    } else if (MimeTypes.isVideo(mime)) {
      if (videoFormat != representation.formatId) {
        // P11-274:切走前把旧档切换点附近的真实段抄进 grace 缓存(只抄真实段,跳过 P11-92 空段占位)。
        videoFormat?.let { captureGraceCache(it.itag) }
        videoFormat = representation.formatId
        // P11-281/291:不再在这里立刻 retainActiveFormats。切换进行中旧档还要继续供 chunk 顶住播放
        // (见 [graceSourceItag]);旧档已从请求 bufferedRanges 里排除,P11-92 防线不变。
        // 真正清理在 getNextSegment 里「选中档 media 响应到达」时做(旧代码的"保到新档 pending")。
      }
    }
  }

  /**
   * P11-386(2026-12-26 真机):**换档决定那一刻**就让旧档在途响应让位。
   *
   * 背景(真机 `logs_live_20261226_203343`,20:33:19):ABR 强制降档 2160p→1440p 后,旧档 401
   * seg=209(33.6MB)的响应仍在读,直到 20:33:35 才读完,其中 12.6MB 因为 401 已不在白名单被整段
   * 丢弃(`discarded media: 12622715B of 46376006B`);新档 400 的同一段还要从头拉,`getNextSegment
   * cost=18295ms`,画面 20:33:27 起 BUFFERING,日志结束仍未恢复。
   *
   * 为什么 P11-352 没兜住:P11-352 的让位判据放在 [fetchAndAwaitHandoff] 的互斥区里,只有「下一笔
   * 请求进到那里」才跑;而换档后那一刻互斥区常被一笔 `prev.join()` 占着(它等的是同一个旧档 drain),
   * 新档请求只能排队。全量校核(`Y:\download\bilitv\logs`,14 次 `drain preempt: format switch`):
   * 12 次 ≤6s,晚了的两笔是 16.9s(243→242)与 23.3s(401→400) —— 都发生在大段/慢链路的旧档 drain 上。
   *
   * 判据沿用 P11-352 那一条(不新造口径):在途请求是**媒体段**(segment>0)、**不是音频**、
   * itag **不是**新选中档 ⇒ 它已经不可能再被播放,取消它只省不亏(已下载的段仍会进 grace 缓存,
   * [selectFormat] 的 [captureGraceCache] 只抄已落地的段,不受这次取消影响)。
   * 只 cancel 不 join —— 不能阻塞 loader 线程;下一笔请求的 `prev.join()` 会立刻返回。
   * 调用点:[DefaultSabrChunkSource.getNextChunk] 检出选中档变化那一刻(ABR 决策发生在
   * getNextChunk/reevaluateBuffer,此时上一笔 handoff 必已完成,不会打断正在等的 open())。
   */
  internal fun preemptStaleVideoDrain(fromItag: Int?, toItag: Int) {
    val req = drainRequest ?: return
    val job = drainJob ?: return
    if (!job.isActive) return
    if (req.segment <= 0) return
    if (req.formatItag == audioFormat?.itag) return
    if (req.formatItag == toItag) return
    Log.i(
      tag,
      "drain preempt on switch decision (P11-386): cancel stale video drain " +
        "itag=${req.formatItag} → itag=$toItag from=${fromItag ?: -1} " +
        "expected=${inFlightVideoExpectedBytes / 1024 / 1024}MB " +
        "age=${SystemClock.elapsedRealtime() - drainStartMs}ms",
    )
    activeCall?.cancel()
    job.cancel()
  }

  /** P11-378:下载路径直接绑定目标音/视频 FormatId(不经 Media3 Representation)。 */
  internal fun bindDownloadFormats(audio: FormatId?, video: FormatId?) {
    audioFormat = audio
    videoFormat = video
  }

  /** P11-378:下载路径在 init 请求后读取服务端声明的总段数。 */
  internal fun endSegmentNumber(itag: Int): Long? = initializedFormats[itag]?.endSegmentNumber

  /** P11-286:最后真正交付过视频 media 的 itag(-1 = 还没有)。供 ABR 的升档 settle 判据。 */
  fun getLastDeliveredVideoItag(): Int = lastDeliveredVideoItag

  /**
   * P11-281:标记「正在切走的旧档」。非 -1 期间:
   * - [retainActiveFormats] 保住它,允许 chunk source 继续拉它的下一段顶住播放;
   * - 请求的 `bufferedRanges` 排除它(P11-92:旧档缓冲尾不能拖服务端游标)。
   *
   * P11-291:只在切换**开始**时传旧档;切换完成/放弃都**不**在这里清 —— 旧档保留到
   * 「选中档的 media 响应到达」,由 [getNextSegment] 的 cleanup 统一清(对齐 P11-274 前
   * 「旧档保到新档 pending」的时序)。
   */
  fun setGraceSourceItag(itag: Int) {
    if (graceSourceItag != itag) {
      Log.i(tag, "switch source(P11-281): graceSourceItag $graceSourceItag → $itag")
      graceSourceItag = itag
      // ── P11-291:切换完成时**不立刻清档** ────────────────────────────────────────────────────
      // 旧代码(P11-274 前)的语义是「旧档保到新档 pending,下一次 media() 后 cleanup 才丢」。
      // alpha.6 的立即清档在 player 仍渲染旧档时就把它删了(10:39:30 `dropped formats=[244]`
      // 时 player videoFmt 仍 244)⇒ 换档瞬间 BUFFERING。这里只记录切换来源;
      // 真正清理放到 getNextSegment 里「选中档 media 响应到达」的那一刻(见 P11-291 注释)。
      // 期间旧档在 retainActiveFormats 的 keep 集合里、且被 bufferedRanges 排除(P11-92 防线不变)。
    }
  }

  /**
   * P11-274:把 [oldItag] 最近 [GRACE_KEEP_SEGMENTS] 段真实媒体抄进 grace 缓存(带字节上限)。
   * 只在视频档切换时调用一次;下一次切换会整体替换。
   */
  private fun captureGraceCache(oldItag: Int) {
    val fmt = initializedFormats[oldItag] ?: return
    val keep = ArrayList<Pair<Long, SabrSegment>>(GRACE_KEEP_SEGMENTS)
    var bytes = 0L
    // 取序号最大的几段(切换点附近);空段占位(data 为空/contentLength=0)一律不抄。
    for ((seq, seg) in fmt.downloadedSegments.entries.sortedByDescending { it.key }) {
      if (seq <= 0L) continue
      if (seg.data.isEmpty() && seg.header.contentLength <= 0L) continue
      if (keep.size >= GRACE_KEEP_SEGMENTS) break
      val segBytes = seg.length().toLong()
      if (keep.isNotEmpty() && bytes + segBytes > graceMaxBytes()) break
      keep += seq to seg
      bytes += segBytes
    }
    synchronized(graceLock) {
      graceItag = if (keep.isEmpty()) 0 else oldItag
      graceSegments.clear()
      keep.sortedBy { it.first }.forEach { graceSegments[it.first] = it.second }
    }
    if (keep.isNotEmpty()) {
      Log.i(
        tag,
        "grace cache(P11-274): itag$oldItag keep=${keep.map { it.first }.sorted()} bytes=$bytes",
      )
    }
  }

  /** P11-274:该格式是否已有**真实**该段(排除 P11-92 的空段占位)。只查缓存,不发请求。 */
  fun hasRealSegment(itag: Int, sequenceNumber: Long): Boolean {
    initializedFormats[itag]?.downloadedSegments?.get(sequenceNumber)?.let { seg ->
      return seg.data.isNotEmpty() || seg.header.contentLength > 0L
    }
    synchronized(graceLock) {
      if (graceItag == itag) {
        graceSegments[sequenceNumber]?.let { seg ->
          return seg.data.isNotEmpty() || seg.header.contentLength > 0L
        }
      }
    }
    return false
  }

  /** P11-274:grace 字节上限——小堆设备(同 P11-234 口径)再压到 16MB,避免 4K 旧档滞留挤爆堆。 */
  private fun graceMaxBytes(): Long =
    if (Runtime.getRuntime().maxMemory() < LOW_HEAP_MAX_BYTES) 16L * 1024 * 1024 else GRACE_MAX_BYTES

  /** P11-274:从 grace 缓存取走一段(不发请求、不进 initializedFormats);取走即删。 */
  private fun takeGraceSegment(itag: Int, sequenceNumber: Long): SabrSegment? =
    synchronized(graceLock) {
      if (graceItag != itag) null else graceSegments.remove(sequenceNumber)
    }

  /**
   * 按「当前 A/V + 在途请求 + 预取候选」清理 [initializedFormats],返回被清掉的 itag。
   * 与 `getNextSegment` 里 media() 后的清理同一口径(P11-92 / P11-130);P11-274 起在
   * [selectFormat] 切档时也调用一次,确保切走的旧档不会继续出现在请求的 bufferedRanges 里。
   */
  private fun retainActiveFormats(): List<Int> {
    val before = initializedFormats.keys.toList()
    initializedFormats.keys.retainAll { f ->
      f == audioFormat?.itag || f == videoFormat?.itag || f in pendingRequestItags ||
        f == activePrefetchItag() || // P11-130:预取候选档的缓存要保住,否则刚预取到就被清
        f == graceSourceItag || // P11-281:切换进行中,旧档还要供 chunk 顶住播放
        f == lastDeliveredVideoItag // P11-286:播放器实际在用的最后交付档,新档交付前不能清
    }
    // 显式 containsKey:ConcurrentHashMap 的 `in` 会解析成 containsValue(KT-18053),
    // 项目 warnings-as-errors 下直接编译失败。
    return before.filterNot { initializedFormats.containsKey(it) }
  }

  /** 末段序号([SabrChunkSource] 判 endOfStream 用)。 */
  fun getEndSegmentNumber(formatItag: Int): Long? = initializedFormats[formatItag]?.endSegmentNumber

  /**
   * P11-85:回喂段号→绝对时间网格(init 段解出的 ChunkIndex,loader 线程调)。
   * buildBufferedRanges 据此上报真实 startTimeMs/durationMs(header.startMs 恒 0 不可信)。
   */
  fun registerSegmentGrid(formatItag: Int, timesMs: LongArray) {
    initializedFormats[formatItag]?.seqStartMsBySeq = timesMs
  }

  /**
   * 取 [req] 指定段。若该格式未初始化或该段未下载 → 调 [media] POST 一批(单流多段),
   * 然后从 [initializedFormats] 取段。终端错误(RELOAD_PLAYER/InvalidPoToken/SABR_ERROR)抛
   * [SabrTerminalException];transient(backoff/redirect/段未到)在 [MAX_ATTEMPTS] 内重试。
   *
   * P11-92(2026-09-13 真机三轮 308 重载死循环):两处改——①media() 后 retainAll 清非当前
   * 选中格式(对齐 LibreTube),切档后旧格式 bufferedRange 不再上报;②服务端跳段(只回请求段
   * 之后的段)时空段顶位,不再 6 连试 terminal evict。
   */
  fun getNextSegment(req: SabrSegmentRequest): SabrSegment {
    fatalError?.let { throw SabrTerminalException("SABR error: $it") }
    // ── P11-190(2026-09-27 真机 `logs_live_20260927_214503`):**会话判死后不再真发请求** ──────────
    // 那场起播首笔就 status=2(P11-144 keep-stale 不刷新)→ 下一笔起每笔只回 **71B 的 status=3**
    // (`ctxActive=0 ctxStored=0`,服务端拒整个会话)。`media()` 里其实已经立即 throw + evict 了
    // (21:28:45.848 diag → .854 evict,同毫秒),但 **media3 Loader 的重试会把 fetcher 拉回来**:
    // 旧实现只在 `media()` **之后**查 invalidPo,于是每次重试都先真发一次 HTTP、再吃服务端
    // NEXT_REQUEST_POLICY 的 `sleeping backoff 2000 ms`,rn=1..7 连撞 **10 秒**(45.8→55.9)才耗尽
    // 上抛 player error → auto-retry。会话级判死是终态(服务端逐笔只回 status、零媒体),重试没有
    // 任何胜算 —— 提到入口立即失败,让 Loader 尽快耗尽重试上抛,把这段白等压到毫秒级。
    // 首次判死时已打过完整 diag(`InvalidPoToken diag: sessAgeMs…`),此处静默以免刷屏。
    if (invalidPo) throw SabrTerminalException("InvalidPoToken (session dead, fast-fail no-fetch)")
    val itag = req.formatItag
    // ── P11-298(2026-10-27 临时诊断,取证后删)───────────────────────────────────────────────
    // 4K 切档冻结取证:loader 线程要的是「非当前选中档」时,说明 chunk source 正在拉切档前后的段。
    // 与 `YtSabrSwitchDiag: chunk …`(播放头/装载点/段号)和 `fetch rn=`(真实请求)对照。
    if (itag != videoFormat?.itag && itag != audioFormat?.itag) {
      Log.i(
        "YtSabrSwitchDiag",
        "request non-selected itag=$itag seg=${req.segment} " +
          "video=${videoFormat?.itag} audio=${audioFormat?.itag} grace=$graceSourceItag",
      )
    }
    // P11-274:旧档 grace 缓存直出——切档后新档还没供上时,chunk source 会让旧档顶 1–2 段。
    // 这段数据来自切走前的真实缓存,不发请求、不写回 initializedFormats(避免 P11-92 的 bufferedRange 回退)。
    takeGraceSegment(itag, req.segment)?.let { seg ->
      Log.i(
        tag,
        "getNextSegment: grace hit itag$itag seg=${req.segment} bytes=${seg.length()} (P11-274, 旧档缓存直出)",
      )
      return seg
    }
    // 2026-08-31:在途 itag 入白名单(修重建后旧在途请求响应被广告过滤丢弃的死循环),finally 移除。
    val diagStartMs = System.currentTimeMillis()
    pendingRequestItags.add(itag)
    return runBlocking {
      try {
        // P11-315:读循环已移到 readerScope;这里仍单通道串行(A/V 不并发进清理逻辑),
        // 但不再占住后台读的 [dispatcher]。
        withContext(loaderDispatcher) {
          var attempt = 0
          while (attempt < MAX_ATTEMPTS) {
            attempt++
            // 同步 bufferedSegments:按 req.bufferedSegments 保留(清除已不缓冲的,防内存泄漏)
            initializedFormats[itag]?.bufferedSegments?.keys?.retainAll(req.bufferedSegments)

            // ── P11-230(用户口径「无效段及时丢弃了吗」):**已消费的段即释** ──────────────────────
            // 此前 downloadedSegments **只在**「该格式下一次需要发新请求」(下面的 clear)或整格式被
            // retainAll 清掉时才释放 ⇒ **已被播放器读过的段一直驻留**。4K 下服务端一笔推 2~4 段
            // (每段 12~16MB)⇒ 攒 1~3 段 = 12~48MB;P11-225「多搬一段」后变 2~4 段 = 24~64MB。
            // 播放是顺序的:比"本次请求段"更早的段不再需要(seek 回退会重拉,代价一次请求)。
            // 只删**同 itag** 且 seq < 本次请求段的段(预取档在别的 itag 上,不受影响);
            // init 段单独存([SabrFormatInfo.initSegment]),不在此列。
            initializedFormats[itag]?.downloadedSegments?.keys?.removeAll { it < req.segment }

            var fmt = initializedFormats[itag]
            val preExistingSeqs: Set<Long> = emptySet()
            if (fmt == null || !fmt.hasSegment(req.segment)) {
              // P11-315:「等上一笔 drain + 清旧段 + 发新请求」全部收进 fetchAndAwaitHandoff
              // 的互斥区——否则清表会与上一笔后台续读并发,把它刚推进来的段清掉。
              // 单流 POST——服务端推多段,缓存进 initializedFormats。
              // P11-315:只等请求段落地,不等整笔响应;margin 后继段后台继续读。
              fetchAndAwaitHandoff(req)
              // P11-92(对齐 LibreTube getNextSegment 收尾 retainAll):media() 后清掉非当前选中
              // 格式的已初始化缓存。此前切档后旧格式(如 302)的 bufferedRange 一直随请求上报——
              // 真机 2026-09-13 三轮 308 死循环实锤:请求体没显式段号,服务端按「全部 bufferedRange
              // 最大 endSegmentIndex+1」起推(=旧档缓冲尾),目标段永不到 → 6 连试 → terminal evict
              // → 全量重载 → ABR 再升同档 → 循环。清掉旧格式后 bufferedRange 只带音频+当前视频,
              // 服务端回落 playerTimeMs 判(§26.1 已实证回落路径),从目标段起推。
              // LibreTube 同位置无条件 retainAll(仅当前 A/V);这里保守多留在途 itag,在途响应不白丢。
              // 2026-09-20(诊断):这道清理会**静默**丢格式,而丢了之后所有请求都变 `no seg`
              // (r2017 真机:140/302 的 init 登记过、也成功交付过一次,之后却 `no seg 0` 6 连 → evict)。
              // 打点把「丢了谁、当时 audioFormat/videoFormat/在途 是什么」一次说清,避免再靠猜。
              // P11-291:选中档(新档)的 media 响应已到 —— 这才是旧代码「旧档保到新档 pending」的
              // 清理时机。切换完成时不再立刻清(见 setGraceSourceItag 注释),旧档在这里才让位。
              if (graceSourceItag >= 0 && req.formatItag == videoFormat?.itag) {
                // ── P11-299(2026-10-27 真机):到位判据收紧 ──────────────────────────────────
                // 原条件只看「选中档的这一笔请求收到了响应」就 drop 旧档;zero-reply / 只推别的格式 /
                // 只回状态(usable=0)时同样成立 ⇒ 旧档被整条清掉(9 月 `no seg` 风暴的机制)。
                // 现在要求「这一笔真的拿到了可用媒体」:媒体请求看请求段是否有真实数据;
                // init 请求(segment=0)则要求响应里至少带了一个真实媒体段(init 本身不算)。
                val newFmt = initializedFormats[req.formatItag]
                val newFormatReady = if (req.segment > 0) {
                  newFmt?.downloadedSegments?.get(req.segment)?.let {
                    it.data.isNotEmpty() || it.header.contentLength > 0L
                  } == true
                } else {
                  newFmt?.downloadedSegments?.values?.any {
                    it.data.isNotEmpty() || it.header.contentLength > 0L
                  } == true
                }
                if (newFormatReady) {
                  Log.i(
                    tag,
                    "switch source cleared(P11-291): selected itag${req.formatItag} media delivered " +
                      "→ drop old itag$graceSourceItag",
                  )
                  graceSourceItag = -1
                } else {
                  Log.i(
                    tag,
                    "switch source hold(P11-299): selected itag${req.formatItag} 响应无可用段 " +
                      "(seg=${req.segment}) → 暂留旧档 itag$graceSourceItag",
                  )
                }
              }
              val dropped = retainActiveFormats()
              if (dropped.isNotEmpty()) {
                Log.w(
                  tag,
                  "cleanup dropped formats=$dropped (audio=${audioFormat?.itag} video=${videoFormat?.itag} " +
                    "pending=$pendingRequestItags prefetch=${activePrefetchItag()})",
                )
              }
            }
            // 终端检查(media 可能置位)
            reloadPlayerDump?.let { throw SabrTerminalException("RELOAD_PLAYER_RESPONSE: $it") }
            if (invalidPo) {
              // P11-102d 取证:分辨「60s 服务窗口」vs「sabrContexts 全空」。窗口假设 → sessAgeMs/
              // sessReqN 落在 ~60s 边界;contexts 假设 → unhandledParts(52/53/57)非零且 ctx 恒 0。
              val ranges = initializedFormats.values.flatMap { it.buildBufferedRanges() }
                .joinToString { "itag${it.itag}:s${it.startTimeMs}+${it.durationMs}(${it.startSegmentIndex}-${it.endSegmentIndex})" }
              Log.w(
                tag,
                "InvalidPoToken diag: sessAgeMs=${System.currentTimeMillis() - entry.diagSessionStartMs}" +
                  " sessReqN=${entry.diagRequestCount.get()} status2Seen=${entry.diagStatus2Count.get()}" +
                  // P11-154/155:§5.10.1 #4 的「status=3 计数 = 0」直接可读,不必外部 grep 统计。
                  " status3Count=${entry.diagStatus3Count.get()}" +
                  " pot=${poTokenState.currentPoToken.size}B" +
                  " ctxActive=${session.activeSabrContextTypes.size} ctxStored=${session.sabrContexts.size}" +
                  " unhandled=${entry.diagUnhandledParts.entries.sortedBy { it.key }.joinToString { "${it.key}x${it.value}" }.ifEmpty { "none" }}" +
                  " req=[itag=${req.formatItag} seg=${req.segment} playerTimeMs=${req.segmentStartTimeMs}]" +
                  " ranges=[$ranges]",
              )
              // 2026-09-20(**运行时判死 WEB-SABR**,修「WEB-SABR 会话建起来了却每笔都死 → 无限重选」):
              // 真机 15:09-15:18(logs_live_20260920_151317/151843,r2008):WEB 形状(shape=ft)每会话**第 2 笔**
              // 就被 nag(status=2,sessAgeMs≈5.5s)→ 同步重铸 88B→208B → status=3 起每笔死;而同一份日志里
              // pot-less 那条(shape=libre,**pot=0B** 完全不带 token)一路 status=1、15:18:26 起连续 20 段成功。
              // 用户实测结论同:「SABR 可以,WEB-SABR 不行」。
              //
              // **为什么必须在这里标,而不是只靠 resolve 里的构建失败标记**:[markWebSabrFailed] 此前只在
              // `buildWebSabrFallback` 返回 null(构建失败)时调,而今天构建**从没失败**(harvest 每次都交出 88B);
              // 且 [YoutubePlaybackResolver] 在**构建成功那一刻**就 `clearWebSabrFailed` 并 return ——
              // 标记在「建起来」时被清、失败却发生在运行时 ⇒ 标记永远留不住 ⇒ 建成功→清→运行时死→resolve
              // 再来→WEB-SABR 触发条件仍真(该视频 `reloadCount>0`)→ 建成功→清→… **无限循环**,5+ 个会话 0 段。
              // 补上这一笔后:建成功→清→运行时死→**标记**→下次 resolve 见 `isWebSabrFailed` → 跳过 WEB-SABR
              // → 落 pot-less 主路(实测全绿)。效果:把「无法播放」变成「第一次失败后自动换到能播的路」。
              // 只在 WEB 会话上标(clientName==1 即 webShape),pot-less 主路的 status=3 另有原因,不该连坐。
              if (session.clientInfo.clientName == 1) {
                entry.videoId?.let { SabrStreamRegistry.markWebSabrFailed(it) }
              }
              throw SabrTerminalException("InvalidPoToken (StreamProtectionStatus status=3)")
            }
            fatalError?.let { throw SabrTerminalException("SABR error: $it") }

            fmt = initializedFormats[itag]
            val seg = fmt?.getSegment(req.segment)
            if (seg != null) return@withContext seg
            // P11-92 跳段自适应:服务端对刚切入的格式可能只推「请求段之后的段」——真机 09-13 请求
            // seq N → 回 N+1,N+2(6 次响应字节级相同),09-09 137/247、09-10 271 同签名。重试注定
            // 落空(同请求同响应),此前 6 连试耗尽 → terminal evict → 全量重载死循环。这里检测
            // 「目标段缺失 + 收到目标段之后的新段」→ 接受服务端游标:该段以**空段**顶位(零字节,
            // extractor EOF 直接收尾零样本),视频内容缺一段(~一个段时长),时间线由下一段的真实
            // 样本时间接上(P11-90/91 段网格 offset 语义),A/V 不失步;后续段已在缓存或由服务端
            // 游标顺延。仅媒体段生效(req.segment>0),init 段缺失走 transient 重试。
            if (req.segment > 0 && fmt != null) {
              val freshAhead =
                fmt.downloadedSegments.keys.filter { it > req.segment && it !in preExistingSeqs }
              if (freshAhead.isNotEmpty()) {
                fmt.downloadedSegments[req.segment] = SabrSegment(
                  header = SabrProto.MediaHeader(
                    headerId = 0, videoId = null, itag = itag, lmt = 0L, xtags = null,
                    isInitSeg = false, sequenceNumber = req.segment.toInt(),
                    contentLength = 0L, durationMs = 0L, startMs = 0L,
                  ),
                  sequenceNumber = req.segment,
                  data = mutableListOf(),
                  duration = 0L,
                )
                Log.w(
                  tag,
                  "getNextSegment: server skipped seg ${req.segment} itag $itag " +
                    "(fresh ahead=$freshAhead) → 空段顶位跳过 (P11-92)",
                )
                return@withContext fmt.getSegment(req.segment)!!
              }
            }
            // transient:段未到。三种成因:①服务端只回了 context+backoff 或 redirect(backoff 已在 media
            // 起始 sleep,redirect 已写回 session.sabrUrl)——循环重试同请求即可;②服务端只推了**同格式**
            // 更后面的段(上面 P11-92 分支已接走);③**服务端把响应预算给了别的 itag**(真机三场同签名:
            // 响应 7.6–7.9MB 全是预取档 itag335、白名单丢弃、当次的段挤不进来)——这一种**重试注定落空**,
            // 因为每笔重试都带着同一个预取档,服务端每次都做同样的取舍。第 ③ 种正是下面这行的处理对象。
            //
            // 2026-09-20(预取抢预算的**即时反馈**,主钩子):段没送达 = 预取档是首要嫌疑,当场撤销,
            // 让**下一笔**重试就能把段拿回来,而不是干等 30s 窗口自然到期(那之前每笔都在白下 ~8MB)。
            // **钩子必须在这里**:水位撤销挂在 `getNextChunk` 上,而暴风期 loader 卡在本循环里,
            // `getNextChunk` 不被调用(r2006 实测 14:46:36→14:47:08 只有 1 个评估点),那条路结构上
            // 够不着故障现场 —— 第一版(c)挂在那边,整场没打出一条 `prefetch canceled` 就是这个原因。
            cancelPrefetch("请求 seg ${req.segment} itag $itag 未送达(attempt $attempt)")
            // 2026-09-20(诊断):`no seg` 有两种完全不同的成因 —— ①这一档的缓存被整条丢了(fmt==null);
            // ②缓存还在,但**服务端推的游标不在请求段附近**(r2017 真机:请求 402s 附近的段,服务端却从
            // seq 0..4 起推)。把已有段的区间一并打出来,一次就能分清是哪种,不必再猜。
            Log.i(
              tag,
              "getNextSegment: no seg ${req.segment} itag $itag after attempt $attempt (retry)" +
                (if (fmt == null) " [fmt=null 缓存被丢]"
                 else " [cached=${fmt.downloadedSegments.keys.sorted()} buffered=${fmt.bufferedSegments.keys.sorted()}]"),
            )
          }
          throw SabrTerminalException("exhausted $MAX_ATTEMPTS attempts for seg ${req.segment} itag $itag")
        }
      } finally {
        pendingRequestItags.remove(itag)
        // P11-298(临时诊断,取证后删):loader 线程在 getNextSegment 里待了多久。长耗时 =
        // 播放器等这一笔(含整笔流式下载,见 P11-217/218 早停);与 `YtSabrSwitchDiag: chunk …`
        // 的段号一起看,可分辨「等错段」还是「段对但下得慢」。
        val costMs = System.currentTimeMillis() - diagStartMs
        if (costMs >= LoaderDiagSlowMs) {
          val cached = initializedFormats[itag]?.let { it.hasSegment(req.segment) } ?: false
          Log.w(
            tag,
            "getNextSegment slow(P11-298): itag=$itag seg=${req.segment} cost=${costMs}ms " +
              "cached=$cached video=${videoFormat?.itag} audio=${audioFormat?.itag} grace=$graceSourceItag",
          )
        }
      }
    }
  }

  /**
   * P11-315:启动一笔响应,并等「请求段」落地(而不是整笔响应)。
   *
   * - 读循环跑在会话级 [readerScope] 上;下一笔请求先 join 上一笔 drain,保持
   *   「同一会话同一时刻只有一条流」的服务端语义(不会并发两笔 POST)。
   * - 请求段 `MEDIA_END` 一到就 complete handoff,loader 立刻拿到段;
   *   margin 后继段继续在后台读进缓存,下一笔可直接命中。
   * - 响应结束仍没拿到请求段时 handoff 正常完成,调用方沿用原有的跳段/重试逻辑。
   * - 请求段交付之后的失败只发生在 margin 尾巴上:记日志,不打断当前播放。
   */
  private suspend fun fetchAndAwaitHandoff(req: SabrSegmentRequest) {
    val handoff = CompletableDeferred<Unit>()
    var launched = false
    fetchMutex.withLock {
      val prev = drainJob
      val prevReq = drainRequest
      if (prev != null && prev.isActive) {
        // init 请求(seg=0)之后的第一笔媒体请求天然"跳很远",不算 seek——init 响应通常还在推
        // 首个媒体段,取消它是纯损失(dev.r2302 日志里 rn=6 init → rn=7 seg166 被误判)。
        val farSeek = prevReq != null && prevReq.segment > 0 &&
          req.formatItag == prevReq.formatItag &&
          (req.segment < prevReq.segment || req.segment > prevReq.segment + DRAIN_JOIN_AHEAD_SEGMENTS)
        if (farSeek) {
          Log.i(
            tag,
            "drain cancel on far seek: itag=${req.formatItag} seg ${prevReq?.segment}→${req.segment}",
          )
          // 同轨远距离 seek:取消旧响应而不是等它把 margin 读完。
          // cancel call 会立刻打断阻塞读;join 等它把 finally 跑完,避免响应级字段串场。
          activeCall?.cancel()
          prev.cancel()
          prev.join()
        } else {
          // P11-316(Stage C 第一步,按需抢占而非并发第二条 POST):
          // 视频缓冲见底、而挡在前面的是音频请求时,取消音频 drain 让视频先走。
          // 依据(dev.r2302):15:26:45.2 音频 rn=7 占流 7.6s,视频下一段请求被挡到 53.0
          // 才发出,播放器在 50.76 因音频欠载卡 2.25s;而视频响应本来就会顺带推音频段。
          // 不并发第二笔 POST——同一会话两条流会破坏服务端游标(见 Stage C 文档)。
          val prevIsAudio = prevReq?.formatItag == audioFormat?.itag
          val videoStarving = req.formatItag == videoFormat?.itag &&
            bufferedAheadNoteMs in 1L..VIDEO_PREEMPT_AUDIO_RUNWAY_MS
          val audioAgeMs = SystemClock.elapsedRealtime() - drainStartMs
          // P11-352:切档后的旧档 drain 立即让位。
          // 降档决定(selectFormat 已把 videoFormat 换成新档)之后,旧档响应的 margin 后继段
          // 仍在后台读;它已不再是选中档,继续读纯占单流槽位(真机 2160p 剩余 13~38MB = 6~20s),
          // 新档请求只能排队,期间画面仍停在旧档、继续掉缓冲,最终由 stall 看门狗整场重载。
          // 历史校核(351 份日志 / 314 次降档决定):旧档 drain 在决定后仍活跃 >2s 的有 19 次,
          // 中位 7.3s / p90 15.9s / max 19.0s,全部是视频档(308/315/303/137),其中 3 次 30s 内 stall。
          // 保留「同一时刻一条流」不变:cancel 后再发新请求,不并发第二条 POST。
          val prevStaleVideo = prevReq != null && prevReq.segment > 0 &&
            videoFormat != null &&
            prevReq.formatItag != videoFormat?.itag &&
            prevReq.formatItag != audioFormat?.itag
          if (prevIsAudio && videoStarving && audioAgeMs >= AUDIO_PREEMPT_MIN_AGE_MS) {
            Log.i(
              tag,
              "drain preempt: video starving (bufAhead=${bufferedAheadNoteMs}ms), " +
                "cancel audio drain itag=${prevReq?.formatItag} age=${audioAgeMs}ms",
            )
            activeCall?.cancel()
            prev.cancel()
            prev.join()
          } else if (prevStaleVideo) {
            Log.i(
              tag,
              "drain preempt: format switch (bufAhead=${bufferedAheadNoteMs}ms), " +
                "cancel stale video drain itag=${prevReq?.formatItag} → itag=${req.formatItag} " +
                "age=${SystemClock.elapsedRealtime() - drainStartMs}ms",
            )
            activeCall?.cancel()
            prev.cancel()
            prev.join()
          } else {
            // 顺序请求/A-V 另一路:等上一笔 drain 结束再发新请求(单流语义)。
            // ⚠️ 这里**不能**加超时取消:audio 加入 video drain 时超时会 cancel 掉 video 的
            // 在途响应 → SocketException → 整会话 evict,形成 1.5s 一次的取消风暴
            // (2026-11-10 dev.r2300 真机实测)。
            prev.join()
          }
        }
      }
      val fmt = initializedFormats[req.formatItag]
      if (fmt != null && fmt.hasSegment(req.segment)) {
        // 上一笔 drain 已经把它读进来了,不必再发请求。
        return@withLock
      }
      // 已下载但播放器不再要的段(seek 后)清掉,防泄漏
      fmt?.downloadedSegments?.clear()
      val job = readerScope.launch {
        try {
          media(req) { handoff.complete(Unit) }
        } catch (e: CancellationException) {
          handoff.completeExceptionally(e)
          throw e
        } catch (e: Throwable) {
          if (!handoff.isCompleted) {
            handoff.completeExceptionally(e)
          } else {
            Log.w(tag, "background drain failed after handoff: ${e::class.simpleName}: ${e.message}")
          }
        } finally {
          if (!handoff.isCompleted) handoff.complete(Unit)
        }
      }
      drainRequest = req
      drainStartMs = SystemClock.elapsedRealtime()
      drainJob = job
      launched = true
    }
    if (launched) handoff.await()
  }

  /**
   * 发一次单流 POST + 处理 UMP 响应(对齐 LibreTube media + processUmpStream)。
   * backoff 起始 sleep(封顶 2.5s);redirect 写回 session;cookie/contexts 写回 session。
   */
  private suspend fun media(req: SabrSegmentRequest, onRequestedDelivered: () -> Unit) {
    // 2026-09-20(无效流量取证):一次响应内的丢弃统计——见 DiscardTracker 为何必须是调用内局部量。
    val discard = DiscardTracker()
    // P11-250(2026-10-12):**响应作用域**的解析状态(partial 段表)。headerId 只在一笔响应内有定义
    // (服务端每笔从 0 重排),所以这张表必须与响应同生共死 —— 放在 fetcher 字段上会让早停掐断的
    // 残留段被下一笔响应同 headerId 的负载灌进来。见 [ResponseParseState] 与 §53。
    val parseState = ResponseParseState()
    // P11-217:解析搬进 [fetchStreamData] 的读流循环(边收边解 + 拿够就停),这里只给 part 回调;
    // 返回值也从「整包字节」变成「实读字节 + 耗时 + 是否早停」。
    // P11-315:请求段一进缓存就唤醒 loader;后继(margin)段继续在后台读,不再拖住出画。
    var requestedDelivered = false
    val resp = fetchStreamData(req, parseState) { type, payload ->
      processPart(type, payload, discard, parseState)
      if (!requestedDelivered &&
        initializedFormats[req.formatItag]?.hasSegment(req.segment) == true
      ) {
        requestedDelivered = true
        onRequestedDelivered()
      }
    }
    // 2026-09-20(无效流量取证,只观测不改口径):本响应里被整段丢弃的媒体字节。
    // 真机三场「预取窗口 = 零可用数据窗口」期间每笔响应丢 7.6–7.9MB,而这些字节照进
    // `recordRealBandwidthSample` → est 一路抬到 32Mbps → 又作为 `bandwidthEstimate` **上报服务端**
    // → 服务端更确信该推高分辨率(恶性闭环)。口径动不动(是否剔出 est/sus/上报)等这个数出来再定。
    if (discard.bytes > 0L) {
      Log.w(
        tag,
        "discarded media: ${discard.bytes}B of ${resp.bytes}B " +
          "(itags=${discard.itags.sorted()}) — 未白名单格式的段整段丢弃",
      )
    }
    // P11-144(取证):一笔响应的「我们请求的档 vs 服务端真正推来的档 + 可用字节」摘要。
    // 材料派/自造派的**格式墙**判据就落在这行:usable=0 且 init/pushed 里没有 req ⇒ 服务端只供别的档。
    Log.i(
      tag,
      "resp summary: req=${req.formatItag} usable=${resp.bytes - discard.bytes}B/${resp.bytes}B " +
        "init=${initializedFormats.keys.sorted()} pushed=${serverPushedVideoItags.sorted()} " +
        "early=${resp.earlyStop} media=${respPacingMediaMs}ms",
    )
    // alpha.67(对齐 LibreTube processPart status==2 `poToken = generatePoToken()` 同步):status=2 在
    // 本响应里出现 → 此处(下个请求发出前)同步重铸 PO token,下个请求一定带新 token → status=3 不再出现。
    // 异步(alpha.66 maybeRefreshPoToken 后台 launch)有竞态:刷新需 ~550ms,下一段请求在此之前发出带旧 token
    // → 撞 status=3 → evict → onPlayerError 全量重载 → 重播前 60s + 音频先出现。看门狗已取消(改动 3),
    // 同步阻塞 loader 线程 ~1s 安全(前方 ~20s lookahead 缓冲兜底,LibreTube 同栈同做法)。
    //
    // P11-102c(single-flight):needsPoTokenRefresh 是 fetcher 实例状态,会话里每个 fetcher 都会
    // 在自己的 status=2 响应后各自重铸——r1928 真机 13:30:04-08 实锤 4 个 fetcher 并发 4 次完整
    // BotGuard mint,token last-write-wins 互相踩 → InvalidPoToken(status=3)整会话死。改走
    // [SabrStreamRegistry.refreshPoTokenSingleFlight]:会话一把锁 + 5s freshness 共铸共复用。
    if (needsPoTokenRefresh) {
      needsPoTokenRefresh = false
      // ── P11-144(2026-09-20):**keep-stale 实验 —— status=2 时不再刷新** ─────────────────────
      // 三次同视频的并排证据(P11-141 把编码修好之后仍然如此):
      //   r2023 LSnM:刷新出 208 字符(**未**解码)→ 紧接着 status=3
      //   r2028 LSnM:同一枚 token(**已**解码 = 154B)→ 紧接着 status=3(`potAge` 极小,不是过期)
      //   r2026 GRbG:同一枚 token(已解码 = 154B)→ 被接受,继续 status=2、媒体照流
      // 即:刷新出的 token 时而被接受时而被判 InvalidPoToken,而**会话开头那枚 88B token 一直是被接受的**
      // (r2028 rn=0 那笔 6.3MB 响应里既有 status=2、也有我们的档与真媒体段)。故本轮把刷新停掉、
      // 保留原 token,用下一笔请求的 status 把两个假设分开:
      //   下一笔 status=1/2 且媒体在流 ⇒ **刷新才是凶手** ⇒ 该做「只在铸出可用 token 时才换」;
      //   下一笔照样 status=3          ⇒ **status=2 是硬处决** ⇒ 方向转「同一条铸造链重铸真 token」。
      val keepAge = System.currentTimeMillis() - poTokenState.currentPoTokenAtMs
      if (!REFRESH_PO_TOKEN_ON_STATUS2) {
        Log.w(
          tag,
          "status=2 但**刻意不刷新**(P11-144 keep-stale 实验)→ keep " +
            "${poTokenState.currentPoToken.size}B (age=${keepAge}ms); 下一笔请求的 status 即判据",
        )
      } else {
        // C 线(2026-09-20):刷新前后都打出 token 字节数。r2023 的判死证据正是「字节数 == 字符数」
        // (= websafe 串没解码就当 token 发出去,服务端 InvalidPoToken/status=3);修好后这里应看到
        // 换上去的字节数 ≈ 原值的 3/4(120 字符→88B / 208 字符→156B),不是等长。
        val before = poTokenState.currentPoToken.size
        val fresh = SabrStreamRegistry.refreshPoTokenSingleFlight(
          entry.poTokenState,
          mint = { entry.refreshPoToken?.invoke() },
        )
        if (fresh != null && fresh.isNotEmpty()) {
          Log.i(
            tag,
            "PO token refreshed on status=2: ${before}B → ${fresh.size}B (websafe base64 已解码)" +
              " → next request uses fresh token",
          )
        } else {
          Log.w(
            tag,
            "PO token refresh null/empty on status=2 (refreshPoToken=${entry.refreshPoToken != null})" +
              " — keep stale ${before}B",
          )
        }
      }
    }
  }

  /**
   * 构造 VideoPlaybackAbrRequest 单流请求体并 POST(对齐 LibreTube fetchStreamData)。
   * 关键差异(修 60s 断崖):bitfield=0(videoFormat 存在时 A+V)/ selectedFormatIds=全部已初始化格式 /
   * bufferedRanges=全部真实 buildBufferedRanges(无 Int.MAX)。
   */
  /** P11-217:一笔流式响应的结果 —— 不再是整包 `ByteArray`(解析已在读流循环里**边收边做**)。 */
  private class StreamResult(val bytes: Long, val elapsedMs: Long, val earlyStop: Boolean)

  /**
   * P11-218:**早停余量**(段数)—— 起播期 0(只等请求段本身),已开播后 1(多等一层)。
   *
   * 依据 [bufferedAheadNoteMs](由视频 chunk source 每次 getNextChunk 喂):
   * - **起播期 `bufAhead <= 0`**:播放器此刻无事可做,早一个段到手就早一拍出画 —— 只等请求段本身。
   *   真机(dev.r2159,4K60)那一笔 `rn=0` 实读 **38.49MB / 6498ms** 才拿到第一个可用段,
   *   而第一段(21.4MB)在 ~29.6s 的响应里更早就完成了;砍掉余量这一段可以直接省下"第二段"的等待。
   * - **已开播**:下一轮续拉要等一个往返,只拿一段会让缓冲在往返期间见底(§5.11.25 那条"差一口气"),
   *   故保留一层余量。
   */
  /**
   * P11-232:**早停余量只对「当前选中的视频档」生效**(其余格式一律 0)。
   *
   * 真机 `logs_live_20261010_003517.log`(dev.r2176,4K)那一笔:
   * ```
   * 00:34:40.549  fetch rn=4 itag=139 seg=5 playerTimeMs=39938     ← 音频请求(目标段仅 60KB)
   * 00:34:40.555  fetch rn=4 starving-fast-fail: bufAhead=5369ms → callCap=8000ms
   * 00:34:45.231  MEDIA_END itag=139 seq=5 bytes=60704            ← 目标段 4.7s 就齐了
   * 00:34:44.122  MEDIA_END itag=315 seq=8 bytes=18446492          ← 同一响应里在推 4K seg 8
   * 00:34:48.565  fetch rn=4 exception: timeout (fail=8009ms)
   * 00:34:48.566  SabrDataSource open: seg=5 itag=139 timeout → evict sid=…   ← 连视频会话一起扔
   * 00:34:54.825  stall detected @pos=37263ms buffered=2%
   * ```
   * 链路:**单流串行**下音频与视频共用一条会话,而 [streamMargin]=1 要求「请求段 **+ 后继段**」——
   * 音频的"后继段"是**下一个音频段**,这笔 POST 里没有 ⇒ 读循环死等,顺手把同一响应里的视频字节
   * (seg 9 = 17.4MB)一起读下去 ⇒ 撞 8s 饥饿上限 ⇒ 读超时 ⇒ `SabrDataSource` evict 整条会话
   * (连同播放器正要消费的视频段)⇒ 视频断流 ⇒ 8s stall 看门狗 ⇒ auto-retry ⇒ ENDED ⇒ 整场重载。
   * ⇒ **一个音频的"多等一段"把唯一的流押在 17MB 视频段上,最后赔掉整条会话。**
   *
   * 音频/非选中档的段都很小(音频 60KB/5.3s),一段就够;视频侧的「多搬一段」(P11-225)完全不动。
   * [selectedVideoItagNote] <= 0(尚未喂到)⇒ 退回原行为,不改变未知态下的语义。
   */
  private fun marginFor(req: SabrSegmentRequest): Long = when {
    req.formatItag == selectedVideoItagNote -> streamMargin(req.formatItag)
    // P11-307:音频/非选中格式**永远** margin=0。原式在 selectedVideoItagNote 尚未喂到时会
    // 让音频也走 streamMargin()=1，于是音频请求去等一个服务端根本没推的"下一个音频段"，
    // 同一响应里的大视频段被一起读下去 ⇒ 撞 8s 饥饿上限 ⇒ evict 整条会话。
    // 未知态的保护只对「视频格式」保留。
    req.formatItag in sessionVideoItags && selectedVideoItagNote <= 0 -> streamMargin(req.formatItag)
    else -> 0L
  }

  /**
   * P11-317(Stage B1):早停余量 = min(档位期望, 水位能覆盖的段数)。
   *
   * 背景:margin 只看档位/水位,不看「这笔响应要多久」。2026-11-10 的两场 4K 真机
   * (dev.r2302/r2304)里,请求段 5~7s 到手、整笔 9~14s,而缓冲只有 5~10s —— 等后继段
   * 把整笔拖过 runway,播放器只能空等。
   *
   * P11-318 修正:handoff 之后 margin 不再拖住请求段交付,只延长后台 drain(预取)。
   * 因此不再用「整笔耗时」逐级降档,而是:缓冲 < 3/4 段墙钟才砍到 0,否则保留档位余量
   * (摊薄 RTT、提高每笔净攒)。证据不足(段数/带宽未知)时保持原档位行为。
   */
  private fun streamMargin(itag: Int): Long {
    // 起播期:只等请求段本身(P11-218 —— 播放器此刻无事可做,早一拍到手早一拍出画)。
    if (bufferedAheadNoteMs <= 0L) return 0L
    // P11-225:≥1440p 一笔**多搬一段**。依据(dev.r2168 实测):4K 一笔只搬 2 段(≈11s 内容)而往返
    // 9.2s ⇒ **净攒只有 +1.8s** ⇒ 水位常驻 6~12s、永远到不了升档门槛要的 20s(「够不到」空转)。
    // 搬 3 段(≈16.5s)⇒ 净攒 +7.3s ⇒ 水位能爬到 20s 量级,升档门槛(见 HeightAware 的 P11-225 地板)
    // 才有意义;代价是单笔响应更大(4K ≈47MB)——流式读 + 早停(P11-217)已让"更大"不再等于"更慢出画"。
    // ⚠️冲突复核(P11-225):**多搬只在"水位有余力"时才做** —— 否则会和饥饿档的单笔上限顶在一起:
    // 4K 3 段 ≈47MB,在 20Mbps 下要 ~19 秒,而饥饿档 `callCap` 只有 12 秒 ⇒ 一笔必被切断
    // (就是 P11-224 刚回退的那个坑换个形式回来)。水位薄时退回 1 段(2 段 ≈31MB/~12s)正好贴住上限。
    val desired = when {
      // P11-318:低档段太小(720p 单段 0.3~1MB),margin=0/1 时每笔请求被 RTT 主导,
      // 实测只有 1~5Mbps,既跑不满带宽也把 est 压低。水位充足时多搬几段摊薄 RTT。
      bufferedAheadNoteMs >= LOW_TIER_FAT_FETCH_MIN_RUNWAY_MS &&
        selectedVideoHeight in LOW_TIER_FAT_FETCH_MIN_HEIGHT..HIGH_TIER_MIN_HEIGHT &&
        !lowHeapDevice -> 3L
      bufferedAheadNoteMs >= HIGH_TIER_FAT_FETCH_MIN_RUNWAY_MS &&
        selectedVideoHeight >= HIGH_TIER_MIN_HEIGHT &&
        !lowHeapDevice -> 2L
      else -> 1L
    }
    val avgBytes = getAverageSegmentBytes(itag)
    val estBps = getRealBitrateEstimate()
    if (avgBytes <= 0L || estBps <= 0L) return desired
    val segWallMs = avgBytes * 8000L / estBps
    // P11-318(修正 P11-317 的保守闸):handoff 之后 margin **不再拖住请求段交付**,
    // 它只延长后台 drain(预取后继段),下一笔请求等 drain 结束才发。因此:
    // - 缓冲还撑得住一段的下载时间 ⇒ 保留档位余量,摊薄 RTT、提高每笔净攒
    //   (同视频对照:旧版 margin=1 的 4K 卡顿频率低于 margin=0 的新版);
    // - 只剩不足 3/4 段墙钟 ⇒ 砍到 0,让下一笔请求尽快发出。
    return if (bufferedAheadNoteMs < segWallMs * 3L / 4L) 0L else desired
  }

  /** P11-317:某 itag 已交付媒体段的平均字节数(与实测消耗码率同一本账);证据不足返回 -1。 */
  private fun getAverageSegmentBytes(itag: Int): Long {
    if (itag <= 0) return -1L
    return synchronized(measuredLock) {
      val st = measuredTracks[itag] ?: return -1L
      if (st.segs <= 0L || st.bytes <= 0L) return -1L
      st.bytes / st.segs
    }
  }

  /**
   * P11-234:**小堆设备不做「多搬」**(见 §40.12)。
   *
   * 真机取证(同一份代码、同一协议、同一段大小):4K 大段的「字节到手 → 交给播放器」在 TV 上
   * 2.5~18s、在移动端亚秒级 ⇒ 差别只在堆/GC。而 P11-225 的「≥1440p 一笔多搬一段」把单笔
   * 从 ~14MB 提到 ~26~40MB,GC 窗口更长 ⇒ 尾巴从 r2168 的 5s 级拉到 alpha.14 的 **10~22s** 级。
   * 即:**多搬在 720p/1080p 是赚的(1.26MB 装载 0.15s),在 4K 上净亏。**
   *
   * 判据用**进程位宽 + 堆上限**(core 层拿不到 Context,不引 Android UI 依赖):
   * 32 位进程堆上限 ~448MB(真机 GC 日志 `448MB/448MB` 顶格)、无压缩指针,GC 明显更慢。
   */
  private val lowHeapDevice: Boolean by lazy {
    !android.os.Process.is64Bit() || Runtime.getRuntime().maxMemory() < LOW_HEAP_MAX_BYTES
  }

  /**
   * P11-224:**本笔的「静默」上限**(ms)—— 「多久没有新字节」,不是整调用上限。
   *
   * 余量逻辑的**正确落点**在这里:`readTimeout` 语义是「多久没有新字节」(每收到一字节即重置),
   * 所以**慢滴有字节在传时它不会触发** ⇒ 不会被误切;而真挂死(零字节)时,它按缓冲余量提前切断
   * (缓冲只剩一半就说明等不起了)。下限 [MinStarvingCallTimeoutMs]=3s(往返的物理下限)。
   *
   * 为什么**不能**把这个逻辑放在整调用上限上(P11-223①的教训,dev.r2167 实测):那会把
   * 4K/1440p 的**大段慢传**(本来就 7~13 秒)在 3 秒时切掉,而每次读超时都会
   * `SabrDataSource … timeout → evict sid=…`(真机 15 次)⇒ 会话反复被扔 ⇒ error-retry。
   */
  private fun sabrSilenceTimeoutMsFor(): Long =
    if (bufferedAheadNoteMs > 0L) {
      minOf(SabrSilenceTimeoutMs, (bufferedAheadNoteMs / 2).coerceAtLeast(MinStarvingCallTimeoutMs))
    } else {
      SabrSilenceTimeoutMs
    }

  /**
   * P11-217:**本笔响应是否已经拿够**(请求段 + [streamMargin] 层余量都已入库)⇒ 可以停止读流。
   *
   * init 请求(`req.segment <= 0`)以"本响应推来的第一个媒体段"为基准 —— 锚(P11-213/215)已经保证
   * 它落在播放头附近,所以第一个媒体段正是播放器要的那一段。
   */
  private fun streamNeedSatisfied(req: SabrSegmentRequest, state: ResponseParseState): Boolean {
    val f = initializedFormats[req.formatItag] ?: return false
    val want = if (req.segment <= 0L) {
      f.downloadedSegments.keys.filter { it > 0L }.minOrNull() ?: return false
    } else {
      req.segment
    }
    val margin = marginFor(req)
    // ── P11-315 / P11-390:「请求段已到手」的口径 ───────────────────────────────────────────
    // P11-315 加 `bufferedSegments` 是为了兜住「早交付后 loader 把段从 downloadedSegments 取走」
    // (否则早停永远等不到,白读整笔响应)。但那是个**跨响应**的集合:它只说明「播放器以前取走过这一段」,
    // 不说明**本笔响应**把它读全了 —— 于是出现 r2471 10:14:18 那种情况:302 seg339 在 rn=8 已经交付过、
    // 进了 bufferedSegments;rn=9 再请求同一段(切档后的新 chunk),响应刚开头就被判「已到手」早停
    // (实读 524603B / 声明 940209B),段没读全没有入库 ⇒ `no seg 339 itag 302 … [cached=[] buffered=[339]]`
    // ⇒ 重试 ⇒ 缓冲见底 stall 整场重载。
    // 新口径:请求段只认「本笔响应把它读全了」([ResponseParseState.completed])或仍在 downloaded 里;
    // 后继段才允许用 bufferedSegments(那份数据确实已被播放器持有,不必再等)。
    fun haveRequested(seq: Long): Boolean =
      state.completed(req.formatItag, seq) || f.downloadedSegments.containsKey(seq)
    fun haveSuccessor(seq: Long): Boolean =
      haveRequested(seq) || f.bufferedSegments.containsKey(seq)
    return haveRequested(want) && (margin <= 0L || haveSuccessor(want + 1L))
  }

  /**
   * P11-328:只判「请求段本身」是否到手(不含早停要求的后继段)。
   * 用于「请求段到手后最多等后继段 5s」的计时起点;与 [streamNeedSatisfied] 共用同一 want 口径。
   */
  private fun streamRequestedSatisfied(req: SabrSegmentRequest, state: ResponseParseState): Boolean {
    val f = initializedFormats[req.formatItag] ?: return false
    val want = if (req.segment <= 0L) {
      f.downloadedSegments.keys.filter { it > 0L }.minOrNull() ?: return false
    } else {
      req.segment
    }
    // P11-390:同 [streamNeedSatisfied] —— 不看 bufferedSegments(那是别的响应留下的记号)。
    return state.completed(req.formatItag, want) || f.downloadedSegments.containsKey(want)
  }

  private suspend fun fetchStreamData(
    req: SabrSegmentRequest,
    state: ResponseParseState,
    onPart: (type: Int, payload: ByteArray) -> Unit,
  ): StreamResult {
    // P11-306:响应作用域的 pacing 计数(见字段注释);只记视频媒体请求,init/音频不参与。
    respPacingItag =
      if (req.segment > 0L && req.formatItag in sessionVideoItags) req.formatItag else 0
    respPacingSeg = req.segment
    respPacingMediaMs = 0L
    respPacingRequestedDelivered = false
    // 2026-09-20(服务端 backoff 不入账,见 recordFetchGap):本次睡眠是**服务端 NEXT_REQUEST_POLICY
    // 要求我们等的**,不是链路供给不足——时长要原样剔除,否则被计成 bytes=0 样本把 est 拽低。
    var serverBackoffSleepMs = 0L
    backoffTime?.let { backoff ->
      val sleep = min(backoff.toLong(), MAX_BACKOFF_SLEEP_MS)
      Log.i(tag, "fetchStreamData: sleeping backoff $backoff ms (capped $sleep) before request")
      delay(sleep)
      serverBackoffSleepMs = sleep
      backoffTime = null
    }

    val now = System.currentTimeMillis()
    entry.diagRequestCount.incrementAndGet() // P11-102d 会话级请求计数(status=3 取证)
    val lastMs = lastRequestMs.get()
    val elapsed = if (lastMs > 0L) (now - lastMs).coerceAtLeast(0L) else 0L

    val playerTimeMs = req.segmentStartTimeMs
    // alpha.83 诊断(forceSessionVideoItag):强制视频轨用**会话选中的** videoFormatId,跳过 selectFormat 按
    // 声明 itag 重选——证伪"某 itag 是 RELOAD 根因"红绯鱼。锁死后若仍 RELOAD → 根因在 ustreamerConfig 来源
    // 不在 itag(见 Piped 后端方案)。仅 Piped 路径默认开 / NewPipe 手动开;否则 videoFormat 由 selectFormat 设。
    if (entry.forceSessionVideoItag && session.videoFormatId.itag != 0) {
      videoFormat = session.videoFormatId
    }
    val selected = initializedFormats.values.map { SabrProto.encodeFormatId(it.id.itag, it.id.lastModified, it.id.xtags) }
    // P11-111(PipePipe-exact bufferedRanges):PipePipe Track.bufferedThrough = next-1——每轨只报到
    // 请求段的前一段,服务端多段推送的预取缓存**不上报**。我们此前把预取缓存全量上报(一次 range
    // 覆盖 30-70s):6s 墙钟在协议里"已缓冲"60s+ → 服务端播放进度语义破坏 → ~60s 服务窗口撞墙
    // (status=2 nag → status=3;GoogleVideo#52 downloader 实锤同一窗口,token 无关)。
    // 请求轨截到 req.segment-1;init(req.segment=0)→ 全空(对齐 FT rn=0-5 无 ranges)。
    // 其他轨维持自身缓存形态(其 loader 前沿=其自身 next)。P11-92 已实证:裁掉后服务端回落
    // playerTimeMs 判、从目标段起推,不会破坏推送游标。
    // P11-130(升档预加载):预取档**不报缓冲**(报"没有" = 请把数据推给我),否则服务端按我们的
    // bufferedRange 判「已给过」就不再推。其余轨维持自身缓存形态(P11-92 已实证裁掉当前轨不破坏推送游标)。
    val prefetchActive = activePrefetchItag()
    val graceSource = graceSourceItag
    val lastDelivered = lastDeliveredVideoItag
    val selectedVideo = videoFormat?.itag
    val bufferedRanges = initializedFormats.values
      // P11-281:切换中的旧档不报缓冲(它还在供 chunk,但缓冲尾不能拖服务端游标,同 P11-92 口径)。
      // P11-286:最后交付档若不是当前选中档(播放器还没切过去),同样不报 —— 但它是选中档时照常报。
      .filter {
        it.id.itag != prefetchActive && it.id.itag != graceSource &&
          !(it.id.itag == lastDelivered && it.id.itag != selectedVideo)
      }
      .flatMap { fmt ->
        val cap = if (fmt.id.itag == req.formatItag) req.segment.toLong() else Long.MAX_VALUE
        fmt.buildBufferedRanges(cap)
      }
    val audioEnc = audioFormat?.let { SabrProto.encodeFormatId(it.itag, it.lastModified, it.xtags) }
    val videoEnc = videoFormat?.let { SabrProto.encodeFormatId(it.itag, it.lastModified, it.xtags) }
    // P11-130:把预取候选档一起报为 preferred —— 服务端在同一响应里把它的 init(+段)推回来,
    // 缓存进 initializedFormats ⇒ 切档那一刻 getNextSegment 直接命中缓存,不必现拉(真机实测切档
    // 现拉要 2.5–7.2s:新档 init 往返 + 新档首段 2.3–7.2MB)。
    val prefetchEnc = prefetchActive
      ?.takeIf { it != videoFormat?.itag }
      ?.let { pf -> session.videoFormats.firstOrNull { it.itag == pf } }
      ?.let { SabrProto.encodeFormatId(it.itag, it.lastModified, it.xtags) }
    val (activeCtxs, unsentCtxTypes) = session.prepareSabrContexts()
    val streamerContext = StreamerContextInput(
      clientInfo = session.clientInfo,
      // 2026-09-20(A1 身份对齐):材料 clientInfo 原样发在 typed 之后 ⇒ 合并语义下材料赢
      // (clientName=2/MWEB、deviceMake=google、deviceModel=pixel 7、f1=zh_CN 全落地,零猜测)。
      materialClientInfoBytes = session.leadingClientInfoBytes,
      poToken = poTokenState.currentPoToken,
      playbackCookie = session.playbackCookie,
      sabrContexts = activeCtxs,
      unsentSabrContexts = unsentCtxTypes,
    )
    val vHeight = videoFormat?.height ?: 0
    // alpha.16(对齐 LibreTube setAudioTrackId):当前选中音轨 id(audioTrack.id,如 "en.4")。
    // 按 itag 命中 session.audioTracks 里当前音频格式那条;单音轨视频 resolver 折叠成 "default"(audioTrackId
    // 为 null),对齐 LibreTube 发空串("" 而非 "default")——多音轨视频(如 jNl6YkkzKxw 5 音轨)发真实 id。
    val audioTrackId = session.audioTracks.firstOrNull { it.formatId.itag == audioFormat?.itag }?.id
      ?.takeIf { it != "default" } ?: ""
    // P11-104(WEB-SABR 请求体对齐 FreeTube 实测形状):FreeTube HAR(2026-09-15 bundle.har,门控视频
    // KXXZbbnm9t0 全 31 请求逐字节解码)显示 WEB 客户端请求体只含 clientAbrState{16 lastManualResolution/
    // 18 viewportW/19 viewportH/21 sticky/23 bandwidthEstimate(真实值)/28 playerTimeMs/35 playbackRate/
    // 40 bitfield(仅 audio=1,video 省略=默认 0)}+ selected/buffered/ustreamer/preferred + streamerContext
    // {clientInfo **仅 4 字段**(clientName/version/osName/osVersion),poToken,cookie};全部零值/布尔默认
    // **省略不写**。同一 token(90B)全会话不变一路播到 playerTimeMs=138240——服务端不 nag。
    // 我们此前:12 字段 clientInfo + 显式零值(timeSince*/visibility/drc/voiceBoost/audioTrackId="")
    // + bandwidthEstimate=0 → 服务端从首请求起 status=2 nag、playerTimeMs≥60s 升 status=3
    // (r1933:sessAgeMs=7.8s 实锤,判据是播放位置非会话墙钟)。visionOS 路径(能播)不动,webShape
    // 仅对 clientName=1(WEB)生效。
    val webShape = session.clientInfo.clientName == 1
    // P11-167:real est 现在可能返回 **-1**(「证据不足」,见 getRealBitrateEstimate 的说明)——
    // 上报服务端的 `bandwidthEstimate` 不能是负数,按既有口径(无证据即 0)夹一下,不改上传语义。
    val bwEstimateBps = getRealBitrateEstimate().takeIf { it > 0L } ?: 0L
    // 2026-09-20(A2 形状对齐):会话带 harvest 材料 ⇒ **只发动态字段**,静态部分全部留 null 由材料那份
    // 原始 f1 提供(它作为本请求 f1 之前的一份发出,见 SabrRequestInput.leadingClientAbrStateBytes)。
    //
    // 为什么这样切:静态(身份/能力/偏好——viewport/sticky/lastManualRes/bitfield/drc/visibility/
    // flexible/voiceBoost/audioTrackId)以材料为准 = 与浏览器逐字段一致,且不必猜那 ~11 个未建模字段;
    // 动态(进度/计时——playerTimeMs/bandwidthEstimate/各 timeSinceLast*/elapsedWall/playbackRate)必须
    // 我们给当前值:材料那份是**采集那一刻的快照**(它的 playerTimeMs=0),照抄等于向服务端谎报播放进度。
    // 编码器本就跳过 null ⇒ 合并结果 = 材料的静态 + 我们的动态,不需要任何字段级滤波。
    val materialAligned = session.leadingClientAbrStateBytes != null
    // 2026-09-20(位置锚,见 notePlaybackPositionMs):init 请求的 `playerTimeMs` 按定义为 0,改用**真实
    // 播放位置** —— 否则服务端从 seg 0 起推,而续播/切档/重载时要的是当前位置附近(r2017 真机:
    // `MEDIA_END seq=0..4` 全是片子开头 → 请求段与推送游标对不上 → no seg 死循环)。
    //
    // P11-213(2026-10-09):**从「仅材料会话」放开到所有形状**。起因是真机 `logs_live_20261009_092351.log`:
    // 手动切 2160p(续播 15657)→ 重建会话 → init 请求依旧 0 → 服务端推 `seq=1..4`(0→21.6s,49.9MB),
    // **其中只有 25.2MB 落在播放头之后**(`bufS=6.9`),一个 11.7 秒的往返全花在废内容上,随后一笔被
    // 服务端吊住就必然饿死;08:49 那场续播 301276 更是**整包全废**。而续播点不变 ⇒ 每轮重载都废同样多。
    // 之所以敢放开:①中段请求**本来就对齐**(实测 `fetch rn=4 itag=315 seg=72` → 推 `seq=72,73`),
    // 所以只动 init 这一笔;②alpha.36/alpha.39 两次翻车是**全局**改 `playerTimeMs` 语义(中段一起改坏,
    // 服务端对 seq=2 永远重发 seq=1 ⇒ 5/10s 断崖),这里不碰中段;③材料会话早已用同一机制验证过。
    // 阈值 [InitPositionAnchorMinMs]:从 0 开始播的场次(位置≈0)保持原样(web 省略字段 / libre 写 0)。
    //
    // P11-215(2026-10-09 真机 dev.r2154):**会话第一个请求那一笔锚不上** —— 它早于任何 `getNextChunk`,
    // 那时 [playbackPositionNoteMs] 还是 0(seek 未落定)⇒ 被 5s 阈值挡住 ⇒ 服务端照样 `seq=1..4` 从 0 推
    // (49.9MB / 29.3 秒,随后 26 秒启动看门狗 evict)。故补一条**已知输入**兜底:建会话时由
    // [SabrMediaPeriod.prepare] 种入的 [sessionStartPositionMs]。优先级:实时播放头 > 续播位置,
    // 且后者**用一次即失效**(只服务会话首包;否则用户 seek 回开头后,换档 init 会被锚到很久以前的点)。
    // P11-216:sessionStart 的**有效期末端** = 播放头注入口第一次变有效(说明播放已经起来)。
    //
    // 为什么不能"用一次即失效"(P11-215 初版):会话首包其实是 **A/V 两条 init 各发一次**
    // (真机 dev.r2155 10:25:14 音频 init 先吃掉种子 ⇒ 18 秒后的视频 init `sessionStart=-1` ⇒ 又推
    // `seq=1..4` / 49.9MB)。以「播放头有效」为界既能覆盖两条 init,又能在此后失效 ——
    // 且失效**不会削弱覆盖**:播放头一旦有效,它自己就是优先级更高的锚(见下),
    // 而用户中途 seek 回开头(播放头 <5s)时也不再回退到旧的续播点(避免锚到很久以前)。
    if (playbackPositionNoteMs >= InitPositionAnchorMinMs) sessionStartPositionMs = -1L
    val playheadAnchor = playbackPositionNoteMs.takeIf { it >= InitPositionAnchorMinMs }
    val sessionAnchorUsable = if (playheadAnchor == null) {
      sessionStartPositionMs.takeIf { it >= InitPositionAnchorMinMs }
    } else null
    val noteAnchor = playheadAnchor ?: sessionAnchorUsable
    val positionAnchorMs = if (playerTimeMs == 0L) noteAnchor else null
    if (positionAnchorMs != null) {
      Log.i(
        tag,
        "P11-213 init 位置锚: playerTimeMs=$positionAnchorMs(替代 0) " +
          "shape=${if (materialAligned) "material" else if (webShape) "web" else "libre"} " +
          "src=${if (playheadAnchor != null) "playhead" else "sessionStart"}",
      )
    } else if (playerTimeMs == 0L) {
      // P11-215(诊断,原只加在 material 分支 ⇒ 本轮只能靠"没有那行"反推):把锚没生效的原因打出来。
      Log.i(
        tag,
        "P11-213 init 位置锚未生效: playerTimeMs=0 但 note=${playbackPositionNoteMs}ms " +
          "sessionStart=${sessionStartPositionMs}ms(均 < ${InitPositionAnchorMinMs}ms) " +
          "shape=${if (materialAligned) "material" else if (webShape) "web" else "libre"}",
      )
    }
    // P11-380:Pipe(MWEB) 续播对齐 PipePipe(YoutubeSabrRequestHelper.buildMediaRequest):
    // PipePipe 的 `includePlaybackState = followUp || playerTimeMs > 0 || bufferedRanges 非空` ——
    // 续播首包的顶层 field4 与 clientAbrState.field28 **同为续播位置**(此前我们 f4=段起点 0、
    // f28=位置锚 231000,两字段错位);0 起播首包按 PipePipe 省略 f4;后续请求 f4=段起点(与 f28 同值)。
    // 只改 Pipe(MWEB, clientName=2)形状;visionOS/NewPipe(pot-less)路径保持原样。
    val effectivePlayerTimeMs = playerTimeMs.takeIf { it != 0L } ?: positionAnchorMs ?: 0L
    val pipeMwebShape = session.clientInfo.clientName == 2
    val pipeIncludePlaybackState = pipeMwebShape &&
      (requestNumber.get() > 0 || effectivePlayerTimeMs > 0L || bufferedRanges.isNotEmpty())
    val clientAbrState = if (materialAligned) {
      ClientAbrStateInput(
        bandwidthEstimate = bwEstimateBps.takeIf { it > 0 } ?: 1_000_000L,
        playerTimeMs = playerTimeMs.takeIf { it != 0L } ?: positionAnchorMs,
        timeSinceLastManualFormatSelectionMs = lastManualFormatSelectionMs?.let { now - it } ?: 0L,
        timeSinceLastSeekMs = lastSeekMs?.let { now - it } ?: 0L,
        elapsedWallTimeMs = elapsed,
        timeSinceLastActionMs = lastActionMs?.let { now - it } ?: 0L,
        playbackRate = req.playbackSpeed,
        // 2026-09-20(A3,修 `sabr.no_audio_selected`):**这两个属于「请求语义」不属于「身份」**,
        // 必须是我们自己的值,不能继承材料那份 —— 上一轮把它们一起交给材料是切错了类。真机 r2014 实证:
        // 材料会话的判决从 `InvalidPoToken(status=3)`(身份/token 无效,硬死)变成
        // `SABR Error type=sabr.no_audio_selected code=3`(语义错误)—— 身份那层已经过了,缺的就是这个。
        // 依据:①本仓库既有约定 `bitfield = if (videoFormat == null) 1 else 0`,**0 = A+V**(材料那份是 3,
        // 语义未知);②错误名字面指向音轨选择,而单音轨视频我们本就该发 `audioTrackId=""`
        // (LibreTube 同款,见上方 alpha.16 注释),材料那份没有 69 是**它的**状态,不是我们要的。
        // 两者都在材料之后发出 ⇒ 合并语义下我们赢(见 SabrRequestInput.leadingClientAbrStateBytes)。
        enabledTrackTypesBitfield = if (videoFormat == null) 1 else 0,
        audioTrackId = audioTrackId,
      )
    } else if (webShape) {
      ClientAbrStateInput(
        lastManualSelectedResolution = max(vHeight, 360),
        clientViewportWidth = 640,
        clientViewportHeight = max(vHeight, 360),
        stickyResolution = max(vHeight, 360),
        // P11-109(字节级 diff):FreeTube 的 bandwidthEstimate **恒有**(init=1400000 默认值)。
        bandwidthEstimate = bwEstimateBps.takeIf { it > 0 } ?: 1_000_000L,
        // P11-109:playerTimeMs=0 时省略(init 请求)——FreeTube rn=0-3 的 f28 全缺席,
        // 我们此前显式写 0(proto2 存在语义下=「会话已开始计时」,疑为 status=2 从首请求起 nag 触发点)。
        // P11-213:续播场次的 init 用位置锚(见上);从 0 开始播时 positionAnchorMs=null ⇒ 仍省略,
        // P11-109 的原意(不在首请求显式写 0)保持不变。
        playerTimeMs = playerTimeMs.takeIf { it != 0L } ?: positionAnchorMs,
        playbackRate = req.playbackSpeed,
        enabledTrackTypesBitfield = if (videoFormat == null) 1 else null, // video→省略(=0,FreeTube 同)
      )
    } else {
      ClientAbrStateInput(
        timeSinceLastManualFormatSelectionMs = lastManualFormatSelectionMs?.let { now - it } ?: 0L,
        lastManualSelectedResolution = max(vHeight, 360),
        clientViewportWidth = 640,
        clientViewportHeight = max(vHeight, 360),
        stickyResolution = max(vHeight, 360),
        clientViewportIsFlexible = false,
        // P11-380:Pipe(MWEB) 对齐 PipePipe 的 includeFollowUpState 门控——0 起播首包省略 f23;
        // 续播/后续请求报实测带宽估计(PipePipe 报 session.bandwidthEstimate,>0 才写)。
        bandwidthEstimate = if (!pipeMwebShape) 0L
          else if (!pipeIncludePlaybackState) null
          else bwEstimateBps.takeIf { it > 0L },
        // 请求体 playerTimeMs = 段起点(对齐 LibreTube setPlayerTimeMs(segmentStartTimeMs))
        // P11-213:续播场次的 init 段起点=0 时改用位置锚(见上),否则服务端从 seg 0 起推、首包一半作废。
        playerTimeMs = effectivePlayerTimeMs,
        timeSinceLastSeekMs = lastSeekMs?.let { now - it } ?: 0L,
        visibility = 1,
        playbackRate = req.playbackSpeed,
        elapsedWallTimeMs = elapsed,
        timeSinceLastActionMs = lastActionMs?.let { now - it } ?: 0L,
        // alpha.64 单流:bitfield=0(A+V,videoFormat 存在时)。alpha.63 双流用 2(VIDEO_ONLY)/1(AUDIO_ONLY)
        // 是 60s 断崖根因——服务端双流模型在 ~60s 边界软拒。单流 bitfield=0 对齐 LibreTube。
        enabledTrackTypesBitfield = if (videoFormat == null) 1 else 0,
        drcEnabled = false,
        enableVoiceBoost = false,
        audioTrackId = audioTrackId,
      )
    }
    val clientInfo = if (webShape) {
      // P11-104:FreeTube WEB clientInfo 仅 4 字段(HAR 实测)——多余设备指纹字段
      //(deviceMake/Model、acceptLanguage/Region、screen、formFactor、utcOffset、timeZone)全部去掉。
      session.clientInfo.copy(
        deviceMake = null, deviceModel = null, acceptLanguage = null, acceptRegion = null,
        screenWidthPoints = null, screenHeightPoints = null, screenPixelDensity = null,
        clientFormFactor = null, androidSdkVersion = null, screenDensityFloat = null,
        utcOffsetMinutes = null, timeZone = null,
      )
    } else {
      session.clientInfo
    }
    val input = SabrRequestInput(
      clientAbrState = clientAbrState,
      // 2026-09-20(A2 形状对齐):材料会话带原始 client_abr_state ⇒ 作为本请求 f1 之前的一份发出,
      // 我们没建模的字段(浏览器 MWEB 那 ~11 个)原样保留,标量由下面这份覆盖。非材料会话为 null,零影响。
      leadingClientAbrStateBytes = session.leadingClientAbrStateBytes,
      selectedFormatIds = selected,
      bufferedRanges = bufferedRanges,
      // P11-109(字节级取证):FreeTube 31 个请求**从无顶层 playerTimeMs(field4)**——只放
      // clientAbrState.f28。我们此前每请求都显式发 f4(alpha.28 visionOS 服务端模型的结论,
      // visionOS 路径保留);webShape 对齐 FreeTube 整体不发。
      // P11-380:Pipe(MWEB) 对齐 PipePipe includePlaybackState —— 续播首包 f4=位置锚(与 f28 一致),
      // 0 起播首包省略 f4(此前这里发 0),后续请求 f4=段起点。
      playerTimeMs = when {
        webShape -> null
        pipeMwebShape -> if (pipeIncludePlaybackState) effectivePlayerTimeMs else null
        else -> playerTimeMs
      },
      videoPlaybackUstreamerConfig = session.ustreamerConfig,
      // 2026-09-20(A4a,修 `sabr.no_audio_selected`):**材料会话不发 preferred\***。
      //
      // 依据(真机 r2015 `logs_live_20260920_172632.log` + 字节对比):浏览器那条**被服务端 200 接受**的
      // SABR 请求,body 里**只有三组字段** `{f1 clientAbrState, f5 ustreamerConfig, f19 streamerContext}` ——
      // 一个 `preferred*` 都不带;而我们比它多出 f16/f17,且恰好带着「我要 itag140」。而那份材料的
      // 会话本是围绕 **itag251(Opus)** 建的(材料解码 `audio=itag251`)⇒ 我们在一个 251 的会话里
      // 报「偏好 140」,服务端回的字面就是 `sabr.no_audio_selected`。
      //
      // 语义上也站得住:`preferred*` 是「额外点名要哪一档」的**提示**,而 SABR 材料会话本来就是
      // **服务端主导**(服务端按 ustreamerConfig + CAS 决定推什么);`selectedFormatIds` / `bufferedRanges`
      // 才是我们播放器的真实状态,仍照常发。顺带:预取(P11-130)在材料会话里也一并停用 —— 它本就
      // 已判定无效且会抢响应预算,停用只赚不亏。
      preferredAudioFormatIds = if (materialAligned) emptyList() else listOfNotNull(audioEnc),
      preferredVideoFormatIds = if (materialAligned) emptyList() else listOfNotNull(videoEnc, prefetchEnc),
      preferredSubtitleFormatIds = emptyList(),
      streamerContext = streamerContext.copy(clientInfo = clientInfo),
    )
    val body = SabrProto.encodeVideoPlaybackAbrRequest(input)
    val rn = requestNumber.getAndIncrement()
    lastRequestMs.set(now)
    val url = "${session.sabrUrl}&rn=$rn"
    Log.i(tag, "fetch rn=$rn itag=${req.formatItag} seg=${req.segment} playerTimeMs=$playerTimeMs shape=${if (webShape) "ft" else "libre"} bitfield=${clientAbrState.enabledTrackTypesBitfield ?: 0} selectedFmts=${selected.size} bufferedRanges=${bufferedRanges.size} pot=${poTokenState.currentPoToken.size}B potAgeMs=${System.currentTimeMillis() - poTokenState.currentPoTokenAtMs} silence=${sabrSilenceTimeoutMsFor()}ms cookie=${session.playbackCookie != null && session.playbackCookie!!.isNotEmpty()} contexts=${activeCtxs.size}/${unsentCtxTypes.size} bw=${bwEstimateBps}bps body=${body.size}B" +
      // P11-213(诊断):init 请求的 `playerTimeMs` 打的是**段起点**(恒 0),而真正进 body 的是位置锚 ——
      // 不打出来就会和 `P11-213 init 位置锚` 那行自相矛盾(续播场次 body 里带的其实是播放位置)。
      (if (positionAnchorMs != null) {
        " anchor=$positionAnchorMs(进 body f4=${input.playerTimeMs} f28=${clientAbrState.playerTimeMs})"
      } else "") +
      // P11-197 诊断(请求节奏,见 docs/youtube-sabr-abr-upshift-notes.md §39.8):把「距上一笔响应
      // 完成多久」与「发请求那一刻的前方缓冲」打在请求行上。真机 `logs_live_20261005_193932.log`
      // 19:07:31 那次 stall 的形状是「上一笔 61MB(≈21s 4K 媒体)到手的 17s 后才发下一笔请求,
      // 那笔往返 7.9s 直接踩在缓冲 0 上」—— 这两个数就是「读前量够不够」的直接证据,ABR 闸怎么调
      // 都改不了它。sincePrevRespMs=-1 表示本会话还没有过完成的响应。
      " sincePrevRespMs=${if (lastFetchEndMs > 0L) System.currentTimeMillis() - lastFetchEndMs else -1} bufAheadMs=$bufferedAheadNoteMs")
    // P11-108(字节级取证):WEB 会话前 2 个请求 dump body hex + token hex——与 FreeTube HAR
    // (tmp/bundle.har,已解码)逐字节对比用。协议层已全对齐(P11-104..107)仍 nag,剩最后
    // 检查手段:本地 diff 真实字节。
    //
    // 2026-09-20(修取证工具本身):**原来"单行 ~3.3KB 可容纳"的判断是错的** —— 真机实测 bodyHex
    // 在 3851 字符处被 logcat 截成半截(奇数长度),而丢掉的正是 body **最后**的 `streamerContext`
    // (clientInfo / poToken / playbackCookie = 身份段)——恰恰是「能通 / 必死」最可能的差异所在,
    // 导致逐字段对比结构上永远看不到想问的那一段。改**分片**:~1800 字符/行(前缀 + 1800 hex =
    // ~1.9KB,留足 logcat 单行上限余量),首片带 part=i/n 与 potHex 便于拼接。旧 grep
    // (`WEBREQDUMP rn=N potHex=… bodyHex=…`)仍命中首片,不破坏既有用法。
    if (webShape && rn <= 1) {
      val hex = body.joinToString("") { "%02x".format(it) }
      val potHex = poTokenState.currentPoToken.take(160).joinToString("") { "%02x".format(it) }
      val chunk = 1800
      val parts = (hex.length + chunk - 1) / chunk
      for (i in 0 until parts) {
        val seg = hex.substring(i * chunk, minOf((i + 1) * chunk, hex.length))
        Log.i(
          tag,
          if (i == 0) "WEBREQDUMP rn=$rn part=1/$parts potHex=$potHex bodyHex=$seg"
          else "WEBREQDUMP rn=$rn part=${i + 1}/$parts bodyHex=$seg",
        )
      }
    }

    val request = Request.Builder()
      .url(url)
      .post(body.toRequestBody("application/x-protobuf".toMediaType()))
      .header("accept-encoding", "identity")
      .header("accept", "application/vnd.yt-ump")
      .header("User-Agent", session.userAgent)
      // alpha.79:cookie/visitor 可空——空串=不带(对齐 LibreTube 无 HTTP cookie,靠 protobuf)。非空才带。
      .apply {
        if (session.cookieHeader.isNotBlank()) header("Cookie", session.cookieHeader)
        if (session.visitorData.isNotBlank()) header("X-Goog-Visitor-Id", session.visitorData)
        // P11-382: Pipe 原版链 SABR POST 只有 PipePipe 的 4 个头，不带 Origin/Referer。
        if (!session.minimalPostHeaders) {
          header("Origin", "https://www.youtube.com")
          header("Referer", "https://www.youtube.com/")
        }
      }
      .build()
    val t0 = SystemClock.elapsedRealtime()
    // alpha.9Z:发请求前快照 gap 起点(上次 fetch 结束)与当时的缓冲水位,供 gap 计时(见 recordFetchGap)。
    // lastFetchEndMs/t0Wall 均为墙钟(与 lastSeekMs/lastManualFormatSelectionMs 同源可比);gap 时长也用
    // 墙钟差值,跳变时 fetchStartMs<=prevFetchEndMs 守卫自然跳过该样本,不产生错误样本。
    val t0Wall = System.currentTimeMillis()
    val prevFetchEndMs = lastFetchEndMs
    val prevSeekMs = lastSeekMs
    val prevManualMs = lastManualFormatSelectionMs
    val runwayMs = bufferedAheadMsAtLastFetch
    // P11-221:实读字节数提到 try 之外 —— catch 也要用它判「有请求没回复」。
    var readBytes = 0L
    // P11-328:请求段(不含后继段)到手的墙钟;0=还没到手。供「后继段等待上限」。
    var requestedReadyAtMs = 0L
    // P11-319(诊断,取证后删):区分「延迟型(服务端响应慢)」与「带宽型(吞吐真不够)」。
    // firstByteMs = 请求发出 → 首个正文字节;body = 首字节 → 本次读结束。
    // bodyRate = 正文吞吐(剔除首包等待);pace = 交付媒体时长 / 墙钟耗时(>1 = 服务端供得比播放快)。
    var firstByteMs = 0L
    return try {
      // P11-305:本笔在途请求的进度起点(供 stall 看门狗估算 ETA,见 [getInFlightVideoEtaMs])。
      noteInFlightStart()
      // P11-330:在途证据只对**视频请求**生效;音频请求响应里顺带推的视频段不算。
      inFlightRequestIsVideo = req.formatItag in sessionVideoItags
      // P11-134:SABR POST **整调用上限**。playback client 是 `callTimeout(0)`(为不切掉长分片),
      // 只有 per-read 15s ⇒ 服务端「慢滴」(每次 read 都在 15s 内挤一点)时**永不超时**。
      // 真机 2026-09-20 13:32 就是这样挂死的:`fetch rn=2` 发出后既无 REAL 也无 exception,缓冲耗尽、
      // 播放冻在 34.5s 达 54 秒。给整调用一个上限后,挂死的请求会被切断 → IOException →
      // 已有的 onPlayerErrorChanged error-retry 链接管(那条链本身是好的,缺的只是「谁来触发它」)。
      //
      // ── P11-153(③,2026-09-20 r2048 TV 真机):**上限按档高自适应,低档不再等满 40 秒** ────────
      // 那场 23:15:59 之后的 33 秒里**一个新请求都没发**(慢滴占着单并发许可),而整调用上限是 40s
      // ⇒ 用户在第 33 秒手动退出 —— 也就是说**冻结时长 ≈ 40s 上限本身**。但 40s 是 P11-134 为
      // **4K 大段**(实测 28.2s)留的余量,不能一刀切小。故按**本次请求的档高**分档:
      //   ≥1440p:保留 [SabrCallTimeoutMs](40s,大段合法慢)
      //   ≤1080p:收紧到 [SabrCallTimeoutMsLow](18s)——低档段小,慢滴到这个量级已无供给价值,
      //          早切早让 error-retry 链接管(4K 大段不受影响)。
      val reqHeight = session.videoFormats.firstOrNull { it.itag == req.formatItag }?.height ?: 0
      // P11-173:饥饿快切 —— 缓冲已知见底(< SabrStarvingBufferMs)时把整调用上限收到 8s/12s。
      // 这条通道存在的唯一理由:让请求在 **8s stall 看门狗把整场重载之前**失败,把「零字节/慢滴」
      // 变成一笔失败样本喂带宽计(recordRealBandwidthFailure)⇒ ABR 有机会先降档自救。
      // 只对「已开播之后」的请求生效:起播期水位恒为 0,而首包偶发 16~20s 是常态(P11-160),
      // 那种情况该由 StartupStallThresholdMs=25s 的起播看门狗兜底,不该在这里被砍到 8s。
      val starving = deliveredRealMedia && bufferedAheadNoteMs in 0..SabrStarvingBufferMs
      // P11-321:切档/降档目标请求是**救火请求**——目标段必须落地才有效果,而 8s 饥饿 cap 与 8s
      // 位置冻结看门狗同值,会把这段和重载一起切掉(23:22:30 itag303 seg26 8s 只读 683KB;
      // 21:41:42 同段已读 92%、差 724ms)。只在「视频轨 + 与最后交付过的视频 itag 不同」时放宽到 12s,
      // 其余 ≤1080p 仍是 8s、≥1440p 仍是 12s。历史 7 次 8s 切断中 4 次再给 4s 能读完。
      // 切换进行中(graceSourceItag 仍是旧档)与「请求档 != 最后交付档」都算切档目标;
      // 前者覆盖首笔切换请求失败后的重试(重试时 lastDeliveredVideoItag 可能已被推来的字节更新)。
      val switchingVideo = req.formatItag in sessionVideoItags && (
        (graceSourceItag >= 0 && req.formatItag != graceSourceItag) ||
          (lastDeliveredVideoItag > 0 && req.formatItag != lastDeliveredVideoItag)
        )
      val switchTarget = starving && switchingVideo
      val callCapMs = when {
        starving && switchTarget -> SabrStarvingSwitchCallTimeoutMs
        starving && reqHeight >= 1440 -> SabrStarvingCallTimeoutMsHigh
        starving -> SabrStarvingCallTimeoutMs
        reqHeight >= 1440 -> SabrCallTimeoutMs
        else -> SabrCallTimeoutMsLow
      }
      // ── P11-224:**整调用上限不得随缓冲余量缩**(回退 P11-223①的错向改动)─────────────────────
      // 真机 dev.r2167 实测那一刀是**错的方向**:cap 随余量缩到 3s 下限后,11 笔超时**恰好落在
      // 3001~3011ms** —— 被切掉的不是"挂死",而是 **4K/1440p 的大段慢传**(本来就 7~13 秒,旧 cap
      // 18s/40s 下会成功)。而每次读超时都会 `SabrDataSource … timeout → evict sid=…`(真机 15 次)
      // ⇒ 会话被反复扔掉 ⇒ 反复重建 ⇒ `error-retry`。**切断了本来能成功的传输**,净负。
      // 正确落点见下面 [sabrSilenceTimeoutMsFor]:余量逻辑改用在**静默**(多久没有新字节)上 ——
      // 慢滴有字节在传 ⇒ 静默超时不触发 ⇒ 不会被误切。
      if (starving) {
        Log.i(
          tag,
          "fetch rn=$rn starving-fast-fail: bufAhead=${bufferedAheadNoteMs}ms ≤ " +
            "${SabrStarvingBufferMs}ms → callCap=${callCapMs}ms switchTarget=$switchTarget (base=" +
            "${if (reqHeight >= 1440) SabrCallTimeoutMs else SabrCallTimeoutMsLow}ms, P11-173; " +
            "P11-222 余量一半=${if (bufferedAheadNoteMs > 0L) bufferedAheadNoteMs / 2 else -1}ms)",
        )
      }
      // ── P11-160(r2054 续播多场实测):**readTimeout 必须一起抬,否则上面那个上限有一半是纸面的** ──
      // 共享的 YouTube client(`BiliHttpClientFactory.baseBuilder`)带的是 `readTimeout(15s)` /
      // `writeTimeout(15s)` / `connectTimeout(15s)` —— 那是给**小 API 调用**定的;而本方法此前只覆盖了
      // `callTimeout`,**没覆盖 readTimeout** ⇒ 服务端首包一旦超过 15s,读超时先触发,`callCapMs` 根本用不上。
      // 真机 `logs_live_20260921_094658.log`(续播 `iTY92w_uPys @415s`):
      //   `fetch rn=0 exception: timeout (fail=16533ms bwNow=0K)` + `rn=1 … fail=16622ms`(同一会话两笔都零字节)
      //   ⇒ 会话被 evict → 28s 后 stall 看门狗重试 → 新会话成功(该场 rn=0 只用 4.5s)
      // 而同日另外两场正常会话首包是 `rn=0 4569ms / 7204ms`、`rn=1 3565ms / 4457ms` ⇒ 16.5s **不是**常态,
      // 是服务端偶发的慢启动(与既有记录「首包偶发 16-20s」一致);正常情况本来就不该被杀,慢启动更不该。
      // 修法:用**静默超时 8s** 的 client 克隆(见 [sabrHttpClient]),`callTimeout` 仍按档高自适应 ——
      // 零字节停顿 8 秒即切、立刻重试(真机实测重试 ~4s 即成),慢滴下载不受影响。
      // P11-224:静默上限按缓冲余量收(下限 3s)—— 见 [sabrSilenceTimeoutMsFor]。
      val silenceCapMs = sabrSilenceTimeoutMsFor()
      val client = if (silenceCapMs != SabrSilenceTimeoutMs) {
        sabrHttpClient.newBuilder()
          .readTimeout(silenceCapMs, java.util.concurrent.TimeUnit.MILLISECONDS)
          .build()
      } else {
        sabrHttpClient
      }
      val call = client.newCall(request)
      activeCall = call
      call.timeout().timeout(callCapMs, java.util.concurrent.TimeUnit.MILLISECONDS)
      // ── P11-217:流式读 + 边收边解 + 拿够就停 ────────────────────────────────────────────────
      // 以前是 `response.body?.bytes()`:**整批读完才开始解析** ⇒ 服务端一次推 25~65MB 时,播放器
      // 在 11~31 秒里拿不到任何一段(真机 dev.r2155:`REAL 64951391B 31073ms`,而 25 秒启动看门狗
      // 先把它 evict 了)。而 [UmpReader] 本来就支持增量(注释:不完整的 part 保留在 buffer 里等下次 append),
      // 所以这里只要把"喂整包"换成"喂分块",段一完成就立刻进 [initializedFormats] ⇒ 播放器不必等整批。
      // 拿够([streamNeedSatisfied])即停:请求段+后继段到手就够下一轮续拉,剩下的字节不再收。
      val ump = UmpReader()
      var earlyStop = false
      // P11-328:本笔是否因「后继段等待上限」提前结束(请求段已到手,后继段没等满)。
      var successorCapStop = false
      call.execute().use { response ->
        val code = response.code
        if (code != 200) {
          val hdrs = response.headers.joinToString("; ") { "${it.first}=${it.second.take(80)}" }
          Log.w(tag, "fetch rn=$rn HTTP $code headers=[$hdrs] body=${response.body?.string()?.take(200)}")
          throw IOException("SABR HTTP $code")
        }
        val stream = response.body?.byteStream() ?: throw IOException("SABR empty body")
        while (true) {
          // P11-234:读块从池里借(见 ByteChunkPool)—— 读满则**零拷贝**入队,消费后由
          // CompositeBuffer.drop/clear 归还池。此前每读一块 `readBuf.copyOf(n)` 新建大对象:
          // 4K 一段 13.5MB = 206 个对象、每轮两段 ~54MB 全进 Java LOS ⇒ GC 每 250ms 扫 100~200MB,
          // 把「字节已在内存 → 交给播放器」拖到 3.5~18s(720p 只 0.15s)。`n <= 0` 时 append 只负责归还。
          val readBuf = ump.obtainReadBuffer(StreamReadChunkBytes)
          val n = stream.read(readBuf)
          if (n < 0) {
            ump.append(readBuf, 0)
            break
          }
          ump.append(readBuf, n)
          if (n == 0) continue
          readBytes += n
          if (firstByteMs == 0L) firstByteMs = SystemClock.elapsedRealtime() - t0
          noteInFlightProgress(readBytes)
          ump.readParts(onPart)
          // ── P11-328:请求段到手后最多再等后继段 5s ────────────────────────────────────────────
          // 单发 fetcher 只有一笔在途;1440p/2160p 的早停目标是「请求段+后继段」,后继段一慢
          // 就把唯一串行槽占死(真机 20:16:请求段 5MB 6s 到手,响应又等 7.26MB 后继段 32.6s,
          // 缓冲 18.4s→0 → stall)。请求段已到手且缓冲不厚时,到点直接早停,把槽让给下一笔。
          if (requestedReadyAtMs == 0L && streamRequestedSatisfied(req, state)) {
            requestedReadyAtMs = SystemClock.elapsedRealtime()
          }
          if (readBytes >= StreamStopMinBytes && streamNeedSatisfied(req, state)) {
            earlyStop = true
            break
          }
          if (requestedReadyAtMs > 0L && marginFor(req) > 0L &&
            bufferedAheadNoteMs in 1L..EARLY_STOP_SUCCESSOR_CAP_MAX_BUFFER_MS &&
            SystemClock.elapsedRealtime() - requestedReadyAtMs >= EARLY_STOP_SUCCESSOR_CAP_MS
          ) {
            earlyStop = true
            successorCapStop = true
            Log.i(
              tag,
              "early stop (successor cap, P11-328): requested seg in hand for " +
                "${SystemClock.elapsedRealtime() - requestedReadyAtMs}ms, margin=${marginFor(req)} " +
                "bufAhead=${bufferedAheadNoteMs}ms read=${readBytes}B — 让出串行槽给下一笔",
            )
            break
          }
        }
      }
      val elapsed = SystemClock.elapsedRealtime() - t0
      // alpha.9X(带宽驱动,滑动窗口累计):成功段只计「实际下载耗时」(不再混入缓冲等待 gap,那个是主动
      // 节奏非带宽不足),吞吐 = 窗口累计量/累计耗时。带宽充足时贴近真实下载速率,断流时靠失败段计时下探。
      val mbps = if (elapsed > 0) readBytes * 8 / (elapsed * 1000L) else -1L
      // P11-319(诊断):把「等首包」和「正文吞吐」拆开,用于区分延迟型/带宽型。
      val bodyMs = if (firstByteMs > 0L) (elapsed - firstByteMs).coerceAtLeast(1L) else 0L
      val bodyRateK = if (bodyMs > 0L) readBytes * 8000L / bodyMs / 1000L else -1L
      val paceX = if (elapsed > 0L && respPacingMediaMs > 0L) {
        respPacingMediaMs.toDouble() / elapsed
      } else {
        -1.0
      }
      // P11-320 M1:带宽样本只计正文时间(首字节→末字节);TTFB 归延迟证据,不重复算进带宽。
      recordRealBandwidthSample(readBytes, bodyMs)
      // P11-306:服务端 pacing 证据 —— 本笔请求段提前到手且交付内容时长 ≥ 实际耗时(见 docs §71.9)。
      recordPacingSample(
        req,
        elapsed,
        respPacingMediaMs,
        satisfied = earlyStop && respPacingRequestedDelivered,
        failed = false,
      )
      // P11-173(修正):记「本会话已交付过真实媒体段」—— 饥饿快切只在此之后生效。
      // 依据(真机 logs_live_20260923_000311,r2087):起播时 `bufAhead=0ms` 本来就会命中
      // `SabrStarvingBufferMs`,把首笔请求上限从 18s 砍到 8s —— 而 P11-160 记过「首包偶发
      // 16~20s 是服务端慢启动,不该被杀」。用「是否已交付过真实段」把起播的 bootstrap 段
      // 排除在快切口径之外(起播的兜底是 StartupStallThresholdMs=25s 那条看门狗)。
      if (readBytes >= REAL_BW_MIN_BYTES) deliveredRealMedia = true
      // P11-286:记「最后真正交付过视频 media 的档」—— 新档交付前它是播放器的实际数据源,
      // retainActiveFormats 必须保它(见字段注释)。
      if (readBytes >= REAL_BW_MIN_BYTES && req.formatItag in sessionVideoItags) {
        lastDeliveredVideoItag = req.formatItag
      }
      // P11-284:首段视频真正交付 —— 之后的失败不再享受「首包慢启动」豁免。
      if (readBytes >= REAL_BW_MIN_BYTES &&
        req.formatItag in sessionVideoItags &&
        !firstVideoPacketDelivered
      ) {
        firstVideoPacketDelivered = true
        if (preDeliveryVideoFailures > 0) {
          Log.i(
            tag,
            "first video packet delivered after $preDeliveryVideoFailures slow-start failure(s) " +
              "(${elapsed}ms/${readBytes}B) — first-packet stable, failures now count (P11-284)",
          )
        }
      }
      recordFetchGap(prevFetchEndMs, prevSeekMs, prevManualMs, runwayMs, t0Wall, serverBackoffSleepMs)
      lastFetchEndMs = System.currentTimeMillis()
      bufferedAheadMsAtLastFetch = bufferedAheadNoteMs
      // P11-197:把这次往返耗时交给读前量门槛(下次续拉不许等到缓冲只剩 10s)。
      SabrAbrMemory.noteSabrResponseMs(elapsed)
      // P11-203:同时按 itag 记一笔往返(带宽闸「交付节奏」腿的证据,见 getLastRoundTripMs)。
      noteRoundTrip(req.formatItag, elapsed)
      // P11-301:会话质量样本(峰值/最近两笔/重建后校验)。
      noteSessionFetch(readBytes, elapsed, success = true)
      Log.i(
        tag,
        "fetch rn=$rn REAL ${readBytes}B ${elapsed}ms → ${mbps}Mbps est=${fmtEstForLog(getRealBitrateEstimate())}" +
          " ttfb=${if (firstByteMs > 0L) firstByteMs else -1}ms body=${bodyMs}ms bodyRate=${bodyRateK}K" +
          " pace=${if (paceX >= 0) String.format(java.util.Locale.US, "%.2f", paceX) else "-"}x" +
          " media=${respPacingMediaMs}ms" +
          // P11-217:早停时字节数=**实读**,不是服务端本来会推的总量 —— 不打标记会与"这一笔很小"混淆。
          // P11-218:带上余量(0=起播期只等请求段 / 1=已开播多等一层),便于真机核对判据。
          (
            if (successorCapStop) {
              " (早停:请求段已到手,后继段等满 ${EARLY_STOP_SUCCESSOR_CAP_MS}ms 上限,P11-328)"
            } else if (earlyStop) {
              " (早停:请求段${if (marginFor(req) > 0L) "+后继段" else "本身"}已到手,P11-217/218)"
            } else {
              ""
            }
            ),
      )
      // P11-221:「有请求没有回复」—— 200 但只回了状态/头部,没有任何媒体段。
      if (readBytes < ZeroReplyMaxBytes) {
        noteZeroReply(req.formatItag, readBytes, "200 但只回状态/无媒体段")
      }
      StreamResult(readBytes, elapsed, earlyStop)
    } catch (e: SabrTerminalException) {
      // 致命错误(RELOAD/InvalidPoToken/重试耗尽)不算普通网络降级,不喂带宽样本
      throw e
    } catch (e: Exception) {
      // 网络失败/超时:下载量=0、耗时计满 → 窗口带宽下探,让 ABR 有依据降档自救
      val failMs = SystemClock.elapsedRealtime() - t0
      // ── P11-307:超时/异常时若**请求段已经到手**,这一笔对播放器已是可用交付 ────────────────
      // 真机 rn=18(`logs_live_20261102_003207.log` 00:31:32):音频 seg=14 在 4.2s 已入库,
      // 同一响应还在推 4K seq28(17.7MB)/seq29(21MB),读循环没早停,8s callTimeout 到点。
      // 旧逻辑记一次失败并 throw → SabrDataSource evict 整条会话(连视频),4K 缓冲 18→3.4s。
      // 请求段到手 ⇒ 后续段由下一次请求补,不该把会话扔掉。
      val requestedDelivered = req.segment > 0L &&
        initializedFormats[req.formatItag]?.hasSegment(req.segment) == true
      if (requestedDelivered) {
        Log.w(
          tag,
          "fetch rn=$rn timeout after requested seg delivered: itag=${req.formatItag} seg=${req.segment} " +
            "read=${readBytes}B fail=${failMs}ms margin=${marginFor(req)} " +
            "video=${videoFormat?.itag} audio=${audioFormat?.itag} selectedVideoNote=$selectedVideoItagNote " +
            "→ treat as success (P11-307, 不 evict)",
        )
        // P11-307 分支保留**整笔耗时**口径:超时前的静默尾部正是「这批数据没供上」的证据,
        // 与成功路径的 M1(bodyRate 口径)分工不同。
        recordRealBandwidthSample(readBytes, failMs)
        SabrAbrMemory.noteSabrResponseMs(failMs)
        noteRoundTrip(req.formatItag, failMs)
        if (readBytes >= REAL_BW_MIN_BYTES) deliveredRealMedia = true
        if (readBytes >= REAL_BW_MIN_BYTES && req.formatItag in sessionVideoItags) {
          lastDeliveredVideoItag = req.formatItag
        }
        return StreamResult(readBytes, failMs, earlyStop = true)
      }
      // P11-178:「零字节挂死」单独记一笔(itag 维度,跨评估周期存活)。SocketTimeoutException =
      // `sabrHttpClient` 的 readTimeout(8s)语义「多久没有新字节」,connectTimeout 同类型同属「拿不到
      // 字节」;两者都是「本档这条请求根本没被供上」的直接证据。callTimeout(按档高 18s/40s)是
      // InterruptedIOException,不走这条(它可能已收过字节,是慢滴而非零字节)。
      val silentHang = e is java.net.SocketTimeoutException
      if (silentHang) noteSilenceHang(req.formatItag)
      // P11-221:零字节失败也是「有请求没有回复」的一笔(与异常类型无关)。
      if (readBytes < ZeroReplyMaxBytes) {
        noteZeroReply(req.formatItag, readBytes, "失败:${e::class.simpleName}(零媒体字节)")
      }
      // P11-284:首段视频交付前的**第一次**失败按服务端慢启动处理,不计入 active est 窗口
      // (P11-160 已记「首笔零字节停顿 ≥16.5s 是服务端慢启动」);第二发起照常入账,真挂死仍能降档。
      val isVideoFailure = req.formatItag in sessionVideoItags
      val firstPacketSlowStart =
        isVideoFailure && !firstVideoPacketDelivered && preDeliveryVideoFailures == 0
      if (isVideoFailure && !firstVideoPacketDelivered) preDeliveryVideoFailures++
      if (firstPacketSlowStart) {
        Log.w(
          tag,
          "first video packet failed before delivery (fail=${failMs}ms) — server slow-start, " +
            "NOT counted in active est (P11-284)",
        )
      } else {
        recordRealBandwidthFailure(failMs)
      }
      // P11-306:失败/超时一律进 pacing 窗口 —— 有失败就不能判「服务端在按档供流」。
      recordPacingSample(req, failMs, 0L, satisfied = false, failed = true)
      recordFetchGap(prevFetchEndMs, prevSeekMs, prevManualMs, runwayMs, t0Wall, serverBackoffSleepMs)
      lastFetchEndMs = System.currentTimeMillis()
      bufferedAheadMsAtLastFetch = bufferedAheadNoteMs
      // P11-197:超时/失败也算一次「往返耗时 ≥ failMs」——读前量门槛要按最坏情况留余量。
      SabrAbrMemory.noteSabrResponseMs(failMs)
      // P11-203:失败照记(P11-197 同口径:按最坏情况)。它正是「本档这批数据没供上」的证据,
      // 带宽闸的第四腿据此不再 suppress 水位急救(真机 16:43 那笔 40s 超时把 1440p 钉在档位上)。
      noteRoundTrip(req.formatItag, failMs)
      // P11-301:零交付失败计入会话质量(重建判据的硬证据)。
      noteSessionFetch(readBytes, failMs, success = false)
      Log.w(
        tag,
        "fetch rn=$rn exception: ${e.message} (fail=${failMs}ms ttfb=${firstByteMs}ms read=${readBytes}B " +
          "bwNow=${fmtEstForLog(getRealBitrateEstimate())}" +
          (if (silentHang) " silence-hang itag=${req.formatItag} recorded, P11-178" else "") + ")",
      )
      throw e
    } finally {
      // P11-305:请求结束(成功/失败/早停)都要清在途标记,否则看门狗会以为还有视频段在途。
      noteInFlightEnd()
      activeCall = null
    }
  }

  /** 处理一个 UMP part(对齐 LibreTube processPart)。[discard] 只用于 2026-09-20 的无效流量取证。 */
  private fun processPart(
    type: Int,
    payload: ByteArray,
    discard: DiscardTracker,
    state: ResponseParseState,
  ) {
    val partialSegments = state.partialSegments
    when (type) {
      PART_MEDIA_HEADER -> {
        val mh = SabrProto.decodeMediaHeader(payload)
        if (mh == null) {
          Log.w(tag, "MEDIA_HEADER decode failed payloadLen=${payload.size}")
          return
        }
        if (mh.headerId == 0 && mh.itag == 0) {
          Log.w(tag, "MEDIA_HEADER empty (headerId=0 itag=0) payloadLen=${payload.size}")
          return
        }
        // alpha.71 广告防御层:跳过非白名单 itag 的 MEDIA_HEADER(广告段)。不入 partialSegments
        // → 其后续 MEDIA/MEDIA_END 按 headerId 找不到段自动丢弃。
        // P11-250:跳过的 headerId 若在本响应内另有条目,`duplicate` 分支会 overwrite——同一响应内
        // 服务端复用 id 时这是正常的(skip 的字节按 [DiscardTracker] 归因后丢弃)。
        // 2026-08-31:白名单=当前选中格式+在途段请求 itag——选轨切换后旧在途请求的响应不再被误丢
        // (21:01 真机:videoFormat 翻 302 后 298 在途段响应全被丢,六连重试独占 fetcher 8.5s)。
        val hdrWhitelist = setOfNotNull(audioFormat?.itag, videoFormat?.itag) + pendingRequestItags
        if (hdrWhitelist.isNotEmpty() && mh.itag !in hdrWhitelist) {
          // 2026-09-20:记下 headerId→itag——PART_MEDIA 只有 headerId,靠这条才认得出被丢弃的字节是谁的。
          discard.headerItags[mh.headerId] = mh.itag
          Log.w(tag, "skip ad/unrequested MEDIA_HEADER itag=${mh.itag} headerId=${mh.headerId} (whitelist=$hdrWhitelist)")
          return
        }
        val duration = mh.durationMs
        if (partialSegments.containsKey(mh.headerId)) {
          Log.w(tag, "MEDIA_HEADER duplicate headerId=${mh.headerId} (overwrite)")
        }
        Log.i(tag, "MEDIA_HEADER headerId=${mh.headerId} itag=${mh.itag} seq=${mh.sequenceNumber} isInit=${mh.isInitSeg} startMs=${mh.startMs} dur=${duration}ms contentLen=${mh.contentLength}")
        // P11-305:在途视频段的期望字节数(供 stall 看门狗估算 ETA)。
        if (!mh.isInitSeg) noteInFlightVideoSegment(mh.itag, mh.contentLength)
        partialSegments[mh.headerId] = SabrSegment(
          header = mh,
          sequenceNumber = mh.sequenceNumber.toLong(),
          data = mutableListOf(),
          duration = duration,
        )
      }
      PART_MEDIA -> {
        // payload = [headerId varint][media bytes]。headerId 是 UMP 自定义 varint(首字节<128 时单字节)。
        val (headerId, hdrLen) = readUmpVarint(payload, 0) ?: return
        // 2026-09-20 取证:partialSegments 里没有 = 其 MEDIA_HEADER 未登记。**只统计能归因到
        // 白名单跳过的那部分**(discard.headerItags 有记录才计),否则无从归因的字节(如 MEDIA_END
        // 之后到达的重复块)混进来会把数抬高——这个数是拿去判断口径要不要改的,必须可信。
        val seg = partialSegments[headerId] ?: run {
          discard.headerItags[headerId]?.let {
            discard.bytes += payload.size.toLong()
            discard.itags.add(it)
          }
          return
        }
        seg.data.add(if (hdrLen == 0) payload else payload.copyOfRange(hdrLen, payload.size))
      }
      PART_MEDIA_END -> {
        val (headerId, _) = readUmpVarint(payload, 0) ?: return
        val seg = partialSegments.remove(headerId) ?: return
        val fmt = initializedFormats[seg.header.itag]
        if (fmt == null) {
          Log.w(tag, "MEDIA_END headerId=$headerId itag=${seg.header.itag} no InitializedFormat (dropped)")
          return
        }
        Log.i(tag, "MEDIA_END headerId=$headerId itag=${seg.header.itag} seq=${seg.sequenceNumber} chunks=${seg.data.size} bytes=${seg.length()}")
        // P11-250(不变量 I2,对齐 LibreTube SabrClient.kt 的 content-length 断言):实收字节必须
        // 等于 header 声明的 contentLength。2026-10-12 真机:音频段收到 2 478 617B 而声明 60 865B
        // (被跳过格式的 MEDIA 灌进了残留段),这块假音频一路喂到解码器 → `Skipping atom with
        // length > 2147483647` → Source error → 整场重载。
        //
        // 这里**丢弃该段并告警**,不抛异常(LibreTube 抛):①抛出去会被 fetchStreamData 的
        // `catch (e: Exception)` 当成一次**网络失败**记账(recordRealBandwidthFailure/noteRoundTrip),
        // 把带宽估计带偏;要抛就得先有独立异常类型并排除出带宽记账,那是另一件事;
        // ②丢一段只损失几秒内容,喂错字节则是必然的整场重载。
        // 口径成立的前提:早停只停在 part 边界(已闭合段长度精确,正常段 bytes 与 contentLen 逐笔相等),
        // 且 SABR 路径不做 gzip 解压 ⇒ contentLength 即原始字节数。
        // **这是「不可能分支」的告警器**:L1 之后不应再触发;一旦触发,说明又出现了新的 id 生命周期问题。
        val declaredLen = seg.header.contentLength
        if (declaredLen > 0L && seg.length().toLong() != declaredLen) {
          Log.e(
            tag,
            "MEDIA_END length mismatch headerId=$headerId itag=${seg.header.itag} seq=${seg.sequenceNumber} " +
              "declared=$declaredLen got=${seg.length()} chunks=${seg.data.size} (P11-250) — 段字节与声明不符,整段丢弃(不喂解码器)",
          )
          return
        }
        fmt.downloadedSegments[seg.sequenceNumber] = seg
        // P11-390:本笔响应读全并通过长度校验的段 —— 早停判据只认这个(或仍在下载表里的)。
        state.markCompleted(seg.header.itag, seg.sequenceNumber)
        if (seg.header.isInitSeg) fmt.initSegment = seg
        // P11-306:本响应内该视频档实际到手的媒体时长(服务端 pacing 证据,见 PacingSample)。
        if (respPacingItag != 0 && !seg.header.isInitSeg && seg.header.itag == respPacingItag) {
          respPacingMediaMs += pacingSegmentDurationMs(fmt, seg.sequenceNumber)
          if (seg.sequenceNumber == respPacingSeg) respPacingRequestedDelivered = true
        }
        // 2026-08-30 实测消耗码率挂账:只计非 init 段、只按单调 seq 增量(重传旧段不重复计入)。
        if (!seg.header.isInitSeg) {
          synchronized(measuredLock) {
            val st = measuredTracks.getOrPut(seg.header.itag) { MeasuredTrack() }
            if (seg.sequenceNumber > st.maxCountedSeq) {
              st.maxCountedSeq = seg.sequenceNumber
              st.bytes += seg.length()
              st.segs += 1
            }
          }
          // P11-85 诊断(每 itag 首个 media 段一次):扫 fMP4 段字节里的 tfdt box,读 baseMediaDecodeTime
          // 原始值——判样本时间戳域(绝对 ≈ seq×段时长×timescale,还是请求相对/0 基)。续播黑屏案:
          // chunk 数据就位、解码器就位、渲染器 11s 零读——唯一未证伪解释是样本 PTS 不在续播点域。
          synchronized(tfdtProbeLogged) {
            if (!tfdtProbeLogged.contains(seg.header.itag)) {
              tfdtProbeLogged.add(seg.header.itag)
              val first = seg.data.firstOrNull()
              if (first != null) {
                val tfdt = probeFmp4Tfdt(first)
                Log.i(tag, "MEDIA tfdt itag=${seg.header.itag} seq=${seg.sequenceNumber} startMs=${seg.header.startMs} durMs=${seg.duration} $tfdt")
              }
            }
          }
        }
      }
      PART_NEXT_REQUEST_POLICY -> {
        val policy = SabrProto.decodeNextRequestPolicy(payload)
        backoffTime = policy?.backoffTimeMs
        val cookieBytes = policy?.playbackCookieBytes
        val hasCookie = cookieBytes?.isNotEmpty() == true
        if (hasCookie) session.playbackCookie = cookieBytes
        Log.i(tag, "NEXT_REQUEST_POLICY backoff=${policy?.backoffTimeMs}ms cookie=$hasCookie maxTimeSinceReq=${policy?.maxTimeSinceLastRequestMs}")
      }
      PART_FORMAT_INITIALIZATION_METADATA -> {
        val fi = SabrProto.decodeFormatInitializationMetadata(payload)
        if (fi == null || fi.itag == 0) {
          Log.w(tag, "FORMAT_INITIALIZATION_METADATA decode failed/empty payloadLen=${payload.size}")
          return
        }
        if (initializedFormats.containsKey(fi.itag)) {
          Log.i(tag, "FORMAT_INITIALIZATION_METADATA itag=${fi.itag} already initialized (skip)")
          return
        }
        // alpha.71 广告防御层:只接受本会话请求的音视频 itag,跳过服务端注入的广告/未请求格式。
        // visionOS 客户端(path C)通常不注入广告,但作安全网:广告格式不入表 → 其 MEDIA 段
        // 在 partialSegments 找不到 headerId → MEDIA/MEDIA_END 自动丢弃 → 不喂解码器。
        // 白名单空(audioFormat/videoFormat 均未设)时不过滤,避免误杀。
        // 2026-08-31:同 MEDIA_HEADER 白名单,并入在途段请求 itag(见 pendingRequestItags)。
        val whitelistedItags = setOfNotNull(audioFormat?.itag, videoFormat?.itag) + pendingRequestItags
        if (whitelistedItags.isNotEmpty() && fi.itag !in whitelistedItags) {
          // C1:即便是被跳过的,也记进「服务端推来的集合」—— 被跳过恰恰说明服务端愿意给、而我们没选它,
          // 这正是选档该考虑的候选(见 serverPushedVideoItags)。
          serverPushedVideoItags.add(fi.itag)
          SabrStreamRegistry.noteServerServedItag(entry.videoId, fi.itag)
          Log.w(tag, "skip ad/unrequested FORMAT_INIT itag=${fi.itag} (whitelist=$whitelistedItags)")
          return
        }
        serverPushedVideoItags.add(fi.itag)
        SabrStreamRegistry.noteServerServedItag(entry.videoId, fi.itag)
        Log.i(tag, "FORMAT_INITIALIZATION_METADATA itag=${fi.itag} endSegNum=${fi.endSegmentNumber} duration=${fi.endTimeMs}ms")
        initializedFormats[fi.itag] = InitializedFormat(
          id = FormatId(fi.itag, fi.lastModified, fi.xtags, 0),
          endSegmentNumber = fi.endSegmentNumber,
          duration = fi.endTimeMs,
        )
      }
      PART_SABR_REDIRECT -> {
        val url = SabrProto.decodeSabrRedirect(payload)
        redirectUrl = url
        if (url != null) session.applyRedirect(url)
        Log.i(tag, "SABR_REDIRECT -> ${url?.take(80)}")
      }
      PART_SABR_CONTEXT_UPDATE -> {
        val u = SabrProto.decodeSabrContextUpdate(payload)
        if (u != null && u.type != 0 && u.value.isNotEmpty()) {
          val keepExisting = u.writePolicy == 2 && session.sabrContexts.containsKey(u.type)
          if (!keepExisting) {
            session.sabrContexts[u.type] = u.value
            if (u.sendByDefault) session.activeSabrContextTypes.add(u.type)
          }
          Log.i(tag, "SABR_CONTEXT_UPDATE type=${u.type} valLen=${u.value.size} sendByDefault=${u.sendByDefault} writePolicy=${u.writePolicy} ctxs=${session.sabrContexts.size} active=${session.activeSabrContextTypes.size}")
        }
      }
      PART_SABR_CONTEXT_SENDING_POLICY -> {
        val p = SabrProto.decodeSabrContextSendingPolicy(payload)
        if (p != null) {
          p.start.forEach { session.activeSabrContextTypes.add(it) }
          p.stop.forEach { session.activeSabrContextTypes.remove(it) }
          p.discard.forEach { session.sabrContexts.remove(it) }
          Log.i(tag, "SABR_CONTEXT_SENDING_POLICY start=${p.start} stop=${p.stop} discard=${p.discard}")
        }
      }
      PART_STREAM_PROTECTION_STATUS -> {
        val status = SabrProto.decodeStreamProtectionStatus(payload)
        Log.w(tag, "STREAM_PROTECTION_STATUS status=$status")
        // P11-155:首笔单独一行(判据行)——`status` 由 2 变 1 即「铸造上下文」实验成立。
        // P11-154 曾把这两行埋进 SabrClient.processUmpStream(Data Source 路径),真机上一行都没出;
        // 这里是**活跃的媒体路径**。计数与标记都在 Entry,与解析器无关。
        if (entry.diagFirstStatusLogged.compareAndSet(false, true)) {
          val pot = poTokenState.currentPoToken
          Log.w(
            tag,
            "首笔 STREAM_PROTECTION_STATUS status=$status (pot=${pot.size}B" +
              " first=0x%02x)".format(pot.firstOrNull()?.toInt()?.and(0xFF) ?: 0),
          )
        }
        if (status == 3) {
          entry.diagStatus3Count.incrementAndGet()
          invalidPo = true
        }
        // alpha.67(对齐 LibreTube processPart status==2 `poToken = generatePoToken()` 同步):
        // status=2(Attestation pending)= 服务端预警 → media() 的 readParts 后同步重铸 PO token
        // (阻塞 loader 线程 ~1s,看门狗已取消无 8s cancel 风险)。下个请求一定带新 token → status=3
        // 不再出现。异步(alpha.66 maybeRefreshPoToken)有竞态:刷新晚一拍撞 status=3 → 全量重载。
        else if (status == 2) {
          needsPoTokenRefresh = true
          entry.diagStatus2Count.incrementAndGet() // P11-102d
        }
      }
      PART_RELOAD_PLAYER_RESPONSE -> {
        // Phase 1(diag):结构化解析。reloadToken = ReloadPlaybackParams.token(整串 base64),
        // 是服务端下发的 reload 凭证,Phase 2 需原样回传进新 /player 的 playbackContext.reloadPlaybackContext。
        // 不改播放行为。真机看 reloadToken 是否稳定/含 videoId,为 Phase 2 定回传逻辑。
        val info = SabrProto.decodeReloadPlayer(payload)
        // alpha.88:补通用逐字段扫描 + hexDump——36B 短变体经 ProtoReader 越界修复后结构化解析可能仍取不到
        // token/videoId(若结构非 f1→f1),通用扫描 dump 每个顶层 field 的 number/wireType/值,一次真机即可
        // 看清 36B 到底是什么结构(是否带 token / token 在哪个 field)。
        val scan = SabrProto.decodeReloadPlayerResponse(payload)
        reloadPlayerDump = "videoId=${info.videoId} reloadTokenLen=${info.reloadToken?.length} " +
          "reloadTokenDecodedHex=${info.reloadTokenDecodedHex} innerToken=\"${info.innerToken}\" " +
          "innerTokenDecodedHex=${info.innerTokenDecodedHex} field7Hex=${info.field7Hex} " +
          "potSent=${poTokenState.currentPoToken.size}B fields={${info.fieldsSummary}} " +
          "scan={${scan.fieldsSummary}} hex=${info.hexDump}"
        Log.w(tag, "RELOAD_PLAYER_RESPONSE $reloadPlayerDump")
        // Phase 2(alpha.87 RELOAD 重载闭环):把 reloadToken 停车到进程级 registry(独立于 sessions,evict 不清),
        // 供 resolve() 下次重进 consumeReloadTokenSlot 取走 → WEB attested /player 重打。
        // alpha.88:改单槽存(视频无关)——36B 短变体可能无内层 videoId,旧 videoId-keyed 存不进。
        // 只要 reloadToken 非空就存(videoId 可解出时顺带计数)。
        val rt = info.reloadToken
        if (!rt.isNullOrBlank()) {
          // alpha.9X:计数用会话自己的 videoId(恒可得),而非 payload 解码的 info.videoId——36B 短变体
          // f4=videoId 解出 null 时旧逻辑计数恒 0 → 守卫永不触发 → 潜在无限 RELOAD 循环。
          SabrStreamRegistry.storeReloadTokenSlot(entry.videoId ?: info.videoId, rt)
        } else {
          Log.w(tag, "RELOAD_PLAYER_RESPONSE: reloadToken 空(payloadLen=${payload.size}) → 闭环无 token 可回传,scan+hex 见上")
        }
        // alpha.9X(兜底提前):首次 RELOAD 即抛终端错,不再读完全部 RELOAD part。RELOAD 语义 = streams
        // expired/new config(或 attestation 未过)——对 attestation 视频(4K/HD)SABR 必 RELOAD,继续读
        // 只会白耗 ~8 part;对齐 LibreTube「RELOAD 直接失败不循环」+ 我们的死循环守卫。抛 SabrTerminalException
        // → SabrDataSource.open evict → 播放器 error-retry → 重进 resolve 看到 reloadCount>0 → 直接落 DASH/HLS
        // 兜底(自合成 DASH 实测能出 4K)。reloadToken 已先停车,reload-closure 若启用仍可回传。
        throw SabrTerminalException("RELOAD_PLAYER_RESPONSE: $reloadPlayerDump")
      }
      PART_SABR_ERROR -> {
        val err = SabrProto.decodeSabrError(payload)
        fatalError = "SABR Error type=${err?.type} code=${err?.code}"
        Log.w(tag, "SABR_ERROR type=${err?.type} code=${err?.code}")
      }
      else -> {
        entry.diagUnhandledParts.merge(type, 1, Int::plus) // P11-102d 未识别 part 计数
        Log.i(tag, "part type=$type payloadLen=${payload.size} (unhandled)")
      }
    }
  }

  /**
   * P11-85 诊断:在一段 fMP4 段字节(单个 moof+mdat)里找 tfdt box 并读 baseMediaDecodeTime。
   * 结构:size(4) 'tfdt'(4) version(1) flags(3) baseMediaDecodeTime(ver0=4B/ver1=8B)。
   * 找到 't'f'd't' 四字节的首次出现即取值(段内第一个 tfdt;不做严格 box 树遍历,诊断够用)。
   * @return 人读字符串:版本 + 原始 tick 值(HEX),找不到返回提示。
   */
  private fun probeFmp4Tfdt(data: ByteArray): String {
    val limit = minOf(data.size - 12, 1 shl 20)
    var i = 0
    while (i < limit) {
      if (data[i] == 't'.code.toByte() && data[i + 1] == 'f'.code.toByte() &&
        data[i + 2] == 'd'.code.toByte() && data[i + 3] == 't'.code.toByte()
      ) {
        val version = data[i + 4].toInt() and 0xFF
        val width = if (version == 1) 8 else 4
        if (i + 8 + width <= data.size) {
          var value = 0L
          for (k in 0 until width) {
            value = (value shl 8) or (data[i + 8 + k].toLong() and 0xFF)
          }
          return "tfdtVer=$version baseMediaDecodeTime=$value ticks (hex=${value.toString(16)})"
        }
      }
      i++
    }
    return "tfdt not found in first ${minOf(data.size, 1 shl 20)}B"
  }

  /**
   * 读 UMP 自定义 varint(YouTube 格式,首字节高位判字节数,LE)。MEDIA/MEDIA_END part 的 headerId 用此编码。
   * 复用 [UmpReader] 同款规则;这里从 ByteArray offset 读。@return (value, byteLength) 或 null(字节不足)。
   */
  private fun readUmpVarint(data: ByteArray, offset: Int): Pair<Int, Int>? {
    if (offset >= data.size) return null
    val b0 = data[offset].toInt() and 0xFF
    val byteLength = when {
      b0 < 0x80 -> 1
      b0 < 0xC0 -> 2
      b0 < 0xE0 -> 3
      b0 < 0xF0 -> 4
      else -> 5
    }
    if (offset + byteLength > data.size) return null
    val value = when (byteLength) {
      1 -> b0
      2 -> (b0 and 0x3F) + 64 * (data[offset + 1].toInt() and 0xFF)
      3 -> (b0 and 0x1F) + 32 * (
        (data[offset + 1].toInt() and 0xFF) + 256 * (data[offset + 2].toInt() and 0xFF)
      )
      4 -> (b0 and 0x0F) + 16 * (
        (data[offset + 1].toInt() and 0xFF) + 256 * ((data[offset + 2].toInt() and 0xFF) + 256 * (data[offset + 3].toInt() and 0xFF))
      )
      else -> (data[offset + 1].toInt() and 0xFF) + 256 * (
        (data[offset + 2].toInt() and 0xFF) + 256 * ((data[offset + 3].toInt() and 0xFF) + 256 * (data[offset + 4].toInt() and 0xFF))
      )
    }
    return value to byteLength
  }

  private companion object {
    /**
     * P11-144(2026-09-20):status=2 时是否重铸 PO token。
     *
     * **false = 不刷新、keep stale**(当前值,取证实验)。依据见 [media] 里的长注释:同一枚刷新 token
     * 在 r2026(GRbG)被接受、在 r2023/r2028(LSnM)被判 `InvalidPoToken status=3`;而会话开头那枚
     * 88B token 一直是被接受的。停掉刷新即可用「下一笔请求的 status」把「刷新才是凶手」与
     * 「status=2 是硬处决」分开。置 true 可回退到 alpha.13 的同步刷新(代码原样保留)。
     */
    const val REFRESH_PO_TOKEN_ON_STATUS2 = false

    /** P11-130:预取窗口(ms)——上报后这段时间内每个请求都带候选档;过期自动失效,避免长期白吃带宽。 */
    const val PREFETCH_WINDOW_MS = 30_000L
    /**
     * P11-134:SABR POST **整调用上限**(ms)。实测单笔 2.1~28.2s(2160p 大段 28.2s),40s 给足余量,
     * 只切真挂死的慢滴请求。见调用点注释。
     */
    const val SabrCallTimeoutMs = 40_000L

    /**
     * P11-153(③):**≤1080p 档的整调用上限**(ms)。低档段小,慢滴到这个量级已无供给价值 ——
     * 早切早让 error-retry 链接管;≥1440p 仍用 [SabrCallTimeoutMs](4K 大段实测可达 28.2s)。
     * 依据(r2048 TV 真机):切轨后 33 秒无新请求(慢滴占着单并发许可),而 40s 上限还没到 ⇒ 用户先退出。
     */
    const val SabrCallTimeoutMsLow = 18_000L

    /**
     * P11-166:**静默超时**(ms)—— OkHttp `readTimeout` 语义 = 多久没有新字节(每字节重置)。
     *
     * 依据(真机 `logs_live_20260921_171235.log`):**成功的首笔总耗时 3.5~7.2s**,**零字节停顿的
     * 都 ≥16.5s**,而**停顿后立刻重试只需 4.3s 即成** ⇒ 8s 落在分布空档里,把"等 18 秒"压成"等 8 秒
     * 再重试"。慢滴(字节持续到来)不受影响。
     */
    const val SabrSilenceTimeoutMs = 8_000L

    /**
     * P11-298(2026-10-27 临时诊断,取证后删):loader 侧 `getNextSegment` 超过该耗时即打一行。
     * 正常单笔 2–8s(4K 大段可到 12–17s);取 5s 只抓明显的等待,用来分辨「等错段/被长请求卡住」。
     */
    const val LoaderDiagSlowMs = 5_000L

    // ── P11-301(2026-10-28):会话质量判据阈值 ─────────────────────────────────────────────────
    /** 会话龄低于此值不判(慢启动/首包偶发 16–20s 是已知现象,P11-160/P11-284)。 */
    const val SessionHealthMinAgeMs = 20_000L
    /**
     * P11-308:会话重建只认**缓冲见底**。还有缓冲就交给 ABR/水位急救;8s stall 看门狗是硬重载兜底。
     * 取 1s(探针粒度内的“见底”,不是 8s):用户口径「有缓冲没必要重载」,且 2 次 5s 探针会晚于
     * 8s 看门狗。
     */
    const val SessionHealthCriticalBufferMs = 1_000L
    /** 零交付超时次数门槛(单次可能是抖动;连续两次才是会话/路径在停)。 */
    const val SessionHealthMinTimeouts = 2
    /**
     * P11-308:缓冲见底需命中的探针次数。探针 5s 一次;一次见底即可,要求 2 次会晚于 8s 硬重载。
     */
    const val SessionHealthMinLowBufferProbes = 1
    /** P11-308:缓冲见底但在途视频段 ETA 在此范围内 ⇒ 先等它落地,不算坏会话。 */
    const val SessionHealthInFlightEtaDeferMs = 5_000L
    /**
     * P11-388:「连续零字节」判坏会话的笔数门槛。
     *
     * 校核(389 份日志 / 433 次连续串):串长 1 时 59% 能原地恢复、2 时 42%、3 时 46%、
     * **≥4 时只剩 4%**;而换新 sid 后 20s 内拿到真实媒体占 85%。取 3 = 在「第 3 笔仍是零字节」
     * 就判,历史代价是 13 次里 6 次本可原地恢复(8s 一笔),换来把 56~94 连撞那种死循环
     * (8~15 分钟)截断在 ~24s。8s 读超时 × 3 = 24s,仍早于缓冲从 25s 抽干。
     */
    const val SessionHealthMinConsecutiveZeroReplies = 3
    /** 会话吞吐环形窗口长度。 */
    const val SessionHealthRecentSamples = 3
    /** 重建后校验窗口(新会话前几笔在此窗口内才算「重建后样本」)。 */
    const val SessionRebuildVerifyWindowMs = 30_000L
    /** 重建后新会话前 3 笔均值低于此值 ⇒ 判链路坏(停止重建)。 */
    const val LinkBadBps = 5_000_000L

    /**
     * P11-221:**空窗是否计入 est** —— false = 不计(当前值)。
     *
     * 依据(用户口径):两次请求之间不会有新流量 ⇒ 那段窗口**没有在途请求**,给不出链路证据。
     * 旧值 true(alpha.9Z 为"GC 卡死时 est 钉高位"补的)会连带把「满缓冲停拉 / 降档后停拉」也
     * 当成低带宽事件 ⇒ est 被需求侧的空转拉低。改 false 后,响应性由**失败笔**(零交付)负责 ——
     * 那才是"有请求没回复"的清晰证据(见 zeroReply 计数)。置 true 一行回退。
     */
    const val BW_GAP_FEED_EST = false

    /** P11-221:一笔响应**小于这个字节数**视作「没有媒体字节」(只回了状态/头部)。 */
    const val ZeroReplyMaxBytes = 64 * 1024L

    /** P11-217:流式读的块大小 —— 每读到这么多就喂一次 [UmpReader],段一完成即可交付。 */
    const val StreamReadChunkBytes = 64 * 1024

    /**
     * P11-217:**早停的已读地板**(字节)。只有读到这么多之后才允许"拿够就停" ——
     * 响应头部的控制类 part(`PLAYBACK_START_POLICY` 47 / `NEXT_REQUEST_POLICY` 35 /
     * `STREAM_PROTECTION_STATUS` 58 / `SABR_REDIRECT` 43)按实测顺序都在最前面,地板保证它们已经过手,
     * 不会因为"段先到"就把终态判据读漏(§5.11.28.1 风险 #2)。
     */
    const val StreamStopMinBytes = 512 * 1024L

    /**
     * P11-213:init 位置锚的最小播放位置(ms)—— [playbackPositionNoteMs] 只有 ≥ 它才用作 init 请求的
     * `playerTimeMs`(替代按定义为 0 的值)。
     *
     * 为什么有阈值:从 0 开始播的场次位置≈0,锚了等于没锚,却会改变请求体形状(web 形状原本**省略**
     * 该字段,见 P11-109)——那是另一条已经踩过的坑,不碰。5s 足以把「真续播/切档/重载续播」和
     * 「从头播」分开(真机从头播那场 `startPos=3003`,只废 ~3 秒,不值当动它)。
     */
    const val InitPositionAnchorMinMs = 5_000L

    /**
     * P11-173:判定「视频缓冲已见底(饥饿)」的水位阈值(ms)—— [noteBufferedAheadMs] 最近一次喂进来的值
     * 低于它就进入饥饿快切口径。
     */
    const val SabrStarvingBufferMs = 10_000L

    /**
     * P11-173:**饥饿快切的整调用上限**(ms,≤1080p / ≥1440p 两档)。
     *
     * 依据(真机 `logs_live_20260922_224548.log`):场1 `rn=3`(1080p)发出后零字节挂死,`callCapMs=18s`
     * 还没到、8s 静默超时也没触发(服务端在挤小包),而视频缓冲已被吃空 ⇒ **22:30:20 8s stall 看门狗
     * 把整场重载了**(重 harvest ≈16s,且第三次重载连 harvest 都没采到)。场2 同签名(`rn=8 20MB/22s`、
     * `rn=9 11.9MB/23.1s`)。
     *
     * 口径:只在**已知缓冲见底**时收短上限 —— 此时「等满 18s/40s」几乎没有收益(播放器本来就撑不过),
     * 而早切能让失败样本立刻喂带宽计 → ABR 在缓冲耗尽前降档(既有 `recordRealBandwidthFailure` 语义),
     * 避免整场重载。非饥饿时口径完全不变(4K 大段 28s 合法慢不受影响)。
     */
    /** P11-225:多搬(3 段)要求的**最低水位**(ms)—— 水位不够时退回 2 段,避免撞饥饿档的 12s 单笔上限。 */
    /** P11-234:堆上限低于此值(或非 64 位进程)视为小堆设备,不做「多搬」。 */
    const val LOW_HEAP_MAX_BYTES = 256L * 1024 * 1024

    const val HIGH_TIER_FAT_FETCH_MIN_RUNWAY_MS = 15_000L

    /** P11-318:低档(720~1440)水位充足时一次多搬几段,摊薄 RTT、提高带宽利用率。 */
    const val LOW_TIER_FAT_FETCH_MIN_RUNWAY_MS = 20_000L
    const val LOW_TIER_FAT_FETCH_MIN_HEIGHT = 720

    /** P11-274:切档 grace 缓存最多保留的旧档段数(覆盖“当前段 + 2 段顺延”)。 */
    const val GRACE_KEEP_SEGMENTS = 3

    /** P11-274:grace 缓存字节上限(4K 段 ~12–16MB,最多 3 段;超限则只保留更新的段)。 */
    const val GRACE_MAX_BYTES = 48L * 1024 * 1024

    /** P11-225:「高档」的起始高度 —— 早停余量按档位分叉(≥1440p 一笔多搬一段)。 */
    const val HIGH_TIER_MIN_HEIGHT = 1440

    /** P11-222:单笔上限的**下限**(ms) —— 缓冲余量的一半低于它时仍给这么多(往返本身有物理下限)。 */
    const val MinStarvingCallTimeoutMs = 3_000L

    const val SabrStarvingCallTimeoutMs = 8_000L

    /** P11-173:饥饿快切的 ≥1440p 上限 —— 大段本身更慢,给到 12s(仍早于 18s/40s 原口径)。 */
    const val SabrStarvingCallTimeoutMsHigh = 12_000L

    /**
     * P11-321:饥饿档里**切档/降档目标请求**的整调用上限(ms)。这是救火请求,目标段不落地
     * 降档就白降;而 8s 与看门狗同值会把它和重载一起切掉。历史 7 次 8s 切断里 4 次再给 4s 能读完。
     */
    const val SabrStarvingSwitchCallTimeoutMs = 12_000L

    // ── P11-305:stall 看门狗让路的「在途视频段 ETA」估算参数(见 docs §70)──────────────────
    /**
     * 起算门槛:请求发出不到这个时长不估 ETA(起播/首包阶段交给既有看门狗)。
     * P11-321:5_000 → 1_500。历史 299 份日志:stall 时在途视频 1.5~5s 的 36 次里 3 次可让路
     * (21:19:17 ETA≈1.1s、23:18:43 ETA≈5.6s);静默 3s + 最小 256KB 两道保护仍在。
     */
    const val IN_FLIGHT_ETA_MIN_ELAPSED_MS = 1_500L
    /** 最近一次收到字节距今超过它 ⇒ 视为静默挂死(交给 8s 静默超时),不参与让路。 */
    const val IN_FLIGHT_ETA_MAX_SILENCE_MS = 3_000L
    /** 已读字节少于此值不估 ETA(只有 part 头/状态包时算不出速率)。 */
    const val IN_FLIGHT_ETA_MIN_BYTES = 256_000L
    /** 请求刚结束的宽限:段落地瞬间看门狗可能仍看到 BUFFERING,别立刻判死。 */
    const val IN_FLIGHT_ETA_END_GRACE_MS = 2_000L

    /**
     * P11-326:一次「局部断流」判定线(ms)——在途请求**首字节后**静默超过它即记一次 supply gap。
     * 只用于升档稳定闸的否决;不参与降档(降档走 ETA/静默的实时触发)。
     */
    const val SUPPLY_GAP_SILENCE_MS = 2_000L

    /**
     * P11-328:请求段到手后,最多再等后继段多久(ms)。单发 fetcher 下后继段慢会把唯一串行槽
     * 占死;历史校核(304 份日志)里长请求的“等后继段”p50=4.8s / p90=13.4s / 464 次 ≥5s。
     */
    const val EARLY_STOP_SUCCESSOR_CAP_MS = 5_000L
    /**
     * P11-328:只在请求开始时缓冲 < 此值(ms)才套后继段上限。缓冲厚时保留「一笔多搬」的摊薄收益;
     * 低缓冲(危险人群)才需要尽快把槽让给下一笔。
     */
    const val EARLY_STOP_SUCCESSOR_CAP_MAX_BUFFER_MS = 20_000L

    /** transient 重试上限(耗尽→SabrTerminalException→evict)。对齐旧 SabrDashDataSource BACKOFF_MAX_ATTEMPTS。 */
    const val MAX_ATTEMPTS = 6

    /**
     * P11-315:同一轨的新请求若目标段在「当前 drain 请求段 + 这个窗口」之内,认为播放仍在
     * 顺序推进,等 drain 收完(响应里很可能已经/即将有这一段);超出即视为远距离 seek,
     * 直接取消旧响应。取 8 段 ≈ 服务端单笔可能前推的深度(4K 约 40~50s 内容)。
     */
    const val DRAIN_JOIN_AHEAD_SEGMENTS = 8L

    /** P11-316:视频缓冲低于此值时,允许取消挡路的音频 drain(Stage C 第一步:按需抢占)。 */
    const val VIDEO_PREEMPT_AUDIO_RUNWAY_MS = 10_000L

    /** P11-316:音频 drain 至少跑了这么久才值得抢占,避免刚发出就取消。 */
    const val AUDIO_PREEMPT_MIN_AGE_MS = 800L
    /** 单次 backoff 最大 sleep(ms,<8s stall watchdog)。对齐旧 MAX_BACKOFF_SLEEP_MS。 */
    const val MAX_BACKOFF_SLEEP_MS = 2_500L
    /**
     * 过滤阈值:小于此字节数的响应(init/纯音频/无效段)一律不进带宽账(P11-320 M1)。
     * 这类响应不代表链路容量 —— 4KB init 即使耗时 2s 也不能说明带宽只有 16kbps。
     * 真实供给中断由失败样本与静默超时通道负责。
     */
    const val REAL_BW_MIN_BYTES = 100_000L
    /** 2026-09-01 重填容量环容量(笔)——近 8 笔成功请求,中位数抗单笔 TCP 爬升/小段噪声。 */
    const val CAPACITY_WINDOW_SAMPLES = 8
    /** 2026-09-01 重填容量最少样本数,不足 -1(证据不足,升档判据回退活跃 est)。 */
    const val CAPACITY_MIN_SAMPLES = 3

    // ── P11-306(2026-11-02):服务端按档位供流(pacing)证据 —— 见 docs §71.9 ─────────────────────
    /** 证据窗口(墙钟):只看最近 60s 内同轨的媒体请求。 */
    const val PACING_EVIDENCE_WINDOW_MS = 60_000L
    /** 参与判定的最近样本数上限(取最后 4 笔)。 */
    const val PACING_EVIDENCE_MAX_SAMPLES = 4
    /** 环形历史长度(切档瞬间旧档样本会混入,留余量防止把新档样本挤掉)。 */
    const val PACING_EVIDENCE_HISTORY_SAMPLES = 12
    /** 最少样本数(不足视为证据不足)。 */
    const val PACING_EVIDENCE_MIN_SAMPLES = 3
    /** `mediaMs/elapsed` 中位数下限(千分比):1000 = 交付内容时长 ≥ 实际耗时。 */
    const val PACING_EVIDENCE_MIN_SPEED_PERMILLE = 1_000L
    /**
     * 滑动窗口时间跨度(ms):窗口内累计下载量/累计耗时计带宽。约一两个段时长,能让一次 15s 卡死(0量/满耗时)
     * 显著压低带宽又不过度被历史稀释。卡死时长超窗口时窗口只留该失败段 → 带宽=0 → ABR 彻底降档。
     */
    const val REAL_BW_WINDOW_MS = 20_000L
    /** alpha.9Z:gap 计入带宽前扣掉的「缓冲安全余量」(ms)——缓冲水位高出它的部分视为主动滑行,不算供给损失。 */
    const val BW_GAP_RUNWAY_RESERVE_MS = 10_000L
    /** 2026-08-31 A:顶档滑行余量加严的档位门槛(当前视频档 ≥ 此 height 时启用 20s 余量)。 */
    const val TOP_TIER_GAP_RESERVE_MIN_HEIGHT = 2160
    /**
     * 2026-08-31 A:顶档在位时的 **sustained 分母**滑行余量(ms)——4K 死亡行军(23:24 真机)里旧 10s 余量
     * 把缓冲 16.4s 水位下 14.2s 的 fetcher 排队间隔扣成合法滑行,sus 只剩突发口径(读 30M+,有效供给
     * 才 ~16M),顶档重准入闸被低档突发「合法通过」。20s 与 ABR 顶档水位急救阈值(HeightAware B1)
     * 同值同语义。只作用于 sustained 分母,活跃 est 不收(防千兆 4K 满缓冲滑行被误伤,见
     * isTopTierVideoSelected)。
     */
    const val TOP_TIER_GAP_RUNWAY_RESERVE_MS = 20_000L
    /** alpha.9Z:gap 计量下限,短于此的被迫空转视为噪声。 */
    const val BW_GAP_MIN_MS = 500L
    /** alpha.9Z:gap 计量上限,防单次超长空窗(如长时间暂停后恢复)单样本毒化窗口。 */
    const val BW_GAP_MAX_MS = 30_000L

    /**
     * P11-167:**超过它就认定「不是供给不足」的 gap**(ms)⇒ 不计 active est(按需求空闲/操作开销处理)。
     *
     * 依据(真机 `logs_live_20260921_214100.log`):用户手动**暂停 113 秒**,被记 30s 零字节样本进 active
     * 窗口 → est 塌 0 → `downgrade 1440p → 144p: est=0K` 砸最低档且长时间爬不回。
     * 供给不足时 loader 会立刻再要下一笔(gap 量级≈秒级),故 30s 足以把两者分开,同时仍允许
     * 「慢滴 + 重试」造成的十几秒 gap 照旧入账(那是真实供给证据)。
     */
    const val BW_GAP_IGNORE_MS = 30_000L
    /** alpha.9Z:持续带宽窗口(墙钟 ms)——升档判据「60s 内实际交付字节/墙钟」。 */
    const val SUSTAINED_WINDOW_MS = 60_000L
    /** 2026-08-30:升档重锚合成样本时长(ms)——est 从「声明码率」起步,随后真实样本平滑接管。 */
    const val REAL_BW_RESEED_MS = 4_000L
    /** 2026-08-30:实测消耗码率最少段数——少于 3 段(起播 ~16s)证据不足,返回 -1 防小样本抖动。 */
    const val MEASURED_MIN_SEGS = 3L
    /**
     * alpha.9Z:持续带宽最短跨度,不足视为证据不足返回 -1(顶档闸据此挡冷启动 4K,起播爬档不被卡)。
     * 2026-08-31 15s→10s:ABR 评估只发生在 getNextChunk(缓冲灌满后 loader 停拉=零评估),首灌窗口
     * 实测仅 ~11s——15s 成熟期落在「满缓冲空闲期」内,顶档要等缓冲漏到 10s(~50s 后)才有机会被
     * 评到(20:28 真机:首次升档拖到 53s,1440p 拖到 115s)。10s 让顶档证据在首灌窗口内成熟。
     */
    const val SUSTAINED_MIN_SPAN_MS = 10_000L
    /**
     * P11-203:往返耗时样本的保鲜窗口(ms)。超期即视同无样本(返回 -1)——带宽闸的第四腿
     * (`arrivalCoversBuffer`)要判的是「**现在**再向这一档要一段多久到手」,几分钟前的往返对当下
     * 没有解释力(链路状态可以整段翻转,见 docs §39.12.6 否证线①)。取 90s:与顶档/试探失败的
     * 冷却同量级(一段饥饿及其降档冷却的完整周期),且远大于 SABR 正常请求间隔(实测 2~7s)。
     */
    const val ROUND_TRIP_EVIDENCE_MS = 90_000L
  }
}

/**
 * 终端错误——RELOAD_PLAYER_RESPONSE / InvalidPoToken / SABR_ERROR / 重试耗尽。
 * [SabrDataSource.open] 捕获 → [com.kirin.mt.core.youtube.sabr.SabrStreamRegistry.evict] → 播放器 error-retry 重 harvest。
 */
internal class SabrTerminalException(message: String) : Exception(message)

/**
 * 2026-10-12(P11-250):**一笔响应**的解析状态。
 *
 * `headerId` 是 UMP 在一笔响应内给媒体段编的序号 —— 服务端**每笔响应从 0 重排**,并且按 0/1/2 这种
 * 小池滑动复用(所以同一场会话里反复出现 `MEDIA_HEADER duplicate headerId=`)。
 * 也就是说:它的作用域是**一笔响应**,不是 fetcher、不是会话。
 *
 * 把 [partialSegments] 放进这个"与响应同生命周期"的容器,而不是挂在 fetcher 上,修的是
 * 2026-10-12 真机那次连续重载:响应被早停(P11-217/218)掐断后,登记了 header 却等不到 MEDIA_END
 * 的段留在表里跨到了下一笔;下一笔服务端把同一个 headerId 给了**被白名单跳过的格式**,而 skip 分支
 * 只跳过 header、不登记 —— 于是那些字节被 `PART_MEDIA` 追加进了上一笔遗留的音频段
 * (60 779B → 2 478 617B),假音频喂到解码器 → `Skipping atom with length > 2147483647`
 * → Source error → 整场重载。判读全文见 docs/youtube-sabr-abr-upshift-notes.md §53。
 *
 * 为什么必须是调用内局部量:与 [DiscardTracker] 同因 —— fetcher 是**跨轨共享**的(音频/视频两个
 * loader 并发进 `media()`,由 `dispatcher` 串行),实例字段会串场。
 */
private class ResponseParseState {
  /** 正在处理的 partial 段(headerId → Segment,MEDIA 累积/MEDIA_END 收尾)。 */
  val partialSegments = mutableMapOf<Int, SabrSegment>()

  /**
   * P11-390:**本笔响应**里读全并通过长度校验的 (itag, seq)。早停判据用它替代跨响应的
   * `bufferedSegments` —— 后者只说明「播放器以前取走过这一段」,不能证明本笔已读全。
   * 打包成一个 Long(itag 在高 32 位)以避免每次分配 Pair。
   */
  private val completedSeqs = mutableSetOf<Long>()

  fun markCompleted(itag: Int, seq: Long) {
    completedSeqs.add((itag.toLong() shl 32) or (seq and 0xFFFF_FFFFL))
  }

  fun completed(itag: Int, seq: Long): Boolean =
    completedSeqs.contains((itag.toLong() shl 32) or (seq and 0xFFFF_FFFFL))
}

/**
 * 2026-09-20(无效流量取证):**一次响应内**被整段丢弃的媒体字节与来源 itag。
 *
 * **为什么是调用内局部量而不是 fetcher 的实例字段**:fetcher 是**跨轨共享**的(SabrMediaPeriod 注释:
 * 「底层共享同一 SABR 会话/fetcher——这是修 60s 断崖的核心」),视频与音频两个 loader 会并发进
 * `media()`;实例字段会互相踩,统计出来的数会串场。
 */
private class DiscardTracker {
  var bytes = 0L
  /** MEDIA_HEADER 被白名单跳过时记 headerId→itag——PART_MEDIA 只有 headerId,靠它才认得出是谁的字节。 */
  val headerItags = mutableMapOf<Int, Int>()
  val itags = mutableSetOf<Int>()
}
