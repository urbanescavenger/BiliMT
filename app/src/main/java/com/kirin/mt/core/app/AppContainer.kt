package com.kirin.mt.core.app

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.kirin.mt.core.auth.AuthRepository
import com.kirin.mt.core.auth.TvLoginSigner
import com.kirin.mt.core.auth.WbiKeyRepository
import com.kirin.mt.core.auth.WbiSigner
import com.kirin.mt.core.cache.AppCacheManager
import com.kirin.mt.core.download.DownloadDatabase
import com.kirin.mt.core.download.DownloadEngine
import com.kirin.mt.core.download.DownloadManager
import com.kirin.mt.core.download.DownloadStorage
import com.kirin.mt.core.download.DownloadUrlResolver
import com.kirin.mt.core.network.BiliApiClient
import com.kirin.mt.core.network.BiliApiEndpoints
import com.kirin.mt.core.network.BiliHttpClientFactory
import com.kirin.mt.core.network.HongguoAppRepository
import com.kirin.mt.core.network.HongguoRepository
import com.kirin.mt.core.network.IptvRepository
import com.kirin.mt.core.network.LiveRepository
import com.kirin.mt.core.network.SpaceHttpSupport
import com.kirin.mt.core.network.TvboxRepository
import com.kirin.mt.core.network.VideoRepository
import com.kirin.mt.core.youtube.InnerTubeClient
import com.kirin.mt.core.youtube.YoutubeAccountStore
import com.kirin.mt.core.youtube.YoutubeBotGuard
import com.kirin.mt.core.youtube.YoutubeBrowserSession
import com.kirin.mt.core.youtube.YoutubeChannelStore
import com.kirin.mt.core.youtube.YoutubeFeedCacheStore
import com.kirin.mt.core.youtube.YoutubeHistoryStore
import com.kirin.mt.core.youtube.YoutubePlaylistStore
import com.kirin.mt.core.youtube.YoutubeJsExecutor
import com.kirin.mt.core.youtube.YoutubeNDecryptor
import com.kirin.mt.core.youtube.YoutubeSolverDecipherer
import com.kirin.mt.core.youtube.YoutubePlaybackResolver
import com.kirin.mt.core.youtube.YoutubeSDecryptor
import com.kirin.mt.core.youtube.YoutubeRepository
import com.kirin.mt.core.youtube.YoutubeSabrHarvester
import com.kirin.mt.core.youtube.newpipe.NewPipePoTokenGenerator
import com.kirin.mt.core.youtube.pipe.LocalDomPoTokenProvider
import com.kirin.mt.core.youtube.pipe.PipeYoutubePlayer
import com.kirin.mt.core.youtube.pipe.SharedWebViewRuntime
import com.kirin.mt.core.youtube.pipe.WebViewJavaScriptDecoder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import com.kirin.mt.core.player.CdnSelector
import com.kirin.mt.core.player.CdnSpeedTester
import com.kirin.mt.core.player.CodecCapabilityProbe
import com.kirin.mt.core.player.DanmakuSettingsStore
import com.kirin.mt.core.player.IptvSourceProbeStore
import com.kirin.mt.core.player.IptvSourceProber
import com.kirin.mt.core.player.LiveQualityPreferenceStore
import com.kirin.mt.core.player.PlaybackProgressStore
import com.kirin.mt.core.player.PlaybackRepository
import com.kirin.mt.core.player.YoutubeDeliveryPriority
import com.kirin.mt.core.settings.AppSettingsStore
import com.kirin.mt.core.storage.SearchHistoryStore
import com.kirin.mt.core.storage.SessionStore
import com.kirin.mt.core.storage.WatchedStore
import com.kirin.mt.core.storage.WbiKeyStore
import com.kirin.mt.core.update.ApkInstaller
import com.kirin.mt.core.update.UpdateDownloader
import com.kirin.mt.core.update.UpdateManager
import com.kirin.mt.core.update.UpdateRepository
import com.kirin.mt.core.webdav.WebDavBackupService
import com.kirin.mt.core.webdav.WebDavConfigStore
import com.kirin.mt.core.webdav.WebDavRepository
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  /**
   * Application-scoped coroutine scope for fire-and-forget background work like API warmup.
   * SupervisorJob so one failure doesn't cancel siblings.
   */
  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  val json: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
  }

  val appSettingsStore: AppSettingsStore = AppSettingsStore(appContext)
  val appCacheManager: AppCacheManager = AppCacheManager(appContext)
  val searchHistoryStore: SearchHistoryStore = SearchHistoryStore(appContext)
  val sessionStore: SessionStore = SessionStore(appContext)
  val wbiKeyStore: WbiKeyStore = WbiKeyStore(appContext)
  val watchedStore: WatchedStore = WatchedStore(appContext)
  val httpClientFactory: BiliHttpClientFactory = BiliHttpClientFactory()
  val codecCapabilityProbe: CodecCapabilityProbe = CodecCapabilityProbe()
  val playbackHttpClient = httpClientFactory.createPlaybackClient()
  val downloadHttpClient = httpClientFactory.createDownloadClient()
  val cdnSpeedTester: CdnSpeedTester = CdnSpeedTester(playbackHttpClient)
  val cdnSelector: CdnSelector = CdnSelector(cdnSpeedTester)
  val apiClient: BiliApiClient = BiliApiClient(
    client = httpClientFactory.createApiClient(),
    json = json,
  )
  val wbiSigner: WbiSigner = WbiSigner()
  val wbiKeyRepository: WbiKeyRepository = WbiKeyRepository(
    apiClient = apiClient,
    keyStore = wbiKeyStore,
  )
  val youtubeChannelStore: YoutubeChannelStore = YoutubeChannelStore(appContext)
  val youtubeAccountStore: YoutubeAccountStore = YoutubeAccountStore(appContext)
  val youtubePlaylistStore: YoutubePlaylistStore = YoutubePlaylistStore(appContext)
  val youtubeFeedCacheStore: YoutubeFeedCacheStore = YoutubeFeedCacheStore(appContext)
  val youtubeHistoryStore: YoutubeHistoryStore = YoutubeHistoryStore(appContext)
  val hongguoHistoryStore: com.kirin.mt.core.storage.HongguoHistoryStore =
    com.kirin.mt.core.storage.HongguoHistoryStore(appContext)
  // 共享同一个 YouTube OkHttpClient（InnerTube 数据 + /player + base.js/watch 抓取复用连接池）。
  val youtubeHttpClient = httpClientFactory.createYoutubeClient()
  val youtubeJsExecutor: YoutubeJsExecutor = YoutubeJsExecutor(appContext)
  // 真实浏览器会话 WebView（方案 A，对齐 FreeTubeAndroid 主 WebView）：长期存活加载真实 YouTube 页，
  // /player 走它 + 用它的真实 visitorData/cookie（根因修复：隐藏壳合成 fetch 被判"非真浏览器"）。
  val youtubeBrowserSession: YoutubeBrowserSession = YoutubeBrowserSession(appContext)
  // 共享同一个 InnerTubeClient：visitorData/realSessionData 必须跨 BotGuard(铸 token)与
  // PlaybackResolver(/player)一致，否则 token 绑定 A、/player 用 B → token 无效
  // → "The page needs to be reloaded"(alpha.26 实测：3 个独立实例各 fetch 不同 visitorData)。
  val youtubeInnerTubeClient = InnerTubeClient(
    httpClient = youtubeHttpClient,
    // WEB /player 走 WebView 原生网络栈(Chromium)时用同一 executor（对齐 FreeTubeAndroid 主 WebView）。
    jsExecutor = youtubeJsExecutor,
    // 方案 A：/player 优先走真实浏览器会话 WebView（真实页上下文 + 真实 cookie/TLS）。
    browserSession = youtubeBrowserSession,
    // 可选 YouTube 登录态：登录时 /player 等 InnerTube 请求带 Cookie + SAPISIDHASH。
    accountStore = youtubeAccountStore,
  )
  val youtubeBotGuard: YoutubeBotGuard = YoutubeBotGuard(
    executor = youtubeJsExecutor,
    httpClient = youtubeHttpClient,
    innerTubeClient = youtubeInnerTubeClient,
  )
  // path C:NewPipeExtractor fork 的 PoTokenProvider,由移植的 NewPipe 原生 PoTokenGenerator 支撑。
  // 铸造的 poToken 缓存供 SABR init 复用(init==extraction 同 minter)。内容绑定(contentBinding)正确,
  // 修复 visionOS SABR RELOAD 死循环(§6.17/alpha.80)。旧 BiliTvPoTokenProvider/YoutubeBotGuard 保留,
  // SABR 不再用,但 /player 等仍走 BotGuard。
  /**
   * P11-154:arm A 的**铸造上下文**供给(显式标注类型,避免 lambda 类型推断歧义)。
   *
   * 把挑战源从 `[REQUEST_KEY]`→`/api/jnn/v1/Create`(文档里没有页面/ytcfg/EVENT_ID)换成
   * 「移动 watch 页自带的 ytAtN + 该页 `yt.config_`(EVENT_ID)」。依据:历史唯一拿到 `status=1` 的
   * token 都出自真 watch 页自铸(MWEB,3/3);而我们自铸的首笔必被判占位级(`status=2`,今天 7/7 场)。
   *
   * 关(实验关)→ null ⇒ 回落路径与改动前**逐字节一致**。开关见 [NewPipePoTokenGenerator.ARM_A_PAGE_CONTEXT]。
   */
  private val armAPageContextSupplier: (suspend (String) -> YoutubeBotGuard.PoTokenPageContext?)? =
    if (NewPipePoTokenGenerator.ARM_A_PAGE_CONTEXT) {
      { videoId ->
        youtubeBotGuard.fetchArmAPageContext(videoId, youtubeBrowserSession.readVisitorData())
      }
    } else {
      null
    }

  val biliTvPoTokenProvider: NewPipePoTokenGenerator = NewPipePoTokenGenerator(
    appContext = appContext,
    httpClient = youtubeHttpClient,
    pageContextSupplier = armAPageContextSupplier,
  )
  val youtubeNDecryptor: YoutubeNDecryptor = YoutubeNDecryptor(appContext, youtubeJsExecutor, youtubeHttpClient)
  val youtubeSDecryptor: YoutubeSDecryptor = YoutubeSDecryptor(youtubeJsExecutor, youtubeHttpClient)
  // P11-101:WebView 内 yt-dlp solver(n/s decipher,AST 结构匹配 + URL 类 transform)
  val youtubeSolverDecipherer: YoutubeSolverDecipherer = YoutubeSolverDecipherer(appContext, youtubeJsExecutor)
  // P11-382: Pipe 优先档 —— 原版复刻 PipePipe 三元组（常驻 WebView 运行时 + Local DOM PO token
  // minter + 预热的 WebView ejs decoder）。只在 Pipe 档预热/使用；其它档位行为不变。
  // 超时对齐 PipePipe DownloaderImpl（read 30s、无整调用 callTimeout；player.js/首页 ~1-2MB 不能被 15s 掐断）。
  val youtubePipeHttpClient: OkHttpClient = youtubeHttpClient.newBuilder()
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .callTimeout(0, TimeUnit.MILLISECONDS)
    .build()
  val youtubeSharedWebViewRuntime: SharedWebViewRuntime = SharedWebViewRuntime.get(appContext)
  val youtubePipePoTokenProvider: LocalDomPoTokenProvider = LocalDomPoTokenProvider(
    appContext = appContext,
    httpClient = youtubePipeHttpClient,
    cookieProvider = {
      runCatching { youtubeAccountStore.account.first() }.getOrNull()
        ?.takeIf { it.isLoggedIn }?.cookie
    },
  )
  val youtubePipeDecoder: WebViewJavaScriptDecoder = WebViewJavaScriptDecoder(
    appContext,
    youtubeSharedWebViewRuntime,
    youtubePipeHttpClient,
  )
  val youtubePipePlayer: PipeYoutubePlayer = PipeYoutubePlayer(
    httpClient = youtubePipeHttpClient,
    tokenProvider = youtubePipePoTokenProvider,
    decoder = youtubePipeDecoder,
    accountStore = youtubeAccountStore,
  )
  init {
    // P11-382:账号登录/退出/备份还原后重建全局 PO minter（bootstrap 里的身份 cookie 与登录态配对）。
    youtubeAccountStore.onAccountChanged = { youtubePipePoTokenProvider.invalidate() }
  }
  val youtubeRepository: YoutubeRepository = YoutubeRepository(
    client = youtubeInnerTubeClient,
  )
  val pipedClient: com.kirin.mt.core.youtube.piped.PipedClient =
    com.kirin.mt.core.youtube.piped.PipedClient(httpClient = youtubeHttpClient, json = json)
  // P11-118 诊断(阶段 2 最小验证):复活 WebView harvest 采集器——真实桌面 WebView 加载 watch 页,
  // hook fetch/XHR 截获浏览器自己发的 SABR POST(浏览器 WASM 做 n-transform + 全 WEB 一致 attested body)。
  // 当前**只采集打日志、不接播放栈**(见 YoutubePlaybackResolver 的 harvest probe)。
  val youtubeSabrHarvester: YoutubeSabrHarvester =
    YoutubeSabrHarvester(appContext, youtubeInnerTubeClient)
  val youtubePlaybackResolver: YoutubePlaybackResolver = YoutubePlaybackResolver(
    innerTubeClient = youtubeInnerTubeClient,
    botGuard = youtubeBotGuard,
    nDecryptor = youtubeNDecryptor,
    sDecryptor = youtubeSDecryptor,
    solverDecipherer = youtubeSolverDecipherer,
    httpClient = youtubeHttpClient,
    biliTvPoTokenProvider = biliTvPoTokenProvider,
    pipedClient = pipedClient,
    appSettingsStore = appSettingsStore,
    sabrHarvester = youtubeSabrHarvester,
    youtubeAccountStore = youtubeAccountStore,
    pipeYoutubePlayer = youtubePipePlayer,
    pipePoTokenProvider = youtubePipePoTokenProvider,
  )
  // 播放进度本地存储:VideoRepository 用它给普通卡片合入观看进度条,PlaybackRepository 用它续播。
  val playbackProgressStore: PlaybackProgressStore = PlaybackProgressStore(appContext)
  val tvboxRepository: TvboxRepository = TvboxRepository(
    client = downloadHttpClient,
    appSettingsStore = appSettingsStore,
  )
  // GPL-3.0 App 端 core：匿名设备 + v5 签名 + 全量分集 + CENC 解密。
  val hongguoAppRepository: HongguoAppRepository = HongguoAppRepository(
    context = appContext,
  )
  val hongguoRepository: HongguoRepository = HongguoRepository(
    client = downloadHttpClient,
    appRepository = hongguoAppRepository,
  )
  val videoRepository: VideoRepository = VideoRepository(
    apiClient = apiClient,
    wbiKeyRepository = wbiKeyRepository,
    wbiSigner = wbiSigner,
    sessionStore = sessionStore,
    youtubeRepository = youtubeRepository,
    youtubeChannelStore = youtubeChannelStore,
    progressStore = playbackProgressStore,
    tvboxRepository = tvboxRepository,
    hongguoRepository = hongguoRepository,
  )
  val liveRepository: LiveRepository = LiveRepository(
    apiClient = apiClient,
    wbiKeyRepository = wbiKeyRepository,
    wbiSigner = wbiSigner,
    sessionStore = sessionStore,
  )
  val iptvRepository: IptvRepository = IptvRepository(
    client = downloadHttpClient,
    appSettingsStore = appSettingsStore,
  )
  // IPTV 源判活(app 级,判活一次本次启动全程复用,见 docs/iptv-feasibility.md 三期):
  // store 由 TV 列表页/播放器/缩略图截帧共读共写;prober 只在启动扫一次。
  val iptvSourceProbeStore: IptvSourceProbeStore = IptvSourceProbeStore()
  private val iptvSourceProber = IptvSourceProber(
    repository = iptvRepository,
    store = iptvSourceProbeStore,
  )
  val playbackRepository: PlaybackRepository = PlaybackRepository(
    apiClient = apiClient,
    wbiKeyRepository = wbiKeyRepository,
    wbiSigner = wbiSigner,
    sessionStore = sessionStore,
    codecCapabilityProbe = codecCapabilityProbe,
    progressStore = playbackProgressStore,
    youtubePlaybackResolver = youtubePlaybackResolver,
    tvboxRepository = tvboxRepository,
    hongguoAppRepository = hongguoAppRepository,
  )
  val danmakuSettingsStore: DanmakuSettingsStore = DanmakuSettingsStore(appContext)
  val liveQualityPreferenceStore: LiveQualityPreferenceStore = LiveQualityPreferenceStore(appContext)
  val tvLoginSigner: TvLoginSigner = TvLoginSigner()
  val authRepository: AuthRepository = AuthRepository(
    apiClient = apiClient,
    tvLoginSigner = tvLoginSigner,
    sessionStore = sessionStore,
  )
  val appInfo: AppInfo = AppInfo(appContext)
  val updateRepository: UpdateRepository = UpdateRepository(
    apiClient = apiClient,
    repoOwner = "urbanescavenger",
    repoName = "BiliMT",
  )
  val updateDownloader: UpdateDownloader = UpdateDownloader(appContext, downloadHttpClient)
  val apkInstaller: ApkInstaller = ApkInstaller(appContext)
  val updateManager: UpdateManager = UpdateManager(
    appInfo = appInfo,
    repository = updateRepository,
    downloader = updateDownloader,
  )
  val webdavConfigStore: WebDavConfigStore = WebDavConfigStore(appContext)
  val webdavRepository: WebDavRepository = WebDavRepository(downloadHttpClient)
  val webdavBackupService: WebDavBackupService = WebDavBackupService(
    channelStore = youtubeChannelStore,
    watchedStore = watchedStore,
    repository = webdavRepository,
    json = json,
    settingsStore = appSettingsStore,
    sessionStore = sessionStore,
    youtubeAccountStore = youtubeAccountStore,
  )

  // ── 视频下载管理器(离线播放) ──────────────────────────────────────────────
  val downloadDatabase: DownloadDatabase = Room.databaseBuilder(
    appContext,
    DownloadDatabase::class.java,
    "download.db",
  ).addMigrations(DownloadDatabase.MIGRATION_2_1).build()
  val downloadStorage: DownloadStorage = DownloadStorage(appContext)
  val downloadEngine: DownloadEngine = DownloadEngine(downloadHttpClient)
  val downloadUrlResolver: DownloadUrlResolver = DownloadUrlResolver(
    playbackRepository = playbackRepository,
    youtubePlaybackResolver = youtubePlaybackResolver,
    appSettingsStore = appSettingsStore,
  )
  val downloadManager: DownloadManager = DownloadManager(
    appContext = appContext,
    dao = downloadDatabase.downloadDao(),
    storage = downloadStorage,
    urlResolver = downloadUrlResolver,
    engine = downloadEngine,
    thumbnailClient = downloadHttpClient,
    json = json,
    // 下载完成自动存档进「下载」播放列表(见 DownloadManager.finalizeGroup)。
    playlistStore = youtubePlaylistStore,
  )

  /**
   * 启动清理 YouTube 账号存储：只有已保存凭据确实失效时才丢弃（开关关闭状态保留凭据）。
   * fire-and-forget；失效时日志只记结果，不打印 cookie 值。
   */
  fun sanitizeYoutubeAccountOnStartup() {
    applicationScope.launch {
      runCatching { youtubeAccountStore.discardIfInvalid() }
        .onSuccess { discarded ->
          if (discarded) Log.i(LogTag, "youtube account discarded (stored credentials invalid)")
        }
        .onFailure { error -> Log.w(LogTag, "youtube account sanitize failed: ${error.message}") }
    }
  }

  /**
   * 预热 api.bilibili.com 连接:启动后后台发一个轻量请求(BuvidSpi — 未登录可用,body 小,
   * 顺便预拉 buvid 种子),把 DNS+TCP+TLS 握手提前做完,连接进 OkHttp 连接池保留 ~5min。
   * 之后首开 UP 主主页等接口省掉冷建连的几百毫秒。HTTP/2 下同 host 后续请求复用此连接。
   * Fire-and-forget:失败静默,不影响 app 启动。
   *
   * 与视频流 CDN 优选不同 — 接口域名固定(api.bilibili.com),无多 CDN 候选可挑,
   * 这里只暖连接池,不选节点。
   */
  fun warmupApiConnection() {
    applicationScope.launch {
      val startedNs = System.nanoTime()
      runCatching { apiClient.getJson(BiliApiEndpoints.BuvidSpi) }
        .onSuccess {
          val elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedNs)
          Log.i(LogTag, "api warmup ok: ${elapsedMs}ms (connection pooled for api.bilibili.com)")
        }
        .onFailure { error -> Log.w(LogTag, "api warmup failed: ${error.message}") }

      // 预热 buvid3/4:spi 拿 b_3/b_4 → activateBuvid 激活 → 存盘。这样用户首进 UP 主页前
      // buvid 已激活且服务端有秒级采信窗口,SpaceProfileRepository.fetchAccInfo 直接命中缓存,
      // 资料/粉丝数首进即加载,不再因 buvid 冷启动被判 452 空白。fire-and-forget,失败静默。
      runCatching { SpaceHttpSupport.ensureBuvidCookies(sessionStore, apiClient) }
        .onSuccess { (buvid3, buvid4) ->
          Log.i(LogTag, "buvid warmup ok: hasBuvid3=${!buvid3.isNullOrBlank()} hasBuvid4=${!buvid4.isNullOrBlank()}")
        }
        .onFailure { error -> Log.w(LogTag, "buvid warmup failed: ${error.message}") }

      // 预热 YouTube 真实会话(sw.js_data + 首页 cookie):feed 首屏 /browse 不再阻塞 ~3s 会话建立
      // (冷启动 RSS 全 404 时这段在动态关键路径上)。fire-and-forget,失败静默(下次请求仍会惰性建立)。
      runCatching { youtubeInnerTubeClient.warmupSession() }
        .onSuccess { Log.i(LogTag, "youtube session warmup ok") }
        .onFailure { error -> Log.w(LogTag, "youtube session warmup failed: ${error.message}") }
    }
  }

  /**
   * P11-176:预热 WebDAV 主机连接(已配置才做)。
   *
   * 真机 `logs_live_20260922_234839.log`:`cf.19961226.xyz`(Cloudflare 前)空闲后第一笔请求
   * **8.9s 超时**、第二笔 **15.0s 超时**,而紧接着第三次 6.7s 成、第四次 1.3s —— 边缘/源站冷启,
   * 不是网络不通。备份/还原/保存配置都要先 ping 一次,冷启成本全砸在用户按键那一下 ⇒ 启动后台
   * 先打一枪(与 [warmupApiConnection] 同款 fire-and-forget),把 DNS+TCP+TLS 与边缘冷启挪到
   * 播放之外;之后用户的探测第一档(8s)即可命中热连接(实测 1.3s)。
   *
   * 未配置 WebDAV 时直接跳过(不打扰用户网络)。失败静默 —— 逐次尝试的码/异常在
   * [WebDavRepository.WebDavLogTag] 日志里。
   */
  fun startWebDavPrewarm() {
    applicationScope.launch {
      val cfg = runCatching { webdavConfigStore.config.first() }.getOrNull()
      if (cfg == null || !cfg.isConfigured) {
        Log.i(LogTag, "webdav prewarm skipped (未配置)")
        return@launch
      }
      val started = System.currentTimeMillis()
      val ok = runCatching { webdavBackupService.ping(cfg.url, cfg.username, cfg.password) }
        .getOrDefault(false)
      Log.i(
        LogTag,
        "webdav prewarm ${if (ok) "ok" else "failed"}: ${System.currentTimeMillis() - started}ms " +
          "url=${cfg.url}(逐次码/异常见 ${WebDavRepository.WebDavLogTag})",
      )
    }
  }

  /**
   * 每次 app 重启刷新 TVBox 站点配置与 IPTV 频道列表(远端推荐清单/m3u 会变):
   * - TVBox 强制重拉 config(忽略 5min TTL),刷新后首搜即用最新站点;
   * - IPTV 强制重拉 m3u 更新进程内缓存,后续直播页/播放器/判活扫描共用这份最新列表。
   * fire-and-forget,失败静默(IPTV 保留同源旧缓存;未配置直接跳过)。
   */
  fun refreshTvboxAndIptvOnStartup() {
    applicationScope.launch {
      runCatching { tvboxRepository.refreshNow() }
        .onFailure { error -> Log.w(LogTag, "tvbox startup refresh failed: ${error.message}") }
    }
    applicationScope.launch {
      runCatching { iptvRepository.refresh() }
        .onSuccess { count -> Log.i(LogTag, "iptv startup refresh ok: channels=$count") }
        .onFailure { error -> Log.w(LogTag, "iptv startup refresh failed: ${error.message}") }
    }
  }

  /**
   * 启动后台 IPTV 源判活扫描(见 docs/iptv-feasibility.md 三期):延迟 15s 避开冷启动
   * 图片/接口流量高峰,然后对多源频道廉价 m3u8 探活(约 50 MB/千频道,KB 级 GET),
   * 结果写 [iptvSourceProbeStore] 供 TV 列表/播放器活源前置复用。fire-and-forget:
   * 未配置源时 getChannels 返回空自然退出;失败静默(列表/截帧路径不受影响)。
   */
  fun startIptvSourceProbe() {
    applicationScope.launch {
      delay(IptvProbeStartupDelayMs)
      runCatching { iptvSourceProber.sweepOnce() }
        .onFailure { error -> Log.w(LogTag, "iptv source probe failed: ${error.message}") }
    }
  }

  /**
   * P11-126:启动后台预热 harvest 采集 WebView(见 [YoutubeSabrHarvester.prewarm])。
   *
   * 真机 09-19:harvest WebView 的冷启(建实例 + 加载 youtube.com 首页建立浏览上下文)实测 **10.9s**,
   * 而它整段都落在起播预算里(PO token 铸造 9.3s + player js 4.4s 之后才轮到它)⇒ watch 页还没开始
   * 加载预算就到期,整条 launch 被取消,连已建好的 NewPipe 兜底会话也一起丢弃,用户黑屏 ~99s。
   * 把冷启挪到播放之外,harvest 就只剩「导航 watch 页等捕获」那 1~2s。
   *
   * **只在「WEB-SABR 优先」档做**:只有这一档 harvest 在起播关键路径上(该档 90s 预算就是为它给的);
   * SABR/DASH 档的 harvest 只做很晚的兜底,多等几秒无所谓 —— 不给不用它的用户白起一个 WebView +
   * 拉一次首页(~1.4MB)。用户切档后重启即生效。
   *
   * **时机(P11-254,真机 2026-10-12 修正)**:旧值是「进程启动后 8s」,实测那正撞在自家启动最挤的
   * 窗口(启动后 10~15s 主线程连跳 246~287 帧)⇒ 用户一按键就输入分发超时 ANR、应用被关、重启又撞,
   * 40 秒连崩三次。现在改成「UI 上屏 + [YoutubeHarvestPrewarmSettleMs] 稳定窗口 + 挑一个用户没在按
   * 遥控器、也没在播视频的空档」(见 [AppActivitySignal]);等不到空档就等到上限照做,绝不让
   * 「WEB-SABR 优先」档的首次起播自己付冷启。
   *
   * fire-and-forget,失败静默(与 [warmupApiConnection] / [startIptvSourceProbe] 同款)。
   */
  /**
   * P11-254:UI 首个窗口获得焦点时由 `MainActivity` 调用 = 「启动已上屏」基准打点。
   * 只喂给 [AppActivitySignal],供启动后台任务(harvest 预热)判断启动是否已稳定。
   */
  fun markUiReady() {
    AppActivitySignal.markUiReady()
  }

  fun startYoutubeHarvestPrewarm() {
    applicationScope.launch {
      val priority = runCatching { appSettingsStore.settings.first().youtubeDeliveryPriority }.getOrNull()
      // P11-382: Pipe 优先档 —— 预热 PipePipe 原版链（常驻 WebView 运行时 + 全局 Local DOM PO minter
      // + 预热的 WebView ejs decoder）；不再走 watch 页 harvest。仍等启动稳定后执行避启动高峰。
      if (priority == YoutubeDeliveryPriority.Pipe) {
        AppActivitySignal.awaitStartupSettled(YoutubeHarvestPrewarmSettleMs)
        Log.i(LogTag, "youtube pipe prewarm start: 常驻 WebView + Local DOM PO minter + ejs decoder")
        val t0 = System.currentTimeMillis()
        youtubeSharedWebViewRuntime.warmUp()
        youtubePipePoTokenProvider.warmUp()
        runCatching { youtubePipeDecoder.prewarm() }
          .onSuccess { Log.i(LogTag, "youtube pipe prewarm done: ${System.currentTimeMillis() - t0}ms") }
          .onFailure { error -> Log.w(LogTag, "youtube pipe prewarm failed: ${error.message}") }
        return@launch
      }
      if (priority != YoutubeDeliveryPriority.WebSabr) {
        Log.i(LogTag, "youtube harvest prewarm skipped (priority=$priority,只有 WEB-SABR/Pipe 优先档在关键路径上)")
        return@launch
      }
      // P11-254:不再「进程启动 8s 就跑」——等 UI 真的上屏、启动那波首屏请求落地,再挑一个用户没在动
      // 的空档开跑(见 [AppActivitySignal] 的起因注释:旧时机正是启动最挤的窗口,实测连崩三次)。
      AppActivitySignal.awaitStartupSettled(YoutubeHarvestPrewarmSettleMs)
      var waitedMs = 0L
      while (waitedMs < YoutubeHarvestPrewarmIdleWaitMaxMs &&
        !AppActivitySignal.isIdle(YoutubeHarvestPrewarmKeyQuietMs)
      ) {
        delay(YoutubeHarvestPrewarmIdlePollMs)
        waitedMs += YoutubeHarvestPrewarmIdlePollMs
      }
      // 等到上限仍不空闲也照做(不让「WEB-SABR 优先」档的首次起播自己付 10.9s 冷启 —— P11-126 那
      // 次黑屏 99s 的成因)。这条分支只在日志里留痕,便于后续判读到底等了多久。
      Log.i(
        LogTag,
        "youtube harvest prewarm start: 启动已稳定,等空闲 ${waitedMs}ms" +
          if (waitedMs >= YoutubeHarvestPrewarmIdleWaitMaxMs) "(超时,照做)" else "",
      )
      runCatching { youtubeSabrHarvester.prewarm() }
        .onSuccess { ms -> if (ms != null) Log.i(LogTag, "youtube harvest prewarm ok: ${ms}ms") }
        .onFailure { error -> Log.w(LogTag, "youtube harvest prewarm failed: ${error.message}") }
    }
  }

  /**
   * P11-154(只读取证,零行为影响):探一次**真实浏览会话的活文档**里有没有 `window.ytAtN` / `EVENT_ID`。
   *
   * 要回答的悬案:P11-103 记的「移动 UA 抓 watch 页拿不到 ytAtN」是从 **OkHttp 302 后的 HTML** 推的,
   * 而 MWEB 是 Polymer SPA——**启动后的活文档**与初始 HTML 不是一回事,从没测过。这条答案决定
   * P11-154 的下一轮该把页面上下文的**供给源**换成活文档还是别的。
   *
   * 真实浏览会话是懒加载的(首次 /player 才建),故这里等它起来:每 [PageContextProbeIntervalMs] 探一次,
   * 最多 [PageContextProbeAttempts] 次。只读、不导航、不建会话(见 [YoutubeBrowserSession.peekPageContext])。
   */
  fun startYoutubePageContextProbe() {
    applicationScope.launch {
      repeat(PageContextProbeAttempts) {
        delay(PageContextProbeIntervalMs)
        val result = runCatching { youtubeBrowserSession.peekPageContext() }.getOrNull()
        if (result != null) {
          Log.i(LogTag, "armA probe(live session): $result")
          return@launch
        }
      }
      Log.i(LogTag, "armA probe(live session): 无活会话/不在 youtube 域 → 本轮未取到")
    }
  }

  private companion object {
    const val LogTag = "BiliWarmup"
    /** IPTV 判活扫描的启动延迟:避开冷启动图片/接口流量高峰再动网络。 */
    const val IptvProbeStartupDelayMs = 15_000L
    /**
     * P11-254:harvest 预热在「UI 上屏」之后还要再等多久。
     *
     * 旧值(P11-126)是「进程启动后 8s」,真机 2026-10-12 实测那正撞在自家启动最挤的窗口:启动后
     * 10~15s 主线程连跳 246~287 帧(4~5s),harvest 的主线程冷启(7029ms)压上去 ⇒ 一按键就 ANR。
     * 改成从「UI 真的上屏」起算、等首屏那波请求落地之后再动手。
     */
    const val YoutubeHarvestPrewarmSettleMs = 20_000L
    /** P11-254:起跑前要求「距上次按键 ≥ 这么久」(用户此刻没在按遥控器)。 */
    const val YoutubeHarvestPrewarmKeyQuietMs = 3_000L
    /** P11-254:等空闲窗口的轮询间隔。 */
    const val YoutubeHarvestPrewarmIdlePollMs = 2_000L
    /** P11-254:最多让这么久;到点照做(不让「WEB-SABR 优先」档首次起播自己付 10.9s 冷启)。 */
    const val YoutubeHarvestPrewarmIdleWaitMaxMs = 2 * 60_000L
    /** P11-154:活文档探针的尝试次数 × 间隔(等真实浏览会话起来;每次 5s,共 ~60s)。 */
    const val PageContextProbeAttempts = 12
    const val PageContextProbeIntervalMs = 5_000L
  }
}
