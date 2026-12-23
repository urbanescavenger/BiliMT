# YouTube 匿名客户端探测与直链实测（RAK/TK 节点，2026-11-18）

> 本文记录在两台东京 VPS 上**以纯匿名 Python（OpenSSL 栈）**系统性探测 InnerTube 各客户端的实测结果、拉流测速方法与节流规律，核心发现：**IOS 客户端匿名即给全阶梯签名直链（含 4K），可作免 PO token 的 DASH 兜底候选** —— 补上 [youtube-stream-resolution.md](youtube-stream-resolution.md) §9.5 "2026-10 已没有客户端给出直链"结论的缺口。
>
> - 测试机：**RAC**（rak.19961226.xyz，107.148.76.33，PEG AS398993 东京）与 **TK**（45.143.235.110，xTom AS3258 东京），Debian 13，`python3` 标准库（urllib + cookiejar），无浏览器、无 WebView、无任何 Google 账号
> - 脚本：[scripts/youtube-anonymous-probe/](../scripts/youtube-anonymous-probe/)
> - 两台 IP 实测结果**逐项一致**（除吞吐速度），说明门控是**客户端维度**而非 IP 维度

---

## 1. 一句话结论

1. **IOS 客户端（clientName=IOS 20.10.4）匿名 POST `/player` → 16 条 adaptiveFormats 全部自带签名 url，阶梯 144p→2160p，最高 itag401（av01 4K 17.4Mbps）实拉成功**，另给 `hlsManifestUrl`（3840x2160 变体）——不需要 WebView / PO token / n 解密。
2. WEB 客户端的 TLS 指纹门控（alpha.29 结论）在 OpenSSL 栈上**复现**：`UNPLAYABLE: The page needs to be reloaded`；而 **IOS 客户端对非浏览器 TLS 不设防**（Python/OpenSSL 直接过）——推断 OkHttp 有戏，**待真机验证**。
3. 社区的 "Sign in to confirm you're not a bot" 在同一 IP 上**由客户端选择决定**：ANDROID_VR 必弹、ANDROID 不弹 —— 不是 IP 被封（两台机房 IP 的 watch 页匿名均干净）。
4. **测 YouTube 节点速度不能用 DASH 直链**：Google 对直链按码率逐连接 pacing（4K 17.4Mbps 的流单连接死贴 18.0Mbps，4 并发正好 ×4）；要用 **HLS 分段**（整文件直出无节流）。

## 2. 测试方法（可复现）

```
① warmup: GET https://www.youtube.com/watch?v=<id>  (桌面 UA, 收 cookie)
           GET https://www.youtube.com/              (抽 INNERTUBE_API_KEY / CLIENT_VERSION / VISITOR_DATA)
② POST /youtubei/v1/player?prettyPrint=false
   {context:{client:{clientName, clientVersion, hl,gl, visitorData}},
    videoId, contentCheckOk:true, racyCheckOk:true}
   头: Content-Type: application/json, 对应 UA, X-Goog-Visitor-Id, Origin: https://www.youtube.com
   (cookiejar 自动回传 cookie —— 无 cookie 时 WEB 客户端报 "page needs to be reloaded")
③ 判定: playabilityStatus / adaptiveFormats[].url / serverAbrStreamingUrl / hlsManifestUrl
④ 实拉: 对最高码率直链 Range/全量 GET 计时 → 验证真可播 + 测速
```

脚本用法（`scripts/youtube-anonymous-probe/`）：

```sh
python3 yt_play_test.py                 # 四路径判定: ANDROID_REEL / WEB / ANDROID / ANDROID_VR
python3 yt_speed_hd.py <videoId>        # 五客户端探测 → 选最高直链拉流 x3 → 4并发 → HLS 分段
python3 yt_speed_test.py aqz-KE-bpKQ    # itag18 全文件反复拉(无节流口径的基线)
```

## 3. 客户端探测矩阵（2026-11-18 实测，RAC/TK 两台一致）

视频 `dQw4w9WgXcQ`（4K 修复版）：

| 客户端 | version | 结果 |
|---|---|---|
| **ANDROID** | 20.44.38（无 key） | **OK**。混流 1（itag18 360p 直链）+ 分离 26 条 **SABR-only**（无 url），阶梯 144→2160 全量，`serverAbrStreamingUrl=Y` |
| **IOS** | 20.10.4 | ✅ **OK。分离 16 条全部直链**（直链=16），阶梯 144→2160，`hlsManifestUrl=Y`。最高 **itag401 av01 2160p 17400kbps clen=240334643**，实拉出字节 |
| TVHTML5_SIMPLY_EMBEDDED_PLAYER | 2.0 + embedUrl | **ERROR**（0 格式）—— 该免 token 老通道已死 |
| MWEB | 2.20261116.01.00 | **UNPLAYABLE** |
| TVHTML5 | 7.20241112.18.00 | **UNPLAYABLE** |
| **WEB**（web key + 新鲜 visitorData + cookie） | 2.20261116.00.00 | **UNPLAYABLE: The page needs to be reloaded** —— 非 Chromium 栈被拒，复现 alpha.29 门控 |
| **ANDROID_VR** | 1.61.48 | **LOGIN_REQUIRED: "Sign in to confirm you're not a bot"** —— 社区 bot 提示当场复现，**同 IP 换客户端即触发/消失** |
| ANDROID_REEL + `/reel/reel_item_watch`（ReVanced 形态） | 20.44.38 | 200 但 `REEL_ITEM_WATCH_STATUS_BAD_REQUEST`（带不带 `X-Goog-Api-Format-Version` 均同）—— §9.5 记载的 2026-10-30 可用形态**已失效** |

watch 页匿名加载（两台）：`playabilityStatus=OK`、`playableInEmbed=true`、`streamingData` 有、全文无 "Sign in to confirm" —— **两台机房 IP 均未被 Google 标 bot**（对照：社区普遍结论是机房 IP 永久封；这两个 PEG/xTom 段 2026-11-18 仍健康）。

## 4. 拉流节流规律（重要，测速方法论）

| 拉法 | 表现 | 结论 |
|---|---|---|
| **DASH 直链**（itag401 4K 17.4Mbps） | 单连接死贴 **18.0 Mbps**（=声明码率×1.03），RAC/TK 数字逐位一致；4 并发 = 精确 ×4（71.9） | **服务端按码率逐连接 pacing** —— 测出的是片源码率不是链路速度，**两台无差异是假象** |
| **DASH 小文件全量**（itag18 28.52MB 360p） | RAC 单连 ~1.2Gbps、4 并发聚合 **1822–1833Mbps**；TK 单连 ~390M、4 并发 **不涨**（394M） | 文件小于 pacing 累积窗口时能冲出码率；**TK 是 390Mbps 硬顶**（1C 小机/宿主限速，与 NodeQuality 基线吻合） |
| **HLS 分段**（4K 变体 19.1Mbps，8 段并发 72.3MB） | RAC **0.37s ≈ 1566Mbps**；TK 1.57s ≈ **369Mbps** | 整段文件直出**无节流** —— ✅ **测节点→YouTube 吞吐用这个**（SABR 段同理） |

**节点对比结论**：RAC ≈ 1.5–1.8Gbps vs TK ≈ 390Mbps 硬顶；单流 4K 播放需求仅 17.4Mbps，**两台体验无差别**，差异在多路并发/下载场景。

## 5. 对 BV 的意义：IOS 直链 = 免 token 4K DASH 兜底候选

- **接入点现成**：IOS 的 16 条带 url 格式正好喂 `buildDashFallback*`（判定条件 `adaptiveFormats[].url` 即触发）→ 合成 MPD → ExoPlayer DASH，**不动 SABR 主链、不碰 WebView/BotGuard/n 解密**。
- **在 fallback 链中的位置**：Piped opt-in → NewPipe → **IOS 直链（新增）** → itag18/legacy 兜底。它补的正是现在 "4K 且免 token" 的空档（目前 ANDROID/WEB 都 SABR-only，兜底实际只剩 itag18 360p）。
- **AV1 解码**：最高档 itag401 是 av01 4K，新 SoC 硬解、老机可能没有 —— 选档走既有 `YoutubeCodecPreference`，IOS 的阶梯里有 VP9/H264 可退。
- **TLS 门控推断**：本次全部请求出自 Python/OpenSSL（非 Chromium 非 Apple 栈）且 IOS 客户端照常给数据 → IOS 未做严格 JA3 校验，**OkHttp 大概率能过，但必须真机实测确认**（WEB 客户端的教训：Java TLS 被拒）。

### 风险（与 §9.5 / NewPipe attestation 翻车同款）

1. **attestation 视频**：普通视频拉流成功 ≠ 全部视频；带 attestation 的（如 `jNl6YkkzKxw`）可能 URL 拿得到但拉流 RELOAD/403 —— 未测。
2. **URL expire ~6h**：重取成本极低（一个 POST，远轻于 SABR re-harvest 的 30s WebView），但 mid-stream 403 要做 re-resolve。
3. **被砍风险**：Google 收紧无 token 定端点是时间问题（ReVanced 补丁史），定位是**兜底**不是主路径。

**接入状态（P11-342，2026-11-18）**：已实装为**「播放优先级」两个独立档**——第 4 档「IOS 直链优先」（`IosDirect`，key=`ios`，www base+iOS UA）与第 5 档「visionOS 直链优先」（`VisionOsDirect`，key=`visionos`，GAPIS base+visionOS UA，同日 §7.3 G/G2 实测后加入；曾短暂做过档内双臂，用户定夺**分开各自成档**手动选）。TV/移动两套设置页经 `.entries` 自动出现，默认档仍 NewPipe。选中时 `resolve()` **最优先**直通对应单臂，走 `buildPlaybackInfoFromDirect`（探测同款最小 payload → `parseFormat` → 选档/codec 硬件过滤复用 → **直链 url 原样绕过 `resolveStreamUrl` 的 n-decrypt** → `buildInfo` 合成 MPD，清晰度按 height 去重、代表轨 P11-129 挑法；**起播选档 P11-173 口径**——手动 > 起播画质上限取最高 > 默认画质上限 > 双自动取最低档，初版误用 `pickVideo` 的 Auto→最高致两档真机恒 2160 起播，17:03 真机反馈后修）；**单臂失败即落现有全链，不进兜底链**（档位=「先走这条路」，与 Dash/WebSabr 同语义）。日志判读词：`direct playback ready: arm=IOS|VISIONOS`（首测 14:20 旧词 `IOS direct playback ready` 同义）。注意直链臂是 **ExoPlayer DASH 静态选档，不使用 SABR 升降档规则**（那套判据链仅限 `sabr://` 会话路径；带宽自适应升降列为直链 v2 议题、当前不动）。初版独立开关方案（`youtubeUseIosDirect`）已废弃移除。`Client.IOS`/`Client.VISION_OS` context/headers 见 `InnerTubeClient`。下列清单待真机验证。

**真机首测（2026-11-18 14:20，`logs_live_20261118_142002.log`，videoId=UVqLyLizppk）**：IOS 臂一次通过——`rawAdaptive=28、videoUrl=18/audioUrl=10、costMs=802ms`，选中 itag137 1080p，`nDecrypt=left`（签名直链直通 ✓）、`dash=yes`（init/index range 齐全）→ **能播**（§5 清单 1/2 条间接坐实：OkHttp TLS 过、合成 MPD 出画）。暴露问题一个：`qualities=18`——`buildQualityList` 按 itag 去重，IOS 阶梯同 height 多 codec 变体（1080p=137/248/399）致清晰度列表同档重复 3 次；**已按 alpha.9X NewPipe DASH 修正**（`distinctBy height`，每档纯 `"${height}p"`，选中档为代表 itag 保切档链闭合）。

> ⚠️ **IOS 档已删除（2026-11-18 当日，用户拍板）**：社区实锤 IOS/ANDROID_VR 自 2026-08 起需 **GVS proof-of-origin token**，无 token 仅 **~1MB 冷启动配额**（按数据量计，换算"30–60 秒"= 1MB÷码率；真机两次 stall 精确 pos=61.5s 吻合），[yt-dlp #13511](https://github.com/yt-dlp/yt-dlp/issues/13511) 维护者判 **"ios will never be fixed"** 将从默认移除；**VISIONOS = 社区验证的豁免 client**（[InterTune 403 doc](https://github.com/ItzSkyeYT/InterTune/blob/visionos-fix/docs/403.md)）。故 `YoutubeDeliveryPriority.IosDirect` 档、`Client.IOS` 全链已删，播放优先级回 4 档，**visionOS 直链档保留为唯一直链档**；`fullLadder` 全阶梯能力保留待 visionOS ABR 议题（Phase 0 已验证判据引擎可在合成 MPD 跑）。下述 IOS 实测记录仅作历史存档。

### 真机验证清单

- [x] OkHttp 原样 POST IOS client → 200 + `adaptiveFormats[].url`（验 TLS 门控）——**2026-11-18 真机 14:20 首测过**（`IOS direct playback ready`，见接入状态段）
- [x] 拿 itag401/400 等直链喂 `buildDashFallback` → ExoPlayer 出画（验播放）——同上首测过（视频正常播放）
- [x] attestation 视频（`jNl6YkkzKxw`）→ 是否 RELOAD（验天花板）——**2026-11-18 RAK 匿名实测初判过**：status=OK、18 条全直链、4K HDR AV1 首段实拉 206 不 403（§7.3 H1）；真机全程播放待验
- [ ] URL 过期后 re-resolve 续播（验 403 恢复）

## 6. 关联

- [youtube-stream-resolution.md](youtube-stream-resolution.md)：SABR 主链与 §9.5 ReVanced 对照（本文修正其"无客户端给直链"的表述）
- [youtube-hd-playback.md](youtube-hd-playback.md)：逐 alpha 调试（alpha.29 WEB TLS 门控 —— 本文复现）
- [youtube-dash-fallback-plan.md](youtube-dash-fallback-plan.md)：DASH 兜底链 —— IOS 直链接入点
- 节点 IP 背景：RAC = PEG 机房段（Scamalytics 0 但标 VPN、IP2Location 99 High）；TK = xTom 原生 JP（IP2Location 3 低风险）——**本次两台播放判定完全一致，IP 质量差异未影响 YouTube 门控**

---

## 7. 社区动态对照与候选 client 实测（2026-11-18 下午，RAK）

### 7.1 社区时间线（Web 调研，2026-11-18）

| 时间 | 事件 |
|---|---|
| 2026-02 | YouTube 对 ANDROID/iOS 索 poToken → 社区转 **ANDROID_VR** 免 token（YoutubeExplode #936） |
| 2026-06 | ANDROID_VR 也被 gate（ranged>256KB 403 + 单 GET ~13KB/s 限速）→ visitorData 引导 + 分块 range（ytdown 75e3eea） |
| 2026-06→08 | **LibreTube SABR 合入**（PR #7689），v32.0/32.1（2026-08-20）：SABR 原生 Kotlin + poToken 生成/发送 + token 实验缓存 + visionOS 播放 |
| 2026-08 | **NewPipeExtractor #1529 删除 ANDROID 和 IOS client**——理由"这些 client 要 poToken 没人能生成" |
| 2026-08 | ReVanced 系转**真 poToken 生成**（BotGuard WebView 缓存 ~50min，Morphe c9a1622：TV Simply 登出态靠生成 PoToken 可用） |
| 2026-09 | ANDROID_VR 全球 "not a bot" → 社区转 **VISIONOS client**（不加密、无 cipher）——我们 NewPipe 主链已在该位 |
| 2026-11-02 | **FreeTube v0.26.0-beta 大面积播放坏**：#10095 "Legacy formats not available" 全视频、#10090/#10024 SABR reload 循环未修——**WEB-SABR 对齐方向短期无可借力** |
| 2026-11 中 | yt-dlp nightly 仅 post-live/web_embedded 维护，**签名/n-sig 层无新危机**（大改仍是 2025-11 外部 JS runtime 必需） |

**IOS 窗口稀缺性**：社区 2026-08 已删 IOS client（判定要 poToken），ReVanced 侧记载 iOS 2024 末起 A/B 索 token——而我们 11-18 两台机房 IP 匿名实测**全阶梯直链照给**。当前是少数派窗口（A/B 或形态差异），**P11-342 实验档定位正确，随时可能被收**。

### 7.2 LibreTube poToken 缓存对照（clone 已拉至 b9a486e）

`PoTokenGenerator.kt`（对应 upstream "experimentally cache generated PoToken"，避免 extractor 与 SABR 各铸一次）：

- `private var poToken: PoTokenResult?` 单字段内存缓存：`getWebClientPoToken` 每次生成后 `.also { poToken = it }` 存入，SABR 侧经 `getCachedWebClientPoToken()` 直取**同一份**。
- 生成器本体（`webPoTokenGenerator` + `webPoTokenVisitorData`）也缓存：按 `isExpired()` 判过期才重建；生成失败 `forceRecreate` 从头重建再试一次（WebView 内容丢失场景）。
- **我们可跟进**：alpha.91 已统一 minter 到 PoTokenWebView，但 NewPipe 侧已铸 token 与 SABR `status=2` 刷新之间**缺这层复用缓存**——补上可少铸一次 token、减 status=2 摩擦。

### 7.3 候选 client RAK 实测（`yt_candidate_probe.py` + `yt_tv_retry.py`，2026-11-18 下午）

| 路 | client | 结果 |
|---|---|---|
| **G** | **VISIONOS 匿名（GAPIS，client_id=101）** | ✅ **重大发现**：status=OK、adaptive=27 **全直链**、144→2160 全阶梯、SABR 基址+hls 同给、**4K VP9 itag313 实拉 206 OK** —— 第二条免 token 全直链臂（与社区 2026-09 推荐方向吻合） |
| **G2** | **VISIONOS × attestation `jNl6YkkzKxw`** | ✅ status=OK、**adaptive=40 全直链**（比普通视频还多 13 条）、4K VP9 实拉 206 —— 第二臂对 attestation 同样通 |
| **H1** | **IOS × attestation `jNl6YkkzKxw`** | ✅ **§5 清单第 3 条初判通过**：status=OK、18 条全直链、**4K HDR AV1 itag701 首段实拉 206 不 403**（对照 P11-99 WEB/ANDROID 直链 403 —— IOS 签名链不受 pot 门控） |
| H2 | IOS × 普通对照 | ✅ 16 直链 + 4K 实拉 OK（与上午矩阵一致） |
| F | TVHTML5_SIMPLY_EMBEDDED(+embedUrl) | ❌ 正式判死：`YouTube is no longer supported in this application or device.` |
| E | TVHTML5_SIMPLY_PLAYER / TVHTML5_SIMPLY | ❌ 匿名无门：前者 400 枚举无效、后者 404 不存在——与 Morphe 方案自洽（**TVSimply 必须配 poToken**）；带 token 形态留后续（需 BotGuard WebView，服务器铸不了） |

**下一步**：①两条直链臂已进 P11-342 真机待验（清单剩第 4 条 URL 过期）；②VISIONOS 直链臂**已接入为独立第 5 档**（`buildPlaybackInfoFromDirect` 参数化 client/useGapis，`postJson` 增 `useGapis` 开关切 GAPIS base；与 IOS 档分开手动选，用户定夺）；③LibreTube 式 poToken 复用缓存跟进；④TVSimply+poToken 需设备侧 BotGuard，暂缓；⑤直链带宽自适应升降（全阶梯 MPD+起播锁档+降档可升回+UI 显示 active 档）列为 v2 议题，用户指示当前先不动。

---

## 8. 2026-12-05 复盘：IPv6 出口被标 bot（不是全局封禁，也不是会话被标）

**现场**：`logs_live_20261205_120429.log`（VPS 节点）。11:26:53 VISIONOS 直链、11:27:14 NewPipe `getInfo`（GAPIS）、11:54:11 兜底 NewPipe、11:54:12 WEB `/player` 全部 `LOGIN_REQUIRED: Sign in to confirm you're not a bot`。日志中所有 YouTube 连接都是 IPv6（`connect www.youtube.com -> 2001:4860:...`），源地址为 VPS 的 `2a10:480:1::107c`。

**对照实测**（同一台 VPS、同一视频 `OQdzh8vWC0g`、同一 visionOS 请求形状、fresh watch 页会话）：

| 出口 | watch 页 bot 文本 | VISIONOS GAPIS `/player` |
|---|---|---|
| IPv4 `45.8.115.187` | 无 | `status=OK`，adaptive=22、全直链 |
| IPv6 `2a10:480:1::107c` | **有** | `LOGIN_REQUIRED`，af=0 |

再用日志里 app 实际复用的 `VISITOR_INFO1_LIVE` cookie 在 IPv4 下复测仍 `status=OK` ⇒ **被标的是源 IPv6 地址，不是 visitor/cookie**。这也解释了「换几个节点都一样」：只要节点/代理开 IPv6，Android 优先 IPv6 且能正常建连，OkHttp 不会切到 IPv4。

**修复（P11-347）**：`YoutubeNetDiag.dns.lookup()` 稳定排序 IPv4 优先、IPv6 保留兜底，覆盖所有走 `youtubeHttpClient` 的请求（InnerTube/NewPipe/SABR 媒体/Piped/n 解密）。WebView（WEB-SABR last resort）不受 OkHttp DNS 控制，仍走系统 IPv6，但主链恢复后不在关键路径。

**结论**：这类 `LOGIN_REQUIRED` 先按出口族排查（IPv4/IPv6 各打一次），不要先怀疑客户端版本或上游修复；yt-dlp/FreeTube/LibreTube 当期均无针对性修复（FreeTube 明示只能换干净 IP）。

**后续（2026-12-05 12:23，TV dev.r2401）**：链式代理场景下，TV 本地 DNS 被污染成 `174.132.167.252` / `2001::1` / `31.13.67.41` 等假地址，app 的连接由本机代理按 SNI 转发；最终出口是链式代理的下游节点（本次链路 `oracle` → `rk.19961226.xyz`，该机只有公网 IPv6）。同一 VPS 的 IPv4 对 4 个视频（含 TV 失败的 3 个）全部 `status=OK`，而 RAK `107.148.76.33` 出口对其中 3 个 `LOGIN_REQUIRED`、只 `dQw4w9WgXcQ` 正常。⇒ 被标对象是**链路最终出口 IP/地址族**；app 侧 IPv4 优先只覆盖本机直连这一段，链式出口需在出口节点或路由上强制 IPv4（Xray VLESS 出站 `domainStrategy: UseIPv4`，freedom 出站 `streamSettings.sockopt.domainStrategy: UseIPv4`）或换干净出口。

---

## 9. 2026-12-13 TV(BRAVIA) 复盘：新视频全挂 = 匿名客户端被 LOGIN_REQUIRED，缓存会话仍能播

**现场**：`logs_live_20261213_124754.log`（TV Sony BRAVIA，App 4.0.0-alpha.9，播放优先级=visionOS 直链，12:11~12:47）。

- 12:45~12:47 连续试 7 个视频：每次 `VISIONOS direct unplayable: status=LOGIN_REQUIRED`，
  `NewPipe getInfo failed: YouTube probably temporarily blocked anonymous watch access with this IP,
  got error LOGIN_REQUIRED: "Sign in to confirm that you're not a bot"`（全日志 30 次）；
- WEB `/player`（WebView，移动 WEB 身份+128/132B poToken）仍 `playable=OK`，`serverAbrStreamingUrl`
  与 ustreamerConfig 都在，但 `rawAdaptive=6 / parsedAdaptive=0 / firstHasAny=false` —— adaptive
  元数据在、**没有 url/cipher**，只有 SABR URL；
- 代码的 WEB last-resort 不直接用这份 WEB SABR URL（classic n-decrypt 已退役），而是再调一次
  NewPipe `getInfo` 建 SABR 会话 → 再次 LOGIN_REQUIRED → 落 DASH/HLS 兜底 → 同一路再失败 ⇒
  `playback launch failed: YouTube no decodable video/audio formats`；
- 12:12~12:28 能播的几场都是**已有缓存会话**（`SABR session reuse: videoId=… sid=…`），
  且媒体吞吐只有 0.8~3 Mbps（rn=1 1.5MB/14s≈876Kbps，12:17 音频段 18s 超时 evict）；
  新视频没有缓存会话 ⇒ 全部失败。

**出口**：会话 URL 的 `ip=2a12:a301:2006::10ea` 是 **IPv6**；OkHttp 侧虽然是 `ipv4-first`、
`proxy=direct` 连 142.251.x，但最终出口仍是代理/路由的 IPv6。与 §8 同类：被标的是**最终出口**，
app 侧 IPv4 优先只管本机这一跳。WEB `/player` 能过 bot 闸（真实 WebView 身份），说明不是整段 IP 封死，
而是 visionOS/NewPipe 这类匿名 API 客户端被拦。

**手机同网正常**：同一 Wi-Fi 不一定同一出口。补充 12-13 12:51 上传的手机日志
（`logs_live_20261213_125116.log`，同一时刻手机也连本地 Wi-Fi）：

- 手机在 **12:47:07 的服务器可见出口是 RAK**：`SabrSession: sabrUrl=…&ip=107.148.76.33&…`。
  前一天（12-11）同一手机的会话曾是 `ip=2a12:a301:2006::10ea`（与 TV 12-13 的出口相同），
  说明手机的出口在两次测试之间变了。用户称当前手机 VPN 未开——单凭日志只能确定
  「YouTube 看到的是 RAK」，机制可能是代理 App 的 TUN/规则模式、路由器策略路由或另一 SSID，
  不能仅凭此断言 VPN 开着。
- 同一分钟对比：**12:47:07 手机 NewPipe `getInfo` 成功**（`NewPipe SABR harvest videoFormats=12`、
  `SABR playback ready … itag135(480p)`、12 轨），而 TV 在 12:45~12:47 的 NewPipe 全部
  `LOGIN_REQUIRED`；两端 VISIONOS 直链都 `LOGIN_REQUIRED`（客户端级）。
- TV 的 `sabrUrl` 是 `ip=2a12:a301:2006::10ea`（家宽/代理的 IPv6 出口），与手机 12:47 的出口不同。

⇒ 需要判别两件事：
1. **手机现在的公网出口**（VPN 关闭状态）是 RAK 还是家宽？若不是 RAK，12:47 那次是走了别的路由；
   若仍是 RAK，说明有代理 App TUN/路由器策略在接管手机流量，把同样规则应用到 TV 即可。
2. 若手机与 TV 确认是同一出口、TV 仍失败，则差异在**设备本地的 visitor/会话身份**（TV 的
   NewPipe/WebView 会话可能已被标）；下一步是清 TV 的 YouTube 会话（应用数据/WebView cookies）
   后复测，而不是继续换 IP。

**处置**：把 TV 的流量切到与手机相同的干净出口（若手机确为 RAK），并在出口强制 IPv4；或等
家宽出口的临时拦截自解。重启 TV app 不改变出口 IP。

**12-13 12:54 TV debug 复核（用户「tv 用 debug 成功了」）**：`logs_live_20261213_125641.log`，
dev.r2410（`com.kirin.mt.debug`，含 P11-352/353），`priority=Sabr`（跳过 VISIONOS 直链），
`SabrSession … ip=107.148.76.33`（与手机 12:47 同为 RAK 出口）；全日志 **0 次**
`LOGIN_REQUIRED` / `NewPipe getInfo failed`，两次 `SABR playback ready`（13 轨），
12:55:42 首帧，随后 360p / est≈2.8M、缓冲 27s。**结论**：成功来自「出口切到 RAK + 优先级回
SABR」，不是 debug 包本身；debug 包只是顺带带上了两处新修复（本场未出现
`drain preempt: format switch`，drain 抢占未触发）。RAK 出口带宽偏低（开播前 pos=0 还
stall 一次、360p 起播），换更快的干净节点可改善。

**处置（汇总）**：①把 TV 出口固定到干净节点（当前 RAK 可通，但带宽偏低；优先强制 IPv4：
Xray `domainStrategy: UseIPv4` / freedom 出站 sockopt，或换节点）；②这类临时 bot 拦截通常
几十分钟~数小时后自解，期间不要高频重试；③WEB-SABR 优先档有 WebView 冷启冻结风险，先小范围验；
④代码层「NewPipe LOGIN_REQUIRED → WEB /player SABR」兜底需单独评估，勿在未验证前替换主链。


## 10. 2026-12-14 手机（SM-S9480）复盘：同一出口 2 分钟内「不能播 → 重开能播」

**现场**：`logs_live_20261214_122414.log` / `logs_live_20261214_132639.log`（alpha.10，同一视频
`fSCrLx0qzv4`）。12:22:39~12:24:09 两次点播放：

- VISIONOS direct `LOGIN_REQUIRED` ×3；
- NewPipe `getInfo` `LOGIN_REQUIRED` ×6（12:23:16 / 12:23:18 / 12:23:56 / 12:24:00 / 12:24:03 / 12:24:07）；
- 最后一条 WEB `/player`：`playable=OK rawAdaptive=30 parsedAdaptive=0 firstUrl=EMPTY sabrUrl=present`
  —— 只有 SABR URL、没有一条可用直链，代码因此把 `havePlayable` 置真，最终错误退化为
  `YouTube no decodable video/audio formats`（UI 原样显示，用户看到的 "decode no data"）。

12:24:24 旧进程被杀（`LogCatcher: live recording reader failed`），12:24:41 新进程启动；
12:24:46 VISIONOS 仍 `LOGIN_REQUIRED`，但 12:24:55 NewPipe 的 `/player` 成功，
12:24:56 `NewPipe SABR harvest videoFormats=12` → `SABR playback ready`，一直播到 13:26。

**跨重启没有变的东西**（这是判据核心）：

- `YtBrowserSession visitorData=b5y4KGYmz7Q`，重开前后完全一致（WebView cookie 持久化）；
- 成功会话 `sabrUrl` 的 `ip=2a12:a301:2006::10ea`，与 12-13 20:44 直连正常播放时同一出口；
- 两次都经本地代理 `127.0.0.1:10808`，app 版本同为 alpha.10。

⇒ **这次不能归因于「代理节点被永久封」**：同一 IP/同一 visitorData 在 48 秒后 NewPipe 就通过了；
同一时刻 VISIONOS 仍被拒 ⇒ 拦截是 **(出口 IP × 客户端 × 请求节奏)** 的组合，visionOS 客户端级的
封禁（§9）与 NewPipe 这种窗口型拦截是两回事。

**与「我们的处理」有关的部分**：旧进程 2 分钟内发了 11 次 `/player`、9 次 `LOGIN_REQUIRED`——
失败链会重复调 NewPipe（SABR 主链 + DASH 兜底 + WEB last resort 又各调一次），越重试越续上
拦截窗口；12:24:07 最后一次失败后请求流停止 48s，12:24:55 第一发 NewPipe 就过。这与 §9 的
「不要高频重试」一致，说明**节奏是重要变量**，不是单纯的节点问题。

**处置**（P11-355）：①`runCatching` 不再吞 `CancellationException`（被打断的链立即停，不再走
fallback）；②NewPipe `LOGIN_REQUIRED` 第一发即短路并抛 `YoutubePlaybackBlockedException`，
不再走 DASH/WEB/重复 getInfo；③UI 显示本地化「YouTube 拒绝匿名播放，请稍后重试或切换网络」。

**若再复现，判别出口 vs 处理**：①同进程等 60s 重试：能过 ⇒ 窗口型冷却（处理/节奏），不是节点；
②立刻杀进程重开：能过/不过可区分进程内 NewPipe visitor/token 状态；③换出口节点对照。要彻底
把出口钉死，需在**失败时**也记录该次请求的出口 IP（当前日志只有成功的 SABR URL 带 `ip=`）。


## 11. 2026-12-14 release/debug 同机同节点对照：被标记的是 visitor 身份

同一台 SM-S9480、同一个 VPN 节点、几乎同一时间，两个包的结果完全不同：

| 时间 | 包 | visitor（cookieV1L） | 结果 |
|---|---|---|---|
| 15:51:15 | debug dev.r2413 | `CgtiOHc5dXR5WHc3USjQv_7Y`（新） | VISIONOS direct 成功 |
| 15:52:57 | release alpha.10 | `b5y4KGYmz7Q`（长期复用） | `LOGIN_REQUIRED` |
| 15:54:19 | debug dev.r2413 | `Cgt1LWRGSm11Z1YtQSipwf7Y`（新） | VISIONOS direct 成功 |

release 是在两次 debug 成功**中间**失败的 ⇒ 不是出口 IP、也不是时间窗口，差异只剩应用自己
持久化的 visitor 身份。debug 包 WebView cookie 为空（`YtBrowserSession visitorData=NONE`），
每个进程生成新 visitor；release 一直复用 `b5y4KGYmz7Q`，被 YouTube bot 闸打了标。

**处置（P11-357）**：`BiliTvApplication.onCreate` 每次进程启动 `removeAllCookies + flush`，
下一个会话重新生成 visitor；播放会话内不换（visitor 是 PO token / SABR 会话 / cookie 的绑定
锚点，会话中途换会 status=3/RELOAD）。B 站登录态在 `SessionStore`，不受影响。

## 12. 2026-12-14 简介加载失败：详情与播放的数据源分裂

`logs_live_20261214_163422.log`（dev.r2414）：

```
16:31:59.161  getVideoDetail → WEB /player, poTokenArg=null
16:31:59.546  200
16:31:59.547  renderer=false keys=N/A（无 microformat，也没有 videoDetails）
16:31:59.555  /player client=VISION_OS（播放解析）→ 22 格式，成功
16:32:27~31   /next（评论）→ 成功
```

简介走 `YoutubeRepository.getVideoDetail` 的 WEB 无 token `/player`，被匿名闸降级后返回
200 但无 `videoDetails`；而播放走 VISIONOS `/player`、评论走 `/next`，都不受影响 ⇒
「视频/评论正常、只有简介失败」。

**LibreTube 对照**：`NewPipeMediaServiceRepository.getStreams` 只调一次 `StreamInfo.getInfo`，
`description=resp.description.content`，播放与简介同源，不存在这种分裂。

**处置（P11-358）**：`getVideoDetail` 先发 `client=VISION_OS, useGapis=true` 的 `/player`，
失败/无 `videoDetails` 再落 NewPipe `StreamInfo.getInfo`（title/description/uploadDate/头像）；
WEB 无 token 那条不再作为来源。

## 13. 2026-12-15 VISIONOS 直链 403：URL 被签成「仅前 60 秒媒体」

**现象**：TV release `4.0.0-alpha.13` 日志 `logs_live_20261215_212728.log`：视频
`cicw69oqakg`（426s）与 `KcCY7TU2zB8`（981s）播放到 `pos≈60s`（`bufPos=60000/60001ms` 卡死）
即 `Response code: 403` → `direct ladder 403(不兜底重载,取证 P11-342)`；同场 `p0gUCImuZMU`
（1817s）能正常播过 181s，URL `expire` 还有 ~6h，参数里无 `n`/`pot`（`nDecrypt=left` 是
`contains("n=")` 被 `mn=` 误命中的假阳性）。

**本机 curl 复现**（同一视频走 VISIONOS `/player` → 直链 Range 探测）：
- 某些会话签出的 URL：**每个轨只能在媒体时间第 0~60 秒内取字节**——超过 60s 对应字节即 403；
  360p itag=243（clen 23.7MB/426s）阈值 ≈3.4MB≈61s，1080p itag=299 在 58.6s(35MB) 仍 206、
  60.3s(36MB) 即 403，音频 itag=251（约 128kbps）阈值 ≈0.95MB≈61s ⇒ **按媒体时间 60s 截断，
  不是 1MB 字节配额/带宽**；
- 另一批会话签出的 URL：同一视频从 0 到结尾全 206；
- 截断与否对同一 visitorData 连续 5 次 `/player` 保持一致（5/5 capped 或 5/5 uncapped），
  像 YouTube 按会话/visitor 分配的限流桶。

**影响**：直链档播放到 60s 必 403；下载若拿到 capped URL 也会在 ~60s 媒体字节处失败
（`resolveForDownload` 已改为 VISIONOS 直链优先，见 P11-360，需补 403 兜底）。

**修法方向（待实施，P11-342 取证期已结束）**：直链档 403 时标记该视频跳过 direct arm，
从当前 `pos` 走 SABR/NewPipe 主链续播；下载侧 403 兜底重解析（NewPipe 或其它可用直链）。
本次先只记录判读，不改码。

**另（P11-360）**：`resolveForDownload` 改为优先复用播放同源 VISIONOS `/player`（GAPIS + 当前
visitor/cookie）取 adaptiveFormats 直链，失败再落 NewPipe `StreamInfo.getInfo`；修
`logs_live_20261215_162357/162447/162657.log` 中「能播不能下」（NewPipe `getInfo` 撞
`SignInConfirmNotBotException LOGIN_REQUIRED`）。


## 10. 2026-12-19 上午匿名 LOGIN_REQUIRED 窗口 + 登录态兜底设计

**现场**：`logs_live_20261219_102504.log`(设备 4.0.1-alpha.2, 10:21:58): VISIONOS direct(poTokenArg=null)
与 NewPipe getInfo(10:22:03) 同返回 LOGIN_REQUIRED: Sign in to confirm you're not a bot；期间
BotGuard 在 10:22:01 正常铸出 132 字符 WEB token(GenerateIT 200)、player.js 32ecd6ef /
signatureTimestamp=20802001 正常，说明不是签名/token 铸造故障，而是 playability 层的登录闸。

**复测**：TK(45.143.235.110)与 RAK(107.148.76.33)强制 IPv4 实测：上午 VISIONOS / WEB / ANDROID
全部 LOGIN_REQUIRED;13:28 同一节点、同一套匿名流程 VISIONOS/ANDROID 恢复 OK(adaptive 24/41,
serverAbrStreamingUrl 有),真实媒体 Range GET 206;WEB 仍 UNPLAYABLE(无 poToken 的预期表现)。
结论:临时服务端灰度窗口(与 Invidious #6155 维护者「YouTube 自动恢复,可能是在测试」一致),
不是 IP/设备/代码回归;窗口可能重现且时长不确定。

**登录兜底(已实施,待真机)**:新增 WebView 登录(PipePipe 形态) + YoutubeAccountStore(cookie+
poToken) + InnerTubeClient 已登录时自动带 Cookie + Authorization: SAPISIDHASH/SAPISID1PHASH/
SAPISID3PHASH(对齐 yt-dlp/PipePipe) + X-Origin + cookie VISITOR_INFO1_LIVE 作 visitorData;
WebDAV 备份还原新增 YoutubeAccount 项(bilitv/youtube_session.json,默认不勾选),还原同步
WebView cookie。匿名主链保留;退出登录清 WebView cookie 防登录态泄漏到匿名链路。

**2026-12-23 更新(P11-383)**:设置页「YouTube 账号登录」开关关闭不再删除已保存凭据(仅 `enabled=false`
暂停使用)，重新打开时凭据结构仍有效就直接恢复启用、不要求重新登录；只有启动清理/打开开关时发现
cookie 已不具备登录态结构(失效)才丢弃。`isLoggedIn = enabled && hasCredentials`，各请求链自动按
开关状态决定是否携带登录态。
