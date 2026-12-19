package com.kirin.mt.core.update

import com.kirin.mt.BuildConfig
import com.kirin.mt.core.app.AppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class UpdateManager(
  private val appInfo: AppInfo,
  private val repository: UpdateRepository,
  private val downloader: UpdateDownloader,
) {
  private val _state = MutableStateFlow(initialState())
  val state: StateFlow<UpdateUiState> = _state.asStateFlow()

  private fun initialState(): UpdateUiState {
    val v = appInfo.current()
    return UpdateUiState(
      currentVersionName = v.versionName,
      currentVersionCode = v.versionCode,
      status = UpdateUiState.Status.Idle,
    )
  }

  suspend fun refresh() {
    _state.update { it.copy(status = UpdateUiState.Status.Checking) }
    val installed = appInfo.current()
    val info = try {
      if (BuildConfig.DEBUG) {
        // debug 变体走固定 "debug" release 升级链,不查 v* releases(避免把 debug 用户
        // 引导去装 release 稳定版;debug 与 release 是独立升级链)。
        repository.checkDebugLatest()
      } else {
        // 安装版本 versionName 含 '-'（如 1.1.1-alpha.1）= 预发布用户，允许收到更新的 alpha/稳定版；
        // 稳定版构建只在稳定版里挑，避免把 alpha 推给稳定用户。
        repository.checkLatest(installed.versionName.contains("-"))
      }
    } catch (e: Exception) {
      _state.update { it.copy(status = UpdateUiState.Status.Failed(e.message ?: e.javaClass.simpleName)) }
      return
    }
    if (info.versionCode <= installed.versionCode) {
      Log.i(LOG_TAG, "refresh up-to-date installed=${installed.versionName}/${installed.versionCode} remote=${info.versionName}/${info.versionCode}")
      _state.update { it.copy(status = UpdateUiState.Status.UpToDate(info)) }
      return
    }
    val asset = info.matchingAsset
    if (asset == null) {
      Log.w(LOG_TAG, "refresh available but no matching asset: remote=${info.versionName}/${info.versionCode} assets=${info.assets.map { it.name }}")
      _state.update { it.copy(status = UpdateUiState.Status.Available(info)) }
      return
    }
    // 缓存文件必须与远端 asset 大小一致才算已下载：debug 的固定 asset 名（BiliMT-debug.apk）
    // 会残留旧包，只按存在性判断会让后续更新一直装旧缓存 APK 而版本号不变。大小不一致走
    // Available，download() 会因 size 不同重新拉新包。
    val cachedExists = downloader.isDownloaded(asset.name)
    val cachedSize = downloader.downloadedFileSize(asset.name)
    val cachedMatch = cachedExists && cachedSize == asset.size
    Log.i(
      LOG_TAG,
      "refresh installed=${installed.versionName}/${installed.versionCode} remote=${info.versionName}/${info.versionCode} " +
        "asset=${asset.name} assetSize=${asset.size} cached=$cachedExists cachedSize=$cachedSize -> " +
        if (cachedMatch) "Downloaded" else "Available",
    )
    if (cachedMatch) {
      _state.update { it.copy(status = UpdateUiState.Status.Downloaded(info)) }
    } else {
      _state.update { it.copy(status = UpdateUiState.Status.Available(info)) }
    }
  }

  /** 清除缓存后调用：本地更新包已被清掉，状态回到 Idle，避免 UI 继续显示可安装。 */
  fun resetAfterCacheClear() {
    _state.update { it.copy(status = UpdateUiState.Status.Idle) }
  }

  suspend fun download(): File? = withContext(Dispatchers.IO) {
    val info = (_state.value.status as? UpdateUiState.Status.Available)?.info
    if (info == null) return@withContext null
    val asset = info.matchingAsset ?: return@withContext null
    _state.update { it.copy(status = UpdateUiState.Status.Downloading(info)) }
    try {
      val file = downloader.download(asset) { downloaded, total ->
        _state.update { current ->
          val currentStatus = current.status
          if (currentStatus is UpdateUiState.Status.Downloading && currentStatus.info.versionCode == info.versionCode) {
            current.copy(status = currentStatus.copy(downloadedBytes = downloaded, totalBytes = total))
          } else {
            current
          }
        }
      }
      _state.update { it.copy(status = UpdateUiState.Status.Downloaded(info)) }
      file
    } catch (e: Exception) {
      _state.update { it.copy(status = UpdateUiState.Status.Available(info)) }
      throw e
    }
  }

  fun downloadedFile(): File? {
    val current = _state.value
    val info = (current.status as? UpdateUiState.Status.Downloaded)?.info ?: return null
    val asset = info.matchingAsset ?: return null
    val f = downloader.downloadedFile(asset.name)
    if (!f.exists() || f.length() <= 0 || f.length() != asset.size) {
      Log.w(LOG_TAG, "downloadedFile missing/size mismatch: asset=${asset.name} expected=${asset.size} actual=${if (f.exists()) f.length() else -1}")
      _state.update { it.copy(status = UpdateUiState.Status.Available(info)) }
      return null
    }
    return f
  }

  private companion object {
    const val LOG_TAG = "BiliMT:Update"
  }
}
