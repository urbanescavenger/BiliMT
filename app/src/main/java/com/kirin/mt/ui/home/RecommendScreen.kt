package com.kirin.mt.ui.home

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import com.kirin.mt.R
import com.kirin.mt.core.youtube.YoutubeBotBlock
import com.kirin.mt.core.model.HomeSection
import com.kirin.mt.core.model.UgcBannerItem
import com.kirin.mt.core.model.VideoSummary
import com.kirin.mt.core.network.VideoRepository
import com.kirin.mt.ui.common.BiliCapsuleTabRow
import com.kirin.mt.ui.common.BiliPillTab
import com.kirin.mt.ui.common.FeedStatusScreen
import com.kirin.mt.ui.common.VideoGridSkeleton
import com.kirin.mt.ui.common.appendUniqueByBvid
import com.kirin.mt.ui.common.focusRestoreKey
import com.kirin.mt.ui.common.resolveFocusIndex
import com.kirin.mt.ui.focus.GridFocusIds
import com.kirin.mt.ui.focus.LocalGridFocusMemory
import com.kirin.mt.ui.glass.biliLiquidGlassSurface
import com.kirin.mt.ui.settings.LocalBiliPerformancePolicy
import com.kirin.mt.ui.theme.BiliColors
import com.kirin.mt.ui.theme.BiliFocus
import com.kirin.mt.ui.theme.BiliMotion
import com.kirin.mt.ui.theme.BiliRadius
import com.kirin.mt.ui.theme.BiliSizing
import com.kirin.mt.ui.theme.BiliSpacing
import com.kirin.mt.ui.theme.BiliTypography
import com.kirin.mt.ui.theme.LocalHomeColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
internal class RecommendUiState {
  var selectedSectionKey by mutableStateOf("")
  var activeSectionKey by mutableStateOf("")
  var bannerBySection by mutableStateOf<Map<String, List<UgcBannerItem>>>(emptyMap())
  var sectionStates by mutableStateOf<Map<String, RecommendState>>(emptyMap())
  var loadedSectionKeys by mutableStateOf(emptySet<String>())
  var sectionRefreshKeys by mutableStateOf<Map<String, Int>>(emptyMap())
  var loadRequest by mutableStateOf<RecommendLoadRequest?>(null)
  var nextLoadRequestId by mutableIntStateOf(0)
  var handledManualRefreshKey by mutableIntStateOf(0)
  var focusedVideoIndex by mutableIntStateOf(0)
  var focusedVideoKey by mutableStateOf("")
  var focusFirstItemKey by mutableIntStateOf(0)
}

@Composable
internal fun RecommendScreen(
  videoRepository: VideoRepository,
  uiState: RecommendUiState,
  firstItemFocusRequester: FocusRequester,
  tabFocusRequester: FocusRequester,
  enabledHomeSections: Set<HomeSection>,
  homeSectionsOrder: List<HomeSection>,
  autoConfirmOnFocus: Boolean,
  autoRefreshOnSwitch: Boolean,
  manualRefreshKey: Int,
  restoreFocusRequestKey: Int,
  onRestoreFocusHandled: (Int) -> Unit,
  requestInitialFocus: Boolean,
  onInitialFocusRequested: () -> Unit,
  onMoveLeftToNav: () -> Boolean,
  onVideoSelected: (VideoSummary) -> Unit,
  onOwnerSelected: (VideoSummary) -> Unit,
) {
  val coroutineScope = rememberCoroutineScope()
  // P11-89 诊断:真机日志实锤同一 loadRequest 的加载 effect 跑了两个实例(start×2/cancel×2),
  // 说明 RecommendScreen 组合在反复销毁重建。给屏幕加实例身份,组合/销毁/加载各打一条,
  // 复现日志即可看出:谁在销毁、销毁与 loadRequest 变化的时序关系。定位后移除。
  val screenInstanceTag = remember { "i" + (100..999).random() }
  Log.d(LoadLogTag, "screen compose inst=$screenInstanceTag loadRequest=${uiState.loadRequest?.id ?: "null"}")
  DisposableEffect(Unit) {
    onDispose { Log.d(LoadLogTag, "screen dispose inst=$screenInstanceTag") }
  }
  // P11-202:身份锚定记忆。必须在这里取成 val 再被下面的局部函数闭包捕获(局部函数不能直接读
  // CompositionLocal)。切分区 / 侧栏重点击刷新都要丢弃待兑现意图,否则下次冷组合会误把焦点拉回旧卡。
  val gridFocusMemory = LocalGridFocusMemory.current
  val sections = remember(enabledHomeSections, homeSectionsOrder) {
    homeSectionsOrder.filter { section -> section in enabledHomeSections }
      .ifEmpty { listOf(HomeSection.Recommend) }
  }
  val selectedSectionKey = uiState.selectedSectionKey.takeIf { key -> sections.any { section -> section.key == key } }
    ?: sections.first().key
  val activeSectionKey = uiState.activeSectionKey.takeIf { key -> sections.any { section -> section.key == key } }
    ?: selectedSectionKey
  val selectedSection = sections.firstOrNull { section -> section.key == selectedSectionKey } ?: sections.first()
  val activeSection = sections.firstOrNull { section -> section.key == activeSectionKey } ?: selectedSection
  val selectedSectionFocusRequester = tabFocusRequester
  val bannerFocusRequester = remember { FocusRequester() }
  val actionFocusRequester = remember { FocusRequester() }
  val state = uiState.sectionStates[activeSection.key] ?: RecommendState.Loading
  val activeRefreshKey = uiState.sectionRefreshKeys[activeSection.key] ?: 0

  fun requestSectionLoad(sectionKey: String, refreshKey: Int) {
    uiState.nextLoadRequestId += 1
    Log.d(LoadLogTag, "requestSectionLoad key=$sectionKey refresh=$refreshKey -> id=${uiState.nextLoadRequestId + 1} inst=$screenInstanceTag")
    uiState.loadRequest = RecommendLoadRequest(
      id = uiState.nextLoadRequestId,
      sectionKey = sectionKey,
      refreshKey = refreshKey,
    )
  }

  LaunchedEffect(sections) {
    Log.d(
      LoadLogTag,
      "sections effect inst=$screenInstanceTag sections=${sections.joinToString { it.key }} " +
        "loadRequest=${uiState.loadRequest?.id ?: "null"}",
    )
    val sectionKeys = sections.mapTo(mutableSetOf()) { section -> section.key }
    uiState.loadedSectionKeys = uiState.loadedSectionKeys.filterTo(mutableSetOf()) { key -> key in sectionKeys }
    uiState.sectionStates = uiState.sectionStates.filterKeys { key -> key in sectionKeys }
    uiState.sectionRefreshKeys = uiState.sectionRefreshKeys.filterKeys { key -> key in sectionKeys }
    if (sections.none { section -> section.key == uiState.selectedSectionKey }) {
      uiState.selectedSectionKey = sections.first().key
    }
    if (sections.none { section -> section.key == uiState.activeSectionKey }) {
      uiState.activeSectionKey = sections.first().key
      uiState.focusedVideoIndex = 0
      uiState.focusedVideoKey = ""
    }
    if (uiState.loadRequest != null && sections.none { section -> section.key == uiState.loadRequest?.sectionKey }) {
      Log.d(LoadLogTag, "loadRequest invalidated (section gone from sections) inst=$screenInstanceTag")
      uiState.loadRequest = null
    }

    val sectionKeyToLoad = uiState.activeSectionKey
      .takeIf { key -> sections.any { section -> section.key == key } }
      ?: sections.first().key
    if (
      uiState.loadRequest == null &&
      uiState.sectionStates[sectionKeyToLoad] == null
    ) {
      requestSectionLoad(
        sectionKey = sectionKeyToLoad,
        refreshKey = uiState.sectionRefreshKeys[sectionKeyToLoad] ?: 0,
      )
    }
  }

  // P11-391:被 Google 风控时的可读提示(只在真的失败/为空时使用,不短路真实请求)。
  val youtubeBlockedMessage = stringResource(R.string.youtube_blocked_by_google)

  LaunchedEffect(videoRepository, uiState.loadRequest) {
    val request = uiState.loadRequest ?: return@LaunchedEffect
    val sectionToLoad = sections.firstOrNull { section -> section.key == request.sectionKey }
      ?: return@LaunchedEffect
    Log.d(
      LoadLogTag,
      "load start id=${request.id} section=${request.sectionKey} refresh=${request.refreshKey} inst=$screenInstanceTag",
    )
    // 刷新时若已有 Success，保留旧 videos 不切到 Loading 骨架，避免网格销毁重建
    // 导致 Compose 把焦点从 tab/侧栏抢到第一个视频卡片。
    val previousState = uiState.sectionStates[sectionToLoad.key]
    if (previousState !is RecommendState.Success) {
      uiState.sectionStates = uiState.sectionStates + (sectionToLoad.key to RecommendState.Loading)
      uiState.focusedVideoIndex = 0
      uiState.focusedVideoKey = ""
    }
    val nextState = try {
      if (sectionToLoad == HomeSection.YoutubeTrending) {
        // 首页订阅流首屏：返回每频道续页 token，滚动到底可继续翻更早视频。
        // 头像回写由 youtubeHomeFeedPage 内部处理(持有 youtubeChannelStore)。
        val page = videoRepository.youtubeHomeFeedPage()
        if (page.videos.isEmpty()) {
          if (YoutubeBotBlock.isBlocked()) RecommendState.Failed(youtubeBlockedMessage) else RecommendState.Empty
        } else {
          RecommendState.Success(
            videos = page.videos,
            nextPage = FirstPage + 1,
            loadingMore = false,
            endReached = page.endReached,
            loadMoreError = "",
            youtubeContinuation = page.perChannelContinuation,
          )
        }
      } else {
        val videos = videoRepository.getHomeSectionVideos(
          section = sectionToLoad,
          page = FirstPage,
          idx = if (sectionToLoad == HomeSection.Recommend) request.refreshKey else 0,
        )
        if (videos.isEmpty()) {
          RecommendState.Empty
        } else {
          RecommendState.Success(
            videos = videos,
            nextPage = FirstPage + 1,
            loadingMore = false,
            endReached = videos.size < PageSize,
            loadMoreError = "",
          )
        }
      }
    } catch (error: CancellationException) {
      // 取消(composition 离开,LaunchedEffect 被系统取消)：还原 loadRequest 与 section 状态,
      // 让下一次进入组合时 LaunchedEffect(sections) 重新发加载请求——否则状态停在 Loading/Empty
      // 且 reload 守卫只看 null,重进首页不重拉,卡片一直 ERR/骨架。
      // 只清「本请求写的 Loading 占位」,不动其它来源的状态:P11-87 后壳层预加载与本加载并发,
      // 真机实测(2026-09-09 alpha.6 冷启动日志)预拉 51.938 写入 Success(20 条),本请求
      // 52.595 被取消时无差别 delete 把预拉成果一并抹掉 → 推荐页空到重点击才恢复。
      Log.d(LoadLogTag, "load cancelled id=${request.id} section=${request.sectionKey} inst=$screenInstanceTag")
      if (uiState.loadRequest?.id == request.id) {
        uiState.loadRequest = null
      }
      val current = uiState.sectionStates[sectionToLoad.key]
      if (current is RecommendState.Loading) {
        uiState.sectionStates = uiState.sectionStates - sectionToLoad.key
        uiState.loadedSectionKeys = uiState.loadedSectionKeys - sectionToLoad.key
      }
      throw error
    } catch (error: Exception) {
      Log.e(LoadLogTag, "load failed id=${request.id} section=${request.sectionKey}: ${error.message}")
      RecommendState.Failed(
        if (YoutubeBotBlock.isBlocked()) youtubeBlockedMessage else error.message.orEmpty(),
      )
    }
    Log.d(
      LoadLogTag,
      "load done id=${request.id} section=${request.sectionKey} -> ${nextState::class.simpleName}" +
        (if (nextState is RecommendState.Success) " videos=${nextState.videos.size}" else ""),
    )
    uiState.loadedSectionKeys = uiState.loadedSectionKeys + sectionToLoad.key
    uiState.sectionStates = uiState.sectionStates + (sectionToLoad.key to nextState)
    if (uiState.loadRequest?.id == request.id) {
      uiState.loadRequest = null
    }
    // UGC 分区轮播 banner：首屏加载时一并拉取，独立写入不阻塞视频显示。
    val feedTid = sectionToLoad.feedRcmdTid
    if (feedTid != null) {
      val banners = runCatching { videoRepository.getRegionBanner(feedTid) }.getOrDefault(emptyList())
      uiState.bannerBySection = uiState.bannerBySection + (sectionToLoad.key to banners)
    }
  }

  fun loadNextPage() {
    val currentState = uiState.sectionStates[activeSection.key] as? RecommendState.Success ?: return
    if (currentState.loadingMore || currentState.endReached) {
      return
    }

    val pageToLoad = currentState.nextPage
    val sectionToLoad = activeSection
    val sectionKeyToLoad = activeSection.key
    val refreshKeyToLoad = activeRefreshKey
    uiState.sectionStates = uiState.sectionStates + (
      sectionKeyToLoad to currentState.copy(
        loadingMore = true,
        loadMoreError = "",
      )
    )

    coroutineScope.launch {
      val nextState = try {
        if (sectionToLoad == HomeSection.YoutubeTrending) {
          // 首页订阅流续页：用每频道 continuation 拉更早一页，累积去重后按 pubdate 排序。
          val latestState = uiState.sectionStates[sectionKeyToLoad] as? RecommendState.Success ?: return@launch
          val cont = latestState.youtubeContinuation ?: return@launch
          val page = videoRepository.youtubeHomeFeedPage(previousContinuation = cont)
          val mergedVideos = latestState.videos.appendUniqueByBvid(page.videos)
            .sortedByDescending { it.pubdate }
          latestState.copy(
            videos = mergedVideos,
            loadingMore = false,
            // 续页未新增视频也视为到底,防 token 不推进(返回相同/空)时死循环。
            endReached = page.endReached || mergedVideos.size == latestState.videos.size,
            loadMoreError = "",
            youtubeContinuation = page.perChannelContinuation,
          )
        } else {
          val nextVideos = videoRepository.getHomeSectionVideos(
            section = sectionToLoad,
            page = pageToLoad,
            idx = if (sectionToLoad == HomeSection.Recommend) {
              refreshKeyToLoad + pageToLoad - FirstPage
            } else {
              0
            },
          )
          val latestState = uiState.sectionStates[sectionKeyToLoad] as? RecommendState.Success ?: return@launch
          val mergedVideos = latestState.videos.appendUniqueByBvid(nextVideos)
          latestState.copy(
            videos = mergedVideos,
            nextPage = pageToLoad + 1,
            loadingMore = false,
            endReached = nextVideos.size < PageSize ||
              mergedVideos.size == latestState.videos.size,
            loadMoreError = "",
          )
        }
      } catch (error: CancellationException) {
        // 取消(composition 离开)：松开 loadingMore,否则重进首页后 loadNextPage 因 loadingMore=true 拒发新请求,续页卡死。
        val latestState = uiState.sectionStates[sectionKeyToLoad] as? RecommendState.Success
        if (latestState != null) {
          uiState.sectionStates = uiState.sectionStates + (sectionKeyToLoad to latestState.copy(loadingMore = false))
        }
        throw error
      } catch (error: Exception) {
        val latestState = uiState.sectionStates[sectionKeyToLoad] as? RecommendState.Success ?: return@launch
        latestState.copy(
          loadingMore = false,
          loadMoreError = error.message.orEmpty(),
        )
      }
      uiState.sectionStates = uiState.sectionStates + (sectionKeyToLoad to nextState)
    }
  }

  fun selectSection(section: HomeSection, forceRefresh: Boolean) {
    val isSameSection = uiState.activeSectionKey == section.key
    // P11-202:切分区(含首次进入)/ 侧栏重点击刷新 = 用户主动改变列表上下文,焦点应从第 0 行重来,
    // 丢弃待兑现意图,免得下次冷组合把焦点拉回旧分区/旧位置的那张卡。
    if (!isSameSection || forceRefresh) {
      gridFocusMemory.clear(GridFocusIds.Recommend, "select-section")
    }
    uiState.selectedSectionKey = section.key
    uiState.activeSectionKey = section.key
    // 切到不同分区回顶部;同一分区被显式 force-refresh(重点击当前顶栏 tab /
    // 侧栏当前目的地)也回顶,避免刷新后视口停旧位置、Down 落旧深位置。
    // autoRefreshOnSwitch 同分区聚焦刷新同样回顶(罕见,与"刷新=回顶"一致)。
    if (!isSameSection || forceRefresh) {
      uiState.focusedVideoIndex = 0
      uiState.focusedVideoKey = ""
    }
    val hasLoadedSection = section.key in uiState.loadedSectionKeys
    if (forceRefresh || !hasLoadedSection) {
      val nextRefreshKey = if (forceRefresh) {
        (uiState.sectionRefreshKeys[section.key] ?: 0) + 1
      } else {
        uiState.sectionRefreshKeys[section.key] ?: 0
      }
      uiState.sectionRefreshKeys = uiState.sectionRefreshKeys + (section.key to nextRefreshKey)
      requestSectionLoad(
        sectionKey = section.key,
        refreshKey = nextRefreshKey,
      )
    }
  }

  LaunchedEffect(manualRefreshKey) {
    if (manualRefreshKey <= 0 || manualRefreshKey == uiState.handledManualRefreshKey) {
      return@LaunchedEffect
    }
    uiState.handledManualRefreshKey = manualRefreshKey
    // 侧栏重点击当前目的地 = 显式刷新当前分区:复用 selectSection(forceRefresh=true),
    // 一并 bump refreshKey + 重置 focusedVideoIndex,配合下方复合 sectionKey 让列表回顶。
    selectSection(section = activeSection, forceRefresh = true)
  }

  val activeBanners = uiState.bannerBySection[activeSection.key] ?: emptyList()
  val activeSectionHasBanner = activeSection.feedRcmdTid != null && activeBanners.isNotEmpty()
  val onMoveDownFromTab: () -> Boolean = {
    when {
      activeSectionHasBanner -> runCatching { bannerFocusRequester.requestFocus() }.getOrDefault(false)
      // 首拉失败时 Down 应落到重试按钮(网格不存在,focusFirstItemKey 无处生效)。
      state is RecommendState.Failed -> runCatching { actionFocusRequester.requestFocus() }.getOrDefault(false)
      else -> {
        uiState.focusFirstItemKey += 1
        true
      }
    }
  }

  // 启动初始焦点兜底:首屏数据就绪前(Loading)或首拉失败(Failed/Empty)时网格未组合,
  // 网格首卡初始焦点 effect(TvVideoGrid requestInitialFocus)无从生效,而 TV 上没有任何
  // 节点持有焦点时 D-pad 全部按键无响应——表现为「进首页焦点没默认位置、遥控器像死机」。
  // 这里在初始焦点期(requestInitialFocus=true)给非 Success 状态一个焦点落点:
  // Failed → 重试按钮(一键可重试),Loading/Empty → 当前分区 tab。
  // 不调 onInitialFocusRequested(不消费 pending 标记):Success 后网格 effect 照常接管首卡。
  if (requestInitialFocus) {
    LaunchedEffect(state) {
      repeat(InitialFocusRetryCount) {
        withFrameNanos { }
        val focused = when (state) {
          is RecommendState.Success -> return@LaunchedEffect
          is RecommendState.Failed -> runCatching { actionFocusRequester.requestFocus() }.getOrDefault(false)
          else -> runCatching { selectedSectionFocusRequester.requestFocus() }.getOrDefault(false)
        }
        if (focused) {
          return@LaunchedEffect
        }
        delay(InitialFocusRetryDelayMs)
      }
    }
  }

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    RecommendHeader(
      sections = sections,
      selectedSection = selectedSection,
      selectedSectionFocusRequester = selectedSectionFocusRequester,
      onMoveLeftToNav = onMoveLeftToNav,
      onMoveDownFromTab = onMoveDownFromTab,
      onSectionSelected = { section ->
        selectSection(section = section, forceRefresh = true)
      },
      onSectionFocused = { section ->
        uiState.selectedSectionKey = section.key
        val isAlreadyActive = uiState.activeSectionKey == section.key
        val shouldLoad = autoRefreshOnSwitch || section.key !in uiState.loadedSectionKeys
        if (shouldLoad) {
          selectSection(section = section, forceRefresh = autoRefreshOnSwitch && section.key in uiState.loadedSectionKeys)
        } else if (!isAlreadyActive) {
          // 已加载但显示不在该分区：焦点落上就切显示（对齐 BV onSelectedChanged），不重载。
          uiState.activeSectionKey = section.key
          uiState.focusedVideoIndex = 0
          uiState.focusedVideoKey = ""
        }
      },
    )
    if (activeSectionHasBanner) {
      androidx.compose.runtime.key(activeSection.key) {
        UgcBannerCarousel(
          items = activeBanners,
          focusRequester = bannerFocusRequester,
          onMoveUp = { runCatching { selectedSectionFocusRequester.requestFocus() }.isSuccess },
          onMoveDown = { runCatching { firstItemFocusRequester.requestFocus() }.isSuccess },
          onSelected = onVideoSelected,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BiliSpacing.Lg, vertical = BiliSpacing.Sm),
        )
      }
    }
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(top = BiliSpacing.Xs),
    ) {
      when (val currentState = state) {
        RecommendState.Loading -> VideoGridSkeleton()
        RecommendState.Empty -> FeedStatusScreen(message = stringResource(R.string.recommend_empty))
        is RecommendState.Failed -> FeedStatusScreen(
          message = stringResource(R.string.recommend_failed_with_message, currentState.message),
          actionLabel = stringResource(R.string.action_retry),
          actionFocusRequester = actionFocusRequester,
          onAction = {
            selectSection(section = activeSection, forceRefresh = true)
          },
        )
        is RecommendState.Success -> {
          val restoredFocusIndex = currentState.videos.resolveFocusIndex(
            focusKey = uiState.focusedVideoKey,
            fallbackIndex = uiState.focusedVideoIndex,
          )
          RecommendGrid(
            videos = currentState.videos,
            firstItemFocusRequester = firstItemFocusRequester,
            restoredFocusIndex = restoredFocusIndex,
            restoreFocusRequestKey = restoreFocusRequestKey,
            onRestoreFocusHandled = onRestoreFocusHandled,
            requestInitialFocus = requestInitialFocus,
            onInitialFocusRequested = onInitialFocusRequested,
            focusFirstItemKey = uiState.focusFirstItemKey,
            // sectionKey 复合 refreshKey:重点击当前 tab/侧栏刷新时 refreshKey bump →
            // 复合 key 变 → TvVideoGrid 的 sectionKey effect 滚回第 0 行(只滚不抢焦点)。
            // loadMore 不 bump refreshKey,复合 key 不变 → 不抢回顶(保留下滑位置)。
            sectionKey = activeSection.key to activeRefreshKey,
            onFocusedIndexChange = { index, video ->
              uiState.focusedVideoIndex = index
              uiState.focusedVideoKey = video.focusRestoreKey()
            },
            onLoadMore = ::loadNextPage,
            onMoveLeftToNav = onMoveLeftToNav,
            onMoveUpFromFirstRow = {
              if (activeSectionHasBanner) {
                runCatching { bannerFocusRequester.requestFocus() }.isSuccess
              } else {
                runCatching { selectedSectionFocusRequester.requestFocus() }.isSuccess
              }
            },
            onVideoSelected = onVideoSelected,
            onOwnerSelected = onOwnerSelected,
          )
        }
      }
    }
  }
}

@Composable
private fun RecommendHeader(
  sections: List<HomeSection>,
  selectedSection: HomeSection,
  selectedSectionFocusRequester: FocusRequester,
  onMoveLeftToNav: () -> Boolean,
  onMoveDownFromTab: () -> Boolean,
  onSectionSelected: (HomeSection) -> Unit,
  onSectionFocused: (HomeSection) -> Unit,
) {
  BiliCapsuleTabRow(itemCount = sections.size) {
    sections.forEachIndexed { index, section ->
      BiliPillTab(
        text = stringResource(section.titleRes()),
        selected = section == selectedSection,
        modifier = if (section == selectedSection) {
          Modifier.focusRequester(selectedSectionFocusRequester)
        } else {
          Modifier
        },
        onMoveLeftToNav = if (index == 0) onMoveLeftToNav else null,
        onMoveDownToGrid = onMoveDownFromTab,
        onClick = { onSectionSelected(section) },
        onFocused = { onSectionFocused(section) },
      )
    }
  }
}

@Composable
private fun RecommendGrid(
  videos: List<VideoSummary>,
  firstItemFocusRequester: FocusRequester,
  restoredFocusIndex: Int,
  restoreFocusRequestKey: Int,
  onRestoreFocusHandled: (Int) -> Unit,
  requestInitialFocus: Boolean,
  onInitialFocusRequested: () -> Unit,
  onFocusedIndexChange: (Int, VideoSummary) -> Unit,
  onLoadMore: () -> Unit,
  onMoveLeftToNav: () -> Boolean,
  onMoveUpFromFirstRow: () -> Boolean,
  onVideoSelected: (VideoSummary) -> Unit,
  onOwnerSelected: (VideoSummary) -> Unit,
  focusFirstItemKey: Int = 0,
  sectionKey: Any? = null,
) {
  TvVideoGrid(
    videos = videos,
    firstItemFocusRequester = firstItemFocusRequester,
    focusMemoryId = GridFocusIds.Recommend,
    restoredFocusIndex = restoredFocusIndex,
    restoreFocusRequestKey = restoreFocusRequestKey,
    onRestoreFocusHandled = onRestoreFocusHandled,
    requestInitialFocus = requestInitialFocus,
    onInitialFocusRequested = onInitialFocusRequested,
    focusFirstItemKey = focusFirstItemKey,
    sectionKey = sectionKey,
    onFocusedIndexChange = onFocusedIndexChange,
    onLoadMore = onLoadMore,
    onMoveLeftToNav = onMoveLeftToNav,
    onMoveUpFromFirstRow = onMoveUpFromFirstRow,
    topPadding = BiliSizing.HomeVideoGridTopPadding + BiliSizing.HomeVideoGridTopBleed,
    topBleed = BiliSizing.HomeVideoGridTopBleed,
    onVideoSelected = onVideoSelected,
    onOwnerSelected = onOwnerSelected,
    onCardLongPress = { video -> onOwnerSelected(video) },
  )
}

private suspend fun LazyGridState.scrollItemIntoStablePosition(
  index: Int,
  totalItems: Int,
  fallbackItemHeightPx: Int,
  scrollInsetPx: Int,
  focusedRowTopPaddingPx: Int,
  focusScale: Float,
  smoothScroll: Boolean,
) {
  val layout = layoutInfo
  val columns = layout.estimatedColumnCount()
  val row = index / columns
  val lastRow = (totalItems - 1) / columns
  val rowStartIndex = row * columns
  val viewportHeight = layout.viewportEndOffset - layout.viewportStartOffset
  val itemHeightPx = layout.visibleItemsInfo.firstOrNull { item -> item.index == index }?.size?.height
    ?: layout.visibleItemsInfo.firstOrNull()?.size?.height
    ?: fallbackItemHeightPx
  val focusOverflowPx = ((itemHeightPx * (focusScale - 1f)) / 2f).roundToInt()
  val edgeInsetPx = scrollInsetPx + focusOverflowPx
  val focusedItem = layout.visibleItemsInfo.firstOrNull { item -> item.index == index }
  if (focusedItem != null) {
    val itemTop = focusedItem.offset.y
    val viewportTop = layout.viewportStartOffset
    val viewportBottom = layout.viewportEndOffset - edgeInsetPx
    val targetTop = (layout.viewportStartOffset + focusedRowTopPaddingPx.coerceAtLeast(edgeInsetPx))
      .coerceAtMost(viewportBottom - focusedItem.size.height)
      .coerceAtLeast(viewportTop + edgeInsetPx)
    val scrollDelta = itemTop - targetTop
    if (kotlin.math.abs(scrollDelta) <= BiliMotion.FocusScrollMinDeltaPx) {
      return
    }
    if (smoothScroll) {
      animateScrollBy(scrollDelta.toFloat())
    } else {
      scroll {
        scrollBy(scrollDelta.toFloat())
      }
    }
    return
  }
  val maxTop = (viewportHeight - itemHeightPx - edgeInsetPx).coerceAtLeast(edgeInsetPx)
  val desiredTop = when (row) {
    0 -> edgeInsetPx
    lastRow -> maxTop
    else -> {
      ((viewportHeight - itemHeightPx) / 2).coerceIn(edgeInsetPx, maxTop)
    }
  }

  if (smoothScroll) {
    animateScrollToItem(
      index = rowStartIndex,
      scrollOffset = -focusedRowTopPaddingPx,
    )
  } else {
    scrollToItem(
      index = rowStartIndex,
      scrollOffset = -focusedRowTopPaddingPx,
    )
  }
}

private fun LazyGridState.targetIndexForDirection(
  fromIndex: Int,
  totalItems: Int,
  direction: Key,
): Int? {
  val columns = layoutInfo.estimatedColumnCount()
  val currentRow = fromIndex / columns
  val currentColumn = fromIndex % columns
  val lastIndex = totalItems - 1
  val lastRow = lastIndex / columns

  return when (direction) {
    Key.DirectionUp -> {
      if (currentRow == 0) {
        null
      } else {
        ((currentRow - 1) * columns + currentColumn).coerceAtMost(lastIndex)
      }
    }
    Key.DirectionDown -> {
      if (currentRow >= lastRow) {
        null
      } else {
        ((currentRow + 1) * columns + currentColumn).coerceAtMost(lastIndex)
      }
    }
    Key.DirectionLeft -> {
      if (currentColumn == 0) null else fromIndex - 1
    }
    Key.DirectionRight -> {
      val nextIndex = fromIndex + 1
      if (nextIndex > lastIndex || nextIndex / columns != currentRow) null else nextIndex
    }
    else -> null
  }
}

private fun androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo.estimatedColumnCount(): Int {
  return visibleItemsInfo
    .map(LazyGridItemInfo::columnAnchor)
    .distinct()
    .count()
    .coerceAtLeast(1)
}

private val LazyGridItemInfo.columnAnchor: Int
  get() = offset.x

private fun Int.shouldLoadMore(totalItems: Int, threshold: Int): Boolean {
  return totalItems - this <= threshold
}

internal data class RecommendLoadRequest(
  val id: Int,
  val sectionKey: String,
  val refreshKey: Int,
)

@Composable
private fun InitialHomeCardFocusEffect(
  firstItemFocusRequester: FocusRequester,
  onInitialFocusRequested: () -> Unit,
) {
  LaunchedEffect(firstItemFocusRequester) {
    repeat(InitialFocusRetryCount) {
      withFrameNanos { }
      val focused = runCatching {
        firstItemFocusRequester.requestFocus()
      }.getOrDefault(false)
      if (focused) {
        onInitialFocusRequested()
        return@LaunchedEffect
      }
      delay(InitialFocusRetryDelayMs)
    }
  }
}

private const val InitialFocusRetryCount = 20
private const val InitialFocusRetryDelayMs = 50L
private const val RestoreFocusRetryCount = 8
private const val FirstPage = 1
private const val PageSize = 20
private const val LoadLogTag = "BiliMT:Home"

internal sealed interface RecommendState {
  data object Loading : RecommendState
  data object Empty : RecommendState
  data class Success(
    val videos: List<VideoSummary>,
    val nextPage: Int,
    val loadingMore: Boolean,
    val endReached: Boolean,
    val loadMoreError: String,
    /** 首页订阅流(YouTube 热门)续页 token：channelId -> 下一 token；非 YouTube 分区为 null。 */
    val youtubeContinuation: Map<String, String?>? = null,
  ) : RecommendState
  data class Failed(val message: String) : RecommendState
}
