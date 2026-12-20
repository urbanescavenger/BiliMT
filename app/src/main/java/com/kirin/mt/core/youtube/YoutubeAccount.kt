package com.kirin.mt.core.youtube

import android.content.Context
import android.webkit.CookieManager
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kirin.mt.core.storage.biliDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/**
 * YouTube 账号登录态（可选兜底）：WebView 登录后保存的 cookie + googlevideo 截到的 PO token。
 * 未登录时 cookie 为空，请求仍走原有匿名链路。
 */
data class YoutubeAccount(
  val cookie: String? = null,
  val poToken: String? = null,
) {
  val isLoggedIn: Boolean
    get() = YoutubeAuth.isAuthenticatedCookie(cookie)

  /**
   * 登录 cookie 里携带的 VISITOR_INFO1_LIVE——仅当其是长 visitorData proto 时可用。
   * 实测 WebView 登录后保存的 VISITOR_INFO1_LIVE 常是 11 位短 ID（非 visitorData proto），
   * 直接塞进 /player context 会拿到 747B 错误响应（TK 实测 short_both/short_body 均 200 但无流）。
   */
  val visitorData: String?
    get() = YoutubeAuth.cookieValue(cookie, "VISITOR_INFO1_LIVE")
      ?.takeIf { it.length >= 40 && it.startsWith("Cg") }
}

/** YouTube cookie 解析与 SAPISIDHASH 授权头生成（对齐 PipePipe/yt-dlp 的已登录请求头）。 */
object YoutubeAuth {
  private const val Origin = "https://www.youtube.com"
  private val SapisidFamily = setOf("SAPISID", "__Secure-1PAPISID", "__Secure-3PAPISID")

  /** 解析 `a=b; c=d` 形式的 Cookie 头；忽略空项，保留值里的 `=`。 */
  fun parseCookies(raw: String?): Map<String, String> {
    if (raw.isNullOrBlank()) return emptyMap()
    val normalized = raw.trim().removePrefix("Cookie:").replace("\r", "").replace("\n", ";")
    val out = LinkedHashMap<String, String>()
    normalized.split(';').forEach { part ->
      val pair = part.trim()
      val eq = pair.indexOf('=')
      if (eq > 0) {
        val name = pair.substring(0, eq).trim()
        val value = pair.substring(eq + 1).trim()
        if (name.isNotEmpty()) out[name] = value
      }
    }
    return out
  }

  fun cookieValue(cookie: String?, name: String): String? =
    parseCookies(cookie)[name]?.takeIf { it.isNotBlank() }

  /** 账号 cookie 头里把 VISITOR_INFO1_LIVE 替换为当前真实长 visitorData（配对 /player 会话）。 */
  fun withVisitorCookie(cookie: String?, visitorData: String): String {
    if (cookie.isNullOrBlank()) return "VISITOR_INFO1_LIVE=$visitorData"
    val map = LinkedHashMap(parseCookies(cookie))
    map["VISITOR_INFO1_LIVE"] = visitorData
    return map.entries.joinToString("; ") { "${it.key}=${it.value}" }
  }

  /** 登录 cookie 形状：LOGIN_INFO + 至少一个 SAPISID 家族 cookie。 */
  fun isAuthenticatedCookie(cookie: String?): Boolean {
    val map = parseCookies(cookie)
    return !map["LOGIN_INFO"].isNullOrBlank() &&
      SapisidFamily.any { !map[it].isNullOrBlank() }
  }

  /**
   * 生成 yt-dlp 同款 `Authorization`：
   * `SAPISIDHASH ts_hash SAPISID1PHASH ts_hash SAPISID3PHASH ts_hash`；
   * cookie 有 DATASYNC_ID 时附带 userSessionId 与 `_u` 后缀。
   */
  fun authorizationHeader(
    cookie: String?,
    origin: String = Origin,
    userSessionIdOverride: String? = null,
  ): String? {
    val map = parseCookies(cookie)
    val schemes = arrayOf("SAPISIDHASH", "SAPISID1PHASH", "SAPISID3PHASH")
    val values = arrayOf(
      map["SAPISID"] ?: map["__Secure-3PAPISID"],
      map["__Secure-1PAPISID"],
      map["__Secure-3PAPISID"],
    )
    val userSessionId = userSessionIdOverride ?: extractUserSessionId(map["DATASYNC_ID"])
    val ts = (System.currentTimeMillis() / 1000L).toString()
    val parts = ArrayList<String>(3)
    for (i in schemes.indices) {
      val value = values[i]
      if (value.isNullOrBlank()) continue
      val input = buildString {
        if (userSessionId != null) append(userSessionId).append(' ')
        append(ts).append(' ').append(value).append(' ').append(origin)
      }
      val digest = sha1Hex(input)
      parts += "${schemes[i]} ${ts}_$digest" + if (userSessionId != null) "_u" else ""
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" ")
  }

  /** DATASYNC_ID 形如 `user||` 或 `channel||user`；与 PipePipe 的 extractUserSessionId 对齐。 */
  private fun extractUserSessionId(dataSyncId: String?): String? {
    if (dataSyncId.isNullOrBlank()) return null
    val sep = dataSyncId.indexOf("||")
    if (sep < 0) return dataSyncId
    val second = dataSyncId.substring(sep + 2)
    return if (second.isEmpty()) dataSyncId.substring(0, sep) else second
  }

  private fun sha1Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { byte ->
      (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
    }
  }

  /**
   * 把 `a=b; c=d` 形式的 Cookie 头逐条写入 WebView CookieManager。
   * WebView 的 fetch 不能显式带 Cookie 头（forbidden header），必须落到原生 cookie store 才会随请求发送。
   */
  fun applyCookieHeaderToWebView(cookieHeader: String?) {
    if (cookieHeader.isNullOrBlank()) return
    runCatching {
      val cm = CookieManager.getInstance()
      cm.setAcceptCookie(true)
      parseCookies(cookieHeader).forEach { (name, value) ->
        val secure = if (name.startsWith("__Secure-")) "; Secure" else ""
        cm.setCookie("https://www.youtube.com", "$name=$value; Domain=.youtube.com; Path=/$secure")
      }
      cm.flush()
    }
  }

  /** 写入 WebView CookieManager，还原备份后让 WebView 会话也同步登录态。 */
  suspend fun writeCookiesToWebView(cookie: String?) = withContext(Dispatchers.Main) {
    applyCookieHeaderToWebView(cookie)
  }
}

/**
 * YouTube 账号登录态持久化（与 B站 SessionStore 共用 Preferences DataStore，键独立）。
 * 含登录凭据：仅本地存储，日志/备份均不得打印 cookie 值。
 */
class YoutubeAccountStore(context: Context) {
  private val appContext = context.applicationContext

  /** P11-382:登录态变更回调（登录/退出/还原后让 Pipe 的 Local DOM PO minter 以新 cookie 重建）。 */
  @Volatile
  var onAccountChanged: (() -> Unit)? = null

  val account: Flow<YoutubeAccount> = appContext.biliDataStore.data.map { prefs ->
    YoutubeAccount(
      cookie = prefs[Keys.Cookie],
      poToken = prefs[Keys.PoToken],
    )
  }

  suspend fun save(cookie: String?, poToken: String?) {
    appContext.biliDataStore.edit { prefs ->
      if (cookie.isNullOrBlank()) {
        prefs.remove(Keys.Cookie)
      } else {
        prefs[Keys.Cookie] = cookie.trim()
      }
      if (poToken.isNullOrBlank()) {
        prefs.remove(Keys.PoToken)
      } else {
        prefs[Keys.PoToken] = poToken.trim()
      }
    }
    runCatching { onAccountChanged?.invoke() }
  }

  suspend fun clear() {
    appContext.biliDataStore.edit { prefs ->
      prefs.remove(Keys.Cookie)
      prefs.remove(Keys.PoToken)
    }
    runCatching { onAccountChanged?.invoke() }
  }

  private object Keys {
    val Cookie = stringPreferencesKey("youtube_account_cookie")
    val PoToken = stringPreferencesKey("youtube_account_po_token")
  }
}

/** 退出登录：清本地登录态 + 清 WebView YouTube cookie（避免登录 cookie 残留影响匿名链路）。 */
suspend fun clearYoutubeAccount(store: YoutubeAccountStore) {
  store.clear()
  withContext(Dispatchers.Main) {
    runCatching {
      val cm = CookieManager.getInstance()
      cm.removeAllCookies(null)
      cm.flush()
    }
  }
}
