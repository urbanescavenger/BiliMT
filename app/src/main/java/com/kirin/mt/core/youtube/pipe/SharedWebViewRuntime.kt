package com.kirin.mt.core.youtube.pipe

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * P11-382: Pipe 路径原版复刻（PipePipe `SharedWebViewRuntime`）。
 *
 * 一个进程级常驻无头 WebView：loadDataWithBaseURL 到 https://www.youtube.com/ 的本地文档
 * (blockNetworkLoads=true)，给本地 JS 服务（Local DOM BotGuard token minter + ejs n/sig
 * decoder）提供稳定的 JS 桥。所有公开入口由调用方串行化，本类只保证 ready/JS 求值本身线程安全。
 */
class SharedWebViewRuntime private constructor(context: Context) {
  interface SabrLocalDomCallbacks {
    fun onJsInitializationError(error: String)
    fun onRunBotguardResult(botguardResponse: String)
    fun onMinterReady()
    fun onObtainPoTokenResult(identifier: String, poTokenU8: String)
    fun onObtainPoTokenError(identifier: String, error: String)
  }

  private val appContext: Context = context.applicationContext
  private val mainHandler = Handler(Looper.getMainLooper())
  private val initLock = Any()
  private val sabrLocalDomCallbacks = ConcurrentHashMap<String, SabrLocalDomCallbacks>()

  private var initLatch: CountDownLatch? = null
  private var initError: AtomicReference<Throwable?>? = null
  private var activeInitializationAttempt: InitializationAttempt? = null
  private var nextInitializationAttemptId = 0L
  private var webView: WebView? = null
  @Volatile
  private var ready = false

  /** 与 PipePipe 相同的 JS 桥名（资产 sabr_po_token.js 里按此名取桥）。 */
  companion object {
    const val BRIDGE_NAME = "PipePipeWebViewBridge"
    private const val TAG = "BiliMT:YtPipeWebView"
    private const val DEFAULT_TIMEOUT_MS = 30_000L
    private const val READY_CALLBACK_ATTEMPT_TIMEOUT_MS = 5_000L
    private const val MAX_READY_CALLBACK_ATTEMPTS = 2
    private const val FALLBACK_USER_AGENT =
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/154.0.0.0 Safari/537.36"

    @Volatile
    private var userAgent: String? = null

    @Volatile
    private var instance: SharedWebViewRuntime? = null

    /**
     * WebView 引擎自身 UA，去掉 `wv` 标记并声明 mobile：BotGuard 会校验声明浏览器与运行引擎一致，
     * 且 TV 盒/平板的无 Mobile 标记 UA 会被 YouTube 当旧桌面 Chrome 重定向到 /supported_browsers
     * （无 attestation challenge）。
     */
    fun getUserAgent(context: Context): String {
      userAgent?.let { return it }
      val value = try {
        normalizeUserAgent(WebSettings.getDefaultUserAgent(context.applicationContext))
      } catch (throwable: Throwable) {
        Log.w(TAG, "Could not read the WebView user agent", throwable)
        FALLBACK_USER_AGENT
      }
      userAgent = value
      return value
    }

    internal fun normalizeUserAgent(webViewUserAgent: String): String {
      val value = webViewUserAgent.replace("; wv", "")
      if (value.contains(" Mobile ") || value.contains(" Mobile/")) return value
      val safari = value.lastIndexOf(" Safari/")
      if (safari < 0) return value
      return value.substring(0, safari) + " Mobile" + value.substring(safari)
    }

    fun get(context: Context): SharedWebViewRuntime {
      instance?.let { return it }
      synchronized(SharedWebViewRuntime::class.java) {
        instance?.let { return it }
        val created = SharedWebViewRuntime(context)
        instance = created
        return created
      }
    }

    @JvmStatic
    fun warmUp(context: Context) {
      get(context).warmUp()
    }
  }

  fun warmUp() {
    synchronized(initLock) {
      if (ready || initLatch != null) return
      startInitializationLocked()
    }
  }

  fun getInitializationFailure(): Throwable? {
    val error = synchronized(initLock) { initError }
    return error?.get()
  }

  fun resetFailedInitialization() {
    synchronized(initLock) {
      if (ready || initError?.get() == null) return
      initLatch = null
      initError = null
      activeInitializationAttempt = null
    }
  }

  fun ensureReady(timeoutMs: Long, operation: String) {
    val latch: CountDownLatch
    val error: AtomicReference<Throwable?>
    synchronized(initLock) {
      if (ready) return
      if (initLatch == null) startInitializationLocked()
      val l = initLatch
      val e = initError
      if (l == null || e == null) throw IllegalStateException("$operation did not start WebView initialization")
      latch = l
      error = e
    }
    if (Looper.myLooper() == Looper.getMainLooper()) {
      throw IllegalStateException("$operation cannot wait on the main thread")
    }
    if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
      throw IllegalStateException("$operation timed out waiting for WebView runtime")
    }
    error.get()?.let { throw IllegalStateException("$operation failed to initialize WebView runtime", it) }
  }

  fun evaluateJavascriptBlocking(script: String, timeoutMs: Long, operation: String): String? {
    ensureReady(timeoutMs, operation)
    if (Looper.myLooper() == Looper.getMainLooper()) {
      throw IllegalStateException("$operation cannot wait on the main thread")
    }
    val latch = CountDownLatch(1)
    val result = AtomicReference<String?>()
    val error = AtomicReference<Throwable?>()
    val posted = mainHandler.post {
      try {
        val view = webView ?: throw IllegalStateException("WebView runtime is not initialized")
        view.evaluateJavascript(script) { value ->
          result.set(value)
          latch.countDown()
        }
      } catch (throwable: Throwable) {
        error.set(throwable)
        latch.countDown()
      }
    }
    if (!posted) throw IllegalStateException("$operation could not post JavaScript evaluation")
    if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
      throw IllegalStateException("$operation timed out")
    }
    error.get()?.let { throw IllegalStateException("$operation failed", it) }
    return result.get()
  }

  fun evaluateJavascript(
    script: String,
    callback: ValueCallback<String>?,
    errorCallback: ValueCallback<Throwable>?,
  ): Boolean {
    try {
      ensureReady(DEFAULT_TIMEOUT_MS, "async JavaScript evaluation")
    } catch (throwable: Throwable) {
      errorCallback?.onReceiveValue(throwable)
      return false
    }
    return mainHandler.post {
      try {
        val view = webView ?: throw IllegalStateException("WebView runtime is not initialized")
        view.evaluateJavascript(script, callback)
      } catch (throwable: Throwable) {
        errorCallback?.onReceiveValue(throwable)
      }
    }
  }

  fun loadAsset(path: String): String {
    try {
      appContext.assets.open(path).use { input ->
        ByteArrayOutputStream().use { out ->
          val buffer = ByteArray(8192)
          while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            out.write(buffer, 0, read)
          }
          return out.toString("UTF-8")
        }
      }
    } catch (e: Exception) {
      throw IllegalStateException("Could not load asset $path", e)
    }
  }

  fun registerSabrLocalDomCallbacks(callbacks: SabrLocalDomCallbacks): String {
    val id = UUID.randomUUID().toString()
    sabrLocalDomCallbacks[id] = callbacks
    return id
  }

  fun unregisterSabrLocalDomCallbacks(id: String) {
    sabrLocalDomCallbacks.remove(id)
  }

  private fun startInitializationLocked() {
    val latch = CountDownLatch(1)
    val error = AtomicReference<Throwable?>()
    val attempt = InitializationAttempt(++nextInitializationAttemptId, 1, latch, error)
    initLatch = latch
    initError = error
    activeInitializationAttempt = attempt
    if (!mainHandler.post { createWebView(attempt) }) {
      val exception = IllegalStateException("Could not post WebView creation")
      activeInitializationAttempt = null
      error.set(exception)
      latch.countDown()
    }
  }

  @SuppressLint("SetJavaScriptEnabled")
  private fun createWebView(attempt: InitializationAttempt) {
    if (!isActiveInitializationAttempt(attempt)) return
    try {
      Log.i(TAG, "creating WebView attempt=${attempt.number} elapsedMs=${attempt.elapsedMs()}")
      val view = WebView(appContext)
      attempt.view = view
      Log.i(TAG, "created WebView attempt=${attempt.number} elapsedMs=${attempt.elapsedMs()}")
      if (!isActiveInitializationAttempt(attempt)) {
        destroyWebView(view)
        return
      }
      val settings = view.settings
      settings.javaScriptEnabled = true
      settings.domStorageEnabled = false
      settings.userAgentString = getUserAgent(appContext)
      settings.blockNetworkLoads = true
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        @Suppress("DEPRECATION")
        settings.safeBrowsingEnabled = false
      }
      view.addJavascriptInterface(Bridge(), BRIDGE_NAME)
      view.webChromeClient = object : WebChromeClient() {
        override fun onConsoleMessage(message: ConsoleMessage): Boolean {
          Log.d(TAG, "console ${message.messageLevel()} ${message.message()} @${message.sourceId()}:${message.lineNumber()}")
          return true
        }
      }
      view.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
          // 无头本地页偶发漏回调；就绪只认本地文档的桥调用。
          Log.i(TAG, "page finished url=$url attempt=${attempt.number} elapsedMs=${attempt.elapsedMs()}")
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
          super.onReceivedError(view, request, error)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && request.isForMainFrame) {
            retryOrFail(attempt, IllegalStateException("WebView runtime main frame error ${error.errorCode}: ${error.description}"))
          }
        }
      }
      view.loadDataWithBaseURL(
        "https://www.youtube.com/",
        runtimeDocument(attempt.id),
        "text/html",
        "UTF-8",
        null,
      )
      Log.i(TAG, "load dispatched attempt=${attempt.number} elapsedMs=${attempt.elapsedMs()}")
      mainHandler.postDelayed({
        retryOrFail(attempt, IllegalStateException("WebView runtime ready callback timed out after ${READY_CALLBACK_ATTEMPT_TIMEOUT_MS} ms"))
      }, READY_CALLBACK_ATTEMPT_TIMEOUT_MS)
    } catch (throwable: Throwable) {
      retryOrFail(attempt, throwable)
    }
  }

  private fun runtimeDocument(attemptId: Long): String =
    "<!doctype html><html><head><script>" +
      "PipePipeWebViewBridge.onRuntimeDocumentReady('$attemptId');" +
      "</script><title></title></head><body></body></html>"

  private fun completeInitialization(attempt: InitializationAttempt) {
    if (!attempt.completed.compareAndSet(false, true)) return
    val stale: Boolean
    synchronized(initLock) {
      stale = activeInitializationAttempt !== attempt || ready
      if (!stale) {
        webView = attempt.view
        ready = true
        activeInitializationAttempt = null
      }
    }
    if (stale) {
      destroyWebView(attempt.view)
      return
    }
    Log.i(TAG, "ready source=bridge attempt=${attempt.number} elapsedMs=${attempt.elapsedMs()} mainThread=${Looper.myLooper() == Looper.getMainLooper()}")
    attempt.latch.countDown()
  }

  private fun retryOrFail(attempt: InitializationAttempt, throwable: Throwable) {
    if (!attempt.completed.compareAndSet(false, true)) return
    if (!isActiveInitializationAttempt(attempt)) {
      destroyWebView(attempt.view)
      return
    }
    destroyWebView(attempt.view)
    if (attempt.number < MAX_READY_CALLBACK_ATTEMPTS) {
      val retry: InitializationAttempt
      synchronized(initLock) {
        if (activeInitializationAttempt !== attempt || ready) return
        retry = InitializationAttempt(++nextInitializationAttemptId, attempt.number + 1, attempt.latch, attempt.error)
        activeInitializationAttempt = retry
      }
      Log.w(TAG, "retrying WebView runtime ready callback after attempt ${attempt.number} elapsedMs=${attempt.elapsedMs()}", throwable)
      if (!mainHandler.post { createWebView(retry) }) {
        retryOrFail(retry, IllegalStateException("Could not post WebView retry"))
      }
      return
    }
    synchronized(initLock) {
      if (activeInitializationAttempt !== attempt || ready) return
      activeInitializationAttempt = null
      attempt.error.compareAndSet(null, throwable)
    }
    Log.e(TAG, "WebView runtime ready callback failed attempt=${attempt.number} elapsedMs=${attempt.elapsedMs()}", throwable)
    attempt.latch.countDown()
  }

  private fun isActiveInitializationAttempt(attempt: InitializationAttempt): Boolean {
    synchronized(initLock) {
      return activeInitializationAttempt === attempt && initLatch === attempt.latch &&
        initError === attempt.error && !ready
    }
  }

  private fun destroyWebView(view: WebView?) {
    if (view == null) return
    try {
      view.stopLoading()
      view.destroy()
    } catch (throwable: Throwable) {
      Log.w(TAG, "Could not destroy failed WebView initialization attempt", throwable)
    }
  }

  private class InitializationAttempt(
    val id: Long,
    val number: Int,
    val latch: CountDownLatch,
    val error: AtomicReference<Throwable?>,
  ) {
    val completed = AtomicBoolean(false)
    private val startedAtMs = SystemClock.elapsedRealtime()
    var view: WebView? = null

    fun elapsedMs(): Long = SystemClock.elapsedRealtime() - startedAtMs
  }

  private inner class Bridge {
    @JavascriptInterface
    fun onRuntimeDocumentReady(attemptId: String?) {
      mainHandler.post {
        val attempt = synchronized(initLock) {
          val current = activeInitializationAttempt
          if (current != null && current.id.toString() == attemptId) current else null
        } ?: return@post
        completeInitialization(attempt)
      }
    }

    @JavascriptInterface
    fun onSabrLocalDomJsInitializationError(sessionId: String?, error: String?) {
      sabrLocalDomCallbacks[sessionId]?.onJsInitializationError(error ?: "")
    }

    @JavascriptInterface
    fun onSabrLocalDomRunBotguardResult(sessionId: String?, botguardResponse: String?) {
      sabrLocalDomCallbacks[sessionId]?.onRunBotguardResult(botguardResponse ?: "")
    }

    @JavascriptInterface
    fun onSabrLocalDomMinterReady(sessionId: String?) {
      sabrLocalDomCallbacks[sessionId]?.onMinterReady()
    }

    @JavascriptInterface
    fun onSabrLocalDomObtainPoTokenResult(sessionId: String?, identifier: String?, poTokenU8: String?) {
      sabrLocalDomCallbacks[sessionId]?.onObtainPoTokenResult(identifier ?: "", poTokenU8 ?: "")
    }

    @JavascriptInterface
    fun onSabrLocalDomObtainPoTokenError(sessionId: String?, identifier: String?, error: String?) {
      sabrLocalDomCallbacks[sessionId]?.onObtainPoTokenError(identifier ?: "", error ?: "")
    }
  }
}
