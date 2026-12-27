# YouTube SABR ABR 升降档问题排查记录

> 专门记录 SABR 升降档(quality up/down-shift)排查中发现的问题、调整记录、处理方法与方法来源。
> 与 [youtube-hd-playback.md](youtube-hd-playback.md) §6.23 互补:§6.23 记「已落地的实现」,本文记「排查过程、证据、未决问题」。

- 排查时间:2026-08-24(真机日志 `logs_live.log`,v3.0.5-alpha.9 后)
- 相关代码:`DefaultSabrChunkSource.kt`(升降档核心)、`PlayerScreen.kt` / `MobilePlayerScreen.kt`(起始档锁)
- 参考实现:media3 1.10.0 `AdaptiveTrackSelection.java`、LibreTube `DefaultSabrChunkSource.kt`(E:\GITHUB\LibreTube)

---

## 1. 已实施手段(背景)

| 手段 | 位置 | 作用 |
|---|---|---|
| 起始档精确锁(min+max VideoSize) | PlayerScreen / MobilePlayerScreen `loadRequest` | 起播钉起始档,首帧 `clearVideoSizeConstraints` 松开 |
| ceiling 降档滞回(excludeTrack) | `DefaultSabrChunkSource.applyCeilingExclusions` | 降档后排除 source 档及以上,ABR 不爬回高档震荡 |
| relax 窗口 | `DefaultSabrChunkSource` getNextChunk | 带宽持续 ≥ 目标档码率÷0.7 满 `bufferMaxMs/2` 才放回一档 |

---

## 2. 现象

- 起播 1080p(起始锁生效,缓冲满 50s 顺畅)
- 4K 重新 resolve 后 selection 重建,锁被清 → 掉到 480p(itag244)
- 之后**一直不升回**,UI 清晰度停在 480p 不变
- ceiling 滞回确实挡住"爬回 4K"震荡(主目标达成,无黑屏无重载),但**放松闸后 ABR 不真正升档**

## 3. 关键证据(2026-08-24 logs_live.log)

**3a. sel 钉死 480p,ceiling 放宽仍不动**
```
10:04:32.123  sel=5 ceiling=5     ← 掉到 480p,锁定
10:04:32→40   sel=5 ceiling=5     ← 稳定,缓冲 0→49s,不爬回
10:05:23.487  sel=5 ceiling=4     ← relax 放回一档(1080p 解除排除),但 sel 仍 5
10:05:24→26   sel=5 ceiling=4     ← goodMs 累计,带宽充足,仍 5
```
fmts=299[6.2M],303[5.6M],298[3.5M],302[2.8M],135[1.16M],244[1.03M](降序,index0=最高)

**3b. 实际下载吞吐 8–13Mbps(fetch 每段)**
```
rn=7  798753B 593ms → 10Mbps
rn=9  966929B 658ms → 11Mbps
rn=10 873101B 527ms → 13Mbps
rn=15 938075B 847ms →  8Mbps
```
→ 实际带宽连 4K(299=6.2M)都够,绝不该停在 480p。

**3c. 段信息**:itag 135/244 `endSegNum=324 duration=1566782ms` → **每段 ≈4.8s**。

---

## 4. 排查过程(含推翻的假设)

### 假设 A:media3 有效带宽的"load-window 惩罚因子"挡了升档 —— ❌ 推翻

media3 1.10.0 `AdaptiveTrackSelection.getAllocatedBandwidth()`(源码,见 §7):
```
effectiveBitrate = bandwidthMeter.getBitrateEstimate() × 0.7 × (chunkDuration/playbackSpeed − ttfb) / (chunkDuration/playbackSpeed)
```
多乘 `(段时长 − ttfb)/段时长`(load-window 因子)。初判:段 4.8s、ttfb~1s → 因子 0.79,raw 若 1.9M → effective 1.05M 刚够 480p 不够 1080p。

**推翻依据**:§3b 实测吞吐 8–13M(含 ttfb),raw 远超 1.9M。乘 0.7×0.94 仍有 ~6M,远超任何档。**惩罚因子不是瓶颈**;且 fetch 总时长 0.5–0.85s,ttfb 不可能大到把 effective 压到 1M。媒体3 在真实带宽下完全能自动升档。

### 假设 B(当前,待证实):媒体3 带宽计 getBitrateEstimate() 严重低估 —— 待验证

- `ceiling=4` 已解除 index4(1080p)排除,带宽充足,但 `determineIdealSelectedIndex` 仍返回 index5(480p)。
- 由 media3 选轨逻辑(`第一个非排除且 trackBitrate ≤ effectiveBitrate 的轨`),选 5 说明 effectiveBitrate 落在 [1.03M, 1.16M)。
- 而实际吞吐 8–13M → effectiveBitrate 被算成只有 ~1M → **带宽计(或有效带宽计算)低估 ~5 倍**。
- 疑点:SabrDataSource 给 bandwidth meter 上报的字节/时长不对,或滑动窗口被慢首样本(早期 0–3M)拖住,或 sparse transfer 间隔过长被 meter 衰减。

**待办**:已加日志(§5)打 `bandwidthMeter.getBitrateEstimate()`,真机复测确认低估幅值,再对症下药。

---

## 5. 调整记录

| 日期 | 改动 | 文件 | 状态 |
|---|---|---|---|
| 2026-08-24 | 升降档改 excludeTrack 真正排除(方案B),替代失效的「EMPTY iterator 门控」 | DefaultSabrChunkSource.kt `applyCeilingExclusions` | 已落地 |
| 2026-08-24 | 起始档 maxHeight 单边 cap 改 min+max 精确锁(对齐 LibreTube) | PlayerScreen / MobilePlayerScreen | 已落地 |
| 2026-08-24 | 加带宽计诊断日志 `bw=`(getBitrateEstimate)到 YtSabrAbr 行 | DefaultSabrChunkSource.kt | 本次新增,待真机复测 |
| 2026-08-24 | **建立真实带宽机制**:SabrMediaFetcher 从实际字节(bytes/elapsed)记录样本,取最近 8 个中位数 `getRealBitrateEstimate()`;relax 放档判定改用真实带宽(替代不可信媒体3 带宽计)。诊断行同时打 `bw=`(媒体3计)与 `realBw=`(真实)对照 | SabrMediaFetcher.kt / DefaultSabrChunkSource.kt | 已落地 |
| 2026-08-24 | force-climb 钉档(排除式强制升档):relax 时排除更低码率档只留目标单轨,逼媒体3 兜底选中 | DefaultSabrChunkSource.kt `applyExclusions` | **已落地后又被推翻/回退**(见下) |
| 2026-08-24 | **带宽驱动选档(最终方案,替代全部 exclude/force 补丁)**:新增 `SabrBandwidthMeter : BandwidthMeter` 包装 DefaultBandwidthMeter,`getBitrateEstimate()` 返回 SabrMediaFetcher 实测真实带宽(中位数);由 DefaultSabrChunkSource 注入真实带宽来源。媒体3 原生 ABR 拿到可信带宽自然选最高可负担档、升降全自动,删除 ceiling/force-climb 排除机制(force-climb 真机反致掉 480p)。PlayerScreen/MobilePlayerScreen 用 wrapper 建带宽计,两处 type DefaultBandwidthMeter→BandwidthMeter | 新建 SabrBandwidthMeter.kt / SabrMediaSource.kt / 两 Screen | 已落地,复测通过(20:27-29 8K 段见下) |
| 2026-08-24 | **带宽样本计入段间等待(可持续带宽,根治「8K 缓冲掉不降档」)**:带宽驱动选档后 `bw=` 瞬时吞吐(84M)仍高估——8K 段(315 声明 31.6M,真实 ~80M)4.6s 下载后等 23-30s 才拉下一段,瞬时 84M vs 可持续 ~15M;媒体3 拿 73M→effective 51M>31.6M 误判 8K 可负担,缓冲 39s→3.6s 仍不降档。改 `SabrMediaFetcher` 采样 `bps = bytes/(elapsed+gapSinceLastFetchEnd)`,反映真实可持续带宽,ABR 选到可负担档、缓冲掉能降档。加 `lastFetchEndRealtimeMs` 墙钟锚点 | SabrMediaFetcher.kt | 本次新增,待真机复测 |
| 2026-08-24 | **分辨率优先选档(根治「Auto 卡 1080p 不升」)**:带宽驱动选档后带宽可信,但媒体3 `AdaptiveTrackSelection` 按 **bitrate 降序**选档(bitrate 兼当画质顺序+带宽门槛),而 YouTube 声明 bitrate 与 height 错位(308 1440p 声明 13.9M < 303 1080p 14.4M),媒体3 以为 1080p 是更高级档 → 带宽够也停在 1080p 不升(用户手动选 1440 缓冲正常涨,证明带宽够)。新建 `HeightAwareAdaptiveTrackSelection`:override public `updateSelectedTrack` 自算 `effective=getBitrateEstimate()`(可持续中位数,不再乘 0.7 保守因子)+ 按 **height** 选最高可负担档,bitrate 只当门槛;override public `getSelectedIndex()` 写回自维护索引(父类 `selectedIndex`/`determineIdealSelectedIndex`/`getAllocatedBandwidth` 全 private 不可复用)。Factory override protected `createAdaptiveTrackSelection`(5 参)注入,音频等无 height 组退化父类按码率选档,同 height 多 codec 自然保留高码率变体 | 新建 HeightAwareAdaptiveTrackSelection.kt / 两 Screen(DefaultTrackSelector(context)→(context, Factory)) | 已落地,待真机复测 |
| 2026-08-30 | **sustained 分母扣减需求驱动的停闸空闲**(修「Auto 不升 1440、手动切正常」,详见 §10):`recordFetchGap` 滑行部分与 seek/手动 gap 记入 `addSustainedGapSample`,`getSustainedBitrateEstimate` 分母改为 `rawSpan − gapMs`;YtSabrAbr 诊断行加 `sus=` | SabrMediaFetcher.kt / DefaultSabrChunkSource.kt | 已落地,待真机复测 |

---

## 6. 处理方法与方向

1. **稳定优先**:excludeTrack ceiling 滞回已达成主目标(不震荡、无黑屏),保留。
2. **升档回不来**:根因不是惩罚因子,疑带宽计低估。**先取证**(§5 的 bw= 日志),确认低估后再选方案:
   - 若带宽计低估 → 修 SabrDataSource 上报 / 调 meter 参数,让媒体3 自然爬回;
   - 若 effectiveBitrate 计算仍保守 → 走媒体3 fallback 绕行(relax 时同时排除当前低档,`determineIdealSelectedIndex` 兜底返回唯一非排除高档),强制升档(已评估可行,见假设 B 附注)。
3. **4K re-resolve 掉档问题**:re-resolve 重建 selection 清掉起始锁 → ABR 回落"诚实"带宽档。可考虑 re-resolve 后重挂起始锁或不让 ABR 回落,单独立项。

---

## 7. 方法来源

- **media3 1.10.0 `AdaptiveTrackSelection.java`**(androidx/media tag 1.10.0, GitHub raw):
  - `getAllocatedBandwidth()`:`effectiveBitrate = latestBitrateEstimate × 0.7 × (chunkDurationUs/playbackSpeed − ttfbEstimateUs)/(chunkDurationUs/playbackSpeed)`
  - `determineIdealSelectedIndex()`:遍历 0..length-1,**跳过 isTrackExcluded 的轨**,返回第一个 `trackBitrate ≤ effectiveBitrate` 的;无则返回最后一个访问的非排除轨(fallback,不看 effectiveBitrate)——这是「排除当前低档逼升档」可行性的依据。
  - `updateSelectedTrack()` 升档回退守卫:仅当 `bufferedDurationUs < minDurationForQualityIncreaseUs(默认10s)` 才推迟升档。
  - **无 iterator EMPTY/gap 门控**:iterator 只影响 `getNextChunkDurationUs`(时长估计),不阻止切轨 → §6.23 记的「EMPTY 挡不住选轨」在源码层面坐实。
- **LibreTube**(E:\GITHUB\LibreTube):起始档精确锁 `setMinVideoSize+setMaxVideoSize` 的参考实现。
- **真机日志** `Y:\download\bilitv\logs\logs_live.log`:fetch 吞吐、YtSabrAbr 选轨、段 endSegNum/duration 的证据来源。

---

## 8. 未决问题清单

- [x] **带宽计不可靠已坐实,最终用「带宽驱动选档」根治**(§5 末行):媒体3 `getBitrateEstimate()` 真机 1M↔437M 跳变 → 新建 `SabrBandwidthMeter` 让带宽计返回真实带宽(中位数),媒体3 原生 ABR 按可信带宽选档,删除 exclude/force 补丁。**2026-08-24 复测通过**:`bw=` 稳定平滑(912K→12M→25M,不再 27K↔232M 狂跳);会话1 真实带宽 12-28M 直接选到顶档 4K(299@6.2M)稳定钉住;会话2 带宽 886K→6M→9.7M→11M 时 **1080p→1440p→4K 自然爬升**,无震荡、无黑屏、无看门狗重载。**「没升」问题根治,媒体3 原生 ABR 按真实带宽选最高可负担档,升降全自动,无需任何 exclude/force 补丁**
- [x] **8K(315)缓冲掉不降档 → 可持续带宽高估**:带宽驱动选档后 20:27-29 真机爬到 8K(315 声明 31.6M,真实段 ~80M),瞬时下载 84M 但段间 gap 23-30s → 可持续 ~15M,缓冲 39s→3.6s 仍不降档。根因带宽样本 `bytes/elapsed` 漏掉段间等待。早期方案直接 `bytes/(elapsed+gap)` 全额计 gap,后被 alpha.9X 回退(gap 被当作主动节奏,满缓冲停闸误杀);**最终方案见 §9**(gap + 滑行量扣减,2026-08-27)
- [ ] **Auto 卡 1080p 不升 → 分辨率优先选档**:带宽驱动后带宽可信(用户手动选 1440 缓冲正常涨),但 media3 按 bitrate 降序选档,YouTube 声明 bitrate 与 height 错位(308 1440p 13.9M < 303 1080p 14.4M)→ 带宽够也停在 1080p。新建 `HeightAwareAdaptiveTrackSelection` 按 height 选档、bitrate 只当门槛。**待真机复测**:Auto 能从 1080p 自然升到 1440p/4K、带宽不够时能降档、无黑屏无看门狗重载
- [ ] re-resolve 掉档后如何从 480p 回档(4K 重新 resolve 重建 selection 清起始锁 → ABR 回落到真实带宽档,一般已够;待复测确认)
- [x] relax 强制抬升 → **已废弃**,改带宽驱动(上一条)

---

## 9. 2026-08-27 4K 卡死→看门狗重载死循环:GC 风暴 + 带宽分母漏计段间空窗(alpha.9Z)

### 现象(真机 logs_live.log,Sony BRAVIA 4K,itag315 4K VP9 声明 39.4M)

- 播放周期性 `stall detected, auto-retry`(看门狗)→ **整会话重新 harvest,新会话仍默认 315** → 同码率再来一遍,死循环
- `YtSabrAbr: sel=0 bitrate=39363148 bw=83029K down=1` —— `down=1` 只是相邻低档候选 index,**不是降档动作**;选轨器(HeightAwareAdaptiveTrackSelection)纯按「声明码率 ≤ 带宽估计」一票决定,est=83M > 39.4M 永不降档

### 时间线还原

1. **19:17:30** 缓冲填到 50s(bufferMax 停闸,`isLoading=false state=3`)
2. **19:18:09-33** 缓冲耗到 ~10-13s 后恢复取流,但供给贴地:每个 POST 周期 ~10.5s 只回 2 段 ≈10s 内容(供给 ≈0.95x 播放),缓冲不再回涨
3. **19:18:37-45** **GC 风暴**:堆顶死 380-400MB(0% free),每 ~0.5s 一次并发 GC 单次释放 100-250MB LOS(10-25MB 段 buffer),`Suspending all threads took 15-27ms` 连环;loader 线程(19922)被 blocking GC Alloc 卡 50-92ms 整串
4. **19:18:44.93** 下一次 fetch 根本没发出,视频缓冲耗干 → `state=BUFFERING`(音频还缓冲 28%,视频没了)
5. **19:18:53.89** 进度 9s 不动 → 看门狗 `retryKey++` 整会话重载

### 根因:带宽分母只计「传输活跃耗时」

`SabrMediaFetcher.media()` 样本 = `t0→response 读完`,alpha.9X 注释刻意排除段间 gap(「主动节奏非带宽不足」)。但 GC 卡死 loader 的 8s 里 **fetch 压根没发起**——连 `recordRealBandwidthFailure`(只覆盖"发起了且失败")都不产生样本,est 停在最漂亮的 83M。有效带宽(墙钟摊)实测仅 ~10.7Mbps(70s 墙钟仅交付 93.8MB ≈ 19s 内容),远低于 39.4M。

**为什么早期「直接全额计 gap」被回退**:满缓冲停闸(缓冲从 50s 滑行下来)的 gap 会被误判成供给不足 → 每次停闸后 est 崩塌 → 质量棘轮式下滑。**本版方案 = gap 计时 + 滑行量扣减**,两个矛盾同时满足:

| 判定 | 规则(`SabrMediaFetcher.recordFetchGap`) |
|---|---|
| gap 计入分母 | `counted = gap − max(0, runway − 10s 安全余量)`,≥0.5s 才记,≤30s 封顶 |
| 满缓冲主动停闸 | gap 开始时缓冲 ~50s → 滑行量 40s → 42s 的停闸 gap 只计 2s,不误杀 prefetch |
| GC/断流被迫空转 | runway ~12s → gap 16s 计 ~8s → est 下探 → 降档 |
| 消耗性 pacing(供给≈1.0x) | runway 10-13s → 每周期计 ~8-10s → est ≈17-33M < 39.4M → 降档 |
| seek / 手动选档后 | gap 是操作开销,跳过(`lastSeekMs`/`lastManualFormatSelectionMs` 判定) |
| runway 来源 | 仅**视频** chunk source 每次 getNextChunk 喂 `noteBufferedAheadMs`(音频缓冲远超需求会污染判定);在上次 fetch **结束时快照**(= gap 起点的水位) |

配套改动:
- `getRealBitrateEstimate()`:窗口内全是空转(量=0)返回 **0**(不再回退 delegate 高估);`SabrBandwidthMeter` 接受 `real >= 0` 为有效
- `HeightAwareAdaptiveTrackSelection` 升档滞回:升档需 **est ≥ 声明码率×1.25 且缓冲 ≥30s**(降档无门槛自救要快),防临界带宽 308↔315 反复切轨(每次切轨拉新 init 段还丢已缓冲数据)
- 修正 §52 注释:原「带宽含段间 gap」与 media() 实现矛盾(见上)

### r1657 复测(2026-08-27 19:54-56):gap 机制零触发,暴露第三条供给中断路

**按设计工作的部分**:起播 bw=20M 选 308(17.4M),bw 爬到 41M+ 升 315(升档滞回生效);rn=17→18 间 9.2s 间隔被 runway 19.6s 全兜住(19.6−10>9.2)不计——判定与真机行为吻合。

**新盲区(commit 1c7b08a 修复)**:`rn=18 REAL 939B 8552ms → 0Mbps`——服务端把请求挂 8.5s 只回 939B(供给中断发生在**传输内**),被 `REAL_BW_MIN_BYTES=100KB` 过滤器整条丢弃。31s 墙钟仅交付 67.6MB(有效 ~17M)vs 315 实际码率 ~33M,缓冲 19.6s→2% 看门狗重载,est 仍钉 47-52M。**供给中断的三条路现在全覆盖**:①fetch 没发起(GC,gap 计时)②发起但失败(recordRealBandwidthFailure)③发起"成功"但空转(慢小响应,bytes<100KB 且 elapsed≥2s 按实际入账)。

### r1660 复测(2026-08-27 20:26-33):gap 计数仍为 0——时钟单位 bug 把 gap 计时整个打死(commit 修正)

现象(用户口述):降到 1440 没问题,之后又升回 4K,升完触发重载。日志实锤:4K pinned 60s 缓冲 16s→5.4s,**`bw gap counted` 全场 0 条**,est 钉突发速率 45-60M。

根因(时钟单位不匹配):`lastSeekMs`/`lastManualFormatSelectionMs` 都是 **epoch 墙钟**(`Instant.now().toEpochMilli()`/`System.currentTimeMillis()`,~1.79×10¹²),而 `lastFetchEndMs` 用了 `SystemClock.elapsedRealtime()`(开机时长 ~10⁶)。`recordFetchGap` 的守卫 `(prevSeekMs > prevFetchEndMs)` 恒真 → **任何 gap 都被判成 seek 后开销跳过**。修正:gap 路径统一墙钟(`t0Wall`/`lastFetchEndMs=currentTimeMillis()`),墙钟跳变时由 `fetchStartMs<=prevFetchEndMs` 守卫自然跳过,不产生错误样本。

配套(升档冷却):修完 bug 后 pinned 阶段 est 会真实回落触发降档,但「重填缓冲 → 突发速率 est 冲高 → 立刻弹回高档 → 再卡死」横跳仍在(20:31:48 升 4K→20:32:47 卡死→重载→20:32:58 又升 4K,循环周期 ~70s)。HeightAwareAdaptiveTrackSelection 升档门槛追加 **③距上次降档 ≥3min**(手动选档走单轨组不受影响),打破「降→填→升→卡」循环。

### r1661 复测(2026-08-27 20:47-55):gap 计时生效、降档自救正常;剩「升 4K 必卡」——升档判据用的是突发速率

- ✓ 12 条 `bw gap counted:` 落账(raw/coast/runway 三值可核对),1 次 stall;降到 1440 后稳定
- ✗ 升 4K 依旧:20:53:04 缓冲爬到 30.4s 时一笔 74Mbps 突发把 est 从 16M 抬到 40M,过 29.9×1.25=37.3M 门槛 → 升 4K → 服务端 pacing 有效供给仅 16-20M,缓冲 80s 从 36s 掉到 6s(用户:每次升完就非常卡)
- 根因:est=滑动窗口(20s **活跃传输时间**)测的是突发速率;重填缓冲期背靠背拉流 burst 40-74M 是真的,但 4K pinned 后服务端 pacing 把长期供给压回 16-20M——burst est 对「扛不扛得住」是假信号
- 附带修掉倒挂 bug:×1.25 乘数原先只在缓冲 ≥30s 时生效,缓冲<30s 时升档门槛反而更低(方向反)

**修复(升档判据加「持续带宽」)**:`SabrMediaFetcher.getSustainedBitrateEstimate()` = 过去 60s **墙钟**内成功交付媒体字节 ÷ 墙钟跨度(固定含全部空窗;跨度 <15s 视为证据不足回退活跃 est,起播爬档不被卡)。HeightAware 升档门槛改为:①活跃 est ≥ 声明码率×1.25(乘数恒生效)②**持续带宽 ≥ 声明码率** ③降档后缓冲 ≥30s 且冷却 ≥3min。本网络 1440p 重填期持续 ≈18M < 29.9M → 4K 不再获批钉 1440p;千兆网络持续 48M+ 照常升。降档仍用滑动窗口 est(反应快)。

### 未决/风险

- [ ] **真机复测(r1658+)**:4K 播放中应出现 `bw gap counted:` 日志,慢小响应不再被过滤,est 回落到可持续值(<31.6M)后自动降到 308/303,看门狗重载不再死循环;好网络下 4K 仍能稳定维持(填充期 gap≈0 不受影响)
- [ ] 段间 ~10s pacing 的归属(服务端限速 vs 客户端队列上限)未最终定性——若为客户端刻意 2 段队列上限,gap 计时会系统性低估带宽;但升档滞回(缓冲 ≥30s 才升)保证最坏结果是 315↔308 震荡而非永久低档
- [ ] GC 风暴根因未治:4K VP9 段 buffer(10-25MB)把 ~400MB 堆打满,单次 46MB `response.body?.bytes()` 分配即触发连环 GC;根治需段落盘/流式处理,另立项目

---

## 10. 2026-08-30 「Auto 不升 1440、手动切正常」:sustained 分母摊入需求驱动停闸 → 定点死锁(commit 待推,§5 尾行修复)

### 现象(真机 logs_live.log 15:26-15:33,Sony BRAVIA)

- Auto 档起播 480p→720p→1080p60 正常爬,`sel=2(303,7.55M)` 后**钉死不再升**;active est(_bw=_)15:28:53 起 18-19M,早已过 308 门槛①(13.4M×1.25=16.8M),且无降档记录(门③豁免)——卡在门②持续带宽
- 手动切 1440(15:30:04,selection 重建单轨锁)后每笔 fetch 14-15MB/~9s → **持续 20-23Mbps,播放流畅**,证明管道实际远够 308

### 根因:sustained 的 60s 墙钟分母分不清「管道空闲因为需求低」和「管道空闲因为供给断」

`sustained = 过去 60s 交付字节 ÷ 墙钟跨度(全摊)` 的原意是防「重填期突发速率假信号 → 升完必卡」(§9 r1661)。但它有一个定点死锁:**pinned 低档 + 满缓冲时,管道只在「补一段 ≈10s 内容」的 10s 周期里活跃,其余全停闸空窗**——60s 窗口里 17s 爆发 + 28s 停闸,实测:

```
15:28:19 bufS=49.4 → 15:28:47 bufS=0.0(28s 零 fetch,满缓冲滑行)
15:27~15:29 全场交付 ≈60-75MB/60s → sustained ≈ 8-10M < 13.4M(308 档)
```

即 sustained ≈ **当前档消耗速率**(供给≈需求+服务端 pacing),恒低于高一档声明码率 → 从低档出发永远凑不出升档证据。手动切档走单轨组不经门②,所以一切正常。

### 修复(sustained 分母扣减需求驱动的停闸空闲,与 active est 的 gap 滑行量扣减同口径)

- `SabrMediaFetcher.recordFetchGap`:滑行部分(coast = runway − 10s 安全余量)记入新 `addSustainedGapSample`;seek/手动选档后的 gap 同样全扣
- `getSustainedBitrateEstimate`:分母 = `rawSpan − sustainedGapMs`(下限 1s 上限 60s)
- **判别力不变**:GC/断流/服务端 pacing 期间 runway 低、滑行扣不掉,空窗仍留在分母里压低 sustained → 315 防卡死意图保留;只有「满缓冲主动停闸」被豁免
- 增加诊断:YtSabrAbr 行新增 `sus=`(持续带宽 Kbps),与 `bw=`(活跃 est)并列,真机核对升档判定
- 风险(与 §9 已记一致):重填期 sustained≈突发速率,308↔315 临界网络可能再现「升 4K→pacing 供给不足→降档」一个循环;由门③缓冲 ≥30s + 冷却 ≥3min + 快速降档兜底,最坏是单次往返而非死循环/看门狗重载

### 待真机复测

- [ ] 1080p 起播满缓冲后应在 ~1-3min 内 Auto 升 1440(YtSabrAbr 行 sus= ≥ 13411K 且 bw= 过门槛)
- [ ] 真慢网络(供给 < 13.4M)时不误升;sustained 分母修正后 315 防卡死行为不回归(慢网升 4K 应仍被门②/③挡住)

---

## 11. 2026-08-30 「升 4K 后贴地滑行不降档 → 看门狗重载」:水位急救降档 + 升档 est 重锚

### 现象(真机 logs_live.log 20:17-20:20,Sony BRAVIA,v3.0.7 调试包)

- 20:17:47 Auto 爬到 308(1440p),20:18:19 升 315(4K)——升档当时合法(est 41M ≥ 26.6M×1.25、sustained 31M ≥ 26.6M、无降档记录)
- 随后网络劣化:单段 ~26.5MB 从 3.3s(60-63Mbps)涨到 7.8s(**27-32Mbps**),贴着 4K 声明码率 26.6M 滑行
- 缓冲 35.6s → 30.8 → 24.8 → 14.6 → 5.4 → **4.0s 全程一个档没降**(`down=1` 候选一直在),20:19:36 stall 看门狗触发 auto-retry → 会话 evict → 全新会话从 480p 重新爬 = 表现为「重载」
- est(bw=)整个滑行期报 35-52M,直到最后一刻(20:19:35,缓冲 4.0s)才塌到 15.3M——降档判据 `est < 声明码率` 这时才过,为时已晚

### 根因:降档判据依赖的 est 滞后,缓冲水位这个最硬的供给证据反而没参与判定

- est 是 20s 累计字节/累计时间滑动均值:升 4K 前两笔 60/63Mbps 大突发样本滞留窗口,劣化后旧快样本+滑行 gap 扣减把 est 长期抬在 35M+;
- sustained(60s)同样被突发样本稀释(实测劣化期报 36-44M vs 真实 27M);
- media3 / HeightAware 都**没有以缓冲水位为依据的降档条件**(水位只用于升档门③)——这是标准 DASH ABR 的缺口,YouTube 网页版按 buffer drain 判降档。

### 修复(本 commit,两处)

1. **水位急救降档**(`HeightAwareAdaptiveTrackSelection.updateSelectedTrack` 头部新增分支):
   `bufferedDurationUs < 8s` 且 `≤ 上次评估水位`(仍在下漏/持平,排除起播/重填期的正常低点)且升档后过 5s 宽限 → **无视 est 直接降到下一个低分辨率档**(一步一档;落到可持续档缓冲回 8s 以上自动停)。log 行 `YtSabrAbr: buffer-critical downgrade: ...`。阈值 8s < LoadControl MinBuffer 10s、max buffer ≥30s,只有真供给不足摸得到。
2. **升档 est 重锚**(`SabrMediaFetcher.reseedActiveWindow`,HeightAware 升档分支调用):升入新档瞬间清空活跃 est 窗口,种入「新档声明码率 × 4s」合成样本——旧档突发样本立即失效,est 从声明码率起步平滑接管真实样本;新档扛不住时 est 快速下探、正常降档不再迟钝。log 行 `YtSabrAbr: upshift reseed: ...` / `YtSabr: bw reseeded: ...`。仅升档调用(降档时 est 高估无害,不清)。

### 待真机复测

- [ ] 4K 贴地滑行场景:缓冲到 8s 前应出现 `buffer-critical downgrade`(4K→1440p),不再走到 stall 看门狗重载
- [ ] 重锚生效:升档后 YtSabrAbr 行 `bw=` 应立即回落到新档声明码率附近,而非滞留 40-70M
- [ ] 好网络回归:4K 正常播放时不应触发水位降档(缓冲 ≥8s 且水位回升);正常升降档无横跳(3min 冷却仍在)

---

## 12. 2026-08-30 「Auto 不升 1440p、手动切正常」:升档乘数 ×1.25 → ×1.1 + sus 垃圾尖峰修复

### 现象(真机 logs_live.log 20:45-20:52,高码率源,Sony BRAVIA)

- Auto 爬到 303(1080p)后不再升 308(1440p),`up=1` 候选全程都在;手动切 1440 流畅 → 管道够,是升档门槛问题
- 本视频声明码率整体虚高:303=22.26M、308=41.56M、315=110.5M(正常 1080p≈5.7M/1440p≈13.4M)
- 升 1440p 两道门:①活跃 est ≥ 41.56×**1.25**=51.9M ②sustained ≥ 41.56M。实测管道 44-75Mbps(fetch 逐笔),但活跃 est 滑动均值(掺 0 供给 gap 样本)整场天花板 ~40.6M,望 51.9M 永不可及 → 门①挡死
- 铁证 20:47:14.750 `bw=32947K sus=55972K up=1`:门②已过(sus≥41.56M),只差门①的 51.9M
- 附带:该会话 sus= 多次出现 494511K/635257K(500M+,物理不可能)——`activeSpanMs.coerceIn(1_000,…)` 在停闸空窗接近全跨度时把分母夹到 1s 所致

### 修复

1. 升档乘数 ×1.25 → ×1.1(`HeightAwareAdaptiveTrackSelection`):门①原防「突发撑高 est 升完必卡」,升档重锚(§11)已结构性消除该风险(升完 est=声明码率起步、扛不住立刻塌+水位急救兜底),乘数只保留防临界抖动余量;1.25 在声明虚高的视频上把门槛抬出活跃 est 天花板,升档永批不下来
2. sus 证据不足返回 -1(`SabrMediaFetcher.getSustainedBitrateEstimate`):gap 扣减后跨度 <15s(原夹到 1s)返回 -1 回退活跃 est,不再产生 500M 垃圾值

### 待真机复测

- [ ] 高码率源(本视频)Auto 应能升 1440p:门①≈45.7M,活跃 est 恢复期 40-56M 域应有通过窗口
- [ ] 好网络:4K(110.5M 声明)仍大概率批不下来(isinstance est 天花板 ~40M < 121.6M)——4K 实际消耗远低于声明,若需 4K 再议「用实测消耗替代声明码率做门槛」另案
- [ ] sus 垃圾尖峰应消失(YtSabrAbr 行 sus= 不再 >100M)
- [ ] §11 三项复测不回归(水位急救、重锚、无横跳)

---

## 13. 2026-08-30 实测码率校准门槛(×1.1 仍卡 720→1080 临界后的根治)

### 现象(b94378d 包,真机 logs_live.log 21:03-21:05,同 §12 高码率源)

- Auto 爬到 302(720p60,声明 11.25M)后钉死到会话结束;303(1080p,声明 22.26M)门槛 ×1.1=24.5M,全会话遥测 bw 天花板 23.37M、26.26M(sus)——**连续两头擦线不过,差 5-8%**
- 32:44-46 结构性证据:管道 fetch 实测 29-57Mbps,但 est = 18-24M:
  - 起步 pacing gap 全额入账(runway=-65 快照滞后 → coast=0,15 个 ~2s 的 0 供给样本)
  - 每个停闸周期漏 5s(42.8s gap 只免掉 37.9s,coast 用 gap 起始 runway,扣不掉后续播放消耗)
- 结论:×1.25 → ×1.1 连续两轮都是治标——声明码率虚高 ~2×(302 声明 11.25M 实测 6.3M、303 声明 22.26M 实测 ~11.5M,两个独立口径:段字节数、缓冲增速,互相吻合)+ est 被污染读低,双失真下任何乘数贴脸

### 设计(复盘通过,见上节对话推演)

全部候选档门槛换地基:required = candidateDeclared × **calib**(当前档实测消耗/声明,clamp [0.35, 1],未实测退 1.0=声明行为),乘数取消 ×1.0:

1. `SabrMediaFetcher.getMeasuredBitrateBps(itag)`:MEDIA_END 挂账(itag → bytes + 段数,单调 seq 去重),码率 = bytes×8000 / 段数×平均段时长(INIT duration/endSegmentNumber);<3 段返回 -1(起播首 ~16s 维持旧行为)
2. `HeightAwareAdaptiveTrackSelection`:当前档 declared×calib = 实测消耗 → **降档判据落到真实消耗**(est 起伏 18-24M 不再每停闸周期误降);升档候选按同内容系数外推真实需求;门②持续带宽也改对校准门槛
3. **升档重锚基准同步校准**:锚 declared(声明虚高源的档一升完 est 就"够再下一档"→连环误升);锚 declared×calib = 预估真实值,需真实带宽顶上来才续爬
4. `recordFetchGap`:runway<0(快照滞后)→ 全额当需求空闲,不再惩罚 est

### 复盘结果(按 21:03-05 日志决策级重放)

- 卡 720 那场:eff(303)≈11.1M → 21:03:55-57 升 1080p(实际:5 分钟钉 720);eff(308)≈20.8M → 21:04:48 升 1440p;315 不虚火
- 长期停闸复盘:停闸期 est 冻结不漂移(实测 17.6M→18.1M),恢复头两拍 sus=5.2M 被 gate② 挡住(正确),sus 5.7s 恢复后放行;est 污染窗口 18M vs 实测 6.3/11.5M 门槛裕量 >50%,误降消失
- §11 4K 重载案例:新策略下 4K 门槛 ~57M,27M 管道根本升不上去,事件从根上不发生

### 待真机复测

- [ ] 同视频 Auto:~10s 内升 1080p、~1min 内升 1440p(YtSabrAbr 行新增 **meas=** 可核对实测值与 calib)
- [ ] 无误降:升到 1080p/1440p 后跨停闸周期不应掉回(降档只由水位急救或 est<实测消耗触发)
- [ ] 4K:声明 110.5M×calib≈44-57M,今晚 pipe 不够则稳定留 1440p,不虚火
- [ ] §11/§12 各项不回归(水位急救、重锚、无看门狗重载、无横跳)

---

## 14. 2026-08-30「Auto 升 1440p 后 1s 打回 → 3min 冷却锁死在 1080p」:Format.id 前缀致 calib 死锁 + 回降宽限

### 现象(82b8119 包,真机 logs_live.log 21:27-21:29,新视频,声明值正常)

- 21:27:13 Auto 爬梯正常(302→303),21:27:31.79 **升 308(1440p)成功**(bw 15.6M ≥ 声明 14.48M)
- **1 秒内(21:27:32-35)打回 303** → 记 lastDowngrade → 3min 升档冷却 → 21:27:32-21:30:32 锁死 1080p
- 21:29:30 用户手动切 1440(fmts=308 单轨组)正常播放——管道没问题的又一例证
- 三条 `upshift reseed` 全部 `calib=1.0`,而同帧 ABR 行 meas=1761K/3572K 有值 → **实测校准整场没生效**

### 根因一(calib 死锁):media3 TrackGroup/Merging 层重写 Format.id

`HeightAware` 用 `Format.id.toIntOrNull()` 拿 itag;真机重锚日志实证 id 实为 **"0:302"**(media3 源格式在 Merging/TrackGroup 处理时被子序号前缀化)→ toIntOrNull=null → currentItag=-1 → calib 恒 1.0 → 门槛退回声明行为(声明值正常的视频靠运气加深爬梯,虚高的照旧卡死)。

### 根因二(打回-锁死循环):重锚把 est 精确锚在新档门槛上

- 21:27:31.79 升 308:重锚 est baseline = 14483466(calib=1.0 → 精确=声明值=308 门槛)
- 新档 init/段请求起步期(缓冲 0.7-10s,runway 低)几笔 0 供给 gap 样本把 est 拽到 14483K 以下
- 下一次评估 `required(308) > effective` 成立 → 打回 303(打回走 `f.height<currentHeight` 分支记 lastDowngrade)
- 3min 冷却:期间无论 bw 多高 enableUpgrade=false → 21:29:30 用户手动切档中断观察

### 修复

1. `itagOf(Format)`:id 取最后一个冒号后段再 toIntOrNull,兼容 "0:302"/"302"/null → calib 真正生效(本视频 calib≈0.47,308 门槛 14.48M→6.8M)
2. 升档后 10s 禁止 est 回降(best 落在 lower height 且距 lastUpgrade<10s → 维持现选):起步期不依赖 est 边界判定,真饿由水位急救路径(5s 宽限)兜底

### 待真机复测

- [ ] 重锚日志应出现 `calib=0.xx`(非 1.0)——"0:" 前缀确认在本设备复现
- [ ] 升 308 后 10s 内不回落;停闸周期恢复也不落(门槛=实测×calib,est 污染窗口裕量大)
- [ ] 4K(声明 28.45M×calib≈13.4M)本管道 est 19-40M 可能真升 315——观察是否扛得住(扛不住应走水位急救一步降回,非看门狗)

---

## 15. 2026-08-30「没稳住 1440p」:calib 新采样噪声把 4K 误批 + 冷却锁死救回后的档位(终局:冷却取消)

### 现象(r1732 包,真机 logs_live.log 22:02-22:14,新视频,315 声明 105M)

- 22:10:19 升 308(1440p)后 3 秒就决策 315(4K):此时 calib 来源 303 刚升入只有 3-4 段样本,比值偏低被压到 **0.35 地板** → 4K 门槛 105M×0.35=36.9M,est/sus 40-60M 批过
- 4K 真实消耗 ~21M、pacing 有效供给 ~20M(活跃吞吐 60M+ 但停闸摊薄)→ 贴地,74s 后缓冲 5s → **水位急救 315→308(22:11:49)→308→303(22:11:57)→302**,全程干净(零 stall 零 watchdog,§11 机制按设计工作)
- 22:12:02-06 重新爬回 303,缓冲回填满 45s、门槛 12.7M 可负担——但 22:11:57 降档重置冷却 → **3min 冷却硬锁到 22:14:57** → 用户被迫 22:12:39 手动切 1440(单轨组,播得动)

### 两处修复(82b8119 之后的迭代)

1. **calib 成熟度地板**:实测段数 <5 → 门槛地板 0.65、<12 → 0.5、≥12 才 0.35(`getMeasuredSegmentCount`)。第一分钟内刚升档的新采样(噪声)不再把高档门槛拉穿——22:10:19 那一刻 4K 要求 105×0.65=68M,直接批不下来
2. **3min 升档冷却取消(用户决策)**:降档后仅凭「缓冲 ≥30s 才许升」门槛回弹;横跳防护由 30s 缓冲闸 + 升档后 10s 禁止 est 回降 + 重锚基线承担。22:12:05 那类状态(缓冲满、bw 23M vs 门槛 18.1M)即刻回 1440p,不再干等 3 分钟

已知残余:4K pacing 供给≈消耗(20-21M)本就临界,成熟采样后仍可能在 est 高位(>43M)瞬间获批→漏光→急救降回,形成分钟级 315↔308 循环;最坏情形无看门狗重载、每步干净(init+重锚),属可接受边界;若真机观察到循环过频,再议「顶档升档要求 sustained ≥ declared×0.6」专项。

### 待真机复测

- [ ] 升 308/303 后重锚日志 `segs=` <5 时 calib ≥0.65,4K 不再 3s 内获批
- [ ] 急救降回后缓冲回满即自动回 1440p(无 3min 空窗),无需手动切
- [ ] 315↔308 循环若出现,记录频率与每次是否水位急救(非 watchdog)

### 2026-08-30 追加(方案B,用户决策,96d2390 后)

r1735 复盘通过(急救降回秒级回档、零 watchdog),唯一遗留:本视频 4K pacing 有效供给 (~20M) ≈ 真实消耗 (~21M) 天生临界,升 315 → 60-95s 漏光 → 急救降回 → 秒级爬回,分钟级 315↔308 干净循环。方案B:顶档(组内 height ≥2160 的最高档)升档额外要求 `sustained ≥ declared×0.6`(TOP_TIER_SUSTAINED_PERMILLE,声明虚高 ~2× 故 0.6 远低于真实消耗;本视频 63M vs sus 峰 57-59M → 4K 不批,稳 1440p;千兆管道 sus >63M 照常上 4K)。

## 16. 2026-08-30「升 2160 又失败」:声明码率口径修正 peak → averageBitrate + calib 取消 + 顶档 ×1.1 重标

**现象(23:00 前后真机,视频 4fBaRNYSSOY)**:ABR 按既定机制一路爬到 4K(itag315)后网络塌方,降档 1 步没救回来,水位急救/stall #1→#2 全走完,整段重载回 720p。

**决策级复盘——门槛"全部合法通过",失真在口径**:

| 时间 | 事件 | 判据数据 |
|---|---|---|
| 22:59:25 | 窄选起步 [298,302] | bw=14K |
| 22:59:48 | 升 308(1440p) | calib=0.751(segs=0),reseed=12.03M |
| 22:59:56 | 升 315(32.3M peak 声明) | calib=0.779 → 门槛 25.2M;est 31.2M 过;顶档 gate 0.6×32.3M=19.4M,sus 28.4-34.5M 过 |
| 23:00:39 | **rn=19 fetch 仅 942B/1.8s** | est 40509K→6160K 崩塌起点 |
| 23:00:55 | buffer-critical:315→308(一步) | bufS=4s,供给已 ~7Mbps(15s 下 15MB) |
| 23:00:57 / 23:01:24 | stall #1 → retry #2(同位置 72534ms);rn=21 47MB/29.6s=12.7M | 连 1440p 都养不起 → 整段重载回 720p |

**联网查证口径**(本节关键结论):InnerTube `/player` 每格式自带两个字段——`bitrate`=**VBR 峰值**、`averageBitrate`=**真实平均**(≈ contentLength/duration);VBR 视频上 peak 比真平均高 ~60-75%(实测样例 itag137:2.0M peak vs 1.19M avg,clen/dur 验证相等)。Google 官方 VP9 VOD 建议 2160p60 编码目标 ~18M;JDownloader itag 表 VP9 4K 标 ~20M;本视频 315 实测消耗 23.4M(与区间吻合)。**此前的声明显然虚高,而 calib/顶档 0.6 全部在 peak 口径上叠修正,连环补偿注定顾此失彼(105M 声明 vs 本视频 32.3M 声明结论相反)。**

**修改(已实施)**:
1. **resolver 全链路 declared 换 averageBitrate**(YoutubePlaybackResolver):`buildSabrTrack`/`parseFormat` 优先 `averageBitrate>0` 回落 `bitrate`;NewPipe raws 自算 `clen×8/durMs`(extractor 已解析进 ItagItem,`Stream.getItagItem()` 可达),Piped 无字段填 0 回落 peak(旧行为);
2. **ABR calib 机制整体取消**(用户决策):required=f.bitrate 裸判据;成熟期 calib 本就收敛 ≈1,只去掉未熟期折算噪声(采样/地板全删);
3. **顶档门槛保留、基准重标**:sustained ≥ declared×**1.1**(旧 0.6 是 peak 虚高修正;真平均=实需后,1.1 是 60s 均值口径的 VBR 尖峰余量)。本视频 315:门槛 19.4M→~25.3M,塌方段(sus 8M)永不批;
4. 升档重锚锚裸声明 `reseedToBitrate(newDeclared)`,日志去 calib 段。

**参照源码**:NewPipeExtractor fork(extractor/src/main/java/…/services/youtube/YoutubeStreamExtractor.java:1407-1410 已设 contentLength/approxDurationMs;ItagItem.getBitrate=peak)。web 佐证:FOSWLY/vot.js 类型定义、youtube-ext VideoFormat 文档、原始响应 gist(bitrate vs averageBitrate 实测)、developers.google.com/media/vp9/settings/vod。

**未决(下次观察)**:水位急救只降一步,bufS<4s 且已跨两档可降时是否直接跳两档?本次不改,先看口径修正后的表现。

## 17. 2026-08-30「4K 边缘档反复横跳、级联切档卡顿」:顶档定向冷却 3min

**现象(23:28-23:31 真机,新代码 babff35 已生效:重载/stall 零次、降档全走水位急救、reseed 无 calib)**:视频 4fBaRNYSSOY 的 4K 真实消耗 ~30-31M(meas 实测),网络持续供给在 27-42M 晃——供给 ≈ 需求的边缘档。循环:重填期(播低档,管道空闲)突发 est 40-60M、sus 41M 过升档门槛(32.3M + 顶档×1.1=35.5M)→ 升 4K → 边播边吸 pacing 供给 ~30M,buffer 40s 漏到 5-6s → 水位急救**级联**(315→308→299,每步拉新 init=一次卡顿)→ 低档重填到 30s+ → 又过门槛 → 再升 4K。3.5 分钟两轮完整循环,用户感知「不重载但一直在切、有部分卡顿」。

**结论**:这不是回归,是供给 ≈ 需求时边缘档的必然震荡;防抖缺失。

**修法(已实施,用户选定方案1)**:水位急救从**顶档**(height≥2160)降下时,`excludeTrack(leavingIndex, 180s)`——顶档 3 分钟内不参与候选;期间 1440p/1080p 升降完全照常。与 §15 已取消的「全档 3min 升档冷却」本质不同:那个把全部升降锁死、用户被打回 1080p 后连 1440p 都升不了;本冷却只锁刚崩的顶档,可持续档位照常工作。非顶档的水位降档不加冷却(降的是可持续档,回弹无碍)。冷却到期自然恢复试顶档;期间想立即回 4K 走手动切档。3min 覆盖一个完整误批-回填周期(实测周期 ~55-85s)。

**未决**:级联降档(315→308→299 三步三次卡顿)是否在水位 <4s 时跳两档——未做,待观察顶档冷却落地后的实际体感。

## 18. 2026-08-31「1440p↔1080p 临界来回切」:降档滞回余量 ×0.85(双阈值死区)

**现象(00:01-00:04 真机,新视频,308 声明=真平均 16.76M)**:00:01:40 est 17.9M 升 1440p → 00:02:13 est 滑到 15.8M(只差门槛 16.76M 的 6%)→ 立即降 1080p → 00:03:37 est 17.9M 又过线升回。全程 buffer 34-40s 充足,纯 est 穿线切换,每次拉 init 段=一次卡顿,3 分钟三轮。

**根因**:declared=真平均后,est 的巡航值(供给滑动估计,含 pacing/gap 样本)天然骑在相邻档门槛 ±10% 区间——这是常态而非异常。旧判据 `required > est` 无降档滞回,单样本穿线即降;降档后又因「3min 冷却已取消 + 缓冲 ≥30s」立即放行升档,est 回线即弹回 → 临界档循环。alpha.2 的顶档冷却只管 315 水位降档,不管稳态 est 穿线,管不到这。

**修法(已实施)**:classic ABR 双阈值滞回——**当前档(i==selected)降档判据 = required×0.85**,升档候选门槛保持 required 全额(预留 15% 死区)。est 15.8M > 14.25M → 稳守 1440p;真饿(est<14.25M)照降,水位急救(<8s)兜底。分工:临界抖动归滞回、真饿归水位、升档起步期归「10s 禁回降」、边缘档回弹归「顶档定向冷却」。四处机制互补不重叠。

**未决观察**:×0.85 是否需要按档位差异化(如 1080p 以上收紧到 ×0.9)——先看实际体感,单值够用就不加复杂度。

## 19. 2026-08-31「起播一直 2160 然后 ~16s 一轮无限重载」:冷启动爆发样本直跳顶档 + stall 重载无记忆

**现象(20:04-20:05 真机 logs_live.log,51 分钟视频 sid=p6mdaGH8aODvZYiRlM1kJA)**:起播 720p 首帧后 34ms 松开起始高度 cap → ABR 首评即从 720p **一步直跳 itag315(2160p,声明 26.9M)** → 切轨发生在 pos=0 首帧前 → 4K 数据其实全部拉到位(rn=2 一次 28MB/2.7s=84Mbps,init+seq1 10MB+seq2 18MB,c2.mtk.vp9.decoder 重建成功 output format 3840x2160 都出来了)→ **但之后 6s 再无任何 SABR fetch 发出**,播放器停在 BUFFERING/视频轨 null/`buffered=0%` 永不 READY → 9s 后 stall 看门狗 `auto-retry #1 @pos=0ms` **整链路重启**(metadata→playurl→cdn→prepare)→ 回到 720p READY → `recovered, counter reset` → 34ms 后同样误判再跳 4K → 再 stall。三连循环 @pos=0/138/232ms,每轮 ~16s,永不升级(每轮都是 retry #1,恢复发生在 720p 段把计数器清零)。

**根因一(冷启动误判,§本档)**:升档 sustained 闸门被整体废掉——`SabrBandwidthMeter.getSustainedBitrateEstimate()` 在持续带宽证据不足(<15s 跨度,fetcher 返回 -1)时**回退到活跃传输 est**,而活跃 est 窗口刚被 2 个 720p 段的爆发样本(rn=0 2.5MB/0.3-1s、rn=1 3.7MB/0.5s → 20-86Mbps 突发)撑到 33-58M,顶档门槛 26.9M×1.1=29.5M 「合法通过」。首帧后松 cap 触发重建 selection(2 轨→6 轨组),新实例首评 currentHeight=720、canUpgrade=true(无降档史)、sustained=假值 → 720p 直跳 2160p,且 reseed 把 est 锚死在 26.9M + 10s 禁回降。

**根因二(重载无记忆)**:看门狗 auto-retry 走整链路重启,ABR/带宽窗口/excludeTrack 冷却全部随实例销毁清零;每次恢复都在 720p 段(counter reset),同一个爆发误判必然复发——无状态机的同坑循环。

**修法 ①(冷启动防直跳,HeightAwareAdaptiveTrackSelection)**:
- sustained 改用**原值**(`SabrBandwidthMeter.getSustainedBitrateEstimateRaw()`,新增,-1 不回退)——证据不足(<15s)时 `sustainedEvidence=false`,**一律禁升档**;首档由起始选轨/高度 cap 决定,起播不被卡,证据成熟(连续拉流 15s 墙钟)后自然放行。
- **升档逐级爬**:候选只允许「下一个更高分辨率档」(未排除轨中最小严格更高 height;同 height 多 codec 变体全部放行)——爆发 est 误判的最坏后果从「一步到顶 4K」降为「多升一档」,真扛不住由滞回(§18)/水位急救/顶档 sustained×1.1 接管。降档不在此限(放开全部低档一步落位,2026-08-27 既有语义)。
- 诊断日志 `YtSabrAbr` 的 `sus=` 同步改打原值(旧打的是回退值,误导取证——20:04 日志里 sus=32884K 实为 -1 回退成活跃 est 的假值)。

**修法 ②(跨重载记忆,SabrAbrMemory 新单例)**:PlayerScreen stall 看门狗触发时,若 YouTube 请求且 `pos < 30s`(冷启动误跳期)→ `SabrAbrMemory.noteStartupStall()` 记进程级时间戳;重载后**新建**的 HeightAware 实例在 3min 冷却内跳过顶档(≥2160)候选(日志 `top-tier startup-stall cooldown: skip itagX(2160p), remain Ns`,每实例一次)。低档升降/手动选档不受影响。单例进程级不按 videoId:重载后立刻重进同一视频正是主场景;误伤面 = 起播 stall 后 3min 内换看其它 YouTube 视频不自动上 4K,可接受。

**log add(③切轨停发取证,DefaultSabrChunkSource)**:rn=2 之后 getNextChunk 再未被调用是「loader 停发」的直接死因,但其卡点在 media3 内部还是 chunk source 内部无证据。补四类打点(均为 chunk 粒度低频):
- `updateTrackSelection`:切轨时刻 sel 旧→新(高度)+新轨 chunkIndex 状态;
- `chunk completed`:init/media 交付回执(itag/bytes/当前 sel);
- `shouldCancelLoad=true`:在途 chunk 被取消(切轨取消链路);
- `chunk load error` + `getNextChunk → endOfStream(...)`:错误与拒发路径。
下轮真机若再现「起播切轨后停发」,由这些日志界定:有 `updateTrackSelection`+`chunk completed` 但无后续 `YtSabrAbr`(getNextChunk 入口日志)→ media3 loader 侧卡死(需往 sample stream 重建方向查);有 endOfStream/取消 → chunk source 侧。

**待真机复测**:①起播应稳在起始档 ≥15s,然后 1080→1440→2160 逐级爬(真网络扛得住才继续);②若起播仍 stall,重载后日志应出现 `top-tier startup-stall cooldown`,顶档 3min 不进候选,循环即断;③切轨停发的直接死因由新增日志定位。

### 19.1 2026-08-31 20:28 真机首验:死循环已断,但「无证据一律禁升」矫枉过正——升档拖一分钟

**现象(20:28-20:30 真机,修复后首验)**:零 stall、零重载、逐级爬生效(修复核心工作);但 720p 卡了 **53s** 才升 1080p,**115s** 才到 1440p,用户报「升档怎么要一分钟」。

**归因(日志逐帧)**:首灌 11s 灌满 ~48s 缓冲期间,每次 chunk 都有 ABR 评估机会,但 `sus=-1`(显示为 0K)→ 首版「无证据一律禁升」把非顶档梯子也冻死;随后缓冲满 → loader 停拉 → **42s 零次 getNextChunk = 零次评估**(ABR 只在 getNextChunk 时跑),梯子错过天然窗口后要等缓冲漏到 10s 才有下一次;15s 证据成熟期正好落在满缓冲空闲期里。之后每次升档 reseed 又把 est 锚死在新档声明值(5.7M),est 爬回 1440 门槛 13.4M 又花 ~2min。

**修订(2026-08-31 二版)**:
1. **撤「无证据一律禁升」**:非顶档冷启动照常爬(活跃 est 门 + 逐级爬约束,误判最坏=多升一档可回退);**顶档防死循环不受影响**——顶档 ×1.1 闸读 sustained 原值,-1 恒小于门槛,冷启动 4K 依然自动被挡。
2. **SUSTAINED_MIN_SPAN_MS 15s→10s**(SabrMediaFetcher):ABR 评估饥饿是结构性约束(满缓冲零评估),首灌窗口实测 ~11s,15s 成熟期落在空闲期=顶档永远要等 ~50s;10s 让顶档证据在首灌窗口内成熟。
3. **冷启动升档跳过 reseed**:锚点把 est 压在新档声明值,梯子每步都被拖(20:29:04 升 1080 锚 5.7M,est 从 2.8M 爬回 13.4M 花 ~2min);证据成熟后的稳态升档保持重锚语义不变。误判兜底由水位急救/滞回承担。
4. 显示修正:`sus=0K` 实为 -1(整数除法 -1/1000=0),负值原样显示,不再误导取证。

**诚实判断**:本视频管道 sustained 实测 ~20-25M < 4K 需求 29.5M(26.9M×1.1),最终停在 1440p 是正确结果非 bug;夜间带宽好转后 4K 自然放行。

**待真机复测**:起播几秒内应完成 720→1080→1440 阶梯(首灌窗口内逐级);4K 仅当 sustained ≥ 声明×1.1(本网络 ≈ 停 1440p 正常);顶档 stall 冷却与切轨停发取证日志维持原验证点。

### 19.2 2026-08-31 20:45 真机二验(P11-75c 后):续播场景重建窗口连升两档→看门狗死循环;冷启动锁档 10s

**现象(20:45-20:46 真机,续播 pos=1569s)**:READY(720p) → 首帧松 cap 重建 6 轨组(**样本队列整体丢弃**,BUFFERING video=null) → 36ms 后梯子升 299(1080p) → 4s 后再升 308(1440p,首档尚未渲染)→ 新档 init 请求(带 2s 服务端 backoff)排不上队 → bufS=0.-9(负载位置落后播放头,playhead 前方无数据)→ 视频轨永不激活 → 8s 看门狗 `stall @pos=1569901ms buffered=50%` → 整链路重载 → 续播同剧本再演,3 轮循环,每轮 retry #1(pos>30s,②的起播 stall 记忆不触发;且卡在 1440p 非顶档,记忆也救不了)。

**根因**:P11-75c 撤掉证据门后,冷启动梯子**没有任何水位/时间门**——cap 释放重建是每次会话必经的队列整丢点(起播 pos≈0 便宜、续播 pos=1569s 同样整丢刚灌的 6s),重建窗口内梯子连升两档,切轨请求挤进重灌期撑爆 8s 看门狗。19 版的 20:04 死循环是「重建窗口 + 直跳顶档」;本轮是「重建窗口 + 连升两档」——重建窗口是共同死因,梯子必须绕开它。

**修法(已实施,用户拍板「起播锁档 10s 没问题」)**:`canUpgrade` 加冷启动时间锁——selection 实例创建(≈重建时刻)后 **10s 内禁升档**(死亡窗口 8.8s,10s 覆盖;比 30s 水位门可预测,慢网络下灌 30s 缓冲会拖更久)。期满梯子自由爬:档内 ABR 切换**不丢样本队列**(队列整丢只发生在选组重建),无缝。原「首档豁免(lastDowngrade=0 不受 30s 水位限)」被锁取代;降档史语义不变(降档后仍需 ≥30s 缓冲回升)。

**遗留(下轮修)**:①**僵尸拉流**——重建丢弃旧 sample stream 后,在途 chunk load 未被取消:`SabrDataSource.open()` 同步阻塞在 `fetcher.getNextSegment()`(SABR POST 循环),media3 的 cancel 打不断;本轮该僵尸 6 次重复拉同一 seg=336(各 3.3MB 共 ~20MB 废流量),独占串行 fetcher 4s,把新轨 init/段请求全堵在后面,是重灌窗口被撑到 9s 的放大器。修法方向:getNextSegment 支持取消中断(DataSource.close 置位,循环检查);②seg=336 重复 6 次的 getNextSegment 内部循环终止条件需查(一次段请求拉了 6 个 POST)。

**待真机复测**:续播(pos>30s)起播应在 720p 稳住 ~10s(重建后 1-3s 内视频轨激活、READY),10s 后无缝逐级爬;全程零 stall 零重载。若仍卡,看新增 chunk 日志定位僵尸拉流占比。

### 19.3 2026-08-31 21:01 真机三验(P11-75d 后):10s 锁生效,但白名单丢包饿死续播重灌——在途请求 itag 入白名单

**现象(21:01-21:02 真机,续播 pos=1569s)**:P11-75d 的 10s 锁工作正常(重建窗口内零 upshift,恢复后梯子 21:03 正常爬 303→308→315),但**首次续播仍在重建后 ~10s 饿死**:`READY(720p)→ 重建(队列整丢,BUFFERING)→ 9.9s 后 stall @pos=1569947ms buffered=50% → 重载`,第二轮恢复仅 2.2s 后正常。

**真凶(§19.2 预判的「僵尸拉流」实锤 + 精确机制)**:重建后新 6 轨选组初始档=index 5=**itag302**(720p webm,bitrate 降序组的末位),`selectFormat` 把 fetcher 的 `videoFormat` 从 298 翻成 302;而在途旧 chunk(298 seg=336)还在 `getNextSegment` 循环里——processPart 的**广告白名单 `[audioFormat, videoFormat]=[139, 302]` 把服务端每次都回来的 298 段数据当广告丢弃**(`skip ad/unrequested MEDIA_HEADER itag=298`)→ `hasSegment(336)` 永假 → 六连重试(每次 POST 3.3MB,含一次 5.4s 慢响应)独占串行 fetcher **8.5s** → 新轨 init 21:01:59.99 才被服务,看门狗 21:02:00.81 开枪,**差 0.7s**。第二轮无在途冲突所以 2.2s 即恢复。

**修法(已实施,SabrMediaFetcher)**:白名单 = 当前选中格式 **+ 在途段请求 itag 集合**(`pendingRequestItags`:getNextSegment 进入时加、finally 移除;MEDIA_HEADER 与 FORMAT_INITIALIZATION_METADATA 两处过滤同步并入)。在途请求的响应不再被丢,旧 chunk 一次 POST 即完成(<1s),串行 fetcher 不再被占。广告防御语义不变:从未被请求过的 itag 照丢(广告段只可能出现在非请求 itag 上)。

**待真机复测**:续播应在重建后 1-3s 内出画面(720p 稳 ~10s),全程零 stall 零重载;日志不应再出现 `skip ad/unrequested` 丟在途 itag + `getNextSegment: no seg ... (retry)` 连发。若仍有饿死,查 getNextSegment 重试循环的其他出口。

## 20. 2026-08-31「23:25 中段重载」:冷却到期即回 4K → 漏 49s → 水位急救差 0.6s 输给在途(A/B1/B2 三修)

**现象(23:20-23:25 真机 logs_live.log,视频 IW5NIdD1sGc,315 声明=真平均 26.6M)**:起播两次 stall(pos=0,23:20:41/57)记入顶档冷却 180s → 23:22:36 重开后正常爬到 1440p,23:22:55 冷却剩 62s 正确跳过 4K → **23:23:57 冷却到期,2s 内 ABR 立刻回 4K**(23:23:59,rn=33 init itag315)→ 缓冲 26.3s→7.0s 匀速漏 49s → 23:24:48.052 水位急救 315→308 + 重拉 180s 冷却,但 **2ms 前已 staged 的 rn=37 仍载 4K 段**(3 段 39MB,seq32-34,7.6s 传完)→ 7.0s 缓冲 < 7.6s 在途 → 23:24:55 缓冲见底 BUFFERING(pos 冻 134051ms)→ 8s 看门狗 23:25:03 auto-retry #1 **整链路重载**。重载后新冷却把 4K 挡住,480→1440 稳定——用户所见「重载后降档正常」。

**根因解剖(三层延迟叠加,8s 阈值结构性必败)**:

| 层 | 机制 | 本例耗时 |
|---|---|---|
| B1 评估盲窗 | `updateSelectedTrack` 只在 getNextChunk 跑,4K 段循环 10-14s(传输 6-8s+里程碑间隔) | 23:24:36(bufS=11.7)→23:24:48(bufS=7.0)间 12s 零评估 |
| B2 staged 积压 | 急救只影响后续 getNextChunk,救不了已 staged 的 3 个 4K 段;且 holder/selectFormat 在 updateSelectedTrack **之前**取(上游 media3 是之后),同一次调用 staged 的段也用旧档 | rn=37 载 315 seq32-34 |
| B3 串行管道 | UMP 一票在途,积压 39MB 传完才轮得到 1440p 请求 | 7.6s(39MB @41Mbps) |

4K 期间 est/sus 全程失明:活跃 est 只计传输窗口(30-36M 恒 >26.6M×0.85 滞回线),sus 在 23:24:14 后掉 -1(证据窗失效);fetcher 排队间隔被旧 10s 滑行余量扣成 coast(水位 16.4s 下 14.2s 间隔,coast 扣 6.45s)→ pacing 有效供给 ~16M 在两个口径里都不可见。**8s 阈值的最坏反应线 = 盲窗 14s + 积压排空 8s + 替换段传输 4s ≈ 26s,结构性永远来不及**;本例只差 0.6s 是因为评估恰好撞在请求发出前 2ms。

**修法三件(已实施)**:

1. **A——顶档 sustained 分母收紧(SabrMediaFetcher)**:顶档在位时(当前视频 FormatId.height≥2160)`recordFetchGap` 的 sustained 滑行扣减余量 10s→20s(`TOP_TIER_GAP_RUNWAY_RESERVE_MS`):4K 失败期(水位 <20s)的 fetcher 排队间隔全额留在持续分母 → sus 塌到有效供给(~16M),冷却到期后的 4K 重准入闸(sus≥declared×1.1)被真证据挡住,不再被同一批低档突发样本「合法通过」。**只收 sustained 不收活跃 est**——est 若同步加严,千兆管道 4K 满缓冲滑行期(loader 停拉,缓冲 48s→10s 每周期 ~10s 空档)会被打成 0 供给样本误踢好管道。
2. **B1——顶档水位急救阈值 8s→20s(HeightAwareAdaptiveTrackSelection,`TOP_TIER_CRITICAL_BUFFERED_US`)**:顶档在位时水位 <20s 且评估间回落即触发(非顶档维持 8s 不动)——覆盖 B1+B2+B3 的最坏反应线。本例复盘:23:24:24 评估 bufS=14.5(自 20.5 回落)即触发 → 23:24:48 的请求载 1440p → 谷底 ~3-5s 活着,不触发看门狗。假阳性代价=180s 顶档冷却(升 4K 本就要求缓冲 ≥30s,重爬周期天然重叠,边际成本小);假阴性代价=看门狗重载(~11s 冻结+整链重启),不对称支持提前触发;千兆管道 4K 缓冲只涨不跌穿 20s 不受损。
3. **B2——决策后重读 holder(对齐上游 media3,DefaultSabrChunkSource)**: getNextChunk 的 staging holder 与 `fetcher.selectFormat` 移到 `updateSelectedTrack` 之后按新 selectedIndex 重读(决策前的候选/合成 iterator 语义不变,用 preSelectionHolder)——原顺序使切档决策对同一次调用 staged 的段无效,每次切档(急救/升档)白吃一个循环生效延迟。

**分工**:A 治「失败证据进 sus,防冷却到期后被同一批突发样本快速重准入」;B1 治「进来了也必须在死前退出去」(确定性,顺带拉 180s 冷却);B2 治「决策到生效多等一个循环」。三者互补;A/B2 不改变 4K 首次准入(那次凭的是 1440p 期真实突发传输,任何口径都拦不住,靠 B1 兜底退出)。

**待真机复测**:
- [ ] 同视频(或同边缘网络):4K 尝试应被 B1 在水位 ~14-20s 时踢下(日志 `buffer-critical downgrade: bufS=14s` 一类),零看门狗重载;
- [ ] 顶档失败后的 180s 冷却期内 sus 应塌到 ~16M 量级(非 30M+),冷却内 4K 重准入被挡;
- [ ] 千兆/好网络 4K 满缓冲滑行不误伤:staged 切档正常、est 不因满缓冲空档塌方;
- [ ] 水位急救触发的那次 getNextChunk,请求应立即载新档段(rn 不再夹带旧顶档段);
- [ ] 非顶档(≤1440p)水位急救仍在 8s 触发,行为不变。

## 21. 2026-09-01「升 1440p 视频冻住音频照播」:跨 codec 换解码器撞 codec 强制回收(VP9 粘性梯子 + 视频冻结看门狗)

**现象(00:30-00:32 真机 logs_live.log,新视频 1573s,v3.0.9-alpha.1)**:播放 ~1 分多钟后卡顿,之后**音频正常播、视频冻死**,画面清晰度显示停在 1080p 不动,用户手动退出。另:同晚 4K 段行为验证 A/B1/B2 全部按设计工作(会话 2:00:29:18 真实 sus=48.7M 升 2160 → 漏到 6.9s → 水位急救踢回 1440p + 180s 冷却,仅 2.3s 重缓冲,零看门狗)。

**根因(不是 ABR/网络,是解码器层)**:梯子 720p avc(298)→1080p avc(299,旧「同 height 保高码率变体」)→1440p 只有 VP9(308)→ 升 1440p **必然跨 codec 换解码器**。时间线:

```
00:31:25.5  avc 解码器原地重建(缓冲区账目乱,"discarded an unknown buffer")
            → MediaCodec::reclaim → 5.0s 后才 "Released by resource manager"
00:31:30.6  重建完成,继续播 1080p avc(~10s)
00:31:40.1  真正的 avc→vp9 切换 → reclaim 又卡 5.5s
00:31:45.7  vp9 就位(1440p 配置完成)——切换其实成功了
00:31:48.5  用户退出(距 vp9 就位 3s,第一帧还没渲染出来)
```

期间 ABR 已选 1440p 并在拉数据(升档发生)、渲染器停在 1080p 冻着(1440p 零帧渲染)、UI 清晰度显示跟实际解码高度(onVideoSizeChanged,显示=实际播放)如实停 1080p——三方一致。音频 aac 解码器独立,照常播;位置基 stall 看门狗(8s)因位置一直在走全程失明。

**联网查证(生态圈同类,平台层无解)**:[androidx/media #3059](https://github.com/androidx/media/issues/3059)(MTK 解码器,4K→2K 冻结,workaround `canReuseCodec`→`REUSE_RESULT_NO`)、[google/ExoPlayer #10369](https://github.com/google/ExoPlayer/issues/10369)(Amlogic STB,参考帧数不同档间切换解码器停吐帧)、[androidx/media #1615](https://github.com/androidx/media/issues/1615)(Pixel 6/7,官方 **bug: in platform**)。~5s 回收等待:AOSP [MediaCodec.cpp](https://android.googlesource.com/platform/frameworks/av/+/ea2b9c0/media/libstagefright/MediaCodec.cpp) 回收路径——codec 有未归还 buffer → `Can't reclaim codec right now due to pending buffers` → WOULD_BLOCK → 重试强拆(AOSP 等待 0.5s/次;实测 ~5s 为 MTK 定制 RM 重试策略)。同场对照:会话 2 同样的 avc→vp9 只要 **49ms**(旧实例干净,不走强制回收)——坑是概率性设备行为,app 不可治。media3 1.6+ 预热线(`experimentalSetEnableMediaCodecVideoRendererPrewarming`)只管播放列表条目切换,不适用流内 ABR。

**修法两件(已实施)**:

1. **VP9 粘性梯子(消触发面)**——HeightAwareAdaptiveTrackSelection 同 height 多 codec 变体改粘**全组顶档** codec(`isTopCodecVariant`,顶档必须从 fullGroup 取:窄选期 [298/302] 子集算不出整梯顶档;YouTube=VP9,顶档 avc 的视频自动反转):升档 302(720p vp9)→303(1080p vp9)→308→315 与水位急救降档全程单 codec,零解码器重建;旧规则会在 1080p 选 299 avc(码率 7.1M>303 的 5.7M),1440p 边界必换 codec,且降档路径(1440p→1080p)也会把 vp9→avc 引进来。起始档(窄选首评)同样粘 → 整场零切换。
2. **视频冻结看门狗(踩坑兜底)**——PlayerScreen 新增 `VideoFreezeThresholdMs=12s`:BUFFERING 挂死且**位置仍在前进**(音频驱动时钟)超阈值 → 走既有 auto-retry 恢复链(记 autoResumePositionMs、bump retryKey 重载续播、共享 MaxStallAutoRetry=2 预算)。阈值标定:必须让过合法解码器重建最坏情形(codec 回收 5.5s + 首帧 1-2s ≈ 8s)——8s 会正好打在恢复窗口里(本例 vp9 00:31:45.66 就位,8s 阈值 00:31:48.06 开枪,而用户 00:31:48.5 才退,差 0.4s 枪毙一个正在恢复的会话);12s 只兜不自愈的真挂死。与位置基看门狗分工:位置冻结(时钟全停)归 8s 老看门狗,「音频活视频死」归 12s 新看门狗。

**残余(已知不修)**:avc 解码器自身病倒原地重建(00:31:25 那道)是设备故障,粘性梯子消不掉,由看门狗兜底;VP9 拆起来干不干净无对照样本(vp9 从未当过被拆方),若将来出现 vp9 侧挂死,同样由看门狗兜。

**待真机复测**:
- [ ] 新会话梯子应全程 vp9:起始 720p 应选 **302**(webm)而非 298,升 1080p 应选 **303** 而非 299(YtSabrAbr 行 sel 对应 itag 核对);
- [ ] 升档到 1440p 应无解码器重建日志(无 `DMCodecAdapterFactory: Creating ... adapter for track type video`,无 `MediaCodec::reclaim`);
- [ ] 水位急救降档(1440p→1080p)应选 303 vp9,同 codec 无切换;
- [ ] 若再撞 codec 回收挂死(音频活视频死),~12s 应出现 `video freeze: BUFFERING ... with pos advancing, auto-retry` 并自动恢复,无需手动退出;
- [ ] 正常重缓冲(位置冻结)仍走 8s 老看门狗,行为不变。

## 22. 2026-09-01「07:22 一直黑屏,音频正常」:全档零帧渲染 × READY 态看门狗盲区(诊断三件 + 黑屏画质熔断)

**现象(07:22-07:25 真机 logs_live.log,同 1573s 视频,v3.0.9-alpha.2 后)**:续播 80s 起播后**全程黑屏但音频正常播**。5 轮会话:07:22:35 起(stall retry #1 @80s pos 12s 未出画)→ 07:23:00(READY 720p avc 298)→07:23:24 提前 ENDED →07:23:28(READY 1080p vp9 303,单格式会话)→ ~43s 再 launch →07:23:49(READY 720p,升档 4K 在途)→07:24:20 ENDED →07:24:24(READY 1440p vp9 308 单格式会话)→ 用户 11s 后手动退出。**关键证伪:720p avc 起始会话同样黑屏——§21「零帧只发生在 1440p VP9」不成立,当日故障与分辨率/codec 无关**。且位置/流完全健康:每轮会话 4-9MB 段连拉、bufS 到 47-48s(LoadControl 上限)、setFrameRate(60.0) 每轮 READY 都设上(解码器配置成功)、无 playback error、无 video size 上报(onVideoSizeChanged 零次)。

**另一未解**:前 4 轮在 pos≈100-128s 提前 STATE_ENDED(视频 1573s  never 播到头),每次 ENDED → reportPlaybackCompleted → 同视频重载循环——ENDED 时 app 无任何位置日志,无法判定是 sample 流早 EOF 还是时钟跳变(07:22 的 ENDED-position 诊断已加)。伴生 4 次 `SabrDataSource open ... InterruptedException → evict sid`(ExoPlayer cancel 在途 chunk 时 fetcher 打断,open 抛 IOException→evict 会话→重 harvest,与会话切换窗口吻合)。

**根因(结构盲区,两层看门狗共同失明)**:该故障态是 **READY + playWhenReady + 音频驱动位置前进 + 零帧渲染**——位置基 stall 看门狗(8s)要求位置不前进、视频冻结看门狗(12s)要求 BUFFERING,双双不触发 → 无限黑屏,用户唯一出路是手动退出(00:31 案与本案同构,§21 只处理了 BUFFERING 变体)。

**修法三件(已实施,PlayerScreen)**:

1. **决定性诊断日志**:①`onVideoSizeChanged` 打 `video size: WxH`(解码器真实出帧的系统级证据);②`onRenderedFirstFrame` 打回执 + 置 `frameRendered` 标志;③`STATE_ENDED` 打 `player ENDED @pos/buffered/duration/frameRendered`(提前 ENDED 案的位置取证)。下一次真机日志即可回答「零帧 vs 早 EOF vs 时钟跳变」。
2. **黑屏看门狗(READY 态变体)**:READY+音频前进但本会话从未渲染首帧,超 `VideoFreezeThresholdMs=12s` → 走既有 auto-retry 链(`autoResumePositionMs`+`retryKey` 重载续播);独立 `noFrameRetryCount` 预算(首帧真渲染即清零),与两条既有看门狗三态互补:位置冻结→8s、BUFFERING 视频死→12s、READY 黑屏→12s。
3. **黑屏画质熔断**:READY 零帧重试 ≥2 次仍黑,起始档压到 `BlackFrameHeightCap=1080` 重试(§21 对照 avc 1080p 可出画);若 720p/1080p 也黑则停手记 `video black: ... even at cap`(平台层故障非画质,避免同一坏档无限重载)。熔断标志首帧恢复时自动复位。

**待真机复测**:
- [ ] 复现时日志应出现 `video black: READY no first frame with pos advancing, auto-retry #N`(~12s 一拍),黑屏从「手动退出才能解」变「~12s 自动重载」;
- [ ] 若熔断生效,应见 `cap height to 1080, auto-retry`,且重载后 1080p 会话观察是否出画(区分「分档触发」vs「全档平台故障」);
- [ ] 若全档零帧,应见 `video black: ... even at cap 1080, stop auto-retry`——届时按 ENDED-position + video size 时间线定位 sample 流问题(SabrMediaPeriod 侧时间戳映射嫌疑);
- [ ] 正常会话不应出现上述任何一条(误报=0);
- [ ] 提前 ENDED 案:`player ENDED @pos=...` 应给出准确位置,判定 100-128s 提前结束的真因。

## 23. 2026-09-01「Auto 不升档,手切 1440 无误」:墙钟口径鸡生蛋死锁 → 重填容量中位数通道

**现象(12:05-12:13 真机 logs_live.log,重启电视恢复零帧故障后的新会话)**:Auto 会话从 720p 起
播,~100s 才靠冷启动梯子爬到 1080p,1440p 永远够不着;手动切 1440 单轨会话立刻正常(REAL 行 14-24Mbps)。
12:05 会话逐证:est 爬 2.6M→8.3M(重填期)→ LoadControl 满闸停拉 40s → **est 衰减回 4.1M** → 再重填
爬回 5.5M 过 303 门槛升 1080;12:12 会话 sus 顶 4.4-4.5M,1080p 需 5.6M、1440p 需 13.3M,升档门
(`required > effective`)**结构性过不去**。bw/sus 全程贴着播放消耗码率:720p 消耗 3.4M → 有效口径
顶棚 ~4.5M;要读出 5.6M/13.3M 的「容量」,必须先在按那一档消耗——**鸡生蛋**。唯一能把口径顶上去的是
重填期突发样本,而 §19/§20 刚好为防 4K 死亡行军把突发样本压掉了(压得对)。

**根因(口径冲突,不是 bug)**:effective(活跃 est,含 gap)与 sus(60s 墙钟交付)都是**消耗量
口径**——满缓冲停闸后交付=消耗,两个估计必收敛到当前档码率。下一档的容量证据只存在于「请求在途的
瞬时速率」里,而这恰恰是两个口径都不含的部分。§19 堵住了突发样本这条路 → 升档只剩冷启动梯子
(sus=-1 放行),会话一长满闸,梯子就停了。**堵对了一条路,但没开另一条。**

**修法(2026-09-01,重填容量中位数通道)**:

1. `SabrMediaFetcher.getRefillCapacityBps()`——每次成功媒体请求记一笔瞬时吞吐(`bytes/HTTP 耗时`,
   不含缓冲等待 gap,天然免疫墙钟空转),留近 8 笔取**中位数**(抗单笔 TCP 爬升/小段噪声),样本
   <3 返回 -1。**无墙钟衰减**:满缓冲期不发请求→不产生新样本→不衰减,容量证据跨空窗持久。
2. 判据接线:HeightAwareAdaptiveTrackSelection 升档候选改 `required > max(effective, capacityFloor)`
   过门;**降档仍用 effective**(alpha.9Z gap 入账语义不动,「卡死不降档」防线不碰);**4K 顶档
   sus×1.1 闸不动**(防 §20 死亡行军复发——4K 准入仍看 60s 墙钟真实交付,容量通道不参与)。
3. 取证:`YtSabrAbr` 日志行新加 `cap=` 字段(与 bw/sus 并列)。

**预期行为变化**:720p 会话中 1.4-2.4MB 段瞬时吞吐 8-14M(12:05 REAL)→ cap≈11M → 302→303 十秒级
触发(旧 ~100s);1080p 后段更大(11-24M)→ cap≈15M+ → 308 达标升 1440。1440p→4K 不受影响仍由
sus×1.1 看死。单笔慢样本(冷启动 rn=0 1.4MB/4.4s=2.7M)被中位数稀释,3 笔后证据成立。

**风险与护栏**:千兆 LAN 重填期 cap 可能冲高(9MB/0.3s)——但逐级爬(一次一档)+ 升档后 10s 禁回降
+ 水位急救 + 重锚语义全保留;最坏多升一档,真扛不住由滞回/急救接管。手动锁档单轨会话不走 ABR 不受影响。

**待真机复测**:
- [ ] Auto 会话 `cap=` 出现且 ≥ 5.6M 后,303 升档应在冷启动锁 10s 到期后一拍内触发(旧 ~100s);
- [ ] 继续爬 1440p 应触发(cap ≥ 13.3M 时);
- [ ] 4K 准入不变化:sus×1.1 不达标仍不进 315(除非真 60s 级持续);
- [ ] 夜间弱网不误升:cap 随失败/慢样本下跌,升档门自动回 effective 口径;
- [ ] 「提前 ENDED 悬案」取证仍在跑(12:0X 各 ENDED @pos=0 duration=UNSET——SABR 单流 period 时长
  UNSET,EOF 即 ENDED,位置日志打不出真实位置;下一步给 ENDED 分支改记 bufferedDurationMs/最后样本位)。

## 24. 2026-09-01「Auto 仍卡 480p,手切 1440 没问题」:服务端 pacing 鸡生蛋 → 满缓冲试探升档(trial upshift)

**现象(15:32/15:47 真机 logs_live.log,§23 修完后的首验)**:§23 的 cap 通道已生效(cap= 字段有值
2626-3778K)但 Auto 仍钉死 480p:升档门 `required(298 声明 4271302) > max(bw, cap=3129-3778K)` 全程
成立。15:47 Auto 会话全部口径贴地:est 1.8-3.2M / sus 3.4M / cap 2717-3163K,26 笔 fetch REAL 全在
2.5-5Mbps。**70 秒后手切 1440(15:48-49,同网络同分钟)**:REAL 21-27MB / 5.5-9.7s → **22-24Mbps
连续 6 笔**,sus=20.3M、**cap=22475K**——同一条网络。

**根因(比 §23 更深一层:cap 通道也被 pacing 污染)**:SABR 服务端按 selectedFmts 的节奏供流——
Auto 播 480p 时服务端按 480p 节奏吐段(每笔 0.5-0.9MB + 每请求 ~1.5s 固定开销),cap 中位数测出的
是**服务端供给节奏**,不是管道容量;手切 1440 后服务端必须按 23.5M/秒供流才追得上播放,单笔 25MB
把固定开销摊平,真实管道速率才显形。即:**播 X 档永远只能测到 ~X 档量级的「容量」——§23 的结论
(测量口径含墙钟空转)只对了一半,把 gap 剔掉(cap 通道)也逃不掉,因为样本本身被 pacing 封顶**。
测量与升档互为前提的鸡生蛋死锁在 pacing 层闭环:不升档 → 测不到高档容量 → 永不升。

**修法(9ffb66f1,满缓冲试探升档 trial upshift)**:既然测量通道结构性失真,升档判据补第二条路——
**用「满缓冲」本身当证据,把「用户手切」自动化**:

1. **触发(全部满足)**:①缓冲**升穿**试探水位线 `max(15s 地板, 0.8×本实例历史最高水位)`(满缓冲
   =服务端节奏都喂满闸=供给富余于当前档的硬证据);**跨线判定**(本评估 ≥ 线且上一评估 < 线)防首填
   单调期骑线常真——单调期 maxObs==bufS → 线恒随水位走 → 只在穿越瞬间/回填跨线各触发一次;②
   `canUpgrade` 不豁免(冷启动锁 10s + 降档后缓冲 ≥30s 既有防线保留);③下一档不在失败冷却。
2. **放行范围**:容量/持续闸失真也放行,但一次仍只升一档(逐级爬不动);**×1.1 顶档 sustained 闸与
   起播 stall 冷却不试探**(4K 死亡行军 §20 / 起播死循环 §19 防线不松)——顶档(4K)真证据由 1440p
   pacing 样本自然提供(手切会话 sus=20M 实证)。
3. **试探治愈测量**:升入新档后服务端按新档 pace,sus/cap 立刻被喂到真实量级 → 下一档门槛开始读真
   数据(1440p 手切会话 cap 3129K→22475K 实证);失败时重锚已锚新档声明值 → est 被真实样本快速拽塌
   → 滞回 ×0.85/水位急救 20s/8s 降回。
4. **失败冷却**:降出试探批准的档时记 3min 失败冷却(与顶档冷却同值),冷却期内该档既不过失真闸也
   不被试探,期满由下次满缓冲重新试探——窄管道代价 = 每 ~3-4min 一次试探,不每轮回填撞同一堵墙。
5. **取证**:`trial upshift (buffer-full probe)` / `trial fail cooldown` 两条日志。

**预期行为**:宽管道(本例 22M)Auto 从 480p 逐级试探 720p→1080p→1440p,每级一次切换;窄管道试探
失败→冷却→重试,梯子停在真实可持续档。4K 准入仍由 sus×1.1 看死不试探。

**待真机复测**:
- [ ] 满缓冲后日志出现 `trial upshift`,720p(298/302)→1080p→1440p 逐级上(本例宽管道应爬到 1440p);
- [ ] 试探失败场景:`trial fail cooldown` 日志 + 水位不穿底(急救 20s/8s 在重锚配合下活着);
- [ ] 4K 不被试探:无 `trial upshift` 指向 315, sus×1.1 不达标仍挡;
- [ ] bufferMax=30s 用户档也能触发(0.8×~28s≈22s > 15s 地板);
- [ ] §23 的 cap= 取证在试探后应显著抬升(480p ~3M → 720p ~10M 量级,验证「试探治愈测量」)。

### §24.1 alpha.5 首验复盘(2026-09-01 晚,21:0X 真机 4 轮重载)

**试探机制本身按设计工作**:①21:02:44 1440p 试探失败优雅降档(BUFFERING 2s 恢复,零重载);②
**20:54:08 出现「试探治愈测量」成功案例**——试探期 pacing 样本让 sus/cap 变真,gated 门合法升
1080p(§24 复测清单第 5 项 ✓)。

**4 轮 stall 重载(20:57:56 / 21:07:33 / 21:13:23 / 21:14:47)直接原因 = 网络塌方窗口**:fetch
单笔 24-36s 慢滴(rn=47 耗 30.4s / rn=48 36.6s / rn=32 24.7s)或长时间无响应(rn=54 >27s 无
REAL)、`unexpected end of stream` ×2。playbackHttpClient 刻意 callTimeout=0 + readTimeout 15s
(per-read 重置)——慢滴永不超时,这是为支持大段慢速下载的既有取舍,本轮不动。

**试探三缺陷放大了伤害(本轮修,12e60cab)**:

1. **重载后 maxObserved 归零 → 试探线跌到 0.8×20s=17s**:21:08:46 在 bufS=20s(远未满)就试探
   1440p(sus 仅 7.15M vs 需 13.3M)→ 大亏空 → 恰逢网络塌方 → 21:13:23 重载。修:试探准入加
   `maxObservedBufferedUs >= TRIAL_MIN_CEILING_US(25s)`——重载/冷启动后必须先完整回填一轮;
   bufferMax=30s 用户档(fill ~28s)仍可用。
2. **失败冷却不跨重载**:冷却/试探态是 selection 实例字段,重载即洗掉;且 21:13 案例重载发生在
   **试探期**(降档路径从未跑,冷却根本没记)→ 新实例立即重试同一堵墙。修:冷却/active 态迁
   `SabrAbrMemory`(墙钟,noteTrialFail/isTrialFailBlocked/onStallReload),PlayerScreen 看门狗
   重载路径(noteStartupStallMemory)无条件调 `onStallReload()` 把 activeTrial 转记失败冷却。
3. **试探期无熔断**:1440p 级亏空(~9M/s)下 20s 缓冲 1-2s 穿底,水位急救(5s 宽限 + 8s 阈值)
   来不及救(21:14:20 bufS=0s)。修:试探熔断(trial abort)——试探档缓冲 <15s(TRIAL_ABORT_
   BUFFERED_US)且仍在下漏 → 2s 宽限(TRIAL_ABORT_GRACE_MS)后无视 8s/20s 阈值与 5s 宽限立即降档。

**待真机复测(alpha.6)**:
- [ ] 试探只发生在 bufS ≥ 0.8×maxObs 且 maxObs ≥ 25s(重载后不再低水位试探);
- [ ] 试探失败/试探期重载后,新实例 180s 内不再试同档(日志 remain Ns, survives reload);
- [ ] 试探期缓冲跌破 15s 立即熔断降档(无 5s 宽限);
- [ ] 网络稳定时段 Auto 停在真实可持续档,重载次数回落到网络塌方次数。

### §24.2 alpha.6 复盘 + 失败冷却一致化(2026-09-01 晚,d4822104)

**alpha.6 三修全部按预期工作**(22:14-23:10 真机 55 分钟):①全部试探发生在 bufS=38-43s /
threshold=37-39s(浅填充防线 ✓);②失败冷却 `survives reload` 正确记录 ✓;③buffer-critical
全部在 4-9s 触发、缓冲从未穿底到 0(熔断 ✓);**试探致重载 0 次**(唯一一次 stall 是 23:04:01
@pos=0 起播毛刺,6s 自恢复;alpha.5 同场景 30 分钟 4 次)。

**残留泄漏:冷却只挡试探路径,gated 未挡**。gated 门(est/sus/cap)读到的恰是试探期 pacing
样本(虚高):22:17:00 1440p 试探失败记冷却 → **22:17:14(14s 后)gated 重批 1440p**;22:29:37
1080p 试探失败 → 22:30:19(42s 后)重批;23:04:20 起播恢复期爆发样本 2s 内 gated 直上 1440p
(16.4M)→ 结果 720↔1080↔1440 每 1-3 分钟一个来回,每轮 buffer-critical 探到 4-9s(短
BUFFERING、清晰度跳,未到重载)。

**一致化修(12e60cab→d4822104,用户拍板「既然要锁三分钟不要例外」)**:
1. **降档即记冷却,无例外**——水位饥饿(buffer-critical)、est 崩塌(滞回)、试探失败三种降档
   路径统一记被降出档的 180s 冷却(markDowngradeFromTrial 去 lastUpgradeWasTrial 前置条件,
   日志区分 trial fail/downgrade fail 两种前缀供取证);
2. **封锁 gated+试探一起**(候选循环 `isTrialFailBlocked(f.height)` 直接 continue)——饥饿与
   est 崩塌都是不可持续的证据,冷却期样本恰是最不该信的证据;
3. **锁「被降出的那一档」非全梯子**——更低档升降、更高档试探、手动选档照常(8/30 被取消的
   全局冷却不复辟),期满恢复原判据。

**预期**:720↔1080↔1440 分钟级来回切消失,Auto 稳定停在试探/降档验证过的可持续档;已知代价
= 真网络短暂塌方后,塌方期所在档多锁 ≤3min(期满自然恢复)。

**待真机复测(alpha.7)**:
- [ ] 降档后日志出现 `downgrade fail cooldown`,同档 gated 不再秒批(22:17:14 模式消失);
- [ ] 720↔1080↔1440 来回切频率显著下降(Auto 停在验证过的可持续档);
- [ ] 冷却期满后梯子恢复爬升(gated 或满缓冲试探)。

## 25. 2026-09-03「级联降档钉死 720p,手切 1440 稳跑」:缓冲读数塌方 → 假 buffer-critical 误降(物理塌方守门)

### 现象(23:36-23:47 真机 logs_live.log,24min 视频档,Sony BRAVIA)

级联降档四级复盘,只有最后一级是误降:

| 时间 | 事件 | 触发 | 判定 |
|---|---|---|---|
| 23:40:03 | 试探升 4K(声明 26.8M) | est 重锚 | — |
| 23:40:26 | 4K→1440p + 180s 冷却 | buffer-critical bufS=19s 回落 | ✅ 对(4K pacing 供给 ~16M 扛不住) |
| 23:41:40 | 1440p→1080p + 180s 冷却 | est 门:一笔 4.8MB/7.56s 慢 fetch 把 est 28.5M→9.2M,穿 0.85×13.37M=11.36M 门槛 | ⚠️ 方向对(23:42-23:45 连 720p 都填不住,网络真塌),但触发证据=单样本 |
| 23:44:15 | 1080p→720p + 180s 冷却 | buffer-critical bufS=0s | ❌ **误降(读数塌方)** |

**误降铁证链**:23:43:56-59 五笔 fetch 38-70Mbps、1.9s 回填 +39s,bufS=48.8(1080p 实需 5.8M
完全可持续,est 也在回升 10→17M);23:43:59.6→23:44:15.8 **17s 零 fetch**(fetcher 全静默)、
player 一直 READY 在播;然后 bufS 读数 **48.8→0.0** + BUFFERING——17s 播放最多消耗 17s,缓冲
该剩 ≥31s,**物理上不可能的衰减速率**。期间无 seek 日志、无 reload、无 status=2——这是 SABR
服务端 bufferedRange 周期性 reset(alpha.62 own-range-null 家族,本段 ~40-45s 周期,塌到
9.9s/0s 地板,23:42:28/23:43:10/23:43:55 同模式),不是真饥饿。

**代价**:1080p 白进 180s 冷却(23:47:15 到期),冷却期 est/cap 恰是低档 pacing 样本(正是
§24.2「降档即记冷却」想堵的洞反噬);ABR 钉死 720p 直到会话结束,手切 1440p 新会话(rr5 host,
54-79Mbps、sus 42-53M、零降档零 rebuffer 跑到日志尾)才恢复——**1440 稳定属实,但 ABR 自己
没有恢复路径**(est 结构性钉消耗码率 §23/§24 + 冷却),救场的是手动单轨换新会话。

### 修法(缓冲读数塌方守门,本 commit)

**物理判据:水位衰减速率不可能超过墙钟(播放消耗 1s/s)**。`updateSelectedTrack` 记录上次评估
墙钟时刻(`prevEvalElapsedMs`),两次评估间:

```
上次水位 - 本次水位 > 墙钟时长 + BUFFER_COLLAPSE_MARGIN_US(2s) → 读数塌方非真饿
```

- 命中 → 打 `buffered-range collapse artifact ignored` 日志,**跳过本轮水位降档**(试探熔断
  同源误判一并拦,est 降档路径不受影响——口径不同);
- 下轮评估衰减速率恢复 ≤1s/s 自然放行,真饿最多晚一轮急救(真饿时塌方后读数在地板,下轮
  bufS 仍 <8s 且不再「超速衰减」,正常触发);
- seek 后的合法骤减落同一守门,代价=最多延迟一轮急救,方向无害;
- 余量 2s 吸收评估时戳与水位读数的轻微异步。

### 待真机复测(alpha.7+)

- [ ] 周期塌方场景出现 `buffered-range collapse artifact ignored`,同轮不再 `buffer-critical downgrade`;
- [ ] 塌方误降消失后,1080p 不再进 180s 冷却、ABR 不被钉死低档;
- [ ] 真饥饿(供给持续 < 当前档)降档仍正常:水位 ≤1s/s 自然回落路径不被守门拦截。

## 26. 2026-09-07「历史续播黑屏到底」:SABR 续播位置冻结永不 READY → 深度重试兜底 (P11-85)

### 现象(09-07 真机 logs_live.log 三案连环)

- 18:54 Wa6q7ql0K1c@1667s、19:29 NZAHbh78ogk@6022s、19:49 XaqIROmRDow@1524s:历史 tab 续播,SABR 单流
  seekTo(startPositionMs) 后**播放位置精确冻结在 seek 点**,BUFFERING 永不 READY、零渲染(frameRendered=false);
  但数据(A/V chunk 覆盖续播点)、解码器(c2.mtk 创建成功)、bufS(20-53s)全就位。
- 8s stall 看门狗 auto-retry ×2 后放弃;用户手动重开同一视频 8+ 轮全挂(同位置同 sid 会话)。
- **同视频换位置(19:38@6829s)或换轨(19:32:12 单轨 247)后 ~2s 起播**;移动端用户报告正常。
  同位置重载有时也自愈(19:32:12 与失败会话同 sid 同位置)——竞态,非确定性路径错误。

### 排查要点(静态分析已核对、均排除)

- req.segment=segmentNum+1 与服务端 wire seq 严格对齐(init=seq0,media seq N 覆盖 chunkIndex[N-1],19:04 从 0 起播实拉验证);
- clippedStartTimeUs=loadPositionUs(裸中段位置)→ BundledChunkExtractor.init → extractor.seek(0, clip):
  FragmentedMp4Extractor 按 tfdt 绝对域逐样本跳过,19:38 中段裁剪也成功渲染,非关键帧理论不成立;
- SabrMediaPeriod/ChunkSampleStream 初始不连续点、SabrMediaFetcher 段缓存、buildBufferedRanges(startMs=0 疑点,
  服务端回落按 playerTimeMs 判)均 LibreTube 同构。**根因未定**,疑服务端段锚点与首段裁剪竞态。

### 处置(7305b13e,诊断+韧性双管)

1. `DefaultSabrChunkSource.getNextChunk` 首 media chunk 诊断行(trackType/loadPositionMs/segmentNum/
   startMs/clipMs/itag,queue.isEmpty 打点)——下轮复盘首段裁剪是否吃关键帧/段映射错位。
2. TV PlayerScreen 看门狗「深度重试」:常规重试(2 次)耗尽且位置仍冻结 ≥8s 时,若为 SABR 单流:
   evict SabrStreamRegistry 会话(重试 playurl 重建新会话+轨解析重跑)+ 续播点前推 10s(SabrDeepRetryNudgeMs,
   换段对齐),每视频限一次(sabrDeepRetryUsedForBvid)。预期黑屏 ~26s 内自愈,不再无限黑到底。

### 待真机复测

- [ ] 历史→YouTube 续播不再黑屏到底(最多 ~26s 自愈,日志应见 `stall retries exhausted, deep retry`);
- [ ] 深度重试后起播正常、位置≈续播点+10s;
- [ ] 正常续播(不卡)路径零回归:常规 2 次重试行为不变。

### §26.1 根因实锤:bufferedRanges 上报垃圾时间(P11-85b,5ae4237e,2026-09-08)

用户追问「是不是保存/上报有问题」后定位实锤:`buildBufferedRanges` 的 startTimeMs/durationMs 取
MEDIA_HEADER.startMs/durationMs,而 visionOS 服务端该字段**恒回 0**(全天日志每条
`MEDIA_HEADER ... startMs=0 dur=0ms`)→ 每次请求上报的「我已缓冲」状态全是 `{start:0,dur:0}` 垃圾。
这正是 §16 60s 断崖案记过的「服务端回落按 playerTimeMs 判」路径的输入:

- playerTimeMs=0(从头播):垃圾 ranges 与真实状态巧合一致 → 不炸 → 搜索/首页播放全正常;
- **playerTimeMs>0(历史续播):服务端回落到垃圾 ranges → 段锚点错乱 → 位置精确冻结永不 READY**;
- 同会话重试 → 同垃圾同结果(8 轮全挂);清缓存/换包(debug 包缓存独立)/换位置(续播点落段前)/
  换轨(VP9)→ 锚点重抽或绕开回落 → 恢复——全部真机现象由此贯通。

**修**(5ae4237e):init 段解出的 ChunkIndex 段号→绝对时间网格回喂 fetcher(`registerSegmentGrid`),
`buildBufferedRanges` 有网格时按 wire seq N→网格第 N-1 段查真实 startMs、durationMs=网格区间差;
无网格(首个 init 请求窗口)零风险回退旧行为。LibreTube 无此问题暴露面:其每次 createMediaSource
新建 SabrClient 无会话复用(§26 已记),且其 clientInfo 下服务端可能回填 startMs。

## 27. 2026-09-09「续播位置冻结连环重载(801s 四轮全冻)」:media3 1.10 缺失首样本自校准 → tfdt 相对化 + sampleOffsetUs=段网格起点 (P11-90)

**现象(21:17-21:19 真机 logs_live_20260909_212154,dev.r1874,31min 视频 pnsTunF6LM0 续播 ~800s)**:
四轮会话(初载 → auto-retry #1 → auto-retry #2 → 深度重试 evict 会话 + 续播点 +10s)全部冻在续播点
801000/811000,位置一步未走、`frameRendered=false`;换全新起播视频(3 小时长视频)立刻 READY 正常播。
数据层全绿:视频段(700KB~1.1MB×8+)音频段均交付、`STREAM_PROTECTION status=1`、无 skip ad/无 MEDIA error
——**数据到了、样本读不到**。

**根因(media3 1.10 语义考古)**:1.10 的 `chunk` 目录已无老 `ChunkExtractorWrapper`(项目早期分析的
tmp/ChunkExtractorWrapper.java 即此类)——老实现把每 chunk 首样本**自校准**到声明 startTimeUs
(`sampleOffsetUs = startTimeUs − 段内首样本时间`)+ 按 seekTimeUs 裁剪,段内 tfdt 无论是 0 基还是绝对值都能对上。
1.10 换成 `BundledChunkExtractor` 后**时间戳纯透传 tfdt、零 offset、零裁剪**,只把
`extractor.seek(0, clippedStartTimeUs)` 交给 FragmentedMp4Extractor 按 tfdt 自跳样本
(`TrackFragmentBundle.seek`:`firstSampleToOutputIndex` 停在 ≤seekTime 的最后同步帧);而项目
`DefaultSabrChunkSource` 传 `sampleOffsetUs=0`——续播段若 tfdt 与段表网格不一致(相对时间/漂移),
clip 在段内找不到 ≥clip 的样本 → 永远 BUFFERING → 位置基看门狗(8s)连环开枪,每次重载同位置复现。

**修(759c09d7/79704b1e)**:
1. `SabrDataSource` 拍平后把段内所有 tfdt 的 `baseMediaDecodeTime` **相对化**(首个→0、其余减首值):
   严格按 box 树走(moof→traf→tfdt),不全文扫 `'tfdt'` 字节——mdat 视频负载可能撞出同样四字节,
   盲扫会改坏数据;解析异常不动原字节(维持现状优先)。init 段无 tfdt,自然 no-op;
2. `DefaultSabrChunkSource` 的 `ContainerMediaChunk` `sampleOffsetUs` `0→startTimeUs`(段网格起点):
   样本时间 = 网格起点 + 段内相对值,与 chunk 声明时间线一致;clip 由 media3 自动换算
   (`clippedStartTimeUs − sampleOffsetUs` 传给 extractor)。
   合起来精确复刻老 ChunkExtractorWrapper「首样本==startTimeUs」语义。

**安全性**:tfdt 本就与网格一致的段幂等(重写后 +offset 仍得原值);全新起播行为不变(起点 0 offset 0);
A/V 各段独立校准、同步性不受影响。**真机验证待做**:31min 视频续播 ~13:20 应直接出画面零看门狗;
22:23 一轮解析层即败(`VISIONOS player response is not valid` ×2 → WEB /player 纯 SABR 无直链
→ no decodable formats),与 P11-90 无关(未到 SABR 层),属 §19 死路家族的服务端响应波动。

## 28. 2026-09-10「播3秒跳10s」:P11-90 tfdt 补丁遍历 bug(全程 no-op)+ webm offset 翻倍 → 遍历重写 + 容器分流 (P11-91)

**现象(alpha.7 真机 logs_live_20260910_060654,199s 视频 7E4_M-IME2I 续播 44.7s)**:首帧正常渲染
(READY pos=44687),26ms 后位置跳到 **79876 = 39938×2(音频段网格起点×2)**,之后播 3 秒跳一段、
循环——用户观感「播3秒跳10s」。两次会话(480p H264 + 1080p VP9)同样跳法。

**根因(P11-90 三层连环的 bug)**:
1. **tfdt 采集遍历写错**:`walkContainer(wanted)` 的 tfdt 命中分支 `type == TFDT && wanted == TRAF`
   在递归进 traf 后(wanted 已翻成 TFDT)恒假,tf dt 被当容器继续递归找 traf——**补丁全程 no-op**,
   零失败日志但零段被相对化;
2. 补丁失效后,`sampleOffsetUs=段网格起点`(P11-90 的 ②)叠在**原始绝对 tfdt** 上——该视频的
   tfdt 本就与网格一致(79876=2×39938 实锤),offset 一加时间轴翻倍,播放到段尾即跳下一段的
   翻倍位置;
3. webm(VP9/AV1 itag 244/247/248/271/313)无 tfdt,MatroskaExtractor 的 cluster 时间戳本身是
   绝对值(与网格一致),加 offset 同样翻倍。

**修(6291cb0c)**:
1. 遍历重写:单层 box 遍历 + `insideTraf` 标志(moof→递归;traf→insideTraf=true 递归;TFDT→
   仅 insideTraf 时采集),补丁真正生效;加 `tfdt relativized: found=N v0=…` 日志作生效回执;
2. `DefaultSabrChunkSource` offset 按容器分流:`containerMimeType` 以 webm 结尾 → 0(绝对 cluster
   时间即正确);否则(mp4)→ `startTimeUs`(相对化后样本=网格,clip 由 media3 自动换算);
3. `SabrDataSource` 的 `CancellationException`(media3 seek/丢弃打断在途拉流)不再整会话 evict——
   此前 06:04:04 `seg=11 InterruptedException → evict` 一次 seek 拆掉健康会话白吃一轮 init 重拉,
   现仅记日志按普通 load 取消上抛。

**待真机复测**:续播位置平滑前进零跳变;`tfdt relativized: found=N` 出现;31min 视频续播(~13:20)
应直接出画面(§27 场景一并验证)。

## 29. 2026-09-13「升 1440p 每 60-90s 一轮重载」:服务端跳段(只回请求段+1/+2)+ 旧档 bufferedRange 游标污染 (P11-92)

### 现象(真机 logs_live_20260913_124126,12:36-12:41)

三轮完整重载循环(12:38:36 / 12:39:25 / 12:40:42),**每一轮同一死法**:ABR 升档切 1440p(itag 308)
后,请求目标段 seq N → 服务端每次只回 **N+1、N+2 两段**(6 次重试响应字节级完全相同:请求 14→回
15,16;21→22,23;34→35,36);`getNextSegment` 6 连试耗尽 → `SABR terminal: exhausted` → evict 整
会话 → 播放器 ENDED → stall auto-retry 全量重载(回续播点重来)→ 带宽 est 高(80Mbps)ABR 又升
308 → 撞同一堵墙。`no seg` 共 60 次**无一例外全 itag 308**。

### 历史同签名(非单视频问题,结构性)

| 日志 | itag | 签名 |
|---|---|---|
| 09-13(本节) | 308(1440p)×3 轮 | 请求 N → 回 N+1,N+2 |
| 09-10 060654 | 271(1440p)×30 | 请求 24 → 回 25,26 |
| 09-09 210214 | 137(1080p H264)×12、247 ×3 | 请求 33 → 回 34,35 |

散案未串起,今天三轮同日志连发才看清:**会话中途切轨(多为 ABR 升档)即触发,与视频无关**。

### 机制(证据 + 推断)

1. **请求体没有显式目标段号**——`fetchStreamData` 的 `VideoPlaybackAbrRequest` 只有
   playerTimeMs + bufferedRanges + selected/preferred 格式;目标段只存在客户端 ChunkIndex 换算里
   (DefaultSabrChunkSource `segmentNum+1` 塞进 DataSpec.customData,服务端请求体里根本没这个字段)。
2. **服务端按「全部 bufferedRange 最大 endSegmentIndex+1」起推**(=被切走旧档的缓冲尾):三轮的旧
   档(302)游标分别 14/21/34,服务端回的恰好全是 +1、+2;09-09 的 137 案旧档游标 33 → 回 34,35。
   顺序播放时旧档游标+1 恰好==请求段,所以平时不炸;**只有切轨瞬间**请求段≠旧档游标+1 才炸。
3. 音频轨反证:会话 2 首个音频请求 bufferedRanges=1(仅自身 init),请求 seq 7 → **精确回 seq 7**。
   服务端能精确服务目标段——区别就在切轨后请求里还带着旧档的 fat bufferedRange。
4. bufferedRange 时间全是 `{start:0,dur:0}` 垃圾(§26.1 同源洞:含 init seq 0 的分区走
   `segmentStartMs(0)=null` 回退,网格存在也救不了),服务端回落到自己的跨档游标逻辑。
5. 辅证:全程 unhandled UMP **type=51 SABR_CONTEXT_UPDATE**(每响应 1740B,`contexts=0/0`),
   LibreTube 有处理并回传——显著差异,待查是否相关。

**用户实证**:手切 1440 没问题(同会话 selectTracks 路径,理论上应撞同一堵墙;疑切档时机/缓冲状态
差异,**未闭环**——需拿手切成功日志对照)。

### 修复(两处,均在 SabrMediaFetcher.getNextSegment)

1. **旧格式 bufferedRange 清除(根因候选,对齐 LibreTube)**:`media()` 收尾
   `initializedFormats.keys.retainAll { 当前音频 || 当前视频 || 在途 }`——LibreTube 同位置无条件
   retainAll(仅当前 A/V,我们保守多留在途 itag)。切档后旧格式 bufferedRange 不再上报,服务端回落
   playerTimeMs 判(§26.1 已实证回落路径),从目标段起推。
2. **跳段自适应(伤害兜底)**:检测「目标段缺失 + 收到目标段之后的新段」→ **空段顶位**(零字节,
   extractor EOF 直接收尾零样本),内容缺一段(~一个段时长),时间线由下一段的真实样本时间接上
   (P11-90/91 段网格 offset 语义),A/V 不失步;不再 6 连试注定相同的请求。仅媒体段生效
   (segment>0),init 段缺失走 transient 重试。日志:`server skipped seg N → 空段顶位跳过`。

### 待真机复测

- [ ] 宽管道 Auto 爬到 1440p 不再触发重载(日志无 terminal exhausted itag 308/271);
- [ ] 若服务端仍跳段:日志见 `server skipped seg N → 空段顶位跳过`,切档点视频跳 ~5s 继续(**非重载**);
- [ ] 空段被 extractor 正常收尾(零字节 read 不炸 FragmentedMp4/MatroskaExtractor)——若炸会退回
      今日行为(load error),需补合成空 moof/cluster;
- [ ] 顺序播放/续播/seek 回退无回归(bufferedRange 上报变少后,服务端回落路径 §26.1 场景复验);
- [ ] 手切 1440 与 ABR 升 1440 行为一致性对照。

### §29.1 手切 1440 稳定的机制闭环(2026-09-13 12:43-13:00 手切会话,logs_live_20260913_130133)

上一节「手切为何没事未闭环」已闭环:手切走**整播放器重建 + 锁单轨**(12:43:13 player ENDED →
launch → 12:43:19 init 308 全新 SABR 会话,`selectedFmts=2` 锁 139+308),请求 bufferedRanges=1~3
**只带自身格式**——无旧档(302)污染 → 服务端精确回请求段(续播 ~160s 请求 wire seq 35 → 回
35,36 ✓)。此后 12:43-13:00 308 稳定交付 215 段、零 `no seg`、零 terminal。

这直接证实 §29 的机制推断:**服务端跳段的触发输入就是请求里的跨格式 bufferedRange**(游标被旧档
endSegmentIndex 带偏),也证实 P11-92 修复①(retainAll 清非当前格式)方向正确——修复后 ABR 会话内
切档的请求形态将与本手切会话等价(bufferedRanges 只带自身格式)。

补充:手切路径本身的代价 = 一次全量重建(本例 ~6s);P11-92 后 ABR 升档应免重建且免跳段。

## 30. 2026-09-13「续播起播黑屏 ~50s 后自愈/清缓存后正常」:bootstrap 慢首包 vs 8s 看门狗赛跑 (P11-95)

**日志**:logs_live_20260913_210200(21:00 场)+ logs_live_20260913_211258(21:11 场,完整复现闭环,
同视频 pnsTunF6LM0、同续播点 ~1544s)。

**现象**:续播起播黑屏 ~50s(auto-retry #1/#2 循环)后第三次尝试 ~2s 起播;用户清缓存后以为修好。
21:08 从头播另一视频秒开正常——「黑屏」特异性绑定**续播起播**。

**根因链(21:11 场三尝试对照,证据铁)**:
1. 续播起播流程 = rn=0 首请求(常被 SABR_REDIRECT 踢节点,~0.3-2s)→ rn=1 拉 bootstrap 包
   (恒定 1673519B)→ 再二次请求目标段(seg=308@1544s)→ 出画。比从头播**多一个往返**。
2. 三次尝试请求完全相同,唯一差异是服务端吐 bootstrap 的耗时:**20.5s / 16.4s / 2s**(rr5 节点慢首包)。
3. `StallThresholdMs=8s` 位置冻结看门狗在数据到达前杀轮 → in-flight 慢响应回来时已被 evict →
   auto-retry 复用同一会话再撞慢首包 → 循环。第三次(新 sid/cpn)赶上快首包,READY 只比看门狗快 ~0.5s。
4. **清缓存与此无关**:cacheDir 播放链路不读(只有 image_cache/updates);起作用的只是重试梯子/新会话。

**两个日志读法修正**:
- stall 消息 `buffered=82%` 是 `player.bufferedPercentage` = seek位置/时长,续播时恒 ≈ 进度百分比,
  **不代表任何数据到达**(判数据看 `first media chunk` 是否出现)。
- `player ENDED @pos=0ms duration=MIN frameRendered=false` 是重载拆卸回声(clearMediaItems 后
  ExoPlayer 状态回调),非服务端提前 EOF——真·播完是 pos≈duration。07:22 案四轮「提前 ENDED」同款。

**修复三件套(P11-95,PlayerScreen.kt)**:
1. Ready 态首帧前(`!frameRendered && videoTracks 非空`)显示「正在缓冲...」——转圈此前只绑
   playerState==Loading,prepare 完即撤,黑屏阶段界面零反馈(用户误读「已结束」)。
2. 起播阶段 stall 阈值 8s → 25s(`StartupStallThresholdMs`,覆盖最慢实测首包 20.5s+渲染 ~3s);
   出帧后仍 8s。
3. 起播 stall 判死时立即 evict SABR 会话(重载 resolve 铸新会话,热路径 ~4-5s,别让重试复用同一个
   慢会话);播放中(已出帧)stall 不动会话——保 ~6h 会话复用(alpha.29)。

## 31. 2026-09-14「续播满缓冲黑屏死锁」:media3 1.10 initial-discontinuity 协议不兼容 (P11-96)

**日志**:logs_live_20260914_000747(00:06 死锁两轮,P11-96 诊断版 dev.r1896)+ 20260914_005734(00:57 复测通过 dev.r1898)。

**现象与 P11-95 的本质区别**:数据层全绿(41-51Mbps、init+resume 段全到、tfdt 相对化正常),
探针实锤 `BUFFERING fwdBuf=52000ms isLoading=false playWhenReady=true tracks=2 video=avc1.64001F rendered=0`
冻死 20+s——轨选了、格式读了、**52s 真实前向缓冲在手**,视频解码器 allocate 后从未 start,一帧未喂。
**触发条件**:续播点落在 chunk 中间(`first media chunk` 打点对比:死锁案 clip 落段内 3s 深
823000-820000,正常案 1s 811000-810000/段起点)。alpha.11 日志的 buffered=48%/bufS=49s 均为假象
(位置百分比/ABR 估算),真凭据只有探针 fwdBuf+rendered(P11-96 诊断打点新增)。

**根因**(tmp/ 留的 media3 1.10 源码逐行核):1.10 ChunkSampleStream 新增 initial-discontinuity
协议——首 chunk 开载时 `chunkStart < pendingResetPositionUs`(mid-chunk 续播)→
`hasInitialDiscontinuity=true` → readData/skipData 恒 NOTHING_READ,唯一解锁是 period
readDiscontinuity()→consumeInitialDiscontinuity()。core 无外部调用者(ExoPlayerImplInternal 每轮
doSomeWork 调 updatePlaybackPositions→readDiscontinuity),消费方只有 dash 库自带 DashMediaPeriod
(select 时全流 setSuppressRead(true) 压读 + tryConsumeInitialDiscontinuityFromStreams 全量消费 +
manifest 段表预算 firstChunkStartTimeUs 立即评估)。从 LibreTube(锁 media3 **1.9.2**,无此协议)
移植的 SabrMediaPeriod 踩雷两处:①handleInitialDiscontinuity 传 true + firstChunkStartTimeUs=UNSET
(评估推迟到 chunk 开载);②readDiscontinuity 消费到第一个 true 就 early-return,顺序在后的流永不
消费——视频流 consume 返回 true 后 return,音频流 hasInitialDiscontinuity 永不清 → 读通道死锁。

**修复演进**:P11-96b(402ee541)先退出协议(handleInitialDiscontinuity=false 恢复 1.9.2 语义);
P11-96c(3c61ff90)按用户定方向改**完整适配**(对齐 DashMediaPeriod 全套):①readDiscontinuity 全量
消费;②selectTracks 首次选轨任一流 may-have 即 setSuppressReadOnAllStreams(true);③消费完且无
may-have 才解除(consume 不清 needToEvaluate,评估未完继续压读等下一轮 doSomeWork——防「早调
扑空」的核心);④handleInitialDiscontinuity=首次选轨 && !all-sync(AAC-LC mp4a.40.x 按 MimeTypes
判 all-sync 不参与,视频参与);⑤firstChunkStartTimeUs 维持 UNSET(SABR 段表 init 加载前不可得,
上游 segmentIndex==null 同款分支)。

**状态:已修,真机验证通过**(00:57 死锁点 pnsTunF6LM0@823000ms prepare→首帧 5.5s→二次 first
media chunk seg164(=初始不连续被消费后 resetRendererPosition 重对齐重喂首段,协议设计行为)
→READY,零 stall;2b3D1GLctLM@34000ms 续播 6s 首帧正常)。

## 32. 2026-09-14 会话绑定档与自动选轨对齐(P11-97,判别实验待真机)

**背景**:4K 视频 irrSuCb3BhI(23:58/00:56 两晚)SABR 会话逐请求回 154B RELOAD_PLAYER_RESPONSE
→ 死循环守卫(reloadCount=8)→ 自合成 DASH 兜底正常构建(14 视频轨)→ NewPipe 直链 4 连 403
(n-param)→ 全链失败。该视频之外其它视频正常——特异性绑定**会话绑定档=最高可用 itag313**。

**两个归因理论**(各有真机证据,互斥待判):alpha.14「2160p 会话必 RELOAD,≤1080p 会话可播」
(绑定档高度);alpha.83「RELOAD 与 itag 无关,根因 visionOS 未 attested ustreamerConfig」
(响应级)。关键事实:sabrUrl/ustreamerConfig 均为 player 响应级、不随绑定档变;videoFormatId 仅
请求兜底(请求体 preferredVideoFormatIds 按 itag 查 videoFormats 全表,alpha.29)。

**修复**(fc4f22a8):会话绑定档从「默认画质上限」改为「自动选轨实际首轨」——起始画质
startHeight 下最高档(枚举≤720,恒在 alpha.14 安全区);起始=自动时绑最低档(自动选轨起点);
未设起始但设了默认上限时按上限。首 fetch(唯一 RELOAD 暴露时刻)请求的就是起始档 → 绑它=
身份与首请求逐 itag 一致,无 alpha.77 式错位。

**状态:代码完成,判别实验待真机**——irrSuCb3BhI 复测:仍 RELOAD → alpha.83 成立,走 DASH-first
方案(P11-98,顺带修直链 403);能播 → 绑定档高度成立,问题关死。

## 33. 2026-09-20「降档到 144p 后再也不升档」:一段饥饿连降四档 + 180s 冷却锁死下一级 (P11-135)

> **读日志前置**(首轮复盘踩过):本仓 `playerState=` 打的是 ExoPlayer 原始常量
> **1=IDLE / 2=BUFFERING / 3=READY / 4=ENDED**。`3` 是 READY 不是 BUFFERING——把两者读反会把
> 「正常播放的窗口」误当成「冻结窗口」,进而把因果讲反。

### 现象(真机 `logs_live_20260920_135925.log`,r2002,移动端,视频时长 527s)

播放到 pos≈63s 起:**32.8 秒零 ABR 评估**(13:57:36.057 → 13:58:08.889),水位从 31.9s 漏到 0;
13:58:07.853 首次 BUFFERING;数据到达后 13:58:08.935 复播(READY,pos=63284)——**此时水位只剩 5.8s**。
接下来 **5.7 秒是正常播放**(pos 63284→69016 **恰以 1x 前进**),但 ABR 在这 5.7s 里**连做 4 次水位急救
降档**(08.889 / 10.444 / 11.167 / 14.568),把仅剩的 5.8s 吃光 → **13:58:14.635 再次 BUFFERING
(pos=69016),3.48 秒卡顿**。落 144p 后水位 13:58:22 回满 30.3s。此后 **112 秒零升档**直到日志结束
(用户手动退出)。同期带宽 `bw` 3.0–11.3M、`sus` 4.0–21.7M、`cap` 3.9–5.0M、bufS 峰值 **34.8s**
(多次 ≥30s,`canUpgrade` 达标),144p 之上任何一档的门槛都只有几百 K —— **门全开,就是不动**。

### 触发链(三段,根因与症状分离)

**① 服务端改推白名单外的 itag(真正根因,独立问题)**:播放到 `playerTimeMs=63360` 请求
`seg=12 itag=698`,服务端改推 **itag=335**:12 次请求(6 次 → `terminal → evict` → 新会话再来 6 次)
每次都把 **7.89–8.22MB 以 22–36Mbps 完整下完**,却全部因 `whitelist=[140,698]` 打
`skip ad/unrequested FORMAT_INIT itag=335` **整段丢弃**,698 的 seg=12 永不出现。
`grep MEDIA_HEADER` 印证:该窗口只进了 `itag=140`(音频)与 12 条 335 的跳过告警。
→ 属 §29「服务端跳段」家族的另一形态(改推**别的 itag** 而非跳段号),**待单独一轮处理**。
同一形态在 r2003 再次复现(`logs_live_20260920_142332.log`:`no seg 31 itag 698` × 12,同样每次下满
7.87–8.2MB 全丢),见 §33.1。

**② 一段饥饿连降四档(本 commit 主症状)**:4 次降档全发生在**正常播放的 5.7 秒内**(不是冻结窗口内):

| 评估时刻 | bufS | 动作 | 与上次评估 |
|---|---|---|---|
| 13:58:08.889 | 5.8s | →480p | (①的 32.8s 零数据漏下来的存量,刚复播) |
| 13:58:10.444 | 4.3s | →360p | 掉 1.5s / 隔 1.555s |
| 13:58:11.167 | 3.5s | →240p | 掉 0.8s / 隔 0.723s |
| 13:58:14.568 | 0.1s | →144p | 掉 3.4s / 隔 3.401s |

**机制**:水位急救的「仍在下漏」判据是**每次评估重新判一遍**
(`bufferedDurationUs <= prevEvalBufferedUs`),而**没有任何「降档后宽限」**
——`lastDowngradeElapsedMs` 全场只被 `canUpgrade` 读,水位急救分支从不读它。于是同一段饥饿被
拆成 4 个独立评估、**算了 4 次账(饥饿时间在累加)**。而每次降档自身还要 1.5–3.4s 拉新档 init
(1856B 小请求 + 服务端 `NEXT_REQUEST_POLICY backoff=2000ms`),期间**零可用数据** → 5.8s 的存量
被 3 次纯开销切档吃光,直接导致 13:58:14.635 那次 3.48s 卡顿。
**对照**:144p 稳定后**不再切档**,水位 13:58:15(0.1s)→ 13:58:22(30.3s)**7 秒回满**。

**③ 落 144p 后被 180s 冷却锁死(症状放大器)**:每次降档经 `markDowngradeFromTrial` 写一笔
`SabrAbrMemory.noteTrialFail(height, 180s)`,级联沿途把 720p/480p/360p/**240p** 逐档各记一笔
(13:58:08.889 / 10.445 / 11.168 / 14.568)。该记忆是**单槽**(`trialFailedHeight` 只存一个 height),
**最后写入者胜出 → 留下 240p,解禁 14:01:14.568**。而逐级爬把升档候选限死在「下一个更高分辨率档」
= 240p,`isUpgrade && isTrialFailBlocked(240) → continue`(**静默,无日志**)→ **唯一出口被封**,
144p 硬锁到 14:01:14。其余门全开(见「现象」段的实测数字)。

### 修法(本 commit,两处)

**A. 饥饿 episode(`HeightAwareAdaptiveTrackSelection`)**:首次跌破急救阈值 → 降一档并置
`freezeEpisodeActive`;episode 内不再触发第二次水位降档;水位回到阈值以上(恢复)才清位。
**同一段饥饿整段只算一次账,与时长无关(不做任何时长累加)**。
真饿(供给持续不足)不靠本路径兜底:**est 降档路径完全不受本闸影响**——总供给不足时窗口被失败/零
样本填满 → est 塌到当前档 `required×0.85` 以下 → 候选循环照常逐级下探;水位急救的定位本就是
「est 反应太慢时的快速一档」,一 episode 一档符合其定位。级联链上的 180s 冷却误伤随之消失。
另补一行**诊断日志**(`freeze episode: … water-level downgrade suppressed`):
水位急救此前是唯一静默生效的路径,被闸住时日志里什么都没发生,无法区分「闸生效」与「ABR 没在评估」
(本次 144p 锁死复盘就吃过这个亏——②的 240p 候选被静默 continue,整段日志一片安静)。

**B. 服务端 backoff 不入账(`SabrMediaFetcher.recordFetchGap`)**:`NEXT_REQUEST_POLICY` 要求的
睡眠发生在 `fetchStreamData` 开头、`fetchStartMs` 在它之后才取 → 全额落进 `rawGapMs`。但那是
**服务端叫停**,既非链路供给不足也非需求驱动空闲——计进 `addRealBwSample(0L, …)` 等于自己拽低 est。
真机两笔:13:58:11 / 13:58:15 各 **2010ms / 2015ms**(`coast=0`,因 runway 4305/172 < 10s 余量),
**est 23752K→17926K→13836K**。修:新增 `serverBackoffSleepMs` 由 `fetchStreamData` 传入,原样扣除后
再算 coast/counted/sustained;扣除量**两边都不偏袒**(不计 0 供给样本,也不作需求空闲扣减);
日志保留 `raw=` 与 `backoff=` 双值供取证。

**同类账(未动,留档)**:`isTrialFailBlocked` 的静默 `continue` 已由 A 的日志补齐同类可观测性,
但「单槽冷却被最后一笔覆盖」本身未改 —— 若将来再遇级联,应重新评估是否改成多档集合。

### §33.1 真机复测闭环(r2003,`logs_live_20260920_142332.log`,同日 14:20-14:23 续播会话)

**A 生效**:14:23:03.402 降一档到 480p 后,14:23:04.967 打出
`freeze episode: bufS=4s held at 480p — water-level downgrade suppressed`,**不再级联到
360p/240p/144p**。该次真切档耗时 **2.855s**(决策 → 新档首个 media chunk `itag=697`),被决策时的
5.8s 水位覆盖,**切换前后均未进 BUFFERING**,水位 4.2 → 8.6 → 14.4s 立即回填 ⇒ **降档本身没有卡顿**。
另一次降档(14:22:26.275)被**起播锁夹回 720p**(日志 `held at 720p`,随后到达的 chunk 仍是
`itag=698`),**压根没切档**,零切换代价。

**本场真正的卡顿(4.8s)与降档无关**:14:22:28.285 READY(pos=143220)起正常播放,14:22:32.938 →
14:22:57.312 出现 **12 次 `no seg 31 itag 698`**(每次下满 7.87–8.2MB 全丢弃,与 ① 同形态),25 秒
拿不到 seg 31 → 水位在 172698 漏干 → **14:22:58.600 BUFFERING → 14:23:03.402 READY,4.8 秒**。
降档发生在 READY 那一刻(14:23:03.402),**晚于卡顿起点**。
(4.8s < `StallThresholdMs` 8s,看门狗未触发属正确行为。)

**暴露的两点待办**:① 服务端改推白名单外 itag / 跳段仍是这条链的根因,两场日志同签名,需单独一轮;
② `playerState=` 语义已在本文档开头标注,避免再读反。

### 待真机复测(alpha.8x)

- 日志应见 `freeze episode: … suppressed` 一行(每 episode 一次),且**同一段饥饿只出现一次**
  `buffer-critical downgrade`。← r2003 已闭环(§33.1)
- 级联场景下 `downgrade fail cooldown` 应**只记一笔**(源档),不再有 240p/360p/480p 沿途各一笔。
- ①的服务端改推 335/跳段若复现,本修法**不能**阻止第一次降档(那是正确反应),但应止步一档。

## 34. 2026-09-20「无效流量从哪来」:8MB 全丢弃是**我们自己点名要的** —— 预取窗口改成可撤销 (P11-136)

### 起因

§33 的 ①(服务端改推白名单外 itag、每次下满 ~8MB 全丢)当时只记为「服务端行为,待单独处理」。
追下去发现:**服务端不是乱推,是照我们的要求推的**。

### 机制(四步,全在代码里)

1. `DefaultSabrChunkSource.maybePrefetchNextTier` 选「比当前档分辨率更高的下一档」——播 720p(698)时
   就是 **1080p itag335**,`prefetchFormat(335)` 把它塞进 `preferredVideoFormatIds` **第二位**。
2. 并且**故意不报它的 bufferedRange**([SabrMediaFetcher.kt](../app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrMediaFetcher.kt)
   的 bufferedRanges filter,注释原话「报'没有' = 请把数据推给我」)——这是在明确要求服务端推它。
3. 服务端**照办**:每个响应都带 `FORMAT_INIT itag=335` + 5 个 335 段(≈**7.87MB**)+ 音频段;
   实测该笔 8.2MB = 335×5 + 140×2,**我们请求的 698 seg 一个字节都没有**。
4. 但白名单是 `{当前音频, 当前视频} + pendingRequestItags` ——**335 不在里面** → 直接 `return`,
   **连 `initializedFormats[335]` 都不建**(所以 P11-130 想要的「缓存进 initializedFormats 以便切档命中」
   **结构上永不可能发生**),335 的 MEDIA part 找不到 headerId 全部丢弃。

**代码里的自相矛盾**(一处漏接线):P11-130 作者**知道**预取档的缓存要保住——
`initializedFormats.keys.retainAll { … || f == activePrefetchItag() }`(注释:「预取候选档的缓存要保住,
否则刚预取到就被清」)——**但白名单不含 `activePrefetchItag()`,而白名单是更早的一道闸**。
那句保护的是一个从未被创建过的缓存。

### 闭环证据:两场日志的「零可用数据窗口」= 预取窗口本身

| | `logs_live_20260920_135925.log` | `logs_live_20260920_142332.log` |
|---|---|---|
| 宣布预取 335 | 13:57:35.977 | 14:22:29.994 |
| 30s 窗口到期 | ≈13:58:05.98 | ≈14:22:59.99 |
| 最后一笔 skip 335 | 13:58:05.978 | 14:22:57.301 |
| 窗口**内**发出的请求 | rn=3..14 全 `no seg` | rn=3..15 全 `no seg` |
| 窗口到期后**第一笔** | rn=15 **13:58:08.843 立刻拿到 698 seg 12/13/14** | rn=16 **14:23:01.206 立刻拿到 698 段** |

两场各 12/13 次 `skip ad/unrequested FORMAT_INIT`,**全部是 itag=335、没有别的 itag** ⇒ 这道 alpha.71
广告防线在实测里一次广告都没拦到,**拦的全是我们自己点名要的预取档**。

### 为什么"丢弃"这么贵(三重代价)

- **响应预算被占满**:335 吃掉 7.87MB 后,当次请求的段挤不进来 → `no seg` → 重试 `MAX_ATTEMPTS=6`
  (每次再下 ~8MB)→ `terminal → evict` → 新会话(窗口还在)**再问一次 335**。
- **丢弃发生在下载之后**:`response.body?.bytes()` 先拿完整 8MB 再逐 part 解析 —— 判断「要不要」时钱已花掉。
- **恶性闭环**:丢掉的字节照进 `est`(无条件喂 `recordRealBandwidthSample`),`bandwidthEstimate`
  被抬到 32Mbps 再**上报服务端** → 服务端更确信该推高分辨率 → 更多无效流量。

### 修法(本 commit,C 段;A 段另开一轮)

**预取窗口改成「持续条件」**:进入线仍是缓冲 ≥20s(`PREFETCH_MIN_BUFFERED_US`,不变),但**新增撤销线
15s**(`PREFETCH_REVOKE_BUFFERED_US`)——窗口期内缓冲跌破即由 `fetcher.cancelPrefetch()` 立刻撤销。
滞回带 5s 防缓冲在 20s 上下自然抖动时被一次轻微回落永久关掉。撤销是**单向**的(该档仍留在
chunk source 的 `prefetchedTiers`,保持「同一档只报一次、不持续白吃带宽」的原意):本会话不再重试该档。
诊断日志 `prefetch canceled: itagN 撤销(缓冲 Ns 跌破撤销线)`(每档一次)。
`prefetchUntilMs` 加 `@Volatile`——写入方从此有两个(loading 线程 + chunk-source 评估线程)。

> 修复前:14:22:29.994 在缓冲爬升到 ≥20s 时合法进入,此后 30s 一路照问,缓冲塌到 0 也照问 →
> 14:22:58.600 BUFFERING(4.8s 卡顿)。修复后缓冲跌破 15s 即撤销,当次段得以正常送达。

### A 段(待验证,另开一轮)

**白名单并入 `activePrefetchItag()`** —— 让预取数据真进 `initializedFormats`,P11-130 的原意才成立。
单独上之前要先验三件事:
1. **主害是否真消除**:白名单放行只是把浪费的 8MB 变成有用,但响应预算仍被它占 ——当次要的段能否送来,
   取决于服务端怎么分预算,需实测(这正是 C 段先做的原因)。
2. **能否被选中**:ABR 有 codec 粘性,可能选同 height 的别的变体 ——实测 14:23:06 的候选是
   `itag248`,而缓存里会是 `335`;预取 335、升档选 248 就白预取(r1995 已有 AV1 vs VP9 错配先例)。
3. **请求形状**:335 一旦进 `initializedFormats`,`selected = initializedFormats.values.map{}` 会把它
   报进 `selectedFormatIds` —— 请求体形状是逐字节对齐换来的(P11-104/P11-109),动它要单独验。

### 待真机复测

- 日志应见 `prefetch canceled: itagN 撤销(缓冲 Ns 跌破撤销线)`,且**此后不再有该 itag 的
  `skip ad/unrequested`** 与 `no seg` 重试风暴。
- 预取窗口期内若缓冲始终 ≥15s,行为与旧版一致(不误撤)。
- 反例防线:若某场预取窗口期内**没有**撤销、缓冲却仍塌 —— 说明触发点不在预取,需重查。

### §34.1 r2006 复测:第一版撤销**没生效**,而且原因可证(2026-09-20 14:45-14:49)

`logs_live_20260920_144844.log`(dev.r2006,含 P11-136)。同签名暴风**复现**,整场**零条**
`prefetch canceled`:

```
14:46:32.714  新会话 rn=0/1/2 → 6.76/6.57/6.37MB,缓冲爬到 29.5s
14:46:36.472  prefetch 335(bufS 23.7 ≥ 20,合法进入;窗口 → 14:47:06.472)
14:46:38.775  rn=3 7.94MB → no seg 39        ← 预取后 2.3 秒的第一笔
14:46:38.8–14:46:59.6   6 次尝试 × ~7.6MB → terminal → evict
14:46:51.4–14:47:01.7   再来 6 次 × ~7.6MB
             合计 12 次 ≈ 91MB 全丢;skip FORMAT_INIT itag=335 共 14 次 = 暴风里的 14 笔请求
14:47:05.932  BUFFERING(缓冲已被打穿 29.5s → 5.8s)
14:47:08.522  READY → 2.6s 卡顿
```

**两个原因叠加,都不是实现 bug 而是设计挂错点**:

1. **钩子错位**:水位撤销挂在 `maybePrefetchNextTier`(只由 `getNextChunk` 调),而暴风期 loader
   卡在**同一个段的 6 连重试循环**里,`getNextChunk` 不被调用。铁证:14:46:36.508(bufS=29.5)→
   14:47:08.488(bufS=5.8)之间**只有 1 个评估点**,32 秒盲窗。那条路**结构上够不着故障现场**。
2. **判据也不相关**:唯一那个评估点上,30s 窗口已在 2 秒前(14:47:06.472)自然到期 →
   `cancelPrefetch` 发现无生效窗口,早退,连日志都没打。

**前提被日志否证**:第一版假设「缓冲变薄才该撤销」,但伤害发生在**请求被拒的那一刻**(服务端把响应
预算给了 335,当次要的段直接不来),与缓冲厚薄无关 —— 这次缓冲 **29.5s 照样被打穿**。

### §34.2 阶段 1(本 commit,主钩子 + 取证)

| # | 改动 | 钩子 | 为什么它一定会跑到 |
|---|---|---|---|
| 1a | `no seg` 即撤销预取 | `getNextSegment` 重试路径(紧接 P11-92 分支之后)| **每笔尝试都经过这里** —— 暴风期唯一在跑的路径 |
| 1b | 丢弃字节取证(只观测,**不改** est/sus/上报口径)| `PART_MEDIA` 找不到 header 处 + `MEDIA_HEADER` 跳过处 | 每笔响应都解析 |
| 1c | 观测性三项 | 两端播放器 / 本类注释 | —— |

- **1a**:`cancelPrefetch("请求 seg N itag X 未送达(attempt M)")`。预期下一次 `no seg` 即撤销 →
  第 2–3 次尝试把段拿回来 → 省掉 ~76MB 与 ~19s,缓冲不被打穿。
  (误撤销代价当前为 **0** —— 预取数据反正被丢弃;等白名单放行后才是"该档本次会话不再预取"。)
- **1b**:`DiscardTracker` 做成**调用内局部量**——fetcher 跨轨共享(SabrMediaPeriod 注释:「底层共享
  同一 SABR 会话/fetcher」),视频与音频两个 loader 并发进 `media()`,实例字段会串场。
  只统计能归因到白名单跳过的字节(`discard.headerItags` 有记录才计),否则无从归因的字节
  (MEDIA_END 之后的重复块)会把数抬高 —— 这个数是拿去判断口径要不要改的,必须可信。
  日志:`discarded media: XB of YB (itags=[…])`。
- **1c**:①移动端 `playerState=` 补状态名——**TV 端早就有** `playbackStateName`,是移动端漏了,
  这次补齐且逐字与 TV 一致(这正是 §33 复盘读反的直接原因);②两个重试计数器日志分开喊名
  (`stall-watchdog retry budget` vs `playback error-retry budget`,并带上各自上限);
  ③`no seg` 路径注释补上**第三种成因**(服务端把响应预算给了别的 itag),原文只写了
  「服务端只回了 context+backoff 或 redirect」。

### §34.3 阶段 2 决策线(未做,先验后定)

> **能不能在 SABR 的响应预算下,同时给我们正在播的段**和**预取档?

- **2a(能)**:白名单并入 `activePrefetchItag()` + 候选档与实际升档目标对齐(实测候选 `itag248`
  vs 缓存 `335` 是错配)。
- **2b(不能)**:**删掉预取**,把 8MB 还给正在播的格式,升档维持现拉(2.9/6.6/14.3s)。

倾向 **2b**:机制是"用响应预算换"而非"额外给",而换来的是个 1856B 的 init —— 用 8MB 抢预算换
1.8KB,代价结构本身不划算。但判断交给实验。

### §34.4 验收/否证线

| 改动 | 应看到 | 反例(说明判断错) |
|---|---|---|
| 1a | `prefetch canceled` 出现在**第一次** `no seg`,此后 `no seg` ≤ 1–2 次 | 撤销后仍 6 连重试 → 与服务端行为无关,转阶段 3a |
| 1a | 缓冲不再被打穿(29.5s → 5.8s 那种) | 撤销了缓冲仍塌 → 主害另有来源 |
| 1b | `discarded media:` 每笔 ~7.6MB、itags=[335] | 数值与响应体量级不符 → 归因有漏 |
| 2a | 预取生效时当次段仍送达 + 切档命中缓存(无 `fetch rn=` 直接出 chunk) | 段被挤掉 → 2b |

---

## §35 P11-173/178 跨重载冷却被 P11-151(b) 秒清(2026-09-27 真机,`logs_live_20260927_201351.log`)

### §35.1 现象:同一视频 9 次整场重载,间隔 81~94s

设备 BRAVIA_AE2(Sony 4K,Mtk,`c2.mtk.*` 全硬解),r2113 前后构建。19:41:26 续播同一视频
(prepare `startPos=169472ms`)起,到 20:13:33 共 **9 次** `stall detected, auto-retry #1` → 整场
重载;19:53 换视频(`z8oBzo0LyKY`)后循环照旧:

```
19:42:38 stall → 19:42:48 prepare → 19:42:52 首帧    (10s 黑屏)
19:44:02 stall → 19:44:23 prepare → 19:44:26 首帧    (21s)
19:45:32 stall → 19:45:54 prepare                    (22s)
19:54:30 stall → 19:54:41 prepare  (新视频)           (11s)
19:55:52 stall → 19:56:10 prepare                    (18s)
20:09:10 stall → 20:09:32 prepare                    (22s)
20:10:44 stall → 20:11:00 prepare                    (16s)
20:12:09 stall → 20:12:24 prepare                    (15s)
20:13:33 stall → (日志结束)
```

每次 stall 的 cooldown 行都是 `2160p excluded 90s (starved=480p reached=2160p)`,即 P11-173/178
的到达档冷却**确实写了**。

### §35.2 根因:每次冷却都在 4~5 秒后被 `cooldown cleared early` 清掉

全日志 15 条 `cooldown cleared early`,其中 **19:42 之后 9 次 stall 一一对应 9 条**:

```
19:42:38 stall(2160p 冷却 90s,到期 19:44:08)
19:42:53.571 cooldown cleared early: 2160p (bufS=24s est=23861K ≥ declared=16278K×1.1, remain=75s → 0)
19:43:42 升 1080p → 19:43:48 升 1440p(+reseed) → 19:43:56 升 2160p
19:44:02 stall  ← 冷却被清后 69 秒
19:44:27.682 cooldown cleared early: 2160p (bufS=24s est=31653K, remain=65s → 0)  ← 重载后仅 4.7s
19:45:32 stall
```

即 **90 秒冷却实际寿命 4~5 秒**,ABR 随即爬回同一档,再饿死 → 再整场重载。这解释了循环间隔
(81~94s)与 `STALL_REACHED_HEIGHT_COOLDOWN_MS`(90s)几乎同长:间隔本来就是"爬回去再饿死"的时间,
不是冷却撑满的时间。

### §35.3 判据为什么在"重载后"必然成立(两条证据都失效)

`HeightAwareAdaptiveTrackSelection.updateSelectedTrack`(early-clear 块):

```kotlin
if (bufferedDurationUs >= EARLY_CLEAR_BUFFERED_US) {      // 20s
  val estNow = bandwidthMeter.getBitrateEstimate()
  if (isTrialFailBlocked(f.height) && estNow >= f.bitrate * 11 / 10) clearTrialFail(f.height)
}
```

1. **`bufferedDurationUs` 是低档回填的证据,不是高档可持续的证据。** 重载后由起播档(720p,
   1.5Mbps)起步,链路 23Mbps ⇒ **4 秒回填到 24s**。这 24s 缓冲对 2160p(16.3Mbps)零信息量。
2. **`estNow` 同源虚高。** 同一时刻 `meas=1414K`(单笔实测)而 `est=23861K`,差 17 倍 —— est 是
   低档段 bulk 下载(`chunk completed: media itag=398 bytes=850259` 类几十 ms 单笔)推出的窗口值。
   拿它比 `16278K×1.1` 判"带宽已达标",必然过。

同一虚高 est 还在 `buffer-critical downgrade **suppressed**(P11-168/177)` 上二次生效:19:42:35
`sel=0(2160p) bufS=0.0` 被判"带宽真撑得住"不降档,3.5 秒后即 stall。

### §35.4 机制冲突(不是实现 bug)

`clearTrialFail(height)` 同时清 `trialFailedHeight` 与 `stallReachedHeight`(P11-178 特意分开的两格)。
P11-151(b)(2026-09-20,治"降档钉死 144p")与 P11-173/178(2026-09-23,治"重载后爬回同一堵墙")
**目标相反**:前者要在缓冲健康时尽快解锁,后者要在重载后坚决锁住。而**重载场景恰好让前者的判据
无条件成立**,于是后者永远活不过 5 秒。

### §35.5 待定修法(未做,先验后定)

- **35a**:early-clear 对 `stallReachedHeight` 一格不适用(只放 `trialFailedHeight`)—— stall 冷却
  是"实测已证实饿死"的证据,不该被"低档回填"翻案。
- **35b**:early-clear 的 est 判据改用 `meas`/`getRefillCapacityEstimate()`(单笔实测口径),不用窗口 est。
- **35c**:early-clear 加"当前档 ≥ 被清档"前提(用低档回填去解锁高档在语义上就不成立)。

验收:重载后 `cooldown cleared early` 不再在 5s 内出现;同一视频连续 stall 间隔 > 90s(或不再复现);
反例是画面被按在 720p 过久(那说明 35a 收得过紧,退回 35c 组合)。

---

## §36 SABR 升降档链路全景 + 2026-09-27 实测分布

本轮把整条链路通读了一遍,记在这里做后续改动的底图(全部 file:line 见正文各节,此处只记结构与口径)。

### §36.1 候选池

全部**真视频轨塞进一个 AdaptationSet**([SabrManifest.kt:65-75](../app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrManifest.kt#L65-L75))
→ TrackGroup 全组 24 轨 = ABR 候选池。Auto 走 `HeightAwareAdaptiveTrackSelection`;
**手动选档只建选中 itag 单轨 = 精确锁档**(刻意设计,勿"修正"成全轨自适应)。

### §36.2 一次评估的顺序(`updateSelectedTrack`)

```
① 起播锁 / served 收窄     (served 收窄仅材料会话生效,P11-152)
② early-clear              缓冲≥20s 且 est≥声明×1.1 → 清冷却          ← §35 问题点
③ 水位急救降档             bufferCritical … 命中即 return(快速通道)
④ 主候选循环               est 滞回降档 + 逐级升档 + 冷却封锁 + 试探
⑤ 升档后处理               重锚(稳态)/ 跳过重锚(冷启动)+ noteReachedHeight
```

③ 命中即 `return`,不再走 ④ —— 快速通道与常规通道互斥。

### §36.3 四条降档路径

| 路径 | 判据 | 步长 | 附带 |
|---|---|---|---|
| 水位急救 | `bufS<8s`(顶档 `<20s`)且仍下漏 | 一 episode 一档 | `markDowngradeFromTrial` |
| est 滞回 | `est < 声明×0.85` | 逐级 | 同上 |
| 试探熔断 | 试探档 `bufS<15s` 且下漏 | 一档 | 同上 |
| 顶档定向 | 水位从 2160p 降下 | — | `excludeTrack` 180s |

水位急救身上另叠**四道闸**(全放行才真降档):读数塌方守门 / 冻结 episode /
**P11-168/177 带宽闸** / P11-178 静默挂死免闸。

### §36.4 升档的门

冷启动锁 10s → 降档后 `bufS≥30s` → 逐级爬(只许下一档) → 容量门 `required≤max(est,近8笔中位)`
→ 持续门 `sustained≥required` → 顶档 `sustained≥声明×1.1`(只认原值,-1 不回退) → 冷却封锁。
满缓冲**试探升档**可绕过容量/持续门,但受 `≤容量×1.5` 上限。升档后稳态重锚(锚值被实测容量 ×1.2 夹住),
冷启动梯子跳过重锚。

### §36.5 带宽口径(全部由 fetcher 提供,meter 只是转发壳)

| 口径 | 窗口/算法 | 喂给 |
|---|---|---|
| `est` 活跃 | 20s **耗时累计窗**,`bytes×8000/timeMs`;失败段入 0 字节、gap 扣滑行余量 | 降档 + 水位闸 |
| `sustained` | 60s **墙钟**交付,扣满缓冲空窗;顶档滑行余量 10s→20s | 升档持续门 |
| `capacity` | 近 8 笔成功请求瞬时吞吐中位样本,无衰减 | 升档容量门 |
| `meas` | 按 itag:挂账 bytes ÷ 段数×平均段长,**段数<3 或未解出 INIT metadata 返回 -1** | 水位闸第二条 |
| `silenceHang` | 按 itag 记最近零字节挂死墙钟 | 免闸证据 |

### §36.6 2026-09-27 实测:降档通道基本瘫痪

同日日志(`logs_live_20260927_201351.log`)决策行分布:

```
552  buffer-critical downgrade **suppressed**     ← 水位急救被闸掉
  9  buffer-critical downgrade                    ← 真降档
  1  downgrade (est 路径)                          ← est 降档几乎不触发
118  buffered-range collapse artifact ignored     ← 读数塌方守门
 16  cooldown cleared early
 20  upshift (cold-start ladder) / 23 upshift reseed
```

**两道降档通道合计只真降 10 次,闸掉 552 次**;闸内分布:

```
534 / 552  meas=未知      ← P11-177 加的实测判据 96.7% 不参与
509 / 552  当前档 = 2160p
est 实测 54M/58M/84M/92M…(该档声明 19.7M~23.5M)
```

即 P11-177 想补的"实测腿"结构性缺席(`getMeasuredBitrateBps` 要求段数 ≥3 且有 INIT metadata,
而**高档恰恰最不满足**——它总在被切来切去、挂账段数攒不够),闸只剩虚高 est 一条腿 ⇒ 必过。
结果:水位急救被闸死、est 滞回被同一个虚高 est 堵死,唯一出口只剩 8s stall 看门狗整场重载。
这是 §35 那 9 次重载的另一半成因 —— §35 治"冷却被秒清",本条治"闸让降档根本不发生"。

### §36.7 日志读法更正:`seg=0` = init 请求,不是"请求错段"

`DefaultSabrChunkSource` 的媒体段号恒为 `segmentNum+1 ≥ 1`;**只有新格式首请求**
(`representationHolder.chunkIndex == null`)走 init 分支,`SabrSegmentRequest.initRequest`
硬编码 `segment=0, segmentStartTimeMs=0`。故 `fetch rn=N itag=X seg=0 playerTimeMs=0`
**等价于"新轨 init"**,与播放位置无关;它后面 `REAL xxMB` 是**服务端对该 init 的多段推送**
(`pushed=[…]`),不是我们请求了那些段。

切轨的真实代价因此表述为:切轨 → 新轨 init → 服务端推窗重置到片子开头并一次吐几十 MB
(2026-09-27 实测 48.8MB/8588ms)→ 这 8.6s 播放器无可用数据 ≈ `StallThresholdMs`(8s)⇒ 判死重载。

另注意:该行日志的 `playerTimeMs` 打的是**原始值**;材料会话真正发进 proto 的是位置锚,只在
`material session: init 请求用真实播放位置作锚` 那行体现 —— 排查锚问题时必须先区分这两行,
否则会把"锚已生效但日志显示 0"误判成"请求真的发 0"。

---

## §37 起播期 InvalidPoToken(status=3)会话判死 + 早判死(P11-190)

真机 `logs_live_20260927_214503.log`(dev.r2118 = run 2118,与 P11-188/189 同版本;设备 BRAVIA_AE2)。

### §37.1 现象与代价

起播 17 秒后 `player error code=2000 ERROR_CODE_IO_UNSPECIFIED`,
`Caused by: IOException: SABR terminal: InvalidPoToken (StreamProtectionStatus status=3)`
(@`SabrDataSource.kt:85`)→ `playback error, auto-retry #1 @pos=112000ms` → 整场重载,21:28:55 → 21:29:37
共 **42 秒**。重载后新会话立刻正常,此后 16 分钟零重载(偶发,对齐 §`reload-player-response-flaky-not-deterministic`)。

### §37.2 完整序列:服务端拒的是**整个会话**

```
21:28:34.263  harvest 采到 poToken=89B(真 token,非桩)
21:28:45.170  首笔 STREAM_PROTECTION_STATUS status=2 (pot=89B first=0x32)
21:28:45.289  status=2 但刻意不刷新(P11-144 keep-stale 实验)→ keep 89B (age=6482ms)
21:28:45.848  rn=1 REAL 71B → status=3 → diag(status3Count=1) → evict   ← 同毫秒
21:28:47.990  rn=2 REAL 71B → status=3 …        之后 rn=3..7 每笔同样只回 71B
21:28:50.608  InvalidPoToken diag: sessAgeMs=11801 sessReqN=5 status2Seen=1
                status3Count=4 pot=89B ctxActive=0 ctxStored=0
21:28:55.965  耗尽重试 → 上抛 player error
```

**三个要点**:

1. **服务端在拒会话,不是挑 token** —— 每笔响应只有 **71B**(纯 status,零媒体),`ctxActive=0 ctxStored=0`
   (SABR context 根本没建立)。与 P11-116 的结论(token 洗清,残留是身份链)以及它记的
   「**第 4 请求必转终态 3**」精确吻合:本次 `status3Count=4 @ sessReqN=5`。
2. token 是 6.5 秒前刚 harvest 到的 89B 真 token,**不是过期**(`potAgeMs` 极小)。
3. P11-144 keep-stale 实验的判据行(「下一笔请求的 status 即判据」)本次答案是 **下一笔照样 status=3**;
   但成因更像会话级拒绝,而非 token 质量 —— 该实验是否结案需再攒同签名样本。

### §37.3 P11-190:「早判死」把 10 秒白等压到毫秒级

旧实现的判死点其实**已经立即抛**(`.848 diag → .854 evict`,同毫秒),慢的是**后续请求还照发**:
`invalidPo` 只在 `media()` **之后**查,而 media3 Loader 的重试会把 fetcher 拉回来 ⇒ 每次重试先真发一次
HTTP、再吃服务端 `NEXT_REQUEST_POLICY backoff=2000ms`,rn=1..7 **连撞 10 秒**(45.8→55.9)才耗尽上抛。

修:把 `invalidPo` 检查提到 `getNextSegment` **入口**(与既有的 `fatalError` 检查并列)——
会话级判死是终态(逐笔只回 status、零媒体),重试没有胜算,立即失败让 Loader 尽快耗尽重试上抛。
首次判死时已打过完整 diag,入口处静默以免刷屏。

预期:这段 10 秒 → 毫秒级,整次重载 42 秒 → ~32 秒。

---

## §38 P11-192 同高度跨 codec 变体 = 「降档之外的免费选项」(2026-10-03 真机,`logs_live_20261003_155810.log`)

### §38.1 现象:14 分钟里爬 4K→饿→降档 6 轮,渲染分辨率跳 11 次

视频 `FL8-Sw8PjJA`(1237s,24 轨混 VP9/AV01/AVC),15:43:26 起播 → 15:57:49 重载:

```
15:43:31  起播 720p 出帧
15:44:19  冷启动梯子 →1080p      15:44:22 →1440p
15:44:34  upshift reseed → itag315(2160p VP9, 24.9M)
15:44:52  buffer-critical downgrade 2160p→1440p  bufS=13s   ← top-tier cooldown: itag315 锁 180s
15:45:11  upshift → itag401(2160p AV01, 20.6M)               ← 仅隔 19 秒
15:46:16  downgrade  bufS=9s                                 ← itag401 也锁 180s
15:49:21  →401   15:49:49 downgrade bufS=19s
15:50:01  →315   15:50:22 downgrade bufS=12s
15:53:29  →401   15:54:04 downgrade bufS=4s
15:54:37  →315   15:55:05 downgrade bufS=5s
15:57:04  →401   → seg=179 请求零字节挂死 40s → 15:57:49 stall → 整场重载
```

同场统计:分辨率切换 **11 次**(3840x2160 ↔ 2560x1440)、`player state=BUFFERING` **5 次**、
`isLoading=true` **8 次**;最密一段 15:50:05→15:50:42 **37 秒切 4 次**。

**不是带宽不够**:同场实测吞吐 43~72Mbps(单笔 `REAL 33376367B 3701ms → 72Mbps`),
1440p VP9(11.4M)缓冲长期 20~48s。4K 侧的真实矛盾是吞吐贴地——一笔 79.9MB 的 4K 响应
`24126ms → 26Mbps`,而 315 档需要 24.9Mbps(余量 4%),所以一上 4K 就漏光。

### §38.2 根因:顶档冷却只锁 itag,不锁高度 ⇒ 顺手换一次解码器

`buffer-critical downgrade` 分支在顶档降下来时写的是(现 `HeightAwareAdaptiveTrackSelection.kt:921`):

```kotlin
if (currentHeight >= TOP_TIER_MIN_HEIGHT) {
  excludeTrack(leavingIndex, TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS)   // ← 只锁这一个 itag
  Log.i("YtSabrAbr", "top-tier cooldown: itag${current.id}(${current.height}p) excluded 180s")
}
```

于是 **315 被锁 ≠ 2160p 被锁**:候选集里 401(AV01 2160p)照常可选,而 `isTopCodecVariant`
只在**同高度**做平手判据(`f.height == bestHeight && …`),挡不住「更高的高度 + 另一个族」。
日志里 315/401 的交替时刻与各自 180s 冷却到期**逐一吻合**(401 于 15:46:16 被锁 → 15:49:16 到期
→ 15:49:21 立刻被选中),可证不是随机抖动。

代价:每次饥饿都换来一次**跨 codec 解码器重建**(VP9 ↔ AV01),这是所有切档里最贵的一种。

### §38.3 口径(P11-192,用户拍板)

> **itag 没问题,编码逻辑独立处理,将 itag 按编码分组,VP9 不合适换组。**

- 梯子按 **codec 族**分组(`codecFamilyOf`:`vp9` / `av01` / `avc`),ABR 平时**只在当前组内**升降档
  ——组内换高度是同解码器,便宜;
- **换组**是一次独立、显式的决定,只在当前组被判「不合适」时发生;
- 换出后原组冷却 180s,**期满允许回退**(但不主动回退,见下)。

### §38.4 实现要点

| 件 | 说明 |
|---|---|
| `anchorFamily` | 用户显式选族优先(P11-133),否则取**全组顶档那一档**的族(Auto;YouTube 通常 VP9) |
| `activeFamily` | 当前组;首次访问落锚点族 |
| 偏好序 | `bestIndexOf` / 水位急救降档循环 / 主候选循环的**比较器首关键字**改成「是否属于当前组」。**取偏好序而非硬过滤** —— 硬过滤会制造「组内该高度无档 ⇒ 候选集空 ⇒ 不降档 ⇒ 卡死」,正是 P11-146 结构性死锁的镜像 |
| `maybeSwitchFamily` | 每轮 `updateSelectedTrack` 一次,位置在两条降档路径与主候选循环**之前**(它们都读 `activeFamily`) |
| 判据① | 当前组在候选集里**一档都没有**(served 收窄把该族滤空 / 整族被解码器能力过滤)→ 换到天花板最高的族 |
| 判据② | 当前组滑窗(10min)内饥饿降档 ≥ **2** 次,且另一族在**同高度有更省的档**(声明码率更低)。真机场景即 315(VP9 2160p@24.9M)→ 401(AV01 2160p@20.6M) |
| 刻意不做 | 不做「换到天花板更低的族」:两个 4K 族都饿过之后会掉进 AVC(天花板 1080p),而 AVC 永不饥饿 ⇒ 整场钉死在 1080p。没有「同高度更省」的族就宁可在组内升降档 |
| `familyFailCount` | 在饥饿降档那一枪按**族**记账(不按 itag/高度)——要判的是「VP9 这一族在本机撑不住」,不是「2160p 这一档撑不住」(后者归既有的顶档冷却) |
| 回退语义 | `familyBlockedUntilMs` 到期只表示**允许**被再次选中(判据①②都可能落回原族),不主动切回 —— 否则族级振荡会以「族」为粒度重演一遍 |
| 常量 | `FAMILY_FAIL_WINDOW_MS=600_000`(要跨过 90/180s 冷却:真机两枪相隔 5.5min)、`FAMILY_FAIL_THRESHOLD=2`、`FAMILY_SWITCH_COOLDOWN_MS=180_000` |
| 兼容 | `activeFamily` 为 null(梯子无可辨族,如纯 avc)时 `inActiveFamily` 恒真 ⇒ 与旧行为逐字节等价 |

### §38.5 验收 / 否证线

- **验收**:不再出现「315 被锁 → 19s 内 upshift 到 401」这类**同高度跨 codec**跳跃;若 VP9 2160p 反复饿,
  应见**一条** `codec group switch: vp9 → av01 (reason=family starved x2 …, back-off 180s)`;
  此后分辨率切换全部落在同族内(2160p↔1440p),跨 codec 重建应为 0~1 次。
- **否证**:①若换组后 AV01 也反复饿、且日志出现反复 `vp9 → av01` / `av01 → vp9` 的往返 ⇒ 判据②太松,
  提高阈值或加大冷却;②若某视频只有单一族却出现「组内无候选」误判 ⇒ 查 `familyCandidateCount` 的
  served 口径(`restrictToServed` 只对材料会话生效)。

---

## §39 P11-193 升档判据链全景 + 冲突清单(2026-10-03 连续重载复盘)

> 立此表的起因:用户定下规矩——**以后每次调整升档/档位逻辑,先把整条判据链理一遍,查有无相互抵消的规则**。
> 下表就是当前口径的快照(改判据时先照它核对一遍)。触发案例:`logs_live_20261003_212240.log`(alpha.4,
> 视频 `jeHP-rT5E7U`)——3 次整场重载,其中两次是「重载 → 起播 720p → 冷启动梯子 1 分钟内爬到 4K →
> 饿死 → 再重载」的**连续重载**(21:19:48、21:22:24,隔 2 分 36 秒)。

### §39.1 升档(候选循环里能拦住一次升档的全部关卡,按顺序)

| # | 关卡 | 判据 | 备注 / 冲突 |
|---|---|---|---|
| 0 | `isTrackExcluded` | 冷却期内该 itag 除名 | 顶档冷却按 **itag**(P11-192 已改成按编码组优先) |
| 1 | `restrictToServed` | 仅材料会话收窄到 served 集合 | — |
| 2 | 逐级爬 | `f.height > nextUpgradeHeight` 跳过 | — |
| 3 | `topTierStallBlocked` | `isTopTier && SabrAbrMemory.isTopTierStartupBlocked()` | **失效**:见 §39.3-(3) |
| 4 | `isTrialFailBlocked(height)` | 该高度 90s/180s 冷却 | 与「提前解除」互抵(P11-188 已收口一半) |
| 5 | `canUpgrade` | 冷启动锁 10s **且 (lastDowngrade==0 或 buf≥30s)** | ★ **豁免项是本次病根**,见 §39.2-(1) |
| 6 | `capacityGateFail` | `required > max(est, 容量中位数)` | est 被重锚成声明值时可恒真 |
| 7 | `sustainedGateFail` | `!canUpgrade \|\| (sustained in 0 until required)` | **sustained = -1(证据不足)时不拦** ⇒ 冷启动梯子只剩 6 一道闸 |
| 8 | `topTierGateFail` | `isTopTier && i == 0 && sustained < 声明×1.1` | **双重失效**:见 §39.3-(3) |
| 9 | `trialOverCapacity` | 试探路径 `> 容量×1.5` 拒 | — |
| 10 | `trialUpgrade` | 缓冲**升穿** `max(15s, 0.8×maxObserved)` 且 `maxObserved ≥ 25s` | 与 6/7 是「或」关系(试探可绕过两道测量闸) |
| 11 | **`climbBufferFloorUs`(P11-193 新增)** | 非首爬/非试探时 `bufS ≥ min(30s, 试探线)` | 补 #5 的缺口,见 §39.2 |
| 12 | **`serverPaced`(P11-306 新增)** | 同轨最近 4 笔请求全部早停、`mediaMs/elapsed≥1`、窗口内无失败 | **只解除 #7 对试探的否决**;不动 #6/#9/顶档不试探/逐级爬。见 §71.9 |

### §39.2 冲突清单(单独看都有理,叠起来成死循环)

**(1) `lastDowngrade==0` 豁免 ⟂ 「降档后缓冲 ≥30s 才许升」——本次致死。**
豁免的本意是「起播首爬别被门槛卡」,但它与门槛是**或**关系:只要本实例从未真正降档,豁免**永久成立**。
而连续重载的循环里 ABR *恰恰从不降档*(饥饿那一枪被 (2) 的闸 suppress、或读数无效没开枪)⇒
`bufS=10.4s` 也能爬 4K。真机两次:
```
21:19:43  实例创建后 66s, bufS=3.8s(⇒-1.0 无效)  1080p→1440p→2160p
21:22:05  实例创建后 122s, bufS=10.4s            1440p→2160p
21:22:17  cleanup dropped formats=[271] → bufS=0.1s
21:22:17  buffer-critical downgrade **suppressed**(P11-168/177) ← 见 (2)
21:22:24  stall detected → 整场重载
```
**修法(P11-193)**:新增升档缓冲地板 `climbBufferFloorUs = min(30s, 试探线)`,非「真起播首爬」
(实例创建 30s 内 **且** 目标 ≤1080p)/非试探时,`bufS` 不达标就**不升**——不是永久封锁,填够地板即放行。

**(2) 带宽闸 suppress ⟂ 「切轨丢缓冲」——看着像冲突,理完结论是「不该动」。**
P11-168/177 的闸在 `est/meas ≥ 声明×1.15` 时 suppress 水位急救降档,理由是「低水位来自排空/切轨
≠ 供给不足」。而死循环里正是「刚切轨丢光缓冲」⇒ 看起来该给闸开例外。
**但理完否掉了这个修法**:21:22:17 那一刻 `meas=12357K` 是**已知且达标**的(401 刚交付 26MB),
按闸降档会再切一次格式(去 271,而它的缓存刚被 `cleanup dropped formats` 丢掉)⇒ **再丢一次缓冲、
再等一次 refetch**,只会更糟;真正致命的是紧接着那次**同高度换档**(401 → 313,见 §39.4)。
P11-188 已经把闸的盲区补对了:「实测未知(-1)= 证据不足 ⇒ 闸不成立 ⇒ 照常降档」——
即「新档还没交付任何段」的情形本来就放行,而「已交付且达标」的情形不该降档。**闸不动**。
**2026-11-09 补(P11-312)**:上面否掉的是「给刚切轨丢缓冲开**无差别**例外」;现按 §72.7 只对
「刚降档的目标档 + meas 未知 + ≤5s + est 有余量 + 往返容得下缓冲」开一个窄例外,并给普通降档后
加 2s 水位急救宽限。历史 35 次 360 降档中约一半由此拦下。

**(3) `isTopTier` 判据 ⟂ 三条顶档保护(整类失效,**已修 P11-194**)——真机实锤见 §39.6**
`isTopTier = length > 1 && getFormat(0).height >= 2160` —— 而 SABR 组的第 0 档是**会话 primary 档**
(真机两组实测为 itag135/480p 与 itag136/720p),不是顶档 ⇒ 该式恒 false ⇒ #3、#8 两条关卡形同没有。
#8 还叠了第二处错:`i == 0` 是照「索引 0 = 最高码率」写的,而实测索引 0 是 primary(最低档之一)。
**已修(P11-194)**:`isTopTier` 改判「组内存在 ≥2160 的档」、`topTierGateFail` 去掉 `i == 0` 改判「该候选是顶档候选」,并补了一次性取证日志 `top-tier gate refused (P11-194)`(这道闸此前一类日志都没有,修了也无从验收)。

**(4) `sustained == -1` ⟂ sustained 闸**
`sustained in 0 until required` 在 `sustained = -1` 时为 false ⇒ **不拦**。这是刻意的(冷启动证据不足
不该被持续闸卡死),但也意味着**冷启动梯子只有 est 一道测量闸**,而 est 恰恰是重锚/突发最容易虚高的
那一个。P11-193 的缓冲地板正是在此处兜底:证据不足的档,用「缓冲水位」这条与 est 无关的证据来判。

### §39.3 降档侧判据(供对照)

| 路径 | 判据 | 与升档的互抵 |
|---|---|---|
| A 水位急救 | `bufS < 8s`(顶档 20s)、仍在下漏、过 5s 宽限、非读数塌方、一 episode 一枪 | 被 B 闸 suppress |
| B 带宽闸 | `est≥声明×1.15 && meas≥声明 && !silenceHang` ⇒ suppress | 见 §39.2-(2) |
| C est 滞回 | `required(当前档×0.85) > effective` | 重锚把 est 锚在声明值 ⇒ 需真塌方 |
| D 升档后宽限 | 升档后 10s 禁止 est 回降 | 与 C 互抵(那 10s 只能靠 A) |
| E 提前解除冷却 | `bufS≥20s && est≥声明×1.1` ⇒ 清降档冷却 | 与 #4 互抵(P11-188 已收口) |
| F 降档后宽限(P11-312 A) | `now-lastDowngrade < 2s && !silenceHang && !trialAbort` ⇒ suppress | 只挡水位急救;同一次评估的 est 降档 C 照常 |
| G 切档伪影(P11-312 B) | `meas≤0 && selected==lastDowngradeTarget && now-lastDowngrade < 5s && est≥need×1.15 && 2×往返≤bufS && !silenceHang && !trialAbort` ⇒ suppress | **对 P11-188「未知即不 suppress」的窄例外**;窗口外/非降档目标档仍按 P11-188 |

### §39.4 本次未修但已定位:21:22 的同高度换档

`sel=1 itag401(2160p AV1, 8.5M)` → 12 秒后 `fetch rn=13 itag=313 seg=0`(换到 2160p **VP9**,15.2M)——
同高度内跨 codec 换成**更贵**的那一档(触发者是「同高度粘顶档 codec」的平手判据),而这次切换把刚
下到手的 26MB 401 数据丢掉、从头拉 313 ⇒ 缓冲 0.1s 撑不到首个段 ⇒ stall。
P11-192(alpha.5)的编码组锚定把这一跳去掉(锚在 VP9 就直接 271→313,不再经 401),但**锚定本身**
让 4K 落在更贵的 VP9(15.2M)上;能否扛住交给 P11-192 判据②(VP9 同高度反复饿 ⇒ 换到更省的 AV01)兜。

### §39.5 验收 / 否证线(P11-193)

- **验收**:重载后 1~2 分钟内的 4K 攀爬应被拦下,日志出现 `upshift held (buffer floor, P11-193)`,
  且 `bufS` 达到地板后才见 `upshift (cold-start ladder …)`;不再出现「爬 4K → `bufS≈0` → 8s stall」。
- **否证**:①若缓冲目标调小的档位(fill <30s、≥15s)从此爬不过 1080p ⇒ 地板公式要按用户目标再压;
  ②若 `bufS=-1` 长时间无效导致整场钉在 1080p ⇒ 无效读数的处理要从「不达标」改成「按上一次有效值判」。

### §39.6 P11-194:顶档闸复活(2026-10-03 真机实锤,`logs_live_20261003_214158.log` / dev.r2127)

**这是 P11-192 + P11-193 都已生效的那一版**(日志里可见 `codec group switch: vp9 → av01 (reason=family
starved x2 …)` 与 `upshift held (buffer floor, P11-193) … bufS=14s < floor=24s`,两条新机制都按设计工作),
**但仍有一次整场重载**,原因正是 §39.2-(3) 那条死判据 —— 于是它从「待办」升级为「实锤」:

```
21:39:26  trial refused (over-capacity): itag315(2160p) declared=21108K > floor=8844K×1   ← 贵的那档被拦了
21:39:26  trial upshift (buffer-full probe): bufS=38s threshold=35s → itag401(2160p)
          declared=9127940 est=8844K sus=6679K            ← 持续供给 6.7M < 该档 9.1M(更低于 ×1.1=10.0M)
21:40:09  fetch rn=16 REAL 46371131B 22888ms                ← 4K 单笔 46MB / 22.9s
21:40:57  fetch rn=17 REAL 25583811B 26383ms → 7Mbps        ← 单笔 26.4 秒;缓冲 41s → 6.6s
21:40:59  buffer-critical downgrade: 2160p@9127940 → 1440p@4184860   ← ABR 判得对
21:41:05  cleanup dropped formats=[401] (video=400 pending=[400])     ← 降档换轨把 4K 缓冲丢光
21:41:15  stall detected, auto-retry #1 @pos=599543ms → 整场重载      ← 9s 空窗 > 8s 看门狗
```

**要点**:放 4K 进来的唯一依据是 `est=8844K`,而 `sustained=6679K` 当场就说明供给不够——本该由
「×1.1 顶档 sustained 闸(且**不试探**)」拦下,但该闸因 `isTopTier` 取组内第 0 档(会话 primary)
+ `i == 0`(也指 primary)双重写错而**从未开过一枪**。

**修法(P11-194,两处判据 + 一条取证日志)**:见 §39.2-(3)。复活的两条防线:×1.1 顶档闸(gated 与
试探两路都挡)、起播 stall 后 180s 禁爬顶档(P11-173/178,同一 `isTopTier` 的另一个消费者)。

**副作用(已知且接受)**:VP9 4K(21.1M)要求 `sustained ≥ 23.2M`,AV01 4K(9.1M)要求 ≥10.0M ⇒
这台电视上「4K 自动档」会明显更难上,但实测数据支持这个保守(26.4 秒一笔 25MB 的供给撑不住 9.1M 的 4K)。
手动选 4K 不受影响(手切走 resolver 锁单轨,不经 ABR)。

**仍然开放的洞(不在本轮)**:降档换轨时 `cleanup dropped formats` 丢掉旧轨缓冲 ⇒ 新档首个段落地前
>8s 就吃看门狗(本次最后一步)。它的入口正是「4K 进去了」;顶档闸修好后剩余换档都发生在 ≤1440p
(响应 3~11MB / 2~6s,小于阈值),先观察。若仍在**非顶档**换档处 stall,再按「刚换档 N 秒内给 stall
判死加宽限」(与既有「视频冻结 12s 让过解码器重建」同一套思路)单独开一条,**不去动带宽闸**
(理由见 §39.2-(2))。

**验收 / 否证线**:日志出现 `top-tier gate refused (P11-194) … sustained=…K < 需要=…K` 与
`top-tier startup-stall cooldown: skip itag…(2160p)`(后者此前从未出现过);不再出现「试升 2160p → 饿死」。
否证:①`sustained` 明明 ≥ 门槛(4K 稳跑过)却仍爬不上去 ⇒ 复核 sustained 口径是否被「满缓冲停拉期」
拖低;②若想要自动 4K,下调 `TOP_TIER_SUSTAINED_PERMILLE`(1100 → 如 950)或按族分档。

---

## §39.7 P11-195:换组判据②没有「天花板守卫」⇒ 画面上限被砍到 1080p(2026-10-05 真机)

**现象**(`logs_live_20261005_104903.log`,dev.r2129 = P11-192/193/194 都在):用户报「一直 1080p,
手动切 1440p 没问题」。日志坐实:10:23:05 起**连续 23 分钟**渲染尺寸停在 1920x1080,而同一时段

- `bufS` 中位数 **29s**、最高 **53s**(缓冲充足,不是 P11-193 地板挡住);
- `bw` 27~43M、`cap` 27~43M(带宽充足);
- 10:46 用户换到下一个视频、手动选 1440p 后立刻正常(单轨锁 `up=null down=null`,`meas=12871K`)。

**根因(这是 P11-192 自己捅的)**:

```
10:22:05  codec group switch: vp9 → avc (reason=family starved x2 in 10min -> cheaper same-height tier,
          vp9 back-off 180s, avc candidates=7, cur=480p@493567)
```

判据② 是「同一档位换个更省的族」(原型:2160p 的 VP9@22.1M → AV01@12.4M),但「更省」在**任何高度**
都成立 —— 这次是在 **480p** 上触发(两个族只差 ~2%),而 **AVC 是唯一没有 1440p/2160p 的族**。
换过去之后,P11-192 的「同族优先」比较器只认 AVC 档 ⇒ 1440p 的候选(VP9 308 / AV01 400)全被判为
异族而**选不上**(比较器第一关键字 `inActiveFamily` 把它们压在下限)⇒ 上限被硬砍到 1080p。
§39.2 里我写「刻意不做『换到天花板更低的族』」时**只把它实现在判据①上**(`pickFamilyAnyHeight` 取
天花板最高者),判据② 漏了。

**修法(P11-195)**:判据② 加**天花板守卫** —— 目标族天花板 < 当前族天花板 ⇒ 不换(宁可在族内升降档);
并补一次性取证日志 `codec group switch held (ceiling guard, P11-195): … avc=1080p …—— 换过去会砍掉
画面上限,不换`(否则「为什么钉在 1080p」在日志里又是一段安静),换组成功的日志也带上
`(ceiling 2160p → 2160p)` 便于核对。

**冲突核对**:与判据①同向(那条本来就取天花板最高者);原型 4K 场景不受影响(VP9/AV01 天花板同为 2160p);
与 P11-193 地板、P11-194 顶档闸互不重叠。

**残留观察(未做,留待决定)**:判据② 只要求「更省」,不要求「**明显**更省」——480p 上差 2% 也会换一次
族(白换一次解码器,虽不再砍上限)。若要收紧,加一条比例门槛(如候选 ≤ 当前档 ×0.85)即可;
真机原型场景 12451/22112 = 56%,远低于该门槛。

**验收 / 否证**:日志不再出现 `vp9 → avc` 这类**换到天花板更低族**的 switch;若判据② 本可换而被挡,
应见 `codec group switch held (ceiling guard, P11-195)`;画面上限不应再被族切换砍掉(手动选档不受影响)。
否证:若某视频的 1440p 只存在于非锚点族(锚点族天花板 < 梯子天花板)⇒ 会被同族优先钉住,需另开一条
「锚点族天花板不足时改锚」。当前锚点取「全组顶档那一档的族」,天花板天然等于梯子最高档,故暂不触发。

---

### §39.8 P11-197:2026-10-05 真机「2160 卡顿不降档」复盘 —— 结论:**不是 ABR 判据的锅,是请求节奏**

> 触发:用户报「看下日志为什么在 2160 起播,多次卡顿不降档」。日志 `logs_live_20261005_193932.log`
> (dev.r2135,BRAVIA AE2 4K,视频 `xqSyhtQIsKQ`,1061s)。本轮**只做判据链复核 + 补证据,未改行为**
> (改判据前先把链理一遍的规矩)。

#### §39.8.1 事实纠正:日志里没有「2160 起播」

- 6 个 SABR 会话**全部 720p 起播**:`startup lock 720p[served]: 480p → 720p` +
  `SABR PlaybackInfo … sessionVideo=itag136(720p)`。
- 看起来像「2160 起播」的是**冷启动梯子**:19:06:23 起播 720p → 19:06:37 1080p → 19:06:44 1440p
  → 19:06:51 `upshift reseed → 23134103(itag401)` → 19:06:59 `sel=0 2160p`,**43 秒**;画面 19:07:16
  变 3840x2160。
- 唯一「开播即非 720p」的通路是**手动选档**:`preferredQualityId != null` 时只建选中 itag 单轨
  ([YoutubePlaybackResolver.kt:3076](app/src/main/java/com/kirin/mt/core/youtube/YoutubePlaybackResolver.kt#L3076);
  日志 19:10:42 那场 `selected=itag308(1440p) videoTracks=1(all=24)`)⇒ ABR 只有一档、**物理上无法
  降档**,是刻意设计。若在手动选 2160p 的场景看到卡顿,原因就是这条。

#### §39.8.2 判据链复核(§39.1 / §39.3 那张表逐条对今天的状态)

| 关卡 | 今天实际 |
|---|---|
| #5 `canUpgrade` 冷启动豁免 | 起播首爬走豁免 ⇒ 梯子顺利爬到 4K(设计如此) |
| #11 `climbBufferFloorUs`(P11-193) | **正常工作**:19:09:04 拦下一次(`itag401(2160p) bufS=16s < floor=27s`),19:09:16 缓冲到线后放行 |
| #8 `topTierGateFail`(P11-194) | 19:09:16 **未拦** ⇒ 判定 `sustained ≥ 声明×1.1`(当时 `sus≈33M`)—— 闸成立,但证据被"停顿"抬高(§39.8.4-(2)) |
| B 带宽闸 `suppress`(P11-168/177) | **连开四枪**:19:06:59 / 19:07:16 / 19:07:22 / 19:07:27(`est 51~60M ≥ 26.6M`、`meas 28.2~31.9M ≥ 23.1M`)⇒ 水位急救被压住 |
| A 水位急救降档 | 全程只在 19:10:10 开了一枪(2160p→1440p):那一刻 `meas` 掉到 25.2M < 26.6M |
| 看门狗 | 19:07:31 `stall detected @pos=119586ms`(位置冻结 8s)→ auto-retry → 整场重载 |
| `stall-reached cooldown` | 19:07:31 记 `2160p excluded 90s` → 19:09:01 到期 → **19:09:22 又爬回 2160p** |

#### §39.8.3 病灶:请求节奏,不是降档判据

时间线(19:06:59–19:07:31,全部同一场会话):

```
19:06:59.379  fetch rn=9 itag=401 seg=8  bw=51125248b bufferedRanges=2
19:07:06.015  fetch rn=9 REAL 61447003B 6615ms → 74Mbps        ← 到手 61MB(≈21s 的 4K 媒体)
19:07:10.900  player state=BUFFERING                            ← 缓冲开始漏
19:07:16.574  chunk completed: media itag=401 bytes=19798305    ← 只交出 19.8MB
19:07:22.025  chunk completed: media itag=401 bytes=13326909    ← 再 13.3MB;ABR bufS=4.6s
19:07:23.033  fetch rn=10 itag=140 seg=12 … starving-fast-fail: bufAhead=4638ms ≤ 10000ms
                                                                ← 下一笔请求**到这时才发**,而且订的是 audio
19:07:27.558  first media chunk: trackNumber=2 itag=401 segmentNum=24   ← 4K 那一段这时才被要
19:07:30.899  fetch rn=10 REAL 73537217B 7860ms → 74Mbps        ← 往返 7.9s,数据到手晚 0.9 秒
19:07:31.809  stall detected, auto-retry #1 @pos=119586ms → 整场重载
```

**读法**:带宽与供给都在(单笔 61.4MB/6.6s、73.5MB/7.9s = 74Mbps,降档换轨还要再花一次
INIT+段往返,这次降档确实救不了)。缺的是**读前量**:上一笔响应交付完(19:07:06)到发出下一笔请求
(19:07:23/27)之间隔了 **17~21 秒**,这段空档正好把前方缓冲从 11.6s 耗尽到 0,而请求的 **7.9s 往返
直接踩在缓冲归零上** ⇒ 8s 看门狗开枪。**ABR 判据无从修复这一条**(它只决定播哪一档,不决定何时发请求)。

#### §39.8.4 顺带查实的三条独立问题(列入待办,本轮不改)

**(1) `meas` 这条腿是橡皮图章 —— 口径不是吞吐。**
[SabrMediaFetcher.getMeasuredBitrateBps](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrMediaFetcher.kt#L553)
= `bytes × 8000 / (segs × 名义段长)` = **平均每段字节 ÷ 段名义时长 = 已交付媒体的码率**,与"多久送达"无关。
今天日志里它**恒等于声明码率的 ~1.2 倍**(2563/2158=1.19、28214/23134=1.22、12688/10286=1.23、
31934/23134=1.38)⇒ `measCoversTier` 只要攒够 ≥3 段就近乎恒真。真实吞吐应是「字节 ÷ 挂钟耗时」。

**(2) 顶档 sustained 闸的证据会被"停顿"抬高。**
`getSustainedBitrateEstimate` 会把 gap 中「需求空闲」部分(runway 滑行量以内)从分母扣掉 —— 本意是
满缓冲停闸不误杀。但今天 19:07:06→19:07:23 那 17s 恰恰是"有缓冲却不请求"(§39.8.3),被当成需求空闲
扣掉 ⇒ `sus` 仍报 33M ⇒ 顶档闸放行第二次爬 4K。**规则没错,错在它的前提被请求节奏缺陷破坏**。

**(3) stall 冷却与「重载+爬梯」赛跑。**
90s 从 **stall 时刻**起算,而实测重载 24s + 爬梯 81s ≈ **105s** ⇒ 冷却一到期就爬回同一堵墙
(19:09:01 到期、19:09:16 reseed、19:09:22 选中 2160p)。P11-188 的连击递增(90→180→300)最终能收口,
但用户先挨 2~3 轮卡顿。

#### §39.8.5 本轮做了什么 / 下一步(按证据强度排序)

- **本轮(纯诊断)**:请求行补 `sincePrevRespMs`(距上一笔响应完成多久)与 `bufAheadMs`(发请求那一刻的
  前方缓冲)—— 这两个数直接量化"读前量",是 §39.8.3 那条假设的验收/否证凭据。
- **候选修法(改前先在本节写口径)**:
  1. **请求读前量**(主):在缓冲降到阈值前就发下一笔 —— 阈值要等新日志的 `sincePrevRespMs`/`bufAheadMs`
     分布来定(先看数,不猜)。
  2. 顶档闸换不被"停顿"抬高的口径;或对 ≥1440p 目标把缓冲**地板按码率比放大**(27s@1440p(10.3M) 的
     runway 折成 4K(23.1M) 只剩 ~12s,这才是"能不能扛住新档"的实际余量)。
  3. stall 冷却从**重载后的重启**起算(而非 stall 时刻),让 90s 真正覆盖"重启+爬梯"。
- **否证线**:若新日志显示 `sincePrevRespMs` 都很小(如 <2s)且 `bufAheadMs` 健康(≥15s)却仍在 0 处 stall
  ⇒ 读前量假设不成立,转向 fetcher 的**交付/交接侧**(chunk hand-off 节奏:61MB 到手却分三笔在
  19:07:16/22/27 才交给播放器)。

### §39.9 P11-197 诊断落地即实锤:读前量确实不足 —— 续拉门槛 MinBufferMs=10s < SABR 往返 7.5~12s

新日志 `logs_live_20261005_203023.log`(dev.r2136,含 P11-197 的 `sincePrevRespMs`/`bufAheadMs`)一场
`p3fYRhADLRI`,20:28:27 起播 → 20:28:45 冷启动梯子爬到 itag315(2160p VP9 26.3M)→ 20:29:53 stall 重载。

**铁证:每次发请求都恰好踩在「前方缓冲 ≈ 10s」上**(请求行新字段):

```
20:21:09 fetch rn=12 itag=137  sincePrevRespMs=431    bufAheadMs=37915
20:21:56 fetch rn=13 itag=137  sincePrevRespMs=44180  bufAheadMs=9994    ← 空档 44s,到 10s 才续拉
20:22:00 fetch rn=15 itag=137  sincePrevRespMs=345    bufAheadMs=44376
20:23:39 fetch rn=18 itag=137  sincePrevRespMs=44875  bufAheadMs=9992    ← 又是 44s / 10s
20:29:39 fetch rn=7  itag=315  sincePrevRespMs=37295  bufAheadMs=5922    ← 4K:空档 37s,只省 5.9s 就拉
20:29:51 fetch rn=7 exception: timeout (fail=12010ms)                    ← 12s 上限切断,数据没到
20:29:53 stall detected → 整场重载
```

**机制**(media3 1.10 `DefaultLoadControl`,我们用 [createTvPlaybackLoadControl](app/src/main/java/com/kirin/mt/core/player/TvPlaybackLoadControl.kt)
配 `setBufferDurationsMs(MinBufferMs=10s, maxBufferMs=设置值(默认 50s), …)`):
`shouldContinueLoading` 的语义是「**buffered < minBufferUs 才继续拉**;buffered ≥ maxBufferUs 就停」——
所以一次响应到手(缓冲 25~50s)后 loader **停止取段**,一直等到缓冲掉到 **10s** 才回来要下一段。
10s 是 alpha.58 为「请求节奏与墙钟同步(paced)」刻意调小的;但 SABR 单笔往返实测 **7.5~12s**
(70MB/7.5s、另一场 12s 超时),**10s 的余量结构性不够** ⇒ 请求发出时缓冲已所剩无几,往返一抖就归零 ⇒
stall → 重载。itag137(4.4M)那几笔之所以没死,只是因为它掉 10s 的绝对耗时更长、往返更短。

**结论**:§39.8.3 记的「读前量不足」由疑似变成实锤;**降档判据与本病无关**(P11-168/177 那四枪
suppress 只是没帮上忙,不是病因)。

**候选修法**(待用户拍板;都有取舍,故先记录口径再改):
1. **按往返时长的动态续拉门槛**(推荐):给 SABR 走一层薄 LoadControl 包装,`shouldContinueLoading` 的
   续拉门槛改成 `max(10s, 最近一次本档 SABR 往返 × 1.5 + 3s)`(实测 7.5s ⇒ ~14s;12s ⇒ ~21s),
   其余照走 media3 默认。取舍:4K 档会多驻留 40~80MB(alpha.11 记过 50s×26Mbps≈162MB 的 GC/黑屏风险,
   已有 largeHeap + 单流分段缓解),要盯内存。
2. **固定抬高 MinBufferMs**(如 20~25s):一行改动,但所有内容源(含 B 站)一起变,且失去 alpha.58 的
   paced 意图;4K 内存代价同上。
3. **降单笔响应体量**(把上报的 bufferedRanges 收得更紧,让服务端少推):往返随之变短 ⇒ 10s 够用;
   但会改动 P11-111 已闭环的那条链,风险最高。

#### §39.9.1 本轮实现(方案 A:按往返时长的动态续拉门槛)

- [SabrAbrMemory](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrAbrMemory.kt):新增往返样本
  `noteSabrResponseMs(elapsedMs)` + 门槛 `readAheadMinBufferUs()` = `max(10s, 最近往返×1.5+3s)`,
  封顶 **25s**、样本保鲜 **15 分钟**;无 SABR 活动 ⇒ 返回 0(完全退回 media3 原生,纯 B 站/本地/离线不受影响)。
- 新增 [SabrReadAheadLoadControl](app/src/main/java/com/kirin/mt/core/player/SabrReadAheadLoadControl.kt):
  包装 `DefaultLoadControl`,**只**拦 `shouldContinueLoading`(`bufferedDurationUs < 门槛 ⇒ 继续取段`),
  起播门槛/分配器/停止取段等全部原样委托 —— 不碰任何 ABR 档位判据。
- [createTvPlaybackLoadControl](app/src/main/java/com/kirin/mt/core/player/TvPlaybackLoadControl.kt) 增
  `readAheadMinBufferUs` 参数;TV/移动端播放器传 `{ SabrAbrMemory.readAheadMinBufferUs() }`
  (core.player 不反向依赖 sabr 包,故用 provider 注入;离线播放器不传 = 原生行为)。
- `SabrMediaFetcher` 在 **REAL**(成功)与 **异常/超时**两处喂样本 —— 超时按最坏情况(≈调用上限)记,门槛宁大勿小。

**验收**(真机):①日志出现 `YtSabrReadAhead: read-ahead threshold = Ns (last SABR round trip Mms …)`;
②此后请求行的 `bufAheadMs` 应 ≥ 该门槛(不再恒为 `9992/9994` 这一类"恰好 10s");③4K 档不再出现
「请求发出时缓冲 <10s → 往返 7.5~12s → 归零 stall → 整场重载」。

**否证**:①门槛抬到 25s 仍 stall ⇒ 往返不是唯一缺口,回到交付/交接侧(§39.8.3 否证线);
②4K 多驻留 40~80MB 若引发内存告警/GC 卡顿(alpha.11 前科)⇒ 降门槛上限或与 maxBuffer 设置联动。

---

## §39.10 P11-199:2026-10-05 真机「一直 480p」复盘 —— **声明码率虚高 ~3×,720p 明明喂得动却被判买不起**

> 触发:用户报「看下 log,一直 480」。日志 `logs_live_20261005_213214.log`(dev.r2137,SONY BRAVIA 4K AE2,
> `6Tx9e1D-5Oc` 20 分钟)。本轮**纯判读,未改行为**。

### §39.10.1 现象

20 分钟内 8 个 SABR 会话,**渲染分辨率绝大多数时间停在 854x480**(其间 360p↔480p 反复,末尾一度掉到 240p);
`video size: 1280x720` 全场只出现两次、每次仅数秒:

```
21:16:06 video size: 1280x720 → 21:16:12 video size: 854x480   (6s)
21:21:39 video size: 1280x720 → 21:21:53 video size: 640x360   (14s)
```

每次爬到 720p 都在数秒内被撤:

```
21:16:05 buffer-critical downgrade: bufS=0s itag302/720p@5965652 → 480p@1853490(P11-178)
21:20:17 buffer-critical downgrade: bufS=0s itag302/720p@5965652 → 480p@1853490(P11-178)
21:21:31 buffer-critical downgrade: bufS=0s itag302/720p@5965652 → 480p@1853490(P11-178)
21:21:44 downgrade 720p → 480p: est=3269K sus=6563K bufS=9s
21:29:09 buffer-critical downgrade: bufS=0s itag0:302/720p@8243818 → 480p@1834466(P11-178)
21:29:24 buffer-critical downgrade: bufS=5s itag0:302/720p@8243818 → 480p@1834466(P11-178)
21:31:35 downgrade 720p → 480p: est=3227K … meas=2729K … reason=trial-fail   ← 见 §39.10.2
```

### §39.10.2 主因:降档/试探判据拿**声明码率**当真,而声明码率虚高约 3 倍

`itag302`(VP9 1280x720@60)本场声明 **8243818 bps**(21:29 / 21:31 两个会话;21:15/21:20 两会话为
5965652;21:14 会话更是 2115288 —— **同一视频同一 itag 的声明值会在会话间跳 4 倍**)。ABR 的升降档判据
`required = f.bitrate` 用的就是这个声明值。

而**实际交付码率**(app 自己算的 `meas` 字段 = MEDIA_END bytes ÷ 段数÷名义段长)只有 **2.6~2.8 Mbps**:

```
21:29:24 sel=3 bitrate=8243818 bw=3262K sus=4100K meas=2772K
21:31:25 sel=3 bitrate=8243818 bw=4537K sus=-1     cap=8018K meas=2677K
21:31:35 sel=3 bitrate=8243818 bw=3227K sus=-1     cap=7937K meas=2729K   ← meas < bw,这档喂得动
```

逐段字节数也吻合(`itag=302 endSegNum=225 duration=1200000ms` ⇒ 5.33s/段):

```
seq=27 1841301B → 2.76M   seq=28 1166286B → 1.75M   seq=29 1135251B → 1.70M
seq=1  3246935B → 4.87M   seq=2  1983460B → 2.98M
```

即 **720p VP9 的真需求 ≈2.7 Mbps,而本场活跃 est 长期在 3.2~4.9 Mbps** —— 这条管子**喂得动 720p**。
但因为判据比的是 `est` vs **声明 8.24M**,结论永远是「买不起」:21:31:17 靠 `cap=8018K` 过闸试升 302
(`trial upshift (buffer-full probe): bufS=42s → itag302(720p) declared=8243818 est=4486K`),18 秒后
21:31:35 就 `downgrade 720p → 480p: est=3227K … meas=2729K reason=trial-fail` —— **同一行里 `meas` 已经
写明这档只要 2.7M,判据却只看声明值把它打回 480p**,随后 `720p excluded 90s`。

`meas` 通道早就有(`getMeasuredBitrateBps` / `measCoversTier`),但只挂在 P11-168/177 的
**suppress 闸**上(而那道闸还要求 `estHasMargin` 先成立 —— `est 3227K < 8243818×0.85` 故当场失效);
**降档与 trial-fail 这条主路径从不读 `meas`**。

### §39.10.3 帮凶:编码组锚定在 VP9 ⇒ 更省的同高度档够不着

本场会话只有 AVC + VP9 两族(无 AV01)。同高度两族的声明码率:

| 高度 | VP9(锚定族) | AVC |
|---|---|---|
| 480p | `244` 1834466 | `135` 1186074 |
| 720p | `302` 8243818 | `298` 3509144 |
| 1080p | `303` 15406188 | `299` 6002173 |
| 1440p | `308` 16260822 | — |
| 2160p | `315` 31366469 | — |

锚定族取「全组顶档那一档的族」⇒ VP9(天花板 2160p)。于是:①P11-192 的「同族优先」比较器在同一高度
上偏向 VP9 档 ⇒ 从 480p 往上,候选是 `302`(声明 8.24M)而不是 `298`(声明 3.5M);②P11-195 的
**天花板守卫**又把「换到 AVC 族」这条唯一能拿到便宜 720p 的路封死 —— 本场实锤两次:

```
21:21:50 codec group switch held (ceiling guard, P11-195): vp9 ceiling=2160p,
         更省的同高度候选族=[avc](天花板 avc=1080p)—— 换过去会砍掉画面上限,不换
21:29:26 (同上)
```

两边叠加后,梯子在 480p 与 720p 之间**只剩 VP9 的 1.83M → 8.24M 这一跳**,而链路恰好落在中间的空洞里。
(P11-195 §39.7 修的是「切到 AVC 之后 1440p 选不上」,本次是它的镜像面:**钉在 VP9 就拿不到便宜的 720p**。)

### §39.10.4 附带缺陷:单笔超时吃掉 20s 窗口 60% ⇒ 33s 缓冲仍两连降

```
21:31:47 fetch rn=21 exception: timeout (fail=11976ms bwNow=-1 silence-hang itag=244 recorded)
21:31:51 fetch rn=22 REAL 1253830B 4385ms → 2Mbps est=613K
21:31:51 sel=6 bitrate=1834466 bufS=33.6 … bw=613K cap=6601K
21:31:51 buffer-critical downgrade: bufS=33s itag0:244/480p@1834466 → 360p@1099340 silenceHang=true
21:31:52 downgrade 360p → 240p: est=613K sus=-1 bufS=32s
```

`est=613K` 可逐字节复算:`REAL_BW_WINDOW_MS=20_000` 的窗口里只剩两笔样本 —— 失败笔 0B/11976ms +
成功笔 1253830B/4385ms ⇒ `1253830×8000/16361 = 613,0xx bps`。**一笔读超时(8s 静默超时触发、计满
11976ms)就吃掉 20s 窗口的 73%**,把 est 从 3227K 砸到 613K(5.3 倍),于是 `silenceHang=true` 又让
P11-168/177 的 suppress 闸失效 ⇒ `bufS=33s`(远未饥饿)仍两连降到 240p,并给 480p/360p 各锁 90s。

### §39.10.5 候选修法(未实施,待拍板)

1. **降档主路径改读 `meas`(推荐,直击 §39.10.2)**:`required` 对**已交付过 ≥`MEASURED_MIN_SEGS` 段**的
   档改用 `min(declared, meas × 余量)`(或 `meas` 有证据时直接以它为准)。本场 `meas=2729K < est=3227K`,
   改完 720p 不会被 trial-fail 打回。风险:虚高只出现在 VP9 高档(§39.8.5-(a) 记过另一场 `meas ≈ declared×1.2`
   的反例)⇒ 需按 itag 攒样本再采信,且**升档仍保守**(升错了代价是卡顿,降错了代价是画面白降)。
2. **给 P11-195 天花板守卫加「买不起」例外**:当前族**下一高度档声明 > est×k**、而低天花板族在同高度有
   **est 买得起**的档时,放行换族(宁要 720p AVC 也不要 480p VP9)。需同时决定换族后是否允许「回切」。
3. **声明的会话间漂移本身要记账**:同一 itag 声明 2.1M/5.97M/8.24M 三值说明它不是稳定物理量;升档判据
   若继续依赖它,至少要在本会话内做一次「与 meas 的一致性检查」,不一致就降权。
4. **失败样本别独占窗口(§39.10.4)**:`addRealBwSample(0, elapsed)` 的单笔超时样本按 `min(elapsed, 5s)` 计入,
   或要求同一档连续 ≥2 笔零字节才允许把 est 压到当前档声明以下。

### §39.10.6 验收 / 否证线

- **验收**:①日志出现「降档/trial-fail 判据引用 meas」的痕迹(改法 1)或「ceiling guard 放行(买不起)」
  (改法 2);②`6Tx9e1D-5Oc` 这类「VP9 720p 声明虚高、实测够喂」的视频不再长时间钉在 480p;
  ③单笔超时不再让 `est` 跌破「当前档声明」并触发两连降。
- **否证**:①按 `meas` 降权后仍钉 480p ⇒ 病因不在声明虚高,回到链路本身(本场 link 峰值只 8~11M 突发、
  长期 3~4.5M,可能确实只到 480p);②改法 2 放行换族后 1440p 又选不上(P11-195 回归)⇒ 必须保留「换族后
  仍允许回切到高天花板族」的路径;③失败样本封顶后出现「真断流也不降档」⇒ 封顶值与条数阈值调紧。

---

## §39.11 P11-200 实施轮:档位基准改用「实测交付码率」—— 判据链复核 + 冲突清单(改代码前)

> 依据 §39.10。AGENTS.md 要求「调 ABR 升降档判据前先把整条判据链理一遍、把冲突写进本文档再改代码」,
> 本节即该复核。**改动只动「一档需要多少带宽」这个基准值,不动任何闸的门槛系数、不动豁免与冷却。**

### §39.11.1 病根坐实:声明的来源本身是「VBR 峰值」

```
21:15:49 YtResolver: declared falls back to VBR PEAK (itagItem 缺失,无 averageBitrate): itag=302 720p codec=vp9 peak=5965K
                     … itag=244 480p codec=vp9 peak=1853K / itag=135 480p peak=1301K …(本场共 19 行,含全部 avc 轨)
```

[YoutubePlaybackResolver.newPipeVideoRaw](app/src/main/java/com/kirin/mt/core/youtube/YoutubePlaybackResolver.kt#L2216)
只在 `stream.itagItem != null` 时算得出 `averageBitrate`(= contentLength/approxDurationMs);
缺失时 `averageBitrate=0` ⇒ [buildSabrTrack](app/src/main/java/com/kirin/mt/core/youtube/YoutubePlaybackResolver.kt#L3124)
回落 `bitrate`。**本视频 19 个 itag 全部缺失 ItagItem** ⇒ 全梯子的 declared 都是 VBR 峰值。

于是 2026-08-30「声明口径修正」的前提(**declared = averageBitrate = 真平均**)在本视频**不成立**;
那次修正顺手删掉的 calib 折算(类头 L56-64 记:「①**calib 机制整体取消** —— declared=真实平均后
required=f.bitrate 即实需」)因此留下一个空洞:**当 declared 是峰值时,没有任何机制把它拉回真实需求**。

### §39.11.2 用 declared 当「需要多少」的判据全清单(复核对象)

| # | 位置 | 判据 | 现状口径 | 本场失效方式 |
|---|---|---|---|---|
| 1 | [L1086](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/HeightAwareAdaptiveTrackSelection.kt#L1086) | 主候选循环 `required`(当前档 ×0.85,其余全额) | declared | 720p 判成 8.24M > est(3.2~4.9M)⇒ 降档候选/升档候选同时被压 |
| 2 | [L909-921](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/HeightAwareAdaptiveTrackSelection.kt#L909-L921) | P11-168/177 suppress 闸:`estHasMargin`(est ≥ declared×1.15)与 `measCoversTier`(meas ≥ declared) | declared | `meas ≥ declared` 在峰值声明下**结构性恒 false** ⇒ 闸形同虚设(33s 缓冲照降) |
| 3 | [L1147](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/HeightAwareAdaptiveTrackSelection.kt#L1147) | 顶档 ×1.1 sustained 闸 | declared | same 病:VP9 4K 声明 60.6M/31.4M ⇒ 永不批(本次保守,不单独修) |
| 4 | [L1165](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/HeightAwareAdaptiveTrackSelection.kt#L1165) | trial「超容量 1.5×」 | 经 `required`(=#1) | 随 #1 一起校准 |
| 5 | [L1253](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/HeightAwareAdaptiveTrackSelection.kt#L1253) | 升档重锚锚点 | declared,已由 `cap×1.2` 夹住 | **不动**(P11-153①b 已有夹取) |
| 6 | [L740](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/HeightAwareAdaptiveTrackSelection.kt#L740) | 冷却「提前解除」`est ≥ declared×1.1` | declared | 峰值声明下几乎永不成立 ⇒ 冷却跑满 90s。**刻意不动**(见 §39.11.4) |
| 7 | L1245/1273/1279/307 等 | 日志打印 | declared | **不动**(打印原始声明,便于与校准值对照) |

### §39.11.3 冲突与互相抵消(改之前必须标出来的)

1. **#1 ⟂ #2 同源**:两者都以 declared 为基准,#1 把档判成买不起、#2 又以「meas ≥ declared」否决翻案
   ⇒ 同一份假数据把**降档**和**防降档**两条路同时带偏(方向相反、结论一致:掉档)。
2. **#2 的 `estHasMargin` 已含 ×1.15**,若再在基准里叠余量会与 #3 的 ×1.1、#4 的 ×1.5 重复放大 ⇒
   **校准值本身不再叠任何余量**(实测交付码率已是「真需求」,余量交给各闸自己的系数)。
3. **与 P11-153①b(重锚夹取)不冲突**:那条防的是「锚到垃圾声明值把 est 抬一夜」,方向是**限高**;
   本轮的 `min(declared, meas)` 方向也是**限高**,同向叠加,不抵消。
4. **与 P11-188「未知(-1)不算证据」不冲突**:校准只在 `meas > 0` 时生效,`-1` 全额退回 declared
   ⇒ P11-188 那条腿的语义(证据不足 ⇒ 闸不成立)原样保留。
5. **与 P11-195(天花板守卫)不冲突但相邻**:#1 校准后「VP9 720p 买得起」,则 AVC 720p 那条更省的路
   不再是唯一出路,P11-195 的守卫得以维持原样(§39.10.5 方案 2 本轮**不做**)。
6. **#6 与 #1 的刻意不对称**:#1 判「当下扛不扛得住」(需要放宽,否则钉死);#6 判「要不要给刚判失败的
   档提前翻案」(宁严勿松,放宽会让刚失败的档立刻回爬)。两者用不同基准是**故意**的,写在此处防后人
   顺手统一。

### §39.11.4 本轮改动清单(P11-200)

- 新增 [HeightAwareAdaptiveTrackSelection.tierNeedBps]:**档位实需基准** = `min(declared, meas)`,
  `meas ≤ 0`(段数 < `MEASURED_MIN_SEGS=3`)⇒ 退回 declared(= 完全旧行为)。走既有
  `SabrBandwidthMeter.getMeasuredBitrateBps` 通道(与 #2 的 meas 同源)。
- #1 `required` 基准由 `f.bitrate` 改为 `tierNeedBps(f)`(当前档的 ×0.85 滞回系数不变)。
- #2 `curBitrateForGate` 改为 `tierNeedBps(getFormat(selected))`;`measForGate` 保持读原始 meas
  (它是「证据存在性」判据,不是基准)。
- #3 顶档 ×1.1 闸的基准改为 `tierNeedBps(f)`(系数 1.1 不变)。
- #4 随 #1(经 `required`)。
- 新增一次性取证日志 `tier need calibrated (P11-200): itag… declared=… meas=… → need=…(声明虚高 N.N×)`,
  **每 itag 一次**,否则「判据换基准」在日志里无从验收。
- **不动**:#5 重锚、#6 冷却提前解除、#7 日志、所有闸的系数/豁免/冷却时长。

### §39.11.4.1 改动前的前证:那次 trial 里缓冲**是在涨的**

判 `trial-fail` 撤回 720p 的那一刻(21:31:35),实测交付码率 2729K **低于**链路 est(3227K),
而同段的水位走势直接反证「720p 可持续」:

```
21:31:17 trial upshift → itag302(720p)   bufS=42.7   est=4486K cap=8018K
21:31:25 sel=3(720p)                     bufS=38.9 / 45.8 / 49.2   bw=4537K meas=2677K
21:31:35 sel=3(720p) → downgrade 720p → 480p   bufS=46.7 meas=2729K   ← 缓冲满着被撤回
```

18 秒里水位 33.6s → 49.2s **单调上升**,即「服务端按 2.7Mbps 供 720p、链路给得起」。
判据只看声明 8243818 就把它打回 480p —— 这正是本轮要修的那一枪。

### §39.11.5 验收 / 否证线

- **验收**:①日志出现 `tier need calibrated (P11-200)` 且 `need < declared`(本视频 itag302 应见
  `declared=8243818 meas≈2.7M → need≈2.7M`);②同一视频不再出现「est 3.2~4.9M 却 `downgrade 720p → 480p`
  / `reason=trial-fail`」这种「meas < est 仍判买不起」的降档;③低水位 suppress 闸开始生效
  (`buffer-critical downgrade suppressed … meas=…K` 且 bufS 明明有 30s+)。
- **否证**:①出现「升到 720p 后立刻饥饿降档」的循环 ⇒ 实测交付码率低估了真实需求(服务端按当前档
  pace 供流,meas 是「它愿给多少」而非「这档要多少」)⇒ 退回 `min(declared, meas×1.25)` 或按视频
  维度取 P90;②VP9 4K 顶档闸(#3)校准后开始批进 4K 又饿死 ⇒ #3 单独退回 declared 基准。

---

## §39.12 P11-203:2026-10-06 真机「4K 连续三轮整场重载」复盘 —— **带宽够 ≠ 供得上**,闸缺「交付节奏」那一腿

> 触发:用户「看下日志为什么重载」。日志 `logs_live_20261006_164353.log`(dev.r2146,BRAVIA AE2 4K,
> 视频 `pxnVBckDNXA` 38min,pid 9537)。本轮按规矩**先理判据链再改代码**(AGENTS.md)。

### §39.12.1 事实:4 次重载全是 stall 看门狗,没有一次是 ABR/trial/ExoPlayer 报错

判据:[PlayerScreen.kt](../../app/src/main/java/com/kirin/mt/ui/player/PlayerScreen.kt)
`StallThresholdMs=8_000`(未出首帧 `StartupStallThresholdMs=25_000`)——STATE_BUFFERING +
playWhenReady + **位置连续 8s 不前进** ⇒ `stall detected, auto-retry #1` ⇒ `retryKey++` ⇒ 整场重载。
日志里每次都是同一条链:`stall detected` → `player ENDED @pos=0ms` → `launch step: metadata/playurl`
→ `prepare startPos=<冻结位置>`。

| # | 时刻 | 冻结位置 | 当时档位 | 8s 内没进数据的直接原因 |
|---|---|---|---|---|
| 1 | 16:04:44 | 535805ms | 1440p(`308`) | `fetch rn=42 exception: timeout (fail=18007ms)`;前两笔 17MB 就要 6.6s/8.9s(est 21.7M→17.9M),重试又 `connection closed` ⇒ 音频段始终没到。**之后 resolve 也全线超时**(`att/get failed: timeout` / `NewPipe getInfo failed: timeout` / `postPlayer WEB … Timeout 45000ms`),16:04:44→16:07:31 黑了近 3 分钟才续上 |
| 2 | 16:22:11 | 715451ms | 2160p(`315`) | **误杀**:16:21:47 刚升 4K,16:22:02 用户 seek(209s→715s),seek 后首个 4K 段 39.3MB 往返 **7208ms**,数据 16:22:10.07 到齐,看门狗 16:22:11.76 开枪 —— **差 1.7 秒** |
| 3 | 16:32:10 | 1280217ms | 2160p(25.5M) | 4K 水位一路漏到 **3.5s**,往返 4.6~7.4s,`rn=67`(33MB/7.4s)之后到重载前**没有新请求发出** |
| 4 | 16:43:33 | 1933327ms | 1440p(`308`) | `fetch rn=75 timeout (fail=40002ms)`;重试服务端只回 971B 的 `SABR_REDIRECT`,`getNextSegment: no seg 416 itag 308`(服务端没这个段),再重试即挂死 |

即:**看门狗的枪是结果不是原因**;要修的是「为什么 8s 之内没有字节」。#1/#4 是链路与服务端(不属本轮),
**#2/#3 是 App 侧判据可修的**,两条各不相同:#2 = 阈值选择错(seek 后仍按「已出帧」的 8s 算),
#3 = 带宽闸把 4K 钉住不让降档。

### §39.12.2 「是不是升 4K 失败」——不是升失败,是升上去撑不住

升档本身**成功**:16:31:47 有 `video size: 3840x2160`,ABR 也确实稳在 `sel=0 itag315`。但 4 次里 3 次
死在 4K 上或紧随 4K 升档(#2/#3 明确 2160p,#4 是顶档冷却后回到 1440p)。4K 的问题是**升上去之后水位
被压在 3~16s**:itag315 单段 10~40MB、往返 4.6~7.4s,实测交付 28~30Mbps 对 25.5Mbps 的需求只剩 ~10% 余量。
循环形态(与 §39.6/§39.8 同签名,但触发闸不同):

```
16:21:47  upshift reseed: est baseline → 26666501 (itag315)     ← 升 4K
16:22:11  stall detected @715451ms → 整场重载 + `2160p excluded 90s`
16:25:14  upshift reseed → 25551738 (itag315)                    ← 2.5min 后又爬回 4K
16:31:38  sel=0(2160p) bufS=16.1 est=31681K meas=29903K → suppress
16:31:52  bufS=9.9 → fetch rn=67 往返 7392ms(33MB) → bufS=3.5
16:32:03  buffer-critical downgrade **suppressed** … bufS=3s est=31146K meas=28362K
16:32:10  stall detected @1280217ms → 整场重载
```

### §39.12.3 判据链复核(把 §39.1/§39.3 的表逐条对今天的状态)

| 关卡 | 今天实际 |
|---|---|
| 升 #11 `climbBufferFloorUs`(P11-193) | **在拦**:16:19:20 / 16:23:15 / 16:33:19 都有 `upshift held (buffer floor, P11-193) … bufS=9s < floor=30s` |
| 升 #5/#6/#7/#8(冷启动梯子 + est/sustained 闸) | 爬梯正常,4K 是**合法升上去的**(est 31~35M 确实过闸) |
| 降 A 水位急救 | **每轮都触发**:`bufS=3.5s < TOP_TIER_CRITICAL_BUFFERED_US=20s` ⇒ `bufferCritical` 成立 |
| 降 B 带宽闸(P11-168/177/200) | **连续 suppress**:`bufS=3~16s` 全被 `est 31~35M ≥ 25.5M×1.15`(29.4M)+ `meas 28.3~29.9M ≥ 25.5M` 挡下 ⇒ 4K 在位不动 |
| 降 C est 滞回 | 不成立(est 31~35M > required×0.85) |
| 降 D 升档后 5s 宽限 | 早已过期(升档在 16:31:16,stall 在 16:32:10) |
| 看门狗 | 每轮 8s 位置冻结 → 整场重载;**这是本轮唯一真正落地的「降档」** |
| `stall-reached cooldown` | 90s / 180s(repeat #2),而重载 24s + 爬梯几分钟 ⇒ 冷却到期即爬回同一堵墙 |

### §39.12.4 冲突清单(改之前必须标出来的)

**(1) 闸的第三条腿(`meas`)与 P11-200 校准**同源:今天 `curBitrateForGate = tierNeedBps = min(declared,
meas)` = declared(25551738,因为 meas 28362K > declared),`estHasMargin`(31.1M ≥ 29.4M)与 `measCoversTier`
(28.4M ≥ 25.5M)**同时为真** ⇒ 闸成立。注意这不是 P11-200 引入的:**校准只降权不抬权**,今天 meas 高于
declared,校准前后判据完全一致 ⇒ 病因是闸**少了一条腿**,不是基准错。

**(2) 与 §39.2-(2)「闸不动」的结论 —— 本轮为何仍要动它。**
§39.2-(2) 否掉的是「给闸开一个『刚切轨丢缓冲』的**例外**」(理由:那一刻 meas 已知且达标,降档要再切一次
格式、再丢一次缓冲)。本轮不是开例外,是**收紧闸的前提**:闸的语义是「带宽真撑得住 ⇒ 低水位只可能来自
排空/切轨」,而今天有它**没看的一手证据**——本档自己的请求往返 4.6~7.4s,水位只有 3s ⇒ 下一段结构性来不及,
低水位就是**真饿**,前提被证伪。新增一腿只可能**放宽降档**(永不增加 suppress),方向与 P11-188「未知 = 证据
不足 ⇒ 闸不成立」、与 §39.6 那句「一次切档的卡顿 vs 一次整场重载的 10~22s 黑屏,不对称,值得」一致。

**(3) 与 §39.11.5 否证线②**(「4K 校准后开始批进 4K 又饿死 ⇒ 顶档闸 #3 单独退回 declared」)**不冲突**:
那条说的是**升档侧**该不该放 4K 进来;本轮改的是**降档侧**该不该从 4K 退出去——4K 已经进来了(合法),退不出去才是今天的病。

**(4) 与 §39.6 末段「换档宽限另开一条,不去动带宽闸」**的分工:本轮**两条都做**,但各管各的——
①闸加「交付节奏」腿管**档位**(该不该降),②看门狗加 seek 宽限管**判定阈值**(该不该判死),
互不代偿。换档(非 seek)的 stall 宽限**仍不做**(§39.6 已论证先观察)。

**(5) seek 宽限与 P11-122(首帧宽限)同源不冲突**:P11-122 解决「慢起播把计时器灌满,首帧一到立刻开枪」;
本条解决「seek 后位置**停在目标点不动**,而数据要 5~8s 才到」——同一个看门狗、同一类假阳性、不同触发条件。

**(6) 与降档「一 episode 一枪」(`freezeEpisodeActive`)不冲突**:新腿只决定**能不能开这一枪**,开完依旧一次只降一档。

### §39.12.5 改动清单(P11-203)

1. **按 itag 记「最近一次 SABR 往返耗时」**(`SabrMediaFetcher`):成功记实际下载耗时、失败记计满时长
   (超时=最坏情况);证据保鲜 **90s**(超期视同无样本),与既有 `silenceHangWallMsByItag`(P11-178)同一套
   「fetcher 只记、选择类判」的分工。经 `SabrBandwidthMeter` 既有 provider 通道暴露(`getLastRoundTripMs`)。
2. **带宽闸加第四腿**(`HeightAwareAdaptiveTrackSelection`):`arrivalCoversBuffer = roundTrip ∈ (0, 水位/2]`
   —— 水位必须容得下**至少两次往返**;未知/过期(-1)按「证据不足 ⇒ 闸不成立」(P11-188 同向)。
   新增常量 `ROUND_TRIP_RUNWAY_FACTOR = 2`。**不改**任何既有系数(`×1.15`/`×1.1`/`×1.5`)、豁免、冷却时长。
3. **seek 后的 stall 宽限**(TV `PlayerScreen` + 移动 `MobilePlayerScreen`,`routeSeek` 两条分支都置位):
   新增 `SeekStallGraceMs = 15_000` —— 期内位置冻结改用起播阈值(25s)。依据:4K 单笔往返实测 7.2~7.4s,
   seek 后位置停在目标点不动 ⇒ 8s 判据在数据到手前 1.7s 就开枪。**只覆盖 seek**,不覆盖换档(§39.12.4-(4))。
4. 日志:闸的两行(suppress / downgrade)与 stall 行各补一个字段(`roundTrip=`/`seekGrace=`),否则新判据在日志里无从验收。

### §39.12.6 验收 / 否证线

- **验收**:①日志出现 `… suppressed` 与 `… buffer-critical downgrade` 时都能看到 `roundTrip=`,且 4K 在位
  时 `roundTrip > bufS/2` 的情形**不再**出现 `suppressed`(出现 `buffer-critical downgrade: 2160p → 1440p` 才是对的);
  ②`stall detected` 行出现 `seekGrace=true`,且 seek 后 8~15s 才落地的段不再触发整场重载;
  ③`pxnVBckDNXA` 这类「4K ↔ 重载」循环不再出现。
- **否证**:①降档变密(1080p/1440p 之间横跳)⇒ `ROUND_TRIP_RUNWAY_FACTOR=2` 太严,或往返样本被音频请求
  污染 ⇒ 退回只认视频主流的样本;
  ②seek 宽限期内真挂死(用户看到 15s 无反应才重载)⇒ 宽限值下调到 10s 或与「本档往返 ×2」联动;
  ③4K 从此再也爬不上去(刚升档时新档无往返样本 ⇒ 闸不成立 ⇒ 立刻被降回)⇒ 与既有
  `DOWNGRADE_AFTER_UPGRADE_GRACE_MS=5s` 叠加过紧,升档宽限要抬到 ≥ 一次往返。

---

## §40 P11-219:升降档判据链全列 + 真机「来回跳」复盘(改代码前,用户「升降档为什么不对」)

**起因**:真机 `logs_live_20261009_114649.log`(dev.r2160)里抓到一个完整的来回跳:

```
11:44:05.735  buffer-critical downgrade: bufS=0s  itag247/720p → 480p     ← 起播期水位=0 就降一档
11:44:05.735  downgrade fail cooldown: 720p excluded 90s                  ← 并把 720p 关 90 秒
11:44:52.920  upshift (cold-start ladder): itag248(1080p)
11:45:27.770  downgrade 1080p → 480p: est=1469K  bufS=13s freeze=false     ← 12 秒后又掉，跨过 720p
11:45:36.955  upshift: itag247(720p)
11:45:39.043  upshift: itag248(1080p)                                     ← 再过 2 秒又回 1080p
```

用户体感 = **清晰度来回跳**。以下是把 `HeightAwareAdaptiveTrackSelection.updateSelectedTrack`(:714-1330)
里**所有**允许/否决升档与降档的规则逐条列出(每条都对应一个日志点,便于真机核对)。

### §40.1 判据链(按代码执行顺序)

| # | 规则 | 位置(日志点) | 触发条件 | 作用 |
| --- | --- | --- | --- | --- |
| 0 | 非视频组直通 | `:714` 头 | 组里没有 height>0 的轨 | 交给父类 |
| 1 | **提前解除冷却** | `cooldown cleared early` `:754` | `bufS ≥ EARLY_CLEAR_BUFFERED_US(20s)` 且 `est ≥ 声明×1.1` | 清掉"降档失败冷却" |
| 2 | 塌方守门 | `bufferCollapseArtifact` | 水位读数周期性 reset(own-range-null 家族) | 该轮不算"低水位",`bufferCritical=false` |
| 3 | 冻结 episode | `freeze episode` `:839` | `belowCritical` 且 `freezeEpisodeActive` | 一次饥荒**只降一档**,后续 suppress |
| 4 | **水位急救带宽闸** | `buffer-critical downgrade **suppressed**` `:958` | `est ≥ 需要×1.15` **且** `meas ≥ 需要` **且** `roundTrip ∈ (0, bufS/2]` **且** `!silenceHang` | 撑得住 ⇒ **不开枪**(P11-168/177/188/203 四条腿) |
| 5 | **水位急救降档** | `buffer-critical downgrade` `:1000` | `bufferCritical = !塌方 && belowCritical && !冻结 && (水位不升 \|\| silenceHang) && (trialAbort \|\| 距升档 ≥5s)` | 降到**下一个未被排除**的档 |
| 6 | 顶档冷却 | `top-tier cooldown` `:1023` / `top-tier startup-stall cooldown` `:1115` | 顶档(≥2160)水位急救或起播 stall 后 | 顶档排除 `TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS=180s` |
| 7 | 降档失败冷却 | `downgrade fail cooldown` `:1408` | 某档降档后仍饿(`markDowngradeFromTrial`) | 该档**排除 90s**(`TRIAL_FAIL_COOLDOWN_MS`),跨重载存活 |
| 8 | 编码族天花板守卫 | `codec group switch held` `:560` | 当前族天花板 ≥ 目标族 | 挡"换族"这条拿便宜档的路(P11-195) |
| 9 | **升档缓冲地板** | `upshift held (buffer floor)` `:1164` | `bufS < floor=min(30s, max(15s, 0.8×maxObserved))` | 不开升档(P11-193) |
| 10 | 试探超容 | `trial refused (over-capacity)` `:1215` | 试探档声明 > 当前容量×1.5 | 不开试探 |
| 11 | **常规 est 滞回降档** | `downgrade A → B` `:1261` | `est < 当前档需要 × DOWNSHIFT_MARGIN_PERMILLE(850)/1000` | 降到下一个**未排除**的档 |
| 12 | 满缓冲试探升档 | `trial upshift (buffer-full probe)` `:1286` | 缓冲满 + 试探档不超容 | 升一档试探(失败则 90s 冷却) |
| 13 | 升档 + 重锚 | `upshift reseed` `:1315` / `upshift (cold-start ladder…)` `:1322` | 带宽地板达标 | 升档并把 est 重锚到新档声明值 |
| 14 | 起播锁 | `startup lock` `:316` | 首帧前 | 锁在起始档,首帧后释放(P11-128:锁内部,不换选择集) |

### §40.2 冲突 / 互相抵消(逐条标出)

1. **规则 5(水位急救)没有"起播期"豁免** —— 起播时 `buffered == 0` 是**必然状态**,`belowCriticalUs` 天然成立
   ⇒ 起播必开一枪。真机实证:`bufS=0s itag247/720p → 480p`,**并把 720p 用规则 7 关了 90 秒**。
   ⇒ 后果不是"降一档",而是**中间层消失 90 秒**:此后规则 5/11 都只能挑"下一个未排除的档" ⇒ **跨级跳**
   (`1080p → 480p`),升档也得多爬一级(11:45:36 720p → 11:45:39 1080p)。
2. **规则 11(est 滞回)不看水位** —— 真机 `downgrade 1080p → 480p: est=1469K **bufS=13s**`:
   缓冲很健康,仅凭 est 塌陷就降档。而那条链路的 est 是"一阵 1Mbps(三笔慢样本)、一阵 36Mbps"
   ⇒ **一次塌陷就能砍档位**,10 秒后又靠规则 13 爬回来 = 抖动。
3. **规则 4(带宽闸)只作用于规则 5**,不作用于规则 11 —— P11-168 的立论("带宽撑得住时低水位不是供给不足")
   在 est 路径上没有对应物;两条降档路的守卫**不对称**。
4. **规则 7(90s 冷却)是放大器** —— 它把"一次假降档"变成"90 秒内少一层梯子",而规则 1 的提前解除要求
   `bufS ≥ 20s`(起播/抖动场景里往往不到)。
5. **规则 3(一次饥荒只降一档)与规则 5 的分级挑选互相抵消** —— 前者想"一次只降一档",后者却因为
   冷却档位被排除而**一步跳两档**。两条同时成立时,用户看到的是"跳级"。

### §40.3 候选修法(未实施,待拍板)

- **① 起播期不开水位急救**:加一条"本会话曾有过缓冲"的前置(`maxObservedBufferedUs > 0`,该变量已有),
  即**从没缓冲过 ⇒ 不算低水位** —— 起播该等首段,而不是降档。同时消除规则 7 的假阳性冷却
  (连带消除跨级跳)。**风险**:真·慢启动(服务端慢滴)时少一次自救;但起播的自救本应由
  25s 启动看门狗兜底(与 P11-173 对"饥饿快切"的豁免同源)。
- **② est 滞回加缓冲健康豁免**:规则 11 在 `bufS ≥ DOWNGRADE_BUFFERED_US(8s)` 且 est 只跌了一轮时**再等一轮**
  (滞回),避免"三笔慢样本砍档位"。**风险**:真·带宽塌陷时降档晚 1 个评估周期(评估周期 = 每次 getNextChunk)。
- **③ 冷却档位不参与"下一步降档"挑选?** —— 不建议:它会让"降到哪都饿"时无档可降。
  ① 修好之后 ③ 自然不需要。

**判据(真机)**:起播场次不得再出现 `buffer-critical downgrade: bufS=0s`;
`downgrade … → …` 的 from/to 高度差应为**一档**(不再跨级);同一 session 内 `upshift` 与
`downgrade` 的交替次数下降;用户体感"清晰度不再来回跳"。
**否证**:①起播变慢或起播档偏高一档导致饿 ⇒ 起播期仍需要一次降档,但应**不锁冷却**(退一步:只降档不冷却);
②滞后一轮后出现真饿死 ⇒ 把滞回限定在"bufS ≥ 8s"时才等。

### §40.4 P11-220 实施:修复①(起播期不做水位急救)

**改动**(`HeightAwareAdaptiveTrackSelection.updateSelectedTrack`):

```kotlin
val lowBufferIsEvidence = maxObservedBufferedUs > 0L || silenceHang     // 新增
val bufferCritical = lowBufferIsEvidence && !bufferCollapseArtifact && belowCriticalUs && …
```

- **判据**「本实例是否曾缓冲过」用**已有字段** [maxObservedBufferedUs](:706,满缓冲试探用的"见过的最
  高水位")—— 从没缓冲过(起播期)⇒ 不算低水位,等首段。**零代码新增语义**,只是给既有水位急救加一道前置。
- **silenceHang 例外**:零字节挂死是**独立证据**(fetcher 按 itag 记的墙钟),与水位无关 ⇒ 起播期真挂死
  (20s 零字节)照旧允许降档自救。这与 P11-173 对"饥饿快切"的起播期豁免**同源同向**。
- **一次性日志**:`water-level rescue held (startup, P11-219): bufS=0s 从未缓冲过 ⇒ 等首段(不算低水位)`
  (每实例一次,便于真机核对本判据生效)。
- **时间细节**:`maxObservedBufferedUs` 的更新在 `bufferCritical` **之后** ⇒ 首个"有缓冲"的评估轮仍被挡一次,
  下一轮放行 —— 正好是我们想要的"等一拍"。

**连带效果**:起播期不再开那一枪 ⇒ **不再产生 `downgrade fail cooldown: 720p excluded 90s`** ⇒
中间层不会被关 ⇒ 消除"降档跨级跳"与"升档多爬一级"(§40.2 冲突①的整条后果链)。

**判据(真机)**:起播场次不得再出现 `buffer-critical downgrade: bufS=0s`;应出现
`water-level rescue held (startup, P11-219)`;此后同一 session 内 `downgrade` 的 from→to **高度差为一档**;
`降档 fail cooldown` 不再在起播 1 秒内出现。
**否证**:①起播变慢或起播档偏高一档后饿死 ⇒ 退一步:**仍降档但不锁冷却**(只放开 P11-220 的冷却部分);
②`water-level rescue held` 出现后紧跟 `stall detected` ⇒ 起播期确实需要那一枪,但应改用更早的判据
(例如"首段往返耗时 > 起播档段时长×1.5"这类供给证据),而不是"水位=0"。

### §40.5 P11-221 优化:带宽判据改「按每笔请求记账」(用户口径)

**用户口径(原话提炼)**:每次请求,按**清晰度 + 段数**可以估算这笔请求的**应得流量**;实得达到应得所用的时间才是
**有效时间**;而且**两次请求之间不会产生新流量**(那段空窗不该进带宽分母);**「有请求没有回复」也是很清晰的一类**。

**与现状逐条对照**:

| 用户口径 | 现状 | 差在哪 |
| --- | --- | --- |
| 应得流量(档位码率×段数) | 无此概念;`tierNeedBps` 只做"档位需要多少"的校准 | 缺"这笔该给多少" |
| 实得流量 | `REAL <readBytes>`(P11-217 起已是**实读**) | ✓ 已有 |
| 有效时间 | `elapsed`(到拿够为止) | ✓ 已有 |
| **空窗不进分母** | **`recordFetchGap` 会把"超出缓冲可滑行量的空窗"按 `bytes=0` 注入 est**(alpha.9Z 为"GC 卡死"加的) | ❌ **唯一的注入点**,就是它把 est 拉低 |
| 有请求没回复 | 只在 `SocketTimeoutException` 记 `silenceHang`;"200 但零媒体字节"没单独计 | ❌ 缺一类 |

**注意**:est 的窗口**本来就是 Σ elapsed**(不是墙钟)——`addRealBwSample` 的滚动条件是 `realBwTimeMs > 20s`,
而 `realBwTimeMs` 是样本耗时累加。所以用户模型与现有实现只差**那一笔 gap 注入**,不是整套推翻。

**P11-221 第一步(本轮,单变量:只改"量",门槛一律不动)**

1. **停用 gap 入账**:`recordFetchGap` 里的 `addRealBwSample(0L, countedMs)` 改为**只记日志不入账**
   (常量 `BW_GAP_FEED_EST = false`,一行可回退)。理由:那是"没有在途请求"的时段,按用户口径不产生流量证据;
   P11-197 也记过它的副作用(每次"满缓冲停拉/降档后停拉"都被当成一次低带宽事件)。
   **保留**:`demandIdleMs` 判定、`bw gap ignored`/`bw gap counted` 日志、以及 `sustained` 的 gap 扣减(那是**分母**修正,方向不同、与用户口径一致)。
2. **「有请求没回复」升级成一类独立证据**:新增 `zeroReplyCount` 与一次性日志
   (`zero-reply: 响应只有 XB(无媒体段)` / 失败路径的零字节)——它**不混进 est**,而是独立可数、可对照。
3. **每笔的应得/实得**先用现有量表达,不新造:请求行已带 `bw=/sus=/cap=/meas=`;`tier need calibrated` 已打
   `declared vs meas`(=该档"声明需求 vs 实测交付"),本步不重复造轮子。

**判据(真机)**:①"满缓冲停拉"与"降档后停拉"期间 **est 不再下探**(旧日志里那类 `bw gap counted` 紧跟 est 掉档的
场面应消失);②`zero-reply` 计数与 `no seg`/段未送达的场次对齐(而不是散落在正常场次里);③**门槛未动** ⇒
升降档行为与 alpha.13 逐条对得上(只应看到"est 更稳",不该看到档位选择变化)。

**否证**:①真·带宽塌陷时 est 反而偏高(因为没有在途请求也不计、失败笔又少)⇒ 说明"没有在途请求"的时段
必须按**上一笔的应得**计入(即回退本步或改成"应得/耗时");②`zero-reply` 计数在正常场次里也涨 ⇒ 判据太宽
(例如把"服务端只推了别的档"也算进来)⇒ 收窄到"本档一段都没到"。

**第二步(下一轮,动门槛)**:新量经真机确认更诚实后,把**升档缓冲地板**从"固定 30s"改成
"覆盖两次本档往返"(复用 P11-203 的 `roundTrip` 证据)——那时 9~18s 的缓冲才有资格放行 4K。

#### §40.5.1 真机结果(dev.r2164,`logs_live_20261009_140853.log`)

**健康**:`stall=0`、`error-retry=0`、早停 18 次(流式正常)。

**① est 确实不再被排空期拉低**(本步的核心判据)

```
14:05:15  bufS=15.8  bw=9M   sus=2M   cap=12M
14:05:23  bufS=37.7  bw=16M  sus=12M  cap=13M
14:06:22  bufS=48.5  bw=22M  sus=19M  cap=21M
14:07:08  bufS=12.0  bw=22M  sus=7M   cap=21M     ← 缓冲从 48s 漏到 12s，est 仍 22M
14:07:13  bufS=17.5  bw=22M  sus=40M  cap=21M
```

**直接后果**:`14:07:08.884 buffer-critical downgrade **suppressed**(P11-168/177): bufS=9s est=22220K ≥
当前档 1440p@12633182×1.15` —— **低水位没有再误降档**。旧版这里大概率是一次假降档 + 90s 冷却。

**② 本场的两条 gap 行都是 `ignored`(raw 40.5s/43.3s > 30s ⇒ 用户暂停/后台)**,`bw gap counted` **0 次** ⇒
本轮停用的那笔注入**本场根本没开火**(只在"水位很薄"时才会 counted)。⇒ 判据③成立:**门槛未动、行为未变**,
改动**既没证明也没伤害**;验证它需要一场"薄水位 + 停拉"的场次。

**③ 顺带把「4K 为什么没升」问清楚了(修正 §40.4 的说法)**

```
14:05:15  upshift held (buffer floor): 1080p bufS=9s < floor=30s        ← 普通路径被地板挡
14:05:20  trial upshift (buffer-full probe): bufS=37s ≥ 35s → 1080p    ← 缓冲涨深后「试探」放行
14:05:24  trial upshift: 1440p (bufS=39s)                              ← 又一级
14:05:31  top-tier gate refused (P11-194): itag315(2160p)
          declared=31795K sustained=19812K < 需要=34975K (est=22687K, trial=false)
```

⇒ 4K 这次**不是被地板挡,是被顶档闸挡**,理由是**持续带宽**(60s 实测 19.8Mbps < 31.8×1.1=35Mbps)。
而那条链路的持续带宽确实只有 ~20Mbps,4K60 要 23~32Mbps ⇒ **这次不升 4K 是正确的**。
⇒ 判据链其实是自洽的:地板管普通升档、**试探管"缓冲很深"的场合**、顶档闸管"持续供给够不够"。
先前"4K 结构性升不上去"的说法要收窄为:**在地板与试探阈值(35s)之间,缓冲常驻 9~18s ⇒ 普通路径进不去,
只有缓冲偶然堆到 35s+ 才走试探路**。

**④ 一个新证据:三个量里 `cap` 最稳** —— `cap`(每笔请求瞬时吞吐**中位数**)
12M→13M→17M→19M→21M **单调上升**,而 `sus` 抖到 2M/80M/7M/40M。
⇒ 印证用户口径:**"按每笔请求记账"比 60s 墙钟窗口稳**。下一步可考虑把升档主基准换到 cap 那一路
(或它的按字节加权版),而不是继续给 sus 打补丁。

### §40.6 P11-222 实施:升档缓冲地板改「容得下两次本档往返」

**只动一处**(用户「改吧」):地板从 `min(30s, max(15s, 0.8×maxObserved))` 改成
**`max(15s, 2 × 本候选档往返)`**(`getLastRoundTripMs(itag)`,`ROUND_TRIP_RUNWAY_FACTOR=2`,与 P11-203 在降档闸
的口径同一支)。未知往返(-1)⇒ 退回 15s 基础地板(不再用 maxObserved 抬到 30s 上盖)。

**为什么这么改(证据链)**

- dev.r2164 14:05 实测:普通升档 `upshift held (buffer floor): 1080p bufS=9s < floor=30s` —— 而缓冲**常驻 9~18s**
  ⇒ 普通路结构性进不去 4K,只有偶然堆到 35s+ 才走「试探」;而 floor=30s 的成因是 `maxObserved=44s × 0.8`
  再被 30s 上盖夹住 —— 即**"防高水位档放水"那条反而成了真凶**(P11-193 立论的反面)。
- P11-193 的实质是「升档后新档要现拉 init+段,往返一抖就饿」——**那件事可以直接量化**:"容得下两次往返"。
  4K 往返实测 7~13s ⇒ 地板 14~26s,**9~18s 的缓冲在快链路上就能进**。

**刻意**不动**的一处(原计划的 A 项,放弃)**

原打算把"持续带宽证据不足(-1)"退回 `cap`(每笔瞬时吞吐中位数)。核对后**放弃**,理由:
①**非顶档**的 sustained 闸本来就是 `sus in 0 until required` ⇒ `-1` **不否决**(已容忍证据不足);
②**顶档**的 `sus < 声明×1.1` 对 `-1` 恒拒是 **P11-194 的设计意图**("顶档不试探,实测供给没到位就不进 4K"),
而 `cap` 是**短周期中位数**,拿它顶替 60s 持续闸会放松死盯 4K 的那道防线(alpha.9Z 记的"突发 est 冲高 → 4K 死亡行军");
③dev.r2164 那次 4K 被拒(`sus=19812K < 34975K`)在 **~20Mbps 的链路上是正确判决**(4K60 要 23~32Mbps)。
⇒ 顶档闸保持原样;`cap` 只继续作为 `upgradeEstFloor = max(effective, cap)` 的一腿参与。

**判据(真机)**:①`upshift held` 行变为 `(buffer floor, P11-222)` 且格式为 `floor=… (=max(15s, 2×往返…ms))`,
且**在往返快的场次 floor 应明显低于 30s**(例如 4K 往返 7s ⇒ floor=15s);
②缓冲 9~18s 而持续带宽达标(顶档闸能过)的场次 **4K 应能自动升上去**;
③**持续带宽不够的场次 4K 仍被顶档闸拒**(这是对的,不该变)。
**否证**:①升 4K 后立刻饥饿/重载 ⇒ 两次往返不够(4K 段本身 10~40MB,现拉更久)⇒ 系数从 2 提到 3,或对
`height≥1440` 单独用 `2×往返 + 一个段时长`;
②往返样本被音频请求污染(它更短)⇒ 只认视频主流样本;
③升档变密(1080p/1440p 横跳)⇒ 地板太松,把 15s 基础地板提到 20s。

#### §40.6.1 真机结果(dev.r2165,`logs_live_20261009_142332.log`)—— **地板放宽后 4K 能自动升了**

```
14:20:09.792  water-level rescue held (startup, P11-219)                     ← P11-220 生效
14:20:59.122  upshift held (buffer floor, **P11-222**): 1080p bufS=9s < floor=**15s** (=max(15s, 2×往返未知))
14:20:59.858  upshift: 1080p            ← 1 秒后放行(旧版这里要等 30s)
14:21:01.225  upshift: 1440p
14:21:02.026  top-tier gate refused: 2160p sustained=-1(证据不足) < 需要=19845K  ← 起播早期必然拒一次
14:21:04.649  upshift reseed: est baseline → 18041604 (itag313)              ← **4K 自动升上去(2.6 秒后)**
14:21:11.474  rn=12 itag=313 REAL 15722630B 6822ms ← 4K 首包往返 **6.8 秒**
14:21:11.496  buffer-critical downgrade: bufS=11s 2160p → 1440p roundTrip=6822ms   ← **降档且是对的**
14:21:17.804  cooldown cleared early: 2160p (bufS=21s est=24582K ≥ 18041×1.1)      ← 6 秒后解除,非死锁
…
14:22:23 → 14:23:10  **重载后 4K 稳定播放 47 秒**:sel=0 itag313,bufS 6.6~12.5s,meas=19571~20894K(声明 18041K)
```

**判读**:
1. **地板生效**:floor 由 30s → **15s**(往返未知),升档不再被结构性挡住 —— 1080p/1440p **1~2 秒一级**地爬上去。
2. **4K 能自动升了**(P11-222 的目标):14:21:04 选中 313 并重锚。顶档闸在 14:21:02 先以 `sus=-1(证据不足)`
   拒了一次,但**2.6 秒后就有证据并放行** ⇒ 它只是"晚 2 秒",不是死锁。
3. **随后的降档是正确的**(不是误降):4K 首包往返 **6.8 秒**,而当时 `bufS=11s < 2×6.8=13.6s`
   ⇒ P11-203 的 `arrivalCoversBuffer` 腿不成立 ⇒ 水位急救照常降档;并按设计**只锁顶档**(180s),
   6 秒后就因 `bufS=21s + est 24.5M ≥ 19.8M` **提前解除** ✓。
4. **重载后 4K 稳定 47 秒**(`meas` 19.6~20.9M ≥ 声明 18M,`bufS` 6.6~12.5s)⇒ 这条链路**能撑 4K**,
   只是余量约一成(P11-203 那类抖动风险仍在)。
5. **`zero-reply` 首次显形且与死会话对齐**:
   `14:22:05.924 zero-reply #1 itag=139 实读=942B (200 但只回状态)` 与 `14:22:05.922 首笔 status=3`
   **同毫秒** —— 正是用户要的那类"有请求没有回复";而这些笔**没有混进 est**(同时段 est 仍 18~25M)✓ 判据②成立。
   本次 error-retry 的原因也就是这个:**pot-less 会话生下来就是死的**(首笔 status=3,`sessAgeMs=364`,连 nag 阶段都没有)。

### §40.7 P11-223 实施:①单笔上限 ≤ 缓冲余量 ②判死立即上抛(两项模拟后的落地)

**模拟先行(用真实日志跑出来的数,见 P11-222 那轮的判读)**

| 项 | 目标场次 | 现状 | 改后 | 收益 |
| --- | --- | --- | --- | --- |
| **① 单笔上限** | 09:23 同段吊死(`rn=1/2/3 seg=5`,cap 恒 12s) | 27 秒窗口里**完整重试 1 次**;单笔白等 12s;且 **12s > 8s 看门狗** ⇒ 一笔都没重试完就被整场重载 | 27 秒里**完整重试 9 次**;单笔白等 3s | 机会 **×9**、单笔等待 −9s(**概率性**,服务端不给就是不给) |
| **② 判死立即上抛** | 14:22 / 13:21 / 11:19 | 判死→上抛延迟 **3.05 / 13.96 / 31.87 秒**(中位 ~14s) | ≈0 | **−3~32 秒,每场都吃到(确定)** |

**① 的改动**(`SabrMediaFetcher.fetchStreamData`):基础档不变,再叠加一道
`callCap = min(base, max(3000, bufAhead/2))` —— 即"**至多半个缓冲余量**"(下限 3s,`MinStarvingCallTimeoutMs`)。
真机算例:`bufAhead=6935ms ⇒ cap=3467ms`;`bufAhead=65ms ⇒ cap=3000ms`。日志行尾补 `P11-222 余量一半=<ms>`。
**它买到的是「快失败 + 机会翻倍」,不是"必然修好"** —— 服务端就是不给那一段时重试全挂,那属于"换段/换会话"。

**② 的改动**:
- 新增 [SabrLoadErrorHandlingPolicy](app/src/main/java/com/kirin/mt/core/player/SabrLoadErrorHandlingPolicy.kt):
  `getRetryDelayMsFor` 对 **SABR 终态错误**([SabrTerminalException])返回 `C.TIME_UNSET`(= 不可重试 ⇒
  Loader 立即判致命上抛);其余错误原样交给 `DefaultLoadErrorHandlingPolicy`(**瞬态重试不能动**)。
- **`getMinimumLoadableRetryCount` 保持默认** —— 设 0 会把"瞬态错误也只试一次",而瞬态重试是 SABR 拉流的正常兜底。
- [SabrDataSource](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrDataSource.kt) 包终态错误时**挂上 cause**
  (`IOException("SABR terminal: …", e)`)⇒ policy 能按**类型**识别,不再依赖消息前缀(前缀仍留作兜底)。
- **挂载点修正(CI 首轮红)**:policy 挂 **`SabrMediaSource.Factory.setLoadErrorHandlingPolicy`**
  (`MobilePlayerScreen` / `PlayerScreen` 各一处构造点)—— **不是 `ExoPlayer.Builder`**(它没有这个方法;
  挂错会让整条 builder 链类型推断失败,报出一串 `Unresolved reference 'currentPosition'/'seekTo'` 的级联错误)。
  项目里已有这条通路:`Factory.setLoadErrorHandlingPolicy → SabrMediaSource → createPeriod →
  SabrMediaPeriod(loadErrorHandlingPolicy) → ChunkSampleStream` ✓。挂在这里还有个好处:只作用于 **SABR** 路,
  B 站/IPTV 等其它源保持默认策略不变。

**判据(真机)**:①判死后**立即**(同毫秒级)出现 `playback error, error-retry #N` —— 不再出现"判死 → 等 3~32 秒";
②`starving-fast-fail` 行的 `callCap` 应随 `bufAhead` 缩(6935ms ⇒ **3467ms** 量级),且同一段能连续看到多次
真实重发(而不是一笔都没超时就被看门狗收掉);③瞬态错误(超时/断连)的**重试行为不变**(仍按默认退避)。
**否证**:①终态上抛后 error-retry 立刻又撞同一个死会话(标记/evict 没生效)⇒ 要查 evict 与重载的时序;
②`callCap` 缩到 3s 后**正常慢滴大段(4K 单笔 7~13s)被误切** ⇒ 下限要按档高抬(例如 ≥1440p 用 5s),或只对
"零字节静默"生效;③重试次数上升但**请求风暴**明显(同一秒多笔)⇒ 加退避。

### §40.8 P11-224:**回退 P11-223①**(整调用上限不得随缓冲缩)并把余量逻辑移到「静默」上

**真机证据(dev.r2167,`logs_live_20261009_145028.log`)—— 那一刀是错的方向**(正好命中 §40.7 否证线②):

| 观察 | 数据 |
| --- | --- |
| 超时耗时分布 | **11 笔恰好 3001~3011ms**(= 新加的下限),另 2 笔旧 18s、1 笔 4268ms、1 笔 8559ms |
| 后果 | `SabrDataSource open: … InterruptedIOException: timeout → **evict sid=…**` **15 次** ⇒ 会话被反复扔掉 ⇒ 反复重建 ⇒ `error-retry` |

被 3 秒切断的**不是"挂死",是 4K/1440p 的大段慢传**(本来就 7~13 秒,旧 cap 18s/40s 下**会成功**)
⇒ 切断了本来能成功的传输,**净负**。

**改动**:
1. **回退**:`callCapMs` 恢复固定档(饥饿 8s/12s、≥1440p 40s、其余 18s),不再与 `bufAhead` 挂钩。
2. **余量逻辑改落在「静默」上**:新增 `sabrSilenceTimeoutMsFor() =
   min(SabrSilenceTimeoutMs(8s), max(3s, bufAhead/2))`,仅在需要收紧时克隆 client 设 `readTimeout`
   (`OkHttpClient.newBuilder()` 共享连接池,代价可忽略)。
   - 语义:readTimeout = "**多久没有新字节**"(每收到一字节即重置)⇒ **慢滴有字节在传时不会触发** ⇒
     不会被误切;真挂死(零字节)时按缓冲余量提前切断(缓冲只剩一半就等不起了)。
   - `fetch rn=` 行补 `silence=<ms>ms` 字段便于核对。

**判据(真机)**:①`fetch rn=` 行出现 `silence=…ms`,且薄缓冲场次它是 3000~5000ms、健康场次仍是 8000ms;
②**超时耗时不再聚集在 3 秒**(`fail=` 分布应回到"慢滴不被切"的样子);③`InterruptedIOException: timeout → evict`
的次数明显下降;④真挂死(零字节)仍能被按余量提前切断。
**否证**:①静默收到 3s 后**正常慢滴**也被切(即 readTimeout 被误用成整调用上限)⇒ 说明 OkHttp 的
readTimeout 在这条链路上不是"每字节重置"⇒ 退回 8s 固定值;②`silence` 收到 3s 后没有减少 evict ⇒
病根在"一超时就 evict 会话"这条(应改成"超时不 evict、重试同会话")——那是下一步。

#### §40.8.1 真机结果(dev.r2168,`logs_live_20261009_150632.log`)—— 回退成功,回归消失

| 指标 | 上一版 dev.r2167(错向那版) | 本版 dev.r2168 |
| --- | --- | --- |
| 超时耗时分布 | **11 笔聚集 3001~3011ms**(被 3s 下限误切) | **仅 2 笔 8002ms**(= 零字节静默,正常) |
| `timeout → evict` | **15 次** | **2 次** |
| `stall` / `error-retry` | 1 / 2 | **0 / 0** |
| READY / 早停 | 1 / 11 | 4 / **32** |

**`silence=` 字段生效**:39 笔 `8000ms`(健康,不收紧) + 少数按余量收紧(`7533/7497/7341/6597/6507/6412…ms`)
+ 2 笔到下限 `3000ms`。⇒ 判据①②③全部达成。

**档位行为(两个视频都跑了一遍同样的健康剧本)**:

```
water-level rescue held (startup, P11-219)                 ← 起播期不降档
upshift held (buffer floor, P11-222): 1080p bufS=9s < floor=15s
upshift 1080p → 1440p                                       ← 1~3 秒一级
top-tier gate refused: 313 sus=-1(证据不足)                  ← 起播早期必然拒一次(非死锁)
upshift reseed → itag313                                    ← **4K 自动升上去**
buffer-critical downgrade: bufS=10s 2160p → 1440p roundTrip=92xxms   ← 降得对(往返 > bufS/2)
top-tier cooldown 180s → cooldown cleared early(4 秒后)      ← 提前解除,非死锁
```

第二个视频同样爬到 4K(先被顶档闸按持续带宽 `sus=24324K < 34233K` 拒,之后 `upshift reseed → itag315`)。
**两场都没有出现上一版那种"降完 3 秒又升回"的抖动** —— 这次的回升(4~6 秒后)走的是 `cooldown cleared early`
(bufS 20s + est 26.7M ≥ 声明×1.1),理由充分。

### §40.9 P11-225 实施前的**交叉复核**:改两处(早停余量按档位 + 顶档地板 20s)对既有机制的影响

用户口径:「升 4K 要更厚的垫子,缓冲要延长到 20」+「改之前先确认跟原有机制不影响」。

**改动 A:`streamMargin()` 起播期 0 / ≥1440p 且水位≥15s 时 2 / 其余 1**
**改动 B:顶档(≥2160)升档地板 = `max(20s, 2×往返)`**

**逐条对照(既有机制 → 是否冲突)**

| 既有机制 | 交互 | 判定 |
| --- | --- | --- |
| **饥饿档单笔上限 12s**(`SabrStarvingCallTimeoutMsHigh`) | 4K 3 段 ≈47MB 在 20Mbps 下要 **~19s** ⇒ **必被 12s 切断** —— 即 P11-224 刚回退的那个坑换个形式回来 | ❌ **真冲突 ⇒ 已修**:多搬要求 `bufAhead ≥ HIGH_TIER_FAT_FETCH_MIN_RUNWAY_MS(15s)`,水位薄时退回 2 段(≈31MB/~12s,贴住上限)。逻辑上也更自洽:**"养厚"只在有余力时做** |
| P11-224 静默上限 `min(8s, bufAhead/2)` | 多搬 ⇒ 单笔耗时更长,但**有字节在流** ⇒ `readTimeout` 不触发 | ✅ 无冲突 |
| P11-217/218 流式读 + 拿够就停 | 多搬 = 早停点推后 ⇒ 单笔响应更大;但"边收边解"让更大 ≠ 更慢出画 | ✅ 无冲突(且 §5.11.33 记的"预取被早停截断"反而缓解) |
| P11-130 预取 | 早停只看 `req.formatItag`,多搬为预取档留了更多捎带时间 | ✅ 同向 |
| 带宽计 `recordRealBandwidthSample(bytes, elapsed)` | 样本更大更长;est 按字节加权 ⇒ 比率不变 | ✅ 无冲突 |
| `SabrAbrMemory.noteSabrResponseMs(elapsed)`(读前量门槛 `1.5×往返+3`,封顶 25s) | 多搬 ⇒ elapsed 更长 ⇒ 门槛抬高(4K 3 段往返 ~19s ⇒ 门槛 25s 封顶) | ✅ **同向**(更早续拉 ⇒ 水位更深),但注意门槛封顶 25s ⇒ 4K 的水位会在 ~17~27s 振荡 ⇒ 20s 地板**能过** ✓ 自洽 |
| 试探路(P11-193,阈值 = `max(15s, 0.8×maxObserved)`,本次 ~35s) | `trialUpgrade` **跳过地板**;水位到 27s 仍不够 35s ⇒ 试探不触发,普通路(20s)能过 | ✅ 两条路不打架 |
| `canUpgrade` 滞回(降档后需 `bufS ≥ 30s`) | 与 20s 地板叠加 ⇒ 降档后实际门槛 30s | ✅ 同向(防抖动;P11-222 否证线③的加固) |
| 起播锁 / 冷启动梯子豁免(实例 <30s 且 ≤1080p) | 4K 不在豁免内 | ✅ 不受影响 |
| 峰值内存 | 4K 单笔 2 段 ≈31MB → 3 段 ≈**47MB**(`UmpReader` 需整批入缓冲) | ⚠️ **+50%,可接受但记一笔**(alpha.11 的 162MB 事故是 50s 缓冲所致,此处仍远低于) |
| `selectedVideoHeight` 的喂入 | 仅视频轨喂(`DefaultSabrChunkSource` 视频分支)⇒ 音频请求读到同一值(音频也会多搬,段小可忽略);初值 0 ⇒ 起播期走 `bufAhead ≤ 0` 分支 | ✅ 无冲突 |

**结论**:一处真冲突已修(多搬加水位门);其余逐条无冲突,且多数**同向**(读前量门槛抬高、防抖动加固、预取受益)。
⇒ 两处改动可以落地。

### §40.10 P11-230 实施:TV 高档缓冲上限 20s + 段缓存消费即释(**治 Java 堆,不是带宽**)

**起因(真机 `logs_live_20261010_000859.log`,v3.1.0-alpha.14,BRAVIA AE2,TV)**

```
4K 大段实测 15 笔,平均 60Mbps(单笔 13~39MB / 1.4~6.5s)⇒ 对 4K60 声明 28.6Mbps 余量 2 倍以上
  ⇒ **不是带宽不够**
00:07:25.339  com.kirin.mt: GC … **0% free, 407MB/407MB**, paused **26.156ms, 27.310ms**
00:07:25.953  … **0% free, 423MB/423MB**, paused 27.7ms
00:07:28.535  … **0% free, 448MB/448MB**(顶格)
00:07:25.743  **stall detected** ← 同一秒
```
GC 暂停 26~29ms > 60fps 帧预算 16.7ms ⇒ 渲染被打穿 ⇒ 位置冻结 ⇒ 整场重载(冷却 90→180→300s 递增)。

**为什么吃满**:SABR 的三份媒体数据全在 **Java 堆**(其他播放器在 native ⇒ 所以它们放 4K 没事):

| 层 | 4K 下的量 | 结论 |
| --- | --- | --- |
| 响应缓冲(`UmpReader`/`CompositeBuffer`) | — | ✅ `drop` 会 `removeFirst()` 真释放,无问题 |
| **段缓存 `downloadedSegments`** | 单段 12~16MB;**消费后无释放点**,攒 1~3 段(P11-225 多搬后 2~4 段) | ❌ 24~64MB |
| **media3 样本缓冲(`Allocator`)** | `MaxBufferMs` = 用户设置默认 **50s** ⇒ 50s × 28.6Mbps ≈ **180MB** | ❌ 主因(alpha.11 记过同一前科) |

**改动**:
1. **TV 高档缓冲上限**(`SabrReadAheadLoadControl` 新增 `bufferedCapUs` provider +
   `SabrAbrMemory.heavyTierBufferedCapUs()`):`≥1440p ⇒ 20s`(≈72MB)。在 `shouldContinueLoading` 里
   **上限优先** —— 到顶停拉,漏到 P11-197 门槛(4K 往返 9.2s ⇒ ~17s)以下再续拉(门槛 < 上限,自洽)。
   **移动端刻意不挂**(用户口径:移动端内存够)⇒ 上限只上 TV。
2. **段缓存消费即释**(`SabrMediaFetcher.getNextSegment` 入口):删除**同 itag** 中 `seq < 本次请求段` 的段
   (播放顺序 ⇒ 更早的段不再需要;seek 回退会重拉,代价一次请求)。init 段单独存,不在此列;预取档在别的
   itag 上,不受影响。

**判据(真机,TV)**:①堆峰值不再顶格(448MB→ <300MB)、不再出现 `0% free`;②GC 暂停不再到 26~29ms;
③4K 连续播 ≥1 分钟不 stall;④`fetch rn=` 行里 `bufferedRanges=` 的数量下降(段缓存清了 ⇒ 上报范围变少)。
**否证**:①上限 20s 后出现"停拉-续拉"请求风暴 ⇒ 上限抬到 25s;②段缓存即释后 seek 回退明显变慢 ⇒
改成"保留最近 2 段";③移动端(未挂上限)也出现同样卡顿 ⇒ 主因不在样本缓冲,得另找。

### §40.11 P11-232 实施:早停余量只对「当前选中视频档」生效(治「音频请求赔掉整条会话」)

**起因**:§40.10 之后真机复测(`dev.r2176`,4K)最后仍重载,但**不是内存那条链**,而是:

```
00:34:40.549  fetch rn=4 itag=139 seg=5 playerTimeMs=39938    ← 音频请求(目标段仅 60KB)
00:34:40.555  fetch rn=4 starving-fast-fail: bufAhead=5369ms ≤ 10000ms → callCap=8000ms (base=18000ms)
00:34:40.731  MEDIA_HEADER itag=315 seq=8 contentLen=18446492  ← 同一响应里推来 4K seg 8(18.4MB)
00:34:44.122  MEDIA_END itag=315 seq=8 chunks=564 bytes=18446492
00:34:45.231  MEDIA_END itag=139 seq=5 chunks=2 bytes=60704    ← **音频目标段 4.7s 就齐了**
00:34:48.565  fetch rn=4 exception: timeout (fail=8009ms)
00:34:48.566  SabrDataSource open: seg=5 itag=139 timeout → **evict sid=fkUCJKXK…**  ← 连视频会话一起扔
00:34:48.582  chunk completed: media itag=139 bytes=60704       ← 重试 16ms 从缓存命中
00:34:54.825  stall detected, auto-retry #1 @pos=37263ms buffered=2%
00:34:54.850  player state=ENDED → 整场重载(playurl + BotGuard + 铸 token)
```

**判据链(改前复核)**:`streamNeedSatisfied` 用 `streamMargin()`,而 margin=1 的条件是「请求段 **+ 后继段**」
(§40.9/P11-225)。对**音频**请求,"后继段"= 下一个音频段 —— 这笔 POST 里根本没有 ⇒ 读循环死等;
而**单流串行**下这条流是音频与视频共用的,循环顺手把同一响应里的视频 seg 9(17.4MB)一起读下去
⇒ 撞 8s 饥饿上限 ⇒ 读超时 ⇒ `SabrDataSource` `evict` **整条会话**(active=0),把播放器正要消费的
视频段一并丢掉 ⇒ 视频断流 ⇒ 8s stall 看门狗 ⇒ auto-retry ⇒ ENDED ⇒ 重载。
⇒ **一个音频的"多等一段",把唯一的流押在 17MB 视频段上,最后赔掉整条会话。**

**改动**:`marginFor(req)` —— 余量只对 `req.formatItag == selectedVideoItagNote`(当前选中视频档)生效,
其余格式一律 **0**(请求段到手即停)。`selectedVideoItagNote` 由视频 chunk source 每次 `getNextChunk` 喂
(`HeightAwareAdaptiveTrackSelection.selectedItagNow()`);**未喂到(≤0)时退回原行为**,未知态语义不变。
早停日志同步改用 `marginFor`,免得日志说"请求段+后继段"而实际只等了请求段。
视频侧 P11-225「多搬一段」、P11-217/218 早停、起播期 margin=0 全部不动。

**预期**:音频请求在 ~0.1~1s 内完成(不再等 4.7s、不再撞 8s 上限);`timeout → evict` 归零;
P11-221 的 `bw gap` 不再被音频这笔独占的 13s 空档污染;视频会话不再被音频连累。

**判据(真机)**:①`fetch rn=… itag=139/140` 的耗时 <1.5s 且不再出现 `starving-fast-fail` 触发的 timeout;
②`SabrDataSource … timeout → evict` 次数 0;③4K 连续播 ≥1 分钟无 `stall detected`;④`sel=0 bitrate=-1 bufS=0.0`
(会话重建签名)不再出现。**否证**:①音频缓冲被饿到断音(`AudioTrack` underrun)⇒ 给音频单独留 margin 1 但
**限制等待时间**,而不是无条件 0;②早停让服务端窗口/`bufferedRanges` 上报变窄,导致下一笔请求被服务端跳段
⇒ 说明早停窗口需要按"服务端已推段"而非"到手段"计。

**未做(第二步候选)**:读超时**不再无条件 evict 会话**(本次日志证明"这笔慢"与"会话死"可以分开:
重试 16ms 就从缓存完成)。判据要能区分 `STREAM_PROTECTION_STATUS=3`/session 真失效,风险较大,单独一轮。

### §40.12 P11-234 实施:TV 不多搬(堆上限闸) + 64KB 读块池(治「交接被 GC 拖住」)

**取证**(`logs_live_20261010_005115.log`,dev.r2180,4K60,BRAVIA AE2):先纠正 §40.11 之后的一个误读 ——
4K 大段的「字节到手 → 交给播放器」**不是**恒定 10s,而是**中位 0.4~0.8s、4K 大段长期在 2.5~18s**:

| 构建 | 4K 大段(≥5MB)交接 |
| --- | --- |
| **r2168**(P11-225 多搬之前) | 14.8MB/1.4s、14.2MB/4.5s、14.5MB/5.3s、13.3MB/5.5s … |
| alpha.14(多搬之后) | 19.0MB/**14.6s**、22.1MB/**14.4s**、18.5MB/**22.3s** … |
| r2174 / r2176 / r2180 | 22.0MB/12.6s / 20.4MB/11.3s / 19.6MB/**18.0s**、12.9MB/6.7s … |

⇒ **这是 TV 上的固有成本,不是最近引入的**;但 P11-225 的「≥1440p 一笔多搬一段」把单笔从 ~14MB
提到 26~40MB,GC 窗口更长 ⇒ 尾巴从 5s 级拉到 10~22s 级。**多搬在 720p/1080p 是赚的(1.26MB 装载 0.15s),
在 4K 上净亏。**

**决定性证据(排除法)**:`00:50:24.354` 第二段 12.19MB 已在内存(`MEDIA_END`),`00:50:34.418` 才交给播放器
——**中间 6.2s 一笔请求都没有**(下一笔 `fetch rn=3` 是 34.458 才发的)⇒ 这 6.2s 与网络无关,全是
「把已在内存的段搬进样本队列」;同期日志**全是 GC**(`GC freed 17(212MB) LOS … 477(159MB) LOS`、
`Suspending all threads 6.1→15.7ms`、`WaitForGcToComplete blocked Alloc 40~55ms`)。
且**移动端同一份代码同一段大小是亚秒级** ⇒ 唯一变量是 Java 堆/GC。
另:段的**到达间隔 > 段本身时长**(每段 5.33s,交付间隔 6.2~10.0s ⇒ 每段净亏 1.3~3.3s)
⇒ **加长缓冲无用**(只会更晚抖一次,且更吃内存、GC 更凶);720p/1080p 能攒到 49s 才没这问题。

**改动两条**:
1. **小堆设备不做「多搬」**:`streamMargin()` 的 2 段分支加 `!lowHeapDevice`;
   `lowHeapDevice = !Process.is64Bit() || Runtime.maxMemory() < 256MB`(core 层拿不到 Context,
   用进程位宽+堆上限作判据:32 位进程堆上限 ~448MB,真机 GC 顶格 `448MB/448MB`)。
   非小堆设备行为不变(**移动端不受影响**)。
2. **64KB 读块池**(`ByteChunkPool`,进程级 `@Synchronized`,上限 4MB):读之前借、读满**零拷贝**入队、
   由 `CompositeBuffer.drop()/clear()` 归还。此前每读一块 `readBuf.copyOf(n)`:4K 一段 13.5MB =
   **206 个新建大对象**、每轮两段 ~54MB 全进 LOS。短读(每次响应末尾一次)切出有效部分入队、整块还池。
   **接口零变更**(`obtain(size)` + `append(data, length)` 重载),`UmpReader` 只加两个透传。
   池必须进程级:`UmpReader` 每笔请求新建(三处),实例级池会随请求丢掉。

**判据(真机 TV)**:①4K 大段「字节到手→交付」回到 **<1s** 量级(对照 r2168 的 2.5~5.5s、alpha.14 的 10~22s);
②`GC freed … LOS` 的频次从每 ~250ms 降到秒级,`Suspending all threads` 不再 15ms+;
③`player state=BUFFERING↔READY` 的 ~5s 振荡消失,4K 连续播 ≥1 分钟;
④`fetch rn=N REAL` 的 Mbps 应回到 45~53(此前 34~36 —— 若真涨了,说明连网络读取都被 GC 掐着)。

**否证**:①交接仍慢 ⇒ 说明主因在 `slice()` 那次整段复制或样本队列侧分配,下一步上「按 `contentLen`
一次分配整段、载荷直读」(省掉 206 个中间对象 + 整段复制);②池化后内存反而不降 ⇒ 池上限或归还点有问题;
③小堆闸让 4K 更少预取 ⇒ 水位更难爬到升档门槛(只影响自动升档,手切锁档不受影响)。

### §40.13 P11-235 实施:**平方级分配爆炸** —— `SabrDataSource` 拍平段字节的 fold(4K 真凶)

**取证**(`logs_live_20261010_011322.log`,dev.r2182 —— **P11-234 之后仍卡,交接仍 9~16s**):

| 段 | MEDIA part 块数(`chunks=`) | 旧 fold 每段分配 = S×N/2 |
| --- | --- | --- |
| 4K 18.4MB | **564** | **5.2GB** |
| 4K 23.0MB | **704** | **8.1GB** |
| 720p 0.93MB | 29 | 13MB |

`SabrDataSource.open()` 原来用 `segment.data.fold(ByteArray(0)) { acc, c -> acc + c }` 把 N 个
MEDIA part 拍平成一条连续流 —— **Kotlin 的 `acc + c` 每步都新建一个累计数组**,于是总分配是
**段大小 × 块数 ÷ 2**(平方项)。4K 每 ~5.3s 一段 ⇒ **~1GB/s 的 Java LOS 分配**。

这与 GC 日志**逐项吻合**:每 ~250ms 一次 GC、每次回收 ~200MB、**平均单个对象 13MB**
(正是那些中间累计数组)、`Suspending all threads 19→23.9ms`、`WaitForGcToComplete blocked Alloc 51ms`。
⇒ 「字节已在内存 → 交给播放器」被拖到 **10~18s**,而 720p 同样流程只要 0.15s。

**这同时回答了「原来为什么没有这个问题」**:块数是随段大小线性长的,平方项只在段变大时炸 ——
720p 一段 29 块 ⇒ 13MB/段(2.5MB/s,GC 毫无压力);4K 一段 564~704 块 ⇒ 1GB/s。
移动端堆大、GC 快,同一份代码吸收得下,所以只有 TV 上表现为"连续卡顿"。
P11-234 的 64KB 读块池没打到点上也由此解释:读块(64KB)不是大头,**累计数组**才是。

**改动**:线性拍平 —— 一次 `ByteArray(total)` + `System.arraycopy` 逐块拷入:
**5.2GB → 18.4MB/段(约 280×)**。`segment.data.size == 1` 时仍零拷贝直取(P11-234 之前就有的路径,
720p/init 段走这条)。

**判据(真机 TV)**:①`MEDIA_END → chunk completed` 从 9~16s 回到 **<1s**;
②GC 从每 ~250ms 降到秒级、`Suspending all threads` 不再 20ms+;③`BUFFERING↔READY` 的 5s 振荡消失,
4K 连续播 ≥1 分钟;④`fetch rn=N REAL` 的 Mbps 从 34~36 回到 45~53。

**否证**:①交接仍慢 ⇒ 剩下的 564 次 `slice()`(33KB/次 = 18.4MB/段)+ media3 样本队列分配仍是
大头 ⇒ 下一步上「按 `contentLen` 一次分配整段缓冲、PART_MEDIA 直写入(带游标)」,把 564 个小数组
和这次 18.4MB 拷贝一起省掉;②若反而变慢 ⇒ 拍平后的 18.4MB 连续数组本身有问题(如与
`patchTfdtRelativeToFirst` 的原地改写冲突),需核对。

## §41 P11-236:「为什么没有升 4K,手切没问题」—— 升了,是被 est 短窗降下来 + 会话被推送段挂死判死(2026-10-10 真机)

> 触发:用户「检查下日志,为什么没有升 4k 手切没问题」。日志 `logs_live_20261010_072808.log`
> (alpha.16 / `3100116`,BRAVIA AE2 4K,视频 `RlVRxMCfdXQ` 1293s,pid 24652,07:22:16~07:28:08)。
> 本轮**只判读,未改码**。

### §41.1 时间线(自动场 sid=`o1_jaPUzXbaYyt2zqxIQWg`)

| 时刻 | 事件 | 证据 |
| --- | --- | --- |
| 07:22:34.673 | 起播档 = itag298(720p);ABR 首评 sel=5(=302 720p vp9) | `NewPipe SABR harvest: startHeight=720 defaultItag=298` |
| 07:22:37.425 | 720p 上屏 | `video size: 1280x720` |
| 07:22:41.528 → 07:23:21.261 | **39.7s 零 fetch、零 ABR 评估**(缓冲满到 48.6s,loader 停闸) | `bw gap ignored: raw=39734ms(> 30000ms)` |
| 07:23:21.238 | 升 1080p 被**缓冲地板**拦(bufS=9s < 15s) | `upshift held (buffer floor, P11-222 15s): itag299(1080p)` |
| 07:23:22.180 / 07:23:23.408 | 冷启动梯子 1080p(303) → 1440p(308) | `upshift (cold-start ladder, reseed skipped)` |
| 07:23:29.553 | **顶档闸拒绝** 4K:sus 25073K < 需要 31442K | `top-tier gate refused (P11-194)` |
| 07:23:36.879 | sus 升到 35520K ⇒ 过闸,重锚 | `upshift reseed: est baseline → 28584258` |
| 07:23:43.548 | **sel=0 itag315(2160p)** | `YtSabrAbr: sel=0 bitrate=28584258` |
| 07:24:09.193 | **4K 真出画面** | `video size: 3840x2160` |
| 07:24:26.236 | **降档 2160p → 1440p** + 90s 顶档冷却 | `downgrade 2160p → 1440p: est=19287K sus=33014K bufS=30s` |
| 07:24:54.672 | 冷却被**提前解除**(bufS=41s,est≥29.0M) | `cooldown cleared early: 2160p … remain=61s → 0` |
| 07:24:56.580 → 07:25:05.171 | 推送段 `itag=308 seq=102`(8.19MB)声明后**静默 10.5s** ⇒ 请求超时 | `fetch rn=27 exception: timeout (fail=10492ms)` |
| 07:25:05.172 | 超时把**整场会话判死** | `SabrDataSource open: seg=56 itag=139 SocketTimeoutException → evict sid=o1_…` |
| 07:25:11.475 | player ENDED(自动场结束) | `player state=ENDED` |
| 07:25:15.909 | **用户手切 4K**,新 sid | `PlaybackInfo: selected=itag315(2160p) videoTracks=1(all=14)` |
| 07:25:21.469 → 07:27:50+ | 手切场 4K 连续播 **≥2.5min**,日志结束仍在 4K | `video size: 3840x2160`;无 stall、无重载 |

**「没有升 4K」的真相**:升了两次(07:23:43 决策、07:24:09 上屏),但 **4K 画面只存在 47s**
(07:24:09 → 07:24:56),之后被降回 1440p;冷却虽在 07:24:54 解除,11s 后会话即被挂死判死,
**没等到下一次爬升机会**。用户视角 = 没升 4K。

### §41.2 降档判据复盘:est 短窗(20s)与 sus(60s)在同一行打架

`YtSabrAbr` 降档口径 = `required > effective`,其中 `effective = bandwidthMeter.getBitrateEstimate()`
= fetcher 的**活跃窗口 est**(`SabrMediaFetcher.REAL_BW_WINDOW_MS = 20_000`,`realBwBytes×8000/realBwTimeMs`,
含 gap 零字节样本);`required = tierNeedBps(315) × 0.85`(当前档降档滞回)。
那一刻 `meas(315)=24800K` ⇒ `tierNeedBps(315)=min(28584258, 24800000)=24800000`
⇒ 门槛 = 24800000×0.85 = **21.08M**,而 **est=19.287M** ⇒ 差 1.8Mbps 被判「买不起 4K」。

同一行的另一口径却是相反结论:

```
07:24:26.234  sel=0 bitrate=28584258 bufS=30.0 bw=19287K sus=33015K cap=37257K meas=24800K
07:24:26.236  downgrade 2160p → 1440p: est=19287K sus=33014K bufS=30s …
```

**est 19.3M vs sus 33.0M(相差 1.7×)**,而缓冲 30s **并未在漏**(4K 段 42.7s 内 bufS 在 23.7~33.5s 之间震荡)。

est 为什么塌:4K 段到达速率在 43s 内**单调衰减**(按 `MEDIA_HEADER→MEDIA_END` 逐段复算)——

| seq | 78 | 79 | 84 | 85 | 86 | 87 | 88 | 89 | 90 | 91 | 92 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Mbps | 40.8 | 33.7 | 50.0 | 62.0 | 46.0 | 31.0 | 29.1 | 26.9 | 25.4 | 23.7 | **19.6** |
| 该段实需 Mbps | 14.8 | 27.2 | 14.6 | 29.6 | 32.1 | 22.1 | 34.5 | 19.6 | 20.1 | 24.2 | 34.2 |

4K 档实测交付码率 `meas` 21.55M → 23.87M → 24.80M(内容本身 ~24.8Mbps),而最后三段交付只有 23.7/19.6Mbps
⇒ **供给贴地**(与 §39.12「带宽够 ≠ 供得上」同签名)。est 窗口只有 20s 活跃时间,基本由最后 1~2 笔决定
⇒ 两笔慢样本就把 est 拽到 need 之下,打出 **90s 顶档冷却**。

### §41.3 「手切没问题」= 手切根本不经判据链

手切建的是**单轨组**(`videoTracks=1(all=14)`),候选池只剩选中档 —— 判据链**空转**:
手切场全程 `YtSabrAbr: sel=0 … up=null down=null`,既无升档也无降档。

同一批慢段照样出现(手切场 4K 段到达 **16.2~60.9Mbps**,均值 ≈28Mbps,与自动场同量级),
差别只是**结果不同**:手切场 2.5min 内只有 3 次短 `BUFFERING`(07:26:25.5 / 07:26:39.6 /
07:27:06.9,最长 8.4s),**没有降档、没有 stall、没有重载**。⇒ 「手切没问题」不是「手切带宽更好」,
而是**没有东西能把档位拉下来**。

### §41.4 同机同 fix 的对照场:01:25 那场 4K 交付 48~65Mbps

P11-235 的验收场 `logs_live_20261010_012719.log`(dev.r2183,视频 `G8sxRgAQoCY`)在 4K 上
`REAL … → 48~65Mbps,est 爬并稳在 54~61M`,离 4K 门槛远远够用 ⇒ 从不降档。
本场(7 小时后,alpha.16,另一视频)4K 交付只有 **19.6~62Mbps 且衰减到 ~20M**
⇒ **同一台机器、同一份代码,供给差 2~3 倍**。故本场是「供给贴地」而非「判据坏了」;
但「贴地时一枪 90s 冷却」这个**惩罚幅度**值得单独议(§41.6)。

### §41.5 两个附带发现(均未改码)

1. **满缓冲期零评估 = 梯子爬升窗口被推后 40s**:07:22:41~07:23:21 缓冲从 48.6s 漏到 9.9s,
   此间 loader 停闸 ⇒ 一次 ABR 评估都没有(ABR 只在 `getNextChunk`/段完成时跑,§19 同源)。
   720p 起播后要等 47s 才第一次有机会爬档。
2. **一次「推送段静默挂死」判死整场会话**:`itag=308 seq=102`(8.19MB)在 07:24:56.580 声明后
   8.6s 零字节 ⇒ 请求 10.49s 超时 ⇒ `evict sid` ⇒ `SabrDataSource IOException` ⇒ 整场 ENDED,
   **而当时缓冲还有 48s**(`bufAheadMs=48650`)。与 §39.12-#4「重试即挂死」同一签名。

### §41.6 待定修法(未实施,待拍板)

按 AGENTS.md「先理判据链再改码」,先把**候选**列出,不动代码:

| # | 候选 | 依据 | 风险 / 反证 |
| --- | --- | --- | --- |
| ① | 当前档降档判据由 `est` 改为 `max(est, sus)`(或 est 需连续 N 次评估都在线下) | est 20s vs sus 60s 差 1.7×,sus 33M 说管子够 | 与 §35.2「冷却被秒清」同族:放宽会把「真饿」也压住 → 必须同时给水位急救让路(水位 <20s 仍降) |
| ② | 降档后顶档冷却按**当时缓冲**分级(缓冲 ≥30s 未漏 ⇒ 冷却 90s→20~30s) | 本场 30s 缓冲被判死档,却白锁 90s | §17「顶档冷却 3min」是为「边缘档反复横跳」立的;缩短需证明不会回到横跳 |
| ③ | 顶档冷却期内允许「缓冲 ≥30s 且 est ≥ 声明」时试回 4K(现已有 `cooldown cleared early` 通道,但本场解除后 11s 就会话判死) | 解除通道其实工作正常 | 本场没机会验收,需先修 ⑤ |
| ④ | 满缓冲停闸期给一次「惰性评估」(或把水位地板判定挪到停闸前) | 40s 零评估让爬升推迟 | 需确认不会在满缓冲时误升(§39.2-(1) 就是这条路翻的车) |
| ⑤ | 推送段静默挂死不再判死整场:缓冲充足时只丢该笔重发(而非 `evict sid`) | 48s 缓冲被 8.19MB 的一段挂死陪葬 | 需区分「服务端拒整个会话」与「单段静默」(§37 status=3 那类必须仍判死) |

### §41.7 验收 / 否证线(P11-236,若采纳任一修法)

- **验收**:供给贴地场(4K 段交付 20~28Mbps、`sus ≫ est`)不再出现「缓冲 ≥30s 且未在漏」时的
  `downgrade 2160p → 1440p`;`est` 与 `sus` 的分歧在同一行日志里可判(两值都已打);
- **否证**:①放宽后重新出现 4K 水位漏光/看门狗重载 ⇒ ①退回;②冷却缩短后出现 315↔308 分钟级横跳
  ⇒ ②退回;③单段静默重发导致 `getNextSegment: no seg` 死循环 ⇒ ⑤退回。

### §41.8 追问「带宽是够的吗」—— 四个口径里三个说够,只有 20s est 说不够

把 4K 期(07:23:36.881 请求 4K init ~ 07:24:26.164)的交付逐笔复算:

| 口径 | 值 | 说明 |
| --- | --- | --- |
| **字节加权吞吐**(真吞吐) | **≈29.7Mbps** | 6 笔合计 183.26MB ÷ 49.28s 墙钟(逐笔 `REAL bytes/ms` 求和,含笔间 gap) |
| **`cap`**(近 8 笔成功请求字节/HTTP 耗时**中位数**) | **37257K** | 4K 期最后 8 笔恰是 rn=13~20(19.3/24.9/28.5/33.8/37.3/37.7/53.4/55.5Mbps)⇒ 中位 37.3M;**均值 36.3M** |
| **`sus`**(60s 持续,末尾才成熟) | **33015K** | 07:24:26 首次给出有效值 |
| **`est`**(20s 活跃窗口) | **19287K** | 窗口≈最后 1~2 笔(23.7/19.6Mbps)⇒ 唯一低于门槛者 |
| **4K 实需**(`meas` = 段字节÷段时长) | **21.55→23.87→24.80Mbps** | 内容本身,随镜头变密而**上涨** |
| **缓冲** | 25.7s → **30.0s** | 4K 期**净涨** +4.3s(供给 ≥ 消耗的旁证) |

**结论:够,但是「踩线级」的够** —— 真吞吐 ≈29.7Mbps vs 实需 ≈23~24.8Mbps,余量只有
**1.2~1.4×**;而 4K 单段 9.8~23MB,单段交付实测在 **19.6~62Mbps** 之间摆。降档门槛
`need×0.85 = 21.08M`,20s 窗口只要压在最后两笔上(23.7 / 19.6Mbps)就跌破 ⇒ 本场降档
不是「管子不够」,是**「20s 窗口不够代表整场」**。

**对照**:同一台机器 7 小时前(`logs_live_20261010_012719.log`)4K 交付 **48~65Mbps**、
`est` 稳 54~61M ⇒ 那场余量 2~2.6×,永不接近门槛。本场管子约为那场的一半,但仍高于实需。

## §42 P11-237:「缓冲时长是强制标准,缓冲够就不降档」(2026-10-10,用户拍板;改码前先理判据链)

> 触发:用户看过 §41 后定下新口径 —— **「降档的逻辑优化下,缓冲时长是强制标准,缓冲够就不需要降档」**。
> 按 AGENTS.md「调整档位判据前先把整条判据链理一遍」执行:本节先列全链 (§42.1) 与冲突 (§42.2),
> 再给改动清单 (§42.3),然后才动代码。

### §42.1 判据链全列(按代码执行顺序,`HeightAwareAdaptiveTrackSelection.updateSelectedTrack`)

**升档侧**(候选循环里能拦住一次升档的全部关卡):

| # | 关卡 | 判据 | 位置 |
| --- | --- | --- | --- |
| 0 | `isTrackExcluded` | 冷却期内该 itag/高度除名 | 循环首 |
| 1 | `restrictToServed` | 仅材料会话收窄到 served 集 | 循环首 |
| 2 | 逐级爬 | `f.height > nextUpgradeHeight` 跳过 | 循环内 |
| 3 | `topTierStallBlocked` | 起播 stall 后 3min 顶档不进候选 | 循环内 |
| 4 | `isTrialFailBlocked(height)` | 被降出过的高度冷却期内不批 | 循环内 |
| 5 | `canUpgrade` | 冷启动锁 10s **且** (`lastDowngrade==0` 或 `bufS ≥ 30s`) | 循环外预算 |
| 6 | **`climbBufferFloorUs`** | 非起播首爬/非试探时 `bufS ≥ max(顶档 20s / 非顶档 15s, 2×本档往返)` | 循环内(P11-222/225) |
| 7 | `capacityGateFail` | `required > max(est, cap 中位数)` | 循环内 |
| 8 | `sustainedGateFail` | `!canUpgrade \|\| sustained ∈ (0, required)`(-1 不拦) | 循环内 |
| 9 | `topTierGateFail` | 顶档候选 `sustained < tierNeed×1.1` | 循环内(P11-194) |
| 10 | `trialOverCapacity` | 试探路径 `> cap×1.5` 拒 | 循环内 |
| 11 | `trialUpgrade` | 缓冲**升穿** `max(15s, 0.8×maxObserved)` 且 `maxObserved ≥ 25s` | 循环外预算 |

**降档侧**(本轮改动主角):

| 路径 | 判据 | 备注 |
| --- | --- | --- |
| **A 水位急救** | `bufS < 本档急救线`(顶档 20s / 非顶档 8s)且 `≤ 上次评估`(仍在下漏)、过 5s 升档宽限、非读数塌方、一 episode 一枪 | 被 B 闸 suppress;`silenceHang` 走独立证据 |
| **B 带宽闸(suppress A)** | `est ≥ tierNeed×1.15` **且** `meas ≥ tierNeed` **且** `水位 ≥ 2×本档往返` **且** `!silenceHang` ⇒ A 不开枪 | P11-168/177/188/200/203 五轮加严 |
| **C est 滞回** | 候选循环里 `required > effective`(当前档 `required = tierNeed×0.85`)⇒ 掉到更低档 | **本场降档就是它开的枪** |
| **D 升档后宽限** | 升档后 10s 内禁止 `height` 变小 | 与 C 互抵(那 10s 只能靠 A) |
| **E 提前解除冷却** | `bufS ≥ 20s && est ≥ 被锁档声明×1.1` ⇒ 清该档降档冷却 | 与 #4 互抵 |
| **F 换族** | `maybeSwitchFamily` 判据①②(候选枯竭 / 同族饿 2 次),**都有天花板守卫** | 只换 codec 组,不动高度上限 |

### §42.2 冲突 / 互相抵消(逐条标出)

**(1) C 与 A 的分工在「缓冲充足」时是错位的 —— 本次病根。**
§18 定下的分工是「临界抖动归滞回(C)、真饿归水位(A)」,但 C **完全不看水位**:只要 20s 活跃
窗口的 `est` 跌破 `tierNeed×0.85`,哪怕缓冲 30s 且**在涨**,它照样降档,还顺手打 90s 顶档冷却。
§41 实证:`est=19287K < 21080K` 而同一行 `sus=33015K`、`bufS=30s`、4K 期缓冲净涨 +4.3s
⇒ **C 在一个"供给够"的时刻用最短窗口做了最重的判决**。用户口径正是要修这一条。

**(2) C 与 #6 不对称(升要垫子、守不要)。**
升进一个档要求 `bufS ≥ max(20s/15s, 2×往返)`(#6),而**守住**同一个档却允许在缓冲任意高时被
`est` 打掉 ⇒ 「爬上来时要求的垫子」与「守得住时要求的垫子」是两套标准。本条改成同一套。

**(3) A 与 B 的互抵照旧(不动)。**
B 的 `水位 ≥ 2×往返` 那条腿(P11-203)会让「往返慢」时 B 不 suppress ⇒ A 照常降档,方向永远是
**只放宽降档**,与 P11-188「未知=证据不足⇒闸不成立」同向。本轮不碰 A/B。

**(4) 与 D 的互抵照旧(不动)。** 升档后 10s 内 `est` 回降被 D 挡住,那 10s 只能靠 A ——
C 被缓冲标准约束后,D 覆盖的窗口反而更清晰(两者现在都只在「缓冲不足」时才可能降档)。

**(5) 与 §33/P11-135「降档到 144p 后再也不升档」不冲突。** 那条是「一段饥饿连降四档 + 180s 冷却
锁死」——本轮的改动只**减少**降档次数,不会加剧它;且 A 的一 episode 一枪闸、E 的提前解除都原样保留。

**(6) 与 §39.12「4K 撑不住要能退出来」的分工。** 那条要的是「真饿时必须退得出来」,本轮的
出口是 **A**(顶档 20s 急救线 + P11-203 的交付节奏腿):供给真崩时 `est` 会跌破 `need×1.15`
⇒ B 不 suppress ⇒ A 在 20s 水位上照常降档。**只把"缓冲够时的 C"关掉,不关"缓冲不够时的 A"。**

**(7) 与 P11-188「读数无效」的分工照旧。** P11-188 明写「读数无效 ⇒ 水位急救不开枪,交给 ④ 的
est 滞回路径」——故本轮 C 的新闸**在读数无效时必须放行**(否则读数无效会变成两条路都走不了)。

### §42.3 改动清单(P11-237)

**口径**:引入「**守档地板** = `max(本档水位急救线, 本档升档地板)`」——
即 `max(criticalBufferedUs, climbFloorUs)`,顶档 = `max(20s, 20s) = 20s`、非顶档 = `max(8s, 15s) = 15s`。
**`bufS ≥ 守档地板` 时,C 路径不得降档**;水位低于地板时 C 照旧(8~15s 带仍由 est 反应),低于急救线
时由 A 接管。一句话:**「爬上来要多少垫子,守住它就要多少垫子」。**

1. 把候选循环里那段 `climbFloorUs` 计算抽成私有方法 `climbFloorUsFor(height, itag)`
   (口径与算式**逐字不变**,升档处改调它,零行为差异)。
2. 新增预算量 `downgradeHoldFloorUs = maxOf(criticalBufferedUs, climbFloorUsFor(currentHeight, 当前 itag))`
   与 `bufferHoldsCurrentTier = bufferReadoutValid && bufferedDurationUs >= downgradeHoldFloorUs`。
3. 候选循环 `!isUpgrade` 分支:`required > effective` 再叠一层 `&& !bufferHoldsCurrentTier`。
   ⇒ 缓冲够时,当前档与全部低档候选一律不因 est 被刷掉(比较器只向上取,`best` 因此不会落到当前档之下)。
4. **一次性取证日志**(否则"为什么没降档"在日志里是一段安静 —— 吃过 P11-194 那个亏):
   `est-hysteresis downgrade held (P11-237 缓冲标准): itagX(Xp) bufS=Ns ≥ floor=Ms(=max(急救线 As, 升档地板 Bs, 2×往返)); est=…K < required=…K → 缓冲够,不降档`,
   去重标记在「不再 hold」时复位(与 `climbBufferFloorLogged` 同款)。
5. `sel=` 那行(ABR 每次评估都打)补一个字段 `hold=true/false`
   (经新访问器 `downgradeHeldByBufferNow()` 暴露),让「这一次评估为什么没降档」可直接判读。
   **语义说明**:该行在 `updateSelectedTrack` **之前**打印,故 `hold` 与 `sel` 同义 —— 都是
   「上一次评估留下的状态」;水位急救真降档那一枪会显式把它置 false,不会出现「hold=true 却降档」。

**刻意不动**:A/B/D/E/F 全部判据与系数、`DOWNSHIFT_MARGIN_PERMILLE=850`、所有冷却时长、
升档侧 #0~#11、`ROUND_TRIP_RUNWAY_FACTOR`、`TOP_TIER_CLIMB_FLOOR_US`、`TRIAL_FLOOR_BUFFERED_US`
(守档地板**全部复用**现成常量,**零新增常量**)。
> ⚠️ P11-251(2026-10-12)后:`TOP_TIER_CLIMB_FLOOR_US` 已**删除**,升档地板全档统一为
> `max(15s, 2×往返)`(见 §54);上面这行是 P11-237 当时的记录,保留作对照。

### §42.4 验收 / 否证线(P11-237)

- **验收**:①§41 那类场(4K 段交付 20~28Mbps、`est` 塌到 `need×0.85` 以下、`bufS ≥ 20s`)
  不再出现 `downgrade 2160p → 1440p`;②出现 `est-hysteresis downgrade held (P11-237 …)`,
  且 `sel=` 行 `hold=true` 的评估与降档行**一一互斥**;③4K 能在 `bufS ≥ 20s` 期间连续播满 ≥1 分钟。
- **否证**:①缓冲真的漏穿 20s 后仍不降档 ⇒ 守档地板算错(应为 `max(急救线, 升档地板)`);
  ②出现「4K 一直不退、水位漏到 0 触发看门狗重载」⇒ A 的出口被 C 的闸连带挡住,退回只给 C 加
  「缓冲在涨」条件;③`bufS=-1` 场不再降档 ⇒ 第 3 步把读数无效也 hold 了(必须放行)。

## §43 P11-238:2026-10-10 手机真机「手切可以,自动没升」判读 —— **4K 选上了但一帧没上屏;之后又被 180s itag 冷却锁死**

> 触发:用户「看下日志」→「手切可以,自动没升」。日志 `logs_live_20261010_151809.log`
> (**XQ-EC72 手机**,dev.r2185 = P11-237 已入包,视频 `2QY7Fbw6MBI` 1392s)。本轮**只判读**。

### §43.1 事实:自动场的 4K **从未上屏**(解码器尺寸序列可证)

`CCodecConfig: raw.crop.height` 是本机唯一可信的「实际渲染分辨率」证据(TV 才有 `video size:` 日志):

| 时刻 | 解码器输出 | 场次 |
| --- | --- | --- |
| 15:14:00.483 | 720 | 自动(pid 8230) |
| 15:15:05.195 | 1080 | 自动 |
| 15:15:09.337 | 1440 | 自动 |
| **(自动场 4K 期间:无 2160)** | — | — |
| **15:17:24.011** | **2160** | **手切 4K(15:17:11 起)** |

⇒ 「自动没升」在像素级成立:ABR 15:15:01.605 选了 itag315,但画面最高只到 1440p。

### §43.2 自动场完整链(全都有日志)

```
15:14:49.383  upshift (cold-start ladder) itag303   bufS=16.1s  ≥ 地板 15s ✓
15:14:51.706  upshift reseed → 16613984 (itag308)   bufS=24.1s  ≥ 15s ✓
15:15:01.605  upshift reseed → 31796867 (itag315)   bufS=24.1s  ≥ 顶档地板 20s ✓   ← ABR 合法升 4K
15:15:01.609  fetch rn=14 itag=315 seg=0(init)      bufAheadMs=24114
15:15:04.890  MEDIA_END itag=315 seq=48  16.15MB    ← 3.0s / 43Mbps
15:15:06.921  MEDIA_END itag=315 seq=49  13.47MB
15:15:06.921  fetch rn=14 REAL 29631020B 5302ms → 44Mbps est=39154K   ← 网络完全够
15:15:06.934  YtSabrChunk: chunk completed: init itag=315 sel=0(2160p)   ← ★ 只有 init
15:15:06.935  read-ahead threshold = 10s
      …… 7.84s 内 SABR 层**全静默**:无下一个 fetch、无 media chunk completed ……
15:15:14.757  sel=0 bitrate=31796867 bufS=10.9 chunkIndex=true bw=39154K sus=-1 cap=40962K meas=0K up=null down=1 hold=false
15:15:14.758  buffer-critical downgrade: bufS=10s itag315/2160p@31796867 → 1440p@16613984 roundTrip=5302ms
15:15:14.758  downgrade fail cooldown: 2160p excluded 90s
15:15:14.758  top-tier cooldown: itag0:315(2160p) excluded 180s          ← ★ 另一条冷却,180s
15:15:17.857  cleanup dropped formats=[315]                              ← ★ 刚到的 29.6MB 被丢掉
15:15:17.868  chunk completed: media itag=308 …                          ← 重下早就有的 1440p seq53
15:15:21.161  cooldown cleared early: 2160p (bufS=23s est=38932K ≥ declared×1.1, remain=83s → 0)
15:15:21→15:17:11  up=0 但**一次升档都没有**:bufS 涨到 48.2s、sus 47~64M、est 43.7M、cap 43.3M
15:17:11      用户手切 2160p → 15:17:24 解码器 2160 ✓,9 个 media chunk 正常入队
```

### §43.3 两个独立缺陷

**(1) 「水位急救」在手里还有货时判饿 —— 29.6MB 到手却零入队。**
`chunk completed: media itag=315` 整场自动段**一条都没有**(手切段 9 条),而 `MEDIA_END` 两条段都在
(16.15MB + 13.47MB = **29.6MB / ≈7.5s 的 4K 内容**,44Mbps 到手)。随后 loader 静默 7.84s
(`sincePrevRespMs=7841`),`bufS` 从 24.1s 一路漏到 10.9s,踩进顶档急救线(20s)⇒ 降档。
即:**判据读的 `bufS` 看不见「已到手、尚未入队」的本档段**;把它算上就是 10.9+7.5 ≈ 18.4s,
而且更要紧的是 —— loader 连手里的货都还没搬完,就被告知「你饿了」。这与会话末尾
`cleanup dropped formats=[315]` 一起构成 §39.2-(2) 同型的「白拉一段再丢掉」。

**(2) `cooldown cleared early` 只解一条,180s 那条照旧锁死 —— 用户看到的就是「一直不升」。**
顶档被降出后有**两条**冷却:高度级 90s(P11-151b,可提前解除)+ itag 级
`excludeTrack(0, TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS=180s)`(§17,无提前解除通道)。
15:15:21 那条 `cooldown cleared early` 解掉的是 90s 那条,**315 仍被 media3 黑名单挡到 15:18:14.758**。
此后 110s 里升档四项证据(地板/est/sus/cap)全部达标,却**一声不响**地被 `isTrackExcluded` 在第 0 关刷掉
(既无 `upshift held` 也无 `top-tier gate refused`)⇒ 用户手动切档才拿到 4K。
**附带日志缺陷**:`sel=` 行的 `up=` 由码率算,不看排除表 —— 全程 `up=0` 却永不升档,读日志时极易误判。

### §43.4 与 P11-237 的关系(必须说清)

**P11-237 本场一次都没触发**:`hold=true` 0 次、`est-hysteresis downgrade held` 0 次 ——
判决那一刻 `bufS=10.9s` **低于** 20s 守档地板,闸按设计放行。本场降档走的是**水位急救(A)**,不是
est 滞回(C);P11-237 治的是 §41 那种「缓冲 ≥20s 却被 est 打掉」,与此场正交。
§42.4 四条验收里本场只达成第 4 条(缓冲真漏穿后仍能降档 —— 15:15:14 急救按预期开枪)。

### §43.5 候选修法(未实施,待拍板)

| # | 候选 | 依据 | 代价 / 反证 |
| --- | --- | --- | --- |
| ① | 水位急救加一条腿:**本档还有「已到手未入队」的段 ⇒ 这一枪不开** | 本场 29.6MB 在手却判饿;与 §39.12 的「交付节奏腿」同族(**只放宽降档**) | 需 fetcher 暴露当前档 cached/pending 段字节;若缓存里其实是过期段(切轨后)会变成「永不降档」⇒ 需按 itag 且只算**当前选中档** |
| ② | 180s itag 顶档冷却纳入**提前解除**通道(与 90s 高度冷却同条件 `bufS ≥ 20s && est ≥ 声明×1.1`) | 15:15:21 已满足该条件,却还要等 110s;`cooldown cleared early` 这行目前是**误导** | §17 立 180s 是为防「升 4K→漏光→又降」横跳;提前解除可能让横跳回来的周期变短 —— 但同一条件的 90s 冷却早已这么放行 |
| ③ | `sel=` 行的 `up=`/`down=` 改为**排除感知**(被冷却的候选不显示) | 本场 `up=0` 却永不升档,纯读日志就被骗一次 | 仅日志,无行为风险 |
| ④ | 顶档**补货线**与**急救线**同源(现在续拉门槛 ≈11s < 急救线 20s) | 「缓冲在 11~20s 之间震荡」是顶档常态,下降段必然穿过急救区 | 抬高续拉门槛要动缓冲上限(P11-230 的 20s 上限**只接了 TV**,手机未接);TV 上抬不动(内存) |

### §43.6 验收 / 否证线(P11-238,若采纳)

- **验收**:①自动升 4K 后 `chunk completed: media itag=315` 应随 `MEDIA_END` 出现(现在只有 init);
  ②被降出的顶档在 `bufS ≥ 20s && est ≥ 声明×1.1` 时冷却立即解除(日志里不再出现「解除后仍 100s 不升」);
  ③解码器尺寸能到 2160 且连续 ≥1 分钟。
- **否证**:①缓存腿导致「供给真崩也不降档」⇒ 缓存量必须带过期(按 itag + 时间窗);
  ②180s 提前解除后重现「315↔308 分钟级横跳」⇒ 退回 §17 原时长。

### §43.7 用户追问「是服务器不满足吗」—— **不是。真因是「补货线(~11s)」与「顶档急救线(20s)」错位**

**(a) 服务器逐项都满足了**

| 项 | 证据 |
| --- | --- |
| 给了对的段 | 请求锚点 `anchor=252662ms`,`FORMAT_INITIALIZATION_METADATA itag=315 endSegNum=264 duration=1392424ms` ⇒ 段长 5274ms ⇒ seq48 = 253.2s **正好覆盖锚点** |
| 给够了量 | init 4965B + seq48 16.15MB + seq49 13.47MB = **29.6MB**;`fetch rn=14 REAL 29631020B 5302ms → 44Mbps` |
| 没有拒/没有丢 | `resp summary: req=315 usable=29631020B/29631020B`(**usable == total,零 discard**);无 `zero-reply`、无 `getNextSegment: no seg`、无 `SABR_REDIRECT` 循环、无 `usable=0` |

**(b) 真因:loader 只在缓冲漏到 ~11s 时才取段,而那一瞬间正是 ABR 唯一能评估的时刻,判据看到 10.9s < 20s ⇒ 必然开枪**

`SabrReadAheadLoadControl.shouldContinueLoading` 的实际语义(P11-197/230):

```
缓冲 ≥ 本档上限(TV 20s)                → false(停拉)
缓冲 <  续拉门槛(readAheadMinBufferUs)  → true (续拉)
其余                                   → delegate: 缓冲 ≥ MinBufferMs(10s) 就 false(停拉)
```

⇒ **不设顶档加码时,缓冲的稳态就是「到 ~10s 停、漏到 ~10s 再拉」的锯齿**。而一笔响应因
「早停(请求段 + 后继段)」常一次带回 2~3 段,把锯齿轮的**上沿**顶到 24s/48s,于是锯齿在
**「~11s ↔ 24s(或 48s)」之间摆动** —— 而**顶档急救线 20s 正落在锯齿内部**。

本场三个数字完全对齐:

| 时刻 | 数字 | 含义 |
| --- | --- | --- |
| 15:15:06.935 | `read-ahead threshold = 10s (last round trip 5302ms)` | 门槛 = 1.5×5302+3000 = **10.95s**(往返快 ⇒ 门槛被压到 11s) |
| 15:15:14.762 | 唤醒请求 `bufAheadMs=10952` | loader **恰在 10.95s 那一线**醒来要下一段 |
| 15:15:14.757 | `sel=0 … bufS=10.9 down=1` | 同一次 `getNextChunk` 里先跑 ABR ⇒ 看到 10.9s < **20s** 且在下漏 ⇒ 急救降档 |

⇒ **「升上 4K 后 ~13 秒必被降回」是结构性的**:只要 4K 往返够快(门槛被折到 11s),
每个补货周期都会在 11s 处被判一次「饿」。**与网络吞吐、服务器、est 抖动都无关**
(§41 那场 4K 往返 9.5s ⇒ 门槛 17.3s,更接近 20s,才没暴露这条)。

**(c) 与手切的差别**:手切是单轨组、无候选 ⇒ 急救判据没有开枪的路径 ⇒ 同一锯齿照跑无碍。

**(d) 由此定下的修法(P11-239 候选,零新增常量)**:把**顶档续拉门槛抬到 ≥ 20s** ——
与既有两条 20s 同线:**爬上来要 20s(升档地板 P11-225)、守住要 20s(急救线 §39.6)、补货也要 20s**。
锯齿上沿被钉在 20s ⇒ 急救只在「补了一次货仍回不到 20s」时开火 = **真饿**,判据才名副其实。
自洽性:TV 那头 P11-230 的**上限也是 20s** ⇒ 门槛=上限=20s 即「到 20s 停、低于 20s 续」,无死区;
手机未接上限(capUs=0)⇒ 门槛 20s 生效即锯齿钉在 20s,内存 20s×31.8Mbps ≈ 80MB。

### §43.8 追问「其他升档为什么没问题」—— 同一个锯齿,**非顶档的急救线在锯齿下沿之下,顶档的在锯齿之内**

两条线的定义(都已存在,不是本轮新造):

| 线 | 公式 / 常量 | 本场取值 |
| --- | --- | --- |
| **补货线**(续拉门槛) | `max(10s, 1.5×最近往返 + 3s)`,封顶 25s(P11-197)——**与档位无关** | 往返 5302ms ⇒ **10.95s** |
| **急救线**(水位急救触发) | 非顶档 `DOWNGRADE_BUFFERED_US = 8s` / 顶档 `TOP_TIER_CRITICAL_BUFFERED_US = 20s`(§39.6 B1 抬的) | **8s / 20s** |

锯齿(补货线到「补货线 + 一笔响应带回的段量」)在**同一场、同一台机器**上的两条实测:

| 档位 | 锯齿低点(实测) | 上沿(实测) | 该档急救线 | 结果 |
| --- | --- | --- | --- | --- |
| 1440p | **11.5s**(15:16:12.828) | 48.2s(15:16:30) | **8s** | 低点 11.5s **> 8s** ⇒ 一次都没被降档 ✓ |
| 2160p | **10.9s**(15:15:14.757) | 24.1s(15:15:01) | **20s** | 低点 10.9s **< 20s 且在下漏** ⇒ 判饿、降档 ✗ |

**安全边际(锯齿低点 − 急救线)**:非顶档 **+3s**(11 vs 8);顶档 **−9s**(11 vs 20)。

⇒ **不是 4K 特别脆,是两条线在 4K 上必然相撞**:
顶档急救线是**常量 20s**,而补货线 = `1.5×往返+3s` —— 只要 4K 往返 < **11.3s**(实测常态 5~9s),
补货线就恒 **< 20s** ⇒ 锯齿每个轮回都穿过急救区,而评估恰好发生在低点(loader 只在低点醒)
⇒ **每次补货周期判一次饿**。往返越快,补货线越低,撞得越狠(§41 那场往返 9.5s ⇒ 17.3s,才勉强躲过)。

**另两层只打在顶档身上的不对称**:

1. **惩罚不对称**:水位急救从顶档降下时额外打 `excludeTrack(顶档, 180s)`(§17),
   非顶档**没有**这条 ⇒ 只有 4K 会「降一次就要等 3 分钟」(见 §43.3-(2))。
2. **自我强化**:因为 4K 段从未入队,`meas(315)=0` ⇒ `tierNeedBps(315)` 退回声明的 31.8M
   (校准失效),顶档各闸的门槛都按峰值算;越修不好「4K 入队」,门槛越按假数据立着。

**另加**:非顶档还有 est 滞回(C)这条第二道闸,但它的门槛是 `实需×0.85` —— 1440p 实需仅 13.9M
而 est 41M(3 倍余量),够不着;4K 的余量只有 1.2 倍。低档「买得起」所以两头都不挨刀。

## §44 P11-239:顶档水位急救阈值 20s 撤回,与所有档对齐(用户口径)

> 触发:用户看过 §43 后拍板 —— **「先与其他对齐,只保留冲顶失败二次升档的坎」**。

### §44.1 改了什么(一处,零新增常量)

```diff
- val criticalBufferedUs =
-   if (currentHeight >= TOP_TIER_MIN_HEIGHT) TOP_TIER_CRITICAL_BUFFERED_US else DOWNGRADE_BUFFERED_US
+ val criticalBufferedUs = DOWNGRADE_BUFFERED_US      // 所有档一条线 = 8s
```

`TOP_TIER_CRITICAL_BUFFERED_US = 20s`(2026-08-31 B1)整个删除,类头 B1 段落改为「已撤回」。

**依据就是 §43.7/§43.8 的两条实测**:补货线(P11-197,`max(10s, 1.5×往返+3s)`,**与档位无关**)
在顶档只有 11~17s(往返常态 5~9s),而 B1 的 20s 是**常量** ⇒ **只要往返 < 11.3s,补货线恒 < 20s**,
20s 线落在锯齿内部 ⇒ ABR 只在锯齿低点评估(loader 只在低点醒)⇒ **每个补货周期判一次饿**。
同场同机对照:1440p 低点 11.5s **> 8s** 零降档;2160p 低点 10.9s **< 20s** 升上去 13s 就被降回。

### §44.2 为什么现在敢回到 8s(B1 当年立的「来不及」已被后续几轮补掉)

| B1 当年的顾虑 | 现在已经解决它的机制 |
| --- | --- |
| 8s 触发,但闸(B)会在往返慢时错误 suppress ⇒ 漏到 0 看门狗重载 | **P11-203**:闸加第四条腿「水位 ≥ 2×往返」——往返慢时闸**不成立** ⇒ 照常降档 |
| 闸被虚高 est 骗过 | **P11-177** `≥ 声明×1.15` + **P11-188** 实测未知(-1)不再放行 + **P11-200** 基准改实测交付码率 |
| 评估盲窗 ~14s 内来不及 | **P11-197** 补货线按往返抬高(往返慢 ⇒ 补货更早)⇒ 锯齿下沿本身就随往返上移 |
| 挂死期间无评估 | **P11-178** `silenceHang` 独立证据(零字节挂死免掉闸、免掉「仍在下漏」判据) |

⇒ 「提前一个常量循环」这个补法被**按往返自适应**的补货线取代了;常量线与自适应线并存必然相撞。

### §44.3 刻意保留(用户明确「只保留冲顶失败二次升档的坎」)

顶档独有的差别此后**只剩这一组**,一条未动:

- `excludeTrack(顶档 itag, 180s)`(§17,冲顶失败后)
- `downgrade fail cooldown 90s`
- `canUpgrade` 的「降档后缓冲 ≥ 30s 才许升」(`UPGRADE_MIN_BUFFERED_US`)
- 顶档 sustained ×1.1 闸(`TOP_TIER_SUSTAINED_PERMILLE`,P11-194)
- 顶档升档地板 20s(P11-225,用户 09-27 拍板)

P11-237 的**守档地板**不变:仍是 `max(本档急救线, 本档升档地板)` ⇒ 顶档 = `max(8s, 20s) = 20s`
(升档地板项来自 P11-225,是用户自己要的 20s 垫子;`sel=` 行与 hold 行都会打这两个分量)。

### §44.4 验收 / 否证线(P11-239)

- **验收**:①顶档在位且 `bufS` 在 11~20s 区间下降时,**不再**出现 `downgrade 2160p → 1440p` /
  `buffer-critical downgrade … 2160p`;②只有 `bufS` 真的跌破 8s 且仍在下漏时才急救
  (与 1440p/1080p 同一判据);③4K 能连续播 ≥1 分钟。
- **否证**:①出现「4K 一直不退 → 水位漏到 0 → 看门狗整场重载」⇒ 8s 提前量在当前闸组合下仍不够,
  改为「急救线 = `max(8s, 补货线 × 某系数)`」这类**自适应**形式(而不是再回到常量 20s);
  ②降档频次明显上升(顶档↔1440p 横跳)⇒ 说明锯齿低点实际低于 11s,需先查补货线是否被压到 10s 地板。

## §45 P11-240:2026-10-10 手机复测 —— **P11-239 生效(4K 首次真的上屏),但被「一笔音频 fast-fail 砸塌 est」打掉**

> 日志 `logs_live_20261010_155639.log`(**XQ-EC72 手机,dev.r2186 = P11-239 已入包**,同一视频
> `2QY7Fbw6MBI`,自动场 pid 31448 15:51:55~15:55:41)。本轮**只判读**。

### §45.1 P11-239 生效了(三条硬证据)

| 证据 | dev.r2185(改前) | dev.r2186(改后) |
| --- | --- | --- |
| 水位急救降档 | 1 次(`buffer-critical downgrade …2160p`,15:15:14) | **0 次** |
| 4K 段入队 | **零**(只有 init,`meas(315)=0`) | **有**(`meas(315)`=15734K→18711K→19364K) |
| 自动档渲染出 4K | **从未**(解码器最高 1440) | **有**:`CCodecConfig raw.crop.height = 2160` @15:54:27.517 |
| 档位实需校准 | 无 315 行 | `tier need calibrated: itag315 declared=31796867 meas=15734312 → need=15734312(声明虚高 2.0×)` |

⇒ 「顶档急救线 20s → 8s」这一改**治好了上一轮的病灶**:不再每个补货周期判饿,4K 段第一次真正
进了播放器(解码器 2160 上屏 15:54:27.5 → 15:54:40.0,共 **~12.5s**)。

### §45.2 但 12.5 秒后被另一条路打掉:一次**音频**请求的 fast-fail 砸塌 est

```
15:54:21.202  fetch rn=21 **itag=139(音频)** seg=56   bufAheadMs=9657
15:54:21.205  fetch rn=21 starving-fast-fail: bufAhead=9657ms ≤ 10000ms → callCap=8000ms (P11-173; P11-222 余量一半)
15:54:27.517  ★ 解码器 → 2160(4K 上屏)
15:54:29.207  fetch rn=21 exception: timeout (fail=8003ms **bwNow=14343K**)      ← 8s 零字节
15:54:29.208  SabrDataSource open: seg=56 itag=139 InterruptedIOException: timeout → evict sid
15:54:29.231  chunk completed: media **itag=315 bytes=18223747 sel=0(2160p)**     ← 4K 段同期成功入队
15:54:29.232  sel=0 bufS=11.1 bw=14343K cap=39367K meas=18711K down=1 hold=false
15:54:29.232  downgrade 2160p → 1080p: est=14343K sus=-1 bufS=11s                ← C 路径(est 滞回)
```

**判据账**:`need(315) = min(声明 31796867, meas 18711K) = 18711K`;当前档门槛 = `×0.85 = **15904K**`;
`est = **14343K** < 15904K`(差 **1.6Mbps / 10%**)⇒ 判「买不起 4K」。
而**同一行** `cap = **39367K**`(近 8 笔交付中位数)、前几笔实测 25~49Mbps ⇒ 管子没问题。

**est 为什么塌**:est 是「20s 活跃窗口」的 `bytes / 时间`;一笔 **8.003s 零字节**样本进窗口,
就把它从 28.1M 拽到 **14.34M**(`bwNow=14343K` 就是那一刻的读数)—— **一笔请求砸掉整条视频档**,
与 P11-232 治过的那类「一笔音频请求赔掉整条会话」同族(那条治的是**早停余量**,这条是 **est 窗口**)。

**要点**:这次超时是 fetcher **按设计主动放弃**(`starving-fast-fail`,P11-173/222:缓冲 ≤10s 时把
等待上限压到 8s),**不是真挂死** —— 所以 `silenceHang=false`,P11-178 的免死金牌不生效;
但它的零字节样本照样全额进 est 窗口,于是「为了避免长挂死而主动失败」的代价是「立刻被判供给不足」。

### §45.3 P11-237 为什么没接住(上一轮已标出的残留,本次兑现)

`bufS=11.1s` < 顶档守档地板 **20s**(= `max(急救线 8s, **升档地板 20s**)`,那个 20s 是 P11-225 的
顶档垫子)⇒ `hold=false` ⇒ C 路径按设计放行。**这是顶档最后一处「与其他档不同」的线**。

### §45.4 后果:315↔1440p 分钟级来回

降档一跳落到 **1080p**(跳过 1440p:308 的 meas 被 `cleanup dropped formats` 清零 ⇒ 退回声明
16.6M > est ⇒ 判买不起)→ 15:54:31~33 重填 → 15:54:33 回 1440p → 15:55:24.131
`cooldown cleared early: 2160p (bufS=32s est=36428K)` + 立刻 `upshift reseed → 31796867`
(第二次升 4K)→ **但这次到 15:55:41 用户手切前都没出 2160 配置行**(解码器 2160 直到 15:55:53
= 手切场)。

### §45.5 候选修法(未实施,待拍板)

| # | 候选 | 依据 | 代价 / 反证 |
| --- | --- | --- | --- |
| ① | **守档地板对齐**:顶档也只看它的急救线(8s),不再叠 P11-225 的 20s 升档垫子 | 「缓冲够(≥8s)就不降档」= 用户口径;本场 11.1s ≥ 8s ⇒ 不会被 C 打掉 | 4K 的 C 路径几乎失效(8s 以下归水位急救)—— 这正是「降档由水位唯一决定」的口径 |
| ② | **主动 fast-fail 的零字节样本不进 est** (或只按有效传输时间记账) | 一笔音频超时砸掉视频档;同族 P11-232 已治「音频赔掉会话」的另一半 | 真供给中断仍必须能压低 est ⇒ 需按「失败是否由我们自己掐表(callCap)造成」区分;P11-178 的 silenceHang 已管真挂死 |
| ③ | C 路径的 est 用 `max(est, cap)`(与升档侧 `upgradeEstFloor` 同口径) | 降档只听 20s 短窗、升档却用 max(est,cap),两侧不对称 | 会整体放宽降档 ⇒ 需先定「真饿」的出口(现由 A 承担) |

### §45.6 验收 / 否证线(P11-240,若采纳 ①)

- **验收**:顶档在位且 `bufS ≥ 8s` 时不再出现 `downgrade 2160p → *p`(C 路径);4K 连续播 ≥1 分钟;
  `sel=` 行应能看到 `hold=true`(现在全场 0 次)。
- **否证**:①出现「4K 一直不退 → 水位漏穿 8s 才降 / 看门狗重载」⇒ ①的出口不够,改 ③;
  ②`hold=true` 却出现降档行 ⇒ 置位/复位逻辑有洞。

### §45.7 追问「为什么其他档音频没问题」—— 音频那笔与档位无关,**差的是门槛离塌陷后 est 有多远**

**(a) fast-fail 在低档一直在发生,不是 4K 专属**(同场日志):

```
rn=1/2/3   bufAhead=0ms    → callCap=8000ms(boot 填充期,720p/1080p)
rn=18      bufAhead=9996ms → callCap=8000ms(1440p/2160p 在位)
rn=21      bufAhead=9657ms → callCap=8000ms(2160p 在位)   ← ★ 只有这一笔真的超时了
rn=28      bufAhead=9996ms → callCap=12000ms(2160p)
```
即 **fast-fail 是常态**(缓冲 ≤10s 即压上限),而 rn=1/2/3/18 都在 8s 内正常返回(都打出了
`REAL` 行)⇒ **「超时」本身就是偶发事件,与档位无关**。变的是**后果**。

**(b) 决定后果的是门槛的相对距离**(need 全部取自本场日志的 `tier need calibrated` 行):

| 档 | 实测实需 `need` | 当前档门槛 = `need×0.85` | 塌陷后 `est=14.34M` 的余量 |
| --- | --- | --- | --- |
| 1080p(303) | 2.814M | 2.39M | **6.0×** 富余 |
| 1440p(308) | 9.404M(后 8.142M) | 6.92~7.99M | **1.8~2.1×** 富余 |
| **2160p(315)** | 15.734M → **18.711M** | **15.90M** | **0.90×(不够)** ⇒ 降档 |

⇒ 同一个 14.3M 的 est:对 1080p 是 6 倍富余、对 1440p 还有 1.8 倍、**只有 4K 在线下方**。

**(c) 更本质:4K 是唯一的「临界档」。** 低档的实测实需比网络真实量级低 1.5~10 倍
(2.8M / 9.4M vs 本场交付 25~49Mbps、`cap` 36~50M),怎么抖都伤不到;而 4K 的实需
(15.7~18.7M)本身就贴着真实量级,任何一次 est 塌陷都能把它推过线。

**(d) 还有一层放大:时机恰好叠加。** 判决那一刻 `need` 从 15.734M **涨到** 18.711M(meas 随内容变密
上抬 ⇒ 门槛 13.37M→15.90M),而 est 同时从 28.14M **塌到** 14.34M —— **门槛涨、估计塌,两头对撞**。

⇒ 修法②(主动 fast-fail 的零字节样本不进 est)治的是「**偶发超时 ≠ 带宽塌陷**」,对**所有档**都成立,
只是只有 4K 会因此被降档;修法①(守档地板对齐)治的是「**缓冲够时不该由 est 定档**」。两者互补。

## §46 P11-241 实施:守档地板对齐 —— 只取本档水位急救线(用户拍板「①」)

> 承接 §45.5 的候选 ①。用户选定 **①**(守档地板对齐),②(主动 fast-fail 零字节样本不进 est)
> 暂不做。

### §46.1 改动(一处)

```diff
- val holdCriticalUs = criticalBufferedUs
- val holdClimbFloorUs = climbFloorUsFor(currentHeight, itagOf(getFormat(selected)))
- val downgradeHoldFloorUs = maxOf(holdCriticalUs, holdClimbFloorUs)
+ val downgradeHoldFloorUs = criticalBufferedUs          // = 本档水位急救线(所有档 8s)
```

`climbFloorUsFor` 保留但**只服务升档**(升档地板一字未动)。一次性日志与 `sel=` 行的 `hold=` 字段不变,
只把日志里的公式说明改成「=本档水位急救线,P11-240:不再叠升档地板」,并把标记改成
`est-hysteresis downgrade held (P11-237/240 缓冲标准)`(两个 P11 号都能 grep 到)。

**口径**:「**升进这一档要多少垫子**」(切换成本:现拉 init + 首次段)与「**当前算不算饿**」是两个不同
问题,守档只回答后者 —— **缓冲够(≥ 本档急救线)就不降档**。

### §46.2 这一改对本场的直接效果

§45 那一刻 `bufS=11.1s ≥ 8s` ⇒ `hold=true` ⇒ C 路径不得开火 ⇒ 4K 不会被降。而同一瞬间
`cap=39367K`、`meas(315)=18.711M`、4K 段 18.2MB 正常入队 ⇒ 让它继续播才是对的。

### §46.3 副作用(明确接受)

**est 滞回(C)此后只在缓冲 < 8s 时才可能开火** —— 即「**降档由水位唯一决定**」。这是用户口径
「缓冲时长是强制标准」的完整落实:

| 降档通道 | 此后何时才可能开火 |
| --- | --- |
| A 水位急救 | `bufS < 8s`(所有档统一)且仍在下漏(仍受 B 闸 suppress 约束) |
| C est 滞回 | `bufS < 8s` —— 与 A 同区,作为 A 被 suppress / 一 episode 一枪挡下时的补刀 |
| `silenceHang` | 独立证据(零字节挂死),不受水位线约束(P11-178) |
| `trialAbort` | 试探档 `bufS < 15s`(只在试探升档后,P11-222 口径) |

### §46.4 与 P11-237 的关系

P11-237 的**存在意义不变**(修「§41 那种 bufS=30s 却被 est 打掉」),只是**阈值口径**从
「max(急救线, 升档地板)」收到「急救线」。§41 那种场(`bufS=30s`)两个口径都保护得到;
差别只在 8~20s 区间 —— 真机证明那正是 4K 锯齿的常态区(§43.8)。

### §46.5 验收 / 否证线(P11-241)

- **验收**:①顶档在位、`bufS ≥ 8s` 时不再出现 `downgrade 2160p → *p`(C 路径);
  ②日志应出现 `hold=true`(P11-237 起全场 0 次,这轮应首次出现)与
  `est-hysteresis downgrade held (P11-237/240 …)`;③4K 连续播 ≥1 分钟。
- **否证**:①出现「4K 一直不退 → 水位漏穿 8s 才降 / 看门狗整场重载」⇒ 出口不够,改 §45.5-③
  (C 用 `max(est, cap)`)**或**回到补货线自适应形式,**不要**再回到常量 20s;
  ②`hold=true` 的同时出现降档行 ⇒ 置位/复位有洞;
  ③低档出现不该有的降档变少甚至消失 ⇒ 属预期(副作用已在上表列明),但要确认没有「卡死在高档不退」。

## §47 P11-242:2026-10-11 手机复测(dev.r2187)—— **4K 稳定 3 分 18 秒零降档;但网络富余,临界场景未复现**

> 日志 `logs_live_20261011_205124.log` + `logs_live_20261011_205600.log`
> (**XQ-EC72 手机,dev.r2187 = P11-241 已入包**,同视频 `2QY7Fbw6MBI`,起播 20:46:25.960
> `startPos=648000`)。只判读。

### §47.1 结论:这一场没问题

```
20:46:39.046  startup lock 720p(480p→720p)
20:46:40.618  need(720p)=2268036
20:47:26.626  upshift held (P11-222 15s): itag299(1080p) bufS=9s < floor=15s   ← 地板正常工作
20:47:27.169  upshift 1080p(冷启动梯子)
20:47:28.821  upshift 1440p(冷启动梯子)
20:47:30.385  top-tier gate refused: sustained=-1(证据不足) < 需要=34976K     ← 顶档闸正常工作
20:47:31.917  upshift reseed → 31796867(itag315)                              ← 升 4K
20:47:37.898  need(315)=22855456(声明虚高 1.4×)
20:47:52.810  解码器 → 1440
20:47:57.390  ★ 解码器 → 2160(4K 上屏)
      …… 零降档、零 stall、零冷却 ……
20:51:15.189  MEDIA_END itag=315 seq=185 19.70MB
20:51:15.190  fetch rn=40 REAL 29414774B 3148ms → 74Mbps est=89783K
20:51:15.200  chunk completed: media itag=315 sel=0(2160p)                  ← 日志尾仍在 4K
```

两个日志文件里 `downgrade` / `buffer-critical` / `cooldown` / `stall detected` **一条都没有**;
4K 从 20:47:57.39 一直播到日志尾(20:51:15,`bufS=45.7s`)⇒ **约 3 分 18 秒连续 4K**。
对比:dev.r2185 自动档 4K **一帧没上屏**;dev.r2186 上屏 12.5 秒被降回。**逐版改善明确。**

### §47.2 但必须说清:这一场**没有验到 P11-239/241 要修的场景**

| 指标 | 本场(20:46~20:51) | 上一次临界场(dev.r2185,15:54) |
| --- | --- | --- |
| `bw`(20s 活跃 est) | **82~92Mbps** | 14~39Mbps(塌到过 14.34M) |
| `sus` | 95~114Mbps | 多为 -1 |
| `cap`(近 8 笔中位数) | **90~94Mbps** | 36~50Mbps |
| 4K 实需 `meas(315)` | 22.9~25.9Mbps | 15.7~18.7Mbps |
| **余量** | **≈3.5×** | **≈1.0~1.2×**(临界) |
| `hold=true` | **0 次**(est 远高于 `need×0.85`,C 路径没想降档) | 0 次(阈值口径当时更高) |

⇒ 本场是**富余网络**下的回归验证:**没有回归、行为正确**(地板/顶档闸/升档全按设计,4K 稳),
但 P11-239(撤 20s 急救线)与 P11-241(守档地板对齐)**在这两场里都没被真正踩到**——
它们只在「缓冲 11s 左右 + est 被砸塌」的临界带才起作用。**不能据此宣布局部通过。**

### §47.3 顺带一个观察:`meas` 是**移动的目标**,不是口径噪声

同一 itag(315)同一视频,不同片段的段大小 9.7~23.1MB(好网络场均值 17.5MB/段 = 26.6Mbps,
临界场均值 12.3MB/段 = 18.7Mbps);逐段核过 `contentLen == bytes`,**没有早停截断**。
即这是 **VBR 视频的镜头差异**,不是测量误差。后果:档位门槛 `need = min(declared, meas)`
**随镜头移动** —— §45.7 那次「门槛从 15.7M 涨到 18.7M」正是它。判「这一场稳不稳」不能只看一个门槛值,
要看`need` 与 `est` 的相对走势;`sel=` 行已经把两者都打全,够用。

## §48 P11-243:2026-10-11 真机「没有升好」—— 4K 被两道测量闸拦下,而两道闸的基准都是**声明码率**

> 触发:用户「看下日志 没有升好」。日志 `logs_live_20261011_210610.log`
> (**XQ-EC72 手机,dev.r2187**,视频 **`DwWwXEeiumg`**(换了个视频),起播 21:02:20 `startPos=0`)。
> 只判读。

### §48.1 事实:自动档停在 1440p,4K 被拦

```
21:02:28.437  SABR 起播,selected=itag298(720p),videoTracks=14(自动)
21:03:17.570  upshift held (P11-222 15s): itag299(1080p) bufS=9s < 15s
21:03:18.158  upshift 1080p(冷启动梯子)
21:03:21.501  upshift 1440p(冷启动梯子)
21:03:43.988  解码器 → 1440(上屏)
21:04:45.877  ★ top-tier gate refused: itag315 declared=27453K sustained=21808K < 需要=30198K (est=20918K)
21:05:09.445  ★ 容量闸单独拦下(**无声**):sel=1 bufS=15.0 bw=22811K sus=31561K cap=21007K
                 —— 此刻 sus 31.561M ≥ 30.198M(顶档 sustained 闸**已过**),卡的是
                 capacityGateFail:`required 27453488 > max(est 22811K, cap 21007K)`
21:05:12.253  用户手切:点清晰度 点=315 '2160p' 现播档=308        ← 用户自己切的
21:05:26.091  chunk completed: media itag=315 bytes=20086266 sel=0(2160p)  ← 手切后正常入队
(到日志尾 21:06:10 无降档、无 stall)
```

### §48.2 真因:两道闸的基准都是「声明码率」,而它**本场虚高 1.26~1.51×**

本场同视频的校准行(`tier need calibrated`):

| 档 | declared | meas(实测交付) | 虚高 |
| --- | --- | --- | --- |
| 720p(302) | 3572455 | 2362175 | **1.51×** |
| 1440p(308) | 14317480 | 11333313 | **1.26×** |
| **2160p(315)** | **27453488** | **无(0)** | — |

**315 的 `meas` 恒为 0** —— 因为这个档**从未入队过**(自动段里 `itag=315` 的 `MEDIA_END` /
`chunk completed` 一条都没有),而 `tierNeedBps` 在 `meas ≤ 0` 时**退回 declared**。
于是顶档所有门槛都立在一个虚高 1.3~1.5× 的峰值声明上:

- 顶档 sustained 闸门槛 = `27453488 × 1.1 = 30.198M`(而非按实需 ≈ 21.7M 的 23.9M)
- 容量闸门槛 = `required = 27453488`(而非 ≈ 21.7M)

若用「同族邻近档实测折算」:315/308 的码率比 = 27453488/14317480 = **1.917**,
而 `meas(308)=11333313` ⇒ 315 的实需估计 = **21.7M**。拿它过闸:
容量闸 `21.7M ≤ max(est 22.8M, cap 21.0M)` **过**、sustained 闸 `21.7×1.1=23.9M ≤ sus 31.6M` **过**
⇒ **本该在 21:05:09 就升上去**。

### §48.3 供给其实够 —— 手切后立刻验证

| 场次 | 在播档 | 实测交付(逐笔 REAL 求和) |
| --- | --- | --- |
| 自动段(21:02:28~21:05:12,82.15s) | 1440p | 199.1MB ⇒ **19.4Mbps** |
| 手切段(21:05:12~,43.94s) | **4K** | 162.0MB ⇒ **29.5Mbps** |

同一个网络、同一台机,手切 4K 后交付 **29.5Mbps**,而 4K 档实需(按同族折算)≈ 18~21.7M
⇒ **4K 跑得动**(手切后 21:05:26 解码器到 2160,到日志尾 44 秒无降档)。
而**在 1440p 上怎么测都只有 ~20M**(`cap` 20.5~21.0M、`est` 20.9~22.8M)。

### §48.4 这是 §24 那个「鸡生蛋」在顶档上的复现

**服务端按当前 selectedFmts 的节奏供流** ⇒ 在 1440p 上测到的 20M 是「**1440p 的供流节奏**」,
不是网络能力;拿它去证明「买得起 27.45M 的 4K」**结构上不可能**。§24 当年用「满缓冲试探
(trial upshift)」打破它,但**顶档被明确排除在试探之外**(「×1.1 顶档闸与起播 stall 冷却**不试探**」,
§19 起播死循环 / §20 4K 死亡行军两道防线)⇒ 4K 只剩 gated 路径,而 gated 路径的基准又恰恰是
那个**从未被实测校准过**的声明码率。**这是一个闭环:进不去 ⇒ 测不到 ⇒ 门槛按峰值立着 ⇒ 更进不去。**

对照:上一场(`logs_live_20261011_205124.log`)能升上去,只是因为那场网络富余到
`bw=82~92M`、`sus=95~114M` —— **即使被 pacing 压过,仍然超过 30.2M 的门槛**。网络一旦回到 20M
量级,同一套判据就再也放不进 4K。

### §48.5 附带缺口:容量闸单独触发时**没有任何日志**

21:05:09 那次拒绝只留下 `sel=` 那一行(`sus` 已过闸),`capacityGateFail` 单独成立时**不打点**
——这正是本仓反复吃过亏的「无声的安静」(P11-194 的教训)。判「为什么没升」时只能靠推理。

### §48.6 候选修法(未实施,待拍板)

| # | 候选 | 依据 | 代价 / 反证 |
| --- | --- | --- | --- |
| ① | **同族折算**:`tierNeedBps(f)` 在 `meas(f) ≤ 0` 时,用**同编码族中已有实测的档**按码率比折算(如 315 ← 308 × 1.917),而不是直接退回 VBR 峰值 | 本场可算出 21.7M ⇒ 两道闸都过,本该升上去;属**测量修正**,不新增试探机制 | 折算比例是启发式;若折算偏低 ⇒ 进了 4K 又饿(由水位急救兜底,代价一次切档);需限定「同族 + 只降权不抬权(仍 `min(declared, …)`)」 |
| ② | **给顶档开受控试探**:允许一次「满缓冲试探」进 4K,护栏比普通试探更严(缓冲 ≥ 25s + 仅一次 + 失败即 180s 冷却 + 本会话不再试) | 直接打破鸡生蛋;§24 的 trial 机制现成 | 正面撞 §19/§20 两道防线,必须逐条论证护栏够严,否则回到「4K 死亡行军」 |
| ③ | **补日志**:`capacityGateFail` 单独成立时打点(一次性),把 `required / est / cap / need 来源(declared or meas)` 全打出来 | 现在「为什么没升」是无声的 | 零行为风险 |
| ④ | 顶档 sustained 闸门槛也改用折算后的 need(与 ① 配套) | 现在门槛 30.198M 是按峰值算的 | 同 ① |

### §48.7 验收 / 否证线(P11-243,若采纳 ①+③)

- **验收**:①`DwWwXEeiumg` 这类「4K 声明虚高且从未入队」的场,自动档应能在 `est ≈ cap ≈ 20~23M`
  时升上 4K(`upshift reseed → 27453488`);②日志出现容量闸的拒绝/放行打点,并带 `need` 来源;
  ③升上去后 **水位不塌**(4K 交付 ≈29.5M > 实需 ≈21.7M)。
- **否证**:①折算把 4K 放进去了却立刻饿 ⇒ 折算比例失真,退回 ②(受控试探)重议;
  ②`min(declared, 折算)` 反而抬高了某些档的门槛 ⇒ 违反「只降权不抬权」,实现错。

### §48.8 「升 1440 与升 2160 是不是一套判决」—— 同一套基链 **+ 顶档附加闸**;而 2160 过不去的唯一原因是**基准没被校准**

**判据确实是同一套基链**(候选循环里对所有候选一视同仁):逐级爬 → 冷却/排除 → 缓冲地板 →
`capacityGateFail(required > max(est,cap))` → `sustainedGateFail`。
**但顶档另挂五道附加闸**(都是为 §19/§20 立过的防线,不是随手加的):

| 附加项 | 非顶档 | 顶档(≥2160) |
| --- | --- | --- |
| 升档缓冲地板 | 15s(P11-222) | **20s**(P11-225) |
| sustained 闸 | `sustained ∈ [0, required)` 才拦 | **再叠 `sustained < need×1.1`**(P11-194) |
| 满缓冲试探(trial) | 可绕过容量/持续闸 | **明确不许试探**(§19 起播死循环 / §20 死亡行军) |
| 起播 stall 后冷却 | 无 | 3min 不进候选 |
| 被降出后冷却 | 90s | 90s **+ `excludeTrack` 180s**(§17) |

**所以真正让 2160 过不去的不是「附加闸太严」,而是它的 `need` 基准没被实测校下来** ——
低档有 `meas` 兜底,顶档没有,而顶档偏偏是唯一不许试探的档:

| | 1440p(308) | 2160p(315) |
| --- | --- | --- |
| declared | 14317480 | 27453488 |
| `meas`(实测交付) | **11333313(有)** | **0 / 缺失** |
| `need = min(declared, meas)` | **11333313**(实测兜底) | **27453488**(退回声明) |
| 容量闸要求 `required ≤ max(est,cap)` | 11.33M | 27.45M |
| 当时 `est / cap` | 22.8M / 21.0M | 22.8M / 21.0M |
| 结果 | **过**(≈2.0× 富余) | **差 20~30%** |

⇒ **同一套判据、同一个 `est`,唯一差别是基准可不可信**:1440p 的声明虚高(1.26×)被 meas 修正掉了,
2160p 的虚高(按同族比例 1.26~1.51×)没有 ⇒ 若同样修正,`need ≈ 18.2~21.8M ≤ est 22.8M` ⇒ **过**。
这正是 §48.6-①(同族折算)要补的那一格:**判据不动,把基准修对**。

### §48.9 「1440 改基准了吗」—— 没有单独改;它是**统一口径**,而且**首次升进任何档时都还没被校准**

`tierNeedBps(f) = min(declared, meas)`(P11-200)**对所有档一律生效**,不是给 1440 单开的口子。
它的**生效条件是「该档入队过」**——`getMeasuredBitrateBps` 要求该 itag 有 `≥ MEASURED_MIN_SEGS(3)`
段挂账 **且** 已解出 INIT metadata;没进过的档两条都不满足 ⇒ `meas = -1` ⇒ **退回 declared**。

⇒ **「首次升进某一档」时,该档的 `meas` 必然是 0(还没进过)⇒ `need = declared`(VBR 峰值)。**
这一点对 1440 与 2160 **完全一样**。区别只在算术:

| | 1440p(308)首次 21:03:21 | 2160p(315)21:05:09 |
| --- | --- | --- |
| `need`(= declared,峰值) | **14.32M** | **27.45M** |
| 当时 `est / cap` | ≈15.2M / — | 22.8M / 21.0M |
| `required ≤ max(est,cap)` | 14.32 ≤ 15.2 ⇒ **过**(擦边) | 27.45 > 22.8 ⇒ **卡住** |

⇒ **能不能过,就是「本档峰值声明」对「当时 est」的算术**:低档的峰值本来就低(14M),落在 est 之下,
所以碰不到这道线;顶档的峰值高(27.45M),必然撞上。

**校准(meas)的作用发生在「入队之后」**,而且很剧烈 —— r2186 真机实证:

```
15:53:01.539  top-tier gate refused: itag315 declared=31796K sustained=34658K < 需要=34976K   ← 入队前:need=声明峰值
                (sus 34658 vs 34976 —— 差 0.9% 被拒)
15:54:21.199  tier need calibrated: itag315 declared=31796867 meas=15734312 → need=15734312  ← 入队后
              ⇒ 顶档 sustained 门槛从 34976K 掉到 17308K(×1.1)、容量闸 required 从 31797K 掉到 15734K
                —— **降幅 50%**
```

⇒ **「第一次」永远是各档最难的一次;而顶档是唯一卡死在「第一次」的档**:它不许试探(§19/§20),
又没有任何机制能给它一个入队前的可信估计,于是门槛就永久停在峰值上。
§48.6-①(同族折算)补的正是这一格:**给「第一次」一个可信的估计**。

### §48.10 用户更正「应该实测修正跟其他一样」—— 核到根:**顶档是唯一进不去「预取通道」的档**

用户指出 §48.9 的说法不对:不该把 2160 的事说成「第一次难免」，**而应该让实测修正对它跟其他档一样生效**。
按这条去核代码,找到确切的那道门:低档有一条「入队前先拿到该档段」的现成通道 —— **预取**
(`DefaultSabrChunkSource.maybePrefetchNextTier`,P11-130);**顶档被这道通道自己的闸挡住**。

| 档 | declared | 预取闸要求 `declared ≤ 0.8 × est`(PREFETCH_BW_MARGIN_PERMILLE=800) | 本场 est | 日志是否预取 |
| --- | --- | --- | --- | --- |
| 1080p(303) | 5817746 | est ≥ **7.3M** | 12~22M | **✓** `21:02:33.919 prefetch: 候选档 itag303` |
| 1440p(308) | 14317480 | est ≥ **17.9M** | 19.34M @21:03:21 | **✓** `21:03:21.500 prefetch: 候选档 itag308` |
| **2160p(315)** | **27453488** | est ≥ **34.3M** | 峰值 22.8M | **✗ 一次都没有** |

⇒ **预取闸对顶档比升档闸本身还严 14%**:升档闸要 `sustained ≥ 27.45×1.1 = 30.20M`,
预取闸要 `est ≥ 27.45/0.8 = 34.32M`。于是存在一个 `est ∈ [30.2M, 34.3M)` 的**空隙**:
**升档闸已经过了,预取闸还过不了**;等 est 真到 34.3M 时早就够升档了 —— 预取对顶档永远慢一步。
低档没有这个空隙(它们的 declared 远低于 est,两道闸都轻松过)。

**第二处缺陷(纯 bug)**:`maybePrefetchNextTier` 里 `if (!prefetchedTiers.add(nextItag)) return`
把**登记写在带宽测试之前** ⇒ 第一次评估失败(本场 21:04:45 那次,唯一一次 `bufS ≥ 20s` 的窗口)
之后该档**本场永不再试**,而且**没有日志**。即:

```
21:04:45.890  bufS=26.4(≥ PREFETCH_MIN_BUFFERED_US 20s)  → 评估预取 315
              bw=20918K ⇒ 27453488 > 20918K×0.8=16.7M ⇒ return(不预取)—— 但 315 已被登记
21:05:03.494  bufS=11.9 < 15s ⇒ 撤销线(此后无机会)
```

⇒ `meas(315)` 全场 0 ⇒ `tierNeedBps(315)` 退回峰值声明 ⇒ 两道测量闸按 27.45M 立着 ⇒ 进不去。
**链路闭合,且全部可证。**

**修法(零特例,即用户要的「跟其他一样」)**:

1. `prefetchedTiers.add()` 移到带宽测试**之后**(失败可重试);
2. 预取闸**不再要求「已经买得起」** —— 它的本意就是「提前把下一档的 init+段取回来以便测量/秒切」,
   拿「已买得起」当准入等于把测量变成升档的前提(鸡生蛋)。余量改用既有的
   `TRIAL_MAX_OVER_CAPACITY_PERMILLE = 1500`(1.5×)口径 ⇒ 315 只要 `est ≥ 18.3M` 即可预取,
   本场 21:03:40 之后 est 多在 18~22M ⇒ **会预取到** ⇒ `meas(315)` 变真 ⇒ `min(declared, meas)`
   这条**既有**修正对 2160 自动生效。

**必须先说清的前提**:预取是靠「下一笔请求捎带」实现的(`prefetch: 候选档 itagX 随下一请求预取`)。
本场缓冲长期满、loader 空闲,**21:02:33 预取的 303 直到 21:03:20 才随请求发出(隔 47s)** ——
所以「修好闸」不保证「立刻拿到 meas」,只是把**不可能**变成**可行**。若要**保证**顶档在入队前有实测,
还需要给预取一条不依赖「下一笔请求」的独立通道,或退一步用同族折算(§48.6-①)。

## §49 P11-244 实施:让顶档走与其他档相同的「预取→实测」通道(用户拍板 A)

> 承接 §48.10。用户选定 **A**(修 ①②),不要同族折算那种特例。

### §49.1 改动(两处 + 一处取证)

```diff
- if (!prefetchedTiers.add(nextItag)) return            // ① 登记写在带宽测试【之前】
+ if (nextItag in prefetchedTiers) return
  val nextBitrate = ...
  val bw = ...
- if (bw <= 0L || nextBitrate > bw * PREFETCH_BW_MARGIN_PERMILLE / 1000L) return   // ② 800 = 要求 ≤0.8×
+ if (bw <= 0L || nextBitrate > bw * PREFETCH_MAX_OVER_EST_PERMILLE / 1000L) { …取证日志…; return }
+ prefetchedTiers.add(nextItag)                          // ① 成功才登记
  fetcher.prefetchFormat(nextItag)
```

1. **登记移到带宽测试之后**:失败⇒**可重试**(此前「一次失败 = 本场永不再试」,且无日志)。
2. **余量 800 → 1500**(常数改名 `PREFETCH_BW_MARGIN_PERMILLE` → `PREFETCH_MAX_OVER_EST_PERMILLE`,
   与升降档侧 `TRIAL_MAX_OVER_CAPACITY_PERMILLE = 1500` 同值口径):允许「看起来超估 1.5×」的候选
   **先取回来测**。旧口径等于要求「已经买得起才许预取」⇒ **把测量变成升档的前提**,而升档闸又读这份测量
   ⇒ 鸡生蛋;对顶档更致命(见 §48.10 的 14% 空隙)。
3. **取证日志**:`prefetch held (P11-244 带宽闸): itag315(2160p) declared=27453K > est=20918K×1.5 …`
   (按 itag 一次性)——这道闸此前一声不响,P11-194 同款教训。

### §49.2 预期(真机验收口径)

| 观测点 | 改前(dev.r2187,`210610`) | 改后应看到 |
| --- | --- | --- |
| `prefetch: 候选档 itag315` | **0 次**(全程) | 出现(est ≥ 18.3M 即可) |
| `prefetch held (P11-244 …)` | 不存在(无此日志) | 若当时 est 太低会出现,且之后**会重试** |
| `meas(315)` | 恒 0 ⇒ `tierNeedBps` 退回 27.45M 峰值 | **变真**(≥3 段后)⇒ `tierNeedBps = min(declared, meas)` |
| 顶档两道闸 | 容量闸 `27.45M > max(est 22.8M, cap 21.0M)` ⇒ 拒 | `need` 落到 ≈21M ⇒ 容量闸可过 |
| 自动档档位 | 停在 1440p,需手切 | 应能自动升到 2160 |

### §49.3 说清的前提(不保证项)

预取靠「下一笔请求捎带」(`prefetch: 候选档 itagX 随下一请求预取`)。本场缓冲长期满、loader 空闲
—— **21:02:33 预取的 303,直到 21:03:20 才随请求发出(隔 47 秒)**。所以本轮把「**不可能**」变成
「**可行**」,但不保证入队前一定拿到 meas。若真机仍拿不到,再议 B(给预取一条不依赖「下一笔请求」
的独立通道)。

### §49.4 否证线

- ①`PREFETCH_MAX_OVER_EST_PERMILLE=1500` 导致预取 4K 大段(单段 10~23MB)把正在播的档挤饿
  (症状:`bufS` 在预取窗口内下跌 / 出现 stall)⇒ 回调余量或给顶档预取加段数上限;
- ②改动后低档行为变化(它们本来就过闸)⇒ 说明 ① 的登记顺序改动影响了「只预取一次」语义,需复查
  (成功的档仍只预取一次:`add` 只在成功路径)。

### §49.5 P11-245 真机验证(dev.r2188,`logs_live_20261012_000032.log`)—— **三条改动同场开火**

| 判据(§49.2) | 改前(dev.r2187 `210610`) | 改后(dev.r2188 `000032`) |
| --- | --- | --- |
| `prefetch: 候选档 itag315` | **0 次**(全程) | **✓** `23:58:35.818` |
| `tier need calibrated: itag315 …` | **无**(meas 恒 0) | **✓** `23:59:05.342 meas=25368808 → 声明虚高 **1.0×**` |
| `meas(315)` | 恒 0 | **23.9~25.4M** |
| 自动档 4K 上屏 | 无(停在 1440p,要手切) | **✓** `23:58:39.492` 升 4K、`23:59:14.376` 解码器 2160 |
| 降档 | — | **0 次**;仅 1 条 `est-hysteresis downgrade held` |

**守档闸的首次实战(P11-237/240)**:

```
00:00:10.197  est-hysteresis downgrade held (P11-237/240 缓冲标准): itag315(2160p)
              bufS=12s ≥ floor=8s (=本档水位急救线,P11-240:不再叠升档地板)
00:00:10.206  sel=0 bufS=15.8 bw=19363K sus=32868K cap=33241K meas=25060K
```

那一刻 `need = min(26.64M, meas 25.06M) = 25.06M` ⇒ 滞回门槛 `×0.85 = 21.3M`,
而 `est = 19.36M` **确实在线下** —— 没有这道闸就降档了。这是 P11-237 立论(§41)的正面兑现。

**本场不是富余场**:`bw` 19~43M、`cap` 33.2M、`sus` 32.6M、4K 实需 25.4M ⇒ **余量约 1.3×**,
正是设计要覆盖的临界带(对照 dev.r2187 那场 82~92M,`hold` 从未触发)。到日志尾
(`00:00:14.760 sel=0 bufS=18.3`)仍在 4K,**零降档、零 stall、零冷却**。

## §50 P11-246:2026-10-12 TV 真机「自动没升 4K」—— **声明峰值虚高 7~11 倍,两道闸都骑在它上面**

> 触发:用户「看下最新日志 TV 为什么没升」。日志 `logs_live_20261012_001333.log`
> (**BRAVIA AE2,dev.r2188 = P11-244 已入包**,起播 00:08:49,00:13:15 回主页)。只判读。

### §50.1 事实

```
00:08:49.914  startup lock 720p
00:09:40.098  upshift 1080p(冷启动梯子)
00:09:42.258  prefetch: 候选档 itag308(1440p)                      ← 预取通道对 14×40p 正常
00:09:43.045  trial upshift (buffer-full probe) → itag308(1440p)   ← 试探路径放行 1440p
00:09:44.018  ★ prefetch held (P11-244 带宽闸): itag315(2160p) declared=46487K > est=26239K×1.5
00:09:44.022  ★ top-tier gate refused: itag315 declared=46487K sustained=20525K < 需要=51136K (est=26239K)
00:10:20.832  解码器 → 1440(上屏)
00:12:15.343  「点清晰度」→ 用户手切;PlaybackInfo selected=itag315 videoTracks=1(单轨锁档)
00:12:20.880  解码器 → 2160;00:12:21.771 video size: 3840x2160        ← 4K 手切即上屏
（到 00:13:14 回主页:零降档、零 stall）
```

### §50.2 真因:这个视频的声明码率是「峰值」且**虚高 7~11 倍**

| 档 | declared | meas(实测交付) | 虚高 |
| --- | --- | --- | --- |
| 720p(302) | 7140372 | 1269690 | **5.6×** |
| 1080p(303) | 10750513 | 3574002 | **3.0×** |
| 1440p(308) | 26641129 | 6309451 | **4.2×** |
| **2160p(315)** | **46487410** | **进不去 ⇒ 无** | **(手切后实测只有 3544K→5493K ⇒ 虚高 ≈7~11×)** |

自动档的链路(与 §48 同一个「第一次」闭环,但倍数放大):

1. 315 从未入队 ⇒ `meas(315)=0` ⇒ `tierNeedBps(315)` 退回声明 **46.49M**
2. **顶档 sustained 闸**要 `sustained ≥ 46.49×1.1 = 51.14M`,而实测 `sus=20.5M`、`est=26.2M` ⇒ 拒
3. **预取闸**(P11-244 放宽到 1.5×)要 `est ≥ 46.49/1.5 = 31.0M`,而本场 est 只有 **19.8~26.2M** ⇒ 拒
   (我这次加的取证日志把它打出来了:`prefetch held (P11-244 带宽闸) … declared=46487K > est=26239K×1.5`)
4. ⇒ 4K 拿不到预取 ⇒ `meas(315)` 永远起不来 ⇒ 门槛永远按 46.49M 立着

**而 4K 在这台电视上根本不吃力**:手切后立刻实测 `meas=3544K → 5493K`(实需 **~3.5~5.5M**),
交付 **47.9Mbps**,到离开播放器**零降档**;而且这个视频的 4K 段很小(2.1MB / 0.77MB / 4.2MB / 8.0MB,
不是手机那场的 10~23MB)⇒ 预取代价也低。

⇒ **手机那场的声明虚高只有 1.3~1.5×,1.5× 的预取余量够;这场虚高 7~11×,1.5× 就不够了。**
固定倍率的余量挡不住「峰值虚高倍数本身在变」这件事。

### §50.3 附带发现:手切那一场的实测**不会带进自动会话**

- 手切(单轨)会话里 `meas=23000K`(手机场)/`meas=5493K`(TV 场)都在 `sel=` 行上看得见,
  但**从不出现 `tier need calibrated` 行** ⇒ `tierNeedBps` 在该会话根本没被调用
  ⇒ 与 §41 早记过的「手切建单轨组、判据链空转」一致(手切不走 HeightAware 判据链)。
- 而 `meas` 挂在 `SabrMediaFetcher.measuredTracks`(per-session 字段,`SabrMediaFetcher` 在
  `PlayerScreen`/`MobilePlayerScreen` 每场会话新建)⇒ **手切测到的实测不会带进下一场自动会话**。
- ⇒ 自动会话**每次都从头攒 4K 的实测**,而它又进不去 ⇒ 「第一次」闭环是**每场都要重走一遍**的。

### §50.4 候选修法(未实施,待拍板)

| # | 候选 | 依据 | 代价 / 反证 |
| --- | --- | --- | --- |
| ① | **同编码族折算**:`meas(f) ≤ 0` 时,用同族**已有实测**的档按「声明比」折算该档的 need(仍 `min(declared, …)` 只降权不抬权) | 本场:308 declared 26.64M / meas 6.31M ⇒ 315 ≈ 46.49×6.31/26.64 = **11.0M** ⇒ 预取闸 `11.0M ≤ 26.2M×1.5` **过** ⇒ 会预取 ⇒ 实测变真;手机场同理(315 ≈ 21.7M,真需 25.4M,略保守但够) | **是估计不是实测**;族内虚高倍数并不一致(本场 3.0×~5.6×)⇒ 只能算数量级;偏高 ⇒ 进 4K 后饿(由水位急救兜底);偏低 ⇒ 门槛偏松(需配合 `min(declared,…)` 与既有的顶档闸) |
| ② | **预取彻底脱离码率闸**:只看缓冲 ≥20s(P11-197/244 的线)+ 撤销线 15s,不再比 `declared` | 预取的本意就是「先取回来测」,拿「已买得起」当准入是鸡生蛋本身 | 可能预取真喂不动的档(白吃带宽);本场 4K 段小代价低,但手机那场单段 10~23MB ⇒ 需给顶档预取加段数上限 |
| ③ | 顶档 sustained 闸的基准也改用 ① 的折算值 | 现在门槛 51.14M 是按 46.49M 峰值算的 | 同 ① |

### §50.5 验收 / 否证线

- **验收**(若采纳 ①+③):TV 同类视频(声明虚高 3~11×)自动档应能升到 2160;日志出现
  `prefetch: 候选档 itag315` 与 `tier need calibrated: itag315 … (声明虚高 N×)`,且 N 与同族一致。
- **否证**:①折算把 4K 放进去后立刻饿(水位急救连开两枪以上)⇒ 折算偏高,退回 ②/②+段数上限;
  ②预取 4K 把正在播的档挤饿 ⇒ 加段数上限。

### §50.6 追问「是不是单位问题 Mbps / MB·s⁻¹」—— **不是;app 自己的日志写明这是 `VBR PEAK`**

用户怀疑 `declared` 与 `meas` 差着 8 倍(bits vs bytes)。三条反证:

**(1) 倍数不一致** —— 单位混淆会给出**全档同一个**倍数(8×);实测每个档都不同:

| 档 | declared(peak) | meas(实测平均) | 比 |
| --- | --- | --- | --- |
| 720p(302) | 7140372 | 1269690 | 5.6× |
| 1080p(303) | 10750513 | 3574002 | 3.0× |
| 1440p(308) | 26641129 | 6309451 | 4.2× |
| 2160p(315) | 46487410 | 7263000(手切场末值) | **6.4×** |

**(2) `meas` 一侧手算复核**(TV 手切场):

```
16 个 4K 段合计 78.77MB;avgSegMs = duration/endSegNum = 2049700/384 = 5338ms
手算 = 78.77MB×8/(16×5.338s) = 7.74 Mbps
app 报 meas = 7263K = 7.26 Mbps      ← 同一量级(差值是统计时点:末值仍在累积)
```
⇒ `bytes×8000/(segs×avgSegMs)` 的算式与单位自洽(等于 bits×1000/时间ms = bps),**没有 8 倍错位**;
逐段也核过 `contentLen == bytes`(无早停截断污染分子)。

**(3) 决定性的一条 —— app 自己打了警告**(`logs_live_20261012_001333.log:1042`):

```
W YtResolver: declared falls back to VBR PEAK (itagItem 缺失,无 averageBitrate):
              itag=315 2160p codec=vp9 peak=46487K → ABR 门槛/重锚将按此假数据判(P11-153;vp9 轨常见)
```

即 **46.49M 是「VBR 峰值」,而且程序**知道**它是回落值(P11-153 早就立了这条警告)。** 差距是
**峰值 vs 平均**,不是单位。旁证:另一个视频(手机场 `DwWwXEeiumg`)的 315 校准出来是
**「声明虚高 1.0×」** —— 声明也可以是准的,虚高只出现在 itagItem 缺失、回落峰值的视频上。

### §50.7 由此得到的更干净修法:**用同族的「实测/声明」比例去修正,而不是拿峰值当平均**

既然程序**自己知道**这次是峰值回落(`falls back to VBR PEAK`),那么「实测修正」可以对**任何 meas 缺失的档**
一视同仁地做 —— 用**同编码族里已经测出来的比例**换算:

```
修正后的 need(315) = declared(315) × meas(同族档) / declared(同族档)
TV 场:308 的比例 = 6309451/26641129 = 0.237 ⇒ 315 ≈ 46487410×0.237 = 11.0M(真值 7.3M,偏保守)
手机场:308 的比例 = 9724568/13333467 = 0.729 ⇒ 315 ≈ 26635452×0.729 = 19.4M(真值 25.4M,偏乐观)
```

- **不是给顶档开特例**:规则是「本档 meas 缺失 ⇒ 借用同族实测比例」,任何档都适用;
- **仍是 `min(declared, 修正值)` 只降权不抬权**(P11-200 口径不变);
- 精度有限(族内峰值/平均比并不一致:本场 3.0×~6.4×)⇒ 只作数量级估计,残余误差交给既有的顶档闸
  与水路急救兜底。

## §51 P11-247 实施:「初次」按同族实测比例折算档位实需(用户拍板)

> 用户口径:**「改吧,但是只针对初次,按实测修正」** —— 即 §50.4-①/§50.7,但明确限定**只作用于初次**。

### §51.1 改动(`tierNeedBps` 一处 + 新锚档助手)

```diff
  val meas = …getMeasuredBitrateBps(itag)
- if (meas <= 0L) return declared          // 原口径:证据不足即退回 VBR 峰值声明
+ if (meas <= 0L) {                        // P11-247:初次(本档无实测)⇒ 借同族实测比例折算
+   val anchorIdx = borrowedNeedAnchorIndex(f)          // 同族 + 有实测 + 声明可用;取高度最接近者
+   if (anchorIdx < 0) return declared                  // 找不到锚 ⇒ 仍退回声明
+   val borrowed = declared * anchorMeas / anchorDeclared
+   return minOf(declared, borrowed)                    // 只降权不抬权
+ }
  val need = minOf(declared, meas)          // 有实测 ⇒ 原口径一字未动
```

**锚档规则**(`borrowedNeedAnchorIndex`):

| 项 | 口径 | 理由 |
| --- | --- | --- |
| 同族 | `codecFamilyOf` 相同(vp9/av01/avc/hevc) | 峰值/平均比是**编码侧属性**,同 codec 最有参考价值(真机:同族内 0.179/0.333/0.237,跨族差得远) |
| 有实测 | `meas > 0` 且 `declared > 0` | 锚必须自己是被量过的 |
| 选哪个 | **高度最接近**者;平手取**实测段数更多**者 | 越同分辨率编码配置越近;段数多 = 样本更成熟(`meas` 是运行累积量,刚过 3 段偏低估) |
| 不做 | 不抬权、不动有实测的档、不跨族、不看冷却表 | 冷却与否不影响「这一档真实要多少」 |

**日志**(按 itag 一次性):
`tier need borrowed (P11-247 同族实测折算·仅初次): itag315(2160p) declared=46487410 × 0.237 (锚 itag308(1440p) meas=6309451/declared=26641129) → need=11017000`

### §51.2 口径变化要记账

`tierNeedBps` 是**多处共用**的基准(候选循环的 `required`、顶档 `topTierNeed`、水位急救闸 B 的
`curBitrateForGate`),所以本轮改动的影响面:

| 受影响的判据 | 「初次」时的变化 | 有实测时 |
| --- | --- | --- |
| 顶档 sustained 闸(`sustained < need×1.1`) | 门槛从「峰值×1.1」降到「折算值×1.1」(TV 场 51.14M → **12.1M**) | 不变 |
| 容量闸(`required > max(est,cap)`) | 同样降到折算值 | 不变 |
| 水位急救闸 B 的 `measCoversTier`(要求 `meas ≥ curBitrateForGate`) | 基准变低 ⇒ **更容易成立 ⇒ B 更常 suppress**(降档更少) | 不变 |
| est 滞回(C)的当前档门槛(`need×0.85`) | 同样变低 | 不变 |

⇒ **净效果:凡是「本档还没有实测」的时刻,门槛都从事先不可知的峰值回到一个可测的数量级**;
一旦本档有了实测,一切回到 P11-200 原口径。

### §51.3 预期(TV 场回算)

| 项 | 改前 | 改后 |
| --- | --- | --- |
| `need(315)` | 46487410(峰值) | `46487410 × 6309451/26641129 = **11017000**`(真值 7.26M,偏保守) |
| 顶档 sustained 闸门槛 | 51.14M(实测 sus 20.5M ⇒ 拒) | **12.1M**(sus 20.5M ⇒ **过**) |
| 预取闸(1.5×est) | 要 est ≥ 31.0M | 要 est ≥ 7.35M(本场 19.8~26.2M ⇒ **过**) ⇒ 会预取 315 ⇒ 实测变真 |
| 容量闸 | 46.49M > 26.2M ⇒ 拒 | 11.02M ≤ 26.2M ⇒ **过** |

⇒ 电视上这类「声明虚高 3~6×」的视频应当能自动升 4K。

### §51.4 验收 / 否证线(P11-247)

- **验收**:①日志出现 `tier need borrowed (P11-247 …)`,锚与比例可读;②TV 同类视频自动档能升到 2160;
  ③升进去后本档实测生效,日志转为 `tier need calibrated (P11-200 …)`,此后不再出现 borrowed 行。
- **否证**:①升进去立刻饿(水位急救连开两枪 / 出 stall)⇒ 折算偏乐观,改为「同族里**比例最高**(最保守)
  的档」作锚,或回到 §50.4-②(预取脱闸);②折算把某些档门槛压得过低导致频繁横跳 ⇒ 加下限(如
  「折算不得低于声明 × 0.1」)需另议;③低档出现不该有的行为变化 ⇒ 它们的实测早就成熟,borrowed 行
  应只在 session 极早期出现一次,频繁出现即为 bug。

## §52 P11-248:2026-10-12 TV 真机验证(dev.r2190)—— **自动升 4K 并上屏,首次**;但「只针对初次」的语义要更正一句

> 日志 `logs_live_20261012_003218.log`(**BRAVIA AE2,dev.r2190 = P11-247 已入包**,00:28:27~00:32:18)。

### §52.1 结果:通了

```
00:29:09.842  startup(720p)
00:29:12.752  tier need borrowed (P11-247): itag303(1080p) declared=5665356 × 0.325 (锚 itag302 meas=1075169/declared=3306575)
              + 244/243/242/278 各一条(同一锚)                        ← 会话开场「初次」批量折算
00:29:12.754  tier need calibrated: itag302 declared=3306575 meas=1075169 → 声明虚高 3.1×
00:29:58.864  upshift 1080p → 00:30:01.048 upshift 1440p
00:30:06.048  top-tier gate refused: declared=28002K sustained=29674K < 需要=30802K   ← 擦边,差 3.8%
00:30:08.917  ★ tier need borrowed (P11-247): itag315(2160p) declared=28002547 × 0.9787
                 (锚 itag308(1440p) meas=13384743/declared=13675508) → need≈27407000
00:30:08.923  ★ upshift reseed → 28002547 (itag315)                      ← **4K 自动升上去**
00:30:14.611  cleanup dropped formats=[308]
00:30:17.947  ★ tier need calibrated: itag315 declared=28002547 meas=26281309 → 声明虚高 1.1×   ← 本档实测生效
00:30:37.268  ★ video size: 3840x2160                                    ← **4K 上屏**
00:31:44.846  仍是 sel=0(2160p) bufS=41.3 bw=68835K meas=24154K          ← 稳定 ≥67 秒
```

**零降档、零 stall**(全日志 `downgrade`/`buffer-critical`/`stall detected` **0 条**)。

### §52.2 验收对账

| 判据(§51.4) | 结果 |
| --- | --- |
| ① `tier need borrowed (P11-247 …)` 出现,锚与比例可读 | **✓**(开场 5 条 + 315 一条) |
| ② 升进后转 `tier need calibrated (P11-200 …)` | **✓**(315:00:30:08 borrowed → 00:30:17 calibrated) |
| ② 后半句「此后**不再**出现 borrowed 行」 | **✗ 不成立,见 §52.3** |
| ③ TV 自动档升到 2160 | **✓** |

### §52.3 更正一句:语义是「**本档当前没有实测**就借同族」,不是「只在本档第一次」

`00:30:17.950` 又出现了一条 **308 的 borrowed 行**(锚 315),而 308 在 00:30:08 才刚被校准过
(`meas=13384743`)。原因在源码里:

```kotlin
// SabrMediaFetcher 的 P11-92 收尾(切档后清非当前选中格式)
initializedFormats.keys.retainAll { f -> f == audioFormat?.itag || f == videoFormat?.itag || f in pendingRequestItags || f == activePrefetchItag() }
```

而 `getMeasuredBitrateBps` 要求 **`initializedFormats[itag]` 存在**(拿它算 `avgSegMs`)——
所以 `cleanup dropped formats=[308]`(00:30:14.611)一执行,**308 的实测就整体失效** ⇒ 它当场变成
「无实测」⇒ 走 borrowed。**即:离开某档 ⇒ 该档实测失效 ⇒ 下次再评估它就借同族比例。**

- **行为上我认为这是想要的**(cleanup 之后立刻有个可用估计,而不是退回 VBR 峰值),
  且与用户口径「按实测修正」同向;
- 但它与「只针对初次」的**字面**不同(308 已经不是初次了)——**要不要收窄成真·初次,请拍板**:
  - 收窄办法:另存一份「本会话曾校准过的 itag」集合,只有不在集合里的档才走 borrowed;
  - 不收窄的好处:cleanup 之后立刻有估计;坏处:多一次借用量(本场它把 308 的 need 从声明
    13.68M 换成 12.84M,真值 13.38M —— 低 4%,无害)。

### §52.4 这场没验到什么(必须说清)

**这个视频的声明是准的**:308 声明虚高 **1.0×**、315 校准出来 **1.1×** ⇒ borrowed 比例 0.9787,
折算只挪了 **2%**(28.00M → 27.41M)。它确实在 00:30:06 那次擦边拒绝(29674 vs 30802,差 3.8%)之后
把门槛从 30.80M 降到 30.15M 帮忙翻了盘 —— 所以修正**起了作用**,但只是边际一推,
**不是**「把虚高 3~6× 的声明救回来」那种验证。

⇒ **§50 那个声明 46.49M 的视频(或任何虚高 ≥3× 的场次)仍需再测一次** —— 那才是 P11-247 的主场。

### §52.5 续传日志 `logs_live_20261012_003823.log`(同进程,第二个视频)—— 又通了一次,且**验证了锚档规则**

```
00:35:21.519  startup lock 720p:480p@1786085 → 720p@7978074
00:35:24.316  tier need borrowed: itag303(1080p) declared=14290306 × 0.2260 (锚 302)
00:35:24.319  tier need calibrated: itag302 declared=7978074 meas=1802955 → 声明虚高 4.4×
00:36:12.207  upshift held (floor 15s) → 00:36:13 升 1080p → 00:36:14 升 1440p
00:36:18.720  ★ tier need borrowed: itag315(2160p) declared=27620749 × 0.9688 (锚 308 meas=13708483/declared=14150189)
00:36:18.725  ★ upshift reseed → 27620749 (itag315)
00:36:27.879  ★ tier need calibrated: itag315 meas=27455701 → 声明虚高 1.0×
00:36:42.667  ★ video size: 3840x2160          ← 4K 上屏
00:37:49.188  sel=0 bufS=44.1 bw=70081K meas=26544K   ← ≥67 秒,零降档零 stall
```

**这个视频的虚高是分档的**:720p **4.4×**(声明 7.98M / 实测 1.80M)、而 1440p/2160p **1.0×**。
这给了锚档规则一次**可量化的检验**:

| 锚的选择 | 锚比例 | 预测 315 的 need | 315 的实际 meas/声明 = 0.9940 | 误差 |
| --- | --- | --- | --- | --- |
| **高度最接近(1440p,实际采用)** | 13708483/14150189 = **0.9688** | 27.62M × 0.9688 = **26.75M** | 27.46M | **−2.5%** |
| 若改用同族最低档(720p) | 1802955/7978074 = 0.2260 | 27.62M × 0.2260 = **6.24M** | 27.46M | **−77%** |

⇒ **「同族 + 高度最接近」这条锚档规则被真机数据支持**:同分辨率邻档的比例能预测本档(误差 2.5%;
前一个视频是 0.9787 预测 0.9385,误差 +4%),而跨高度借用会差 4 倍以上。
**虚高不是整条梯子一致的**——这正是不该用「全族平均」或「最低档」当锚的理由。

**P11-247 的主场仍未复测**:两场 4K 的折算比例分别是 0.9787 / 0.9688(≈1,几乎没修),
因为这两个视频的 **4K 声明本来就准**。§50 那个 **4K 声明 46.49M、实需 7.26M(虚高 6.4×)** 的视频
需要再放一次,才能验证折算在极端虚高下真能把它救回来。

---

## §53 P11-250:2026-10-12 TV「连续重载」真因 —— UMP 解析层的 headerId 生命周期缺陷(改码前先理逻辑链)

> 触发:用户「检查下最新日志 为什么连续重载,手切 2160 没问题」。
> 日志 `logs_live_20261012_204149.log`(**BRAVIA AE2,3.1.0-alpha.18 / 3100118**,20:22:25~20:41:44;
> 同进程先后三个视频:`S0tsqad4KJY`、`tdK7gxH4aqQ`、`RlVRxMCfdXQ`)。只判读 + 定修法。

### §53.1 事实

```
20:27:25  session1 S0tsqad4KJY(5 格式,最高 1080p)起播 720p(298)
20:28:12  切 298 → 299(1080p);此后 8 分钟零错误、零重载        ← 全程只切一次,平安
20:36:56  SabrDataSource open: seg=132 itag=299 InterruptedException → evict  ← 换视频(非重载)
20:37:42  session3 RlVRxMCfdXQ(14 格式,含 1440p/2160p)起播 720p(302)
20:38:35  302 → 303(1080p)
20:38:37  303 → 308(1440p)
20:38:39  308 → 315(2160p)                                    ← 4 秒内三连切
20:38:40  chunk load error: itag=139 type=media error=dj3: Skipping atom with length > 2147483647
20:39:01  player error code=3003 CONTAINER_UNSUPPORTED → auto-retry #1 @pos=733154ms
20:39:55  303 → 20:39:56 308                                     ← 重载后又爬档
20:39:57~20:40:21  chunk load error: itag=139 … EOFException ×5
20:40:23  player error code=2000 IO_UNSPECIFIED → auto-retry #1 @pos=808658ms
20:40:37  state=ENDED
20:40:41  SABR PlaybackInfo selected=itag315(2160p) videoTracks=1(all=14)   ← 用户手切
20:40:43  init itag=315 + first media chunk itag=315
20:40:45  video size: 3840x2160 → 到日志尾(20:41:44)零错误、bufS 涨到 40s+、meas≈27M
```

**手切干净不是巧合**:`videoTracks=1(all=14)` = 单轨锁档(§41 同源),会话从**第一笔请求起**
白名单就是 `[139, 315]`,**全程不切轨** ⇒ 下面这个缺陷没有触发入口。

### §53.2 真因:被跳过的 MEDIA_HEADER,把视频字节灌进了上一笔响应的残留段

音频段 itag=139 正常是 **60 779 B / 2 chunks**;炸之前它变成了 **2 478 617 B / 114 chunks**。

```
── 20:38:38.197(响应 rn=11,白名单=[139,308])──
MEDIA_HEADER headerId=2 itag=139 seq=74 contentLen=60865      ← 登记进 partialSegments[2]
20:38:39.292  fetch rn=11 … (早停:请求段+后继段已到手,P11-217/218)   ← 响应到此为止
                                                                      ⇒ [2] 成了残留(它永远等不到自己的 MEDIA_END)

── 20:38:39.5(已切档,白名单翻成 [139,315];响应 rn=12)──
20:38:39.571  MEDIA_HEADER headerId=0 itag=139 seq=74 contentLen=60865   ← 新响应的正牌音频段
20:38:39.572  skip ad/unrequested MEDIA_HEADER itag=308 headerId=1 (whitelist=[139, 315])   ← 308 被跳过(hid=1 当时是空的,无害)
20:38:39.801  MEDIA_END headerId=0 itag=139 seq=74 chunks=2 bytes=60865               ← 正确,60865
20:38:40.521  skip ad/unrequested MEDIA_HEADER itag=308 headerId=2 (whitelist=[139, 315])   ← ★ 撞上残留的 [2]
20:38:40.924  MEDIA_END headerId=2 itag=139 seq=74 chunks=114 bytes=2478617             ← ★ 308 的 2.4MB 被记成了 139
20:38:40.931  tfdt relativized: found=1 v0=32143360ms→0 (bytes=2478617)                  ← 按 fMP4 修补这块假音频
20:38:40.932  chunk load error: itag=139 type=media … Skipping atom with length > 2147483647
20:39:01.235  ExoPlayerImplInternal Playback error (同一条 dj3) → Source error → auto-retry
```

cycle 2 是同一形状(残留来自 20:39:55.921 的 `headerId=1 itag=139 seq=81`,被下一笔的
`skip … itag=303 headerId=1` 灌进 2.1MB),只是下游症状从 atom 解析错变成 **EOFException ×5**。

一句话:**`skip ad/unrequested` 分支 `return` 时只跳过了 header,没有清掉同一 headerId 上的残留段;
服务端每笔响应把 headerId 从 0 重排,于是这一笔「被跳过的格式」的 MEDIA 负载,全部追加进了上一笔
遗留的音频段。**

### §53.3 为什么以前没有——早停(P11-217/218)是解锁键

| 签名 | 出现范围 |
| --- | --- |
| `skip` 打到残留 headerId(本缺陷的直接成因) | **只有 2026-10-12 那份,2 次**(正好对应 2 次 auto-retry) |
| `MEDIA_END … itag=139 … bytes=2478617/2155549` | 只有 2026-10-12 |
| `Skipping atom with length > 2147483647` | 只有 2026-10-12 |
| itag=139 media 的 `EOFException` | 只有 2026-10-12(其余各场都是 `IOException: SABR open failed: timeout`,网络,两回事) |
| `MEDIA_HEADER duplicate headerId=`(= 残留存在的直接证据) | **r2159(2026-10-09 11:21)起每份都有;r1873~r2155 全月零出现** |

前三行是对留存全部 **213 份**日志(r1873,2026-09-09 起)逐条追踪 headerId 生命周期的扫描结果。
最后一行是关键:该告警由 **alpha.64(2026-08-09,`5ad6d759`)** 引入,到 r2155 为止**一次没响过**;
r2159 起突然每份都响 —— 而 r2155→r2159 之间落地的正是 **P11-217/218(响应改流式读 + 拿够就停)**。

链路:

1. **alpha.71(2026-08-09)** 加白名单 skip 分支 —— `return` 时不清 `partialSegments[headerId]`,缺陷潜伏。
   当时响应是**整包读完**的,每段都能配上 MEDIA_END,表在响应结束时必空 ⇒ 撞不上。
2. **2026-10-09 P11-217/218** 改成边收边停 ⇒ 响应会被**拦腰截断**,登记了 header 却等不到 MEDIA_END
   的段成了常态 ⇒ 残留从「例外」变「必然」。而且早停判据 `streamNeedSatisfied` **只看请求的那条轨**,
   一笔响应却是 A+V 共用 ⇒ **另一条轨的段经常被主动放弃**,残留几乎每笔都有。
3. **2026-10-11 P11-244** 让服务端开始主动推候选档(`pushed=[139, 302, 303, 308]`)⇒ 白名单外的
   格式被 skip 的次数暴增 ⇒ 撞上残留的概率被放大。
4. **2026-10-12** 三个条件第一次同时命中(残留 id + 被跳的格式 + 恰好落在切轨那一刻)⇒ 连续重载。

⇒ **不是新引入的 bug,是早停上线后被解锁的潜伏缺陷;今天首次真正命中。**

### §53.4 逻辑链:三个 id 空间与各自的生命周期

UMP 解析层有**三个不同作用域的标识**,混用就是这次事故的形态:

| 标识 | 作用域 | 生命周期 | 维护在哪 | 会跨「响应」复用吗 |
| --- | --- | --- | --- | --- |
| **headerId** | **一笔响应内** | MEDIA_HEADER → MEDIA_END | `partialSegments` | **会**——服务端按小 id 池滑动复用(20:27 一场里 hid 0/1/2 反复重现,`duplicate` 告警即此) |
| itag | 整个 SABR 会话 | 会话存续 | `initializedFormats` / `measuredTracks` / `serverPushedVideoItags` | 不会 |
| seq | 一个格式 | 格式存续 | `downloadedSegments` / `bufferedSegments` | 不会 |

**缺陷的形态 = 唯一短生命周期的标识(headerId),被存进了长生命周期的表(`partialSegments` 是 fetcher 字段)。**
LibreTube 同样把它写成字段(`SabrClient.kt:198`),但它是**整包读完再解析**的,响应结束时表必空 ⇒
这个字段的"生命周期"事实上等于"一笔响应"。**BiliMT 把「整包」换成「早停」(P11-217)时,
没把「响应作用域」这个隐含前提一起搬过来。**

### §53.5 不变量清单与冲突清单(改码前逐条核)

| # | 不变量 | 现状 |
| --- | --- | --- |
| **I1** | headerId 的配对必须在**同一笔响应内**闭合 | **已破**:残留跨响应存活 |
| **I2** | 段字节数必须等于 `header.contentLength` | **未校验**——`SabrSegment.length()` 的注释写着「应等于 …(媒体端校验)」,但代码里没有任何校验,只有一行日志 |
| **I3** | 一个段的字节只能来自它自己的 itag | 被 I1 连带破(本次事故) |
| **I4** | 被丢弃(未白名单)的字节不得计入交付量与带宽样本 | **已破且是刻意的**:`recordRealBandwidthSample(readBytes…)` 收的是实读总量,丢弃的 2.4~7.9MB 照进 est(§P11-130 已记) |
| **I5** | 早停只对「请求的那条轨」判定,而响应是 A+V 共用 | **结构如此**——这正是残留常态化的机制 |

互相抵消/冲突的两组:

- **「skip 不登记」× 「早停留残留」**:单独看各自都对(白名单挡广告、早停省往返),
  合起来就是「被跳过的 header 的字节,注入了别人的段」。
- **「白名单 = 选中 + 在途」× 「P11-244 预取推送」**:一边用 `preferredVideoFormatIds` 点名要候选档、
  一边在解析时把它判成 `ad/unrequested` 整段丢弃(`resp summary: req=139 usable=2509428B/7485460B`)
  ——**花带宽买回来再扔**,同时源源不断制造 skip 事件(也正是本次事故的弹药)。
- 同一根因的**另一种丢数据路径**:`duplicate headerId (overwrite)` 会静默丢掉旧的部分段。它是同一
  个「残留」现象的另一面,本次一并由 L1 覆盖。

### §53.6 修法

**L1(治本主刀)—— 把 `partialSegments` 降级为「每笔响应的局部状态」。**
`media()` 每次调用建一张新表、传进 `processPart`,fetcher 上不再留字段。响应边界即状态边界。

- 语义依据:headerId 只在一笔响应内有定义;没在该响应内闭合的段,其 MEDIA_END 永远不会来
  (服务端下笔重排 id),留着就是死数据。
- 一次消掉三类问题:①skip 撞残留(本次重载)②同格式跨响应合体(会污染 `measuredTracks` 的实测码率账)
  ③`duplicate headerId` 静默丢数据。
- 该改动**天然包含**此前设想的「skip 时 tombstone」补丁 —— 新表里被跳过的 headerId 根本不存在条目。

**L2(完整性不变量 + 告警器)—— 在 MEDIA_END 校验 `seg.length() == header.contentLength`。**
LibreTube 同位置直接 `throw`(`SabrClient.kt:485-497`);BiliMT 取**丢弃该段 + 告警**而不是抛异常,理由:

- 该段字节已经错了,喂给解码器 = 必然的 Source error + 整场重载(正是本次的结果);丢弃只损失一段内容。
- `fetchStreamData` 的 `catch (e: Exception)` **分不清「网络故障」和「协议错误」**——任何从这里抛出的
  解析异常都会被记成一次网络失败(`recordRealBandwidthFailure` + `noteRoundTrip`)**把带宽估计带偏**。
  要抛异常就必须先引入独立异常类型并排除出带宽记账,那是另一件事,不在本轮。
- 口径成立:早停只停在 part 边界,已闭合段长度精确(全日志正常段 `bytes` 与 `contentLen` 逐笔相等,
  init 段亦然);SABR 路径**没有 gzip 解压**(全包 grep 无 `gzip/decompress`),`contentLength` 就是原始字节数。
- 定位:这是「不可能分支」的告警器 —— L1 之后不应再触发,触发即说明又出现了新的 id 生命周期问题。

**L3(单独立项,本轮不动)—— 白名单与预取解耦。** 见 §53.5 第二组冲突。方向是把预取窗口内的候选档
并入白名单,让推来的数据真进 `initializedFormats`(P11-244 想要的「预取→实测」闭环);但 P11-130
已记反面证据(推来的数据会挤掉当次请求的段,两场 32.8s/25s 零数据 = 预取窗口本身)⇒ 必须同时做
「窗口可撤销」,否则等于把 09-20 那次卡顿重新打开。**要有实测证据再动。**

### §53.7 判据与否证

**判据(真机)**:
1. 同一视频(14 格式、含 1440p/2160p)自动爬档到 2160p **不出现** `auto-retry` / `player error`;
2. 全日志 `MEDIA_HEADER duplicate headerId=` **归零**(残留消失的直接信号);
3. 全日志**不再出现**「`MEDIA_END … itag=139 … bytes=` 远大于 `contentLen`」的行;
4. 手切路径行为不变(它本就干净)。

**否证**:
1. 若仍在爬档时重载,但 `duplicate headerId` 已归零 ⇒ 是另一条路径,回来重理 id 生命周期;
2. 若 L2 的告警在正常会话里频繁触发 ⇒ 说明「`contentLength` 与实收字节相等」这个口径本身有例外
   (例如服务端对某些形状发的是压缩字节),需先查清再决定是否放宽;
3. 若丢弃该段导致 `no seg` 六连 → terminal evict ⇒ 说明「丢弃」比「抛异常」更坏,改回 LibreTube 的
   throw + 独立异常类型排除出带宽记账。

---

## §54 P11-251:顶档升档地板撤回「与其他档一致」—— **20s 地板撞 20s 缓冲上限**(改码前先理判据链)

> 触发:P11-250 真机验证轮,用户「看下日志,为什么没有升 2160」→ 判读后用户拍板
> **「顶档地板与其他一致吧」**。
> 日志 `logs_live_20261012_211617.log`(**BRAVIA AE2,dev.r2194 = P11-250 已入包**,21:11:33~21:16)。

### §54.1 先确认:P11-250 的验收全过

| 验收项(§53.7) | 本场 |
| --- | --- |
| `auto-retry` / player error | **0** |
| `MEDIA_HEADER duplicate headerId=` | **0** |
| `MEDIA_END length mismatch`(L2 告警) | **0** |
| `skip ad/unrequested` | **0**(本场一次都没触发) |

⇒ 残留段那条路彻底消失,整场零重载。**4K 没升是另一个问题。**

### §54.2 事实:两道拦截点,先后各拦一次

```
21:11:35  startup lock 720p(302)
21:11:43  升 1080p(303)
21:11:46  升 1440p(308)                       ← 此刻 bufS 仍带着 720p/1080p 攒下的高水位
21:11:48  ★ top-tier gate refused (P11-194): itag315(2160p) declared=28119K sustained=17980K
            < 需要=30931K (est=19686K)        ← meas(315)=0 ⇒ need 退回声明 28.12M,闸要 sus ≥ 30.93M
21:12:08  tier need borrowed (P11-247): itag315 declared=28119832 × 0.8346(锚 308)→ need=23467575
21:12:08  ★ upshift held (buffer floor, P11-225 顶档 20s): itag315(2160p) bufS=19s < floor=20s
21:12:08 → 21:14:5x   视频轨 bufS 一直 = 19.9s(80+ 秒不动),sustained 却涨到 24.7~32.2M
21:14:55  用户手切 → video size 3840x2160(单轨会话,meas 27.5M、bufS 后来涨到 43s)
```

拦截点 1(**瞬时**):顶档 ×1.1 sustained 闸,因 `meas(315)=0` 时 need 退回声明 ⇒ 门槛 30.93M,而实测 17.98M。
拦截点 2(**永久**):P11-247 的折算把门槛降到 25.81M(sustained 后来确实越过了),**但缓冲地板 20s 从此按死**。

### §54.3 真因:两个 20s 相撞,而窗口只有 ~20 秒

**两处 20s,分属两个机制、两个所有者:**

| | 常量 | 所有者 | 作用 |
| --- | --- | --- | --- |
| **A 升档地板** | `TOP_TIER_CLIMB_FLOOR_US = 20s`(`HeightAwareAdaptiveTrackSelection.kt:1726`) | P11-225 | 升进 2160 的门槛:`climbFloorUsFor` = `max(20s, 2×本档往返)` |
| **B 高档缓冲上限** | `HEAVY_TIER_BUFFERED_CAP_MS = 20s`(`SabrAbrMemory.kt:420`) | P11-230 | ≥1440p 时 `SabrReadAheadLoadControl:91` 到 20s 就**停止续拉** |

**相撞**:B 的生效下界是 **1440**,恰好是顶档下面那一档 ⇒ 只要停在 1440p,`bufferedDurationUs` 被压在
**< 20s**(本场实测钉在 19.9s)⇒ A 永不满足。

**为什么是「窗口」而不是「永远」——B 不排空,只停续拉;排空靠播放。**
所以从 720p/1080p 带上来的高水位,会在进入 1440p 之后约 20 秒内被播放消费到 20s 线。
**这 ~20 秒是升 4K 的唯一窗口**,窗口内 A 满足、窗口外 A 按死。这解释了「有时能升有时不能」:

| | §52 那场(dev.r2190,成功了) | 本场(dev.r2194) |
| --- | --- | --- |
| 进 1440p | 00:30:01 | 21:11:46 |
| 顶档闸第一次评 | 00:30:06 **拒**(29.67M < 30.80M) | 21:11:48 **拒**(17.98M < 30.93M) |
| 拿到 1440p 实测锚 | 00:30:06(meas=13798K,**距进 1440p 仅 5s**) | 21:12:08(meas=11813K,**距进 1440p 已 22s**) |
| 折算后升档那一刻 bufS | **28.4s ≥ 20s** ⇒ 放行 | **19.9s < 20s** ⇒ 按死 |
| 结果 | 00:30:14 上 4K | 到 21:14:5x 仍 1440p |

两场差别只在**锚到手的时间**:P11-247 的折算锚必须是「同族(1440p)已交付段」,而它到手要等 1440p 第一段
交付完成;§52 那场 5 秒就到、本场 22 秒才到 —— 正好跨过 20 秒窗口。**差 0.1s,永久性。**

### §54.4 判据链复核(改码前,逐条)

`updateSelectedTrack` 的候选循环(升档路径)按执行顺序:

| # | 规则 | 位置 | 条件 | 作用 |
| --- | --- | --- | --- | --- |
| 1 | 轨排除 | `:1153` | `isTrackExcluded` | 顶档 180s 冷却等 |
| 2 | 服务集合限定 | `:1154` | `restrictToServed && i !in servedInGroup` | 材料会话 |
| 3 | 逐级爬 | `:1187` | `isUpgrade && f.height > nextUpgradeHeight` | 只允许下一档 |
| 4 | 顶档起播 stall 冷却 | `:1189` | 顶档 + `isTopTierStartupBlocked()` | 3min 内不进 4K |
| 5 | 失败冷却 | `:1212` | `isTrialFailBlocked(f.height)` | 该档排除 90s |
| **6** | **升档缓冲地板(A)** | `:1270` | `!startupClimb && !trialUpgrade && bufS < climbFloorUs` → `continue` | 垫子不够不爬 |
| 7 | 试探超容 | `:1320/:1332` | `required > upgradeEstFloor × 1.5` | 试探不授权超容跳档 |
| 8 | 容量闸 | `:1286` | `required > upgradeEstFloor` | est 门 |
| 9 | sustained 闸 | `:1287` | `sustained in 0 until required` | 持续供给门 |
| **10** | **顶档 ×1.1 闸** | `:1302` | `sustained < tierNeedBps(候选) × 1.1` | 4K 死亡行军防线 |
| 11 | 试探放行 | `:1175/:1332` | 满缓冲且非顶档/未超容 | 绕过偏悲观估计 |

**冲突清单(逐条标出):**

1. **A × B 同值 20s**(本次事故,决定性)——见 §54.3。且 B 只挂在 TV
   (`PlayerScreen.kt:359` 传 `bufferedCapUs`);移动端 `MobilePlayerScreen.kt:584` **没挂** ⇒
   手机场不撞这条,这也解释了为什么这个坑在 TV 上才现形。
2. **A 排在所有闸之前**(`:1270` 在 `:1286/:1302` 之前)⇒ A 一拦,`top-tier gate refused` 连日志
   都不会打(那是**一次性**打点),现场表现为「安静」——本场 21:12:08 之后再无第二条 held/gate 行。
3. **A 的立论与自身实现重复**:P11-225 给 A=20s 的依据是「4K 一笔往返 4.9~9.2s ⇒ 垫子要
   `2×往返` ≈ 18.4~20s」——而 `2×往返` 在 `climbFloorUsFor`(`:1473-1476`)里**本来就是独立一项**。
   20s 是给这一项加的**固定上盖**,与 §40.6 撤掉的那个「固定 30s 上盖」同形态。
   ⇒ 撤回 20s **不丢立论**:`2×往返` 把「水位 10s、往返 9.2s 也升上去」那条原样挡住。
4. **守档路径早已不再用它**:`downgradeHoldFloorUs = criticalBufferedUs`(`:1104`,P11-240)⇒
   `climbFloorUsFor` **只服务升档**(§41 的 20s 守档垫子已废),所以本改动不波及降档判据。

### §54.5 改动(用户口径「顶档地板与其他一致」)

```diff
- private fun climbFloorUsFor(height: Int, itag: Int): Long {
-   val heightFloorUs =
-     if (height >= TOP_TIER_MIN_HEIGHT) TOP_TIER_CLIMB_FLOOR_US else TRIAL_FLOOR_BUFFERED_US
+ private fun climbFloorUsFor(itag: Int): Long {
    val rtMs = (bandwidthMeter as? SabrBandwidthMeter)?.getLastRoundTripMs(itag) ?: -1L
    return maxOf(
-     heightFloorUs,
+     TRIAL_FLOOR_BUFFERED_US,          // 15s —— 全档一致(P11-251)
      if (rtMs > 0L) rtMs * ROUND_TRIP_RUNWAY_FACTOR * 1000L else 0L,
    )
  }
```

- 删 `TOP_TIER_CLIMB_FLOOR_US`(:1726 起那块注释里改为「P11-225 曾并列、P11-251 已删」),消除漂移源;
  `height` 形参随之删除(唯一调用点同步改为 `climbFloorUsFor(itagOf(f))`)。
- 日志标签去掉「顶档 20s / P11-222 15s」分支 → 统一 `upshift held (buffer floor, P11-251 全档一致)`
  且算式固定显示 `max(15s, 2×往返…)`。
- **4K 的防线一字未动**:×1.1 sustained 闸(#10)、起播 stall 冷却(#4)、顶档不试探(`:1332`)。
  本场折算后 `need=23.47M` ⇒ 闸要 `sustained ≥ 25.81M` —— 这正是「4K 买不买得起」的判据,
  与缓冲垫子是两个问题。

### §54.6 判据与否证(真机)

**判据**:①同视频(14 格式、含 1440p/2160p)自动档能升到 2160 并上屏;②升档那一刻
`bufS` 可以 < 20s(预期 15~20s 区间);③全程零降档零 stall(4K 在这台电视上实测只需 3.5~5.5M,
交付 47.9Mbps);④无 `upshift held (buffer floor, 顶档 20s)` 行。

**否证**:①升进 4K 后 10 秒内被水位急救降回(即 P11-225 当初要防的「白切一次轨」)⇒ 说明
`2×往返` 项在 `rt(315)` 未知(-1)时确实不够,应改成「未知时用同族往返」而不是退回固定 20s;
②4K 升上去后持续饿、`no seg`/stall ⇒ ×1.1 闸的基准(borrowed 折算)偏乐观,回到 §50.4-②/③;
③低档(≤1080p)行为变化 ⇒ bug(`TRIAL_FLOOR_BUFFERED_US` 路径本应逐字节等价)。

### §54.7 附:§40.1 判据表 #9 行早已过期

§40.1 表里 #9「升档缓冲地板」写的还是 `min(30s, max(15s, 0.8×maxObserved))` —— 该式在 **§40.6
(P11-222)** 就已被 `max(15s, 2×往返)` 取代,本轮(P11-251)再把顶档的 20s 上盖撤掉。
现口径:**全档 `max(15s, 2×本档往返)`**。

### §54.8 真机验证(dev.r2195):**通过 —— 4K 首次全自动上屏并稳住**

> 日志 `logs_live_20261012_215132.log`(**BRAVIA AE2,dev.r2195 = P11-251 已入包**,
> 21:47:02~21:51:32,**视频 `B0tHguU00ds`**,14 格式含 1440p/2160p)。

```
21:47:37  起播 720p → startup lock released(ABR 自由爬档)
21:47:44  升 1080p(303) → 21:47:45 升 1440p(308)
21:47:47  top-tier gate refused: itag315 sustained=24039K < 需要=30931K   ← need 仍是声明 28.12M
21:48:19  tier need borrowed: itag315 declared=28119832 × 0.8452(锚 308) → need=23766551
21:48:40  ★ upshift reseed → 28119832 (itag315)                          ← **自动升 4K**
21:49:00  ★ video size: 3840x2160                                        ← **上屏**
21:49:29  tier need calibrated: itag315 meas=27815861 → 声明虚高 1.0×     ← 本档实测接手
到 21:51:04 仍 sel=0(2160p) bufS=19.9 sus=38141K                        ← 稳定 ≥2 分 24 秒
```

| 判据(§54.6) | 结果 |
| --- | --- |
| ① 自动升 2160 并上屏 | ✅ |
| ② 升档那刻 `bufS` < 20s | ✅ **19.9s**(升完 16.6 / 16.1s)—— 旧口径下正是这一脚被永久按死 |
| ③ 零降档零 stall | ✅ `downgrade` 0;`stall detected`/`video freeze`/`auto-retry`/`buffer-critical downgrade` 全 0 |
| ④ 无「顶档 20s」held 行 | ✅ 0 条(新地板一次都没拦) |

**附带验证到的一件事(当初判断的依据得到真机支持)**:`21:47:47` 顶档闸先拒(24039K < 30931K,
need 还是声明值)→ 拿到 1440p 实测锚后 need 降到 23.77M → `21:48:40` `sus=33646K` 过闸才升。
⇒ **×1.1 sustained 闸确实是 4K 的真守卫,撤回 20s 地板没有放水**;20s 地板本来就是它与
`2×往返` 项的冗余上盖。

**同场 P11-250 的验收也仍然干净**:`auto-retry` 0、`MEDIA_HEADER duplicate headerId=` 0、
`MEDIA_END length mismatch` 0、`skip ad/unrequested` 0。

**会话洁净度**:全日志只有 **1 个 SABR 会话**(`SABR playback ready` ×1),4 条 `evict sid=…`
全部集中在 `21:51:10`(退出播放器那一刻),**不是重载**。

**仍未触发但需继续观察的否证项**:升进 4K 后是否 10 秒内被水位急救降回(P11-225 当初要防的
「白切一次轨」)—— 本场零降档,但只跑了 2 分 24 秒;`rt(315)` 未知(-1)时地板只剩 15s 这件事
在更长场次里的表现也要看。

---

## §55 P11-255:顶档升档判据与其他档统一 —— 撤掉 `sustained ≥ need×1.1` 这条顶档专属依据(改码前先理判据链)

> 触发:§54.8 之后用户看 2026-10-12 23:15 那场(`Ji0JA2CqpRw`),问「为什么没升 2160」;判读后
> 用户拍板 **「升档与其他档依据一致」**。
> 日志 `logs_live_20261012_232409.log`(**BRAVIA AE2,3.1.1-alpha.2 = P11-250/251 已入包**,
> 23:15:11~23:18:24)。

### §55.1 事实:它升了,但一帧没上屏就被降回,还被锁 3 分钟

```
23:15:11  起播 720p(247) → 23:15:21 升 1080p(248) → 23:15:22.5 升 1440p(271)
23:15:23.3  prefetch held: itag313(2160p) declared=24937K > est=6801K×1.5   ← est 只有 6.8M
23:15:23.3  top-tier gate refused: itag313 sustained=-1(证据不足) < 需要=27431K
23:15:37.2  tier need borrowed: itag313 declared=24937835 × 0.4915(锚 271) → need≈12258K
23:15:45.7  ★ upshift reseed → 24937835 (itag313)          ← 自动升 2160p
23:15:46.2  4K init 段发出请求 …… 23:15:57.86 到齐(14 499 363B / ≈11.7s ≈ **9.9Mbps**)
23:15:50.7  画面仍 2560x1440                                 ← **4K 一帧没上屏**
23:15:57.87 ★ buffer-critical downgrade: bufS=7s itag313/2160p → 1440p, roundTrip=12163ms
23:15:57.87 ★ 2160p 降档失败冷却 90s + 顶档冷却 180s           ← 这一场基本等于放弃 4K
23:18:18    用户手切 → selected=itag313(2160p)(单轨)→ 23:18:20 video size: 3840x2160 上屏
```

**真因是供给不够**:4K 那笔实测 **9.9Mbps**,而该档折算后的实需 **12.26M**(1440p 实测 6.74M /
声明 13.71M,比例 0.49 —— 折算值本身与实测对得上)。**不是判据算错,是链路那一刻喂不动。**

**而放行它的那道依据确实偏乐观**——放行那一行的三个读数互相矛盾:

```
23:15:45.690  sel=1 bitrate=13705838 bufS=19.9 bw=16131K sus=23354K cap=28793K meas=5994K
                顶档闸要 sustained ≥ 12.26M×1.1 = 13.48M;sus=23.35M 满足 ⇒ 放行
                但 bw(中位)=16.1M、1440p 本档实测 meas=5.99M、20 秒前 est=6.8M
```

`sustained` 是**过去 60 秒墙钟平均**,被前面 720p/1080p 时段的小段突发抬高 ⇒ 拿长窗口的平均
去授权一个「一笔 14.5MB」的切换,尺度不匹配。

### §55.2 判据链复核:顶档在**升档路径**上的全部特例(改码前逐条)

| # | 顶档特例 | 位置 | 是否属于「依据」 |
| --- | --- | --- | --- |
| 1 | 起播 stall 后 3min 顶档不进候选 | `:1189` `topTierStallBlocked` | **否** —— 冷却,与其他档的 90s 失败冷却同类 |
| **2** | **`sustained ≥ need×1.1` 顶档专属闸** | `:1307` `topTierGateFail` | **是** ← 本次要撤的就是它 |
| **3** | **顶档不参与「满缓冲试探」** | `:1337`/`:1339` | **否** —— 路径选择(哪条路能绕过悲观估计),不是判据 |
| ~~4~~ | ~~顶档升档地板 20s~~ | 已由 P11-251 撤销 | — |

**`topTierGateFail` 与其他档的实际差别(关键)**:顶档同时要过 `sustainedGateFail`(`sustained in 0 until required`)
与这条。而 `sustained = -1`(证据不足)时:`sustained in 0 until required` 为 **false ⇒ 其他档放行**
(设计明写「非顶档升档在冷启动 sustained=-1 也放行,梯子靠活跃 est 门 + 逐级约束跑」),
而 `-1 < need×1.1` 为 **true ⇒ 顶档被挡**。⇒ **这条闸的真实作用不是那 10%,而是「顶档在证据不足时不许进」**;
本场 `23:15:23` 那一拒就是它。

### §55.3 改动(用户口径「升档与其他档依据一致」)

顶档升档不再另设依据,回到底链:`逐级爬 → 冷却/排除 → **缓冲地板** → 容量闸(est/cap)→ sustained 闸`。

```diff
- val topTierNeed = tierNeedBps(f)
- val topTierGateFail = isTopTier && f.height >= TOP_TIER_MIN_HEIGHT &&
-   sustained < topTierNeed * TOP_TIER_SUSTAINED_PERMILLE / 1000L
- if (topTierGateFail && !topTierGateRefusedLogged) { …「top-tier gate refused (P11-194)」… }
+ // P11-255:顶档升档不再有专属依据 —— 与其他档同一条底链。
+ // 保留的顶档特例只剩「不参与满缓冲试探」(那条是路径选择,不是判据)与起播 stall 冷却。
+ val isTopTierCandidate = isTopTier && f.height >= TOP_TIER_MIN_HEIGHT
+ // 取证(原来挂在被撤掉的那道闸上,现改挂「顶档候选被底链刷掉」,一次性):
+ if (isTopTierCandidate && (capacityGateFail || sustainedGateFail) && !topTierGateRefusedLogged) { … }
  …
- if (topTierGateFail || !trialUpgrade || trialOverCapacity) continue
+ if (isTopTierCandidate || !trialUpgrade || trialOverCapacity) continue
  bestIsTrial = true
- } else if (topTierGateFail) {
-   continue
  }
```

- 删 `TOP_TIER_SUSTAINED_PERMILLE`(`:1710`),消除漂移源。
- 一次性取证日志改名改口径:`top-tier candidate skipped (P11-255)`,打出 `need / sustained / est / cap`
  四个分量,便于判「4K 为什么没进」——**撤掉判据不能连观测一起撤**(吃过 P11-194 无日志的亏)。

### §55.4 必须说清:这条改动**不修**本场那个失败

按改后口径回放本场:`23:15:23` 那刻 `sustained = -1` ⇒ 顶档放行(缓冲 27.4s ≥ 地板 15s、逐级爬也刚满足)
⇒ 4K 会**早 22 秒**升进去,而那一刻 `est=6.8M`、4K 实需 12.26M ⇒ **大概率同样喂不动、同样被降回**。
也就是说:

- **收益是「去掉一个特例」**,判据链更单一(顶档与其他档同一套),不是性能修复;
- **代价是顶档在证据不足(冷启动/刚切轨)时也会进** —— 这正是 P11-194 当初把这道闸修活的理由
  (`logs_live_20261003_214158.log` 那次 4K 死亡行军进的是**试探路**,而试探路对顶档仍然关闭,
  见下条否证②);
- 所以本场「4K 升上去站不住」的根本问题(切换成本 14.5MB vs 链路 10Mbps,以及失败后 180s+90s 冷却)
  **仍然存在**,要另议。

### §55.5 判据与否证(真机)

**判据**:①日志出现 `top-tier candidate skipped (P11-255)` 时能看到四个分量;②顶档在
`sustained=-1`、但 est/容量够时能进 4K(不再被「证据不足」挡);③其他档行为逐字节不变
(它们本来就不走这条)。

**否证**:①**出现 4K 死亡行军**(进 4K 后单笔 20MB+/20s+、缓冲被抽干、看门狗重载)⇒ 说明
「证据不足也放行」对顶档代价过大,应收窄为「顶档 -1 时仍要 est/cap 双达标」而不是完全放行;
②顶档经**试探路**进 4K(日志 `trial upshift … 2160p`)⇒ bug,试探路对顶档必须保持关闭;
③低档(≤1440p)出现任何升降档变化 ⇒ bug。

### §55.6 仍未处理(与本条正交)

1. **顶档「买得起」的依据仍是 60 秒平均** —— 本场 `sus=23.35M` 授权了一次实际只有 9.9Mbps 的切换。
   可能的落点是「顶档用最近一笔本档/本族实测交付」这类即时证据(§55.1 已量化 2.4 倍背离)。
2. **失败代价与抖动尺度不匹配** —— 一次 12 秒抖动换来 180s 顶档冷却 + 90s 降档失败冷却。
   降温这条历史上是防死亡行军的,动它风险高。
3. §54.5-L3(白名单并入预取候选档 + 窗口可撤销)仍未做。






## §56 P11-257:2026-10-14 TV「为什么没升 4K」—— **升了三次,每次 2.6~3.3 分钟被水位急救打回**;`est`/`sus` 的「在途口径」把有效交付高估 1.3~1.6 倍

> 触发:用户「检查下最新日志,为什么没升 4k」。
> 日志 `logs_live_20261014_212516.log`(**SONY BRAVIA 4K AE2 / mt5897,3.1.1-alpha.5(3101105) = P11-256 已入包**,
> 21:08:39~21:24:33)。视频 24:10(1450000ms),14 个格式(含 1440p=308、2160p=315,vp9 3840x2160@60)。
> **本轮只判读,零代码改动。**

### §56.1 事实

**① 4K 升上去了,而且上屏了三次 —— 不是「没升」。** `BiliMT:Player: video size` 逐条:

| 时刻 | 上屏 | 怎么来的 |
| --- | --- | --- |
| 21:08:43.9 | 1280x720 | `startup lock 720p[lock]`(302) |
| 21:09:28.7 | 2560x1440 | 冷启动爬档 303→308 |
| **21:09:40.6** | **3840x2160** | 21:08:55.580 `upshift reseed → 31780437`(自动) |
| 21:12:19.4 | 2560x1440 | 21:12:04.842 `buffer-critical downgrade: bufS=5s` |
| **21:15:49.1** | **3840x2160** | 21:15:17.356 `upshift reseed → 31780437`(自动) |
| 21:19:07.8 | 2560x1440 | 21:19:01.272 `buffer-critical downgrade: bufS=6s roundTrip=10020ms` |
| 21:22:51.9 | 0x0(重载) | **21:22:51 手动选档重载**(见 §56.4) |
| **21:23:08.8** | **3840x2160** | 手切后的新会话,直到日志结束(21:24:33)未再降档 |

⇒ 4K 累计上屏 **≈7 分 22 秒**,1440p 主导期 ≈8 分。**用户感知到的「没升」= 每上去 2.6~3.3 分钟就被打回 1440p,而且是三轮。**

**② 每次打回前,缓冲都是单调漏光,不是瞬时抖动:**

- stint#1(21:08:55~21:12:04)`:bufS 41.2s → 38.4 → 36.6 → 34.0 → 12.9 → 14.5 → 15.7 → 11.0 → 10.0 → **5.1**(急救)。
- stint#2(21:15:17~21:19:01):`bufS 27.4 → 33.9 → 25.4 → 30.0 → 40.6 → 37.0 → 17.3 → 12.5 → 9.9 → **6.5**(急救)。

**③ 用日志逐笔回算的「墙钟有效交付」(Σ成功字节×8 ÷ 窗口墙钟秒,含未在途的空窗):**

| 窗口 | 墙钟有效交付 | 在途占空比 | 对应 4K 读数 `meas(315)` |
| --- | --- | --- | --- |
| stint#1 前段 21:08:55~21:09:48 | **30.9 Mbps** | 45.3/52.4 = 86% | 21767~23459K |
| stint#1 空窗 21:09:48~21:10:20 | **7.5 Mbps** | 6.6/32.0 = 21% | — |
| stint#1 尾段 21:10:20~21:12:04 | **26.2 Mbps** | 80.0/104.9 = 76% | 24150~24784K |
| stint#2 早期 21:15:17~21:17:52 | **33.4 Mbps** | 144.3/154.6 = 93% | 24243~25737K |
| stint#2 尾段 21:17:52~21:19:01 | **21.9 Mbps** | 47.0/69.3 = 68% | 25836~26007K |
| 1440p 冷却期 21:19:07~21:22:24 | **17.2 Mbps** | 106.8/196.2 = 54% | 13019K(308) |
| 手切单轨 4K 21:23:03~21:24:33 | **41.6 Mbps** | 近乎满占空 | 22507~27475K |

**④ 同一批样本,app 自己的升档读数却高得多:** stint#1 内 `bw` 30738~43832K、`sus` 32415~100724K;
单笔在途吞吐中位 **35 Mbps**(手切单轨那场 **70 Mbps**)。

### §56.2 真因:**4K 要 ~24~26 Mbps 的「墙钟持续」供给,而 stint 只给到 21.9~26.2 Mbps**

- 4K 档本场自报实需 `meas(315)=21.8~26.0 Mbps`(手切场 22.5~27.5 Mbps)。
- stint#1 尾段 26.2 Mbps、stint#2 尾段 21.9 Mbps —— **贴着甚至低于实需**;占空比只有 68~76%(空窗期零在途)⇒
  缓冲净漏是必然,水位急救降档是**正确行为**,不是判据算错。
- 对照:stint#1 前段 30.9 / stint#2 早期 33.4 Mbps ⇒ 那两段缓冲确实在涨(41s、40s);手切那场 41.6 Mbps ⇒ 稳住且涨到 39s。
  **同一视频、同一 itag、同一 CDN 主机,唯一差别是链路当刻能给多少。**

**但让「横跳」反复发生的是判据口径**:`est` 按 P11-221 **明确把两次请求之间的空窗排除在外**(日志
`bw gap counted: … [P11-221 不入 est]`),`sus` 又把滑行段从分母里扣掉 ⇒ 两者量的是**在途吞吐(35 Mbps)**
而不是**有效交付(22~26 Mbps)**,系统性高估 **1.3~1.6 倍**。于是 180s 顶档冷却 + 90s 降档失败冷却一到期
(21:15:17、21:22:45),闸就按 35 Mbps 的口径再次放行 4K ⇒ **每轮 ≈3.5 分钟:升上去 → 漏光 → 打回 → 冷却 → 再升**。
这正是 §55.6-1 标过的「顶档买得起的依据不即时」,本轮把它量化到了**占空比**这一维。

**链路当刻确实弱**:同一晚 1440p 冷却期墙钟只有 17.2 Mbps(1440p 实需 ~13M),而 10-13 21:03~21:15 同视频
在途吞吐 51~69 Mbps ⇒ 那晚 21:09~21:19 是链路低谷,不是代码退化。

### §56.3 次要拦截点(本场只值几秒,单独记账)

| 时刻 | 拦截 | 读数 | 值多少 |
| --- | --- | --- | --- |
| 21:08:52.910 | `top-tier candidate skipped (P11-255)` | `need=31780K sustained=24298K est=20488K cap=35320K (capacityFail=false sustainedFail=true)` | **3 秒** —— 315 尚未有实测,need 退回声明峰值 31.78M;21:08:55 拿到 P11-247 折算(锚 308,×0.5705 → need=18.13M)即放行 |
| 21:15:07.848 | `upshift held (buffer floor, P11-251 全档一致)` | `bufS=10s < floor=15s` | **10 秒** —— 10s 后缓冲到 15s 即升 |
| 21:15:20.332 | `discarded media: 13999049B (itags=[308])` | 白名单=[139,315],服务端仍推 308 段 | 白烧 14.0MB(21:22:52 又一次 28.1MB) |
| 21:22:59.137 | `SABR terminal: InvalidPoToken (StreamProtectionStatus status=3)` → `auto-retry #1` | 21:23:03 新会话恢复正常 | 手切 4K 那场被终态打断一次,自动重试兜住 |

### §56.4 手切那场说明了什么(两个正交观察)

1. **手切是单轨会话**:`SABR PlaybackInfo: … selected=itag315(2160p) videoTracks=1(all=14)` ——
   `videoTracks=1` ⟺ `request.preferredQualityId != null`(`YoutubePlaybackResolver.kt:3136`)⇒ **21:22:51 是手动选档重载**。
2. **单轨场在途吞吐 70 Mbps,多轨场 35 Mbps**(同一 itag、同一主机)。两种解释未分:**(a)** 21:23 链路真的转好;
   **(b)** 多轨会话响应里 `pushed=[139,302,303,308,315]`(5 个上下文)而单轨只有 `[139,315]`,服务端 pacing 更慢。
   10-13 那场**多轨**会话能跑 51~69 Mbps ⇒ 倾向 (a),但没做对照实验,**不下结论**(与 §54.5-L3 同一条线索)。

### §56.5 判据链复核(本场升档路径实际开火的闸,逐条)

| # | 规则 | 本场读数 | 是否该改 |
| --- | --- | --- | --- |
| 1 | 冷却/排除(180s 顶档、90s 降档失败) | 21:12:04 与 21:19:01 各锁一次 ⇒ 21:15:07、21:22:24 前不许进 | 见候选②③ |
| 2 | 缓冲地板 `max(15s, 2×往返)`(P11-251) | 21:15:07 `bufS=10s` 拦一次 | 否(拦得对) |
| 3 | 容量闸(est/cap) | `capacityFail=false`(cap 35.3M > need) | **是**(口径) |
| 4 | sustained 闸 | stint 内 `sus` 33~74M ⇒ 恒放行 | **是**(口径) |
| 5 | 顶档特例 | P11-255 后已无专属依据(本场 `top-tier candidate skipped` 只出现一次,且 3 秒后放行) | 否 |

**结论:本场「升不上去/上去就掉」的主因是 ③④ 两条闸的**口径**——它们量在途吞吐,不量有效交付。**

### §56.6 候选修法(未实施,待拍板)

1. **升档判据加「有效交付率」**(对准本场真因):新增通道,取「近 N 秒成功字节 ÷ N 秒墙钟」,
   剔除操作事件窗口(复用 P11-151 `noteOperationEvent` 的 seek/手动语义),顶档门槛骑在它上面。
   预期:本场 stint#1 尾段 26.2 / stint#2 尾段 21.9 都过不了 4K 门槛 ⇒ **不再上、也不再横跳**;
   手切那场 41.6 Mbps 仍能升。
2. **观察期回退**:升进顶档后 60~90s 内缓冲净漏超阈值 ⇒ 立刻回退,且**不进入 180s 顶档冷却**
   (把「试错」与「失败」分开,直接治横跳的观感,风险低于动冷却常量)。
3. **冷却分级**(降档原因=供给 vs 挂死/错误)—— 历史包袱最重(防死亡行军),**建议最后动**。
4. 正交:顶档首评 need 退回声明峰值(P11-247 折算锚要等 1440p 首段到手)—— 本场只值 3 秒,优先级低。
5. 正交:白名单丢弃服务端推来的候选档段(14.0MB / 28.1MB)—— 与 §54.5-L3 同条。

### §56.7 判据 / 否证线

**判据**:①下一场健康链路(手切场那种 40 Mbps+ 水平)自动档仍能升 4K 并上屏;②临界链路(stint#2 尾段那种
22 Mbps)不再反复升进 4K,`buffer-critical downgrade` 次数下降;③1440p 及以下档位行为逐字节不变。

**否证**:①健康场被误挡 ⇒ 有效交付口径/折损系数过保守;②横跳周期不变 ⇒ 主因不在判据口径,该转去查
占空比为何只有 68~76%(读前目标 / 负载控制 / 空窗分类);③出现 4K 死亡行军(单笔 20MB+/20s+、看门狗重载)
⇒ 新闸把顶档放得太宽。

### §56.8 「来回跳」的环:三条必要环扣(追问「目前来回跳的原因是什么」)

横跳不是单因,是**三条环扣必须同时成立**才闭合成极限环;拆任何一条都能破环。

| 环扣 | 机制 | 本场读数 | 判据位置 |
| --- | --- | --- | --- |
| **① 触发**:供给骑在临界线上 | 4K 实需 `meas(315)=21.8~27.5M`,链路有效交付 21.9~33.4 Mbps 起伏 ⇒ 强的时候撑得住、弱的时候单调漏光 | stint#2 尾段 21.9 Mbps < 25.8M ⇒ 缓冲 40.6s→6.5s | 水位急救线 `DOWNGRADE_BUFFERED_US=8s`(`:797`)—— **开这一枪是对的** |
| **② 敢再上**:升档三条闸读的是**在途吞吐** | `est` 明排空窗(P11-221)/`sus` 扣滑行 ⇒ 量到 35 Mbps,而有效交付只有 22~26 Mbps | 高估 1.3~1.6×(单轨场在途 70 vs 有效 41.6) | 容量闸 `:1286`、sustained 闸 `:1287` |
| **③ 周期被钉死**:失败代价 180s | 从 2160p 水位急救降档同时落三样:**`excludeTrack(顶档, 180s)`**(主导)、90s 降档失败冷却(可早解,但要 `est ≥ declared×1.1=34.9M`,本场 est 只有 30~43M ⇒ **整场 `cooldown cleared early` 0 次**)、`freezeEpisode` 一枪一档 | 21:12:04 降档 → 21:15:04 解禁 → 21:15:17 再升(地板 15s 补 13s) | `:1062` `TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS=180s`(`:1739`) |

**实测周期**(上屏时刻回算):4K 段 **2 分 39 秒 / 3 分 18 秒**,1440p 段 **3 分 30 秒 / 3 分 44 秒**
⇒ 一个完整来回 **≈6.5~7.4 分钟**,两条腿几乎等长。**「4K 能撑多久」与「180s 解禁要等多久」尺度相同,
是极限环能稳定存在的原因**——不是收敛到 1440p,也不是收敛到 4K。

**对照 10-13 同视频(21:03~21:15)**:在途吞吐 51~69 Mbps ⇒ `est=52048K ≥ 34.9M` **触发早解**
(`21:15:08 cooldown cleared early: 2160p (bufS=20s est=52048K …, remain=82s → 0)`)⇒ 4K 在 4 秒后就回到候选,
那场没有横跳。**同一套判据、同一台机器,差别只在链路给不给得起 35 Mbps。**

**因此**:①是链路事实(不可改),②③是代码可改项。破环优先级建议 = **②(口径)→ ③(代价)**,见 §56.6。

### §56.9 判据算式逐条核对(追问「判据计算的对不对」)—— **算式基本对,但 `sus` 有一处真算错**

**A. 算式复核:对得上的部分**(逐条用日志读数回算)

| 判决 | 复核 |
| --- | --- |
| 21:08:47 `borrowed 303` | 14272509 × 0.351337(锚 302:2624880/7471111) = 5014470 ≈ 日志 **5014464** ✓(244/243/242/278 四条同法全对) |
| 21:08:55 `borrowed 315` | 31780437 × 0.570490(锚 308:8907569/15613891) = 18130422 ✓ |
| `calibrated` 虚高倍数 | 302: 7471111/2624880 = **2.85×** ✓;308: 1.75×(打印 1.8×)✓;315: 1.38×(打印 1.4×)✓ |
| 21:08:52 顶档候选被刷 | `sustained=24298K ∈ (0, need=31780K)` ⇒ sustainedGateFail **true** ✓(need=declared 因 315 尚无实测) |
| 21:12:04 / 21:19:01 水位急救 | `bufS=5.1s / 6.5s < DOWNGRADE_BUFFERED_US=8s`(`:797`)✓;逐级降一档 = 1440p ✓ |
| 21:15:04 顶档解禁 | 21:12:04 + `TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS=180s` ✓ |
| 21:15:07 缓冲地板 | `bufS=10.7s < floor=15s`(=max(15s, 2×rt(315));rt 样本已过期 ⇒ 走「未知」分支)✓ |
| 21:15:17 放行 | bufS 25.3 ≥ 15 ✓;est 34158K ≥ need 23044K ✓;sus 45016K ≥ 23044K ✓ |
| 21:22:45 放行 | `sus=-1` ⇒ `sustained in 0 until required` = **false** ⇒ 放行 —— **算式对,语义是 §55.2 明写的「顶档证据不足也放行」(P11-255 刻意保留)** ✓ |

**B. 真算错的一处:`sus`(持续带宽)的分母把「不在窗口里的空闲时间」也扣掉了**

`SabrMediaFetcher.getSustainedBitrateEstimate()`(:555):

```
rawSpanMs    = now − sustainedSamples.first().endWallMs      // 从「最老字节样本的时刻」起算
activeSpanMs = rawSpanMs − sustainedGapMs                    // 再减去空窗样本
sus          = sustainedBytes × 8000 / activeSpanMs
```

两串样本**各自按自己的记录时刻滚出 60s 窗口**(`:311`/`:323`),可**空窗样本记的是
`[上一次响应结束 → 本次请求发出]` 那段**,而它的记录时刻 = 本次请求**完成**的时刻 ——
也就是说,**它覆盖的空闲区间整体落在 `rawSpanMs` 的起点之前**。一减,分母凭空变小。

**本场实例(21:16:07.151,`sus=127204K`)**:窗口内字节样本 = rn=48~56 共 **284 444 676B**、
`rawSpanMs = 59.33s` ⇒ 这一窗口的**字节÷墙钟 = 38.4 Mbps**(逐笔在途 31~38 Mbps,与
`est=37394K`/`cap=35838K` 同量级)。而 `sus=127204K` 反推出的 `activeSpanMs ≈ 17.9s`,
少掉的 **41.4s 正是同一刻那笔 `bw gap ignored: raw=41189ms` 空窗**(≈21:14:22→21:15:03,整体在
窗口起点 21:15:07.8 之前)⇒ **虚高 3.3 倍,且是物理不可能值**(该链路在途上限就是 ~38 Mbps)。

同族证据:21:11:12 `sus=100724K`(前面那笔 `raw=31887ms` 空窗)、21:19:01 `sus=98430K`;
以及**同一根因的另一面** —— 扣完 `activeSpanMs < SUSTAINED_MIN_SPAN_MS(10s)` 时返回 **-1**(证据不足),
而 -1 在升档闸里**是放行方向**(§55.2/§55.3)。⇒ **一个记账缺陷同时制造「虚高的假证据」与「无证据」两类放行**。

**C. `sus` 是承重的,而且抖得不像话**:21:15:03 `sus=12340K`(挡) → 21:15:07 `sus=41928K` →
21:15:12 `43283K` → 21:15:17 `39087K`/`45016K`。**4.7 秒内从 12.3M 跳到 41.9M**(期间唯一事件是一笔
35 Mbps 的响应到手),任何真实链路都不可能这样变 —— 升档 sustained 闸因此接近抛硬币。

**D. 其余三处是「算得对但口径/设计偏乐观」,不是算错**

1. `est` 排除空窗(P11-221 明写,`BW_GAP_FEED_EST=false`,`:1929`)⇒ 容量闸量的是在途吞吐;
2. `sustained=-1` 放行(§55.2 的刻意语义)—— 本场后果:21:22:45 在**有效交付仅 ~17 Mbps** 的窗口里
   放 4K 进去;
3. 缓冲地板 `2×往返` 在 rt 样本过期时退回 15s,而 315 实测往返 5.5~10.2s ⇒ 真值应为 11~20.4s
   (§54.6 否证① 已标过)。

**E. 一处日志措辞误导(读数时会读错)**:`upshift (cold-start ladder, reseed skipped)` 这行的触发条件是
**`sustained < 0`(证据不足)**(`:1446` else 分支),**与起播梯子无关**;21:22:45 那次就是它。
建议改名如 `upshift (no sustained evidence, reseed skipped)`。

**结论**:判据**算式**基本正确;**输入量 `sus` 有一处确定的记账 bug(虚高 + 假 -1)**;阈值口径(est 排除空窗、
-1 放行)是设计选择且偏乐观。§56.8 那三条环扣里,环扣② 的量化偏高,**一半来自口径、一半来自这个 bug**。
修 B 是**低风险且方向明确**的一处(记账修正,不动任何阈值),可优先于 §56.6 的阈值改动。

## §57 P11-258 实施:修 `sus`(持续带宽)的分母记账 —— **只扣与窗口有交集的空闲**

> 触发:用户「判据计算的对不对」→ 判读见 §56.9 → 用户拍板「**先修计算问题**」。
> **本轮只修记账,不动任何阈值/冷却/口径**(§56.6 的①②③ 全部不碰)。

### §57.1 判据链复核(改码前,先看这条算式喂给谁)

`sus` 是**唯一**一条「长期扛不扛得住」的证据,升档路径上承重:

| 消费点 | 位置 | 语义 |
| --- | --- | --- |
| 升档 sustained 闸 | `HeightAwareAdaptiveTrackSelection:1287` `sustained in 0 until required` | 高估 ⇒ 放行买不起的档(本场横跳的直接驱动);`-1` 也是放行 |
| 降档/换组取证 | 各处日志的 `sus=` 字段(如 §55.1「sus=23.35M 授权了一次实际只有 9.9Mbps 的切换」) | 高估 ⇒ **也会掩盖**该降档的证据 |

⇒ 它是**输入量**,不是阈值。**阈值不能在坏输入上标定**,所以先修它。

### §57.2 缺陷(§56.9-B 的正式记账)与不变量

**旧:`activeSpanMs = (now − 最老字节样本的结束时刻) − sustainedGapMs`** —— 两个减数**各自按自己的记录时刻**
滚出 60s 窗口,而空窗样本记的是 `[上次响应结束 → 本次请求发出]` 那段,它的记录时刻却是**本次请求完成**的时刻
⇒ **它覆盖的空闲区间整体落在分母窗口起点之前**,减了不在分母里的时间。

**新口径(不变量,可逐条核)**:分母窗口写成 `[spanStart, now]`,其中 `spanStart` = 最老字节样本的**起始**
时刻;分子里每一个字节都产生在 `[spanStart, now]` 内,分母里**每一秒被扣掉的空闲也都落在** `[spanStart, now]` 内。
空闲样本按「滑行段位于请求间隔的**尾部**」(loader 一直滑到决定发请求才发)归集成区间 `[t0Wall − ms, t0Wall]`,
求交后求和。

### §57.3 冲突/副作用清单(逐条标出)

1. **与 `TOP_TIER_GAP_RUNWAY_RESERVE_MS`(P11-2023 A,顶档 20s 余量)的关系**:那条决定「一个间隔里
   多少算滑行」,本轮**只改这些滑行量如何落进窗口**,不改它们的量——顶档重准入防线语义不变。
2. **与 P11-221(`BW_GAP_FEED_EST=false`,空窗不入 est)**:`est` 通道一字不动;本轮只动 `sus` 分母的**归属**。
3. **与早期「全墙钟分母」版本**:没有回退——仍是「扣滑行」,只是把扣减**限制在窗口内**;满缓冲停闸
   依旧不计入分母(§57.2 不变量)。
4. **`-1` 的产生条件会变**:旧版常因「扣完 activeSpan < 10s」出假 `-1`;新版 activeSpan 只会**变大**,
   ⇒ 假 `-1` 减少、给出真实读数的机会变多。`-1 → 放行`那条例外语义(P11-255)不动。
5. **可能变保守**:`spanStart` 从「最老样本结束」改成「起始」,分母最多多出**一笔请求的在途时长**(本场 5~11s)
   ⇒ 修好后读数会比现在**低**约 10~20%(在途 ~35M 的场子里 `sus` 从虚高的 127M 落回 ~38M)。
   **这是对的**:在途 35 Mbps 的管子上 127 Mbps 是物理不可能值。
6. **不动**:水位急救线、缓冲地板、180s/90s 冷却、P11-221、`reseedActiveWindow`、顶档不试探。

### §57.4 改动(单文件 `SabrMediaFetcher.kt`,四处)

```diff
- private class SustainedSample(val endWallMs: Long, val bytes: Long)
+ private class SustainedSample(val startWallMs: Long, val endWallMs: Long, val bytes: Long)

- private class SustainedGapSample(val endWallMs: Long, val ms: Long)
+ /** 空闲区间 = [startWallMs, endWallMs](滑行段位于请求间隔的尾部)。 */
+ private class SustainedGapSample(val startWallMs: Long, val endWallMs: Long, val ms: Long)

- private fun addSustainedSample(bytes: Long) {
+ private fun addSustainedSample(bytes: Long, elapsedMs: Long) {   // start = now − 本次请求在途时长
    ...
-   while (sustainedSamples.size > 1 && now - sustainedSamples.first().endWallMs > SUSTAINED_WINDOW_MS)
+   while (sustainedSamples.size > 1 && now - sustainedSamples.first().startWallMs > SUSTAINED_WINDOW_MS)

- private fun addSustainedGapSample(ms: Long) {
+ private fun addSustainedGapSample(ms: Long, idleEndWallMs: Long) {   // = 本次请求发出的墙钟(t0Wall)

  fun getSustainedBitrateEstimate(): Long {
-     val rawSpanMs = now - sustainedSamples.first().endWallMs
+     val spanStartMs = sustainedSamples.first().startWallMs
+     val rawSpanMs = now - spanStartMs
      if (rawSpanMs < SUSTAINED_MIN_SPAN_MS) return -1L
-     val activeSpanMs = rawSpanMs - sustainedGapMs
+     val activeSpanMs = rawSpanMs - idleInsideWindowLocked(spanStartMs, now)   // 只扣有交集的部分
      if (activeSpanMs < SUSTAINED_MIN_SPAN_MS) return -1L
-     return sustainedBytes * 8000L / activeSpanMs.coerceAtMost(SUSTAINED_WINDOW_MS)
+     return sustainedBytes * 8000L / activeSpanMs
  }
```

- 新增 `idleInsideWindowLocked(spanStartMs, nowMs)`(调用方须持 `realBandwidthLock`,逐条求交、区间不相交)。
- 新增 `trimSustainedWindowLocked(now)` —— 两串样本的窗口滚动**单点定义**:旧版在 adder 与 getter 里
  各写一份(且已互相漂移),这正是 P11-258 这类记账 bug 的温床。
- `sustainedGapMs` 累加器**删除**(不再有标量意义,避免两套账)。
- **取证**:heartbeat 加一个 `susRaw=`(字节 ÷ 未扣减墙钟跨度),真机上与 `sus=` 并排看,
  扣减量一眼可见(否则「修好了没」只能靠猜)。

### §57.5 这次改动**不修**什么(必须说清)

按 §56 的量化:**本场三处 4K 放行的判决不会翻转** —— 修好后 `sus ≈ 38M`(在途)仍 ≥ 4K 实需
`need ≈ 23~26M`,仍是放行。**横跳的主因是口径(`est` 排空窗 + `sus` 扣滑行 ⇒ 只看在途、不看占空比),
那是 §56.6-① 的阈值口径改动,本轮不做。** 本轮收益是:**拿掉一个物理不可能的输入量**(38 Mbps 的管子上报
127 Mbps)与假 `-1` 家族,让下一步的阈值标定有干净底数。若修完横跳周期不变,**是预期结果**,不该据此认为"修错了"。

### §57.6 判据 / 否证线

**判据**:①真机日志 `sus=` 不再出现物理不可能值(与 `susRaw=`、`est=`、同类 `cap=` 同量级,不再 3 倍背离);
②`bw gap ignored/counted` 与 `sus` 的背离消失(空窗整体在窗口外时,`sus ≈ susRaw`);
③真滑行窗口(满缓冲停闸 30~40s)里 `sus` 仍显著高于 `susRaw`(扣减语义**没丢**);
④升降档判决与改前同向(本场:三处放行、两处水位急救不变)。

**否证**:①`sus` 出现 > `susRaw` 或为负 ⇒ 求交写错;②满缓冲场次 `sus ≈ susRaw` ⇒ 扣减被整体吃掉,
顶档重准入防线(2026-08-31 A)失效;③低档(≤1440p)升降档时序变化 ⇒ 越界(本轮只动 `sus`,不该波及)。

### §57.7 离线自检(本地无 Android SDK,不做本地编译;此处为手算复核)

用真机日志同一时刻的数(21:16:07.151,字节样本 rn=48~56,共 284 444 676B)分别喂新旧两版记账:

| | 分母窗口 | 扣减 | 结果 |
| --- | --- | --- | --- |
| **旧版**(按 end 滚 + 标量扣减) | `now − rn48.end` = 59.33s | −41.189s(那笔 `raw=41189ms` 空窗,整体在窗口起点之前) | **125.5 Mbps**(日志实测 **127.2M**,差 1.3%,模型吻合) |
| **新版**(按 start 滚 + 区间求交) | rn=48 的 start 已 64.0s > 60s ⇒ 滚出;窗口 = `now − rn49.start` = 59.28s | 该空窗结束于 21:15:03.12 < 窗口起点 21:15:07.88 ⇒ **交集 0** | **35.6 Mbps**(与逐笔在途 31~38M、`est=37394K`、`cap=35838K` 同量级 ✓) |

**扣减语义是否还在**(判据③):21:11:55.797 那笔 `bw gap counted: 6041ms(coast=3521ms)` 的空窗区间
`[21:11:44.27, 21:11:50.31]` 完全落在当时的窗口内 ⇒ 仍**全额扣减**,`sus > susRaw` ✓(不是把扣减整体吃掉)。

---

## §58 P11-259:换源清场(非 SABR 源清**会话级** provider)+ 稳态探针 —— B 站「网速正常却播不了、黑屏无音」判读

**触发**:用户 2026-10-15「检查下日志,为什么 B 站播放会卡住」→ 追加「一般重载一次就正常了」「音频也断了 黑屏」「为什么网速正常 播不了」。
**日志**:`logs_live_20261015_205216.log`(**SONY BRAVIA 4K AE2 / mt5897**,3.1.1-alpha.6(3101106)= P11-258 已入包,20:42~20:52)。
**一句话**:卡的不是网络 —— 是 ABR 的 `est` 读到了一个**不属于本源**的值,而 B 站梯子只有一档、降无可降,于是"降档"退化成**换 codec**,撞上 MTK 解码器回收 ⇒ 视频轨挂死;整体挂死时音频一起停 ⇒ 黑屏无声,只能手动退出重进。

### §58.1 现场(时间线,均为真机日志原文)

| 时刻 | 事件 | 读数 |
|---|---|---|
| 20:42:23~20:46:12 | YouTube SABR 视频1(`IsCr756XVaU`) | `bw` 5~15M,4K 段正常 |
| 20:46:16~20:50:22 | YouTube SABR 视频2(`T0DVBru_6GY`,单流 `sid=scO6I6TtWbP7ZESMUjP1HA`) | 20:49:29 收尾 `bw=8800K sus=8357K` |
| 20:50:22.394 | **同一个 player 内**换源 → B 站 `BV1QMJ16AEWJ`(`launch step: metadata (youtube=false)`) | 全程到 20:52:03.815 才 `ExoPlayerImpl: Release` |
| 20:50:22.528 | `playurl ugc qn requested=127 returned=112 … (accepted=10/10) tracks=112:1080x1920:hvc1…, 112:1080x1920:avc1…` | 响应有 10 条轨,**只喂了同一档的 2 条** |
| 20:50:23.777 | `video size: 1080x1920` + `video first frame rendered` | **起播 1.25s** ⇒ 链路与 CDN 节点当刻没问题 |
| 20:50:26~20:51:16 | `isLoading` 每 5.0s 翻一次(11 次),`player state` **恒为 READY** | 现有探针/看门狗都判不出画面冻没冻 |
| 20:51:24.088 | `est-hysteresis downgrade held … itag-1(1920p) bufS=10s ≥ floor=8s; est=1270K < required=1469K` | **`est` 全日志唯一一次现身** |
| 20:51:39.249~20:51:54.542 | 视频解码器拆建 **4 次、AVC↔HEVC 交替**(每 ~5.1s;`MediaCodec::reclaim` → `Released by resource manager` → `Created component`) | 同高度换 codec;音频解码器全程未动 |
| 20:51:55.578 | `Surface: setFrameRate() frameRate=0.0` + `player state=BUFFERING`,此后 **无 READY、无帧输出、无音频时间戳** | 视频输出停 |
| 20:52:03.815 | 用户手动退出(`Release`)→ .831 `[c2.android.aac.decoder] Client returned a buffer it does not own` | **音频也没了**:BUFFERING 下 media3 连音频 sink 一起停 ⇒ 黑屏 + 无声 |

### §58.2 `est` 在判据链里的位置(**按规矩,先理一遍再改**)

`est` = `bandwidthMeter.getBitrateEstimate()`,在 `HeightAwareAdaptiveTrackSelection.updateSelectedTrack` 里叫 `effective`。整条链上用到它的地方:

①**降档 C 路径** `required > effective`(每轮评估,本场就是它:1469K > 1270K);
②**水位急救**(`bufferedDurationUs < DOWNGRADE_BUFFERED_US` 8s 且水位不涨 ⇒ 无视 est 直接降);
③**升档** est 门 / 升档地板 / 满缓冲 trial 的 est 地板(`upgradeEstFloor`);
④`canUpgrade` 的缓冲腿与降档后 30s 缓冲门槛;
⑤**冷却提前解除**(P11-151(b):`estNow ≥ declared×1.1`);
⑥顶档 sustained/容量闸的对照量(P11-255 后顶档已不与低档分家,但闸仍读 est)。

**本轮只改"换源之后 ABR 读到的第一个值",不动 ①~⑥ 的任何阈值、冷却、口径、优先级** ⇒ 不引入新的判据冲突(冲突面在 §58.7 列的那几项,另开一轮)。

### §58.3 缺陷:会话级 provider **只接线、不拆线**

`SabrBandwidthMeter` 里 9 个 provider(`realBpsProvider` / `sustainedBpsProvider` / `sustainedRawBpsProvider` / `reseedBandwidthProvider` / `measuredBitrateProvider` / `measuredSegCountProvider` / `silenceHangProvider` / `refillCapacityProvider` / `roundTripProvider`)**全部是会话级的** —— 每一个都指向某一场 SABR 会话的 `SabrMediaFetcher`。接线点全仓只有一处:`DefaultSabrChunkSource.kt:154`(拿到 fetcher 时注入);**拆线点一个都没有**。

于是同一个 player 播下一个视频时(真机就是"SABR → B 站 DASH"):
- B 站是 http(s) 源,根本不经过 Sabr chunk source ⇒ 没人重新接线;
- `realBpsProvider` 仍指向上一场**已结束**的 fetcher;窗口过期后 `getRealBitrateEstimate()` 返回 -1(`realBwBytes <= 0`,P11-167 起不再返回 0);
- `getBitrateEstimate()` 于是回落到 delegate = `DefaultBandwidthMeter`,而它**每个 PlayerScreen 实例只建一次**(`PlayerScreen.kt:320` 的 `remember{}`)、**跨视频不重置**,滑窗里混着上一场 SABR 的 paced 读取样本(上一场日志单笔 POST 实测 `REAL 1685052B 6373ms → 2Mbps`,是服务端 pacing 不是链路速度;本仓注释早已记过它 `1M↔437M` 跳变);
- 实测:上一场收尾 est=**8800K** → B 站起播 62s 后 est=**1270K**,而链路没变(起播 1.25s 出首帧)。

### §58.4 为什么这一条会升级成"黑屏 + 无声"

1. `est(1270K) < required(1469K)` ⇒ 每轮评估都想降档;
2. 但 B 站梯子只有**一档两种编码**(见 §58.7-①)⇒ 降档候选 `f.height in 1 until currentHeight` 恒空,水位急救算出 `lower < 0` 后**静默 return**;
3. ⇒ 唯一还能"降"的动作变成**换 codec**(同高度、跨族)⇒ 每 ~5s 拆建一次 MTK 解码器。这正是本仓已记过的坑(`HeightAwareAdaptiveTrackSelection.kt` 类头:"MTK codec2 回收脏实例 ~5s×2 … 视频冻住、用户被迫手动退出");
4. 20:51:55.58 进 BUFFERING 后再没出来,**音频一起停** ⇒ 黑屏 + 无声。
5. **兜底为什么没赶上**:整体挂死判据是"位置冻结 8s(`StallThresholdMs`)且先进入 STATE_BUFFERING";从 20:51:55.58 起算,开枪 ≈ **20:52:04.1**,比用户 20:52:03.815 退出**只晚 ~0.3s**。而 20:50:26~20:51:16 那 **50 秒恒为 READY**(位置在走)⇒ 位置冻结看门狗结构性失明;视频冻结看门狗要 BUFFERING + 12s,那段里两次 BUFFERING 各只有 ~0.2s ⇒ 也攒不够。
6. **而且 app 自己的自动重载救不了**:`retryKey` 只重跑同一个 player 的 `setMediaSource`(`PlayerScreen.kt:1916`),`bandwidthMeter` 是 `remember{}`(一个 PlayerScreen 一个)⇒ **自动重载不重置计**,污染的 est 原样还在;只有退出播放器再进(新 player → 新计)才干净 —— 这就是用户说的"重载一次就正常"。

### §58.5 两条竞争解释与判别式(本轮只解决一半)

- **①provider 污染**(§58.3):est 的来源根本不是本源 ⇒ 本类要修的 bug。
- **②底层计真的只测到 1.27Mbps**(CDN 节点慢):`CdnSelector` 每次 resolve 会重选节点,退出重进可能换到好节点 ⇒ "重载一次就正常"也解释得通。

**判别式** = 本轮新增的 `launch bw:` 行:`wired=true` 且 `real ≈ est` ⇒ ①;`wired=false`(unwired)且 `est == delegate` ⇒ ②。
**必须先说清**:`est=1270K` **也可能是 ② 的真实读数**,本仓现有日志无法区分(单 PID 抓取,看不到 audio HAL;也没有周期性帧计数)。本轮只堵死 ① —— 它无论如何都是 bug;②要等 `launch bw:` + `steady probe` 的真机数据再判。若 ② 成立,则"换 codec"这条路仍是错的解法(应该走"重新 resolve 低一档"),但那是 §58.9-②。

### §58.6 改动清单

| 文件 | 改动 |
|---|---|
| `SabrBandwidthMeter.kt` | 新增 `clearSessionProviders()`(清 9 个会话级 provider)+ `diagEstimateSources()`(只读;打印 `est/real/delegate/wired` 四项) |
| `PlayerScreen.kt` | 换源处:非 SABR ⇒ `clearSessionProviders()`;新增一行 `launch bw: sabr=… cdnHost=… est=… real=… delegate=… wired=…`(**只打 host,不打带 token/签名的完整 URL**);新增稳态探针 `steady probe`(5s):`state/pos/fwdBuf/rendered 帧计数/isLoading/video codec/bw[…]` |

### §58.7 本轮**不修**什么(必须说清)

①**B 站梯子只有一档**(`PlaybackRepository` 的 `selectedQualityTracks` 只留 `track.id == selectedQuality.id`,而 playurl 返回 10 条)—— 这是"降无可降"的根源,但属结构变更:要把 5 档 10 条轨进合成 MPD,且 Representation id 必须加 codec 后缀(**现在同档两条轨 id 都是 `0_112`**,违反 MPD 的 AdaptationSet 内 id 唯一性);
②`HeightAwareAdaptiveTrackSelection` 的 `var best = length - 1` / `bestHeight = -1` **幽灵初值**(让同高度跨族换轨成为可能;本仓已在 `initialSelectedIndex` 修过同一脚枪,候选循环里这份还在);
③`isTopCodecVariant` 靠 `sampleMimeType` 区分 codec —— 对 YouTube 成立(VP9=webm vs AVC=mp4),对 B 站两条 `video/mp4` 轨**恒真 ⇒ 粘 codec 判据失效**;
④竖屏 height 语义(1080x1920 被读成 `1920p`;4K 竖屏 2160x3840 会 ≥ `TOP_TIER_MIN_HEIGHT` 被当顶档);
⑤看门狗阈值/口径(8s 与 12s、"只认 BUFFERING"、READY 期视频输出被停无法识别)。

### §58.8 判据 / 否证线

**判据**:①B 站(非 SABR)起播那行 `launch bw:` 为 `wired=false`;②SABR 源那行 `wired=true` 且 `real ≈ est`(没误伤 SABR);③`steady probe` 的 `rendered` 能区分"逐行递增(画面在动)"与"停住(画面冻)";④若复现时 `wired=true` 且 `real` 是一个明显不属于本源的陈旧值 ⇒ ①解释成立。
**否证**:①B 站那行仍 `wired=true` ⇒ 清场没生效;②SABR 会话出现 `real=unwired` ⇒ 把 SABR 的线也拆了(误伤,必须回退);③`launch bw:` 行里出现完整 URL/token ⇒ 取证红线,立即改。

### §58.9 待办

①`MobilePlayerScreen.kt` 有同一个 provider 洞(本轮未动);
②B 站全档梯子 + Representation id 唯一化;
③`best` 幽灵初值 + `isTopCodecVariant` 的容器 mime 盲区;
④竖屏 height 语义;
⑤看门狗口径(READY 期 + "视频输出被停"判据);
⑥`steady probe` 取证完成后删除;
⑦**让 DASH 路径也喂 `SabrAbrMemory.noteSelectedHeight`**(见 §58.10-①),并复核"竖屏 height=1920 落进重档"。

### §58.10 追加(同日二次判读,用户追问「问题是 YouTube 影响 B 站吗」):跨源残留**不止带宽计一条**

**①`SabrAbrMemory` 是进程级单例,而 `selectedHeight` 只有 SABR 侧在喂** ——
`noteSelectedHeight()` 全仓唯一调用点是 `DefaultSabrChunkSource.kt:338`(视频 chunk source 每次 `getNextChunk` 喂)。
⇒ B 站是 `DashMediaSource` 路径,**没有任何人更新它**,于是 B 站播放期间 `selectedHeight` 仍是**上一场 YouTube 的档高**(本场 4K 段 ⇒ 2160/1440)。
⇒ `heavyTierBufferedCapUs()`(`HEAVY_TIER_MIN_HEIGHT = 1440`、`HEAVY_TIER_BUFFERED_CAP_MS = 20_000`)按"重档"返回 **20s**,
经 `PlayerScreen` 建 player 时接的 `createTvPlaybackLoadControl(bufferedCapUs = { SabrAbrMemory.heavyTierBufferedCapUs() })` 生效
⇒ **B 站播放被套上"20s 缓冲上限"**。该上限的立论(P11-230)是 4K 的 Java 堆样本占用(50s×28.6Mbps≈180MB),
而 B 站这条只有 ~1.7Mbps ⇒ **纯属跨源残留,不是内存安全需要**。
且即使正确喂:竖屏 1080x1920 的 `height = 1920 ≥ 1440`,照样落进重档 ⇒ 与 §58.7-④ 的竖屏 height 语义是同一个坑的两个面。

**②同一 player / 同一 bandwidthMeter 实例跨视频复用**(设计如此,但放大了 ①③);
**③高度键的冷却记忆跨视频存活**(`trialFail` / `topTierStartupBlocked` / `readAhead` / 最近操作事件,均为 `SabrAbrMemory` 单例字段)。

**关于 `est=1270K` 的归属 —— (a) 已被本日志排除,剩 (b)/(c) 分不开**:
- **(a) 陈旧 SABR fetcher 的窗口值 —— 已排除**,三条硬证据:
  ①heartbeat 的 `bw=` 就是 ABR 读的同一个量(`DefaultSabrChunkSource.kt:372` 打的正是 `bandwidthMeter.getBitrateEstimate()`);
  ②`fetch … REAL … est=8800K`(`SabrMediaFetcher.kt:1585`)打在 `recordRealBandwidthSample`(`:1571`)**之后** ⇒ 它是**加完样本**的窗口值;
  ③20:49:29 之后到换源(20:50:22)**一笔新样本都没有**(无 `fetch rn=` / `MEDIA_END`),而 realBw 窗口全仓只有四处写(声明 / `reseedActiveWindow` / `addRealBwSample` / trim)、**没有任何拆除清零路径**
  ⇒ 该 fetcher 的冻结值 = **8800K**。若 `realBpsProvider` 当时生效,ABR 在 20:51:24 就该读到 8800K;它读到 1270K ⇒ **provider 返回的是 -1,`est` 来自 delegate**。
- **(b) delegate 滑窗里还留着 YouTube 样本** vs **(c) B 站 CDN 当刻真的只有 1.27Mbps** —— 这两条本日志**分不开**(本地无 Android SDK / 无 media3 源码,其窗口权重与淘汰口径不凭空断言)。
- **两处已撤回的错误论证**(2026-10-15 二次复核):
  ①"(a) 的最后聚合值可能被 paced 样本拉到 ~1M,所以可能就是 1.27M" —— **错**:冻结值就是 8800K,它报不出这个数;
  ②"(b) 的话读数会偏高,所以指向 (c)" —— **错**:`DefaultBandwidthMeter` 取的是**样本中位数**而非聚合吞吐,窗口里混着 paced 的 2Mbps 样本时中位数可以很低 ⇒ (b) 不能被这样削弱。

**下次复现的预测表**(判据 = `launch bw:` + `steady probe`):

| 观察 | 结论 |
|---|---|
| 起播行 `real=unwired`(-1)、`delegate ≈ 8.8M`,随后 `est` 掉到 ~1.2M | YouTube 的窗口**确实被带进来了**(前段是 (b)),随后被 B 站样本冲掉 ⇒ 稳态转 (c) |
| 起播行 `delegate` 就已经 ~1.2M | 直接是 **(c)**:节点/链路当刻真的慢 ⇒ 修法走 §58.9-②(降无可降时重新 resolve 低一档 / 换节点),不是内存式清理 |
| `wired=true` 且 `real ≈ est` | 推翻上面 (a) 的排除,回来重查 |

**副产品**:"`realBpsProvider` 指向已结束会话"这个 bug 无论如何都要修(P11-259 已修),但它**不是**本次播放失败的成因 —— 成因在 delegate 那一侧(或链路)。

---

## §59 P11-272:2026-10-25 晚场「连续重载」判读 —— 线路真的塌到 ~1Mbps,不是 ABR 幻觉

**日志**:`logs_live_20261025_225501.log`(进程 8434,视频 `k0PzNmERKPM`)。用户问「是不是真的网速带宽不够」+「连续重载」。

### §59.1 现场(原文数字)

| 时刻 | 事实 |
|---|---|
| 22:47:11–22:48:19 | 正常场:1080p60 `itag=303`(10,139,944bps),`fetch REAL` 5–23Mbps(`6,556,598B/2,301ms→22Mbps`、`5,648,548B/1,946ms→23Mbps`),`bufS` 1.2s→**47.5s** |
| 22:48:19→22:50:35 | gap **135,688ms**;`steady probe` 的 `pos=796113ms` 在 22:49:44–22:50:19 完全不动 ⇒ 用户暂停 |
| 22:50:24 恢复 | `fwdBuf` 20,802ms → 22:50:49 只剩 **92ms**(几乎零供给) |
| 22:50:35 | `fetch rn=15` → 22:50:53 `timeout (fail=18002ms bwNow=-1)`,零字节 |
| 22:50:53 | `buffer-critical downgrade 1080p → 720p60(itag=302)` |
| 22:51:09.577→22:51:15.485 | `itag=139 seq=84 contentLen=60,994` → 同一段 `MEDIA_END 60,994B`:60KB 用了 **5.9s ≈ 83kbps** |
| 22:51:48 / 22:52:45 / 22:53:45 / 22:54:31 | 4 次自动重载(每次新 sid)。每次 `rn=0 REAL`:1,290,010B/9,632ms(**1Mbps**)、1,290,014B/13,770ms(**<1Mbps**)、2,185,953B/10,048ms(**1Mbps**)、2,185,953B/15,885ms(**1Mbps**) |
| 之后每笔 | `itag=302 seg=168/169/170` 与 `itag=139 seg=84/85` 全部 6–8s 超时;`zero-reply` 实读 17,412B / 0B |
| 22:54:55 | 用户退出播放器进设置页,没有一场自己恢复 |

### §59.2 判据:是真的带宽不够(四条硬证据)

1. **同一份响应的耗时直接掉了 7–20 倍**:起播 init 1.0MB/1,355ms(5Mbps)→ 重载后 1.29MB/9,632ms(1Mbps);前一小时同一进程还有 12–23Mbps 的连续样本。
2. **不是"档位要太高"**:51kbps 的音频段 `itag=139` 60,994B 都要 5.9s(83kbps);4 场里连音频也 `Read timed out`。管道本身就几乎不供数。
3. **不是某个会话/URL 粘住**:4 次重载都是新 `sid`(aTgk…/Tjdq…/XGs_…/BnMg…)+ 新 URL,慢速形状完全一致。
4. **同一台机器当天能跑多快**:12:29–13:08 中位数 32–88Mbps,20:39–20:50 27–53Mbps ⇒ 不是设备/解码/应用上限;20:51–21:06 与 22:51–22:54 两次塌到 <1Mbps 并同样进入重载环,是**时段性的线路/节点拥塞**。22:55:00 同期普通网络正常(`BiliWebDav ping code=200 elapsed=1500ms`)⇒ 塌的是 **googlevideo 这条路**,不是整条宽带断。

**读数纠偏**:`est=5,561,418K / 2,437,690K / 3,419,583K` 这类值是 media3 `DefaultBandwidthMeter` 被 `SabrDataSource` 的内存瞬时读污染的 delegate 值,**不是真实带宽**;本场真实吞吐只看 `fetch rn=N REAL …B …ms → xMbps`。

### §59.3 为什么变成「连续重载」(应用侧放大器,本轮只记录不改)

- 每次重载后选中档恒为 `itag=302`(4,992,150bps):ABR 行 `sel=4 bitrate=4992150`,同场 `bw=1,071K / 749K / 1,740K / 1,100K` 时仍未落到 480p/360p(只记录观察,未判死因)。
- **起始档是 720p(用户设置)**:每场都在 `NewPipe SABR harvest … startHeight=720 defaultQualityMax=null defaultItag=298` ⇒ `YoutubeStartQuality=Q720`(默认是 Q480),`startupLockHeight=720`;`bestIndexOf` 在同高度先偏好顶档 codec(VP9)再比码率 ⇒ 选中 `302`(4,991,150)而不是 `298`(3,943,175)。首帧后 `releaseStartupLock()` 会松开,但整场 `sel` 一直停在 4。**因果**:720p 决定"塌网后每次重载都以 5Mbps 开局",链路 1Mbps 是根因;两者叠加才是无限重载。弱网下 480p(1.21–1.37Mbps)仍不够,只有 ≤360p(0.63–0.74Mbps)能稳。
- 一个 `contentLen=2,114,525` 的 720p60 段在 ~1Mbps 下要约 17s;饥饿期 `callCap=8,000ms`(P11-173)+ `silence=3,000ms`(`min(8s, bufAhead/2)`,bufAhead<6s 时)⇒ 每段必被切;`evict → stall auto-retry → 新会话 → 还是 302` ⇒ 约每 50–60s 重载一次。
- 因此即使 1Mbps 链路本可播 360p,这条链也永远落不到能播的档。

### §59.4 结论

- **对用户问题的回答:是,这段窗口里线到 YouTube 的可用带宽真的不够 720p60**(实测 0.8–1.7Mbps,720p60 要 5Mbps),不是播放器误判、也不是解码/GC。
- **本轮不改 ABR**:按 §39 规矩,改升/降档前要先把整条判据链重新走一遍并写结论;本轮只留证据。后续若要修「重载后落不到可播档」,候选方向写在 §59.3,单独立项。
- **下次复现的判别式**:连续 2 场新会话 `fetch REAL` 都 <2Mbps ⇒ 链路问题(换节点/等时段);`REAL` 有 5Mbps+ 但段仍超时 ⇒ 回到 silence/callCap 与 ABR 档位查。

---

## §60 P11-273:2026-10-25 "不时画面卡顿/冻住、音频正常" —— 4K 升档被打回时的**空段占位 + 解码器重配**,不是网络

**日志**:`logs_live_20261025_225501.log`(进程 3141/19871,YouTube SABR,VP9)。用户问「不时有画面卡顿音频正常的现象 检查下原因」。

### §60.1 现场:视频解码器 0 帧,音频时钟照走

以 11:51 这场最完整(单位均为日志原文):

| 时刻 | `steady probe` |
|---|---|
| 11:51:16.527 | READY pos=65368 rendered=**3927** fwdBuf=11631 |
| 11:51:21.534 | READY pos=70372 rendered=**4228**(+301,60fps 正常) |
| 11:51:26.539 | READY pos=75377 rendered=**4528**(+300,正常) |
| 11:51:31.546 | BUFFERING pos=76910 rendered=**4620**(+92,已开始掉) |
| 11:51:36.553 | READY pos=80560 rendered=**4620**(**+0**) fwdBuf=**27239** |
| 11:51:41.560 | READY pos=85569 rendered=**4620**(**+0**) fwdBuf=**42763** |
| 11:51:46.565 | READY pos=90567 rendered=**4822**(+202,恢复) |

`rendered` 取自 `ExoPlayer.videoDecoderCounters.renderedOutputBufferCount`(`PlayerScreen.kt:2578`)⇒ **10 秒内视频解码器输出 0 帧**;同一时间 `pos` 前进 8.66s、`fwdBuf` 从 10s 涨到 43s。音频轨道继续(`AudioTrack getTimestamp_l(341)` 在 11:51:32 仍有活动)⇒ 用户看到的就是"画面冻住、声音照走"。**排除网络/缓冲**:冻结期间缓冲 27–43 秒,下载吞吐 23–29Mbps。

### §60.2 触发链(6/6 同签名)

每次冻结前都出现同一条链:**ABR 升 2160p → 缓冲水位急救打回 1440p → 服务端跳过切换点请求的段 → 空段占位 → 视频解码器重配 → 掉帧/冻帧**。

| 时刻 | 4K→1440p 打回 | `server skipped seg`(P11-92) | 解码器重配 | 掉帧(probe 实测) |
|---|---|---|---|---|
| 11:51:25–41 | `buffer-critical downgrade 2160p@48904126 → 1440p`;`top-tier cooldown 180s` | seg16 itag315 + seg17 itag308(两笔 `bytes=0`) | 1080→1440(`CCodecConfig raw.crop/size`) | **10s 0 帧** |
| 12:41:31–42 | 2160p→1440p | seg176 itag308 `bytes=0` | 1440 reconfig + `video size: 2560x1440` | 60→28→44fps,约 10s |
| 12:53:13–33 | `buffer-critical downgrade 2160p@36237578 → 1440p` | seg314 itag308 `bytes=0` | 1440 reconfig | 20→13fps,约 10s |
| 13:06:14–24 | `buffer-critical downgrade 2160p@29140203 → 1440p` | seg16 itag308 `bytes=0` | 2160→1440 reconfig | 21fps,约 5s |
| 20:46:50–47:02 | `buffer-critical downgrade 2160p@33169739 → 1440p` | seg100 itag308 `bytes=0` | 1440 reconfig | 23.6fps,约 5s |

日志全文 `server skipped seg` 恰好 **6 次**,6 次都紧跟 `chunk completed: media ... bytes=0`,6 次都紧邻 `CCodecConfig: c2 config diff ... raw.crop.height` 与 `video size:` 变化,6 次之后都出现 `rendered` 增速下降或归零。**没有一次发生在纯网络慢的会话**(22:51 那场是 `stall detected`+整场重载,不是本症状)。

### §60.3 机制与排除项

- **不是网络**:冻结窗口 `fwdBuf` 27–43s、`fetch REAL` 23–29Mbps;而 22:51 的重载场是 `fwdBuf=83ms`+超时,形状完全不同。
- **不是 codec 族切换**:全程 `video=vp9`,`c2.mtk.vp9.decoder` 同一实例,只有 `raw.crop/raw.size` 分辨率变化(1080↔1440↔2160)。所以 P11 "VP9 粘性梯子" 挡不住这一类。
- **不是解码器重建**:期间没有 `CCodec allocate`/`Release`,是同一 VP9 解码器内的格式重配。
- **空段是关键导火索**:`getNextSegment: server skipped seg N itag 315/308 (fresh ahead=[N+2,N+3]) → 空段占位跳过(P11-92)`,即 SABR 切轨时服务端只肯从更后面的段开始推,我们插了一个 0 字节占位段。该空段本身不产生样本,而随后的 `video size:`/`c2 config diff` 说明视频渲染器正在跨分辨率重配 —— 两者叠加时,视频管线会有 5–10 秒不吐帧;音频缓冲独立,所以声音不断。
- **为什么"不时"而不是每次**:4K 每次被打回都会 `top-tier cooldown 180s`,即约每 3 分钟才再试一次;每次再试就是这个窗口 ⇒ 观感为隔一阵卡一次。

### §60.4 本轮结论

- **根因不在"网速"**,在**4K 升档被打回时的切轨路径**:空段占位 + 分辨率重配让视频渲染停 5–10 秒。
- **不修改代码**:按 §39 规矩,动 4K 升降/冷却前需先重走判据链;且真正该动的是"切轨空段"与"重配期渲染"这条独立链路,不是带宽判据。
- **后续候选方向(未实施,单独立项)**:
  ① 切轨后遇到 `server skipped seg` 时,直接用服务端已推来的段(fresh ahead)而不是插空占位,避免解码器在"空段+新分辨率"之间重配;
  ② 跨分辨率切换时,等首个真实样本到手再做 format 切换(或把切换点固定到下个完整段),避免解码器空转;
  ③ 复核 4K 冷却到期后的再试是否值得(每次再试都换一次 5–10 秒卡顿);若保留,至少让再试不触发分辨率重配。
- **判别式(下次真机)**:出现卡顿时,先看 `steady probe` 的 `rendered` 是否停住而 `pos` 继续;若停住,再看前后 10 秒内是否有 `server skipped seg` + `bytes=0` + `CCodecConfig c2 config diff`。三者齐 = 本症状,不要再往网络方向查。

### §60.5 优化方案(用户追问「有优化方案吗 正常切换时没有空隙的」「没有预判吗」)

**先确认事实:正常切换本来是无缝的** —— 11:51:01/06 的 `720→1080→1440` 两次切档,`init` 后直接拿到真实媒体段,`rendered` 全程 300/5s,没有空段。有间隙的只有**切到"服务端游标已越过请求段"的档**这一种(4K 试探、刚播过的档回切):服务端只推 N+1/N+2,当前代码在 [SabrMediaFetcher.kt:906-934](../app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrMediaFetcher.kt#L906-L934) 插**空段占位**(P11-92) → 视频缺一段 + 解码器重配 → 5–10s 无帧。

**现状没有"事前预判"**:`fresh ahead` 是**服务端响应之后**才算出来的,拿到后只能插空段补救;`P11-130` 预取是唯一的事前动作,但被判定会抢响应预算、已收窄;`servedIndexesInGroup` 只约束材料会话的可选档,不解决切换点。所以现在全是事后补救。

**方案 A(推荐,预判式切换点)**
1. `SabrMediaFetcher` 暴露两个只读量:`hasSegment(itag, seq)`(包一层 [SabrFormatInfo.hasSegment](../app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrSegment.kt#L123))与 `sessionPushCursor`(最近一笔响应里跨格式推到的最大 seq)。
2. [DefaultSabrChunkSource.getNextChunk](../app/src/main/java/com/kirin/mt/core/youtube/sabr/media/DefaultSabrChunkSource.kt#L409) 在 `updateSelectedTrack` 之后加"切换预判":`selectedIndex` 变了 → 算新档当前 `segmentNum`;若新档 `!hasSegment(segmentNum)` 而旧档有该段(或旧档 chunkIndex 覆盖该段)→ **本次仍从旧档出 chunk**,记 `pendingSwitch=newIndex`;下一轮新档能供段(或游标已到 N+1)→ 从新档出 chunk。切换点自然落在 N+1,旧档补 N,**时间线没有洞**。
3. 新档首笔媒体请求直接用 `max(segmentNum, sessionPushCursor)`,不再请求已被游标越过的 N —— 这是"预判跳段",替代现在的"响应后插空段"。
- 约束:grace 只在旧档该段**已在缓存**时生效,且最多 1–2 段;降档急救时若旧档也没有该段,不 grace(直接切,接受一个段的重配)。

**方案 B(降档优先命中缓存)**
- `retainAll` 现在每次响应后清掉非当前格式的缓存([SabrMediaFetcher.kt:839-853](../app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrMediaFetcher.kt#L839-L853))。保留"上一个选中档"最近 1–2 段(按字节上限,4K 段 12–16MB 要并入 P11-230 的内存预算),降档时优先用缓存段,不再请求已被游标越过的段。

**方案 C(减少触发,不是无缝)**
- 4K 冷却(180s)到期再试时抬高门槛(缓冲 ≥ N 秒、sustained ≥ declared×margin),或把 4K 试探改成"不改变播放档的静默测量"。这只能减少卡顿次数,不解决切换路径本身。

**方案 D(关键帧对齐)**
- 空段之后剩下的 5–10s 很可能是在等下一个关键帧:新档首段不是 sync frame 时继续用旧档,直到下一个关键帧。需要从 `ChunkIndex`/首样本 flags 取。

**优先级**:A(必做,直接消掉空段)→ B(降档体验)→ D(残余卡顿)→ C(止损)。
**验证判据**:同一 4K 试探场景下,切换边界不得再出现 `bytes=0`;`rendered` 在切换前后任意 5s 窗口 ≥280(60fps 源);`720→1080→1440` 正常切换行为不变。**验收对照**:升档允许最多多等 1 段;降档在旧档段已缓存时不允许等。

### §60.6 P11-274 实施(方案 A + B 的合并最小版)

**改动文件**:`SabrMediaFetcher.kt`、`DefaultSabrChunkSource.kt`。

**`SabrMediaFetcher`(旧档 grace 缓存,方案 B)**
1. 视频档切换时(`selectFormat`)把切走那一档**最近 3 段真实媒体**抄进独立 grace 缓存(`downloadedSegments` 已被 `getSegment` 消费掉的不抄;空段占位不抄);上限 48MB,小堆(<256MB)压到 16MB。
2. 切档后立刻 `retainActiveFormats()` 清一次 `initializedFormats`,保证旧档不再进 `selectedFormatIds` / `bufferedRanges`(**P11-92 回归防线**);grace 缓存独立存放,不参与请求编码。
3. 新增 `hasRealSegment(itag, seq)`(排除空段占位)与 grace 直出:旧档请求命中 grace 缓存时**不发网络、不写回 `initializedFormats`**。
4. `initializedFormats` 改 `ConcurrentHashMap`——`hasRealSegment` 在 loader 线程读,普通 HashMap 有读写竞争。

**`DefaultSabrChunkSource`(切档预判,方案 A)**
1. `updateSelectedTrack` 检测到切档后,记 `pendingSwitchIndex` / `graceFromIndex` / `graceSegmentsLeft = 2`。
2. `resolveSwitchTarget()`:新档已有真实当前段 → 正常切;没有 → **先向新档预发一次请求**(把服务端游标处的 N+1/N+2 推来),再用旧档 grace 缓存顶当前段,切换点顺延;两者都不成立才回落到旧行为。
3. grace 期间 chunk 的 `trackFormat` 改用**实际 holder 的 format**(否则 sample queue 会按新档格式解旧档字节);`[grace]` 标记打进 `chunk completed` 日志。
4. 起播/seek 队列为空时不 grace;最多顶 2 段。

**验证判据(下次真机)**:
- `switch grace(P11-274)` 出现时,`chunk completed ... [grace]` 与 `getNextSegment: grace hit` 成对出现;
- 切换边界不再出现落地的 `bytes=0` 空段;`rendered` 前后 5s 窗口 ≥280(60fps 源);
- `720→1080→1440` 正常切换不变(不出现 grace 行);
- grace 缓存日志 `keep=[...] bytes=...` 不超过 48MB(小堆 16MB)。

## §61 P11-281 起播 30s 降档冻结判读 + 判据链复核(2026-10-26,dev.r2249)

**起因**:用户「好像 最开始30s播放都有卡顿 都是网络问题吗」→「之前起播30s不太会出现卡顿」→「做吧」。
真机 `logs_live_20261026_234019.log`(dev.r2249)23:34 段:续播 159s,720p 起播。

### §61.1 现象(证据)

```
23:35:39.632  trial upshift (buffer-full probe): bufS=26s threshold=20s → itag303(1080p) declared=5352805 est=3351K sus=1272K
23:35:39.622  prefetch held (P11-244 带宽闸): itag303(1080p) declared=5352K > est=3351K×1.5 — 够不着先不预取
23:35:52.363  buffer-critical downgrade: bufS=13s itag303/1080p@5352805 → 720p@3162748 roundTrip=8095ms
23:35:52.364  grace cache(P11-274): itag303 keep=[33, 34] bytes=3368667
23:35:52.365  selectFormat: dropped formats=[303] (P11-274)
23:35:52.369  fetch rn=9 itag=302 seg=38 ... → 23:35:57.725 REAL 1872788B 5345ms
23:35:52.524  steady probe pos=189277ms rendered=1821
23:35:57.538  steady probe pos=189277ms rendered=1821   ← 5.0s 双冻结
23:35:57.772  BUFFERING → .828 READY,恢复 30fps
```

同场对照:23:11 段 720p 稳定、fwdBuf 48s、rendered 每 5s +150(30fps)、零 BUFFERING;23:13 段带宽
17–30M、1080→1440 升档只有 14–46ms 的 BUFFERING。**所以不是「每次起播都卡」,也不是纯网络**。

### §61.2 判据链复核(按 §39 口径逐条对)

升档侧(#0–#11):#0 冷却/#1 served/#2 逐级/**#4 trial-fail 冷却**/#5 canUpgrade/#6 capacityGate/#7 sustainedGate/
#8 顶档闸/#9 trialOverCapacity/#10 trialUpgrade/#11 climbBufferFloor。本例:#2–#5 通过;#6/#7 拦下普通升档,
但 **#10 试探绕过 #6/#7**;#9 用 `required`(tier need,不一定是 declared)比 `upgradeEstFloor×1.5`,
本例日志的 `×1` 是整数除法显示问题(`TRIAL_MAX_OVER_CAPACITY_PERMILLE=1500 / 1000 = 1`),实际门槛是 1.5×;
303 未被拒 ⇒ 说明 303 的 `required` ≤ 5080K(declared 5352K)。**#10 与 P11-244 预取闸直接冲突**:
预取闸用 `declared > est×1.5` 判定「够不着、不预取」,试探却用 `required` 判定「可以试」⇒ 切过去时
目标档一个字节都没预取。

降档侧(A–E):A 水位急救(`bufS<8s`、下漏、5s 宽限)在本例 `bufS=13.3s` 本不该触发,实际触发的是
**P11-203 的交付节奏腿**(roundTrip=8095ms);B 带宽闸(`est≥声明×1.15 && meas≥声明`)不成立;
C est 滞回、D 升档后 10s 宽限(本例已过 13s)、E 提前解除未参与。降档本身是对的(3.3M 撑不住 5.35M)。

### §61.3 冲突清单(单独看都对,叠起来成 5s 冻结)

1. **#10 试探 ⟂ P11-244 预取闸**:预取拒绝目标档,试探仍切 ⇒ 切换无预取数据。
2. **P11-274 grace ⟂ 「旧档 N+1 必须已下载」**:`resolveSwitchTarget` 只有
   `hasRealSegment(fromItag, fromSeg + 1)` 才肯用旧档顶位;但播放器可能还有 13.3s **已进 sample queue**
   的旧档数据,N+1 没下载不代表不能继续播。本例 grace 只有 [33,34](当前要 38/39)⇒ 不顶位。
3. **P11-274 立即清档 ⟂ 无缝切换**:`selectFormat` 立刻 `retainActiveFormats()` 把旧档整条丢掉,
   旧档的 13.3s 数据在 fetcher 侧已不可用;而 `resolveSwitchTarget` 又只能同步 `warmSegment` 新档
   (5.3s),loader 被阻塞 ⇒ pos/rendered 双冻结。
4. **P11-92 缓冲尾防线 ⟂ 保留旧档**:P11-274 立即清档是为了旧档 bufferedRange 不拖服务端游标;
   保留旧档供 chunk 又必须让它不进 `bufferedRanges`。
5. **单槽 grace ⟂ 快速升→降往返**:`captureGraceCache` 每次 `graceSegments.clear()`,降档时旧档 303 的
   grace 覆盖了升档时 302 的 grace;但即便多槽,13s 后的当前段(38/39)也不在切换点那 2–3 段里
   ⇒ **多槽不是本病的解**,真正的解是切换期间保留旧档可继续供 chunk。

### §61.4 修法(P11-281,最小改动)

- `SabrMediaFetcher` 新增 `graceSourceItag`(正在切走的旧档):
  - `retainActiveFormats` 保它;请求 `bufferedRanges` **排除**它(P11-92 防线不变);
  - `selectFormat` **不再**立即 `retainActiveFormats`(旧档留到切换完成);
  - `setGraceSourceItag(-1)`(切换完成/放弃)时立刻 `retainActiveFormats()` 恢复 P11-274 清理口径。
- `DefaultSabrChunkSource.resolveSwitchTarget`:
  - 切档时记 `graceSourceItag = 旧档`;
  - **降档**(target.height < from.height)且目标档当前段未供上:**不**同步 `warmSegment`,
    改为 `fetcher.prefetchFormat(target)` 把目标档挂到下一笔请求的 preferred,然后用旧档顶位
    (`SWITCH_GRACE_MAX_SEGMENTS` 仍为 2);旧档的下一段请求会顺带把目标档推来,新档有真实当前段
    后下一次预判自然切换;
  - 升档路径保持原样(先 warm 再 grace),避免动已验收的 4K 升档行为;
  - 所有「完成/放弃切换」出口清 `graceSourceItag`;
  - 新增日志 `switch grace(P11-281 downgrade)` / `switch source(P11-281)`。

**刻意不改**:#10 试探门槛、#9 的 1.5× 口径(它用 `required`,不是 declared)、`upshift reseed` 的
1.2× 容量夹(均属既有设计);单槽 grace(§61.3-5 证明加槽不解决本路径)。

### §61.5 验收 / 否证线

- **验收**:同类降档(1080→720/1440→1080)时日志出现
  `switch grace(P11-281 downgrade): ... 继续顶位`,且前后 5s `rendered` 增量 ≥280(60fps)/≥140(30fps),
  不再出现 `pos` 与 `rendered` 同时不动;随后出现 `switch source(P11-281): ... → -1` 与
  `switch source cleared(P11-281): dropped formats=[旧档]`。
- **否证**:①若旧档顶位期间服务端把游标拖在旧档上、目标档迟迟不推 ⇒ 检查 `bufferedRanges` 是否仍包含
  旧档(应被排除);②若 2 段 grace 用尽仍切换卡顿 ⇒ 目标档预取未生效,需评估把 `SWITCH_GRACE_MAX_SEGMENTS`
  提到 3 或改异步 warm;③若升档路径出现新的 P11-92 回退 ⇒ 检查 `graceSourceItag` 是否在升档完成时被清。

## §62 P11-282 SABR 带宽估计不再回退被污染的 delegate(2026-10-27,3.1.2-alpha.3)

**起因**:用户「看看最新日志 只是带宽不够吗」→「先看看历史有没有处理过 再改」。
真机 `logs_live_20261027_004122.log`(3.1.2-alpha.3,`dur=1733000ms`,续播 ~1198s)。

### §62.1 历史:处理过两次,但留着当前这条缝

1. **P11-167(2026-09-21,`docs/youtube-web-sabr.md` §5.11.14)**:用户暂停被当成零供给 →
   `est=0K` → 直落 144p。修法:超长 gap 不计 active est;`getRealBitrateEstimate()` 在
   `realBwBytes <= 0` 时返回 **-1**,由 `SabrBandwidthMeter` **回退 delegate**;当时的判断是
   「delegate 天然免疫空转」。同时加 `fmtEstForLog()` 把 -1 原样打成 -1。
2. **P11-259(2026-10-15,本文件 §58.3)**:真机证实 **delegate 不免疫** —— 它被 `SabrDataSource`
   的内存瞬时读样本污染(1M↔437M),每个 PlayerScreen 只建一次、跨视频不重置,自动重载也不重置。
   修法:新增 `clearSessionProviders()`,**只对非 SABR 源拆线**;SABR 的 `real=-1 → delegate`
   回退**原样保留**。新增 `diagEstimateSources()` 打印 est/real/delegate/wired。
3. **残留缺口(本条)**:SABR 源、窗口零字节(连续 8s 超时)→ `real=-1` → 回退 delegate →
   读到污染值。P11-167 的「delegate 免疫」前提被 P11-259 推翻,但回退路径没跟着改。

### §62.2 本次证据

```
00:37:06.649  fetch rn=2 exception: timeout (fail=8001ms bwNow=-1)
00:37:07.658  YtSabrAbr: ... bw=1307182K
00:37:08.121  steady probe ... bw[est=1307182K real=0K delegate=1307182K wired=true]
00:37:13      fwdBuf=1957ms
00:37:18      fwdBuf=92ms
00:37:23      stall detected @pos=1198056ms buffered=69%   (buffered=总缓冲百分比 1198/1733;fwdBuf 才是 92ms)
```

- `real=0K` 是 `diagEstimateSources()` 把 `-1 / 1000` 整除打出来的,实际是 `-1(证据不足)`;
  P11-167 的 `fmtEstForLog()` 没被这个新诊断复用 —— 显示口径回退。
- 同一场 00:39:57 行 `delegate=683040K`(683Mbps),再次证明 delegate 滑窗里是内存读样本。
- 真实链路本身也差:720p 首段 `1598890B / 8657ms ≈ 1.5Mbps`,随后连续 8s/12s 超时零字节;
  1440p 场 `9147228B / 21153ms ≈ 3.4Mbps`。**但假 est 让 ABR 在漏光前没有降档**。

### §62.3 修法(避免重蹈两次旧坑)

`SabrBandwidthMeter`:
- 新增 `lastRealBps`:每次 `real >= 0` 记录;**`real == -1` 时返回最后一次有效真实值**;
- 新增 `initialSeedBps = delegate.getBitrateEstimate()`(构造时 = `youtubeStartQuality.seedBps()`);
  会话内从未测到真实值 → 返回 seed,**不回退 delegate**;
- `realBpsProvider == null`(非 SABR 源)→ 仍走 delegate(行为不变);
- `clearSessionProviders()` 一并重置 `lastRealBps`;
- `diagEstimateSources()` 把 `-1` 打成 `-1(证据不足)`,并新增 `last=` 一项。

**为什么不是 0 / 不是 delegate**:0 = 把「证据不足」当「带宽为零」→ P11-167 的 144p;delegate =
P11-259 已证实的污染值(本次 1.3Gbps)。last-valid 是唯一同时避开两者的取值:最坏是沿用一个
稍旧的乐观值,但会被后续真实样本/水位急救/往返闸校正,不会出现 1000 倍高估。

### §62.4 验收 / 否证线

- **验收**:连续超时后 `steady probe` 的 `est` 应停在最后一笔真实值(百 K~数 M),不再出现
  `est=1307182K` 这类 >100M 的跳变;`launch bw` 行出现 `real=-1(证据不足) last=<…> delegate=<…>`,
  且 SABR 会话的 `est` 不等于 delegate;ABR 应在 `fwdBuf` 漏光前降档。
- **否证**:①若 `real=-1` 且 `last=-1` 时 est 恒等于 seed、导致冷启动迟迟不升档 ⇒ 可接受(起播画质
  本来就该稳),但若长时间不升需查真实样本是否根本没进来;②若非 SABR 源(B 站)行为变化 ⇒ 说明
  provider=null 分支被误改,必须回退;③若仍出现 >100M 的 est ⇒ 检查是否还有别处直接读 delegate。

## §63 P11-284 首包稳定性:首段交付前的第一次失败不计入 active est(2026-10-27,3.1.2-alpha.4)

**触发**:用户「看下最新日志 起播还是卡顿」→「1 要判的是首包稳定」。真机
`logs_live_20261027_011218.log`(XQ-EC72/Android 16,3.1.2-alpha.4)。

### §63.1 现象

```
01:07:52.546  MobilePlayer: playerState=2(BUFFERING) pos=0
01:08:10.562  fetch rn=0 exception: timeout (fail=18003ms bwNow=-1)     ← 首包零字节
01:08:11.925  fetch rn=1 REAL 540752B 1357ms → 3Mbps est=223K           ← 重试 1.36s 就成功
01:08:12.114  downgrade 480p → 144p: est=223K sus=-1 bufS=5s
01:08:12.114  downgrade fail cooldown: 480p excluded 90s reason=supply
01:08:12.114  MobilePlayer: playerState=3(READY)                        ← 起播 19.6s
```

随后实测 2~8Mbps,但 480p 已进 90s 冷却,梯子只能 144p→720→1080→1440→2160 乱跳。
**不是 P11-281 的切档冻结,也不是 P11-282 的 delegate 污染**;是首包慢启动被当成链路容量。

### §63.2 判据链复核(§39 口径)

- **降档 A 水位急救**:本例 bufS=5s 但重试后水位在涨,未触发(起播期 P11-219 也要求
  `maxObserved>0` 才参与);
- **降档 C est 滞回**:`required(480p×0.85) > est(223K)` 且 `bufferHoldsCurrentTier=false`
  (bufS 5s < 本档急救线 8s)⇒ 当前档被 `continue` 刷掉,最高可负担只剩 144p。**这是本次主路径**;
- **冷却**:降档即记 `480p excluded 90s`(supply),随后即使 est 回到 4~8M 也不让回 480p;
- **升档侧**:与本次无关(还没进升档)。

### §63.3 冲突 / 缺口

1. **P11-160 已记「首笔零字节停顿 ≥16.5s 是服务端慢启动,不该被杀」**,但 `recordRealBandwidthFailure`
   在首包失败时仍按「0 字节 / 18s」记入 active est 窗口 ⇒ est=223K,与已知结论直接矛盾。
2. P11-167 的「无证据不是零带宽」只处理了**窗口内完全没有字节**(-1),没处理「窗口里混了一笔
   18s 零字节慢启动 + 一笔 1.36s 正常交付」这种**混合窗口**。
3. P11-282 的 last-valid/seed 兜底只在 `real == -1` 生效;本例窗口已有字节(所以 est=223K),
   兜底不参与。
4. P11-237 的「缓冲够就不降档」要求 `bufS ≥ 本档急救线(8s)`,起播 bufS=5s 不满足 ⇒ 拦不住。

### §63.4 修法(用户口径:判首包稳定)

`SabrMediaFetcher`(只动带宽样本记账,不动任何 ABR 阈值/冷却/优先级):

- 新增 `sessionVideoItags`(会话视频 itag 集合,含同高度多 codec,避免只认 primary itag);
- 新增 `firstVideoPacketDelivered`(本会话是否已交付过 ≥ [REAL_BW_MIN_BYTES] 的**视频**真实段)
  与 `preDeliveryVideoFailures`;
- **首段交付前的第一次视频请求失败**:仍记 silence-hang / zero-reply / round-trip / fetch-gap
  (这些是「本档没供上」的证据,真挂死要靠它们),但**不调用 `recordRealBandwidthFailure`**
  ⇒ 不污染 active est;打日志 `first video packet failed before delivery ... NOT counted in active est`;
- **第二发及以后、或已交付过首段后的失败**:照旧入账 ⇒ 真挂死/连续失败仍会降档;
- 首段真正交付时打 `first video packet delivered after N slow-start failure(s) — first-packet stable`。

**为什么不是「起播 N 秒内一律不降档」**:那会把真挂死的起播也钉在原档(用户明确要的是
「判首包稳定」,不是按时间一刀切)。这里只豁免**第一次、且尚未交付任何视频段**的失败:
- 一次慢启动 + 快速重试 ⇒ 稳定,不降;
- 两次连续失败、或重试虽成功但交付速率低 ⇒ est 仍会塌,照常降档(重试成功那笔本身会计入 est)。

### §63.5 验收 / 否证线

- **验收**:同场景日志出现
  `first video packet failed before delivery (fail=…ms) — server slow-start, NOT counted in active est`
  → `first video packet delivered after 1 slow-start failure(s) … first-packet stable`;
  随后 **不再出现**`downgrade 480p → 144p: est=…` 与 `480p excluded 90s`;画质应停在起播档附近。
- **否证**:①若真挂死场景(首包失败 + 重试也失败)被豁免挡住 ⇒ 第二发失败已在入账,不应发生;
  若发生,查 `preDeliveryVideoFailures` 是否被会话重建重置;②若首包成功后 est 仍偏低 ⇒ 检查
  `sessionVideoItags` 是否漏了同高度 codec(如只认 135 漏 244);③若非 SABR 源受影响 ⇒ 本改动只在
  `SabrMediaFetcher`,不应波及。

## §64 P11-286 起播升档 settle + 保留最后交付档(2026-10-27,3.1.2-alpha.5)

**触发**:用户「看下最新日志 开始30s多次卡顿 明明之后升到了1440」→「做吧」。

### §64.1 证据(`logs_live_20261027_095655.log`,XQ-EC72,`h2va6oiQTRU`)

```
09:54:58.352  SABR ready (480p)
09:55:00.731  first frame; startup lock released
09:55:08.820  10s 冷启动锁期满:480p → 720p(只有 init)
09:55:12.731  cleanup dropped formats=[244] (audio=139 video=303 pending=[303] prefetch=303)  ← ★
09:55:09.7    720p init; 09:55:12.7 1080p init; 09:55:20.7 1080p media
09:55:17.708  BUFFERING pos=13096 videoFmt=244(仍渲染 480p)
09:55:23.7    1440p init; 09:55:27.5 1440p media(11.6MB)
09:55:27.435  BUFFERING pos=19783 videoFmt=244
之后稳定 1440p;09:56:47 已爬 2160p 又降回 1440p(P11-281 降档 grace 生效)
```

带宽 `est 10→30Mbps`,1440p 段正常交付 ⇒ **不是带宽、也不是 P11-284 首包**(本场无慢首包)。

### §64.2 判据链冲突

1. **升档无 settle**:`canUpgrade` 只有「实例创建 10s」+「降档后缓冲≥30s」;`nextUpgradeHeight`
   只保证一次一档。**目标档只要 init 到、media 还没到,下一轮评估就能继续升下一档** ⇒ 09:55:09/12
   连跳两级,新档 media 全挤在途。
2. **清档口径看 ABR 选择、不看实际交付**:`retainActiveFormats` 保 `videoFormat`(ABR 已选 303)、
   pending、prefetch、graceSource;`lastDelivered=244` 不在其中 ⇒ 09:55:12.731 把**播放器仍在渲染**
   的 480p 清掉。播放器的 `videoFmt` 到 09:55:27 还是 244,源却已没了 ⇒ 13s/19.8s 两次 BUFFERING。
3. **P11-281 graceSource 也跟着 ABR 走**:09:55:08 记为 244,09:55:09 就被改成 302,09:55:17 清掉;
   真正在播的 244 早已不在保护范围。
4. 每次换分辨率触发解码器重配 —— 数据无缝也挡不住这一下(用户体感的"多次卡顿")。

### §64.3 修法(最小改动,只碰 settle 与保档口径)

**A. 升档 settle(`HeightAwareAdaptiveTrackSelection`)**
- 新增 `UPGRADE_SETTLE_MS = 4000`:距上次升档不足 4s 不许再升;
- 新增「当前选中档必须已经真正交付过视频 media」:`SabrBandwidthMeter.getLastDeliveredVideoItag()
  == 当前 selected 的 itag` 才放行升档;未交付 ⇒ 本轮到下一轮都不升(等 media 到);
- 只挡 `isUpgrade` 候选(普通 + 试探),降档/同档换 codec 不受影响;
- 日志 `upshift held (settle, P11-286): ...`(每实例一次)。

**B. 保留最后交付档(`SabrMediaFetcher`)**
- 新增 `lastDeliveredVideoItag`:任何**视频媒体**成功交付(≥ [REAL_BW_MIN_BYTES])就更新;
- `retainActiveFormats` 保它(即使已不是 ABR 选中档);新档交付后该值更新,旧档下一次 cleanup 自然清掉;
- 请求 `bufferedRanges` 在它 ≠ 当前 `videoFormat` 时**排除**它(P11-92 口径:旧档缓冲尾不能拖游标);
- 与 P11-274 grace / P11-281 graceSource 并存,互不替代。

**不动**:10s 冷启动锁、逐级爬、缓冲地板、试探水位线、降档滞回、冷却、P11-281 降档 grace。

### §64.4 验收 / 否证线

- **验收**:起播升档日志应满足:①每次 `sel=` 升档之间 ≥4s;②升档前当前档已有
  `chunk completed: media`;③不再出现 `cleanup dropped formats=[仍在播的档]`;④13s/19.8s 那种
  BUFFERING 消失;最终仍能爬到 1440p(只是晚几秒)。
- **否证**:①若当前档 media 永远不到 ⇒ 升档永久卡住(这是正确行为:当前档都没供上,不该继续爬;
  真挂死由 stall/水位兜底);②若快速链路 4s dwell 导致 1440p 明显变慢(>60s) ⇒ 把
  `UPGRADE_SETTLE_MS` 降到 3s;③若 `lastDeliveredVideoItag` 让旧档在 `bufferedRanges` 里拖游标 ⇒
  检查排除条件是否把 `videoFormat` 也排了。

## §65 P11-291 恢复「旧档保到新档 pending」的清理时序(2026-10-27,3.1.2-alpha.6 后)

**触发**:用户「旧档保留到新档 pending 应该沿用」→「为什么之前要清掉旧档」。

### §65.1 旧档为什么要清(P11-92,2026-09-13)

SABR 请求体**没有显式目标段号**;服务端按请求里**全部 `bufferedRanges` 的最大 endSegmentIndex+1**
起推。切档后旧档若还在 `initializedFormats` 里,它的 bufferedRange 会被编码进请求 ⇒ 服务端从旧档
缓冲尾起推,只回 N+1/N+2,请求的 N 永不到 ⇒ 6 连试 → `SABR terminal: exhausted` → evict → 整场
重载。真机 `logs_live_20260913_124126`:三轮重载、`no seg` 60 次全 itag308;请求 14→回 15/16、
21→22/23、34→35/36。反证:手切 1440 重建播放器、请求只带自身格式(`selectedFmts=2`),服务端
**精确回请求段**(35→35),215 段零 `no seg`。所以 P11-92 清旧档的目的是**让它不进 bufferedRanges**,
不是省内存。

### §65.2 为什么现在可以不清

P11-274 起把旧档段放进独立 grace 缓存(天然不进请求);P11-281/286 把旧档留在
`initializedFormats` 但**显式从 bufferedRanges 排除**(`graceSourceItag` / `lastDeliveredVideoItag`)。
既然「不进 bufferedRanges」已经做到,就没必要在切换完成的瞬间删数据。

### §65.3 改动(P11-291)

- `DefaultSabrChunkSource.resolveSwitchTarget`:**删除所有出口的 `fetcher.setGraceSourceItag(-1)`**
  (7 处)。切换完成/放弃都不在 chunk source 清旧档。
- `SabrMediaFetcher.setGraceSourceItag(-1)`:**不再立即 `retainActiveFormats()`**,只记状态。
- 真正清理挪到 `getNextSegment` 的 `media()` 收尾:当 `req.formatItag == videoFormat?.itag`
  (选中的新档真的发起并拿到了 media 响应)时,先清 `graceSourceItag`,再跑 `retainActiveFormats()`
  丢掉旧档。日志:
  `switch source cleared(P11-291): selected itagX media delivered → drop old itagY`。
- 期间旧档仍在 `retainActiveFormats` 的 keep 集合里,且被 `bufferedRanges` 排除(P11-92 不变)。

**语义**:P11-274 前的「旧档保到新档 pending,下一次 media() 后 cleanup 才丢」;不同点是旧档数据
在等待期仍可被播放器使用,而不是靠 3 段 grace 缓存。

### §65.4 验收 / 否证线

- **验收**:`switch source cleared(P11-291): … media delivered` 出现在**新档 media 响应**那一行
  之后,而不是切换完成的瞬间;不再出现「刚 `dropped formats=[X]`,紧接着 playerState=BUFFERING 且
  videoFmt=X」;升档/降档切换的短 BUFFERING 减少;无 `no seg` / terminal / 整场重载(P11-92)。
- **否证**:①若旧档长时间不被清(memory 涨、日志无 cleanup)⇒ 选中档一直命中缓存不发 media;需在
  下一次 getNextChunk 强制 cleanup(可加一次性超时);②若重新出现请求 N 回 N+1/N+2 ⇒ 检查旧档是否
  仍被编码进 bufferedRanges(graceSource/lastDelivered 的排除条件);③若起播/seek 变慢 ⇒ 检查
  queue 为空时旧档是否被误留。

## §66 P11-295 起播梯子恢复老「快速连跳」:非顶档升档不逐档 settle + 不走同步 warm(2026-10-27)

**触发**:用户「看看移动端日志,以前切档没有这么明显的卡顿」→「做吧」。

### §66.1 对照证据(同一台手机 XQ-EC72)

**老 r2187/r2188(2026-10-11/12,`startHeight=720`)**

```
20:47:27.169  upshift itag303(1080p)
20:47:27.580  cleanup dropped formats=[302] (video=303 pending=[139,303])
20:47:28.821  upshift itag308(1440p)          ← 1.6s 内连跳
20:47:30.365  cleanup dropped formats=[303] (video=308 pending=[308])
解码器实际 crop:720(20:46:39)→1440(20:47:52)→2160(20:47:57)  ← 1080 从未上屏
全场 BUFFERING:1 次(起播 pos=0),换档处 0
```

**alpha.7(2026-10-27,`startHeight=480`)**

```
11:09:45 480→720; 11:09:50 720→1080; 11:10:26 1080→1440
11:10:17 CCodec→720; 11:10:32→1080; 11:10:59→1440   ← 每档都上屏
每次 switch source 后各有一次 BUFFERING(22/12/16ms)
```

**结论**:老代码 ABR 跑在播放器前面,深缓冲下中间档被 cleanup 丢掉、从未解码;P11-286 的逐档
settle 把每档都变成实际播放,重配次数 2→3–4,叠加 P11-274+ 切换路径的 brief BUFFERING。

### §66.2 改动

**A. `HeightAwareAdaptiveTrackSelection`**
- 新增 `STARTUP_RAMP_MS = 60s`:起播窗口内,**非顶档**升档不套 settle(`upgradeSettled`),
  允许 ABR 快速连跳;顶档(≥2160)仍走 settle。
- 稳态(60s 后)与非顶档/顶档规则不变。

**B. `DefaultSabrChunkSource.resolveSwitchTarget`**
- 非顶档**升档**直接 `pendingSwitchIndex=-1; return selectedIndex` —— 不调用同步 `warmSegment`、
  不做 grace,交给正常 chunk 流去取(对齐 P11-274 前)。旧档仍由 `graceSourceItag` 保留到新档
  media 到达(P11-291)。
- **降档**保持 P11-281 的 grace/prefetch 非阻塞路径;**顶档升档**保持 `hasRealSegment`/warm 保护
  (防 P11-289 的 15.9MB 首段漏光重载)。

**不动**:P11-281 降档 grace、P11-291 清理时序、P11-286 `lastDelivered` 保留、P11-92 范围排除、
顶部 10s 冷启动锁、缓冲地板、试探/冷却。

### §66.3 验收 / 否证线

- **验收**:起播 60s 内 ABR 在 1–2 个评估周期内连跳到可负担档(日志 `sel=` 快速变化),播放器
  解码器 crop 只停在少数档位(如 480→1440,跳过 720/1080),换档 BUFFERING 次数下降;稳态
  (60s 后)升档仍受 settle(间隔 ≥4s + 当前档 media);无 stall/重载。
- **否证**:①若快速连跳导致目标档没数据、画面卡住 ⇒ 说明正常 chunk 流来不及,需要对非顶档
  恢复「当前档 media 已到」这一条(但不必 4s dwell);②若 2160 仍重载 ⇒ 检查顶档 warm/settle
  是否被误豁免;③若稳态升档变回连跳 ⇒ 检查 `startupRamp` 的 60s 窗口是否按实例创建计时。

---

## §67 2026-10-27 21:47 TV 两次重载判读:1440p 悬崖 + 降档 grace 被服务端格式切换打死

**场次**:`logs_live_20261027_214727.log`(3.1.2-alpha.8 / 3102108,BRAVIA 4K AE2,Android 14,
MediaTek `c2.mtk.vp9.decoder`)。21:39:53 SABR 会话 `sSFNoD6C88gNQKjFTX5Z5w` 起播(itag298 720p),
同进程 `30599` 内两次整场重载:

| # | 时刻 | 入口 | 位置 |
|---|------|------|------|
| 1 | 21:42:42.000 | `stall detected, auto-retry #1` `buffered=10%` | 149675ms |
| 2 | 21:47:00.531 | `playback error, auto-retry #1: Source error`(code=2000) | 396307ms |

两次都是同一根因的两个阶段:**1440p VP9(声明 25692513bps,实测 8.4–11.2Mbps)在 6–8Mbps 链路上**。

### §67.1 重载 #1:试升 1440p 后,18s 整调用上限把在途视频段整笔作废(供给端)

```
21:40:17.452  trial upshift 1080→1440(itag308 declared=25692513)
              upshift reseed: est baseline → 24701K(seed 12348000B/4000ms)   ← 突发口径,非稳态
21:41:04.050  video size: 2560x1440(解码器已上屏)
21:41:50.489  fetch rn=18 REAL 9500721B 12385ms → 6Mbps est=6136K
21:42:08.532  fetch rn=19 exception: timeout (fail=18003ms bwNow=-1) → evict
21:42:26.561  fetch rn=20 exception: timeout (fail=18003ms bwNow=-1) → evict
21:42:33.234  player state=BUFFERING
21:42:42.000  stall detected, auto-retry #1 @pos=149675ms buffered=10%
              stall-reached cooldown: 1440p excluded 90s
```

- **两笔超时都是「请求音频段、响应里塞着 1440p」**:`rn=19 itag=139 seg=15`、`rn=20 itag=139
  seg=16`,`reqHeight=0` ⇒ 走 `SabrCallTimeoutMsLow=18s`;而响应里推的是 308 的 8.7MB / 5.9MB
  段(21:42:13 `MEDIA_HEADER itag=308 seq=29 contentLen=8740920`、21:42:26 `seq=30 5893226`)。
  6Mbps 下 8.7MB ≈ 12s、两段连推 >18s ⇒ 整笔被砍,在途视频段全部作废(21:42:40 才落地的
  `MEDIA_END seq=29` 也救不回来)。
- **ABR 在这 25s 里没有评估点**:ABR 只在 chunk 完成后评估;21:42:08 之后直到 21:42:40 没有
  新段完成。唯一一次判定 21:42:08 `est=6136K < required=21838K` 被 est-hysteresis 缓冲标准
  压住(`bufS=23.6s ≥ floor=8s ⇒ 不降档`)。
- 结果:`fwdBuf 24400 → 19391 → 14372 → 9350 → 4337 → 92ms`(21:42:08→21:42:33),8s 后看门狗
  判死 ⇒ 整场重载,`startPos=149675`。

### §67.2 重载 #2(新形态):降档 grace 求旧档,服务端已切新档 ⇒ 6 连空转 ⇒ terminal

```
21:45:56.388  trial upshift 1080→1440(bufS=41s ≥ threshold 39s)
21:46:38.152  video size: 2560x1440
21:46:49.519  buffer-critical downgrade: bufS=5s 1440p→1080p roundTrip=22601ms
              switch source(P11-281): graceSourceItag -1 → 308
              prefetch: 候选档 itag303 随下一请求预取(窗口 30s)
21:46:49.727  FORMAT_INITIALIZATION_METADATA itag=303 ... (服务端从这笔起只推 303)
21:46:52.488  attempt 1: prefetch canceled(此时撤销已晚,会话游标已切到 303)
21:46:52.5~55.8  attempt 2..6: 全是 `no seg 73 itag 308`(响应 372–433KB 全是 303 seq 73/74)
21:46:55.821  SabrDataSource open: terminal seg=73 itag=308 → evict
21:47:00.531  ExoPlayer Source error(ERROR_CODE_IO_UNSPECIFIED)→ auto-retry 整场重载
```

- 降档走 P11-281 grace:旧档 308 `left=2→0` 继续顶位,目标 303 挂 `prefetchFormat`。**下一笔请求
  (rn=28)的 `preferredVideoFormatIds` 里因此同时出现 308 与 303**,服务端随即把会话切到 303,
  此后每笔都只回 `303 init + 303 seq 73/74 + 139`,**308 一段都不给**。
- 请求格式仍是 308(grace 旧档在播,chunk source 要 seg 73),6 次重试零退避、每次 0.3–0.7s,
  全部落空 ⇒ `SabrTerminalException` ⇒ `SabrLoadErrorHandlingPolicy` 对 terminal 返回
  `C.TIME_UNSET` ⇒ ExoPlayer 立即致命 ⇒ 应用 auto-retry 整场重载。
- **P11-92 空段顶位救不了**:它只认「同格式更新的段」(`fmt.downloadedSegments` 里 `it > req.segment`);
  这次新鲜段属于**另一个 itag**(303),`fmt`(308)里没有 ahead ⇒ 不走该分支。
- **结构死锁(本次要记的点)**:`graceSegmentsLeft` 在 seg 72/73 两次 `resolveSwitchTarget` 后已归零,
  按理下一次 `getNextChunk` 就会切到 303 自愈;但 loader 卡死在 `getNextSegment` 的 6 次重试循环里,
  chunk source 根本没机会再被调用 ⇒ **切换自救路径被自己的重试循环锁死**。P11-281 引入
  `graceSourceItag`,P11-130 预取又恰好是掰动服务端格式的那根杠杆,两者叠加才出现这条。

### §67.3 结论

同一根因(1440p 在 6–8Mbps 上)的两个死法:

1. **供给端**:18s 整调用上限按 `req.formatItag` 的高度选档,音频请求承载 1440p 大段 ⇒ 必被砍;
   ABR 又只在段完成时评估 ⇒ 来不及降档。
2. **逃生路径**:降档 grace 请求旧档 + 服务端已被 prefetch 掰到新档 ⇒ 旧档永远拿不到,
   6 连空转直接 terminal 判死整场。**这不是网络抖动,是代码路径能自愈却没自愈。**

### §67.4 候选修法(未实施,按项目规则先落判据再改)

1. **(小,直击重载 #2)**`getNextSegment` 重试循环:请求格式 == `graceSourceItag` 且响应只推来
   切换目标档 ⇒ 立即放弃(抛瞬态错误回 chunk source),让 `graceSegmentsLeft=0` 后的切换生效;
   或对 grace 旧档把 `MAX_ATTEMPTS` 降到 1–2。
2. **(更稳)**grace 期间不给目标档挂 `prefetchFormat`(P11-281 的那一句),避免请求体里出现新档
   把服务端会话掰过去;等旧档段到手再预热。
3. **(ABR,需先补判据链)**`est < 校准 need` 时用**预计耗尽时间**(`bufS / (need/est − 1)`)而不是
   `bufS < 8s` 才降档;`callCap` 按响应里实际推来的最高档算,而不是只按 `req.formatItag`。
   这一条会改 §39 的滞回/地板,必须先按 §39 口径逐条对完再动。

### §67.5 历史对照:以前有这个问题吗

全量扫 `Y:\download\bilitv\logs` 247 份日志(2026-09-09 ~ 2026-10-27):

| 现象 | 历史 |
|------|------|
| `exhausted N attempts`(6 连空转 → terminal → 整场重载) | **老形态**:09-09~09-20 高频(09-13 两场 14/10 次、09-20 多场单场 4~22 次),当时成因是 WEB-SABR「服务端只推 251/396,我们选 140/302」+ 预取抢响应预算;`cancelPrefetch`(P11-136/137)与 P11-92 之后**9-21 至 10-26 的 60+ 份日志里 0 次**。今天 21:47 是**回归**,不是新机制。 |
| 降档 grace 请求旧档(P11-281) | **新路径**,10-26 才落地。日志库里只跑过两次:`10-27 09:56`(2160→1440)旧档下一段命中 grace 缓存(`grace hit itag315 seg=19`)**没向服务端要旧档** ⇒ 切换正常完成、无 `no seg`;`10-27 21:46`(本场)旧档下一段 308 seg 73 **不在**缓存 ⇒ 必须问服务端 ⇒ 服务端已被 prefetch 掰到 303 ⇒ 死锁。 |
| `stall detected` 整场重载 | **常见**:10 月 32 份日志共 94 次;1440p 试升后漏光的同族此前也有(如 10-25 20:42 段)。 |

**判据**:降档 grace 是否安全,取决于「旧档下一段是否已在 grace 缓存」。在缓存 → 安全(09:56 场);
不在缓存 + prefetch 已随请求发出 → 服务端切档后旧档永远拿不到 ⇒ **必死**。今天 21:46 正好落在后者。

### §67.6 归因:是不是改动导致的

构建确认:`v3.1.2-alpha.8` tag 指向 `0bb5e0d2`(HEAD),包含 P11-295 的两个提交
(`ff8474de` 起播快速连跳 + `0bb5e0d2` companion internal)。

| 重载 | 归因 | 依据 |
|------|------|------|
| **#2(terminal)** | **是,P11-281 引入的回归**(2026-10-26) | P11-274 的 grace 分支带守卫 `hasRealSegment(fromItag, fromSeg+1)` —— 旧档下一段**已在缓存**才顶位,结构上不会向服务端要旧档;P11-281 的降档分支删掉了这个守卫(`DefaultSabrChunkSource.kt` `if (isDowngrade) { prefetchFormat(targetItag); if (graceSegmentsLeft > 0) return graceFromIndex }`),同时把目标档挂进 `preferredVideoFormatIds`。两个条件叠加才可能出现「请求旧档 + 服务端已被掰到新档」。P11-281 之前,降档走的是同步 `warmSegment(target)` 并立即切到目标档,没有这条路径。 |
| **#1(stall)** | **否,不是新改动引入的失败模式** | 1440p 试探(P11-130 时代)、`est-hysteresis held`(P11-237/240)、18s 整调用上限(P11-153)都不在近期改动里。P11-295 只把起播梯子加快了;同一动作在 **21:45:56(起播 3 分钟后、60s 快速窗口早已结束)** 照样发生并照样崩 ⇒ 与 P11-295 无关。 |

**结论**:#2 是回归,应修(修法见 §67.4 第 1/2 条);#1 是老悬崖,P11-295 只是可能把 1440p 试升提前了几秒,
不是成因。两件事叠在同一会话里才显得像「连续两次」。修 #2 之后,#1 仍会以 stall 形式出现(除非动 ABR)。

### §67.7 修复(P11-297,2026-10-27)

**位置**:`DefaultSabrChunkSource.resolveSwitchTarget` 的降档分支。

**改法**:grace 的前置条件增加 `fetcher.hasRealSegment(fromItag, fromSeg + 1)` —— 旧档**下一段**
必须已在本地(`initializedFormats` 或 grace 缓存,`hasRealSegment` 两处都查)。不满足时:

- 不进 grace(`graceSegmentsLeft` 不扣);
- **不调用 `prefetchFormat(targetItag)`** —— 目标档不再进入本笔请求的 `preferredVideoFormatIds`;
- 直接落到下面的 `warmSegment(target)` + `return selectedIndex`,回到 P11-281 之前「同步 warm 新档」
  的行为。

**为什么是这条**:降档 grace 的安全性完全等价于「旧档下一段在本地」——
在本地时 chunk 不碰服务端,P11-281「不阻塞 warm」的收益成立;不在本地时唯一出路是向服务端要
旧档,而请求体里的目标档会把会话掰走(本场实测),必死。用「在本地」这一个判据同时挡掉死锁,
并把代价限制在「最坏一次切换停顿」,而不是整场重载。

**日志**:
- grace 生效:`switch grace(P11-281 downgrade): ... (旧档段已在本地)`(新增后缀);
- 跳过:`switch grace skipped(P11-297): 旧档 itagX(Yp) seg=N 不在本地 —— 不求服务端(...),直接切 itagZ`。

**验收**:缓冲临界降档时出现 `switch grace skipped(P11-297)`,随后正常 `switch source cleared(P11-291)`,
不再出现 `no seg … itag <旧档>` 连试、`SABR terminal` 或整场重载;旧档段在本地时仍走原 grace(日志带新后缀)。

**否证 / 残留风险**:若仍出现「请求旧档 → no seg」(说明还有别的创建路径,例如切换前已创建、之后被
media3 重试的旧档 chunk),下一步在 `SabrMediaFetcher.getNextSegment` 重试循环加防线(请求格式 ==
`graceSourceItag` 且响应只推来目标档 ⇒ 立即放弃)。本次按最小改动只改创建点。

### §67.8 真机验证(dev.r2264,2026-10-27 23:05)

日志 `logs_live_20261027_230518.log`(alpha.8 之后的首个 debug,含 P11-297)。

**P11-297 通过**:

- `switch grace skipped(P11-297)` **5 次**、grace 行带「旧档段已在本地」**3 次**;
- `no seg … after attempt` **0**、`exhausted N attempts` **0** —— 旧死锁未再出现;
- 决定性一场:23:02:57 缓冲 79ms → 23:03:00.7 `buffer-critical downgrade 1440p→1080p`(
  旧档 seg 65 在本地 → grace;seg 66 不在本地 → skipped)→ 23:03:08.9
  `switch source cleared(P11-291): selected itag303 media delivered → drop old itag308`。
  切换正常完成,**没有** 6 连空转 / terminal。

**仍存在(均与 P11-297 无关)**:

1. **22:38:59 4K 切档后播放管线冻结 10s**(新问题,最值得查):22:38:28.671 cold-start ladder
   升 315 → 22:38:44.808 `switch source cleared … drop old itag308` → **22:38:45.9 起
   `pos=623250ms` / `rendered=17113` 双冻结**,`state` 一直是 READY(`fwdBuf=15888ms` 不变);
   期间**没有**任何 `CCodecConfig config diff` / `video size: 3840x2160` / `chunk completed:
   media itag=315`,同刻 fetcher 在流式收 `rn=42` 38MB/23s。10s 后 media3 内置
   `StuckPlayerDetector` 抛 `StuckPlayerException`(code=1003)→ 整场重载。
   判断:播放线程卡在解码器/渲染侧(MTK VP9 4K 重配),不是网络(缓冲 15.9s、带宽 38M)。
   注:我们自己的 8s 看门狗只覆盖 BUFFERING,「READY 但位置不动」由 media3 的 10s 检测兜底。
2. **22:39:04 `auto-retry #2 @pos=0ms`**:在 `ExoPlayerImpl.release()` 内由
   `PlayerScreen.forceExitPlayer`(Back 键)触发 —— 退出路径上错误监听器仍执行了重试,误重载。
3. **23:03:05 stall 重载**:老 1440p 悬崖(est=6301K vs itag308 实测 ~11.9M);ABR 到 bufS=5s
   才降档,新档首段 23:03:08.9 才到,比 8s 看门狗晚 3.4s。P11-297 的 skipped 正常生效,不是死锁。
4. **23:03:14 新会话 `InvalidPoToken (status=3)`** → 再重试,23:03:24 恢复(已知 PoToken 问题,单独)。

### §67.9 诊断补丁(P11-298,2026-10-27)

目的:§67.8-1 的 4K 切档冻结有两个候选机制(段号落到播放头之后 vs 播放线程/渲染卡住),
现有日志分不开。**只加日志、不改行为**,取证后按 `grep P11-298` 全部删除。

1. `YtSabrSwitchDiag: chunk itag=… seg=… playheadMs=… loadMs=… startMs=… queue=… prevItag=… prevNext=… selIdx=…`
   - 触发:每次 ABR 切档后 30s 内(`SWITCH_DIAG_WINDOW_MS`)的 chunk 创建。
   - 读法:`seg` 的 `startMs` 明显大于 `playheadMs`(如播放头 623s、请求段起点 649s)⇒ 段号选到了
     播放头之后;若 `playheadMs ≈ loadMs` 且段对得上 ⇒ 段选择正常。
2. `YtSabrSwitchDiag: request non-selected itag=… seg=… video=… audio=… grace=…`
   - 触发:loader 请求的 itag 不是当前选中的视频/音频档(切档/grace 现场)。
3. `getNextSegment slow(P11-298): itag=… seg=… cost=…ms cached=… video=… audio=… grace=…`
   - 触发:单次 `getNextSegment` ≥ 5s。与 `fetch rn=` 行对照 = loader 在等哪一段、等多久、是否本有缓存。
4. steady probe 增加 `bufPos=…ms vfmt=…p/itag`
   - `bufPos` 前进而 `pos` 不动 ⇒ 播放线程/渲染卡住(数据是有的);
   - `pos`/`bufPos` 一起不动 ⇒ 供给端没数据。

**判读组合**:

| 日志组合 | 结论 |
|---|---|
| `chunk` 行 `startMs` ≫ `playheadMs` | A:切档后段号选到播放头之后(改段选择) |
| 段号正确、无 slow 行,但 pos/bufPos/rendered 三冻结 | B:解码器/渲染侧卡住 |
| `getNextSegment slow` 长耗时且 `cached=false` | C:网络/供给慢 |

清理清单:`YtSabrSwitchDiag`(2 处)、`getNextSegment slow`(1 处)、`LoaderDiagSlowMs`、
`SWITCH_DIAG_WINDOW_MS`、`switchDiagUntilMs`、probe 的 `bufPos`/`vfmt` 两字段。

### §67.10 诊断结果(dev.r2265,2026-10-27 23:40):冻结 = 切换路径的同步 warm 阻塞 loader

日志 `logs_live_20261027_234041.log`。两次冻结**都不是 4K 特有**,共同点是「切档时同步 warm 卡住」。

**事件 A:23:36:49 撞 10s 判死(1440p→2160p 升档)**

```
23:36:29.504  switch source(P11-281): graceSourceItag -1 → 308
23:36:29.519  fetch rn=18 itag=315 seg=0 (init, anchor=91104) → 16.8MB, 33.046 完成
23:36:33.047  switch source cleared → drop old 308
23:36:33.078  chunk completed: init itag=315
23:36:33.094  fetch rn=19 itag=315 seg=22 playerTimeMs=111100   ← warmSegment(同步,loader 线程)
23:36:33.793  probe pos=94694 bufPos=111100 rendered=5686 vfmt=1440p/308  ← 三值冻结
23:36:48.831  仍然冻结(15s)
23:36:49.524  media3 StuckPlayerDetector: no progress for 10000 ms → error
23:37:13.102  getNextSegment slow(P11-298): itag=315 seg=22 cost=40012ms  ← 40s 整调用上限
```

**事件 B:23:39:58 撞 10s 判死(1440p→1080p 降档,P11-297 skip 路径)**

```
23:39:45.379  switch grace(P11-281): 旧档 308 seg 48 在本地 → grace 顶位
23:39:45.413  switch grace skipped(P11-297): 旧档 seg 50 不在本地 → 直接切 303
23:39:45.418  fetch rn=29 itag=303 seg=50 (warmSegment,同步)
23:39:47.134  probe pos=236704 bufPos=246334 rendered=8495 vfmt=1440p/308 ← 冻结
23:39:58.136  StuckPlayerDetector 10s → error
23:40:03.426  getNextSegment slow: itag=303 seg=50 cost=18013ms
```

**判读**:

- 两条 `slow` 行的 itag/seg 正是切档后 `warmSegment` 发出的那一笔 —— **`resolveSwitchTarget` 的同步
  warm 把 loader 线程阻塞了 18–40s**。这是 P11-289/274 的已知同步代价,不是新改动。
- 冻结期间 `bufPos - pos` = 9.6–16.4s(**数据在**),`rendered`/`pos` 不动,`vfmt` 仍是旧档,
  **无任何 CCodec config / video size 日志** ⇒ 不是解码器重配,也不是供给端没数据;播放管线停在
  切档边界,等 loader 返回。
- 我们自己的 8s stall 看门狗只认 `BUFFERING`;这两次 `state=READY`,由 media3 内置的 10s
  `StuckPlayerDetector` 判死 → 整场重载。
- 诊断设计里「切档后 chunk 创建打一行」的 **缺失本身就是证据**:这两次的阻塞请求来自
  `warmSegment`(`getNextChunk` 里、media chunk 创建之前),所以没有 `YtSabrSwitchDiag: chunk` 行。

**结论**:

1. P11-297 的降档死锁**没有再出现**(`no seg`/`exhausted` 均为 0);
2. 但「旧档段不在本地」时退到**同步 warm**,在慢链路上会阻塞 loader 18–40s → 被 media3 10s 判死。
   也就是说 P11-297 把「会话级 terminal」换成了「切换窗口的同步阻塞」,慢网下仍会重载;
3. 4K 升档(顶档,一直走同步 warm)有同样的问题(P11-289 遗留)。

**下一步候选**:把 `warmSegment` 改成**有界 + 非阻塞**(独立协程/线程发请求,或给 warm 单独 ≤3s
上限),让 `getNextChunk` 立即返回、由正常 chunk 流取段;这样播放器不会在切档边界等 18–40s。
需要先按 §39 口径核一遍它与 P11-91/92/274/281/291 的判据关系再动。

### §67.11 「为什么以前正常」

同一段 `warmSegment` 同步阻塞代码从 P11-274/289 起就在,**这次不是新代码**,变的是**链路**:

| 场次 | 实测链路 | 切档 warm 的数据量 / 耗时 | 结果 |
|---|---|---|---|
| 10-12 21:14(旧 TV 4K 场) | 30–45 Mbps | 12–16MB / **2–3s** | 正常 |
| 10-27 22:57–23:03 | 10–40 Mbps | 30.6MB / 16.9s | 冻结 ~10s,刚好恢复 |
| 10-27 22:38 | 6–38 Mbps 波动 | 42.8MB / 11.5s | 冻结 >10s → 判死 |
| 10-27 23:36 | 掉到 ~3 Mbps | 15.7MB / **40s**(撞整调用上限) | 判死 |
| 10-27 23:39 | ~6 Mbps | 15.7MB / **18s** | 判死 |

- warm 的阻塞时长 ≈ 段大小 / 吞吐;4K 段 12–23MB,在 30Mbps 上 2–5s(安全),在 3–6Mbps 上
  18–60s(必超 10s)。
- 全量扫 247 份日志:`Player stuck playing with no progress` **只在 2026-10-27 的两份日志出现**
  (共 6 行)。这条失败路径以前从未被触发过 —— 不是代码退化,是第一次有「warm 阻塞 >10s 且播放器
  停在 READY」同时成立。
- 以前 warm 超时的常见表现是**旧档缓冲被吃光 → BUFFERING → 我们自己的 8s stall 看门狗重载**
  (历史日志里大量 `stall detected`)。这次冻结时仍有 9.6–16.4s 缓冲、`state=READY`,
  8s 看门狗结构性看不见,才轮到 media3 的 10s 检测兜底。
- 降档那一次(P11-297 的 skip → warm 回退)也是同一台机器上的既有同步 warm(P11-279/280 实测过
  5.3s 冻结);慢网把它放大到 18s 才越线。

### §67.12 「切失败后为什么 1440 也不行」

两个不同的问题,别混:

**(1) 切档当场:不是 1440 不能播,是切档已经把旧档丢掉、且没有回退分支。**
事件 A 的时序:

```
23:36:33.047  switch source cleared(P11-291): selected itag315 media delivered → drop old itag308
23:36:33.048  cleanup dropped formats=[308]          ← 旧档(1440p)缓存已清,chunk source 之后只供 315
23:36:33.094  fetch rn=19 itag=315 seg=22 ...        ← 同步 warm,阻塞 40s
23:36:49.524  media3 stuck 10s → 整个 player 判死 → 整场重载
```

- 1440p 刚才已经连续播了 2 分多钟,链路/数据都没问题;死的是**播放器实例**,不是 1440 档。
- **丢的时机本身没错**:P11-291 的判据是「选中档的 media 响应到达」,日志里 315 seq 18 确实先到
  (`switch source cleared: selected itag315 media delivered`)才 drop 308。不是「没到位就丢」。
- 卡点在紧接着的下一跳:`resolveSwitchTarget` 用「上一 chunk 的 `nextChunkIndex`」(= **缓冲末端**,
  本例 seg 22 ≈ 116s)判断新档是否有数据;播放头附近(94.7s)的 seg 18 已在缓存,却不参与这个
  判断 ⇒ 判成「没数据」⇒ 同步 `warmSegment` 拉 seg 22 ⇒ loader 阻塞 40s。
  (注:顺序加载本来就该往前取,`nextChunkIndex` 锚在缓冲末端是正常的;**问题只是这一步被做成了
  同步阻塞**,不是取段位置错。)
- 仍未闭环的一点:`bufPos=111100`(还有 16.4s 数据)与 `pos=94694`/`rendered` 同时冻结。数据在却
  不消费,只能说明播放管线没推进;要确认是卡在 format change 还是渲染侧,需要再补「播放线程心跳」诊断。
- 因此下一步修法应聚焦**把 warm 改成异步/有界**,而不是改取段锚点或「旧档多留」。

### §67.13 「到位判断」确实有问题:判的是「响应回来了」,不是「段到位」

`SabrMediaFetcher.getNextSegment` 的 P11-291 清理条件(真机事件 A 由 **init 请求**触发):

```kotlin
if (fmt == null || !fmt.hasSegment(req.segment)) {
  media(req)                                   // 发一笔请求
  if (graceSourceItag >= 0 && req.formatItag == videoFormat?.itag) {
    // ← 只要「选中档的这一笔请求收到响应」就成立
    graceSourceItag = -1
  }
  retainActiveFormats()                        // 旧档在这里被清掉
}
```

问题:

1. **没有校验这笔请求要的段是否真的到了**。`rn=18` 是 `itag=315 seg=0`(init)请求,响应里恰好带了
   seq 18 的媒体段,所以这次 drop 结果不算灾难;但同一条件在 zero-reply / 只推别的格式 / 只回状态
   (`usable=0`)时同样成立 —— 那正是 9 月 `no seg` 风暴里「旧档被整条丢掉」的机制。
2. **判据粒度是「响应」不是「可用数据」**。最小收紧:drop 前要求选中档
   `initializedFormats[itag]?.downloadedSegments?.isNotEmpty() == true`(媒体请求可再加
   `hasSegment(req.segment)`);init 请求则至少要确认 init 已登记。
3. 注意:**收紧 drop 判据并不能单独修掉本次冻结** —— 事件 A 里新档确实有 seq 18。冻结的直接原因是
   紧随其后的**同步 warm 阻塞 40s**;到位判据只是另一处应当收紧的防线。

**建议顺序**:①warm 异步/有界(直接修冻结);②drop 判据加 `downloadedSegments`/`hasSegment` 校验
(防 9 月那类「响应空但旧档被丢」);③最后再评估是否把切换就绪判据从「缓冲末端段」改为更强约束。

### §67.14 修复(P11-299,2026-10-27)

**A. `warmSegment` 后台化(不阻塞 loader)**

`DefaultSabrChunkSource.warmSegment` 从同步 `fetcher.getNextSegment(req)` 改为
`warmScope.launch { … }`(SupervisorJob + Dispatchers.IO),`release()` 时 `warmScope.cancel()`。
同一 `(itag, seg)` 在途时去重(`warmInFlight`),避免 warm 之间重复发同一笔。
日志:`switch warm(P11-274/P11-299) itagX seg=N 后台预取,不阻塞 loader`。

**B. P11-291 的「到位判断」收紧**

`SabrMediaFetcher.getNextSegment` 的 drop 条件由「选中档这一笔收到响应」改为
「选中档这一笔真的拿到了可用媒体」:

- 媒体请求(`seg>0`):该段存在且 `data` 非空 / `contentLength>0`;
- init 请求(`seg=0`):响应里至少有一个真实媒体段(init 本身不算);
- 不满足时**不 drop**,旧档继续保留(`retainActiveFormats` 本来就会保 `graceSourceItag`),
  日志 `switch source hold(P11-299): selected itagX 响应无可用段 (seg=N) → 暂留旧档 itagY`。

**判据链核对(§39 口径)**:

| 既有规则 | 与 P11-299 的关系 |
|---|---|
| P11-92(清旧档防 bufferedRange 拖游标) | 清的理由不变,只是把时机推后到「新档确有可用媒体」,更符合原意 |
| P11-274 / P11-281 / P11-297 grace | 不变;P11-297 的 skip 分支仍直接切目标档 |
| P11-289 顶档同步 warm 防首段漏光 | 同步阻塞部分被移除;`hasRealSegment` 就绪判定保留 |
| P11-295 非顶档升档直接返回 | 不受影响 |
| P11-286 settle / P11-251 缓冲地板 | 不涉及 |

**风险 / 否证**:

- warm 后台化后,它与正常 chunk 流可能并发请求同一段(去重只覆盖 warm 之间)。若日志出现
  两笔同 itag+seg 的 `fetch rn=`,再补 loader 侧去重。
- **若切档后仍被 media3 10s 判死**,说明冻结不来自 warm,而来自切档边界那次正常 chunk 加载;
  下一步做「切换成本闸」:预计切换耗时(段大小/实测吞吐)超过当前缓冲时,先不切、继续吃旧档。

### §67.15 真机判读(dev.r2266,2026-10-28 00:18):手切 1440 正常、自动升档失败的差别在「会话」

同一份日志里两个会话,都是 itag308(1440p),结果相反:

**A. 自动升档(旧会话,host `rr5---sn-3pm7dn7d`)**

```
00:17:17  fetch rn=18 timeout (fail=18003ms bwNow=1131K)
00:17:25  switch source cleared → drop old 303(升到 1440)
00:17:48  fetch rn=22 Read timed out (fail=23042ms, silence-hang itag=308)
00:17:57  BUFFERING vfmt=1440p/308 fwdBuf=67ms      ← 切上去了,但立刻饿死
00:18:02  stall detected @181499 → 整场重载
```

**B. 手切 1440(新会话,host `rr3---sn-oj3pm5-54`,单轨锁)**

```
00:18:23  SABR single-stream sid=q2Zk… / init trackSelLen=1 sets=[set0[2]=308]（只有 308）
00:18:24  rn=0  5.0MB / 0.9s = 44Mbps
00:18:28  rn=1 20.0MB / 3.4s = 46Mbps
00:18:30  rn=2 14.9MB / 2.0s = 58Mbps
00:18:32  rn=3 17.2MB / 2.3s = 60Mbps   ← 6 秒内 bufS 2→23s，1440p 全程正常
```

**结论**:

1. **不是 1440 档的问题** —— 两边同一个 itag、同一码率;自动升档其实**切成功了**(`vfmt=1440p/308`),
   失败的是切上去之后 **17–23s 才拿到段**,缓冲漏光被 8s 看门狗判死。
2. **手切顺带换了会话和 CDN 节点**(rr5 → rr3)。旧会话当时已经在
   `timeout 18s (bwNow=1131K)` / `Read timed out 23s` 里,est 只有 6–13M;新会话一上来 44–60M。
3. 手切是**新会话 + 单轨锁 308**,从起播就在 308,没有中途切轨;自动升档是在烂掉的会话内切轨,
   切轨请求正好撞在停顿上。
4. 本场是 dev.r2266(P11-299 生效):`后台预取` 5 次、media3 `Player stuck playing` **0 次** ——
   上次的 10s 判死路径已被拆掉;剩下的是「旧会话链路烂 → 缓冲漏光 → 8s 看门狗重载」。
5. 后续可评估(未做):同会话连续慢滴/多次超时后**主动重建 SABR 会话**(相当于自动做一次手切);
   或给切轨加「切换成本闸」(预计切换耗时 > 当前缓冲则不切)。

**(2) 重载之后:1440p 被 90s 冷却挡住,是刻意的。**

```
23:39:45.378  downgrade fail cooldown: 1440p excluded 90s
              reason=supply(gated/普通降档)(remain 13s, survives reload)
```

- `survives reload` = 冷却跨重载保留。23:39:58 重载后到 ~23:41:15 之前,ABR 不会选 1440p,
  所以看起来「1440 也不行」;这是 P11-173/178/188 防止刚饿死的档立刻爬回去的设计。
- 对照:23:36 那次是 4K 升档失败,**没有** 1440 冷却;23:36:49 重载后 23:37:31 就回到 1440p
  并正常播到 23:39:45。⇒ 冷却存在与否,决定重载后多久看到 1440。

---

## §68 P11-300 降档/升档判据链核对与改动(2026-10-28)

### §68.1 现状判据表(只列与本次相关的)

**升档(候选 f)**

1. 排除轨 / 服务端集合 / 逐级爬(`f.height ≤ nextUpgradeHeight`)
2. settle(P11-286;P11-295 起播 60s 内非顶档豁免)
3. 冷却 `isTrialFailBlocked(f.height)` / 顶档起播 stall 冷却
4. 缓冲地板 `climbFloorUsFor(itag)` = `max(15s, 2×往返)`(P11-222/P11-251)
5. 容量闸 `capacityGateFail = required > upgradeEstFloor`
6. 持续闸 `sustainedGateFail = !canUpgrade || sustained in [0, required)`
7. **试探放行**(`trialUpgrade`):满缓冲 + 上穿阈值;放行条件 = 非顶档 && 不超容量
   (`required ≤ upgradeEstFloor×1.5`)—— **可绕过 5/6**
8. 选可行档中最高

**降档(候选 f,`i == selected`)**

1. 水位急救:`bufS` 跌破 `criticalBufferedUs`(8s)→ 直接降
2. est 滞回:`required(=need×0.85) > effective` 时,若 `bufferHoldsCurrentTier`(`bufS ≥ 8s`)
   ⇒ 不降;否则跳过当前档 → 降
3. 降档后冷却 90s(supply/gated/trial 分档)
4. 升档后 10s 禁止 est 回降(`UPGRADE_DOWNGRADE_GRACE_MS`)

### §68.2 冲突/缺口(真机 2026-10-28 00:17)

**缺口 1:试探可绕过持续闸。**
`00:17:25` 升 1440p 时 `sus=5870K`、`need(1440p)≈13330K` ⇒ `sustainedGateFail=true`;但
`trialUpgrade=true` 且不超容量(13330 ≤ 13425×1.5),于是 `bestIsTrial=true` 放行。下一笔
1440p 请求 23s 超时,缓冲 28→0,8s 看门狗重载。
冲突本质:试探的理由是「满缓冲证明供给富余」,但满缓冲是**历史**,`sustained` 是**过去 60s 的真实
交付**;两者矛盾时应以 sustained 为准。

**缺口 2:缓冲 hold 没有时间上限。**
`required > effective` 持续时,只要 `bufS ≥ 8s` 就一直不降;而切档本身要 `2×往返`(本场
rt≈17–23s)⇒ 降档在 `bufS=5s` 才发生,切换没有跑道。
`23:03` 真机:`downgrade bufS=5s roundTrip=16910ms` → 新档首段 8.2s 后才到 → 看门狗判死。

### §68.3 改动(P11-300)

**A. 试探不再绕过「sustained 有值但不足」**

```kotlin
val sustainedRefusesTrial = sustained >= 0L && sustained < required
if (isTopTierCandidate || !trialUpgrade || trialOverCapacity || sustainedRefusesTrial) continue
```

日志 `trial refused (sustained low): … sustained=… need=…`。`sustained = -1`(证据不足)时仍放行,
保持 P11-255「非顶档冷启动放行」语义。

**B. 缓冲 hold 加时间上限**

- 选中档 `required > effective` 连续 ≥ `DOWNGRADE_SHORTFALL_MAX_MS`(10s)⇒ 即使 `bufS ≥ 8s`
  也允许降档(跳过当前档);
- est 回到 need 以上、或发生切档 ⇒ 计时清零;
- 日志 `downgrade hold released (P11-300): shortfall=…s est=… need=… bufS=…`。

### §68.4 为什么两个都要

- 只改 A:本场能避免边际升档;但若已经在 1440(手切/起播),仍要等 `bufS<8s` 才降。
- 只改 B:本场 00:17:25 的升档仍会发生,随后 23s 超时期间 ABR 无评估点,B 来不及。
- 两个一起:A 挡住边际升档;B 让已进入高估档的会话在持续不足时尽早降。

**风险 / 否证**:

- A 可能拖慢「带宽刚恢复、sustained 仍低」的升档(sustained 是 60s 均值)。验收:是否出现长时间
  停在同一档不升;若停 >60s 且 est 明显高于 need,再评估放宽。
- B 可能增加降档抖动。缓解:只在 `required > effective` 连续成立时累加,恢复即清零;90s 降档冷却
  仍在。

### §68.5 P11-301 会话/节点判定(同批实施)

**判据(fetcher 内,播放器探针每 5s 查一次)**

- 会话龄 > 20s(排慢启动);
- 缓冲 ≤ 12s(在下漏,还有余量时先交给 ABR 降档);
- 本会话**零交付超时 ≥ 2**(单次算抖动);
- 会话峰值 ≥ 10Mbps(没有断崖可比就说明本来就很慢,不是节点问题);
- 最近两笔成功吞吐的**最小值 < 峰值 × 0.35**。

**动作**:整场重建(带续播位置)—— 只有整场重载会重新 resolve,可能换 host。
`evict sid` 不换 host,不用。

**护栏(缺一不可)**

| 护栏 | 值 | 依据 |
|---|---|---|
| 冷却 | 3min(跨重载,SabrAbrMemory) | 避免连续重建 |
| 重建后校验 | 新会话前 3 笔均值 < 5Mbps ⇒ `link-bad` 10min | 10-25 20:50–21:02:换 host 仍 2–6Mbps,链路整体坏 |
| 每会话一次 | `sessionRebuildMarked` | 防同一会话重复触发 |
| 起播豁免 | 会话龄 < 20s | 慢启动已知 |

**日志**:`session degraded → rebuild(P11-301): pos=… fwdBuf=…`;
`session rebuild ineffective → link-bad for 600s (P11-301)`。

**预期收益的边界**:只在「链路本身没坏、单纯当前节点/会话慢」时有效(2026-10-28 00:18 手切
rr5→rr3,44–60Mbps 即此类);链路整体坏时,第一次重建后就会标 link-bad 并停手。

---

## §69 P11-302 缓冲趋势控制:缓冲在掉就不让 loader 空转(2026-10-28)

### §69.1 模型

一笔 SABR 请求的墙钟 `w = F + bytes/throughput`,其中 `F` = 固定开销(首包 ~0.2–0.5s +
loader 读前量空转 `G`);它交付的媒体时长 `m = bytes / need`。
一个周期的缓冲净变化 = `m − w`:

- `m − w ≥ 0` ⇒ 缓冲在延长,**不需要动**(允许空转,省带宽/内存);
- `m − w < 0` ⇒ 缓冲在缩短,连续几个周期就会被吃穿。

真机 08:58–08:59(`logs_live_20261028_085956.log`,1440p need≈5.4Mbps):

| 请求 | 耗时 | 下载 | 折合媒体 m | 笔间空转 G | 周期 w | m−w |
|---|---|---|---|---|---|---|
| rn=13 | 7.3s | 3.27MB | 4.8s | 5.6s | 12.9s | **−8.1s** |
| rn=14 | 5.9s | 3.77MB | 5.6s | 6.1s | 12.0s | **−6.4s** |
| rn=15 | 6.7s | 5.54MB | 8.2s | ~0s | 6.8s | +1.4s |

空转来自读前量门槛:门槛 = `1.5×上一笔往返+3s`(P11-197),缓冲高于门槛时 loader 不续拉;
而链路变慢时门槛反而变小(往返 7.3s→门槛 13s),跑道越来越短 —— 自反馈。

### §69.2 改动

`SabrAbrMemory.readAheadMinBufferUs` 增加**趋势分支**:

- `SabrMediaFetcher.noteBufferedAheadMs` 把前方缓冲喂给 `SabrAbrMemory.noteBufferedAhead`;
- 采样最快每 2s 一次;变化 ≥1s 才改趋势(防噪声);
- 缓冲**在掉**且当前缓冲 < `READ_AHEAD_MAX_BUFFER_MS`(25s)⇒ 返回 25s 门槛,
  `SabrReadAheadLoadControl` 会持续续拉,由档位 cap(1440p=20s,P11-230)兜住;
- 缓冲**在延长/稳定** ⇒ 回到原 `1.5×往返+3s` 门槛,该空转就空转。

日志:`read-ahead threshold = 25s (buffer draining, buffered=…ms, P11-302: 不空转, 续拉到目标/档位 cap)`。

### §69.3 为什么不改请求大小/整调用上限

- 缩短单笔只是把同一份数据拆成更多笔,总吞吐不变,固定开销反而变多;
- 整调用上限收紧会重踩 P11-224(把本来能成功的 4K 慢传切断);
- 空转是**纯损失**(0 字节在传),先消它收益最大、风险最小。

### §69.4 验收 / 否证

- 验收:慢链路下 `sincePrevRespMs` 的空转段显著减少(目标是接近 0);
  `read-ahead threshold = 25s (buffer draining …)` 出现;缓冲不再单向漏到 0;
  不出现长时间堆在 25s 导致的额外内存/带宽问题(档位 cap 仍在)。
- 否证:若出现 `buffer draining` 时缓冲反而堆到 cap、ABR 无法升档(门槛与 cap 同值),
  或空转没减少 ⇒ 说明瓶颈不是空转,回到「整调用上限」或「缩短单笔」方案。

### §69.5 P11-303 收口:读前量/档位 cap 只对 SABR 生效

`SabrAbrMemory` 是单例,`readAheadMinBufferUs` 的样本 15 分钟内有效,而 `createTvPlaybackLoadControl`
在所有源上都接线 —— 因此看完 YouTube 后切 B站/直播/TVBox 时,这些源会继承 SABR 的读前量门槛
(以及 P11-302 新加的 draining 状态);TV 端还会继承上一场 SABR 的 `heavyTierBufferedCapUs` 档位 cap。
B站是 DASH 分片 + 多 loader,不该套用 SABR 的串行节奏。

改法(TV `PlayerScreen` 与移动 `MobilePlayerScreen` 两处):

```kotlin
readAheadMinBufferUs = { if (activeRequest.isYoutube) SabrAbrMemory.readAheadMinBufferUs() else 0L }
bufferedCapUs        = { if (activeRequest.isYoutube) SabrAbrMemory.heavyTierBufferedCapUs() else 0L }
```

非 SABR 源返回 0 = 不改 media3 原生行为。验收:B站播放日志里不再出现
`YtSabrReadAhead: read-ahead threshold …`;YouTube 播放仍出现 P11-197/P11-302 的门槛日志。

---

## §70 P11-305:2026-11-01 TV「连续重载为什么不降档」判读 + 两处改动(改码前判据链复核)

### §70.1 现场(`logs_live_20261101_205931.log`,BRAVIA)

```
20:53:58  重载后 720p 起播
20:56:00/04/25  upshift reseed → 1080p → 1440p → 2160p
20:58:04  4K 持续不足 10s → downgrade hold released(P11-300)→ 2160p→1440p,2160p 冷却 90s
20:58:44  最后一次 ABR 评估 sel=1(1440p) est=3823K sus=7707K cap=8620K bufS=11.2→15.3s
20:58:45  发 seg=59(itag308,contentLen=10,996,883)
20:58:53→20:59:03  fwdBuf 7.2→2.2→0.08s,期间零 ABR 评估
20:59:00  state=BUFFERING
20:59:09  stall detected,auto-retry #1(BUFFERING 已 8.9s)
20:59:09  stall-reached cooldown: 2160p excluded 90s(starved=720p reached=2160p)  ← 打错档
20:59:17  seg59 才 MEDIA_END(32.5s ≈ 2.7Mbps)
```

### §70.2 降档判据链复核(§39.3 / §68.1 的降档侧)

| 路径 | 本场为什么没开火 |
|---|---|
| A 水位急救 `bufS < 8s` | 唯一一次评估(20:58:44)时 `bufS=11.2/15.3s` ≥ 8s;之后 **26~32s 零评估**,没机会 |
| B 带宽闸 | 只是 suppress 通道,且当时不成立(与本案无关) |
| C est 滞回 | 20:58:44 时 `est=3823K < need×0.85`,但 `bufferHoldsCurrentTier=true`(`bufS≥8s`)⇒ hold(P11-237/240 设计如此) |
| D 升档后 10s 宽限 | 升档发生在 20:56,早已过窗 |
| E 提前解除冷却 | 不适用 |
| P11-300 持续不足 10s 解除 hold | 计时从 20:58:44 才开始;下一次评估要 ≥10s 后,而 20:58:44→20:59:14 零评估 ⇒ 没机会 |

### §70.3 评估点为什么是空的(结构原因)

1. `YtSabrAbr: sel=` 与 `trackSelection.updateSelectedTrack(...)` **只在**
   [DefaultSabrChunkSource.getNextChunk] 里发生;
2. loader 这段一直阻塞在 `SabrMediaChunk.load → SabrDataSource.open → getNextSegment`(seg59 的 32.5s);
3. media3 `ChunkSampleStream.onLoadError`:`cancelable = bytesLoaded==0 || !isMediaChunk ||
   !haveReadFromMediaChunk(...)`(tmp/ChunkSampleStream.java:578-579)——**已经送进解码器的媒体块不能取消**,
   超时/断流只会重试同一段,不会回到 `getNextChunk`;
4. 故:慢滴期间 ABR 结构性没有评估点,**降档不可能发生在段边界之前**。P11-178 的 `silenceHang` 只认
   「零字节停顿」,本场是**有字节的慢滴**(每 ~100ms 来一块),不触发。

### §70.4 历史日志验证(python 扫描 `Y:\download\bilitv\logs`,319 份 / 259MB)

| 口径 | 结果 |
|---|---|
| 全部 `stall detected` | **255** 次 |
| stall 时正有一段 ≥8s 的非 init 视频段在 open | **7** 次(3%) |
| 那 7 段在 stall 之后多久落地 | **2 / 3 / 5 / 8 / 8 / 9 s**(7 条日志行含 1 份同场重复;全部 ≤9s) |
| stall 距上一次 ABR 评估 | p50 **16.1s**、p90 29.2s,≥8s 的 **192/254** |
| 「交付速率 < 声明×0.5 就 abort」(段≥6s) | 命中 **189** 段,其中随后 stall 仅 **14** ⇒ 精确率 **7%** |
| 再加「估算缓冲在段结束前 ≤0」 | 命中 37 段、stall 9 ⇒ **24%** |

**结论**:
- **否掉主动 abort**:速率触发的切断会把大量本来能成功的慢传砍掉(精确率 7~24%),正是 P11-224 记过的
  「切断了本来能成功的传输,净负」;而且 §70.3 证明切断也换不来回 `getNextChunk`(媒体块不可取消)。
- **改用「看门狗让路」**:7/7 历史慢滴段都在 stall 后 ≤9s 落地 ⇒ 给 stall 重载加一个 ETA 门:
  在途视频段 **ETA ≤10s 且最近 3s 仍有字节**时,先不重载,最多让 12s。段落地后 ABR 在段边界评估,
  `bufS<8s` 走水位急救降档,避免整场重载(10~22s 黑屏)。

### §70.5 改动(两处)

**A. `starvedHeight` 取真实在播档(修「重载后爬回同一堵墙」)**

`selectedVideoHeight()` 原来取 `currentTracks` 视频组里**第一个 isTrackSelected** 的格式;SABR 自适应组
里 14 个格式全部 selected、第一个恒为 298/720p ⇒ `starved=720p` < `STALL_REACHED_MIN_HEIGHT(1080)`
⇒ 目标回退到 `reachedHeight`(本场 2160p),**真正饿死的 1440p 一格冷却都没有**。
本日志四次 stall(20:22/20:25/20:40/20:59)全部打 `starved=720p`,而 ABR 实际在 1080p/1440p(`sel=3`/`sel=1`)。
改为优先 `player.videoFormat?.height`(稳态探针的 `vfmt=1440p/308` 就是它),再回退旧逻辑。

**B. stall 重载让路(slow-drip grace)**

- `SabrMediaFetcher` 记录在途请求的 `start/readBytes/lastByteMs/首个视频段 contentLen`,暴露
  `getInFlightVideoEtaMs()`(剩余时间估算;-1=无在途视频段,0=刚落地 2s 内);
- `SabrBandwidthMeter` 加 provider;
- `PlayerScreen` stall 分支:已起播且出过帧时,若 `eta ∈ [0,10s]` 且请求仍活跃,推迟重载,
  总让路 ≤12s;到期或 ETA 失去意义则照常重载。日志 `stall reload deferred (slow-drip in flight …)`。

### §70.6 验收 / 否证

- **验收**:再遇慢滴 stall,日志出现 `stall reload deferred (slow-drip in flight …)`,随后段落地、
  ABR 在段边界降档,不再出现整场重载;`stall-reached cooldown` 的 `starved=` 等于实际在播高度。
- **否证**:①让路后 12s 内段仍未落地 ⇒ 照常重载,日志应同时有 deferred 与 stall detected(可接受);
  ②让路把「重载黑屏」换成「更长的卡顿」且用户体感更差 ⇒ 回退 B,只保留 A。

---

## §71 P11-306:2026-11-02 TV「手切 1440/2160 都行、自动不升、起步还降」判读(不改码)

**现场**:`logs_live_20261102_000017.log`(alpha.10,BRAVIA AE2,mt5897),23:55:35 起播,23:58:42
手切 1440p,23:59:25 手切 2160p。用户口径:「手切 1440 2160 都行 为什么没有升 起步还降了」。

### §71.1 时间线

| 时刻 | 事件 | 关键读数 |
|---|---|---|
| 23:55:35 | 起播 | `vfmt=720p/302` |
| 23:55:43.613 | **720p → 480p**(水位急救) | `bufS=7.7s < 8s`;该笔 fetch `1,863,839B/5732ms ≈ 2.6Mbps`;`est=3667K` |
| 23:55:57.878 | 升 720p | `upshift reseed: est baseline → 2018444 (itag302)` |
| 23:55:59.265 | 升 1080p | `upshift reseed: est baseline → 3805656 (itag303)` |
| 23:55:59 → 23:58:42 | **钉死 1080p(2m43s)** | 见 §71.2/§71.3 |
| 23:58:42 | 手切 1440p(单轨新会话) | 组里只剩 `fmts=308[13222917]`;bw 3.1M→15.4M→21M→25.3M→**30.3M**;buffer 6.4→50s,无降档 |
| 23:59:25 | 手切 2160p(单轨新会话) | `fmts=315[26496736]`;bw 29M→42M→48M→50.8M→56.8M→**57.5M**,无降档 |

⇒ 真管道 ≥ 50Mbps。**不是带宽不够**。

### §71.2 起步为什么降(720p → 480p)

- 触发的是**水位急救 A**(`bufS < criticalBufferedUs = 8s`),不是 est 判据;
- 当时 `bufS=7.7s`、`roundTrip=5732ms`,而这一笔 720p 请求只有 2.6Mbps —— 是一笔慢滴把缓冲压到
  急救线下;`est=3667K` 其实高于 720p 的 `need≈1313~2018K`;
- 设计上「水位跌破 8s 且仍在下漏」就该降(§42.2-(6)),所以这一枪**不是误判**,是**起播首包慢**
  的直接后果。它随后在 14s 内 480→720→1080 爬回,印证链路本身没坏。

### §71.3 为什么没升 1440p:标准路两侧都被 pacing 钉死

23:55:59 起 `sel=3`(itag303/1080p)的稳态读数:

```
bw=6392~9411K  sus=5085~9319K  susRaw=1570~9284K  cap=5931~10200K  meas=3104~3589K
```

- 升档候选 1440p:`required = tierNeedBps(itag308) = 13,222,917`;
- **容量闸** `capacityGateFail = required > upgradeEstFloor`:13.2M > cap(6~10.2M) ⇒ true;
- **持续闸** `sustainedGateFail`:sus 5.1~9.3M < 13.2M ⇒ true;
- 两条独立测量闸同时不过 ⇒ 标准路无候选。

测量为什么这么低:SABR 服务端**按当前档 pace**,1080p 在位时每次只回 ~1~4MB(REAL 5~16Mbps,
`cap` 中位 6~10M);`meas≈3.1~3.6M` 与 1080p 实耗几乎相等。满缓冲停闸期间(23:56:40→23:57:23,
43s 零 fetch)ABR 连评估点都没有,est 停在 6392K 不涨。这正是 §24 记录的「pacing 鸡生蛋」死锁。

### §71.4 为什么满缓冲试探(trial)也没开火

- 23:57:23 buffer 从 47.2s 漏到 9.9s,先被 `upshift held (buffer floor)` 拦住(`9s < 15s`);
- 之后缓冲回填,23:57:38.615 `bufS=40.0s` **升穿**试探线
  `max(15s, 0.8×maxObserved≈37.8s)`(上一评估 34.9s)⇒ `trialUpgrade=true` 本应成立;
- 但 P11-300 的 `sustainedRefusesTrial`(§68.3-A)成立:`sustained=8838K < required=13222K`
  ⇒ 试探被否决;
- **日志缺口**:`trial refused (sustained low)` 是**每实例一次性**标志
  (`sustainedTrialRefusedLogged`),23:55:50 已为 720p 用掉,故此后 2.5 分钟**一行拒绝日志都没有**,
  看起来像「ABR 根本没评估」。

### §71.5 根因:同一测量量既制造问题又否决解药

| 量 | 1080p 在位(自动会话) | 手切 1440/2160(新单轨会话) |
|---|---|---|
| `sus` | 5.1~9.3M | —(新会话) |
| `cap` | 6~10.2M | 11.8~28M / 28~58M |
| REAL | 5~16Mbps | 15~30M / 42~57Mbps |
| 结果 | 标准路 + 试探路都不放行 | 稳定播完,无降档 |

与 §67.15 同一结论:**手切换了会话与 pacing 模式(单轨锁),自动升档要留在原会话里**。原会话的
服务端供给节奏把 `est/sus/cap` 全部封在「当前档消耗的 1.5~3×」,真实管道无法被测到;而 P11-300
又规定「满缓冲不能替代持续带宽证据」,用**同一个被封顶的 sus** 否决唯一能治愈测量的试探。
⇒ 判据链自锁:试探的设计目的(绕过失真测量)被 P11-300 部分撤销。

### §71.6 判据链冲突(改码前必须先解决)

| # | 规则 | 冲突点 |
|---|---|---|
| 1 | §24 试探:「容量/持续闸失真也升」 | 与 #2 直接矛盾 |
| 2 | P11-300-A:`trial` 不得绕过 `sustained < required` | 在 pacing 会话里 sus 结构性低于下一档 → 试探永不触发 |
| 3 | P11-300-A 的验收线「停 >60s 且 **est 明显高于** need 再放宽」 | 本场 est 也被 pacing 封顶,**该验收线永远不触发**,等于永久锁死 |
| 4 | P11-300 的立论案例(§68.2):sus=5870K/need=13330K(0.44×)试探 23s 超时 | 本场 sus/need = 0.67~0.83×,手切实测 15~30M ⇒ 同一个「sus<need」里混着两种完全不同的物理状态 |

### §71.7 候选修法(未实施,待用户选)

- **A. 试探的 sustained 否决改成相对阈值**:`sustained < required×k`(k≈0.6~0.7)才拒。
  §68.2 的 0.44 仍被挡,本场 0.67~0.83 放行。代价 = 纯启发式,边界靠日志调。
- **B. 缓冲「持续满」探测**:`bufS` 连续 ≥ 试探线 N 秒(如 10s)且窗口内无失败 ⇒ 允许试探,
  不看 sus。理由:缓冲持续满 = 供给 ≥ 消耗的硬证据;切换风险由既有 trial abort(`bufS<15s`
  且下漏立即降)兜底。比 A 更贴物理,但要防「满缓冲骑线反复试探」。
- **C. 自动重建会话(等价手切)**:ABR 在档 T + 满缓冲 + pacing 锁定 ≥60s 时,按 §67.15-(5)/
  P11-301 的护栏重建 SABR 会话并把首选轨设为 T+1。今日证据(新会话 15~57Mbps)最支持这条,
  但改动最大、有重载/续播成本。
- **D. 只补诊断**:把 `trial refused` / `upshift held` 改成**每候选每状态变化**打一次,先拿全量
  证据再改判据(最低风险)。

### §71.8 验收 / 否证(适用 A/B/C)

- **验收**:同场景(1080p、`bufS≥38s`、手切可 1440/2160)下,自动会话在 ≤60s 内出现
  `trial upshift` → 1440p,切后 `cap/sus` 被喂到 ≥15M,不再钉死 1080p;
- **否证**:①试探后 1440p 请求 >20s 超时、缓冲 28→0 或触发整场重载 ⇒ 该修法回退;
  ②窄管道(手切 1440 也只有 5~6Mbps)下试探不收敛、每 3min 撞同一堵墙 ⇒ 冷却/阈值需收紧。

### §71.9 实施口径(P11-306):「请求提前满足」= 服务端按档位供流的证据

**动机**:§71.5 —— `est/sus/cap` 在 pacing 会话里全被封顶,不能拿它们否决升档。用户口径
「请求的数据不是知道吗,如果每次请求都提前满足,那应该是了」。

**判据**(fetcher 内,按**当前选中视频 itag**逐笔记账,只记媒体请求 `req.segment > 0`):

每笔成功响应:

- `satisfied` = 请求段已交付(早停 `streamNeedSatisfied` 成立,且该 seq 的 MEDIA_END 已到);
- `mediaMs` = 本响应为该 itag 完成的**非 init 段数 × 段时长**(段时长优先取 ChunkIndex 网格
  `start(seq+1)-start(seq)`,缺失时取 INIT metadata 的 `duration/endSegmentNumber`);
- `ahead` = `mediaMs / elapsed ≥ 1.0` —— 交付的内容时长 ≥ 实际耗时(比实时快);
- 失败/超时直接记一条 `failed` 样本。

**`serverPaced` 成立条件**(全部满足):

1. 该 itag 最近 60s 内 ≥3 笔样本,且最近 4 笔全部 `satisfied && ahead`;
2. 窗口内无 `failed`;
3. 这 4 笔的 `mediaMs/elapsed` 中位数 ≥ 1.0×。

**接入点(只改一处)**:

```kotlin
val sustainedRefusesTrial = sustained >= 0L && sustained < required && !serverPaced
```

即 `serverPaced` **只解除 P11-300-A 对试探的否决**。其余不动:容量闸 #6、`trialOverCapacity` #9、
顶档不试探(#10 的路径限制)、逐级爬 #2、缓冲地板 #11、trial abort、3min 失败冷却。

**为什么能区分 §68.2 的坏案例**:那场试探后的 1440p 请求 18~23s 超时/慢滴,窗口内会产生
`failed` 或 `satisfied=false` 样本;本场 1080p 每次请求 2~4s 早停、交付 ~10s 内容
(`REAL 3.66MB/3916ms`,2 段 × 4.77s ≈ 9.5s,`mediaMs/elapsed≈2.4×`)⇒ 全部 ahead。

**刻意接受的代价**:链路刚好只够当前档(如 5Mbps 上的 1080p)也会被判 `serverPaced` → 试探 1440p
失败。由既有 trial abort(2s 宽限、`bufS<15s` 立即降)+ 3min 失败冷却兜底;最坏是每 ~3min 撞一次,
不是整场重载。§68.2 的「零交付/慢滴」场景已由样本 `failed` 挡住。

**验收**:同场景(1080p、`bufS≥38s`、手切可 1440/2160)下,自动会话 ≤60s 内出现
`trial upshift … pacing=…` → 1440p;切后 `cap/sus` 被喂到 ≥15M,不再钉死 1080p。

**否证**:①出现 `trial refused (sustained low)` 但 `pace≥1.0` 持续 >60s ⇒ 判据或接线有误;
②`serverPaced` 下试探 1440p 仍 18s+ 超时/整场重载 ⇒ 回退(把 `!serverPaced` 改回原式);
③窄管道路上每 3min 一次可见卡顿 ⇒ 提高 `PACING_MIN_SAMPLES` 或要求 `ahead≥1.2`。

### §71.10 真机验证(dev.r2279,2026-11-02 00:29,`logs_live_20261102_003207.log`)

**结论:接线生效(`pace=` 出现),但本场没有走到「试探解除 sustained 否决」那条分支。** 本场自动爬档
走的是另外两条已存在的路径,且 4K 尝试因会话抖动被打回。

| 时刻 | 事件 | 关键读数 |
|---|---|---|
| 00:29:59 | 720p 起播(续播 pos=29s) | **没有**再出现 alpha.10 的 720→480 起步降档 |
| 00:30:02 | 冷启动梯子 → 1080p(itag303) | `upshift (cold-start ladder, reseed skipped)` |
| 00:30:03 | 1440p 试探被 P11-300 拒 | `sustained=9770K < need=14170K`,**`pace=-`**(该档视频请求样本 <3) |
| 00:30:08 | `tier need borrowed` 把 1440p need 校准为 **8.2M** | 1080p `meas=4092K/declared=7070K`(0.579)⇒ 直接过 gated 门,**不是 P11-306** |
| 00:30:43 | 1440p 上屏 | `vfmt=1440p/308` |
| 00:31:05 | gated 升 2160p | `sus=38338K`(60s 突发)> need≈19.5M,缓冲 18s |
| 00:31:30 | **BUFFERING** | `fwdBuf=92ms`;4K 段 21MB 在途 |
| 00:31:40 | 4K→1440p 水位急救 | `bufS=3.4s`;同刻 `rn=18 timeout(fail=8005ms)` → `evict sid`,2160p 冷却 90s/180s |
| 00:31:48/50 | 1440p 恢复,证据出现 | `pace=3.5x` / `4.3x`,缓冲 17→27s,`cap=42641K` |

**判读**:

1. **P11-306 证据链工作**:`pace` 从 `-` 变为 3.5x/4.3x,与「同轨最近 4 笔请求全部早停且
   `mediaMs/elapsed≥1`」一致。
2. **样本累积偏慢是设计使然**:`recordPacingSample` 只记「请求格式是视频」的请求;本场大量
   音频请求(`itag=139`)的响应里顺带推了 308 段,但不产生视频样本 ⇒ 1440p 切换后要等视频
   loader 再发满 4 笔才有证据。保守方向,不影响正确性。
3. **本场爬升不是新判据的功**:1080p→1440p 是 `tier need borrowed` 校准(昨天 alpha.10 同位置
   need=11.38M、sus 5~9M 仍过不去;今天 need=8.2M 才过),1440p→2160p 是 gated sus 门。
   `trial sustained-veto lifted` 一行都没有 —— 需要「停在某档 + 满缓冲 + pace≥1」的场景才能触发。
4. **4K 打回不是带宽判据错**:4K 在位时 `bw=26~38M`、`sus=22~38M`,按数字应站得住;实际是
   共享响应上一笔音频请求 8s 静默超时 → `evict sid`,在途 21MB 段被截断,缓冲 18→0.09→3.4s
   ⇒ 水位急救降 1440p。属会话/CDN 抖动(P11-301 的 `isSessionDegraded` 只记到 1 次超时,未达 2 次门槛)。
5. **无整场重载**:全场只有 1 次 BUFFERING(约 6s)与 1 次 evict,没有 `stall detected`/auto-retry;
   相比 P11-305 的慢滴让路,这次降档接管得及时。

### §71.11 音频请求被同响应视频段拖死:提前返回 + 交付后超时不 evict(P11-307)

**真因**(`logs_live_20261102_003207.log` 00:31:32,rn=18):

```
fetch rn=18 itag=139 seg=14  starving-fast-fail: bufAhead=8438ms → callCap=8000ms
00:31:36 MEDIA_END itag=139 seq=14 61KB          ← 请求段 4.2s 已到手
00:31:37 MEDIA_END itag=315 seq=28 17.7MB        ← 同一响应继续推 4K
00:31:37 MEDIA_HEADER itag=315 seq=29 21MB
00:31:40 fetch rn=18 timeout (fail=8005ms) → SabrDataSource evict
```

两个问题叠加:

1. **音频不该有 margin**:`marginFor` 原式在 `selectedVideoItagNote <= 0`(视频 chunk source 还没刷新)
   时让音频也走 `streamMargin()=1`,即音频请求要等「下一个音频段」;而服务端这份响应里只有
   当前音频段 + 视频段,永远等不到 ⇒ 只能一直读到 8s 上限。
2. **请求段已到手却按失败处理**:`fetchStreamData` 的通用 catch 把任何超时都记成失败并 throw,
   `SabrDataSource` 于是 evict **整条会话**(A+V 共享),在途视频段被截断,4K 缓冲 18→3.4s。

**改动(两处,只动音频/失败收尾,不碰请求协议与 ABR)**:

- `marginFor`:非当前选中视频轨一律 **0**;「位置未知」的旧行为只对**视频格式**保留。
- `fetchStreamData` catch:若 `req.segment > 0` 且该段已入库 ⇒ 打
  `timeout after requested seg delivered: … margin=… selectedVideoNote=… → treat as success (P11-306)`,
  按成功返回 `StreamResult(earlyStop=true)`;记真实 `readBytes/failMs` 带宽样本与往返,
  **不** `recordRealBandwidthFailure`、**不** evict。后续段由下一次请求补,下一次失败会走正常 evict。

**为什么不是"提前再次请求"**:这一笔对播放器已经交付了请求段,再发一次只会重复拿同一段;
真正该做的是**马上把这次调用结束**,让排在 dispatcher 后面的请求(视频 loader)立刻执行。
早停 + 交付后不 evict 就是这个语义。

**验收**:再遇「音频请求 + 同响应推大视频段 + 超时」:日志出现 `timeout after requested seg delivered`,
且**没有** `SabrDataSource open: … → evict`;播放不再因音频超时断流/降档。

**否证**:①若请求段到手但返回成功后,连续多笔都超时 ⇒ 会话确实坏了,正常路径会在下一次失败 evict,
不掩盖问题;②若早停后视频 loader 的下一笔请求拿不到段 ⇒ 说明服务端游标被音频请求带走,需再评估
请求体 `bufferedRanges` 口径。

### §71.12 P11-308:会话重建判据改成「缓冲见底」,撤掉吞吐峰值塌陷

**现场**(`logs_live_20261102_234155.log`,alpha.11,`ajFm8D4NROQ`):23:41:17 在 1440p 上
`session degraded → rebuild(P11-301)`,但当时:

- 1440p 校准实需 **10.39Mbps**,最近两笔成功吞吐 **19.7/16.6Mbps**;
- 峰值 67.3Mbps 来自 `rn=85` 一笔 9.77MB/1.16s 的小/顺带响应;
- 缓冲 7.1s 是满缓冲停闸 42.3s 后排空的底部,`rn=91` 的 10.8MB 响应在重建后 **1 秒**落地。

**为什么原判据错**:`recentMin < sessionPeak × 35%` 拿“本会话最快一笔”当基线。服务端按**当前档
需求** pacing(1080p/1440p/2160p 每档吞吐本就不同),峰值是突发/小响应撑出来的;用它做分母,正常
回落到 1440p 的 16~20M 也会被判塌陷。

**新判据**(只改 `isSessionDegraded`,动作不变):

```
会话龄 > 20s
且 bufferedAheadMs ≤ 1s          // 探针粒度内的“缓冲见底”,不是 8s
且 零交付超时 ≥ 2
且 在途视频段 ETA 不在 0~5s       // 正在落地就先等
```

- 不再看吞吐、不再看峰值;
- **还有缓冲就不重建**:交给 ABR 水位急救/降档;8s stall 看门狗是**硬重载**兜底;
- 缓冲见底但视频段 ETA 很短 ⇒ 先等它落地,下一次探针缓冲回填就不触发;
- 两种重载方式共存:P11-301 在**缓冲见底**时带会话质量证据提前触发(软);8s 看门狗是位置冻结
  后的硬重载。P11-301 最多提前约一个 stall 阈值(8s)。

**注意重载成本**:`session degraded → rebuild` 不是只换 fetcher,而是
`tracks changed groups=0 → player ENDED → launch metadata/playurl/cdn → prepare startPos=…`,
即**整场播放器重载 + 重新 resolve + 续播**(本次间隔约 7s,且新会话从 720p 重新爬)。所以只要还有
缓冲就不该触发。

**验收**:同场景(1440p、7s 缓冲、2 次流截断、下一笔在途响应即将落地)不再出现
`session degraded → rebuild`;真坏会话缓冲见底 + 2 次超时仍会重建;缓冲见底但在途 ETA≤5s 时推迟。

**否证**:①缓冲见底、2 次超时,但在途 ETA 一直 ≤5s(数据实际不来)⇒ ETA 门需收紧;
②缓冲见底后 5s 探针才到,8s 看门狗已先硬重载 ⇒ P11-301 失去意义,需把探针间隔/阈值对齐。

### §71.12.1 历史日志校核(2026-11-03,322 份日志)

按用户规矩「每次升降档/重载判据调整都要用历史日志校核」,扫 `Y:\download\bilitv\logs`:

**旧 P11-301 重载事件(5 次)**

| 文件 | 触发时 fwdBuf | 新判据(≤1s) |
|---|---|---|
| 10-31 17:04:45 | 7565ms | 不触发(还有缓冲,等见底) |
| 10-31 21:45:41 | 9240ms | 不触发 |
| 11-01 09:55:43 | 11743ms | 不触发 |
| 11-01 20:51:47 | 11690ms | 不触发 |
| 11-02 23:41:17 | 7073ms | 不触发——**本次要避免的误重建** |

⇒ 旧 5 次全部是“缓冲 7.5~11.7s 就预判重建”;新判据不再预判,等缓冲真正见底。若会话确实坏,
由 P11-301 在见底时触发,或由 8s 看门狗硬重载。

**全量模拟(按 `registerByVideoId` 分会话,steady probe 5s 一次;阈值 ≤1s、1 次命中、超时≥2)**

| 口径 | 触发会话数 | 120s 内 stall | 无 stall 且回填 | 未知 | fire→stall 中位 |
|---|---|---|---|---|---|
| **缓冲见底(≤1s,当前实现)** | 30 | 26 | 2 | 2 | **8s** |

- 26 次 stall 样本中 21 次在 10s 内、24 次在 30s 内;中位提前 8s ≈ 一个 stall 阈值,即
  “缓冲见底就触发”与“8s 看门狗硬重载”之间最多差一个看门狗周期。
- 无 stall 回填只有 2 次(6.7%),明显少于 8s×2 变体的 5 次。
- 8s×2 变体曾模拟为 35 触发/28 stall/5 回填;它仍会在有 7~8s 缓冲时重载,不符合
  「有缓冲没必要重载」,故放弃。
- 在途 ETA 门无法从历史 probe 日志精确回放(没有 ETA 字段),但它只在缓冲已经见底时生效,
  方向是“再等几秒”,不会把已见底的坏会话漏掉。

## §72 2026-11-09 判读:起播「720→480→360」连降两级,**360 是证据不足的过度降档**(诊断,不改码)

**现场**:`logs_live_20261109_220244.log`(alpha.14,BRAVIA AE2,mt5897)最后两个视频:
`L6cHCRIP_iU`(21:57:25 起播,最终画面停在 360p)与 `RS9LP7Oo-Dc`(21:59:27 起播,720→1080→1440→2160)。
用户口径:「看看倒数第二个日志 最后两个视频 一个360 一个从720涨到2160」「起步的360判定有没有问题」。

### §72.1 时间线:第一个视频(停在 360p)

| 时刻 | 事件 | 关键读数 |
|---|---|---|
| 21:57:25.594 | resolve,会话首选 `itag298(720p)` | `videoFormats=14` |
| 21:57:30.296 | startup lock 720p | `480p@1872180(itag244) → 720p@4176691(itag302)` |
| 21:57:32.982 | startup lock released | ABR 自由爬档 |
| 21:57:33.220 | **720p → 480p**(est 普通降档) | `est=2939K sus=-1 bufS=5s`;720p 声明 4176K |
| 21:57:34.825 | 480p `init` 落地 | `itag244 bytes=3950` |
| 21:57:34.830 | **480p → 360p**(水位急救) | `bufS=3.6s < 8s`;`roundTrip=1509ms`;`meas=0K`(未知) |
| 21:57:37.659 | freeze episode held at 360p | 一段饥饿只开一枪 |
| 21:57:39–21:58:25 | 360p 持续拉流 | `bw=2566→6328K`、`sus=2435→5257K`、`pace=7.7→19.2x`、`bufS=30~48s` |
| 21:58:25.553 | 才升 480p | `upshift reseed → 1872180(itag244)` |
| 21:58:26.215 | 升 720p 被 settle 拦 | `age=664ms < settle=4000ms` |
| 21:58:29–21:58:54 | **画面仍是 360p** | `steady probe vfmt=360p/243`、`est=real=4039K` 冻结 |
| 21:58:55.130 | 解码器才切到 854x480 | 之后未再升 720p,用户切到下一个视频 |

### §72.2 时间线:第二个视频(正常爬梯)

| 时刻 | 事件 | 关键读数 |
|---|---|---|
| 21:59:27.9 | resolve,startup lock 720p | `720p@6574229(itag302)` |
| 21:59:38.538 | 升 1080p | `upshift reseed → 11809549(itag303)` |
| 21:59:42.619 | 升 1440p | `upshift reseed → 13880292(itag308)` |
| 22:00:58.021 | 升 2160p 被缓冲地板拦 | `bufS=9s < floor=15s` |
| 22:01:07.754 | 升 2160p | `upshift reseed → 26795299(itag315)` |

⇒ 同一条链路、相邻时间,第二个视频能爬到 2160p;第一个视频停在 360p **不是管道能力问题**。

### §72.3 360 那一枪的判据逐条对账

`buffer-critical` 的 suppress 闸需要四条腿同时成立
(`HeightAwareAdaptiveTrackSelection` P11-168/177/188/203):

| 腿 | 本次读数 | 结果 |
|---|---|---|
| `estHasMargin`(est ≥ need×1.15) | `est≈2913K` ≥ 480p need 1872K×1.15=2153K | ✅ |
| `measCoversTier`(本档实测 ≥ need) | 480p 只有 `init`,媒体段 0 ⇒ `getMeasuredBitrateBps=-1` | ❌ **未知** |
| `arrivalCoversBuffer`(2×往返 ≤ 水位) | `1509×2=3018ms ≤ 3600ms` | ✅ |
| `silenceHang` | false | ✅(不豁免闸) |

⇒ **唯一失败的是「实测未知」这条腿**。P11-188 明确规定「未知 = 证据不足 ⇒ 闸不成立 ⇒ 水位急救照常降档」,
所以代码按设计执行了;但这一次「未知」不是链路没能力,而是**档刚切过来、媒体段还没攒够 3 条**的结构性
空缺 —— 与 P11-188 要防的「高档被切来切去攒不够样本」同源,代价落到了刚降下来的新档上。

同时,`DOWNGRADE_AFTER_UPGRADE_GRACE_MS=5s` 只保护**升档后**,普通降档后没有 grace;
`freezeEpisodeActive` 又是在**这一枪之后**才置位 ⇒ 33.220 的 720→480 不阻止 34.830 的 480→360。
结果 1.6 秒内连降两级,而 480p 的 est 余量其实是 1.57×。

### §72.4 为什么停在 360 不爬回去

- 360p 在位时拉流很快:`fetch rn=73 REAL 430149B/473ms ≈ 7Mbps`,`pace=14.7~19.2x`,缓冲回填到 48s;
- 但缓冲满后 fetcher 主动停拉,**ABR 没有新评估点**,`est` 冻结在 `4039K`;
- 下一档 720p 声明 `4176691` > 冻结 est `4039K` ⇒ 容量闸恒不过;`sus=5257K` 虽然够,但
  capacity 腿看 est ⇒ 只能升到 480p,无法回 720p。
- 即「360 的过度降档」+「满缓冲停拉冻结 est」叠加,把一个本可 720p 的会话钉在 360p 画面约 1.5 分钟。

### §72.5 结论与候选修法(未实施)

**结论**:360 这一枪不是带宽判定,是「刚切档 + 实测未知 + 缓冲正好跌破 8s」三者叠加的过度降档。
判据执行无误,但判据链在「普通降档后的第二个水位枪」上缺一个保护。

候选(按改动从小到大):

- **A. 降档后短 grace**:普通降档后 `DOWNGRADE_AFTER_DOWNGRADE_GRACE_MS`(1.5~2s 或「新档首个 media 段落地」)
  内不允许水位急救再降一级;真挂死(`silenceHang`)或水位 < 2s 硬地板仍放行。
- **B. 刚切档的 meas 未知按「切换伪影」处理**:仅当 `now - lastDowngrade < Ns` 且本档 est 有余量、
  往返容得下缓冲时,suppress 这一枪;超过窗口仍按 P11-188 的「未知=不 suppress」。
- **C. 水位急救要求新档至少 1 条 media 段**:`init` 不算证据;真饿由 8s/25s 看门狗兜底。
  最贴物理,但可能让极端慢源多卡 1~2s。
- **D. 只补诊断**:在 `buffer-critical` 行打印 `sinceLastDowngradeMs`、新档 `segs`,先量化历史命中率再改判据。

**验收**(A/B/C):同场景(720→480 后 1~2s、bufS<8s、新档 meas 未知、est≥480p need×1.15)不再出现
480→360;若新档 3 段实测仍低于 need,则照常降档。**否证**:真慢源(手切 480p 也只有 ~1Mbps)下
480p 继续漏光且不降档 ⇒ 该保护过宽,需收紧窗口或保留 `silenceHang` 豁免。

### §72.6 历史校核(2026-11-09,336 份日志 / 322MB)

按 §39 规矩扫 `Y:\download\bilitv\logs`。口径:`buffer-critical downgrade: ... → 360p` 为一次命中;
同一事件在滚动切片里重复出现(如 `20261107_184637/184736/184701` 是同一份日志的三份切片),按
「日期+时刻+from/to+bufS+roundTrip」去重。

**总量**:49 次原始命中 / 26 个文件 ⇒ **35 个去重事件**,时间跨度 09-20 → 11-09。
**当前判据链(P11-203 roundTrip 上线后,10-06 起)**:29 个事件。

| 分类标准(以 480p 声明码率为基准) | 事件数 | 占比 |
|---|---|---|
| **过度降档**:est ≥ 1.5× 480p 声明(最高 27×);失败腿是「新档 meas 未知」或「2×往返 > 水位」(都是刚切档的结构性证据空缺) | **15** | 52% |
| **边缘**:est = 1.15~1.5× 声明 | 7 | 24% |
| **真饿**:est < 声明、`roundTrip` 超时(18s)或 `silenceHang=true` | 7 | 24% |

⇒ **约一半的“起步 360”不是带宽判定,是“刚切 480p + 实测未知 + 缓冲跌破 8s”的切换伪影**,
与 §72.1/§72.2 的 alpha.14 现场同源;真饿只占约四分之一。

**典型过度降档事件**:

| 时刻 | est / 480p 声明 | meas | bufS | roundTrip | 后果 |
|---|---|---|---|---|---|
| 10-09 00:20:23 | 13513K / 494K(27×) | 470K | 0s | 1045ms | 360p |
| 10-09 00:29:12 | 10303K / 1074K(9.6×) | 0K | 0s | 585ms | 1ms 后被 startup lock 拉回 480p(无害) |
| 10-10 00:33:41 | 11488K / 4478K(2.57×) | 0K | 4.6s | 607ms | **480p 冷却 1.3s 就 early-clear,但仍无 upshift;缓冲涨到 29s 仍钉 360p,73s 后 `stall detected` 重载** |
| 11-01 16:45:27 | 3044K / 977K(3.1×) | 0K | 2.0s | 2078ms | 360p |
| 11-05 21:14:37 | 4274K / 1497K(2.86×) | 0K | 6.1s | 2448ms | 12s 内 360→480→720→1080 自愈 |
| 11-06 20:46:06 | 2790K / 1497K(1.86×) | 0K | 3.0s | 2674ms | 后续升回 |
| 11-09 22:26:47 | 2120K / 1059K(2.0×) | 0K | 7.2s | 790ms | ~11s 后 360→480→720→1080→1440 自愈 |
| 11-09 21:57:34 | 2913K / 1872K(1.56×) | 0K | 3.6s | 1509ms | 480p 冷却 6s 后 early-clear,但 45s 后才升 480p;画面停在 360p ~1.5min |

**结论**:
- 该模式**不是 alpha.14 新增**,09-20 起就有,10-06 现行判据后仍占一半以上;
- 失败链固定为「**普通 720→480 降档 → 新档只有 init/0 段 → 缓冲 <8s → 再降 360**」,两次降档间隔
  多数 < 2s;此时 B 闸要么因 `meas=-1` 不成立,要么因 `2×往返 > 水位` 不成立;
- 自愈与否取决于两件事:①480p 的 90s 冷却能否 early-clear;②升档判据是否仍要求 `sus/meas` 证据
  (10-10 00:33 那场 480p 冷却已 early-clear、est 11~13M、缓冲 29s,但仍无 upshift,直到 stall)。
  ⇒ 只修“第二枪”还不够,**还要保证降档后能凭 est+缓冲重新升回**;否则 360 会因冷却/证据门槛被钉住。

**修法排序(基于历史证据)**:
1. **A(降档后 grace)**:直接切断「两次降档间隔 <2s」这条主链,历史 35 次里大多数会消失;
2. **B(刚切档 meas 未知按切换伪影 suppress)**:与 A 重叠,但能覆盖“隔了 2~5s 才评估”的残余;
3. **C(要求新档 ≥1 条 media 段)**:最保守,但 10-10 00:33 这类“init 后 media 未落地”仍会命中;
4. **D(只补诊断)**:不改判据,先量化;历史证据已足够,优先级最低。

**验收**:同场景(720→480 后 ≤2s、bufS<8s、新档 meas=0、est ≥ 480p 声明×1.15)不再出现
480→360;真饿(est<声明、roundTrip≥18s、silenceHang)仍照常降档。**否证**:窄管道下 480p 继续
漏光且不降档 ⇒ 窗口/阈值过宽,需收紧并保留 `silenceHang` 豁免。

### §72.7 A+B 判据链核对与实施(2026-11-09,用户「一起吧 验下合理性」)

**实施点**:`HeightAwareAdaptiveTrackSelection.kt`
- 新增 `lastDowngradeTargetIndex`(降档落点)与 `postDowngradeGraceLogged`;
- 常量 `DOWNGRADE_AFTER_DOWNGRADE_GRACE_MS = 2000`、`SWITCH_ARTIFACT_MEAS_GRACE_MS = 5000`;
- `bufferCritical` 增加 `!postDowngradeGrace`;
- suppress 闸的 `measCoversTier` 改为 `measEvidenceOk = measCoversTier || measUnknownSwitchArtifact`。

**判据链逐条对账**(只列与水位急救/降档相交的规则):

| # | 规则 | 与 A/B 的关系 / 冲突检查 |
|---|---|---|
| 1 | P11-219 起播未缓冲不急救 | A/B 都在 `maxObservedBufferedUs > 0` 之后才可能生效,不冲突 |
| 2 | P11-203 交付节奏腿(2×往返 ≤ 水位) | **B 必须过这条**,A 不要求(2s 内一律先等);A 期间 est 降档 C 路径照常 |
| 3 | P11-188 meas 未知=证据不足 ⇒ 不 suppress | **B 是刻意收窄**:只对「`selected == lastDowngradeTargetIndex` 且 ≤5s」放行;高档反复切、窗口外的未知仍按 P11-188 |
| 4 | P11-178 silenceHang | A/B 都显式豁免;零字节挂死仍立即降档 |
| 5 | P11-300 trialAbort | A/B 都显式豁免;试探熔断仍立即降档 |
| 6 | `freezeEpisodeActive`(一段饥饿一枪) | A 只是额外前置闸;不重置 freeze;grace 到期后仍可开第二枪 |
| 7 | P11-237 est 滞回 + 守档地板 | 只影响水位急救;C 路径与缓冲 hold 完全不动 |
| 8 | 降档后 90s 冷却 + early-clear | A/B 拦住第二枪 ⇒ **新档不再被排除**;旧档冷却仍在,但新档可继续用,避免历史「两档都被锁 90s」 |
| 9 | P11-251/P11-286 升档地板/settle | 不涉及;A/B 只改降档侧 |

**为什么不会过度 suppress(合理性)**:
- **真饿**:`est < 480p need` ⇒ `estHasMargin=false`,B 不成立;A 仅 2s,且同一次评估的 est 降档
  (C 路径)仍会立即落档——A 只挡「est 明明够、只因切档丢缓冲」的那一枪。
- **真挂死**:`silenceHang=true` ⇒ A/B 都豁免。
- **试探熔断**:`trialAbort=true` ⇒ A/B 都豁免。
- **慢滴/往返慢**:B 的 `arrivalCoversBuffer` 不过(如 10-27 18s、11-08 11s 的案例)⇒ 不 suppress;
  A 2s 后自动失效。
- **高档反复切**:B 要求 `selected == lastDowngradeTargetIndex`;同高度换 codec / 升档后 index 不同
  ⇒ 不会把 P11-188 要防的「高档永远攒不够 3 段」重新放进来。

**历史回归预期(§72.6 的 29 个现行事件)**:
- 15 个过度降档中,已知典型双降间隔 **0.75~1.61s**,全部落在 A 的 2s 内 ⇒ 不再降 360;
- 间隔 2~5s 且新档 `meas=0` 的残余由 B 兜(仍需 est 余量 + 往返容得下缓冲);
- 7 个真饿(est<声明、18s 往返、silenceHang)不受影响;
- 7 个边缘(1.15~1.5×)不强行豁免:若在 2s 内由 A 暂缓,2s 后/下一次评估仍按原判据;
  10-10 00:33 这类「480p 冷却已 early-clear、est 11~13M、缓冲 29s 仍钉 360」的回升问题不在 A/B
  范围内,需另修升档侧的 sus/meas 门槛(见 §72.6 结论)。

**验收日志**:
- A 触发:`water-level rescue held (post-downgrade grace, P11-312): ... last downgrade <2000ms`
- B 触发:`buffer-critical downgrade **suppressed**(P11-312 switch artifact): ... sinceDowngrade=<5000ms`
- 真饿仍出现原有 `buffer-critical downgrade: ...`。

**否证线**:
- ①降档后 ≤2s 内、est 高、无 silenceHang、无 trialAbort,但确实 8s 内 stall ⇒ A 的 2s 太宽,收紧到
  单次评估或要求「新档首段已发出」;
- ②B 在「非刚降档目标档」上出现 `switch artifact` ⇒ index 判据失效,立即回退 B;
- ③A/B 生效后 360 下降事件消失,但 480p 上 stall 率上升 ⇒ 说明该降的没降,需把 A 缩到 1s 或只对
  「刚降档且旧档缓冲被 cleanup」生效。

### §73 P11-313:TV / 移动端播放看门狗同源(移动端补 P11-305)

**现场(2026-11-10,`logs_live_20261110_134944.log`)**:4K itag315(声明 26.56Mbps)以 ~30Mbps
起播,13:49:03 起链路掉到 16.9Mbps。13:49:09.836 发出 rn=23(seg62 + margin 后继段),seg62 于
13:49:15.428 已完整入库,但 `getNextSegment` 要等后继段 seg63 到 13:49:30.871 才返回;播放器
13:49:21.597 缓冲耗尽,看门狗 13:49:30.258 开枪(**比数据落地早 0.6s**)→ 整场重载。TV 端当时
已有 P11-305(在途视频段 ETA≤10s 先让路 ≤12s,§70),移动端 `MobilePlayerScreen` **没有**这段判定。

**历史校验(`tmp/verify_margin_stalls.py`,2026-11-10;338 份日志 / 13,212 笔 `fetch REAL` /
316 次 `stall detected`)**:

- stall 时无 SABR 请求在途 138 次;仅有 init(seg=0)请求 43 次;有**媒体**请求在途 135 次。
- 135 次中「请求段在 stall 前已落地」12 次(去重后 7 个事件);提前 ≥2s 的仅 **2 个事件**
  (本次 14.8s、11-08 起播 115.5s),其余 0.1~1.3s,早返回也来不及。
- 4K 早停 94% 会等后继段;margin tax p50=1.8s / p75=2.6s / p90=4.6s / max=16.4s。
- 单笔 fetch 耗时超过请求时缓冲的:全部 2%,4K 3%(27/975)。

⇒ margin **不是** stall 主因(91% 的在途 stall 是请求段根本没到),但移动端缺 P11-305 会把这一个
尾部个案放大成整场重载。故本轮只做「同源 + 补让路」,不改 margin 策略、不做后台续读。

**改动**:

- 新增 `app/src/main/java/com/kirin/mt/ui/player/common/PlaybackStallWatchdog.kt`:
  纯逻辑状态机(位置冻结 / 视频冻结 / 慢滴让路),时间由调用方传入(`elapsedRealtime` 口径)。
- `PlayerScreen`(TV)与 `MobilePlayerScreen` 的看门狗全部委托它;日志格式与判据不变。
- TV 独占的深度重试(P11-85)经 `Action.RETRY_EXHAUSTED` 暴露,行为不变;移动端忽略。
- 两端行为统一:重载时清零视频冻结窗口(此前只有移动端做)、位置恢复时清零让路窗口
  (此前只有 TV 做)、首帧清零起播计时器(P11-122)。

**验收日志**:

- 移动端同场景应出现 `stall reload deferred (slow-drip in flight, P11-305): eta=… deferMax=12000ms`,
  且 12s 内不出现 `stall detected`;
- TV 端原有 deferred 行、深度重试行(`stall retries exhausted, deep retry`)保持不变。

**否证线**:

- ①移动端出现 deferred 但 12s 后仍 `stall detected` ⇒ 让路窗口或慢滴 ETA 估计失准;
- ②移动端 `stall detected` 的 buffered/retry 编号与改动前不一致 ⇒ 状态机迁移有偏差,回退。

---

## §74 P11-321：2026-11-11 两场「降档后仍超供给 / 救火请求被 8s cap 切断」三处改动

**现场**：`logs_live_20261111_212100.log`（21:21）与 `logs_live_20261111_232508.log`（23:25）。
两场最后的重载都是「媒体供给 < 当前档码率」：21:21 是手选 1080p 单轨（6.98Mbps，实测 3.1~5.1Mbps），
23:25 是 1440p 13.43Mbps（实测 5.9/5.0Mbps）。看门狗只在缓冲耗尽后执行重载，不是误判；问题在
**降档目标和救火请求的交付窗口**。

### §74.1 降档判据链复核（§39.3 / §68.1 的降档侧）

| 路径 | 本场行为 | 结论 |
|---|---|---|
| A 水位急救 `bufS < 8s` | 21:18:39 / 21:19:17 / 21:20:48 与 23:22:22 均开火 | 触发条件不变（P11-240 缓冲唯一决定） |
| B 带宽闸 | 未 suppress（meas 未知/低于声明） | 不动 |
| C est 滞回 | 被 `bufferHoldsCurrentTier` 挡住（bufS≥8s） | 不动 |
| 目标档选择 | 固定取「最高的低一档」 | **本场病根**：23:22:22 选 1080p@9224875，而 `est=5913K/susRaw=6317K`；切换段 1.6MB、实测 ~0.1MB/s，8s/12s 都落不了地 |

**冲突点**：A 的触发阈值是 8s，而降档段的交付窗口（8s starving `callCap`）与看门狗（8s 位置冻结）
同值；目标档若仍明显高于实际供给，降档这一枪必然赶不上缓冲跑道。历史校核（299 份日志，去重）：

| 口径 | 结果 |
|---|---|
| 可评估 `buffer-critical downgrade` | 128 次 |
| 相邻档 > 实测供给×1.15（严格口径触发改选） | 14 次 |
| 其中现选档 > 近两笔实测（真修复） | 1 次（23:22:22） |
| 其中现选档 <= 近两笔实测（误伤） | 1 次（09:18，最近一笔 41.8Mbps 突发，按 est/sus 判断降档仍合理） |
| 0.9 余量口径的额外多降 | 27 次（其中 7 次 est 边界多降）⇒ 弃用 |

### §74.2 改动（三处）

**A. 水位急救降档目标档：严格供给过滤（P11-321-A）**
- `supply = max(est, susRaw)`（两腿都是实测；取大避免瞬时塌陷误杀）；
- 仅当**相邻低档 > supply × 1.15** 才改选；改选目标 = 最高的 `bitrate ≤ supply` 的低档，
  没有则取最低低档；
- 不满足 1.15 倍时保持原相邻档 —— 避免边界多降；
- 触发条件（P11-240 缓冲唯一决定）与 B/C 路径一律不动。

**B. P11-305 让路门槛 5s → 1.5s，ETA 改用首字节后速率（P11-321-B）**
- 历史：stall 时在途视频 1.5~5s 的 36 次里 3 次可让路（21:19:17 ETA≈1.1s、
  23:18:43 ETA≈5.6s、09:50:53 段已落地）；旧 5s 门槛覆盖的 87 次里 16 次可让路。
- `IN_FLIGHT_ETA_MIN_ELAPSED_MS = 5_000 → 1_500`；新增 `inFlightFirstByteMs`，速率分母改
  「首字节→现在」，静默 3s / 最小 256KB 两道保护不动。

**C. 切档/降档目标请求的 starving cap 8s → 12s（P11-321-C）**
- `starving && req.formatItag != lastDeliveredVideoItag`（切档目标）取
  `SabrStarvingSwitchCallTimeoutMs = 12_000`；其余 ≤1080p 仍是 8s，≥1440p 仍是 12s。
- 历史：8s cap 切断且请求段未落地的视频请求 7 次，3 次已读 ≥80%，4 次再给 4s 能读完；
  降档/切档 15s 内 2 次、1 次能读完（21:41:42 已读 92%、差 724ms）。
- 已知边界：23:22 那次切换段 1.6MB、实测 ~0.1MB/s，12s 仍不够 —— 该场最终靠换会话；
  C 的价值在其余近完成场景。

### §74.3 验收 / 否证

- **验收**：日志出现 `buffer-critical downgrade` 时，若原相邻档 > 供给×1.15，目标档应落到
  `bitrate ≤ supply` 的最高档，并带 `P11-321 supply=…K` 标记；1.5~5s 的慢滴 stall 应出现
  `stall reload deferred`；切档目标的 `starving-fast-fail` 行应见 `switchTarget=true callCap=12000ms`。
- **否证**：①降档目标档连续多场落到比相邻档低两档以上 ⇒ 1.15 倍门槛/供给口径过激，回退 A；
  ②让路后 12s 内段仍未落地且体感更差 ⇒ 回退 B；③12s cap 使单笔请求跨越两个看门狗窗口、
  重载变多 ⇒ 回退 C。

## §75 2026-11-14 判读:最后两次连续重载(2160p / 1440p)是供流塌到 2~3Mbps + 降档无评估机会(诊断,不改码)

来源:`logs_live_20261114_195004.log`(3.1.3-alpha.3,BRAVIA AE2),19:47:06 起播 → 19:48:26 stall #1 →
19:49:50 stall #2 → 19:49:53 用户退出。全程无 4xx/5xx、无 CDN 切换,纯供给问题。

### §75.1 stall #1(19:48:26,starved=2160p itag315)

| 时间 | 事件 | 数据 |
|---|---|---|
| 19:47:23 | 首笔音频+init | 1.39MB/6.6s ≈ 1Mbps(turn-on 慢) |
| 19:47:32~37 | 2 笔大响应突发 | 11.1MB/1.44s、10.8MB/1.98s → 43~61Mbps,`cap=58447K` |
| 19:47:40 | 冷启梯子升 2160p(声明 26.9M) | `sus` 已只有 19460K,梯子只认 cap |
| 19:47:56 | 下一笔 1440p 段 | 7.7MB/18.96s → **3271K**,`pace=0.57x` |
| 19:47:56 | est=3271K < required=12537K | `est-hysteresis downgrade held`:bufS=15s ≥ 8s ⇒ 不降档 |
| 19:48:17~26 | 缓冲排空 | fwdBuf 21s→0,buffered=4% ⇒ stall |

### §75.2 stall #2(19:49:50,starved=1440p itag308)

| 时间 | 事件 | 数据 |
|---|---|---|
| 19:48:39 | 重载后 720p→480p(冷却生效) | est=3671K;19:48:40 recovered |
| 19:48:59~19:49:01 | 梯子 480p→720p→1080p→1440p(1.7s) | 突发 `cap=20106K`,`sus=4462K`,est=7020K |
| 19:49:00 | 1080p init 段 | 3.9MB/9.6s → **3Mbps** |
| 19:49:10 | est=7020K < required=12543K | `est-hysteresis downgrade held`:bufS=27s ⇒ 不降档 |
| 19:49:49 | 1440p 段 | 40s 超时,已读 11.3MB → **2.3Mbps** |
| 19:49:50 | 缓冲 8% | stall #2 |

### §75.3 机制(与 §71.5 / P11-177 同签名,但这次堵在「没评估」而非「评估了不降」)

1. **档位来自突发**:同一会话内 40~60Mbps 的 1~2s 突发与 2~3Mbps 的持续吞吐交替;冷启梯子按
   `cap` 选档,`upshift reseed` 又把 est 重锚成新档声明值,于是选到需要 8~27Mbps 的档。
2. **降档一次都没开火**:两次大段请求都挂在途中(18.9s / 40s timeout),而 ABR 只在段完成时评估;
   从 19:47:56、19:49:10 到 stall 之间**没有任何 ABR 评估行**,水位急救(8s 线)因此也没机会触发。
   即:慢滴在途 = 降档判据集体失明。
3. **重载治不了**:重载只清零带宽窗口 + 给到达档 90s 冷却(2160/1440/720),新会话仍会用突发把
   梯子爬回去;冷却之外没有「持续供给上限」这道闸。

### §75.4 候选修法(未实施)

- A. 冷启梯子 / `upshift reseed` 的选档上限改用 `susRaw` 或本档实测吞吐,不用 `cap` 峰值;
- B. 水位急救降档不等段完成:在途请求超过 X 秒且 buffered 持续下行时强制评估一次(需确认是否
  与 P11-305 让路逻辑互斥);
- C. `est-hysteresis held` 在 est < required 时按「缓冲/赤字」预测排空时间提前降档,而非只等 8s 水位。

## §76 P11-326(2026-11-14):断流时及时降档 + 升档按档高分级收紧

用户口径:①带宽整体够,问题是**抖动期间局部断流**;②**不在于升档,在于要及时降档**;
③**升档应该用稳定判断,主要是 2160p,随着画质升高越来越严**。

### §76.1 结构性缺口(为什么「及时」以前做不到)

ABR 只在 `DefaultSabrChunkSource.getNextChunk()` 里 `updateSelectedTrack`(类内 P11-178 注释已记)。
大段请求挂死时 loader 阻塞在 `open()`,**整个饥饿窗口零评估** ⇒ 滞回/水位急救/挂死证据都开不了枪,
只剩 8s stall 看门狗整场重载。

现成评估点:Media3 `ChunkSampleStream.reevaluateBuffer()` 在挂死期间仍被周期性调用,它经
`chunkSource.shouldCancelLoad()` → `trackSelection.shouldCancelChunkLoad()`(`ChunkSampleStream.java:732-746`);
返回 true 会 `loader.cancelLoading()` → `onLoadCanceled` → `onContinueLoadingRequested` → `getNextChunk`
→ 重新评估(同文件 533-565)。**利用它即可在缓冲见底前降档,且不新增定时器**(符合播放器 Timer 约束)。

### §76.2 改动(P11-326)

**A. 及时降档(`HeightAwareAdaptiveTrackSelection.shouldCancelChunkLoad` override)**
- runway = `loadingChunk.startTimeUs - positionUs`(手里剩余缓冲)。
- **只在 `runway ≤ 12s` 时评估**(缓冲还厚时给慢滴机会,不提前丢掉在途字节)。
- 触发(满足其一):`inFlightEta > runway×0.8`(这段落地前就见底);或 `inFlightSilence ≥ 3s`
  (硬挂死,ETA 已失效)。
- 命中 → 置 `pendingForcedStarvation`,返回 true 取消在途段;一次饥饿一枪 + 最小间隔 4s。
- 取消后的评估把该标志视同 P11-178 `silenceHang`(免「缓冲读数无效」、免 P11-168/177 抑制闸),
  走既有 buffer-critical 降档路径;目标档的供给追加**本次在途实测交付速率**,避免 est 仍是断流前旧值。
- `SabrDataSource.open` 把 `InterruptedException` 并入 P11-91 的良性取消分支(**不 evict 会话**)。

**B. 升档分级稳定闸(按目标档高度)**

| 目标档 | 供给判据 | 断流否决 | 余量 |
|---|---|---|---|
| ≤1080p | 现状 `required ≤ max(est, cap)` | 无 | 1.0 |
| 1440p | `required ≤ sustained`(有值);`-1` 退回 `cap` | 近 15s 有 supply gap ⇒ 拒 | 1.0 |
| 2160p | `sustained ≥ 0` 且 `required×1.1 ≤ min(sustained, cap)` | 近 20s 有 supply gap ⇒ 拒 | 1.1 |

- supply gap 只认**在途中途断流**(首字节后静默 ≥2s / 请求失败超时);满缓冲主动停拉、服务端 backoff 睡眠不算。
- 满缓冲试探(trial, P11-306/P11-300)与冷启动锁/逐级爬/缓冲地板全部不动:它是 pacing 会话唯一的测量治愈口。

### §76.3 判据链交叉核对(改码前结论)

- **P11-178 `silenceHang`**:新标志与其合并为 `starvationEvidence`;两处豁免(`belowCriticalUs` 的
  「读数无效不算饿」、P11-168/177 的带宽抑制闸)口径不变,只是证据从「挂死过」扩到「正在挂死」。
- **P11-240 守档地板(8s)**:不动。新路径不是「est 滞回提前降」,而是「真挂死/来不及落地」的独立证据。
- **P11-305 慢滴让路**:互补。让路条件是段快落地(ETA 小且仍在收字节);新触发要求 ETA 来不及或静默 ≥3s。
- **P11-312 降档宽限(2s)**:强制触发不受 `postDowngradeGrace` 限制(与 silenceHang/trialAbort 同列),
  但仍受「一枪一 episode」约束,避免连降。
- **P11-321 降档目标档**:沿用;`supply` 在 starvation 场次取「在途实测交付速率」优先。
- **P11-255(已撤销顶档 ×1.1 闸)**:本轮按用户口径为 2160p 重新引入稳定闸,但不再采用旧实现的
  「`sustained=-1` 也当证据」语义——2160p 显式要求 `sustained ≥ 0`。

### §76.4 验收 / 否证

- 验收:断流场次出现 `forced downgrade trigger (starvation)` 后,同段内出现
  `buffer-critical downgrade …` 而**不出现** `SabrDataSource … InterruptedException … → evict`;
  其后 30s 无 `stall detected`;2160p 升档行带 `stable gate` 证据。
- 否证:①正常满缓冲排空段出现 forced 触发 ⇒ 断流证据口径过激,回退 A;
  ②1440p/2160p 连续多场「整场钉在低档」⇒ 稳定闸过严,放宽为「近 60s 容量中位数」;
  ③取消后出现 SABR 会话 evict 或黑屏变多 ⇒ 回退 A 的取消腿,只保留「提前记失败样本」。

## §77 P11-328(2026-11-14):后继段等待收口 —— ETA 覆盖早停目标 + 请求段到手后最多等 5s

承接 §76.3 的两个遗留缺口(都在最新 `logs_live_20261114_202106.log` 20:16 那场直接命中):

1. **ETA 只看请求段**:`inFlightVideoExpectedBytes` 只记响应里**第一个**视频段的 contentLen
   (`noteInFlightVideoSegment`),请求段一到手 `expected <= read` ⇒ `getInFlightVideoEtaMs()` 返回 0。
   而 1440p/2160p 的早停目标是「请求段 + 后继段」(`streamNeedSatisfied` 要求 `want+1`),
   于是「请求段已到手、仍在等 7.26MB 后继段」的 32.6s 里,看门狗以为段快落地
   (`stall reload deferred ... eta=0ms`)。真机 20:16:27 rn=119:请求段 5MB 6s 到手,响应占槽 32.6s,
   缓冲 18.4s→0,20:17:00 重载。

2. **后继段等待没有上限**:单发 fetcher 只有一笔在途;只要后继段慢,请求段早已到手也继续占着唯一
   串行槽,下一笔请求发不出去。5s 上限能把这个尾巴砍掉,把槽让给下一笔。

### §77.1 历史日志校核(304 份日志 / 28,616 笔请求)

| 指标 | 结果 |
|---|---|
| 长请求(≥8s) | 1,927 |
| 请求段到手后仍等后继段 | 985 |
| 后继段等待 p50 / p75 / p90 / max | **4.8s / 8.1s / 13.4s / 39.6s** |
| 等待 ≥3s / ≥5s / ≥8s | 683 / 464 / 257 |
| 等待 ≥3s 且请求开始时缓冲 <15s | **298** |
| stall 总数 | 368 |
| stall 时在途请求的请求段**已到手**(ETA 盲区) | **91(25%)** |
| `stall reload deferred eta=0ms` | 9 |

### §77.2 改动

- `SabrMediaFetcher.noteInFlightVideoSegment`:由「只记第一个视频段」改为**累加**本响应已宣告的
  全部非 init 视频段 contentLen ⇒ ETA 表示「把当前已宣告的段读完还要多久」,请求段到手后不再归零。
- `SabrMediaFetcher` 读循环新增**后继段等待上限**:`streamRequestedSatisfied(req)`(只判请求段)为真
  后开始计时;`margin > 0` 且请求开始时缓冲 `1..20s` 时,等待达到 `EARLY_STOP_SUCCESSOR_CAP_MS=5s`
  即早停返回,日志 `early stop (successor cap, P11-328)`。缓冲 ≥20s 或 margin=0(起播/音频)不设上限,
  保留「一笔多搬」的摊薄收益。
- 不改变早停的正常路径(`streamNeedSatisfied` 先判),不改变降档判据、不改变 margin 的档位语义。

### §77.3 验收 / 否证

- 验收:长后继段场次出现 `early stop (successor cap, P11-328)`;同段不再出现
  `stall reload deferred ... eta=0ms`;`stall detected` 前 30s 内该请求已让出槽位。
- 否证:①快链路(后继段 <1s)出现 cap 早停 ⇒ 门槛过激,增大到 8s;
  ②cap 后请求数明显上升但平均吞吐下降 ⇒ 缓冲门槛 20s 太低,提高到 30s;
  ③ETA 累加导致 `stall reload deferred` 在「后继段快落地」时不再让路 ⇒ 回退累加,只保留 cap。

## §78 P11-329(2026-11-14):强制降档加最小观察窗口,修「无卡顿但频繁掉 480p 再爬」

真机 `logs_live_20261114_211741.log`(dev.r2326 = P11-328,21:05–21:17):**全程无 stall**,
但 21:08:36 / 21:13:26 / 21:15:53 三次从 1440p/2160p 直降到 **480p**,再花 ~2 分钟爬回。

### §78.1 三次误降的共同签名

| 时间 | 当前档 | 请求开始 | 触发时刻 | 已跑 | 缓冲 | 实测 bps | ETA |
|---|---|---|---|---|---|---|---|
| 21:08:36 | 1440p | 21:08:34.435 | 21:08:36.083 | **1.6s** | 8.3s | 1503K | 29s |
| 21:13:26 | 2160p | 21:13:24.284 | 21:13:26.090 | **1.8s** | 8.1s | 1302K | 77s |
| 21:15:53 | 1440p | 21:15:51.531 | 21:15:53.481 | **2.0s** | 8.0s | 1150K | 50s |

三次都发生在「满缓冲停拉 → 缓冲漏到 ~10s → loader 发新请求」之后 **1.6~2.0 秒**。此时 TCP 还在
慢启动/首包爬升,`getInFlightVideoDeliveryBps` 只有 1.1~1.5Mbps;P11-328 又把 expected 累加成
整个响应已宣告的字节数 ⇒ ETA 被算成 29~77s ⇒ `eta > runway×0.8` 成立 ⇒ 取消在途段。

P11-321 的目标档选择用 `supply = 在途实测速率`(1.1~1.5M)⇒ 选出 `bitrate ≤ supply` 的最高档
= **480p**,于是从 1440/2160 一步跳到 480p。P11-326 的强制降档本身没错,错在**证据窗口太短**。

### §78.2 改动

- `SabrMediaFetcher` 新增 `getInFlightVideoElapsedMs()`(仅视频请求),经 `SabrBandwidthMeter`
  provider 接线到选择类。
- `shouldCancelChunkLoad` 的 **ETA 腿**要求 `elapsed ≥ FORCED_STARVE_MIN_ELAPSED_MS(5s)`;
  硬挂死腿(首字节后静默 ≥3s)不受此限——那是独立证据,慢启动不会产生 3s 静默。
- 触发日志追加 `elapsed=` 字段,便于核对。

### §78.3 验收 / 否证

- 验收:`forced downgrade trigger` 的 `elapsed` 必 ≥5000ms(静默腿除外);不再出现
  「请求开始 <2s 就触发」;正常链路不再掉 480p,真慢请求仍在 5s 后正常降档。
- 否证:①真断流场次因为 5s 窗口错过降档时机、重新出现 stall ⇒ 降到 4s;
  ②5s 后仍频繁误降 ⇒ 目标档的 supply 改为 `max(在途速率, susRaw)`,不只信单一在途样本。

## §79 P11-330(2026-11-14):在途证据必须绑定“视频请求”,修音频静默误降视频档

真机 `logs_live_20261114_214549.log`(dev.r2328 = P11-329)21:33:21:
`forced downgrade trigger (starvation): itag302(720p) runway=5127ms **elapsed=3495**
**silence=3001(silent-hang)** bps=**350K**` → `buffer-critical downgrade 720p@2137230 → **240p@200436**`
(`P11-321 supply=349K`)。

**根因**:在途请求其实是 **`fetch rn=11 itag=139`(音频)**(21:33:18.013 发出,21:33:21.537
`Socket closed fail=3515ms read=148656B`)。SABR 音频请求的响应里**顺带推视频段**,而
`getInFlightVideoSilenceMs/EtaMs/DeliveryBps` 旧口径用「响应里出现过视频 MEDIA_HEADER」
(`inFlightVideoExpectedBytes > 0`)判视频请求 ⇒ 音频请求被当成视频请求:
音频静默 3s 触发视频档位的强制降档,再用音频那笔 350K 的速率选出 240p。

**改动**:新增 `inFlightRequestIsVideo`(在 `fetchStreamData` 起点按 `req.formatItag ∈ sessionVideoItags`
置位),`getInFlightVideoEtaMs/SilenceMs/DeliveryBps/ElapsedMs` 与 `noteInFlightEnd` 的交付速率、
supply gap 记账全部以它为前提;**音频请求的响应体不再参与任何视频档位判据**。

**验收**:`forced downgrade trigger` 必定对应一笔 `fetch rn=… itag=<视频 itag>`;音频 rn 行之后
不再出现视频降档;240p 误降消失。**否证**:真视频断流场次因该门槛漏触发 ⇒ 回退到
「请求类型 OR 视频段头」并加「响应内视频字节占比 > 50%」限定。

## §80 P11-331(2026-11-14):挂死证据不再无条件绕过缓冲标准

真机 `logs_live_20261114_220452.log`(dev.r2329)22:01:31:1440p 的 **init 请求 8s 零字节超时**
(SocketTimeoutException)→ `silence-hang itag=308 recorded` → 尽管 `bufS=30s`、缓冲还有 30 秒,
ABR 仍 `buffer-critical downgrade 1440p → 1080p silenceHang=true`,并给 1440p 90s 冷却。

### §80.1 历史校核(304 份日志)

`buffer-critical downgrade … silenceHang=true` 共 **32 次**:

| 降档时缓冲 | 次数 |
|---|---|
| < 8s | 15 |
| 8~14s | 3(10s / 10s / 11s) |
| **≥ 15s** | **约 14(去重后)** |

≥15s 样本:30s 1440→1080(今天)、32s/38s 720→480、33s 480→360、37s 1080→720、41s 1080→720、
20s 2160→1440、20s 720→480、18s 2160→1440、15s 1440→1080、16s 1080→720。
挂死请求多数是**媒体段**(`rn=7 seg=11`、`rn=33 seg=31`、`rn=73 seg=98`),不是 init 特有 ——
问题是 P11-178 的挂死证据**无条件**绕过缓冲标准,健康缓冲也被一笔挂死降档。

### §80.2 改动

- `silenceHang`(决定用)增加缓冲上限:`bufferedDurationUs < SILENCE_HANG_MAX_BUFFER_US(12s)`,
  或读数无效(-1,无法证明健康)时保留原行为。
- 12s 覆盖历史全部 <8s 与 10~11s 场次(含 P11-178 原始 9.9s 案例),剔除 ≥15s 的误降。
- 被 hold 时打一行 `silence-hang downgrade held (healthy buffer, P11-331)`(一 episode 一次)。
- `forcedStarvation`(P11-326)不受影响(它自己的触发要求 runway ≤12s,本就是低缓冲场景)。

### §80.3 验收 / 否证

- 验收:`silenceHang=true` 的降档只出现在 `bufS<12s`;出现 `held (healthy buffer)` 后不再降档;
  健康缓冲场次不再因单笔挂死掉档。
- 否证:①真饿场次因 12s 门槛漏降、重新出现 stall ⇒ 提高到 15s;
  ②健康缓冲场次仍被降档 ⇒ 该场走的是别的路径(est/forced),需单独看日志。

## §81 P11-332(2026-11-14):proactive 强制降档只下一档,修「1080p 一步跳 240p」

真机 `logs_live_20261114_222852.log`(dev.r2330 = P11-331)两次 240p:

| 时间 | 触发 | 在途 | est | 缓冲 | 结果 |
|---|---|---|---|---|---|
| 22:24:08 | forced, elapsed=5009 | 706K | 12088K | 5.2s | 1080p→**240p**,13s 后仍 stall |
| 22:27:19 | forced, elapsed=5001 | 597K | 14952K | 10.2s | 1080p→**240p**,随后链路回到 7~9M、缓冲 28~50s |

两次都在 5s 门槛刚满时触发,单笔在途速率 597~706K,而同一时刻 est 12~15M;P11-321 用
`supply=在途速率` 选中「码率 ≤ 600K」的最高档 = **240p**。22:27 那次链路 20 秒内恢复到 7~9M,
240p 完全是白降;22:24 那次即使降到 240p 13 秒后仍然 stall —— 深降既没保住播放,又砸了画质。

**改动**:`forcedStarvation`(proactive 强制降档)**只降相邻一档**;`P11-321 fit-to-supply`
仅保留给缓冲真的 <8s 的常规水位急救(它用 `max(est, susRaw)`,不看在途单笔)。
日志追加 `[P11-332 forced one-step, inFlight=…K est=…K]`。

**取舍**:真·链路崩到 600K 时,一次只降一档可能仍不够,后续由下一轮水位急救/看门狗兜底;
但优先保证「不白降、不连跳」。历史两次 240p 都是 5s 处的单笔速率失真,不是真需要 240p。

**验收**:`forced downgrade trigger` 后的降档目标只能是相邻低档(高度差一档);240p/360p 不再
由 forced 路径产生。**否证**:一档降不够导致 stall 明显变多 ⇒ 改为 `max(在途速率, susRaw)` 选档,
或允许缓冲 <5s 时降两档。

---

## §82 2026-12-13 判读:连续重载不降档 = 画质锁单轨(不是 ABR 没评估)

### §82.1 现场(`logs_live_20261213_121119.log`,TV,12-13 11:12~11:29)

**前情(手选的动机)**:同一进程上一支 2337s 视频在 Auto 下两次整场重载——

- 10:44:04 `stall detected … buffered=8%`;此前 10:43:18 2160→1440、10:43:53 1440→1080,
  1080p 请求实测只有 ~6 Mbps;
- 11:00:33 `stall detected … buffered=48%`(fwdBuf 实际只有 82ms);此前 11:00:13 2160→1440,
  1440p 请求 seg 耗时 24s = ~12 Mbps;
- 两次重载都复用同一 sid(`SABR single-stream: sid=ekP6Lg…`)、回到 `selected=itag298(720p)`
  起播,冷却(90s/180s)过后 ABR 又爬回 2160p。

⇒ 11:13:23 的手选 1440p 是用户主动「钉住 1440p、别再爬 4K」的规避动作,不是误触。

本场:

- 11:12:09 视频 `YbBq18JPfVk` 起播:`SABR PlaybackInfo … videoTracks=14(all=14)`,ABR 自动从 720p
  爬到 2160p/315;
- 11:13:18 ABR 已自主强制降档:`forced downgrade … itag315(2160p) → 1440p`,并切到 itag308;
- 11:13:21.947 切档后的 308 请求零字节超时(`zero-reply #1 … SocketTimeoutException`),
  `SabrDataSource.open … → evict sid=5dlWIBFwyanzfOTorZBKfg`——**会话已被 evict**;
- 11:13:23 播放器重新 resolve(起点仍 63154ms);11:13:28:
  `SABR PlaybackInfo: selected=itag308(1440p) videoTracks=1(all=14)`、
  `YtSabrManifest: rawVideoTracks=1 isVideo=1 itags=[308]`、
  `YtSabrChunk: init … trackSelLen=1 sets=[set0[2]=308, …]`;
- 此后所有 `YtSabrAbr` 行都是 `fmts=308[13336172]` 单轨,`up=null down=null`;
- 11:19:42 `stall detected` + `stall-reached cooldown: 1440p excluded 90s`;11:19:50 重载仍
  `videoTracks=1`,仍只有 308;
- 11:23:27 repeat #2 冷却 180s;11:23:32 `InvalidPoToken(status=3)` → error-retry;
  11:23:39 重载仍 single 308;
- 11:28:42 换下一个视频才回到 `videoTracks=14(all=14)`。

### §82.2 结论

`videoTracks=1(all=14)` ⟺ `request.preferredQualityId != null`(`YoutubePlaybackResolver.kt:3372`)。
TV 端唯一能把该字段写进 request 的路径是清晰度面板选档(`PlayerScreen.kt:1427-1435`)——stall/
error 重试、SABR seek、音轨/选集切换都不会锁单轨(选集切换虽也带 `selectedQuality?.id`,但
只对 B站/PGC 有分P页的视频生效,YouTube 没有 pages)。

**11:13:28 为什么重载**:13:23 那次重解析来自「清晰度面板选中 1440p」——用户看到 Auto 再次
爬到 2160p(11:12:59 已 4K、fwdBuf 从 14s 往下跌),选 1440p 是为了**钉住画质、阻止 Auto 再爬**。
清晰度切换在实现上就是 `copy(preferredQualityId=308)` 重跑 resolve,这一步本身会重建 MediaSource;
更不巧的是 13:21 该会话刚被零字节超时 evict(`SABR session reuse` 不可能),所以连会话内换 itag
都做不到,只能重新 harvest:13:23 发起,13:28 才拿到新会话(日志无 `SABR session reuse`,只有
`NewPipe SABR harvest`)。若会话未被 evict,这轮只需在会话内换档、不会多出 5s 的 harvest。

从这之后:

1. 新会话只有 308 一档,ABR 的候选池 `fmts=` 只有 308,`up/down` 全 null;
2. 即使 `stall-reached cooldown` 把 1440p 排除,也没有更低档可切,重载只能继续 1440p;
3. 锁存在 `activeRequest.preferredQualityId` 里,stall/error 重试按同一 request 重解析 ⇒
   锁跨重载存活;
4. 清晰度面板**没有「自动」项**,选过档后只能退出视频重进(新 request 的
   `preferredQualityId=null`)才能回到自适应。

与 §70 的区别:§70 是 ABR 没有评估点(慢滴阻塞 loader),本场是 ABR 在评估但**没有候选轨**;
与 §41/§67「手切单轨」同源。

### §82.3 建议(未改码)

- 清晰度面板区分两种语义:「自动(自适应)」= 清 `preferredQualityId` 保留全梯;
  「上限 Xp」= 只限制 ABR 爬升高度、仍保留低档可降。当前只有「钉死单档」,用户想阻止 4K
  就只能牺牲降档能力(本次 11:19/11:23 的直接原因)。
- 面板显式标出「已锁定」并提供一键回自动;
- Auto 反复爬 2160p 后 stall 的根因(短时突发 45~60M 被当成常态,大段实际 6~15M)另行排查,
  修 estimate/爬升闸前先按 §39 判据链复核,不要直接改升/降档规则。

---

## §83 2026-12-13 判读:2160p 降档决定已下,但单流 drain 把新档请求挡 6~20s

### §83.1 现场(同一日志,12-13 10:43~11:00,全 Auto)

ABR 对 2160p 饥饿**每次都做了强制降档决定**,但实际换档被旧 2160p 响应的后台 drain 挡住:

| ABR 决定 | 旧 2160p 响应结束 | 新档请求发出 | 实际延迟 | 结果 |
|---|---|---|---|---|
| 10:43:18 2160→1440 | 10:43:23.671 (rn=72, 29.2s) | 10:43:23.671 | 5.6s | 10:43:53 再降 1080;10:44:04 stall 重载 |
| 10:49:09 2160→1440 | 10:49:21.602 (rn=50, 20.1s) | 10:49:21.603 | 12.5s | 10:49:22 BUFFERING,10:49:29 恢复 |
| 10:56:19 2160→1440 | 10:56:26.154 (rn=146, 18.2s) | 10:56:26.155 | 6.7s | 10:56:29 BUFFERING,10:56:32 恢复 |
| 11:00:13 2160→1440 | 11:00:32.668 (rn=185, 24.0s) | 11:00:32.669 | 19.0s | 11:00:33 stall 重载 |
| 11:13:18 2160→1440 | 已完成 11:13:18.595 | 11:13:18.596 | 0s | 下一笔 308 零字节超时 → evict(另一问题) |

### §83.2 机制

- `shouldCancelChunkLoad` 只取消 media3 的**加载 chunk**;此时请求段往往已经 handoff,
  剩下的是 2160p 响应的 margin 后继段,由 `SabrMediaFetcher` 的后台 drain 继续读。
- `fetchAndAwaitHandoff` 是**单流**语义:下一笔请求默认 `prev.join()` 等上一笔 drain 结束;
  只有两条抢占规则——同轨远距离 seek、音频 drain 遇到视频饥饿。
- **没有「上一笔 drain 的 itag 已不是当前选中视频档」这条抢占规则**。所以降档决定之后,
  新档请求要等旧的 13~38MB 2160p 响应读完(6~20s),期间画面仍是 2160p、继续掉缓冲;
  缓冲见底就由 8s stall 看门狗整场重载 —— 这就是 10:44:04 / 11:00:33 两次 Auto 重载。
- 旧档 drain 的数据在切档后已无播放价值(即使切回,重拉一次即可),继续读纯占单流槽位。

### §83.3 改动(P11-352,已实施)

`SabrMediaFetcher.fetchAndAwaitHandoff` 的抢占判断补一条:

```
prevStaleVideo = prevReq != null && prevReq.segment > 0 && videoFormat != null &&
    prevReq.formatItag != videoFormat?.itag && prevReq.formatItag != audioFormat?.itag
```

命中 → 打 `drain preempt: format switch (bufAhead=…) cancel stale video drain itag=X → itag=Y age=…ms`,
`activeCall?.cancel(); prev.cancel(); prev.join()`。仍保持「同一时刻一条 POST」,只是不再替已作废的
旧档把剩余 margin 读完。`segment > 0` 排除 init 响应(与 farSeek 同口径);音频 drain 仍只由既有
「视频饥饿」规则抢占,不受影响。

**历史校核**(`scripts/verify_drain_block.py`,351 份日志 / 314 次 `buffer-critical downgrade` 决定,
85 次能定位目标档与下一笔请求):旧档 drain 在决定后仍活跃 >2s 的 **19 次**,`drain_end-T`
中位 **7.26s**、p90 **15.89s**、max **19.01s**;19 次的前一笔 itag 全部是视频档
(308×7、137×6、315×5、303×1),**没有一次是音频档** ⇒ 新规则只命中「切走后的旧视频档」,
不会误伤同档顺序请求/音频等待。19 次里 3 次在决定后 30s 内 stall(含 12-13 11:00:13 那次,
19.0s 后重载)。另有 22 次「新档请求 >2s」与旧 drain 无关(前一笔已结束),属其它路径,不在本改动内。

**验收**:降档决定后新档 `fetch rn=` 紧跟在决定日志后(不再等旧档 `REAL`);无
`Interrupted/Canceled → evict`;同档顺序请求的 `fetch rn=` 间隔不变;2160p 饥饿后不再出现
「旧档 drain 占流 → 新档迟到 → stall 重载」。

## §84 2026-12-26 判读:重载是不是都怪网速?——分两段,答案不一样

日志:`logs_live_20261226_185702.log`(12-25 16:49 ~ 12-26 18:57)、
`logs_live_20261226_203343.log`(12-26 01:25 ~ 20:33);设备 SM-S9480,dev.r2467(debug)。

### §84.1 12-25 21:54 ~ 12-26 02:23:是,真·带宽/链路问题

共 15 次 `stall detected` / `stall reload deferred`,逐条都有低速率或读超时的硬证据:

| 时间 | 现场证据 | 判定 |
|---|---|---|
| 12-25 21:55:16 / 21:55:50 | 起播锁 `quality=308`(1440p@12.2Mbps),当时 `bw=2491K`;伴 `zero-reply` 105B/11B | 起播档位远超链路 + 服务端空回 |
| 12-25 21:58:21/29/37 → 21:58:39 #2 | 连续三笔 `exception: timeout (fail=8003ms read=115155B)` ≈ 0.12Mbps(1080p itag299) | 链路塌到百 Kbps 级 |
| 12-26 00:46:05 | `read=637801B / 8002ms` ≈ 0.64Mbps | 同上 |
| 12-26 00:48:43 | `bw=704K`、`bufAhead=86ms` | 同上 |
| 12-26 00:50:17 #2 | `fail=18002ms read=462181B` ≈ 0.2Mbps | 同上 |
| 12-26 00:56:44 | 720p@2.2Mbps,`Read timed out` 5.5s 读 0 字节,bw 1.2~1.8Mbps | 同上 |
| 12-26 00:58:13 | `forced downgrade ... bps=568K` + 读超时 + zero-reply | 同上 |
| 12-26 01:02:12 | 240p(itag395@184Kbps)仍慢滴 | 同上 |

⇒ 这一段**没有可疑的客户端问题**:est/sus 全程 0.1~2Mbps,读超时 8s 只读 115~640KB,
是链路侧真的供不上;21:55 那两次额外叠加了「起播锁 1440p 打 2.5Mbps」的档位超配。

### §84.2 12-26 20:17~20:33(最新一场,视频 JlNNd_h1TDY/39min):不是网速

这一场链路很好:`bw` est 从起播 2.5Mbps 爬到 62Mbps,`sus` 稳定 22~40Mbps,
20:24:45~20:26:53 两分钟内实测投递 ≈452MB ≈ 28Mbps。**全程零次重载**(仅 20:33:36
一次 `stall reload deferred`),但 2160p 在 16 分钟里被强制降档 4 次,并最终卡死一次。

| 时刻 | 当前档 | runway / elapsed / eta | 当时 bps | 结果 |
|---|---|---|---|---|
| 20:21:43 | 401(2160p) | 3483 / 6245 / 4207ms | 37.8Mbps | 降 1440p |
| 20:23:13 | 400(1440p) | 9918 / 12688 / 12020ms | 4.6Mbps | 降 1080p |
| 20:27:29 | 401(2160p) | 11992 / 5787 / 33812ms | 4.2Mbps | 降 1440p |
| 20:33:19 | 401(2160p) | 8081 / 5006 / **210339ms** | 1.25Mbps | 降 1440p → 20:33:27 BUFFERING,日志止于 20:33:43 仍未见 READY |

机制(读码核对):

1. **4K 的单笔请求太大,ETA 腿必然虚高。** `getInFlightVideoEtaMs()` 用
   `(expected-read)*8000/首字节后速率`;2160p 一个 seg 的 `contentLen` 就是
   10.6~33.6MB,P11-328 后还会累加后继段。真机 20:33:19 时 elapsed 已 5.0s 但总读只有
   ~626KB(≈1.25Mbps,新请求前几秒 TCP/服务端仍在铺量),于是 ETA 算出 210s;
   同一笔响应最终 20s 读完 46MB(≈16Mbps)。**ETA 判的是「前 5 秒的瞬时速率」,
   大段在途时它天然低,`eta > runway×0.8` 就必触发。** P11-329 的 5s 观察窗口对 4K 不够。
2. **降档后丢掉的字节全是白读。** 每次强制降档都在途中把 4K 数据整段作废:
   20:23:34 `discarded 4.09MB/4.25MB`、20:27:42 `26.1MB/46.6MB`、20:33:37 `12.6MB/46.4MB`
   (itag401 不在新白名单)。这些字节已经花了链路时间却没进缓冲。
3. **换档要一个本地没有的段。** 20:33:19 `switch grace skipped: 旧档 itag401 seg=209 不在本地`
   → `switch warm` 后台预取 → `getNextSegment cost=18295ms`,缓冲 8s 顶不住 ⇒ BUFFERING。
   P11-352 的 `drain preempt` 直到 20:33:37(age=23.3s)才动手,晚了一整段。
4. **fetcher 主动滑行到 10~13s 才拉。** 满缓冲时 fetcher 停拉(20:26:28→20:26:53
   `coast=23909ms`),缓冲锯齿 45s→10s;4K 的段要 5~20s 才落地,13s 的 read-ahead
   地板对 2160p 没有余量。

⇒ 结论:**这一场 2160p 的降档/卡顿不是「网速慢」,是「4K 单段太大 + ETA 只看前几秒 +
换档要重拉整段 + 滑行太深」。** 链路 28~60Mbps 完全够 2160p(声明 24.5Mbps)。

### §84.3 待定改法(未实施)

- ETA 腿对 ≥2160p 提高观察窗口/用「本笔已读比例」而不是纯时间窗(例如 elapsed≥8s
  或 read≥expected/4 才算 ETA 有效),避免大段请求前几秒被误判饥饿。
- 强制降档前先看「本笔已读字节/总字节」进度:已读完请求段(只是后继段在途)时不取消。
- read-ahead 地板按档位抬高(2160p ≥ 20~25s),或滑行下限不小于一个 4K 段的落地时间。

## §85 P11-385 / P11-386(2026-12-26):4K 大段的两处误伤 —— ETA 误判 + 旧档 drain 白读

依据日志:`logs_live_20261226_203343.log`(12-26 20:17~20:33,手机 SM-S9480,dev.r2467,
视频 `JlNNd_h1TDY`,时长 2361s)。链路本身很好:`bw` est 2.5Mbps→62Mbps、`sus` 22~40Mbps,
20:24:45~20:26:53 两分钟实测投递 ≈452MB(≈28Mbps)。**该场零次重载**,但 2160p 在 16 分钟内被
强制降档 4 次,并在 20:33:27 卡死到日志结束。

### §85.1 判据链(改动前)

`shouldCancelChunkLoad`(media3 `reevaluateBuffer` 周期性调用,= 挂死期间唯一评估点):

```
① 只有视频轨(height>0)参与
② 起播期(maxObservedBufferedUs<=0)不判
③ runway = 请求段起点 - 播放位置;≤0 不判
④ runway > 12s 不判                         [FORCED_STARVE_MAX_RUNWAY_MS]
⑤ ETA 腿:elapsed ≥ 5s 且 eta > runway×0.8   [P11-329 的 5s 观察窗口]
   静默腿:首字节后静默 ≥ 3s                  [硬挂死,独立证据]
⑥ 本 episode 已开枪 / 4s 最小间隔 不重复
⑦ 还有更低档(未被排除)才开枪
⇒ pendingForcedStarvation,下一次 updateSelectedTrack 视同 silenceHang ⇒ buffer-critical 逐级一档
```

命中后的实际动作是三件:取消在途段、降一档、(P11-352)让旧档 drain 让位。

### §85.2 两处误伤

**(a) ETA 腿对「大段在途的头几秒」完全不可信(P11-385)**

| 时刻 | 档位 | 宣告载荷 | elapsed | 已读 | 当时 bps | ETA | runway | 实际投递 |
|---|---|---|---|---|---|---|---|---|
| 20:27:29 | 2160p | 20.2MB | 5.8s | 2.95MB | 4.2Mbps | 33812ms | 11992ms | 45.5MB/19.0s ≈19Mbps |
| 20:33:19 | 2160p | 32.9MB | 5.0s | 0.77MB | 1.25Mbps | **210339ms** | 8081ms | 46.4MB/23.3s ≈16Mbps |

`getInFlightVideoEtaMs()` 用「已读字节 / 首字节后速率」外推,**速率样本只有 5s**;2160p 一笔响应
10~46MB,服务端铺量与 TCP 爬坡都在前几秒 ⇒ 速率被低估一个数量级 ⇒ ETA 虚高 ⇒ 判「来不及落地」。
P11-329 加 5s 窗口本是为小段(1~2MB)准备的,对大段不够。

**改法**:ETA 腿加「大段且进度不足」闸 —— 载荷 ≥6MB 且 已读 <1/4 且 elapsed <12s 且 runway ≥3s
⇒ 不按 ETA 判饿(字节仍在流,静默腿照旧)。runway <3s 时不再等,救急优先。

**(b) 换档后旧档响应继续独占单流槽位(P11-386)**

```
20:33:14.259  fetch rn=157 itag=401 seg=209                     ← 旧档请求在途
20:33:19.266  forced downgrade(2160p→1440p) + 取消在途 chunk
20:33:19.276  switch warm itag400 seg=209 后台预取               ← 新档请求被排队
20:33:35.548  MEDIA_END itag=401 seq=209 bytes=33598502         ← 旧档响应读完(23s)
20:33:37.573  drain preempt: format switch ... age=23314ms      ← 让位判据这时才跑
20:33:37.577  discarded media: 12622715B of 46376006B           ← 12.6MB 无人用
20:33:37.573  getNextSegment slow: itag=400 seg=209 cost=18295ms ← 新档从头拉
```

- **根因**:P11-352 的让位判据放在 `fetchAndAwaitHandoff` 的互斥区里,只有「下一笔请求走到那里」
  才评估;而该互斥区常被一笔 `prev.join()` 占着(它等的正是这个旧档 drain),新档请求排不进来
  ⇒ 判据永远晚于它要阻止的那笔 drain。
- **校核**:全量 389 份日志里 `drain preempt: format switch` 只有 14 次,12 次 ≤6s;
  晚了的两笔 = **16.9s(243→242)** 与 **23.3s(401→400)**,都发生在 4K/慢链路的旧档 drain 上。
- **改法**:新增 `SabrMediaFetcher.preemptStaleVideoDrain(from,to)`,判据**沿用 P11-352 那一条**
  (在途请求 segment>0、不是音频档、itag ≠ 新选中档),只 `cancel()` 不 `join()`(不阻塞 loader);
  **调用点**从「下一笔请求」提前到 `DefaultSabrChunkSource.getNextChunk` 里检出选中档变化那一刻。

**为什么提前安全**:ABR 的选档只发生在 `getNextChunk` / `reevaluateBuffer`,那一刻上一笔请求段的
handoff 必已完成(否则 loader 还阻塞在 `open()`),所以这里不会打断任何正在等的 handoff;
已落地的段仍由 `selectFormat` → `captureGraceCache` 抄进 grace 缓存,不受取消影响。

### §85.3 历史校核(389 份日志 / 57 次 `forced downgrade trigger`)

推导口径:`read ≈ bps×elapsed/8`,`expected ≈ read + eta×bps/8`(离线近似,取 elapsed 作速率分母
上界)。被新闸按住的 5 次:

| 时刻 | 档位 | 载荷 | elapsed | 已读占比 | runway | 之后 60s |
|---|---|---|---|---|---|---|
| 12-13 12:25:28 | 2160p | 13.9MB | 5.0s | 13% | 9910ms | 无 BUFFERING / stall |
| 12-13 12:28:02 | 2160p | 21.0MB | 5.0s | 5% | 7781ms | 无 |
| 12-26 10:32:11 | 2160p | 7.0MB | 5.0s | 17% | 11893ms | 无 |
| 12-26 20:27:29 | 2160p | 20.2MB | 5.8s | 15% | 11992ms | 无 |
| 12-26 20:33:19 | 2160p | 32.9MB | 5.0s | 2% | 8081ms | 卡顿由这次取消引发 |

其余 52 次(含 11-14 22:24 1080p / 11-17 20:59 720p / 12-26 00:58 480p 这些**慢链路真饿**、
载荷 0.6~2.4MB 的小段)判据完全不变 —— 它们本来就是 5s 窗口够用的场景。

> 注:12-13 12:18:05(2160p,elapsed 13.5s、已读 4%)与 12-13 11:00:13(2160p,已读 33%)**仍会开枪**:
> 前者超出 12s 窗口,后者进度已过 1/4。这两次后面都有 stall,保留原行为是刻意的。

### §85.4 未改(留作下一步)

- **fetcher 主动滑行到 read-ahead 地板才拉**:20:26:28→20:26:53 `coast=23909ms`(缓冲 34s→13s),
  锯齿 45s→10s。13s 地板对 2160p(单段落地 5~20s)没有余量,但它是为了不撞服务端 ~60s 窗口,
  改动面大,需单独校核。
- 本次只处理「误降档」和「旧档白读」;`buffered=47%`(read-ahead 目标百分比)语义未动。

### §85.5 真机验收(dev.r2468,`logs_live_20261226_211248.log`,21:00:15~21:12:48)

视频 `5DIwZSj5a9E`,起播 194s 续播,档位轨迹 480p→720p→1080p→1440p→4K(itag315)。
链路 est 2.5→54Mbps、sus 8→33Mbps(中途有一段塌到 836Kbps~2Mbps)。

| 指标 | r2467(20:17~20:33) | r2468(21:00~21:12) |
|---|---|---|
| 整场重载(`stall detected`/auto-retry) | 0 | **0** |
| `discarded media`(大段白读) | 3 次(4.1 / 26.1 / 12.6MB) | **0 次** |
| 换档后旧档 drain 让位耗时 | 16.9s、23.3s | **6 次全部 1.3~5.3s** |
| buffer-critical 降档 | 4 次 | 2 次(21:04:12 runway=561ms、21:06:31 runway=2989ms,均真饿) |
| 可见卡顿 | 20:33 起卡死到日志结束 | 2 次:9.0s(降档瞬间)、2.4s |

`drain preempt on switch decision (P11-386)` 紧跟换档决定(21:06:31.812 触发 → .817 让位),
之后 1080p→1440p→2160p 再爬升三次,均无重载、无白读。

**P11-385 在本场是空转(0 次真按住)**:10 条 held 的 `elapsed` 全部 0.7~2.2s,低于 ETA 腿的 5s
门槛 —— 即原判据也不会开枪。据此把 held 日志条件收紧为「ETA 腿本来会开枪却被按住」才打印
(行为不变),避免以后把空转误读成生效。本场 4K 的 itag401 只有 12.97Mbps,没复现 20:33 那种
「33.6MB 大段 5s 只读 0.75MB」的误判场景。

**仍未解决**:fetcher 滑行到 read-ahead 地板(§85.4)—— 本场依旧可见锯齿
`21:08:19 缓冲 48.7s → 21:09:03 缓冲 9.9s`(44s 无请求),这是 4K 反复贴近饥饿线的根因之一。

## §86 P11-387(2026-12-26):滑行锯齿的机制 —— 10s 的 `MinBufferMs` 同时是「停拉线」

§85.4 留下的「缓冲 45s→10s 锯齿」终于定位到根:不是 SABR 侧在限流,是 **media3 LoadControl 的续拉边界**。

### §86.1 机制

media3 `DefaultLoadControl.shouldContinueLoading` 的判据是
`bufferedDurationUs < MinBufferMs`,**`MaxBufferMs` 只在 `playbackSpeed != 1` 时参与**。
而 `createTvPlaybackLoadControl(maxBufferMs)` 里 `MinBufferMs` 被 alpha.58 的 paced 实验固定成 **10s**
(`TvPlaybackLoadControl.kt` 的 `MinBufferMs = 10_000`),`maxBufferMs` 是设置项
[PlaybackBufferMax](默认 50s)⇒ **设置里的 50s 在常速播放时根本不参与停拉判断**。

`SabrReadAheadLoadControl` 原本只想把这道线「按往返抬高」到 `往返×1.5+3s`(实测 10~13s),
所以整条链路实际是:

```
一笔 SABR 响应顺推 3~5 段(4K 20~58MB,落地 5~23s)
  ⇒ 缓冲一次冲到 30~48s
  ⇒ shouldContinueLoading=false,loader 停拉(空转 20~44s)
  ⇒ 缓冲掉到 10~13s 才续拉,这时只剩 10s 余量
  ⇒ 新一笔 4K 响应要 5~23s ⇒ 来不及 ⇒ 强制降档 / stall
```

日志实证(r2468,21:08:19 → 21:09:03):缓冲 48.7s → 9.9s,其间 44s 无任何请求;
`bw gap counted: raw=24887ms ... coast=23909ms` 记的就是这段主动空转。

### §86.2 数据(389 份日志 / 22479 次 `fetch rn=`,`scripts` 侧脚本 `tmp/verify_bufahead.py`)

按**请求发出时**的 `bufAheadMs` 分桶,看其后 25s 内是否出现
`forced downgrade trigger` / `stall detected` / `buffer-critical downgrade`:

| 请求时缓冲 | 请求数 | 25s 内出饥饿 | 占比 |
|---|---|---|---|
| 0~5s | 2806 | 668 | 23.8% |
| 5~10s | 2008 | 401 | 20.0% |
| 10~15s | 2177 | 211 | 9.7% |
| 15~20s | 3929 | 239 | 6.1% |
| 20~25s | 1723 | 74 | 4.3% |
| **25~30s** | 4167 | 46 | **1.1%** |
| 30~40s | 3481 | 42 | 1.2% |
| 40s+ | 2188 | 9 | 0.4% |

出事的请求 `bufAhead` 中位数 **7.2s**(n=1690),没出事的 **23.1s**(n=20789)。
高档(声明码率 ≥8Mbps)单独看趋势相同:0~5s 25.6% → 25~30s 1.3% → 40s+ 0%。

### §86.3 改动

`SabrAbrMemory.readAheadMinBufferUs`:

```
neededMs = clamp(往返×1.5 + 3s, READ_AHEAD_MIN_FLOOR_MS=25s, READ_AHEAD_MAX_BUFFER_MS=30s)
```

- 地板 25s(拐点),上限 25s→30s(慢往返 ≥18s 才用得上);
- 这个返回值同时是「停拉线」和「续拉线」,所以缓冲会稳定在 25~30s 而不是锯齿到 10s;
- 缓冲在掉的 P11-302 分支保留(直接取上限 30s);
- 只对 `activeRequest.isYoutube` 生效(`SabrReadAheadLoadControl` 的 provider 由播放器侧按源判断),
  B 站/直播/TVBox/离线不受影响。

### §86.4 风险与边界

- **内存**:4K 30s × 24.5Mbps ≈ 92MB 样本缓冲,仍在用户可设 50s(≈150MB)的包线内;TV 侧
  ≥1440p 仍有 `heavyTierBufferedCapUs`=20s 先挡(上限检查在续拉检查之前),行为不变。
- **60s 服务窗口**:请求上报的 `bufferedRanges` 由 P11-111 截断到请求段,与本地缓冲深度无关
  —— 这是当时 60s 撞墙的真因,已闭环。
- **升档更积极**:ABR 的升档水位地板是 15s,缓冲稳定在 25s 后该闸更容易满足;升档本身仍受
  est/sus/稳定闸约束,需真机观察是否出现「降档后马上爬回」的抖动加剧。
- **`PlaybackBufferMax` 设置仍然不是停拉线**:本次只把地板抬到 25s,用户设 50s 依旧只影响变速场景。
  要让该设置真正生效需另议(4K 50s≈150MB 与 §86.2 的「25s 以上无收益」冲突)。
- 验收看 `YtSabrReadAhead: read-ahead threshold = 25~30s (..., P11-387)` 与
  `bw gap counted ... coast=` 是否消失/大幅缩短;以及 `forced downgrade trigger` 频次。

## §87 P11-388(2026-12-26):坏会话靠「连续零字节」判死 —— 移动端把 P11-301 的通道接上

### §87.1 现场(r2470,`logs_live_20261226_215126.log`,21:45~21:51,视频 `p7TsTRaG-Ss`)

用户口径:「自动 1080,手切 1440 重载」。日志拆开是两件事:

```
21:50:13.325  点清晰度: 点=308 '1440p' 现播档=299        ← 手动选档
21:50:13.325  loadRequest quality=308 startPos=258600     ← 整场重建(设计:单轨锁档)
21:50:19.311  SabrSession ... selected=itag308(1440p) videoTracks=1(all=25)
21:50:32.567  playerState=3(READY) pos=254746 fmt=308      ← 段边界锚 254.7s(比点击位早 3.9s)
---- 播放 40 秒后 ----
21:50:59  itag=140 seg=30  zero-reply 0B → evict sid=C1jY...
21:51:07  itag=140 seg=30  zero-reply 0B → evict sid=C1jY...   ← 同一段原地重试
21:51:14  itag=308 seg=55  zero-reply 0B → evict sid=C1jY...
21:51:16  stall detected, auto-retry #1 @pos=289506 → 整场重载
```

- **手切重载本身符合设计**(手动选档=单轨精确锁档,必须重建 MediaSource),续播点=点击时的播放头;
- **真正的问题**是同一个 sid 连续 3 笔零字节(8s 读超时、0 媒体字节,期间视频 seg=54 还正常到了
  11MB ⇒ 不是断网,是该段被拒供),`evict` 之后仍是同一 sid 原地重试,没有任何升级,
  一直撞到缓冲漏光、看门狗整场重载。

### §87.2 两个结构性缺口

1. **`isSessionDegraded` 移动端从未接线**:P11-301 的会话判死通道只有 TV `PlayerScreen` 在轮询,
   `MobilePlayerScreen` 里一处都没有 —— 手机上坏会话永远等不到重建,只能等 8s stall 看门狗。
2. **判据门槛太严**:原判据要求「缓冲见底 ≤1s + 零交付超时 ≥2」,而这次三笔零字节时缓冲还有 15s,
   走不到那条分支。`zeroReplyCount` 只计数、`getZeroReplyCount()` 没有调用方(死代码)。

### §87.3 校核(389 份日志 / 433 次连续零字节串)

串 = 同一会话内相邻零字节间隔 ≤20s。看「串结束后 30s 内同会话是否拿到真实媒体」:

| 串长 | 次数 | 同会话原地恢复 | 重载/卡顿 | 日志内无结果 |
|---|---|---|---|---|
| 1 | 251 | 149 (59%) | 32 | 70 |
| 2 | 60 | 25 (42%) | 15 | 20 |
| 3 | 13 | 6 (46%) | 2 | 5 |
| ≥4 | 109 | **4 (4%)** | 5 | 100 |

另有 11-13 / 12-13 多份日志里**同一会话连撞 56~94 次、跨 8~15 分钟**(如
`XqoP9yIz5gPDDYy3IuLVPQ` 72 次 / 700s、`rg_o08TDOYuS-pCJvylpyA` 94 次 / 895s),全程没有升级。
反向证据:**零字节后换了新 sid 的 207 次里,175 次(85%)在 20s 内拿到真实媒体**。

### §87.4 改动

- `SabrMediaFetcher`:新增 `consecutiveZeroReplies`(拿到媒体即清零),`isSessionDegraded` 里加
  **快路径**:连续 ≥ [`SessionHealthMinConsecutiveZeroReplies`=3] 笔零字节 ⇒ 判会话坏(不看缓冲)。
  取 3 的代价是 13 次里约 6 次本可原地恢复(8s/笔),换来把长达 8~15 分钟的死循环截断在 ~24s;
  冷却 / link-bad / 重建后校验等护栏不变,不会变成重载风暴。
- `MobilePlayerScreen`:在进度轮询里补上 `bandwidthMeter.isSessionDegraded(...)` 消费
  (与 TV 同款动作:markSessionRebuild + autoResumePositionMs + retryKey++)。
- 顺手修日志:入口那行 `loadRequest ... startPos=` 打的是 `request.startPositionMs`(**请求字段**),
  不是生效续播点 —— r2470 里它打 258600 而实际续播 289506,复盘时极易误读成「回退 31 秒」。
  新增一行 `续播点: request=… → effective=… src=autoResume|pendingSeek|savedOrRequest`。

### §87.5 未做 / 待观察

- 手切重载后仍复用同一 sid(`registerByVideoId` 两次都是 `C1jY...`)。是否该在手切时铸新会话,
  取决于服务端窗口语义,本次不动,留证据:若再出现「手切后同一段被拒供」,优先查这条。
- 验收:`zero-reply ... [连续 3 笔,P11-388 判坏会话]` + `session degraded criteria(P11-388 ...)` +
  `session degraded → rebuild(P11-388)` 三行应连成一条链,且不再出现同会话连撞 ≥4 次。

## §88 P11-389(2026-12-26):手动切清晰度会回退几秒 —— `forceStartPosition` 移动端从未生效

### §88.1 现场(r2471,`logs_live_20261226_233500.log`,23:15~23:35,视频 `JlNNd_h1TDY`)

```
23:18:59.813  点清晰度: 点=298 '720p' 现播档=134
23:18:59.814  loadRequest ... quality=298 startPos=1237306      ← 请求带的是当前播放头
23:19:10.381  续播点: request=1237306 → effective=1230118 src=savedOrRequest   ← 倒退 7.2s
```

生效续播点被 `resolvedStartPositionMs`(saved progress)覆盖。同一份日志里 23:27:19 那次
`request=1349000 → effective=1349951`(saved 反而略新)、23:24:19 `request=1230000 → 1230118`,
都是同一口径:**请求里的播放头永远打不过 saved progress**。

### §88.2 为什么 TV 没这个问题

TV `PlayerScreen` 的续播点判据是
`preferredQualityId != null || forceStartPosition -> request.startPositionMs`,
即「显式锁档 / 显式指定位置」优先于 saved progress。移动端 `loadRequest` 的 `when` 里
只有 `pendingSABRSeek` 与 `autoResume` 两路,`forceStartPosition` 这个字段
**在移动端只被写、从未被读**(死字段)。

### §88.3 改动

- 移动端续播点判据补一路:`request.forceStartPosition -> request.startPositionMs`(在 saved 之前)。
  `forceStartPosition=false`(浏览页直接点开)仍走 saved progress。
- 三处点击补 `forceStartPosition = true`:切清晰度、切回自动、切音轨 —— 它们都带当前播放头,
  语义就是「以这个位置为准」;选集切换本来就带 `startPositionMs=0L + forceStartPosition=true`
  (意图=从头播),补上读取后才真正生效。
- 日志 `续播点: request=… → effective=… src=forceStart|autoResume|pendingSeek|savedOrRequest`
  可直接核对走了哪一路。

### §88.4 同场其余观察

- P11-387 生效:`read-ahead threshold = 25s (... 地板 25s / 上限 30s)` 全程可见。
- P11-388 生效两次:23:16:34(`P11-308 buffer-end buf=645ms timeouts=2`)、23:26:29
  (`buf=758ms timeouts=3`)→ `session degraded → rebuild`,续播点分别是 1127611 /
  1349961(`src=autoResume`),位置正确。
- 23:26:30~35 出现 `zero-reply ... SSLHandshakeException / ProtocolException`,标注
  `[连续 3 笔,P11-388 判坏会话]`、`[连续 4 笔,...]` —— 那段是链路/TLS 真坏,不是会话问题;
  重建后 23:27:19 才发出新请求(45s),时间花在 resolve(坏网下 `/player` 反复失败)。

## §89 P11-390(2026-12-27):早停把「播放器取走过」当成「本笔已读全」—— 半截段 → no seg → 卡顿重载

### §89.1 现场(r2471,`logs_live_20261227_102121.log`,10:13~10:21,视频 `JlNNd_h1TDY`)

```
10:13:44  续播点: request=1784000 → effective=1784777 src=savedOrRequest     ← 续播正常
10:14:10  BUFFERING pos=1797135 fmt=303(1080p)
10:14:12  forced downgrade trigger(1080p→720p,runway=89ms)+ P11-386 让位
10:14:15  fetch rn=8  itag=302 seg=339 REAL 940592B   ← 720p 同段落完整到手
10:14:18  fetch rn=9  itag=302 seg=339 REAL 524603B  ← 同一段又被请求,声明 940209B,只读 524603B
                                                     ← 早停理由却是「请求段本身已到手」
10:14:18  cleanup dropped formats=[303]
10:14:18  getNextSegment: no seg 339 itag 302 after attempt 1 (retry) [cached=[] buffered=[339]]
10:14:19  stall detected, auto-retry #1 @pos=1797139ms buffered=76% → 整场重载(续播点正确)
```

### §89.2 机制

`streamNeedSatisfied` / `streamRequestedSatisfied` 判「请求段到手」用的是

```
have(seq) = downloadedSegments.containsKey(seq) || bufferedSegments.containsKey(seq)
```

`bufferedSegments` 是 **`getSegment()` 在播放器取走某段时**写下的跨响应记号(存空 data 的段,
供 `buildBufferedRanges` 锚定已缓冲范围)。P11-315 加它是为了兜住「早交付后 loader 已把段取走、
`downloadedSegments` 里没有了」的情况 —— 那个场景**本笔响应确实读全了**。

但对**另一次响应**里重新请求同一段(切档后新 chunk 会重请求同一位置),它就成了假证据:
本笔只读到 524603B / 940209B 就被判「已到手」早停 → 段没读全、不入 `downloadedSegments`
→ `getNextSegment` 拿不到 → `no seg` 重试 → 缓冲见底 → stall 整场重载。

全量特征统计(389 份日志):`no seg … after attempt 1 (retry) [cached=…]` 共 162 次,
其中 **`cached=[] buffered=[非空]` 135 次(83%)** 就是本 bug 的形状。

### §89.3 改动

- `ResponseParseState` 增加 `completedSeqs`(打包 itag|seq),在 `PART_MEDIA_END` **通过长度校验后**
  记账 —— 即「本笔响应真的读全了这一段」。
- 判据改为:
  - 请求段:`state.completed(itag, seq) || downloadedSegments.containsKey(seq)`
    (不再看 `bufferedSegments`;P11-315 的场景由 `state.completed` 覆盖,语义更准);
  - 后继段:`请求段判据 || bufferedSegments.containsKey(seq)` —— 后继段若玩家已持有,确实不必再等。
- `fetchStreamData` 多传一个 `state` 参数(它是响应作用域对象,本来就与这次读循环同生共死)。

**预期**:同段重复请求时会把响应读完并入库,不再出现 `cached=[] buffered=[339]` 的 `no seg` 重试;
代价是这类响应读得更全(多读几十~几百 KB),换来不卡顿。

## §90 P11-391(2026-12-27):识别 Google「sorry」风控页,别再让用户干等

### §90.1 现场(r2473,`logs_live_20261227_225641.log`,22:55:49~22:56:41)

用户口径:「YouTube 热门一直加载不出来」。日志里没有任何 App 侧报错,只有这一段:

```
22:56:26  http 302 GET www.youtube.com/sw.js_data
22:56:27  http 302 GET www.google.com/sorry/index          ← Google「异常流量」验证页
… 同样一组再来 6 次(sw.js_data 共 14 次)…
22:56:39  http failed www.youtube.com/sw.js_data: InterruptedIOException: timeout
22:56:39  YtBotGuard: session data fetch failed (sw.js_data + browser) → synthetic visitorData
```

横向对照(近 8 份日志):

| 日志 | `google.com/sorry` | InnerTube POST |
|---|---|---|
| 12-27 22:56 | **7** | **0** |
| 12-27 10:21 | 0 | 33 |
| 12-26 23:35 | 0 | 85 |
| 12-26 18:57 | 0 | 289 |

同一时段 `feeds/videos.xml` 5 次全部 200、WebDAV 正常 ⇒ **代理和网络没坏**,是 Google 对这个
出口 IP(此前 SABR 日志 `ip=107.148.76.33`)单独风控:sw.js_data / InnerTube 被 302 到验证页,
botguard 拿不到会话数据,只能退到合成 visitorData;这一分钟里连一个 `/browse` 都没发出去。

### §90.2 登录不改变这件事

用户追问「现在不是有登录信息吗」。事实:①**sorry 是 IP 级判定**,`sw.js_data` 本身是匿名请求
(只带 `PREF=tz=`),登录与否都会被跳验证页;②登录后 InnerTube 请求带 `Authorization`,成功率确实
更高 —— 所以**不能**「一检测到风控就直接短路、连试都不试」。改动据此定:只做「识别 + 说明原因 +
跳过纯浪费的重试」,不拦真实请求。

### §90.3 改动

- 新增 `core/youtube/YoutubeBotBlock`:`isSorryResponse(finalUrl, code)`(最终 URL 含 `/sorry/`,
  或 429)+ `note()`(首次/过期才打一行 `YtBotBlock: blocked by google sorry page … 换节点`)
  + `isBlocked()`(10 分钟 TTL)+ `clear()`。
- `InnerTubeClient`:
  - `postJson` 的 OkHttp 分支:命中 sorry ⇒ 记账并抛
    `InnerTube /xxx: blocked by google sorry page (exit ip flagged)`;成功响应 ⇒ `clear()`,
    避免 TTL 内把普通失败也说成风控;
  - `fetchRealSessionData`(sw.js_data)与 `/att/get` 挑战响应同样识别;
  - `ensureRealSessionData`:10 分钟内已判风控就不再重试 sw.js_data(真机那 15 秒全耗在这里),
    直接走浏览器 visitor / 合成 visitorData。
- UI:移动端首页与 TV 首页的 YouTube 区块在**真的失败/为空**时,若 `isBlocked()` 就显示
  `youtube_blocked_by_google`(6 个 locale 均已加):「YouTube 要求验证此网络(出口 IP 被风控),
  请更换节点或网络后重试」。

**刻意没做**:不在区块加载入口直接返回失败 —— 该区块走频道 RSS(风控期间实测仍 200),
「先试再说」永远比「直接报错」划算;提示只在结果为空/异常时替换文案。

### §90.4 补充:会话数据拉取失败也要冷却

`realSessionData` 只在**成功**时赋值,失败后每个 InnerTube 调用都会再走一遍 `sw.js_data` ——
真机那 14 次正是「5 个频道各自 `/browse`」串出来的,每次都等读超时(8~15s),首页「热门」因此长时间转圈。
故在 `ensureRealSessionData` 里加 60s 失败冷却(`sessionFetchFailAtMs`):冷却期内直接用
浏览器 visitor / 合成 visitorData,成功后清零。与「sorry 检测」互补 —— sorry 是 IP 级确定证据,
冷却兜的是没有 sorry 响应、只有超时的普通失败。

### §90.5 GAPIS 兜底(本机实测 + 已实施)

`sorry` 打在 `www.youtube.com` 这个前端上,所以试另一台前端:`www.googleapis.com/youtubei`
(visionOS `/player` 已在用,P11-342)。本机(出口未被打标的网络)实测**两边返回完全一致的内容**:

| 端点 | www.youtube.com | www.googleapis.com/youtubei |
|---|---|---|
| `/browse`(topic 热门 游戏) | HTTP 200,403 499B,**51 个 gridVideoRenderer** | HTTP 200,402 446B,**51 个 gridVideoRenderer**,标题一致 |
| `/search`(query=lofi) | HTTP 200,1 039 935B,28 条 | HTTP 200,483 881B,20 条,无 backgroundPromoRenderer |

即 GAPIS 是**结构等价**的备用前端,不是占位响应。实施:

- `postJson`:命中 sorry 且 `endpoint ∈ {/browse, /search}` 且当前不是 GAPIS ⇒ 自动改打 GAPIS
  重发一次(只重发一次,不再递归);`/player` 不接管(它有自己的 visionOS 重载链)。
- 兜底成功后 `YoutubeBotBlock.noteGapisFallbackOk()` ⇒ 之后 10 分钟内 feed 请求**直接**走 GAPIS,
  不再先吃一次 sorry 302。
- 仍待真机确认:在**被打标的出口**上 GAPIS 是否同样被 302。若同样被拦,那说明风控是按 IP 整体
  判定,代码侧到头了,只能换出口。

## §91 P11-392(2026-12-28):「起播豁免」不该发给中途重载 —— 0.3s 缓冲升 1080p → 立即降回 → 重载

### §91.1 现场(r2476,`logs_live_20261228_000029.log`,视频 `5DIwZSj5a9E`)

```
23:57:15  READY pos=907.8s(首次起播,720p)
23:57:19  routeSeek target=76801            ← 用户主动拖回 76.8s
23:57:19  buffered-range collapse artifact ignored (7s→0s, seek)
23:57:22  upshift (cold-start ladder, reseed skipped): itag303(1080p)   ← 缓冲只有 0.3s
23:57:28  switch source cleared 303;buffer-critical downgrade bufS=0s → 720p
          + drain preempt on switch decision 302→303(在途 1MB 作废)
23:57:34  stall detected, auto-retry #1 @pos=76801 → 整场重载
---- 重载后同一形状再来一遍 ----
23:57:52  READY pos=76.8s(480p, buf 4.8s)
23:57:52  upshift (cold-start ladder): itag302(720p)
23:57:56  BUFFERING;23:57:59 buffer-critical downgrade → 480p
```

### §91.2 机制

`startupClimb` 的判据是「**本 ABR 实例**创建 < 30s 且目标 ≤1080p」——豁免 15s 缓冲地板。
实例创建时间在**中途重载**时同样会重置(seek 后 stall、手动换档、会话重建都走 `loadRequest`),
于是「播到一半重载」被当成「刚起播」,在 0.3~4.8s 缓冲上就往上爬一档:

- 升上去立刻 `bufS=0` ⇒ buffer-critical 降回;
- 降档会触发 P11-386 取消在途数据(1MB 白读),换档又要重拉新段;
- 第一次直接演变成 8s stall 看门狗整场重载(20s 中断)。

### §91.3 改动

`startupClimb` 额外要求**播放头在开头**:`playbackPositionUs < STARTUP_CLIMB_MAX_POSITION_MS(30s)`。
中途重载的播放头必然已过开头 ⇒ 走正常 15s 缓冲地板;缓冲填够自然放行(不是永久封锁)。
真起播(0~30s)行为不变。

### §91.4 历史校核(`Y:\download\bilitv\logs`,526 次 `cold-start ladder` 升档)

| 升档时 | 次数 | 其中 20s 内降档 |
|---|---|---|
| 播放头 >30s(**被本改动拦住**) | 80 | 14(17.5%) |
| 播放头 ≤30s(真起播,不受影响) | 109 | 4(3.7%) |
| 缓冲 <15s | 56 | 26(46%) |

即被拦住的 80 次里约 1/6 是「升上去马上被降回来」的纯抖动;其余 66 次只是把升档推迟到
缓冲填到 15s(配合 P11-387 的 25s 续拉地板,通常几秒内到),不损失档位。
