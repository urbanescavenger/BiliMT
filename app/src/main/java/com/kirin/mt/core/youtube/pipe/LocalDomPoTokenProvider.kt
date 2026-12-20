package com.kirin.mt.core.youtube.pipe

import android.content.Context
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.Closeable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/** 一枚 player PO token 及其铸造它的 minter 代次（对齐 PipePipe `MintedPlayerPoToken`）。 */
class MintedPlayerPoToken(val token: ByteArray, val generation: Long)

/** 一次 MWEB player 请求所需的 visitor 身份与 PO token（对齐 PipePipe `YoutubePoTokenResult`）。 */
data class PipePoTokenResult(
  val visitorData: String,
  val clientVersion: String,
  val playerPoToken: String,
  val userSessionId: String? = null,
)

/**
 * P11-382: PipePipe `LocalDomPoTokenProvider.kt` 原版移植。
 *
 * 进程级全局 PO token minter：启动时后台拉 YouTube 首页 ytcfg + `window.ytAtN` BotGuard challenge，
 * 在常驻 [SharedWebViewRuntime] 里跑本地 DOM BotGuard 并建立持久 minter 会话；点播时直接用
 * 常驻会话为 videoId 铸 content-bound token（不再走 watch 页 harvest / 等 SABR POST）。
 */
class LocalDomPoTokenProvider(
  private val appContext: Context,
  private val httpClient: OkHttpClient,
  private val cookieProvider: suspend () -> String?,
) {
  private val initializationExecutor = Executors.newSingleThreadExecutor { runnable ->
    Thread(runnable, "YoutubePoTokenWarmup").apply { isDaemon = true }
  }
  private val initializationLock = Any()

  @Volatile
  private var initializationTask: FutureTask<MintState>? = null
  private val generationCounter = AtomicLong()
  private val mintedTokenGenerations = object : LinkedHashMap<String, Long>() {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>): Boolean =
      size > MAX_TRACKED_TOKENS
  }

  /** 启动预热（PipePipe 在 App.onCreate 即调用）。 */
  fun warmUp() {
    ensureInitializationTask()
  }

  fun getPlayerPoToken(videoId: String): PipePoTokenResult {
    val state = getState()
    return PipePoTokenResult(
      visitorData = state.bootstrap.visitorData,
      clientVersion = state.bootstrap.clientVersion,
      playerPoToken = encodeToken(mint(state, videoId)),
      userSessionId = state.bootstrap.userSessionId,
    )
  }

  fun mintPlayerPoToken(videoId: String): MintedPlayerPoToken {
    val state = getState()
    return MintedPlayerPoToken(mint(state, videoId), state.generation)
  }

  /** 产出 [token] 的 minter 代次；不是本进程最近铸出的 token 返回 null。 */
  fun generationOf(token: ByteArray): Long? {
    val key = encodeToken(token)
    return synchronized(mintedTokenGenerations) { mintedTokenGenerations[key] }
  }

  fun invalidate() {
    invalidateMatching(null)
  }

  /** 仅在 minter 仍是 [generation] 这一代时才替换（防并发会话把已替换的新 minter 再扔一次）。 */
  fun invalidate(generation: Long) {
    invalidateMatching(generation)
  }

  private fun mint(state: MintState, videoId: String): ByteArray {
    val token = when (state.bootstrap.binding) {
      YoutubePoTokenBinding.CONTENT -> state.session.mint(videoId)
      YoutubePoTokenBinding.SESSION -> requireNotNull(state.sessionPoToken).clone()
      YoutubePoTokenBinding.NONE -> throw PipeSabrException(
        "YouTube home does not enable a supported PO token binding",
      )
    }
    val key = encodeToken(token)
    synchronized(mintedTokenGenerations) {
      mintedTokenGenerations[key] = state.generation
    }
    return token
  }

  private fun encodeToken(token: ByteArray): String =
    Base64.encodeToString(token, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)

  private fun invalidateMatching(generation: Long?) {
    val sessionToClose: PersistentMintSession
    synchronized(initializationLock) {
      val task = initializationTask ?: return
      if (!task.isDone || task.isCancelled) return
      val state = try {
        task.get()
      } catch (_: Exception) {
        return
      }
      if (generation != null && state.generation != generation) return
      initializationTask = null
      sessionToClose = state.session
    }
    sessionToClose.close()
    Log.i(TAG, "Invalidated rejected PO token minter")
    warmUp()
  }

  private fun getState(): MintState {
    while (true) {
      val task = ensureInitializationTask()
      val state = try {
        task.get()
      } catch (error: InterruptedException) {
        Thread.currentThread().interrupt()
        throw PipeSabrException("Global PO token initialization interrupted", error)
      } catch (error: ExecutionException) {
        synchronized(initializationLock) {
          if (initializationTask === task) initializationTask = null
        }
        val cause = error.cause ?: error
        throw PipeSabrException("Global PO token initialization failed: ${cause.message}", cause)
      }
      if (!state.session.isExpired()) {
        return state
      }
      synchronized(initializationLock) {
        if (initializationTask === task) {
          initializationTask = null
          state.session.close()
        }
      }
    }
  }

  private fun ensureInitializationTask(): FutureTask<MintState> {
    initializationTask?.let { return it }
    synchronized(initializationLock) {
      initializationTask?.let { return it }
      val task = FutureTask<MintState> {
        val loginCookies = runCatching { runBlocking { cookieProvider() } }.getOrNull()
          ?.takeIf { it.isNotBlank() }
        val loggedIn = loginCookies != null
        val bootstrap = fetchHomeBootstrap(loginCookies)
        if (bootstrap.binding == YoutubePoTokenBinding.NONE) {
          throw PipeSabrException("YouTube home does not enable a supported PO token binding")
        }
        val session = PersistentMintSession.create(appContext, runtime, httpClient, bootstrap)
        try {
          val sessionPoToken = if (bootstrap.binding == YoutubePoTokenBinding.SESSION) {
            val sessionBinding = if (loggedIn) {
              bootstrap.dataSyncId ?: throw PipeSabrException("Authenticated YouTube home has no Data Sync ID")
            } else {
              bootstrap.visitorData
            }
            session.mint(sessionBinding)
          } else {
            null
          }
          Log.i(
            TAG,
            "Global PO minter ready client=${bootstrap.clientName} " +
              "version=${bootstrap.clientVersion} binding=${bootstrap.binding} loggedIn=$loggedIn",
          )
          MintState(bootstrap, session, sessionPoToken, generationCounter.incrementAndGet())
        } catch (error: Throwable) {
          session.close()
          throw error
        }
      }
      initializationTask = task
      initializationExecutor.execute(task)
      return task
    }
  }

  private fun fetchHomeBootstrap(loginCookies: String?): YoutubePageAttestationBootstrap {
    val request = Request.Builder()
      .url(YOUTUBE_HOME)
      .header("Accept-Language", "en-US")
      .header("Cookie", loginCookies ?: ANONYMOUS_COOKIE)
      .header("User-Agent", SharedWebViewRuntime.getUserAgent(appContext))
      .get()
      .build()
    val response = httpClient.newCall(request).execute()
    response.use {
      val body = it.body?.string().orEmpty()
      if (!it.isSuccessful) {
        throw PipeSabrException("YouTube home initialization failed: ${it.code}")
      }
      return parseYoutubePageAttestationBootstrap(body)
    }
  }

  private val runtime: SharedWebViewRuntime = SharedWebViewRuntime.get(appContext)

  private data class MintState(
    val bootstrap: YoutubePageAttestationBootstrap,
    val session: PersistentMintSession,
    val sessionPoToken: ByteArray?,
    val generation: Long,
  )

  private class PersistentMintSession private constructor(
    context: Context,
    private val runtime: SharedWebViewRuntime,
    private val httpClient: OkHttpClient,
    private val bootstrap: YoutubePageAttestationBootstrap,
    private val initialization: InitWaiter,
  ) : Closeable {
    private val userAgent = SharedWebViewRuntime.getUserAgent(context)
    private val sessionId = runtime.registerSabrLocalDomCallbacks(Callbacks())
    private val tokenWaiters = mutableMapOf<String, TokenWaiter>()
    @Volatile
    private var closed = false
    @Volatile
    private var expiresAtMs = Long.MAX_VALUE

    private fun loadScriptAndInitialize() {
      try {
        runtime.ensureReady(INIT_TIMEOUT_MS, "Local DOM PO token initialization")
        runtime.evaluateJavascriptBlocking(
          runtime.loadAsset(ASSET) + "\ntrue",
          INIT_TIMEOUT_MS,
          "Local DOM BotGuard helper injection",
        )
        downloadAndRunBotguard()
      } catch (error: Throwable) {
        failInitialization(error)
      }
    }

    @Synchronized
    @Throws(PipeSabrException::class)
    fun mint(identifier: String): ByteArray {
      if (closed) throw PipeSabrException("Local DOM PO token session is closed")
      val waiter = TokenWaiter()
      synchronized(tokenWaiters) { tokenWaiters[identifier] = waiter }
      val posted = runtime.evaluateJavascript(
        "pipepipeSabrObtainPoToken(" + jsonString(sessionId) + ", " +
          jsonString(identifier) + ", " + stringToSabrU8(identifier) + ");",
        null,
      ) { error -> onTokenError(identifier, error) }
      if (!posted) {
        synchronized(tokenWaiters) { tokenWaiters.remove(identifier) }
        throw PipeSabrException("Could not post Local DOM PO token generation")
      }
      try {
        if (!waiter.latch.await(TOKEN_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
          synchronized(tokenWaiters) { tokenWaiters.remove(identifier) }
          throw PipeSabrException("Local DOM PO token generation timed out")
        }
      } catch (error: InterruptedException) {
        Thread.currentThread().interrupt()
        synchronized(tokenWaiters) { tokenWaiters.remove(identifier) }
        throw PipeSabrException("Local DOM PO token generation interrupted", error)
      }
      waiter.error.get()?.let {
        throw PipeSabrException("Local DOM PO token generation failed: ${it.message}", it)
      }
      val token = waiter.token.get()
      if (token == null || token.isEmpty()) {
        throw PipeSabrException("Local DOM PO token generation returned no token")
      }
      return token
    }

    fun isExpired(): Boolean = closed || System.currentTimeMillis() >= expiresAtMs - EXPIRY_MARGIN_MS

    override fun close() {
      closed = true
      runtime.unregisterSabrLocalDomCallbacks(sessionId)
      synchronized(tokenWaiters) {
        tokenWaiters.values.forEach {
          it.error.set(PipeSabrException("Local DOM PO token session closed"))
          it.latch.countDown()
        }
        tokenWaiters.clear()
      }
      runtime.evaluateJavascript("pipepipeSabrDeleteSession(" + jsonString(sessionId) + ");", null, null)
    }

    private fun makeBotguardServiceRequest(
      url: String,
      data: String,
      contentType: String = "application/json+protobuf",
      onSuccess: (String) -> Unit,
      onError: (Throwable) -> Unit,
    ) {
      Thread({
        try {
          val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept", "application/json")
            .header("Content-Type", contentType)
            .header("x-goog-api-key", LOCAL_DOM_GOOGLE_API_KEY)
            .header("x-user-agent", "grpc-web-javascript/0.1")
            .post(data.toByteArray().toRequestBody(contentType.toMediaType()))
            .build()
          httpClient.newCall(request).execute().use { response ->
            if (response.code != 200) {
              throw PipeSabrException("Local DOM BotGuard request failed: ${response.code}")
            }
            onSuccess(response.body?.string().orEmpty())
          }
        } catch (error: Throwable) {
          onError(error)
        }
      }, "SabrLocalDomPoTokenJnn").start()
    }

    private fun makeBotguardGetRequest(
      url: String,
      onSuccess: (String) -> Unit,
      onError: (Throwable) -> Unit,
    ) {
      Thread({
        try {
          val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept", "*/*")
            .get()
            .build()
          httpClient.newCall(request).execute().use { response ->
            if (response.code != 200) {
              throw PipeSabrException("Local DOM BotGuard GET failed: ${response.code}")
            }
            onSuccess(response.body?.string().orEmpty())
          }
        } catch (error: Throwable) {
          onError(error)
        }
      }, "SabrLocalDomPoTokenJnnGet").start()
    }

    private fun failInitialization(error: Throwable) {
      initialization.error.compareAndSet(null, error)
      initialization.latch.countDown()
      close()
    }

    private fun completeInitialization() {
      initialization.session.compareAndSet(null, this)
      initialization.latch.countDown()
    }

    private fun onTokenResult(identifier: String, poTokenU8: String) {
      val waiter = synchronized(tokenWaiters) { tokenWaiters.remove(identifier) } ?: return
      try {
        waiter.token.set(csvU8ToByteArray(poTokenU8))
      } catch (error: Throwable) {
        waiter.error.set(error)
      } finally {
        waiter.latch.countDown()
      }
    }

    private fun onTokenError(identifier: String, error: Throwable) {
      val waiter = synchronized(tokenWaiters) { tokenWaiters.remove(identifier) } ?: return
      waiter.error.set(error)
      waiter.latch.countDown()
    }

    private fun downloadAndRunBotguard() {
      val challenge = bootstrap.challenge
      val inlineInterpreter = challenge.interpreterJavascript
      if (inlineInterpreter != null) {
        runBotguard(challenge, inlineInterpreter)
      } else {
        makeBotguardGetRequest(
          requireNotNull(challenge.interpreterUrl),
          onSuccess = { runBotguard(challenge, it) },
          onError = ::failInitialization,
        )
      }
    }

    private fun runBotguard(challenge: SabrAttChallengeData, interpreterJavascript: String) {
      runtime.evaluateJavascript(
        "pipepipeSabrRunBotguard(" + jsonString(sessionId) + ", " +
          jsonString(bootstrap.eventId) + ", " +
          buildSabrAttChallengeData(challenge, interpreterJavascript) + ");",
        null,
      ) { error -> failInitialization(error) }
    }

    private fun onRunBotguardResult(botguardResponse: String) {
      val body = buildJsonArray {
        add(JsonPrimitive(REQUEST_KEY))
        add(JsonPrimitive(botguardResponse))
      }.toString()
      makeBotguardServiceRequest(
        "https://jnn-pa.googleapis.com/\$rpc/google.internal.waa.v1.Waa/GenerateIT",
        body,
        onSuccess = { responseBody ->
          try {
            val (integrityToken, expiresSeconds) = parseSabrIntegrityTokenData(responseBody)
            expiresAtMs = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expiresSeconds)
            runtime.evaluateJavascript(
              "pipepipeSabrCreateMinter(" + jsonString(sessionId) + ", " +
                integrityToken + ");",
              null,
            ) { error -> failInitialization(error) }
          } catch (error: Throwable) {
            failInitialization(error)
          }
        },
        onError = ::failInitialization,
      )
    }

    private inner class Callbacks : SharedWebViewRuntime.SabrLocalDomCallbacks {
      override fun onJsInitializationError(error: String) {
        failInitialization(PipeSabrException(error))
      }

      override fun onRunBotguardResult(botguardResponse: String) {
        this@PersistentMintSession.onRunBotguardResult(botguardResponse)
      }

      override fun onMinterReady() {
        completeInitialization()
      }

      override fun onObtainPoTokenResult(identifier: String, poTokenU8: String) {
        onTokenResult(identifier, poTokenU8)
      }

      override fun onObtainPoTokenError(identifier: String, error: String) {
        onTokenError(identifier, PipeSabrException(error))
      }
    }

    private class TokenWaiter {
      val latch = CountDownLatch(1)
      val token = AtomicReference<ByteArray?>()
      val error = AtomicReference<Throwable?>()
    }

    private class InitWaiter {
      val latch = CountDownLatch(1)
      val session = AtomicReference<PersistentMintSession?>()
      val error = AtomicReference<Throwable?>()
    }

    companion object {
      private const val ASSET = "youtube/sabr_po_token.js"
      private const val TOKEN_TIMEOUT_MS = 30_000L
      private const val INIT_TIMEOUT_MS = 60_000L
      private const val EXPIRY_MARGIN_MS = 60_000L
      private const val REQUEST_KEY = "O43z0dpjhgX20SCx4KAo"

      @Throws(PipeSabrException::class)
      fun create(
        context: Context,
        runtime: SharedWebViewRuntime,
        httpClient: OkHttpClient,
        bootstrap: YoutubePageAttestationBootstrap,
      ): PersistentMintSession {
        val initialization = InitWaiter()
        val session = PersistentMintSession(context, runtime, httpClient, bootstrap, initialization)
        session.loadScriptAndInitialize()
        try {
          if (!initialization.latch.await(INIT_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
            session.close()
            throw PipeSabrException("Local DOM PO token initialization timed out")
          }
        } catch (error: InterruptedException) {
          Thread.currentThread().interrupt()
          session.close()
          throw PipeSabrException("Local DOM PO token initialization interrupted", error)
        }
        initialization.error.get()?.let {
          throw PipeSabrException("Local DOM PO token initialization failed: ${it.message}", it)
        }
        return initialization.session.get()
          ?: throw PipeSabrException("Local DOM PO token initialization returned no result")
      }
    }
  }

  companion object {
    private const val TAG = "BiliMT:YtPipePoToken"
    private const val MAX_TRACKED_TOKENS = 64
    // WebView UA 是移动端；app=desktop 保住 WEB 首页与其 WEB attestation（PipePipe 同款）。
    private const val YOUTUBE_HOME = "https://www.youtube.com/?app=desktop&persist_app=1"
    private const val ANONYMOUS_COOKIE = "PREF=hl=en&gl=US&app=desktop"
    private const val LOCAL_DOM_GOOGLE_API_KEY = "AIzaSyDyT5W0Jh49F30Pqqtyfdf7pDLFKLJoAnw"
  }
}

private fun jsonString(value: String): String {
  return buildString(value.length + 2) {
    append('"')
    value.forEach { character ->
      when (character) {
        '\\' -> append("\\\\")
        '"' -> append("\\\"")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> append(character)
      }
    }
    append('"')
  }
}

private fun buildSabrAttChallengeData(
  challengeData: SabrAttChallengeData,
  interpreterJavascript: String,
): String {
  return buildJsonObject {
    put("interpreterJavascript", buildJsonObject {
      put("privateDoNotAccessOrElseSafeScriptWrappedValue", interpreterJavascript)
    })
    put("program", challengeData.program)
    put("globalName", challengeData.globalName)
  }.toString()
}

private fun parseSabrIntegrityTokenData(rawIntegrityTokenData: String): Pair<String, Long> {
  val json = Json { isLenient = true }
  val array = json.parseToJsonElement(rawIntegrityTokenData).jsonArray
  val token = array[0].jsonPrimitive.content
  val expiresSeconds = (array[1] as? JsonPrimitive)?.longOrNull
    ?: array[1].jsonPrimitive.contentOrNull?.toLongOrNull()
    ?: throw PipeSabrException("GenerateIT response has no expiration")
  return base64ToU8(token) to expiresSeconds
}

private fun stringToSabrU8(value: String): String = newUint8Array(value.toByteArray(Charsets.UTF_8))

private fun csvU8ToByteArray(value: String): ByteArray {
  if (value.isBlank()) return ByteArray(0)
  return value.split(",").map { it.trim().toUByte().toByte() }.toByteArray()
}

private fun base64ToU8(base64: String): String = newUint8Array(base64ToByteArray(base64))

private fun newUint8Array(contents: ByteArray): String =
  "new Uint8Array([" + contents.joinToString(separator = ",") { it.toUByte().toString() } + "])"

private fun base64ToByteArray(base64: String): ByteArray {
  var normalized = base64.replace('-', '+').replace('_', '/').replace('.', '=')
  val pad = (4 - normalized.length % 4) % 4
  if (pad > 0) normalized += "=".repeat(pad)
  return Base64.decode(normalized, Base64.DEFAULT)
}
