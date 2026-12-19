package com.kirin.mt.ui.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import com.kirin.mt.BiliTvApplication
import com.kirin.mt.R
import com.kirin.mt.core.youtube.YoutubeAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * App 内 YouTube 登录（PipePipe 同款形态）：
 * 1. WebView 用移动 Chrome UA 打开 youtube.com/signin，用户完成 Google 登录；
 * 2. 轮询 CookieManager，出现 LOGIN_INFO + SAPISID 家族 cookie 判登录成功；
 * 3. 在同一个 WebView 打开 watch 页，截 googlevideo/videoplayback 的 `pot` 参数；
 * 4. 保存 cookie + poToken 到 YoutubeAccountStore，后续 InnerTube 请求带登录态。
 *
 * 仅用于可选兜底；退出登录由设置页调用 clearYoutubeAccount 清 WebView cookie。
 */
class YoutubeLoginActivity : ComponentActivity() {
  private val logTag = "BiliMT:YoutubeLogin"
  // 与 PipePipe YouTubeLoginWebViewActivity 一致：旧版 Android 移动 Chrome UA，
  // 避免用常见 Pixel 7/Chrome126 模拟 UA 被 Google 登录页判为机器人（疑似表现为「密码错误」）。
  private val loginUserAgent =
    "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.120 Mobile Safari/537.36"
  private lateinit var webView: WebView
  private val mainHandler = Handler(Looper.getMainLooper())
  private var loggedIn = false
  private var finished = false
  private var latestCookies: String? = null
  private var poToken: String? = null

  private val finishTimeout = Runnable { finishAndSave() }

  private val pollLogin = object : Runnable {
    override fun run() {
      if (finished) return
      val cookies = runCatching {
        CookieManager.getInstance().getCookie("https://www.youtube.com")
      }.getOrNull()
      if (!loggedIn && cookies != null && YoutubeAuth.isAuthenticatedCookie(cookies)) {
        loggedIn = true
        latestCookies = cookies
        Log.i(logTag, "login cookie detected; saving cookies immediately, loading watch page for pot")
        Toast.makeText(this@YoutubeLoginActivity, R.string.youtube_login_fetching_token, Toast.LENGTH_SHORT).show()
        // 先立刻落盘登录 cookie：避免用户在截 pot 完成前返回导致登录态丢失。
        persistCookiesNow(cookies)
        // 登录成功后载入一个 watch 页：WebView 播放器会请求 googlevideo，顺带截 pot（PO token）。
        webView.loadUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        mainHandler.postDelayed(finishTimeout, 12_000L)
      }
      mainHandler.postDelayed(this, 1_000L)
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    webView = WebView(this).apply {
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
      )
      settings.javaScriptEnabled = true
      settings.domStorageEnabled = true
      settings.javaScriptCanOpenWindowsAutomatically = true
      @Suppress("DEPRECATION")
      settings.databaseEnabled = true
      settings.userAgentString = loginUserAgent
      settings.loadWithOverviewMode = true
      settings.useWideViewPort = true
      webChromeClient = WebChromeClient()
      webViewClient = object : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
          super.onPageStarted(view, url, favicon)
          Log.i(logTag, "pageStarted ${safeUrl(url)}")
        }

        override fun onPageFinished(view: WebView?, url: String?) {
          super.onPageFinished(view, url)
          Log.i(logTag, "pageFinished ${safeUrl(url)} loggedIn=$loggedIn")
        }

        override fun onReceivedError(
          view: WebView?,
          request: WebResourceRequest?,
          error: android.webkit.WebResourceError?,
        ) {
          super.onReceivedError(view, request, error)
          if (request?.isForMainFrame == true) {
            Log.w(logTag, "mainFrameError ${safeUrl(request.url?.toString())} code=${error?.errorCode}")
          }
        }

        override fun shouldInterceptRequest(
          view: WebView?,
          request: WebResourceRequest?,
        ): WebResourceResponse? {
          val url = request?.url?.toString().orEmpty()
          if (!finished && url.contains("googlevideo.com/videoplayback")) {
            val pot = runCatching { request?.url?.getQueryParameter("pot") }.getOrNull()
            if (!pot.isNullOrBlank()) {
              poToken = pot
              mainHandler.post { finishAndSave() }
            }
          }
          return super.shouldInterceptRequest(view, request)
        }
      }
    }

    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(webView, true)

    setContentView(webView)
    webView.loadUrl("https://www.youtube.com/signin")
    mainHandler.postDelayed(pollLogin, 1_000L)

    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() {
        if (loggedIn && !finished) {
          // 已登录：返回也保存登录态并结束，而不是丢弃 cookie。
          finishAndSave()
        } else if (webView.canGoBack() && !loggedIn) {
          webView.goBack()
        } else {
          finish()
        }
      }
    })
  }

  /** 检测到登录立即保存 cookie（poToken 为空），后续截到 pot 再覆盖保存。 */
  private fun persistCookiesNow(cookies: String) {
    val appContainer = (application as BiliTvApplication).appContainer
    val token = poToken
    lifecycleScope.launch {
      appContainer.youtubeAccountStore.save(cookies, token)
      runCatching { CookieManager.getInstance().flush() }
      Log.i(logTag, "account cookie saved len=${cookies.length} poToken=${!token.isNullOrBlank()}")
    }
  }

  private fun currentAuthCookies(): String? {
    val freshCookies = runCatching {
      CookieManager.getInstance().getCookie("https://www.youtube.com")
    }.getOrNull()
    return freshCookies?.takeIf { YoutubeAuth.isAuthenticatedCookie(it) } ?: latestCookies
  }

  private fun finishAndSave() {
    if (finished) return
    val cookies = currentAuthCookies()
    if (cookies == null || !YoutubeAuth.isAuthenticatedCookie(cookies)) {
      finished = true
      Toast.makeText(this, R.string.youtube_login_failed, Toast.LENGTH_SHORT).show()
      finish()
      return
    }
    finished = true
    mainHandler.removeCallbacksAndMessages(null)
    val appContainer = (application as BiliTvApplication).appContainer
    val token = poToken
    val savedCookies = cookies
    lifecycleScope.launch {
      appContainer.youtubeAccountStore.save(savedCookies, token)
      runCatching { CookieManager.getInstance().flush() }
      Log.i(logTag, "account saved len=${savedCookies.length} poToken=${!token.isNullOrBlank()}")
      setResult(RESULT_OK)
      finish()
    }
  }

  override fun onDestroy() {
    mainHandler.removeCallbacksAndMessages(null)
    // 兜底：已检测登录但未走 finishAndSave（例如异常/系统收回），也要把 cookie 落盘。
    if (loggedIn && !finished) {
      val cookies = currentAuthCookies()
      if (YoutubeAuth.isAuthenticatedCookie(cookies)) {
        val appContainer = (application as? BiliTvApplication)?.appContainer
        val token = poToken
        if (appContainer != null) {
          CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { appContainer.youtubeAccountStore.save(cookies, token) }
          }
        }
      }
    }
    runCatching {
      if (this::webView.isInitialized) {
        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.destroy()
      }
    }
    super.onDestroy()
  }

  private fun safeUrl(url: String?): String {
    if (url.isNullOrBlank()) return "null"
    return runCatching {
      val uri = Uri.parse(url)
      "${uri.scheme}://${uri.host}${uri.path.orEmpty()}"
    }.getOrDefault("invalid")
  }

  companion object {
    fun start(context: Context) {
      val intent = Intent(context, YoutubeLoginActivity::class.java)
      if (context !is Activity) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }
}
