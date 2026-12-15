package com.kirin.mt.core.webdav

/**
 * 日志上传进度快照。由 [WebDavBackupService.uploadProgress] 推送,UI 用来显示进度条/百分比/速度。
 *
 * [bytesPerSecond] 是最近一个采样窗口的平均速度;重试/换文件时会回到 0。
 */
data class WebDavUploadProgress(
  val fileName: String,
  val writtenBytes: Long,
  val totalBytes: Long,
  val bytesPerSecond: Long,
) {
  val fraction: Float
    get() = if (totalBytes <= 0L) 0f else (writtenBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
}
