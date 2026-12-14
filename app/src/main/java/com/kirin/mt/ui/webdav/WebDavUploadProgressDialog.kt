package com.kirin.mt.ui.webdav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kirin.mt.R
import com.kirin.mt.core.webdav.WebDavBackupService
import com.kirin.mt.core.webdav.WebDavUploadProgress
import com.kirin.mt.ui.theme.BiliRadius
import com.kirin.mt.ui.theme.BiliSizing
import com.kirin.mt.ui.theme.BiliSpacing
import java.util.Locale

/**
 * 订阅 [WebDavBackupService.uploadProgress] 并显示进度弹窗。把状态读取关在这个小 composable 里,
 * 避免 64KB 一次的高频进度更新触发整页(设置/外壳)重组。
 */
@Composable
fun WebDavUploadProgressHost(service: WebDavBackupService) {
  val progress by service.uploadProgress.collectAsState()
  progress?.let { WebDavUploadProgressDialog(it) }
}

/**
 * 日志上传进度弹窗:文件名 + 进度条 + 百分比/速度/已传大小。上传期间不可取消(后台请求已发出)。
 * TV 与移动端共用。
 */
@Composable
fun WebDavUploadProgressDialog(progress: WebDavUploadProgress) {
  val percent = (progress.fraction * 100f).toInt().coerceIn(0, 100)
  val status = stringResource(
    R.string.settings_webdav_upload_status,
    percent,
    formatBytes(progress.bytesPerSecond),
    formatBytes(progress.writtenBytes),
    formatBytes(progress.totalBytes),
  )
  Dialog(
    onDismissRequest = {},
    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
  ) {
    Surface(shape = RoundedCornerShape(BiliRadius.Panel), color = MaterialTheme.colorScheme.surface) {
      Column(
        modifier = Modifier
          .width(BiliSizing.UploadProgressDialogWidth)
          .padding(BiliSpacing.Xl),
      ) {
        Text(
          text = stringResource(R.string.settings_webdav_uploading),
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          text = progress.fileName,
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(top = BiliSpacing.Xs),
        )
        Spacer(Modifier.height(BiliSpacing.Md))
        LinearProgressIndicator(
          progress = { progress.fraction },
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(BiliSpacing.Sm))
        Text(text = status, style = MaterialTheme.typography.bodySmall)
      }
    }
  }
}

private fun formatBytes(bytes: Long): String = when {
  bytes >= 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f MB", bytes / 1048576.0)
  bytes >= 1024L -> String.format(Locale.getDefault(), "%.0f KB", bytes / 1024.0)
  else -> "$bytes B"
}
