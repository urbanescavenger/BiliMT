package com.kirin.mt

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kirin.mt.ui.mobile.isTvUi
import com.kirin.mt.ui.mobile.shell.BiliMobileApp
import com.kirin.mt.ui.shell.BiliTvApp
import com.kirin.mt.ui.theme.BiliTvTheme

class MainActivity : ComponentActivity() {
  /**
   * P11-254:首个拿到窗口焦点的时刻 = UI 真的上屏了。启动后台任务(harvest 采集 WebView 预热)据此
   * 判「启动是否已稳定」,不再拿「进程启动了几秒」当判据(旧判据撞上启动高峰 → ANR → 连崩)。
   */
  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      (application as? BiliTvApplication)?.appContainer?.markUiReady()
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val appContainer = (application as BiliTvApplication).appContainer
    val tvUi = isTvUi(this)
    // 仅移动端启用 edge-to-edge:深色 app 用 SystemBarStyle.dark 强制浅色(白)图标 +
    // 透明系统栏背景,状态栏透出 app 深色内容、白时钟/电量清晰可见。TV 无状态栏,不动。
    if (!tvUi) enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      BiliTvTheme {
        if (tvUi) {
          BiliTvApp(
            videoRepository = appContainer.videoRepository,
            liveRepository = appContainer.liveRepository,
            playbackRepository = appContainer.playbackRepository,
            danmakuSettingsStore = appContainer.danmakuSettingsStore,
            liveQualityPreferenceStore = appContainer.liveQualityPreferenceStore,
            playbackHttpClient = appContainer.playbackHttpClient,
            codecCapabilityProbe = appContainer.codecCapabilityProbe,
            cdnSelector = appContainer.cdnSelector,
            authRepository = appContainer.authRepository,
            appSettingsStore = appContainer.appSettingsStore,
            appCacheManager = appContainer.appCacheManager,
            searchHistoryStore = appContainer.searchHistoryStore,
            sessionStore = appContainer.sessionStore,
            youtubeChannelStore = appContainer.youtubeChannelStore,
            youtubeAccountStore = appContainer.youtubeAccountStore,
            youtubeHistoryStore = appContainer.youtubeHistoryStore,
            hongguoHistoryStore = appContainer.hongguoHistoryStore,
            youtubeRepository = appContainer.youtubeRepository,
            updateManager = appContainer.updateManager,
            apkInstaller = appContainer.apkInstaller,
            webdavConfigStore = appContainer.webdavConfigStore,
            webdavBackupService = appContainer.webdavBackupService,
            iptvRepository = appContainer.iptvRepository,
            iptvProbeStore = appContainer.iptvSourceProbeStore,
            tvboxRepository = appContainer.tvboxRepository,
          )
        } else {
          BiliMobileApp(
            videoRepository = appContainer.videoRepository,
            liveRepository = appContainer.liveRepository,
            iptvRepository = appContainer.iptvRepository,
            tvboxRepository = appContainer.tvboxRepository,
            playbackRepository = appContainer.playbackRepository,
            danmakuSettingsStore = appContainer.danmakuSettingsStore,
            liveQualityPreferenceStore = appContainer.liveQualityPreferenceStore,
            playbackHttpClient = appContainer.playbackHttpClient,
            cdnSelector = appContainer.cdnSelector,
            codecCapabilityProbe = appContainer.codecCapabilityProbe,
            authRepository = appContainer.authRepository,
            appSettingsStore = appContainer.appSettingsStore,
            sessionStore = appContainer.sessionStore,
            searchHistoryStore = appContainer.searchHistoryStore,
            youtubeChannelStore = appContainer.youtubeChannelStore,
            youtubeRepository = appContainer.youtubeRepository,
            youtubePlaylistStore = appContainer.youtubePlaylistStore,
            youtubeFeedCacheStore = appContainer.youtubeFeedCacheStore,
            youtubeHistoryStore = appContainer.youtubeHistoryStore,
            hongguoHistoryStore = appContainer.hongguoHistoryStore,
            watchedStore = appContainer.watchedStore,
            updateManager = appContainer.updateManager,
            apkInstaller = appContainer.apkInstaller,
            downloadManager = appContainer.downloadManager,
          )
        }
      }
    }
  }
}