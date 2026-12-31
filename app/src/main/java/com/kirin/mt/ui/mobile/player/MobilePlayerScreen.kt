package com.kirin.mt.ui.mobile.player

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.darkColorScheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.kirin.mt.core.image.buildOwnerAvatarRequest
import com.kirin.mt.ui.mobile.home.formatCount
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.common.VideoSize
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.PlayerView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.kirin.mt.R
import com.kirin.mt.ui.theme.BiliColors
import com.kirin.mt.core.model.SourceHongguo
import com.kirin.mt.core.network.HongguoAppRepository
import com.kirin.mt.core.model.SourceTvbox
import com.kirin.mt.core.model.SourceYoutube
import com.kirin.mt.core.model.VideoSummary
import com.kirin.mt.core.network.VideoRepository
import com.kirin.mt.core.youtube.YoutubeLoadProgress
import com.kirin.mt.core.youtube.YoutubeLoadStep
import com.kirin.mt.core.youtube.YoutubePlaybackBlockedException
import com.kirin.mt.core.youtube.YoutubeVideoDetail
import com.kirin.mt.ui.mobile.feed.MobilePlaylistPickerDialog
import com.kirin.mt.ui.mobile.downloads.MobileDownloadQualityDialog
import com.kirin.mt.core.network.FavoriteFolder
import com.kirin.mt.core.network.BiliApiCodeException
import com.kirin.mt.core.network.BiliNetworkException
import com.kirin.mt.ui.mobile.home.MobileVideoCard
import com.kirin.mt.ui.mobile.home.SourceBadge
import com.kirin.mt.core.player.BiliMediaDataSourceFactory
import com.kirin.mt.core.player.HongguoDataSource
import com.kirin.mt.core.player.AirJumpSegment
import com.kirin.mt.core.player.CdnSelector
import com.kirin.mt.core.youtube.sabr.SabrAwareDataSourceFactory
import com.kirin.mt.core.youtube.sabr.SabrStreamRegistry
import com.kirin.mt.core.youtube.sabr.media.HeightAwareAdaptiveTrackSelectionFactory
import com.kirin.mt.core.youtube.sabr.media.SabrAbrMemory
import com.kirin.mt.core.youtube.sabr.media.SabrBandwidthMeter
import com.kirin.mt.core.youtube.sabr.media.SabrManifest
import com.kirin.mt.core.youtube.sabr.media.SabrMediaFetcher
import com.kirin.mt.core.youtube.sabr.media.SabrMediaSource
import com.kirin.mt.core.player.DanmakuEntry
import com.kirin.mt.core.player.DanmakuMode
import com.kirin.mt.core.player.DanmakuPostResult
import com.kirin.mt.core.player.DanmakuSettingsStore
import com.kirin.mt.core.player.PlaybackCdnPreference
import com.kirin.mt.core.player.PlaybackCodecPreference
import com.kirin.mt.core.player.YoutubeCodecPreference
import com.kirin.mt.core.player.PlaybackInfo
import com.kirin.mt.core.player.PlaybackTrack
import com.kirin.mt.core.player.SubtitleTracks
import com.kirin.mt.core.player.PlaybackEpisode
import com.kirin.mt.core.player.PlaybackQuality
import com.kirin.mt.core.player.PlaybackQualityPreference
import com.kirin.mt.core.player.PlaybackRepository
import com.kirin.mt.core.player.BiliPlaybackHeaders
import com.kirin.mt.core.download.DownloadWithItems
import com.kirin.mt.core.player.YoutubeDefaultQuality
import com.kirin.mt.core.player.YoutubeStartQuality
import com.kirin.mt.core.player.PlaybackRequest
import com.kirin.mt.core.player.PlaybackCompletedToleranceMs
import com.kirin.mt.core.player.PlaybackService
import com.kirin.mt.core.player.startPlaybackService
import com.kirin.mt.core.player.PlaybackVideoMetadata
import com.kirin.mt.core.player.PlayerHolder
import com.kirin.mt.core.player.createTvPlaybackLoadControl
import com.kirin.mt.core.player.SabrLoadErrorHandlingPolicy
import com.kirin.mt.ui.player.PlayerDanmakuLayer
import com.kirin.mt.ui.player.appendSabrStartMs
import com.kirin.mt.ui.player.buildDashMediaItem
import com.kirin.mt.ui.player.hasRemoteManifest
import com.kirin.mt.ui.player.tvboxSyntheticMetadata
import com.kirin.mt.ui.player.isHlsManifest
import com.kirin.mt.ui.player.isSabrDash
import com.kirin.mt.ui.player.isSabrProgressive
import com.kirin.mt.ui.player.isSabrSingle
import com.kirin.mt.ui.player.nextEpisodeCompletion
import com.kirin.mt.ui.player.toPlaybackRequest
import com.kirin.mt.ui.player.withResolvedMetadata
import com.kirin.mt.ui.player.common.PlaybackStallWatchdog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient

private const val ProgressUpdateMs = 500L
private const val HeartbeatIntervalMs = 15_000L
private const val CompletedProgressSeconds = -1
private const val CompletionActionDelayMs = 3000L
private const val DanmakuSendLogTag = "BiliDanmakuSend"
/** 本地插入的发送弹幕前置时间:Bytedance 引擎对 showAtTime < start(time) 的弹幕不显示,
 *  发送时 showAtMs=当前位置会被 start(currentPos≥该位置) 跳过,故向前加 1s 让其落在 set time 之后。 */
private const val LocalDanmakuLeadMs = 1000L
private const val MobilePlayerLogTag = "BiliMT:MobilePlayer"

/** alpha.67:单次播放会话内 error-retry 上限(onPlayerErrorChanged),超过则交用户手动重试,避免死循环。 */
private const val MaxStallAutoRetry = 2
/**
 * P11-134:stall 看门狗阈值(逐字对齐 TV `PlayerScreen`,那边这套跑了很久、阈值都带真机复盘)。
 *
 * - [StallThresholdMs]:已出首帧后,`BUFFERING` 且**位置连续 8s 不前进** → 判挂死。
 * - [StartupStallThresholdMs]:未出首帧时用 25s 宽限——续播/慢首包起播实测要 12~33s,
 *   用 8s 会把正常慢起播判成挂死(重载 → 又一轮慢起播 → 死循环)。
 * - [VideoFreezeThresholdMs]:`BUFFERING` 但位置**仍在前进**(音频驱动时钟活着、视频渲染器挂死,
 *   典型是跨 codec 换解码器撞 codec 强制回收)时用。位置基看门狗对这类故障结构性失明,
 *   因为每次轮询位置都变了、基线一直被重置。必须让过合法重建(~8s),只兜不自愈的真挂死。
 */
private const val StallThresholdMs = 8_000L
private const val StartupStallThresholdMs = 25_000L
private const val VideoFreezeThresholdMs = 12_000L

/**
 * P11-203:seek 之后的 stall 判死宽限(ms)——期内位置冻结改用起播阈值([StartupStallThresholdMs]),
 * 不按「已出帧」的 [StallThresholdMs] 算。镜像 TV `PlayerScreen` 同名常量(那边有完整复盘)。
 *
 * 依据(真机 `logs_live_20261006_164353`,TV 侧):SABR 单流源走原生 `player.seekTo`,`routeSeek` 后
 * **位置停在目标点不动**、服务端从新位置重发段 —— 那笔段在 4K 档实测往返 7208ms(39.3MB),看门狗
 * 在 16:22:11.76 开枪,数据 16:22:10.07 就落地了,**只差 1.7 秒** ⇒ 一次正常 seek 被判成挂死整场重载。
 * 取 15s:4K 单笔往返 7.2~7.4s + 解析/交接,留一倍余量;真挂死仍被 15s 兜住。**只覆盖 seek**,不覆盖换档。
 */
private const val SeekStallGraceMs = 15_000L
// P11-99c:onPlayerError 重试独立预算(对齐 TV)——降级链 SABR→DASH→HLS 三级,2 次不够。
private const val MaxErrorAutoRetry = 3
// 空降助手阈值(镜像 TV PlayerScreen)
private const val AirJumpWarningLeadMs = 3_500L
private const val AirJumpCompletionToastSuppressMs = 1_500L
private const val AirJumpRewindResetThresholdMs = 2_000L
private const val AirJumpRewindResetLeadMs = 1_000L

/**
 * 2026-09-20:ExoPlayer `playbackState` 常量 → 状态名,供日志可读。
 *
 * 为什么值得为此加一个函数:本文件同时打两种重试计数(`errorRetryCount` 与 `autoRetryCount`)、
 * 又打裸 `playbackState` Int,复盘时极易读反 —— P11-135 就是既读反了状态(把 READY 当 BUFFERING)、
 * 又分不清是哪个计数器,白追一轮。
 */
private fun playbackStateName(state: Int): String = when (state) {
  Player.STATE_IDLE -> "IDLE"
  Player.STATE_BUFFERING -> "BUFFERING"
  Player.STATE_READY -> "READY"
  Player.STATE_ENDED -> "ENDED"
  else -> "UNKNOWN($state)"
}

private sealed interface MobilePlayerState {
  data object Loading : MobilePlayerState
  data class Ready(val info: PlaybackInfo) : MobilePlayerState
  data class Failed(val message: String) : MobilePlayerState
}

/**
 * 在线播放器缓存命中:按 bvid(YouTube 为 videoId)+ cid(分P)在下载库找「已可播」的下载项。
 * 匹配 isPlayable(媒体分件全 COMPLETED)的缓存,含纯音频下载(audio-only,video/muxed 均无):
 * 命中后由 buildLocalMediaSource 据 videoFile 是否为空决定播视频+音频或仅音频,不回落网络。
 * 部分下载/未完成回落在线。cid 匹配避免多 P 视频误用其它分P的缓存文件(下载存的是解析后真实 cid)。
 */
private suspend fun findCachedPlayable(
  downloadManager: com.kirin.mt.core.download.DownloadManager,
  bvid: String,
  cid: Long,
): DownloadWithItems? {
  val all = downloadManager.downloads.first()
  // 诊断:缓存未命中时,把查询参数与下载库实际内容打出来,定位是 videoId/cid 不匹配、
  // 状态未完成还是分件缺失。真机确认后删除(见记忆「先诊断拿证据再改」)。
  val hit = all.firstOrNull {
    it.download.videoId == bvid && it.download.cid == cid && it.isPlayable
  }
  if (hit == null && all.isNotEmpty()) {
    Log.i(MobilePlayerLogTag, "缓存未命中 query[bvid=$bvid cid=$cid] downloads=${all.size}: " +
      all.joinToString(" | ") { d ->
        "videoId=${d.download.videoId} cid=${d.download.cid} status=${d.status.key} " +
          "playable=${d.isPlayable} video=${d.videoPart != null} muxed=${d.muxedPart != null}"
      })
  }
  return hit
}

/**
 * 为缓存命中构造合成 [PlaybackInfo]:qualities 只含缓存清晰度(只读),tracks 空(本地源不走网络轨)。
 * bvid/cid/durationMs 正确,供 saveProgress/画质高亮/后台播放复用。
 */
private fun buildCachedPlaybackInfo(cached: DownloadWithItems, cid: Long, title: String, context: Context): PlaybackInfo {
  val qualityLabel = cached.download.qualityLabel.ifBlank { context.getString(R.string.mobile_player_cached) }
  val quality = PlaybackQuality(id = -1, description = qualityLabel)
  return PlaybackInfo(
    bvid = cached.download.videoId,
    cid = cid,
    title = title,
    durationMs = cached.download.durationMs,
    qualities = listOf(quality),
    selectedQuality = quality,
    videoTracks = emptyList(),
    audioTracks = emptyList(),
    headers = BiliPlaybackHeaders(sessData = null, biliJct = null),
  )
}

/**
 * 用本地已下载文件构建 MediaSource(镜像离线播放器):单文件(muxed)→ ProgressiveMediaSource,
 * 视频+音频两文件 → MergingMediaSource 现场 mux;纯音频下载(videoFile==null)→ 只播音频轨。
 * DefaultDataSource 走本地文件,无网络 headers。
 */
private fun buildLocalMediaSource(
  context: Context,
  downloadManager: com.kirin.mt.core.download.DownloadManager,
  cached: DownloadWithItems,
  mediaMetadata: androidx.media3.common.MediaMetadata,
): MediaSource {
  val (videoFile, audioFile) = downloadManager.playbackFiles(cached.download.id)
  val dataSourceFactory = DefaultDataSource.Factory(context)
  // 纯音频下载只有 audioFile:只播音频轨(镜像离线播放器 MobileOfflinePlayerScreen)。
  if (videoFile == null) {
    if (audioFile == null) throw IllegalStateException(context.getString(R.string.player_error_cache_missing))
    return ProgressiveMediaSource.Factory(dataSourceFactory)
      .createMediaSource(
        androidx.media3.common.MediaItem.Builder()
          .setUri(Uri.fromFile(audioFile))
          .setMediaMetadata(mediaMetadata)
          .build(),
      )
  }
  val videoItem = androidx.media3.common.MediaItem.Builder()
    .setUri(Uri.fromFile(videoFile))
    .setMediaMetadata(mediaMetadata)
    .build()
  val videoSource = ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(videoItem)
  return if (audioFile != null) {
    val audioSource = ProgressiveMediaSource.Factory(dataSourceFactory)
      .createMediaSource(androidx.media3.common.MediaItem.fromUri(Uri.fromFile(audioFile)))
    MergingMediaSource(videoSource, audioSource)
  } else {
    videoSource
  }
}

/**
 * 移动端触屏播放器(Phase 3 v1):复用 BiliTVNative 的 Media3/ExoPlayer 引擎
 * (PlaybackRepository.getPlaybackInfo → DASH/PGC MediaSource + PlayerDanmakuLayer),
 * 输入层换成触屏——点击切换控件、Slider 拖动 seek、播放/暂停/弹幕/返回。
 * 画质/倍速/弹幕设置弹窗留待 Phase 3 v2。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobilePlayerScreen(
  request: PlaybackRequest,
  playbackRepository: PlaybackRepository,
  youtubeHistoryStore: com.kirin.mt.core.youtube.YoutubeHistoryStore,
  /** 红果本地播放历史(P11-341):红果匿名端无服务端历史,起播/保存进度写这里。 */
  hongguoHistoryStore: com.kirin.mt.core.storage.HongguoHistoryStore,
  watchedStore: com.kirin.mt.core.storage.WatchedStore,
  autoDeleteWatchedCache: Boolean,
  danmakuSettingsStore: DanmakuSettingsStore,
  playbackHttpClient: OkHttpClient,
  cdnSelector: CdnSelector,
  playbackCodecPreference: PlaybackCodecPreference,
  /** P11-131/P11-133:YouTube 专用解码器(与 [playbackCodecPreference] 拆开,值域是 YouTube 自己的)。 */
  youtubePlaybackCodecPreference: YoutubeCodecPreference,
  playbackQualityPreference: PlaybackQualityPreference,
  playbackCdnPreference: PlaybackCdnPreference,
  youtubeDefaultQuality: YoutubeDefaultQuality,
  youtubeStartQuality: YoutubeStartQuality,
  bufferMaxMs: Int,
  airJumpAssistantEnabled: Boolean,
  videoRepository: VideoRepository,
  youtubePlaylistStore: com.kirin.mt.core.youtube.YoutubePlaylistStore,
  downloadManager: com.kirin.mt.core.download.DownloadManager,
  playQueue: List<VideoSummary> = emptyList(),
  onPlayVideo: (VideoSummary) -> Unit = {},
  onBack: () -> Unit,
  onOpenUpSpace: (mid: Long, ownerName: String, ownerFace: String) -> Unit = { _, _, _ -> },
  onOpenYoutubeChannel: (channelId: String, channelName: String) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val lifecycleOwner = LocalLifecycleOwner.current

  val danmakuSettings by danmakuSettingsStore.settings.collectAsState(
    initial = com.kirin.mt.core.player.DanmakuSettings(),
  )

  var playerState by remember { mutableStateOf<MobilePlayerState>(MobilePlayerState.Loading) }
  // alpha.49:YouTube 加载步骤提示(resolver/harvester 经 YoutubeLoadProgress 写入当前步骤)。
  // 独立于 playerState——初始加载、切画质/续播轮换都显示;播放就绪/失败时置 null 隐藏。
  val youtubeLoadStep by YoutubeLoadProgress.step.collectAsState()
  var displayTitle by remember { mutableStateOf(request.title) }
  var controlsVisible by remember { mutableStateOf(true) }
  var isPlaying by remember { mutableStateOf(false) }
  // 中途缓冲(STATE_BUFFERING)态:seek 后重载/网络抖动时为 true,驱动加载图标 + 强制显控制栏。
  // 区别于 playerState.Loading(仅初始加载);此态下 playerState 仍为 Ready。
  var isBuffering by remember { mutableStateOf(false) }
  var completionReported by remember { mutableStateOf(false) }
  var seekPreviewMs by remember { mutableStateOf<Long?>(null) }
  val playbackPositionState = remember { mutableLongStateOf(0L) }
  val playbackDurationState = remember { mutableLongStateOf(0L) }
  var danmakuSyncToken by remember { mutableLongStateOf(0L) }
  // error-retry 续播:onPlayerErrorChanged 记卡住时位置 + bump retryKey 重载源续播(不回退到 saved progress)。
  // autoResumePositionMs=-1L 表示无续播位(走 saved progress);>=0 时 launch effect 优先 seekTo 它。
  var retryKey by remember { mutableLongStateOf(0L) }
  var autoResumePositionMs by remember { mutableLongStateOf(-1L) }
  // alpha.52:SABR 源不可 seekTo(LENGTH_UNSET 双 init 崩)→ 中段 seek 走「重新起播」:记目标位置 + bump
  // sabrSeekReloadKey 重跑 loadRequest(fresh MediaSource + startMs=target,窗口内复用会话/跨窗口新 harvest)。
  // pendingSABRSeekMs 由 loadRequest 消费后置空,避免重复 seek。
  var pendingSABRSeekMs by remember { mutableStateOf<Long?>(null) }
  var sabrSeekReloadKey by remember { mutableIntStateOf(0) }
  var autoRetryCount by remember { mutableIntStateOf(0) }
  /**
   * P11-134:本会话是否已渲染过首帧。stall 看门狗的**档位开关**——未出首帧用宽限档
   * ([StartupStallThresholdMs]),出帧后用严格档([StallThresholdMs])。此前移动端只有一行日志、
   * 没有这个状态,故补一个。
   */
  var frameRendered by remember { mutableStateOf(false) }
  /**
   * P11-210:**真正起播 = 进过 `Player.STATE_READY`**(每轮加载重置)。
   *
   * 与 [frameRendered] 刻意分开:真机 2026-10-09 08:51(`logs_live_20261009_085228.log`,手选 2160p
   * 的 SABR 单轨会话)实证 —— 渲染器渲染了**首帧**(`onRenderedFirstFrame` 08:51:35.156),但播放器
   * **从未进 READY**(同场只有一个 ExoPlayer 实例,`onPlaybackStateChanged` 每次变化都打,8.2 秒里一次
   * 都没打),位置钉在 seek 落点 `pos=315669` 一动不动。那一帧只是 **seek 后的 preroll 渲染**。
   * 于是位置冻结看门狗从 25s 档掉到 8s 档开枪,而它在开枪前 1.4 秒刚收到一笔 36.5MB 的响应。
   * 起播未完成时该用宽限档 + 该 evict 慢会话,故这一块一律以本标志为准,不看 [frameRendered]。
   */
  var playbackStarted by remember { mutableStateOf(false) }
  // P11-99c:onPlayerError 专用重试预算(与 stall 看门狗分开,对齐 TV)——降级链三级需 3 击,isPlaying 清零。
  var errorRetryCount by remember { mutableIntStateOf(0) }
  var danmakuEntries by remember { mutableStateOf<List<com.kirin.mt.core.player.DanmakuEntry>>(emptyList()) }
  var fullscreen by rememberSaveable { mutableStateOf(false) }
  // 听视频模式(音频-only):禁用视频轨,只播音频。顶栏右上角耳机按钮切换。
  var audioOnly by rememberSaveable { mutableStateOf(false) }
  // P11-120:当前选中的字幕轨 id(null=关闭)。默认关闭且每个视频重置——字幕轨是懒加载轨,
  // 未选中时零请求(见 core/player/SubtitleTracks)。
  var selectedSubtitleTrackId by remember { mutableStateOf<Int?>(null) }
  val subtitleHttpClient = remember(playbackHttpClient) {
    SubtitleTracks.createShortTimeoutClient(playbackHttpClient)
  }
  // 画质/分P 切换:activeRequest 驱动 load effect(镜像 TV),metadata 供选集,selectedQualityId 供画质高亮
  var activeRequest by remember(request) { mutableStateOf(request) }
  var metadata by remember { mutableStateOf<PlaybackVideoMetadata?>(null) }
  // YouTube 视频详情(简介 Tab 数据源;YouTube 无 B 站 view 元数据,单独拉 /player videoDetails)
  var youtubeDetail by remember { mutableStateOf<YoutubeVideoDetail?>(null) }
  var youtubeDetailLoading by remember { mutableStateOf(false) }
  var selectedQualityId by remember { mutableStateOf<Int?>(null) }
  // 实际播放档位(随 onVideoSizeChanged 更新),用于画质菜单高亮——保证「显示=实际播放」。
  // 与 selectedQualityId(请求档,供重载 preferredQualityId)分离:Auto 自适应降档时显示跟随实际,
  // 但重载仍按请求档起播。
  var actualQualityId by remember { mutableStateOf<Int?>(null) }
  var playbackSpeed by remember { mutableFloatStateOf(1f) }
  var settingsSheet by remember { mutableStateOf(false) }
  // alpha.9X(恢复清晰度选择):底栏画质下拉菜单(挂在 HD 图标按钮上)
  var showQualityMenu by remember { mutableStateOf(false) }
  // P11-78(B站式横屏底栏):选集底部弹层 / 倍速下拉菜单(挂在横屏底栏文字按钮上)
  var showEpisodeSheet by remember { mutableStateOf(false) }
  var showSpeedMenu by remember { mutableStateOf(false) }
  // 底栏音轨下拉菜单(挂在音轨图标按钮上,仅 YouTube 多音轨视频显示)
  var showAudioMenu by remember { mutableStateOf(false) }
  // 下载清晰度选择对话框(底栏下载按钮打开)
  var showDownloadDialog by remember { mutableStateOf(false) }
  // 缓存命中:当前播放源是本地已下载文件(在线播放器命中缓存)。命中时跳过网络取流、
  // 清晰度只读、隐藏下载入口;简介/评论/弹幕仍走在线。
  var usingCachedPlayback by remember { mutableStateOf(false) }
  // TVBox 同源线路短路(P11-343):记录当前实际应用的远程 HLS 流与选集,仅 SourceTvbox 维护。
  var lastAppliedTvboxUrl by remember { mutableStateOf("") }
  var lastAppliedTvboxEpisode by remember { mutableStateOf(-1) }
  // 发送弹幕:底栏内联输入栏开关 / 文本 / 发送中。发在当前播放位置(progress 毫秒)。
  var danmakuInputActive by remember { mutableStateOf(false) }
  var danmakuInputText by remember { mutableStateOf("") }
  var danmakuSending by remember { mutableStateOf(false) }
  // 手势交互状态:横拖 seek 进行中 / 长按 2x 进行中 / 居中播放暂停反馈闪现
  var dragSeekActive by remember { mutableStateOf(false) }
  var speedBoostActive by remember { mutableStateOf(false) }
  // 用户主动暂停标志:驱动中央常驻暂停图标(区别于缓冲中/播放结束 isPlaying=false)
  var userPaused by remember { mutableStateOf(false) }
  // 中央暂停图标可见性:用户暂停时显示,5s 无操作自动隐藏(见 pauseIndicatorEffect)。
  var showPauseIndicator by remember { mutableStateOf(false) }
  // 用户操作计数:每次手势(点击/拖动/长按)递增,重启暂停图标隐藏计时。
  var pauseInteractionToken by remember { mutableIntStateOf(0) }
  // 拖拽 seek 起点记录的播放意图:松手 seek 后若之前在播放则恢复,避免拖拽后意外暂停
  var wasPlayingBeforeSeek by remember { mutableStateOf(false) }
  // 竖滑亮度/音量:气泡(左半=亮度☀/右半=音量🔊)+ 百分比,松手 800ms 后隐藏;调节器见 MobilePlayerVerticalGesture.kt
  val verticalGestureController = remember(context) {
    context.findActivity()?.let { PlayerVerticalGestureController(it) }
  }
  var verticalBubbleSide by remember { mutableStateOf<VerticalDragSide?>(null) }
  var verticalBubbleFraction by remember { mutableFloatStateOf(0f) }
  var verticalBubbleHideJob by remember { mutableStateOf<Job?>(null) }
  // 诊断:最近一次 routeSeek 的时间戳(毫秒),用于 ENDED 时区分"自然播完"还是"seek 到末尾误触"
  var lastSeekAtMs by remember { mutableLongStateOf(0L) }
  // P11-203:seek 后的 stall 判死宽限截止时刻(elapsedRealtime,与进度轮询的 nowMs 同钟)。见 [SeekStallGraceMs]。
  var seekStallGraceUntilMs by remember { mutableLongStateOf(0L) }
  // 空降助手(AirJump):SponsorBlock 风格自动跳过广告/片头/片尾段,镜像 TV PlayerScreen
  var airJumpSegments by remember { mutableStateOf<List<AirJumpSegment>>(emptyList()) }
  var warnedAirJumpIds by remember { mutableStateOf<Set<String>>(emptySet()) }
  var skippedAirJumpIds by remember { mutableStateOf<Set<String>>(emptySet()) }
  var lastAirJumpPositionMs by remember { mutableLongStateOf(0L) }
  // 推荐视频(相关视频):按 bvid 拉,简介 Tab 内列出,点击切播
  var relatedVideos by remember { mutableStateOf<List<VideoSummary>>(emptyList()) }
  // 从后台返回(ON_RESUME)时自增,作为手势 pointerInput 的 key,使手势协程在每次回前台时重新启动。
  // 避免后台/前台切换导致 SurfaceView/DanmakuView 重建后手势协程在 awaitFirstDown 处卡死、点击无响应。
  var resumeTick by remember { mutableIntStateOf(0) }

  // 布局三态:
  //  fullscreen → 沉浸式铺满,无简介
  //  !fullscreen && !userPaused(播放中) → 视频居中(上下留黑)+ 底栏完整简介(无Tab/无控制栏/无顶栏)
  //  !fullscreen && userPaused(暂停)  → 16:9 视频 + 简介/评论 Tab 分栏
  // 用 !userPaused 而非 isPlaying 判定播放态:缓冲/播放结束 userPaused 仍 false,保持 PLAYING 布局不抖。
  val isPlayingInline = !fullscreen && !userPaused
  val isPausedSplit = !fullscreen && userPaused
  val playerFillsScreen = fullscreen   // 仅手动全屏铺满
  // 全屏切换(仅手动 fullscreen):跟随设备方向 + 隐藏系统栏(沉浸);
  // 居中播放(非全屏)不动方向/系统栏,保持竖屏 + 系统栏可见。退出/关播放器恢复,避免主页卡横/竖屏。
  // SENSOR 跟随设备传感器切横/竖屏,不依赖系统"自动旋转"开关——用户调转手机必生效;
  // configChanges 已声明 orientation,旋转不重建 Activity,ExoPlayer 与 fullscreen 状态均存活。
  DisposableEffect(fullscreen) {
    val activity = context.findActivity()
    if (activity != null) {
      val controller = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
      if (fullscreen) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
          WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      } else {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
      onDispose {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    } else {
      onDispose {}
    }
  }

  // alpha.9X(ceiling 滞回):抽成命名实例——既给 ExoPlayer 做带宽计(ABR 选轨),又传给 SabrMediaSource.
  // alpha.9X(带宽驱动选档,对齐 PlayerScreen):包装成 SabrBandwidthMeter,getBitrateEstimate 返回
  // SabrMediaFetcher 实测真实带宽(中位数)——DefaultBandwidthMeter 被 SabrDataSource 内存读样本污染不可信,
  // 媒体3 原生 ABR 拿到可信带宽才能按真实网速升降档(不再需要 exclude/force 补丁)。
  val bandwidthMeter = remember {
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
    // alpha.9X(对齐 PlayerScreen):YouTube SABR Auto 升档——H264+VP9 混合 TrackGroup 默认不进一条
    // adaptive selection(坍缩成 1 轨永不升档)。显式 DefaultTrackSelector 开视频混合 mime + 非无缝 + 多自适应。
    // alpha.9Y(分辨率优先选档,对齐 PlayerScreen):媒体3 原生按 bitrate 选档会被 YouTube bitrate/height
    // 错位卡在 1080p 不升。注入按 height 选档的自定义 selection,带宽只当门槛。
    val trackSelector = DefaultTrackSelector(context, abrSelectionFactory)
    trackSelector.setParameters(
      DefaultTrackSelector.Parameters.Builder()
        .setAllowVideoMixedMimeTypeAdaptiveness(true)
        .setAllowVideoNonSeamlessAdaptiveness(true)
        .setAllowMultipleAdaptiveSelections(true)
        // alpha.97(修「Auto 永不升过 1080p」根因):base 默认 isViewportSizeLimitedByPhysicalDisplaySize=true
        // (media3-common TrackSelectionParameters.Builder 默认块),selectVideoTrack 会无视 viewportWidth=MAX
        // 直接拿物理屏尺寸当视口(Util.getCurrentDisplayModeSize)→ 超屏分辨率(1440p/2160p)的
        // isSuitableForViewport=false → 失去 ADAPTIVE 资格,恒 sel=false 永不升档(真机 YtSabrTracks 证实
        // 14 轨全 sup=true 但 308/315 恒不进 selection)。clearViewportSizeConstraints 同时置该开关 false,
        // 解除物理屏隐性视口约束——ABR 是否升高档全交给带宽(SabrBandwidthMeter 实测)与 HeightAware 选档。
        .clearViewportSizeConstraints()
        .build()
    )
    ExoPlayer.Builder(context)
      // P11-230:**移动端刻意不挂"高档缓冲上限"**(用户口径:移动端内存够)—— 上限只上 TV(BRAVIA 等
      // 盒子,`largeHeap` 448MB 上 4K 的 50s 样本缓冲 ≈180MB 会把堆吃到 0% free、GC 暂停 26~29ms)。
      // P11-303:读前量门槛只对 SABR(YouTube)生效 —— SabrAbrMemory 是单例、样本 15 分钟内有效,
      // 若全局接线,B站/直播/TVBox 在看完 YouTube 后会继承 SABR 门槛(含 P11-302 draining 状态)。
      // 非 SABR 源返回 0 = 不改 media3 原生行为。
      .setLoadControl(createTvPlaybackLoadControl(bufferMaxMs) {
        if (activeRequest.isYoutube) SabrAbrMemory.readAheadMinBufferUs() else 0L
      })
      // 后台播放优化: 别的应用抢音频资源抢自动暂停,焦点回来→自动续播;
      // 耳机/蓝牙音频设备断开(AUDIO_BECOMING_NOISY)→自动暂停。Media3 内部管理焦点
      // 请求/放弃与 becoming-noisy receiver 的注册/反注册(随 player release 自动清理)。
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(C.USAGE_MEDIA)
          .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
          .build(),
        /* handleAudioFocus = */ true,
      )
      .setHandleAudioBecomingNoisy(true)
      .setTrackSelector(trackSelector)
      // 起始挡位:seed 初始带宽估计到目标档码率/0.7 → 目标挡命中起始档,之后带宽实测自然爬升。
      // (media3 1.10.0 初始选轨纯带宽驱动,resolver 挪 index0 无效;同一 [bandwidthMeter] 实例复用给
      // SabrMediaSource.Factory 读带宽估计做 ceiling 放宽判定。)
      .setBandwidthMeter(bandwidthMeter)
      .build()
  }

  fun saveAndReportProgress(progressSecondsOverride: Int? = null) {
    val ready = playerState as? MobilePlayerState.Ready ?: return
    val info = ready.info
    val positionMs = player.currentPosition.coerceAtLeast(0L)
    val durationMs = player.duration.takeIf { it > 0 } ?: info.durationMs
    // 播放到结尾(距末尾 2s 内)视为「已看完」,写入本地 watched 集合供卡片右下角标角标。
    // 直播/IPTV/TVBox/红果(bvid 为合成 key 或空串)时长语义不同,不标记。幂等写入。
    val reachedEnd = !activeRequest.isLive && !activeRequest.isIptv && !activeRequest.isTvbox &&
      durationMs > 0 && positionMs >= durationMs - PlaybackCompletedToleranceMs
    scope.launch {
      if (reachedEnd) {
        runCatching { watchedStore.markCompleted(info.bvid) }
        // 已看完自动删除缓存:删该视频的下载文件。开关仅移动端。实际删了才 Toast 反馈。
        if (autoDeleteWatchedCache) {
          val deleted = runCatching { downloadManager.deleteByVideoId(info.bvid) }.getOrDefault(0)
          if (deleted > 0) {
            Toast.makeText(context, context.getString(R.string.player_auto_delete_watched_cache), Toast.LENGTH_SHORT).show()
          }
        }
      }
      // 本地进度保存保留（B 站按 videoId 也能续播）；B 站 heartbeat 仅 B 站视频上报。
      runCatching { playbackRepository.saveProgress(info.bvid, info.cid, positionMs, durationMs) }
      // YouTube 播放历史：同步更新本地历史列表的进度（断电续播 + 历史 tab 展示）。
      if (activeRequest.isYoutube) {
        runCatching {
          youtubeHistoryStore.updatePosition(
            videoId = info.bvid,
            positionMs = positionMs,
            durationMs = durationMs,
          )
        }
      }
      // 红果本地历史(P11-341):同步更新进度与真实时长(起播时 duration 未知,这里回填)。
      if (activeRequest.source == SourceHongguo && activeRequest.hongguoSeriesId.isNotBlank()) {
        runCatching {
          hongguoHistoryStore.updatePosition(
            seriesId = activeRequest.hongguoSeriesId,
            positionMs = positionMs,
            durationMs = durationMs,
          )
        }
      }
      if (!activeRequest.isYoutube && !activeRequest.isTvbox) {
        val progressSeconds = progressSecondsOverride
          ?: (positionMs / 1000L).toInt()
        runCatching {
          playbackRepository.reportProgress(
            bvid = info.bvid,
            cid = info.cid,
            progressSeconds = progressSeconds,
            epId = activeRequest.epId,
            seasonId = activeRequest.seasonId,
            subType = activeRequest.subType,
            aid = activeRequest.aid,
          )
        }
      }
    }
  }

  // 播放/暂停切换:对齐 TV togglePlayback() 语义——暂停显控件 + 中央常驻暂停图标、
  // 播放隐控件 + 隐中央图标。isPlaying 异步回写,这里用调用前的值判断"即将进入"的状态。
  fun togglePlayback() {
    val willPlay = !isPlaying
    if (willPlay) player.play() else player.pause()
    // 非全屏:栏常驻,不随播放/暂停变;全屏:对齐沉浸式,播放隐/暂停显。
    if (fullscreen) controlsVisible = !willPlay
    userPaused = !willPlay
  }

  // 听视频模式(音频-only)切换:禁用/启用视频轨。禁用后 ExoPlayer 不再下载/解码视频段,只播音频。
  // 对三种源都成立:B站 DASH / PGC 合并流走标准 Media3 轨道选择;YouTube SABR 单流由
  // SabrMediaPeriod 释放被禁用的视频流 + SabrMediaFetcher 退化为纯音频拉取。
  fun toggleAudioOnly() {
    audioOnly = !audioOnly
    player.setTrackSelectionParameters(
      player.trackSelectionParameters.buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, audioOnly)
        .build(),
    )
    Toast.makeText(
      context,
      if (audioOnly) context.getString(R.string.player_listen_mode_on)
      else context.getString(R.string.player_listen_mode_off),
      Toast.LENGTH_SHORT,
    ).show()
  }

  // 分享视频:bvid 优先,无 bvid 用 av{aid};文本=标题+换行+链接。
  // 分享 text/plain 的 bilibili URL:微信/QQ 识别 bilibili.com 域名自动生成可点击的富链接卡片
  // (封面+标题+描述),点击跳转——对齐 B 站官方分享。不要用 image/* 分享封面图:微信只发图、
  // 忽略文本,点击不能跳转(曾误改,已回退)。
  fun shareVideo() {
    val bvid = activeRequest.bvid
    val url = when {
      bvid.isNotBlank() -> "https://www.bilibili.com/video/$bvid"
      activeRequest.aid > 0L -> "https://www.bilibili.com/video/av${activeRequest.aid}"
      else -> return
    }
    val shareText = buildString {
      if (displayTitle.isNotBlank()) {
        append(displayTitle)
        append('\n')
      }
      append(url)
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, shareText)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_video))) }
  }

  /**
   * alpha.52:SABR 源中段 seek 路由——progressive 直链 SABR 源 LENGTH_UNSET,Media3 原生 seekTo
   * 会重开 DataSource 喂双 init 致 MatroskaExtractor "Multiple Segment elements not supported" 崩。
   * 故 SABR seek 改走「重新起播」:记 pendingSABRSeekMs + bump sabrSeekReloadKey 重跑 loadRequest
   * (fresh MediaSource → fresh extractor → 单 init;目标经 startMs 透传进 sabr:// URL,resolver 按
   * 窗口锚定,窗口内复用会话/跨窗口新 harvest)。非 SABR(B站等)保持直接 player.seekTo。
   */
  fun routeSeek(targetMs: Long) {
    val maxMs = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
    // 进度条末端误触防护:目标落在末尾 3s 内退到结束前 3s,避免 seekTo(末尾)→STATE_ENDED 误触发自动连播切下一集
    // (播放列表场景误触进度条最末会跳到下一集)。SABR 中段 seek 照常,仅末端寻址受限。
    val clamped = if (maxMs > 0L && maxMs != Long.MAX_VALUE) {
      val upper = (maxMs - 3000L).coerceAtLeast(0L)
      targetMs.coerceIn(0L, upper)
    } else {
      targetMs
    }
    lastSeekAtMs = System.currentTimeMillis()
    // P11-203:两条分支都会让「位置停在目标点等数据」——置一次 stall 判死宽限,别把重新缓冲判成挂死。
    seekStallGraceUntilMs = android.os.SystemClock.elapsedRealtime() + SeekStallGraceMs
    Log.i(MobilePlayerLogTag, "routeSeek target=$targetMs maxMs=$maxMs clamped=$clamped")
    if ((playerState as? MobilePlayerState.Ready)?.info?.isSabrProgressive() == true) {
      pendingSABRSeekMs = clamped
      sabrSeekReloadKey++
    } else {
      player.seekTo(clamped)
    }
  }

  // 空降助手:进度轮询每 tick 调用,命中段 seek 到段末,入段前预警,回退重置去重(镜像 TV)
  fun handleAirJumpPosition(currentPositionMs: Long) {
    if (!airJumpAssistantEnabled || seekPreviewMs != null || airJumpSegments.isEmpty()) {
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
      val duration = player.duration.takeIf { it > 0L } ?: 0L
      val targetPositionMs = hitSegment.endMs.coerceIn(
        0L,
        duration.takeIf { it > 0L } ?: hitSegment.endMs,
      )
      skippedAirJumpIds = skippedAirJumpIds + hitSegment.id
      warnedAirJumpIds = warnedAirJumpIds + hitSegment.id
      routeSeek(targetPositionMs)
      playbackPositionState.longValue = targetPositionMs
      danmakuSyncToken += 1L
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

  // 计算自动连播的下一集:播放列表(playQueue)有下一项则取下一项,否则按 metadata.pages 取下一分P
  // (镜像 TV PlayerCompletionPlanner),都没有则返回 null(不连播)。
  fun computeNextRequest(): PlaybackRequest? {
    val queueNext = if (playQueue.size > 1) {
      val cur = playQueue.indexOfFirst { it.bvid == activeRequest.bvid }
      if (cur in 0 until playQueue.lastIndex) playQueue[cur + 1] else null
    } else null
    val next = queueNext?.toPlaybackRequest()
      ?: activeRequest.nextEpisodeCompletion(metadata, selectedQualityId)?.request
    Log.i(
      MobilePlayerLogTag,
      "computeNextRequest playQueue.size=${playQueue.size} curBvid=${activeRequest.bvid} queueNext=${queueNext?.bvid} next=${next?.bvid}",
    )
    return next
  }

  // 起始挡位(alpha.9X):起播阶段用 selector maxVideoSize 把 ABR 临时卡在起始档,首帧渲染
  // (onRenderedFirstFrame)后松开,ABR 在「默认画质上限」的轨道组里爬到默认画质。仅 SABR 应用。
  // 声明须在 loadRequest(其 prepare 卡档处引用)之前。
  var startQualityRelaxed by remember { mutableStateOf(false) }

  /**
   * 续播起点。上次已播到结尾(距末尾 [PlaybackCompletedToleranceMs] 内)时改为从 0 起播:
   * 清除卡片「已看完」角标,并把本地进度重置到 0(否则中途退出后再进又跳回尾部立刻结束)。
   * 返回 null 表示该 bvid/cid 没有本地进度,调用方回落到 `request.startPositionMs`。
   */
  suspend fun resolvedStartPositionMs(bvid: String, cid: Long): Long? {
    val saved = runCatching { playbackRepository.getSavedProgress(bvid, cid) }.getOrNull() ?: return null
    if (!saved.isCompleted) return saved.positionMs
    runCatching { watchedStore.remove(bvid) }
    runCatching { playbackRepository.saveProgress(bvid, cid, positionMs = 0L, durationMs = saved.durationMs) }
    Log.i(MobilePlayerLogTag, "已看完再次播放,从头开始 bvid=$bvid cid=$cid savedPos=${saved.positionMs}ms")
    return 0L
  }

  // 加载(镜像 TV PlayerScreen 的 load 序列)。抽成独立 suspend 函数,使自动连播/用户切集/切画质
  // 都能在"不依赖 Compose 重组"的协程作用域里直接调用——后台播放时帧时钟暂停、重组被推迟,
  // 若仍靠 LaunchedEffect(activeRequest) 触发加载,后台播完当前视频后下一集永远不会加载。
  suspend fun loadRequest(request: PlaybackRequest) {
    Log.i(
      MobilePlayerLogTag,
      "loadRequest bvid=${request.bvid} cid=${request.cid} quality=${request.preferredQualityId} startPos=${request.startPositionMs}",
    )
    playerState = MobilePlayerState.Loading
    completionReported = false
    // P11-134:新一轮加载 = 首帧还没来。看门狗据此切回起播宽限档。
    frameRendered = false
    // P11-210:同上——真正起播要重新等 READY(preroll 首帧不算)。
    playbackStarted = false
    userPaused = false
    seekPreviewMs = null
    playbackPositionState.longValue = 0L
    playbackDurationState.longValue = 0L
    danmakuEntries = emptyList()
    activeRequest = request
    player.clearMediaItems()
    try {
      // YouTube/TVBox 无 B 站 view/metadata/cid，跳过 B 站元数据与 cid 解析。
      // TVBox 点播:线路表在 request.iptvUrls,元数据/分P/B站 cid 解析全跳过(对齐 YouTube 路径)。
      val isYoutube = request.isYoutube
      val skipBiliMetadata = isYoutube || request.isTvbox
      // TVBox:合成元数据(分P=当前线路分集)供选集列表/自动连播;B站 metadata 不拉。
      val videoMetadata = if (skipBiliMetadata) {
        if (request.isTvbox) tvboxSyntheticMetadata(request) else null
      } else runCatching { playbackRepository.getVideoMetadata(request) }.getOrNull()
      metadata = videoMetadata
      // YouTube 简介 Tab 单独拉 /player videoDetails（view/metadata 走 B 站，YouTube 无）。
      youtubeDetailLoading = isYoutube
      youtubeDetail = if (isYoutube) runCatching { videoRepository.getYoutubeVideoDetail(request.bvid) }.getOrNull() else null
      youtubeDetailLoading = false
      val cid = if (skipBiliMetadata) {
        0L
      } else {
        request.cid.takeIf { it > 0L }
          ?: videoMetadata?.cid?.takeIf { it > 0L }
          ?: playbackRepository.resolveCid(request.bvid)
      }
      if (cid <= 0L && !skipBiliMetadata) {
        playerState = MobilePlayerState.Failed(context.getString(R.string.player_error_missing_cid))
        return
      }
      // 红果 cid 恒 0，弹幕改走 series + 当前选集 vid；B 站仍走 cid。
      suspend fun loadDanmakuFor(request: PlaybackRequest, cid: Long) {
        if (!danmakuSettings.enabled) return
        if (request.source == SourceHongguo) {
          val series = request.hongguoSeriesId
          val episode = request.currentHongguoEpisodeId()
          if (series.isNotBlank() && episode.isNotBlank()) {
            danmakuEntries = runCatching {
              playbackRepository.getHongguoDanmaku(series, episode)
            }.getOrDefault(emptyList())
          }
        } else if (cid > 0L) {
          danmakuEntries = runCatching { playbackRepository.getDanmaku(cid) }.getOrDefault(emptyList())
        }
      }
      val resolvedRequest = request.withResolvedMetadata(metadata = videoMetadata, cid = cid)
      // 用解析后的真实 cid 回写 activeRequest:下载/相关/分享等复用 activeRequest 的地方都要带 cid,
      // 否则 activeRequest 停留在原始 request(cid=0),下载对话框把它带进 playurl 会 -400 请求错误。
      // (播放内部走 resolvedRequest 所以能播;下载走 activeRequest 就一直带 cid=0。对齐 BV:官方恒用已解析 cid)
      activeRequest = resolvedRequest
      displayTitle = resolvedRequest.title.ifBlank { request.title }
      // 缓存命中:在线播放器命中已下载视频 → 视频区播本地文件,跳过网络取流(getPlaybackInfo)。
      // 简介/评论/弹幕仍走在线(上方已加载 metadata/youtubeDetail,下方弹幕照常),与在线播放一致。
      val cachedPlayback = findCachedPlayable(downloadManager, request.bvid, cid)
      if (cachedPlayback != null) {
        usingCachedPlayback = true
        val cachedInfo = buildCachedPlaybackInfo(cachedPlayback, cid, displayTitle, context)
        Log.i(MobilePlayerLogTag, "缓存命中: videoId=${cachedInfo.bvid} cid=$cid quality='${cachedInfo.selectedQuality.description}' qualities=${cachedInfo.qualities.size}")
        selectedQualityId = cachedInfo.selectedQuality.id
        actualQualityId = cachedInfo.selectedQuality.id
        val startPositionMs = resolvedStartPositionMs(cachedInfo.bvid, cachedInfo.cid)
          ?: request.startPositionMs
        // 后台播放 MediaStyle 通知封面:下载 coverUrl bytes(IO),失败忽略。
        val coverBytes = request.coverUrl.takeIf { it.isNotEmpty() }?.let { url ->
          runCatching {
            withContext(Dispatchers.IO) {
              playbackHttpClient.newCall(okhttp3.Request.Builder().url(url).build()).execute()
                .use { resp -> resp.body?.bytes() }
            }
          }.getOrNull()
        }
        val mediaMetadata = androidx.media3.common.MediaMetadata.Builder()
          .setTitle(displayTitle)
          .setArtist(request.ownerName)
          .apply { if (coverBytes != null) setArtworkData(coverBytes, androidx.media3.common.MediaMetadata.PICTURE_TYPE_FRONT_COVER) }
          .build()
        val localSource = buildLocalMediaSource(context, downloadManager, cachedPlayback, mediaMetadata)
        player.setMediaSource(localSource)
        player.prepare()
        // 听视频模式:新 MediaSource prepare 会重置轨道选择为全开,需重新禁用视频轨。
        if (audioOnly) {
          player.setTrackSelectionParameters(
            player.trackSelectionParameters.buildUpon()
              .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
              .build(),
          )
        }
        player.setPlaybackSpeed(playbackSpeed)
        if (startPositionMs > 0L) {
          player.seekTo(startPositionMs)
          playbackPositionState.longValue = startPositionMs
          danmakuSyncToken += 1L
        }
        player.playWhenReady = true
        playerState = MobilePlayerState.Ready(cachedInfo)
        // alpha.49:播放就绪,隐藏加载步骤提示。
        YoutubeLoadProgress.clear()
        // YouTube 起播即写入播放历史(与在线路径一致)。
        if (isYoutube) {
          runCatching {
            youtubeHistoryStore.recordPlay(
              com.kirin.mt.core.youtube.YoutubeHistoryEntry(
                videoId = cachedInfo.bvid,
                title = cachedInfo.title,
                channelName = request.ownerName,
                channelId = request.channelId,
                // 对齐 LibreTube + TV:头像取权威源。YouTube 的 activeRequest.ownerFace 恒空
                // (withResolvedMetadata 对 YouTube metadata=null 填不了),权威头像在
                // youtubeDetail.channelAvatarUrl(/player→NewPipe uploaderAvatars 已填);B站走 activeRequest。
                channelAvatarUrl = youtubeDetail?.channelAvatarUrl?.takeIf { it.isNotBlank() }
                  ?: activeRequest.ownerFace.ifBlank { request.ownerFace },
                thumbnailUrl = request.coverUrl,
                durationMs = cachedInfo.durationMs,
                positionMs = startPositionMs,
                lastPlayedAtMs = System.currentTimeMillis(),
                pubdate = request.pubdate,
              ),
            )
          }
        }
        // 弹幕(与在线路径一致；红果走 series/vid)。
        loadDanmakuFor(request, cid)
        return
      }
      usingCachedPlayback = false
      val info = playbackRepository.getPlaybackInfo(
        request = resolvedRequest,
        codecPreference = playbackCodecPreference,
        qualityPreference = playbackQualityPreference,
        youtubeDefaultQuality = youtubeDefaultQuality,
        youtubeStartQuality = youtubeStartQuality,
        // P11-131:YouTube 走自己那份解码器;B站 路径在 repository 内部仍用 codecPreference。
        youtubeCodecPreference = youtubePlaybackCodecPreference,
      )
      // 自动态(YouTube 未锁档)不把解析出的起始档写回 selectedQualityId,否则连播/切集会把
      // 「自动」固化成那一档(selectedQualityId 一路带进下一个请求)。
      selectedQualityId = if (resolvedRequest.isYoutube && resolvedRequest.preferredQualityId == null) {
        null
      } else {
        info.selectedQuality.id
      }
      actualQualityId = info.selectedQuality.id
      // 同源线路短路(P11-343):镜像站的多条线路常解析出同一条 m3u8,切线路重载只会白白
      // 断流重缓冲、画面毫无变化(2026-11-20 真机「切不动」)。目标 URL == 在播 URL、选集
      // 未变且播放器健在 → 保留当前播放直接返回(上方档位与 activeRequest 已更新,面板跟随)。
      if (request.source == SourceTvbox &&
        info.remoteHlsManifestUrl != null &&
        info.remoteHlsManifestUrl == lastAppliedTvboxUrl &&
        request.tvboxEpisodeIndex == lastAppliedTvboxEpisode &&
        (player.playbackState == Player.STATE_READY ||
          player.playbackState == Player.STATE_BUFFERING)
      ) {
        Log.i(
          MobilePlayerLogTag,
          "tvbox 同源线路,跳过重载: url=${info.remoteHlsManifestUrl} episode=${request.tvboxEpisodeIndex}",
        )
        return
      }
      // 允许 audioTracks 为空：仅当视频轨是合并 progressive 流(如 YouTube itag 18/22,音视频一体),
      // 或远程 manifest 兜底(DASH/HLS manifest 自带 A/V 轨,dummy 视频轨非 progressive 但 audioTracks 合法为空)。
      if (info.videoTracks.isEmpty() || (info.audioTracks.isEmpty() && !info.videoTracks.first().isProgressive && !info.hasRemoteManifest())) {
        playerState = MobilePlayerState.Failed(context.getString(R.string.player_error_empty_tracks))
        return
      }
      // CDN 选择
      val resolvedVideo = info.videoTracks.map { track ->
        val sel = cdnSelector.select(track, playbackCdnPreference)
        track.copy(baseUrl = sel.primaryUrl, backupUrls = sel.fallbackUrls)
      }
      val resolvedAudio = info.audioTracks.map { track ->
        val sel = cdnSelector.select(track, playbackCdnPreference)
        track.copy(baseUrl = sel.primaryUrl, backupUrls = sel.fallbackUrls)
      }
      val effectiveInfo = info.copy(videoTracks = resolvedVideo, audioTracks = resolvedAudio)
      // alpha.52:SABR 中段 seek 目标优先(重跑 loadRequest),绕过 saved progress 避免回退到更旧位置。
      val pendingSABRSeek = pendingSABRSeekMs
      pendingSABRSeekMs = null
      var startSource = "savedOrRequest"
      val autoResume = autoResumePositionMs
      val startPositionMs = when {
        pendingSABRSeek != null -> {
          startSource = "pendingSeek"
          pendingSABRSeek
        }
        // error-retry 续播:优先用卡住时的当前位置,而非 saved progress(可能更旧)。
        autoResume >= 0L -> {
          startSource = "autoResume"
          autoResumePositionMs = -1L
          autoResume
        }
        // ── P11-389:请求自带播放头(手动切清晰度/切音轨)= 权威,不许被 saved progress 覆盖 ──────
        // 真机 r2471 23:19:10:`点清晰度 点=298 '720p'` → `loadRequest startPos=1237306`,
        // 但生效续播点被取成 saved progress 1230118 ⇒ **倒退 7.2 秒**。TV 端 P11-334 起就是
        // 「preferredQualityId != null || forceStartPosition ⇒ 用请求里的位置」,移动端一直没接。
        // forceStartPosition=false 时才由 saved progress 决定续播点(浏览页直接点开就是这条);
        // true 表示「请求里这个值就是权威」,包括 0 = 从头播(选集切换 `startPositionMs=0L` 就靠它)。
        request.forceStartPosition -> {
          startSource = "forceStart"
          request.startPositionMs
        }
        else -> resolvedStartPositionMs(info.bvid, info.cid) ?: request.startPositionMs
      }
      // P11-388(日志):上面入口那行打的是 request.startPositionMs(请求字段),不是真正生效的续播点;
      // 真机 r2470 手切 1440p 后 stall 重载,入口打印 startPos=258600 而实际续播 289506,
      // 复盘时会被误读成「回退 31 秒」。这里把有效值与来源单列一行。
      Log.i(
        MobilePlayerLogTag,
        "续播点: request=${request.startPositionMs} → effective=$startPositionMs src=$startSource",
      )
      // alpha.34:SABR 源不可 seek(LENGTH_UNSET)。把续播点 startMs 透传进 sabr:// URL,
      // 让 DataSource 首段按 playerTimeMs=startMs 从续播点发段(协议层续播),并在下方跳过
      // ExoPlayer.seekTo(否则 seek 取消 fetch 重开 DataSource,init 喂两遍给 MatroskaExtractor
      // → "Multiple Segment elements not supported" 崩)。
      val sabrEffectiveInfo = if (startPositionMs > 0L && effectiveInfo.isSabrProgressive()) {
        effectiveInfo.copy(
          videoTracks = effectiveInfo.videoTracks.map { it.copy(baseUrl = appendSabrStartMs(it.baseUrl, startPositionMs)) },
          audioTracks = effectiveInfo.audioTracks.map { it.copy(baseUrl = appendSabrStartMs(it.baseUrl, startPositionMs)) },
        )
      } else effectiveInfo
      // 后台播放 MediaStyle 通知封面:下载 coverUrl bytes(IO),失败忽略。
      val coverBytes = request.coverUrl.takeIf { it.isNotEmpty() }?.let { url ->
        runCatching {
          withContext(Dispatchers.IO) {
            playbackHttpClient.newCall(okhttp3.Request.Builder().url(url).build()).execute()
              .use { resp -> resp.body?.bytes() }
          }
        }.getOrNull()
      }
      val metadata = androidx.media3.common.MediaMetadata.Builder()
        .setTitle(displayTitle)
        .setArtist(request.ownerName)
        .apply { if (coverBytes != null) setArtworkData(coverBytes, androidx.media3.common.MediaMetadata.PICTURE_TYPE_FRONT_COVER) }
        .build()
      // alpha.27:包一层 SabrAwareDataSourceFactory——sabr:// URI(YouTube SABR 流)交 SabrStreamingDataSource
      //(走 SabrStreamRegistry 查表 + SabrClient 驱动 init/seg),其余 http/https(B站 + YouTube 回退)走 OkHttp。
      // 红果 App 端：改用 HongguoDataSource 边读边解 CENC，首帧不再等整集下载；
      // 其余来源（B 站/YouTube/网页红果）仍走原来的 OkHttp 数据源。
      val dataSourceFactory: DataSource.Factory =
        sabrEffectiveInfo.hongguoStream?.let { HongguoDataSource.Factory(it) }
          ?: DefaultDataSource.Factory(
            context,
            SabrAwareDataSourceFactory(
              BiliMediaDataSourceFactory(client = playbackHttpClient, headers = sabrEffectiveInfo.headers).create(),
            ),
          )
      // alpha.59(Phase 2 DASH):SABR 轨 isSabrDash=true(segmentBase 仍 null → isProgressive 为 true),
      // 须排除走 DASH 分支(SegmentTemplate MPD + SabrDashDataSource 逐段拉),而非 progressive MergingMediaSource。
      // alpha.64(单流移植):isSabrSingle=true → 走自定义 SabrMediaSource(单流,修 60s 断崖 + A/V 同步 + 后台音频)。
      val mediaSource: MediaSource = if (sabrEffectiveInfo.isSabrSingle()) {
        val sid = SabrStreamRegistry.getByVideoId(sabrEffectiveInfo.bvid)
        val entry = SabrStreamRegistry.getEntryByVideoId(sabrEffectiveInfo.bvid)
        if (sid == null || entry == null) {
          throw IllegalStateException("SABR single-stream session not found for ${sabrEffectiveInfo.bvid}")
        }
        val fetcher = SabrMediaFetcher(entry, playbackHttpClient)
        // P11-215(见 docs/youtube-web-sabr.md §5.11.29):把**本次播放的续播位置**种进 fetcher。
        // 会话的第一个 SABR 请求是 init/bootstrap(我们提前发的,为拿 FORMAT_INITIALIZATION_METADATA),
        // 它早于任何 getNextChunk ⇒ media3 那时还给不出有效位置(seek 未落定)⇒ 位置锚失效 ⇒
        // 服务端从 seg 0 推、首包一半到全部作废(真机 dev.r2154:49.9MB/29.3 秒)。这里给的是我们**已知**的值。
        fetcher.noteSessionStartPositionMs(startPositionMs)
        val manifest = SabrManifest.fromSession(entry.session, sabrEffectiveInfo)
        val sabrItem = androidx.media3.common.MediaItem.Builder()
          .setUri(manifest.sabrUrl)
          .setMediaMetadata(metadata)
          .build()
        SabrMediaSource.Factory(manifest, fetcher, sid, bufferMaxMs.toLong(), bandwidthMeter)
          .setLoadErrorHandlingPolicy(SabrLoadErrorHandlingPolicy()) // P11-223:SABR 终态错误立即上抛(挂 MediaSource.Factory,不是 ExoPlayer.Builder)
          .createMediaSource(sabrItem)
      } else if (sabrEffectiveInfo.isHlsManifest()) {
        // alpha.90:HLS 兜底——SABR RELOAD 闭环未回 SABR 且 dashMpdUrl 空(android 无 manifest)时,落 visionOS
        // /player 的 hlsUrl(Apple 平台原生 HLS 交付,manifest 自带多码率 + A/V,无需 init/index range 拼接)。
        val hlsItem = androidx.media3.common.MediaItem.Builder()
          .setUri(sabrEffectiveInfo.remoteHlsManifestUrl)
          .setMimeType(androidx.media3.common.MimeTypes.APPLICATION_M3U8)
          .setMediaMetadata(metadata)
          .build()
        HlsMediaSource.Factory(dataSourceFactory).createMediaSource(hlsItem)
      } else if (resolvedRequest.isPgc || (sabrEffectiveInfo.videoTracks.first().isProgressive && !sabrEffectiveInfo.isSabrDash())) {
        val videoItem = androidx.media3.common.MediaItem.Builder()
          .setUri(sabrEffectiveInfo.videoTracks.first().baseUrl)
          .setMediaMetadata(metadata)
          .build()
        val videoSource = ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(videoItem)
        // audioTracks 为空(YouTube 无 PO token 时回退单个合并流)时直接单轨播放。
        if (sabrEffectiveInfo.audioTracks.isEmpty()) {
          videoSource
        } else {
          val audioSource = ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(androidx.media3.common.MediaItem.fromUri(sabrEffectiveInfo.audioTracks.first().baseUrl))
          MergingMediaSource(videoSource, audioSource)
        }
      } else {
        val dashItem = buildDashMediaItem(sabrEffectiveInfo, playbackCdnPreference)
          .buildUpon()
          .setMediaMetadata(metadata)
          .build()
        DashMediaSource.Factory(dataSourceFactory).createMediaSource(dashItem)
      }
      // P11-120:字幕以**懒加载**方式挂载(P11-73 曾整块下线,原因见 SubtitleTracks 头注释)——
      // prepare 期零读取、未选中不发请求、独立 5s/8s 短超时、懒加载开不起来就整条不挂。
      // 默认不选中任何字幕轨(见下方 applySelection(null)),用户不开字幕时零请求。
      val subtitleDataSourceFactory = DefaultDataSource.Factory(
        context,
        BiliMediaDataSourceFactory(
          client = subtitleHttpClient,
          headers = sabrEffectiveInfo.headers,
        ).create(),
      )
      val finalMediaSource = SubtitleTracks.attach(
        mainSource = mediaSource,
        dataSourceFactory = subtitleDataSourceFactory,
        subtitleTracks = sabrEffectiveInfo.subtitleTracks,
      )
      // 起始挡位:起播阶段锁在起始档(SABR 专属,非 SABR 不锁),保证首段落在起始档、杜绝"起播即顶满 4K"。
      // P11-128:锁**搬到选择内部**([HeightAwareAdaptiveTrackSelectionFactory.startupLockHeight]),
      // 不再用 `TrackSelectionParameters.setMin/MaxVideoSize`。旧做法改的是 selector 的**选择集**,
      // 首帧后松开 ⇒ 换出「轨道集不同的新 selection」⇒ media3 不能沿用 ⇒ ChunkSampleStream 重建
      // (样本队列整丢、`bufS=0.0`、`videoFmt=null`、从当前位置重装,真机实测 1.16s 后才重新出帧;
      // 文档 §19.2 记作「每次会话必经的队列整丢点」)。改成内部锁高后选择集恒定不变,松开只是允许选更高档
      // → **原地换档,零重建**。升降档在松开后照旧交给 ABR(带宽门槛 + 内部排除 + 滞回)。
      startQualityRelaxed = false
      // P11-120:换视频重置字幕为关闭(不跨视频继承)。
      selectedSubtitleTrackId = null
      // P11-342:直链全阶梯档同样要锁——锁到 resolve 已算好的意图档(P11-173 选档 = selectedQuality
      // 对应 height)。此前恒 null 不锁,直链档初始选轨按 est 落 144(18:48 真机 videoFmt=0_394 实锤,
      // 起播意图明明是 480p);NewPipe DASH 单分辨率组无此问题,故历史只锁 SABR。
      val startQualityHeight = when {
        effectiveInfo.isSabrSingle() -> youtubeStartQuality.startHeight
        effectiveInfo.directAbrLadder -> effectiveInfo.videoTracks
          .firstOrNull { it.id == effectiveInfo.selectedQuality.id }?.height?.takeIf { it > 0 }
        else -> null
      }
      abrSelectionFactory.startupLockHeight = startQualityHeight
      // C1(2026-09-20):同时把 videoId 给选档 —— 让它从进程级记忆里读到
      // 「该视频上服务端推过的 itag」,首个请求就收窄(材料会话里服务端只服务它那场会话绑定的格式)。
      abrSelectionFactory.serverServedVideoId = activeRequest.bvid
      // P11-133:梯子的 codec 锚点跟着「YouTube 解码器」设置走(Auto = 历史行为:粘全组顶档 codec)。
      abrSelectionFactory.preferredCodecFamily = youtubePlaybackCodecPreference.codecKey
      player.setMediaSource(finalMediaSource)
      player.prepare()
      // P11-120:新 MediaSource 会重置轨道选择,重新施加字幕状态(默认关闭 = 禁用 TEXT 轨)。
      SubtitleTracks.applySelection(
        player,
        sabrEffectiveInfo.subtitleTracks,
        selectedSubtitleTrackId,
      )
      // 听视频模式:新 MediaSource prepare 会重置轨道选择为全开,需重新禁用视频轨。
      // 自动连播/切集/切画质都走 loadRequest,此处理覆盖所有重载路径,保证听视频模式持续生效。
      if (audioOnly) {
        player.setTrackSelectionParameters(
          player.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
            .build(),
        )
      }
      player.setPlaybackSpeed(playbackSpeed)
      // alpha.97(修「Auto 永不升过 1080p」诊断):SABR 会话逐视频轨打硬解能力判定(I 级,live 日志可见)。
      if (sabrEffectiveInfo.isSabrSingle()) {
        com.kirin.mt.core.youtube.sabr.media.SabrCodecDiagnostics.logVideoCodecSupport(context, sabrEffectiveInfo)
      }
      if (startPositionMs > 0L) {
        // alpha.34:SABR 源(LENGTH_UNSET 不可 seek)跳过 seekTo——续播已由 startMs 透传进
        // sabr:// URL 协议层完成;seekTo 会重开 DataSource 喂双 init 致 MatroskaExtractor 崩。
        if (!sabrEffectiveInfo.isSabrProgressive()) player.seekTo(startPositionMs)
        playbackPositionState.longValue = startPositionMs
        danmakuSyncToken += 1L
      }
      player.playWhenReady = true
      playerState = MobilePlayerState.Ready(sabrEffectiveInfo)
      // P11-343:记录实际应用的 TVBox 流,供同源线路短路比对;非 TVBox 载入清空标记。
      if (request.source == SourceTvbox) {
        lastAppliedTvboxUrl = sabrEffectiveInfo.remoteHlsManifestUrl.orEmpty()
        lastAppliedTvboxEpisode = request.tvboxEpisodeIndex
      } else {
        lastAppliedTvboxUrl = ""
        lastAppliedTvboxEpisode = -1
      }
      // alpha.49:播放就绪,隐藏加载步骤提示。
      YoutubeLoadProgress.clear()
      // YouTube 起播即写入播放历史（含频道/封面元数据），供历史 tab 展示与续播。
      if (isYoutube) {
        runCatching {
          youtubeHistoryStore.recordPlay(
            com.kirin.mt.core.youtube.YoutubeHistoryEntry(
              videoId = sabrEffectiveInfo.bvid,
              title = sabrEffectiveInfo.title,
              channelName = request.ownerName,
              channelId = request.channelId,
              // 对齐 LibreTube + TV:头像取权威源。YouTube 的 activeRequest.ownerFace 恒空
              // (withResolvedMetadata 对 YouTube metadata=null 填不了),权威头像在
              // youtubeDetail.channelAvatarUrl(/player→NewPipe uploaderAvatars 已填);B站走 activeRequest。
              channelAvatarUrl = youtubeDetail?.channelAvatarUrl?.takeIf { it.isNotBlank() }
                ?: activeRequest.ownerFace.ifBlank { request.ownerFace },
              thumbnailUrl = request.coverUrl,
              durationMs = sabrEffectiveInfo.durationMs,
              positionMs = startPositionMs,
              lastPlayedAtMs = System.currentTimeMillis(),
              pubdate = request.pubdate,
            ),
          )
        }
      }

      // 红果起播即写入本地播放历史(P11-341,镜像 TV):一部剧一张卡,记录最近分集与起点。
      // duration 起播时未知,由 saveProgressNow 的 updatePosition 回填;网页回退分集(无 vid)不记录。
      if (activeRequest.source == SourceHongguo &&
        activeRequest.hongguoSeriesId.isNotBlank() &&
        activeRequest.currentHongguoEpisodeId().isNotBlank()
      ) {
        runCatching {
          hongguoHistoryStore.recordPlay(
            com.kirin.mt.core.storage.HongguoHistoryEntry(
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

      // 弹幕（红果走 series/vid）
      loadDanmakuFor(request, cid)
    } catch (error: CancellationException) {
      throw error
    } catch (error: Exception) {
      // P11-393:失败此前只写 UI 不落日志(2026-12-31 真机"点视频 412"时日志只有 loadRequest)。
      Log.w(
        MobilePlayerLogTag,
        "loadRequest failed bvid=${request.bvid} cid=${request.cid}: ${error.message}",
        error,
      )
      // 2026-12-14:bot 闸不是"解码失败",不要把上游英文异常原样丢给用户。
      playerState = MobilePlayerState.Failed(
        if (error is YoutubePlaybackBlockedException) {
          context.getString(R.string.player_error_youtube_blocked)
        } else {
          error.message.orEmpty()
        },
      )
      // alpha.49:加载失败,隐藏加载步骤提示。
      YoutubeLoadProgress.clear()
    }
  }

  // ExoPlayer 监听 + 生命周期释放
  DisposableEffect(player) {
    val listener = object : Player.Listener {
      // P11-342:直链(visionOS)全阶梯 ABR 升降判读——selection 变化打当前渲染轨,height 变化=换档
      // (合成 MPD 的 Representation id = itag)。与 TV PlayerScreen onTracksChanged 同判读口径:
      // 连续日志里 height/id 变化 = 发生升/降档。
      override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
        // P11-342 修:打**当前渲染轨**(player.videoFormat)而非组内全部候选——首版 isTrackSelected
        // 把 adaptive 组 14 条全列(该 API 语义=参与 selection),升降无法判读。
        // (Tracks.Group.selectedTrackIndex 在 media3 1.10 不存在,编译实证;videoFormat 即当前轨。)
        val f = player.videoFormat
        if (f != null && f.height > 0) {
          Log.i(MobilePlayerLogTag, "onTracksChanged activeVideo=${f.height}p(id=${f.id})")
        }
      }

      override fun onRenderedFirstFrame() {
        Log.i(MobilePlayerLogTag, "onRenderedFirstFrame (视频首帧已渲染)")
        // P11-134:看门狗从「开始播」重新计时(见 StallThresholdMs 档位说明)。
        frameRendered = true
        // 起始挡位:首帧已渲染 = 实际运行起来,松开起播锁高,让 ABR 爬回默认画质上限。
        // P11-128:改调 `releaseStartupLock()`(选择内部状态),**不再**改 selector 参数——
        // 改参数会换出新的选择集 ⇒ ChunkSampleStream 重建(队列整丢 1.16s)。此处零重建。
        if (!startQualityRelaxed) {
          startQualityRelaxed = true
          abrSelectionFactory.releaseStartupLock()
          Log.i(MobilePlayerLogTag, "startup lock released (ABR 自由爬档, 零重建)")
        }
      }

      override fun onVideoSizeChanged(videoSize: VideoSize) {
        // 显示=实际播放:按实际解码高度更新画质菜单高亮。解码器切换时显示跟随实际档位,
        // 不再停留在请求档(修「显示2160实际360p」)。
        // 用高度匹配(而非 quality.description)——B 站 description 是 "1080P"/"4K" 非 "${h}p"。
        val h = videoSize.height
        val sizeInfo = (playerState as? MobilePlayerState.Ready)?.info
        // 红果是单档固定流(无变体轨/无 ABR):dummy 轨 height/id 不代表实际档,按高度匹配
        // 会把高亮错拉到 qualities 首档。请求档即实际档,跳过重映射(P11-340,镜像 TV)。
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
          if (match != null) actualQualityId = match.id
        }
      }

      override fun onIsPlayingChanged(playing: Boolean) {
        isPlaying = playing
        // 2026-09-20:两条日志都要点明**清的是哪个计数器**——本文件有两个独立预算
        // (`autoRetryCount` 看门狗档,上限 MaxStallAutoRetry=2;`errorRetryCount` 错误档,
        // 上限 MaxErrorAutoRetry=3),此前两行都写「counter reset」,复盘时分不清。
        if (playing && autoRetryCount > 0) {
          autoRetryCount = 0
          Log.i(MobilePlayerLogTag, "stall-watchdog retry budget reset (autoRetryCount 0/$MaxStallAutoRetry)")
        }
        if (playing && errorRetryCount > 0) {
          errorRetryCount = 0
          Log.i(MobilePlayerLogTag, "playback error-retry budget reset (errorRetryCount 0/$MaxErrorAutoRetry)")
        }
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        // alpha.74 诊断:确认音频轨是否被选中(videoFormat/audioFormat)+ 播放器最终状态。
        // 2026-09-20:括号里补**状态名**。此前只打裸 Int,而 ExoPlayer 的常量是 1=IDLE/2=BUFFERING/
        // 3=READY/4=ENDED ——「3」不是 BUFFERING。P11-135 复盘时读反了它,把「正常播放的窗口」当成
        // 「冻结窗口」,整条因果讲反、白追了一轮。Int 保留(便于沿用既有 grep)。
        Log.i(
          MobilePlayerLogTag,
          "playerState=$playbackState(${playbackStateName(playbackState)}) pos=${player.currentPosition} videoFmt=${player.videoFormat} audioFmt=${player.audioFormat}",
        )
        // alpha.97(修「Auto 永不升过 1080p」决定性诊断,镜像 TV PlayerScreen YtSabrTracks):READY 时
        // dump ①trackSelectionParameters 真实 min/max/viewport 值(验证起始档锁/首帧释放后的实际状态);
        // ②currentTracks 每轨 renderer 判定(trackSupport/sup/sel)——DefaultTrackSelector 建组真相。
        if (playbackState == Player.STATE_READY) {
          // P11-210:真正起播(见 playbackStarted 声明处的复盘)。首帧渲染 ≠ 起播。
          playbackStarted = true
          Log.i("YtSabrTracks", "params=${player.trackSelectionParameters}")
          val groups = player.currentTracks.groups
          Log.i(
            "YtSabrTracks",
            "groups=${groups.size} " + groups.mapIndexed { gi, gr ->
              "g$gi=" + (0..<gr.length).joinToString { ti ->
                val f = gr.getTrackFormat(ti)
                "${f.id?.takeIf { it.isNotBlank() } ?: f.codecs}(${f.width}x${f.height})" +
                  "support=${gr.getTrackSupport(ti)} sup=${gr.isTrackSupported(ti)} " +
                  "sel=${gr.isTrackSelected(ti)}"
              }
            }
          )
        }
        // 暴露缓冲态为可观察 state:STATE_BUFFERING→true,READY/ENDED/IDLE→false。
        // 原本仅命令式读 player.playbackState 做 stall 检测,UI 无法据此显加载图标/控制栏。
        isBuffering = playbackState == Player.STATE_BUFFERING
        if (playbackState == Player.STATE_ENDED && playerState is MobilePlayerState.Ready && player.mediaItemCount > 0 && !completionReported) {
          // 诊断:ENDED 时区分"自然播完"还是"seek 到末尾误触"。recentSeek=true 说明 2s 内有过 routeSeek。
          val recentSeek = System.currentTimeMillis() - lastSeekAtMs < 2000L
          Log.i(
            MobilePlayerLogTag,
            "ENDED pos=${player.currentPosition} dur=${player.duration} recentSeek=$recentSeek lastSeekAtMs=$lastSeekAtMs",
          )
          completionReported = true
          saveAndReportProgress(CompletedProgressSeconds)
          // 自动连播下一集:后台播放时帧时钟暂停、Compose 重组被推迟,LaunchedEffect(completionReported)
          // 不会重启,故在此用不依赖帧时钟的 scope 直接调度(镜像 TV scheduleCompletionAction)。
          scope.launch {
            delay(CompletionActionDelayMs)
            val next = computeNextRequest()
            if (next != null) {
              loadRequest(next)
              // 下一集加载成功并开始播放,刷新后台保活服务通知。
              // 注意:不能 stop+restart——后台禁止 startForegroundService(Android 12+ 抛
              // ForegroundServiceStartNotAllowedException,曾致连播崩溃)。服务在播放开始时已在前台
              // 启动,这里保持运行、仅安全刷新;播放列表播完才在 else 分支停止。
              if (playerState is MobilePlayerState.Ready) {
                PlayerHolder.title = displayTitle
                startPlaybackService(context)
              }
            } else {
              // 播放列表播完,停止后台保活服务。
              context.stopService(Intent(context, PlaybackService::class.java))
            }
          }
        }
      }

      override fun onPlayerErrorChanged(error: PlaybackException?) {
        if (error != null) {
          // alpha.41/67:SABR RELOAD_PLAYER_RESPONSE / SABR_ERROR / init fetch 失败时 DataSource.open
          // 抛 IOException → ExoPlayer 上报 source error。会话已被 evict,重 resolve 走新 harvest。
          // bump retryKey → LaunchedEffect → loadRequest → getPlaybackInfo(cache miss → 新 harvest)。
          // 记当前位置进 autoResumePositionMs,重载后续播点 = 卡住位置(不回退到 saved progress,
          // 避免重播已看过的一段——status=3 已被同步刷新消除,此路径仅真终端错误偶发)。
          // 计数上限(MaxStallAutoRetry)防不可恢复错误无限重试。同步刷新后 status=3 不再触发本路径。
          // P11-99b:对齐 TV——2004 BAD_HTTP_STATUS + YouTube = DASH 兜底直链 403,标记进 registry
          // → 重 resolve 跳过自合成 DASH 直落 dashMpdUrl/HLS。SABR 错误恒为 2000,不误标。
          // P11-99c:标记移到预算判定**之前**(预算耗尽的最后一击也标记);重试用独立
          // errorRetryCount(MaxErrorAutoRetry=3,容纳 SABR→DASH→HLS 三级)。
          // P11-342 测试期(用户「先不要用兜底,重载就是有问题」):直链档 403 **不走 error-retry
          // 自动重载**——60s 段 403 是待根治 bug(出口 ip 绑定/连接复用超时换新连接/参数时效,
          // 取证后定),自动续播会把闪断糊过去。显式置 Failed + 打满取证(参数键/Range/位置),
          // 根治方向=段级透明恢复(SabrAwareDataSource 拦 403 换新 URL 重开,零重建零闪断)。
          if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS &&
            (playerState as? MobilePlayerState.Ready)?.info?.directAbrLadder == true
          ) {
            val dse = error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException
            val uri = dse?.dataSpec?.uri?.toString()
            val paramKeys = uri?.substringAfter('?', "")?.substringBefore('#')?.split('&')
              ?.mapNotNull { p -> p.substringBefore('=').takeIf { it.isNotEmpty() } } ?: emptyList()
            val watched = listOf("ip", "expire", "ei", "c", "pot", "n", "alr", "rn", "req0")
              .filter { it in paramKeys }
            Log.w(
              MobilePlayerLogTag,
              "direct ladder 403(不兜底重载,取证 P11-342): pos=${player.currentPosition}ms " +
                "code=${dse?.responseCode ?: "?"} watchedKeys=$watched allKeys=$paramKeys " +
                "rangeHdr=${dse?.dataSpec?.httpRequestHeaders?.get("Range") ?: "-"} " +
                "dataSpecPos=${dse?.dataSpec?.position ?: -1}/${dse?.dataSpec?.length ?: -1}",
            )
            playerState = MobilePlayerState.Failed("直链 403 待根治(P11-342): ${error.message}")
            return
          }
          // P11-342:直链档 403(代理出口漂移等)不标记——该标记会连坐跳过 NewPipe 自合成 DASH
          // 兜底,而直链档与它无关;仅 NewPipe DASH 兜底自身的 403 才判死(原语义)。
          if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS && activeRequest.isYoutube &&
            (playerState as? MobilePlayerState.Ready)?.info?.directAbrLadder != true
          ) {
            SabrStreamRegistry.markDashFallbackFailed(activeRequest.bvid)
          }
          if (errorRetryCount < MaxErrorAutoRetry) {
            errorRetryCount += 1
            autoResumePositionMs = player.currentPosition.coerceAtLeast(0L)
            // 2026-09-20:点明是**错误档**预算(与看门狗档 autoRetryCount 区分开,见 onIsPlayingChanged)。
            Log.w(
              MobilePlayerLogTag,
              "playback error, error-retry #${errorRetryCount}/$MaxErrorAutoRetry " +
                "@pos=${autoResumePositionMs}ms: ${error.message}",
            )
            retryKey += 1L
          } else {
            playerState = MobilePlayerState.Failed(error.message.orEmpty())
            context.stopService(Intent(context, PlaybackService::class.java))
          }
        }
      }
    }
    player.addListener(listener)

    val window = context.findActivityWindow()
    window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    // 暴露 player 给后台 PlaybackService 做通知控件;不暂停,后台音频继续。
    PlayerHolder.player = player

    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> {
          // 后台播放:不暂停,仅存一次进度(心跳继续每 15s 上报)。
          saveAndReportProgress()
        }
        Lifecycle.Event.ON_RESUME -> {
          // 后台时系统会清除 FLAG_KEEP_SCREEN_ON,回前台重新挂载;
          // bump resumeTick 让手势 pointerInput 重新启动,避免 SurfaceView/DanmakuView 重建后
          // 手势协程在 awaitFirstDown 处卡死、点击事件被下层消费导致全屏播放控件点击无响应。
          window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          resumeTick++
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      player.removeListener(listener)
      lifecycleOwner.lifecycle.removeObserver(observer)
      saveAndReportProgress()
      context.stopService(Intent(context, PlaybackService::class.java))
      PlayerHolder.player = null
      player.release()
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  // 开始播放时启动后台保活服务(通知控件);标题变化时刷新。
  // 用 startPlaybackService 安全启动:后台连播下一集时 isPlaying/displayTitle 变化会重跑本 effect,
  // 直接 startForegroundService 会抛 ForegroundServiceStartNotAllowedException(Android 12+)崩溃。
  LaunchedEffect(isPlaying, displayTitle) {
    PlayerHolder.title = displayTitle
    if (isPlaying) {
      startPlaybackService(context)
    }
  }

  // 加载(镜像 TV PlayerScreen 的 load 序列)。key 不含 activeRequest:自动连播/用户切集/切画质
  // 由显式 loadRequest 调用触发(见 ExoPlayer 监听器与各 onClick),避免后台重组被推迟时无法加载;
  // 本 effect 只处理初始加载、新视频(request 变)、设置变更、error-retry(retryKey 变)。
  LaunchedEffect(request, playbackCodecPreference, youtubePlaybackCodecPreference, playbackQualityPreference, playbackCdnPreference, retryKey, sabrSeekReloadKey) {
    loadRequest(activeRequest)
  }

  // 进度轮询
  LaunchedEffect(player, playerState) {
    // P11-134:补回 stall 看门狗(对齐 TV PlayerScreen,那边这套已跑很久)。
    //
    // alpha.67 曾把它整个删掉,理由是「它逼得 status=2 的 PO token 刷新改异步、异步又引入 status=3
    // 竞态」,于是当时把「同步刷新」与「看门狗」当成**二选一**。但 P11-127 Stage 2 之后 token 刷新
    // 本来就是同步的了 —— 那条因果链的起点已不存在,两者可以并存。
    //
    // 删掉留下的空洞已在真机复现(2026-09-20 13:32,`logs_live_20260920_133411.log`,视频 UblCOS7McLg):
    // SABR POST 慢滴挂死(`fetch rn=2` 发出后既无 REAL 也无 exception),缓冲耗尽(最后一个已缓冲段止于
    // 34560ms,播放头走到 34466ms 撞上段尾)→ BUFFERING **54 秒无人救**,用户手动退出。同一份代码的
    // TV 端有这套看门狗,会在 8 秒时自愈;移动端缺的只是这段判定。
    // P11-313(同源):TV 与移动端共用同一套 stall / 视频冻结 / 慢滴让路状态机。
    // 此前两端各写一份,TV 补了 P11-305、移动端漏掉——同一场 4K 故障两端行为不一致。
    val stallWatchdog = PlaybackStallWatchdog(
      stallThresholdMs = StallThresholdMs,
      startupStallThresholdMs = StartupStallThresholdMs,
      videoFreezeThresholdMs = VideoFreezeThresholdMs,
      maxAutoRetry = MaxStallAutoRetry,
    )
    while (true) {
      delay(ProgressUpdateMs)
      val ready = playerState as? MobilePlayerState.Ready ?: continue
      // 下面看门狗块用 ready.info 取会话信息(sabrInfo),故 ready 仍被消费。
      val currentPositionMs = player.currentPosition.coerceAtLeast(0L)
      if (seekPreviewMs == null) {
        playbackPositionState.longValue = currentPositionMs
      }
      val dur = player.duration
      if (dur > 0L) playbackDurationState.longValue = dur
      // 空降助手:seekPreviewMs 期间 handleAirJumpPosition 内部早退,不与手动拖拽冲突
      handleAirJumpPosition(currentPositionMs)

      val nowMs = android.os.SystemClock.elapsedRealtime()
      // 排除:已暂停(playWhenReady=false 是用户意图)、已完成。非 Ready 态在循环开头已 `?: continue` 掉。
      val isStallBuffering =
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
            MobilePlayerLogTag,
            "video freeze: BUFFERING ${decision.frozenMs / 1000}s with pos advancing, " +
              "auto-retry #$autoRetryCount @pos=${currentPositionMs}ms buffered=${player.bufferedPercentage}%",
          )
          retryKey += 1L
        }
        PlaybackStallWatchdog.Action.RELOAD -> {
          autoResumePositionMs = decision.resumePositionMs
          autoRetryCount = decision.nextAutoRetryCount
          // 起播期(**未真正起播**)的 stall 多为**会话级慢首包** → evict 会话、重载 resolve 铸新会话,
          // 别复用同一个慢会话(同 TV P11-95)。播放中的 stall 不动会话——多为瞬态网络,保住长会话复用。
          if (!playbackStarted) {
            val sabrInfo = ready.info
            if (sabrInfo != null && sabrInfo.isSabrSingle()) {
              SabrStreamRegistry.getByVideoId(sabrInfo.bvid)?.let { sid ->
                SabrStreamRegistry.evict(sid)
                Log.w(MobilePlayerLogTag, "startup stall: evict sabr session sid=$sid, retry with fresh session")
              }
            }
          }
          Log.w(
            MobilePlayerLogTag,
            "stall detected, auto-retry #$autoRetryCount @pos=${currentPositionMs}ms " +
              "buffered=${player.bufferedPercentage}% startup=${!playbackStarted} frame=$frameRendered " +
              "seekGrace=${nowMs < seekStallGraceUntilMs}(P11-203/P11-210)",
          )
          retryKey += 1L
        }
        // 预算(MaxStallAutoRetry)耗尽后**有意不再重试**:交用户手动重试/退出。
        // TV 那边还有一层「深度重试」(evict 会话 + 续播点前推 10s),移动端暂不搬——
        // 那套是为「历史续播卡死」那一类故障做的,与本条要兜的「请求挂死」不是同一根因;
        // 真机再遇到预算耗尽仍不自愈的场景,再按那时的证据决定要不要补。
        PlaybackStallWatchdog.Action.RETRY_EXHAUSTED -> Unit
        PlaybackStallWatchdog.Action.NONE -> {
          if (decision.deferStarted) {
            Log.w(
              MobilePlayerLogTag,
              "stall reload deferred (slow-drip in flight, P11-305): eta=${decision.etaMs}ms " +
                "@pos=${currentPositionMs}ms buffered=${player.bufferedPercentage}% " +
                "deferMax=${PlaybackStallWatchdog.DEFAULT_DRIP_DEFER_MAX_MS}ms",
            )
          }
        }
      }
      // ── P11-388:会话判死 → 整场重建(带续播)─────────────────────────────────────────────
      // TV 端 P11-301 一直在消费这个通道,移动端从未接线:手机遇到「同一会话连续零字节」时
      // 只能等缓冲漏光 → 8s stall 看门狗整场重载,期间 3×8s 超时全白等(真机 r2470 21:50:59~21:51:16)。
      // 判据全在 fetcher(冷却 / link-bad / 会话龄 / 缓冲见底 / 连续零字节),这里只执行动作。
      if (bandwidthMeter.isSessionDegraded(player.totalBufferedDuration)) {
        Log.w(
          MobilePlayerLogTag,
          "session degraded → rebuild(P11-388): pos=${currentPositionMs}ms " +
            "fwdBuf=${player.totalBufferedDuration}ms; 换会话/节点重来",
        )
        bandwidthMeter.markSessionRebuild()
        autoResumePositionMs = currentPositionMs
        retryKey += 1L
      }
    }
  }

  // 空降助手:按 bvid 拉 SponsorBlock 段;开关/bvid 变化时重置四组状态(镜像 TV)。
  // P11-324:键加 cid（多分P的段按 cid 归属）。cid 0→真实值会重启一次效果，但仓库缓存
  // 已按 bvid+cid 分键、落状态前又校验 bvid+cid 一致，不会再把另一分P的段套进来。
  LaunchedEffect(airJumpAssistantEnabled, activeRequest.bvid, activeRequest.cid) {
    airJumpSegments = emptyList()
    warnedAirJumpIds = emptySet()
    skippedAirJumpIds = emptySet()
    lastAirJumpPositionMs = 0L
    if (!airJumpAssistantEnabled || activeRequest.bvid.isBlank()) {
      return@LaunchedEffect
    }
    val targetBvid = activeRequest.bvid
    val targetCid = activeRequest.cid
    val segments = runCatching {
      playbackRepository.getAirJumpSegments(targetBvid, targetCid)
    }.getOrDefault(emptyList())
    // 期间换了视频(本协程已被取消重启)就不落状态,别把新实例已拉到的段覆盖成空。
    if (activeRequest.bvid == targetBvid && activeRequest.cid == targetCid) {
      airJumpSegments = segments
    }
  }

  // 相关视频:播放列表场景相关 = 播放列表后续(与自动连播 computeNextRequest 同源同序,不依赖在线接口成败);
  // 历史/动态/搜索等单视频(playQueue 无后续)播放 → 走在线相关(B站按 bvid 拉 related;YouTube 走 /next secondaryResults)。
  // 红果 request 没有 bvid(toPlaybackRequest 置空),在线相关键改用 hongguo:<series>(镜像 TV,P11-340)。
  val relatedKey = if (
    activeRequest.source == SourceHongguo && activeRequest.hongguoSeriesId.isNotBlank()
  ) {
    HongguoAppRepository.SeriesPrefix + activeRequest.hongguoSeriesId
  } else {
    activeRequest.bvid
  }
  LaunchedEffect(relatedKey) {
    relatedVideos = emptyList()
    if (relatedKey.isBlank()) return@LaunchedEffect
    // 播放列表播放:相关视频 = 播放列表后续,与自动连播一致。
    if (playQueue.size > 1) {
      val cur = playQueue.indexOfFirst { it.bvid == activeRequest.bvid }
      if (cur >= 0 && cur < playQueue.lastIndex) {
        relatedVideos = playQueue.drop(cur + 1)
        Log.i(MobilePlayerLogTag, "related source=playlist size=${playQueue.size} cur=$cur bvid=${activeRequest.bvid}")
        return@LaunchedEffect
      }
    }
    Log.i(MobilePlayerLogTag, "related source=online playQueue.size=${playQueue.size} key=$relatedKey")
    // 非播放列表(或已在列表末):走在线相关。
    if (activeRequest.isYoutube) {
      relatedVideos = runCatching {
        videoRepository.getYoutubeRelatedVideos(activeRequest.bvid)
      }.onSuccess { Log.i("YtRelated", "mobile related ok: ${it.size} for ${activeRequest.bvid}") }
        .onFailure { Log.w("YtRelated", "mobile related failed for ${activeRequest.bvid}", it) }
        .getOrDefault(emptyList())
    } else {
      relatedVideos = runCatching {
        videoRepository.getRelatedVideos(relatedKey)
      }.getOrDefault(emptyList())
    }
  }

  // 心跳上报
  LaunchedEffect(playerState is MobilePlayerState.Ready, isPlaying) {
    if (playerState !is MobilePlayerState.Ready || !isPlaying) return@LaunchedEffect
    while (true) {
      delay(HeartbeatIntervalMs)
      if (isPlaying) saveAndReportProgress()
    }
  }

  // 控件自动隐藏:仅手动全屏(沉浸式)下,播放中 4s 后自动隐(对齐 TV PlayerControlsAutoHideMs);
  // 暂停 5s 无操作也隐藏(与中央暂停图标同频),手势操作重置计时。非全屏播放栏常驻,不自动隐。
  LaunchedEffect(controlsVisible, isPlaying, fullscreen, pauseInteractionToken) {
    if (controlsVisible && fullscreen) {
      delay(if (isPlaying) 4000 else 5000)
      controlsVisible = false
    }
  }

  // 中央暂停图标:用户暂停(或进入暂停)即显示,每次手势操作重置,5s 无操作自动隐藏。
  LaunchedEffect(userPaused, pauseInteractionToken) {
    showPauseIndicator = true
    if (userPaused) {
      delay(5000)
      showPauseIndicator = false
    }
  }

  // 缓冲(含 seek 后重载、网络抖动)强制显示控制栏,避免全屏黑屏"什么都控制不了"。
  // 缓冲期 isPlaying=false,上面自动隐藏 effect 不触发,栏保持可见;播放恢复后照常 4s 自动隐藏。
  // 非全屏栏本就常驻,强制 true 无副作用;初始 Loading 态栏受 Ready 守卫不渲染,亦无副作用。
  LaunchedEffect(isBuffering) {
    if (isBuffering) controlsVisible = true
  }

  // 切换全屏状态时重置控制栏可见:进入全屏先显示(播放中再由下方 4s 自动隐藏 effect 沉浸),
  // 退出全屏恢复常驻。避免非全屏手动隐栏后进全屏栏永远不回来的回归。
  // 初始组合 fullscreen=false 且 controlsVisible 已 true,无副作用。
  LaunchedEffect(fullscreen) {
    controlsVisible = true
  }

  val positionMs = seekPreviewMs ?: playbackPositionState.longValue
  val durationMs = playbackDurationState.longValue.coerceAtLeast(1L)

  // 播放列表内点相关/后续视频:就地切换 activeRequest(保留 playQueue 上下文,◀▶ 已移除,相关视频入口仍可用);
  // 非列表视频回退外层 onPlayVideo(会清队列)。
  val playPlaylistVideo: (VideoSummary) -> Unit = { video ->
    val idx = playQueue.indexOfFirst { it.bvid == video.bvid }
    if (idx >= 0) {
      scope.launch { loadRequest(playQueue[idx].toPlaybackRequest().copy(preferredQualityId = selectedQualityId)) }
    } else {
      onPlayVideo(video)
    }
  }

  // 选集切换(P11-78 选集弹层与简介 Tab 共用):影视库同线路切集(page=选集索引,进度归零),
  // B 站/PGC 按 cid/epId 切分集;都带当前画质偏好。
  val selectEpisode: (PlaybackEpisode) -> Unit = { ep ->
    scope.launch {
      if (activeRequest.isTvbox) {
        loadRequest(activeRequest.copy(
          tvboxEpisodeIndex = ep.page,
          startPositionMs = 0L,
          preferredQualityId = selectedQualityId,
          forceStartPosition = true,
        ))
      } else {
        loadRequest(activeRequest.copy(
          cid = ep.cid,
          epId = ep.epId,
          startPositionMs = 0L,
          preferredQualityId = selectedQualityId,
          forceStartPosition = true,
          historyPage = ep.page,
        ))
      }
    }
  }

  // 全屏:播放器铺满、简介不渲染。非全屏播放:视频区高 H(weight(1f)) 内视频 16:9 垂直居中(上下黑边等),
  // 底栏控制栏贴视频下方(上移),控制栏下留黑;底部简介小条(≤200dp,仅标题/UP/简介,无相关视频)。
  // 非全屏暂停:播放器按内容高(16:9+顶栏+底栏)、简介/评论 Tab 占剩余。
  // windowInsetsPadding(statusBars):竖屏 edge-to-edge 下最顶留系统状态栏高度;手动全屏 hide(systemBars) 时 inset=0 不留空。
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black),
  ) {
  // playerAreaModifier:全屏/播放 fillMaxSize 占满外层(播放态简介移入视频区填底);暂停 fillMaxWidth(内容高,外层留分栏 Tab)。
  val playerAreaModifier = if (playerFillsScreen || isPlayingInline) Modifier.fillMaxSize()
    else Modifier.fillMaxWidth()
  // 视频播放区:顶栏 + 视频区 + 底栏(PLAYING 顶栏/底栏不渲染,只剩居中视频)。
  BoxWithConstraints(
    modifier = playerAreaModifier
      .windowInsetsPadding(WindowInsets.statusBars)
      .background(Color.Black),
  ) {
    // H=视频区高(maxHeight)、V=视频高(宽×9/16);播放态上黑 Spacer height(H/2-V) 视频底部居中(视频上移),底栏+Tab 占下半。
    val areaH = maxHeight
    val videoH = maxWidth * 9f / 16f
    // 顶栏高度(px→dp):用于非全屏上黑 Spacer 扣除顶栏占位,让视频底部精确对齐中线。
    val density = LocalDensity.current
    var topBarHeightDp by remember { mutableStateOf(0.dp) }
    // 暂停态用 fillMaxWidth(高 wrap 内容),只占视频+顶栏+底栏内容高,留剩余给外层 when 的简介/评论 Tab 分栏。
    // 全屏/播放态 fillMaxSize 占满(播放态简介 weight 填底、全屏沉浸均需铺满)。条件与 playerAreaModifier 同步。
    Column(modifier = if (playerFillsScreen || isPlayingInline) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
      // 视频区:全屏 fillMaxSize;否则 16:9(播放态 16:9 + 上黑居中 + 控制栏紧跟 + 简介填底;暂停 16:9 内容高)。
      // 全屏用 weight(1f):视频区占顶栏/底栏之间剩余空间,让底栏在 Column 流里有位渲染(让位模式)。
      // 控制栏隐藏时顶栏/底栏不渲染,weight(1f) 视频自动占满全屏(沉浸)。fillMaxSize 会把底栏挤出视口。
      val videoModifier = if (playerFillsScreen) Modifier.weight(1f).fillMaxWidth()
        else Modifier.aspectRatio(16f / 9f).fillMaxWidth()
      // 顶栏(两态都渲染,随 controlsVisible 显隐):返回/标题/UP/设置。onSizeChanged 测高供上黑 Spacer 扣顶栏。
      if (controlsVisible && playerState is MobilePlayerState.Ready) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .onSizeChanged { topBarHeightDp = with(density) { it.height.toDp() } },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // 全屏时左上角返回键只退出全屏;非全屏返回才退出视频。
          IconButton(onClick = { if (fullscreen) fullscreen = false else onBack() }) {
            Icon(
              painter = painterResource(R.drawable.ic_player_chevron_left),
              contentDescription = stringResource(R.string.mobile_back),
              tint = Color.White,
              modifier = Modifier.size(32.dp),
            )
          }
          Text(
            text = displayTitle,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .weight(1f)
              .clickable(enabled = activeRequest.ownerMid > 0L) {
                onOpenUpSpace(activeRequest.ownerMid, activeRequest.ownerName, activeRequest.ownerFace)
              },
          )
          if (activeRequest.ownerMid > 0L) {
            TextButton(onClick = {
              onOpenUpSpace(activeRequest.ownerMid, activeRequest.ownerName, activeRequest.ownerFace)
            }) {
              Text("UP", color = Color.White)
            }
          }
          // 听视频模式(音频-only)切换:顶栏右上角耳机按钮,激活态粉色高亮。
          IconButton(onClick = { toggleAudioOnly() }) {
            Icon(
              painter = painterResource(R.drawable.ic_player_audio),
              contentDescription = if (audioOnly) stringResource(R.string.player_listen_exit)
              else stringResource(R.string.player_listen),
              tint = if (audioOnly) BiliColors.BiliPink else Color.White,
            )
          }
          TextButton(onClick = { settingsSheet = true }) {
            Icon(
              painter = painterResource(R.drawable.ic_nav_settings),
              contentDescription = stringResource(R.string.nav_settings),
              tint = Color.White,
            )
          }
        }
      }

      // 非全屏(播放/暂停):顶栏贴顶 + 上黑让视频底部对齐中线。上黑 = H/2 - V - 顶栏高(顶栏占视频上方);
      // 顶栏随 controlsVisible 显隐——显时扣 topBarHeightDp,隐时 topBarSpace=0 视频上移,视频底部始终中线。
      // topBarHeightDp 首帧 0(顶栏未测),重组后精确;coerceAtLeast(0.dp) 防负高。全屏两分支都不走(weight 让位)。
      val showTopBar = controlsVisible && playerState is MobilePlayerState.Ready
      val topBarSpace = if (showTopBar) topBarHeightDp else 0.dp
      if (isPlayingInline || isPausedSplit) Spacer(Modifier.height((areaH / 2 - videoH - topBarSpace).coerceAtLeast(0.dp)))

      // 视频区外层 Box:全屏 fillMaxSize;否则 16:9 aspectRatio。播放态视频 16:9 居中,控制栏紧跟,简介填底。
      // 手势层放末尾顶层透明 Box(z 序最顶=事件优先),避免弹幕层 AndroidView 消费 ACTION_DOWN。
      Box(
        modifier = videoModifier
          .background(Color.Black),
      ) {
        // 内层视频画面区:填满视频 Box(全屏/播放/暂停均 fillMaxSize)。视频 Box 已 16:9(非全屏),内层填满即视频画面区。
        val videoFrameModifier = Modifier.fillMaxSize()
        Box(modifier = videoFrameModifier) {
          AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
              PlayerView(ctx).apply {
                useController = false
                this.player = player
              }
            },
          )

          if (danmakuSettings.enabled && !audioOnly && playerState is MobilePlayerState.Ready) {
            PlayerDanmakuLayer(
              entries = danmakuEntries,
              settings = danmakuSettings,
              positionState = playbackPositionState,
              syncToken = danmakuSyncToken,
              isPlaying = isPlaying && seekPreviewMs == null && !completionReported,
              playbackSpeed = playbackSpeed,
              modifier = Modifier.fillMaxSize(),
            )
          }

          // 听视频模式:叠一层黑底 + 音频指示遮住画面(不销毁 PlayerView,避免 surface 重建黑闪)。
          if (audioOnly) {
            Box(
              modifier = Modifier.fillMaxSize().background(Color.Black),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  painter = painterResource(R.drawable.ic_player_audio),
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.player_listen_mode), color = Color.White)
              }
            }
          }

          when (val s = playerState) {
            MobilePlayerState.Loading -> CircularProgressIndicator(
              modifier = Modifier.align(Alignment.Center),
              color = Color.White,
            )
            is MobilePlayerState.Failed -> Column(
              modifier = Modifier.align(Alignment.Center).padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(s.message.ifBlank { stringResource(R.string.player_error_failed) }, color = Color.White, textAlign = TextAlign.Center)
              Spacer(Modifier.padding(top = 12.dp))
              TextButton(onClick = onBack) { Text(stringResource(R.string.mobile_back), color = Color.White) }
            }
            is MobilePlayerState.Ready -> Unit
          }

          // alpha.49:YouTube 加载步骤提示——小转圈 + 单行当前步骤,独立于 playerState 常显于底部
          //(初始加载、切画质/续播轮换都覆盖;resolver/harvester 经 YoutubeLoadProgress 写步骤,
          // 播放就绪/失败时置 null 隐藏)。委托属性不能 smart cast,先取局部变量。
          val step = youtubeLoadStep
          if (step != null) {
            Column(
              modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
              Spacer(Modifier.padding(top = 6.dp))
              Text(
                step.label,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
              )
            }
          }

          // 缓冲加载图标:seek 后/网络抖动进入 BUFFERING 时显示,区别于初始 Loading 态的 spinner。
          // 仅 Ready 且缓冲中才显;seekPreviewMs!=null(拖拽预览中)不显,避免与时间气泡争位。
          // 与中央暂停图标互斥:userPaused 时多为 STATE_IDLE,isBuffering=false,二者不并存。
          androidx.compose.animation.AnimatedVisibility(
            visible = playerState is MobilePlayerState.Ready && isBuffering && seekPreviewMs == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
          ) {
            CircularProgressIndicator(color = Color.White)
          }

          // 居中常驻暂停图标:用户暂停时显示,点击中央恢复播放。
          // 全限定调用顶层 AnimatedVisibility:视频 Box 内是 BoxScope,.align 用 BoxScope。
          // 用 userPaused 而非 !isPlaying,避免缓冲中/播放结束时误显;叠层无 clickable,点击透传到
          // 视频 Box 的 detectPlayerGestures.onCenterTap → togglePlayback() 恢复播放。
          androidx.compose.animation.AnimatedVisibility(
            visible = userPaused && playerState is MobilePlayerState.Ready && showPauseIndicator,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
          ) {
            Box(
              modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0x99000000)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                painter = painterResource(R.drawable.ic_player_pause),
                contentDescription = stringResource(R.string.player_paused_tap_play),
                tint = Color.White,
                modifier = Modifier.size(36.dp),
              )
            }
          }

          // 长按 2 倍速提示
          androidx.compose.animation.AnimatedVisibility(
            visible = speedBoostActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp),
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x99000000))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
              Text("2.0x", color = Color.White)
            }
          }

          // 横拖 seek 时间气泡(仅手势拖拽时;Slider 拖动 dragSeekActive=false 不显示)
          if (dragSeekActive && seekPreviewMs != null) {
            Box(
              modifier = Modifier.align(Alignment.Center),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xCC000000))
                  .padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Text(formatMs(seekPreviewMs ?: 0L), color = Color.White)
              }
            }
          }

          // 竖滑亮度/音量气泡:显示在手势所在半屏的中央附近(左=亮度☀,右=音量🔊)
          verticalBubbleSide?.let { side ->
            VerticalGestureBubble(
              side = side,
              fraction = verticalBubbleFraction,
              modifier = Modifier
                .align(Alignment.Center)
                .offset(x = if (side == VerticalDragSide.Volume) 96.dp else (-96).dp),
            )
          }

          // 顶层手势层:z 序最顶(最后绘制=事件分发优先),先于弹幕层 AndroidView(DanmakuView)
          // 与 PlayerView 收到触摸。弹幕层的 DanmakuView 会消费 ACTION_DOWN,若手势挂在父 Box
          // modifier 上会被它挡住(弹幕开启即点不暂停/切不出控件);提到这里一劳永逸避开,且不依赖
          // 第三方 View 的触摸行为。透明无内容,不遮挡下层视觉。width 现读,仍为视频区宽,中央 2/3
          // 判定边界不变(左右各 1/6 边缘 → 切控件,中间 2/3 → 暂停/播放)。
          Box(
            modifier = Modifier
              .fillMaxSize()
              .pointerInput(resumeTick) {
                detectPlayerGestures(
                  onCenterTap = {
                    pauseInteractionToken++
                    togglePlayback()
                  },
                  onEdgeTap = {
                    pauseInteractionToken++
                    controlsVisible = !controlsVisible
                  },
                  onLongPressStart = {
                    pauseInteractionToken++
                    speedBoostActive = true
                    player.setPlaybackSpeed(2f)
                  },
                  onLongPressEnd = {
                    if (speedBoostActive) {
                      speedBoostActive = false
                      player.setPlaybackSpeed(playbackSpeed)
                    }
                  },
                  onSeekStart = {
                    pauseInteractionToken++
                    dragSeekActive = true
                    wasPlayingBeforeSeek = player.playWhenReady
                  },
                  onSeekDelta = { dx ->
                    val dur = player.duration
                    if (dur > 0L) {
                      val w = size.width.toFloat().coerceAtLeast(1f)
                      val cur = seekPreviewMs ?: player.currentPosition
                      seekPreviewMs = (cur + dx / w * dur.toFloat())
                        .coerceIn(0f, dur.toFloat())
                        .toLong()
                    }
                  },
                  onSeekEnd = {
                    dragSeekActive = false
                    seekPreviewMs?.let { target ->
                      routeSeek(target)
                      playbackPositionState.longValue = target
                      danmakuSyncToken += 1L
                    }
                    // 播放中拖拽松手后恢复播放(对齐手机播放器习惯),暂停态下拖拽保持暂停
                    if (wasPlayingBeforeSeek) player.play()
                    seekPreviewMs = null
                  },
                  onSeekCancel = {
                    dragSeekActive = false
                    seekPreviewMs = null
                  },
                  // 竖滑:左半屏亮度 / 右半屏音量,气泡实时显百分比,松手 800ms 后隐藏
                  onVerticalDragStart = { side ->
                    val ctl = verticalGestureController ?: return@detectPlayerGestures
                    verticalBubbleHideJob?.cancel()
                    verticalBubbleSide = side
                    verticalBubbleFraction =
                      if (side == VerticalDragSide.Brightness) ctl.onBrightnessStart() else ctl.onVolumeStart()
                  },
                  onVerticalDragDelta = { side, dy ->
                    val ctl = verticalGestureController ?: return@detectPlayerGestures
                    val h = size.height.toFloat()
                    verticalBubbleFraction =
                      if (side == VerticalDragSide.Brightness) ctl.onBrightnessDelta(dy, h) else ctl.onVolumeDelta(dy, h)
                  },
                  onVerticalDragEnd = {
                    verticalBubbleHideJob = scope.launch {
                      delay(800)
                      verticalBubbleSide = null
                    }
                  },
                  onVerticalDragCancel = {
                    verticalBubbleHideJob = scope.launch {
                      delay(800)
                      verticalBubbleSide = null
                    }
                  },
                )
              },
          ) {}
        }
      }

      // 底栏(进度条等;controlsVisible && Ready。播放态也显示,顶栏仍黑)
      if (controlsVisible && playerState is MobilePlayerState.Ready) {
        val readyInfo = (playerState as MobilePlayerState.Ready).info
        val keyboardController = LocalSoftwareKeyboardController.current
        // 发送弹幕动作:横屏胶囊与竖屏内联输入栏共用(发在当前播放位置,成功后本地插入立即渲染)。
        val sendDanmakuAction: () -> Unit = {
          val msg = danmakuInputText.trim()
          Log.i(DanmakuSendLogTag, "onSend triggered msg=${msg.length}c cid=${readyInfo.cid} bvid=${readyInfo.bvid}")
          if (msg.isBlank()) {
            Toast.makeText(context, context.getString(R.string.danmaku_empty_content), Toast.LENGTH_SHORT).show()
          } else {
            val progressMs = playbackPositionState.longValue
            danmakuSending = true
            scope.launch {
              val result = runCatching {
                playbackRepository.sendDanmaku(
                  cid = readyInfo.cid,
                  bvid = readyInfo.bvid,
                  msg = msg,
                  progressMs = progressMs,
                )
              }
              danmakuSending = false
              result
                .onSuccess { posted ->
                  if (posted != null) {
                    // 本地插入,立即在弹幕层渲染(白色滚动 + 粉色粗描边识别)。
                    // showAtMs 用响应回来时的实时播放头 + 前置偏移:发送网络请求耗时 1-3s,
                    // 期间视频在播,用发送时的 progressMs 会让 showAtMs 落后于实际播放头被引擎跳过
                    // (Bytedance 对 showAtTime < start(time) 不显示)。实时位置 + 1s 保证落在 set time 之后。
                    val livePos = player.currentPosition
                    val showAtMs = livePos + LocalDanmakuLeadMs
                    danmakuEntries = danmakuEntries + DanmakuEntry(
                      showAtMs = showAtMs,
                      text = msg,
                      mode = DanmakuMode.Scroll,
                      color = android.graphics.Color.WHITE,
                      isMine = true,
                    )
                    danmakuInputText = ""
                    danmakuInputActive = false
                    keyboardController?.hide()
                    Toast.makeText(context, context.getString(R.string.danmaku_sent), Toast.LENGTH_SHORT).show()
                  } else {
                    // sendDanmaku 对未登录/参数非法返回 null(未抛)。
                    Toast.makeText(context, context.getString(R.string.danmaku_send_requires_login), Toast.LENGTH_LONG).show()
                  }
                }
                .onFailure { error ->
                  if (error is CancellationException) throw error
                  Log.w(DanmakuSendLogTag, "send danmaku failed", error)
                  val message = when (error) {
                    is BiliApiCodeException -> context.getString(R.string.danmaku_api_error, error.code, error.biliMessage)
                    is BiliNetworkException -> context.getString(R.string.danmaku_network_error, error.statusCode)
                    else -> context.getString(R.string.danmaku_send_failed, error.localizedMessage ?: error::class.simpleName)
                  }
                  Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
            }
          }
        }
        // 画质「自动」态(对齐 TV / 油管官方):仅 YouTube,preferredQualityId 不锁档 = SABR ABR 自适应。
        val autoQualitySupported = activeRequest.isYoutube
        val autoQualityActive = autoQualitySupported && activeRequest.preferredQualityId == null
        val currentQualityDescription = readyInfo.qualities.firstOrNull { it.id == actualQualityId }?.description
          ?: readyInfo.selectedQuality.description
        // 画质选中动作:横屏文字入口与竖屏 HD 图标入口共用(选中即重载,续播当前位置)。
        val onQualitySelected: (PlaybackQuality) -> Unit = { q ->
          showQualityMenu = false
          if (!autoQualityActive && q.id == actualQualityId) {
            // 点当前档不重载(用户要求):同档再选一次只关菜单,不重跑 resolve。
            Log.i(MobilePlayerLogTag, "点当前清晰度,忽略重载: 点=${q.id} '${q.description}' bvid=${activeRequest.bvid}")
          } else {
            Log.i(MobilePlayerLogTag, "点清晰度: usingCachedPlayback=$usingCachedPlayback 点=${q.id} '${q.description}' 现播档=$actualQualityId 菜单档数=${readyInfo.qualities.size} bvid=${activeRequest.bvid} cid=${activeRequest.cid}")
            selectedQualityId = q.id
            actualQualityId = q.id
            scope.launch {
              loadRequest(activeRequest.copy(
                startPositionMs = player.currentPosition.takeIf { it > 0L }
                  ?: playbackPositionState.longValue,
                // P11-389:切档续播点以当前播放头为准,别被 saved progress 拉回去(真机倒退 7.2s)。
                forceStartPosition = true,
                preferredQualityId = q.id,
              ))
            }
          }
        }
        // 选中「自动」:清掉锁档值重跑 resolve,交回 ABR;已在自动态则只关菜单。
        val onSelectAutoQuality: () -> Unit = {
          showQualityMenu = false
          if (!autoQualityActive) {
            Log.i(MobilePlayerLogTag, "切换清晰度→自动(ABR): bvid=${activeRequest.bvid}")
            selectedQualityId = null
            scope.launch {
              loadRequest(activeRequest.copy(
                startPositionMs = player.currentPosition.takeIf { it > 0L }
                  ?: playbackPositionState.longValue,
                forceStartPosition = true, // P11-389:同上,切回自动不许倒退
                preferredQualityId = null,
              ))
            }
          }
        }
        if (fullscreen) {
          // P11-78 B站式横屏底栏:时间行(左上)→ 全宽进度条 → 控制行
          // (⏸/⏭ 弹幕开关 弹幕设置 弹幕胶囊 | 选集 倍速 画质文字 全屏退出)。竖屏底栏保持原布局不变。
          // 下一集可用性按当前 metadata/playQueue 记忆化,避免进度 tick 重组每 500ms 重算打日志。
          val nextRequest = remember(activeRequest, metadata, playQueue) { computeNextRequest() }
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color.Black)
              .padding(horizontal = 12.dp, vertical = 4.dp),
          ) {
            Text(
              text = "${formatMs(positionMs)} / ${formatMs(durationMs)}",
              color = Color.White,
              style = MaterialTheme.typography.labelMedium,
            )
            SlimSeekSlider(
              value = (seekPreviewMs ?: positionMs).toFloat().coerceIn(0f, durationMs.toFloat()),
              valueRange = 0f..durationMs.toFloat(),
              onValueChange = {
                if (seekPreviewMs == null) wasPlayingBeforeSeek = player.playWhenReady
                seekPreviewMs = it.toLong()
              },
              onValueChangeFinished = {
                seekPreviewMs?.let { target ->
                  routeSeek(target)
                  playbackPositionState.longValue = target
                  danmakuSyncToken += 1L
                }
                if (wasPlayingBeforeSeek) player.play()
                seekPreviewMs = null
              },
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
              bufferedFraction = (player.bufferedPercentage / 100f).coerceIn(0f, 1f),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              MobilePlayerIconButton(
                iconRes = if (isPlaying) R.drawable.ic_player_pause else R.drawable.ic_player_play,
                contentDescription = stringResource(if (isPlaying) R.string.player_control_pause else R.string.player_control_play),
                tint = Color.White,
                onClick = {
                  pauseInteractionToken++
                  togglePlayback()
                },
              )
              // 下一集:仅当有可播下一项(播放列表后续 / 分P下一集)显示;B站恒显,我们按可用性显隐。
              if (nextRequest != null) {
                MobilePlayerIconButton(
                  iconRes = R.drawable.ic_player_next,
                  contentDescription = stringResource(R.string.player_control_next_episode),
                  tint = Color.White,
                  onClick = { scope.launch { loadRequest(nextRequest) } },
                )
              }
              if (!activeRequest.isYoutube) {
                // 弹幕开关:直接切换弹幕层显隐(持久化)。
                MobilePlayerIconButton(
                  iconRes = R.drawable.ic_player_subtitles,
                  contentDescription = stringResource(R.string.player_settings_danmaku_toggle),
                  tint = if (danmakuSettings.enabled) BiliColors.BiliPink else BiliColors.TextPrimary,
                  onClick = { scope.launch { danmakuSettingsStore.setEnabled(!danmakuSettings.enabled) } },
                )
                // 弹幕设置:打开既有设置面板(倍速/弹幕/分享)。
                MobilePlayerIconButton(
                  iconRes = R.drawable.ic_nav_settings,
                  contentDescription = stringResource(R.string.player_settings_danmaku),
                  tint = Color.White,
                  onClick = { settingsSheet = true },
                )
                // 弹幕胶囊输入(B站式):占据中部弹性空间,键盘发送/点「发送」。
                DanmakuPill(
                  text = danmakuInputText,
                  onTextChange = { if (it.length <= 100) danmakuInputText = it },
                  sending = danmakuSending,
                  onSend = sendDanmakuAction,
                  modifier = Modifier.weight(1f),
                )
              } else {
                Spacer(Modifier.weight(1f))
              }
              // 选集:多P/PGC/影视库分集才显示(与简介 Tab 同源 metadata.pages)。
              if ((metadata?.pages?.size ?: 0) > 1) {
                TextButton(onClick = { showEpisodeSheet = true }) {
                  Text(stringResource(R.string.player_control_episodes), color = Color.White)
                }
              }
              // 倍速:文字按钮(非 1.0x 时显示当前倍速),菜单列全部档位。
              Box {
                TextButton(onClick = { showSpeedMenu = true }) {
                  Text(
                    text = if (playbackSpeed == 1f) stringResource(R.string.player_speed_label)
                    else "${playbackSpeed}x",
                    color = Color.White,
                  )
                }
                DropdownMenu(
                  expanded = showSpeedMenu,
                  onDismissRequest = { showSpeedMenu = false },
                  containerColor = Color(0xFF1A1A20),
                ) {
                  PlaybackSpeedOptions.forEach { rate ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = "${rate}x",
                          color = if (rate == playbackSpeed) Color(0xFFFB7299) else Color.White,
                        )
                      },
                      onClick = {
                        showSpeedMenu = false
                        playbackSpeed = rate
                        player.setPlaybackSpeed(rate)
                      },
                    )
                  }
                }
              }
              // 画质:文字按钮显示当前实际档位(显示=实际播放);缓存命中只读静态文字。
              if (usingCachedPlayback) {
                Text(
                  text = readyInfo.selectedQuality.description,
                  color = Color.White,
                  style = MaterialTheme.typography.labelLarge,
                  modifier = Modifier.padding(horizontal = 8.dp),
                )
              } else if (readyInfo.qualities.isNotEmpty()) {
                PlaybackQualityMenu(
                  qualities = readyInfo.qualities,
                  actualQualityId = actualQualityId,
                  currentQualityDescription = currentQualityDescription,
                  autoQualitySupported = autoQualitySupported,
                  autoQualityActive = autoQualityActive,
                  expanded = showQualityMenu,
                  onDismiss = { showQualityMenu = false },
                  onSelect = onQualitySelected,
                  onSelectAuto = onSelectAutoQuality,
                  trigger = {
                    TextButton(onClick = { showQualityMenu = true }) {
                      Text(
                        text = readyInfo.qualities.firstOrNull { it.id == actualQualityId }?.description
                          ?: readyInfo.selectedQuality.description,
                        color = Color.White,
                      )
                    }
                  },
                )
              }
              // 全屏退出保留在行尾(B站靠返回手势退出,我们保留显式入口避免无从退出的回归)。
              MobilePlayerIconButton(
                iconRes = R.drawable.ic_player_fullscreen_exit,
                contentDescription = stringResource(R.string.player_fullscreen_exit),
                tint = Color.White,
                onClick = { fullscreen = false },
              )
            }
          }
        } else {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
          // 发送弹幕:内联输入栏(TextField + 发送),发在当前播放位置 progress 毫秒。
          // YouTube 无弹幕,所有 YouTube 播放不显示。
          if (danmakuInputActive && !activeRequest.isYoutube) {
            DanmakuInputBar(
              text = danmakuInputText,
              onTextChange = { if (it.length <= 100) danmakuInputText = it },
              sending = danmakuSending,
              onSend = sendDanmakuAction,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(formatMs(positionMs), color = Color.White)
            SlimSeekSlider(
              value = (seekPreviewMs ?: positionMs).toFloat().coerceIn(0f, durationMs.toFloat()),
              valueRange = 0f..durationMs.toFloat(),
              onValueChange = {
                if (seekPreviewMs == null) wasPlayingBeforeSeek = player.playWhenReady
                seekPreviewMs = it.toLong()
              },
              onValueChangeFinished = {
                seekPreviewMs?.let { target ->
                  routeSeek(target)
                  playbackPositionState.longValue = target
                  danmakuSyncToken += 1L
                }
                if (wasPlayingBeforeSeek) player.play()
                seekPreviewMs = null
              },
              modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
              bufferedFraction = (player.bufferedPercentage / 100f).coerceIn(0f, 1f),
            )
            Text(formatMs(durationMs), color = Color.White)
            // 上一个/下一个(◀▶)按钮已移除:播放列表里紧挨缓存清晰度静态文字,点"清晰度"易误触切下一集。
            // 与在线播放器对齐,进度条行只保留清晰度/音轨入口。
            // alpha.9X(恢复清晰度选择):HD 画质按钮 + 档位菜单(抽成 PlaybackQualityMenu,横屏文字入口共用)。
            // 缓存命中:清晰度只读——显示缓存清晰度静态文字,不可切换(本地源无多轨)。
            val qualities = readyInfo.qualities
            if (usingCachedPlayback) {
              Text(
                text = readyInfo.selectedQuality.description,
                color = BiliColors.TextPrimary,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
            } else if (qualities.isNotEmpty()) {
              PlaybackQualityMenu(
                qualities = qualities,
                actualQualityId = actualQualityId,
                currentQualityDescription = currentQualityDescription,
                autoQualitySupported = autoQualitySupported,
                autoQualityActive = autoQualityActive,
                expanded = showQualityMenu,
                onDismiss = { showQualityMenu = false },
                onSelect = onQualitySelected,
                onSelectAuto = onSelectAutoQuality,
                trigger = {
                  MobilePlayerIconButton(
                    iconRes = R.drawable.ic_player_hd,
                    contentDescription = stringResource(R.string.player_settings_quality),
                    tint = BiliColors.TextPrimary,
                    onClick = { showQualityMenu = true },
                  )
                },
              )
            }
            // 音轨切换入口:仅 YouTube 多音轨(多语言配音)视频显示。列出全部可选音轨,选中即重载。
            val audioTracks = readyInfo.availableAudioTracks
            if (activeRequest.isYoutube && audioTracks.size > 1) {
              Box {
                MobilePlayerIconButton(
                  iconRes = R.drawable.ic_player_audio_track,
                  contentDescription = stringResource(R.string.player_audio_track),
                  tint = BiliColors.TextPrimary,
                  onClick = { showAudioMenu = true },
                )
                DropdownMenu(
                  expanded = showAudioMenu,
                  onDismissRequest = { showAudioMenu = false },
                  containerColor = Color(0xFF1A1A20),
                ) {
                  audioTracks.forEach { track ->
                    // 未显式选轨时高亮默认/原声轨(isDefault);已选则高亮命中轨。
                    val selected = if (activeRequest.preferredAudioTrackId != null) {
                      track.id == activeRequest.preferredAudioTrackId
                    } else {
                      track.isDefault
                    }
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = track.displayName ?: track.languageCode ?: track.id,
                          color = if (selected) Color(0xFFFB7299) else Color.White,
                        )
                      },
                      onClick = {
                        showAudioMenu = false
                        scope.launch {
                          loadRequest(activeRequest.copy(
                            startPositionMs = player.currentPosition.takeIf { it > 0L }
                              ?: playbackPositionState.longValue,
                            forceStartPosition = true, // P11-389:切音轨同上
                            preferredAudioTrackId = track.id,
                          ))
                        }
                      },
                    )
                  }
                }
              }
            }
            // 发送弹幕入口:点开底栏内联输入栏(DanmakuInputBar),发在当前播放位置。
            // 图标复用 ic_player_subtitles(TV 弹幕设置亦用此图标);激活态高亮 BiliPink。
            // YouTube 无弹幕,所有 YouTube 播放不显示此按钮。
            if (!activeRequest.isYoutube) {
              MobilePlayerIconButton(
                iconRes = R.drawable.ic_player_subtitles,
                contentDescription = stringResource(R.string.danmaku_send),
                tint = if (danmakuInputActive) BiliColors.BiliPink else BiliColors.TextPrimary,
                onClick = { danmakuInputActive = !danmakuInputActive },
              )
            }
            // 下载入口:打开清晰度选择对话框,确认后入队下载。直播/IPTV/红果不可下载;已缓存(命中本地源)隐藏。
            if (!activeRequest.isLive && !activeRequest.isIptv && !activeRequest.isTvbox && !usingCachedPlayback) {
              MobilePlayerIconButton(
                iconRes = R.drawable.ic_player_download,
                contentDescription = stringResource(R.string.downloads_menu_download),
                tint = BiliColors.TextPrimary,
                onClick = { showDownloadDialog = true },
              )
            }
            // 手动沉浸式全屏入口(强制方向 + 隐藏系统栏);所有视频都显示。居中播放由播放/暂停驱动,与此独立。
            MobilePlayerIconButton(
              iconRes = if (fullscreen) R.drawable.ic_player_fullscreen_exit else R.drawable.ic_player_fullscreen,
              contentDescription = if (fullscreen) stringResource(R.string.player_fullscreen_exit)
              else stringResource(R.string.player_fullscreen),
              tint = BiliColors.TextPrimary,
              onClick = { fullscreen = !fullscreen },
            )
          }
        }
        }
      }

      // 设置弹窗:倍速 / 弹幕 / 分享(画质已移至底栏 HD 按钮)
      if (settingsSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
          onDismissRequest = { settingsSheet = false },
          sheetState = sheetState,
          containerColor = Color(0xFF1A1A20),
        ) {
          PlayerSettingsSheet(
            playbackSpeed = playbackSpeed,
            onSpeedSelected = { rate ->
              playbackSpeed = rate
              player.setPlaybackSpeed(rate)
            },
            subtitleTracks = (playerState as? MobilePlayerState.Ready)?.info?.subtitleTracks.orEmpty(),
            selectedSubtitleTrackId = selectedSubtitleTrackId,
            onSubtitleSelected = { trackId ->
              // P11-120:纯客户端轨道选择(懒加载轨此刻才开始拉 WebVTT),不重载源、位置不变。
              selectedSubtitleTrackId = trackId
              SubtitleTracks.applySelection(
                player,
                (playerState as? MobilePlayerState.Ready)?.info?.subtitleTracks.orEmpty(),
                trackId,
              )
            },
            danmakuSettings = danmakuSettings,
            onDanmakuEnabled = { scope.launch { danmakuSettingsStore.setEnabled(it) } },
            onDanmakuOpacity = { scope.launch { danmakuSettingsStore.setOpacity(it) } },
            onDanmakuFontSize = { scope.launch { danmakuSettingsStore.setFontSize(it) } },
            onDanmakuArea = { scope.launch { danmakuSettingsStore.setArea(it) } },
            onDanmakuSpeed = { scope.launch { danmakuSettingsStore.setSpeed(it) } },
            onDanmakuAllowTop = { scope.launch { danmakuSettingsStore.setAllowTop(it) } },
            onDanmakuAllowBottom = { scope.launch { danmakuSettingsStore.setAllowBottom(it) } },
            onDanmakuCapacity = { c -> scope.launch { danmakuSettingsStore.setCapacity(c) } },
            onShare = {
              settingsSheet = false
              shareVideo()
            },
          )
        }
      }

      // P11-78 选集底部弹层(B站式横屏底栏「选集」入口):列出 metadata.pages
      // (多P/PGC 分集/影视库线路分集),点选切播(共用 selectEpisode)。
      // P11-80 对齐官方选集面板:两列紧凑卡(序号+标题+角标),当前集粉色高亮。
      if (showEpisodeSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
          onDismissRequest = { showEpisodeSheet = false },
          sheetState = sheetState,
          containerColor = Color(0xFF1A1A20),
        ) {
          val pages = metadata?.pages ?: emptyList()
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 420.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 8.dp),
          ) {
            Text(
              text = stringResource(R.string.player_control_episodes),
              color = Color.White,
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            pages.chunked(2).forEach { rowEps ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                rowEps.forEach { ep ->
                  val selected = if (activeRequest.isTvbox) {
                    ep.page == activeRequest.tvboxEpisodeIndex
                  } else {
                    ep.cid == activeRequest.cid || (ep.epId > 0L && ep.epId == activeRequest.epId)
                  }
                  EpisodeSheetCard(
                    ep = ep,
                    selected = selected,
                    onSelect = {
                      showEpisodeSheet = false
                      selectEpisode(ep)
                    },
                    modifier = Modifier.weight(1f),
                  )
                }
                if (rowEps.size == 1) {
                  Spacer(Modifier.weight(1f))
                }
              }
              Spacer(Modifier.height(8.dp))
            }
          }
        }
      }

      // 下载清晰度选择对话框:确认后入队下载(Toast 反馈)。
      if (showDownloadDialog) {
        val readyInfo = (playerState as? MobilePlayerState.Ready)?.info
        MobileDownloadQualityDialog(
          isYoutube = activeRequest.isYoutube,
          biliQualities = readyInfo?.qualities ?: emptyList(),
          onDismiss = { showDownloadDialog = false },
          onConfirm = { choice ->
            showDownloadDialog = false
            scope.launch {
              downloadManager.enqueue(activeRequest, choice)
                .onSuccess {
                  Toast.makeText(context, context.getString(R.string.downloads_enqueued), Toast.LENGTH_SHORT).show()
                }
                .onFailure { e ->
                  Toast.makeText(context, e.message ?: context.getString(R.string.downloads_enqueue_failed), Toast.LENGTH_LONG).show()
                }
            }
          },
        )
      }

      // 播放态:简介/评论 Tab 分栏填底(weight 1f,视频居中+底栏之后),复用暂停态同款 Tab。
      // 底栏因视频垂直居中而偏下(区别于暂停态视频贴顶底栏偏上)。
      if (isPlayingInline) {
        MobilePlayerIntroCommentTabs(
          metadata = metadata,
          youtubeDetail = youtubeDetail,
          youtubeDetailLoading = youtubeDetailLoading,
          isYoutube = activeRequest.isYoutube,
          request = activeRequest,
          relatedVideos = relatedVideos,
          isPgc = activeRequest.isPgc,
          videoRepository = videoRepository,
          youtubePlaylistStore = youtubePlaylistStore,
          onPlayVideo = playPlaylistVideo,
          onOpenUpSpace = onOpenUpSpace,
          onOpenYoutubeChannel = onOpenYoutubeChannel,
          onShare = { shareVideo() },
          onSelectPage = selectEpisode,
          modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
        )
      }
    }
  }
  // 下半区(外层):播放态简介/评论 Tab 已移入视频区填底;暂停态同款 Tab 分栏;全屏不渲染。
  when {
    isPausedSplit -> MobilePlayerIntroCommentTabs(
      metadata = metadata,
      youtubeDetail = youtubeDetail,
      youtubeDetailLoading = youtubeDetailLoading,
      isYoutube = activeRequest.isYoutube,
      request = activeRequest,
      relatedVideos = relatedVideos,
      isPgc = activeRequest.isPgc,
      videoRepository = videoRepository,
      youtubePlaylistStore = youtubePlaylistStore,
      onPlayVideo = playPlaylistVideo,
      onOpenUpSpace = onOpenUpSpace,
      onOpenYoutubeChannel = onOpenYoutubeChannel,
      onShare = { shareVideo() },
      onSelectPage = selectEpisode,
    )
  }
  }
}

/**
 * 瘦身 seek 滑块:Canvas 自绘细轨道(3dp)+ 小拇指(5dp 半径),总高约 20dp,
 * 替代 Material3 Slider(~48dp)以解决"进度条上下太厚"。seek 逻辑由调用方经
 * onValueChange/onValueChangeFinished 复用(与原 Slider 一致)。
 * 拖拽时拇指实时跟随 value(调用方传 seekPreviewMs ?: positionMs)。
 */
@Composable
private fun SlimSeekSlider(
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: () -> Unit,
  modifier: Modifier = Modifier,
  bufferedFraction: Float = 0f,
) {
  val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0f)
  val fraction = if (span > 0f) ((value - valueRange.start) / span).coerceIn(0f, 1f) else 0f
  val buffered = bufferedFraction.coerceIn(0f, 1f)
  var widthPx by remember { mutableStateOf(1f) }
  var dragFraction by remember { mutableStateOf<Float?>(null) }
  val current = dragFraction ?: fraction
  Box(
    modifier
      .height(20.dp)
      .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
      .pointerInput(valueRange) {
        detectHorizontalDragGestures(
          onDragStart = { offset ->
            val f = (offset.x / widthPx).coerceIn(0f, 1f)
            dragFraction = f
            onValueChange(f * span + valueRange.start)
          },
          onHorizontalDrag = { change, _ ->
            val f = (change.position.x / widthPx).coerceIn(0f, 1f)
            dragFraction = f
            onValueChange(f * span + valueRange.start)
          },
          onDragEnd = {
            onValueChangeFinished()
            dragFraction = null
          },
          onDragCancel = { dragFraction = null },
        )
      },
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val trackPx = 3.dp.toPx()
      val thumbPx = 5.dp.toPx()
      val cy = size.height / 2f
      val corner = CornerRadius(trackPx / 2f, trackPx / 2f)
      drawRoundRect(
        color = Color(0x66FFFFFF),
        topLeft = Offset(0f, cy - trackPx / 2f),
        size = Size(size.width, trackPx),
        cornerRadius = corner,
      )
      // P11-327:缓冲段(已缓冲到哪)用比轨道更亮的 token,和 TV 进度条同语义。
      if (buffered > 0f) {
        drawRoundRect(
          color = BiliColors.ProgressBuffered,
          topLeft = Offset(0f, cy - trackPx / 2f),
          size = Size(size.width * buffered, trackPx),
          cornerRadius = corner,
        )
      }
      drawRoundRect(
        color = BiliColors.BiliPink,
        topLeft = Offset(0f, cy - trackPx / 2f),
        size = Size(size.width * current, trackPx),
        cornerRadius = corner,
      )
      drawCircle(
        color = Color.White,
        radius = thumbPx,
        center = Offset(size.width * current, cy),
      )
    }
  }
}

/**
 * P11-120:字幕轨按钮文案。显示名缺省回落语言码;自动生成(asr)轨加本地化后缀
 * (同语言常有 en 与 en-asr 两条,不标分不清)。
 */
@Composable
private fun subtitleTrackLabel(track: PlaybackTrack): String {
  val label = com.kirin.mt.ui.i18n.convertChineseText(SubtitleTracks.labelOf(track))
  return if (track.isAutoGenerated) {
    stringResource(R.string.player_subtitle_auto, label)
  } else {
    label
  }
}

private fun formatMs(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val m = totalSeconds / 60
  val s = totalSeconds % 60
  return "%d:%02d".format(m, s)
}

private val PlaybackSpeedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)

/**
 * 播放器设置弹窗:倍速(列表)/ 弹幕(开关 + 4 滑块 + 顶底开关)/ 分享。
 * 画质已移至底栏 HD 按钮(进度条与全屏之间);倍速实时设 player.playbackSpeed;
 * 弹幕经 DanmakuSettingsStore 持久化。
 */
@Composable
private fun PlayerSettingsSheet(
  playbackSpeed: Float,
  onSpeedSelected: (Float) -> Unit,
  /** P11-120:可选字幕轨(空=该视频无字幕,整段不显示)。 */
  subtitleTracks: List<PlaybackTrack>,
  /** P11-120:当前字幕轨 id(null=关闭)。 */
  selectedSubtitleTrackId: Int?,
  onSubtitleSelected: (Int?) -> Unit,
  danmakuSettings: com.kirin.mt.core.player.DanmakuSettings,
  onDanmakuEnabled: (Boolean) -> Unit,
  onDanmakuOpacity: (Float) -> Unit,
  onDanmakuFontSize: (Int) -> Unit,
  onDanmakuArea: (Float) -> Unit,
  onDanmakuSpeed: (Int) -> Unit,
  onDanmakuAllowTop: (Boolean) -> Unit,
  onDanmakuAllowBottom: (Boolean) -> Unit,
  onDanmakuCapacity: (com.kirin.mt.core.player.DanmakuCapacity) -> Unit,
  onShare: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
  ) {
    SectionTitle(stringResource(R.string.player_settings_speed))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      PlaybackSpeedOptions.forEach { rate ->
        val selected = rate == playbackSpeed
        TextButton(onClick = { onSpeedSelected(rate) }) {
          Text(
            text = "${rate}x",
            color = if (selected) Color(0xFFFB7299) else Color.White,
          )
        }
      }
    }

    // P11-120:字幕(仅该视频有字幕轨时显示)。行内横排按钮,与倍速/弹幕容量同一形态。
    // 字幕轨是懒加载轨:选中才去拉 WebVTT,「关闭」时一个请求都不发。
    if (subtitleTracks.isNotEmpty()) {
      SectionTitle(stringResource(R.string.player_subtitle))
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TextButton(onClick = { onSubtitleSelected(null) }) {
          Text(
            text = stringResource(R.string.player_subtitle_off),
            color = if (selectedSubtitleTrackId == null) Color(0xFFFB7299) else Color.White,
          )
        }
        subtitleTracks.forEach { track ->
          val selected = track.id == selectedSubtitleTrackId
          TextButton(onClick = { onSubtitleSelected(track.id) }) {
            Text(
              text = subtitleTrackLabel(track),
              color = if (selected) Color(0xFFFB7299) else Color.White,
            )
          }
        }
      }
    }

    SectionTitle(stringResource(R.string.player_settings_danmaku))
    SettingRow(stringResource(R.string.player_settings_danmaku_toggle)) {
      Switch(checked = danmakuSettings.enabled, onCheckedChange = onDanmakuEnabled)
    }
    SliderRow(stringResource(R.string.player_settings_danmaku_opacity), danmakuSettings.opacity, 0.1f..1f) { onDanmakuOpacity(it) }
    SliderRow(stringResource(R.string.player_settings_danmaku_font_size), danmakuSettings.fontSize.toFloat(), 16f..36f) { onDanmakuFontSize(it.toInt()) }
    SliderRow(stringResource(R.string.player_settings_danmaku_area), danmakuSettings.area, 0.25f..1f) { onDanmakuArea(it) }
    SliderRow(stringResource(R.string.player_settings_danmaku_speed), danmakuSettings.speed.toFloat(), 3f..7f, steps = 3) { onDanmakuSpeed(it.toInt()) }
    SettingRow(stringResource(R.string.player_settings_danmaku_top)) {
      Switch(checked = danmakuSettings.allowTop, onCheckedChange = onDanmakuAllowTop)
    }
    SettingRow(stringResource(R.string.player_settings_danmaku_bottom)) {
      Switch(checked = danmakuSettings.allowBottom, onCheckedChange = onDanmakuAllowBottom)
    }
    SettingRow(stringResource(R.string.player_settings_danmaku_capacity)) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        com.kirin.mt.core.player.DanmakuCapacity.entries.forEach { c ->
          val selected = c == danmakuSettings.capacity
          TextButton(onClick = { onDanmakuCapacity(c) }) {
            Text(
              text = stringResource(c.labelRes),
              color = if (selected) Color(0xFFFB7299) else Color.White,
            )
          }
        }
      }
    }

    SectionTitle(stringResource(R.string.player_share))
    SettingRow(stringResource(R.string.share_video)) {
      TextButton(onClick = onShare) {
        Text(stringResource(R.string.player_share), color = Color(0xFFFB7299))
      }
    }
    Spacer(Modifier.padding(top = 8.dp))
  }
}

/**
 * 简介头部:标题 / UP 主行 / 数据行(播放·弹幕·发布时间)/ 简介 desc。纯渲染(无本地状态),
 * 供完整 简介 Tab(MobilePlayerIntroTab)复用(播放态/暂停态共用 MobilePlayerIntroCommentTabs)。
 */
@Composable
private fun MobilePlayerIntroHeader(
  metadata: PlaybackVideoMetadata,
  request: PlaybackRequest,
  onOpenUpSpace: (Long, String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  Column(modifier = modifier) {
    // 标题
    Text(
      text = metadata.title.ifBlank { request.title },
      color = Color.White,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )

    // UP 主行(头像 + 名):PGC 无 owner 时整行隐藏。点头像/名进 UP 主页。
    if (metadata.ownerMid > 0L && metadata.ownerName.isNotBlank()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 10.dp)
          .clip(RoundedCornerShape(8.dp))
          .clickable {
            onOpenUpSpace(metadata.ownerMid, metadata.ownerName, metadata.ownerFace)
          },
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val avatarModifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surfaceVariant)
        if (metadata.ownerFace.isBlank()) {
          Box(modifier = avatarModifier)
        } else {
          AsyncImage(
            model = remember(context, metadata.ownerFace) {
              buildOwnerAvatarRequest(context, metadata.ownerFace)
            },
            contentDescription = metadata.ownerName,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = avatarModifier,
          )
        }
        Spacer(Modifier.width(10.dp))
        Text(
          text = metadata.ownerName,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // 数据行:播放 · 弹幕 · 发布时间(pubdate 为秒,转 yyyy-MM-dd)
    val pubdateText = remember(metadata.pubdate) {
      if (metadata.pubdate <= 0L) "" else
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(metadata.pubdate * 1000L))
    }
    val metaParts = buildList {
      if (metadata.viewCount > 0) add(context.getString(R.string.player_view_count_format, formatCount(metadata.viewCount, context.resources)))
      if (metadata.danmakuCount > 0) add(context.getString(R.string.player_danmaku_count_format, formatCount(metadata.danmakuCount, context.resources)))
      if (pubdateText.isNotBlank()) add(pubdateText)
    }
    if (metaParts.isNotEmpty()) {
      Text(
        text = metaParts.joinToString(" · "),
        color = BiliColors.TextSecondary,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(top = 8.dp),
      )
    }

    // 简介 desc
    if (metadata.desc.isNotBlank()) {
      Text(
        text = metadata.desc,
        color = BiliColors.TextSecondary,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(top = 10.dp),
      )
    }
  }
}

/**
 * YouTube 简介 Tab:标题 / 频道行(头像+名) / 数据行(观看·点赞·发布时间) / 简介 desc。
 * YouTube 无 B 站 view 元数据,由 /player videoDetails + /next 工具栏填充;youtubeDetail 未就绪时居中加载圈。
 * 无 B 站投币行;简介可能很长,可纵向滚动。
 */
@Composable
private fun MobileYoutubeIntroTab(
  youtubeDetail: YoutubeVideoDetail?,
  loading: Boolean,
  request: PlaybackRequest,
  relatedVideos: List<VideoSummary>,
  youtubePlaylistStore: com.kirin.mt.core.youtube.YoutubePlaylistStore,
  onPlayVideo: (VideoSummary) -> Unit,
  onOpenChannel: (channelId: String, channelName: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val detail = youtubeDetail
  val context = LocalContext.current
  // hooks 规则:collectAsState 等必须在早期 return 之前无条件调用。
  var showPlaylistPicker by remember { mutableStateOf(false) }
  if (detail == null) {
    // 加载中显示转圈;加载完仍未取到(受限视频/解析失败)显示占位,避免永远转圈。
    Box(
      modifier = modifier.background(Color.Black),
      contentAlignment = Alignment.Center,
    ) {
      if (loading) {
        CircularProgressIndicator()
      } else {
        Text(
          text = stringResource(R.string.player_desc_unavailable),
          color = BiliColors.TextSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
    return
  }
  Column(
    modifier = modifier
      .background(Color.Black)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
  ) {
    // 标题
    Text(
      text = detail.title.ifBlank { request.title },
      color = Color.White,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
    // 频道行(头像 + 名)。/player 无频道头像字段,渲染占位圆。点击进频道主页:
    // channelId 优先 /player videoDetails,缺省回退卡片携带的 request.channelId;
    // 两者皆缺时仍回调,由 shell 按频道名解析(resolveChannel)后进频道页。
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .clickable {
          val cid = detail.channelId.ifBlank { request.channelId }
          val name = detail.channelName.ifBlank { request.ownerName }
          if (cid.isNotBlank() || name.isNotBlank()) onOpenChannel(cid, name)
        }
        .padding(top = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val avatarModifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
      // /player 无频道头像字段,回退卡片携带的 ownerFace(卡片已由数据层填 YouTube 头像)。
      // 走 buildOwnerAvatarRequest:归一化协议相对 `//yt3...` 且识别 googleusercontent 裸请求,
      // 否则协议相对 URL 直接加载失败 → 播放器头像空白(频道主页正常)。
      val avatarUrl = detail.channelAvatarUrl.ifBlank { request.ownerFace }
      if (avatarUrl.isBlank()) {
        Box(modifier = avatarModifier)
      } else {
        AsyncImage(
          model = remember(context, avatarUrl) { buildOwnerAvatarRequest(context, avatarUrl) },
          contentDescription = detail.channelName,
          contentScale = androidx.compose.ui.layout.ContentScale.Crop,
          modifier = avatarModifier,
        )
      }
      Spacer(Modifier.width(10.dp))
      Text(
        text = detail.channelName.ifBlank { "YouTube" },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    // 数据行:观看 · 发布时间(pubdate 为秒,转 yyyy-MM-dd)。
    // 优先 /player 的 publishDate;缺省(受限/解析失败等 microformat 无 publishDate)回退卡片携带的
    // request.pubdate(对齐 B 站 data 行,后者恒用卡片 pubdate,保证发布时间恒显示)。
    val effectivePubdate = detail.publishedAt?.takeIf { it > 0L } ?: request.pubdate
    val pubdateText = if (effectivePubdate > 0L) {
      SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(effectivePubdate * 1000L))
    } else {
      ""
    }
    // 诊断:数据行最终渲染的发布时间来源与值(真机确认「非全屏简介」发布时间是否补上)。
    Log.i(MobilePlayerLogTag, "youtubeIntro pubdate publishedAt=${detail.publishedAt} request=${request.pubdate} effective=${effectivePubdate} rendered='$pubdateText' videoId=${detail.videoId}")
    // formatCount 只收 Int，YouTube 的 viewCount/likeCount 是 Long，先收敛到 Int。
    val viewCountInt = (detail.viewCount ?: 0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val likeCountInt = (detail.likeCount ?: 0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val metaParts = buildList {
      if (viewCountInt > 0) add(context.getString(R.string.player_view_count_format, formatCount(viewCountInt, context.resources)))
      if (likeCountInt > 0) add(context.getString(R.string.player_like_count_format, formatCount(likeCountInt, context.resources)))
      if (pubdateText.isNotBlank()) add(pubdateText)
    }
    if (metaParts.isNotEmpty()) {
      Text(
        text = metaParts.joinToString(" · "),
        color = BiliColors.TextSecondary,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(top = 8.dp),
      )
    }
    // 简介 desc
    if (detail.description.isNotBlank()) {
      Text(
        text = detail.description,
        color = BiliColors.TextSecondary,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(top = 10.dp),
      )
    }
    // 加入播放列表:打开播放列表选择/新建弹窗(/player 无 channelId 字段,存卡缺少 channelId,不影响播放与删除)。
    TextButton(
      onClick = { showPlaylistPicker = true },
      modifier = Modifier.padding(top = 12.dp),
    ) {
      Text(stringResource(R.string.add_to_playlist))
    }

    // 相关视频:播放列表后续视频(播放列表起播时由外层注入),单列展示,点击切播。
    if (relatedVideos.isNotEmpty()) {
      Text(
        text = stringResource(R.string.playlist_section_related),
        color = Color.White,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 20.dp, bottom = 6.dp),
      )
      relatedVideos.forEach { v ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onPlayVideo(v) }
            .padding(vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .width(110.dp)
              .height(62.dp)
              .clip(RoundedCornerShape(8.dp)),
          ) {
            AsyncImage(
              model = v.pic,
              contentDescription = v.title,
              contentScale = androidx.compose.ui.layout.ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            // 源角标(会员等):右上粉底 pill——这段「播放列表后续」原先整块没有角标(P11-121 补齐,对齐 TV VideoCard)。
            if (v.badge.isNotBlank()) {
              SourceBadge(
                text = v.badge,
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(2.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
            Text(
              text = v.title,
              color = Color.White,
              style = MaterialTheme.typography.bodyMedium,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = buildString {
                if (v.ownerName.isNotBlank()) append(v.ownerName)
                if (v.view > 0) {
                  if (isNotEmpty()) append(" · ")
                  append(formatCount(v.view, context.resources))
                }
              },
              color = BiliColors.TextSecondary,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }

  // 加入播放列表选择弹窗:选已有列表或新建。
  if (showPlaylistPicker) {
    val video = VideoSummary(
      bvid = request.bvid,
      title = detail.title.ifBlank { request.title },
      pic = "https://i.ytimg.com/vi/${request.bvid}/mqdefault.jpg",
      ownerName = detail.channelName,
      ownerFace = "",
      ownerMid = 0L,
      view = (detail.viewCount ?: 0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
      danmaku = 0,
      duration = 0,
      pubdate = 0L,
      badge = "",
      source = SourceYoutube,
    )
    MobilePlaylistPickerDialog(
      video = video,
      youtubePlaylistStore = youtubePlaylistStore,
      onDismiss = { showPlaylistPicker = false },
    )
  }
}

/**
 * 简介/评论 Tab 分栏:简介 Tab(MobilePlayerIntroTab,详情+相关视频+互动)+ 评论 Tab(MobileCommentList)。
 * 播放态在视频区 BoxWithConstraints 内层 Column 填底(weight 1f,视频居中+底栏之后);暂停态在外层
 * Column 填底(BoxWithConstraints 内容高之后)。ColumnScope 扩展让 weight(1f) 在两处调用方均有效。
 * 切视频(metadata.aid 变)清零评论数,首屏加载后经 onTotalCountChange 回调更新真实总数。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ColumnScope.MobilePlayerIntroCommentTabs(
  metadata: PlaybackVideoMetadata?,
  youtubeDetail: YoutubeVideoDetail?,
  youtubeDetailLoading: Boolean,
  isYoutube: Boolean,
  request: PlaybackRequest,
  relatedVideos: List<VideoSummary>,
  isPgc: Boolean,
  videoRepository: VideoRepository,
  youtubePlaylistStore: com.kirin.mt.core.youtube.YoutubePlaylistStore,
  onPlayVideo: (VideoSummary) -> Unit,
  onOpenUpSpace: (Long, String, String) -> Unit,
  onOpenYoutubeChannel: (channelId: String, channelName: String) -> Unit,
  onShare: () -> Unit,
  onSelectPage: (PlaybackEpisode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val tabPagerState = rememberPagerState(pageCount = { 2 })
  var commentTotalCount by remember { mutableIntStateOf(0) }
  LaunchedEffect(metadata?.aid, request.hongguoSeriesId, request.currentHongguoEpisodeId()) {
    commentTotalCount = 0
  }
  Column(
    modifier = modifier
      .weight(1f)
      .fillMaxWidth()
      .background(Color.Black),
  ) {
    PrimaryScrollableTabRow(
      selectedTabIndex = tabPagerState.currentPage.coerceIn(0, 1),
      containerColor = Color(0xFF1A1A20),
      contentColor = Color.White,
      edgePadding = 0.dp,
    ) {
      Tab(
        selected = tabPagerState.currentPage == 0,
        onClick = { scope.launch { tabPagerState.animateScrollToPage(0) } },
        text = { Text(stringResource(R.string.player_tab_intro)) },
      )
      Tab(
        selected = tabPagerState.currentPage == 1,
        onClick = { scope.launch { tabPagerState.animateScrollToPage(1) } },
        text = { Text(if (commentTotalCount > 0) context.getString(R.string.player_comment_count_format, formatCount(commentTotalCount, context.resources))
          else context.getString(R.string.nav_comment)) },
      )
    }
    HorizontalPager(
      state = tabPagerState,
      modifier = Modifier.fillMaxSize(),
    ) { page ->
      when (page) {
        0 -> if (isYoutube) {
          MobileYoutubeIntroTab(
            youtubeDetail = youtubeDetail,
            loading = youtubeDetailLoading,
            request = request,
            relatedVideos = relatedVideos,
            youtubePlaylistStore = youtubePlaylistStore,
            onPlayVideo = onPlayVideo,
            onOpenChannel = onOpenYoutubeChannel,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          MobilePlayerIntroTab(
            metadata = metadata,
            request = request,
            relatedVideos = relatedVideos,
            onPlayVideo = onPlayVideo,
            onOpenUpSpace = onOpenUpSpace,
            videoRepository = videoRepository,
            onShare = onShare,
            onSelectPage = onSelectPage,
            modifier = Modifier.fillMaxSize(),
          )
        }
        1 -> when {
          isYoutube -> MobileYoutubeCommentList(
            videoId = request.bvid,
            videoRepository = videoRepository,
            modifier = Modifier.fillMaxSize(),
          )
          request.source == SourceHongguo -> MobileHongguoCommentList(
            seriesId = request.hongguoSeriesId,
            episodeId = request.currentHongguoEpisodeId(),
            videoRepository = videoRepository,
            modifier = Modifier.fillMaxSize(),
            onTotalCountChange = { commentTotalCount = it },
          )
          else -> MobileCommentList(
            aid = metadata?.aid ?: 0L,
            isPgc = isPgc,
            videoRepository = videoRepository,
            modifier = Modifier.fillMaxSize(),
            onTotalCountChange = { commentTotalCount = it },
          )
        }
      }
    }
  }
}

/**
 * 简介 Tab:视频详情(标题 / UP 主 / 播放量·弹幕·发布时间 / 简介 desc)+ 相关视频列表。
 * metadata 未就绪时居中加载圈占位;深色背景,MobileVideoCard 包在 darkColorScheme 内保文字可读。
 */
@Composable
private fun MobilePlayerIntroTab(
  metadata: PlaybackVideoMetadata?,
  request: PlaybackRequest,
  relatedVideos: List<VideoSummary>,
  onPlayVideo: (VideoSummary) -> Unit,
  onOpenUpSpace: (mid: Long, ownerName: String, ownerFace: String) -> Unit,
  videoRepository: VideoRepository,
  onShare: () -> Unit,
  onSelectPage: (PlaybackEpisode) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (metadata == null) {
    Box(
      modifier = modifier.background(Color.Black),
      contentAlignment = Alignment.Center,
    ) {
      CircularProgressIndicator()
    }
    return
  }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  // 互动状态:从 metadata 同步(初次加载完成后),本地维护点击后的乐观更新。
  var liked by remember { mutableStateOf(metadata.liked) }
  var likeCount by remember { mutableStateOf(metadata.likeCount) }
  var coined by remember { mutableStateOf(metadata.coined) }
  var coinCount by remember { mutableStateOf(metadata.coinCount) }
  var faved by remember { mutableStateOf(metadata.faved) }
  var favCount by remember { mutableStateOf(metadata.favoriteCount) }
  LaunchedEffect(metadata.aid) {
    liked = metadata.liked
    likeCount = metadata.likeCount
    coined = metadata.coined
    coinCount = metadata.coinCount
    faved = metadata.faved
    favCount = metadata.favoriteCount
  }
  var busy by remember { mutableStateOf(false) }
  var showCoinDialog by remember { mutableStateOf(false) }
  var showFavDialog by remember { mutableStateOf(false) }
  var favFolders by remember { mutableStateOf<List<FavoriteFolder>>(emptyList()) }
  var favLoading by remember { mutableStateOf(false) }
  // 收藏夹多选:勾选要加入的收藏夹 mediaId 集合(本次只做 add 增量,不处理 del/取消已收藏)。
  var selectedFolderIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

  fun toast(ok: Boolean, successMsg: String) {
    Toast.makeText(
      context,
      if (ok) successMsg else context.getString(R.string.player_action_failed_login),
      Toast.LENGTH_SHORT,
    ).show()
  }

  // 透出 B站业务错误:如「硬币不足」「你已经对该视频投过币了」「请求错误」等,便于区分代码 bug 与业务失败。
  fun toastError(e: Throwable) {
    val msg = (e as? BiliApiCodeException)?.biliMessage?.takeIf { it.isNotBlank() }
      ?: context.getString(R.string.player_action_failed)
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
  }

  // 投币:关弹窗 → 调 coin/add → 成功乐观 +multiply 计数;失败透出 B站消息(硬币不足/已投币等)。
  val doCoin: (Int) -> Unit = { multiply ->
    showCoinDialog = false
    scope.launch {
      busy = true
      try {
        val ok = videoRepository.coinVideo(metadata.aid, multiply = multiply, selectLike = false)
        if (ok) {
          coined = true
          coinCount += multiply
          toast(true, context.getString(R.string.player_coin_success))
        } else {
          toast(false, "")
        }
      } catch (e: BiliApiCodeException) {
        toastError(e)
      } catch (e: Exception) {
        toast(false, "")
      }
      busy = false
    }
  }
  MaterialTheme(colorScheme = darkColorScheme()) {
    Column(
      modifier = modifier
        .fillMaxSize()
        .background(Color(0xFF121217))
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
      // 简介 头部:标题 / UP 主行 / 数据行 / 简介 desc(抽成 MobilePlayerIntroHeader 复用)。
      MobilePlayerIntroHeader(metadata, request, onOpenUpSpace)

      // 互动按钮行:点赞 / 投币 / 收藏 / 分享。PGC 无此交互,整行隐藏。
      if (!request.isPgc && metadata.aid > 0L) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
          horizontalArrangement = Arrangement.SpaceAround,
        ) {
          IntroActionButton(
            iconRes = R.drawable.ic_player_like,
            label = stringResource(R.string.player_control_like),
            count = formatCount(likeCount, context.resources),
            active = liked,
            enabled = !busy,
            onClick = {
              if (busy) return@IntroActionButton
              scope.launch {
                busy = true
                try {
                  val ok = videoRepository.likeVideoArchive(metadata.aid)
                  if (ok) {
                    liked = !liked
                    likeCount = (likeCount + if (liked) 1 else -1).coerceAtLeast(0)
                    toast(true, if (liked) context.getString(R.string.feed_action_like_done)
                    else context.getString(R.string.player_like_cancelled))
                  } else {
                    toast(false, "")
                  }
                } catch (e: BiliApiCodeException) {
                  toastError(e)
                } catch (e: Exception) {
                  toast(false, "")
                }
                busy = false
              }
            },
          )
          IntroActionButton(
            iconRes = R.drawable.ic_player_coin,
            label = stringResource(R.string.player_control_coin),
            count = formatCount(coinCount, context.resources),
            active = coined,
            enabled = !busy,
            onClick = { if (!busy) showCoinDialog = true },
          )
          IntroActionButton(
            iconRes = R.drawable.ic_player_favorite,
            label = stringResource(R.string.player_control_favorite),
            count = formatCount(favCount, context.resources),
            active = faved,
            enabled = !busy,
            onClick = {
              if (busy) return@IntroActionButton
              showFavDialog = true
              scope.launch {
                favLoading = true
                val mid = runCatching { videoRepository.currentMid() }.getOrDefault(0L)
                val folders = if (mid > 0L) {
                  runCatching { videoRepository.getFavoriteFolders(mid) }.getOrDefault(emptyList())
                } else emptyList()
                favFolders = folders
                selectedFolderIds = emptySet()
                favLoading = false
              }
            },
          )
          IntroActionButton(
            iconRes = R.drawable.ic_player_toview,
            label = stringResource(R.string.player_control_toview),
            count = "",
            active = false,
            enabled = !busy,
            onClick = {
              if (busy) return@IntroActionButton
              scope.launch {
                busy = true
                try {
                  val ok = videoRepository.addToView(metadata.aid)
                  toast(true, if (ok) context.getString(R.string.feed_action_toview_done)
                  else context.getString(R.string.feed_action_toview_failed))
                } catch (e: Exception) {
                  toast(false, "")
                }
                busy = false
              }
            },
          )
          IntroActionButton(
            iconRes = R.drawable.ic_player_share,
            label = stringResource(R.string.player_share),
            count = formatCount(metadata.shareCount, context.resources),
            active = false,
            enabled = true,
            onClick = onShare,
          )
        }
      }

      // 多分P:在此处展示选集(替代相关视频);单P:保持相关视频列表。
      // P11-80:竖屏简介 tab 选集对齐官方——与横屏选集弹层同款两列紧凑卡(序号+标题+角标,当前集高亮)。
      if (metadata.pages.size > 1) {
        SectionTitle(stringResource(R.string.player_control_episodes))
        metadata.pages.chunked(2).forEach { rowEps ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowEps.forEach { ep ->
              val selected = if (request.isTvbox) {
                // 影视库:分P 页号=选集索引,cid 恒 0 无从比对。
                ep.page == request.tvboxEpisodeIndex
              } else {
                ep.cid == request.cid || (ep.epId > 0L && ep.epId == request.epId)
              }
              EpisodeSheetCard(
                ep = ep,
                selected = selected,
                onSelect = { onSelectPage(ep) },
                modifier = Modifier.weight(1f),
              )
            }
            if (rowEps.size == 1) {
              Spacer(Modifier.weight(1f))
            }
          }
          Spacer(Modifier.height(8.dp))
        }
      } else {
        // 相关视频:2 列 chunked Row,复用 MobileVideoCard,点击切播 / 进 UP 主页。
        SectionTitle(stringResource(R.string.playlist_section_related))
        if (relatedVideos.isEmpty()) {
          Text(
            text = stringResource(R.string.player_no_related_videos),
            color = BiliColors.TextSecondary,
            modifier = Modifier.padding(vertical = 12.dp),
          )
        }
        relatedVideos.chunked(2).forEach { rowItems ->
          Row(modifier = Modifier.fillMaxWidth()) {
            rowItems.forEach { v ->
              MobileVideoCard(
                video = v,
                onClick = { onPlayVideo(v) },
                onOpenOwner = { video ->
                  onOpenUpSpace(video.ownerMid, video.ownerName, video.ownerFace)
                },
                modifier = Modifier.weight(1f).padding(4.dp),
              )
            }
            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }
      Spacer(Modifier.height(16.dp))
    }

    // 投币弹窗:选择投 1 枚 / 2 枚。
    if (showCoinDialog) {
      AlertDialog(
        onDismissRequest = { showCoinDialog = false },
        title = { Text(stringResource(R.string.player_coin_title)) },
        text = {
          Column {
            TextButton(
              onClick = { doCoin(1) },
              modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.player_coin_one), modifier = Modifier.fillMaxWidth()) }
            TextButton(
              onClick = { doCoin(2) },
              modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.player_coin_two), modifier = Modifier.fillMaxWidth()) }
          }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = { showCoinDialog = false }) { Text(stringResource(R.string.mobile_dialog_cancel)) } },
      )
    }

    // 收藏夹选择弹窗:多选,确认后调 deal(rid=aid, type=2, add_media_ids=选中)。
    if (showFavDialog) {
      AlertDialog(
        onDismissRequest = { showFavDialog = false },
        title = { Text(stringResource(R.string.player_panel_favorite)) },
        text = {
          if (favLoading) {
            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          } else if (favFolders.isEmpty()) {
            Text(
              stringResource(R.string.player_favorite_empty),
              color = BiliColors.TextSecondary,
              modifier = Modifier.padding(16.dp),
            )
          } else {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
              favFolders.forEach { folder ->
                val checked = folder.mediaId in selectedFolderIds
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      selectedFolderIds = if (checked) {
                        selectedFolderIds - folder.mediaId
                      } else {
                        selectedFolderIds + folder.mediaId
                      }
                    }
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Checkbox(
                    checked = checked,
                    onCheckedChange = { c ->
                      selectedFolderIds = if (c) {
                        selectedFolderIds + folder.mediaId
                      } else {
                        selectedFolderIds - folder.mediaId
                      }
                    },
                  )
                  Column {
                    Text(folder.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(context.getString(R.string.player_favorite_count, folder.mediaCount), color = BiliColors.TextSecondary, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
          }
        },
        confirmButton = {
          TextButton(
            enabled = !favLoading,
            onClick = {
              showFavDialog = false
              val adds = selectedFolderIds.toList()
              if (adds.isEmpty()) return@TextButton
              scope.launch {
                busy = true
                try {
                  val ok = videoRepository.dealFavorite(metadata.aid, addMediaIds = adds, delMediaIds = emptyList())
                  if (ok) {
                    if (!faved) favCount += 1
                    faved = true
                    toast(true, context.getString(R.string.player_favorited))
                  } else {
                    toast(false, "")
                  }
                } catch (e: BiliApiCodeException) {
                  toastError(e)
                } catch (e: Exception) {
                  toast(false, "")
                }
                busy = false
              }
            },
          ) { Text(stringResource(R.string.player_confirm)) }
        },
        dismissButton = { TextButton(onClick = { showFavDialog = false }) { Text(stringResource(R.string.mobile_dialog_cancel)) } },
      )
    }
  }
}

// 简介页互动按钮:图标 + 计数纵向排列,active 时图标变 Bili 粉。
@Composable
private fun IntroActionButton(
  @DrawableRes iconRes: Int,
  label: String,
  count: String,
  active: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      painter = painterResource(iconRes),
      contentDescription = label,
      tint = if (active) BiliColors.BiliPink else BiliColors.TextPrimary,
      modifier = Modifier.size(24.dp),
    )
    Spacer(Modifier.height(4.dp))
    Text(
      text = if (count.isBlank() || count == "0") label else count,
      color = if (active) BiliColors.BiliPink else BiliColors.TextSecondary,
      style = MaterialTheme.typography.labelSmall,
      maxLines = 1,
    )
  }
}

@Composable
private fun SectionTitle(text: String) {
  Text(
    text = text,
    color = Color.White,
    style = MaterialTheme.typography.titleSmall,
    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
  )
}

@Composable
private fun SettingRow(label: String, trailing: @Composable () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, color = Color.White)
    trailing()
  }
}

@Composable
private fun SliderRow(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  steps: Int = 0,
  onValueChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
    Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      steps = steps,
    )
  }
}

/** 找到承载的 Activity 的 Window,用于点亮屏幕。 */
private fun android.content.Context.findActivityWindow(): android.view.Window? {
  var ctx: android.content.Context? = this
  while (ctx is android.content.ContextWrapper) {
    if (ctx is android.app.Activity) return ctx.window
    ctx = ctx.baseContext
  }
  return null
}

/** 找到承载的 Activity,用于全屏方向/系统栏控制。 */
private fun android.content.Context.findActivity(): Activity? {
  var ctx: android.content.Context? = this
  while (ctx is android.content.ContextWrapper) {
    if (ctx is Activity) return ctx
    ctx = ctx.baseContext
  }
  return null
}

/**
 * 移动端播放器底栏图标按钮:扁平半透明圆角底 + 居中图标。
 * 选中/激活态由调用方传 tint(如弹幕开=BiliPink、关=TextSecondary)。无焦点/无玻璃(触屏)。
 */
@Composable
internal fun MobilePlayerIconButton(
  @DrawableRes iconRes: Int,
  contentDescription: String,
  tint: Color,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(40.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(BiliColors.PlayerControlIdle)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      painter = painterResource(iconRes),
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(22.dp),
    )
  }
}

/**
 * 发送弹幕内联输入栏:OutlinedTextField + 发送按钮,挂在底栏顶部,发在当前播放位置。
 * 字数上限 100(对齐 B站 36702),由调用方 onTextChange 拦截。
 * 播放器页面未包 MaterialTheme,OutlinedTextField 显式深色 colors,否则默认白底不可读。
 */
@Composable
private fun DanmakuInputBar(
  text: String,
  onTextChange: (String) -> Unit,
  sending: Boolean,
  onSend: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedTextField(
      value = text,
      onValueChange = onTextChange,
      modifier = Modifier.weight(1f),
      singleLine = true,
      placeholder = { Text(stringResource(R.string.danmaku_input_hint), color = Color(0xFF8A8A95)) },
      textStyle = TextStyle(color = Color.White),
      trailingIcon = {
        Text("${text.length}/100", color = Color(0xFF8A8A95))
      },
      // 接键盘发送键:手机用户打完字习惯点键盘右下角发送,默认 Done 不触发 onSend。
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
      keyboardActions = KeyboardActions(onSend = { onSend() }),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFF1A1A20),
        unfocusedContainerColor = Color(0xFF1A1A20),
        focusedBorderColor = BiliColors.BiliPink,
        unfocusedBorderColor = Color(0xFF3A3A45),
        cursorColor = BiliColors.BiliPink,
      ),
    )
    Spacer(Modifier.width(8.dp))
    TextButton(
      onClick = onSend,
      enabled = !sending && text.isNotBlank(),
    ) {
      Text(
        if (sending) stringResource(R.string.danmaku_sending) else stringResource(R.string.danmaku_submit),
        color = if (sending || text.isBlank()) Color(0xFF8A8A95) else BiliColors.BiliPink,
      )
    }
  }
}

/**
 * 弹幕胶囊输入(P11-78,B站式横屏底栏中央):圆角胶囊深色底 + 无边框输入 + 「发送」,
 * 发在当前播放位置。字数上限 100 由调用方 onTextChange 拦截;键盘发送键/点「发送」均触发 onSend。
 * 有文本且非发送中才显示「发送」;placeholder 提示用 danmaku_input_hint。
 */
@Composable
private fun DanmakuPill(
  text: String,
  onTextChange: (String) -> Unit,
  sending: Boolean,
  onSend: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BasicTextField(
    value = text,
    onValueChange = onTextChange,
    modifier = modifier
      .heightIn(min = 36.dp)
      .clip(RoundedCornerShape(50))
      .background(Color(0xFF26262E)),
    singleLine = true,
    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
    keyboardActions = KeyboardActions(onSend = { onSend() }),
    cursorBrush = SolidColor(BiliColors.BiliPink),
    // decorationBox 必须渲染 inner()(输入框实际文本内容):漏渲染=打字只进状态不显示
    // (曾致横屏胶囊打字无回显,退出全屏竖屏输入栏才见文本)。
    decorationBox = { inner ->
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      ) {
        // hint 与输入内容叠加在同一弹性区:空时显 hint,输入后 inner() 显示文本。
        Box(modifier = Modifier.weight(1f)) {
          if (text.isEmpty()) {
            Text(
              text = stringResource(R.string.danmaku_input_hint),
              color = Color(0xFF8A8A95),
              fontSize = 14.sp,
              maxLines = 1,
            )
          }
          inner()
        }
        if (text.isNotBlank() && !sending) {
          Text(
            text = stringResource(R.string.danmaku_submit),
            color = BiliColors.BiliPink,
            fontSize = 14.sp,
            modifier = Modifier
              .clickable(onClick = onSend)
              .padding(start = 8.dp),
          )
        }
      }
    },
  )
}

/**
 * 画质入口 + 档位下拉菜单(P11-78 抽取共用):入口样式由 [trigger] 提供——
 * 横屏为文字按钮(显示当前实际档位,显示=实际播放),竖屏为 HD 图标按钮。
 * 播放器页面未包 MaterialTheme,菜单显式深色 containerColor;选中项粉色高亮。
 * YouTube 置顶一行「自动（当前档）」:自动态(ABR)打勾着色,与油管官方菜单一致。
 */
@Composable
private fun PlaybackQualityMenu(
  qualities: List<PlaybackQuality>,
  actualQualityId: Int?,
  currentQualityDescription: String?,
  autoQualitySupported: Boolean,
  autoQualityActive: Boolean,
  expanded: Boolean,
  onDismiss: () -> Unit,
  onSelect: (PlaybackQuality) -> Unit,
  onSelectAuto: () -> Unit,
  trigger: @Composable () -> Unit,
) {
  Box {
    trigger()
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = onDismiss,
      containerColor = Color(0xFF1A1A20),
    ) {
      if (autoQualitySupported) {
        val autoLabel = if (currentQualityDescription.isNullOrBlank()) {
          stringResource(R.string.player_quality_auto)
        } else {
          stringResource(R.string.player_quality_auto_with, currentQualityDescription)
        }
        DropdownMenuItem(
          text = {
            Text(
              text = autoLabel,
              color = if (autoQualityActive) Color(0xFFFB7299) else Color.White,
            )
          },
          onClick = onSelectAuto,
        )
      }
      qualities.forEach { q ->
        // 自动态下固定档不标当前(当前档由「自动」行承载),与油管官方菜单一致。
        val selected = !autoQualityActive && q.id == actualQualityId
        DropdownMenuItem(
          text = {
            Text(
              text = q.description,
              color = if (selected) Color(0xFFFB7299) else Color.White,
            )
          },
          onClick = { onSelect(q) },
        )
      }
    }
  }
}
/**
 * 选集面板两列卡(P11-80,对齐官方选集面板):序号标签(PGC「第 N 话」/其它「P{page}」)+
 * 集标题,右上角角标(会员等);当前集粉色高亮。
 */
@Composable
private fun EpisodeSheetCard(
  ep: com.kirin.mt.core.player.PlaybackEpisode,
  selected: Boolean,
  onSelect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = Color(0xFFFB7299)
  Box(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(if (selected) Color(0x1FFB7299) else Color(0xFF26262C))
        .clickable(onClick = onSelect)
        .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
    ) {
      Text(
        text = ep.indexLabel.ifEmpty { "P${ep.page}" },
        color = if (selected) accent else Color.White,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (ep.title.isNotBlank()) {
        Text(
          text = ep.title,
          color = if (selected) accent else Color(0xFFB8B8BE),
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (ep.badge.isNotBlank()) {
      Text(
        text = ep.badge,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .clip(RoundedCornerShape(bottomStart = 6.dp, topEnd = 8.dp))
          .background(accent)
          .padding(horizontal = 5.dp, vertical = 1.dp),
      )
    }
  }
}
