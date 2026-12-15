package com.kirin.mt.core.youtube

import android.util.Log
import android.webkit.CookieManager

/**
 * 每次进程启动清一次 WebView cookie,让 YouTube 在下一次会话里生成全新的 visitorData。
 *
 * 背景(2026-12-14 真机对照):同一台手机、同一个 VPN 节点、几乎同一时间,
 * - release 包长期复用持久化的 `VISITOR_INFO1_LIVE`(`b5y4KGYmz7Q`)→ 新 /player 全部 `LOGIN_REQUIRED`;
 * - debug 包 WebView cookie 为空,每次进程启动生成新 visitor(`Cgti…`/`Cgt1…`)→ 同一时间正常播放。
 * ⇒ 被 YouTube bot 闸标记的是**长期复用的 visitor 身份**,不是出口 IP 本身。
 *
 * 只清 WebView cookie:
 * - YouTube 的身份完全来自这里(`VISITOR_INFO1_LIVE`);
 * - B 站登录态存在 [com.kirin.mt.core.storage.SessionStore],不依赖 WebView cookie
 *   (短信登录面板退出时本来就会 `removeAllCookies`,见 MobileSmsWebViewPanel)。
 *
 * 不每次请求重建:visitor 是 PO token / SABR 会话 / cookie 三者的绑定锚点,会话中途换会
 * status=3/RELOAD;只在进程边界换一次,既保住会话一致性,又不会长期复用同一个被标记的身份。
 */
object YoutubeSessionReset {
  private const val Tag = "YtSession"

  /** 进程启动时调用一次。异步清 cookie,后续第一笔 YouTube WebView 请求前通常已完成。 */
  fun resetOnProcessStart() {
    runCatching {
      val cookies = CookieManager.getInstance()
      cookies.removeAllCookies {
        runCatching { cookies.flush() }
      }
      Log.i(Tag, "webview cookies cleared on process start → next YouTube session gets a fresh visitorData")
    }.onFailure {
      Log.w(Tag, "webview cookie reset failed: ${it::class.simpleName}: ${it.message}")
    }
  }
}
