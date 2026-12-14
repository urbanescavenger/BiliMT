package com.kirin.mt.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object BiliColors {
  val VideoBlack = Color(0xFF000000)
  val BiliPink = Color(0xFFFB7299)
  val Aqua = Color(0xFF35D0BA)
  val AirJumpGreen = Color(0xFF35D66B)
  val Background = Color(0xFF101014)
  val Surface = Color(0xFF1A1A20)
  val SurfaceElevated = Color(0xFF24242C)
  val SurfaceSelected = Color(0xFF302833)
  val OverlayScrim = Color(0xE6000000)
  val OverlayStrong = Color(0xCC000000)
  val OverlayTransparent = Color(0x00000000)
  val ProgressTrack = Color(0x4DFFFFFF)
  // P11-327:缓冲段必须比轨道**亮**、但**不能亮过已播段(BiliPink)**。旧值 0x3D(24%) 比轨道
  // 0x4D(30%) 还暗,叠上去等于不可见 ⇒ 用户看到「进度条没有缓冲部分」。取 0x66(40%) 卡在两者之间。
  val ProgressBuffered = Color(0x66FFFFFF)
  val PlayerPanel = Color(0xF21F1F1F)
  val PlayerPanelDivider = Color(0x1AFFFFFF)
  val PlayerPanelFocused = Color(0x4DFB7299)
  val PlayerControlIdle = Color(0x1AFFFFFF)
  val PlayerControlFocused = Color(0xCCFB7299)
  val PlayerFocusGlow = Color(0x99FFFFFF)
  val TextPrimary = Color(0xFFFFFFFF)
  val TextSecondary = Color(0xB3FFFFFF)
  val TextTertiary = Color(0x80FFFFFF)
  val Transparent = Color(0x00000000)
}

object BiliHomeThemeColors {
  val PinkBackgroundTop = Color(0xFF120D13)
  val PinkBackgroundBottom = Color(0xFF1A1119)
  val PinkAmbientA = Color(0x3AFB7299)
  val PinkAmbientB = Color(0x2E8F4D68)
  val PinkGlassSurface = Color(0x66211A23)
  val PinkGlassSurfaceStrong = Color(0xAA2A202A)
  val PinkSidebarSurface = Color(0xB8582940)
  val PinkGlassBorder = Color(0x22FFFFFF)
  val PinkCardSurface = Color(0x661D1720)
  val PinkCardInfoSurface = Color(0xB81B151D)
  val PinkCardFocusedSurface = Color(0xCC2C222D)

  val BlackBackgroundTop = Color(0xFF040608)
  val BlackBackgroundBottom = Color(0xFF080B0F)
  val BlackAmbientA = Color(0x202A2D32)
  val BlackAmbientB = Color(0x1A1A1D22)
  val BlackGlassSurface = Color(0x660B0D11)
  val BlackGlassSurfaceStrong = Color(0xB8121418)
  val BlackSidebarSurface = Color(0xD00A0D11)
  val BlackGlassBorder = Color(0x26FFFFFF)
  val BlackCardSurface = Color(0x700D1014)
  val BlackCardInfoSurface = Color(0xC00B0D11)
  val BlackCardFocusedSurface = Color(0xD1181B20)
  val BlackTextPrimary = Color(0xFFF7F7FA)
  val BlackTextSecondary = Color(0xB8FFFFFF)
  val BlackTextTertiary = Color(0x75FFFFFF)
  val BlackShine = Color(0xFFE2E8F0)

  val GrayAccent = Color(0xFFFF8CAD)
  val GrayBackgroundTop = Color(0xFF151C22)
  val GrayBackgroundBottom = Color(0xFF22262B)
  val GrayAmbientA = Color(0x374C6374)
  val GrayAmbientB = Color(0x2A3F5060)
  val GrayGlassSurface = Color(0x5C58636D)
  val GrayGlassSurfaceStrong = Color(0x8A2E3740)
  val GraySidebarSurface = Color(0xA84B5661)
  val GrayGlassBorder = Color(0x4AFFFFFF)
  val GrayCardSurface = Color(0x50313A43)
  val GrayCardInfoSurface = Color(0x98212831)
  val GrayCardFocusedSurface = Color(0xC23A4650)
  val GrayTextPrimary = Color(0xFFF7FAFC)
  val GrayTextSecondary = Color(0xCFE7EDF2)
  val GrayTextTertiary = Color(0x8CCFD8DF)
  val GrayShine = Color(0xFF7E8994)

  val BlueGrayAccent = Color(0xFF8DC7FF)
  val BlueGrayBackgroundTop = Color(0xFF0C1722)
  val BlueGrayBackgroundBottom = Color(0xFF111C26)
  val BlueGrayAmbientA = Color(0x335DA7E8)
  val BlueGrayAmbientB = Color(0x2635D0BA)
  val BlueGrayGlassSurface = Color(0x66202D38)
  val BlueGrayGlassSurfaceStrong = Color(0xA8192631)
  val BlueGraySidebarSurface = Color(0xB827526C)
  val BlueGrayGlassBorder = Color(0x2AFFFFFF)
  val BlueGrayCardSurface = Color(0x6419232D)
  val BlueGrayCardInfoSurface = Color(0xBA121B24)
  val BlueGrayCardFocusedSurface = Color(0xD1253440)
  val BlueGrayTextPrimary = Color(0xFFF5FAFF)
  val BlueGrayTextSecondary = Color(0xC7D9E8F4)
  val BlueGrayTextTertiary = Color(0x82C1D3E0)
  val BlueGrayShine = Color(0xFF5DA7E8)
}

object BiliSpacing {
  val Xxs = 2.dp
  val Xs = 4.dp
  val Sm = 8.dp
  val Md = 12.dp
  val Lg = 16.dp
  val Xl = 24.dp
  val Xxl = 32.dp
}

object BiliRadius {
  val None = 0.dp
  val Card = 8.dp
  val Panel = 12.dp
  val Pill = 999.dp
  val Sidebar = 30.dp
}

object BiliSizing {
  val SidebarWidth = 76.dp
  val NavItemHeight = 48.dp
  val NavIconSize = 24.dp
  val NavUnreadDotSize = 8.dp
  val SidebarNavGroupTopPadding = 58.dp
  val SidebarNavGroupSpacing = 26.dp
  val AccountAvatarSize = 40.dp
  val AccountAvatarContainerSize = 50.dp
  val AccountProfileAvatarSize = 96.dp
  val AccountProfilePanelWidth = 520.dp
  val AccountProfilePanelHeight = 180.dp
  val AccountVipBadgeSize = 20.dp
  val AccountProfileVipBadgeSize = 34.dp
  val SettingsAccountRowHeight = 72.dp
  val SettingsAccountChevronSize = 24.dp
  /** WebDAV 上传进度弹窗宽度(TV/移动端共用)。 */
  val UploadProgressDialogWidth = 320.dp
  val ContentPadding = 16.dp
  val VideoCardWidth = 248.dp
  const val VideoGridColumns = 4
  const val PgcGridColumns = 5
  const val PgcPosterAspect = 0.75f // B 站番剧季海报固定 3:4,对齐 BV SeasonCard
  val VideoGridSpacing = 10.dp
  val VideoGridHorizontalPadding = 0.dp
  val HomeVideoGridTopPadding = 24.dp
  val HomeVideoGridTopBleed = 16.dp
  val SearchVideoGridHorizontalPadding = 16.dp
  val VideoGridBottomPadding = 72.dp
  val VideoCardMinHeight = 240.dp
  const val VideoThumbnailAspectRatio = 16f / 9f
  val VideoTextHeight = 62.dp
  val TitleMarqueeVelocity = 40.dp
  val VideoCoverGradientHeight = 60.dp
  val VideoBadgeMinHeight = 22.dp
  val VideoProgressBarHeight = 3.dp
  val VideoOverlayIconSize = 14.dp
  // 动态正文里 B站 表情的内联尺寸。接口的 emoji.size 是**档位**不是像素(实测样本值 1),
  // 所以这里用固定值,和正文 bodyMedium 行高相当。
  val DynamicEmojiSize = 20.dp
  val OwnerAvatarSize = 20.dp
  val SettingsRowHeight = 96.dp
  val SettingsChipHeight = 44.dp
  val SettingsCodecValueWidth = 112.dp
  val SettingsMoveButtonSize = 44.dp
  val HomeSectionTabHeight = 40.dp
  val HomeSectionCapsuleHeight = 58.dp
  val HomeSectionCapsuleTopOffset = 6.dp
  val HomeSectionCapsuleHorizontalPadding = 16.dp
  val HomeSectionCapsuleVerticalPadding = 7.dp
  val HomeSectionCapsuleItemSpacing = 20.dp
  val HomeSectionTabMinWidth = 72.dp
  val HomeSectionTabCompactMinWidth = 44.dp
  val HomeSectionTabIndicatorWidth = 20.dp
  val HomeSectionTabIndicatorHeight = 3.dp
  val SidebarNavIndicatorWidth = 3.dp
  val SearchKeyboardPanelWidth = 380.dp
  val SearchInputHeight = 44.dp
  val SearchKeyboardButtonHeight = 48.dp
  val LoginQrContainerSize = 220.dp
  val LoginQrImageSize = 180.dp
  val PlayerControlButtonWidth = 112.dp
  val ClockOverlayTopPadding = 4.dp
  val ClockOverlayEndPadding = 10.dp
  val PlayerOverlayHorizontalPadding = 40.dp
  val PlayerTopPadding = 20.dp
  val PlayerTopTimeEndPadding = 18.dp
  val PlayerTopTimeReservedWidth = 150.dp
  val PlayerTopGradientHeight = 132.dp
  val PlayerBottomGradientHeight = 196.dp
  val PlayerMiniProgressHeight = 3.dp
  val PlayerControlIconButtonSize = 60.dp
  val PlayerControlIconSize = 36.dp
  val PlayerStatusMinWidth = 84.dp
  val PlayerSettingsPanelWidth = 350.dp
  val PlayerContentPanelWidth = 500.dp
  val PlayerSettingsHeaderHeight = 72.dp
  val PlayerUpPanelHeaderHeight = 80.dp
  val PlayerSettingsRowHeight = 76.dp
  val PlayerEpisodeRowHeight = 54.dp
  val PlayerEpisodeAccentWidth = 4.dp
  val PlayerPanelVideoRowHeight = 132.dp
  val PlayerPanelVideoThumbnailWidth = 208.dp
  val PlayerPanelVideoThumbnailHeight = 117.dp
  val PlayerPanelAvatarSize = 48.dp
  val PlayerPanelChipHeight = 36.dp
  val PlayerUnfollowDialogWidth = 420.dp
  val PlayerUnfollowDialogButtonHeight = 44.dp
  val PlayerSettingsDividerHeight = 1.dp
  val PlayerSettingsIconSize = 24.dp
  val PlayerSettingsChevronSize = 20.dp
  val PlayerSeekPreviewWidth = 240.dp
  val PlayerSeekPreviewHeight = 96.dp
  val PlayerPauseIndicatorSize = 96.dp
  // P11-124(追加):暂停图标挪到右下角后离屏幕底边的高度。照片量出的位置(图标中心 ≈24% 屏高)对应 96dp;
  // B站 薄底栏的进度条行顶边 ≈100-105dp,96dp 恰好落在其上方(最多蹭到时间文案行盒顶部几 dp 的空白)。
  val PlayerPauseIndicatorBottomPadding = 96.dp

  // ── P11-124:B站 官方版式(仅 SourceBili 路径)────────────────────────────────
  // 数值全部取自设计稿 tmp/p11-124-bili-align-official.html 的 calc(N * var(--u))(1 单位 = 1dp)。
  // 注意:版式/几何照官方,但**配色仍用我们原来的**(进度条 ProgressTrack/ProgressBuffered/BiliPink,
  // 焦点态 PlayerControlFocused 粉色玻璃),不走设计稿的浅蓝 --bar-blue 与白描边。
  // 顶部信息块:标题 2 行 + 元信息 1 行 + 动作行,内容比 YouTube 版高,渐变高度须同步放大。
  val PlayerOfficialTopPadding = 30.dp
  val PlayerOfficialTopGradientHeight = 196.dp
  val PlayerOfficialTitleMetaGap = 10.dp
  val PlayerOfficialMetaActionsGap = 12.dp
  val PlayerOfficialActionSpacing = 34.dp
  val PlayerOfficialActionIconSize = 23.dp
  val PlayerOfficialActionIconGap = 7.dp
  // 底部:细进度条 + 控制行
  val PlayerOfficialBottomPadding = 26.dp
  val PlayerOfficialRowsGap = 14.dp
  val PlayerOfficialProgressHeight = 5.dp
  val PlayerOfficialProgressRadius = 3.dp
  val PlayerOfficialProgressKnobSize = 13.dp
  // 进度条行高:容下 13dp 滑块(条本体 5dp 居中),高度不影响视觉,只是给行留出滑块空间。
  val PlayerOfficialProgressRowHeight = 21.dp
  // 控制行:各项按内容宽排布,项间距 8dp(靠左紧挨;曾是 56dp 等宽槽 + 26dp 间距,真机反馈「不需要分散」后撤掉)。
  val PlayerOfficialControlSpacing = 8.dp
  val PlayerOfficialControlBoxSize = 34.dp
  val PlayerOfficialControlIconSize = 30.dp
}

object BiliTypography {
  val ScreenTitle = 32.sp
  val SectionTitle = 18.sp
  val Body = 18.sp
  val BodySmall = 15.sp
  val Nav = 17.sp
  val AccountVipBadge = 13.sp
  val AccountVipBadgeLineHeight = 18.sp
  val AccountProfileVipBadge = 22.sp
  val AccountProfileVipBadgeLineHeight = 22.sp
  val SearchInput = 18.sp
  val HomeSectionTab = 19.sp
  val HomeSectionTabLineHeight = 23.sp
  val CardTitle = 14.sp
  val CardTitleLineHeight = 19.sp
  val CardMeta = 12.sp
  val CardMetaLineHeight = 16.sp
  val CardOverlay = 12.sp
  val CardOverlayLineHeight = 16.sp
  val CardBadge = 11.sp
  val CardBadgeLineHeight = 15.sp
  val PlayerTitle = 22.sp
  val PlayerMeta = 18.sp
  val PlayerTime = 22.sp
  val PlayerStatus = 14.sp
  val PlayerPanelTitle = 20.sp
  val PlayerSettingTitle = 15.sp
  val PlayerSettingValue = 13.sp
  val PlayerSeekPreview = 28.sp

  // P11-124:B站 官方版式字号(设计稿 calc(N * var(--u)) 同源)。
  val PlayerOfficialTitle = 28.sp
  val PlayerOfficialMeta = 14.sp
  val PlayerOfficialAction = 15.sp
  val PlayerOfficialControlValue = 19.sp
}

object BiliMotion {
  const val FocusMs = 150
  const val FocusOutMs = 100
  const val FocusScrollMs = 300
  const val FocusScrollDelayMs = 60L
  const val FocusScrollSettleMs = 120L
  const val FocusScrollMinDeltaPx = 50
  const val FocusedCoverBlurDelayMs = 90L
  const val FocusShineMs = 700
  const val FocusShineInitialDelayMs = 2_000L
  const val FocusShineRepeatDelayMs = 5_000L
  const val TitleMarqueeInitialDelayMs = 350
  const val TitleMarqueeRepeatDelayMs = 900
  const val PanelMs = 180
  const val OverlayMs = 160
  const val FocusSpringDampingRatio = 0.86f
  const val FocusSpringStiffness = 560f
  const val PlayerControlsAutoHideMs = 4_000L
  const val PlayerPauseIndicatorAutoHideMs = 5_000L
  const val PlayerProgressUpdateMs = 500L
  const val PlayerHeartbeatIntervalMs = 15_000L
  const val PlayerSeekPreviewAutoCommitMs = 1_200L
  const val PlayerClockUpdateMs = 30_000L
  const val PlaybackTransitionScrimInMs = 30
  const val PlaybackTransitionScrimHoldMs = 5
  const val PlaybackTransitionScrimOutMs = 30
  val FocusEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
  val FocusScrollEasing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)
}

object BiliFocus {
  const val CardScale = 1.055f
  const val CinematicCardScale = 1.072f
  const val CinematicNavScale = 1.035f
  /**
   * P11-191:头像 autoConfirm 的「按键宽限」。侧栏内按下方向键后这么久内落到头像的焦点,
   * 才算用户主动移过去;超时(或根本不是侧栏里按的键)一律视为被动落焦,不跳「我的」页。
   */
  const val AutoConfirmKeyGraceMs = 300L
  // 大图查看器缩放:双击放大档 + 双指缩放上限。
  const val ImageViewerDoubleTapScale = 2.5f
  const val ImageViewerMaxScale = 5f
  const val CoverHighlightAlpha = 0.08f
  const val CinematicCoverHighlightAlpha = 0.06f
  const val FocusedCoverBlurAlpha = 0.10f
  const val FocusedZIndex = 1f
  const val ShadowAlpha = 0.34f
  const val CinematicFocusedBorderAlpha = 0.54f
  const val CinematicCardGlassBorderAlpha = 0f
  const val CinematicCardGlassOuterAlpha = 0.22f
  const val CinematicCardGlassOuterSheenAlpha = 0.34f
  const val CinematicCardGlassInnerAlpha = 0.16f
  const val CinematicCardGlassInnerSheenAlpha = 0.38f
  const val LiquidGlassFocusedBorderAlpha = 0.36f
  const val LiquidGlassRestingBorderAlpha = 0.12f
  const val LiquidGlassCardSurfaceAlpha = 0.18f
  const val LiquidGlassCardInfoSurfaceAlpha = 0.46f
  const val LiquidGlassCardFocusedOuterAlpha = 0.38f
  const val LiquidGlassCardFocusedOuterDimAlpha = 0.08f
  const val CinematicRestingBorderAlpha = 0.14f
  const val CinematicCardRestingBorderAlpha = 0.10f
  const val CinematicFocusedBackgroundAlpha = 0.10f
  const val CinematicSelectedBackgroundAlpha = 0.08f
  const val CinematicRestingBackgroundAlpha = 0.03f
  const val FocusShineEdgeAlpha = 0.07f
  const val FocusShineCenterAlpha = 0.24f
  const val CinematicFocusGlowAlpha = 0.18f
  const val CinematicCoverVignetteAlpha = 0.28f
  const val CinematicCoverSheenAlpha = 0.18f
  const val CinematicCoverGlowAlphaMultiplier = 0.45f
  const val CinematicCardSheenEdgeAlpha = 0.06f
  const val CinematicCardSheenCenterAlpha = 0.20f
  const val CinematicCardSheenRidgeAlpha = 0.18f
  const val CinematicCardSheenHazeWidthFraction = 0.20f
  const val CinematicCardSheenCoreWidthFraction = 0.055f
  const val CinematicCardSheenRidgeWidthFraction = 0.006f
  const val CinematicCardSheenTravelPaddingMultiplier = 2f
  const val HomeBackgroundCinematicDrift = 0.5f
  const val HomeBackgroundCinematicCardSurfaceAlpha = 1f
  const val HomeBackgroundCinematicAmbientAAlpha = 0.58f
  const val HomeBackgroundCinematicAmbientAX = 0.18f
  const val HomeBackgroundCinematicAmbientAY = 0.04f
  const val HomeBackgroundCinematicAmbientADriftX = 0.04f
  const val HomeBackgroundCinematicAmbientADriftY = 0.03f
  const val HomeBackgroundCinematicAmbientARadius = 0.62f
  const val HomeBackgroundCinematicAmbientBAlpha = 0.48f
  const val HomeBackgroundCinematicAmbientBX = 0.88f
  const val HomeBackgroundCinematicAmbientBY = 0.05f
  const val HomeBackgroundCinematicAmbientBDriftX = 0.05f
  const val HomeBackgroundCinematicAmbientBDriftY = 0.04f
  const val HomeBackgroundCinematicAmbientBRadius = 0.72f
  const val HomeBackgroundCinematicAmbientCAlpha = 0.20f
  const val HomeBackgroundCinematicAmbientCX = 0.66f
  const val HomeBackgroundCinematicAmbientCY = 0.48f
  const val HomeBackgroundCinematicAmbientCDriftX = 0.03f
  const val HomeBackgroundCinematicAmbientCDriftY = 0.04f
  const val HomeBackgroundCinematicAmbientCRadius = 0.55f
  const val HomeBackgroundCinematicBokehAlpha = 0.10f
  const val HomeBackgroundCinematicBokehDriftX = 10f
  const val HomeBackgroundCinematicBokehDriftY = 4f
  const val HomeBackgroundCinematicBokehRadiusDrift = 4f
  const val HomeBackgroundRefinedAmbientAX = 0.14f
  const val HomeBackgroundRefinedAmbientAY = 0.10f
  const val HomeBackgroundRefinedAmbientARadius = 0.72f
  const val HomeBackgroundRefinedAmbientBX = 0.88f
  const val HomeBackgroundRefinedAmbientBY = 0.14f
  const val HomeBackgroundRefinedAmbientBRadius = 0.82f
  const val HomeSidebarCinematicStartAlpha = 0.96f
  const val HomeSidebarCinematicMidAlpha = 0.90f
  const val HomeSidebarCinematicEndAlpha = 0.84f
  const val HomeSidebarRefinedStartAlpha = 0.86f
  const val HomeSidebarRefinedMidAlpha = 0.78f
  const val HomeSidebarRefinedEndAlpha = 0.70f
  const val HomeSidebarCinematicBorderAlpha = 0.22f
  const val HomeSidebarLiquidGlassSurfaceAlpha = 0.62f
  const val HomeSectionCapsuleSurfaceAlpha = 0.54f
  const val HomeSectionCapsuleBorderAlpha = 0.18f
  const val HomeSectionTabFocusedSurfaceAlpha = 0.08f
  const val SettingsChipSelectedBackgroundAlpha = 0.24f
  const val SettingsChipDisabledAlpha = 0.3f
  val BorderWidth = 3.dp
  val RestingBorderWidth = 1.dp
  val RestingShadowElevation = 0.dp
  val ShadowElevation = 12.dp
  val RestingLift = 0.dp
  val CinematicCardLift = 8.dp
  val CinematicCardGlassSafeInset = 5.dp
  val CinematicCardGlassOuterWidth = 3.dp
  val CinematicCardGlassInnerWidth = 1.dp
  val CinematicCardGlassInnerInset = 2.dp
  val LiquidGlassCardFocusPadding = 4.dp
  val LiquidGlassCardBorderWidth = 0.dp
  val LiquidGlassBlurRadius = 3.dp
  val LiquidGlassRefractionHeight = 20.dp
  val LiquidGlassRefractionAmount = 34.dp
  val FocusedCoverBlurRadius = 6.dp
  val ScrollInset = 32.dp
  val FocusedRowTopPadding = 56.dp

  data class HomeBackgroundBokehDot(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
  )

  val HomeBackgroundCinematicBokehDots = listOf(
    HomeBackgroundBokehDot(xFraction = 0.50f, yFraction = 0.03f, radius = 24f),
    HomeBackgroundBokehDot(xFraction = 0.57f, yFraction = 0.11f, radius = 15f),
    HomeBackgroundBokehDot(xFraction = 0.70f, yFraction = 0.04f, radius = 22f),
    HomeBackgroundBokehDot(xFraction = 0.76f, yFraction = 0.16f, radius = 13f),
    HomeBackgroundBokehDot(xFraction = 0.84f, yFraction = 0.08f, radius = 18f),
    HomeBackgroundBokehDot(xFraction = 0.92f, yFraction = 0.19f, radius = 15f),
  )
}

object BiliSkeleton {
  const val StandardItemCount = 12
  const val LowSpecItemCount = 8
  const val TitleLongWidthFraction = 0.92f
  const val TitleShortWidthFraction = 0.68f
  const val MetaWidthFraction = 0.46f
}
