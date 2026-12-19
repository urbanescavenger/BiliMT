package com.kirin.mt.ui.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import com.kirin.mt.core.youtube.YoutubeConstants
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
      if (!loggedIn && YoutubeAuth.isAuthenticatedCookie(cookies)) {
        loggedIn = true
        latestCookies = cookies
        Toast.makeText(this@YoutubeLoginActivity, R.string.youtube_login_fetching_token, Toast.LENGTH_SHORT).show()
        // 登录成功后载入一个短视频页：WebView 播放器会请求 googlevideo，顺带截 pot（PO token）。
        webView.loadUrl("https://www.youtube.com/watch?v=09839DpTctU")
        mainHandler.postDelayed(finishTimeout, 20_000L)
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
      @Suppress("DEPRECATION")
      settings.databaseEnabled = true
      settings.userAgentString = YoutubeConstants.MobileUserAgent
      settings.loadWithOverviewMode = true
      settings.useWideViewPort = true
      webChromeClient = WebChromeClient()
      webViewClient = object : WebViewClient() {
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
        if (webView.canGoBack()) {
          webView.goBack()
        } else {
          finish()
        }
      }
    })
  }

  private fun finishAndSave() {
    if (finished) return
    val freshCookies = runCatching {
      CookieManager.getInstance().getCookie("https://www.youtube.com")
    }.getOrNull()
    val cookies = freshCookies?.takeIf { YoutubeAuth.isAuthenticatedCookie(it) } ?: latestCookies
    if (!YoutubeAuth.isAuthenticatedCookie(cookies)) {
      finished = true
      Toast.makeText(this, R.string.youtube_login_failed, Toast.LENGTH_SHORT).show()
      finish()
      return
    }
    finished = true
    mainHandler.removeCallbacksAndMessages(null)
    val appContainer = (application as BiliTvApplication).appContainer
    lifecycleScope.launch {
      appContainer.youtubeAccountStore.save(cookies, poToken)
      runCatching { CookieManager.getInstance().flush() }
      setResult(RESULT_OK)
      finish()
    }
  }

  override fun onDestroy() {
    mainHandler.removeCallbacksAndMessages(null)
    runCatching {
      if (this::webView.isInitialized) {
        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.destroy()
      }
    }
    super.onDestroy()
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
