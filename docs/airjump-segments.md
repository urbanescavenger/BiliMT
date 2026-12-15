# 空降助手（B站 SponsorBlock）分段加载

## 1. 现象（P11-324，2026-11）

用户反馈「跳过广告有些加载不出」。

真机日志（`Y:\download\bilitv\logs`）里可见两类问题：

1. **单节点超时**：`BiliMT:AirJump: fetch error ... java.io.InterruptedIOException: timeout`，
   三次尝试间隔约 16s（共享 OkHttp 客户端 `callTimeout=15s`），三次都打同一个
   `https://bsbsb.top`，全失败后整场无段。历史日志 09-24、09-30、10-31、11-13 均有同签名。
2. **多分P串段**：请求只带 `videoID=<bvid>`，镜像会返回该视频**所有分P**的段。
   2026-11-13 BV1pg4x61Ek4 实际播放 cid=43478355586，拿到两段：
   `970.611–1186.638`（属于 cid=43425531891）与 `1016.331–1186.365`（本分P），
   播放器会从 970s 就开始跳，提前砍掉约 46s 正片。

P11-324 的修法是：按 `bvid+cid` 缓存与请求、6s 超时、primary → alias → IP mirror 轮换。

## 2. 旧服务端事实（2026-11-14 实测，已失效）

- `https://bsbsb.top/api/skipSegments`（官方 primary）、`https://bsbsb.cc`（官方 alias）、
  `http://103.236.70.57:9876`（官方 IP mirror）三者当时都可用，返回结构一致。
- 支持 `&cid=<cid>` 过滤，只返回该分P的段；响应里每段也自带 `cid` 字段。
- 无段时镜像返回 `200 []`（官方 SponsorBlock 是 404），两者都要按「真无段」处理。
- 节点列表来源：BilibiliSponsorBlock 扩展 `ota/servers.json`；分段请求 6s 超时。

## 3. 上游停服与新源（P11-348，2026-12-05）

2026-12-04，`hanydd/BilibiliSponsorBlock` 因合规通知停止维护并下架：仓库源码/文档/发布包
全部清理，只剩一页停止维护公告，配套服务端彻底停止。2026-12-05 实测：

| 旧节点 | 结果 |
| --- | --- |
| `https://bsbsb.top/api/skipSegments` | nginx 404（API 路径已无；apex 直接连不上） |
| `https://bsbsb.cc` | DNS 解析失败 |
| `http://103.236.70.57:9876` | nginx 404 |

**静默失效**：旧代码把 HTTP 404 当「该视频无段」并缓存空列表（`AirJumpRepository`）。
停服后第一个节点返回的是 nginx HTML 404，于是每个视频都「成功」拿到 0 段并缓存，
日志只写 `segments=0`，看起来像正常无标注。换源时同时去掉了「404 = 无段」语义。

改用社区维护版：`yingluom/BilibiliSponsorBlock` 的 `community-maintained` 分支
（非官方，2026-12-05 发布 `community-0.18.0-r2`）。其 `ota/servers.json` 目前只有一个节点：

```
https://bili-community-segments-pilot-20261205.young-heart-7bbd.workers.dev/community
```

只读接口与旧接口不同：

```
GET {base}/api/segments?bv=<BVID>&cid=<CID>
```

- **必须带真实 cid**（cid=0 → `400 {"error":"invalid_video"}`）。
- 返回数组，每行：`{videoID, startTime, endTime, category, actionType, UUID}`，
  时间是**秒（数字）**，不是旧的 `segment:[start,end]`。
- 无段返回 `200 []`。
- 返回全部分类与动作（`skip`/`mute`/`poi`/`full`），需客户端自行过滤：
  只取 `actionType=skip` 且分类属于 `sponsor/intro/outro/interaction/selfpromo`。
- 数据是 2026-11-22 快照，声明「历史标注分批恢复」，覆盖尚不完整；
  新标注从 2026-12-05 起重新累积。
- 数据许可 CC BY-NC-SA 4.0，关于页「第三方开源库」补了署名条目。

## 4. 改动

- `AirJumpRepository`：
  - 按 `bvid+cid` 缓存；`cid<=0` 时不请求也不缓存（播放器 effect 会在 cid 解析后重启再拉）。
  - 请求改为 `bv` + `cid` query；解析新行格式并本地过滤 `actionType`/分类。
  - 4xx 一律不缓存、不重试（400 无效 cid；404 不再表示「无段」）。
  - 仅 5xx / 网络异常保留重试，单次请求 `callTimeout=6000ms`。
  - 日志带 `cid=` 与 `server=<host>`。
- `BiliApiEndpoints`：`SponsorBlockSkipSegments` 换成社区版只读接口 `AirJumpSegments`。
- 关于页（TV 右面板 + 移动端）「第三方开源库」新增 `BilibiliSponsorBlock 社区版` 署名。
- 播放器 AirJump effect 的键与落状态校验（TV/Mobile 两端）沿用 P11-324，不改。

## 5. 验收

- 有标注视频（如 `BV1eBCKYWEc9` cid=27476362338）日志应出现
  `loaded segments: bvid=... cid=... server=bili-community-segments-pilot-...workers.dev segments=N`。
- 无标注视频返回 `200 []` 后缓存空列表，二次进入秒回。
- cid 尚未解析时日志为 `skip until cid resolved`，随后 cid 就绪会重新拉取。
- 服务端故障（5xx/超时）不应把视频永久缓存成「无段」；恢复后可重试成功。
