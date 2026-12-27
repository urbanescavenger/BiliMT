package com.kirin.mt.core.youtube

import android.os.SystemClock
import android.util.Log

/**
 * P11-391(2026-12-27 真机):**识别「被 Google 要求验证」**—— 出口 IP 被风控时,YouTube 会把
 * `sw.js_data` / InnerTube 请求 302 到 `https://www.google.com/sorry/index`(异常流量验证页)。
 *
 * 真机 `logs_live_20261227_225641.log`(dev.r2473,22:55:49~22:56:41):14 次 `sw.js_data` 全部
 * 被 302 到 sorry,`YtBotGuard: session data fetch failed → synthetic visitorData`,而这一分钟里
 * **一次 InnerTube POST 都没发出去**(对照前几份日志每份 25~289 次);同时段 RSS `feeds/videos.xml`
 * 5 次全部 200、WebDAV 正常 ⇒ 代理和网络都没坏,是 Google 对这个出口 IP 单独风控。
 * 表现就是首页/热门/搜索一直转圈或空白,日志里看不出原因(只能靠 YtNet 的 302 行推)。
 *
 * 这里做两件事:①被跳转时打一行明确的日志;②让 UI 拿到「这是风控不是网速」的事实,
 * 直接提示换节点,而不是让用户等超时、或误以为是网络问题。
 */
object YoutubeBotBlock {
  private const val Tag = "YtBotBlock"

  /** 记一次风控的墙钟(elapsedRealtime);0 = 未发生。 */
  @Volatile private var blockedAtMs = 0L

  /** 最近一次被判风控的 URL(日志/诊断用,不含 cookie 等敏感值)。 */
  @Volatile private var lastUrl: String = ""

  /**
   * 判定「这个响应是被 Google 送到验证页」。
   *
   * OkHttp 默认跟随重定向,所以最终 `request.url` 已经是 `/sorry/...`;同时兜住未跟随
   * (302 指向 sorry)与 429(Too Many Requests,同一风控的另一种表现)。
   */
  fun isSorryResponse(finalUrl: String, code: Int): Boolean =
    finalUrl.contains("/sorry/") || (code == 302 && lastHopIsSorry(finalUrl)) || code == 429

  private fun lastHopIsSorry(url: String): Boolean = url.contains("google.com/sorry") || url.contains("/sorry/index")

  /** 记一次风控;首次(或上次已过期)才打日志,避免每个请求刷屏。 */
  fun note(url: String, code: Int) {
    val now = SystemClock.elapsedRealtime()
    val firstSinceExpiry = blockedAtMs == 0L || now - blockedAtMs > TtlMs
    blockedAtMs = now
    lastUrl = url.take(160)
    if (firstSinceExpiry) {
      Log.w(
        Tag,
        "blocked by google sorry page (code=$code) url=$lastUrl — 出口 IP 被要求验证;" +
          "YouTube 内容(热门/推荐/搜索/播放解析)会失败,换节点/网络后再试",
      )
    }
  }

  /** 最近一次风控距今多久(ms);-1 = 从未。 */
  fun blockedAgoMs(): Long =
    if (blockedAtMs == 0L) -1L else SystemClock.elapsedRealtime() - blockedAtMs

  /**
   * 是否仍处于风控期。默认 10 分钟内有效:风控是 IP 级、持续几分钟到几小时,
   * 但也不该永久标死(换节点后请求自然会成功,成功路径不会调用 [note])。
   */
  fun isBlocked(maxAgeMs: Long = TtlMs): Boolean =
    blockedAtMs != 0L && SystemClock.elapsedRealtime() - blockedAtMs <= maxAgeMs

  /**
   * P11-391:GAPIS 兜底成功过的墙钟 —— 之后一段时间 feed 类请求直接走 GAPIS,
   * 不再先打一遍 `www.youtube.com` 吃一次 sorry(每次都是一个多余的 302 往返)。
   */
  @Volatile private var preferGapisAtMs = 0L

  fun noteGapisFallbackOk() {
    preferGapisAtMs = SystemClock.elapsedRealtime()
    Log.i(Tag, "feed via GAPIS ok → 10 分钟内 feed 请求直接走 GAPIS")
  }

  fun shouldPreferGapis(maxAgeMs: Long = TtlMs): Boolean =
    preferGapisAtMs != 0L && SystemClock.elapsedRealtime() - preferGapisAtMs <= maxAgeMs

  /** 供诊断/测试复位。 */
  fun clear() {
    blockedAtMs = 0L
    lastUrl = ""
  }

  /** 风控标记与 GAPIS 偏好一起复位(测试/诊断用)。 */
  fun clearAll() {
    clear()
    preferGapisAtMs = 0L
  }

  private const val TtlMs = 10 * 60_000L

  /** 最近一次风控的 URL(只读,诊断用)。 */
  fun lastBlockedUrl(): String = lastUrl
}
