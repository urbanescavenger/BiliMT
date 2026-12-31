package com.kirin.mt.core.player

import com.kirin.mt.core.network.BiliHeaders

data class BiliPlaybackHeaders(
  val sessData: String?,
  val biliJct: String?,
  /** 部分 PGC 接口（如 /pgc/player/web/playurl）要求 Cookie 同时携带 DedeUserID。 */
  val mid: Long? = null,
  /** 流媒体 CDN 取流用的 Referer。点播默认 www.bilibili.com;直播流 CDN 要 live.bilibili.com。 */
  val referer: String = BiliHeaders.Referer,
  val origin: String = BiliHeaders.Origin,
  /** P11-395:Web 端必有、App 裸请求缺失的设备身份(风控敏感接口按需带,默认不带以保持 playurl 原行为)。 */
  val buvid3: String? = null,
  val buvid4: String? = null,
  /**
   * P11-395:是否补一整套浏览器请求头(Accept/sec-ch-ua/Sec-Fetch-*)。
   * 只给 api.bilibili.com 的 Web 接口用;取流 CDN / 第三方源保持原样,避免无谓回归。
   */
  val webApi: Boolean = false,
) {
  val cookie: String?
    get() = BiliHeaders.cookie(
      sessData = sessData,
      biliJct = biliJct,
      buvid3 = buvid3,
      buvid4 = buvid4,
      dedeUserId = mid,
    )

  fun asMap(includeCookie: Boolean = true): Map<String, String> {
    return buildMap {
      put("User-Agent", BiliHeaders.UserAgent)
      if (webApi) {
        put("Accept", "application/json, text/plain, */*")
        put("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
        // 与 UA(Chrome 147/Windows) 自洽的客户端提示,避免 UA 与 sec-ch-ua 矛盾被判定异常。
        put("sec-ch-ua", "\"Google Chrome\";v=\"147\", \"Not.A/Brand\";v=\"8\", \"Chromium\";v=\"147\"")
        put("sec-ch-ua-mobile", "?0")
        put("sec-ch-ua-platform", "\"Windows\"")
        put("Sec-Fetch-Dest", "empty")
        put("Sec-Fetch-Mode", "cors")
        put("Sec-Fetch-Site", "same-site")
      }
      // 空串 Referer/Origin 不发:TVBox 等第三方裸数据源不套 B站头,防防盗链 CDN 误拒。
      if (referer.isNotBlank()) put("Referer", referer)
      if (origin.isNotBlank()) put("Origin", origin)
      if (includeCookie) {
        cookie?.let { value -> put("Cookie", value) }
      }
    }
  }
}
