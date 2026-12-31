package com.kirin.mt.core.network

import android.util.Log
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ProxySelector
import java.util.concurrent.TimeUnit
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.brotli.BrotliInterceptor

class BiliHttpClientFactory {
  fun createApiClient(): OkHttpClient {
    return baseBuilder()
      // P11-394:真机 412 现场需要区分"直连还是走了代理、连的是哪个 IP"。
      // ApiConnectListener 只在新建连接时打一行(连接池复用不打),开销可忽略。
      .eventListener(apiConnectListener)
      // P11-393:非 2xx 的 B站响应此前完全不可见(BiliApiClient 没有任何日志),真机点视频
      // 失败时 UI 只显示 "Bilibili request failed with status 412",日志里查不到是哪个接口。
      // 这里统一记账:方法 + host + path + 状态码 + body 前 160 字(不含 Cookie/query,避免泄密)。
      // 放在 Brotli 外层(先 add = 最外层),peek 到的是解压后的 body。
      .addInterceptor { chain ->
        val response = chain.proceed(chain.request())
        if (!response.isSuccessful) {
          runCatching {
            val req = response.request
            val peek = response.peekBody(PeekBodyBytes).string()
              .replace('\n', ' ')
              .replace('\r', ' ')
            val hasSess = req.header("Cookie")?.contains("SESSDATA=") == true
            Log.w(
              ApiLogTag,
              "${req.method} ${req.url.host}${req.url.encodedPath} -> http=${response.code} " +
                "sess=$hasSess sysProxy=${describeSystemProxy(req.url)} body=${peek.take(160)}",
            )
          }
        }
        response
      }
      .addInterceptor(BrotliInterceptor)
      .addInterceptor { chain ->
        val request = chain.request()
        val omitReferer = request.header(BiliHeaders.OmitRefererHeader) == BiliHeaders.OmitRefererValue
        val builder = request.newBuilder()
          .removeHeader(BiliHeaders.OmitRefererHeader)
          .header("User-Agent", request.header("User-Agent") ?: BiliHeaders.UserAgent)
        if (omitReferer) {
          builder.removeHeader("Referer")
        } else {
          builder.header("Referer", request.header("Referer") ?: BiliHeaders.Referer)
        }
        val enriched = builder.build()
        chain.proceed(enriched)
      }
      .build()
  }

  fun createPlaybackClient(): OkHttpClient {
    return baseBuilder()
      // 流式拉流单次 OkHttp Call 跨整个分片(DASH)或整段视频(PGC progressive),不能被
      // baseBuilder 的 15s callTimeout 强切——那是为保护 getPlaybackInfo(走 apiClient)
      // 加的,playback client 继承它会导致单段下载 >15s 时 onPlayerError 卡在播放中段。
      // 0 = 禁用整调用上限;connect/read/write 仍各 15s(per-read 兜底,连接真死会报错)。
      .callTimeout(0, TimeUnit.SECONDS)
      .addInterceptor { chain ->
        val request = chain.request()
        val enriched = request.newBuilder()
          .header("User-Agent", request.header("User-Agent") ?: BiliHeaders.UserAgent)
          .header("Referer", request.header("Referer") ?: BiliHeaders.Referer)
          .header("Origin", request.header("Origin") ?: BiliHeaders.Origin)
          .build()
        chain.proceed(enriched)
      }
      .build()
  }

  /**
   * YouTube InnerTube 客户端。与 B 站 API client 的关键区别：不做 B 站 referer/UA 拦截器，
   * 由 InnerTubeClient 显式设置自己的 headers（referer 必须为 youtube.com）。
   */
  fun createYoutubeClient(): OkHttpClient {
    // P11-275:临时诊断(排查完删除)。此前 YouTube 链路只看到 429 / 重定向环,看不到解析到的 IP、
    // 实际连接地址与 HTTP 状态,无法区分 DNS 污染 / 出口节点 / 请求被拦。
    return baseBuilder()
      // P11-278:首次握手超时防护。真机 r2248 日志(`logs_live_20261026_224821.log`):
      // `youtubei.googleapis.com` 的首个 IPv6 地址(2001:4860:4845:400::)在 TCP/TLS 握手上卡满
      // 15s,而 baseBuilder 的 callTimeout **也是 15s** ⇒ OkHttp 还没轮到 DNS 里下一个 A/AAAA
      // 地址,整流就被取消(`SocketException: Socket closed`)→ SABR 的 getInfo 直接 timeout,
      // 落兜底 DASH;15s 后同一地址第二次只花 0.42s 就连上(瞬时抖动,不是坏 IP/污染)。
      // connectTimeout 管的是**单个路由**的建连 + TLS 握手(OkHttp 在 connectSocket 内完成 TLS),
      // 降到 5s 后同一次 call 内还有 ~10s 去试下一个地址;整体预算仍由 callTimeout=15s 兜住。
      .connectTimeout(YoutubeConnectTimeoutSeconds, TimeUnit.SECONDS)
      .dns(YoutubeNetDiag.dns)
      .eventListener(YoutubeNetDiag.listener)
      .build()
  }

  fun createDownloadClient(): OkHttpClient {
    return OkHttpClient.Builder()
      // P11-269:DNS 结果优选 + 坏 IP 短期拉黑。自建 WebDAV/IPTV 域名解析出多个 Cloudflare
      // 任播 IP,其中一个在特定网络会秒 RST;默认 Dns + 单次调用内重试会让阶梯重试全撞同一个
      // 坏 IP。eventListener 在 connectFailed 时按实际地址拉黑,后续 lookup 把它排到最后。
      // 同时补上 DNS/实际 IP 的日志(此前这一层没有可观测性)。
      .dns(HealthyDns)
      .eventListener(HealthyDnsEventListener())
      .connectTimeout(DownloadConnectTimeoutSeconds, TimeUnit.SECONDS)
      // readTimeout 300s→30s:每次 read 都重置,300s 意味着连接半死断流时下载要挂满 5 分钟
      // 才报错,UI 停在 Downloading 看着像卡死。30s 断流即抛错,由 UpdateDownloader 的
      // 断点续传重试接着传,不再整包重来。
      .readTimeout(DownloadReadTimeoutSeconds, TimeUnit.SECONDS)
      .writeTimeout(DownloadWriteTimeoutSeconds, TimeUnit.SECONDS)
      // callTimeout 不在这里加:整调用上限须按包大小动态给(慢网下 27.5MB 本来就要几分钟),
      // 由 UpdateDownloader 按每次下载 newBuilder() 覆盖。
      .build()
  }

  private fun baseBuilder(): OkHttpClient.Builder {
    return OkHttpClient.Builder()
      .connectTimeout(NetworkTimeoutSeconds, TimeUnit.SECONDS)
      .readTimeout(NetworkTimeoutSeconds, TimeUnit.SECONDS)
      .writeTimeout(NetworkTimeoutSeconds, TimeUnit.SECONDS)
      // cap 整个调用（含 body 读取）。OkHttp 的 readTimeout 按每次 read 重置，
      // 慢 drip 服务器（每 <15s 吐一个字节）会让 response.body.string() 永不返回、
      // getPlaybackInfo 无限挂死 → PGC 卡在 Loading。callTimeout 兜住整调用。
      .callTimeout(NetworkTimeoutSeconds, TimeUnit.SECONDS)
  }

  private val apiConnectListener = object : EventListener() {
    override fun connectStart(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy) {
      Log.i(
        ApiLogTag,
        "connect ${call.request().url.host} -> " +
          "${inetSocketAddress.hostString}:${inetSocketAddress.port} proxy=${describeProxy(proxy)}",
      )
    }
  }

  private companion object {
    const val ApiLogTag = "BiliMT:BiliApi"

    fun describeProxy(proxy: Proxy): String =
      if (proxy.type() == Proxy.Type.DIRECT) "direct" else "${proxy.type()}@${proxy.address()}"

    /** 请求失败时当前系统代理状态(覆盖连接池复用、connectStart 未触发的情况)。 */
    fun describeSystemProxy(url: HttpUrl): String = runCatching {
      val selected = ProxySelector.getDefault()?.select(url.toUri()).orEmpty()
      if (selected.isEmpty() || selected.all { it.type() == Proxy.Type.DIRECT }) {
        "direct"
      } else {
        selected.joinToString(",") { describeProxy(it) }
      }
    }.getOrDefault("?")

    /** 非 2xx 时 peek 的 body 上限(字节),只看前缀判断是 JSON 错误还是 HTML 风控页。 */
    const val PeekBodyBytes = 512L
    const val NetworkTimeoutSeconds = 15L
    /** YouTube 单个路由的建连+TLS 握手上限;必须明显小于 [NetworkTimeoutSeconds],留出换地址的余量。 */
    const val YoutubeConnectTimeoutSeconds = 5L
    const val DownloadConnectTimeoutSeconds = 30L
    const val DownloadReadTimeoutSeconds = 30L
    const val DownloadWriteTimeoutSeconds = 60L
  }
}
