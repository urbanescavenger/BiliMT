package com.kirin.mt.core.youtube

/**
 * YouTube 匿名播放被服务端 bot 闸拒绝(LOGIN_REQUIRED / "Sign in to confirm you're not a bot")。
 *
 * 与普通解析失败分开:这种情况 UI 应提示「稍后重试或切换网络」,而不是把上游的
 * "no decodable video/audio formats" 原样显示——后者看起来像设备解码器坏了。
 */
class YoutubePlaybackBlockedException(message: String) : Exception(message)
