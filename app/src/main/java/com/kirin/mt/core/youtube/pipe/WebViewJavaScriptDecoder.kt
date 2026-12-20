package com.kirin.mt.core.youtube.pipe

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import android.util.Log
import com.kirin.mt.core.youtube.YoutubeConstants
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern

/** 解码器的 player 元数据（对齐 PipePipe `YoutubeJavaScriptDecoder.PlayerData`）。 */
data class PipePlayerData(val playerId: String, val signatureTimestamp: Int)

/** 批量 n/sig 解码结果（对齐 PipePipe `YoutubeApiDecoder.BatchDecodeResult`）。 */
data class PipeBatchDecodeResult(
  val signatures: Map<String, String>,
  val nParameters: Map<String, String>,
)

/**
 * P11-382: PipePipe `WebViewJavaScriptDecoder.java` 原版移植。
 *
 * 在常驻 [SharedWebViewRuntime] 里装 ejs（ES5 版）跑 player.js 的 sig/n 解码；player 文件落盘缓存
 * 24h、首次 Activity resume 后 1s 可 prewarm，点播时无需每次重新下载/解析 base.js。
 */
class WebViewJavaScriptDecoder(
  context: Context,
  private val runtime: SharedWebViewRuntime,
  private val httpClient: OkHttpClient,
) {
  private val context: Context = context.applicationContext
  private val preferences: SharedPreferences =
    this.context.getSharedPreferences(PLAYER_CACHE_PREFS, Context.MODE_PRIVATE)
  private var ready = false
  private var loadedPlayerId: String? = null
  private var preparedPlayerId: String? = null
  private var preparedPlayerCode: String? = null
  private var solverReady = false
  private var prewarming = false

  @Synchronized
  fun prewarm() {
    if (solverReady || prewarming) return
    prewarming = true
    val start = SystemClock.elapsedRealtime()
    try {
      val playerData = getPlayerData("")
      decodeBatch(playerData.playerId, emptyList(), emptyList())
      Log.i(
        TAG,
        "prewarm=${SystemClock.elapsedRealtime() - start}ms player=${playerData.playerId}",
      )
    } catch (e: Exception) {
      Log.w(TAG, "Could not prewarm local decoder", e)
    } finally {
      prewarming = false
    }
  }

  @Synchronized
  @Throws(IOException::class, PipeSabrException::class)
  fun getPlayerData(videoId: String): PipePlayerData {
    val start = SystemClock.elapsedRealtime()
    val cachedPlayerId = preferences.getString("playerId", null)
    val cachedTimestamp = preferences.getInt("signatureTimestamp", 0)
    val expiresAt = preferences.getLong("expiresAt", 0)
    val playerOnDisk = cachedPlayerId != null && cachedTimestamp != 0 &&
      playerFile(cachedPlayerId).isFile
    if (playerOnDisk && System.currentTimeMillis() < expiresAt) {
      prepareCachedPlayer(cachedPlayerId!!)
      logMetadata(start, "disk", cachedPlayerId, preparedPlayerCode!!.length)
      return PipePlayerData(cachedPlayerId, cachedTimestamp)
    }
    try {
      return refreshPlayerData(videoId, start)
    } catch (e: IOException) {
      throw e
    } catch (e: PipeSabrException) {
      throw e
    } catch (e: Exception) {
      if (!playerOnDisk) throw e
      Log.w(TAG, "Could not refresh player metadata, reusing player $cachedPlayerId", e)
      try {
        prepareCachedPlayer(cachedPlayerId!!)
      } catch (cachedFailure: IOException) {
        cachedFailure.addSuppressed(e)
        throw cachedFailure
      }
      logMetadata(start, "disk-stale", cachedPlayerId, preparedPlayerCode!!.length)
      return PipePlayerData(cachedPlayerId, cachedTimestamp)
    }
  }

  private fun prepareCachedPlayer(playerId: String) {
    preparedPlayerCode = readFile(playerFile(playerId))
    preparedPlayerId = playerId
  }

  @Throws(IOException::class, PipeSabrException::class)
  private fun refreshPlayerData(videoId: String, start: Long): PipePlayerData {
    val playerId = findPlayerId(videoId)
    val file = playerFile(playerId)
    val diskCached = file.isFile
    val playerCode = if (diskCached) readFile(file) else fetchAndCachePlayer(playerId, file)
    val timestampMatcher = SIGNATURE_TIMESTAMP_PATTERN.matcher(playerCode)
    if (!timestampMatcher.find()) {
      throw PipeSabrException("Could not find signature timestamp")
    }
    preparedPlayerId = playerId
    preparedPlayerCode = playerCode
    val signatureTimestamp = timestampMatcher.group(1).toIntOrNull()
      ?: throw PipeSabrException("Invalid signature timestamp")
    preferences.edit()
      .putString("playerId", playerId)
      .putInt("signatureTimestamp", signatureTimestamp)
      .putLong("expiresAt", System.currentTimeMillis() + PLAYER_CACHE_TTL_MS)
      .apply()
    logMetadata(start, if (diskCached) "disk-refresh" else "network", playerId, playerCode.length)
    return PipePlayerData(playerId, signatureTimestamp)
  }

  /**
   * 优先从可嵌入播放器页（youtube-nocookie 先于 www）读 player hash，最后才退 iframe_api
   * （YouTube 在地址繁忙时对 iframe_api 回 bot check 页）。
   */
  @Throws(IOException::class, PipeSabrException::class)
  private fun findPlayerId(videoId: String): String {
    val urls = ArrayList<String>()
    for (format in EMBED_URL_FORMATS) urls.add(String.format(format, videoId))
    urls.add(IFRAME_URL)
    var failure: Exception? = null
    for (url in urls) {
      try {
        val body = httpGet(url)
        val matcher = (if (IFRAME_URL == url) PLAYER_PATTERN else EMBED_PLAYER_PATTERN).matcher(body)
        if (matcher.find()) return matcher.group(1)
        throw PipeSabrException("Could not find YouTube player ID in $url")
      } catch (e: Exception) {
        if (failure == null) failure = e else if (failure !== e) failure.addSuppressed(e)
      }
    }
    throw failure ?: PipeSabrException("Could not find YouTube player ID")
  }

  private fun playerFile(playerId: String): File =
    File(context.filesDir, PLAYER_CACHE_PREFIX + playerId + ".js")

  private fun logMetadata(start: Long, source: String, playerId: String, length: Int) {
    Log.i(
      TAG,
      "metadata=${SystemClock.elapsedRealtime() - start}ms source=$source player=$playerId chars=$length",
    )
  }

  @Synchronized
  @Throws(IOException::class, PipeSabrException::class)
  fun decodeBatch(
    playerId: String,
    signatures: List<String>?,
    throttlingParameters: List<String>?,
  ): PipeBatchDecodeResult {
    ensureReady()
    val request = JSONObject()
    val requests = JSONArray()
    try {
      val hasN = !throttlingParameters.isNullOrEmpty()
      val hasSig = !signatures.isNullOrEmpty()
      if (hasN) requests.put(makeRequest("n", throttlingParameters!!))
      if (hasSig) requests.put(makeRequest("sig", signatures!!))
      request.put("playerId", playerId)
      request.put("requests", requests)
      val localStart = SystemClock.elapsedRealtime()
      if (playerId != loadedPlayerId) {
        solverReady = false
        val playerCode = if (playerId == preparedPlayerId && preparedPlayerCode != null) {
          preparedPlayerCode!!
        } else {
          fetchPlayer(playerId)
        }
        uploadPlayer(playerId, playerCode)
      }
      if (playerId == preparedPlayerId) {
        preparedPlayerId = null
        preparedPlayerCode = null
      }
      val localJson = evaluate(request)
      val localMs = SystemClock.elapsedRealtime() - localStart
      val local = parseResult(localJson, hasN, hasSig)
      solverReady = true
      Log.i(
        TAG,
        "player=$playerId cold=${localJson.optBoolean("cold")} " +
          "v8=${localJson.optLong("elapsedMs")}ms local=${localMs}ms",
      )
      return local
    } catch (e: PipeSabrException) {
      Log.e(TAG, "decode failed for player=$playerId", e)
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "decode failed for player=$playerId", e)
      throw PipeSabrException("Local V8 decoding failed: ${e.message}", e)
    }
  }

  @Throws(IOException::class, PipeSabrException::class)
  fun deobfuscateBatch(
    videoId: String,
    signatures: List<String>?,
    throttlingParameters: List<String>?,
  ): PipeBatchDecodeResult {
    val playerId = getPlayerData(videoId).playerId
    return decodeBatch(playerId, signatures, throttlingParameters)
  }

  @Throws(PipeSabrException::class)
  private fun ensureReady() {
    if (ready) return
    Log.i(TAG, "initializing V8")
    try {
      runtime.ensureReady(TIMEOUT_MS, "V8 initialization")
      runtime.evaluateJavascriptBlocking(
        "if(!Object.hasOwn){Object.hasOwn=function(o,p){" +
          "return Object.prototype.hasOwnProperty.call(o,p)}};" +
          "if(!Array.prototype.at){Array.prototype.at=function(i){" +
          "i=Math.trunc(i)||0;if(i<0)i+=this.length;return this[i]}};" +
          loadAsset("youtube/ejs/yt.solver.polyfills.es5.js") +
          loadAsset("youtube/ejs/yt.solver.lib.es5.min.js") +
          ";var meriyah=lib.meriyah,astring=lib.astring;true",
        TIMEOUT_MS,
        "V8 library initialization",
      )
      val value = runtime.evaluateJavascriptBlocking(
        loadAsset("youtube/ejs/yt.solver.core.es5.min.js") + ";typeof jsc==='function'",
        TIMEOUT_MS,
        "V8 core initialization",
      )
      if ("true" != value) {
        throw PipeSabrException("EJS initialization returned $value")
      }
      Log.i(TAG, "V8 initialized")
    } catch (e: PipeSabrException) {
      throw e
    } catch (e: Exception) {
      throw PipeSabrException("Could not initialize WebView V8: ${e.message}", e)
    }
    ready = true
  }

  @Throws(Exception::class)
  private fun evaluate(request: JSONObject): JSONObject {
    val script = "(function(i){try{var s=performance.now(),cold=" +
      "window.__ejsPlayerId!==i.playerId;if(cold){var r=jsc({type:'player'," +
      "player:window.__ejsPlayer,requests:i.requests,output_preprocessed:true});" +
      "window.__ejsSolvers={};Function('_result',r.preprocessed_player)(" +
      "window.__ejsSolvers);window.__ejsPlayerId=i.playerId;window.__ejsPlayer=null;" +
      "delete r.preprocessed_player}else{r={type:'result',responses:i.requests.map(" +
      "function(q){var f=window.__ejsSolvers[q.type];if(!f)return{type:'error'," +
      "error:'Failed to extract '+q.type+' function'};try{var d={};q.challenges." +
      "forEach(function(v){d[v]=f(v)});return{type:'result',data:d}}catch(e){return{" +
      "type:'error',error:e instanceof Error?e.message+'\\n'+e.stack:String(e)}}})}}" +
      "return JSON.stringify({ok:true,cold:cold,elapsedMs:Math.round(performance.now()-s),result:r})" +
      "}catch(e){return JSON.stringify({ok:false,error:String(e),stack:e&&e.stack})}})(" +
      request + ")"
    val value = runtime.evaluateJavascriptBlocking(script, TIMEOUT_MS, "V8 decoding")
    if (value == null || "null" == value) {
      throw IllegalStateException("V8 returned null")
    }
    val wrapper = JSONObject(JSONArray("[$value]").getString(0))
    if (!wrapper.optBoolean("ok")) {
      throw PipeSabrException("V8 error: ${wrapper.optString("error")}\n${wrapper.optString("stack")}")
    }
    return wrapper
  }

  @Throws(Exception::class)
  private fun uploadPlayer(playerId: String, player: String) {
    evaluateRaw("window.__ejsPlayer=''")
    val chunkSize = 128 * 1024
    var start = 0
    while (start < player.length) {
      val end = minOf(start + chunkSize, player.length)
      evaluateRaw("window.__ejsPlayer+=" + JSONObject.quote(player.substring(start, end)))
      start += chunkSize
    }
    evaluateRaw("if(window.__ejsPlayer.length!==${player.length}){throw new Error(window.__ejsPlayer.length)}")
    Log.i(TAG, "uploaded player=$playerId chars=${player.length}")
    loadedPlayerId = playerId
  }

  @Throws(Exception::class)
  private fun evaluateRaw(script: String) {
    val value = runtime.evaluateJavascriptBlocking(
      "(function(){try{" + script + ";return ''}catch(e){return String(e)}})()",
      TIMEOUT_MS,
      "V8 player upload",
    )
    if (value != null && "\"\"" != value) {
      throw PipeSabrException("Could not upload player to V8: $value")
    }
  }

  @Throws(IOException::class)
  private fun fetchPlayer(playerId: String): String = httpGet(String.format(PLAYER_URL, playerId))

  @Throws(IOException::class)
  private fun fetchAndCachePlayer(playerId: String, playerFile: File): String {
    val playerCode = fetchPlayer(playerId)
    val temporaryFile = File(playerFile.path + ".tmp")
    try {
      FileOutputStream(temporaryFile).use { output ->
        output.write(playerCode.toByteArray(StandardCharsets.UTF_8))
      }
    } catch (e: IOException) {
      temporaryFile.delete()
      throw e
    }
    if (!temporaryFile.renameTo(playerFile)) {
      temporaryFile.delete()
      throw IOException("Could not replace cached YouTube player")
    }
    context.filesDir.listFiles()?.forEach { file ->
      if (file.name.startsWith(PLAYER_CACHE_PREFIX) && file != playerFile) file.delete()
    }
    return playerCode
  }

  @Throws(IOException::class)
  private fun httpGet(url: String): String {
    val request = Request.Builder()
      .url(url)
      .header("User-Agent", YoutubeConstants.PipeFetchUserAgent)
      .get()
      .build()
    httpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        throw IOException("GET $url failed: HTTP ${response.code}")
      }
      return response.body?.string().orEmpty()
    }
  }

  @Throws(Exception::class)
  private fun parseResult(wrapper: JSONObject, hasN: Boolean, hasSig: Boolean): PipeBatchDecodeResult {
    val result = wrapper.getJSONObject("result")
    if ("result" != result.optString("type")) {
      throw PipeSabrException("Decoder returned $result")
    }
    val signatures = HashMap<String, String>()
    val throttlingParameters = HashMap<String, String>()
    val responses = result.getJSONArray("responses")
    for (i in 0 until responses.length()) {
      val response = responses.getJSONObject(i)
      if ("result" != response.optString("type")) {
        throw PipeSabrException("Decoder response returned $response")
      }
      val destination = if (hasN && (i == 0 || !hasSig)) throttlingParameters else signatures
      val data = response.getJSONObject("data")
      val keys = data.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        destination[key] = data.getString(key)
      }
    }
    return PipeBatchDecodeResult(signatures, throttlingParameters)
  }

  private fun makeRequest(type: String, values: List<String>): JSONObject =
    JSONObject().put("type", type).put("challenges", JSONArray(values))

  private fun loadAsset(path: String): String = runtime.loadAsset(path)

  private fun readFile(file: File): String {
    FileInputStream(file).use { input ->
      val bytes = input.readBytes()
      return String(bytes, StandardCharsets.UTF_8)
    }
  }

  companion object {
    private const val TAG = "BiliMT:YtPipeDecoder"
    private const val PLAYER_URL = "https://www.youtube.com/s/player/%s/player_ias.vflset/en_US/base.js"
    private const val IFRAME_URL = "https://www.youtube.com/iframe_api"
    private val EMBED_URL_FORMATS = arrayOf(
      "https://www.youtube-nocookie.com/embed/%s?html5=1",
      "https://www.youtube.com/embed/%s?html5=1",
    )
    private const val TIMEOUT_MS = 30_000L
    private const val PLAYER_CACHE_TTL_MS = 24L * 60L * 60L * 1000L
    private val EMBED_PLAYER_PATTERN = Pattern.compile("jsUrl.{0,64}?/s/player/([a-z0-9]{8})/")
    private const val PLAYER_CACHE_PREFIX = "youtube-player-"
    private const val PLAYER_CACHE_PREFS = "youtube-player-cache"
    private val PLAYER_PATTERN = Pattern.compile("player\\\\/([a-z0-9]{8})\\\\/")
    private val SIGNATURE_TIMESTAMP_PATTERN = Pattern.compile("signatureTimestamp\\s*[:=]\\s*(\\d+)")
  }
}
