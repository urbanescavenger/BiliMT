package com.kirin.mt.core.network

import android.util.Log
import com.kirin.mt.core.settings.AppSettings
import com.kirin.mt.core.settings.AppSettingsStore
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * IPTV 频道模型。一个频道 = 频道名 + logo + 分组 + 镜像源 URL 列表。
 * 同名频道（多个镜像 URL）合并成一个频道，播放器里可切换源。
 */
data class IptvChannel(
  val name: String,
  val logo: String,
  val group: String,
  val urls: List<String>,
)

/**
 * IPTV 数据仓库：拉取配置的 m3u 播放列表 URL，解析成频道列表。
 * 与 [LiveRepository]（B站 API）完全独立 —— 无 B站 API、无 WBI 签名、无 cookie，
 * 只是对远程 m3u 文本做一次 GET + 解析。
 *
 * 源地址来自 [AppSettingsStore.iptvSourceUrl]（设置页配置）。
 */
class IptvRepository(
  private val client: OkHttpClient,
  private val appSettingsStore: AppSettingsStore,
) {
  private val fetchMutex = Mutex()
  /** 进程内频道缓存(按源地址+账号密码取键);每次重启由 AppContainer 强制刷新一次。 */
  private var cachedKey: String? = null
  private var cachedChannels: List<IptvChannel> = emptyList()

  private fun sourceKey(url: String, username: String, password: String): String =
    "$url|$username|$password"

  /**
   * 取 IPTV 频道列表。默认命中进程内缓存(启动时已刷新);[forceRefresh]=true 强制重拉远端
   * (设置保存/用户手动刷新列表/启动刷新),失败时保留同源旧缓存不清空列表。
   */
  suspend fun getChannels(forceRefresh: Boolean = false): List<IptvChannel> {
    val settings = appSettingsStore.settings.first()
    val url = settings.iptvSourceUrl
    if (url.isBlank()) {
      Log.w(LogTag, "getChannels: url blank -> empty")
      return emptyList()
    }
    val key = sourceKey(url, settings.iptvSourceUsername, settings.iptvSourcePassword)
    if (!forceRefresh) {
      val cached = synchronized(this) { if (cachedKey == key) cachedChannels else null }
      if (cached != null) return cached
    }
    return fetchMutex.withLock {
      if (!forceRefresh) {
        val cached = synchronized(this) { if (cachedKey == key) cachedChannels else null }
        if (cached != null) return@withLock cached
      }
      val body = fetchM3uBody(url, settings)
      if (body == null) {
        val stale = synchronized(this) {
          if (cachedKey == key && cachedChannels.isNotEmpty()) cachedChannels else null
        }
        if (stale != null) {
          Log.w(LogTag, "getChannels: refresh failed, keep cached channels=${stale.size}")
          return@withLock stale
        }
        return@withLock emptyList()
      }
      val channels = parseM3u(body)
      synchronized(this) {
        cachedKey = key
        cachedChannels = channels
      }
      Log.i(
        LogTag,
        "getChannels: url=$url body=${body.length} channels=${channels.size} forceRefresh=$forceRefresh",
      )
      channels
    }
  }

  /** 启动/手动刷新:强制重拉远端 m3u 并更新缓存,返回最新频道数(失败返回旧缓存数或 0)。 */
  suspend fun refresh(): Int = getChannels(forceRefresh = true).size

  private suspend fun fetchM3uBody(url: String, settings: AppSettings): String? =
    // 阻塞 OkHttp 调用必须切 IO 线程,否则主线程协程(LaunchedEffect/rememberCoroutineScope)
    // 直接 execute() 会抛 NetworkOnMainThreadException。
    withContext(Dispatchers.IO) {
      try {
        val requestBuilder = Request.Builder()
          .url(url)
          .header("User-Agent", BiliHeaders.UserAgent)
        // 配置了账号则带 Basic Auth(密码可选)。
        if (settings.iptvSourceUsername.isNotBlank()) {
          requestBuilder.header(
            "Authorization",
            Credentials.basic(settings.iptvSourceUsername, settings.iptvSourcePassword),
          )
        }
        client.newCall(requestBuilder.build()).execute().use { response ->
          if (!response.isSuccessful) {
            Log.w(LogTag, "getChannels: url=$url http=${response.code} -> empty")
            null
          } else {
            response.body?.string()
          }
        }
      } catch (error: Exception) {
        Log.w(LogTag, "getChannels: url=$url failed: ${error.javaClass.simpleName}: ${error.message}")
        null
      }
    }

  /**
   * 校验 IPTV 源连通性(设置保存时调用)。
   * 返回 true=可达(2xx),false=不可达/网络错误/未配置。
   *
   * 探测统一走 GET + 短超时(独立 [probeTimeoutSeconds] 的临时 client,不复用
   * download 的 300s read 超时)。原因:
   * 1. 有些源服务器(如 cf.19961226.xyz/iptv/)对 HEAD 直接挂起不响应,只回 GET;
   *    若先 HEAD 再回退,HEAD 会卡满 300s 才轮到 GET,保存像死掉 → 误报"连接失败"。
   * 2. GET 只判响应码不读 body,代价与 HEAD 相当,且对"只回 GET"的服务器一步到位。
   * 3. 短超时保证失败快速回吐,不会让设置页干等。
   */
  suspend fun checkSourceReachable(url: String, username: String, password: String): Boolean {
    if (url.isBlank()) {
      Log.w(LogTag, "checkSourceReachable: url blank -> false")
      return false
    }
    val requestBuilder = Request.Builder()
      .url(url)
      .header("User-Agent", BiliHeaders.UserAgent)
    if (username.isNotBlank()) {
      requestBuilder.header("Authorization", Credentials.basic(username, password))
    }
    val probeClient = client.newBuilder()
      .connectTimeout(probeTimeoutSeconds, TimeUnit.SECONDS)
      .readTimeout(probeTimeoutSeconds, TimeUnit.SECONDS)
      .writeTimeout(probeTimeoutSeconds, TimeUnit.SECONDS)
      .build()
    // 阻塞 execute() 切 IO 线程,避免主线程协程抛 NetworkOnMainThreadException。
    return withContext(Dispatchers.IO) {
      try {
        val ok = probeClient.newCall(requestBuilder.get().build()).execute().use { it.isSuccessful }
        Log.i(LogTag, "checkSourceReachable: url=$url reachable=$ok")
        ok
      } catch (error: Exception) {
        Log.w(LogTag, "checkSourceReachable: url=$url failed: ${error.javaClass.simpleName}: ${error.message}")
        false
      }
    }
  }

  /**
   * 解析 m3u 播放列表文本。处理样例（tmp/result.m3u）实测的坑：
   * 1. 同名频道多个镜像 URL → 合并成一个频道（urls 列表），非去重丢弃。
   * 2. 伪频道（名是时间戳，如 "2026-08-11 03:13:08"）→ 跳过。
   * 3. rtmp:// 流（ExoPlayer 不支持）→ 过滤。
   * 4. URL 的 query 串（?zzhed 等取流参数）→ 原样保留。
   */
  internal fun parseM3u(content: String): List<IptvChannel> {
    val channels = LinkedHashMap<String, IptvChannel>()
    var pendingName = ""
    var pendingLogo = ""
    var pendingGroup = ""
    var pendingUrl: String? = null

    for (rawLine in content.lineSequence()) {
      val line = rawLine.trim()
      when {
        line.startsWith("#EXTINF") -> {
          pendingLogo = Regex("tvg-logo=\"([^\"]*)\"").find(line)?.groupValues?.get(1) ?: ""
          pendingGroup = Regex("group-title=\"([^\"]*)\"").find(line)?.groupValues?.get(1) ?: ""
          pendingName = line.substringAfterLast(",").trim()
          pendingUrl = null
        }
        line.startsWith("#") -> Unit // 其它指令（#EXTM3U 等）忽略
        line.isNotBlank() -> {
          // 这是 URL 行，归属上一条 #EXTINF。
          val url = line
          if (pendingUrl == null) {
            pendingUrl = url
            // 过滤 rtmp（ExoPlayer 不支持）与伪频道（名是时间戳）。
            if (!url.startsWith("rtmp://") && !isPseudoChannel(pendingName)) {
              val existing = channels[pendingName]
              if (existing != null) {
                channels[pendingName] = existing.copy(urls = existing.urls + url)
              } else {
                channels[pendingName] = IptvChannel(
                  name = pendingName,
                  logo = pendingLogo,
                  group = pendingGroup,
                  urls = listOf(url),
                )
              }
            }
          }
        }
      }
    }
    return channels.values.toList()
  }

  /** 伪频道：名是时间戳（如 "2026-08-11 03:13:08"），是源里的元数据行非真频道。 */
  private fun isPseudoChannel(name: String): Boolean =
    name.matches(Regex("\\d{4}-\\d{2}-\\d{2}.*"))

  /**
   * 连通性探测超时(秒)：源不可达时快速回吐，不复用 download 的 300s read 超时。
   * 不能太短——实测 cf.19961226.xyz/iptv/ 这类源 TTFB 可达 9s+、偶发 SSL 连接失败，
   * 10s 超时在真机网络下会误判"连接失败"。取 20s 兼顾慢源与快速回吐。
   */
  private companion object {
    const val probeTimeoutSeconds = 20L
    const val LogTag = "BiliMT:Iptv"
  }
}
