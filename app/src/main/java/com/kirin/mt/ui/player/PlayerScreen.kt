package com.kirin.mt.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.kirin.mt.R
import com.kirin.mt.core.model.SourceBili
import com.kirin.mt.core.model.SourceHongguo
import com.kirin.mt.core.model.VideoSummary
import com.kirin.mt.core.model.isWatchCompleted
import com.kirin.mt.core.model.shouldAdvanceToNextHistoryEpisode
import com.kirin.mt.core.network.BiliApiCodeException
import com.kirin.mt.core.network.FavoriteFolder
import com.kirin.mt.core.network.VideoRepository
import com.kirin.mt.core.network.HongguoAppRepository
import com.kirin.mt.core.player.AirJumpSegment
import com.kirin.mt.core.player.BiliMediaDataSourceFactory
import com.kirin.mt.core.player.HongguoDataSource
import com.kirin.mt.core.player.CdnRewriter
import com.kirin.mt.core.player.CdnSelection
import com.kirin.mt.core.player.CdnSelector
import com.kirin.mt.core.player.DanmakuCapacity
import com.kirin.mt.core.player.DanmakuEntry
import com.kirin.mt.core.player.DanmakuSettings
import com.kirin.mt.core.player.DanmakuSettingsStore
import com.kirin.mt.core.player.PlaybackInfo
import com.kirin.mt.core.player.PlaybackCdnPreference
import com.kirin.mt.core.player.DefaultPlaybackSpeed
import com.kirin.mt.core.player.PlaybackCodecPreference
import com.kirin.mt.core.player.YoutubeCodecPreference
import com.kirin.mt.core.player.PlaybackQualityPreference
import com.kirin.mt.core.player.YoutubeDeliveryPriority
import com.kirin.mt.core.player.YoutubeDefaultQuality
import com.kirin.mt.core.player.YoutubeStartQuality
import com.kirin.mt.core.player.PlaybackQuality
import com.kirin.mt.core.player.PlaybackEpisode
import com.kirin.mt.core.player.PlaybackRepository
import com.kirin.mt.core.player.SubtitleTracks
import com.kirin.mt.core.player.LastPlayedStore
import com.kirin.mt.core.player.PlaybackRequest
import com.kirin.mt.core.player.PlaybackTrack
import com.kirin.mt.core.player.PlaybackVideoMetadata
import com.kirin.mt.core.player.VideoshotData
import com.kirin.mt.core.player.createTvPlaybackLoadControl
import com.kirin.mt.core.player.SabrLoadErrorHandlingPolicy
import com.kirin.mt.core.youtube.YoutubeChannel
import com.kirin.mt.core.storage.HongguoHistoryEntry
import com.kirin.mt.core.youtube.YoutubeHistoryStore
import com.kirin.mt.core.youtube.YoutubeLoadProgress
import com.kirin.mt.core.youtube.YoutubeLoadStep
import com.kirin.mt.core.youtube.YoutubePlaybackBlockedException
import com.kirin.mt.core.youtube.sabr.SabrAwareDataSourceFactory
import com.kirin.mt.core.youtube.sabr.SabrStreamRegistry
import com.kirin.mt.core.youtube.sabr.media.HeightAwareAdaptiveTrackSelectionFactory
import com.kirin.mt.core.youtube.sabr.media.SabrAbrMemory
import com.kirin.mt.core.youtube.sabr.media.SabrBandwidthMeter
import com.kirin.mt.core.youtube.sabr.media.SabrManifest
import com.kirin.mt.core.youtube.sabr.media.SabrMediaFetcher
import com.kirin.mt.core.youtube.sabr.media.SabrMediaSource
import com.kirin.mt.core.util.LogCatcherUtil
import com.kirin.mt.ui.common.ClockOverlay
import com.kirin.mt.ui.common.FeedStatusScreen
import com.kirin.mt.ui.common.currentClockMinuteKey
import com.kirin.mt.ui.common.currentClockText
import com.kirin.mt.ui.i18n.LocalChineseTextConverter
import com.kirin.mt.ui.player.common.PlaybackStallWatchdog
import com.kirin.mt.ui.theme.BiliColors
import com.kirin.mt.ui.theme.BiliMotion
import com.kirin.mt.ui.theme.BiliSizing
import com.kirin.mt.ui.theme.BiliSpacing
import com.kirin.mt.ui.theme.BiliTypography
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient

@Composable
fun PlayerScreen(
  request: PlaybackRequest,
  // 播放队列连播(镜像移动端 MobilePlayerScreen.playQueue):播放列表场景起播时由 shell 快照,
  // 播完优先按队列下一项连播(优先于下一分P);Related 面板有队列后续时直接显示队列,不拉在线。
  playQueue: List<VideoSummary> = emptyList(),
  videoRepository: VideoRepository,
  playbackRepository: PlaybackRepository,
  youtubeRepository: com.kirin.mt.core.youtube.YoutubeRepository,
  youtubeHistoryStore: YoutubeHistoryStore,
  /** 红果本地播放历史(P11-341):红果匿名端无服务端历史,起播/保存进度写这里。 */
  hongguoHistoryStore: com.kirin.mt.core.storage.HongguoHistoryStore,
  /** UP 面板「关注」的 YouTube 侧数据源(免登录,与频道主页那颗关注按钮同一份列表)。 */
  youtubeChannelStore: com.kirin.mt.core.youtube.YoutubeChannelStore,
  danmakuSettingsStore: DanmakuSettingsStore,
  playbackHttpClient: OkHttpClient,
  cdnSelector: CdnSelector,
  playbackCodecPreference: PlaybackCodecPreference,
  /** P11-131/P11-133:YouTube 专用解码器(与 [playbackCodecPreference] 拆开,值域是 YouTube 自己的)。 */
  youtubePlaybackCodecPreference: YoutubeCodecPreference,
  playbackQualityPreference: PlaybackQualityPreference,
  youtubeDefaultQuality: YoutubeDefaultQuality,
  youtubeStartQuality: YoutubeStartQuality,
  // P11-126:起播预算要按 YouTube 交付档分档(见 YoutubeLaunchBudget),而 PlaybackRequest 上没有
  // delivery-priority 字段(该值本来只在 resolver 内部从 appSettingsStore 读,UI 层拿不到)。
  // 故照本文件既有的 settings.* 透传范式(AppShell 已有 20+ 个同类入参)把它传进来,只用于算预算。
  youtubeDeliveryPriority: YoutubeDeliveryPriority = YoutubeDeliveryPriority.Sabr,
  defaultPlaybackSpeed: DefaultPlaybackSpeed,
  /** P11-131:YouTube 起播专用倍速(与 [defaultPlaybackSpeed] 拆开,互不影响)。 */
  youtubeDefaultSpeed: DefaultPlaybackSpeed,
  bufferMaxMs: Int,
  playbackCdnPreference: PlaybackCdnPreference,
  seekPreviewSpritesEnabled: Boolean,
  airJumpAssistantEnabled: Boolean,
  confirmPlaybackExit: Boolean,
  autoPlayNextEpisode: Boolean,
  autoPlayRelatedVideo: Boolean,
  autoReturnHomeOnCompletion: Boolean,
  showClock: Boolean,
  showMiniProgressBar: Boolean,
  playerLogOverlayEnabled: Boolean,
  onBack: () -> Unit,
  onOpenUpSpace: (mid: Long, ownerName: String, ownerFace: String) -> Unit = { _, _, _ -> },
  onOpenYoutubeChannel: (channelId: String, channelName: String, avatar: String) -> Unit = { _, _, _ -> },
  /** 控制栏「评论」:把评论页叠到播放器之上(AppShell commentRequest 覆盖层),不退出播放。 */
  onOpenComments: (PlaybackRequest) -> Unit = {},
  spaceReturnKey: Int = 0,
) {
  val context = LocalContext.current
  val rootView = LocalView.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val coroutineScope = rememberCoroutineScope()
  val lastPlayedStore = remember { LastPlayedStore(context) }
  val textConverter = LocalChineseTextConverter.current
  val showClockState = rememberUpdatedState(showClock)
  var activeRequest by remember(request) { mutableStateOf(request) }
  var displayRequest by remember(request) { mutableStateOf(request) }
  var playerState by remember(activeRequest.bvid, activeRequest.cid, activeRequest.preferredQualityId) {
    mutableStateOf<PlayerScreenState>(PlayerScreenState.Loading)
  }
  var metadata by remember(request) { mutableStateOf<PlaybackVideoMetadata?>(null) }
  var sidePanelVideos by remember { mutableStateOf<List<VideoSummary>>(emptyList()) }
  var sidePanelLoading by remember { mutableStateOf(false) }
  var sidePanelLoadToken by remember { mutableLongStateOf(0L) }
  var upVideoCache by remember { mutableStateOf<Map<String, List<VideoSummary>>>(emptyMap()) }
  var upVideoOrder by remember { mutableStateOf(UpVideoOrderLatest) }
  var upFollowed by remember { mutableStateOf(false) }
  var upFollowLoading by remember { mutableStateOf(false) }
  var showUnfollowConfirm by remember { mutableStateOf(false) }
  var unfollowConfirmFocusedConfirm by remember { mutableStateOf(false) }
  // 点赞/投币/收藏 互动状态(UGC)。初始值由 PlaybackRepository check 端点预填进 metadata。
  var liked by remember { mutableStateOf(false) }
  var likeCount by remember { mutableIntStateOf(0) }
  var coined by remember { mutableStateOf(false) }
  var coinCount by remember { mutableIntStateOf(0) }
  var faved by remember { mutableStateOf(false) }
  var favCount by remember { mutableIntStateOf(0) }
  var interactionBusy by remember { mutableStateOf(false) }
  var showCoinDialog by remember { mutableStateOf(false) }
  var coinDialogFocusedIndex by remember { mutableIntStateOf(0) }
  var favFolders by remember { mutableStateOf<List<FavoriteFolder>>(emptyList()) }
  var favLoading by remember { mutableStateOf(false) }
  var favSelectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
  var favLoadedForAid by remember { mutableLongStateOf(0L) }
  var interactionToast by remember { mutableStateOf<Toast?>(null) }
  var clockText by remember { mutableStateOf(currentClockText()) }
  var clockMinuteKey by remember { mutableLongStateOf(currentClockMinuteKey()) }
  var currentCodecText by remember { mutableStateOf("") }
  var danmakuEntries by remember { mutableStateOf<List<DanmakuEntry>>(emptyList()) }
  // danmakuEntries 所属 cid。stall 自动重试会重跑 launch effect，若在那里清空 entries，
  // 而下方的弹幕加载 effect 键是 (enabled, cid) 不会重跑，弹幕就永久消失、只能手动
  // 关/开弹幕开关找回（2026-11-13 真机 20:55:19、20:57:27 两次重试后续均无弹幕）。
  // 这里用 cid 标记归属：渲染层只在 cid 匹配时下发，换视频时不显示上一支视频的弹幕。
  var danmakuLoadedCid by remember { mutableLongStateOf(0L) }
  // 本次 launch 实际下发的主用视频 URL。stall 重载时用它把当前 CDN host 临时拉黑，
  // 下一次 launch 才会真正换节点（B站直连 DASH 没有 SABR 的换会话能力）。
  var currentPrimaryVideoUrls by remember { mutableStateOf<List<String>>(emptyList()) }
  var videoshotData by remember { mutableStateOf<VideoshotData?>(null) }
  var videoshotSprites by remember { mutableStateOf<Map<String, ImageBitmap>>(emptyMap()) }
  var airJumpSegments by remember { mutableStateOf<List<AirJumpSegment>>(emptyList()) }
  var warnedAirJumpIds by remember { mutableStateOf(emptySet<String>()) }
  var skippedAirJumpIds by remember { mutableStateOf(emptySet<String>()) }
  var lastAirJumpPositionMs by remember { mutableLongStateOf(0L) }
  var controlsVisible by remember { mutableStateOf(false) }
  var progressFocused by remember { mutableStateOf(false) }
  // P11-124:三级焦点(动作行 → 进度条 → 控制行)。B站 版式顶部多了动作行(点赞/收藏/投币/稍后再看/评论),
  // 故在 progressFocused 之上再加「焦点在动作行 + 当前项下标」两态;焦点唯一(actionFocused 为真时
  // 进度条/控制行都不高亮)。YouTube 版式无动作行,这两个状态恒为 false/0,行为不变。
  var actionFocused by remember { mutableStateOf(false) }
  var focusedActionIndex by remember { mutableIntStateOf(0) }
  // P11-124(追加):B站 控制行「画面旋转」——按一次循环 +90°,只转视频画面(弹幕/预览/控制层不跟转)。
  var videoRotation by remember { mutableIntStateOf(0) }
  // P11-124(追加):B站 控制行「播放序列」——false = 列表播放(默认),true = 单视频循环(REPEAT_MODE_ONE)。
  var singleVideoLoop by remember { mutableStateOf(false) }
  var focusedControl by remember { mutableStateOf(PlayerControl.Episodes) }
  var activePanel by remember { mutableStateOf(PlayerPanel.None) }
  var focusedPanelIndex by remember { mutableIntStateOf(0) }
  var selectedQuality by remember { mutableStateOf<PlaybackQuality?>(null) }
  // 实际播放档位(随 onVideoSizeChanged 更新),用于画质面板高亮——保证「显示=实际播放」。
  // 与 selectedQuality(请求档,供重载 preferredQualityId)分离:Auto 自适应降档时显示跟随实际,
  // 但重载仍按请求档起播。
  var actualQuality by remember { mutableStateOf<PlaybackQuality?>(null) }
  val storedDanmakuSettings by danmakuSettingsStore.settings.collectAsState(initial = DanmakuSettings())
  var danmakuSettings by remember { mutableStateOf(DanmakuSettings()) }
  // P11-131:起播倍速按内容源取 B站 / YouTube 两份值之一。remember 保持**无 key**——沿用「每个播放器
  // 实例只初始化一次」的既有语义;若按 request 上 key,播放中自动连播/换源会把用户在倍速菜单里临时
  // 调过的值冲掉。用入参 request(而非 activeRequest)判源,同一实例内不随换源改速。
  val initialPlaybackSpeed = if (request.isYoutube) youtubeDefaultSpeed else defaultPlaybackSpeed
  var playbackSpeed by remember { mutableFloatStateOf(initialPlaybackSpeed.value) }
  var previewPositionMs by remember { mutableStateOf<Long?>(null) }
  val playbackPositionState = remember { mutableLongStateOf(0L) }
  val playbackDurationState = remember { mutableLongStateOf(0L) }
  val playbackBufferedPercentageState = remember { mutableLongStateOf(0L) }
  var danmakuSyncToken by remember { mutableLongStateOf(0L) }
  var playbackPaused by remember { mutableStateOf(false) }
  /** 中央暂停标志可见性:暂停时显示,5s 无操作自动隐藏(见 pauseIndicatorEffect)。 */
  var showPauseIndicator by remember { mutableStateOf(false) }
  /** 用户操作计数:每次 showControls() 递增,重启暂停标志隐藏计时。 */
  var pauseInteractionToken by remember { mutableIntStateOf(0) }
  var playerActuallyPlaying by remember { mutableStateOf(false) }
  /** 内存态诊断：launch 协程当前步骤，不依赖 logcat，PGC 卡死时叠层直接显示。 */
  var launchStep by remember { mutableStateOf("") }
  // YouTube 加载步骤提示：收集 resolver 写入的全局 step，加载叠层显示当前阶段(对齐 MobilePlayerScreen)。
  val youtubeLoadStep by YoutubeLoadProgress.step.collectAsState()
  var retryKey by remember { mutableLongStateOf(0L) }
  // stall 自动恢复:BUFFERING 且进度长时间不前进时,记当前位置并 bump retryKey 重载源续播。
  // autoResumePositionMs=-1L 表示无续播位(走 saved progress);>=0 时 launch effect 优先 seekTo 它。
  var autoResumePositionMs by remember { mutableLongStateOf(-1L) }
  // alpha.52:SABR 源不可 seekTo(LENGTH_UNSET 双 init 崩)→ 中段 seek 走「重新起播」:记目标位置 + bump
  // sabrSeekReloadKey 重跑 launch effect(fresh MediaSource + startMs=target,窗口内复用会话/跨窗口新 harvest)。
  // pendingSABRSeekMs 由 launch effect 消费后置空,避免重复 seek。
  var pendingSABRSeekMs by remember { mutableStateOf<Long?>(null) }
  var sabrSeekReloadKey by remember { mutableIntStateOf(0) }
  // P11-203:seek 后的 stall 判死宽限截止时刻(elapsedRealtime)。见 [SeekStallGraceMs]。
  var seekStallGraceUntilMs by remember { mutableLongStateOf(0L) }
  var autoRetryCount by remember { mutableIntStateOf(0) }
  // P11-99c:onPlayerError 专用重试预算(与 stall 看门狗的 autoRetryCount 分开)。降级链 SABR→DASH
  // →HLS 有 3 级,共享 2 次预算会在 HLS 降级触发前烧完(09-15 00:22 真机:SABR 2000 用 #1、DASH
  // 2001 网络抖动用 #2、DASH 403 无预算直接 Failed)。isPlaying 后清零。
  var errorRetryCount by remember { mutableIntStateOf(0) }
  // P11-85 深度重试去重:每视频只放行一次(换视频重置),防无限重载。
  var sabrDeepRetryUsedForBvid by remember { mutableStateOf<String?>(null) }
  var lastPlaybackExitBackPressMs by remember { mutableLongStateOf(0L) }
  var playbackExitConfirmToast by remember { mutableStateOf<Toast?>(null) }
  var playbackCompletionToast by remember { mutableStateOf<Toast?>(null) }
  var completionReported by remember { mutableStateOf(false) }
  /** 播放器主协程可能卡在 prepare/网络；按返回时强制取消并退出。 */
  var playbackLaunchJob by remember { mutableStateOf<Job?>(null) }
  var completionActionToken by remember { mutableLongStateOf(0L) }
  var completionActionJob by remember { mutableStateOf<Job?>(null) }
  val controlsFocusRequester = remember { FocusRequester() }
  // alpha.9X(ceiling 滞回):抽成命名实例——既给 ExoPlayer 做带宽计(ABR 选轨),又传给 SabrMediaSource.
  // Factory 让 DefaultSabrChunkSource 读带宽估计判定「待放宽档位是否持续达标」。
  val bandwidthMeter = remember {
    // alpha.9X(带宽驱动选档):包装成 SabrBandwidthMeter,getBitrateEstimate 返回 SabrMediaFetcher 实测真实带宽
    // (中位数)——DefaultBandwidthMeter 被 SabrDataSource 的内存瞬时读样本污染(bw= 1M↔437M 跳变)不可信,
    // 媒体3 原生 ABR 拿到可信带宽才能按真实网速升降档(不再需要 exclude/force 补丁,见 youtube-sabr-abr-upshift-notes.md)。
    SabrBandwidthMeter(
      DefaultBandwidthMeter.Builder(context)
        .setInitialBitrateEstimate(youtubeStartQuality.seedBps())
        .build()
    )
  }
  // P11-128:工厂实例提到 composable 层(不能在下面 `remember(bufferMaxMs){}` 里再调 remember)——
  // 起播锁高(替代 setMin/MaxVideoSize)通过它下发/释放,DisposableEffect 与 loadRequest 都要用。
  val abrSelectionFactory = remember { HeightAwareAdaptiveTrackSelectionFactory() }
  val player = remember(bufferMaxMs) {
    // alpha.9X:YouTube SABR Auto 升档——视频 TrackGroup 是 H264+VP9 混合 mime 组,DefaultTrackSelector
    // 默认不允许混合 mime 进同一条 adaptive selection,把选组锁在选定轨的 mime 上(选定 VP9 就只剩 1 轨,
    // 永不升档)。显式 DefaultTrackSelector 开视频混合 mime + 非无缝自适应 + 多自适应,让选择器把 5 档
    // 正确组进 adaptive selection 供 ABR 爬升。(B站 DASH 同组多 codec 也正确处理,无副作用;单轨组不受影响。)
    // alpha.9Y(分辨率优先选档):媒体3 原生按 bitrate 选档会被 YouTube bitrate/height 错位卡在
    // 1080p 不升(1440p 声明 13.9M < 1080p 14.4M)。注入按 height 选档的自定义 selection(见
    // HeightAwareAdaptiveTrackSelection),带宽只当门槛。混合 mime 组走自定义,音频等退化父类。
    // alpha.97(修「Auto 永不升过 1080p」根因,同 MobilePlayerScreen):clearViewportSizeConstraints 置
    // isViewportSizeLimitedByPhysicalDisplaySize=false,解除「物理屏=视口」隐性约束,否则超屏分辨率
    // (1440p/2160p)永远拿不到 ADAPTIVE 资格。
    val trackSelector = DefaultTrackSelector(context, abrSelectionFactory)
    trackSelector.setParameters(
      DefaultTrackSelector.Parameters.Builder()
        .setAllowVideoMixedMimeTypeAdaptiveness(true)
        .setAllowVideoNonSeamlessAdaptiveness(true)
        .setAllowMultipleAdaptiveSelections(true)
        .clearViewportSizeConstraints()
        .build()
    )
    ExoPlayer.Builder(context)
      // P11-197:SABR 续拉门槛按最近一次实测往返抬高(非 SABR / 无样本时返回 0 = 原生行为)。
      // P11-303:显式按 source 收口 —— SabrAbrMemory 是单例且样本 15 分钟内有效,若全局接线,
      // B站/直播/TVBox 在看完 YouTube 后的一段时间里会继承 SABR 门槛与档位 cap(含 P11-302 的
      // draining 状态),语义越界。非 SABR 源一律返回 0,交回 media3 原生行为。
      .setLoadControl(createTvPlaybackLoadControl(
        bufferMaxMs,
        readAheadMinBufferUs = {
          if (activeRequest.isYoutube) SabrAbrMemory.readAheadMinBufferUs() else 0L
        },
        // P11-230:按档位的缓冲上限(≥1440p 收到 20s)—— 压住 Java 堆里的样本量(4K 50s ≈ 180MB)。
        // P11-303:同上,只对 SABR 生效;B站不继承上一场 YouTube 的档位 cap。
        bufferedCapUs = {
          if (activeRequest.isYoutube) SabrAbrMemory.heavyTierBufferedCapUs() else 0L
        },
      ))
      .setTrackSelector(trackSelector)
      // 起始挡位:seed 初始带宽估计到目标档码率/0.7 → 目标挡命中起始档,之后带宽实测自然爬升。
      // (media3 1.10.0 初始选轨纯带宽驱动,resolver 挪 index0 无效;同一 [bandwidthMeter] 实例复用给
      // SabrMediaSource.Factory 读带宽估计做 ceiling 放宽判定。)
      .setBandwidthMeter(bandwidthMeter)
      .build()
  }
  val playbackWakeLock = remember(context) {
    context.applicationContext.createPlayerWakeLock()
  }

  LaunchedEffect(storedDanmakuSettings) {
    danmakuSettings = storedDanmakuSettings
  }

  DisposableEffect(Unit) {
    onDispose {
      completionActionJob?.cancel()
      completionActionJob = null
      playbackExitConfirmToast?.cancel()
      playbackCompletionToast?.cancel()
      interactionToast?.cancel()
    }
  }

  fun showPlaybackExitConfirmToast() {
    playbackExitConfirmToast?.cancel()
    playbackExitConfirmToast = Toast.makeText(context, context.getString(R.string.player_exit_confirm_toast), Toast.LENGTH_SHORT).also { toast ->
      toast.show()
    }
  }

  fun cancelPlaybackExitConfirmToast() {
    playbackExitConfirmToast?.cancel()
    playbackExitConfirmToast = null
  }

  fun showPlaybackCompletionToast(message: String) {
    playbackExitConfirmToast?.cancel()
    playbackCompletionToast?.cancel()
    playbackCompletionToast = Toast.makeText(context, message, Toast.LENGTH_LONG).also { toast ->
      toast.show()
    }
  }

  fun cancelPlaybackCompletionToast() {
    playbackCompletionToast?.cancel()
    playbackCompletionToast = null
  }

  fun cancelPendingCompletionAction() {
    completionActionJob?.cancel()
    completionActionJob = null
    completionActionToken += 1L
    cancelPlaybackCompletionToast()
  }

  fun acquirePlaybackWakeLock() {
    runCatching {
      if (playbackWakeLock?.isHeld != true) {
        playbackWakeLock?.acquire(PlayerWakeLockTimeoutMs)
      }
    }
  }

  fun releasePlaybackWakeLock() {
    runCatching {
      if (playbackWakeLock?.isHeld == true) {
        playbackWakeLock.release()
      }
    }
  }

  /**
   * P11-124:控制行重新出现时的初焦项。三份显式项集([BiliPlayerControls] / [YoutubePlayerControls] /
   * [GenericPlayerControls])的首项都是「倍速文案」= Speed,故不再按源判断
   * (entries 过滤路径已退场 —— 任何源都不再靠 [PlayerControl.entries] 的声明顺序取序)。
   */
  fun defaultFocusedControl(): PlayerControl = PlayerControl.Speed

  fun showControls() {
    if (!controlsVisible && activePanel == PlayerPanel.None) {
      focusedControl = defaultFocusedControl()
      progressFocused = false
      // P11-124:控制栏重新出现 = 焦点回到控制行(动作行/进度条让焦)。
      actionFocused = false
      focusedActionIndex = 0
    }
    controlsVisible = true
    pauseInteractionToken++
    runCatching { controlsFocusRequester.requestFocus() }
  }

  // Returning from a UP 主主页 opened from the player chip: re-open the UP videos panel on the 查看主页 chip.
  LaunchedEffect(spaceReturnKey) {
    if (spaceReturnKey > 0 && playerState is PlayerScreenState.Ready) {
      withFrameNanos { }
      activePanel = PlayerPanel.UpVideos
      focusedPanelIndex = UpFocusHome
      showControls()
    }
  }

  fun persistDanmakuSettings(next: DanmakuSettings) {
    danmakuSettings = next
    coroutineScope.launch {
      danmakuSettingsStore.setSettings(next)
    }
  }

  fun hideControlsForPlayback() {
    if (showUnfollowConfirm) return
    activePanel = PlayerPanel.None
    previewPositionMs = null
    progressFocused = false
    // P11-124:控制层整块隐藏,动作行焦点一并复位。
    actionFocused = false
    focusedActionIndex = 0
    controlsVisible = false
  }

  fun toggleControlsFromRemoteMenu() {
    if (!playbackPaused && controlsVisible && activePanel == PlayerPanel.None && previewPositionMs == null) {
      hideControlsForPlayback()
    } else {
      showControls()
    }
  }

  fun maxDurationMs(): Long {
    return player.duration.takeIf { it != C.TIME_UNSET && it > 0L }
      ?: playbackDurationState.longValue.coerceAtLeast(0L)
  }

  fun alignPreviewTarget(targetMs: Long, currentPreviewMs: Long?, deltaMs: Long, maxDurationMs: Long): Long {
    return videoshotData.alignPreviewTarget(
      targetMs = targetMs,
      currentPreviewMs = currentPreviewMs,
      deltaMs = deltaMs,
      maxDurationMs = maxDurationMs,
      enabled = seekPreviewSpritesEnabled,
    )
  }

  /**
   * alpha.52:SABR 源中段 seek 路由——progressive 直链 SABR 源 LENGTH_UNSET,Media3 原生 seekTo
   * 会重开 DataSource 喂双 init 致 MatroskaExtractor "Multiple Segment elements not supported" 崩。
   * 故 SABR seek 改走「重新起播」:记 pendingSABRSeekMs + bump sabrSeekReloadKey 重跑 launch effect
   * (fresh MediaSource → fresh extractor → 单 init;目标经 startMs 透传进 sabr:// URL,resolver 按
   * 窗口锚定,窗口内复用会话/跨窗口新 harvest)。非 SABR(B站等)保持直接 player.seekTo。
   */
  fun routeSeek(targetMs: Long) {
    val maxMs = maxDurationMs().takeIf { it > 0L } ?: Long.MAX_VALUE
    val clamped = targetMs.coerceIn(0L, maxMs)
    // P11-203:两条分支都会让「位置停在目标点等数据」——置一次 stall 判死宽限,别把这次重新缓冲判成挂死。
    seekStallGraceUntilMs = SystemClock.elapsedRealtime() + SeekStallGraceMs
    if ((playerState as? PlayerScreenState.Ready)?.info?.isSabrProgressive() == true) {
      pendingSABRSeekMs = clamped
      sabrSeekReloadKey++
    } else {
      player.seekTo(clamped)
    }
  }

  fun commitPreviewSeek(revealControls: Boolean = controlsVisible || progressFocused) {
    val target = previewPositionMs ?: return
    routeSeek(target)
    playbackPositionState.longValue = target
    danmakuSyncToken += 1L
    previewPositionMs = null
    if (revealControls) {
      showControls()
    } else {
      progressFocused = false
      actionFocused = false
    }
  }

  fun updatePreviewSeek(deltaMs: Long, revealControls: Boolean = controlsVisible || progressFocused) {
    val maxDuration = maxDurationMs().takeIf { it > 0L } ?: Long.MAX_VALUE
    val basePosition = previewPositionMs
      ?: player.currentPosition.takeIf { it >= 0L }
      ?: playbackPositionState.longValue
    val target = (basePosition + deltaMs).coerceIn(0L, maxDuration)
    previewPositionMs = alignPreviewTarget(
      targetMs = target,
      currentPreviewMs = previewPositionMs,
      deltaMs = deltaMs,
      maxDurationMs = maxDuration,
    )
    activePanel = PlayerPanel.None
    if (revealControls) {
      progressFocused = true
      // P11-124:焦点唯一——seek 预览把焦点拉到进度条,动作行让焦。
      actionFocused = false
      showControls()
    } else {
      progressFocused = false
      actionFocused = false
    }
  }

  fun handleAirJumpPosition(currentPositionMs: Long) {
    if (!airJumpAssistantEnabled || previewPositionMs != null || airJumpSegments.isEmpty()) {
      lastAirJumpPositionMs = currentPositionMs
      return
    }

    if (currentPositionMs < lastAirJumpPositionMs - AirJumpRewindResetThresholdMs) {
      val resetIds = airJumpSegments
        .filter { segment -> currentPositionMs < segment.startMs - AirJumpRewindResetLeadMs }
        .map(AirJumpSegment::id)
        .toSet()
      if (resetIds.isNotEmpty()) {
        warnedAirJumpIds = warnedAirJumpIds - resetIds
        skippedAirJumpIds = skippedAirJumpIds - resetIds
      }
    }
    lastAirJumpPositionMs = currentPositionMs

    val hitSegment = airJumpSegments.firstOrNull { segment ->
      segment.id !in skippedAirJumpIds &&
        currentPositionMs >= segment.startMs &&
        currentPositionMs < segment.endMs
    }
    if (hitSegment != null) {
      cancelPlaybackCompletionToast()
      val targetPositionMs = hitSegment.endMs.coerceIn(
        0L,
        maxDurationMs().takeIf { it > 0L } ?: hitSegment.endMs,
      )
      skippedAirJumpIds = skippedAirJumpIds + hitSegment.id
      warnedAirJumpIds = warnedAirJumpIds + hitSegment.id
      routeSeek(targetPositionMs)
      playbackPositionState.longValue = targetPositionMs
      danmakuSyncToken += 1L
      val duration = maxDurationMs().takeIf { it > 0L } ?: 0L
      if (duration <= 0L || targetPositionMs < duration - AirJumpCompletionToastSuppressMs) {
        Toast.makeText(context, context.getString(R.string.player_air_jump_skipped), Toast.LENGTH_SHORT).show()
      }
      return
    }

    val warningSegment = airJumpSegments.firstOrNull { segment ->
      segment.id !in warnedAirJumpIds &&
        segment.id !in skippedAirJumpIds &&
        currentPositionMs >= segment.startMs - AirJumpWarningLeadMs &&
        currentPositionMs < segment.startMs
    }
    if (warningSegment != null) {
      warnedAirJumpIds = warnedAirJumpIds + warningSegment.id
      Toast.makeText(context, context.getString(R.string.player_air_jump_will_skip), Toast.LENGTH_LONG).show()
    }
  }

  suspend fun saveProgressNow() {
    val state = playerState as? PlayerScreenState.Ready ?: return
    val currentPositionMs = player.currentPosition.takeIf { it >= 0L } ?: 0L
    val currentDurationMs = player.duration.takeIf { it != C.TIME_UNSET }
      ?: playbackDurationState.longValue
    playbackRepository.saveProgress(
      bvid = state.info.bvid,
      cid = state.info.cid,
      positionMs = currentPositionMs,
      durationMs = currentDurationMs,
    )
    // YouTube 播放历史：同步更新本地历史列表的进度（断电续播 + 历史 tab 展示）。
    if (activeRequest.isYoutube) {
      runCatching {
        youtubeHistoryStore.updatePosition(
          videoId = state.info.bvid,
          positionMs = currentPositionMs,
          durationMs = currentDurationMs,
        )
      }
    }
    // 红果本地历史(P11-341):同步更新进度与真实时长(起播时 duration 未知,这里回填)。
    if (activeRequest.source == SourceHongguo && activeRequest.hongguoSeriesId.isNotBlank()) {
      runCatching {
        hongguoHistoryStore.updatePosition(
          seriesId = activeRequest.hongguoSeriesId,
          positionMs = currentPositionMs,
          durationMs = currentDurationMs,
        )
      }
    }
  }

  suspend fun reportProgressNow(overrideProgressSeconds: Int? = null) {
    // YouTube/TVBox 无 B 站 heartbeat，跳过上报；本地进度保存仍走 saveProgressNow。
    if (activeRequest.isYoutube || activeRequest.isTvbox) return
    val state = playerState as? PlayerScreenState.Ready ?: return
    val progressSeconds = overrideProgressSeconds
      ?: ((player.currentPosition.takeIf { it >= 0L } ?: playbackPositionState.longValue).coerceAtLeast(0L) / 1000L).toInt()
    playbackRepository.reportProgress(
      bvid = state.info.bvid,
      cid = state.info.cid,
      progressSeconds = progressSeconds,
      epId = activeRequest.epId,
      seasonId = activeRequest.seasonId,
      subType = activeRequest.subType,
      aid = activeRequest.aid,
    )
  }

  suspend fun saveAndReportProgressNow(overrideProgressSeconds: Int? = null) {
    val progressOverride = overrideProgressSeconds ?: if (completionReported) CompletedProgressSeconds else null
    if (progressOverride == null) {
      saveProgressNow()
    }
    reportProgressNow(progressOverride)
  }

  fun saveProgress() {
    coroutineScope.launch {
      saveProgressNow()
    }
  }

  fun saveAndReportProgress(overrideProgressSeconds: Int? = null) {
    coroutineScope.launch {
      saveAndReportProgressNow(overrideProgressSeconds)
    }
  }

  fun finishPlayer(onFinished: () -> Unit) {
    cancelPlaybackExitConfirmToast()
    cancelPendingCompletionAction()
    coroutineScope.launch {
      val progressOverride = if (completionReported) CompletedProgressSeconds else null
      // Local save first: fast, and reads player state while the player is still
      // alive. Best-effort — a DataStore IOException must not block exit.
      if (progressOverride == null) {
        runCatching { saveProgressNow() }
      }
      // Exit immediately. Don't gate this on the network heartbeat below.
      onFinished()
      // Heartbeat is best-effort: if the scope is cancelled during the exit
      // scrim transition that's fine — progress was already saved locally and
      // periodic heartbeats during playback keep the server roughly in sync.
      runCatching { reportProgressNow(progressOverride) }
    }
  }

  fun forceExitPlayer() {
    playbackLaunchJob?.cancel()
    playbackLaunchJob = null
    player.release()
    onBack()
  }

  fun exitPlayer() {
    finishPlayer(onBack)
  }

  fun requestExitPlayer() {
    if (playerState is PlayerScreenState.Loading) {
      // 起播过程中返回：直接强制退出，避免 prepare/网络阻塞导致按返回没反应。
      forceExitPlayer()
      return
    }
    if (!confirmPlaybackExit) {
      exitPlayer()
      return
    }
    val now = SystemClock.elapsedRealtime()
    if (now - lastPlaybackExitBackPressMs <= ExitConfirmWindowMs) {
      exitPlayer()
    } else {
      lastPlaybackExitBackPressMs = now
      showPlaybackExitConfirmToast()
    }
  }

  // P11-120:当前选中的字幕轨 id(null=关闭)。**默认关闭**且每个视频重置——字幕轨是懒加载轨,
  // 未选中时一个请求都不发,所以默认态零开销、零风险(防线④)。
  // 声明位置必须在 openPanel/activateFocusedPanelItem 之前:那两个局部函数要引用它。
  var selectedSubtitleTrackId by remember { mutableStateOf<Int?>(null) }
  // 字幕专用短超时 client(共享主源连接池,只覆盖超时)。见 SubtitleTracks.createShortTimeoutClient。
  val subtitleHttpClient = remember(playbackHttpClient) {
    SubtitleTracks.createShortTimeoutClient(playbackHttpClient)
  }

  fun applySubtitleSelection(trackId: Int?) {
    selectedSubtitleTrackId = trackId
    val info = (playerState as? PlayerScreenState.Ready)?.info ?: return
    SubtitleTracks.applySelection(player, info.subtitleTracks, trackId)
  }

  /**
   * 画质是否处于「自动」态:仅 YouTube 有自动档——`preferredQualityId` 不锁档时由 SABR ABR
   * 在默认画质上限内自适应。其它源的 null 只是回落默认画质设置/线路索引,不算自动。
   */
  fun autoQualityActive(): Boolean =
    hasAutoQualityChoice(activeRequest) && activeRequest.preferredQualityId == null

  fun openPanel(panel: PlayerPanel) {
    if (panel != PlayerPanel.UpVideos) {
      showUnfollowConfirm = false
      unfollowConfirmFocusedConfirm = false
    }
    activePanel = panel
    // P11-124:面板夺焦 —— 动作行让焦,避免面板打开时动作行还挂着白描边。
    actionFocused = false
    focusedPanelIndex = when (panel) {
      PlayerPanel.Quality -> {
        // YouTube 自动态初焦落到「自动」行(当前项);固定档行号 = 下标 + 自动行偏移。
        val rowOffset = qualityRowOffset(activeRequest)
        if (autoQualityActive()) {
          AutoQualityRowIndex
        } else {
          actualQuality?.let { quality ->
            (playerState as? PlayerScreenState.Ready)?.info?.qualities?.indexOfFirst { it.id == quality.id }
          }?.takeIf { it >= 0 }?.plus(rowOffset) ?: rowOffset
        }
      }
      PlayerPanel.Audio -> (playerState as? PlayerScreenState.Ready)?.info?.availableAudioTracks
        // P11-119:初焦落到当前音轨(已选 → preferredAudioTrackId;未选 → 服务器声明默认轨)。
        ?.indexOfFirst { t ->
          t.id == activeRequest.preferredAudioTrackId ||
            (activeRequest.preferredAudioTrackId == null && t.isDefault)
        }
        ?.takeIf { it >= 0 } ?: 0
      PlayerPanel.Subtitle -> {
        // P11-120:初焦落到当前选中轨(行号 = 轨下标 + 1,因为 index 0 是「关闭」);未开字幕则落到「关闭」。
        val idx = (playerState as? PlayerScreenState.Ready)?.info?.subtitleTracks
          ?.indexOfFirst { it.id == selectedSubtitleTrackId } ?: -1
        if (idx >= 0) idx + 1 else 0
      }
      PlayerPanel.Speed -> PlayerSpeedOptions.indexOf(playbackSpeed).takeIf { it >= 0 } ?: 2
      PlayerPanel.Episodes -> {
        val focusIdx = metadata?.pages
          ?.indexOfFirst { episode ->
            // 影视库选集按集索引高亮(cid 恒 0 无从比对);B站/PGC 按 cid 匹配。
            if (displayRequest.isTvbox) episode.page == displayRequest.tvboxEpisodeIndex
            else episode.cid == displayRequest.cid
          }
          ?.takeIf { it >= 0 } ?: 0
        Log.i(
          PlayerPlaybackLogTag,
          "episodes panel open: pages=${metadata?.pages?.size} focusIdx=$focusIdx tvbox=${displayRequest.isTvbox}",
        )
        focusIdx
      }
      else -> 0
    }
    progressFocused = false
    showControls()
  }

  // 从 metadata 同步互动初始状态(check 端点预填的 liked/coined/faved 与计数)。
  // 主播放路径与 applyResolvedMetadata 共用,保证计数/互动状态单一数据源。
  fun syncInteractionStateFromMetadata(videoMetadata: PlaybackVideoMetadata) {
    liked = videoMetadata.liked
    likeCount = videoMetadata.likeCount
    coined = videoMetadata.coined
    coinCount = videoMetadata.coinCount
    faved = videoMetadata.faved
    favCount = videoMetadata.favoriteCount
  }

  fun applyResolvedMetadata(videoMetadata: PlaybackVideoMetadata): PlaybackRequest {
    metadata = videoMetadata
    syncInteractionStateFromMetadata(videoMetadata)
    favLoadedForAid = 0L
    favSelectedIds = emptySet()
    val resolved = displayRequest.withResolvedMetadata(
      metadata = videoMetadata,
      cid = displayRequest.cid.takeIf { it > 0L } ?: videoMetadata.cid,
    )
    displayRequest = resolved
    return resolved
  }

  suspend fun resolveDisplayMetadata(): PlaybackVideoMetadata? {
    // YouTube 无 B 站 view/互动数据，直接返回 null。
    if (displayRequest.isYoutube) return null
    metadata?.let { return it }
    return runCatching { playbackRepository.getVideoMetadata(displayRequest) }
      .onFailure { error ->
        Log.w(PlayerUpVideosLogTag, "metadata resolve failed bvid=${displayRequest.bvid}: ${error.toLogBrief()}")
      }
      .getOrNull()
      ?.also(::applyResolvedMetadata)
  }

  fun openVideoListPanel(
    panel: PlayerPanel,
    defaultFocusedIndex: Int = 0,
    loader: suspend () -> List<VideoSummary>,
  ) {
    val loadToken = ++sidePanelLoadToken
    openPanel(panel)
    sidePanelVideos = emptyList()
    sidePanelLoading = true
    focusedPanelIndex = defaultFocusedIndex
    coroutineScope.launchVideoListPanelLoad(
      panel = panel,
      loadToken = loadToken,
      defaultFocusedIndex = defaultFocusedIndex,
      loader = loader,
      isCurrentLoad = { token, expectedPanel -> sidePanelLoadToken == token && activePanel == expectedPanel },
      applyResult = { videos, focusedIndex ->
        sidePanelVideos = videos
        sidePanelLoading = false
        focusedPanelIndex = focusedIndex
      },
      showControls = ::showControls,
    )
  }

  fun openUpVideos(order: String = UpVideoOrderLatest) {
    val loadToken = ++sidePanelLoadToken
    val knownOwnerMid = displayRequest.ownerMid.takeIf { it > 0L } ?: metadata?.ownerMid ?: 0L
    // YouTube：缓存按频道隔离，避免读到 B 站 "0:order" 旧键里的残留列表（曾误显示上一频道）。
    // channelId 缺失时走无频道键（暂空→skeleton），由 loader 从 /player 解析后填真值。
    val isYoutubeRequest = displayRequest.isYoutube
    val cacheKey = if (isYoutubeRequest && displayRequest.channelId.isNotBlank()) {
      "youtube:${displayRequest.channelId}:$order"
    } else if (isYoutubeRequest) {
      "youtube::$order"
    } else {
      upVideoCacheKey(knownOwnerMid, order)
    }
    val cachedVideos = upVideoCache[cacheKey].orEmpty()
      .withoutCurrentVideo(displayRequest)
    Log.i(
      PlayerUpVideosLogTag,
      "open start token=$loadToken bvid=${displayRequest.bvid} cid=${displayRequest.cid} order=$order " +
        "knownMid=$knownOwnerMid youtube=$isYoutubeRequest cacheKey=$cacheKey cache=${cachedVideos.size}",
    )
    upVideoOrder = order
    openPanel(PlayerPanel.UpVideos)
    sidePanelVideos = cachedVideos
    sidePanelLoading = cachedVideos.isEmpty()
    focusedPanelIndex = if (cachedVideos.isNotEmpty()) UpPanelHeaderItemCount else UpFocusSort
    coroutineScope.launchUpVideosPanelLoad(
      loadToken = loadToken,
      order = order,
      initialRequest = displayRequest,
      videoRepository = videoRepository,
      youtubeRepository = youtubeRepository,
      resolveDisplayMetadata = ::resolveDisplayMetadata,
      currentRequest = { displayRequest },
      isCurrentUpVideosLoad = { token -> sidePanelLoadToken == token && activePanel == PlayerPanel.UpVideos },
      currentLoadDescription = { "activeToken=$sidePanelLoadToken activePanel=$activePanel" },
      readCachedVideos = { key -> upVideoCache[key].orEmpty() },
      cacheVideos = { key, videos ->
        upVideoCache = upVideoCache.withBoundedUpVideoEntry(key, videos)
      },
      applyResolvedCachedVideos = { resolvedCachedVideos ->
        sidePanelVideos = resolvedCachedVideos
        sidePanelLoading = false
        focusedPanelIndex = if (focusedPanelIndex < UpPanelHeaderItemCount) UpPanelHeaderItemCount else focusedPanelIndex
      },
      applyLoadedVideos = { videos ->
        sidePanelVideos = videos
        sidePanelLoading = false
        focusedPanelIndex = if (videos.isNotEmpty() && focusedPanelIndex < UpPanelHeaderItemCount) {
          UpPanelHeaderItemCount
        } else {
          focusedPanelIndex.coerceIn(0, (UpPanelHeaderItemCount + videos.size - 1).coerceAtLeast(0))
        }
      },
      applyFollowed = { followed ->
        upFollowed = followed
      },
      readYoutubeFollowed = { channelId ->
        youtubeChannelStore.channels.first().any { it.channelId == channelId }
      },
      showControls = ::showControls,
    )
  }

  fun toggleUpOrder() {
    openUpVideos(if (upVideoOrder == UpVideoOrderLatest) UpVideoOrderHot else UpVideoOrderLatest)
  }

  /**
   * P11-124:B站 版式顶部动作行的项(可见项 + 顺序见 [BiliPlayerActions])。显隐判据与底栏那三个
   * 互动按钮完全同源:PGC / 无 aid 时隐藏点赞/投币/收藏/稍后再看,评论另有判据。全隐时动作行整行不渲染,
   * 焦点模型退回两级(与 YouTube 一致)。
   */
  fun biliActionControls(): List<PlayerControl> {
    val hideInteraction = displayRequest.isPgc || displayRequest.aid <= 0L
    return BiliPlayerActions.filter { control ->
      when (control) {
        PlayerControl.Like, PlayerControl.Coin, PlayerControl.Favorite, PlayerControl.ToView -> !hideInteraction
        PlayerControl.Comment ->
      !displayRequest.isPgc &&
        (
          displayRequest.aid > 0L ||
            displayRequest.isYoutube ||
            (displayRequest.source == SourceHongguo &&
              displayRequest.currentHongguoEpisodeId().isNotBlank())
        )
        else -> true
      }
    }
  }

  /**
   * P11-124:是否走「对齐官方」的 B站 版式(B站 顶栏 = 标题/元信息/动作行三行块)。判据必须与
   * [PlayerOverlay] 里那次分叉**完全一致**(`request.source == SourceBili`)。底栏已是所有源共用,
   * 这里只决定:顶栏形态 + 是否有顶部动作行 + 控制行用哪份显式项集。
   */
  fun alignedBiliLayout(): Boolean = displayRequest.source == SourceBili

  /** P11-124:动作行是否可获焦(仅 B站 版式且至少有一项;YouTube 等无动作行 → 恒两级焦点)。 */
  fun actionRowAvailable(): Boolean = alignedBiliLayout() && biliActionControls().isNotEmpty()

  /**
   * P11-124:当前源**实际渲染**的控制行项集。左右移动/初焦必须与传给 PlayerOverlay 的那份完全同源,
   * 否则会在别的源的项集上移动(项对不上 → 焦点跑到没渲染的项/移不动)。
   * B站 / YouTube 用各自的显式顺序,其余源(影视库/IPTV/红果)沿用 entries 过滤。
   */
  fun currentControls(): List<PlayerControl> = when {
    alignedBiliLayout() -> BiliPlayerControls
    displayRequest.isYoutube -> YoutubePlayerControls
    displayRequest.source == SourceHongguo -> HongguoPlayerControls
    else -> GenericPlayerControls
  }

  fun showInteractionToast(ok: Boolean, successMsg: String, error: Throwable? = null) {
    val message = when {
      !ok && error != null -> {
        (error as? BiliApiCodeException)?.biliMessage
          ?.takeIf { it.isNotBlank() }
          ?: context.getString(R.string.player_action_failed_login)
      }
      !ok -> context.getString(R.string.player_action_failed_login)
      else -> successMsg
    }
    interactionToast?.cancel()
    interactionToast = Toast.makeText(context, message, Toast.LENGTH_SHORT).also { it.show() }
  }

  /**
   * UP 面板「关注」:B站 UP 走 relation 接口(需登录);YouTube 频道写本地
   * [com.kirin.mt.core.youtube.YoutubeChannelStore](免登录)。
   *
   * 此前只处理 B站(`ownerMid <= 0` 直接 return):YouTube 视频 ownerMid 恒为 0,那颗「关注」是死按钮
   * ——按下去连「处理中…」都不闪(2026-10-09 用户报「UP 按钮 关注无效」)。失败不再静默:B站 失败
   * (含未登录)给一次与点赞/投币同款的 toast。
   *
   * 位置在 [showInteractionToast] **之后**是硬要求:Kotlin 的局部函数不能前置引用(此前放前面,
   * 云编译 `Unresolved reference 'showInteractionToast'` 报错)。
   */
  fun setUpFollowStatus(follow: Boolean) {
    val isYoutube = displayRequest.isYoutube
    val ownerMid = displayRequest.ownerMid.takeIf { it > 0L } ?: metadata?.ownerMid ?: 0L
    if (upFollowLoading) return
    if (!isYoutube && ownerMid <= 0L) return
    if (isYoutube && displayRequest.bvid.isBlank()) return
    upFollowLoading = true
    coroutineScope.launch {
      val success = if (isYoutube) {
        runCatching {
          // 播放器 videoId 常不带 channelId(搜索/历史等路径),从 /player 权威 videoDetails 解析
          // (同 UpFocusHome 分支与 UP 面板列表加载)。
          val channelId = displayRequest.channelId.takeIf { it.isNotBlank() }
            ?: youtubeRepository.getVideoDetail(displayRequest.bvid)
              ?.channelId?.takeIf { it.isNotBlank() }
            ?: return@runCatching false
          if (follow) {
            youtubeChannelStore.add(
              YoutubeChannel(
                channelId = channelId,
                name = displayRequest.ownerName,
                avatar = displayRequest.ownerFace,
              ),
            )
          } else {
            youtubeChannelStore.remove(channelId)
          }
          true
        }.getOrDefault(false)
      } else {
        runCatching {
          videoRepository.setFollowStatus(ownerMid, follow)
        }.getOrDefault(false)
      }
      if (success) {
        upFollowed = follow
      } else {
        showInteractionToast(false, "")
      }
      upFollowLoading = false
      showUnfollowConfirm = false
      unfollowConfirmFocusedConfirm = false
      showControls()
    }
  }

  fun doLike() {
    val aid = displayRequest.aid
    if (aid <= 0L || interactionBusy) return
    interactionBusy = true
    coroutineScope.launch {
      val result = runCatching { videoRepository.likeVideoArchive(aid) }
      val ok = result.getOrDefault(false)
      if (ok) {
        liked = !liked
        likeCount = (likeCount + if (liked) 1 else -1).coerceAtLeast(0)
        showInteractionToast(
          true,
          if (liked) context.getString(R.string.feed_action_like_done) else context.getString(R.string.player_like_cancelled),
        )
      } else {
        showInteractionToast(false, "", result.exceptionOrNull())
      }
      interactionBusy = false
      showControls()
    }
  }

  /** 稍后再看(UGC):与点赞同款互动调用 + toast;重复加入由服务端幂等,失败走通用错误提示。 */
  fun doAddToView() {
    val aid = displayRequest.aid
    if (aid <= 0L || interactionBusy) return
    interactionBusy = true
    coroutineScope.launch {
      val result = runCatching { videoRepository.addToView(aid) }
      val ok = result.getOrDefault(false)
      if (ok) {
        showInteractionToast(true, context.getString(R.string.feed_action_toview_done))
      } else {
        showInteractionToast(false, "", result.exceptionOrNull())
      }
      interactionBusy = false
      showControls()
    }
  }

  fun doCoin(multiply: Int) {
    val aid = displayRequest.aid
    showCoinDialog = false
    if (aid <= 0L || interactionBusy) return
    interactionBusy = true
    coroutineScope.launch {
      val result = runCatching {
        videoRepository.coinVideo(aid, multiply = multiply, selectLike = false)
      }
      val ok = result.getOrDefault(false)
      if (ok) {
        coined = true
        coinCount += multiply
        showInteractionToast(true, context.getString(R.string.player_coin_success))
      } else {
        showInteractionToast(false, "", result.exceptionOrNull())
      }
      interactionBusy = false
      showControls()
    }
  }

  fun openFavoritePanel() {
    val aid = displayRequest.aid
    if (aid <= 0L) return
    openPanel(PlayerPanel.Favorite)
    focusedPanelIndex = 0
    favSelectedIds = emptySet()
    if (favLoadedForAid == aid && favFolders.isNotEmpty()) {
      favLoading = false
      showControls()
      return
    }
    favLoading = true
    favLoadedForAid = aid
    coroutineScope.launch {
      val mid = runCatching { videoRepository.currentMid() }.getOrDefault(0L)
      val folders = if (mid > 0L) {
        runCatching { videoRepository.getFavoriteFolders(mid) }.getOrDefault(emptyList())
      } else {
        emptyList()
      }
      favFolders = folders
      favLoading = false
      showControls()
    }
  }

  fun toggleFavoriteFolder(mediaId: Long) {
    favSelectedIds = if (mediaId in favSelectedIds) {
      favSelectedIds - mediaId
    } else {
      favSelectedIds + mediaId
    }
    showControls()
  }

  fun confirmFavorite() {
    val aid = displayRequest.aid
    val adds = favSelectedIds.toList()
    if (aid <= 0L || interactionBusy) return
    if (adds.isEmpty()) {
      showInteractionToast(false, context.getString(R.string.player_favorite_select_first))
      showControls()
      return
    }
    interactionBusy = true
    coroutineScope.launch {
      val result = runCatching {
        videoRepository.dealFavorite(aid, addMediaIds = adds, delMediaIds = emptyList())
      }
      val ok = result.getOrDefault(false)
      if (ok) {
        if (!faved) {
          favCount += 1
        }
        faved = true
        openPanel(PlayerPanel.None)
        showInteractionToast(true, context.getString(R.string.player_favorited))
      } else {
        showInteractionToast(false, "", result.exceptionOrNull())
      }
      interactionBusy = false
      showControls()
    }
  }

  fun closePanelOrControls() {
    if (completionReported) {
      cancelPendingCompletionAction()
    }
    when {
      showCoinDialog -> {
        showCoinDialog = false
      }
      showUnfollowConfirm -> {
        showUnfollowConfirm = false
        unfollowConfirmFocusedConfirm = false
      }
      previewPositionMs != null -> {
        previewPositionMs = null
        progressFocused = false
      }
      activePanel != PlayerPanel.None -> openPanel(PlayerPanel.None)
      controlsVisible -> {
        // P11-124:连控制层一起收,动作行焦点一并复位(下次 showControls 会重新给初焦)。
        actionFocused = false
        focusedActionIndex = 0
        controlsVisible = false
      }
      else -> requestExitPlayer()
    }
  }

  fun togglePlayback() {
    if (completionReported) {
      cancelPendingCompletionAction()
    }
    if (player.isPlaying) {
      player.pause()
      playbackPaused = true
      showControls()
      saveAndReportProgress()
    } else {
      player.play()
      playbackPaused = false
      hideControlsForPlayback()
    }
  }

  fun startPlaybackRequest(nextRequest: PlaybackRequest, clearMetadata: Boolean) {
    if (clearMetadata) {
      metadata = null
    }
    cancelPendingCompletionAction()
    sidePanelVideos = emptyList()
    activePanel = PlayerPanel.None
    progressFocused = false
    previewPositionMs = null
    completionReported = false
    selectedQuality = if (nextRequest.preferredQualityId == null) null else selectedQuality
    actualQuality = if (nextRequest.preferredQualityId == null) null else actualQuality
    activeRequest = nextRequest
    displayRequest = nextRequest
    controlsVisible = false
  }

  fun scheduleCompletionAction() {
    completionActionJob?.cancel()
    val actionToken = ++completionActionToken
    completionActionJob = coroutineScope.launch {
      try {
        // 播放队列连播无条件执行(对齐移动端:播完先查队列下一项,不受任何开关控制——
        // 队列来自「播放全部」/播放列表点行,是用户显式选择的连播序列;开关只管隐式连播)。
        // 命中即起播(不同视频需重拉元数据 clearMetadata=true);队列无下一项再走下方开关分支。
        val queueNext = if (playQueue.size > 1) {
          val cur = playQueue.indexOfFirst { it.bvid == displayRequest.bvid }
          if (cur in 0 until playQueue.lastIndex) playQueue[cur + 1] else null
        } else {
          null
        }
        if (queueNext != null) {
          showPlaybackCompletionToast(
            context.getString(
              R.string.player_completion_next_episode_toast,
              textConverter.convert(queueNext.title),
            ),
          )
          delay(CompletionActionDelayMs)
          if (completionActionToken == actionToken && completionReported) {
            startPlaybackRequest(queueNext.toPlaybackRequest(), clearMetadata = true)
          }
          return@launch
        }

        if (autoPlayNextEpisode) {
          val videoMetadata = resolveDisplayMetadata()
          if (completionActionToken != actionToken || !completionReported) return@launch
          val nextEpisode = displayRequest.nextEpisodeCompletion(
            metadata = videoMetadata,
            selectedQualityId = selectedQuality?.id,
          )
          if (nextEpisode != null) {
            showPlaybackCompletionToast(
              context.getString(
                R.string.player_completion_next_episode_toast,
                textConverter.convert(nextEpisode.title),
              ),
            )
            delay(CompletionActionDelayMs)
            if (completionActionToken == actionToken && completionReported) {
              startPlaybackRequest(nextEpisode.request, clearMetadata = false)
            }
            return@launch
          }
        }

        if (autoPlayRelatedVideo) {
          val relatedVideo = runCatching {
            val related = if (displayRequest.isYoutube) {
              videoRepository.getYoutubeRelatedVideos(displayRequest.bvid)
            } else {
              videoRepository.getRelatedVideos(displayRequest.bvid)
            }
            related.firstCompletionRelatedVideo(displayRequest.bvid)
          }.getOrNull()
          if (completionActionToken != actionToken || !completionReported) return@launch
          if (relatedVideo != null) {
            showPlaybackCompletionToast(
              context.getString(R.string.player_completion_related_toast, textConverter.convert(relatedVideo.title)),
            )
            delay(CompletionActionDelayMs)
            if (completionActionToken == actionToken && completionReported) {
              startPlaybackRequest(relatedVideo.toPlaybackRequest(), clearMetadata = true)
            }
            return@launch
          }
        }

        if (autoReturnHomeOnCompletion) {
          showPlaybackCompletionToast(context.getString(R.string.player_completion_home_toast))
          delay(CompletionActionDelayMs)
          if (completionActionToken == actionToken && completionReported) {
            cancelPlaybackCompletionToast()
            exitPlayer()
          }
        }
      } finally {
        if (completionActionToken == actionToken) {
          completionActionJob = null
        }
      }
    }
  }

  fun reportPlaybackCompleted() {
    if (completionReported) return
    // P11-124(追加):单视频循环下不触发播完链路(自动下一P / 自动相关推荐 / 播完退出)。
    // REPEAT_MODE_ONE 正常不会走到 ENDED,但 SABR/DASH 这类 duration=LENGTH_UNSET 的源仍可能上报
    // ENDED,故在链路唯一入口处显式兜一道(比逐处加判据稳)。
    if (singleVideoLoop) {
      Log.i(PlayerPlaybackLogTag, "STATE_ENDED ignored: play sequence is single-video loop")
      return
    }
    completionReported = true
    val completedDurationMs = maxDurationMs()
    if (completedDurationMs > 0L) {
      playbackPositionState.longValue = completedDurationMs
      playbackDurationState.longValue = completedDurationMs
    }
    controlsVisible = true
    playbackPaused = true
    saveAndReportProgress(CompletedProgressSeconds)
    scheduleCompletionAction()
  }

  fun panelItemCount(): Int {
    val info = (playerState as? PlayerScreenState.Ready)?.info
    return when (activePanel) {
      // P11-119:多音轨视频在 Main 末尾追加「音轨」项;P11-120:有字幕的视频再追加「字幕」项
      // (顺序恒为 清晰度/弹幕/倍速 → 音轨 → 字幕,故各自 index 由前面几项是否存在决定)。
      PlayerPanel.Main -> 3 + (if (hasAudioTrackChoice(info)) 1 else 0) + (if (hasSubtitleChoice(info)) 1 else 0)
      // YouTube 画质面板多一行「自动」(置顶),行号见 qualityRowOffset/AutoQualityRowIndex。
      PlayerPanel.Quality -> if (info == null) 1 else info.qualities.size.coerceAtLeast(1) + qualityRowOffset(activeRequest)
      PlayerPanel.Audio -> info?.availableAudioTracks?.size?.coerceAtLeast(1) ?: 1
      // P11-120:字幕面板 = 「关闭」+ 每条字幕轨。
      PlayerPanel.Subtitle -> subtitlePanelItemCount(info)
      PlayerPanel.Danmaku -> 8
      PlayerPanel.Speed -> PlayerSpeedOptions.size
      PlayerPanel.Episodes -> metadata?.pages?.size ?: 0
      PlayerPanel.UpVideos -> UpPanelHeaderItemCount + sidePanelVideos.size
      PlayerPanel.RelatedVideos -> if (sidePanelLoading) 0 else sidePanelVideos.size
      PlayerPanel.Favorite -> if (favLoading) 0 else 1 + favFolders.size
      PlayerPanel.None -> 0
    }
  }

  fun changePanelFocus(delta: Int) {
    val count = panelItemCount()
    if (count <= 0) return
    focusedPanelIndex = if (activePanel == PlayerPanel.UpVideos) {
      when {
        delta > 0 && focusedPanelIndex < UpPanelHeaderItemCount -> {
          if (sidePanelVideos.isNotEmpty()) UpPanelHeaderItemCount else focusedPanelIndex
        }
        delta < 0 && focusedPanelIndex == UpPanelHeaderItemCount -> UpFocusSort
        else -> (focusedPanelIndex + delta).coerceIn(0, count - 1)
      }
    } else {
      (focusedPanelIndex + delta).coerceIn(0, count - 1)
    }
    showControls()
  }

  fun activateFocusedPanelItem() {
    // alpha.9X(恢复清晰度选择):恢复本地 info(供 Quality 分支取 qualities)。
    val info = (playerState as? PlayerScreenState.Ready)?.info ?: return
    when (activePanel) {
      // alpha.9X(恢复清晰度选择):Main 面板 0 = 清晰度 → Quality;1 = 弹幕;2 = 倍速(前三项固定)。
      // P11-119:音轨项(仅多音轨视频出现)→ Audio;P11-120:字幕项(仅有字幕的视频出现)→ Subtitle。
      // 两个条件项的行号由 PlayerOverlay 的 MainAudioRowIndex/mainSubtitleRowIndex 统一算(与渲染同源);
      // 用 when{} + 显式条件(而非 when(index) 字面量)是因为无音轨项时字幕项行号会等于音轨项行号。
      PlayerPanel.Main -> when {
        focusedPanelIndex == 0 -> openPanel(PlayerPanel.Quality)
        focusedPanelIndex == 1 -> openPanel(PlayerPanel.Danmaku)
        focusedPanelIndex == 2 -> openPanel(PlayerPanel.Speed)
        focusedPanelIndex == MainAudioRowIndex && hasAudioTrackChoice(info) -> openPanel(PlayerPanel.Audio)
        focusedPanelIndex == mainSubtitleRowIndex(info) && hasSubtitleChoice(info) -> openPanel(PlayerPanel.Subtitle)
      }
      PlayerPanel.Subtitle -> {
        // P11-120:选字幕 = 纯客户端轨道选择(懒加载轨此刻才开始拉 WebVTT),不重跑 resolve、不重开会话。
        // index 0 = 关闭。
        val trackId = if (focusedPanelIndex == 0) null else info.subtitleTracks.getOrNull(focusedPanelIndex - 1)?.id
        applySubtitleSelection(trackId)
      }
      PlayerPanel.Audio -> {
        // P11-119:选音轨 → 带 preferredAudioTrackId 重跑 resolve(SABR 路径 = 用命中轨的 formatId
        // 重建会话;与清晰度切换同一套机制,保持当前位置)。
        val track = info.availableAudioTracks.getOrNull(focusedPanelIndex) ?: return
        activeRequest = activeRequest.copy(
          startPositionMs = player.currentPosition.takeIf { it > 0L } ?: playbackPositionState.longValue,
          preferredAudioTrackId = track.id,
        )
      }
      PlayerPanel.Quality -> {
        // alpha.9X(恢复清晰度选择):选中 Quality 面板某档 → 更新 selectedQuality + 用 preferredQualityId 重跑 resolve。
        // YouTube 面板置顶一行「自动」:选中 = 清掉 preferredQualityId,交回 SABR ABR 自适应。
        val rowOffset = qualityRowOffset(activeRequest)
        if (hasAutoQualityChoice(activeRequest) && focusedPanelIndex == AutoQualityRowIndex) {
          // 点「自动」:已在自动态则不重载,只收面板(与移动端「点当前档只关菜单」一致)。
          if (autoQualityActive()) {
            openPanel(PlayerPanel.None)
            return
          }
          selectedQuality = null
          actualQuality = null
          activeRequest = activeRequest.copy(
            startPositionMs = player.currentPosition.takeIf { it > 0L } ?: playbackPositionState.longValue,
            preferredQualityId = null,
          )
          return
        }
        val quality = info.qualities.getOrNull(focusedPanelIndex - rowOffset) ?: return
        // 点当前正在播的档不重载(用户要求):重跑 resolve 会重建会话、整段重缓冲,
        // 同档再点一次只收面板、播放不动。自动态点固定档属于「切换到固定档」,照常生效。
        val playingQuality = actualQuality ?: selectedQuality
        if (!autoQualityActive() && playingQuality?.id == quality.id) {
          openPanel(PlayerPanel.None)
          return
        }
        selectedQuality = quality
        actualQuality = quality
        activeRequest = activeRequest.copy(
          startPositionMs = player.currentPosition.takeIf { it > 0L } ?: playbackPositionState.longValue,
          preferredQualityId = quality.id,
        )
      }
      PlayerPanel.Danmaku -> {
        when (focusedPanelIndex) {
          0 -> persistDanmakuSettings(danmakuSettings.copy(enabled = !danmakuSettings.enabled))
          5 -> persistDanmakuSettings(danmakuSettings.copy(allowTop = !danmakuSettings.allowTop))
          6 -> persistDanmakuSettings(danmakuSettings.copy(allowBottom = !danmakuSettings.allowBottom))
          else -> Unit
        }
      }
      PlayerPanel.Speed -> {
        playbackSpeed = PlayerSpeedOptions.getOrNull(focusedPanelIndex) ?: playbackSpeed
        player.setPlaybackSpeed(playbackSpeed)
      }
      PlayerPanel.Episodes -> {
        val episode = metadata?.pages?.getOrNull(focusedPanelIndex) ?: return
        coroutineScope.launch {
          saveAndReportProgressNow()
          if (displayRequest.isTvbox) {
            // 影视库选集:同线路内切集(episode.page=选集索引),进度归零重播;线路档不变。
            Log.i(
              PlayerPlaybackLogTag,
              "tvbox episode switch: focusIdx=$focusedPanelIndex page=${episode.page} title=${episode.title} " +
                "line=${displayRequest.tvboxCurrentLine?.name} pages=${metadata?.pages?.size}",
            )
            val nextRequest = displayRequest.copy(
              tvboxEpisodeIndex = episode.page,
              startPositionMs = 0L,
              preferredQualityId = selectedQuality?.id,
              forceStartPosition = true,
            )
            startPlaybackRequest(nextRequest, clearMetadata = false)
          } else {
            val nextRequest = displayRequest.copy(
              cid = episode.cid,
              epId = episode.epId,
              startPositionMs = 0L,
              preferredQualityId = selectedQuality?.id,
              forceStartPosition = true,
              historyPage = episode.page,
            )
            startPlaybackRequest(nextRequest, clearMetadata = false)
          }
        }
        return
      }
      PlayerPanel.UpVideos -> {
        when (focusedPanelIndex) {
          UpFocusSort -> toggleUpOrder()
          UpFocusFollow -> {
            if (upFollowed) {
              showUnfollowConfirm = true
              unfollowConfirmFocusedConfirm = false
            } else {
              setUpFollowStatus(true)
            }
          }
          UpFocusHome -> {
            if (displayRequest.isYoutube) {
              player.pause()
              if (displayRequest.channelId.isNotBlank()) {
                onOpenYoutubeChannel(
                  displayRequest.channelId,
                  displayRequest.ownerName,
                  displayRequest.ownerFace,
                )
              } else {
                // 播放器 videoId 常不带 channelId(搜索/历史等路径),从 /player 权威 videoDetails 解析。
                val videoId = displayRequest.bvid
                coroutineScope.launch {
                  val detail = youtubeRepository.getVideoDetail(videoId)
                  val resolvedId = detail?.channelId?.takeIf { it.isNotBlank() }
                  if (resolvedId != null) {
                    onOpenYoutubeChannel(
                      resolvedId,
                      detail.channelName.ifBlank { displayRequest.ownerName },
                      displayRequest.ownerFace,
                    )
                  } else {
                    Log.w("YoutubeChannel", "open channel from player failed to resolve channelId videoId=$videoId")
                  }
                }
              }
            } else {
              val ownerMid = displayRequest.ownerMid.takeIf { it > 0L } ?: metadata?.ownerMid ?: 0L
              if (ownerMid > 0L) {
                player.pause()
                onOpenUpSpace(ownerMid, displayRequest.ownerName, displayRequest.ownerFace)
              }
            }
          }
          else -> {
            val video = sidePanelVideos.getOrNull(focusedPanelIndex - UpPanelHeaderItemCount) ?: return
            coroutineScope.launch {
              saveAndReportProgressNow()
              startPlaybackRequest(video.toPlaybackRequest(), clearMetadata = true)
            }
            return
          }
        }
      }
      PlayerPanel.RelatedVideos -> {
        val video = sidePanelVideos.getOrNull(focusedPanelIndex) ?: return
        coroutineScope.launch {
          // 先存当前进度,再做可能耗时的红果详情补拉(网络),最后起播——顺序与旧行为一致
          // (save 在前),只是把 suspend 的 hongguoDetail 放进协程(P11-341 编译修复)。
          saveAndReportProgressNow()
          val filled = video.source == SourceHongguo && video.tvboxLines.isEmpty()
          // 红果卡只带元数据:点行进播放器前补拉详情拿全量分集(镜像 AppShell 卡片点击的
          // hongguoDetail 分支);失败原样起播,落到「无可用线路」错误态与卡片点击失败同语义。
          val resolved = if (filled) {
            runCatching {
              videoRepository.hongguoDetail(video.bvid.removePrefix(HongguoAppRepository.SeriesPrefix))
            }.getOrNull() ?: video
          } else {
            video
          }
          val nextRequest = if (filled) {
            video.toHongguoPlaybackRequest(resolved)
          } else {
            resolved.toPlaybackRequest()
          }
          startPlaybackRequest(nextRequest, clearMetadata = true)
        }
        return
      }
      PlayerPanel.Favorite -> {
        if (favLoading) return
        when (focusedPanelIndex) {
          0 -> confirmFavorite()
          else -> {
            val folder = favFolders.getOrNull(focusedPanelIndex - 1) ?: return
            toggleFavoriteFolder(folder.mediaId)
          }
        }
      }
      PlayerPanel.None -> Unit
    }
    showControls()
  }

  fun adjustFocusedDanmakuSetting(delta: Int): Boolean {
    if (activePanel != PlayerPanel.Danmaku) return false
    val next = when (focusedPanelIndex) {
      1 -> danmakuSettings.copy(opacity = stepFloat(danmakuSettings.opacity, DanmakuOpacityOptions, delta))
      2 -> danmakuSettings.copy(fontSize = stepInt(danmakuSettings.fontSize, DanmakuFontSizeOptions, delta))
      3 -> danmakuSettings.copy(area = stepFloat(danmakuSettings.area, DanmakuAreaOptions, delta))
      4 -> danmakuSettings.copy(speed = stepInt(danmakuSettings.speed, DanmakuSpeedOptions, delta))
      7 -> danmakuSettings.copy(
        capacity = DanmakuCapacity.entries[stepInt(danmakuSettings.capacity.ordinal, DanmakuCapacityOptions, delta)],
      )
      else -> return false
    }
    persistDanmakuSettings(next)
    showControls()
    return true
  }

  fun moveFocusedControl(delta: Int) {
    // P11-124:必须用 currentControls()(当前源实际渲染的项集)——三份显式列表的项/顺序各不相同,
    // 错用别的源的列表会导致焦点跑到没渲染的项或移不动。
    val controls = currentControls()
    val current = controls.indexOf(focusedControl).takeIf { it >= 0 } ?: 0
    val next = (current + delta).coerceIn(0, controls.lastIndex)
    focusedControl = controls[next]
    progressFocused = false
    actionFocused = false
    showControls()
  }

  /** P11-124:动作行内左右移动(夹在 0..lastIndex,不循环)。 */
  fun moveFocusedAction(delta: Int) {
    val actions = biliActionControls()
    if (actions.isEmpty()) return
    focusedActionIndex = (focusedActionIndex + delta).coerceIn(0, actions.lastIndex)
    showControls()
  }

  /**
   * P11-124:动作行 OK/Enter —— 复用既有行为,不另写一套。
   * 点赞=直投;投币=弹确认框(与底栏 Coin 分支同款);收藏=收藏夹面板;稍后再看=直投;评论=评论页叠层。
   */
  fun activateFocusedAction() {
    when (biliActionControls().getOrNull(focusedActionIndex)) {
      PlayerControl.Like -> doLike()
      PlayerControl.Favorite -> openFavoritePanel()
      PlayerControl.Coin -> {
        if (interactionBusy) return
        coinDialogFocusedIndex = 0
        showCoinDialog = true
        showControls()
      }
      PlayerControl.ToView -> doAddToView()
      PlayerControl.Comment -> onOpenComments(displayRequest)
      else -> Unit
    }
  }

  /**
   * P11-124:控制行「刷新」——重新解析并重载当前视频,**位置保持在当前播放点**。
   *
   * 复用既有重载机制(与 onPlayerError 自动重试、stall 看门狗同一套):把当前位置写进 autoResumePositionMs,
   * 再 bump retryKey 重跑 launch effect;effect 内 requestedStartPositionMs 会优先取它(SABR 源经 startMs
   * 透传进 sabr:// URL,普通源走 player.seekTo)。计数预算(autoRetryCount/errorRetryCount)不动——
   * 刷新是用户主动行为,不应吃掉自动重试预算。
   */
  fun refreshPlayback() {
    autoResumePositionMs = player.currentPosition.coerceAtLeast(0L)
    Log.i(PlayerPlaybackLogTag, "manual refresh, reload @pos=${autoResumePositionMs}ms")
    retryKey += 1L
    showControls()
  }

  fun activateFocusedControl() {
    when (focusedControl) {
      PlayerControl.Settings -> openPanel(PlayerPanel.Main)
      PlayerControl.Episodes -> openPanel(PlayerPanel.Episodes)
      // P11-123:画质/字幕从底栏一键直达各自面板(初焦由 openPanel 落到当前档/当前轨)。
      // Back 回退无需改层级:closePanelOrControls 对任何已打开面板都是「关面板 → 回控制栏」。
      PlayerControl.Quality -> openPanel(PlayerPanel.Quality)
      PlayerControl.Subtitle -> openPanel(PlayerPanel.Subtitle)
      // P11-124:B站 控制行新增的三项 —— 倍速面板 / 重载当前视频 / 弹幕总开关(与设置面板那一项同源)。
      PlayerControl.Speed -> openPanel(PlayerPanel.Speed)
      PlayerControl.Refresh -> refreshPlayback()
      PlayerControl.DanmakuToggle -> {
        persistDanmakuSettings(danmakuSettings.copy(enabled = !danmakuSettings.enabled))
        showControls()
      }
      // P11-124(追加):画面旋转 —— 循环 +90°(0 → 90 → 180 → 270 → 0)。
      // 只改渲染层的旋转角:弹幕层/seek 预览/雪碧图/控制层都是独立浮层,位置与朝向不变。
      PlayerControl.Rotate -> {
        videoRotation = (videoRotation + 90) % 360
        showControls()
      }
      // P11-124(追加):播放序列 —— 列表播放 / 单视频循环 两态,直接切 player.repeatMode。
      // 注意 repeatMode 会被重解析(刷新/切清晰度/切音轨)重建会话时重置,故 launch effect 里
      // prepare 之后按当前状态重设一次(见 player.playWhenReady = true 处)。
      PlayerControl.PlaySequence -> {
        singleVideoLoop = !singleVideoLoop
        player.repeatMode = if (singleVideoLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        Log.i(PlayerPlaybackLogTag, "play sequence: singleVideoLoop=$singleVideoLoop repeatMode=${player.repeatMode}")
        showControls()
      }
      PlayerControl.Up -> openUpVideos(UpVideoOrderLatest)
      PlayerControl.Related -> {
        // 播放列表场景:相关 = 队列后续(与自动连播同源同序,不依赖在线接口成败);
        // 单视频或已在队列末 → 走在线相关(YouTube /next,B站 related,红果热榜)。
        val cur = playQueue.indexOfFirst { it.bvid == displayRequest.bvid }
        val queueRest = if (playQueue.size > 1 && cur in 0 until playQueue.lastIndex) {
          playQueue.drop(cur + 1)
        } else {
          null
        }
        // 红果 request 没有 bvid(toPlaybackRequest 置空),在线相关键改用 hongguo:<series>
        // (卡片 bvid 形态,VideoRepository 据此走红果分支;B站/YouTube 键不变)。
        val relatedKey = if (
          displayRequest.source == SourceHongguo && displayRequest.hongguoSeriesId.isNotBlank()
        ) {
          HongguoAppRepository.SeriesPrefix + displayRequest.hongguoSeriesId
        } else {
          displayRequest.bvid
        }
        openVideoListPanel(
          panel = PlayerPanel.RelatedVideos,
          defaultFocusedIndex = 0,
        ) {
          queueRest ?: if (displayRequest.isYoutube) {
            videoRepository.getYoutubeRelatedVideos(displayRequest.bvid)
          } else {
            videoRepository.getRelatedVideos(relatedKey)
          }
        }
      }
      PlayerControl.Like -> doLike()
      PlayerControl.ToView -> doAddToView()
      PlayerControl.Comment -> onOpenComments(displayRequest)
      PlayerControl.Coin -> {
        if (interactionBusy) return
        coinDialogFocusedIndex = 0
        showCoinDialog = true
        showControls()
      }
      PlayerControl.Favorite -> openFavoritePanel()
    }
  }

  fun activateFocusedOverlay() {
    when {
      previewPositionMs != null -> commitPreviewSeek()
      activePanel != PlayerPanel.None -> activateFocusedPanelItem()
      // P11-124:动作行夺焦时 OK 执行动作行项(优先于下面的「暂停态 OK = 播放/暂停」)。
      actionFocused -> activateFocusedAction()
      playbackPaused && !completionReported -> togglePlayback()
      controlsVisible -> activateFocusedControl()
      else -> showControls()
    }
  }

  BackHandler(onBack = ::closePanelOrControls)

  DisposableEffect(context, rootView, playbackWakeLock) {
    val activity = context.findActivity()
    val previousKeepScreenOn = rootView.keepScreenOn
    activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    rootView.keepScreenOn = true
    acquirePlaybackWakeLock()

    onDispose {
      rootView.keepScreenOn = previousKeepScreenOn
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      releasePlaybackWakeLock()
    }
  }

  // 起始挡位(alpha.9X):起播阶段用 selector maxVideoSize 把 ABR 临时卡在起始档,首帧渲染
  // (onRenderedFirstFrame)后松开,ABR 在「默认画质上限」的轨道组里爬到默认画质。仅 SABR 应用。
  var startQualityRelaxed by remember { mutableStateOf(false) }

  // 2026-09-01 黑屏诊断(READY 态视频零帧):本会话自 prepare 起是否渲染过首帧——「音频照播、
  // 画面黑」(MTK codec 回收/零帧渲染,00:31 与 07:22 两案)只发生在 READY 态,READY+位置前进
  // 正好看门狗盲区,必须显式记首帧才能兜。launch 每轮重置。
  var frameRendered by remember { mutableStateOf(false) }
  /**
   * P11-210:**真正起播 = 进过 `Player.STATE_READY`**(每轮 launch 重置),与 [frameRendered] 刻意分开。
   *
   * 真机 2026-10-09 08:51(`logs_live_20261009_085228.log`,手选 2160p 的 SABR 单轨会话)实证:渲染器
   * 渲染了**首帧**(`onRenderedFirstFrame`),但播放器**从未进 READY**(同场只有一个 ExoPlayer 实例,
   * `onPlaybackStateChanged` 每次变化都打,8.2 秒里一次都没打),位置钉在 seek 落点一动不动 ——
   * 那一帧只是 **seek 后的 preroll 渲染**。于是位置冻结看门狗从 [StartupStallThresholdMs] 25s 档掉到
   * [StallThresholdMs] 8s 档开枪,而它开枪前 1.4 秒刚收到一笔 36.5MB 的响应。起播未完成时该用宽限档、
   * 也该 evict 慢会话,故这一块一律以本标志为准。移动端 `MobilePlayerScreen` 同改。
   */
  var playbackStarted by remember { mutableStateOf(false) }
  // 黑屏画质熔断:视频零帧自动重试 ≥2 次仍黑,把起始档压到此高度(1080p,00:31 对照中 avc 1080p
  // 可出画)重试;恢复出帧后不再动它(防在坏档上来回弹)。Int.MAX_VALUE=未触发。
  var blackFrameHeightCap by remember { mutableIntStateOf(Int.MAX_VALUE) }

  DisposableEffect(player) {
    val listener = object : Player.Listener {
      override fun onPlayerError(error: PlaybackException) {
        Log.e(
          PlayerPlaybackLogTag,
          "player error code=${error.errorCode} codeName=${error.errorCodeName} message=${error.message}",
          error,
        )
        // alpha.9X:player error 自动重试(对齐 MobilePlayerScreen onPlayerErrorChanged)。SABR RELOAD
        // PLAYER_RESPONSE 终止包路径:DataSource.open 抛 IOException → source error → 此前 TV 端只置
        // Failed,重 resolve(alpha.93 守卫 → DASH/HLS 兜底)永远没机会跑 →「DASH 兜底不生效」。
        // bump retryKey → launch effect 重 resolve:registry reloadCount>0 守卫跳过 SABR 落 DASH。
        // 记当前位置进 autoResumePositionMs 续播(不回退 saved progress)。
        // P11-99b:2004 BAD_HTTP_STATUS + YouTube = DASH 兜底直链 403(attestation 门控视频 NewPipe
        // ANDROID 未 attested 直链必 403,重试只会原样再 403)→ 标记进 registry → 重 resolve 时
        // buildDashFallbackFromNewPipe 跳过自合成 DASH 直落 dashMpdUrl/HLS。SABR 错误恒为 2000,不误标。
        // P11-99c:标记移到预算判定**之前**(预算耗尽的最后一击也标记,手动重试同样能 HLS 接上);
        // 重试用独立 errorRetryCount(MaxErrorAutoRetry=3,容纳 SABR→DASH→HLS 三级),不再烧
        // stall 看门狗预算;isPlaying 清零;超限置 Failed 交用户手动重试。
        // P11-342 测试期(同 Mobile):直链档 403 不走 error-retry 自动重载,显式 Failed + 取证。
        if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS &&
          (playerState as? PlayerScreenState.Ready)?.info?.directAbrLadder == true
        ) {
          val dse = error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException
          val uri = dse?.dataSpec?.uri?.toString()
          val paramKeys = uri?.substringAfter('?', "")?.substringBefore('#')?.split('&')
            ?.mapNotNull { p -> p.substringBefore('=').takeIf { it.isNotEmpty() } } ?: emptyList()
          val watched = listOf("ip", "expire", "ei", "c", "pot", "n", "alr", "rn", "req0")
            .filter { it in paramKeys }
          Log.w(
            PlayerPlaybackLogTag,
            "direct ladder 403(不兜底重载,取证 P11-342): pos=${player.currentPosition}ms " +
              "code=${dse?.responseCode ?: "?"} watchedKeys=$watched allKeys=$paramKeys " +
              "rangeHdr=${dse?.dataSpec?.httpRequestHeaders?.get("Range") ?: "-"} " +
              "dataSpecPos=${dse?.dataSpec?.position ?: -1}/${dse?.dataSpec?.length ?: -1}",
          )
          playerState = PlayerScreenState.Failed("直链 403 待根治(P11-342): ${error.message}")
          return
        }
        // P11-342:直链档 403 不标记(同 Mobile——防连坐跳过 NewPipe 自合成 DASH 兜底)。
        if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS && activeRequest.isYoutube &&
          (playerState as? PlayerScreenState.Ready)?.info?.directAbrLadder != true
        ) {
          SabrStreamRegistry.markDashFallbackFailed(activeRequest.bvid)
        }
        if (errorRetryCount < MaxErrorAutoRetry) {
          errorRetryCount += 1
          autoResumePositionMs = player.currentPosition.coerceAtLeast(0L)
          Log.w(
            PlayerPlaybackLogTag,
            "playback error, auto-retry #${errorRetryCount} @pos=${autoResumePositionMs}ms: ${error.message}",
          )
          retryKey += 1L
        } else {
          playerState = PlayerScreenState.Failed(error.message.orEmpty())
        }
      }

      override fun onPlayerErrorChanged(error: PlaybackException?) {
        error?.let {
          Log.e(
            PlayerPlaybackLogTag,
            "player error changed code=${it.errorCode} codeName=${it.errorCodeName} message=${it.message}",
            it,
          )
        }
      }

      override fun onIsLoadingChanged(isLoading: Boolean) {
        Log.d(PlayerPlaybackLogTag, "player isLoading=$isLoading state=${player.playbackState}")
      }

      override fun onTracksChanged(tracks: Tracks) {
        // P11-96 起播不出首帧诊断(09-13 真机两案:数据满 49s buffer、解码器已建,却 30s+ 停在
        // BUFFERING 不转 READY 不出首帧,且 tracks 全程为 0)——onTracksChanged 是 TrackSelection
        // 产出结果的唯一回调。零触发 = 轨选择从未完成;有触发但 selected 空 = 选了轨没喂 renderer。
        // 与 startup probe / 首帧日志配对,定位卡在 selection 还是渲染层。
        val selected = StringBuilder()
        tracks.groups.forEach { group ->
          for (i in 0..<group.length) {
            if (group.isTrackSelected(i)) {
              val f = group.getTrackFormat(i)
              if (selected.isNotEmpty()) selected.append(',')
              selected.append(group.type).append(':')
                .append(f.id?.takeIf { s -> s.isNotBlank() } ?: f.codecs)
            }
          }
        }
        Log.i(
          PlayerPlaybackLogTag,
          "tracks changed groups=${tracks.groups.size} selected=[$selected]",
        )
      }

      override fun onVideoSizeChanged(videoSize: VideoSize) {
        // 2026-09-01 黑屏诊断:视频尺寸上报 = 解码器真实出帧的唯一系统级证据(07:22 案 whole 5
        // 轮会话零上报,坐实「音频活视频死」)。带时间戳,与首帧日志配对。
        Log.i(PlayerPlaybackLogTag, "video size: ${videoSize.width}x${videoSize.height}")
        // 显示=实际播放:按实际解码高度更新画质面板高亮。解码器切换时显示跟随实际档位,
        // 不再停留在"请求档"(修 Auto「显示2160实际360p」)。
        // 用高度匹配(而非 quality.description)——B 站 description 是 "1080P"/"4K" 非 "${h}p"。
        val h = videoSize.height
        val sizeInfo = (playerState as? PlayerScreenState.Ready)?.info
        // 红果是单档固定流(无变体轨/无 ABR):dummy 轨 height/id 不代表实际档,按高度匹配
        // 会把高亮错拉到 qualities 首档(显示≠实际)。请求档即实际档,跳过重映射(P11-340)。
        if (h > 0 && sizeInfo?.hongguoStream == null) {
          val info = sizeInfo
          // 按高度就近匹配画质档:qualities 按高度去重、id 是各分辨率代表 itag,而实际解码轨可能是
          // 同分辨率下的另一 codec 变体(不同 itag),精确 id 匹配会 miss → 高亮停在请求档。故取各档
          // 代表轨高度与 h 最近的档位,保证「显示=实际播放」。
          val match = info?.let { i ->
            i.qualities.minByOrNull { q ->
              val qHeight = i.videoTracks.firstOrNull { it.id == q.id }?.height ?: Int.MAX_VALUE
              kotlin.math.abs(qHeight - h)
            }
          }
          if (match != null) actualQuality = match
        }
      }

      override fun onRenderedFirstFrame() {
        // 2026-09-01 黑屏诊断:首帧渲染回执(07:22 案 5 轮会话此回调零触发)。
        frameRendered = true
        Log.i(PlayerPlaybackLogTag, "video first frame rendered")
        // 起始挡位:首帧已渲染 = 实际运行起来,松开起播锁高,让 ABR 爬回默认画质上限。
        // P11-128:改调 `releaseStartupLock()`(选择内部状态),不再改 selector 参数——改参数会换出新的
        // 选择集 ⇒ ChunkSampleStream 重建(样本队列整丢)。此处零重建。
        if (!startQualityRelaxed) {
          startQualityRelaxed = true
          abrSelectionFactory.releaseStartupLock()
          Log.i(PlayerPlaybackLogTag, "startup lock released (ABR 自由爬档, 零重建)")
        }
      }

      override fun onIsPlayingChanged(isPlaying: Boolean) {
        playerActuallyPlaying = isPlaying
        val pausedByUser = !isPlaying && !player.playWhenReady && player.playbackState != Player.STATE_ENDED
        playbackPaused = pausedByUser
        when {
          pausedByUser -> showControls()
          isPlaying -> hideControlsForPlayback()
        }
        if (isPlaying && autoRetryCount > 0) {
          autoRetryCount = 0
          Log.i(PlayerPlaybackLogTag, "stall auto-retry recovered, counter reset")
        }
        if (isPlaying && errorRetryCount > 0) {
          errorRetryCount = 0
          Log.i(PlayerPlaybackLogTag, "playback error-retry recovered, counter reset")
        }
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        Log.d(
          PlayerPlaybackLogTag,
          "player state=${playbackStateName(playbackState)} " +
            "tracks=${player.currentTracks.groups.size} " +
            "video=${player.videoFormat?.codecs} audio=${player.audioFormat?.codecs}",
        )
        if (playbackState == Player.STATE_ENDED) {
          // 2026-09-01 黑屏诊断:ENDED 时位置/缓冲——07:22 案 1573s 视频在 pos≈100-128s 连续 4 轮
          // 提前 ENDED(auto-retry 重载循环),无位置日志无法定位是 sample 流早 EOF 还是 clock 跳变。
          Log.w(
            PlayerPlaybackLogTag,
            "player ENDED @pos=${player.currentPosition}ms buffered=${player.bufferedPercentage} " +
              "duration=${player.duration} frameRendered=$frameRendered",
          )
        }
        if (playbackState == Player.STATE_ENDED && playerState is PlayerScreenState.Ready && player.mediaItemCount > 0) {
          reportPlaybackCompleted()
        }
        // alpha.9X 决定性诊断(renderer 支持判定真相):READY 时 dump currentTracks 每轨 isSupported/isAdaptive/
        // isSelected。DefaultTrackSelector 按 renderer 支持判定建组,此直接暴露 4 条 H264 是被判不支持还是
        // 混合 mime 关闭导致只组 1 轨。isSupported=false → renderer 拒载(H264 字段问题);isSupported=true 但
        // isAdaptive=false → renderer 单轨可播但不可自适应切轨(混合 mime/自适应能力)。
        if (playbackState == Player.STATE_READY) {
          // P11-210:真正起播(见 playbackStarted 声明处的复盘)。首帧渲染 ≠ 起播。
          playbackStarted = true
          val g = player.currentTracks.groups
          Log.i(
            "YtSabrTracks",
            "groups=${g.size} " + g.mapIndexed { gi, gr ->
              "g$gi=" + (0..<gr.length).joinToString { ti ->
                val f = gr.getTrackFormat(ti)
                "${f.id?.takeIf { it.isNotBlank() } ?: f.codecs}(${f.width}x${f.height})" +
                  "support=${gr.getTrackSupport(ti)} sup=${gr.isTrackSupported(ti)} " +
                  "sel=${gr.isTrackSelected(ti)}"
              }
            }
          )
        }
      }
    }
    player.addListener(listener)
    onDispose {
      player.removeListener(listener)
      player.release()
    }
  }

  DisposableEffect(lifecycleOwner, player, playerState) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> {
          saveAndReportProgress()
          releasePlaybackWakeLock()
          player.pause()
        }
        Lifecycle.Event.ON_RESUME -> {
          acquirePlaybackWakeLock()
          if (playerState is PlayerScreenState.Ready) {
            player.play()
          }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  // 对齐 BV：播放中周期上报 heartbeat（每 15s，仅 isPlaying 时），保证退出前服务端
  // user_status.progress 已是最新，退出时 best-effort 那一发被取消也不影响 last_ep_id。
  LaunchedEffect(playerState is PlayerScreenState.Ready) {
    if (playerState !is PlayerScreenState.Ready) return@LaunchedEffect
    while (isActive) {
      delay(BiliMotion.PlayerHeartbeatIntervalMs)
      if (playerActuallyPlaying) runCatching { reportProgressNow() }
    }
  }

  // YouTube 加载结束(就绪/失败)时清全局 step,避免 stale 残留;下次加载 resolver 会在 FetchPlayer 重新 emit。
  LaunchedEffect(playerState) {
    if (playerState !is PlayerScreenState.Loading) YoutubeLoadProgress.clear()
  }

  LaunchedEffect(activeRequest, playbackCodecPreference, youtubePlaybackCodecPreference, playbackQualityPreference, playbackCdnPreference, retryKey, sabrSeekReloadKey) {
    val launchJob = coroutineContext[Job]
    playbackLaunchJob = launchJob
    try {
    playerState = PlayerScreenState.Loading
    cancelPendingCompletionAction()
    completionReported = false
    previewPositionMs = null
    playbackPositionState.longValue = 0L
    playbackDurationState.longValue = 0L
    playbackBufferedPercentageState.longValue = 0L
    playbackPaused = false
    currentCodecText = ""
    // 主用 URL 随本轮 launch 重建；stall 分支在 retryKey 递增**之前**已用它拉黑旧 host。
    currentPrimaryVideoUrls = emptyList()
    // 弹幕不在此清空：同 cid 的 stall 重试/切码率重建后弹幕加载 effect 不会重跑，
    // 清空即永久丢弹幕（2026-11-13 真机复现）。换视频由弹幕加载 effect 的 cid 键负责。
    // airJumpSegments 不在此重置:同 bvid 重试/切码率时段仍有效,且 AirJump 效果(键=开关+bvid)
    // 不会重启,清掉后整轮无段;重置责任全在 AirJump 效果,bvid 变化必然重启覆盖。
    warnedAirJumpIds = emptySet()
    skippedAirJumpIds = emptySet()
    lastAirJumpPositionMs = 0L
    playerActuallyPlaying = false
    launchStep = ""
    player.clearMediaItems()
    launchStep = "metadata"
    Log.i(PlayerPlaybackLogTag, "launch step: metadata (pgc=${activeRequest.isPgc} youtube=${activeRequest.isYoutube})")
    // YouTube/TVBox 无 B 站 view/metadata/分P，跳过 B 站专属的元数据、历史续播和 cid 解析,cid 恒为 0。
    // TVBox 点播:合成元数据(分P=当前线路分集)供选集面板/自动连播;B站 cid 解析/互动同步全跳过。
    val isYoutube = activeRequest.isYoutube
    val skipBiliMetadata = isYoutube || activeRequest.isTvbox
    val videoMetadata = if (skipBiliMetadata) {
      if (activeRequest.isTvbox) {
        tvboxSyntheticMetadata(activeRequest).also {
          // 诊断(TV 端选集黑屏):合成元数据是选集面板唯一数据源,空=面板「暂无数据」/切集无反应。
          Log.i(
            PlayerPlaybackLogTag,
            "tvbox synthetic metadata: pages=${it?.pages?.size} line=${activeRequest.tvboxCurrentLine?.name} " +
              "epIdx=${activeRequest.tvboxEpisodeIndex} lines=${activeRequest.tvboxLines.size}",
          )
        }
      } else null
    } else {
      val existingMetadata = metadata
      if (existingMetadata != null && existingMetadata.bvid == activeRequest.bvid) {
        existingMetadata
      } else {
        // 首次加载/换视频:同步互动初始状态,让控制栏点赞/投币/收藏显示真实计数。
        // 同 bvid 重试/切码率走 existingMetadata 分支不同步,避免回退用户当次会话的互动。
        runCatching { playbackRepository.getVideoMetadata(activeRequest) }.getOrNull()
          ?.also(::syncInteractionStateFromMetadata)
      }
    }
    metadata = videoMetadata
    // 番剧历史续播入口(fromHistory pgc)的请求 subType=0(历史条目不带季类型):季 metadata 回填,
    // 供 heartbeat sub_type 上报对齐 BV。搜索季卡/季详情入口自带 subType,回填不生效。
    val metaSeasonSubType = videoMetadata?.seasonSubType ?: 0
    if (!skipBiliMetadata && activeRequest.subType <= 0 && metaSeasonSubType > 0) {
      activeRequest = activeRequest.copy(subType = metaSeasonSubType)
    }
    var effectiveRequest = if (skipBiliMetadata) {
      activeRequest
    } else {
      activeRequest.withNextHistoryEpisodeIfNeeded(videoMetadata)
        .let { next ->
          if (next.canUseLatestSavedProgress()) {
            val latestSavedProgress = playbackRepository.getLatestSavedProgress(next.bvid)
            val latestSavedCid = latestSavedProgress?.cid?.takeIf { savedCid ->
              savedCid > 0L && videoMetadata.hasEpisodeCid(savedCid)
            }
            if (latestSavedCid != null) next.copy(cid = latestSavedCid) else next
          } else {
            next
          }
        }
    }
    val cid = if (skipBiliMetadata) {
      0L
    } else {
      effectiveRequest.cid.takeIf { it > 0L }
        ?: videoMetadata?.cid?.takeIf { it > 0L }
        ?: playbackRepository.resolveCid(effectiveRequest.bvid)
    }
    if (cid <= 0L && !skipBiliMetadata) {
      playerState = PlayerScreenState.Failed(context.getString(R.string.player_error_missing_cid))
      return@LaunchedEffect
    }
    // alpha.52:SABR 中段 seek 目标——重跑 launch effect 前把目标位置覆盖进 startPositionMs+forceStartPosition,
    // 让下方 requestedStartPositionMs 选到它,并经 startMs 透传进 sabr:// URL(窗口内复用会话/跨窗口新 harvest)。
    val pendingSABRSeek = pendingSABRSeekMs
    pendingSABRSeekMs = null
    val resolvedRequest = effectiveRequest.withResolvedMetadata(
      metadata = videoMetadata,
      cid = cid,
    ).let { if (pendingSABRSeek != null) it.copy(startPositionMs = pendingSABRSeek, forceStartPosition = true) else it }
      // TVHTML5 试验回退(v3.0.1-alpha.6 真机证伪):TVHTML5 viaWebView TypeError: Failed to fetch,
      // 且污染共享 browserSession(单例 WebView)致 WEB 回退也 Failed → 完全无法播放。结局 A,
      // 回退 WEB-only(preferredYoutubeClient=null=WEB)。TVHTML5 代码保留(InnerTubeClient/
      // Resolver/Constants/PlaybackModels),待修 viaWebView session 隔离后再启用下行 .let。
      // .let { if (isYoutube) it.copy(preferredYoutubeClient = com.kirin.mt.core.youtube.InnerTubeClient.Client.TVHTML5) else it }
    displayRequest = resolvedRequest
    // P11-126:按源/交付档取起播预算(见 [YoutubeLaunchBudget] 的取值理由)。仅 YouTube 分档;
    // 其它源(B站/影视库/IPTV/红果)起播实测 1~3s,保持原来的 30s。
    val launchBudgetMs = if (resolvedRequest.isYoutube) {
      com.kirin.mt.core.youtube.YoutubeLaunchBudget.forPriority(youtubeDeliveryPriority)
    } else {
      com.kirin.mt.core.youtube.YoutubeLaunchBudget.DefaultMs
    }
    // 预算同时作为 resolve 的绝对 deadline 传下去:resolver 据此算剩余预算,不够就不做注定失败的
    // WEB-SABR 优先、直接落 NewPipe 主链,并把它自己那两层 harvest 超时(40s/30s,原本与外层
    // 30s 完全互不感知)收敛到剩余预算内。0 = 不限。
    val launchDeadlineMs = System.currentTimeMillis() + launchBudgetMs
    playerState = try {
      withTimeoutOrNull(launchBudgetMs) {
        launchStep = "playurl"
        // P11-126:把预算打进日志——真机判读时「预算多少」是第一现场信息(此前只能从
        // `Timed out waiting for 30000 ms` 的异常栈倒推)。
        Log.i(PlayerPlaybackLogTag, "launch step: playurl (budget=${launchBudgetMs}ms)")
        val info = playbackRepository.getPlaybackInfo(
          request = resolvedRequest,
          codecPreference = playbackCodecPreference,
          qualityPreference = playbackQualityPreference,
          youtubeDefaultQuality = youtubeDefaultQuality,
          youtubeStartQuality = youtubeStartQuality,
          deadlineMs = launchDeadlineMs,
          // P11-131:YouTube 走自己那份解码器;B站 路径在 repository 内部仍用 codecPreference。
          youtubeCodecPreference = youtubePlaybackCodecPreference,
        )
      // 允许 audioTracks 为空：仅当视频轨是合并 progressive 流(如 YouTube itag 18/22,音视频一体),
      // 或远程 manifest 兜底(DASH/HLS manifest 自带 A/V 轨,dummy 视频轨非 progressive 但 audioTracks 合法为空)。
      if (info.videoTracks.isEmpty() || (info.audioTracks.isEmpty() && !info.videoTracks.first().isProgressive && !info.hasRemoteManifest())) {
        PlayerScreenState.Failed(context.getString(R.string.player_error_empty_tracks))
      } else {
        coroutineScope.launch { lastPlayedStore.save(info.bvid, info.cid) }
        // 自动态(YouTube 未锁档)不把解析出的起始档写回 selectedQuality,否则连播/切集会把
        // 「自动」固化成那一档(selectedQuality?.id 一路带进下一个请求)。
        selectedQuality = if (hasAutoQualityChoice(resolvedRequest) && resolvedRequest.preferredQualityId == null) {
          null
        } else {
          info.selectedQuality
        }
        actualQuality = info.selectedQuality
        currentCodecText = info.videoTracks.firstOrNull()?.codecLabel().orEmpty()
        launchStep = "cdn"
        Log.i(PlayerPlaybackLogTag, "launch step: cdn")
        // Resolve video and audio CDN selections concurrently so the two
        // select() calls (each of which may measure Auto candidates) overlap
        // instead of running back-to-back on the open path.
        val (resolvedVideoTracks, resolvedAudioTracks) = coroutineScope {
          val videoDeferred = async {
            info.videoTracks.map { track ->
              val selection = cdnSelector.select(track, playbackCdnPreference)
              track.copy(baseUrl = selection.primaryUrl, backupUrls = selection.fallbackUrls)
            }
          }
          val audioDeferred = async {
            info.audioTracks.map { track ->
              val selection = cdnSelector.select(track, playbackCdnPreference)
              track.copy(baseUrl = selection.primaryUrl, backupUrls = selection.fallbackUrls)
            }
          }
          videoDeferred.await() to audioDeferred.await()
        }
        currentPrimaryVideoUrls = resolvedVideoTracks.map { it.baseUrl }
        var effectiveInfo = info.copy(
          videoTracks = resolvedVideoTracks,
          audioTracks = resolvedAudioTracks,
        )
        val requestedStartPositionMs = when {
          // stall 自动重试续播:优先用卡住时的当前位置,而非 saved progress(可能更旧)。
          autoResumePositionMs >= 0L -> autoResumePositionMs.also { autoResumePositionMs = -1L }
          resolvedRequest.preferredQualityId != null || resolvedRequest.forceStartPosition ->
            resolvedRequest.startPositionMs
          // 已看完的本地进度不再续播:上次停在尾部(距末尾 ≤ [PlaybackCompletedToleranceMs])时
          // 从 0 重播,否则 seek 到尾部会立刻 ENDED,用户看到的是「再点开又直接结束」。
          else -> playbackRepository.getSavedProgress(info.bvid, info.cid)
            ?.takeUnless { it.isCompleted }?.positionMs
            ?: resolvedRequest.startPositionMs
        }
        val startPositionMs = requestedStartPositionMs
        // alpha.34:SABR 源不可 seek(LENGTH_UNSET)。把续播点 startMs 透传进 sabr:// URL,
        // 让 DataSource 首段按 playerTimeMs=startMs 从续播点发段(协议层续播),并在下方跳过
        // ExoPlayer.seekTo(否则 seek 取消 fetch 重开 DataSource,init 喂两遍给 MatroskaExtractor
        // → "Multiple Segment elements not supported" 崩)。
        if (startPositionMs > 0L && effectiveInfo.isSabrProgressive()) {
          effectiveInfo = effectiveInfo.copy(
            videoTracks = effectiveInfo.videoTracks.map { it.copy(baseUrl = appendSabrStartMs(it.baseUrl, startPositionMs)) },
            audioTracks = effectiveInfo.audioTracks.map { it.copy(baseUrl = appendSabrStartMs(it.baseUrl, startPositionMs)) },
          )
        }
        // alpha.27:包一层 SabrAwareDataSourceFactory——sabr:// URI(YouTube SABR 流)交 SabrStreamingDataSource
        //(走 SabrStreamRegistry 查表 + SabrClient 驱动 init/seg),其余 http/https(B站 + YouTube 回退)走 OkHttp。
        // 一处包装,非 sabr 流不受影响;SABR track segmentBase=null → 走下方 progressive MergingMediaSource 分支。
        val dataSourceFactory: DataSource.Factory =
          effectiveInfo.hongguoStream?.let { HongguoDataSource.Factory(it) }
            ?: DefaultDataSource.Factory(
              context,
              SabrAwareDataSourceFactory(
                BiliMediaDataSourceFactory(
                  client = playbackHttpClient,
                  headers = effectiveInfo.headers,
                ).create(),
              ),
            )
        // P11-120:字幕专用短超时数据源(不走 SabrAwareDataSourceFactory——字幕恒是 http(s) 的 timedtext URL,
        // 与 sabr:// 无关)。5s/8s 超时是防线②:黑洞时快速失败,不长时间占住 loader。
        val subtitleDataSourceFactory = DefaultDataSource.Factory(
          context,
          BiliMediaDataSourceFactory(
            client = subtitleHttpClient,
            headers = effectiveInfo.headers,
          ).create(),
        )
        // alpha.59(Phase 2 DASH):SABR 轨 isSabrDash=true(segmentBase 仍 null → isProgressive 为 true),
        // 须排除走 DASH 分支(SegmentTemplate MPD + SabrDashDataSource 逐段拉),而非 progressive MergingMediaSource。
        // alpha.64(单流移植):isSabrSingle=true → 走自定义 SabrMediaSource(单流,修 60s 断崖 + A/V 同步 + 后台音频)。
        val mediaSource = if (effectiveInfo.isSabrSingle()) {
          // 单流 SABR:A/V 两 ChunkSampleStream 共享一个 SabrMediaFetcher,一次 POST 拉多段缓存续喂。
          val sid = SabrStreamRegistry.getByVideoId(effectiveInfo.bvid)
          val entry = SabrStreamRegistry.getEntryByVideoId(effectiveInfo.bvid)
          if (sid == null || entry == null) {
            throw IllegalStateException("SABR single-stream session not found for ${effectiveInfo.bvid}")
          }
          val fetcher = SabrMediaFetcher(entry, playbackHttpClient)
          // P11-215(见 docs/youtube-web-sabr.md §5.11.29):把**本次播放的续播位置**种进 fetcher ——
          // 会话首个 SABR 请求(init/bootstrap)早于任何 getNextChunk,那时 media3 给不出有效位置 ⇒
          // init 位置锚失效 ⇒ 服务端从 seg 0 推、首包一半到全部作废。
          fetcher.noteSessionStartPositionMs(startPositionMs)
          val manifest = SabrManifest.fromSession(entry.session, effectiveInfo)
          Log.i(PlayerPlaybackLogTag, "SABR single-stream: sid=$sid qualities=${effectiveInfo.qualities.size} duration=${effectiveInfo.durationMs}ms")
          SabrMediaSource.Factory(manifest, fetcher, sid, bufferMaxMs.toLong(), bandwidthMeter)
            .setLoadErrorHandlingPolicy(SabrLoadErrorHandlingPolicy()) // P11-223:SABR 终态错误立即上抛(挂 MediaSource.Factory,不是 ExoPlayer.Builder)
            .createMediaSource(MediaItem.fromUri(manifest.sabrUrl))
        } else if (effectiveInfo.isHlsManifest()) {
          // alpha.90:HLS 兜底——SABR RELOAD 闭环未回 SABR 且 dashMpdUrl 空(android 无 manifest)时,落 visionOS
          // /player 的 hlsUrl(Apple 平台原生 HLS 交付,manifest 自带多码率 + A/V,无需 init/index range 拼接)。
          // HlsMediaSource 拉远程 playlist 自管分段/seek;字幕仍走下方 MergingMediaSource 合并 WebVTT。
          val hlsItem = MediaItem.Builder()
            .setUri(effectiveInfo.remoteHlsManifestUrl)
            .setMimeType(MimeTypes.APPLICATION_M3U8)
            .build()
          HlsMediaSource.Factory(dataSourceFactory).createMediaSource(hlsItem)
        } else if (resolvedRequest.isPgc || (effectiveInfo.videoTracks.first().isProgressive && !effectiveInfo.isSabrDash())) {
          // 对齐 BV：PGC 用 MergingMediaSource(ProgressiveMediaSource×2)，直接喂视频+音频两条
          // progressive fMP4 流，绕开合成 DASH MPD 的 SegmentBase/indexRange/Initialization 拼接风险
          //（PGC 黑屏疑似合成 MPD 对某字段拼错导致 ExoPlayer 不出帧）。selectedQualityTracks 已按
          // codec 优先级排序、过滤掉设备解不了的轨道（含杜比视界），故取 first() 即可解的流。
          // YouTube 也是 progressive 直链（segmentBase=null），同样走这条合并路径；
          // 若 audioTracks 为空（YouTube 未带 PO token 时回退到单个合并流 itag 18），直接单轨播放。
          val videoTrack = effectiveInfo.videoTracks.first()
          val videoSource = ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(videoTrack.baseUrl))
          if (effectiveInfo.audioTracks.isEmpty()) {
            videoSource
          } else {
            val audioSource = ProgressiveMediaSource.Factory(dataSourceFactory)
              .createMediaSource(MediaItem.fromUri(effectiveInfo.audioTracks.first().baseUrl))
            MergingMediaSource(videoSource, audioSource)
          }
        } else {
          DashMediaSource.Factory(dataSourceFactory)
            .createMediaSource(buildDashMediaItem(effectiveInfo, playbackCdnPreference))
        }
        // P11-120:字幕以**懒加载**方式回归(P11-73 曾整块下线,原因见 [SubtitleTracks] 头注释)。
        // 与旧实现的唯一但决定性的差别:每条字幕轨在 prepare 期**零读取**(media3 的
        // enableLazyLoadingWithSingleTrack),只有被 track selection 选中才发请求;且用独立 5s/8s
        // 短超时 client,拉不通只丢字幕、够不到主源。本轮 selectedSubtitleTrackId 被重置为 null,
        // 下方 setMediaSource 后按它重新施加选择 —— 默认即「TEXT 轨禁用」,用户不开字幕连一个请求都没有。
        val subtitleTracks = effectiveInfo.subtitleTracks
        val finalMediaSource = SubtitleTracks.attach(
          mainSource = mediaSource,
          dataSourceFactory = subtitleDataSourceFactory,
          subtitleTracks = subtitleTracks,
        )
        // 起始挡位:起播阶段锁在起始档(SABR 专属,非 SABR 不锁),保证首段落在起始档、杜绝"起播即顶满 4K"。
        // P11-128:锁**搬到选择内部**([HeightAwareAdaptiveTrackSelectionFactory.startupLockHeight]),
        // 不再用 `setMin/MaxVideoSize`——后者改的是 selector 的选择集,首帧后松开会换出新的选择集 ⇒
        // ChunkSampleStream 重建(样本队列整丢 + 从当前位置重装,真机实测 1.16s 后才重新出帧)。改成内部
        // 锁高后选择集恒定,松开只是允许选更高档 → 零重建。黑屏熔断压档同样走这个锁(与手动选档取小)。
        startQualityRelaxed = false
        frameRendered = false
        // P11-210:同上——真正起播要重新等 READY(preroll 首帧不算)。
        playbackStarted = false
        // P11-120:换视频重置字幕为关闭(不跨视频继承用户的字幕选择)。
        selectedSubtitleTrackId = null
        // 黑屏画质熔断:零帧重试 ≥2 次后启动,起始档压到 BlackFrameHeightCap(与手动选档取小)。
        // P11-342:直链全阶梯档同样锁意图档(同 Mobile;黑屏熔断 cap 照套)。
        val startQualityHeight = when {
          effectiveInfo.isSabrSingle() -> youtubeStartQuality.startHeight?.let { minOf(it, blackFrameHeightCap) }
            ?: blackFrameHeightCap.takeIf { it != Int.MAX_VALUE }
          effectiveInfo.directAbrLadder -> effectiveInfo.videoTracks
            .firstOrNull { it.id == effectiveInfo.selectedQuality.id }?.height
            ?.takeIf { it > 0 }?.let { minOf(it, blackFrameHeightCap) }
          else -> null
        }
        abrSelectionFactory.startupLockHeight = startQualityHeight
      // C1(2026-09-20):同时把 videoId 给选档 —— 让它从进程级记忆里读到
      // 「该视频上服务端推过的 itag」,首个请求就收窄(材料会话里服务端只服务它那场会话绑定的格式)。
      abrSelectionFactory.serverServedVideoId = activeRequest.bvid
        // P11-133:梯子的 codec 锚点跟着「YouTube 解码器」设置走(Auto = 历史行为:粘全组顶档 codec)。
        abrSelectionFactory.preferredCodecFamily = youtubePlaybackCodecPreference.codecKey
        // P11-259:换源清场 —— 非 SABR 源(如 B 站 DASH)不走 SabrChunkSource,没有任何人会重新接线
        // 那些会话级 provider,它们会一直指着上一场 SABR 那个**已结束的 fetcher** ⇒ ABR 的 est 不是
        // 本源的测量值(病象复盘见 SabrBandwidthMeter.clearSessionProviders)。
        val sabrSource = effectiveInfo.isSabrSingle() || effectiveInfo.isSabrDash()
        if (!sabrSource) bandwidthMeter.clearSessionProviders()
        // P11-259 取证:每次换源打一行「est 的两个来源 + CDN 主机名」。host 之外的 URL 内容(带
        // token/签名)一律不打。判据:①`wired=true` 且 real 与 est 同值 ⇒ provider 污染;②`unwired`
        // 且 delegate 就是低值 ⇒ 计真的只测到这么点(链路/节点问题),两条走不同修法。
        val launchCdnHost = effectiveInfo.videoTracks.firstOrNull()?.baseUrl
          ?.let { url -> runCatching { android.net.Uri.parse(url).host }.getOrNull() }
          .orEmpty()
        Log.i(
          PlayerPlaybackLogTag,
          "launch bw: sabr=$sabrSource cdnHost=$launchCdnHost ${bandwidthMeter.diagEstimateSources()}",
        )
        player.setMediaSource(finalMediaSource)
        // P11-120:新 MediaSource 会重置轨道选择,重新施加字幕状态(默认关闭 = 禁用 TEXT 轨,
        // 顺带压掉 media3 可能从系统 CaptioningManager 读到的偏好而自动选轨)。
        SubtitleTracks.applySelection(player, subtitleTracks, selectedSubtitleTrackId)
        // alpha.97(修「Auto 永不升过 1080p」诊断):SABR 会话逐视频轨打硬解能力判定(I 级,live 日志可见)。
        if (effectiveInfo.isSabrSingle()) {
          com.kirin.mt.core.youtube.sabr.media.SabrCodecDiagnostics.logVideoCodecSupport(context, effectiveInfo)
        }
        launchStep = "prepare"
        // P11-96:prepare 带续播定位——起播卡死案(23:16:30/23:17:05)都发生在续播 pos=901000,
        // 记下 startPos 供与探针/tracks 日志配对,判断是否 seek 位置相关。
        Log.i(PlayerPlaybackLogTag, "launch step: prepare startPos=${startPositionMs}ms")
        player.prepare()
        player.setPlaybackSpeed(playbackSpeed)
        if (startPositionMs > 0L) {
          // alpha.34:SABR 源(LENGTH_UNSET 不可 seek)跳过 seekTo——续播已由 startMs 透传进
          // sabr:// URL 协议层完成;seekTo 会重开 DataSource 喂双 init 致 MatroskaExtractor 崩。
          if (!effectiveInfo.isSabrProgressive()) player.seekTo(startPositionMs)
          playbackPositionState.longValue = startPositionMs
          danmakuSyncToken += 1L
        }
        player.playWhenReady = true
        // P11-124(追加):重解析(手动刷新 / 切清晰度 / 切音轨 / 自动重试)都会重建会话,repeatMode 可能
        // 被重置为 OFF → 在这里按当前「播放序列」状态重设一次,保证单视频循环跨会话不丢。
        player.repeatMode = if (singleVideoLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        playbackPaused = false
        // YouTube 起播即写入播放历史（含频道/封面元数据），供历史 tab 展示与续播。
        if (isYoutube) {
          runCatching {
            // 历史条目必须带权威 channelId,否则历史卡片长按"进频道"在 TvVideoGrid hasOwner 判定
            // (channelId 非空)为 false,长按被当普通点击直接播视频。activeRequest.channelId 从
            // 历史/搜索等路径起播时常为空,需从 /player 权威 videoDetails 解析一次,打破历史条目
            // channelId 永久为空的死循环。
            val historyChannelId = activeRequest.channelId
              .takeIf { it.isNotBlank() }
              ?: youtubeRepository.getVideoDetail(info.bvid)?.channelId.orEmpty()
            youtubeHistoryStore.recordPlay(
              com.kirin.mt.core.youtube.YoutubeHistoryEntry(
                videoId = info.bvid,
                title = info.title,
                channelName = activeRequest.ownerName,
                channelId = historyChannelId,
                // 对齐 LibreTube:头像取权威 displayRequest.ownerFace(withResolvedMetadata 已从 /player
                // 权威 videoDetails 填过),而非原始卡片字段 activeRequest.ownerFace——播放历史条目时卡片
                // ownerFace 为空,重录会再存空,store 回退只能补显示修不了数据。权威源保证新条目自愈。
                channelAvatarUrl = displayRequest.ownerFace.ifBlank { activeRequest.ownerFace },
                thumbnailUrl = activeRequest.coverUrl,
                durationMs = info.durationMs,
                positionMs = startPositionMs,
                lastPlayedAtMs = System.currentTimeMillis(),
                pubdate = activeRequest.pubdate,
              ),
            )
          }
        }
        // 红果起播即写入本地播放历史(P11-341,匿名端无服务端历史):一部剧一张卡,记录最近
        // 分集与起点,供历史 tab 展示与续播。duration 起播时未知(PlaybackInfo.durationMs=0),
        // 由 saveProgressNow 的 updatePosition 回填;网页回退分集(无 vid)不记录。
        if (activeRequest.source == SourceHongguo &&
          activeRequest.hongguoSeriesId.isNotBlank() &&
          activeRequest.currentHongguoEpisodeId().isNotBlank()
        ) {
          runCatching {
            hongguoHistoryStore.recordPlay(
              HongguoHistoryEntry(
                seriesId = activeRequest.hongguoSeriesId,
                title = activeRequest.title,
                coverUrl = activeRequest.coverUrl,
                episodeVid = activeRequest.currentHongguoEpisodeId(),
                episodeIndex = activeRequest.tvboxEpisodeIndex,
                positionMs = startPositionMs,
                lastPlayedAtMs = System.currentTimeMillis(),
              ),
            )
          }
        }
        PlayerScreenState.Ready(info)
      }
      } ?: run {
        // P11-126:预算耗尽必须**可见**。此前这一步是静默的——`withTimeoutOrNull` 返回 null 直接落
        // Failed,日志里既没有"预算超了"也没有超在哪一步,只能靠 `Timed out waiting for 30000 ms`
        // 的异常栈倒推(真机 09-19 就是这么花了半轮才定位)。同时注意 launch 超时**不会**触发任何
        // 自动重试(`onPlayerError` 只在 prepare 之后才可能回调),用户只能手点重试按钮。
        Log.w(
          PlayerPlaybackLogTag,
          "launch timeout after ${launchBudgetMs}ms (step=$launchStep) → Failed(起播超时)。" +
            "若是 YouTube:检查是否 harvest 冷启吃掉了预算(见 BiliWarmup 的 prewarm 日志)",
        )
        PlayerScreenState.Failed(context.getString(R.string.player_error_launch_timeout, (launchBudgetMs / 1000L).toInt()))
      }
    } catch (error: CancellationException) {
      throw error
    } catch (error: Exception) {
      Log.e(PlayerPlaybackLogTag, "playback launch failed: ${error.message}", error)
      PlayerScreenState.Failed(
        if (error is YoutubePlaybackBlockedException) {
          context.getString(R.string.player_error_youtube_blocked)
        } else {
          error.message.orEmpty()
        },
      )
    }
    } catch (error: CancellationException) {
      throw error
    } catch (error: Exception) {
      Log.e(PlayerPlaybackLogTag, "playback launch failed: ${error.message}", error)
      playerState = PlayerScreenState.Failed(
        if (error is YoutubePlaybackBlockedException) {
          context.getString(R.string.player_error_youtube_blocked)
        } else {
          error.message.orEmpty()
        },
      )
    } finally {
      playbackLaunchJob = null
    }
  }

  val displayRequestState = rememberUpdatedState(displayRequest)

  LaunchedEffect(player, playerState) {
    // P11-313(同源):TV 与移动端共用同一套 stall / 视频冻结 / 慢滴让路状态机
    // (见 PlaybackStallWatchdog)。阈值仍取本文件常量,两端行为保持一致。
    val stallWatchdog = PlaybackStallWatchdog(
      stallThresholdMs = StallThresholdMs,
      startupStallThresholdMs = StartupStallThresholdMs,
      videoFreezeThresholdMs = VideoFreezeThresholdMs,
      maxAutoRetry = MaxStallAutoRetry,
    )
    // P11-96 起播探针节拍:未出首帧期间每 StartupProbeIntervalMs 打一行「为什么还没播」快照。
    var startupProbeSinceMs = 0L
    // P11-259 稳态探针节拍(诊断,取证后删):起播后每 SteadyProbeIntervalMs 打一行「画面是否真的在
    // 推进 + ABR 拿到的 est 是多少」。真机 2026-10-15 那场的关键盲区:20:50:26~20:51:16 状态一直
    // READY、只有 isLoading 在翻,现有看门狗与日志都判不出画面到底冻没冻 —— `rendered` 帧计数是
    // 唯一硬凭据(音频活着时位置照走,位置类判据结构性失明)。
    var steadyProbeSinceMs = 0L
    // 视频冻结窗口 / 慢滴让路窗口 / 首帧清零判据(P11-122)均已收进 PlaybackStallWatchdog,
    // 与移动端同源。
    // 2026-09-01 黑屏看门狗(READY 态变体):READY+音频前进但 never 首帧(解码器出帧为零,07:22
    // 案 5 轮会话 onVideoSizeChanged/onRenderedFirstFrame 均零触发)——位置基+BUFFERING 基看门狗
    // 双双结构性失明的第三种故障态。独立预算计数,首帧真渲染后清零。
    var noFrameSinceMs = 0L
    var noFrameLastPosMs = 0L
    var noFramePosAdvanced = false
    var noFrameRetryCount = 0
    var noFrameBlackLogged = false
    // 2026-08-31 起播 stall 记忆(两个看门狗共用):YouTube/SABR 起播期(pos<30s)stall 重载把
    // ABR/带宽窗口全清零,同样的冷启动误判必然复发——记入进程级 SabrAbrMemory,重载后新 ABR 实例
    // 把顶档(≥2160)冷却 3min,打破无记忆循环。
    fun noteStartupStallMemory(posMs: Long) {
      // 2026-09-01 试探跨重载记忆:任何 stall 重载时,若正有试探在身(试探期被重载打死,降档路径
      // 没跑、180s 失败冷却没记),转记失败冷却——新 ABR 实例不立即重试同一堵墙(21:13 真机案例)。
      // 与起播顶档记忆(pos 条件)独立,无条件执行。
      // P11-173:同一次调用里把**本场实际爬上去过的最高档**(≥1080p)也冷却 90s —— 真机
      // logs_live_20260922_224548 两场都在重载后 40~90s 内爬回同一档再饿死(1440p 旧逻辑无任何
      // 跨重载保护,只有顶档 2160 有)。
      // P11-178:目标档改取**饿死瞬间正在播的档**(本场爬到过 2160p、漏光在 1440p ⇒ 冷却 1440p 才是
      // 堵住那堵墙;冷却 2160p 是空操作,见 SabrAbrMemory 注释)。
      // P11-188:带上 bvid —— 连击(反复撞同一档 ⇒ 冷却 90→180→300s)按视频归属,换视频从 1 重算;
      // 取不到(状态还没到 Ready)时传 null,退化为只按档位+时间窗口判连击。
      SabrAbrMemory.onStallReloadWithReachedHeight(
        starvedHeight = selectedVideoHeight(player),
        videoId = (playerState as? PlayerScreenState.Ready)?.info?.bvid,
      ) { line ->
        Log.i(PlayerPlaybackLogTag, line)
      }
      if (displayRequestState.value.isYoutube && posMs <= SabrAbrMemory.STARTUP_STALL_POS_MAX_MS) {
        SabrAbrMemory.noteStartupStall()
        Log.i(
          PlayerPlaybackLogTag,
          "startup stall noted: top-tier cooldown " +
            "${SabrAbrMemory.TOP_TIER_STARTUP_STALL_COOLDOWN_MS / 1000}s for relaunched ABR",
        )
      }
    }
    // P11-323:B站直连 DASH 的 stall 恢复——先换 CDN，再按档逐级降画质。
    // stall 重载原本只是重放同一个 playurl（缓存命中同一 CDN），既换不了节点也不降档，
    // 4K 在带宽边缘会反复补缓冲（2026-11-13 真机 12 分钟 9 次 BUFFERING + 2 次 stall 重载）。
    // 这里在重载前把当前主用 host 拉黑（下一次 CdnSelector.select 重新测量换节点），
    // 播放中（已出首帧）的 stall 再把请求画质降一档，下一档从服务端返回的 accept_quality 里取。
    // 只对 B站 生效：YouTube 有自己的 SABR 档位链，TVBox 的 preferredQualityId 是线路索引不能动。
    fun recoverBiliPlaybackAfterStall(started: Boolean, reason: String) {
      if (displayRequestState.value.source != SourceBili) return
      if (currentPrimaryVideoUrls.isNotEmpty()) {
        cdnSelector.avoidHosts(currentPrimaryVideoUrls)
      }
      if (!started) return
      val info = (playerState as? PlayerScreenState.Ready)?.info ?: return
      if (info.isSabrSingle() || info.isSabrDash()) return
      val currentId = info.selectedQuality.id
      val nextId = info.qualities.asSequence()
        .map { it.id }
        .filter { it > 0 && it < currentId }
        .maxOrNull()
        ?: return
      if (nextId == activeRequest.preferredQualityId) return
      activeRequest = activeRequest.copy(preferredQualityId = nextId)
      Log.w(
        PlayerPlaybackLogTag,
        "stall quality step-down ($reason): ${currentId}(${info.selectedQuality.description}) → $nextId",
      )
    }
    while (isActive) {
      val nowMs = SystemClock.elapsedRealtime()
      val currentPositionMs = player.currentPosition.takeIf { it >= 0L } ?: 0L
      playbackPositionState.longValue = currentPositionMs
      playbackDurationState.longValue = player.duration.takeIf { it != C.TIME_UNSET }
        ?: playbackDurationState.longValue
      playbackBufferedPercentageState.longValue = player.bufferedPercentage.toLong()
      currentCodecText = player.videoFormat?.codecs?.codecLabelFromCodecs()
        ?: (playerState as? PlayerScreenState.Ready)?.info?.videoTracks?.firstOrNull()?.codecLabel().orEmpty()
      if (showClockState.value) {
        val nextClockMinuteKey = currentClockMinuteKey()
        if (clockMinuteKey != nextClockMinuteKey) {
          clockMinuteKey = nextClockMinuteKey
          clockText = currentClockText()
        }
      }
      if (playerState is PlayerScreenState.Ready) {
        handleAirJumpPosition(currentPositionMs)
      }
      // stall / 视频冻结 / 慢滴让路判定全部交给共用状态机（P11-313，与移动端同源）。
      val isStallBuffering = playerState is PlayerScreenState.Ready &&
        player.playbackState == Player.STATE_BUFFERING &&
        player.playWhenReady &&
        !completionReported
      val decision = stallWatchdog.onTick(
        nowMs = nowMs,
        positionMs = currentPositionMs,
        isStallBuffering = isStallBuffering,
        playbackStarted = playbackStarted,
        frameRendered = frameRendered,
        seekGraceActive = nowMs < seekStallGraceUntilMs,
        inFlightEtaMs = bandwidthMeter.getInFlightVideoEtaMs(),
        autoRetryCount = autoRetryCount,
      )
      when (decision.action) {
        PlaybackStallWatchdog.Action.VIDEO_FREEZE -> {
          autoResumePositionMs = decision.resumePositionMs
          autoRetryCount = decision.nextAutoRetryCount
          Log.w(
            PlayerPlaybackLogTag,
            "video freeze: BUFFERING ${decision.frozenMs / 1000}s with pos advancing, " +
              "auto-retry #$autoRetryCount @pos=${currentPositionMs}ms buffered=${player.bufferedPercentage}%",
          )
          noteStartupStallMemory(currentPositionMs)
          recoverBiliPlaybackAfterStall(started = true, reason = "video-freeze")
          retryKey += 1L
        }
        PlaybackStallWatchdog.Action.RELOAD -> {
          autoResumePositionMs = decision.resumePositionMs
          autoRetryCount = decision.nextAutoRetryCount
          // P11-95(09-13 黑屏复盘):起播阶段(未出首帧)的 stall 根因是会话级慢首包——09-13 实测同一
          // SABR 会话连两轮 bootstrap 20.5s/16.4s(rr5 慢首包),换新会话 2s 即愈。立即 evict,重载
          // resolve 铸新会话(热路径 ~4-5s),别让重试复用同一个慢会话。播放中(已出帧)的 stall 不动
          // 会话——多为瞬态网络,保 ~6h 会话复用(alpha.29)。
          // P11-210:判据从 `!frameRendered` 改为 `!playbackStarted`(preroll 首帧不再算已起播)。
          if (!playbackStarted) {
            val sabrInfo = (playerState as? PlayerScreenState.Ready)?.info
            if (sabrInfo != null && sabrInfo.isSabrSingle()) {
              SabrStreamRegistry.getByVideoId(sabrInfo.bvid)?.let { sid ->
                SabrStreamRegistry.evict(sid)
                Log.w(PlayerPlaybackLogTag, "startup stall: evict sabr session sid=$sid, retry with fresh session")
              }
            }
          }
          Log.w(
            PlayerPlaybackLogTag,
            "stall detected, auto-retry #$autoRetryCount @pos=${currentPositionMs}ms buffered=${player.bufferedPercentage}% startup=${!playbackStarted} frame=$frameRendered seekGrace=${nowMs < seekStallGraceUntilMs}(P11-203/P11-210)",
          )
          noteStartupStallMemory(currentPositionMs)
          recoverBiliPlaybackAfterStall(started = playbackStarted, reason = "stall")
          retryKey += 1L
        }
        PlaybackStallWatchdog.Action.RETRY_EXHAUSTED -> {
          // P11-85 深度重试:常规重试(2 次)耗尽后位置仍冻结,若是 YouTube SABR 单流会话,
          // 做一次「深度重试」——evict SABR 会话(重试 playurl 重建新会话,轨解析重跑)+
          // 续播点前推 ~10s(换段对齐)。09-07 真机复盘:历史续播卡死时数据/解码器全就位却
          // 永不 READY,同一位置连续 8+ 次重载全挂,换会话/换位置后 ~2s 起播——疑服务端段
          // 锚点与首段裁剪(clippedStartTimeUs=loadPositionUs)竞态,重置会话+换位置实证能解。
          // 每视频限一次,防无限重载。
          val sabrInfo = (playerState as? PlayerScreenState.Ready)?.info
          if (sabrInfo != null && sabrInfo.isSabrSingle() && sabrDeepRetryUsedForBvid != sabrInfo.bvid) {
            sabrDeepRetryUsedForBvid = sabrInfo.bvid
            SabrStreamRegistry.getByVideoId(sabrInfo.bvid)?.let { SabrStreamRegistry.evict(it) }
            val nudged = minOf(currentPositionMs + SabrDeepRetryNudgeMs, sabrInfo.durationMs - 1000L)
            autoResumePositionMs = if (nudged > currentPositionMs) nudged else currentPositionMs
            autoRetryCount = 0
            Log.w(
              PlayerPlaybackLogTag,
              "stall retries exhausted, deep retry: evict sabr session, resume @" +
                "${autoResumePositionMs}ms (frozen at $currentPositionMs buffered=${player.bufferedPercentage}%)",
            )
            retryKey += 1L
          }
        }
        PlaybackStallWatchdog.Action.NONE -> {
          if (decision.deferStarted) {
            Log.w(
              PlayerPlaybackLogTag,
              "stall reload deferred (slow-drip in flight, P11-305): eta=${decision.etaMs}ms " +
                "@pos=${currentPositionMs}ms buffered=${player.bufferedPercentage}% " +
                "deferMax=${StallDripDeferMaxMs}ms",
            )
          }
        }
      }
      if (!isStallBuffering) {
        // 2026-09-01 黑屏看门狗(READY 态):audio 时钟活着(位置前进)但本会话从未渲染过首帧,
        // 超黑屏阈值走 auto-retry 链;重试 ≥2 次仍黑则熔断压画质(BlackFrameHeightCap)重试,
        // 熔断后仍黑则停止重试(避免同一坏档无限重载),交用户手动重试/退出。
        val isReadyNoFrame = playerState is PlayerScreenState.Ready &&
          player.playbackState == Player.STATE_READY &&
          player.playWhenReady &&
          !frameRendered &&
          !completionReported
        if (isReadyNoFrame) {
          if (noFrameSinceMs == 0L) {
            noFrameSinceMs = nowMs
            noFrameLastPosMs = currentPositionMs
            noFramePosAdvanced = false
          } else {
            if (currentPositionMs != noFrameLastPosMs) {
              noFramePosAdvanced = true
              noFrameLastPosMs = currentPositionMs
            }
            if (noFramePosAdvanced &&
              nowMs - noFrameSinceMs >= VideoFreezeThresholdMs &&
              !noFrameBlackLogged
            ) {
              noFrameSinceMs = 0L
              if (noFrameRetryCount >= 2) {
                if (blackFrameHeightCap > BlackFrameHeightCap) {
                  val priorRetries = noFrameRetryCount
                  blackFrameHeightCap = BlackFrameHeightCap
                  noFrameRetryCount = 0
                  Log.w(
                    PlayerPlaybackLogTag,
                    "video black: READY no first frame with pos advancing after $priorRetries retries, " +
                      "cap height to $BlackFrameHeightCap, auto-retry",
                  )
                  noteStartupStallMemory(currentPositionMs)
                  autoResumePositionMs = currentPositionMs
                  retryKey += 1L
                } else {
                  // 画质已压到兜底仍零帧:平台层故障非画质问题,停手避免无限重载。
                  noFrameBlackLogged = true
                  Log.e(
                    PlayerPlaybackLogTag,
                    "video black: READY no first frame even at cap $BlackFrameHeightCap, " +
                      "stop auto-retry (codec/platform-level)",
                  )
                }
              } else {
                noFrameRetryCount += 1
                Log.w(
                  PlayerPlaybackLogTag,
                  "video black: READY no first frame with pos advancing, " +
                    "auto-retry #${noFrameRetryCount} @pos=${currentPositionMs}ms",
                )
                noteStartupStallMemory(currentPositionMs)
                autoResumePositionMs = currentPositionMs
                retryKey += 1L
              }
            }
          }
        } else {
          noFrameSinceMs = 0L
          if (frameRendered) {
            noFrameRetryCount = 0
            noFrameBlackLogged = false
          }
        }
      }
      // P11-96 起播探针(09-13 真机两案:23:16:30/23:17:05 数据满 49s buffer、解码器已建,却 30s+
      // 停 BUFFERING 不转 READY 不出首帧;state 变迁日志只有两帧,中间卡在哪层无证据)。未出首帧
      // 期间每 3s 打一行快照:state/pos/buffered/playWhenReady/suppression/轨选择。与
      // onTracksChanged、onRenderedFirstFrame 配对——tracks 恒 0 = selection 没产出;tracks 有值
      // 仍 BUFFERING = renderer 没喂上。首帧渲染后自动停,不产生稳态噪音。
      if (!frameRendered && playerState is PlayerScreenState.Ready) {
        if (nowMs - startupProbeSinceMs >= StartupProbeIntervalMs) {
          startupProbeSinceMs = nowMs
          Log.i(
            PlayerPlaybackLogTag,
            "startup probe state=${playbackStateName(player.playbackState)} " +
              "pos=${currentPositionMs}ms buffered=${player.bufferedPercentage}% " +
              "fwdBuf=${player.totalBufferedDuration}ms " +
              "isLoading=${player.isLoading} playWhenReady=${player.playWhenReady} " +
              "suppress=${suppressionReasonName(player.playbackSuppressionReason)} " +
              "tracks=${player.currentTracks.groups.size} " +
              "video=${player.videoFormat?.codecs} audio=${player.audioFormat?.codecs} " +
              "rendered=${(player as? ExoPlayer)?.videoDecoderCounters?.renderedOutputBufferCount ?: -1}",
          )
        }
      } else {
        startupProbeSinceMs = 0L
      }
      // P11-259 稳态探针(诊断,取证后删):与起播探针互补 —— 它只在"还没出首帧"时打,起播成功即静音,
      // 恰好漏掉「起播成功之后视频轨挂死」这一类(本次真机 20:51:39~20:52:03 全程无一行快照)。
      // 与 ABR heartbeat(`est=`)配对,才能把「判据低 ⇒ 换 codec ⇒ 黑屏」整条链在一条时间线上读出来。
      if (frameRendered && playbackStarted && playerState is PlayerScreenState.Ready) {
        if (nowMs - steadyProbeSinceMs >= SteadyProbeIntervalMs) {
          steadyProbeSinceMs = nowMs
          Log.i(
            PlayerPlaybackLogTag,
            "steady probe state=${playbackStateName(player.playbackState)} " +
              "pos=${currentPositionMs}ms fwdBuf=${player.totalBufferedDuration}ms " +
              // P11-298(临时诊断,取证后删):bufPos/vfmt 用来分辨「播放器自身卡住(pos 不前但 bufPos 有富余)」
              // 与「等新档样本(bufPos≈pos)」;vfmt 是播放器当前实际在解的视频档(与 ABR 选中档区分)。
              "bufPos=${player.bufferedPosition}ms vfmt=${player.videoFormat?.let { "${it.height}p/${it.id}" }} " +
              "rendered=${(player as? ExoPlayer)?.videoDecoderCounters?.renderedOutputBufferCount ?: -1} " +
              "isLoading=${player.isLoading} video=${player.videoFormat?.codecs} " +
              "bw[${bandwidthMeter.diagEstimateSources()}]",
          )
          // ── P11-301(2026-10-28 真机):会话/节点可疑 → 整场重建(带续播)──────────────────────
          // 判据在 fetcher(峰值塌陷 + 零交付超时,会话龄/缓冲/冷却都在那里),这里只执行动作。
          // 重载会重新 resolve → 可能换 host(今天 00:18 手切 rr5→rr3 正是这样恢复的);
          // 若重建后新会话仍慢,fetcher 会标 link-bad(10min),本判据自动静默,不会变成重载风暴。
          if (bandwidthMeter.isSessionDegraded(player.totalBufferedDuration)) {
            Log.w(
              PlayerPlaybackLogTag,
              "session degraded → rebuild(P11-301): pos=${currentPositionMs}ms " +
                "fwdBuf=${player.totalBufferedDuration}ms; 换会话/节点重来",
            )
            bandwidthMeter.markSessionRebuild()
            autoResumePositionMs = currentPositionMs
            retryKey += 1L
          }
        }
      } else {
        steadyProbeSinceMs = 0L
      }
      delay(BiliMotion.PlayerProgressUpdateMs)
    }
  }

  // 空降助手:按 bvid 拉 SponsorBlock 段。键只放 bvid 不放 cid——段按视频缓存,与 cid 无关;
  // 之前键含 cid,自动连播换视频时 cid 经历 0→真实值两次赋值,效果中途重启出两个并发 fetch,
  // 后者先重置 airJumpSegments、前者的成功赋值被覆盖,自己又被 scope-left 异常杀掉,
  // 整轮播放段为空(真机 19:14:26.229 loaded=1 后 .249 scope-left,重进才 hit cache)。
  // P11-324:键加 cid——多分P视频的段按 cid 归属,只按 bvid 会在切分P后继续套用上一分P的段。
  LaunchedEffect(airJumpAssistantEnabled, displayRequest.bvid, displayRequest.cid) {
    airJumpSegments = emptyList()
    warnedAirJumpIds = emptySet()
    skippedAirJumpIds = emptySet()
    lastAirJumpPositionMs = 0L
    if (!airJumpAssistantEnabled || displayRequest.bvid.isBlank()) {
      return@LaunchedEffect
    }
    val targetBvid = displayRequest.bvid
    val targetCid = displayRequest.cid
    val segments = runCatching {
      playbackRepository.getAirJumpSegments(targetBvid, targetCid)
    }.getOrDefault(emptyList())
    // 期间换了视频(本协程已被取消重启)就不落状态,别把新实例已拉到的段覆盖成空。
    if (displayRequest.bvid == targetBvid && displayRequest.cid == targetCid) {
      airJumpSegments = segments
    }
  }

  LaunchedEffect(danmakuSettings.enabled, displayRequest.cid) {
    // 红果走下面单独的 series/vid effect；这里不能清空刚加载好的红果弹幕。
    if (displayRequest.source == SourceHongguo) return@LaunchedEffect
    danmakuEntries = emptyList()
    danmakuLoadedCid = 0L
    val cid = displayRequest.cid
    if (!danmakuSettings.enabled || cid <= 0L) {
      return@LaunchedEffect
    }
    val result = runCatching {
      playbackRepository.getDanmaku(cid)
    }
    result.onFailure { error ->
      Log.w(PlayerDanmakuLogTag, "Failed to load danmaku cid=$cid", error)
    }
    danmakuEntries = result.getOrDefault(emptyList())
    danmakuLoadedCid = cid
    Log.i(PlayerDanmakuLogTag, "Loaded danmaku cid=$cid count=${danmakuEntries.size}")
  }

  // 红果定时弹幕：按 series + 当前选集 vid 加载；cid 恒 0，故不能复用上面的 B 站 effect。
  LaunchedEffect(
    danmakuSettings.enabled,
    displayRequest.source,
    displayRequest.hongguoSeriesId,
    displayRequest.currentHongguoEpisodeId(),
  ) {
    if (displayRequest.source != SourceHongguo) return@LaunchedEffect
    danmakuEntries = emptyList()
    danmakuLoadedCid = 0L
    if (!danmakuSettings.enabled) return@LaunchedEffect
    val series = displayRequest.hongguoSeriesId
    val episode = displayRequest.currentHongguoEpisodeId()
    if (series.isBlank() || episode.isBlank()) return@LaunchedEffect
    val result = runCatching {
      playbackRepository.getHongguoDanmaku(series, episode)
    }
    result.onFailure { error ->
      Log.w(PlayerDanmakuLogTag, "Failed to load hongguo danmaku series=$series vid=$episode", error)
    }
    danmakuEntries = result.getOrDefault(emptyList())
    danmakuLoadedCid = 0L
    Log.i(PlayerDanmakuLogTag, "Loaded hongguo danmaku series=$series vid=$episode count=${danmakuEntries.size}")
  }

  LaunchedEffect(seekPreviewSpritesEnabled, displayRequest.bvid, displayRequest.cid) {
    videoshotData = null
    videoshotSprites = emptyMap()
    if (!seekPreviewSpritesEnabled || displayRequest.bvid.isBlank()) {
      return@LaunchedEffect
    }
    videoshotData = runCatching {
      playbackRepository.getVideoshot(displayRequest.bvid, displayRequest.cid)
    }.getOrNull()
  }

  LaunchedEffect(seekPreviewSpritesEnabled, videoshotData?.images, previewPositionMs, playbackDurationState.longValue) {
    val data = videoshotData ?: return@LaunchedEffect
    if (!seekPreviewSpritesEnabled) return@LaunchedEffect
    val targetUrls = data.previewSpriteUrls(
      previewPositionMs = previewPositionMs,
      playbackPositionMs = playbackPositionState.longValue,
      durationMs = playbackDurationState.longValue,
      cachedUrls = videoshotSprites.keys,
    )

    targetUrls.forEach { url ->
      val image = runCatching {
        playbackRepository.getVideoshotImageBytes(url)?.decodeImageBitmapOrNull()
      }.getOrNull() ?: return@forEach
      videoshotSprites = videoshotSprites.withBoundedSprite(url, image)
    }
  }

  LaunchedEffect(Unit) {
    withFrameNanos { }
    runCatching { controlsFocusRequester.requestFocus() }
  }

  LaunchedEffect(controlsVisible, playerState, activePanel, previewPositionMs, playbackPaused, completionReported, showCoinDialog, pauseInteractionToken) {
    if (controlsVisible && playerState is PlayerScreenState.Ready) {
      runCatching { controlsFocusRequester.requestFocus() }
      // 播放中 4s 自动隐藏;用户暂停 5s 无操作也隐藏控制栏(与中央暂停标志同频)。
      // 播放结束(completionReported)保持控制栏常显,供「重播/下一集」操作,不随暂停计时隐藏。
      if (!showCoinDialog && !(playbackPaused && completionReported)) {
        val delayMs = if (playbackPaused) BiliMotion.PlayerPauseIndicatorAutoHideMs else BiliMotion.PlayerControlsAutoHideMs
        delay(delayMs)
        if (activePanel == PlayerPanel.None && previewPositionMs == null && !showCoinDialog && !(playbackPaused && completionReported)) {
          controlsVisible = false
        }
      }
    }
  }

  LaunchedEffect(previewPositionMs, seekPreviewSpritesEnabled) {
    if (previewPositionMs != null && !seekPreviewSpritesEnabled) {
      delay(BiliMotion.PlayerSeekPreviewAutoCommitMs)
      commitPreviewSeek()
    }
  }

  // 中央暂停标志:暂停(或进入暂停)即显示,每次用户操作(showControls)重置,5s 无操作自动隐藏。
  LaunchedEffect(playbackPaused, pauseInteractionToken) {
    showPauseIndicator = true
    if (playbackPaused) {
      delay(BiliMotion.PlayerPauseIndicatorAutoHideMs)
      showPauseIndicator = false
    }
  }

  // P11-124:动作行项集随源/可交互性变化(切视频、PGC 判据),项数变少时把下标夹回末项,
  // 否则会停在越界下标上 → 整行没有白描边(焦点「消失」)。
  val actionControlCount = if (alignedBiliLayout()) biliActionControls().size else 0
  LaunchedEffect(actionControlCount) {
    if (actionControlCount > 0) {
      focusedActionIndex = focusedActionIndex.coerceIn(0, actionControlCount - 1)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(BiliColors.VideoBlack)
      .focusRequester(controlsFocusRequester)
      .focusable()
      .onPreviewKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown) {
          return@onPreviewKeyEvent false
        }
        if (showUnfollowConfirm) {
          return@onPreviewKeyEvent when (event.key) {
            Key.Back -> {
              showUnfollowConfirm = false
              unfollowConfirmFocusedConfirm = false
              true
            }
            Key.DirectionLeft,
            Key.DirectionRight,
            Key.DirectionUp,
            Key.DirectionDown -> {
              unfollowConfirmFocusedConfirm = !unfollowConfirmFocusedConfirm
              showControls()
              true
            }
            Key.DirectionCenter,
            Key.Enter,
            Key.NumPadEnter -> {
              if (unfollowConfirmFocusedConfirm) {
                setUpFollowStatus(false)
              } else {
                showUnfollowConfirm = false
                unfollowConfirmFocusedConfirm = false
              }
              showControls()
              true
            }
            else -> true
          }
        }
        if (showCoinDialog) {
          return@onPreviewKeyEvent when (event.key) {
            Key.Back -> {
              showCoinDialog = false
              showControls()
              true
            }
            Key.DirectionLeft,
            Key.DirectionRight,
            Key.DirectionUp,
            Key.DirectionDown -> {
              coinDialogFocusedIndex = if (coinDialogFocusedIndex == 0) 1 else 0
              showControls()
              true
            }
            Key.DirectionCenter,
            Key.Enter,
            Key.NumPadEnter -> {
              doCoin(coinDialogFocusedIndex + 1)
              true
            }
            else -> true
          }
        }
        if (playerState !is PlayerScreenState.Ready && event.key != Key.Back) {
          return@onPreviewKeyEvent false
        }
        when (event.key) {
          Key.Back -> {
            closePanelOrControls()
            true
          }
          Key.Menu -> {
            toggleControlsFromRemoteMenu()
            true
          }
          Key.DirectionCenter,
          Key.Enter,
          Key.NumPadEnter -> {
            if (controlsVisible || activePanel != PlayerPanel.None || previewPositionMs != null) {
              activateFocusedOverlay()
            } else {
              togglePlayback()
            }
            true
          }
          Key.DirectionLeft -> {
            when {
              activePanel != PlayerPanel.None -> {
                when (activePanel) {
                  PlayerPanel.Quality,
                  PlayerPanel.Speed -> openPanel(PlayerPanel.Main)
                  PlayerPanel.Danmaku -> {
                    if (!adjustFocusedDanmakuSetting(-1)) {
                      openPanel(PlayerPanel.Main)
                    }
                  }
                  PlayerPanel.UpVideos -> {
                    when (focusedPanelIndex) {
                      UpFocusHome -> {
                        focusedPanelIndex = UpFocusFollow
                        showControls()
                      }
                      UpFocusFollow -> {
                        focusedPanelIndex = UpFocusSort
                        showControls()
                      }
                      else -> closePanelOrControls()
                    }
                  }
                  else -> closePanelOrControls()
                }
              }
              previewPositionMs != null -> updatePreviewSeek(-SeekStepMs)
              // P11-124:动作行内左右切换项(夹在 0..lastIndex)。
              actionFocused -> moveFocusedAction(-1)
              progressFocused -> updatePreviewSeek(-SeekStepMs, revealControls = true)
              controlsVisible -> moveFocusedControl(-1)
              else -> updatePreviewSeek(-SeekStepMs, revealControls = false)
            }
            true
          }
          Key.DirectionRight -> {
            when {
              activePanel != PlayerPanel.None -> {
                when {
                  activePanel == PlayerPanel.Main -> activateFocusedPanelItem()
                  activePanel == PlayerPanel.Danmaku -> adjustFocusedDanmakuSetting(1)
                  activePanel == PlayerPanel.UpVideos && focusedPanelIndex == UpFocusSort -> {
                    focusedPanelIndex = UpFocusFollow
                    showControls()
                  }
                  activePanel == PlayerPanel.UpVideos && focusedPanelIndex == UpFocusFollow -> {
                    focusedPanelIndex = UpFocusHome
                    showControls()
                  }
                }
              }
              previewPositionMs != null -> updatePreviewSeek(SeekStepMs)
              // P11-124:动作行内左右切换项(夹在 0..lastIndex)。
              actionFocused -> moveFocusedAction(1)
              progressFocused -> updatePreviewSeek(SeekStepMs, revealControls = true)
              controlsVisible -> moveFocusedControl(1)
              else -> updatePreviewSeek(SeekStepMs, revealControls = false)
            }
            true
          }
          Key.DirectionUp -> {
            when {
              activePanel != PlayerPanel.None -> changePanelFocus(-1)
              // P11-124:三级焦点 控制行 → 进度条 → 动作行(动作行只存在于 B站 版式;无动作行时保持现状)。
              progressFocused && actionRowAvailable() -> {
                // 若此刻正挂着 seek 预览,先落地(与 ↓/OK 语义一致),否则 previewPositionMs 会挡在
                // 动作行的 ←/→ 分支前面(焦点已在动作行却还在 seek)。
                if (previewPositionMs != null) commitPreviewSeek()
                actionFocused = true
                focusedActionIndex = 0
                progressFocused = false
                showControls()
              }
              controlsVisible && !progressFocused && !actionFocused -> progressFocused = true
              else -> Unit
            }
            true
          }
          Key.DirectionDown -> {
            when {
              activePanel != PlayerPanel.None -> changePanelFocus(1)
              // P11-124:动作行 → 进度条。
              actionFocused -> {
                actionFocused = false
                progressFocused = true
                showControls()
              }
              playbackPaused && controlsVisible && progressFocused -> progressFocused = false
              else -> toggleControlsFromRemoteMenu()
            }
            true
          }
          Key.MediaPlayPause -> {
            togglePlayback()
            true
          }
          else -> false
        }
      },
  ) {
    // P11-124(追加):视频画面旋转(仅 B站 控制行「画面旋转」驱动)。
    // **关键约束:SurfaceView 不支持旋转变换**(只支持尺寸/位置变化)——真机实测上一版
    // `Modifier.graphicsLayer { rotationZ }` 对画面完全无效。故旋转态改用 TextureView 承载
    // (TextureView 是普通纹理层,跟随视图自身的变换),0° 时仍用默认 SurfaceView 保播放性能。
    // 旋转交给**视图自己的 View.rotation**(不是 Compose 的 graphicsLayer);90/270 时容器长宽互换
    // (size(maxHeight, maxWidth))—— 尺寸变化两种 surface 都吃,所以容器尺寸逻辑与上一版一致。
    // 只有这一层转:弹幕层 / seek 预览 / 雪碧图 / 控制层都是 Box 的其它子节点,不跟转。
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      // rotatedQuarter 只管「容器尺寸要不要互换 + 要不要 ZOOM」(尺寸变化 SurfaceView 也吃)。
      val rotatedQuarter = videoRotation == 90 || videoRotation == 270
      // 承载方式:**只要转了就得 TextureView**。SurfaceView 对旋转变换是全盘丢弃(不只是 90/270,
      // `rotation = 180f` 同样无效),所以判据不能用 rotatedQuarter ——否则 180° 这一档按下去看不出任何变化。
      // 0° 时仍用默认 SurfaceView,不牺牲默认播放性能。
      val needsTextureSurface = videoRotation != 0
      Box(
        modifier = Modifier
          .align(Alignment.Center)
          .then(
            if (rotatedQuarter) {
              Modifier.size(maxHeight, maxWidth)
            } else {
              Modifier.size(maxWidth, maxHeight)
            },
          ),
      ) {
        // key(needsTextureSurface):SurfaceView ↔ TextureView 不能原地换,承载方式一变就整个重建
        // PlayerView;旧实例经 onRelease 解绑 player,避免两个视图同时攥着同一个 player。
        key(needsTextureSurface) {
          AndroidView(
            factory = { viewContext ->
              val view = if (needsTextureSurface) {
                LayoutInflater.from(viewContext)
                  .inflate(R.layout.view_player_texture, null) as PlayerView
              } else {
                PlayerView(viewContext)
              }
              view.apply {
                useController = false
                keepScreenOn = true
                // 初始值就按旋转态给,不能只写在 update 里:否则首帧会先按 FIT 排一次再跳成 ZOOM。
                resizeMode = if (rotatedQuarter) {
                  AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } else {
                  AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                setShutterBackgroundColor(android.graphics.Color.BLACK)
                this.player = player
              }
            },
            update = { view ->
              view.keepScreenOn = true
              // P11-124(追加):旋转后要「整个画面」铺满,不是缩成中间一条窄带 —— 90/270 时用 ZOOM,
              // 让旋转后的画面盖住整屏(代价:16:9 源转 90° 后只看得到源的中间约 1/3 横条,这是
              // 「铺满」的必然裁切);0/180 仍是 FIT,不裁切、完整显示。
              view.resizeMode = if (rotatedQuarter) {
                AspectRatioFrameLayout.RESIZE_MODE_ZOOM
              } else {
                AspectRatioFrameLayout.RESIZE_MODE_FIT
              }
              // 旋转:视图自己的属性(TextureView 跟得上;SurfaceView 不支持,故旋转态已切 TextureView)。
              view.rotation = videoRotation.toFloat()
              // 旋转态下视图的可视矩形是「转过来的」960×540,而它所在的 Compose 承载盒只有 540×960,
              // ViewGroup 默认 clipChildren=true 会把超出的两侧裁掉(表现为「转了但被切」)。
              // 该承载盒只装这一个视图,关掉它的裁剪无副作用(不转时也不影响)。
              (view.parent as? ViewGroup)?.clipChildren = false
              view.player = player
            },
            onRelease = { view -> view.player = null },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    if (playerLogOverlayEnabled) {
      // 内联诊断：不走 PlayerLogOverlay 子组合，直接放 Box 早子节点。决定性测试——
      // 若 PGC 能看到「正在加载」却看不到这行，说明 PGC 的 PlayerScreen 组合不渲染叠层。
      val debugState = when (val state = playerState) {
        PlayerScreenState.Loading -> "Loading"
        is PlayerScreenState.Failed -> "Failed:${state.message}"
        is PlayerScreenState.Ready -> "Ready"
      }
      Text(
        text = "DEBUG | isPgc=${displayRequest.isPgc} epId=${displayRequest.epId} seasonId=${displayRequest.seasonId} cid=${displayRequest.cid} | state=$debugState | step=${launchStep.ifEmpty { "—" }}",
        color = BiliColors.VideoBlack,
        fontSize = BiliTypography.Body,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
          .align(Alignment.TopStart)
          .background(BiliColors.BiliPink)
          .padding(BiliSpacing.Xs),
      )
    }

    when (val state = playerState) {
      PlayerScreenState.Loading -> PlayerLoadingOverlay(
        isYoutube = displayRequest.isYoutube,
        step = youtubeLoadStep,
      )
      is PlayerScreenState.Failed -> FeedStatusScreen(
        message = stringResource(R.string.player_failed_with_message, state.message),
        actionLabel = stringResource(R.string.action_retry),
        onAction = {
          retryKey += 1L
        },
      )
      is PlayerScreenState.Ready -> {
        PlayerDanmakuLayer(
          // 只下发属于当前 cid 的弹幕：换视频且新 cid 未解析时（displayRequest.cid=0），
          // 内存里上一支视频的 entries 不能漏到新画面上。
          entries = if (danmakuLoadedCid == displayRequest.cid) danmakuEntries else emptyList(),
          settings = danmakuSettings,
          positionState = playbackPositionState,
          syncToken = danmakuSyncToken,
          isPlaying = playerActuallyPlaying && previewPositionMs == null && !completionReported,
          playbackSpeed = playbackSpeed,
          modifier = Modifier.fillMaxSize(),
        )
        PlayerOverlay(
          request = displayRequest,
          info = state.info,
          actualQuality = actualQuality,
          // P11-119:当前音轨 = 已选(preferredAudioTrackId)→ 否则服务器声明默认轨 → 否则第一条。
          currentAudioTrackId = activeRequest.preferredAudioTrackId
            ?: state.info.availableAudioTracks.firstOrNull { it.isDefault }?.id
            ?: state.info.availableAudioTracks.firstOrNull()?.id,
          // P11-120:当前字幕轨(null=关闭)——Main 面板字幕项显示 + 字幕面板打勾。
          currentSubtitleTrackId = selectedSubtitleTrackId,
          metadata = metadata,
          sidePanelVideos = sidePanelVideos,
          sidePanelLoading = sidePanelLoading,
          upVideoOrder = upVideoOrder,
          upFollowed = upFollowed,
          upFollowLoading = upFollowLoading,
          playbackPaused = playbackPaused,
          showPauseIndicator = showPauseIndicator,
          seekPreviewSpritesEnabled = seekPreviewSpritesEnabled,
          videoshotData = videoshotData,
          videoshotSprites = videoshotSprites,
          currentCodecText = currentCodecText,
          showUnfollowConfirm = showUnfollowConfirm,
          unfollowConfirmFocusedConfirm = unfollowConfirmFocusedConfirm,
          controlsVisible = controlsVisible,
          focusedControl = focusedControl,
          // P11-124:控制行项集/顺序按源分——YouTube 仍走 entries 过滤(一项不多、一项不少),
          // B站 走官方版式的显式顺序 BiliPlayerControls(倍速文案 → 裸图标… → 画质值按钮 → 设置)。
          availableControls = currentControls(),
          progressFocused = progressFocused,
          // P11-124:顶部动作行(点赞/收藏/投币/稍后再看/评论),仅 B站 版式有;YouTube 传空。
          actionControls = if (alignedBiliLayout()) biliActionControls() else emptyList(),
          focusedActionIndex = focusedActionIndex,
          actionFocused = actionFocused,
          // P11-124(追加):旋转角 / 播放序列状态 —— B站 控制行两枚图标的状态着色与播报文案。
          videoRotation = videoRotation,
          singleVideoLoop = singleVideoLoop,
          activePanel = activePanel,
          focusedPanelIndex = focusedPanelIndex,
          playbackSpeed = playbackSpeed,
          danmakuSettings = danmakuSettings,
          positionState = playbackPositionState,
          durationState = playbackDurationState,
          bufferedPercentageState = playbackBufferedPercentageState,
          airJumpSegments = airJumpSegments,
          previewPositionMs = previewPositionMs,
          showClock = showClock,
          clockText = clockText,
          showMiniProgressBar = showMiniProgressBar,
          likeCount = likeCount,
          liked = liked,
          coinCount = coinCount,
          coined = coined,
          favCount = favCount,
          faved = faved,
          favFolders = favFolders,
          favLoading = favLoading,
          favSelectedIds = favSelectedIds,
          showCoinDialog = showCoinDialog,
          coinDialogFocusedIndex = coinDialogFocusedIndex,
        )
        // P11-95(09-13 黑屏复盘):Ready 只代表 prepare 完成,不代表已出画面——续播起播撞 SABR 慢首包
        // (实测 bootstrap 可拖 16-20s)时 ExoPlayer 停在 BUFFERING 等数据,而转圈提示只绑 Loading 态,
        // 此阶段界面无任何表示:提示消失+黑屏,用户误以为"已结束"。首帧渲染(onRenderedFirstFrame
        // → frameRendered=true)前持续显示缓冲提示;纯音频(videoTracks 空)不显示,避免永远转圈。
        if (!frameRendered && state.info.videoTracks.isNotEmpty()) {
          PlayerLoadingOverlay(
            isYoutube = displayRequest.isYoutube,
            step = null,
            textOverride = stringResource(R.string.player_buffering),
          )
        }
      }
    }
    if (showClock && playerState !is PlayerScreenState.Ready) {
      ClockOverlay(
        clockText = clockText,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(
            top = BiliSizing.ClockOverlayTopPadding,
            end = BiliSizing.ClockOverlayEndPadding,
          ),
        )
    }
    if (playerLogOverlayEnabled) {
      PlayerLogOverlay(
        playerState = playerState,
        launchStep = launchStep,
        request = displayRequest,
      )
    }
  }
}

@Composable
private fun BoxScope.PlayerLogOverlay(
  playerState: PlayerScreenState,
  launchStep: String,
  request: PlaybackRequest,
) {
  var lines by remember { mutableStateOf<List<String>>(emptyList()) }
  var liveLogBytes by remember { mutableStateOf(0L) }
  val listState = rememberLazyListState()
  LaunchedEffect(Unit) {
    while (isActive) {
      lines = LogCatcherUtil.readLiveLogTailLines(40)
      liveLogBytes = LogCatcherUtil.liveLogFile?.length() ?: 0L
      delay(1000L)
    }
  }
  LaunchedEffect(lines.size) {
    if (lines.isNotEmpty()) {
      listState.scrollToItem((lines.lastIndex).coerceAtLeast(0))
    }
  }
  val stateText = when (playerState) {
    PlayerScreenState.Loading -> "Loading"
    is PlayerScreenState.Failed -> "Failed: ${playerState.message}"
    is PlayerScreenState.Ready -> "Ready"
  }
  val liveLogText = if (liveLogBytes > 0L) LogCatcherUtil.formatFileSize(liveLogBytes) else "无"
  Box(
    modifier = Modifier
      .align(Alignment.TopStart)
      .fillMaxWidth()
      .fillMaxHeight(0.7f)
      .background(Color(0xE6333333))
      .border(width = 2.dp, color = BiliColors.BiliPink)
      .padding(BiliSpacing.Sm),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Text(
        text = "● 叠层工作中",
        color = BiliColors.BiliPink,
        fontSize = BiliTypography.BodySmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "请求: isPgc=${request.isPgc} epId=${request.epId} seasonId=${request.seasonId} cid=${request.cid} bvid=${request.bvid}",
        color = BiliColors.TextSecondary,
        fontSize = BiliTypography.CardMeta,
        fontFamily = FontFamily.Monospace,
      )
      Text(
        text = "状态: $stateText",
        color = if (playerState is PlayerScreenState.Failed) BiliColors.BiliPink else BiliColors.AirJumpGreen,
        fontSize = BiliTypography.CardMeta,
        fontFamily = FontFamily.Monospace,
      )
      Text(
        text = "步骤: ${launchStep.ifEmpty { "（未开始）" }}",
        color = BiliColors.AirJumpGreen,
        fontSize = BiliTypography.CardMeta,
        fontFamily = FontFamily.Monospace,
      )
      Text(
        text = "实时日志 (live: $liveLogText):",
        color = BiliColors.TextTertiary,
        fontSize = BiliTypography.CardMeta,
        fontFamily = FontFamily.Monospace,
      )
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
      ) {
        if (lines.isEmpty()) {
          item {
            Text(
              text = "（暂无日志输出）",
              color = BiliColors.TextTertiary,
              fontSize = BiliTypography.CardMeta,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
        items(lines.size) { index ->
          val line = lines[index]
          val color = when {
            line.contains(" E ", ignoreCase = true) ||
              line.contains("ERROR", ignoreCase = true) ||
              line.contains("FATAL", ignoreCase = true) ||
              line.contains("Exception", ignoreCase = true) -> BiliColors.BiliPink
            line.contains(" W ", ignoreCase = true) ||
              line.contains("WARN", ignoreCase = true) -> BiliColors.AirJumpGreen
            line.contains(" D ", ignoreCase = true) ||
              line.contains("DEBUG", ignoreCase = true) -> BiliColors.TextTertiary
            else -> BiliColors.TextSecondary
          }
          Text(
            text = line,
            color = color,
            fontSize = BiliTypography.CardMeta,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }
  }
}

@Composable
private fun PlayerLoadingOverlay(isYoutube: Boolean, step: YoutubeLoadStep?, textOverride: String? = null) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(BiliSpacing.Lg),
    ) {
      CircularProgressIndicator(color = BiliColors.BiliPink)
      Text(
        // YouTube 且 resolver 已 emit 当前步骤时显示阶段文字(随加载进度切换);
        // 否则(早期 metadata 拉取 / B站)回退静态"正在加载播放地址..."。
        // textOverride:非加载阶段复用此转圈的场景(如 Ready 态等首帧)指定固定文案。
        text = textOverride ?: if (isYoutube && step != null) step.label else stringResource(R.string.player_loading),
        color = BiliColors.TextPrimary,
        fontSize = BiliTypography.Body,
      )
    }
  }
}

internal fun buildDashMediaItem(info: PlaybackInfo, cdnPreference: PlaybackCdnPreference): MediaItem {
  // alpha.88:RELOAD 闭环兜底——非空时直接用远程 DASH manifest URL(NewPipe dashMpdUrl)喂 DashMediaSource,
  // ExoPlayer 拉远程 MPD + 分段,跳过合成 data: MPD。对齐 LibreTube SABR 崩后落 streams.dash。
  val uri = info.remoteDashManifestUrl ?: buildDashManifest(info, cdnPreference)
  return MediaItem.Builder()
    .setUri(uri)
    .setMimeType(MimeTypes.APPLICATION_MPD)
    .build()
}

/**
 * alpha.34:给 `sabr://` baseUrl 追加 `&startMs=<ms>` 续播点(无则原样返回)。
 * 由 Mobile/TV 播放器在 startPositionMs>0 且源是 SABR 时调用,把续播点透传进
 * [com.kirin.mt.core.youtube.sabr.SabrStreamingDataSource.startMs],让首段请求按
 * playerTimeMs=startMs 从续播点发段——绕开对不可 seek 的 SABR 源调 ExoPlayer.seekTo
 * (会取消 fetch 重开 DataSource,init 喂两遍致 MatroskaExtractor "Multiple Segment
 * elements not supported" 崩)。已带 startMs 的 URL 先剥再加(支持反复切换)。
 */
internal fun appendSabrStartMs(baseUrl: String, startMs: Long): String {
  if (startMs <= 0L || !baseUrl.startsWith("sabr://")) return baseUrl
  val stripped = if (baseUrl.contains("startMs=")) {
    baseUrl.replace(Regex("""[?&]startMs=\d+"""), "")
  } else baseUrl
  val sep = if (stripped.contains('?')) '&' else '?'
  return "$stripped${sep}startMs=$startMs"
}

/** alpha.34:源是否走 SABR progressive 路径(sabr:// scheme → 不可 seek,seekTo 会崩)。
 *  alpha.59(Phase 2 DASH):SABR 已走合成 DASH(SegmentTemplate,可原生 seek),故排除 [isSabrDash]——
 *  仅旧 progressive 兜底(sabr:// 无 seg/init)才算 progressive。
 *  alpha.64(单流移植):SABR 走自定义 [SabrMediaSource](可原生 seek),亦排除 [isSabrSingle]。 */
internal fun PlaybackInfo.isSabrProgressive(): Boolean =
  videoTracks.firstOrNull()?.baseUrl?.startsWith("sabr://") == true && !isSabrDash() && !isSabrSingle()

/** alpha.59(Phase 2 DASH):源是否走 SABR 合成 DASH 路径(sabr:// scheme + isSabrDash 标记 → SegmentTemplate MPD)。
 *  alpha.64:此路径退役(改走 [isSabrSingle]),保留死代码待删。 */
internal fun PlaybackInfo.isSabrDash(): Boolean =
  videoTracks.firstOrNull()?.isSabrDash == true

/** alpha.64(单流移植):源是否走 SABR 单流自定义 [SabrMediaSource](sabr:// scheme + isSabrSingle 标记)。
 *  A/V 两 ChunkSampleStream 共享一个 SabrMediaFetcher(单流 POST,修 60s 断崖 + A/V 同步 + 后台音频)。 */
internal fun PlaybackInfo.isSabrSingle(): Boolean =
  videoTracks.firstOrNull()?.isSabrSingle == true

/** alpha.90:HLS 兜底——远程 HLS manifest 非空(visionOS /player 的 hls_variant)→ 走 [HlsMediaSource] 分支。
 *  优先级高于 DashMediaSource(alpha.88 dashMpdUrl 恒空,HLS 是实际生效的兜底)。 */
internal fun PlaybackInfo.isHlsManifest(): Boolean =
  remoteHlsManifestUrl != null

/** alpha.90:远程 manifest(DASH 或 HLS)非空——manifest 自带 A/V 轨,PlaybackInfo 的 audioTracks 可为空,
 *  播放器空轨守卫须据此放行(否则 audioTracks 空 + dummy 轨非 progressive 被误判 empty tracks)。 */
internal fun PlaybackInfo.hasRemoteManifest(): Boolean =
  remoteDashManifestUrl != null || remoteHlsManifestUrl != null

/**
 * alpha.62:SABR 合成 DASH 的 MPD 段时长(ms)。video 服务端实际段可变(~3067-5934,均值 ~4360),
 * 取 4300(< 均值,偏保守:playerTimeMs 略低会让服务端重发边界段[无害]而非跳段[有害])。作用:
 * ① Media3 DASH 时间线(seek 映射/period 总时长/EOS 检测)贴近实际;② [SabrDashDataSource] alpha.62
 * 非顺序请求(seek)重置累计用的 MPD 近似值准确。真正的 playerTimeMs 已改由每段实际 MediaHeader.durationMs
 * 累加得出(见 [SabrDashDataSource]/[SabrStreamRegistry.Entry] alpha.62)。audio 服务端固定 ~10000,不变。
 */
internal const val SabrDashSegmentDurationMsVideo = 4_300L
internal const val SabrDashSegmentDurationMsAudio = 10_000L


internal fun buildDashManifest(info: PlaybackInfo, cdnPreference: PlaybackCdnPreference): String {
  // alpha.9X:对齐 LibreTube——视频轨按 mimeType(容器)分组到独立 <AdaptationSet>(H264 MP4 / VP9 WebM 分开)。
  // 否则混合容器塞同一 AdaptationSet 时,ExoPlayer 用单一 extractor(按 AdaptationSet mimeType 选)解析
  // 错容器的 init 段 → FragmentedMp4Extractor/MatroskaExtractor 解析失败 → InitializationChunk EOFException。
  // LibreTube DashHelper 按 stream.mimeType 分组建 AdaptationSet,故 H264/VP9 各得正确 extractor。
  val videoGroups = info.videoTracks.groupBy { it.mimeType.ifBlank { "video/mp4" } }
  val videoAdaptationSets = videoGroups.entries.mapIndexed { index, (mimeType, tracks) ->
    val reps = tracks.joinToString(separator = "\n") { track ->
      track.toRepresentation(adaptationSetId = index.toString(), contentType = "video", cdnPreference = cdnPreference)
    }
    """<AdaptationSet id="$index" contentType="video" mimeType="$mimeType" segmentAlignment="true">
      $reps
    </AdaptationSet>"""
  }.joinToString(separator = "\n")
  val audioAdaptationSetId = videoGroups.size
  val audioRepresentations = info.audioTracks.joinToString(separator = "\n") { track ->
    track.toRepresentation(adaptationSetId = audioAdaptationSetId.toString(), contentType = "audio", cdnPreference = cdnPreference)
  }
  val durationSeconds = (info.durationMs / 1000L).coerceAtLeast(1L)
  // alpha.59(Phase 2 DASH):SABR 用 SegmentTemplate(逐段拉),需 live profile;PGC SegmentBase 用 on-demand。
  val profiles = if (info.isSabrDash()) "urn:mpeg:dash:profile:isoff-live:2011" else "urn:mpeg:dash:profile:isoff-on-demand:2011"
  return """
    <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT${durationSeconds}S" minBufferTime="PT1.5S" profiles="$profiles">
      <Period duration="PT${durationSeconds}S">
        $videoAdaptationSets
        <AdaptationSet id="$audioAdaptationSetId" contentType="audio" mimeType="${info.audioTracks.firstOrNull()?.mimeType.orEmpty().ifBlank { "audio/mp4" }}" segmentAlignment="true">
          $audioRepresentations
        </AdaptationSet>
      </Period>
    </MPD>
  """.trimIndent()
    .toByteArray(Charsets.UTF_8)
    .let { bytes -> "data:application/dash+xml;base64,${android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)}" }
}

internal fun PlaybackTrack.toRepresentation(
  adaptationSetId: String,
  contentType: String,
  cdnPreference: PlaybackCdnPreference,
): String {
  val dimensions = if (contentType == "video") {
    """ width="$width" height="$height""""
  } else {
    ""
  }
  // alpha.59(Phase 2 DASH):SABR 轨用 SegmentTemplate——每段一个 sabr:// seg/init URL,SabrDashDataSource
  // 逐段拉(播到才拉下一段,不 burst → 跨 60s 上限)。段时长取服务端实际段的安全上界(video ~5740-5840 →
  // 6000;audio ~10000 → 10000),避免 MPD 时长 < 实际段导致服务端重发上一段。
  if (isSabrDash) {
    val dur = if (contentType == "video") SabrDashSegmentDurationMsVideo else SabrDashSegmentDurationMsAudio
    val initUrl = "$baseUrl&init=1"
    val mediaUrl = "$baseUrl&seg=\$Number\$&dur=$dur"
    return """
      <Representation id="${adaptationSetId}_$id" bandwidth="$bandwidth" codecs="${codecs.escapeXml()}"$dimensions>
        <SegmentTemplate timescale="1000" duration="$dur" startNumber="1"
          initialization="${initUrl.escapeXml()}"
          media="${mediaUrl.escapeXml()}"/>
      </Representation>
    """.trimIndent()
  }
  val primaryUrl = CdnRewriter.rewrite(baseUrl, cdnPreference)
  val fallbackUrls = backupUrls
    .asSequence()
    .map { CdnRewriter.rewrite(it, cdnPreference) }
    .filter { it != primaryUrl }
    .distinct()
    .toList()
  val baseUrlElements = (listOf(primaryUrl) + fallbackUrls)
    .joinToString(separator = "\n      ") { url ->
      "<BaseURL>${url.escapeXml()}</BaseURL>"
    }
  // progressive 直链（segmentBase == null，如 YouTube）不走 MPD；此处防御性省略 SegmentBase 段。
  val segmentBaseElement = segmentBase?.let {
    """
      <SegmentBase indexRange="${it.indexRange.escapeXml()}">
        <Initialization range="${it.initializationRange.escapeXml()}" />
      </SegmentBase>
    """.trimIndent()
  } ?: ""
  return """
    <Representation id="${adaptationSetId}_$id" bandwidth="$bandwidth" codecs="${codecs.escapeXml()}"$dimensions>
      $baseUrlElements
      $segmentBaseElement
    </Representation>
  """.trimIndent()
}

private fun String.escapeXml(): String {
  return replace("&", "&amp;")
    .replace("\"", "&quot;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
}

private fun stepFloat(current: Float, values: List<Float>, delta: Int): Float {
  val index = values.indexOf(current).takeIf { it >= 0 } ?: values.indexOfFirst { it >= current }.takeIf { it >= 0 } ?: 0
  return values[(index + delta).coerceIn(0, values.lastIndex)]
}

private fun stepInt(current: Int, values: List<Int>, delta: Int): Int {
  val index = values.indexOf(current).takeIf { it >= 0 } ?: values.indexOfFirst { it >= current }.takeIf { it >= 0 } ?: 0
  return values[(index + delta).coerceIn(0, values.lastIndex)]
}

private fun VideoSummary.toPlaybackRequest(): PlaybackRequest {
  val advanceToNextEpisode = shouldAdvanceToNextHistoryEpisode()
  return PlaybackRequest(
    bvid = bvid,
    cid = cid,
    title = title,
    startPositionMs = progress
      .takeIf { progress -> progress > 0 && !isWatchCompleted() && !advanceToNextEpisode }
      ?.times(1000L) ?: 0L,
    ownerName = ownerName,
    ownerFace = ownerFace,
    ownerMid = ownerMid,
    viewCount = view,
    danmakuCount = danmaku,
    pubdate = pubdate,
    historyPage = historyPage,
    advanceToNextHistoryEpisode = advanceToNextEpisode,
    source = source,
    channelId = channelId,
  )
}

private fun PlaybackRequest.withNextHistoryEpisodeIfNeeded(
  metadata: PlaybackVideoMetadata?,
): PlaybackRequest {
  if (!advanceToNextHistoryEpisode || metadata == null) return this
  val currentIndex = metadata.pages.indexOfFirst { episode ->
    (historyPage > 0 && episode.page == historyPage) || (cid > 0L && episode.cid == cid)
  }
  val nextEpisode = metadata.pages.getOrNull(currentIndex + 1) ?: return this
  return copy(
    cid = nextEpisode.cid,
    epId = nextEpisode.epId,
    startPositionMs = 0L,
    forceStartPosition = true,
    historyPage = nextEpisode.page,
    advanceToNextHistoryEpisode = false,
  )
}

private fun PlaybackRequest.canUseLatestSavedProgress(): Boolean {
  return bvid.isNotBlank() && preferredQualityId == null && !forceStartPosition
}

private fun PlaybackVideoMetadata?.hasEpisodeCid(cid: Long): Boolean {
  if (cid <= 0L) return false
  val pages = this?.pages.orEmpty()
  return pages.isEmpty() || pages.any { episode -> episode.cid == cid }
}

/** TVBox(影视库)合成元数据:分P=当前线路分集(选集面板/自动连播数据源);无线路/无分集为 null。 */
internal fun tvboxSyntheticMetadata(request: PlaybackRequest): PlaybackVideoMetadata? {
  val line = request.tvboxCurrentLine ?: return null
  if (line.episodes.isEmpty()) return null
  return PlaybackVideoMetadata(
    aid = 0L,
    bvid = request.bvid,
    cid = 0L,
    title = request.title,
    ownerName = request.ownerName,
    ownerFace = "",
    ownerMid = 0L,
    viewCount = 0,
    danmakuCount = 0,
    pubdate = 0L,
    pages = line.episodes.mapIndexed { index, episode ->
      PlaybackEpisode(cid = 0L, page = index, title = episode.title, durationSeconds = 0)
    },
  )
}

internal fun PlaybackRequest.withResolvedMetadata(
  metadata: PlaybackVideoMetadata?,
  cid: Long,
): PlaybackRequest {
  return copy(
    cid = cid,
    aid = aid.takeIf { it > 0L } ?: metadata?.aid ?: 0L,
    title = title.ifBlank { metadata?.title.orEmpty() },
    ownerName = ownerName.ifBlank { metadata?.ownerName.orEmpty() },
    ownerFace = ownerFace.ifBlank { metadata?.ownerFace.orEmpty() },
    ownerMid = ownerMid.takeIf { it > 0L } ?: metadata?.ownerMid ?: 0L,
    viewCount = viewCount.takeIf { it > 0 } ?: metadata?.viewCount ?: 0,
    danmakuCount = danmakuCount.takeIf { it > 0 } ?: metadata?.danmakuCount ?: 0,
    pubdate = pubdate.takeIf { it > 0L } ?: metadata?.pubdate ?: 0L,
    // PGC 季类型回填:番剧历史续播入口 subType=0,季 metadata(season.type)补上,heartbeat sub_type 用。
    subType = subType.takeIf { it > 0 } ?: metadata?.seasonSubType ?: 0,
  )
}

private fun PlaybackTrack.codecLabel(): String {
  return codecs.codecLabelFromCodecs().orEmpty()
}

private fun String.codecLabelFromCodecs(): String? {
  return when {
    contains("av01", ignoreCase = true) -> "AV1"
    contains("hev", ignoreCase = true) || contains("hvc", ignoreCase = true) -> "H.265"
    contains("avc", ignoreCase = true) -> "H.264"
    else -> null
  }
}

private tailrec fun Context.findActivity(): Activity? {
  return when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
}

@Suppress("DEPRECATION")
private fun Context.createPlayerWakeLock(): PowerManager.WakeLock? {
  val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return null
  return powerManager.newWakeLock(
    PowerManager.SCREEN_BRIGHT_WAKE_LOCK,
    "BiliMT:PlayerScreen",
  ).apply {
    setReferenceCounted(false)
  }
}

private sealed interface PlayerScreenState {
  data object Loading : PlayerScreenState
  data class Ready(val info: PlaybackInfo) : PlayerScreenState
  data class Failed(val message: String) : PlayerScreenState
}

private const val SeekStepMs = 10_000L

private const val ExitConfirmWindowMs = 3_000L
private const val CompletedProgressSeconds = -1
private const val CompletionActionDelayMs = 3_000L
private const val PlayerWakeLockTimeoutMs = 10 * 60 * 1000L
private const val AirJumpWarningLeadMs = 3_500L
private const val AirJumpCompletionToastSuppressMs = 1_500L
private const val AirJumpRewindResetThresholdMs = 2_000L
private const val AirJumpRewindResetLeadMs = 1_000L
private const val PlayerDanmakuLogTag = "BiliMT:Danmaku"
private const val PlayerPlaybackLogTag = "BiliMT:Player"
/** BUFFERING 且进度不前进超过此阈值判定为 stall,触发自动重载续播。 */
private const val StallThresholdMs = 8_000L

/**
 * P11-305:慢滴让路 —— stall 判死时若 SABR 有在途视频段、且估算剩余时间不超过此值,先不重载。
 * 依据(docs §70):历史 319 份日志里,stall 时正有 ≥8s 视频段在 open 的 7 次,该段全部在 stall 后
 * 2~9s 落地;整场重载本身要 10~22s 黑屏。
 */
private const val StallDripDeferMaxEtaMs = 10_000L

/** P11-305:慢滴让路的**总时长上限** —— 超过它无论 ETA 如何都照常重载,防止无限等待。 */
private const val StallDripDeferMaxMs = 12_000L

/**
 * P11-203:seek 之后的 stall 判死宽限(ms)——期内位置冻结改用起播阈值([StartupStallThresholdMs]),
 * 不按「已出帧」的 [StallThresholdMs] 算。
 *
 * 依据(真机 `logs_live_20261006_164353`,dev.r2146):SABR 单流源走原生 `player.seekTo`(见 [routeSeek]),
 * seek 后**位置停在目标点不动**、服务端要从新位置重发段 —— 而那笔段在 4K 档实测往返 **7208ms**
 * (39.3MB),看门狗在 16:22:11.76 开枪,而数据 16:22:10.07 就落地了,**只差 1.7 秒** ⇒ 一次正常 seek
 * 被判成挂死、整场重载(重载本身要 10~22s 黑屏)。
 *
 * 与 P11-122(慢起播攒满计时器、首帧一到立刻开枪)同源:都是「位置冻结」这条判据在**合法的重新缓冲
 * 期**里被当成挂死。取 15s:4K 单笔往返 7.2~7.4s + 解析/交接,留一倍余量;而真挂死仍会被 15s 兜住
 * (比完全不判死只慢 7s)。**只覆盖 seek**,不覆盖换档(换档宽限按 §39.6 的结论另行观察)。
 */
private const val SeekStallGraceMs = 15_000L

/**
 * P11-178:当前**正在播**的视频轨高度(0=未知)。stall 重载的跨重载冷却据此选目标档——
 * 「饿死瞬间的档」才是那堵墙,而不是「本场爬过的最高档」(`logs_live_20260923_233549`:爬到过 2160p、
 * 漏光在 1440p,旧口径冷却 2160p 当场空操作)。见 [SabrAbrMemory.onStallReloadWithReachedHeight]。
 *
 * ── P11-305(2026-11-01 TV 真机 `logs_live_20261101_205931.log`):旧实现取错了轨 ──────────────
 * 旧实现返回视频组里**第一个 isTrackSelected** 的格式。SABR 自适应组把整条梯子都标成 selected
 * (`tracks changed … selected=[2:0:298, 2:0:160, …, 2:0:315]`),第一个恒为 298/720p ⇒ 饿死档
 * 永远记成 720p < [SabrAbrMemory.STALL_REACHED_MIN_HEIGHT],目标回退到 `reachedHeight`(本场 2160p),
 * **真正饿死的 1440p 一格冷却都没有** ⇒ 重载后立刻爬回同一堵墙。本日志四次 stall 全部
 * `starved=720p`,而 ABR 实际在 1080p/1440p(`sel=3`/`sel=1`)。
 * 改用 `player.videoFormat`(视频渲染器当前实际在解的格式,稳态探针的 `vfmt=1440p/308` 即它)。
 */
private fun selectedVideoHeight(player: ExoPlayer): Int {
  player.videoFormat?.height?.takeIf { it > 0 }?.let { return it }
  val video = player.currentTracks.groups.firstOrNull { it.type == C.TRACK_TYPE_VIDEO } ?: return 0
  for (i in 0 until video.length) {
    if (video.isTrackSelected(i)) return video.getTrackFormat(i).height
  }
  return 0
}

/**
 * P11-95(09-13 黑屏复盘):起播阶段(首帧未渲染)的 stall 判定阈值。续播起播要先拉 SABR bootstrap
 * (1.67MB 恒定包)再二次请求目标段,服务端偶发慢首包实测 20.5s/16.4s(09-13,rr5 节点),8s 看门狗在
 * 数据到达前杀轮 → auto-retry 循环黑屏 ~50s。放宽到 25s 让最慢实测首包(+渲染 ~3s)能活着落地;
 * 超过 25s 才判死,且判死时 stall 分支会 evict SABR 会话换新会话重试(新会话首包实测 2s)。
 * 仅未出首帧阶段生效;出帧后的播放中 stall 仍用 [StallThresholdMs]。
 */
private const val StartupStallThresholdMs = 25_000L
/**
 * 2026-09-01 视频冻结看门狗阈值:BUFFERING 挂死但**位置仍在前进**(音频驱动时钟)超过此值 → 视频渲染器
 * 层挂死(升档跨 codec 换解码器卡在 codec 强制回收,MTK 盒子实测 ~5.5s/次、可连撞),位置基看门狗对此
 * 结构性失明(每次轮询位置都变、基线被重置)。阈值必须让过合法解码器重建最坏情形(codec 回收 5.5s +
 * 首帧 1-2s ≈ 8s)——8s 会正好打在恢复窗口里(00:31 真机:vp9 就位后 ~3s 内本应出画面);12s 只兜
 * 不自愈的真挂死,把「卡到用户手动退出」变成「卡 ~12s 自动重载」。
 */
private const val VideoFreezeThresholdMs = 12_000L
/**
 * 2026-09-01 黑屏画质熔断高度:READY 态音频前进但零帧渲染、2 次重载后仍黑时,起始档压到此高度重试。
 * 00:31 对照中 avc 1080p(299/303)可出画、零帧只发生在 1440p VP9;720p/1080p 双 codec 可用。
 */
private const val BlackFrameHeightCap = 1080
/** 单次播放会话内 stall 自动重试上限,超过则交用户手动重试,避免死循环刷 CDN。 */
private const val MaxStallAutoRetry = 2
// P11-99c:onPlayerError 重试独立预算——降级链 SABR→DASH→HLS 三级各需一击(09-15 真机:SABR 2000
// + DASH 2001 网络抖动 + DASH 403,共享 2 次预算在 HLS 降级前烧完)。
private const val MaxErrorAutoRetry = 3
/** P11-85 SABR 深度重试续播点前推量:覆盖一个视频段(~5-6s)并换段对齐,重置服务端段锚点。 */
private const val SabrDeepRetryNudgeMs = 10_000L
// P11-126:起播整体超时已按源/交付档取值,见 com.kirin.mt.core.youtube.YoutubeLaunchBudget
// (B站/影视库/IPTV/红果 30s、YouTube SABR/DASH 45s、YouTube WEB-SABR 优先 90s)。
// 原来的 `LaunchTimeoutMs = 30_000L` 单一常量已删 —— WEB-SABR 优先链的固定开销就有 ~21-28s,
// 30s 必然超时(真机 09-19:整条 launch 被取消,连已建好的兜底会话也一起丢弃,用户黑屏 ~99s)。

/** P11-96 起播探针间隔:未出首帧期间的「为什么还没播」快照周期。3s 足够看清卡死形态,不刷屏。 */
private const val StartupProbeIntervalMs = 3_000L

/**
 * P11-259 稳态探针间隔(诊断,取证后删)。取 5s = 与 DASH 分片节拍同量级:真机那场解码器每 ~5.1s
 * 拆建一次,5s 一行才能把「换 codec 前后 rendered 帧计数是否停住」逐轮对上;更长会漏掉单轮。
 */
private const val SteadyProbeIntervalMs = 5_000L

private fun playbackStateName(state: Int): String = when (state) {
  Player.STATE_IDLE -> "IDLE"
  Player.STATE_BUFFERING -> "BUFFERING"
  Player.STATE_READY -> "READY"
  Player.STATE_ENDED -> "ENDED"
  else -> "UNKNOWN($state)"
}

/** P11-96 起播探针用:播放抑制原因名(UNsuitable audio route/focus loss 等会让 BUFFERING 永不转 READY)。 */
private fun suppressionReasonName(reason: Int): String = when (reason) {
  Player.PLAYBACK_SUPPRESSION_REASON_NONE -> "NONE"
  Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS -> "AUDIO_FOCUS_LOSS"
  else -> "OTHER($reason)"
}

private val DanmakuOpacityOptions = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)
private val DanmakuFontSizeOptions = listOf(16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36)
private val DanmakuAreaOptions = listOf(0.25f, 0.5f, 0.75f, 1.0f)
private val DanmakuSpeedOptions = listOf(3, 4, 5, 6, 7)
// 弹幕容量档位 ordinal 循环(标准/宽松/极致/无限),用 stepInt 在 0..3 间循环。
private val DanmakuCapacityOptions = listOf(0, 1, 2, 3)
