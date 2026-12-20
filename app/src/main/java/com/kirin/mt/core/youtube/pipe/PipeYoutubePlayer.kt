package com.kirin.mt.core.youtube.pipe

import android.util.Log
import com.kirin.mt.core.youtube.YoutubeAccountStore
import com.kirin.mt.core.youtube.YoutubeAuth
import com.kirin.mt.core.youtube.YoutubeConstants
import com.kirin.mt.core.youtube.YoutubeContentLocale
import com.kirin.mt.core.youtube.sabr.websafeBase64ToBytes
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.regex.Pattern

/**
 * P11-382: Pipe 路径原版 MWEB `/player` 解析（对齐 PipePipe `YoutubeStreamExtractor`
 * `fetchMwebJsonPlayer` + `buildSabrInfoFromPlayerResponse`）。
 *
 * 流程：全局 Local DOM minter 铸 content-bound PO token → 预热的 WebView decoder 取 player
 * metadata（signatureTimestamp / playerId）→ MWEB `/player`（PipePipe 同款 body/headers）→
 * 批量解 sig/n（含 serverAbrStreamingUrl 的 n）→ 返回建 SabrSession 所需全部材料。
 */
class PipeYoutubePlayer(
  private val httpClient: OkHttpClient,
  private val tokenProvider: LocalDomPoTokenProvider,
  private val decoder: WebViewJavaScriptDecoder,
  private val accountStore: YoutubeAccountStore?,
) {
  data class Result(
    val videoId: String,
    val cpn: String,
    val clientVersion: String,
    val visitorData: String,
    val serverAbrStreamingUrl: String,
    val ustreamerConfigB64: String,
    val poTokenBytes: ByteArray,
    val poTokenB64: String,
    val raws: List<JsonObject>,
    val durationMs: Long,
    val player: JsonObject,
    val playerId: String,
    val signatureTimestamp: Int,
  )

  private val json = Json {
    isLenient = true
    ignoreUnknownKeys = true
  }

  suspend fun fetch(videoId: String): Result {
    val account = accountStore?.let { runCatching { it.account.first() }.getOrNull() }
      ?.takeIf { it.isLoggedIn }
    val loginCookie = account?.cookie
    val cpn = generateContentPlaybackNonce()
    val playerData = decoder.getPlayerData(videoId)
    val poToken = tokenProvider.getPlayerPoToken(videoId)
    Log.i(
      TAG,
      "fetch videoId=$videoId cpn=$cpn player=${playerData.playerId} " +
        "sts=${playerData.signatureTimestamp} clientVersion=${poToken.clientVersion} " +
        "visitorData=${poToken.visitorData.take(24)} poToken=${poToken.playerPoToken.length}B " +
        "loggedIn=${loginCookie != null} userSession=${poToken.userSessionId != null}",
    )
    val payload = buildJsonObject {
      putJsonObject("context") {
        putJsonObject("client") {
          put("utcOffsetMinutes", 0)
          put("timeZone", "UTC")
          put("hl", YoutubeContentLocale.hl)
          put("gl", YoutubeContentLocale.gl)
          put("userAgent", YoutubeConstants.MwebUserAgent)
          put("clientName", YoutubeConstants.MwebClientName)
          put("clientVersion", poToken.clientVersion)
          put("visitorData", poToken.visitorData)
        }
      }
      putJsonObject("playbackContext") {
        putJsonObject("contentPlaybackContext") {
          put("html5Preference", "HTML5_PREF_WANTS")
          put("signatureTimestamp", playerData.signatureTimestamp)
        }
      }
      putJsonObject("serviceIntegrityDimensions") {
        put("poToken", poToken.playerPoToken)
      }
      put("cpn", cpn)
      put("videoId", videoId)
      put("contentCheckOk", true)
      put("racyCheckOk", true)
    }
    val builder = Request.Builder()
      .url("$YOUTUBEI_V1_URL/player?$DISABLE_PRETTY_PRINT")
      .header("Content-Type", "application/json")
      .header("User-Agent", YoutubeConstants.MwebUserAgent)
      .header("X-YouTube-Client-Name", YoutubeConstants.MwebClientNameId)
      .header("X-Youtube-Client-Version", poToken.clientVersion)
    if (!loginCookie.isNullOrBlank()) {
      // 本 App 存盘的登录 cookie 里 VISITOR_INFO1_LIVE 可能是 11 位短值（P11-370 实测短值会拿到
      // 空流）；PipePipe 的 WebView 登录态本身配长 visitorData ⇒ 用本次 bootstrap 的长 visitorData
      // 替换配对后再发，语义与 PipePipe 一致。
      builder.header("Cookie", YoutubeAuth.withVisitorCookie(loginCookie, poToken.visitorData))
      val authorization = YoutubeAuth.authorizationHeader(
        loginCookie,
        YoutubeConstants.Referer,
        poToken.userSessionId,
      )
      if (!authorization.isNullOrEmpty()) {
        builder.header("Authorization", authorization)
        builder.header("X-Origin", YoutubeConstants.Referer)
      }
      builder.header("DNT", "1")
    }
    val request = builder
      .post(payload.toString().toRequestBody("application/json".toMediaType()))
      .build()
    val (code, text) = httpClient.newCall(request).execute().use { response ->
      response.code to response.body?.string().orEmpty()
    }
    if (code != 200) {
      throw PipeSabrException("MWEB player HTTP $code")
    }
    val player = json.parseToJsonElement(text).jsonObject
    val playability = player.obj("playabilityStatus")
    val status = playability?.str("status")
    if (status != "OK") {
      val reason = playability?.str("reason")
      throw PipeSabrException("MWEB playability=$status reason=$reason")
    }
    if (player.obj("videoDetails")?.str("videoId") != videoId) {
      throw PipeSabrException("MWEB player response is not valid (videoDetails mismatch)")
    }
    val streamingData = player.obj("streamingData")
      ?: throw PipeSabrException("MWEB player response has no streamingData")
    val unresolvedSabrUrl = streamingData.str("serverAbrStreamingUrl")
      ?: throw PipeSabrException("MWEB player response has no serverAbrStreamingUrl")
    val ustreamerConfig = player.obj("playerConfig")
      ?.obj("mediaCommonConfig")
      ?.obj("mediaUstreamerRequestConfig")
      ?.str("videoPlaybackUstreamerConfig")
      ?: throw PipeSabrException("MWEB player response has no videoPlaybackUstreamerConfig")
    val raws = (streamingData["adaptiveFormats"] as? JsonArray)
      ?.mapNotNull { it as? JsonObject }
      ?: emptyList()

    val signatures = LinkedHashSet<String>()
    val nParameters = LinkedHashSet<String>()
    for (format in raws) {
      val parts = parseStreamingUrl(format)
      parts.signature?.let { signatures.add(it) }
      parts.nParameter?.let { nParameters.add(it) }
    }
    extractNParameter(unresolvedSabrUrl)?.let { nParameters.add(it) }
    val decoded = if (signatures.isNotEmpty() || nParameters.isNotEmpty()) {
      decoder.decodeBatch(
        playerData.playerId,
        signatures.toList().takeIf { it.isNotEmpty() },
        nParameters.toList().takeIf { it.isNotEmpty() },
      )
    } else {
      PipeBatchDecodeResult(emptyMap(), emptyMap())
    }
    var serverAbrStreamingUrl = unresolvedSabrUrl
    val encryptedN = extractNParameter(unresolvedSabrUrl)
    if (encryptedN != null) {
      val decodedN = decoded.nParameters[encryptedN]
      if (decodedN != null && decodedN != encryptedN) {
        serverAbrStreamingUrl = replaceNParameter(unresolvedSabrUrl, decodedN)
        Log.i(TAG, "n transformed($encryptedN → $decodedN)")
      } else {
        Log.w(TAG, "n decode missing/unchanged for serverAbrStreamingUrl n=$encryptedN")
      }
    }
    val durationMs = (player.obj("videoDetails")?.str("lengthSeconds")?.toLongOrNull() ?: 0L) * 1000L
    return Result(
      videoId = videoId,
      cpn = cpn,
      clientVersion = poToken.clientVersion,
      visitorData = poToken.visitorData,
      serverAbrStreamingUrl = serverAbrStreamingUrl,
      ustreamerConfigB64 = ustreamerConfig,
      poTokenBytes = websafeBase64ToBytes(poToken.playerPoToken),
      poTokenB64 = poToken.playerPoToken,
      raws = raws,
      durationMs = durationMs,
      player = player,
      playerId = playerData.playerId,
      signatureTimestamp = playerData.signatureTimestamp,
    )
  }

  private data class StreamingUrlParts(val signature: String?, val nParameter: String?)

  private fun parseStreamingUrl(format: JsonObject): StreamingUrlParts {
    var url = format.str("url")
    var signature: String? = null
    val cipher = format.str("signatureCipher") ?: format.str("cipher")
    if (url.isNullOrEmpty() && !cipher.isNullOrEmpty()) {
      val values = compatParseMap(cipher ?: "")
      url = values["url"]
      signature = values["s"] ?: values["sig"]
    }
    return StreamingUrlParts(signature, extractNParameter(url))
  }

  private fun compatParseMap(cipher: String): Map<String, String> {
    val out = HashMap<String, String>()
    for (part in cipher.split("&")) {
      val eq = part.indexOf('=')
      if (eq <= 0) continue
      val key = runCatching { URLDecoder.decode(part.substring(0, eq), "UTF-8") }.getOrDefault(part.substring(0, eq))
      val value = runCatching { URLDecoder.decode(part.substring(eq + 1), "UTF-8") }.getOrDefault(part.substring(eq + 1))
      out[key] = value
    }
    return out
  }

  private fun extractNParameter(url: String?): String? {
    if (url.isNullOrEmpty()) return null
    val query = QUERY_N_PATTERN.matcher(url)
    if (query.find()) {
      return runCatching { URLDecoder.decode(query.group(2), "UTF-8") }.getOrNull()
    }
    val path = PATH_N_PATTERN.matcher(url)
    return if (path.find()) path.group(1) else null
  }

  private fun replaceNParameter(url: String, decodedN: String): String {
    val encoded = URLEncoder.encode(decodedN, "UTF-8")
    val query = QUERY_N_PATTERN.matcher(url)
    if (query.find()) {
      return url.substring(0, query.start(2)) + encoded + url.substring(query.end(2))
    }
    val path = PATH_N_PATTERN.matcher(url)
    if (!path.find()) return url
    return url.substring(0, path.start(1)) + encoded + url.substring(path.end(1))
  }

  /** PipePipe `generateContentPlaybackNonce()`：16 位 [A-Za-z0-9-_] 随机串。 */
  private fun generateContentPlaybackNonce(): String {
    val random = SecureRandom()
    val out = StringBuilder(16)
    repeat(16) { out.append(NONCE_ALPHABET[random.nextInt(NONCE_ALPHABET.length)]) }
    return out.toString()
  }

  private fun JsonObject.str(name: String): String? =
    (this[name] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotEmpty() }

  private fun JsonObject.obj(name: String): JsonObject? = this[name] as? JsonObject

  companion object {
    private const val TAG = "BiliMT:YtPipePlayer"
    private const val YOUTUBEI_V1_URL = "https://www.youtube.com/youtubei/v1"
    private const val DISABLE_PRETTY_PRINT = "prettyPrint=false"
    private const val NONCE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
    private val QUERY_N_PATTERN = Pattern.compile("([?&])n=([^&]+)")
    private val PATH_N_PATTERN = Pattern.compile("/n/([^/?#]+)")
  }
}
