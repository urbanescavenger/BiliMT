package com.kirin.mt.core.player

import android.util.Log
import com.kirin.mt.core.network.BiliApiClient
import com.kirin.mt.core.network.BiliApiEndpoints
import com.kirin.mt.core.network.BiliNetworkException
import com.kirin.mt.core.network.asObjectOrNull
import com.kirin.mt.core.network.string
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.delay
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import okhttp3.HttpUrl.Companion.toHttpUrl

internal class AirJumpRepository(
  private val apiClient: BiliApiClient,
) {
  /**
   * 按 bvid(+cid) 缓存拉到的段。仅成功结果（含「真无段」的空数组）才缓存，
   * 网络失败不缓存、允许下次重试。作用：
   * 1) 二次进入播放器秒回（复用首次成功结果）；
   * 2) 冷连接首击即使慢/失败，靠重试兜住，不会整次播放无段。
   */
  private val segmentsCache = ConcurrentHashMap<String, List<AirJumpSegment>>()

  suspend fun getAirJumpSegments(bvid: String, cid: Long = 0L): List<AirJumpSegment> {
    if (bvid.isBlank()) return emptyList()
    // 社区版接口必须按 BV+分P 查询，缺 cid 会直接 400。cid 0→真实值的过渡里不请求也不缓存，
    // 播放器的效果键会在 cid 解析出来后重启再拉（与 P11-324 的分P过滤同一机制）。
    if (cid <= 0L) {
      Log.d(LogTag, "skip until cid resolved: bvid=$bvid")
      return emptyList()
    }
    // 多分P视频的段按 cid 归属：只按 bvid 缓存会把别的分P的段套到当前分P上。
    val cacheKey = "$bvid+$cid"
    segmentsCache[cacheKey]?.let { cached ->
      Log.d(LogTag, "hit cache: bvid=$bvid cid=$cid segments=${cached.size}")
      return cached
    }

    val totalAttempts = AirJumpRetryAttempts + 1
    var lastError: Throwable? = null
    repeat(totalAttempts) { attempt ->
      // 目前只有社区版一个节点；保留轮换结构，节点新增/恢复时只改 AirJumpServers。
      val server = AirJumpServers[attempt % AirJumpServers.size]
      try {
        val segments = fetchSegments(server, bvid = bvid, cid = cid)
        // 成功（含 200 + 空数组「真无段」）都缓存，避免同一视频反复请求冷连接。
        segmentsCache[cacheKey] = segments
        Log.i(
          LogTag,
          "loaded segments: bvid=$bvid cid=$cid server=${server.host} segments=${segments.size} " +
            "(attempt=${attempt + 1}/$totalAttempts)",
        )
        return segments
      } catch (error: kotlinx.coroutines.CancellationException) {
        // 协程被取消(Compose 效果重启/scope 离开)不是网络错误,重抛让它立刻死,
        // 别当可重试错误吞掉——retry 的 delay 会立刻再抛,徒增 "scope left" 日志噪音。
        throw error
      } catch (error: BiliNetworkException) {
        lastError = error
        if (error.statusCode in 400..499) {
          // 400 invalid_video / 404 等都表示请求本身无效：重试无意义，且 404 不再是「无段」，
          // 不能像旧接口那样缓存空列表（否则一次故障会把这个视频永久标成无段）。
          Log.w(
            LogTag,
            "client error bvid=$bvid cid=$cid server=${server.host} " +
              "status=${error.statusCode}, give up without caching",
            error,
          )
          return emptyList()
        }
        if (attempt < AirJumpRetryAttempts) {
          Log.w(
            LogTag,
            "fetch failed (attempt=${attempt + 1}/$totalAttempts) bvid=$bvid cid=$cid " +
              "server=${server.host} status=${error.statusCode}, retrying",
            error,
          )
          delay(AirJumpRetryDelayMs)
        }
      } catch (error: Throwable) {
        lastError = error
        if (attempt < AirJumpRetryAttempts) {
          Log.w(
            LogTag,
            "fetch error (attempt=${attempt + 1}/$totalAttempts) bvid=$bvid cid=$cid " +
              "server=${server.host}, retrying",
            error,
          )
          delay(AirJumpRetryDelayMs)
        }
      }
    }
    Log.w(
      LogTag,
      "fetch failed after $totalAttempts attempts across ${AirJumpServers.size} nodes: " +
        "bvid=$bvid cid=$cid",
      lastError,
    )
    throw lastError ?: IllegalStateException("air jump fetch failed: bvid=$bvid cid=$cid")
  }

  private suspend fun fetchSegments(server: AirJumpServer, bvid: String, cid: Long): List<AirJumpSegment> {
    val url = server.url.toHttpUrl().newBuilder()
      .addQueryParameter("bv", bvid)
      .addQueryParameter("cid", cid.toString())
      .build()
      .toString()

    val root = apiClient.getJson(url = url, callTimeoutMs = AirJumpRequestTimeoutMs)
    return (root as? JsonArray)
      ?.mapNotNull { element -> element.asObjectOrNull()?.toAirJumpSegment(expectedBvid = bvid) }
      ?.filter { segment -> segment.durationMs > 0L }
      ?.sortedBy(AirJumpSegment::startMs)
      .orEmpty()
  }

  /**
   * 社区版返回行：`{videoID, startTime, endTime, category, actionType, UUID}`，时间是秒（数字）。
   * 服务端已按 bv+cid 过滤；这里再核对 videoID/actionType/category，防上游字段变化把
   * 静音段、整片标记或别的分P的段当成跳过段。
   */
  private fun JsonObject.toAirJumpSegment(expectedBvid: String): AirJumpSegment? {
    val videoId = string("videoID")
    if (videoId.isNotBlank() && videoId != expectedBvid) return null
    if (string("actionType").ifBlank { "skip" } != "skip") return null
    val category = string("category")
    if (category !in AirJumpCategories) return null
    val startSeconds = string("startTime").toDoubleOrNull() ?: return null
    val endSeconds = string("endTime").toDoubleOrNull() ?: return null
    val startMs = (startSeconds * 1000.0).toLong().coerceAtLeast(0L)
    val endMs = (endSeconds * 1000.0).toLong().coerceAtLeast(0L)
    if (endMs <= startMs) return null
    return AirJumpSegment(
      id = string("UUID").ifBlank { "$category:$startMs:$endMs" },
      category = category,
      startMs = startMs,
      endMs = endMs,
    )
  }

  private data class AirJumpServer(val url: String) {
    val host: String
      get() = runCatching { url.toHttpUrl().host }.getOrDefault(url)
  }

  private companion object {
    const val LogTag = "BiliMT:AirJump"

    // 与旧版请求的 5 个分类保持一致；社区版接口返回全部分类，需在客户端过滤。
    val AirJumpCategories = listOf("sponsor", "intro", "outro", "interaction", "selfpromo")

    // 上游 hanydd/BilibiliSponsorBlock 已于 2026-12-04 停服并清空仓库，旧节点
    // (bsbsb.top / bsbsb.cc / 103.236.70.57) 全部失效；改用社区维护版节点。
    val AirJumpServers = listOf(
      AirJumpServer(BiliApiEndpoints.AirJumpSegments),
    )
    // 分段请求用 6s 超时；共享客户端 15s 太长，节点变慢时会拖住整次拉取。
    const val AirJumpRequestTimeoutMs = 6_000L
    const val AirJumpRetryAttempts = 2
    const val AirJumpRetryDelayMs = 1_500L
  }
}
