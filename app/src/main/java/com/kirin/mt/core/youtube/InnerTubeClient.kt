package com.kirin.mt.core.youtube

import android.os.SystemClock
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * InnerTube 私有 API 的 HTTP 客户端。
 *
 * 发送 `POST https://www.youtube.com/youtubei/v1/{endpoint}?key={API_KEY}`，
 * 把 [YoutubeConstants] 里的 client context 注入 body，并带 guest 认证所需 headers。
 *
 * 协议来源：YouTube.js/FreeTube（见 [YoutubeConstants] 头注）。仅复用请求形态，独立实现。
 */
class InnerTubeClient(
  private val httpClient: OkHttpClient,
  /** 可选：WEB /player 走 WebView 原生网络栈(Chromium)时注入（对齐 FreeTubeAndroid 主 WebView）。 */
  private val jsExecutor: YoutubeJsExecutor? = null,
  /** 可选：真实浏览器会话 WebView（方案 A，对齐 FreeTubeAndroid 主 WebView）。/player 走它 + 用它的真实 visitorData/cookie。 */
  private val browserSession: YoutubeBrowserSession? = null,
  /** 可选：YouTube 登录态（cookie + SAPISIDHASH）。登录时所有 InnerTube 请求优先走已登录身份。 */
  private val accountStore: YoutubeAccountStore? = null,
) {
  private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
  }

  /** guest 会话的 visitorData，首次使用时生成并复用（对齐 youtubei.js 单会话）。 */
  private var visitorData: String? = null

  /** 从 sw.js_data 拉取的真实会话数据（visitorData + 当前 WEB client version）。 */
  private var realSessionData: RealSessionData? = null

  /** 保证 sw.js_data 只 fetch 一次（铸 token 与 /player 并发调用时用同一真实 visitorData）。 */
  private val sessionMutex = Mutex()

  /**
   * P11-391:会话数据拉取**失败**的冷却起点(elapsedRealtime;0=无冷却)。
   *
   * `realSessionData` 只在成功时被赋值,失败后每个 InnerTube 调用都会重新走一遍 `sw.js_data`
   * —— 真机 22:56 那 14 次就是 5 个频道 × 各自调用串出来的,每次都要等读超时(8~15s),
   * 首页「热门」因此长时间转圈。失败后冷却 60s 内直接走浏览器 visitor / 合成 visitorData。
   */
  @Volatile private var sessionFetchFailAtMs = 0L

  /**
   * 发送一个 InnerTube JSON 请求。
   *
   * @param endpoint 以 / 开头的 API path，如 "/search"、"/browse"。
   * @param payload  业务字段（query/browseId/params/continuation…），context 会自动注入。
   * @param client   客户端（WEB 默认；ANDROID 供 /player 回退用，guest 取流更宽容）。
   * @param poToken  可选 PO token；非空时注入 context.serviceIntegrityDimensions。
   * @return 响应根 JsonObject。
   */
  // P11-113 加 contextOverride;P11-115 加 cookie/visitorOverride——WEB-SABR 的 /player 用桌面
  // watch 页身份(桌面 ytcfg context + 页面 Set-Cookie + 页面 visitorData)全链配对,消除
  // 「桌面 body + 移动 cookie」混搭(r1947:服务端对我们混搭身份签发的 sabrUrl 缺 cpn/cver,
  // 对 FT 完整身份签发全;混搭身份签发降级 URL → 会话被 status=2 nag)。
  suspend fun postJson(
    endpoint: String,
    payload: JsonObject = buildJsonObject {},
    client: Client = Client.WEB,
    poToken: String? = null,
    viaWebView: Boolean = false,
    // P11-106:WEB-SABR 链用桌面 watch 页 ytcfg 的 INNERTUBE_CONTEXT 覆盖合成 context
    //(FreeTube buildSessionFromYtConfig 同款——会话身份与挑战来源同源)。null=默认。
    contextOverride: JsonObject? = null,
    // P11-115:桌面 watch 页 Set-Cookie / 页面 visitorData——/player 的 HTTP 身份与 body 同源。
    cookieOverride: String? = null,
    visitorOverride: String? = null,
    // P11-117:UA 覆盖。此前该链**没有 UA 入口**——UA 恒为 client.userAgent(WEB→MobileUserAgent),
    // 于是「桌面身份」只进了 body context,HTTP 层一直是移动(WebView 分支更由 settings.userAgentString
    // 决定)。WEB-SABR 链传桌面 UA 让四件套(body/visitor/cookie/UA)第一次同源。
    uaOverride: String? = null,
    // P11-342:visionOS 第二臂走 GAPIS base(对齐 NewPipe 与 postVisionOsPlayerReload;
    // RAK 实测 www.googleapis.com /player 匿名 200 给全阶梯直链)。默认 false 行为不变。
    useGapis: Boolean = false,
  ): JsonObject = withContext(Dispatchers.IO) {
    // P11-391:GAPIS 兜底成功过 ⇒ feed 类请求直接走 googleapis,不再先吃一次 sorry 302。
    if (!useGapis && endpoint in GapisFallbackEndpoints && YoutubeBotBlock.shouldPreferGapis()) {
      return@withContext postJson(
        endpoint = endpoint,
        payload = payload,
        client = client,
        poToken = poToken,
        viaWebView = viaWebView,
        contextOverride = contextOverride,
        cookieOverride = cookieOverride,
        visitorOverride = visitorOverride,
        uaOverride = uaOverride,
        useGapis = true,
      )
    }
    // 先拉真实 visitorData（WEB /player 用合成 visitorData 会被拦，见 ensureRealSessionData）。
    // 仅 /player 走 WebView 时强制浏览器会话引导；feed 的 /browse、/search 等走快路径，
    // 避免冷启动 WebView 引导吃掉 feed 4s 预算（真机 alpha.94 feed 全超时根因）。
    ensureRealSessionData(requireBrowserSession = viaWebView)
    val account = currentYoutubeAccount()
    // 已登录时：长 visitorData 优先（cookie 里若是 11 位短 VISITOR_INFO1_LIVE 不可用，回退 sw.js_data 真实 visitorData）。
    val accountVisitor = account?.let { it.visitorData ?: currentVisitorData() }
    val effectiveVisitor = when {
      account != null -> accountVisitor ?: currentVisitorData()
      visitorOverride != null -> visitorOverride
      else -> currentVisitorData()
    }
    val effectiveCookie = when {
      account != null -> YoutubeAuth.withVisitorCookie(account.cookie, effectiveVisitor)
      cookieOverride != null -> cookieOverride
      else -> currentSessionCookies()
    }
    val body = buildJsonObject {
      // 业务字段在前，context 在后（youtubei.js 的 ...payload 后接 context）
      payload.forEach { (key, value) -> put(key, value) }
      // PO token 必须放请求【顶层】serviceIntegrityDimensions（对齐 youtubei.js Innertube.ts
      // getInfo 的 extra_payload.serviceIntegrityDimensions），不是 context 里。
      // 放错位置 → token 不被应用 → WEB /player 仍 "The page needs to be reloaded"(alpha.27 实测)。
      if (!poToken.isNullOrBlank()) {
        put("serviceIntegrityDimensions", buildJsonObject { put("poToken", poToken) })
      }
      put(
        "context",
        contextOverride ?: buildContext(
          client = client,
          visitorDataOverride = if (contextOverride == null && account != null) effectiveVisitor else null,
        ),
      )
    }

    // 诊断:dump /player 请求体,确认 contentPoToken 真的在顶层 serviceIntegrityDimensions 里
    // (§6.7 row 26 真机 adaptive=0 定位:排除「token 没注入请求」分支)。
    // P11-117:/att/get 也进这道门——它是「挑战获取」链,此前零日志,是 13 轮的盲区之一;
    // 并新增 ua=:判「桌面 UA 是否真上线」的唯一证据(此前从没有 UA 入口)。
    if (endpoint == "/player" || endpoint == "/att/get") {
      val sid = body["serviceIntegrityDimensions"]?.jsonObject
      val sidToken = sid?.stringOrNull("poToken")
      val ctxClient = body["context"]?.jsonObject?.obj("client")
      Log.i(
        Tag,
        "postJson $endpoint client=$client viaWebView=$viaWebView " +
          "account=${if (account != null) "logged" else "anon"} " +
          "poTokenArg=${if (poToken.isNullOrBlank()) "null" else "${poToken.length}B"} " +
          "bodySID=${if (sid == null) "ABSENT" else "present"} " +
          "bodySIDToken=${if (sidToken.isNullOrBlank()) "EMPTY" else "${sidToken.length}B"} " +
          "cookieV1L=${currentVisitorData().take(24)} " +
          "cookieOv=${if (cookieOverride != null) "${cookieOverride.length}B" else "null"} " +
          "ctxOs=${ctxClient?.stringOrNull("osName")}/${ctxClient?.stringOrNull("osVersion")} " +
          "ctxBrowser=${ctxClient?.stringOrNull("browserName")}/${ctxClient?.stringOrNull("browserVersion")} " +
          "ctxMem=${ctxClient?.stringOrNull("memoryTotalKbytes")} " +
          "ua=${(uaOverride ?: client.userAgent).take(32)} " +
          "bodyLen=${body.toString().length}B"
      )
    }

    val base = if (useGapis) YoutubeConstants.InnerTubeGapisBase else YoutubeConstants.InnerTubeBase
    val url = "$base/${YoutubeConstants.ApiVersion}$endpoint" +
      "?key=${YoutubeConstants.ApiKey}&prettyPrint=false&alt=json"

    // 已登录账号：补 SAPISIDHASH 授权头（对齐 PipePipe/yt-dlp 的已登录请求形态）。
    val accountAuth = account?.let { YoutubeAuth.authorizationHeader(it.cookie) }.orEmpty()
    val hasAccountAuth = account != null && accountAuth.isNotEmpty()

    // WEB/WEB_EMBEDDED /player 走 WebView 原生网络栈(Chromium)，对齐 FreeTubeAndroid 主 WebView。
    // OkHttp 直连被拦("The page needs to be reloaded")、FreeTubeAndroid 能过的根因是请求没走
    // 真实浏览器网络栈。ANDROID 客户端保持 OkHttp 直连(作为回退)。
    // 方案 A：优先走真实浏览器会话 WebView（真实页上下文 + 真实 cookie/TLS），否则回退 jsExecutor 壳。
    if (viaWebView && (client == Client.WEB || client == Client.WEB_EMBEDDED || client == Client.TVHTML5)) {
      val webViewHeaders = buildWebViewHeaders(
        client = client,
        cookieOverride = cookieOverride,
        visitorOverride = visitorOverride,
        uaOverride = uaOverride,
        // 已登录时把账号 Cookie（已配对当前长 visitorData）与 Authorization 一并交给 WebView 请求。
        // WebView 的 fetch 不能带 Cookie 头，由 fetchViaWebView 写进 CookieManager 原生 cookie store。
        accountCookie = if (account != null) effectiveCookie else null,
        accountVisitor = if (account != null) effectiveVisitor else null,
        authorization = if (hasAccountAuth) accountAuth else null,
      )
      val text = if (browserSession != null) {
        browserSession.fetchViaWebView(url, "POST", webViewHeaders, body.toString(), syncCookies = account != null)
      } else {
        jsExecutor?.fetchViaWebView(url, "POST", webViewHeaders, body.toString())
          ?: throw YoutubeApiException(0, "", "InnerTube $endpoint: no WebView available for viaWebView")
      }
      return@withContext runCatching { json.parseToJsonElement(text).jsonObject }
        .getOrElse { throw YoutubeApiException(0, text, "InnerTube $endpoint returned invalid JSON") }
    }

    val requestBuilder = Request.Builder()
      .url(url)
      .post(body.toString().toRequestBody(JsonMediaType))
      .header("Content-Type", "application/json")
      .header("User-Agent", uaOverride ?: client.userAgent)
      .header("Referer", YoutubeConstants.Referer)
      .header("X-Goog-Visitor-Id", effectiveVisitor)
      // PO token 生效前提：请求必须带与 visitorData 配对的 VISITOR_INFO1_LIVE cookie
      // （对齐 youtubei.js Session，cookie 值 == visitorData proto）。只有 visitorData、无配对
      // cookie → YouTube 无法把 token 绑定到真实会话 → adaptive URL 被剥空（§6.7 row 31）。
      .header("Cookie", effectiveCookie)
    if (hasAccountAuth) {
      requestBuilder.header("Authorization", accountAuth)
      // GAPIS(googleapis.com) 带 X-Origin 会直接返回 HTTP 400(2026-12-19 TK 实测:
      // xorigin -> 400、不带 -> 200;仅 www.youtube.com base 才加 X-Origin)。
      if (!useGapis) {
        requestBuilder.header("X-Origin", YoutubeConstants.Referer)
      }
    }
    val loggedInFlag = if (account != null) "true" else "false"
    when (client) {
      Client.WEB, Client.WEB_EMBEDDED -> requestBuilder
        .header("X-Youtube-Client-Version", if (client == Client.WEB) currentClientVersion() else YoutubeConstants.WebEmbeddedClientVersion)
        .header("X-Youtube-Client-Name", if (client == Client.WEB) YoutubeConstants.ClientNameId else YoutubeConstants.WebEmbeddedClientNameId)
        .header("Origin", YoutubeConstants.Referer)
        .header("Accept", "*/*")
        .header("Accept-Language", "*")
        // 对齐 FreeTubeAndroid shouldInterceptRequest 对 youtubei/ 注入的浏览器指纹头
        // (§6.8.1)。缺这些 WEB /player 更易被判"非真浏览器" → "The page needs to be reloaded"。
        .header("Sec-Fetch-Site", "same-origin")
        .header("Sec-Fetch-Mode", "cors")
        .header("X-Youtube-Bootstrap-Logged-In", loggedInFlag)
      Client.TVHTML5 -> requestBuilder
        .header("X-Youtube-Client-Version", YoutubeConstants.TvHtml5ClientVersion)
        .header("X-Youtube-Client-Name", YoutubeConstants.TvHtml5ClientNameId)
        .header("Origin", YoutubeConstants.Referer)
        .header("Accept", "*/*")
        .header("Accept-Language", "*")
        .header("Sec-Fetch-Site", "same-origin")
        .header("Sec-Fetch-Mode", "cors")
        .header("X-Youtube-Bootstrap-Logged-In", loggedInFlag)
      Client.ANDROID -> requestBuilder
        .header("X-Goog-API-Format-Version", YoutubeConstants.AndroidGoogApiFormatVersion)
        .header("X-Youtube-Client-Version", YoutubeConstants.AndroidClientVersion)
        .header("X-Youtube-Client-Name", "30")
      Client.VISION_OS -> requestBuilder
        .header("X-Youtube-Client-Version", "1.02")
        .header("X-Youtube-Client-Name", "95")
      Client.MWEB -> requestBuilder
        .header("X-Youtube-Client-Version", currentClientVersion())
        .header("X-Youtube-Client-Name", YoutubeConstants.MwebClientNameId)
        .header("DNT", "1")
    }

    httpClient.newCall(requestBuilder.build()).execute().use { response ->
      val text = response.body?.string().orEmpty()
      // P11-391:出口 IP 被 Google 风控时,InnerTube 请求会被 302 到 google.com/sorry(或直接 429)。
      // 记账并抛可读异常,让首页/热门/搜索能提示「换节点」而不是干等或显示空。
      val finalUrl = response.request.url.toString()
      if (YoutubeBotBlock.isSorryResponse(finalUrl, response.code)) {
        YoutubeBotBlock.note(finalUrl, response.code)
        // P11-391:GAPIS 兜底。sorry 是打在 `www.youtube.com` 这个前端上的;同一份请求改打
        // `www.googleapis.com/youtubei`(visionOS /player 已在用的 host)在本机实测**返回完全一致的
        // 内容**(topic 热门 /browse:两边都是 51 个 gridVideoRenderer; /search:两边都正常出结果)。
        // 只对 feed 类端点兜底 —— /player 有自己的 visionOS 重载链,不乱接管。
        if (!useGapis && endpoint in GapisFallbackEndpoints) {
          Log.w(
            Tag,
            "sorry on $endpoint → retry via GAPIS (www.googleapis.com) once",
          )
          return@withContext postJson(
            endpoint = endpoint,
            payload = payload,
            client = client,
            poToken = poToken,
            viaWebView = viaWebView,
            contextOverride = contextOverride,
            cookieOverride = cookieOverride,
            visitorOverride = visitorOverride,
            uaOverride = uaOverride,
            useGapis = true,
          )
        }
        throw YoutubeApiException(
          statusCode = response.code,
          responseBody = text.take(200),
          message = "InnerTube $endpoint: blocked by google sorry page (exit ip flagged)",
        )
      }
      if (!response.isSuccessful) {
        throw YoutubeApiException(
          statusCode = response.code,
          responseBody = text,
          message = "InnerTube $endpoint failed with status ${response.code}",
        )
      }
      // P11-391:这一笔真的通过了 ⇒ 风控标记立刻作废(风控是 IP 级、会随节点/时间解除),
      // 免得「10 分钟 TTL 内失败都报换节点」把普通失败也说成风控。
      YoutubeBotBlock.clear()
      if (useGapis && endpoint in GapisFallbackEndpoints) YoutubeBotBlock.noteGapisFallbackOk()
      runCatching { json.parseToJsonElement(text).jsonObject }
        .getOrElse { throw YoutubeApiException(response.code, text, "InnerTube $endpoint returned invalid JSON") }
    }
  }

  /**
   * Phase 2 取证:用 visionOS native client 重打 /player,**原样回传 reloadToken** 进
   * `playbackContext.reloadPlaybackContext.reloadPlaybackParams.token`,换新
   * `serverAbrStreamingUrl + videoPlaybackUstreamerConfig`(RELOAD 官方处理,对齐 FreeTube 消费方)。
   *
   * 走 GAPIS base + visionOS client(对齐 NewPipe getVisionOsPlayerResponse);body 镜像 NewPipe
   * `prepareJsonBuilder`+`addVideoIdCpnAndOkChecks`,外加 reloadPlaybackContext;**无** contentPlaybackContext、
   * 无 PO token(visionOS native 客户端不带)。OkHttp 直连(不走 WebView)。
   *
   * @return 响应根 JsonObject(调用方用 parseSabrData 读 serverAbrStreamingUrl/ustreamerConfig)。
   */
  suspend fun postVisionOsPlayerReload(videoId: String, reloadToken: String): JsonObject = withContext(Dispatchers.IO) {
    ensureRealSessionData(requireBrowserSession = true)
    val account = currentYoutubeAccount()
    val accountVisitor = account?.let { it.visitorData ?: currentVisitorData() }
    val cpn = randomCpn16()
    val body = buildJsonObject {
      put("videoId", videoId)
      put("cpn", cpn)
      put("contentCheckOk", true)
      put("racyCheckOk", true)
      put(
        "playbackContext",
        buildJsonObject {
          put(
            "reloadPlaybackContext",
            buildJsonObject {
              put(
                "reloadPlaybackParams",
                buildJsonObject { put("token", reloadToken) },
              )
            },
          )
        },
      )
      put("context", buildContext(client = Client.VISION_OS, visitorDataOverride = accountVisitor))
    }
    Log.i(
      Tag,
      "postVisionOsPlayerReload videoId=$videoId reloadTokenLen=${reloadToken.length} cpn=$cpn bodyLen=${body.toString().length}B"
    )
    val url = "${YoutubeConstants.InnerTubeGapisBase}/${YoutubeConstants.ApiVersion}/player" +
      "?key=${YoutubeConstants.ApiKey}&prettyPrint=false&alt=json&id=$videoId"
    val requestBuilder = Request.Builder()
      .url(url)
      .post(body.toString().toRequestBody(JsonMediaType))
      .header("Content-Type", "application/json")
      .header("User-Agent", Client.VISION_OS.userAgent)
      .header("X-Goog-Visitor-Id", accountVisitor ?: currentVisitorData())
    if (account != null) {
      requestBuilder.header(
        "Cookie",
        YoutubeAuth.withVisitorCookie(account.cookie, accountVisitor ?: currentVisitorData()),
      )
      // GAPIS base 不能带 X-Origin(TK 实测 HTTP 400),只带 Authorization。
      YoutubeAuth.authorizationHeader(account.cookie)?.let {
        requestBuilder.header("Authorization", it)
      }
    }
    val request = requestBuilder.build()
    httpClient.newCall(request).execute().use { response ->
      val text = response.body?.string().orEmpty()
      if (!response.isSuccessful) {
        throw YoutubeApiException(
          statusCode = response.code,
          responseBody = text,
          message = "visionOS player reload failed with status ${response.code}",
        )
      }
      runCatching { json.parseToJsonElement(text).jsonObject }
        .getOrElse { throw YoutubeApiException(response.code, text, "visionOS player reload returned invalid JSON") }
    }
  }

  /**
   * alpha.87:RELOAD 重载闭环——用 **WEB client + PoTokenWebView 铸的 WEB poToken** 重打 /player,
   * 把服务端 [RELOAD_PLAYER_RESPONSE] 下发的 [reloadToken] 原样回传进
   * `playbackContext.reloadPlaybackContext.reloadPlaybackParams.token`,换 attested
   * serverAbrStreamingUrl + videoPlaybackUstreamerConfig。
   *
   * 区别于 [postVisionOsPlayerReload](visionOS 无 attestation,对受保护视频返回空 sabrUrl/ustreamerConfig):
   * WEB client 走 [viaWebView] 原生浏览器网络栈 + 带 WEB poToken(`serviceIntegrityDimensions`),
   * YouTube 认它是真浏览器会话 → 下发 attested SABR 数据。
   *
   * WEB-reload 的 sabrUrl/ustreamerConfig **绑 WEB client** → 回传给 SABR 的 session 须用
   * [sabrClientInfo](WEB ClientInfo, clientName=1)+ [Client.WEB] 的 UA + 该 WEB poToken
   * (注入 StreamerContext.field2),否则 visionOS/WEB 错配 → 再 RELOAD(alpha.80 旧疾)。
   *
   * **已知风险(用户已接受,待真机日志验证)**:WEB /player 回的 sabrUrl 可能带 `n` 参数 →
   * SABR 端点 HTTP 403(alpha.85/86 旧疾;我们的 n-decrypt 已被 plasma WASM 废掉)。
   * 带 reloadToken 的重打**可能**返回 n-free sabrUrl,但不确定——若 403,SabrClient 会打
   * `fetch rn=$rn HTTP 403` 日志,据此再定方向(n-decrypt 或转 DASH 回退)。
   *
   * @param videoId      目标视频。
   * @param reloadToken  RELOAD_PLAYER_RESPONSE part 46 dump 解出的服务端 reload 凭证。
   * @param webPoToken   PoTokenWebView 铸的 WEB streamingDataPoToken(非空;空则不应调本方法)。
   * @return /player 响应根 JsonObject。
   */
  suspend fun postWebPlayerReload(
    videoId: String,
    reloadToken: String,
    webPoToken: String,
  ): JsonObject {
    ensureRealSessionData(requireBrowserSession = true)
    val cpn = randomCpn16()
    val payload = buildJsonObject {
      put("videoId", videoId)
      put("cpn", cpn)
      put("contentCheckOk", true)
      put("racyCheckOk", true)
      // RELOAD 官方处理:把服务端 reloadToken 回传进 reloadPlaybackContext.reloadPlaybackParams.token
      // (对齐 FreeTube 消费方;proto reload_player_response.proto:ReloadPlaybackParams.token=field1)。
      put("playbackContext", buildJsonObject {
        put("reloadPlaybackContext", buildJsonObject {
          put("reloadPlaybackParams", buildJsonObject { put("token", reloadToken) })
        })
      })
    }
    Log.i(
      Tag,
      "postWebPlayerReload videoId=$videoId reloadTokenLen=${reloadToken.length} webPoTokenLen=${webPoToken.length} cpn=$cpn"
    )
    // 复用 postJson 的 WEB viaWebView + 顶层 serviceIntegrityDimensions.poToken + WEB headers +
    // visitor/cookie 全套逻辑(见 postJson L79-145)。endpoint 用标准 InnerTubeBase(/player,
    // 非 GAPIS——visionOS reload 用 GAPIS 是 visionOS 专用,WEB /player 走标准 base)。
    return postJson("/player", payload, client = Client.WEB, poToken = webPoToken, viaWebView = true)
  }

  /** 16 字节随机 → base64url 无 padding(对齐 youtubei.js 16 位 cpn / SabrClient.randomCpn)。 */
  private fun randomCpn16(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
  }

  /**
   * 普通 GET,返回 body 字符串。供非 InnerTube 的轻量抓取复用共享连接池
   * (如频道 RSS `/feeds/videos.xml`)。非 2xx 抛 [YoutubeApiException]。
   */
  suspend fun getText(url: String): String = withContext(Dispatchers.IO) {
    val request = Request.Builder()
      .url(url)
      .header("User-Agent", YoutubeConstants.MobileUserAgent)
      .header("Referer", YoutubeConstants.Referer)
      .build()
    httpClient.newCall(request).execute().use { response ->
      val text = response.body?.string().orEmpty()
      if (!response.isSuccessful) {
        throw YoutubeApiException(
          statusCode = response.code,
          responseBody = text,
          message = "GET $url failed with status ${response.code}",
        )
      }
      text
    }
  }

  /**
   * 拉取 BotGuard challenge（对齐 FreeTube botGuardScript.js）：
   * `POST /youtubei/v1/att/get`（ENGAGEMENT_TYPE_UNBOUND），从 `challengeData.bgChallenge`
   * 取 program/globalName/interpreterUrl，再单独 GET interpreter JS。
   *
   * 对齐后 VM 才会把 minter 填进 `webPoSignalOutput`（jnn Create 的 program 不产生 minter，
   * 真机曾报 `BgError: PMD:Undefined`）。
   *
   * 必须用 WEB context：实测(alpha.22)ANDROID context 的 /att/get 不返回 bgChallenge
   * （FreeTube 的 botGuardScript.js 也硬编码 X-Youtube-Client-Name:'1'，att/get 是 WEB 客户端的
   * challenge 通道）。故 PO token 只能铸成 WEB 绑定的；能否用于播放取决于 /player 用 WEB 还是 ANDROID。
   */
  suspend fun fetchBotGuardChallenge(): BotGuardChallenge? = withContext(Dispatchers.IO) {
    // 先拉真实 visitorData，保证铸 token 与 /player 用同一真实 visitorData（token 绑定前提）。
    ensureRealSessionData(requireBrowserSession = true)
    val ctx = buildContext(Client.WEB)
    val ctxClient = ctx.obj("client")
    Log.i(
      Tag,
      "challenge context: os=${ctxClient?.stringOrNull("osName")}/${ctxClient?.stringOrNull("osVersion")} " +
        "browser=${ctxClient?.stringOrNull("browserName")}/${ctxClient?.stringOrNull("browserVersion")} " +
        "device=${ctxClient?.stringOrNull("deviceMake")}/${ctxClient?.stringOrNull("deviceModel")} " +
        "mem=${ctxClient?.stringOrNull("memoryTotalKbytes")} tz=${ctxClient?.stringOrNull("timeZone")}"
    )
    val body = buildJsonObject {
      put("engagementType", "ENGAGEMENT_TYPE_UNBOUND")
      put("context", ctx)
    }
    val url = "${YoutubeConstants.InnerTubeBase}/${YoutubeConstants.ApiVersion}/att/get?prettyPrint=false&alt=json"
    val request = Request.Builder()
      .url(url)
      .post(body.toString().toRequestBody(JsonMediaType))
      .header("Accept", "*/*")
      .header("Content-Type", "application/json")
      .header("X-Goog-Visitor-Id", currentVisitorData())
      .header("X-Youtube-Client-Version", currentClientVersion())
      .header("X-Youtube-Client-Name", YoutubeConstants.ClientNameId)
      .header("User-Agent", YoutubeConstants.MobileUserAgent)
      .header("Referer", YoutubeConstants.Referer)
      .header("Cookie", currentSessionCookies())
      .build()
    val text = runCatching {
      httpClient.newCall(request).execute().use { resp ->
        // P11-391:被 Google 风控时该请求会被 302 到 google.com/sorry —— 明确记账,别只表现为超时/空响应。
        val finalUrl = resp.request.url.toString()
        if (YoutubeBotBlock.isSorryResponse(finalUrl, resp.code)) {
          YoutubeBotBlock.note(finalUrl, resp.code)
          ""
        } else if (resp.isSuccessful) {
          resp.body?.string().orEmpty()
        } else {
          ""
        }
      }
    }.getOrNull()
    if (text.isNullOrBlank()) {
      Log.w(Tag, "att/get challenge fetch failed/blank")
      return@withContext null
    }
    val bg = runCatching {
      json.parseToJsonElement(text).jsonObject.obj("bgChallenge")
    }.getOrNull()
    if (bg == null) {
      Log.w(Tag, "att/get response missing bgChallenge: ${text.take(300)}")
      return@withContext null
    }
    val program = bg.stringOrNull("program")
    val globalName = bg.stringOrNull("globalName")
    val interpreterUrl = bg.obj("interpreterUrl")?.stringOrNull("privateDoNotAccessOrElseTrustedResourceUrlWrappedValue")
      ?: bg.stringOrNull("interpreterUrl")
    if (program.isNullOrBlank() || globalName.isNullOrBlank() || interpreterUrl.isNullOrBlank()) {
      Log.w(Tag, "att/get challenge missing fields: program=${program?.length} global=$globalName url=$interpreterUrl")
      return@withContext null
    }
    val resolvedUrl = if (interpreterUrl.startsWith("//")) "https:$interpreterUrl" else interpreterUrl
    val interpreter = getText(resolvedUrl)
    if (interpreter.isNullOrBlank()) {
      Log.w(Tag, "att/get interpreter fetch failed/blank: $resolvedUrl")
      return@withContext null
    }
    BotGuardChallenge(interpreter, program, globalName)
  }

  private fun JsonObject.obj(name: String): JsonObject? = this[name]?.jsonObject

  private fun JsonObject.stringOrNull(name: String): String? = this[name]?.jsonPrimitive?.contentOrNull

  /** 从 JSPB device_info 数组按索引取字符串（越界/非字符串返回 null）。 */
  private fun JsonArray?.str(i: Int): String? = this?.getOrNull(i)?.jsonPrimitive?.contentOrNull

  /** InnerTube 客户端类型。 */
  enum class Client {
    WEB,
    WEB_EMBEDDED,
    ANDROID,
    TVHTML5,
    // Phase 2 取证:visionOS native 客户端(NewPipe SABR getInfo 用的 client,对齐 ofVisionOsClient)。
    VISION_OS,
    // P11-377: PipePipe 登录态默认 client(MWEB) —— X-YouTube-Client-Name=2 + iPad Safari UA。
    MWEB;

    val userAgent: String
      get() = when (this) {
        // WEB/WEB_EMBEDDED 用移动 Chrome UA(对齐 FreeTubeAndroid,§6.7 row 37)。
        WEB, WEB_EMBEDDED -> YoutubeConstants.MobileUserAgent
        ANDROID -> YoutubeConstants.AndroidUserAgent
        // TVHTML5 用 Cobalt TV UA(对齐 YouTube 官方 TV 端,试验)。
        TVHTML5 -> YoutubeConstants.TvHtml5UserAgent
        // visionOS native UA(对齐 NewPipe getVisionOsUserAgent())。
        VISION_OS -> "com.google.visionos.youtube/1.02(RealityDevice14,1; U; CPU visionOS 25_6_0 like Mac OS X; ${YoutubeContentLocale.gl})"
        MWEB -> YoutubeConstants.MwebUserAgent
      }
  }

  private fun buildContext(client: Client = Client.WEB, visitorDataOverride: String? = null): JsonObject {
    return buildJsonObject {
      put(
        "client",
        buildJsonObject {
          when (client) {
            Client.WEB, Client.WEB_EMBEDDED -> {
              put("clientName", if (client == Client.WEB) YoutubeConstants.ClientName else YoutubeConstants.WebEmbeddedClientName)
              put("clientVersion", if (client == Client.WEB) currentClientVersion() else YoutubeConstants.WebEmbeddedClientVersion)
              put("hl", YoutubeContentLocale.hl)
              put("gl", YoutubeContentLocale.gl)
              // 对齐 youtubei.js 的 WEB context(反爬关键字段)。缺这些 WEB /player 会被判
              // "非真浏览器" → "The page needs to be reloaded"(playerErrorMessageRenderer)。
              put("platform", YoutubeConstants.WebPlatform)
              put("clientFormFactor", YoutubeConstants.WebClientFormFactor)
              put("userInterfaceTheme", YoutubeConstants.WebUserInterfaceTheme)
              put("originalUrl", YoutubeConstants.WebOriginalUrl)
              put("userAgent", YoutubeConstants.MobileUserAgent)
              put("screenWidthPoints", 1920)
              put("screenHeightPoints", 1080)
              put("screenPixelDensity", 1)
              put("screenDensityFloat", 1)
              put("utcOffsetMinutes", 0)
              put("timeZone", realSessionData?.timeZone ?: "Asia/Shanghai")
              put("clientScreen", "WATCH")
              // 浏览器指纹字段（对齐 youtubei.js #buildContext，challenge context 关键）。
              // 缺这些 BotGuard VM 产出的 token 被判无效 → adaptive URL 被剥（§6.7 row 29）。
              realSessionData?.osName?.let { put("osName", it) }
              realSessionData?.osVersion?.let { put("osVersion", it) }
              realSessionData?.browserName?.let { put("browserName", it) }
              realSessionData?.browserVersion?.let { put("browserVersion", it) }
              realSessionData?.deviceMake?.let { put("deviceMake", it) }
              realSessionData?.deviceModel?.let { put("deviceModel", it) }
              realSessionData?.deviceExperimentId?.let { put("deviceExperimentId", it) }
              realSessionData?.rolloutToken?.let { put("rolloutToken", it) }
              put("memoryTotalKbytes", "8000000")
              // mainAppWebInfo：youtubei.js #buildContext 对所有客户端无条件设置（反爬关键字段）。
              // WEB 和 WEB_EMBEDDED 都带。
              put(
                "mainAppWebInfo",
                buildJsonObject {
                  YoutubeConstants.WebMainAppWebInfo.forEach { (k, v) -> put(k, v) }
                },
              )
            }
            Client.ANDROID -> {
              put("clientName", "ANDROID")
              put("clientVersion", YoutubeConstants.AndroidClientVersion)
              put("androidSdkVersion", YoutubeConstants.AndroidSdkVersion)
              put("hl", YoutubeContentLocale.hl)
              put("gl", YoutubeContentLocale.gl)
            }
            // TVHTML5:YouTube 官方 TV 端 client(Cobalt 平台)。试验 TV 端取流,
            // 对齐 yt-dlp clientName=TVHTML5/clientNameId=7。context 比 WEB 简单(无浏览器指纹/
            // mainAppWebInfo/clientScreen,TV 原生 client 不带这些)。visitorData 复用 WEB session
            // (先试,真机看是否因 client version 7.x vs WEB 2.x 不配对被拒)。
            Client.TVHTML5 -> {
              put("clientName", YoutubeConstants.TvHtml5ClientName)
              put("clientVersion", YoutubeConstants.TvHtml5ClientVersion)
              put("hl", YoutubeContentLocale.hl)
              put("gl", YoutubeContentLocale.gl)
              put("platform", "TV")
              put("clientFormFactor", "UNKNOWN_FORM_FACTOR")
              put("userInterfaceTheme", YoutubeConstants.WebUserInterfaceTheme)
              put("userAgent", YoutubeConstants.TvHtml5UserAgent)
              put("screenWidthPoints", 1920)
              put("screenHeightPoints", 1080)
              put("screenPixelDensity", 1)
              put("screenDensityFloat", 1)
              put("utcOffsetMinutes", 0)
              put("timeZone", realSessionData?.timeZone ?: "Asia/Shanghai")
            }
            // Phase 2 取证:visionOS native client(对齐 NewPipe ofVisionOsClient)。
            // 无浏览器指纹/mainAppWebInfo/thirdParty——native 客户端不带这些。
            Client.VISION_OS -> {
              put("clientName", "VISIONOS")
              put("clientVersion", "1.02")
              put("hl", YoutubeContentLocale.hl)
              put("gl", YoutubeContentLocale.gl)
              put("platform", "MOBILE")
              put("clientFormFactor", "UNKNOWN_FORM_FACTOR")
              put("clientScreen", "WATCH")
              put("deviceMake", "Apple")
              put("deviceModel", "RealityDevice14,1")
              put("osName", "visionOS")
              put("osVersion", "25.6.0.23O471")
            }
            // P11-377: PipePipe 登录态 MWEB context(对齐 PipePipe prepareJsonPlayerBuilder：
            // utcOffsetMinutes/timeZone/hl/gl/userAgent/clientName/clientVersion 最小集合)。
            Client.MWEB -> {
              put("clientName", YoutubeConstants.MwebClientName)
              put("clientVersion", currentClientVersion())
              put("hl", YoutubeContentLocale.hl)
              put("gl", YoutubeContentLocale.gl)
              put("userAgent", YoutubeConstants.MwebUserAgent)
              put("utcOffsetMinutes", 0)
              put("timeZone", "UTC")
            }
          }
          put("visitorData", visitorDataOverride ?: currentVisitorData())
        },
      )
      put(
        "user",
        buildJsonObject {
          put("enableSafetyMode", false)
          put("lockedSafetyMode", false)
        },
      )
      put(
        "request",
        buildJsonObject {
          put("useSsl", true)
          put("internalExperimentFlags", kotlinx.serialization.json.buildJsonArray {})
        },
      )
      // WEB 客户端 /player 必须带 thirdParty.embedUrl，否则返回 "Video unavailable"/
      // "The page needs to be reloaded"(实测 alpha.22,即使带有效 PO token 也被拦)。
      // WEB_EMBEDDED 是嵌入式播放器也带 embedUrl；ANDROID 客户端不需要此字段。
      if (client == Client.WEB || client == Client.WEB_EMBEDDED) {
        put(
          "thirdParty",
          buildJsonObject { put("embedUrl", YoutubeConstants.EmbedUrl) },
        )
      }
      // 注意：serviceIntegrityDimensions.poToken 已移到请求顶层（见 postJson），
      // 不再放 context 里（对齐 youtubei.js）。
    }
  }

  /** WEB/WEB_EMBEDDED /player 走 WebView 时的请求头（对齐 OkHttp WEB 分支 + 会话配对 Cookie）。
   *  P11-115:cookie/visitor 覆盖——WEB-SABR 的 /player 用桌面 watch 页会话(body context 同源)。
   *  P11-117:UA 覆盖。注意 WebView 分支的 UA 最终由 `settings.userAgentString` 决定,这里的头
   *  只是尽力而为——要真正让桌面 UA 上线,WEB-SABR 需走 OkHttp(postPlayer forceOkHttp)。 */
  private fun buildWebViewHeaders(
    client: Client = Client.WEB,
    cookieOverride: String? = null,
    visitorOverride: String? = null,
    uaOverride: String? = null,
    accountCookie: String? = null,
    accountVisitor: String? = null,
    authorization: String? = null,
  ): Map<String, String> {
    val clientNameId = when (client) {
      Client.WEB -> YoutubeConstants.ClientNameId
      Client.WEB_EMBEDDED -> YoutubeConstants.WebEmbeddedClientNameId
      Client.ANDROID -> "30"
      Client.TVHTML5 -> YoutubeConstants.TvHtml5ClientNameId
      Client.VISION_OS -> "95"
      Client.MWEB -> YoutubeConstants.MwebClientNameId
    }
    val clientVersion = when (client) {
      Client.WEB -> currentClientVersion()
      Client.WEB_EMBEDDED -> YoutubeConstants.WebEmbeddedClientVersion
      Client.ANDROID -> YoutubeConstants.AndroidClientVersion
      Client.TVHTML5 -> YoutubeConstants.TvHtml5ClientVersion
      Client.VISION_OS -> "1.02"
      Client.MWEB -> currentClientVersion()
    }
    val loggedIn = authorization != null
    val headers = mutableMapOf(
      "Content-Type" to "application/json",
      "User-Agent" to (uaOverride ?: client.userAgent),
      "Referer" to YoutubeConstants.Referer,
      "X-Goog-Visitor-Id" to (accountVisitor ?: visitorOverride ?: currentVisitorData()),
      "X-Youtube-Client-Version" to clientVersion,
      "X-Youtube-Client-Name" to clientNameId,
      "Origin" to YoutubeConstants.Referer,
      "Accept" to "*/*",
      "Accept-Language" to "*",
      "Sec-Fetch-Site" to "same-origin",
      "Sec-Fetch-Mode" to "cors",
      "X-Youtube-Bootstrap-Logged-In" to if (loggedIn) "true" else "false",
      // PO token 生效前提：/player 必须带与 visitorData 配对的 VISITOR_INFO1_LIVE cookie
      // （对齐 youtubei.js Session，cookie 值 == visitorData proto）。WebView cookie store 里是
      // botguard VM 页自己的不配对 cookie，须显式覆盖为会话 cookie（§6.7 row 31/32）。
      "Cookie" to (accountCookie ?: cookieOverride ?: currentSessionCookies()),
    )
    if (authorization != null) {
      // WebView 原生网络栈 + 登录态：对齐 PipePipe/yt-dlp 的 WEB 已登录请求形态
      // （Cookie + SAPISIDHASH Authorization + X-Origin；实测受限出口 WEB 登录可过 bot 闸）。
      headers["Authorization"] = authorization
      headers["X-Origin"] = YoutubeConstants.Referer
      headers["DNT"] = "1"
    }
    return headers
  }

  /** 当前已登录的 YouTube 账号（未登录/未配置返回 null）。 */
  private suspend fun currentYoutubeAccount(): YoutubeAccount? {
    val store = accountStore ?: return null
    return runCatching { store.account.first() }.getOrNull()?.takeIf { it.isLoggedIn }
  }

  /** 供详情/下载等路径判断是否需要走登录态 MWEB 请求。 */
  suspend fun isAccountLoggedIn(): Boolean = currentYoutubeAccount() != null

  /** 当前 visitorData（真实会话优先，否则合成）。GenerateIT 需带它把 integrityToken 绑定到会话。 */
  fun currentVisitorData(): String {
    val cached = visitorData
    if (cached != null) return cached
    val generated = encodeVisitorData(
      id = randomId(),
      timestamp = System.currentTimeMillis() / 1000L,
    )
    visitorData = generated
    return generated
  }

  /** 当前 WEB client version：优先用 sw.js_data 拉到的真实版本，否则回退硬编码。 */
  private fun currentClientVersion(): String {
    return realSessionData?.clientVersion ?: YoutubeConstants.ClientVersion
  }

  /** 当前完整会话 cookie（CONSENT/SOCS/VISITOR_INFO1_LIVE/PREF）；未捕获到则降级仅 VISITOR_INFO1_LIVE=V。 */
  fun currentSessionCookies(): String {
    return realSessionData?.sessionCookies
      ?: "VISITOR_INFO1_LIVE=${currentVisitorData()}; PREF=tz=Asia.Shanghai"
  }

  /**
   * harvest WebView 播种用 cookie：已登录时用账号 Cookie（VISITOR_INFO1_LIVE 替换为当前长
   * visitorData 配对会话），否则沿用匿名会话 cookie。让 watch 页以登录态起播并发出 SABR POST。
   */
  suspend fun currentHarvestCookieHeader(): String {
    val account = currentYoutubeAccount()
    if (account != null) {
      val visitor = account.visitorData ?: currentVisitorData()
      return YoutubeAuth.withVisitorCookie(account.cookie, visitor)
    }
    return currentSessionCookies()
  }

  /**
   * SABR StreamerContext.ClientInfo（对齐 googlevideo `streamer_context.proto` ClientInfo）。
   * 用 sw.js_data 拉到的真实浏览器指纹字段（WEB 绑定，对齐 poToken 是 WEB challenge 铸的）。
   * clientName 用 X-Youtube-Client-Name 的数值（WEB=1）；clientFormFactor=UNKNOWN_FORM_FACTOR(0)。
   */
  internal fun sabrClientInfo(): com.kirin.mt.core.youtube.sabr.ClientInfoInput {
    val d = realSessionData
    return com.kirin.mt.core.youtube.sabr.ClientInfoInput(
      deviceMake = d?.deviceMake,
      deviceModel = d?.deviceModel,
      clientName = YoutubeConstants.ClientNameId.toIntOrNull(),
      clientVersion = d?.clientVersion ?: YoutubeConstants.ClientVersion,
      osName = d?.osName,
      osVersion = d?.osVersion,
      acceptLanguage = "${YoutubeContentLocale.hl}-${YoutubeContentLocale.gl}",
      acceptRegion = YoutubeContentLocale.gl,
      screenWidthPoints = 1920,
      screenHeightPoints = 1080,
      screenPixelDensity = 1,
      clientFormFactor = 0,
      timeZone = d?.timeZone,
    )
  }

  /**
   * P11-377: PipePipe MWEB 路径的 SABR StreamerContext.ClientInfo——对齐 PipePipe
   * `YoutubeSabrRequestHelper.buildClientInfo`(clientName=2, clientVersion, en-US/US，其余留空)。
   */
  internal fun mwebSabrClientInfo(): com.kirin.mt.core.youtube.sabr.ClientInfoInput =
    com.kirin.mt.core.youtube.sabr.ClientInfoInput(
      clientName = YoutubeConstants.MwebClientNameId.toIntOrNull() ?: 2,
      clientVersion = realSessionData?.clientVersion ?: YoutubeConstants.ClientVersion,
      acceptLanguage = "${YoutubeContentLocale.hl}-${YoutubeContentLocale.gl}",
      acceptRegion = YoutubeContentLocale.gl,
    )

  /**
   * path C(NewPipe visionOS 取流):SABR StreamerContext 的 ClientInfo **必须用 visionOS 客户端**——
   * NewPipe getInfo 走的 visionOS /player 返回的 ustreamerConfig 绑定 visionOS 客户端,配 WEB client
   * info(clientName=1)会被服务端 RELOAD_PLAYER 整体拒(alpha.75 真机:所有 init 全拒)。逐字对齐
   * LibreTube `SabrClient.kt:398-405`(clientName=101/clientVersion=1.02/Apple/RealityDevice14,1/visionOS)。
   */
  internal fun visionOsSabrClientInfo(): com.kirin.mt.core.youtube.sabr.ClientInfoInput =
    com.kirin.mt.core.youtube.sabr.ClientInfoInput(
      deviceMake = "Apple",
      deviceModel = "RealityDevice14,1",
      clientName = 101,
      clientVersion = "1.02",
      osName = "visionOS",
      osVersion = "25.6.0.23O471",
    )


  /**
   * 拉取真实 visitorData（对齐 youtubei.js `generateSessionLocally:false` 的 #getSessionData）。
   *
   * 实测(alpha.24)：WEB /player 用**合成** visitorData 会被判"非真浏览器" → 返回
   * "The page needs to be reloaded"(playerErrorMessageRenderer)，即使带有效 PO token 也被拦。
   * FreeTubeAndroid 用 `createInnertube({ generateSessionLocally:false })` 从
   * `https://www.youtube.com/sw.js_data` 取真实 visitorData + 当前 client version。
   * 失败回退合成 visitorData（不阻塞主路径）。
   */
  /**
   * 确保已取到真实 visitorData + 会话 cookie。
   *
   * @param requireBrowserSession 是否强制等待真实浏览器会话 WebView 引导（[YoutubeBrowserSession.ensureLoaded]）。
   *   只有 /player（铸 PO token / 走 WebView 网络栈）需要它——对齐 FreeTubeAndroid 主 WebView 才能拿到
   *   配对 visitorData + cookie。feed 的 /browse、/search 等只取 visitorData 即可，走快的 sw.js_data 就够，
   *   不要被 WebView 冷启动引导（alpha.89 回归时曾烧 2×15s 死循环）吃掉 feed 的 4s 预算（真机 alpha.94 冷启动
   *   feed 全超时的根因：首请求串行等 ensureLoaded ~1.3s + sw.js_data + readCookies，4 频道堵一个 sessionMutex）。
   *   非强制时只顺带读已热的浏览器 visitor（readVisitorData 非阻塞，未加载返回 null → 回退 sw.js_data）。
   */
  private suspend fun ensureRealSessionData(requireBrowserSession: Boolean) {
    // 双检锁：铸 token(BotGuard 线程)与 /player 并发调用时，保证只 fetch 一次，
    // 否则各自 fetch 到不同 visitorData → token 绑定 A、/player 用 B → token 无效
    // → "The page needs to be reloaded"(alpha.25 实测)。
    if (realSessionData != null) return
    sessionMutex.withLock {
      if (realSessionData != null) return
      // 方案 A：优先用真实浏览器会话的 visitorData + cookie（对齐 FreeTubeAndroid 主 WebView）。
      // 先确保真实 YouTube 页面加载，读它的 VISITOR_INFO1_LIVE cookie 作 visitorData（cookie 值 ==
      // visitorData proto，§6.7 row 31 确认）。失败回退 sw.js_data 的 visitorData。
      // 非 /player 请求不强制引导（快路径），只读已热的浏览器 visitor（无则回退 sw.js_data）。
      val browserVisitor = browserSession?.let {
        if (requireBrowserSession) {
          runCatching { it.ensureLoaded() }.getOrNull()
        }
        it.readVisitorData()
      }
      // P11-391:刚被 Google 风控过、或上一次拉会话数据刚失败过 ⇒ 不再每次重试 sw.js_data
      // (真机 22:56 的 14 次全是这个),直接用浏览器 visitor / 合成 visitorData,
      // 让上层尽快拿到结论而不是陪着等读超时。
      val nowMs = SystemClock.elapsedRealtime()
      val inFailCooldown = sessionFetchFailAtMs != 0L &&
        nowMs - sessionFetchFailAtMs <= SessionFetchFailCooldownMs
      val data = if (YoutubeBotBlock.isBlocked() || inFailCooldown) {
        null
      } else {
        runCatching { fetchRealSessionData() }.getOrNull()
      }
      if (data == null && !YoutubeBotBlock.isBlocked() && !inFailCooldown) {
        sessionFetchFailAtMs = SystemClock.elapsedRealtime()
      } else if (data != null) {
        sessionFetchFailAtMs = 0L
      }
      // alpha.94:sw.js_data 失败时不再丢弃 browserVisitor——用真实浏览器会话的 visitorData 兜底缓存。
      // 否则 realSessionData 恒空 → 每次 InnerTube 请求都重跑慢的 ensureLoaded(WebView 引导,alpha.89
      // isOnYoutube 误杀 m.youtube.com 时烧 2×15s)+ 用合成 visitorData 打 /browse 被限流(feed 4s 预算
      // 内起不来)。浏览器 visitor 与 sw.js_data 是同一 YouTube 会话(同 cookie 域),可安全作 visitorData。
      val effectiveVisitor = browserVisitor ?: data?.visitorData
      if (effectiveVisitor != null) {
        val browserCookies = browserSession?.readCookies()
        val effectiveCookies = if (browserCookies.isNullOrBlank()) data?.sessionCookies else browserCookies
        realSessionData = RealSessionData(
          visitorData = effectiveVisitor,
          clientVersion = data?.clientVersion ?: YoutubeConstants.ClientVersion,
          osName = data?.osName,
          osVersion = data?.osVersion,
          browserName = data?.browserName,
          browserVersion = data?.browserVersion,
          deviceMake = data?.deviceMake,
          deviceModel = data?.deviceModel,
          timeZone = data?.timeZone,
          deviceExperimentId = data?.deviceExperimentId,
          rolloutToken = data?.rolloutToken,
          sessionCookies = effectiveCookies,
        )
        visitorData = effectiveVisitor
        Log.i(
          Tag,
          "real session data: visitorData=${effectiveVisitor.take(24)}... " +
            "(browser=${browserVisitor != null} swData=${data != null}) clientVersion=${realSessionData?.clientVersion}"
        )
      } else {
        Log.w(Tag, "session data fetch failed (sw.js_data + browser) → synthetic visitorData")
      }
    }
  }

  /**
   * 预热真实会话数据(sw.js_data + 首页 cookie):启动后后台跑一次,把 [realSessionData] 提前缓存,
   * 之后 feed 首屏 /browse 不再阻塞 ~3s 的会话建立(冷启动动态 6.8s 里 RSS 全 404 时这段在关键路径上)。
   * 只走快路径(requireBrowserSession=false,不引导 WebView 页面),避免 alpha.89 WebView 冷启动
   * 死循环风险;WebView 页面留给 /player 惰性加载。fire-and-forget,失败静默(下次请求仍会惰性建立)。
   */
  suspend fun warmupSession() {
    ensureRealSessionData(requireBrowserSession = false)
  }

  private suspend fun fetchRealSessionData(): RealSessionData? = withContext(Dispatchers.IO) {
    // 不注入随机 VISITOR_INFO1_LIVE：响应 body 的 device_info[13] 才是 YouTube 为本会话生成的真实
    // visitorData，用它本身作 /player 的配对 cookie（见 buildWebViewHeaders / postJson Cookie 头）。
    val request = Request.Builder()
      .url("https://www.youtube.com/sw.js_data")
      .header("Accept-Language", "en-US")
      // 移动 UA 请求 → sw.js_data 报 Android context(osName/browserName 等 device_info),
      // 让铸 token 的 context 与真实设备一致(对齐 FreeTubeAndroid,§6.7 row 37)。
      .header("User-Agent", YoutubeConstants.MobileUserAgent)
      .header("Accept", "*/*")
      .header("Referer", "https://www.youtube.com/sw.js")
      .header("Cookie", "PREF=tz=Asia.Shanghai")
      .build()
    val text = runCatching {
      httpClient.newCall(request).execute().use { resp ->
        // P11-391:被 Google 风控时该请求会被 302 到 google.com/sorry —— 明确记账,别只表现为超时/空响应。
        val finalUrl = resp.request.url.toString()
        if (YoutubeBotBlock.isSorryResponse(finalUrl, resp.code)) {
          YoutubeBotBlock.note(finalUrl, resp.code)
          ""
        } else if (resp.isSuccessful) {
          resp.body?.string().orEmpty()
        } else {
          ""
        }
      }
    }.getOrNull()
    if (text.isNullOrBlank() || !text.startsWith(")]}'")) return@withContext null
    val root = runCatching { json.parseToJsonElement(text.removePrefix(")]}'").trim()).jsonArray }.getOrNull()
      ?: return@withContext null
    // JSPB 结构：data[0][2]=ytcfg；ytcfg[0][0]=device_info。
    // device_info 索引对齐 youtubei.js getSessionData：13=visitorData，16=clientVersion，
    // 11/12=deviceMake/Model，17/18=osName/Version，79=timeZone，86/87=browserName/Version，
    // 103=deviceExperimentId，107=rolloutToken。这些浏览器指纹字段是 challenge context 的关键
    // （缺了 BotGuard VM 产出的 token 被判无效 → adaptive URL 被剥，§6.7 row 29）。
    val ytcfg = root.getOrNull(0)?.jsonArray?.getOrNull(2)?.jsonArray ?: return@withContext null
    val deviceInfo = ytcfg.getOrNull(0)?.jsonArray?.getOrNull(0)?.jsonArray ?: return@withContext null
    val visitor = deviceInfo.str(13)
    if (visitor.isNullOrBlank()) return@withContext null
    val version = deviceInfo.str(16)
    // 完整会话 cookie：抓真实首页拿 CONSENT/SOCS 等（YouTube 对无 consent cookie 的会话判
    // "未同意浏览"，常只回 progressive 不给 adaptive，§6.7 row 32）。失败降级仅 VISITOR_INFO1_LIVE。
    val sessionCookies = captureSessionCookies(visitor)
    Log.i(Tag, "session cookies: ${sessionCookies?.take(160) ?: "NONE (fallback VISITOR_INFO1_LIVE only)"}")
    RealSessionData(
      visitorData = visitor,
      clientVersion = version ?: YoutubeConstants.ClientVersion,
      osName = deviceInfo.str(17),
      osVersion = deviceInfo.str(18),
      browserName = deviceInfo.str(86),
      browserVersion = deviceInfo.str(87),
      deviceMake = deviceInfo.str(11),
      deviceModel = deviceInfo.str(12),
      timeZone = deviceInfo.str(79),
      deviceExperimentId = deviceInfo.str(103),
      rolloutToken = deviceInfo.str(107),
      sessionCookies = sessionCookies,
    )
  }

  /**
   * 抓真实首页 `https://www.youtube.com/` 捕获完整会话 cookie（CONSENT/SOCS/VISITOR_INFO1_LIVE/PREF），
   * 对齐 youtubei.js Session（首页加载时 Set-Cookie 一整套）。失败返回 null（调用方降级仅 VISITOR_INFO1_LIVE）。
   */
  private suspend fun captureSessionCookies(visitorId: String): String? = withContext(Dispatchers.IO) {
    val request = Request.Builder()
      .url("https://www.youtube.com/")
      .header("User-Agent", YoutubeConstants.MobileUserAgent)
      .header("Accept-Language", "en-US")
      .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
      .header("Cookie", "VISITOR_INFO1_LIVE=$visitorId; PREF=tz=Asia.Shanghai")
      .build()
    val captured = linkedMapOf<String, String>()
    val ok = runCatching {
      httpClient.newCall(request).execute().use { resp ->
        resp.headers("Set-Cookie").forEach { sc ->
          val name = sc.substringBefore("=").trim()
          val value = sc.substringAfter("=").substringBefore(";").trim()
          if (name in setOf("CONSENT", "SOCS", "VISITOR_INFO1_LIVE", "PREF", "YSC")) captured[name] = value
        }
        resp.body?.close()
      }
      true
    }.getOrDefault(false)
    if (!ok || captured.isEmpty()) return@withContext null
    // 显式保证 VISITOR_INFO1_LIVE = visitorData（token 会话配对前提）。
    captured["VISITOR_INFO1_LIVE"] = visitorId
    captured.entries.joinToString("; ") { (k, v) -> "$k=$v" }
  }

  /** sw.js_data 拉取的真实会话数据（含浏览器指纹字段，供 challenge context 用）。 */
  private data class RealSessionData(
    val visitorData: String,
    val clientVersion: String,
    val osName: String?,
    val osVersion: String?,
    val browserName: String?,
    val browserVersion: String?,
    val deviceMake: String?,
    val deviceModel: String?,
    val timeZone: String?,
    val deviceExperimentId: String?,
    val rolloutToken: String?,
    val sessionCookies: String?,
  )

  // ---- visitorData 编码（对齐 youtubei.js ProtoUtils.encodeVisitorData） ----

  private fun encodeVisitorData(id: String, timestamp: Long): String {
    val idBytes = id.toByteArray(Charsets.UTF_8)
    val out = ByteArrayOutputStream()
    // field 1 (tag 0x0A): id — length-delimited string
    out.write(0x0A)
    writeVarint(idBytes.size.toLong(), out)
    out.write(idBytes)
    // field 5 (tag 0x28): timestamp — varint int32
    out.write(0x28)
    writeVarint(timestamp, out)

    val base64url = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
      .replace('+', '-')
      .replace('/', '_')
    return uriComponent(base64url)
  }

  private fun writeVarint(value: Long, out: ByteArrayOutputStream) {
    var v = value
    while (true) {
      val b = (v and 0x7F).toInt()
      v = v ushr 7
      if (v == 0L) {
        out.write(b)
        return
      }
      out.write(b or 0x80)
    }
  }

  /** JS encodeURIComponent 等价：仅保留 [A-Za-z0-9-_.~]，其余百分号编码。 */
  private fun uriComponent(input: String): String {
    val sb = StringBuilder()
    for (b in input.toByteArray(Charsets.UTF_8)) {
      val c = b.toInt() and 0xFF
      val ch = c.toChar()
      if ((c in 'a'.code..'z'.code) || (c in 'A'.code..'Z'.code) || (c in '0'.code..'9'.code) ||
        ch == '-' || ch == '_' || ch == '.' || ch == '~'
      ) {
        sb.append(ch)
      } else {
        sb.append('%').append("%02X".format(c))
      }
    }
    return sb.toString()
  }

  private fun randomId(): String {
    val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    val sb = StringBuilder(11)
    repeat(11) {
      sb.append(chars[(Math.random() * chars.length).toInt()])
    }
    return sb.toString()
  }

  private companion object {
    const val Tag = "YtBotGuard"
    val JsonMediaType = "application/json; charset=utf-8".toMediaType()

    /** P11-391:会话数据拉取失败后的冷却(ms)——冷却期内不再重试 sw.js_data,直接走回退身份。 */
    const val SessionFetchFailCooldownMs = 60_000L

    /**
     * P11-391:sorry 命中后允许改打 GAPIS(`www.googleapis.com/youtubei`)的端点白名单。
     * 本机实测两边内容一致(topic 热门 /browse 均 51 个 gridVideoRenderer;/search 均正常)。
     * 只收 feed 类 —— /player 有自己的 visionOS 重载链,不在这里兜。
     */
    val GapisFallbackEndpoints = setOf("/browse", "/search")
  }
}

class YoutubeApiException(
  val statusCode: Int,
  val responseBody: String,
  message: String,
) : Exception(message)

/** BotGuard challenge（对齐 FreeTube `challengeData.bgChallenge`）。 */
data class BotGuardChallenge(
  val interpreterJavascript: String?,
  val program: String?,
  val globalName: String?,
)
