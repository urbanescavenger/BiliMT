package com.kirin.mt.ui.shell

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlin.system.exitProcess
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import coil.imageLoader
import com.kirin.mt.R
import com.kirin.mt.core.app.AppActivitySignal
import com.kirin.mt.core.auth.AuthRepository
import com.kirin.mt.core.cache.AppCacheManager
import com.kirin.mt.core.cache.formatCacheSize
import com.kirin.mt.core.i18n.ChineseTextConverters
import com.kirin.mt.core.network.HongguoAppRepository
import com.kirin.mt.core.network.VideoRepository
import com.kirin.mt.core.network.mergeByPubdate
import com.kirin.mt.core.player.CdnSelector
import com.kirin.mt.core.player.CdnSpeedTester
import com.kirin.mt.core.player.DefaultPlaybackSpeed
import com.kirin.mt.core.player.PlaybackBufferMax
import com.kirin.mt.core.player.CodecCapabilityProbe
import com.kirin.mt.core.player.LastPlayedStore
import com.kirin.mt.core.player.PlaybackCdnPreference
import com.kirin.mt.core.player.PlaybackCodecPreference
import com.kirin.mt.core.player.YoutubeCodecPreference
import com.kirin.mt.core.player.PlaybackRepository
import com.kirin.mt.core.player.PlaybackRequest
import com.kirin.mt.core.player.SpeedTestUiState
import com.kirin.mt.core.youtube.YoutubeContentLocale
import com.kirin.mt.core.player.DanmakuSettingsStore
import com.kirin.mt.core.model.UserSummary
import com.kirin.mt.core.model.VideoSummary
import com.kirin.mt.core.model.HomeSection
import com.kirin.mt.core.model.SourceIptv
import com.kirin.mt.core.model.SourceHongguo
import com.kirin.mt.core.model.SourceTvbox
import com.kirin.mt.core.model.SourceYoutube
import com.kirin.mt.core.settings.AppPerformancePolicy
import com.kirin.mt.core.settings.AppSettings
import com.kirin.mt.core.settings.AppSettingsStore
import com.kirin.mt.core.settings.supportsLiquidGlassCards
import com.kirin.mt.core.storage.SearchHistoryStore
import com.kirin.mt.core.storage.SessionStore
import com.kirin.mt.core.storage.UserSession
import com.kirin.mt.core.update.ApkInstaller
import com.kirin.mt.core.update.UpdateManager
import com.kirin.mt.core.util.FirebaseLogSender
import com.kirin.mt.core.util.LogCatcherUtil
import com.kirin.mt.ui.feed.UserFeedScreen
import com.kirin.mt.ui.focus.GridFocusMemory
import com.kirin.mt.ui.focus.LocalGridFocusMemory
import com.kirin.mt.ui.focus.focusDiag
import com.kirin.mt.ui.feed.UserFeedState
import com.kirin.mt.ui.feed.UserFeedUiState
import com.kirin.mt.ui.home.RecommendScreen
import com.kirin.mt.ui.home.RecommendState
import com.kirin.mt.ui.home.RecommendUiState
import com.kirin.mt.ui.glass.LocalLiquidGlassBackdrop
import com.kirin.mt.ui.i18n.LocalChineseTextConverter
import com.kirin.mt.ui.i18n.localizedContext
import com.kirin.mt.ui.login.TvAccountSettingsDialog
import com.kirin.mt.ui.login.TvQrLoginDialog
import com.kirin.mt.ui.player.PlayerScreen
import com.kirin.mt.ui.player.toPlaybackRequest
import com.kirin.mt.ui.player.toHongguoPlaybackRequest
import com.kirin.mt.ui.search.SearchScreen
import com.kirin.mt.ui.search.SearchUiState
import com.kirin.mt.ui.settings.LocalBiliPerformancePolicy
import com.kirin.mt.ui.settings.SettingsScreen
import com.kirin.mt.ui.space.UpSpaceRequest
import com.kirin.mt.ui.space.UpSpaceScreen
import com.kirin.mt.ui.space.UpSpaceUiState
import com.kirin.mt.core.youtube.YoutubeParsers
import com.kirin.mt.ui.space.YoutubeChannelRequest
import com.kirin.mt.ui.space.YoutubeChannelScreen
import com.kirin.mt.ui.space.YoutubeChannelUiState
import com.kirin.mt.ui.space.YoutubePlaylistDetailScreen
import com.kirin.mt.ui.theme.BiliColors
import com.kirin.mt.ui.theme.BiliFocus
import com.kirin.mt.ui.theme.BiliMotion
import com.kirin.mt.ui.theme.BiliSizing
import com.kirin.mt.ui.theme.BiliSpacing
import com.kirin.mt.ui.theme.BiliTypography
import com.kirin.mt.ui.theme.HomeColorScheme
import com.kirin.mt.ui.theme.HomeThemes
import com.kirin.mt.ui.theme.LocalHomeColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient

private const val PlaybackFocusRestoreRetryCount = 8
// 视频退出后焦点恢复的清理 backstop 帧数。必须 > TvGridRestoreFocusRetryCount(90)
// + TvGridRestoreFocusWaitLayoutFrames(90) = 180,否则会在 TvVideoGrid 恢复 effect
// 「等布局 + 抢焦点」途中提前清掉 playbackFocusRestoreDestination,令 restoreFocusRequestKeyFor
// 变 0 取消恢复 effect → 长视频后慢布局时焦点停在头像。正常路径恢复 effect 自己调
// onRestoreFocusHandled 清 destination,本 backstop 仅作兜底。
private const val PlaybackFocusRestoreCleanupFrameCount = 600
// 视频退出焦点恢复成功后,抑制侧栏可聚焦的保持时长。恢复 effect 成功把焦点拉回视频卡片后,
// Compose 焦点系统在内容从 SaveableStateHolder 还原后还会做一次 ~250~300ms 的「延迟焦点回落」,
// 把焦点落到侧栏第一个可聚焦节点(头像)。若恢复成功立即清 playbackFocusRestoreDestination,
// suppressAccountAutoConfirm 变 false,回落发生时侧栏已可聚焦 → 头像抢焦点。故延迟 ~400ms 再清,
// 让侧栏在回落窗口内保持不可聚焦,回落无处可落只能留在视频卡片。
private const val PlaybackFocusRestoreSuppressHoldMs = 400L
private const val ExitConfirmWindowMs = 3_000L
private const val FocusLogTag = "BiliMT:Focus"
private const val PreloadLogTag = "BiliMT:Preload"

private fun isConstrainedTvUiDevice(): Boolean {
  val buildValues = listOf(
    Build.HARDWARE,
    Build.BOARD,
    Build.DEVICE,
    Build.PRODUCT,
    Build.MODEL,
    Build.MANUFACTURER,
    buildStringField("SOC_MODEL"),
    buildStringField("SOC_MANUFACTURER"),
  )
  val normalizedValues = buildValues.map { value -> value.orEmpty().lowercase(Locale.ROOT) }
  return normalizedValues.any { value -> value.contains("mt9655") } ||
    (normalizedValues.any { value -> value.contains("xiaomi") } &&
      normalizedValues.any { value -> value.contains("mitv-mffu1") })
}

private fun buildStringField(name: String): String {
  return runCatching {
    Build::class.java.getField(name).get(null) as? String
  }.getOrDefault("").orEmpty()
}

@Composable
fun BiliTvApp(
  videoRepository: VideoRepository,
  liveRepository: com.kirin.mt.core.network.LiveRepository,
  playbackRepository: PlaybackRepository,
  danmakuSettingsStore: DanmakuSettingsStore,
  liveQualityPreferenceStore: com.kirin.mt.core.player.LiveQualityPreferenceStore,
  playbackHttpClient: OkHttpClient,
  codecCapabilityProbe: CodecCapabilityProbe,
  cdnSelector: CdnSelector,
  authRepository: AuthRepository,
  appSettingsStore: AppSettingsStore,
  appCacheManager: AppCacheManager,
  searchHistoryStore: SearchHistoryStore,
  sessionStore: SessionStore,
  youtubeChannelStore: com.kirin.mt.core.youtube.YoutubeChannelStore,
  youtubeAccountStore: com.kirin.mt.core.youtube.YoutubeAccountStore,
  youtubeHistoryStore: com.kirin.mt.core.youtube.YoutubeHistoryStore,
  hongguoHistoryStore: com.kirin.mt.core.storage.HongguoHistoryStore,
  youtubeRepository: com.kirin.mt.core.youtube.YoutubeRepository,
  updateManager: UpdateManager,
  apkInstaller: ApkInstaller,
  webdavConfigStore: com.kirin.mt.core.webdav.WebDavConfigStore,
  webdavBackupService: com.kirin.mt.core.webdav.WebDavBackupService,
  iptvRepository: com.kirin.mt.core.network.IptvRepository,
  iptvProbeStore: com.kirin.mt.core.player.IptvSourceProbeStore,
  tvboxRepository: com.kirin.mt.core.network.TvboxRepository,
) {
  val settings by appSettingsStore.settings.collectAsState(initial = AppSettings())
  val youtubeChannels by youtubeChannelStore.channels.collectAsState(initial = emptyList())
  val youtubeAccount by youtubeAccountStore.account.collectAsState(
    initial = com.kirin.mt.core.youtube.YoutubeAccount(),
  )
  val webDavConfig by webdavConfigStore.config.collectAsState(initial = com.kirin.mt.core.webdav.WebDavConfig())
  val updateState by updateManager.state.collectAsState()
  val context = LocalContext.current
  val localizedContext = remember(context, settings.chineseTextVariant) {
    context.localizedContext(settings.chineseTextVariant)
  }
  val textConverter = remember(settings.chineseTextVariant) {
    ChineseTextConverters.forVariant(settings.chineseTextVariant)
  }
  val userSession by sessionStore.session.collectAsState(initial = UserSession())
  val codecCapability = remember(codecCapabilityProbe) { codecCapabilityProbe.probe() }
  val autoConfirmOnFocus = settings.autoConfirmOnFocus
  val autoRefreshOnSwitch = settings.autoConfirmOnFocus && settings.autoRefreshOnSwitch
  val liquidGlassCardsSupported = remember { supportsLiquidGlassCards() }
  val constrainedTvUiDevice = remember { isConstrainedTvUiDevice() }
  val performancePolicy = remember(settings.visualPerformanceMode, settings.liquidGlassCardsEnabled, constrainedTvUiDevice) {
    AppPerformancePolicy.fromSettings(
      settings = settings,
      constrainedTvUi = constrainedTvUiDevice,
    )
  }
  val homeColors = remember(settings.homeThemeVariant) {
    HomeThemes.fromVariant(settings.homeThemeVariant)
  }
  val liquidGlassBackdrop = rememberLayerBackdrop()
  val activeLiquidGlassBackdrop = liquidGlassBackdrop.takeIf {
    performancePolicy.liquidGlassCardsEnabled && liquidGlassCardsSupported
  }
  val effectivePlaybackCodecPreference = if (settings.lowSpecMode) {
    PlaybackCodecPreference.H264
  } else {
    settings.playbackCodecPreference
  }
  // P11-131/P11-133:YouTube 侧同样受低配档强制 H264(lowSpecMode 是设备能力兜底,不按内容源区分);
  // 另按本机解码能力拦一道——选中的族解不了就回 Auto,否则梯子会把代表轨钉在解不出的 codec 上。
  val effectiveYoutubePlaybackCodecPreference = when {
    settings.lowSpecMode -> YoutubeCodecPreference.H264
    settings.youtubePlaybackCodecPreference.isSupportedBy(codecCapability) ->
      settings.youtubePlaybackCodecPreference
    else -> YoutubeCodecPreference.Auto
  }
  val coroutineScope = rememberCoroutineScope()
  val cdnSpeedTester = remember { CdnSpeedTester(playbackHttpClient) }
  val lastPlayedStore = remember { LastPlayedStore(context) }
  var speedTestState by remember { mutableStateOf<SpeedTestUiState>(SpeedTestUiState.Idle) }
  var selectedDestination by rememberSaveable { mutableStateOf(AppDestination.Recommend) }
  var visitedDestinationNames by rememberSaveable { mutableStateOf(setOf(AppDestination.Recommend.name)) }
  var accountSelected by rememberSaveable { mutableStateOf(false) }
  // 「我的」页账号行触发的弹窗:已登录→账号操作菜单(退出登录);未登录→二维码登录。
  var showAccountMenu by remember { mutableStateOf(false) }
  var showTvLoginDialog by remember { mutableStateOf(false) }
  // 播放期间保住各目的地网格的 LazyListState 滚动位置(见下方 SaveableStateProvider),
  // 返回时精确还原、目标行第一帧就在视口,焦点恢复立即成功,根治长视频返回丢焦点。
  val saveableStateHolder = rememberSaveableStateHolder()
  var lastDestination by remember { mutableStateOf(selectedDestination) }
  // 切 tab 时丢弃旧 tab 的滚动位置(保留「切 tab 回顶部」现状)。
  // 放 LaunchedEffect 里:它在重组后运行,保证旧内容 onDispose 保存状态之后才 removeState。
  // 播放期间 selectedDestination 不变 → 此 effect 不重跑 → 不误删滚动位置。
  LaunchedEffect(selectedDestination) {
    if (lastDestination != selectedDestination) {
      saveableStateHolder.removeState(lastDestination.name)
      lastDestination = selectedDestination
    }
  }
  val accountFocusRequester = remember { FocusRequester() }
  val navFocusRequesters = remember {
    AppDestination.entries.associateWith { FocusRequester() }
  }
  val contentFocusRequester = remember { FocusRequester() }
  val recommendTabFocusRequester = remember { FocusRequester() }
  val searchFocusRequester = remember { FocusRequester() }
  val dynamicFocusRequester = remember { FocusRequester() }
  val feedTabFocusRequester = remember { FocusRequester() }
  val settingsFocusRequester = remember { FocusRequester() }
  val pgcFocusRequester = remember { FocusRequester() }
  val pgcTabFocusRequester = remember { FocusRequester() }
  val liveFocusRequester = remember { FocusRequester() }
  val liveTabFocusRequester = remember { FocusRequester() }
  val recommendUiState = remember { RecommendUiState() }
  val userFeedState = remember { UserFeedUiState() }
  val searchUiState = remember { SearchUiState() }
  val liveUiState = remember { com.kirin.mt.ui.live.LiveUiState() }
  // P11-202:网格身份锚定焦点记忆。挂在 AppShell 作用域(跨页面 dispose 存活),经
  // LocalGridFocusMemory 下发给所有 TvVideoGrid;网格据此在冷重建时把焦点放回原来那张卡。
  val gridFocusMemory = remember { GridFocusMemory() }
  var initialHomeFocusPending by remember { mutableStateOf(true) }
  var recommendManualRefreshKey by rememberSaveable { mutableStateOf(0) }
  var dynamicManualRefreshKey by rememberSaveable { mutableStateOf(0) }
  var liveManualRefreshKey by rememberSaveable { mutableStateOf(0) }
  var dynamicUnread by remember { mutableIntStateOf(0) }
  var playbackRequest by remember { mutableStateOf<PlaybackRequest?>(null) }
  var playbackFocusRestoreDestination by remember { mutableStateOf<AppDestination?>(null) }
  var playbackFocusRestoreRequestKey by remember { mutableIntStateOf(0) }
  var contentFocusRestoreDestination by remember { mutableStateOf<AppDestination?>(null) }
  var contentFocusRestoreRequestKey by remember { mutableIntStateOf(0) }
  var lastAppExitBackPressMs by remember { mutableStateOf(0L) }
  var appExitConfirmToast by remember { mutableStateOf<Toast?>(null) }
  var pendingContentFocusDestination by remember { mutableStateOf<AppDestination?>(null) }
  var cacheSizeBytes by remember { mutableStateOf<Long?>(null) }
  var logFiles by remember { mutableStateOf(LogCatcherUtil.allLogFiles()) }
  var isRecordingLog by remember { mutableStateOf(LogCatcherUtil.isRecording) }
  var viewingLogFile by remember { mutableStateOf<java.io.File?>(null) }
  var spaceRequest by remember { mutableStateOf<UpSpaceRequest?>(null) }
  var spaceOrigin by remember { mutableStateOf<SpaceOrigin?>(null) }
  var spacePlaybackBehind by remember { mutableStateOf(false) }
  var spaceFocusRestoreRequestKey by remember { mutableIntStateOf(0) }
  var commentRequest by remember { mutableStateOf<com.kirin.mt.ui.feed.CommentRequest?>(null) }
  val upSpaceUiState = remember { UpSpaceUiState() }
  val spaceFocusRequester = remember { FocusRequester() }
  var youtubeChannelRequest by remember { mutableStateOf<YoutubeChannelRequest?>(null) }
  var channelOrigin by remember { mutableStateOf<SpaceOrigin?>(null) }
  var channelPlaybackBehind by remember { mutableStateOf(false) }
  var channelFocusRestoreRequestKey by remember { mutableIntStateOf(0) }
  // P11-98:播放列表详情页的退出恢复 key + 离开前聚焦落点("playall"/"back"/"row:N")——
  // 详情页在播放期间整页 dispose,remember 全丢,落点必须 hoist 到这里才能跨播放存活。
  var playlistDetailFocusRestoreRequestKey by remember { mutableIntStateOf(0) }
  var playlistDetailFocusTarget by remember { mutableStateOf<String?>(null) }
  // P11-175:详情页**数据**也 hoist(此前只 hoist 了落点):起播整页 dispose 后返回,没有它就只能
  // 空表重拉,「回到原来那一行」无从谈起(真机 2026-09-22「有重新加载列表的显示,列表出来了没焦点」)。
  // 只在「点开某个播放列表」时清空 ⇒ 缓存仅服务于「起播后返回」这一场景,不会让重新打开拿到旧数据。
  var playlistDetailSnapshot by remember {
    mutableStateOf<com.kirin.mt.ui.space.YoutubePlaylistDetailSnapshot?>(null)
  }
  // YouTube 播放列表详情页(TV):频道页"播放列表" tab 点卡片进入,覆盖在频道页之上。
  var youtubePlaylistRequest by remember { mutableStateOf<YoutubeParsers.YoutubePlaylist?>(null) }
  var playlistPlaybackBehind by remember { mutableStateOf(false) }
  // 播放队列连播(镜像移动端 MobileApp.playQueue):播放列表详情页起播时快照整份列表,
  // 播放器播完优先按队列下一项连播(队列优先于下一分P);其它单视频入口起播时清空。
  var playQueue by remember { mutableStateOf<List<VideoSummary>>(emptyList()) }
  val youtubeChannelUiState = remember { YoutubeChannelUiState() }
  val channelFocusRequester = remember { FocusRequester() }
  val pgcUiState = remember { com.kirin.mt.ui.pgc.PgcUiState() }
  var pgcSeasonRequest by remember { mutableStateOf<com.kirin.mt.ui.pgc.PgcSeasonRequest?>(null) }
  var pgcIndexRequest by remember { mutableStateOf<com.kirin.mt.core.model.PgcType?>(null) }
  val pgcIndexFocusRequester = remember { FocusRequester() }
  val pgcSeasonFocusRequester = remember { FocusRequester() }

  LaunchedEffect(performancePolicy.imageMemoryCacheEnabled) {
    if (!performancePolicy.imageMemoryCacheEnabled) {
      context.imageLoader.memoryCache?.clear()
    }
  }

  // YouTube 内容地区(gl/hl)写进进程级 holder,InnerTubeClient.buildContext 在每次请求时读它,
  // 让 gl/hl 跟随设置运行时变化(browse/search/player/SABR 全自动一致,免逐层透传)。
  LaunchedEffect(settings.youtubeContentRegion) {
    YoutubeContentLocale.current = settings.youtubeContentRegion
  }

  // 一次性迁移:把本轮新增的 UGC 分区持久化为启用,之后显隐面板才能正常切换它们的开关。
  LaunchedEffect(Unit) {
    appSettingsStore.ensureHomeSectionsMigration()
  }

  // 每次重启检测排序:显示的(enabled)分区排前、隐藏的排后。
  LaunchedEffect(Unit) {
    appSettingsStore.ensureEnabledSectionsFirst()
  }

  // 启动后台预加载:首页推荐提前拉好,切到推荐 tab 时数据已就绪,免二次点击。
  // 推荐免登录可拉,与登录态无关——用 LaunchedEffect(Unit) 固定跑一次。不能挂在 isLoggedIn
  // 上:启动时 session 从磁盘异步加载,isLoggedIn false→true 翻转会把预拉协程中途取消
  // (真机日志实锤:Run1 222ms 即被杀,Run2 见屏幕已写 Loading 只能 skip,预加载全程零贡献)。
  // 预加载只写「屏幕尚未自行加载」的状态,避免与屏幕自身 LaunchedEffect 并发加载互相覆盖。
  LaunchedEffect(Unit) {
    if (recommendUiState.sectionStates[HomeSection.Recommend.key] == null) {
      val videos = try {
        videoRepository.getHomeSectionVideos(section = HomeSection.Recommend, page = 1, idx = 0)
      } catch (error: CancellationException) {
        throw error
      } catch (error: Exception) {
        Log.e(PreloadLogTag, "recommend fetch failed: ${error.message}")
        emptyList()
      }
      // 拉取期间屏幕可能已自行加载,非 null 则不覆盖。
      if (recommendUiState.sectionStates[HomeSection.Recommend.key] == null) {
        val nextState = when {
          videos.isEmpty() -> RecommendState.Empty
          else -> RecommendState.Success(
            videos = videos,
            nextPage = 2,
            loadingMore = false,
            endReached = videos.size < 20,
            loadMoreError = "",
          )
        }
        Log.d(PreloadLogTag, "recommend preloaded: ${videos.size} videos -> ${nextState::class.simpleName}")
        recommendUiState.sectionStates =
          recommendUiState.sectionStates + (HomeSection.Recommend.key to nextState)
        recommendUiState.loadedSectionKeys =
          recommendUiState.loadedSectionKeys + HomeSection.Recommend.key
      } else {
        Log.d(PreloadLogTag, "recommend already loaded by screen, skip write")
      }
    } else {
      Log.d(PreloadLogTag, "recommend already present, skip")
    }
  }

  // 动态(视频)预加载:B 站 + YouTube 关注合并,复用 loadDynamicFirstPage 同款逻辑。
  // 需登录(未登录时跳过,登录后本 effect 因 isLoggedIn 变化重跑补拉);启动时 session
  // 从磁盘加载翻转 isLoggedIn 会取消重跑,由重跑补拉,推荐预加载已拆到上面不受影响。
  LaunchedEffect(userSession.isLoggedIn) {
    Log.d(PreloadLogTag, "dynamic preload start isLoggedIn=${userSession.isLoggedIn} channels=${youtubeChannels.size}")
    if (userSession.isLoggedIn && !userFeedState.dynamicVideo.loadedOnce) {
      val dynamicState = userFeedState.dynamicVideo
      var biliEndReached = true
      var biliError: String? = null
      val biliVideos = try {
        val page = videoRepository.getDynamicFeed(type = "video")
        dynamicState.nextOffset = page.offset
        dynamicState.loadedOnce = true
        biliEndReached = !page.hasMore
        page.videos
      } catch (error: CancellationException) {
        throw error
      } catch (error: Exception) {
        dynamicState.loadedOnce = true
        biliError = error.message.orEmpty()
        Log.e(PreloadLogTag, "dynamic bili fetch failed: ${error.message}")
        null
      }
      // 走 youtubeHomeFeedPage(而非 youtubeSubscriptionsFeed):只有它回传每频道续页 token,
      // 屏幕侧翻页才能继续推进 YouTube 关注流(否则第二屏起只有 B 站视频,见 P11-186 收口)。
      val youtubePage = if (youtubeChannels.isNotEmpty()) {
        try {
          videoRepository.youtubeHomeFeedPage()
        } catch (error: CancellationException) {
          throw error
        } catch (error: Exception) {
          Log.e(PreloadLogTag, "dynamic youtube fetch failed: ${error.message}")
          null
        }
      } else {
        null
      }
      val youtubeVideos = youtubePage?.videos.orEmpty()
      val merged = mergeByPubdate(biliVideos.orEmpty(), youtubeVideos)
      if (youtubeChannels.isNotEmpty()) {
        dynamicState.youtubeMerged = true
      }
      // 屏幕已自行加载(非 Loading)则不覆盖。
      if (dynamicState.state is UserFeedState.Loading) {
        dynamicState.youtubeVideos = youtubeVideos
        dynamicState.youtubeContinuation = youtubePage?.perChannelContinuation
        dynamicState.state = when {
          merged.isEmpty() && biliError != null -> UserFeedState.Failed(biliError)
          merged.isEmpty() -> UserFeedState.Empty
          else -> {
            dynamicState.hasLoadedContent = true
            UserFeedState.Success(
              videos = merged,
              loadingMore = false,
              endReached = biliEndReached && youtubePage?.endReached != false,
              loadMoreError = "",
            )
          }
        }
        Log.d(PreloadLogTag, "dynamic preloaded: ${merged.size} videos -> ${dynamicState.state::class.simpleName}")
      } else {
        Log.d(PreloadLogTag, "dynamic already loaded by screen, skip write")
      }
    } else {
      Log.d(PreloadLogTag, "dynamic skip (isLoggedIn=${userSession.isLoggedIn} loadedOnce=${userFeedState.dynamicVideo.loadedOnce})")
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      appExitConfirmToast?.cancel()
    }
  }

  fun showAppExitConfirmToast() {
    appExitConfirmToast?.cancel()
    appExitConfirmToast = Toast.makeText(localizedContext, R.string.app_exit_confirm_toast, Toast.LENGTH_SHORT).also { toast ->
      toast.show()
    }
  }

  fun cancelAppExitConfirmToast() {
    appExitConfirmToast?.cancel()
    appExitConfirmToast = null
  }

  fun refreshCacheSize() {
    coroutineScope.launch {
      cacheSizeBytes = appCacheManager.cacheSizeBytes()
    }
  }

  fun refreshLogFiles() {
    logFiles = LogCatcherUtil.allLogFiles()
    isRecordingLog = LogCatcherUtil.isRecording
  }

  fun requestDestinationFocus(destination: AppDestination): Boolean {
    return runCatching {
      when (destination) {
        AppDestination.Recommend -> recommendTabFocusRequester.requestFocus()
        AppDestination.Search -> searchFocusRequester.requestFocus()
        AppDestination.Dynamic -> feedTabFocusRequester.requestFocus()
        AppDestination.Settings -> settingsFocusRequester.requestFocus()
        AppDestination.Pgc -> pgcTabFocusRequester.requestFocus()
        AppDestination.Live -> liveFocusRequester.requestFocus()
      }
    }.getOrDefault(false)
  }

  fun restoreFocusRequestKeyFor(destination: AppDestination): Int {
    return when {
      playbackFocusRestoreDestination == destination -> playbackFocusRestoreRequestKey
      contentFocusRestoreDestination == destination -> contentFocusRestoreRequestKey
      else -> 0
    }
  }

  fun clearFocusRestoreRequest(destination: AppDestination, key: Int) {
    if (playbackFocusRestoreDestination == destination && key == playbackFocusRestoreRequestKey) {
      // 延迟清:覆盖 ~250~300ms 的延迟焦点回落,让侧栏在回落窗口内保持不可聚焦。
      // 延迟清不会让恢复 effect 重跑(restoreFocusRequestKeyFor 返回的 key 不变),
      // backstop(600 帧 ≈ 10s)也远长于 400ms 不会误清。
      coroutineScope.launch {
        delay(PlaybackFocusRestoreSuppressHoldMs)
        if (playbackFocusRestoreDestination == destination && key == playbackFocusRestoreRequestKey) {
          playbackFocusRestoreDestination = null
          Log.d(FocusLogTag, "cleared by restore handled (delayed ${PlaybackFocusRestoreSuppressHoldMs}ms): dest=$destination key=$key suppress=off")
        }
      }
    }
    if (contentFocusRestoreDestination == destination && key == contentFocusRestoreRequestKey) {
      contentFocusRestoreDestination = null
      pendingContentFocusDestination = null
    }
  }

  fun AppDestination.usesGridFocusRestore(): Boolean {
    return false
  }

  fun requestContentFocusRestore(destination: AppDestination) {
    if (destination.usesGridFocusRestore()) {
      contentFocusRestoreDestination = destination
      contentFocusRestoreRequestKey += 1
      pendingContentFocusDestination = null
    } else {
      pendingContentFocusDestination = destination
    }
  }

  // 内容覆盖层(UP 主页 / YouTube 频道主页)返回时精确恢复网格卡片焦点。复用 contentFocusRestore* 走
  // restoreFocusRequestKey 网格恢复 effect:把焦点拉回进入覆盖层前的那张卡片。与 requestContentFocusRestore
  // (侧栏右移切 tab 时落 tab)区分开——切 tab 要停在 tab,覆盖层返回要回到卡片。
  fun requestContentGridRestore(destination: AppDestination) {
    contentFocusRestoreDestination = destination
    contentFocusRestoreRequestKey += 1
    pendingContentFocusDestination = null
  }

  fun requestManualRefresh(destination: AppDestination) {
    when (destination) {
      AppDestination.Recommend -> recommendManualRefreshKey += 1
      AppDestination.Dynamic -> dynamicManualRefreshKey += 1
      AppDestination.Live -> liveManualRefreshKey += 1
      else -> Unit
    }
  }

  fun selectDestination(destination: AppDestination) {
    // 选中「搜索」总是重置到初始搜索界面(键盘输入视图、清空状态)。
    if (destination == AppDestination.Search) {
      searchUiState.clear()
    }
    accountSelected = false
    val destinationChanged = selectedDestination != destination
    if (destinationChanged) {
      // 用户已手动切换目的地，「启动初始焦点」期结束：避免从其它 tab 切回首页/PGC 时
      // 焦点被 TvVideoGrid 的初始焦点 effect 抢到第一个视频卡片，而非停在侧边栏/胶囊 tab。
      initialHomeFocusPending = false
    } else {
      requestManualRefresh(destination)
    }
    selectedDestination = destination
    visitedDestinationNames = visitedDestinationNames + destination.name
  }

  fun moveIntoDestination(destination: AppDestination): Boolean {
    if (accountSelected) {
      // 在「我的」页时,右移进入设置列表首项(头像已与设置合并)。
      runCatching {
        settingsFocusRequester.requestFocus()
      }
      return true
    }
    if (selectedDestination != destination) {
      selectDestination(destination)
      requestContentFocusRestore(destination)
      return true
    }
    // 搜索结果网格无 tab,searchFocusRequester 绑定的就是第一张卡;滚动后首卡被虚拟化卸载,
    // 直接 requestFocus 会落空(焦点卡在侧栏回不来)。统一走网格恢复,回到上次聚焦的那张卡。
    // 键盘输入视图(无活跃查询)仍走 requestDestinationFocus(clear 键恒定在树里)。
    if (destination == AppDestination.Search && searchUiState.activeQuery != null) {
      requestContentGridRestore(destination)
      return true
    }
    val focused = requestDestinationFocus(destination)
    if (!focused) {
      requestContentFocusRestore(destination)
    }
    return true
  }

  LaunchedEffect(userSession.isLoggedIn) {
    if (userSession.isLoggedIn && accountSelected) {
      // 登录成功后留在「我的」页(头像+设置合并页),把焦点交给设置列表首项。
      runCatching {
        settingsFocusRequester.requestFocus()
      }
    }
  }

  LaunchedEffect(userSession.isLoggedIn, userSession.face, userSession.uname) {
    if (userSession.isLoggedIn && (userSession.face.isNullOrBlank() || userSession.uname.isNullOrBlank())) {
      runCatching {
        authRepository.refreshUserProfile()
      }
    }
  }

  LaunchedEffect(selectedDestination, accountSelected) {
    if (selectedDestination == AppDestination.Settings || accountSelected) {
      refreshCacheSize()
      refreshLogFiles()
    }
  }

  // 拉取动态未读数:登录态变化、切 tab、手动刷新时各拉一次,驱动侧栏 Dynamic 红点。
  LaunchedEffect(userSession.isLoggedIn, selectedDestination, dynamicManualRefreshKey) {
    dynamicUnread = if (userSession.isLoggedIn) {
      runCatching { videoRepository.getDynamicUnread() }.getOrDefault(0)
    } else {
      0
    }
  }

  CompositionLocalProvider(
    LocalContext provides localizedContext,
    LocalResources provides localizedContext.resources,
    LocalBiliPerformancePolicy provides performancePolicy,
    LocalChineseTextConverter provides textConverter,
    LocalHomeColors provides homeColors,
    LocalLiquidGlassBackdrop provides activeLiquidGlassBackdrop,
    LocalGridFocusMemory provides gridFocusMemory,
  ) {
    val activePlaybackRequest = playbackRequest
    var visiblePlaybackRequest by remember { mutableStateOf<PlaybackRequest?>(null) }
    var transitionScrimVisible by remember { mutableStateOf(false) }
    val transitionScrimAlpha by animateFloatAsState(
      targetValue = if (transitionScrimVisible) 1f else 0f,
      animationSpec = tween(
        durationMillis = if (transitionScrimVisible) {
          BiliMotion.PlaybackTransitionScrimInMs
        } else {
          BiliMotion.PlaybackTransitionScrimOutMs
        },
        easing = BiliMotion.FocusEasing,
      ),
      label = "playbackTransitionScrim",
    )
    LaunchedEffect(activePlaybackRequest, pendingContentFocusDestination, selectedDestination, accountSelected) {
      if (activePlaybackRequest != null) {
        return@LaunchedEffect
      }
      val destination = pendingContentFocusDestination ?: return@LaunchedEffect
      if (accountSelected || selectedDestination != destination) {
        return@LaunchedEffect
      }
      repeat(PlaybackFocusRestoreRetryCount) {
        withFrameNanos { }
        if (requestDestinationFocus(destination)) {
          pendingContentFocusDestination = null
          return@LaunchedEffect
        }
      }
    }

    LaunchedEffect(activePlaybackRequest, playbackFocusRestoreDestination, playbackFocusRestoreRequestKey) {
      val restoreDestination = playbackFocusRestoreDestination
      val restoreRequestKey = playbackFocusRestoreRequestKey
      if (activePlaybackRequest == null && restoreDestination != null && restoreRequestKey > 0) {
        repeat(PlaybackFocusRestoreCleanupFrameCount) {
          withFrameNanos { }
        }
        if (playbackFocusRestoreDestination == restoreDestination && playbackFocusRestoreRequestKey == restoreRequestKey) {
          playbackFocusRestoreDestination = null
          Log.w(
            FocusLogTag,
            "backstop cleared restoreDest=$restoreDestination after $PlaybackFocusRestoreCleanupFrameCount frames " +
              "(restore effect never confirmed focus → focus likely stayed on avatar)",
          )
        }
      }
    }

    LaunchedEffect(activePlaybackRequest) {
      if (activePlaybackRequest == visiblePlaybackRequest) {
        transitionScrimVisible = false
        return@LaunchedEffect
      }
      transitionScrimVisible = true
      delay(BiliMotion.PlaybackTransitionScrimInMs.toLong())
      visiblePlaybackRequest = activePlaybackRequest
      delay(BiliMotion.PlaybackTransitionScrimHoldMs.toLong())
      if (playbackRequest == activePlaybackRequest) {
        transitionScrimVisible = false
      }
    }

    // P11-254:把「有没有视频在播」同步给启动后台任务(harvest 预热等空闲窗口用,见 [AppActivitySignal])。
    SideEffect { AppActivitySignal.playbackActive = visiblePlaybackRequest != null }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .focusDiag("root")
        // P11-254:根节点只记「最近一次按键时刻」,不消费事件(false 照常下发)—— 启动后台任务据此
        // 挑「用户没在按遥控器」的空档,免得主线程几秒的重活撞上输入分发超时(ANR)。
        .onPreviewKeyEvent {
          AppActivitySignal.markKey()
          false
        },
    ) {
      // 日志上传进度(DAV 备份):独立 Dialog 窗口,不影响焦点/布局。
      com.kirin.mt.ui.webdav.WebDavUploadProgressHost(webdavBackupService)
      if (visiblePlaybackRequest == null) {
        Box(modifier = Modifier.fillMaxSize()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .then(
              if (activeLiquidGlassBackdrop != null) {
                Modifier.layerBackdrop(liquidGlassBackdrop)
              } else {
                Modifier
              },
            ),
        ) {
          HomeAppBackground(
            colors = homeColors,
            refinedVisualsEnabled = performancePolicy.refinedVisualEffectsEnabled,
            cinematicVisualsEnabled = performancePolicy.cinematicVisualEffectsEnabled,
          )
        }
        BackHandler(enabled = activePlaybackRequest == null) {
          val now = SystemClock.elapsedRealtime()
          if (now - lastAppExitBackPressMs <= ExitConfirmWindowMs) {
            cancelAppExitConfirmToast()
            // 彻底退出不留后台:仅 finish() 只出 Activity,进程仍以缓存任务驻留后台
            // (盒子任务管理器可见,协程/网络线程继续活着)。finishAffinity 清任务栈后
            // 直接杀进程,退出即终结。
            context.findActivity()?.let { activity ->
              activity.finishAffinity()
              Process.killProcess(Process.myPid())
              exitProcess(0)
            }
          } else {
            lastAppExitBackPressMs = now
            showAppExitConfirmToast()
          }
        }
        Row(
          modifier = Modifier.fillMaxSize(),
        ) {
          // 视频退出后恢复窗口内抑制头像 autoConfirm,避免焦点被头像抢占并打开「我的」页,
          // 让 TvVideoGrid 的网格恢复 effect 有机会把焦点拉回原视频卡片。
          // 内容覆盖层(UP 主页 / YouTube 频道)返回走网格恢复时同样抑制,防覆盖层关闭后的
          // 延迟焦点回落把焦点丢到头像并 autoConfirm。
          // P11-172:覆盖层自身的返回恢复(播放列表详情 / 频道 / UP 主页三层的 restore key)同样要抑制。
          // 真机 logs_live_20260922_224548 实锤:22:32:24.958 从播放列表详情退出播放器 → 详情页被
          // Back 弹掉(25.899)→ 焦点落头像且当时 suppress=false(这两个 destination 都是 null)
          // ⇒ 26.068 直接 `openMyPage=true` 把用户送进「我的」页;此后 accountSelected=true 让内容层
          // 不再组合,27.452 频道页返回触发的 requestContentGridRestore 失去目标(日志里没有任何
          // TvVideoGrid restore 行)⇒ Dynamic 网格永不回焦,用户视角=「返回后焦点丢失」。
          // 三层 key 在各自的 onBack 里清零、在各自恢复完成时由 onRestoreFocusHandled 清零,
          // 故本条件随层栈自动收敛,不会长期关掉头像 autoConfirm。
          val suppressAccountAutoConfirm =
            playbackFocusRestoreDestination != null || contentFocusRestoreDestination != null ||
              playlistDetailFocusRestoreRequestKey > 0 || channelFocusRestoreRequestKey > 0 ||
              spaceFocusRestoreRequestKey > 0
          AppSidebar(
            selectedDestination = selectedDestination,
            accountSelected = accountSelected,
            userSession = userSession,
            autoConfirmOnFocus = autoConfirmOnFocus,
            suppressAccountAutoConfirm = suppressAccountAutoConfirm,
            // P11-191:动态首屏(含 YouTube 关注流合并)在途时,合并落地会整表换新、把网格焦点
            // 清掉;这段时间头像不许 autoConfirm 跳「我的」页(导航项不受影响)。
            suppressAvatarAutoConfirm = userFeedState.dynamicVideo.firstPageInFlight,
            accountFocusRequester = accountFocusRequester,
            navFocusRequesters = navFocusRequesters,
            dynamicUnread = dynamicUnread,
            onAccountSelected = {
              accountSelected = true
            },
            onDestinationSelected = { destination ->
              selectDestination(destination)
            },
            shouldAutoConfirmDestination = { destination ->
              autoConfirmOnFocus || destination.name !in visitedDestinationNames
            },
            onMoveRight = { destination ->
              moveIntoDestination(destination)
            },
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .then(
                if (!accountSelected && selectedDestination == AppDestination.Search) {
                  Modifier
                } else {
                  Modifier.padding(BiliSizing.ContentPadding)
                },
              ),
          ) {
            // 「我的」页 = 账号区(置顶) + 设置区(下方),设置区复用 SettingsScreen 的焦点/滚动体系。
            // 此 lambda 同时供 accountSelected 的「我的」页与(不可达的)Settings 目的地分支使用,
            // onMoveLeftToNav 在 accountSelected 时回到侧栏头像、否则回到对应 nav 项。
            val settingsContent: @Composable (Modifier) -> Unit = { mod ->
              SettingsScreen(
                modifier = mod,
                settings = settings,
                cacheSizeText = cacheSizeBytes?.let(::formatCacheSize) ?: stringResource(R.string.settings_clear_cache_calculating),
                codecCapability = codecCapability,
                firstItemFocusRequester = settingsFocusRequester,
                userSession = userSession,
                onAccountClick = {
                  if (userSession.isLoggedIn) {
                    showAccountMenu = true
                  } else {
                    showTvLoginDialog = true
                  }
                },
                onMoveLeftToNav = {
                  runCatching {
                    if (accountSelected) {
                      accountFocusRequester.requestFocus()
                    } else {
                      navFocusRequesters.getValue(selectedDestination).requestFocus()
                    }
                  }.isSuccess
                },
                onVisualPerformanceModeChange = { mode ->
                  coroutineScope.launch {
                    appSettingsStore.setVisualPerformanceMode(mode)
                  }
                },
                liquidGlassCardsSupported = liquidGlassCardsSupported,
                onLiquidGlassCardsEnabledChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setLiquidGlassCardsEnabled(enabled)
                  }
                },
                onHomeThemeVariantChange = { variant ->
                  coroutineScope.launch {
                    appSettingsStore.setHomeThemeVariant(variant)
                  }
                },
                onChineseTextVariantChange = { variant ->
                  coroutineScope.launch {
                    appSettingsStore.setChineseTextVariant(variant)
                  }
                  // 用新语言弹 toast 确认切换(状态异步落盘,这里按新 variant 构造 locale 上下文取值)。
                  val switchedCtx = context.localizedContext(variant)
                  Toast.makeText(
                    switchedCtx,
                    switchedCtx.getString(R.string.settings_language_switched),
                    Toast.LENGTH_SHORT,
                  ).show()
                },
                onClearCache = {
                  coroutineScope.launch {
                    val result = appCacheManager.clearCache()
                    updateManager.resetAfterCacheClear()
                    cacheSizeBytes = appCacheManager.cacheSizeBytes()
                    refreshLogFiles()
                    Toast.makeText(
                      localizedContext,
                      localizedContext.getString(R.string.settings_clear_cache_done, formatCacheSize(result.clearedBytes)),
                      Toast.LENGTH_SHORT,
                    ).show()
                  }
                },
                onSeekPreviewSpritesEnabledChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setSeekPreviewSpritesEnabled(enabled)
                  }
                },
                onPlaybackQualityPreferenceChange = { preference ->
                  coroutineScope.launch {
                    appSettingsStore.setPlaybackQualityPreference(preference)
                  }
                },
                onYoutubeDefaultQualityChange = { quality ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubeDefaultQuality(quality)
                  }
                },
                // P11-131:YouTube 拆出来的两项——只写 YouTube 自有键,B站 的 setter 不受影响。
                onYoutubePlaybackCodecPreferenceChange = { preference ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubePlaybackCodecPreference(preference)
                  }
                },
                onYoutubeDefaultSpeedChange = { speed ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubeDefaultSpeed(speed)
                  }
                },
                onYoutubeStartQualityChange = { quality ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubeStartQuality(quality)
                  }
                },
                onYoutubeContentRegionChange = { region ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubeContentRegion(region)
                  }
                },
                onDefaultPlaybackSpeedChange = { speed ->
                  coroutineScope.launch {
                    appSettingsStore.setDefaultPlaybackSpeed(speed)
                  }
                },
                onPlaybackBufferMaxChange = { bufferMax ->
                  coroutineScope.launch {
                    appSettingsStore.setPlaybackBufferMax(bufferMax)
                  }
                },
                onPlaybackCodecPreferenceChange = { preference ->
                  coroutineScope.launch {
                    appSettingsStore.setPlaybackCodecPreference(preference)
                  }
                },
                onPlaybackCdnPreferenceChange = { preference ->
                  coroutineScope.launch {
                    appSettingsStore.setPlaybackCdnPreference(preference)
                  }
                },
                onAirJumpAssistantEnabledChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setAirJumpAssistantEnabled(enabled)
                  }
                },
                onConfirmPlaybackExitChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setConfirmPlaybackExit(enabled)
                  }
                },
                onAutoPlayNextEpisodeChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setAutoPlayNextEpisode(enabled)
                  }
                },
                onAutoPlayRelatedVideoChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setAutoPlayRelatedVideo(enabled)
                  }
                },
                onAutoReturnHomeOnCompletionChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setAutoReturnHomeOnCompletion(enabled)
                  }
                },
                onShowClockChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setShowClock(enabled)
                  }
                },
                onShowMiniProgressBarChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setShowMiniProgressBar(enabled)
                  }
                },
                onPlayerLogOverlayEnabledChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setPlayerLogOverlayEnabled(enabled)
                  }
                },
                onCrashLogAutoReportChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setCrashLogAutoReportEnabled(enabled)
                  }
                },
                onAutoConfirmOnFocusChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setAutoConfirmOnFocus(enabled)
                  }
                },
                onAutoRefreshOnSwitchChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setAutoRefreshOnSwitch(enabled)
                  }
                },
                onHomeSectionEnabledChange = { section, enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setHomeSectionEnabled(section, enabled)
                  }
                },
                onHomeSectionsOrderChange = { order ->
                  coroutineScope.launch {
                    appSettingsStore.setHomeSectionsOrder(order)
                  }
                },
                logFiles = logFiles,
                isRecordingLog = isRecordingLog,
                viewingLogFile = viewingLogFile,
                onViewLog = { info ->
                  viewingLogFile = info.file
                },
                onBackFromLogView = {
                  viewingLogFile = null
                },
                onShareLog = { info ->
                  LogCatcherUtil.shareLogFile(context, info.file)
                },
                onBackupLog = { info ->
                  coroutineScope.launch {
                    val result = webdavBackupService.backupLogFile(webDavConfig, info)
                    if (result.isSuccess) {
                      if (viewingLogFile == info.file) viewingLogFile = null
                      refreshLogFiles()
                    }
                    val msg = result.fold(
                      onSuccess = { localizedContext.getString(R.string.settings_logs_backup_success) },
                      onFailure = { localizedContext.getString(R.string.settings_logs_backup_failed, it.message ?: "") },
                    )
                    Toast.makeText(localizedContext, msg, Toast.LENGTH_SHORT).show()
                  }
                },
                onSendLog = { info ->
                  coroutineScope.launch {
                    val result = withContext(Dispatchers.IO) {
                      // SDK 结构性限制(doBackgroundInitialization 只在启动时拉起上传管线):
                      // 会话中 recordException 的报告要等下次启动 finalize 才存在,sendUnsentReports
                      // 中途调用是无人消费的 no-op——toast 如实说「下次启动后送达」,不承诺即时;
                      // 真实网络成败看诊断日志(失败时 SDK 打 Couldn't open connection)与云端
                      FirebaseLogSender.sendLogFile(localizedContext, info.file)
                    }
                    val msg = when {
                      result.isSuccess ->
                        localizedContext.getString(R.string.settings_logs_send_queued)
                      FirebaseLogSender.isAvailable(localizedContext).not() ->
                        localizedContext.getString(R.string.settings_logs_send_unavailable)
                      else -> localizedContext.getString(
                        R.string.settings_logs_send_failed,
                        result.exceptionOrNull()?.message ?: "",
                      )
                    }
                    Toast.makeText(localizedContext, msg, Toast.LENGTH_SHORT).show()
                  }
                },
                onToggleLogRecording = {
                  coroutineScope.launch {
                    if (LogCatcherUtil.isRecording) {
                      val file = LogCatcherUtil.stopManualRecording()
                      refreshLogFiles()
                      Toast.makeText(
                        localizedContext,
                        localizedContext.getString(R.string.settings_logs_recording_stopped, file?.name ?: ""),
                        Toast.LENGTH_SHORT,
                      ).show()
                    } else {
                      val started = LogCatcherUtil.startManualRecording()
                      isRecordingLog = LogCatcherUtil.isRecording
                      val message = if (started) {
                        R.string.settings_logs_recording_started
                      } else {
                        R.string.settings_logs_recording_failed
                      }
                      Toast.makeText(localizedContext, message, Toast.LENGTH_SHORT).show()
                    }
                  }
                },
                updateState = updateState,
                onCheckUpdate = {
                  coroutineScope.launch {
                    updateManager.refresh()
                  }
                },
                onDownloadUpdate = {
                  coroutineScope.launch {
                    try {
                      updateManager.download()
                    } catch (e: Exception) {
                      Toast.makeText(
                        localizedContext,
                        localizedContext.getString(R.string.settings_update_download_failed_with_message, e.message ?: e.javaClass.simpleName),
                        Toast.LENGTH_LONG,
                      ).show()
                    }
                  }
                },
                onInstallUpdate = {
                  val file = updateManager.downloadedFile()
                  val activity = context.findActivity()
                  if (file != null && activity != null) {
                    val result = apkInstaller.startInstall(activity, file)
                    when (result) {
                      is com.kirin.mt.core.update.InstallResult.NeedsUnknownSourcesPermission -> {
                        context.startActivity(apkInstaller.buildUnknownSourcesIntent())
                        Toast.makeText(
                          localizedContext,
                          R.string.settings_update_install_unknown_sources_required,
                          Toast.LENGTH_LONG,
                        ).show()
                      }
                      is com.kirin.mt.core.update.InstallResult.Failed -> {
                        Toast.makeText(
                          localizedContext,
                          localizedContext.getString(R.string.settings_update_failed_with_message, result.message),
                          Toast.LENGTH_SHORT,
                        ).show()
                      }
                      else -> Unit
                    }
                  }
                },
                onOpenReleaseNotes = {
                  val url = (updateState.status as? com.kirin.mt.core.update.UpdateUiState.Status.Available)?.info?.releaseUrl
                    ?: (updateState.status as? com.kirin.mt.core.update.UpdateUiState.Status.Downloaded)?.info?.releaseUrl
                  if (!url.isNullOrEmpty()) {
                    runCatching {
                      context.startActivity(
                        android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                          .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                      )
                    }
                  }
                },
                speedTestState = speedTestState,
                onRunSpeedTest = {
                  if (speedTestState is SpeedTestUiState.Running) {
                    return@SettingsScreen
                  }
                  speedTestState = SpeedTestUiState.Running
                  coroutineScope.launch {
                    val last = lastPlayedStore.load()
                    if (last == null) {
                      speedTestState = SpeedTestUiState.NoLastVideo
                      return@launch
                    }
                    val resolveStartNs = System.nanoTime()
                    val info = runCatching {
                      playbackRepository.getPlaybackInfo(
                        request = PlaybackRequest(bvid = last.bvid, cid = last.cid, title = ""),
                        codecPreference = effectivePlaybackCodecPreference,
                        qualityPreference = settings.playbackQualityPreference,
                      )
                    }.getOrNull()
                    val playurlResolveMs = (System.nanoTime() - resolveStartNs) / 1_000_000L
                    if (info == null || info.videoTracks.isEmpty()) {
                      speedTestState = SpeedTestUiState.Failed
                      return@launch
                    }
                    // Use the exact same candidate set the player would consider
                    // (CdnRewriter + isEligibleCandidate applied), so for a non-Auto
                    // preference we only measure the host the player will actually use.
                    val cdnPreference = settings.playbackCdnPreference
                    val candidates = (info.videoTracks + info.audioTracks)
                      .flatMap { cdnSelector.candidatesFor(it, cdnPreference) }
                      // De-dup by host: video/audio/multi-quality tracks often
                      // share a CDN host with different signed URLs; measuring
                      // the same host multiple times wastes probe slots and
                      // shows duplicate rows. Keep one representative URL
                      // per host.
                      .distinctBy { it.toHttpUrlOrNull()?.host ?: it }
                    val results = cdnSpeedTester.measure(candidates, CdnSpeedTester.MeasureOptions.Dialog)
                    // Pre-warm the CdnSelector cache per track so the next open of
                    // the same video hits "Using cached CDN selection" and skips the
                    // inline measurement on the live playback path.
                    if (results.isNotEmpty()) {
                      info.videoTracks.forEach { cdnSelector.applyMeasurements(it, cdnPreference, results) }
                      info.audioTracks.forEach { cdnSelector.applyMeasurements(it, cdnPreference, results) }
                    }
                    speedTestState = if (results.isEmpty()) {
                      SpeedTestUiState.Failed
                    } else {
                      SpeedTestUiState.Succeeded(
                        results = results,
                        sourceLabel = info.title.takeIf { it.isNotBlank() } ?: last.bvid,
                        playurlResolveMs = playurlResolveMs,
                      )
                    }
                  }
                },
                onDismissSpeedTest = {
                  speedTestState = SpeedTestUiState.Idle
                },
                channels = youtubeChannels,
                youtubeAccount = youtubeAccount,
                onYoutubeLogin = {
                  coroutineScope.launch {
                    // 已保存凭据仍有效就直接恢复启用，不重新登录；失效/无凭据才进登录页。
                    val restored = youtubeAccountStore.restoreOrInvalidate()
                    if (!restored) {
                      com.kirin.mt.ui.settings.YoutubeLoginActivity.start(context)
                    }
                  }
                },
                onYoutubeLogout = {
                  coroutineScope.launch {
                    // 关闭开关只暂停使用登录态，保留已保存凭据，避免重新打开又被要求登录。
                    youtubeAccountStore.setEnabled(false)
                  }
                },
                onAddYoutubeChannel = { input ->
                  runCatching {
                    val channel = youtubeRepository.resolveChannel(input)
                    youtubeChannelStore.add(channel)
                  }.isSuccess
                },
                onRemoveYoutubeChannel = { channelId ->
                  runCatching { youtubeChannelStore.remove(channelId) }.isSuccess
                },
                webDavConfig = webDavConfig,
                onWebDavConfigChange = { cfg ->
                  com.kirin.mt.core.webdav.validateAndSaveWebDavConfig(
                    store = webdavConfigStore,
                    ping = { url -> webdavBackupService.ping(url, cfg.username, cfg.password) },
                    config = cfg,
                  )
                },
                onWebDavBackup = { cfg, items -> webdavBackupService.backup(cfg, items) },
                onWebDavRestore = { cfg, items -> webdavBackupService.restore(cfg, items) },
                onIptvSourceConfigChange = { url, username, password ->
                  coroutineScope.launch {
                    appSettingsStore.setIptvSourceUrl(url)
                    appSettingsStore.setIptvSourceUsername(username)
                    appSettingsStore.setIptvSourcePassword(password)
                    // 保存后校验连通性,成功/失败都提示。
                    val reachable = iptvRepository.checkSourceReachable(url, username, password)
                    Toast.makeText(
                      localizedContext,
                      if (reachable) {
                        R.string.settings_iptv_connect_success
                      } else {
                        R.string.settings_iptv_connect_failed
                      },
                      Toast.LENGTH_SHORT,
                    ).show()
                  }
                },
                onTvboxConfigChange = { url ->
                  coroutineScope.launch {
                    appSettingsStore.setTvboxConfigUrl(url)
                    // 保存后拉一次 config 校验,成功提示可用站数,失败提示检查地址。
                    val siteCount = tvboxRepository.validateConfig(url)
                    if (siteCount >= 0) {
                      Toast.makeText(
                        localizedContext,
                        localizedContext.getString(R.string.settings_tvbox_connect_success, siteCount),
                        Toast.LENGTH_SHORT,
                      ).show()
                    } else {
                      Toast.makeText(
                        localizedContext,
                        R.string.settings_tvbox_connect_failed,
                        Toast.LENGTH_SHORT,
                      ).show()
                    }
                  }
                },
                onPipedInstanceChange = { url ->
                  coroutineScope.launch {
                    appSettingsStore.setPipedInstanceUrl(url)
                  }
                },
                onYoutubeUsePipedChange = { enabled ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubeUsePiped(enabled)
                  }
                },
                onYoutubeDeliveryPriorityChange = { priority ->
                  coroutineScope.launch {
                    appSettingsStore.setYoutubeDeliveryPriority(priority)
                  }
                },
              )
            }
            if (accountSelected) {
              // 「我的」页 = 设置整页占满;账号/会员信息已并入设置列表首行(SettingsAccountRow),
              // 登录/登出入口由该行点击唤起弹窗(见 AppShell 底部 showAccountMenu/showTvLoginDialog)。
              settingsContent(Modifier.fillMaxSize())
            } else {
              // 播放期间保住各目的地网格滚动位置:SaveableStateProvider 在 app 层(holder 永不卸载),
              // 内容因播放被卸载时滚动位置存进 saveableStateHolder,返回时精确还原,目标行第一帧
              // 就在视口,焦点恢复立即成功,根治长视频返回丢焦点。when 主体缩进未重排(免巨型 diff)。
              saveableStateHolder.SaveableStateProvider(selectedDestination.name) {
              when (selectedDestination) {
                AppDestination.Recommend -> RecommendScreen(
                  videoRepository = videoRepository,
                  uiState = recommendUiState,
                  firstItemFocusRequester = contentFocusRequester,
                  tabFocusRequester = recommendTabFocusRequester,
                  enabledHomeSections = settings.enabledHomeSections,
                  homeSectionsOrder = settings.homeSectionsOrder,
                  autoConfirmOnFocus = autoConfirmOnFocus,
                  autoRefreshOnSwitch = autoRefreshOnSwitch,
                  manualRefreshKey = recommendManualRefreshKey,
                  restoreFocusRequestKey = restoreFocusRequestKeyFor(AppDestination.Recommend),
                  onRestoreFocusHandled = { key -> clearFocusRestoreRequest(AppDestination.Recommend, key) },
                  requestInitialFocus = initialHomeFocusPending,
                  onInitialFocusRequested = {
                    initialHomeFocusPending = false
                  },
                  onMoveLeftToNav = {
                    runCatching {
                      if (accountSelected) {
                        accountFocusRequester.requestFocus()
                      } else {
                        navFocusRequesters.getValue(selectedDestination).requestFocus()
                      }
                    }.isSuccess
                  },
                  onVideoSelected = { video ->
                    if (video.source == SourceHongguo && video.tvboxLines.isEmpty()) {
                      // 红果推荐卡只带元数据；点开时补详情拿全量分集。
                      coroutineScope.launch {
                        val resolved = videoRepository.hongguoDetail(
                          video.bvid.removePrefix(HongguoAppRepository.SeriesPrefix),
                        )
                        if (resolved != null) {
                          playQueue = emptyList()
                          playbackRequest = video.toHongguoPlaybackRequest(resolved)
                        } else {
                          android.util.Log.w("BiliMT:Playback", "hongguo detail failed bvid=${video.bvid}")
                        }
                      }
                    } else {
                      playQueue = emptyList()
                      playbackRequest = video.toPlaybackRequest()
                    }
                  },
                  onOwnerSelected = { video ->
                    if (video.source == SourceYoutube && video.channelId.isNotBlank()) {
                      youtubeChannelUiState.reset()
                      channelOrigin = SpaceOrigin.Content
                      channelPlaybackBehind = false
                      youtubeChannelRequest = YoutubeChannelRequest(
                        channelId = video.channelId,
                        channelName = video.ownerName,
                        avatar = video.ownerFace,
                      )
                    } else {
                      upSpaceUiState.reset()
                      spaceOrigin = SpaceOrigin.Content
                      spacePlaybackBehind = false
                      spaceRequest = UpSpaceRequest(video.ownerMid, video.ownerName, video.ownerFace)
                    }
                  },
                )
                AppDestination.Search -> SearchScreen(
                  videoRepository = videoRepository,
                  searchHistoryStore = searchHistoryStore,
                  uiState = searchUiState,
                  tvboxSourceStatus = tvboxRepository.sourceStatus.collectAsState().value,
                  firstItemFocusRequester = searchFocusRequester,
                  restoreFocusRequestKey = restoreFocusRequestKeyFor(AppDestination.Search),
                  onRestoreFocusHandled = { key -> clearFocusRestoreRequest(AppDestination.Search, key) },
                  onMoveLeftToNav = {
                    runCatching {
                      if (accountSelected) {
                        accountFocusRequester.requestFocus()
                      } else {
                        navFocusRequesters.getValue(selectedDestination).requestFocus()
                      }
                    }.isSuccess
                  },
                  onVideoSelected = { video ->
                    if (video.seasonId > 0) {
                      // 番剧搜索卡(seasonId>0):进 PGC 季详情,epId=0 由季详情自行选首集。
                      pgcSeasonRequest = com.kirin.mt.ui.pgc.PgcSeasonRequest(seasonId = video.seasonId)
                    } else if (video.source == SourceHongguo && video.tvboxLines.isEmpty()) {
                      // 红果 App 端搜索卡只带元数据；点开时补详情拿全量分集。
                      coroutineScope.launch {
                        val resolved = videoRepository.hongguoDetail(
                          video.bvid.removePrefix(HongguoAppRepository.SeriesPrefix),
                        )
                        if (resolved != null) {
                          playQueue = emptyList()
                          playbackRequest = video.toHongguoPlaybackRequest(resolved)
                        } else {
                          android.util.Log.w("BiliMT:Playback", "hongguo search detail failed bvid=${video.bvid}")
                        }
                      }
                    } else {
                      playQueue = emptyList()
                      playbackRequest = video.toPlaybackRequest()
                    }
                  },
                  onOwnerSelected = { video ->
                    // 影视库(TVBox)/红果短剧卡「UP主」位是线路条数/源名,无空间页可进,忽略。
                    // 番剧卡「UP主」位是声优串,mid=0 无空间页,忽略。
                    if (video.source == SourceTvbox || video.source == SourceHongguo || video.seasonId > 0) {
                      // no-op
                    } else if (video.source == SourceYoutube && video.channelId.isNotBlank()) {
                      youtubeChannelUiState.reset()
                      channelOrigin = SpaceOrigin.Content
                      channelPlaybackBehind = false
                      youtubeChannelRequest = YoutubeChannelRequest(
                        channelId = video.channelId,
                        channelName = video.ownerName,
                        avatar = video.ownerFace,
                      )
                    } else {
                      upSpaceUiState.reset()
                      spaceOrigin = SpaceOrigin.Content
                      spacePlaybackBehind = false
                      spaceRequest = UpSpaceRequest(video.ownerMid, video.ownerName, video.ownerFace)
                    }
                  },
                  onUserSelected = { user ->
                    if (user.source == SourceYoutube && user.channelId.isNotBlank()) {
                      youtubeChannelUiState.reset()
                      channelOrigin = SpaceOrigin.Content
                      channelPlaybackBehind = false
                      youtubeChannelRequest = YoutubeChannelRequest(
                        channelId = user.channelId,
                        channelName = user.name,
                        avatar = user.face,
                      )
                    } else {
                      upSpaceUiState.reset()
                      spaceOrigin = SpaceOrigin.Content
                      spacePlaybackBehind = false
                      spaceRequest = UpSpaceRequest(user.mid, user.name, user.face)
                    }
                  },
                )
                AppDestination.Dynamic -> UserFeedScreen(
                  videoRepository = videoRepository,
                  youtubeChannelStore = youtubeChannelStore,
                  youtubeHistoryStore = youtubeHistoryStore,
                  hongguoHistoryStore = hongguoHistoryStore,
                  isLoggedIn = userSession.isLoggedIn,
                  feedState = userFeedState,
                  autoRefreshOnSwitch = autoRefreshOnSwitch,
                  manualRefreshKey = dynamicManualRefreshKey,
                  firstItemFocusRequester = dynamicFocusRequester,
                  tabFocusRequester = feedTabFocusRequester,
                  restoreFocusRequestKey = restoreFocusRequestKeyFor(AppDestination.Dynamic),
                  onRestoreFocusHandled = { key -> clearFocusRestoreRequest(AppDestination.Dynamic, key) },
                  onMoveLeftToNav = {
                    runCatching {
                      navFocusRequesters.getValue(selectedDestination).requestFocus()
                    }.isSuccess
                  },
                  onVideoSelected = { video, forceStart ->
                    playQueue = emptyList()
                    if (video.source == SourceHongguo && video.tvboxLines.isEmpty()) {
                      // 红果卡(动态/历史 tab)只带元数据;补详情后按历史续播字段定位集与起点(P11-341)。
                      coroutineScope.launch {
                        val resolved = videoRepository.hongguoDetail(
                          video.bvid.removePrefix(HongguoAppRepository.SeriesPrefix),
                        )
                        if (resolved != null) {
                          playbackRequest = video.toHongguoPlaybackRequest(resolved)
                        } else {
                          android.util.Log.w("BiliMT:Playback", "hongguo feed detail failed bvid=${video.bvid}")
                        }
                      }
                    } else {
                      playbackRequest = video.toPlaybackRequest(forceStartPosition = forceStart)
                    }
                  },
                  onOwnerSelected = { video ->
                    if (video.source == SourceYoutube && video.channelId.isNotBlank()) {
                      youtubeChannelUiState.reset()
                      channelOrigin = SpaceOrigin.Content
                      channelPlaybackBehind = false
                      youtubeChannelRequest = YoutubeChannelRequest(
                        channelId = video.channelId,
                        channelName = video.ownerName,
                        avatar = video.ownerFace,
                      )
                    } else {
                      upSpaceUiState.reset()
                      spaceOrigin = SpaceOrigin.Content
                      spacePlaybackBehind = false
                      spaceRequest = UpSpaceRequest(video.ownerMid, video.ownerName, video.ownerFace)
                    }
                  },
                  onSeasonSelected = { season ->
                    pgcSeasonRequest = com.kirin.mt.ui.pgc.PgcSeasonRequest(
                      seasonId = season.seasonId,
                      epId = season.firstEpId,
                    )
                  },
                )
                AppDestination.Settings -> settingsContent(Modifier.fillMaxSize())
                AppDestination.Pgc -> com.kirin.mt.ui.pgc.PgcScreen(
                  videoRepository = videoRepository,
                  uiState = pgcUiState,
                  firstItemFocusRequester = pgcFocusRequester,
                  tabFocusRequester = pgcTabFocusRequester,
                  onMoveDownFromTab = {
                    runCatching { pgcFocusRequester.requestFocus() }.isSuccess
                  },
                  onMoveLeftToNav = {
                    runCatching {
                      navFocusRequesters.getValue(selectedDestination).requestFocus()
                    }.isSuccess
                  },
                  onSeasonSelected = { summary ->
                    pgcSeasonRequest = com.kirin.mt.ui.pgc.PgcSeasonRequest(
                      seasonId = summary.seasonId,
                      epId = summary.episodeId,
                    )
                  },
                  onOpenIndex = { type ->
                    pgcIndexRequest = type
                  },
                  requestInitialFocus = initialHomeFocusPending,
                  onInitialFocusRequested = {
                    initialHomeFocusPending = false
                  },
                )
                AppDestination.Live -> com.kirin.mt.ui.live.LiveScreen(
                  liveRepository = liveRepository,
                  iptvRepository = iptvRepository,
                  iptvProbeStore = iptvProbeStore,
                  uiState = liveUiState,
                  firstItemFocusRequester = liveFocusRequester,
                  tabFocusRequester = liveTabFocusRequester,
                  manualRefreshKey = liveManualRefreshKey,
                  restoreFocusRequestKey = restoreFocusRequestKeyFor(AppDestination.Live),
                  onRestoreFocusHandled = { key -> clearFocusRestoreRequest(AppDestination.Live, key) },
                  requestInitialFocus = initialHomeFocusPending,
                  onInitialFocusRequested = {
                    initialHomeFocusPending = false
                  },
                  onMoveLeftToNav = {
                    runCatching {
                      if (accountSelected) {
                        accountFocusRequester.requestFocus()
                      } else {
                        navFocusRequesters.getValue(selectedDestination).requestFocus()
                      }
                    }.isSuccess
                  },
                  onVideoSelected = { video ->
                    playQueue = emptyList()
                    playbackRequest = video.toPlaybackRequest()
                  },
                )
                } // SaveableStateProvider 闭
              }
            }
          }
        }
      }
      }
      val displayedPgcIndexType = pgcIndexRequest
      if (displayedPgcIndexType != null && visiblePlaybackRequest == null) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack),
        ) {
          com.kirin.mt.ui.pgc.PgcIndexScreen(
            videoRepository = videoRepository,
            pgcType = displayedPgcIndexType,
            firstItemFocusRequester = pgcIndexFocusRequester,
            onBack = {
              pgcIndexRequest = null
              true
            },
            onSeasonSelected = { summary ->
              pgcSeasonRequest = com.kirin.mt.ui.pgc.PgcSeasonRequest(
                seasonId = summary.seasonId,
                epId = summary.episodeId,
              )
            },
          )
        }
      }
      val displayedPgcSeasonRequest = pgcSeasonRequest
      if (displayedPgcSeasonRequest != null && visiblePlaybackRequest == null) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack),
        ) {
          com.kirin.mt.ui.pgc.PgcSeasonScreen(
            videoRepository = videoRepository,
            request = displayedPgcSeasonRequest,
            firstItemFocusRequester = pgcSeasonFocusRequester,
            playerLogOverlayEnabled = settings.playerLogOverlayEnabled,
            onBack = {
              pgcSeasonRequest = null
              true
            },
            onPlayEpisode = { season, ep ->
              val startMs = season.progress
                ?.takeIf { it.lastEpId == ep.id }
                ?.lastTime
                ?.let { it * 1000L }
                ?: 0L
              // PGC 用 epId/seasonId 集数连播,不吃播放队列。
              playQueue = emptyList()
              playbackRequest = com.kirin.mt.core.player.PlaybackRequest(
                bvid = ep.bvid,
                cid = ep.cid,
                aid = ep.aid,
                title = season.title,
                startPositionMs = startMs,
                epId = ep.id.toLong(),
                seasonId = season.seasonId.toLong(),
                subType = season.type,
                forceStartPosition = startMs > 0L,
              )
            },
          )
        }
      }
      val displayedPlaybackRequest = visiblePlaybackRequest
      if (displayedPlaybackRequest != null) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack),
        ) {
          if (displayedPlaybackRequest.isLive || displayedPlaybackRequest.isIptvChannel) {
            com.kirin.mt.ui.player.LivePlayerScreen(
              request = displayedPlaybackRequest,
              playbackRepository = playbackRepository,
              playbackHttpClient = playbackHttpClient,
              liveQualityPreferenceStore = liveQualityPreferenceStore,
              iptvRepository = iptvRepository,
              iptvProbeStore = iptvProbeStore,
              onBack = {
                playbackFocusRestoreDestination = selectedDestination
                playbackRequest = null
                playbackFocusRestoreRequestKey += 1
                Log.d(FocusLogTag, "live exit: restoreDest=$selectedDestination suppress=on restoreKey=$playbackFocusRestoreRequestKey")
              },
            )
          } else {
            PlayerScreen(
              request = displayedPlaybackRequest,
              playQueue = playQueue,
              videoRepository = videoRepository,
              playbackRepository = playbackRepository,
              youtubeRepository = youtubeRepository,
              youtubeHistoryStore = youtubeHistoryStore,
              hongguoHistoryStore = hongguoHistoryStore,
              youtubeChannelStore = youtubeChannelStore,
              danmakuSettingsStore = danmakuSettingsStore,
              playbackHttpClient = playbackHttpClient,
              cdnSelector = cdnSelector,
              playbackCodecPreference = effectivePlaybackCodecPreference,
              youtubePlaybackCodecPreference = effectiveYoutubePlaybackCodecPreference,
              playbackQualityPreference = settings.playbackQualityPreference,
              youtubeDefaultQuality = settings.youtubeDefaultQuality,
              youtubeStartQuality = settings.youtubeStartQuality,
              // P11-126:交付档决定起播预算(WEB-SABR 优先链固定开销 ~21-28s,30s 必然超时)。
              youtubeDeliveryPriority = settings.youtubeDeliveryPriority,
              defaultPlaybackSpeed = settings.defaultPlaybackSpeed,
              youtubeDefaultSpeed = settings.youtubeDefaultSpeed,
              bufferMaxMs = settings.bufferMax.ms,
              playbackCdnPreference = settings.playbackCdnPreference,
              seekPreviewSpritesEnabled = settings.seekPreviewSpritesEnabled,
              airJumpAssistantEnabled = settings.airJumpAssistantEnabled,
              confirmPlaybackExit = settings.confirmPlaybackExit,
              autoPlayNextEpisode = settings.autoPlayNextEpisode,
              autoPlayRelatedVideo = settings.autoPlayRelatedVideo,
              autoReturnHomeOnCompletion = settings.autoReturnHomeOnCompletion,
              showClock = settings.showClock,
              showMiniProgressBar = settings.showMiniProgressBar,
              playerLogOverlayEnabled = settings.playerLogOverlayEnabled,
              onBack = {
                // 退出播放器即清连播队列(对齐移动端):下次起播由入口重新快照,防残留队列串台。
                playQueue = emptyList()
                if (spaceRequest != null && spaceOrigin == SpaceOrigin.Content) {
                  // 从 UP 主页(内容来源)起播:返回时可见层是 UpSpace 网格,arm 它的 restore
                  playbackRequest = null
                  spaceFocusRestoreRequestKey += 1
                  Log.d(FocusLogTag, "video exit via upSpace(content): spaceRestoreKey bumped, no playback restore")
                } else if (youtubePlaylistRequest != null) {
                  // P11-98:从播放列表详情页起播——返回时可见层是详情页,arm 它自己的 restore。
                  // 此前分支链只认频道层:详情页起播被误归 channel(bump 错层),返回后详情页
                  // 冷重组无恢复、焦点丢(20:40:39 实锤)。必须排在 channel 分支之前——
                  // 从详情页起播时频道请求也非空,判它就错了。
                  playbackRequest = null
                  playlistDetailFocusRestoreRequestKey += 1
                  Log.d(FocusLogTag, "video exit via youtubePlaylistDetail: playlistRestoreKey bumped")
                } else if (youtubeChannelRequest != null && channelOrigin == SpaceOrigin.Content) {
                  // 从 YouTube 频道页(内容来源)起播:返回时可见层是频道网格,arm 它的 restore
                  playbackRequest = null
                  channelFocusRestoreRequestKey += 1
                  Log.d(FocusLogTag, "video exit via youtubeChannel(content): channelRestoreKey bumped")
                } else {
                  playbackFocusRestoreDestination = selectedDestination
                  playbackRequest = null
                  playbackFocusRestoreRequestKey += 1
                  Log.d(FocusLogTag, "video exit: restoreDest=$selectedDestination suppress=on restoreKey=$playbackFocusRestoreRequestKey")
                }
              },
              onOpenUpSpace = { mid, ownerName, ownerFace ->
                upSpaceUiState.reset()
                spaceOrigin = SpaceOrigin.Player
                spacePlaybackBehind = true
                spaceRequest = UpSpaceRequest(mid, ownerName, ownerFace)
              },
              onOpenYoutubeChannel = { channelId, channelName, avatar ->
                youtubeChannelUiState.reset()
                channelOrigin = SpaceOrigin.Player
                channelPlaybackBehind = true
                youtubeChannelRequest = YoutubeChannelRequest(
                  channelId = channelId,
                  channelName = channelName,
                  avatar = avatar,
                )
              },
              onOpenComments = { commentPlayback ->
                commentRequest = com.kirin.mt.ui.feed.CommentRequest(
                  aid = commentPlayback.aid,
                  title = commentPlayback.title,
                  source = commentPlayback.source,
                  videoId = commentPlayback.bvid,
                  hongguoSeriesId = commentPlayback.hongguoSeriesId,
                  hongguoEpisodeId = commentPlayback.currentHongguoEpisodeId(),
                )
              },
              spaceReturnKey = spaceFocusRestoreRequestKey,
            )
          }
        }
      }
      val displayedSpaceRequest = spaceRequest
      if (displayedSpaceRequest != null &&
        (visiblePlaybackRequest == null || (spaceOrigin == SpaceOrigin.Player && spacePlaybackBehind))
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack),
        ) {
          UpSpaceScreen(
            request = displayedSpaceRequest,
            videoRepository = videoRepository,
            isLoggedIn = userSession.isLoggedIn,
            uiState = upSpaceUiState,
            firstItemFocusRequester = spaceFocusRequester,
            restoreFocusRequestKey = spaceFocusRestoreRequestKey,
            onRestoreFocusHandled = { key ->
              if (key == spaceFocusRestoreRequestKey) spaceFocusRestoreRequestKey = 0
            },
            onBack = {
              spaceRequest = null
              val origin = spaceOrigin
              spaceOrigin = null
              spacePlaybackBehind = false
              // P11-172:本层被弹掉=本层待恢复作废,先清零再按 origin 决定下层(否则中断的恢复
              // 会把 key 挂在 >0 上,头像 autoConfirm 抑制不收敛)。
              spaceFocusRestoreRequestKey = 0
              when (origin) {
                SpaceOrigin.Player -> spaceFocusRestoreRequestKey += 1
                SpaceOrigin.Content -> requestContentGridRestore(selectedDestination)
                else -> Unit
              }
              true
            },
            onVideoSelected = { video ->
              playQueue = emptyList()
              spacePlaybackBehind = false
              playbackRequest = video.toPlaybackRequest()
            },
            // 「▶ 播放全部」:整份已加载投稿作连播队列,第一条起播(对齐移动端)。
            onPlayAll = { queue ->
              if (queue.isNotEmpty()) {
                playQueue = queue
                spacePlaybackBehind = false
                playbackRequest = queue.first().toPlaybackRequest()
              }
            },
          )
        }
      }
      val displayedYoutubeChannelRequest = youtubeChannelRequest
      if (displayedYoutubeChannelRequest != null &&
        (visiblePlaybackRequest == null || (channelOrigin == SpaceOrigin.Player && channelPlaybackBehind))
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack),
        ) {
          YoutubeChannelScreen(
            request = displayedYoutubeChannelRequest,
            youtubeRepository = youtubeRepository,
            youtubeChannelStore = youtubeChannelStore,
            uiState = youtubeChannelUiState,
            firstItemFocusRequester = channelFocusRequester,
            restoreFocusRequestKey = channelFocusRestoreRequestKey,
            onRestoreFocusHandled = { key ->
              if (key == channelFocusRestoreRequestKey) channelFocusRestoreRequestKey = 0
            },
            onBack = {
              youtubeChannelRequest = null
              val origin = channelOrigin
              channelOrigin = null
              channelPlaybackBehind = false
              // P11-172:本层被弹掉=本层待恢复作废(真机 logs_live_20260922_224548 频道页 restore
              // 26.633 开跑、27.452 被 Back 弹掉后 key 永远挂在 1),先清零再按 origin 决定下层。
              channelFocusRestoreRequestKey = 0
              // P11-171 诊断:与详情页 onBack 同批补日志——这两处是本层 restore key 的全部 bump 点,
              // 此前都零日志,回不到「谁把下层 restore key 顶起来了」(真机 logs_live_20260922_213906
              // 21:25:16.716 频道页 restore 拿到 key=1,而 21:16:22 已归零)。
              Log.d(FocusLogTag, "youtubeChannel back: request=null origin=$origin")
              when (origin) {
                SpaceOrigin.Player -> channelFocusRestoreRequestKey += 1
                SpaceOrigin.Content -> requestContentGridRestore(selectedDestination)
                else -> Unit
              }
              true
            },
            onVideoSelected = { video ->
              playQueue = emptyList()
              channelPlaybackBehind = false
              playbackRequest = video.toPlaybackRequest()
            },
            onOpenPlaylist = { playlist ->
              youtubePlaylistRequest = playlist
              playlistPlaybackBehind = false
              // P11-175:每次「点开」都清缓存 —— 缓存只为「起播后返回」服务,重新打开要拿新数据。
              playlistDetailSnapshot = null
            },
            // 「▶ 播放全部」:整份已加载视频作连播队列,第一条起播(对齐移动端)。
            onPlayAll = { queue ->
              if (queue.isNotEmpty()) {
                playQueue = queue
                channelPlaybackBehind = false
                playbackRequest = queue.first().toPlaybackRequest()
              }
            },
          )
        }
      }
      // YouTube 播放列表详情页(TV):覆盖在频道页之上,返回回频道页并恢复播放列表网格焦点。
      val displayedYoutubePlaylistRequest = youtubePlaylistRequest
      if (displayedYoutubePlaylistRequest != null &&
        (visiblePlaybackRequest == null || playlistPlaybackBehind)
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack),
        ) {
          YoutubePlaylistDetailScreen(
            youtubeRepository = youtubeRepository,
            youtubeHistoryStore = youtubeHistoryStore,
            playlist = displayedYoutubePlaylistRequest,
            // 起播即快照整份已加载列表为连播队列(点行从该视频起,播全部从第一条起);
            // 播放器播完由 PlayerScreen 按队列下一项连播(对齐移动端 playQueue)。
            onStartSelected = { video, queue ->
              playQueue = queue
              playlistPlaybackBehind = false
              playbackRequest = video.toPlaybackRequest()
            },
            restoreFocusRequestKey = playlistDetailFocusRestoreRequestKey,
            restoreFocusTarget = playlistDetailFocusTarget,
            onRestoreFocusHandled = { key ->
              if (key == playlistDetailFocusRestoreRequestKey) playlistDetailFocusRestoreRequestKey = 0
            },
            onFocusTargetChange = { playlistDetailFocusTarget = it },
            // P11-175:数据快照双向接线(见 AppShell 顶部 playlistDetailSnapshot 注释)。
            initialSnapshot = playlistDetailSnapshot,
            onSnapshotChange = { playlistDetailSnapshot = it },
            onBack = {
              youtubePlaylistRequest = null
              playlistPlaybackBehind = false
              // P11-172:本层被弹掉=本层待恢复作废,清零后 arm 下层(频道页)的恢复。
              playlistDetailFocusRestoreRequestKey = 0
              channelFocusRestoreRequestKey += 1
              // P11-171 诊断:此分支此前零日志,是「返回后焦点消失」判读的盲区——本处与频道页
              // onBack 是该层 restore key 的全部 bump 点。真机 logs_live_20260922_213906 里
              // 21:25:16.716 频道页 restore 拿到 key=1(21:16:22 已归零),而频道页 onBack 会连
              // youtubeChannelRequest 一起置空(与「频道页 restore 活到 18.241」矛盾)⇒ 唯一可能是
              // 详情页被弹了一层;这行日志就是下轮判读的唯一指纹。
              Log.d(FocusLogTag, "youtubePlaylistDetail back: request=null channelRestoreKey=$channelFocusRestoreRequestKey")
              true
            },
          )
        }
      }
      if (transitionScrimAlpha > 0.01f) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(BiliColors.VideoBlack.copy(alpha = transitionScrimAlpha)),
        )
      }

      commentRequest?.let { request ->
        com.kirin.mt.ui.feed.CommentScreen(
          request = request,
          videoRepository = videoRepository,
          onDismiss = { commentRequest = null },
        )
      }

      if (showAccountMenu) {
        TvAccountSettingsDialog(
          onLogout = {
            showAccountMenu = false
            coroutineScope.launch { authRepository.clearSession() }
          },
          onDismiss = { showAccountMenu = false },
        )
      }
      if (showTvLoginDialog) {
        TvQrLoginDialog(
          authRepository = authRepository,
          onDismiss = { showTvLoginDialog = false },
          modifier = Modifier.align(Alignment.Center),
        )
      }
    }
  }
}

private enum class SpaceOrigin { Player, Content }

private tailrec fun Context.findActivity(): Activity? {
  return when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
}

@Composable
private fun HomeAppBackground(
  colors: HomeColorScheme,
  refinedVisualsEnabled: Boolean,
  cinematicVisualsEnabled: Boolean,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(colors.backgroundTop, colors.backgroundBottom),
        ),
      ),
  ) {
    if (cinematicVisualsEnabled) {
      val drift = BiliFocus.HomeBackgroundCinematicDrift
      Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = maxOf(size.width, size.height)
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(
              colors.backgroundTop,
              colors.backgroundBottom,
              colors.cardSurface.copy(alpha = BiliFocus.HomeBackgroundCinematicCardSurfaceAlpha),
            ),
          ),
        )
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(colors.ambientA.copy(alpha = BiliFocus.HomeBackgroundCinematicAmbientAAlpha), BiliColors.Transparent),
            center = Offset(
              x = size.width * (BiliFocus.HomeBackgroundCinematicAmbientAX + drift * BiliFocus.HomeBackgroundCinematicAmbientADriftX),
              y = size.height * (BiliFocus.HomeBackgroundCinematicAmbientAY + drift * BiliFocus.HomeBackgroundCinematicAmbientADriftY),
            ),
            radius = radius * BiliFocus.HomeBackgroundCinematicAmbientARadius,
          ),
        )
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(colors.ambientB.copy(alpha = BiliFocus.HomeBackgroundCinematicAmbientBAlpha), BiliColors.Transparent),
            center = Offset(
              x = size.width * (BiliFocus.HomeBackgroundCinematicAmbientBX - drift * BiliFocus.HomeBackgroundCinematicAmbientBDriftX),
              y = size.height * (BiliFocus.HomeBackgroundCinematicAmbientBY + drift * BiliFocus.HomeBackgroundCinematicAmbientBDriftY),
            ),
            radius = radius * BiliFocus.HomeBackgroundCinematicAmbientBRadius,
          ),
        )
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(colors.ambientA.copy(alpha = BiliFocus.HomeBackgroundCinematicAmbientCAlpha), BiliColors.Transparent),
            center = Offset(
              x = size.width * (BiliFocus.HomeBackgroundCinematicAmbientCX + drift * BiliFocus.HomeBackgroundCinematicAmbientCDriftX),
              y = size.height * (BiliFocus.HomeBackgroundCinematicAmbientCY - drift * BiliFocus.HomeBackgroundCinematicAmbientCDriftY),
            ),
            radius = radius * BiliFocus.HomeBackgroundCinematicAmbientCRadius,
          ),
        )
        val bokehColor = colors.textPrimary.copy(alpha = BiliFocus.HomeBackgroundCinematicBokehAlpha)
        BiliFocus.HomeBackgroundCinematicBokehDots.forEach { dot ->
          val center = Offset(
            x = size.width * dot.xFraction,
            y = size.height * dot.yFraction,
          )
          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(bokehColor, BiliColors.Transparent),
              center = center + Offset(
                x = drift * BiliFocus.HomeBackgroundCinematicBokehDriftX,
                y = drift * BiliFocus.HomeBackgroundCinematicBokehDriftY,
              ),
              radius = dot.radius + drift * BiliFocus.HomeBackgroundCinematicBokehRadiusDrift,
            ),
          )
        }
      }
    } else if (refinedVisualsEnabled) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = maxOf(size.width, size.height)
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(colors.ambientA, BiliColors.Transparent),
            center = Offset(
              x = size.width * BiliFocus.HomeBackgroundRefinedAmbientAX,
              y = size.height * BiliFocus.HomeBackgroundRefinedAmbientAY,
            ),
            radius = radius * BiliFocus.HomeBackgroundRefinedAmbientARadius,
          ),
        )
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(colors.ambientB, BiliColors.Transparent),
            center = Offset(
              x = size.width * BiliFocus.HomeBackgroundRefinedAmbientBX,
              y = size.height * BiliFocus.HomeBackgroundRefinedAmbientBY,
            ),
            radius = radius * BiliFocus.HomeBackgroundRefinedAmbientBRadius,
          ),
        )
      }
    }
  }
}

@Composable
private fun ComingSoonScreen(
  @StringRes titleRes: Int,
  @StringRes messageRes: Int,
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = stringResource(titleRes),
      color = BiliColors.TextPrimary,
      fontSize = BiliTypography.ScreenTitle,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = stringResource(messageRes),
      color = BiliColors.TextSecondary,
      fontSize = BiliTypography.Body,
      modifier = Modifier.padding(top = BiliSpacing.Md),
    )
  }
}
