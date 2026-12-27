@file:OptIn(UnstableApi::class)

package com.kirin.mt.core.youtube.sabr.media

import android.os.SystemClock
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.TrackGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.source.chunk.Chunk
import androidx.media3.exoplayer.source.chunk.MediaChunk
import androidx.media3.exoplayer.source.chunk.MediaChunkIterator
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.upstream.BandwidthMeter
import com.google.common.collect.ImmutableList

/**
 * alpha.9Y(分辨率优先选档,根治「1080p 不再升」):media3 `AdaptiveTrackSelection` 按 **bitrate 降序**
 * 排序 + `determineIdealSelectedIndex` 返回第一个 `bitrate <= effectiveBitrate` 的轨(bitrate 兼当
 * 「画质顺序」和「带宽门槛」)。但 YouTube 声明的 bitrate 与分辨率错位(如 itag308 1440p 声明 13.9M <
 * itag303 1080p 声明 14.4M),media3 以为 1080p 是更高级的档 → 带宽充足也停在 1080p 不升 1440p。
 *
 * 本类让 **height 当画质顺序**、bitrate 只当带宽门槛:带宽够就选声明码率可负担的**最高分辨率**档,
 * 不被 bitrate/height 错位卡住。手动选档菜单本来就按 height 排(见 YoutubePlaybackResolver),这里把
 * Auto 选档策略对齐它。
 *
 * media3 1.10.0 `AdaptiveTrackSelection.determineIdealSelectedIndex`/`getAllocatedBandwidth`/`selectedIndex`
 * 全是 private 不可复用,但 `updateSelectedTrack`(public)与 `getSelectedIndex()`(public)可 override:
 * 子类自算 effective、按 height 选档、自维护索引字段并 override `getSelectedIndex()` 写回。
 *
 * 2026-08-30(修「没降档→缓冲漏光→看门狗整段重载」,20:17-20:19 4K 真机案例):两条新增
 * ①**水位急救降档**——降档原唯一触发条件 est < 声明码率,est 是 20s 突发混合均值,重填期 60-70M 突发
 *   样本滞留窗口,供给不足时 est 迟迟跌不过当前档码率(实际吞吐 27M vs 4K 声明 26.6M 贴地滑行),缓冲
 *   36s→4s 全程不降档。缓冲水位是比 est 更硬的供给证据:<8s 且仍在下漏 → 无视 est 直接降一档。
 * ②**升档重锚**——升入新档瞬间把活跃 est 窗口重锚到新档声明码率(SabrMediaFetcher.reseedActiveWindow),
 *   旧档/重填期的突发高估样本从新档码率起步平滑失效,新档扛不住时 est 快速下探、降档不再迟钝。
 *
 * 2026-08-30(修「Auto 卡 1080p 不升 1440p,手动切正常」,20:45-20:52 4K 源真机案例):升档乘数
 * ×1.25 → ×1.1。门①原防「突发样本撑高 est → 升完必卡」,重锚机制落地后该风险已结构性消除(升完
 * est=声明码率起步,扛不住立刻塌+水位急救兜底);且高码率视频声明值本就虚高(1080p 声明 22M、1440p
 * 41.6M、4K 110M),×1.25 把门槛抬到 52M+ 而活跃 est 滑动均值天花板 ~40M,升档永远批不下来。
 *
 * 2026-08-30(实测码率校准门槛,×1.1 仍卡 720→1080 临界 5-8% 后的根治):连续两轮调乘数都是治标——
 * 声明码率虚高 ~2×(302 声明 11.25M 实测 6.3M)+ est 滑动均值被 gap 样本压低(管道 30-57M 读 18-24M),
 * 双失真下任何乘数都贴脸。全部候选门槛改为 required = declared × calib(当前档实测消耗/声明,clamp
 * [0.35,1],未实测退 1.0=声明行为);乘数取消 ×1.0。降档判据从而落到真实消耗(est 起伏 18-24M 不再
 * 误降),升档候选按同内容系数外推真实需求;升档重锚基准同步改为校准值(锚声明会造成声明虚高源的
 * 连环误升)。已对 20:45-52 与 21:03-05 两份日志做决策级复盘通过(docs §13)。
 *
 * 2026-08-30(修「Auto 升 1440p 后 1s 打回 → 3min 冷却锁死在 1080p」,21:27 真机)两处:
 * ①校准系数死锁修复——media3 Merging/TrackGroup 层给 Format.id 加序号前缀(实证 id="0:302"),
 *   toIntOrNull 解析失败 → calib 恒 1.0,实测门槛整场未生效。改取最后一个冒号后段解析。
 * ②升档后 10s 禁止 est 回降——重锚把 est 精确锚在新档门槛,起步期 0 供给 gap 样本立刻打回旧档,
 *   再被 3min 冷却锁死(真饿由水位急救兜底,不经此禁令)。
 *
 * 2026-08-30(声明码率口径修正:peak → averageBitrate,23:00 4K 失败真机复盘):ABR 一直拿
 * /player 的 `bitrate` 当"声明码率",但该字段是 **VBR 峰值**(比真实平均高 ~60-75%);真实平均是
 * `averageBitrate`(≈ contentLength/duration)。本视频 itag315 声明 32.3M(peak)而实测消耗 ~23.4M,
 * 两轮失败都源于在失真口径上叠校准:calib 从低档 peak 比外推高档(0.779),顶档 0.6 gate(0.6×32.3M=
 * 19.4M)在 sus 28-34M 时放行 4K——网络先真给 60s 高吞吐再塌,门槛全部"合法通过"。已由
 * YoutubePlaybackResolver 全链路把 declared 换成 averageBitrate(WEB 原生字段 / NewPipe 自算,
 * 见 buildSabrTrack)。口径修正后本类同步简化(用户决策):
 * ①**calib 机制整体取消**——declared=真实平均后 required=f.bitrate 即实需,采样折算(含成熟度地板
 *   0.65/0.5/0.35)失去意义,删除;成熟期 calib 本就收敛 ≈1,取消等价,只去掉未熟期折算噪声。
 * ②**顶档门槛保留、基准重标 ×1.1**——旧 0.6 是对 peak 虚高的修正(0.6×peak≈1.2×real);declared
 *   已是真平均后,门槛直接 sustained ≥ declared×1.1(1.1=60s 持续均值余量,防 VBR 尖峰打穿)。
 *   本视频:315 声明 32.3M→~23M,顶档门槛 19.4M→~25.3M,夜间塌方段(sus 8M)永不批准。
 * 其余机制(升档重锚、水位急救、升档冷却、10s 禁回降、逐步候选升降)语义不变,锚点改裸声明。
 *
 * **P11-200(2026-10-05,上面的「①calib 整体取消」被部分推翻)**:那次取消的前提是
 * 「declared = averageBitrate = 真平均」,而 declared 只在 `stream.itagItem != null` 时才由
 * contentLength/approxDurationMs 算出 —— **itagItem 缺失时回落 `bitrate`(VBR 峰值)**,
 * [YoutubePlaybackResolver.newPipeVideoRaw] 的 P11-153 警告即此。真机 `logs_live_20261005_213214.log`
 * 那个视频 **19 个 itag 全部命中回落** ⇒ 整条梯子的「实需」都是峰值(720p VP9 声明 8.24M,实测交付
 * 只有 2.7M)⇒ 买得起的档被判成买不起、suppress 闸的 `meas ≥ declared` 腿结构性恒 false。
 * 补法不是恢复旧的采样折算系数,而是**直接取 app 自己的实测交付码率**(`getMeasuredBitrateBps`):
 * 见 [tierNeedBps]。口径:只降权不抬权、不叠余量、证据不足退回声明值。详见 docs §39.10/§39.11。
 *
 * 2026-08-30(顶档定向冷却,修「4K 边缘档反复横跳」,23:28-23:31 真机):供给(27-42M)贴着 4K
 * 真实消耗(~30M)与声明门槛(32.3M+顶档×1.1=35.5M)边缘,重填期突发 est/sus 过门槛升 4K →
 * 边播边吸 pacing 供给 ~30M → buffer 漏到 5-6s → 水位急救级联(315→308→299)→ 低档重填 →
 * 又过门槛升 4K:3.5 分钟两轮循环,每次级联切档都卡一次。修法:水位急救从**顶档**(height≥2160)
 * 降下时,仅把该顶档 excludeTrack 3 分钟——期间 1440p/1080p 升降完全照常(与已取消的「全档 3min
 * 冷却」不同,那锁死全部升降、用户被困低档;本冷却只锁顶档,不再横跳,网络真正好转由冷却自然到期
 * 或手动切档兜底)。非顶档的水位降档不加冷却(降的是可持续档,回弹无碍)。
 *
 * 2026-08-31(降档滞回余量 ×0.85,修「1440p↔1080p 临界来回切」,00:01-00:04 真机):declared=真平均后,
 * est 巡航值正好骑在相邻档门槛上下(本视频 1440p 声明 16.76M,est 15.8-18M)——旧判据 `required > est`
 * 一穿线即降(est 15.8M vs 门槛 16.76M,差 6% 就切),缓冲 ≥30s 升档冷却随即放行,est 又过线再升,
 * 每次切换拉 init 段=一次卡顿,3 分钟切了三轮。修法:**当前档(i==selected)降档判据放宽到
 * required×0.85**(15% 死区:est 15.8M > 14.25M 稳守 1440p),升档候选门槛不变(est ≥ 全额 required
 * + sustained gate)→ 双阈值滞回带。真饿(est < required×0.85)照样降,水位急救(<8s)是最后兜底
 * ——临界抖动归滞回,真饿归水位,分工不变。降档候选档(切出去的穿透验证)保持全额 required 不放宽。
 *
 * 2026-08-31(冷启动防直跳顶档 + stall 重载记忆,修「起播 4K→重载 死循环」,20:04 真机复盘):真机
 * 起播剧本:720p 首帧后 34ms 松开起始高度 cap → ABR 首评,活跃 est 已被 2 个 720p 段爆发样本撑到
 * 33-58M,sustained 因证据 <15s 返回 -1 且**被 getSustainedBitrateEstimate 回退成同一个爆发 est**
 * → 顶档门槛(26.9M×1.1)「合法通过」→ 720p 一步直跳 2160p + reseed 锚死 → 切轨发生在 pos=0 首帧前
 * → loader 停发 chunk 永不 READY → 看门狗整链路重载 → counter reset 后同样误判再来 → ~16s 无限循环。
 * 两处根治(①为 20:28 真机首验后的修订版):
 * ①**顶档需持续带宽原值证据 + 全档逐级爬**——sustained 改用原值(getSustainedBitrateEstimateRaw,
 *   -1=无证据**不回退**),顶档 ×1.1 闸读它,-1 恒小于门槛 → 冷启动 4K 自动被挡,不需要「无证据一律
 *   禁升」(首版曾那样做,20:28 真机:非顶档梯子也被冻,首灌窗口 ~11s 错过后满缓冲期零评估,首次升档
 *   拖到 53s、1440p 拖到 115s,用户报「升档要一分钟」)。非顶档冷启动照常爬:活跃 est 门 +
 *   **逐级爬**(只升下一个更高分辨率档,同 height 多 codec 变体不受限),爆发 est 误判的最坏后果
 *   从「直跳 4K」降为「多升一档」,真扛不住由滞回/水位急救接管。冷启动升档**跳过重锚**(锚点会把 est
 *   压在新档声明值拖死下一步爬升);证据成熟后的稳态升档保持重锚语义。降档仍放开全部低档一步落位
 *   (2026-08-27 既有语义,真饿要快)。
 * ③**冷启动锁档 10s**(20:45 真机续播死循环后补)——selection 实例创建(≈cap 释放重建、样本队列
 *   整丢)后 10s 内禁升档:重建窗口内连升两档会把新档 init/段请求挤进重灌期,视频轨永不激活 →
 *   看门狗重载死循环(死亡窗口 8.8s)。期满梯子自由爬,档内 ABR 切换不丢队列、无缝。
 * ②**顶档起播 stall 冷却(跨重载记忆)**——起播期(pos<30s)stall 重载由播放器侧记入
 *   [SabrAbrMemory],重载后新建的 selection 实例在冷却期(3min)内跳过顶档(≥2160)候选;
 *   打破「重载 → 全新状态 → 同样误判 → 再重载」的无记忆循环。低档升降/手动选档不受影响。
 *
 * 2026-08-31(23:25 真机「4K 回准入 → 漏 49s → 水位急救差 0.6s 输给在途 → 看门狗重载」复盘,三修):
 *   剧本:起播 stall 冷却 23:23:57 到期,**2s 内**凭 1440p 期的突发 sus(30670≥26.6M×1.1)回 4K →
 *   4K pacing 有效供给仅 ~16M(活跃 est 却读 30-36M:只计传输窗口;串行 fetcher 排队间隔被旧 10s
 *   滑行余量扣成 coast)→ 缓冲 26.3s→7.0s 漏 49s 全程无降档证据 → 7.0s 水位急救动手时 rn=37 已在途
 *   载 4K 段(39MB/7.6s),7.0<7.6 缓冲见底 → 看门狗重载;重载后 180s 冷却把 4K 挡住,一切正常
 *   ——即用户所见「后面降档正常」。修法三件(详见各处注释):
 *   A(SabrMediaFetcher)——顶档在位时 sustained 分母的滑行余量 10s→20s:4K 失败证据进 sus,
 *     防冷却到期后被同一批低档突发样本「合法」重准入;est 口径不动(防千兆满缓冲滑行误伤)。
 *   B1(**已于 P11-239 撤回**)—— 顶档水位急救阈值曾 8s→20s(提前一个完整 chunk 循环:评估盲窗
 *     ~14s + staged 积压排空 ~8s + 替换段传输 ~4s);实测该线与 P11-197 的补货线(11~17s)相撞,
 *     顶档每个补货周期都被判一次饿 ⇒ 2026-10-10 起**顶档与所有档共用 8s**,当年的「来不及」由
 *     P11-188/200/203 修掉(见 updateSelectedTrack 的 P11-239 注释与 docs §43.7/§43.8)。
 *   B2(DefaultSabrChunkSource)——getNextChunk 的 holder/selectFormat 改到 updateSelectedTrack
 *     **之后**重读(对齐上游 media3 DashChunkSource):原顺序用切换前 selectedIndex 取 holder,
 *     切档决策对同一次调用 staged 的段无效,每次切档白吃一个循环生效延迟。
 *
 * 2026-09-01(VP9 粘性梯子,修「升档跨 codec 换解码器撞 codec 强制回收」):00:31 真机——梯子 720p
 *   avc(298)→1080p avc(299,旧规则保高码率变体)→1440p 只有 VP9(308)→ **avc→vp9 必然换解码器**;
 *   MTK codec2 回收脏实例两次各 ~5s(一次 avc 原地重建、一次 avc→vp9),视频冻住音频照播、清晰度
 *   显示如实停在 1080p,用户被迫手动退出。同场对照:会话 2 同样的切换只要 49ms(旧实例干净,不走强制
 *   回收)——坑是概率性的设备层行为(AOSP MediaCodec.cpp 回收路径:pending buffer → WOULD_BLOCK →
 *   重试强拆;MTK 定制 RM 重试 ≈5s),app 不可治,只能消触发面。修法:**同 height 多 codec 变体粘
 *   全组顶档 codec**(isTopCodecVariant,全组取顶档——窄选期子集算不出;YouTube=VP9,顶档 avc 的
 *   视频自动反转)→ 升档(302→303→308→315)与水位急救降档全程单 codec 零解码器重建。配套
 *   PlayerScreen 视频冻结看门狗(VideoFreezeThresholdMs=12s,位置基看门狗对「音频活视频死」结构性
 *   失明)兜底设备自抽风的残余场景。生态圈同类:androidx/media #3059(MTK)、google/ExoPlayer
 *   #10369(Amlogic STB)、androidx/media #1615(Pixel,官方 bug: in platform)——平台层无解。
 */
/* 2026-09-01(重填容量通道,修「Auto 满缓冲后结构性不升档」):12:05-12:13 真机——Auto 会话 720p
 *   起播后 bw/sus 结构性封顶在 ≈播放消耗码率(720p ~3.4-4.5M),升档门 required > effective 过不去,
 *   ~100s 才爬到 1080p(还得靠重填期突发抬 est);手动切 1440 单轨会话实测 14-24Mbps(REAL 行),铁证
 *   管道富余。根因:effective/sus 都含墙钟口径,满缓冲停闸 30-40s 后衰减/收敛到消耗码率,而下一档
 *   声明码率(303=5.6M/308=13.3M)只有「正在按该档消耗」才可能被墙钟口径读到——鸡生蛋死锁,梯子
 *   只剩冷启动爆发样本一条路(§19 压掉它是对的,但没给它第二条路)。修:**重填容量中位数**通道
 *   (SabrMediaFetcher.getRefillCapacityBps,近 8 笔成功请求 bytes/HTTP 耗时,免疫墙钟空转、无衰减),
 *   仅喂 isUpgrade 候选与 effective 取大;降档口径(alpha.9Z gap 入账)与 4K 顶档 sus×1.1 闸不动。
 *   日志 cap= 字段取证。
 */
/* 2026-09-01(满缓冲试探升档 trial upshift,修「Auto 满缓冲不升档」的 pacing 真根因):15:47/15:48
 *   真机同网络对照——Auto 480p 会话 est/sus/cap 全被 SABR 服务端 pacing 钉在 ~3M(cap 中位 3129K),
 *   70 秒后手切 1440 同网络 REAL 22-24Mbps 连续 6 笔(cap=22475K)。结论:播 X 档时服务端只按 ~X 档
 *   节奏供流,测量型门槛(est/sus/cap)结构性看不到真管道——2026-09-01 的 cap 重填容量通道也逃不掉
 *   (它测的仍是服务端供给节奏,不是管道容量)。唯一能让 ABR 获得高档真实数据的手段=试探性请求高档
 *   (等价手切:服务端立刻按新档 pace,sus/cap 被喂到真实量级,测量通道被治愈)。修法:
 *   ①触发=缓冲「升穿」试探水位线(max(15s 地板, 0.8×本实例见过的最高水位))+ canUpgrade(冷启动锁
 *     +降档后水位)+ 下一档不在失败冷却——跨线判定(本评估在上一评估之上)防首填单调期骑线常真;
 *   ②放行范围:容量/持续闸失真也升,一次仍只升一档(逐级爬不动);×1.1 顶档 sustained 闸与起播 stall
 *     冷却不试探(4K 死亡行军防线不松,顶档真证据由 1440p pacing 样本提供);
 *   ③失败回收:重锚已锚新档声明值 → est 真实样本快速下探 + 水位急救兜底;降出试探档时记 3min 失败
 *     冷却(与顶档冷却同值,防每轮回填都撞同一堵墙),期满由下次满缓冲重新试探。
 *
 * 2026-09-01 晚(alpha.5 首验复盘,21:0X 真机 4 轮重载):试探机制本身按设计工作(21:02:44 1440p
 *   试探失败优雅降档零重载;20:54:08 试探治愈测量——试探期 pacing 样本让 sus/cap 变真,gated 门合法
 *   升 1080p)。4 轮重载直接原因是网络塌方窗口(单笔 fetch 24-36s 慢滴/无响应,playbackHttpClient
 *   callTimeout=0 既有取舍,慢滴不超时),但试探三缺陷放大了伤害,本轮修:
 *   ①浅填充防线——maxObserved 随实例归零使试探线跌到 17s,21:08:46 在 bufS=20s 就试探 1440p;
 *     修:试探还要求 maxObserved ≥ 25s(TRIAL_MIN_CEILING_US),重载后必须先完整回填一轮。
 *   ②失败冷却不跨重载——实例字段被重载洗掉,21:13 案例重载发生在试探期(降档没跑,冷却没记)→
 *     新实例立即重试;修:冷却/active 态迁 SabrAbrMemory(墙钟),看门狗重载调 onStallReload()
 *     把 activeTrial 转记失败冷却(PlayerScreen.noteStartupStallMemory 无条件调用)。
 *   ③试探期无熔断——1440p 级亏空 ~9M/s 下 20s 缓冲 1-2s 穿底,5s 宽限+8s 阈值来不及救(21:14:20
 *     bufS=0s);修:试探档缓冲 <15s 且仍在下漏 → 2s 宽限后无视阈值立即降档(TRIAL_ABORT_*)。
 *
 * 2026-09-01 更晚(alpha.6 复盘,用户拍板「既然要锁三分钟不要例外」):alpha.6 三修全部按预期
 *   工作(试探致重载 0 次、缓冲不穿底、低水位试探消失),但残留泄漏——失败冷却只挡试探路径,
 *   gated 门读到的恰是试探期 pacing 样本(虚高),14s/42s 后即「合法」重批同一档(22:17:14/
 *   22:30:19 真机),720↔1080↔1440 每 1-3 分钟来回切、每轮 buffer-critical 探到 4-9s。一致化修:
 *   **降档即记冷却(不区分试探/gated/普通降档),冷却期内该档 gated 与试探一起封锁**——饥饿与
 *   est 崩塌都是不可持续的证据,而冷却期样本恰是最不该信的证据;锁「被降出的那一档」非全梯子,
 *   更低档升降/更高档试探/手动选档照常。
 *
 * 2026-09-03(缓冲读数塌方守门,23:44:15 真机误降复盘):级联降档复盘发现三级降档里只有最后一级
 *   是误降——23:43:56-59 五笔 fetch 38-70Mbps、bufS 回填 48.8s(1080p 完全可持续),23:43:59→
 *   23:44:15 **17s 零 fetch、播放只消耗 17s**,bufS 读数却 48.8→0.0(物理上不可能的衰减速率)。
 *   这是 SABR 服务端 bufferedRange 周期性 reset(alpha.62 own-range-null 家族,~40-45s 周期,
 *   塌到 9.9s/0s 地板),不是真饥饿——但 buffer-critical 照单全收:1080p 误降 720p + 180s 冷却,
 *   ABR 钉死低档直到会话结束(est 被 pacing 钉 5-6M 爬不回,手动重选 1440p 新会话才恢复,54-79Mbps
 *   稳跑到日志尾)。修:**物理塌方守门**——水位衰减速率不可能超过墙钟(播放 1s/s),记录上次评估
 *   墙钟时刻,若两次评估间 `上次水位 - 本次水位 > 墙钟时长 + 2s 余量` → 读数塌方非真饿,跳过本轮
 *   水位降档(含试探熔断同源误判);下轮评估衰减速率恢复 ≤1s/s 自然放行,真饿最多晚一轮急救。
 *   seek 也落此守门(代价=最多延迟一轮急救,方向无害);est 降档路径不受影响(口径不同)。
 *
 * 2026-09-20(冻结 episode,修「一次饥饿连降四档」,13:57-13:58 真机复盘):服务端在 seg=12 改推
 *   白名单外的 itag(335)连续 32.8s 零可用视频数据 → 水位从 31.9s 漏到 0,13:58:07.853 首次
 *   BUFFERING;13:58:08.843 数据终于到达、13:58:08.935 复播(READY,pos=63284)——**此时水位只剩 5.8s**。
 *   接下来 5.7 秒是**正常播放**(pos 63284→69016 恰以 1x 前进),但 ABR 在这 5.7s 里连做 4 次水位急救
 *   降档(08.889 720p→480p、10.444 →360p、11.167 →240p、14.568 →144p):每次切档要 1.5-3.4s 拉新档
 *   init(1856B 小请求 + 服务端 NEXT_REQUEST_POLICY backoff 2s),期间零可用数据 → 仅剩的 5.8s 存量被
 *   3 次纯开销切档吃光 → 13:58:14.635 再次 BUFFERING(pos=69016),**3.48 秒卡顿**。落 144p 后水位
 *   13:58:22 回满 30.3s。
 *   (读日志注意:本仓 `playerState=` 打的是 ExoPlayer 原始常量,1=IDLE/2=BUFFERING/3=READY/4=ENDED,
 *   3 不是 BUFFERING。首轮复盘正是读反了它,把「正常播放的 5.7s」当成冻结窗口。)
 *   机制:水位急救的「仍在下漏」判据每次评估重新判一遍,而**没有任何「降档后宽限」**——同一段饥饿被
 *   拆成 4 个独立评估、算了 4 次账(饥饿时间在累加)。修:**冻结 episode 位**——首次跌破急救阈值置位,
 *   episode 内不再触发第二次水位降档;水位回到阈值以上(恢复)才清位。同一段饥饿整段只算一次账,与
 *   时长无关(时长不累加)。真饿(供给持续不足)不靠本路径兜底:**est 降档路径完全不受本闸影响**
 *   (总供给不足时窗口被失败/零样本填满 → est 塌到当前档 required×0.85 以下 → 候选循环照常逐级下探);
 *   水位急救的定位本就是「est 反应太慢时的快速一档」,一 episode 一档符合其定位。级联链上的 180s
 *   冷却误伤(240p 被锁死 180s,逐级爬唯一出口被封)也随之消失。
 *   2026-09-20 真机闭环(r2003,logs_live_20260920_142332.log):14:23:03.402 降一档到 480p 后
 *   14:23:04.967 打出 `freeze episode: bufS=4s held at 480p — water-level downgrade suppressed`,
 *   不再级联到 360p/240p/144p;该次真切档耗时 2.855s(决策→新档首个 media chunk),被决策时的 5.8s
 *   水位覆盖,切换前后均未进 BUFFERING(水位 4.2→8.6→14.4s 立即回填)。
 */
class HeightAwareAdaptiveTrackSelection(
  group: TrackGroup,
  tracks: IntArray,
  private val bandwidthMeter: BandwidthMeter,
  /**
   * P11-128:起播档**锁高**提供者(可空=不锁)。非空期间只允许该高度的档上屏,语义等价于原来的
   * `setMinVideoSize(…,H) + setMaxVideoSize(…,H)` 双锁,但**表达在选择内部**而不是 selector 参数 ——
   * 见 [HeightAwareAdaptiveTrackSelectionFactory.startupLockHeight] 的说明(selector 参数一变就会换掉
   * 整个选择集 → ChunkSampleStream 重建 → 队列整丢 1.16s)。
   */
  private val startupLockHeightProvider: () -> Int? = { null },
  /**
   * P11-133:用户选的 YouTube 解码器族(null = Auto)。非空且**本组确实有这一族的变体**时,
   * 粘性梯子的锚点从「全组顶档 codec」换成这一族——粘性本身照旧(整场单 codec,不跨族换解码器,
   * 那正是本类存在的理由),只是粘的对象听用户的。
   */
  private val preferredCodecFamilyProvider: () -> String? = { null },
  /**
   * 2026-09-20(C1,见 [serverServedItags]):**进程级记着的「服务端推过的 itag」** provider(按 videoId)。
   * 实例创建起即可读 ⇒ 会话重建/首个请求就能收窄,不必等 chunk source 喂(那条路在 no seg 暴风里被阻塞)。
   */
  private val serverServedItagsProvider: () -> Set<Int> = { emptySet() },
  /**
   * P11-152:**该视频是否有材料会话在册** provider —— 决定 served 收窄是否生效。
   *
   * 注意 `serverServedVideoId` 是**工厂**的字段,选择类里不可见(CI 曾在 579 行报
   * `Unresolved reference 'serverServedVideoId'`)⇒ 与 [serverServedItagsProvider] 同一口径:
   * 由工厂在 `createAdaptiveTrackSelection` 里闭包传入。
   */
  private val materialSessionProvider: () -> Boolean = { false },
  /**
   * P11-164:**选择集重建时要继承的「当前档」** provider(按 videoId,进程级记忆)。
   *
   * [initialSelectedIndex] 在「无起播锁」时原本直接 `return length - 1`(≈最低档);而起播锁**首帧后就释放**
   * ⇒ 此后任何选择集重建都会落最低档。真机 `logs_live_20260921_193433.log` 实锤:**开字幕**(改 track group
   * ⇒ ExoPlayer 重跑 `selectTracks` ⇒ 新建 selection 实例)`sel 0(1080p)` → **`sel 19(144p)`**,随后切档
   * 丢缓冲 ×5 + `buffer-critical downgrade: bufS=0s` ×2 才慢慢爬回来(用户报「又降档到底,手切没问题」——
   * 手切走 setter,不经过初值)。
   */
  private val rememberedItagProvider: () -> Int? = { null },
  /** P11-164:选档变化时回写「当前档」(见 [rememberedItagProvider])。 */
  private val onSelectedItagChanged: (Int) -> Unit = {},
) : AdaptiveTrackSelection(group, tracks, bandwidthMeter) {

  /**
   * 2026-09-01(VP9 粘性梯子):**全组**引用——窄选期(起始高度 cap)的 selection 只含低档子集
   * (如 [298/302] 两轨),按子集算「组内最高档」会得到 720p 的 codec(错);整张梯子的顶档
   * (如 315/2160p VP9)必须从全组取,粘性才知道该粘谁。
   */
  private val fullGroup: TrackGroup = group

  /**
   * 当前选中的档。P11-128:写入统一过 [applyStartupLock] —— 起播锁高期内,任何分支算出来的档
   * (含父类按码率的兜底、升档路径)都被夹回锁高那档,等价于原来的 min+max 双锁,但不改选择集。
   * 锁只在起播期生效(首帧后 player 调 `releaseStartupLock()`),对稳态零影响。
   *
   * 初值**懒算**:[initialSelectedIndex] 会读 `isTopCodecVariant`(依赖本类后面才初始化的
   * `topGroupCodec`),构造期直接算会读到未初始化的 null ⇒ 粘 codec 偏好失效。首次读取时再算,
   * 那时所有字段已就绪。
   */
  private var selectedRaw: Int? = null

  private var selected: Int
    get() = selectedRaw ?: initialSelectedIndex().also { selectedRaw = it }
    set(value) {
      val applied = applyStartupLock(value)
      selectedRaw = applied
      // P11-164:回写「当前档」,供选择集被重建时继承(见 [rememberedItagProvider])。
      // 放在夹锁**之后**回写 —— 记的应是真正上屏的那一档;itag 走 [itagOf](media3 的 `Format.id`
      // 是 **String**,不是 Int —— CI 曾因此报 `Argument type mismatch: actual 'String?'`)。
      runCatching { onSelectedItagChanged(itagOf(getFormat(applied))) }
    }

  /** P11-128:锁高日志节流(每 selection 实例最多每 5s 打一次,防升档路径反复被夹刷屏)。 */
  private var lastLockLogMs = 0L

  /**
   * P11-146(C1 的缺口修):**本组内「服务端真的会推的档」索引集**;空集或无交集返回 null(=不收窄)。
   *
   * 为什么起播锁与初始档也必须用它 —— §5.9.2/§5.9.3 记的结构死锁:
   * 收窄只在 [updateSelectedTrack] 里生效,而**起播期**的档由 [applyStartupLock] 从
   * [initialSelectedIndex] 夹回锁高档。实测(r2022/r2023):收窄算出 399(在集合内)仍被夹回
   * 720p=itag302(不在集合内)⇒ 请求一个服务端永不供的档 ⇒ 无首帧 ⇒ **锁永不释放** ⇒ 收窄永远
   * 没机会生效。此函数与 [updateSelectedTrack] 里的同名计算**同一口径**(那处保持原样,风险最小)。
   */
  private fun servedIndexesInGroup(): Set<Int>? {
    val servedNow = serverServedItags + serverServedItagsProvider()
    if (servedNow.isEmpty()) return null
    return (0 until length).filter { itagOf(getFormat(it)) in servedNow }.toSet().ifEmpty { null }
  }

  /** P11-146:起播锁日志(节流 5s),`reason` 标出这次是按锁高还是按 served 集合选的目标。 */
  private fun logStartupLock(lock: Int, from: Int, to: Int, reason: String) {
    val nowMs = SystemClock.elapsedRealtime()
    if (nowMs - lastLockLogMs <= 5_000L) return
    lastLockLogMs = nowMs
    Log.i(
      "YtSabrAbr",
      "startup lock ${lock}p[$reason]: ${getFormat(from).height}p@${getFormat(from).bitrate}" +
        "(itag${getFormat(from).id}) → ${getFormat(to).height}p@${getFormat(to).bitrate}(itag${getFormat(to).id})",
    )
  }

  /**
   * P11-128:把候选档夹进起播锁高。`lock == null`(松开后)直接放行;无视频高度的组(音频)放行;
   * 组内没有该高度的轨时退到「≤ 锁高的最高档」;再没有就不动(保底不把 selected 弄成非法值)。
   * 同高度多 codec 变体时优先顶档 codec(VP9 粘性梯子的同一条规则,避免锁高期就跨 codec)。
   *
   * P11-146:**served 集合非空时,锁只在集合内找目标**(锁高在集合内优先;否则集合内最高的 ≤ 锁高;
   * 再否则集合内最优)—— 否则会把档夹回服务端不供的轨,触发上面记的死锁。
   */
  private fun applyStartupLock(index: Int): Int {
    val lock = startupLockHeightProvider() ?: return index
    val safe = index.coerceIn(0, length - 1)
    if ((0 until length).none { getFormat(it).height > 0 }) return index
    val served = servedIndexesInGroup()
    if (served != null) {
      val target = bestIndexOf { it in served && getFormat(it).height == lock }
        ?: bestIndexOf { it in served && getFormat(it).height in 1..lock }
        ?: bestIndexOf { it in served }
      if (target == null || target == index) return index
      logStartupLock(lock, safe, target, "served")
      return target
    }
    if (getFormat(safe).height == lock) return index
    val best = bestIndexOf { getFormat(it).height == lock } ?: bestIndexOf { getFormat(it).height in 1..lock }
    if (best == null || best == index) return index
    logStartupLock(lock, safe, best, "lock")
    return best
  }

  /**
   * P11-128:构造时的初始档。有锁高 → 锁高那档(同高度优先顶档 codec、再比码率),对齐旧
   * `setMinVideoSize+setMaxVideoSize` 的「首段必落起始档」语义;无锁 → 沿用本类原行为
   * (最低档,交给首次 `updateSelectedTrack` 按带宽爬)。
   *
   * P11-146:同上 —— served 集合非空时,初值就在集合内挑(否则第一笔请求必然问一个服务端不供的档)。
   */
  private fun initialSelectedIndex(): Int {
    val lock = startupLockHeightProvider()
    if (lock == null) {
      // ── P11-164:无起播锁时**先继承「当前档」**,而不是直接落最低档 ────────────────────────────
      // 起播锁首帧后就释放,此后任何**选择集重建**(开字幕/切音轨等改 track group 的操作)都会重算初值;
      // 旧实现直接 `return length - 1` ⇒ 1080p 一开字幕就掉 144p(真机 19:17:04 实锤)。
      // 记忆档优先(按 itag 精确匹配),找不到再退回旧行为。
      indexOfItag(rememberedItagProvider())?.let { return it }
      return length - 1
    }
    if ((0 until length).none { getFormat(it).height > 0 }) return length - 1
    val served = servedIndexesInGroup()
    if (served != null) {
      bestIndexOf { it in served && getFormat(it).height == lock }?.let { return it }
      val maxServedH = (0 until length).filter { it in served }
        .map { getFormat(it).height }.filter { it in 1..lock }.maxOrNull()
      if (maxServedH != null) bestIndexOf { it in served && getFormat(it).height == maxServedH }?.let { return it }
      bestIndexOf { it in served }?.let { return it }
    }
    bestIndexOf { getFormat(it).height == lock }?.let { return it }
    val maxH = (0 until length).map { getFormat(it).height }.filter { it in 1..lock }.maxOrNull()
      ?: return length - 1
    return bestIndexOf { getFormat(it).height == maxH } ?: (length - 1)
  }

  /** P11-164:按 itag 找本组索引(记忆档继承用);无/null 返回 null。itag 用 [itagOf] 解析。 */
  private fun indexOfItag(itag: Int?): Int? {
    if (itag == null || itag <= 0) return null
    return (0 until length).firstOrNull { itagOf(getFormat(it)) == itag }
  }

  /** 满足条件者里挑一个:当前编码组优先(P11-192),其次顶档 codec,再次码率高者;无满足者返回 null。 */
  private fun bestIndexOf(predicate: (Int) -> Boolean): Int? =
    (0 until length).filter(predicate).maxWithOrNull(
      compareBy(
        { if (inActiveFamily(getFormat(it))) 1 else 0 },
        { if (isTopCodecVariant(getFormat(it))) 1 else 0 },
        { getFormat(it).bitrate },
      ),
    )

  /**
   * 2026-09-01(VP9 粘性梯子,修「升档 avc→vp9 解码器切换撞 codec 强制回收」):整张梯子最高
   * 分辨率档的 codec。YouTube 梯子 1440p/2160p 只有 VP9,avc 天花板在 1080p——旧「同 height 多
   * codec 保留高码率变体」规则让梯子在 1080p 选 avc(299 码率 > 303),爬到 1440p **必然跨 codec
   * 换解码器**,每次都在赌设备坑:00:31 真机 MTK codec2 回收脏实例 ~5s×2(avc 原地重建 + avc→vp9),
   * 视频冻住音频照播、清晰度显示如实停在 1080p,用户被迫手动退出;生态圈同类(平台层无解):
   * androidx/media #3059(MTK)、google/ExoPlayer #10369(Amlogic STB)、androidx/media #1615
   * (Pixel,官方标 bug: in platform)。修法:同 height 多 codec 变体改粘全组顶档 codec
   * (YouTube=VP9)→ 整场单 codec 零解码器重建;顶档是 avc 的视频自动反转,不写死 VP9。
   */
  private val topGroupCodec: String? = run {
    var top: Format? = null
    for (i in 0 until fullGroup.length) {
      val g = fullGroup.getFormat(i)
      if (top == null || g.height > top.height || (g.height == top.height && g.bitrate > top.bitrate)) {
        top = g
      }
    }
    top?.sampleMimeType
  }

  /** `codecs=` 前缀 → 族。YouTube 梯子里 avc/av01 同为 video/mp4,只能靠 codecs 串区分。 */
  private fun codecFamilyOf(f: Format): String? {
    val c = f.codecs ?: return null
    return when {
      c.startsWith("vp9", true) || c.startsWith("vp09", true) -> "vp9"
      c.startsWith("av01", true) -> "av01"
      c.startsWith("avc", true) -> "avc"
      c.startsWith("hev", true) || c.startsWith("hvc", true) -> "hevc"
      else -> null
    }
  }

  /**
   * 用户选的族在本组**真的有变体**吗。没有就退回 Auto 的顶档锚点——否则 [isTopCodecVariant] 谁都
   * 不匹配,`bestIndexOf` 只剩码率兜底,同 height 各挑各的 codec,反而制造跨族换解码器。
   * 懒算:读的是 [preferredCodecFamilyProvider],而它由 player 在 prepare 前写入。
   */
  private val hasPreferredFamily: Boolean by lazy {
    val want = preferredCodecFamilyProvider() ?: return@lazy false
    (0 until fullGroup.length).any { codecFamilyOf(fullGroup.getFormat(it)) == want }
  }

  /**
   * 锚点族上屏判据。Auto([preferredCodecFamilyProvider] 为 null,或本组无该族)走**历史行为**——
   * 按 `sampleMimeType == 全组顶档 codec`,与 P11-133 之前逐字节等价。
   */
  private fun isTopCodecVariant(f: Format): Boolean {
    val want = preferredCodecFamilyProvider()?.takeIf { hasPreferredFamily }
    return if (want != null) {
      codecFamilyOf(f) == want
    } else {
      f.sampleMimeType != null && f.sampleMimeType == topGroupCodec
    }
  }

  // ── P11-192:编码组(codec family)= ABR 的切换单元 ──────────────────────────────────────────
  // 病象(2026-10-03 TV 真机 `logs_live_20261003_155810.log`,video `FL8-Sw8PjJA`):14 分钟里
  //   `upshift → itag315(2160p **VP9**,24.9M) → buffer-critical downgrade → 顶档冷却只锁 **itag 315**
  //   → **19 秒后** upshift 挑中 itag401(2160p **AV01**,20.6M) → 再饿 → 再挑回 315 …`
  // 6 轮之间渲染分辨率在 3840x2160 ↔ 2560x1440 跳了 11 次;315/401 的交替时刻与各自 180s 冷却
  // 到期**逐一吻合** —— 旧逻辑把「同高度的另一个 codec 变体」当成了降档之外的免费选项,于是每次
  // 饥饿都顺手换一次解码器(最贵的那种切换)。最后一轮 401 的段请求零字节挂死 40s → 整场重载。
  //
  // 口径(用户拍板):**itag 没问题,把 codec 逻辑独立出来** ——
  //   ①梯子按 codec 族分组,ABR 平时**只在当前组内**升降档(组内换高度 = 同解码器,便宜);
  //   ②换组(VP9→AV01/AVC)是一次**独立、显式**的决定,只有当前组被判「不合适」才发生;
  //   ③换出后给原组冷却,期满允许回退。
  // 实现取**偏好序**而非硬过滤:所有候选比较器把「是否属于当前组」放在第一关键字。硬过滤会制造
  // 「组内该高度无档 ⇒ 候选集空 ⇒ 不降档 ⇒ 卡死」,正是 P11-146 那个结构性死锁的另一副面孔。
  /** 组的**锚点族**:用户显式选族优先(P11-133),否则取全组顶档那一档的族(Auto;YouTube 通常 VP9)。 */
  private val anchorFamily: String? by lazy {
    preferredCodecFamilyProvider()?.takeIf { hasPreferredFamily } ?: run {
      var top: Format? = null
      for (i in 0 until fullGroup.length) {
        val g = fullGroup.getFormat(i)
        if (top == null || g.height > top.height || (g.height == top.height && g.bitrate > top.bitrate)) {
          top = g
        }
      }
      top?.let { codecFamilyOf(it) }
    }
  }

  /** 当前编码组;null(尚未定族)= 首次访问时落到 [anchorFamily]。 */
  private var activeFamily: String? = null

  /**
   * 换出后原组的冷却到期墙钟(ms)。语义 = **允许**被再次选中,而不是**主动**回退:
   * 到期后判据①(该组在候选集里无档)或②(当前组也饿)都可能落回原族,但不会仅因到期就切回去 ——
   * 那会立刻把族级振荡(本次要修的 315↔401)搬到「族」这个粒度上重演一遍。
   */
  private val familyBlockedUntilMs = HashMap<String, Long>()

  /** 各族在滑窗内的「不可持续」次数(饥饿降档 / 零字节挂死)——换组判据的原料。 */
  private val familyFailCount = HashMap<String, Int>()
  private var familyFailWindowStartMs = 0L

  /** 本轮评估的 served 收窄集 —— 供族候选计数复用,由 updateSelectedTrack 每轮写入(见 C1)。 */
  private var evalServedInGroup: Set<Int>? = null
  private var evalRestrictToServed = false

  private fun familyOfIndex(i: Int): String? = codecFamilyOf(getFormat(i))

  /** 当前组(首次访问落锚点族)。 */
  private fun activeFamilyNow(): String? = activeFamily ?: anchorFamily?.also { activeFamily = it }

  /** P11-192:候选 format 是否与当前编码组同族(候选比较器的第一关键字)。 */
  private fun inActiveFamily(f: Format): Boolean {
    val act = activeFamilyNow() ?: return true
    return codecFamilyOf(f) == act
  }

  /**
   * 本族在**当前候选集**里还剩几档(served 收窄生效时只数集合内的)。刻意**不**看
   * [isTrackExcluded]:90/180s 冷却只是暂时的,把它算成「本族无档」会导致一次抖动就误换组。
   */
  private fun familyCandidateCount(family: String): Int {
    val served = evalServedInGroup
    val restrict = evalRestrictToServed
    return (0 until length).count { i ->
      familyOfIndex(i) == family && getFormat(i).height > 0 &&
        !(restrict && served != null && i !in served)
    }
  }

  /**
   * P11-192:换组评估。每轮 `updateSelectedTrack` 一次,**必须在候选循环之前**(循环读 [activeFamily])。
   *
   * 只有两条判据(换组 = 换解码器,一次抖动不值得):
   *   ①**当前组在候选集里一档都没有**:服务端不推该组(served 收窄把该族全滤掉)、或该族档被解码器
   *     能力探测整族过滤掉(设备解不了)—— 留在组内只能一路降到地板,换组是唯一出路。
   *   ②**当前组滑窗内饥饿/挂死 ≥ [FAMILY_FAIL_THRESHOLD] 次**,且另一族**在同一高度有更省的档**
   *     (声明码率更低)。真机场景即 315(VP9 2160p@24.9M)反复饿 → 401(AV01 2160p@20.6M)更省。
   *     刻意**不做**「换到天花板更低的族」:两个 4K 族都饿过之后会掉进 AVC(天花板 1080p),而 AVC
   *     永不饥饿 ⇒ 整场钉死在 1080p。没有「同高度更省」的族 ⇒ 宁可在组内升降档。
   */
  private fun maybeSwitchFamily(nowMs: Long) {
    val active = activeFamilyNow() ?: return
    if (familyCandidateCount(active) == 0) {
      switchFamily(active, pickFamilyAnyHeight(active, nowMs), nowMs, "active family has no candidate")
      return
    }
    val fails = familyFailCount[active] ?: 0
    if (fails >= FAMILY_FAIL_THRESHOLD) {
      val target = pickFamilyCheaperAtSameHeight(active, nowMs)
      if (target != null) {
        switchFamily(
          active, target, nowMs,
          "family starved x$fails in ${FAMILY_FAIL_WINDOW_MS / 60_000}min -> cheaper same-height tier " +
            "(ceiling ${familyCeiling(active)}p → ${familyCeiling(target)}p)",
        )
      } else if (!familyCeilingGuardLogged) {
        // P11-195:判据②本可换(有更省的同高度档)但被天花板守卫挡下时的取证——一行一次,
        // 否则「为什么一直钉在 1080p」在日志里依然是一段安静(2026-10-05 真机就是吃这个亏)。
        familyCeilingGuardLogged = true
        val cheaper = (0 until length).filter { idx ->
          val fam = familyOfIndex(idx)
          fam != null && fam != active && getFormat(idx).height == getFormat(selected).height &&
            getFormat(idx).bitrate < getFormat(selected).bitrate
        }.mapNotNull { familyOfIndex(it) }.distinct()
        Log.i(
          "YtSabrAbr",
          "codec group switch held (ceiling guard, P11-195): $active ceiling=${familyCeiling(active)}p, " +
            "更省的同高度候选族=$cheaper(天花板 " +
            "${cheaper.joinToString { "$it=${familyCeiling(it)}p" }})—— 换过去会砍掉画面上限,不换",
        )
      }
    }
  }

  /** 判据①的目标族:其余族里**天花板最高**者,忽略仍在冷却的族(同为最高天花板时取先出现者)。 */
  private fun pickFamilyAnyHeight(from: String, nowMs: Long): String? =
    (0 until length).mapNotNull { familyOfIndex(it) }.distinct()
      .filter { it != from && (familyBlockedUntilMs[it] ?: 0L) <= nowMs && familyCandidateCount(it) > 0 }
      .maxByOrNull { fam ->
        (0 until length).filter { familyOfIndex(it) == fam }.maxOf { getFormat(it).height }
      }

  /** 判据②的目标族:在当前档**同一高度**上有可用且更省的档的族,取其中最省的那个。 */
  /** 该族在梯子里的**天花板**(最高 height);无档返回 0。换组判据的天花板守卫用。 */
  private fun familyCeiling(family: String): Int =
    (0 until length).filter { familyOfIndex(it) == family }.maxOfOrNull { getFormat(it).height } ?: 0

  /**
   * 判据②的目标族:在当前档**同一高度**上有可用且更省的档的族,取其中最省的那个。
   *
   * ── P11-195:「天花板不得低于当前族」是**必须**的守卫 ────────────────────────────────────────
   * 判据②的本意是「同一档位换个更省的族」(真机原型:2160p 的 VP9@22.1M 换成 AV01@12.4M)。
   * 但「更省」在任何高度都成立——包括 480p 这种双方只差 2% 的档。少了天花板守卫时,真机
   * `logs_live_20261005_104903.log`(dev.r2129,10:22:05)在 **480p**(cur=493567)上把 anchor
   * 从 VP9 换到了 **AVC**——AVC 是唯一没有 1440p/2160p 的族 ⇒ 之后同族优先(见类头 P11-192)
   * 只认 AVC 档 ⇒ **画面上限被砍到 1080p**,10:23:05 起连续 23 分钟钉在 1920x1080
   * (该时段 bufS 中位数 29s、最高 53s,缓冲充足、est 27~43M,sustained 也够,纯粹是族天花板挡住),
   * 而用户手动选 1440p 立刻正常(手切走 resolver 锁单轨,不经 ABR)。
   * 故:目标族天花板 < 当前族天花板 ⇒ 不换(宁可在族内升降档)。原型场景不受影响:
   * VP9 与 AV01 的天花板同为 2160p。
   */
  private fun pickFamilyCheaperAtSameHeight(from: String, nowMs: Long): String? {
    val curH = getFormat(selected).height
    val curB = getFormat(selected).bitrate
    val fromCeiling = familyCeiling(from)
    return (0 until length).filter { i ->
      val fam = familyOfIndex(i) ?: return@filter false
      fam != from && (familyBlockedUntilMs[fam] ?: 0L) <= nowMs &&
        familyCeiling(fam) >= fromCeiling &&
        getFormat(i).height == curH && getFormat(i).bitrate < curB && !isTrackExcluded(i, nowMs)
    }.minByOrNull { getFormat(it).bitrate }?.let { familyOfIndex(it) }
  }

  private fun switchFamily(from: String, to: String?, nowMs: Long, reason: String) {
    if (to == null || to == from) return
    activeFamily = to
    familyBlockedUntilMs[from] = nowMs + FAMILY_SWITCH_COOLDOWN_MS
    familyFailCount[from] = 0
    Log.i(
      "YtSabrAbr",
      "codec group switch: $from → $to (reason=$reason, $from back-off " +
        "${FAMILY_SWITCH_COOLDOWN_MS / 1000}s, ${to} candidates=${familyCandidateCount(to)}, " +
        "cur=${getFormat(selected).height}p@${getFormat(selected).bitrate})",
    )
  }

  /** P11-192:记一次「本族不可持续」(饥饿降档 / 零字节挂死);滑窗过期即整表清零重开。 */
  private fun noteFamilyFailure(family: String?, nowMs: Long) {
    if (family == null) return
    if (nowMs - familyFailWindowStartMs > FAMILY_FAIL_WINDOW_MS) {
      familyFailCount.clear()
      familyFailWindowStartMs = nowMs
    }
    familyFailCount[family] = (familyFailCount[family] ?: 0) + 1
  }

  /**
   * 2026-08-31:selection 实例创建时间(elapsedRealtime ms)——冷启动梯子锁基准。实例创建 ≈
   * cap 释放重建(样本队列整体丢弃)时刻,锁内禁升档,越过重建重灌窗口。
   */
  private val createdElapsedMs = SystemClock.elapsedRealtime()

  /** alpha.9Z:上次降档时间(elapsedRealtime ms)——升档冷却基准。 */
  private var lastDowngradeElapsedMs = 0L

  /**
   * P11-312:上次降档落到的 track index。B 闸(刚切档 meas 未知按切换伪影处理)只对**这一档**生效;
   * 同高度换 codec / 手动选到别档时 index 不同 ⇒ 不会误套。
   */
  private var lastDowngradeTargetIndex = -1

  /** P11-312(A):普通降档后水位急救被 grace 按住的一次性日志(grace 到期复位)。 */
  private var postDowngradeGraceLogged = false

  /** P11-286:升档 settle 的"被拦"一次性日志(每次升档后复位,便于逐段核对)。 */
  private var upgradeSettleHoldLogged = false

  /** 2026-08-30:上次升档时间(elapsedRealtime ms)——水位急救降档的宽限基准,0=从未升过。 */
  private var lastUpgradeElapsedMs = 0L

  /** 2026-08-30:上次评估的缓冲水位(us),首次评估为 -1——判定「水位仍在下漏」。 */
  private var prevEvalBufferedUs = -1L

  /** 2026-09-03:上次评估的墙钟时刻(elapsedRealtime ms)——缓冲读数塌方守门的衰减速率基准。 */
  private var prevEvalElapsedMs = SystemClock.elapsedRealtime()

  /**
   * 2026-09-20(冻结 episode,见类头):水位急救的「同一冻结只降一档」闸。
   *
   * 置位:水位急救降档那一刻。清位:水位回到急救阈值以上(恢复)。
   * 语义 = 一段连续饥饿整段只算一次账——旧实现每次评估都重新判「仍在下漏」,一段饥饿被拆成 4 次独立
   * 触发、连降到底(13:57-13:58 真机:5.7s 正常播放里连做 4 次切档,把复播时仅剩的 5.8s 水位吃光 →
   * 3.48s 卡顿)。与「饥饿时长」无关,不做任何时长累加。
   *
   * 不影响 est 降档路径(总供给真不足时 est 塌下来照常逐级下探),只收水位急救这一条快速通道。
   */
  private var freezeEpisodeActive = false

  // ── P11-326(2026-11-14 TV 真机,docs §76):挂死期间强制评估/降档 ───────────────────────────────
  // ABR 只在 getNextChunk 评估;大段挂死时 loader 阻塞在 open(),整个饥饿窗口零评估。Media3 的
  // ChunkSampleStream.reevaluateBuffer 在挂死期间仍周期性调 shouldCancelChunkLoad —— 在那里判
  // 「这段来不及落地」并返回 true,取消在途段后 loader 会立刻重新 getNextChunk,从而恢复评估点。
  /** shouldCancelChunkLoad 命中时置位;下一次 updateSelectedTrack 消费一次(视同 silenceHang 证据)。 */
  @Volatile private var pendingForcedStarvation = false
  /** 本饥饿 episode 是否已强制取消过(一次饥饿一枪;缓冲恢复到急救线以上复位)。 */
  private var forcedStarvationEpisodeActive = false
  /** 上次强制取消的 elapsedRealtime(ms)——最小间隔,防连续取消打散会话。 */
  private var lastForcedCancelElapsedMs = 0L
  /** 强制降档触发的一次性日志(与 freezeEpisodeSuppressLogged 同风格)。 */
  private var forcedDowngradeLogged = false
  /** P11-385:大段在途按住 ETA 腿时的取证日志(每次按住一次,松开复位)。 */
  private var largePayloadHoldLogged = false

  /**
   * 2026-09-20:冻结 episode 闸住第二枪时的取证日志是否已打过(每 episode 一次,防每评估刷屏)。
   *
   * **为什么必须打**:水位急救是唯一一条「静默生效」的路径——被闸住时日志里什么都没发生,真机复盘
   * 无法区分「闸生效了」和「ABR 根本没在评估」(本次 144p 锁死复盘就吃过这个亏:240p 候选被
   * [SabrAbrMemory.isTrialFailBlocked] 静默 continue,整段日志一片安静)。一行一 episode,足够取证。
   */
  private var freezeEpisodeSuppressLogged = false

  /**
   * 2026-09-20(C1「跟着服务端走」):**服务端实际推来的视频 itag 集合**,由 [DefaultSabrChunkSource] 每次
   * getNextChunk 从 fetcher 同步。
   *
   * 依据(r2019 真机):材料会话的供流格式**绑定在浏览器那一场会话上** —— 服务端只推 itag=251(Opus 音频)/
   * 396(360p AV1)(=浏览器 Auto 选的),而我们选 140/315;交集空 ⇒ 我们的档从不被初始化 ⇒
   * `no seg 0 [fmt=null]` 无限循环。**能选的只有服务端愿意给的**,所以候选必须收在这个集合内。
   *
   * 三条防线:①空集合 = 还没收到 FORMAT_INIT → 不收窄(冷启动照常);②集合与本组**无交集** = 数据异常或
   * 组不对 → 不收窄(否则会把候选清空成死锁);③自纠正:pot-less / 非材料会话里服务端推的就是我们的档
   * ⇒ 集合≈我们的档 ⇒ 行为不变。
   */
  @Volatile private var serverServedItags: Set<Int> = emptySet()

  fun noteServerServedItags(itags: Set<Int>) {
    serverServedItags = itags
  }

  /** 2026-08-31:顶档 stall 冷却的跳过日志是否已打过(每 selection 实例一次,防每 chunk 刷屏)。 */
  private var topTierStallBlockLogged = false

  /** P11-153:试探被「超容量」拒绝的一次性日志(每实例一次,防每 chunk 刷屏)。 */
  private var trialOverCapacityLogged = false
  /** P11-193:升档被「缓冲地板」按住的一次性日志(每实例一次,防每评估刷屏)。 */
  private var climbBufferFloorLogged = false

  /** P11-194:顶档 ×1.1 sustained 闸拒绝的一次性日志(每实例一次)——这道闸此前无日志可验收。 */
  private var topTierGateRefusedLogged = false

  /** P11-237:est 滞回降档被「缓冲标准」拦下的一次性日志(不再 hold 时复位)。 */
  private var downgradeHoldLogged = false

  /** P11-237:最近一次评估里「本档被缓冲标准守住」——供 `sel=` 行日志取证(见 [downgradeHeldByBufferNow])。 */
  private var lastDowngradeHeldByBuffer = false

  // ── P11-300(2026-10-28 真机):持续不足超时后解除「缓冲够就不降档」 ─────────────────────────
  // 真机 23:03:00:`est=6301K < need`,但 `bufS=5s` 之前一直因 ≥8s 地板不降;降档时 roundTrip=16910ms,
  // 新档首段 8.2s 后才到 ⇒ 看门狗判死。切档本身要 2×往返,缓冲 hold 必须有时间上限。
  private var shortfallSinceMs = 0L
  private var shortfallTierItag = -1
  private var shortfallReleaseLogged = false

  /** P11-300:试探被「sustained 有值但不足」拒绝的一次性日志(每实例一次)。 */
  private var sustainedTrialRefusedLogged = false

  /** P11-306:服务端 pacing 证据解除 sustained 否决的一次性日志(证据消失时复位)。 */
  private var pacingOverrideLogged = false

  /** P11-326:高档(≥1440p)升档被稳定闸挡下的一次性日志(每实例一次)。 */
  private var stableUpshiftGateLogged = false

  /** P11-331:健康缓冲下挂死证据被 hold 的一次性日志(挂死窗口消失时复位)。 */
  private var silenceHangHeldByBufferLogged = false

  /** P11-195:判据②被「天花板守卫」挡下的一次性日志(每实例一次)——否则钉在低分辨率又是一段安静。 */
  private var familyCeilingGuardLogged = false

  /** P11-200:「档位实需」被实测交付码率校准过的一次性日志,按 itag 去重(否则每评估刷屏)。 */
  private val tierNeedCalibratedLogged = mutableSetOf<Int>()

  /** P11-247:「初次」借同族实测比例折算过的一次性日志,按 itag 去重。 */
  private val borrowedNeedLogged = mutableSetOf<Int>()

  /** 2026-09-01 满缓冲试探:本实例见过的最高缓冲水位(us)——试探水位线 = max(地板, 0.8×此值)。 */
  private var maxObservedBufferedUs = 0L

  /** P11-219:起播期「从未缓冲过 ⇒ 不做水位急救」的抑制日志每实例只打一次。 */
  private var startupNoBufferHoldLogged = false

  /**
   * 2026-09-01 满缓冲试探:最近一次升档是否试探批准——降档离开该档时据此记失败冷却 + 熔断判定用。
   * (试探失败冷却本体在 [SabrAbrMemory],跨重载有效——实例字段会被看门狗重载洗掉,21:13 真机案例。)
   */
  private var lastUpgradeWasTrial = false

  /**
   * P11-326:挂死期间唯一的评估点(Media3 `ChunkSampleStream.reevaluateBuffer` 周期性调到这里)。
   *
   * 判据只看「这段请求来不来得及在缓冲见底前落地」,不看平均带宽(抖动期的 est/cap 都是断流前的旧值):
   * - `eta > runway×0.8` ⇒ 按当前速率到缓冲耗尽也拉不完这一段;
   * - 首字节后静默 ≥3s 且 runway ≤12s ⇒ 硬挂死,ETA 已失效(此时 fetcher 的 ETA 返回 -1)。
   * 命中 → 置 [pendingForcedStarvation] 并返回 true:取消在途段后 loader 重新 getNextChunk,
   * 选择类把该标志视同 P11-178 `silenceHang`(真饿证据),走既有 buffer-critical 降档路径。
   *
   * 边界:一次饥饿一枪 + 4s 最小间隔(防连降到底);缓冲恢复到急救线以上复位 episode。
   * 与 P11-305 让路互补——让路前提是「ETA 小且仍在收字节」,这里要求「来不及落地」。
   */
  override fun shouldCancelChunkLoad(
    positionUs: Long,
    loadingChunk: Chunk,
    queue: MutableList<out MediaChunk>,
  ): Boolean {
    // 父类(AdaptiveTrackSelection)没有 override 该方法,接口默认实现恒 false(media3 1.10),
    // 故这里不调 super,全部判据在本类内表达。
    // 音频组(无 height 语义)不参与:只有视频轨的挂死才值得为它降档。
    if ((0 until length).none { getFormat(it).height > 0 }) return false
    // 起播期(本实例从未缓冲过)不做强制降档:首包偶发慢是常态(P11-160/219),自救归 25s 起播看门狗。
    if (maxObservedBufferedUs <= 0L) return false
    val startUs = loadingChunk.startTimeUs
    if (startUs == C.TIME_UNSET || positionUs == C.TIME_UNSET) return false
    val runwayMs = (startUs - positionUs) / 1000L
    if (runwayMs <= 0L) return false
    val meter = bandwidthMeter as? SabrBandwidthMeter ?: return false
    val etaMs = meter.getInFlightVideoEtaMs()
    val silenceMs = meter.getInFlightVideoSilenceMs()
    val elapsedMs = meter.getInFlightVideoElapsedMs()
    // 只在缓冲接近急救线时才动手(两条腿同一门槛):缓冲还厚时给慢滴机会,别为一段在途数据
    // 提前丢掉已下载字节;真到 12s 才开始算「来不来得及」,仍比 8s 看门狗早一个评估窗口。
    if (runwayMs > FORCED_STARVE_MAX_RUNWAY_MS) return false
    // P11-329:ETA 腿必须有最小观察窗口。请求刚发出 1~2s 时 TCP 还在慢启动,速率只有 1~1.5Mbps,
    // 拿它算 ETA 会得到 29~77s 的假象 ⇒ 1440p/2160p 被误降到 480p、再爬回来(dev.r2326 真机)。
    // 硬挂死(首字节后静默 ≥3s)是独立证据,不受此窗口限制。
    // ── P11-385(2026-12-26 真机):大段在途时 ETA 只能证明「还没快起来」,不能证明「供不上」───
    // 2160p 一笔响应的视频载荷 10~46MB(真机 20:33:19 是 33.6MB)。请求头 5s 只读到 0.75MB
    // (1.25Mbps,服务端铺量/TCP 爬坡期),ETA 按这个速率外推到 210s ⇒ 命中「来不及落地」
    // ⇒ 取消在途 + 降 1440p;而同一笔响应 23s 后读完 46MB(≈16Mbps),新档 seg 不在本地还要
    // 重拉 18s ⇒ 画面卡死。全量校核(389 份日志 / 57 次强降档):本判据只挡 5 次 ——
    //   12-13 12:25:28、12-13 12:28:02、12-26 10:32:11、12-26 20:27:29、12-26 20:33:19,
    // 全部 4K 大段;其中 4 次此后 60s 内没有 BUFFERING/stall(降档本可省),第 5 次(20:33:19)
    // 的卡顿正是这次取消引发的换档重拉。其余 52 次(含 720p/1080p 的慢链路真饿)判据不变。
    // 边界:只挡 ETA 腿;静默 ≥[FORCED_STARVE_SILENCE_MS] 的硬挂死照旧;**缓冲真要见底**
    // (runway < [FORCED_STARVE_LARGE_MIN_RUNWAY_MS])时也不再等 —— 那一枪是救急不是评估。
    val etaWouldFire = elapsedMs >= FORCED_STARVE_MIN_ELAPSED_MS &&
      etaMs >= 0L && etaMs * 1000L > runwayMs * FORCED_STARVE_ETA_PERMILLE
    val inFlightExpected = meter.getInFlightVideoExpectedBytes()
    val inFlightRead = meter.getInFlightVideoReadBytes()
    // 只在「ETA 腿本来会开枪」时才谈按住:elapsed<5s 的评估原判据自己也不会开枪,
    // 那时打 held 是纯噪音(真机 dev.r2468 21:00~21:12 十条 held 全是 elapsed<2.3s 的空转)。
    val largePayloadHold = etaWouldFire &&
      inFlightExpected >= FORCED_STARVE_LARGE_PAYLOAD_BYTES &&
      inFlightRead >= 0L && inFlightRead * 4L < inFlightExpected &&
      elapsedMs < FORCED_STARVE_LARGE_OBSERVE_MS &&
      runwayMs >= FORCED_STARVE_LARGE_MIN_RUNWAY_MS
    if (largePayloadHold && !largePayloadHoldLogged) {
      largePayloadHoldLogged = true
      Log.i(
        "YtSabrAbr",
        "forced downgrade held (large in-flight payload, P11-385): " +
          "expected=${inFlightExpected / 1024 / 1024}MB read=${inFlightRead / 1024}KB " +
          "(${inFlightRead * 100L / inFlightExpected}%) elapsed=${elapsedMs}ms < " +
          "${FORCED_STARVE_LARGE_OBSERVE_MS}ms runway=${runwayMs}ms eta=${etaMs}ms — " +
          "大段前几秒速率不足以判饿,等进度/观察窗口",
      )
    } else if (!largePayloadHold) {
      largePayloadHoldLogged = false
    }
    val etaStarves = etaWouldFire && !largePayloadHold
    val silentStarves = silenceMs >= FORCED_STARVE_SILENCE_MS
    if (!etaStarves && !silentStarves) return false
    val currentHeight = getFormat(selected).height
    val nowMs = SystemClock.elapsedRealtime()
    if (forcedStarvationEpisodeActive) return false
    val hasLower = (0 until length).any {
      getFormat(it).height in 1 until currentHeight && !isTrackExcluded(it, nowMs)
    }
    if (!hasLower) return false
    if (lastForcedCancelElapsedMs != 0L &&
      nowMs - lastForcedCancelElapsedMs < FORCED_CANCEL_MIN_INTERVAL_MS
    ) {
      return false
    }
    pendingForcedStarvation = true
    forcedStarvationEpisodeActive = true
    lastForcedCancelElapsedMs = nowMs
    if (!forcedDowngradeLogged) {
      forcedDowngradeLogged = true
      Log.i(
        "YtSabrAbr",
        "forced downgrade trigger (starvation, P11-326): itag${itagOf(getFormat(selected))}" +
          "(${currentHeight}p) runway=${runwayMs}ms elapsed=$elapsedMs eta=$etaMs silence=$silenceMs(" +
          (if (etaStarves) "eta>runway×${FORCED_STARVE_ETA_PERMILLE / 1000.0}" else "silent-hang") +
          ") bps=${meter.getInFlightVideoDeliveryBps() / 1000}K → cancel in-flight + re-evaluate",
      )
    }
    return true
  }

  override fun updateSelectedTrack(
    playbackPositionUs: Long,
    bufferedDurationUs: Long,
    availableDurationUs: Long,
    queue: MutableList<out MediaChunk>,
    mediaChunkIterators: Array<MediaChunkIterator>,
  ) {
    val nowMs = SystemClock.elapsedRealtime()
    // 无分辨率信息的组(音频等)没有 height 语义 → 退化交给父类按码率选档。
    if ((0 until length).none { getFormat(it).height > 0 }) {
      super.updateSelectedTrack(
        playbackPositionUs, bufferedDurationUs, availableDurationUs, queue, mediaChunkIterators,
      )
      selected = super.getSelectedIndex()
      return
    }
    // 2026-08-30 水位急救降档:水位 <8s 且两次评估间仍在回落/持平(排除起播/重填期的短暂低点,那时水位
    // 在涨)、且过了升档宽限 → 水位下降本身就是最好的降档证据(供给持续低于当前档消耗),无视 est 直接
    // 降到下一个低分辨率档。逐级一步一档:降到可持续档后缓冲回 8s 以上自动停。
    // ── P11-151(b,2026-09-20):**健康缓冲提前解除降档冷却** ────────────────────────────────
    // 22:00 真机:一次降档把 720p 锁了 180 秒(墙钟、跨重载),而当时缓冲有 25~28 秒 ⇒ 画面钉在 144p。
    // 冷却的本意是「该档扛不住」;缓冲既已回到 [EARLY_CLEAR_BUFFERED_US] 且实测带宽超过该档声明码率
    // ×1.1,就没有理由继续等 —— 提前解除并留一行日志(便于验收)。
    // ── P11-188(2026-09-27 真机 `logs_live_20260927_201351`):**只解降档/试探失败那一格** ──────
    // [SabrAbrMemory.clearTrialFail] 不再顺手清 stall 到达档冷却(P11-178 拆格时漏掉的半边)。
    // 那场 9 次整场重载,每一次都紧跟一条 `cooldown cleared early`:stall 刚写下 90s 冷却,重载后
    // 4~5s 就被本判据清成 0 ⇒ ABR 爬回 2160p ⇒ 69~90s 后再饿死。本条判据在**重载后天然成立**
    // (起播档 720p 只要 1.5Mbps,链路 23Mbps ⇒ 4 秒回填到 24s;est 同源虚高,`meas=1414K` 时
    // `est` 报 23861K),拿它给 stall 冷却翻案等于让冷却永远活不过 5 秒。详见该函数注释。
    if (bufferedDurationUs >= EARLY_CLEAR_BUFFERED_US) {
      val estNow = bandwidthMeter.getBitrateEstimate()
      for (i in 0 until length) {
        val f = getFormat(i)
        // P11-188:判据用 [SabrAbrMemory.isDowngradeFailBlocked](只查降档那一格)—— 用两格合一的
        // isTrialFailBlocked 会在「只有 stall 冷却」时条件恒真,每次评估刷一行且日志说「→ 0」却清不动,
        // 真机刷了 89 条。条件与动作现在同格,打印一次即真清、下轮不再进。
        if (f.height > 0 &&
          SabrAbrMemory.isDowngradeFailBlocked(f.height) &&
          estNow >= f.bitrate * 11 / 10
        ) {
          Log.i(
            "YtSabrAbr",
            "cooldown cleared early: ${f.height}p " +
              "(bufS=${bufferedDurationUs / 1_000_000}s est=${estNow / 1000}K ≥ " +
              "declared=${f.bitrate / 1000}K×1.1, remain=" +
                "${SabrAbrMemory.downgradeFailBlockedRemainSec(f.height)}s → 0)",
          )
          SabrAbrMemory.clearTrialFail(f.height)
        }
      }
    }
    val currentHeight = getFormat(selected).height
    // 2026-09-01 满缓冲试探:先留上一评估的水位(试探用「升穿水位线」判定,防首填单调期骑线常真误触发)
    val prevBufferedUsForTrial = prevEvalBufferedUs
    // ── P11-239(2026-10-10 手机真机 `logs_live_20261010_151809.log`;用户口径「**先与其他对齐,
    // 只保留冲顶失败二次升档的坎**」):**顶档水位急救阈值 20s 撤回,与所有档共用 8s** ──────────────
    // 9/6 的 B1(8s→20s)立论是「SABR 串行管道下急救要提前一个完整循环(评估盲窗 + staged 积压 +
    // 替换段传输 ≈ 26s 最坏线)」,但它与**补货线**撞了:补货线 = `max(10s, 1.5×往返+3s)`(P11-197,
    // **与档位无关**),顶档往返常态 5~9s ⇒ 补货线只有 11~17s ⇒ **只要往返 < 11.3s,补货线就恒 < 20s**。
    // 4K 缓冲是锯齿(下沿 ≈ 补货线、上沿 = 下沿 + 一笔响应带回的段量),而 ABR 评估**只发生在锯齿低点**
    // (loader 只在低点醒来要段)⇒ 20s 线落在锯齿内部 ⇒ **每个补货周期判一次「饿」**。
    // 同场同机实证(§43.8):1440p 锯齿低点 11.5s **> 8s** ⇒ 全程零降档;2160p 锯齿低点 10.9s
    // **< 20s** ⇒ 升上去 13s 就被判饿降回,还顺带打 180s 顶档冷却。
    // 撤回后顶档与低档同一条线(8s),锯齿低点(≥11s)落在线上 ⇒ 只有**补货真失败**(水位仍往下掉)
    // 才急救。§39.6 当年要防的「8s 在串行管道里来不及」已由后续几轮补掉:P11-188(实测未知 ⇒ 闸不
    // 成立)、P11-200(基准改实测交付码率)、P11-203(闸加「水位 ≥ 2×往返」的交付节奏腿)——B 闸不会再
    // 在往返慢时错误 suppress,故 8s 的提前量够用。
    // **顶档独有的差别此后只剩「冲顶失败后二次升档的坎」**(用户明确保留):`excludeTrack(顶档,180s)`
    // (§17)+ `downgrade fail cooldown 90s` + `canUpgrade` 的「降档后缓冲 ≥30s」+ 顶档 sustained×1.1 闸
    // + 顶档升档地板 20s(P11-225)。全部原样,本轮一条未动。
    val criticalBufferedUs = DOWNGRADE_BUFFERED_US
    // 2026-09-01 试探熔断(trial abort,21:14 真机案例):试探是自己批准进去的,亏空要能秒退——
    // 缓冲 <15s 且仍在下漏时无视 [criticalBufferedUs] 阈值与 5s 宽限立即降档。1440p 级亏空(~9M/s)下
    // 20s 缓冲 1-2s 穿底,5s 宽限+阈值来不及救(bufS=0s 才触发)。宽限仅 2s(一个评估循环)。
    val trialAbort = lastUpgradeWasTrial &&
      bufferedDurationUs < TRIAL_ABORT_BUFFERED_US &&
      nowMs - lastUpgradeElapsedMs >= TRIAL_ABORT_GRACE_MS
    // 2026-09-03 缓冲读数塌方守门:水位衰减的物理上限=墙钟(播放消耗 1s/s),SABR 服务端
    // bufferedRange 周期性 reset(own-range-null 家族)会让读数 ~40-45s 周期塌到 9.9s/0s 地板——
    // 23:44:15 真机:17s 零 fetch、播放 17s,bufS 48.8→0.0,buffer-critical 误降 1080p→720p +
    // 180s 冷却钉死低档。两次评估间水位跌幅 > 墙钟 + 余量 → 读数塌方非真饿,本轮水位降档跳过
    // (试探熔断同源误判一并拦);下轮衰减速率恢复 ≤1s/s 自然放行,真饿最多晚一轮急救。
    val evalGapUs = (nowMs - prevEvalElapsedMs) * 1000
    val bufferCollapseArtifact = prevEvalBufferedUs >= 0 && evalGapUs > 0 &&
      prevEvalBufferedUs - bufferedDurationUs > evalGapUs + BUFFER_COLLAPSE_MARGIN_US
    if (bufferCollapseArtifact) {
      Log.i(
        "YtSabrAbr",
        "buffered-range collapse artifact ignored: bufS=${prevEvalBufferedUs / 1_000_000}s→" +
          "${bufferedDurationUs / 1_000_000}s in ${evalGapUs / 1_000}ms " +
          "(readout reset, not starvation)"
      )
    }
    // 2026-09-20 冻结 episode(见类头):水位回到阈值以上 = 这段饥饿结束,清位——下次跌破才重新开一段,
    // 期间(含持续下漏)不再开第二枪。**不做任何时长累加**:整段饥饿只记一次,与它持续多久无关。
    // ── P11-178(2026-09-23 TV 真机 `logs_live_20260923_233549`):**零字节挂死本身也要算供给证据** ──
    // 那场 1440p:23:33:48 满缓冲(47.6s)→ 42s 零 fetch(满缓冲停拉)期间**一次评估都没有** → 23:34:30
    // 唯一一次评估 `bufS=9.9s` 只比 8s 水位线高 0.9s(不开枪)、`est=10568K` 被前段突发撑高(est 滞回也不
    // 降)→ rn=27 零字节静默 8s → 静默超时 → 重试 rn=28 **17.3s 才吐字节**(13.7M/6.35Mbps)→ 缓冲漏光
    // → 23:34:51.9 `stall detected … buffered=20%` → 整场重载(黑屏 35s,而 rn=28 落地只差 4s)。
    // 缺口是结构性的:评估只在 `getNextChunk` 发生,挂死时 chunk source 正阻塞在 `open()` 里(本场
    // 23:34:30→23:34:52 零评估);等重试把字节吐回来,est 已被那笔 6.35Mbps 重新撑起、`meas` 也「够」
    // 了 ⇒ 挂死证据被抹平,下一次评估照样不降档。
    // 故:把「本档最近零字节挂死过」当作**独立的一条供给证据**(fetcher 按 itag 记,选择类读)——
    //   · 它视同跌破水位线(挂死期间水位读数还会抖动上跳,故同时免掉「两次评估间仍在回落/持平」这条);
    //   · 它**不**受 P11-168/177 那道带宽闸否决:闸的判据(est/meas ≥ 声明×余量)恰恰会被「挂死后重试
    //     成功」这笔样本喂真,而「8s 零字节 + 17.3s 才交付」本身就是本档不可持续的直接证据——那道闸防的
    //     是「排空段/切轨丢缓冲」这类假饿,不是真挂死。
    // 仍然一次只降一档:不受影响的 [freezeEpisodeActive](一段饥饿一枪)与 5s 升档宽限照旧生效。
    // 证据窗口取 20s:评估最早发生在静默超时后(重试成功即评估),最长也不会拖过一轮饥饿——期间水位
    // 若真见底,8s 那条判据本来就会接管,不依赖本窗口。
    val nowWallMs = System.currentTimeMillis()
    val silenceHangWallMs = (bandwidthMeter as? SabrBandwidthMeter)
      ?.getLastSilenceHangWallMs(itagOf(getFormat(selected))) ?: 0L
    val silenceHangRaw = silenceHangWallMs > 0L &&
      nowWallMs - silenceHangWallMs in 0 until SILENCE_HANG_EVIDENCE_MS
    // ── P11-331(2026-11-14,历史 304 份日志校核)──────────────────────────────────────────────
    // P11-178 的挂死证据旧口径**无条件**绕过缓冲标准 ⇒ 健康缓冲也会被一笔挂死降档。
    // 历史 32 次 silenceHang=true 降档:15 次缓冲<8s、3 次 10~11s,其余约 14 次在 **15~41s**
    // (30s 1440→1080、32/38s 720→480、41s 1080→720、33s 480→360、20s 2160→1440…),
    // 且挂死请求多数是媒体段(非 init)。真机 dev.r2329 22:01:31 是 30s 缓冲被 init 挂死降回 1080p。
    // 新口径:缓冲**健康时不降档**;读数无效(-1)无法证明健康,保留原行为。
    // 12s 门槛覆盖历史全部 <8s/10~11s 场次(含 P11-178 原始 9.9s 案例),并剔除 ≥15s 的误降。
    val silenceHang = silenceHangRaw &&
      (bufferedDurationUs < 0L || bufferedDurationUs < SILENCE_HANG_MAX_BUFFER_US)
    if (silenceHangRaw && !silenceHang && !silenceHangHeldByBufferLogged) {
      silenceHangHeldByBufferLogged = true
      Log.i(
        "YtSabrAbr",
        "silence-hang downgrade held (healthy buffer, P11-331): bufS=" +
          "${bufferedDurationUs / 1_000_000}s ≥ ${SILENCE_HANG_MAX_BUFFER_US / 1_000_000}s — " +
          "一笔挂死不构成降档证据,交给常规 est/水位判据",
      )
    } else if (!silenceHangRaw) {
      silenceHangHeldByBufferLogged = false
    }
    // ── P11-326(2026-11-14 TV 真机):「正在挂死/来不及落地」同属真饿证据 ─────────────────────
    // shouldCancelChunkLoad 在挂死期间命中后置位,这里消费一次。语义与 silenceHang 完全一致:
    // 免「读数无效不算饿」、免 P11-168/177 的 est/meas 抑制闸。区别只是证据发生在**当前**而非事后
    // (P11-178 那条要等重试成功那一刻才读得到,而那时缓冲往往已经漏光)。
    val forcedStarvation = pendingForcedStarvation
    pendingForcedStarvation = false
    val starvationEvidence = silenceHang || forcedStarvation
    // ── P11-188(2026-09-27 真机 `logs_live_20260927_210358`):**读数无效不算「水位低」** ──────────
    // 20:58:33.390 出现 `bufS=-1.0`(media3/SABR own-range-null 家族给的无效读数),旧口径下
    // `-1 < criticalBufferedUs` 直接开了一枪水位急救(2160p→1440p),紧接着 `top-tier cooldown 180s`
    // + 服务端 `sleeping backoff 2000 ms`,切轨开销把剩余供给吃光 → 20:58:39 `stall detected`。
    // 读数无效 = **没有证据**:既不能证明水位低、也不能证明水位够 —— 交给 ④ 的 est 滞回路径
    // (它不看水位),水位急救不开枪。
    // 零字节挂死(silenceHang)是**独立**证据(fetcher 按 itag 记的墙钟),不受本判定影响;
    // 试探熔断(trialAbort)本身依赖水位读数,读数无效时一并失效(否则 -1 恒 < 15s 会误熔断)。
    val bufferReadoutValid = bufferedDurationUs >= 0L
    val belowCriticalUs = starvationEvidence ||
      (bufferReadoutValid && (bufferedDurationUs < criticalBufferedUs || trialAbort))
    if (!belowCriticalUs) {
      freezeEpisodeActive = false
      // P11-326:缓冲回到急救线以上 = 这段饥饿结束,下一次强制取消重新允许。
      forcedStarvationEpisodeActive = false
      forcedDowngradeLogged = false
      freezeEpisodeSuppressLogged = false
    } else if (freezeEpisodeActive && !bufferCollapseArtifact && !freezeEpisodeSuppressLogged) {
      freezeEpisodeSuppressLogged = true
      Log.i(
        "YtSabrAbr",
        "freeze episode: bufS=${bufferedDurationUs / 1_000_000}s held at " +
          "${getFormat(selected).height}p — water-level downgrade suppressed " +
          "(one step per starvation episode)",
      )
    }
    // ── P11-219(修复①):**起播期不做水位急救** ──────────────────────────────────────────────
    // 起播时 `buffered == 0` 是**必然状态**(一段都还没下完),它不构成「供给不足」的证据。
    // 真机 dev.r2160(`logs_live_20261009_114649.log`)实证那一枪的代价:
    //   11:44:05.735  `buffer-critical downgrade: bufS=0s itag247/720p → 480p`
    //   11:44:05.735  `downgrade fail cooldown: 720p excluded 90s`
    // ⇒ **中间层被关掉 90 秒** ⇒ 此后降档只能挑"下一个未排除的档"(跨级跳 1080p→480p)、升档多爬一级,
    // 用户体感「清晰度来回跳」。判据用「本实例是否曾缓冲过」([maxObservedBufferedUs],已有字段):
    // 从没缓冲过 ⇒ 不算低水位,等首段(起播的自救归 25s 启动看门狗)。
    // **silenceHang 例外**:零字节挂死是**独立证据**(fetcher 按 itag 记的墙钟),与水位无关 ⇒
    // 起播期真挂死(20s 零字节)照旧允许降档自救。
    val lowBufferIsEvidence = maxObservedBufferedUs > 0L || starvationEvidence
    if (!lowBufferIsEvidence && belowCriticalUs && !startupNoBufferHoldLogged) {
      startupNoBufferHoldLogged = true
      Log.i(
        "YtSabrAbr",
        "water-level rescue held (startup, P11-219): bufS=${bufferedDurationUs / 1_000_000}s " +
          "从未缓冲过 ⇒ 等首段(不算低水位)",
      )
    }
    // ── P11-312(A):普通降档后的水位急救宽限 ────────────────────────────────────────────────
    // 历史校核(§72.6,336 份日志):现行判据下 29 次 `buffer-critical → 360p` 里 15 次(52%)是过度降档,
    // 失败链固定为「720→480 普通降档 → 新档 0 段/meas 未知 → 缓冲<8s → 再降 360」,两次降档多数 <2s。
    // 切档本身会丢旧档缓冲(`cleanup dropped formats=[旧档]`),这一枪的“低水位”不是新档供给不足。
    // **只挡水位急救这条快速通道**:同一次评估里的 est 降档(C 路径)照常跑;真挂死(silenceHang)、
    // 试探熔断(trialAbort)不受影响;8s/25s 看门狗仍是最终兜底。
    val sinceLastDowngradeMs =
      if (lastDowngradeElapsedMs == 0L) Long.MAX_VALUE else nowMs - lastDowngradeElapsedMs
    val postDowngradeGrace = !starvationEvidence && !trialAbort &&
      sinceLastDowngradeMs < DOWNGRADE_AFTER_DOWNGRADE_GRACE_MS
    if (postDowngradeGrace && belowCriticalUs && !postDowngradeGraceLogged) {
      postDowngradeGraceLogged = true
      Log.i(
        "YtSabrAbr",
        "water-level rescue held (post-downgrade grace, P11-312): bufS=" +
          "${bufferedDurationUs / 1_000_000}s, last downgrade ${sinceLastDowngradeMs}ms ago < " +
          "${DOWNGRADE_AFTER_DOWNGRADE_GRACE_MS}ms — 切档丢缓冲不算新档供给不足",
      )
    } else if (!postDowngradeGrace) {
      postDowngradeGraceLogged = false
    }
    val bufferCritical = lowBufferIsEvidence &&
      (!bufferCollapseArtifact || forcedStarvation) &&
      belowCriticalUs &&
      !freezeEpisodeActive &&
      !postDowngradeGrace &&
      (bufferedDurationUs <= prevEvalBufferedUs || starvationEvidence) &&
      (trialAbort || forcedStarvation ||
        nowMs - lastUpgradeElapsedMs >= DOWNGRADE_AFTER_UPGRADE_GRACE_MS)
    // P11-188:读数无效时保留上一次有效读数 —— 塌方守门(bufferCollapseArtifact)与试探水位线都以它
    // 为基准,把 -1 记进去会让下一轮拿「上次有效 → -1」当成一次塌方,污染判据。
    if (bufferReadoutValid) prevEvalBufferedUs = bufferedDurationUs
    prevEvalElapsedMs = nowMs
    if (bufferedDurationUs > maxObservedBufferedUs) maxObservedBufferedUs = bufferedDurationUs
    // C1:把候选收窄到「服务端真的会推的 itag」——**必须在水位急救降档循环之前算好**
    // (那道循环在下面 `if (bufferCritical)` 里,位置比主候选循环早;首版放它在主循环前 → 编译期
    //  Unresolved reference,CI 直接红)。三道防线见 serverServedItags 说明。
    //
    // ── P11-152(2026-09-20 r2042 TV 真机):**收窄只对「材料会话」生效** ─────────────────────
    // 这条收窄是给材料会话设计的(那种会话**只供浏览器那一场绑定的档**)。但它此前对所有会话生效,
    // 而普通会话(自造 / NewPipe)服务端**要什么给什么** ⇒ 收窄把梯子冻在「已经推过的档」上:
    //
    //   TV 日志 `logs_live_20260920_224027.log`:会话 14 轨含 1080p/1440p/2160p,`pushed=[139, 247]`
    //   ⇒ 集合只有 {139, 247} ⇒ 全程 `sel=5`(720p),而 `up=4` 说明它看得见上面 4 档却选不了;
    //   我们不去请求 1080p,服务端自然也不推它 ⇒ **永远解不开**。手机端「钉死 144p」同源。
    //
    // 故:仅当该视频在册会话里有材料会话([SabrStreamRegistry.hasMaterialSession])时才收窄。
    val materialSession = materialSessionProvider()
    val servedNow = serverServedItags + serverServedItagsProvider()
    val servedInGroup = if (!materialSession || servedNow.isEmpty()) null
      else (0 until length).filter { itagOf(getFormat(it)) in servedNow }.toSet()
    val restrictToServed = servedInGroup != null && servedInGroup.isNotEmpty()
    // P11-192:本轮的 served 收窄集给族候选计数用,并在此**先**做一次换组评估 ——
    // 必须在两条降档路径与主候选循环之前:它们都读 activeFamily 当比较器首关键字。
    evalServedInGroup = servedInGroup
    evalRestrictToServed = restrictToServed
    maybeSwitchFamily(nowMs)
    if (bufferCritical) {
      // ── P11-168:**带宽撑得住当前档时,低水位不是供给不足** ──────────────────────────────────
      // 真机 `logs_live_20260922_085959.log`(手机 `SwsvkhzYt5Y`):
      //   07:19:33.463  升到 1078p(`fetch rn=5 REAL 4094232B 892ms → 36Mbps`)
      //   07:19:33.494  `cleanup dropped formats=[247]` ← 切轨把 720p 的缓冲丢了
      //   07:19:34.255  `fetch rn=6 REAL 3328010B 718ms → 37Mbps`
      //   … 之后 39 秒零 fetch(满缓冲主动停拉的**排空段**)…
      //   07:20:12.888  `sel=0(1078p) bufS=3.0 **bw=12714K** → buffer-critical downgrade → 720p`
      //                 + `downgrade fail cooldown: 1078p excluded 90s`
      // 即:**带宽估到 12.7Mbps(当前档只要 1.06Mbps,12 倍余量)** 却因为「水位 3 秒」降档,还把 1078p
      // 门禁 90 秒 ⇒ 此后每轮升档撞同一堵墙 ⇒ 用户体感「带宽充足却钉在 720p」。
      // 水位急救降档的设计分工是「真饿归 est 滞回(required×0.85),水位是最后兜底」——
      // 既然**活跃 est 连当前档的全额声明码率都撑得住**,那低水位只可能来自
      // ①满缓冲主动停拉的排空段 ②刚切轨丢掉旧轨缓冲;这两种情况下降档**无益**,而门禁**有害**。
      // 故加这道带宽闸:est ≥ 当前档声明码率 ⇒ 本枪不开(真饿时 est 会跌破 required×0.85,由常规
      // 降档路径接管,反应并不比水位慢多少)。
      //
      // ── P11-177(2026-09-23,TV 发布版真机):上面那条闸门有**结构性盲区** ────────────────────
      // 真机 `logs_live_20260923_214024.log`(3.0.13-alpha.25,com.kirin.mt)一轮完整循环:
      //   21:36:13.447  `fetch rn=2 REAL 4265758B 4419ms → 7Mbps`(720p,est=7151K sus=10902K)
      //   21:36:13.586  `upshift reseed: est baseline → 3801810`(= itag303/1080p **声明值**)
      //   21:36:13.589  升 1080p 的请求发出 → **18 秒零字节挂死**
      //   21:36:27.982  `updateTrackSelection: sel 5(1080p) → 5(1080p)` ← 评估了但**不降档**
      //   21:36:31.592  `fetch rn=3 exception: timeout (fail=18002ms)` → evict
      //   21:36:39.611  `stall detected, auto-retry #1 … buffered=6%` → 整场重载 → 又爬同一档
      // 即:**升档重锚把 est 设成「恰好等于」新档声明值**(3801810),于是 `est >= 声明` 恒真 ⇒
      // 本闸必然 suppress;而常规 est 降档又要求 `est < required` —— 两条降档路同时被堵死,
      // 只剩 8s stall 看门狗整场重载,形成 60~90s 一轮的「连续重载且不降档」。
      // 新口径:闸门的判据必须是**「真给过多少」**——
      //   ①est 要留余量(≥ 声明 × [BUFFER_CRITICAL_GATE_MARGIN_PERMILLE]/1000)⇒ 刚重锚成声明值的
      //     那一刻不算「撑得住」;
      //   ②当前档的**实测吞吐**([SabrMediaFetcher.getMeasuredBitrateBps],按 itag 累计的真实采样)
      //     也必须 ≥ 声明。
      // ── P11-188(2026-09-27 真机 `logs_live_20260927_201351`):**实测未知(-1)不再放行** ──────
      // 旧口径把「采样不足」当成「实测覆盖」(meas <= 0 → true),于是闸只剩虚高 est 一条腿。那场
      // 552 次 suppress 里 **534 次 meas=未知**,而 `getMeasuredBitrateBps` 要求「段数 ≥3 且已解出
      // INIT metadata」—— 高档**恰恰最不满足**(它总在被切来切去、挂账段数攒不够)⇒ 这条腿结构性
      // 缺席,闸形同只判 est。改后:未知 = 证据不足 ⇒ 闸不成立 ⇒ 水位急救照常降档。
      // 代价说清:本闸原本防 P11-168 那种「切轨丢了旧轨缓冲」的假饿,改成不放行后**排空段也可能
      // 误降一档**;兜底是冻结 episode(一段饥饿只开一枪)+ 降出即记冷却 —— 一次切档的卡顿 vs 一次
      // 整场重载的 10~22s 黑屏,不对称,值得。
      // 满缓冲排空段(刚下完一整批,实测远高于声明)仍照旧不误降档。
      // ── P11-200:基准换成 [tierNeedBps](min(declared, 实测交付码率))──────────────────────────
      // `meas ≥ declared` 这条腿在**峰值声明**下结构性恒 false ⇒ 本闸整类失效(真机 33s 缓冲照降,
      // 见 §39.10.4)。换基准后:②的语义从「按名义速率交付」收窄为「**有实测证据**」——因为基准本身
      // 已取自 meas,再拿 meas 去比基准就成了自证;真正做区分的是①`estHasMargin`。
      // P11-188「未知 = 证据不足 ⇒ 闸不成立」原样保留:meas ≤ 0 时 need 退回 declared ⇒ measCoversTier
      // 仍为 false。
      val curBitrateForGate = tierNeedBps(getFormat(selected))
      val estForGate = bandwidthMeter.getBitrateEstimate()
      // 实测吞吐走带宽计已接线的 provider(DefaultSabrChunkSource.setMeasuredBitrateProvider →
      // fetcher.getMeasuredBitrateBps):选择类拿不到 fetcher,这条是既有且同源的通道。
      val measForGate = (bandwidthMeter as? SabrBandwidthMeter)
        ?.getMeasuredBitrateBps(itagOf(getFormat(selected))) ?: -1L
      val estHasMargin = estForGate >= curBitrateForGate.toLong() *
        BUFFER_CRITICAL_GATE_MARGIN_PERMILLE / 1000L
      // P11-188:未知(-1)与「低于声明」一视同仁 —— 都是「没有证据说明撑得住」,闸不成立。
      val measCoversTier = measForGate >= curBitrateForGate
      // ── P11-312(B):刚降档的新档 meas 未知 = 切换伪影 ───────────────────────────────────────
      // P11-188 的「未知 ⇒ 闸不成立」防的是「高档被切来切去、永远攒不够 3 段」;但历史校核(§72.6)
      // 35 次 360 降档里约一半发生在**刚降到 480p、新档只有 init/0 段**的时刻 —— 这个未知是切换本身
      // 造成的,不是链路没能力。故只对「**本档就是上次降档目标** 且距降档 ≤5s」的未知放行;
      // est 有余量 + 往返容得下缓冲两条照旧要过;试探熔断(trialAbort)不受豁免。超过窗口仍按 P11-188。
      val justDowngradedToCurrent = lastDowngradeTargetIndex == selected &&
        lastDowngradeElapsedMs != 0L &&
        nowMs - lastDowngradeElapsedMs < SWITCH_ARTIFACT_MEAS_GRACE_MS
      val measUnknownSwitchArtifact = !trialAbort && measForGate <= 0L && justDowngradedToCurrent
      val measEvidenceOk = measCoversTier || measUnknownSwitchArtifact
      // ── P11-203(2026-10-06 真机 `logs_live_20261006_164353`):**平均带宽够 ≠ 供得上** ────────────
      // 那场 4K(itag315,25.5M)连续三轮「爬到 4K → 水位漏光 → 8s 看门狗整场重载」,而每一轮降档都被
      // 本闸挡下:
      //   16:31:38  sel=0(2160p) bufS=16.1 est=31681K meas=29903K → suppress
      //   16:31:52  bufS=9.9 → fetch rn=67 往返 **7392ms**(33MB) → bufS=3.5
      //   16:32:03  `buffer-critical downgrade **suppressed** … bufS=3s est=31146K` ← 水位 3 秒仍不降档
      //   16:32:10  `stall detected @pos=1280217ms` → 整场重载
      // est/meas 都过了「≥ 25.5M×1.15」,但那**只是平均带宽**;同一时段本档自己的请求往返 4.6~7.4s,
      // 而水位只有 3s ⇒ 下一段结构性来不及落地,低水位就是**真饿**,闸的前提(「低水位来自排空/切轨」)
      // 被证伪。故闸多一条**交付节奏**腿:水位必须容得下**至少两次往返**(下一段在路上时手里还得有货)。
      // 证据来自 fetcher 按 itag 记的往返(成功=下载耗时、失败=计满,见 SabrMediaFetcher.getLastRoundTripMs);
      // 未知/过期(-1)按 P11-188 同向处理 —— 证据不足 ⇒ 闸不成立 ⇒ 水位急救照常降档。
      // 注意这条腿**只放宽降档**(永远不会多 suppress 一次),与 §39.2-(2)「闸不动」的结论不冲突:
      // 那里否掉的是「给刚切轨丢缓冲开例外」,这里补的是闸自己缺的一手证据(见 docs §39.12.4-(2))。
      val roundTripForGate = (bandwidthMeter as? SabrBandwidthMeter)
        ?.getLastRoundTripMs(itagOf(getFormat(selected))) ?: -1L
      val arrivalCoversBuffer = roundTripForGate > 0L &&
        roundTripForGate * ROUND_TRIP_RUNWAY_FACTOR <= bufferedDurationUs / 1000L
      // P11-178:本档刚零字节挂死过 ⇒ 这道闸不适用(闸防假饿;挂死是真饿,且挂死后重试那笔成功样本
      // 正好会把 est/meas 喂真,让闸误判「撑得住」)。理由详见上面 silenceHang 的证据注释。
      if (curBitrateForGate > 0 && estHasMargin && measEvidenceOk && arrivalCoversBuffer &&
        !starvationEvidence
      ) {
        Log.i(
          "YtSabrAbr",
          "buffer-critical downgrade **suppressed**(" +
            (if (measUnknownSwitchArtifact) "P11-312 switch artifact" else "P11-168/177") + "): " +
            "bufS=${bufferedDurationUs / 1_000_000}s " +
            "est=${estForGate / 1000}K ≥ 当前档 ${getFormat(selected).height}p@$curBitrateForGate" +
            "×${BUFFER_CRITICAL_GATE_MARGIN_PERMILLE / 1000.0} " +
            "(declared=${getFormat(selected).bitrate},P11-200 已校准) " +
            "meas=${if (measForGate > 0) "${measForGate / 1000}K" else "未知"}" +
            " roundTrip=${if (roundTripForGate > 0) "${roundTripForGate}ms" else "未知"}" +
            (if (measUnknownSwitchArtifact)
              " sinceDowngrade=${sinceLastDowngradeMs}ms(新档尚未攒够实测段,按切换伪影放行)"
            else "") +
            " → 带宽真撑得住,低水位来自排空/切轨而非供给不足(不降档、不门禁)",
        )
        // 不置 freezeEpisodeActive:这一枪根本没开,后续真饿时仍可急救。
      } else {
        var lower = -1
        var lowerHeight = -1
        for (i in 0 until length) {
          if (isTrackExcluded(i, nowMs)) continue
          if (restrictToServed && i !in servedInGroup!!) continue
          val f = getFormat(i)
          // 2026-09-01 VP9 粘性:同 height 多 codec 变体粘顶档 codec——水位急救降档(如 1440p→1080p)
          // 旧规则会选中 299(avc,码率更高),把 vp9→avc 跨 codec 换解码器引进降档路径。
          // ── P11-192:候选序改为「当前编码组 → 高度 → 顶档 codec」─────────────────────────────
          // 旧序把「同高度的另一个 codec 变体」当成免费选项(315 被冷却挡住就挑 401),每次饥饿都顺手
          // 换解码器。同族优先后,315 被冷却 → 退到族内 308(1440p);只有 [maybeSwitchFamily] 显式
          // 判本组不合适才换组。
          if (f.height in 1 until currentHeight &&
            (
              lower < 0 ||
                (inActiveFamily(f) && !inActiveFamily(getFormat(lower))) ||
                (inActiveFamily(f) == inActiveFamily(getFormat(lower)) &&
                  (f.height > lowerHeight ||
                    (f.height == lowerHeight && isTopCodecVariant(f) && !isTopCodecVariant(getFormat(lower)))))
              )
          ) {
            lower = i
            lowerHeight = f.height
          }
        }
        // ── P11-321(2026-11-11 23:25 真机):只跳相邻低档会把档位钉在「仍超供给」的一档 ──────
        // 23:22:22 `buffer-critical downgrade 1440p@13428288 → 1080p@9224875`,当时 est=5913K、
        // susRaw=6317K、最近两笔 bodyRate 5974K/5857K;切换段 1.6MB、实测 ~0.1MB/s,8s/12s 都落不了地,
        // 缓冲耗尽 → 8s 看门狗整场重载。触发条件(P11-240 缓冲唯一决定)不动,只改「降到哪一档」:
        // 相邻档若明显高于实测供给(>1.15×),改选「码率 ≤ 供给」的最高低档;否则保持相邻档。
        // 历史校核(299 份日志/去重 128 次可评估降档):严格口径只改 14 次,1 次真修复、1 次疑似误伤。
        // ── P11-332(2026-11-14,dev.r2330 真机):强制降档只下一档 ──────────────────────────────
        // P11-326 曾让强制降档用「本次在途实测速率」挑目标;但 5s 观察窗内的单笔速率仍会被慢启动/
        // 服务端 pacing 压低:22:24:08 `bps=706K` → 1080p 一步跳到 **240p**;22:27:19 `bps=597K`
        // → 再跳 240p,而同一时刻 est=12~15M、随后链路恢复到 7~9M、240p 白降。
        // 新口径:proactive 的强制降档**只降相邻一档**;深降留给缓冲真的 <8s 时的常规水位急救
        // (P11-321 fit-to-supply 原样保留),由它按 est/sus 选目标档。
        val inFlightDeliveryBps =
          (bandwidthMeter as? SabrBandwidthMeter)?.getInFlightVideoDeliveryBps() ?: -1L
        val forcedOneStep = forcedStarvation
        val supplyForTargetBps = if (forcedOneStep) {
          -1L
        } else {
          listOf(
            estForGate,
            (bandwidthMeter as? SabrBandwidthMeter)?.getSustainedBitrateEstimateRaw() ?: -1L,
          ).filter { it > 0L }.maxOrNull() ?: -1L
        }
        val target = if (!forcedOneStep && lower >= 0 && supplyForTargetBps > 0L &&
          getFormat(lower).bitrate >
          supplyForTargetBps * DOWNGRADE_TARGET_SUPPLY_MARGIN_PERMILLE / 1000L
        ) {
          var fit = -1
          var fitHeight = -1
          var lowest = -1
          var lowestBitrate = Int.MAX_VALUE
          for (i in 0 until length) {
            if (isTrackExcluded(i, nowMs)) continue
            if (restrictToServed && i !in servedInGroup!!) continue
            val f = getFormat(i)
            if (f.height !in 1 until currentHeight || f.bitrate <= 0L) continue
            if (f.bitrate <= supplyForTargetBps &&
              (
                fit < 0 ||
                  (inActiveFamily(f) && !inActiveFamily(getFormat(fit))) ||
                  (inActiveFamily(f) == inActiveFamily(getFormat(fit)) &&
                    (f.height > fitHeight ||
                      (f.height == fitHeight && isTopCodecVariant(f) && !isTopCodecVariant(getFormat(fit)))))
                )
            ) {
              fit = i
              fitHeight = f.height
            }
            if (f.bitrate < lowestBitrate) {
              lowestBitrate = f.bitrate
              lowest = i
            }
          }
          when {
            fit >= 0 -> fit
            lowest >= 0 -> lowest
            else -> lower
          }
        } else {
          lower
        }
        if (lower >= 0) {
          val current = getFormat(selected)
          val leavingIndex = selected
          val supplyNote = when {
            forcedOneStep -> " [P11-332 forced one-step, inFlight=" +
              "${inFlightDeliveryBps / 1000}K est=${estForGate / 1000}K]"
            target != lower -> " [P11-321 supply=${supplyForTargetBps / 1000}K, adjacent=" +
              "${getFormat(lower).height}p@${getFormat(lower).bitrate}]"
            else -> ""
          }
          Log.i(
            "YtSabrAbr",
            "buffer-critical downgrade: bufS=${bufferedDurationUs / 1_000_000}s " +
              "itag${current.id}/${current.height}p@${current.bitrate} → " +
              "${getFormat(target).height}p@${getFormat(target).bitrate} " +
              "silenceHang=$silenceHang(P11-178) " +
              "roundTrip=${if (roundTripForGate > 0) "${roundTripForGate}ms" else "未知"}(P11-203 交付节奏腿)" +
              supplyNote
          )
          selected = target
          lastDowngradeElapsedMs = nowMs
          lastDowngradeTargetIndex = target
          // P11-237:水位急救这一枪是真降档 ⇒ `sel=` 行的 hold 字段必须报 false(否则「hold=true 却降档」)。
          lastDowngradeHeldByBuffer = false
          // 2026-09-20 冻结 episode 置位:本段饥饿已用掉这一枪,水位回到阈值以上前不再开第二枪
          // (旧实现无此闸 → 一段饥饿内连降四档到地板,见类头)。
          freezeEpisodeActive = true
          markDowngradeFromTrial(nowMs, currentHeight)
          // P11-192:饥饿降档(含 silenceHang 挂死触发的这一枪)记一次「本族不可持续」——
          // 换组判据②的原料。按**族**记而非按 itag/高度:要判的是「VP9 这一族在本机撑不住」,
          // 而不是「2160p 这一档撑不住」;后者由既有的顶档冷却负责。
          noteFamilyFailure(codecFamilyOf(current), nowMs)
          // 2026-08-30 顶档定向冷却:从顶档(2160p)水位降下后把该顶档 excludeTrack 3 分钟,防
          // 「重填突发过门槛→升 4K→贴地漏光→又降」边缘横跳反复切档卡顿;只锁顶档,低档升降照常
          // (与已取消的全档冷却不同)。非顶档(可持续档)的急救降档不加冷却。
          if (currentHeight >= TOP_TIER_MIN_HEIGHT) {
            excludeTrack(leavingIndex, TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS)
            Log.i(
              "YtSabrAbr",
              "top-tier cooldown: itag${current.id}(${current.height}p) excluded " +
                "${TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS / 1000}s"
            )
          }
        return
        }
      }
    }
    // 带宽门槛:活跃传输 est(滑动窗口,含 gap/慢小样本)管「当前扛不扛得住」——降档用它,反应快。
    val effective = bandwidthMeter.getBitrateEstimate()
    // ── P11-237(用户口径「**缓冲时长是强制标准,缓冲够就不需要降档**」)────────────────────────
    // 病根(docs §41 真机 `logs_live_20261010_072808.log`):est 滞回(C 路径)是唯一**完全不看水位**
    // 的降档路径 —— 20s 活跃窗口跌破 `tierNeed×0.85` 就降档,哪怕缓冲 30s 且**在涨**:
    //   07:24:26.236  `downgrade 2160p → 1440p: est=19287K **sus=33014K** bufS=30s`
    // 4K 期逐笔复算:交付 ≈29.7Mbps vs 实需 ≈24.8Mbps、缓冲 25.7s→30.0s **净涨** ⇒ 供给够,判决错。
    // 同时 §42.2-(2):升进一档要求 `bufS ≥ max(20s/15s, 2×往返)`(升档地板 #6),守住同一个档却
    // 允许在任意水位被 est 打掉 ⇒ **升要垫子、守不要垫子**,两套标准。
    // 新口径:**守档地板 = max(本档水位急救线, 本档升档地板)** = 「爬上来要多少垫子,守住它就要多少
    // 垫子」。`bufS ≥ 守档地板` ⇒ 本档与全部低档候选都不因 est 被刷掉(比较器只向上取,`best` 因此
    // 不会落到当前档之下;升档闸 #0~#11 一条不动)。
    // ⚠ **本句已被 P11-240 取代**(见下):守档地板不再叠升档地板,只取本档水位急救线。
    // 出口仍在 A 路径:供给真崩时 est 会跌破 `tierNeed×1.15` ⇒ B 闸不 suppress ⇒ 水位急救在
    // 急救线(所有档统一 8s,P11-239 起)照常降档(§42.2-(6))。
    // 读数无效(`bufS=-1`):按 P11-188 明写的分工**放行**(那条注释原话:读数无效时水位急救不开枪,
    // 「交给 ④ 的 est 滞回路径(它不看水位)」)——若不慎也 hold,读数无效会变成两条路都走不了。
    // ── P11-240(2026-10-10 手机真机 `logs_live_20261010_155639.log`;用户拍板「① 守档地板对齐」)──
    // **守档地板 = 本档水位急救线(所有档 8s),不再叠本档升档地板。**
    // P11-237 原口径是「max(急救线, 升档地板)」(同一把尺子)。真机证明这条对顶档是**最后一处不对称**:
    //   15:54:29.232(dev.r2186)`sel=0 bufS=11.1 bw=14343K meas=18711K hold=false`
    //   → `downgrade 2160p → 1080p: est=14343K < need×0.85 = 18711K×0.85 = 15904K`
    // 那一刻 `bufS=11.1s` **远高于急救线 8s**(根本不算饿),却低于「升档地板 20s」(= P11-225 的顶档垫子)
    // ⇒ 守档闸放行、est 补刀。而 est 之所以塌,只是**一笔音频请求**按设计 fast-fail 超时(8.003s 零字节)
    // 砸进了 20s 窗口(同瞬间 4K 视频段 18.2MB 成功入队,同排 `cap=39367K`)——低档同样遇到这笔却不受伤,
    // 因为它们的门槛(`need×0.85`:1080p 2.39M / 1440p 6.9~8.0M)离塌陷后的 14.3M 还有 1.8~6 倍富余,
    // **只有 4K 的门槛 15.90M 落在它下方**(§45.7)。
    // 口径:**「缓冲够(≥ 本档急救线)就不降档」** —— 「升进这一档要多少垫子」与「当前算不算饿」是两个
    // 不同的问题,守档只回答后者。升档侧的 `max(15s/20s, 2×往返)` 地板一动不动(那是切换成本)。
    // 出口不变:水位跌破 8s 且仍在下漏 ⇒ 水位急救照常降档(§42.2-(6));读数无效(`bufS=-1`)仍放行
    // (P11-188 分工)。副作用:est 滞回(C)此后只在缓冲 < 8s 时才可能开火 —— 即「降档由水位唯一决定」。
    val downgradeHoldFloorUs = criticalBufferedUs
    val bufferHoldsCurrentTier = bufferReadoutValid && bufferedDurationUs >= downgradeHoldFloorUs
    lastDowngradeHeldByBuffer = bufferHoldsCurrentTier
    if (!bufferHoldsCurrentTier) downgradeHoldLogged = false
    // alpha.9Z(升档用持续带宽):突发速率 est 在重填缓冲期间会冲到 40-70M(2026-08-27 真机:一笔
    // 74Mbps 突发把 est 从 16M 抬到 40M 过 4K 门槛 → 升完必卡,pacing 有效供给只有 16-20M)。持续带宽
    // = 过去 60s 墙钟实际交付(SabrMediaFetcher.getSustainedBitrateEstimate),要求 ≥ 声明码率才许升。
    // 2026-08-31 改用原值(-1=证据不足**不回退**):旧 getSustainedBitrateEstimate 在冷启动把 -1 回退成
    // 被爆发样本撑高的活跃 est,sustained 闸门整体失效(720p 2 段爆发 33-58M 直接过 4K 门槛)。
    val sustained = (bandwidthMeter as? SabrBandwidthMeter)?.getSustainedBitrateEstimateRaw() ?: -1L
    // ── P11-306(2026-11-02 TV 真机,见 docs §71.9)──────────────────────────────────────────────
    // 服务端按档位供流时,est/sus/cap 全被封在「当前档消耗的 1.5~3×」(1080p 实测 sus 5~9M,
    // 手切 1440 同一网络 15~30M)。这条逐笔证据看的是「请求段是否每次提前到手 + 交付内容时长 ≥
    // 实际耗时」,不受墙钟均值稀释 ⇒ 只用来解除 P11-300-A 对**试探**的否决,不动其他闸。
    val serverPacedSpeedPermille =
      (bandwidthMeter as? SabrBandwidthMeter)?.getServerPacedSpeedPermille() ?: -1L
    if (serverPacedSpeedPermille <= 0L) pacingOverrideLogged = false
    // 2026-09-01 重填容量通道(修「Auto 满缓冲后结构性不升档」):effective 含被迫空转(alpha.9Z gap
    // 入账),满缓冲停闸 30-40s 后衰减到 ≈播放消耗码率(720p 玩出 ~3.4-4.5M 的 sus/bw 顶)——当前档
    // playing 时升档门 required > effective 被定点锁死,手动切 1440 却实测 14-24Mbps(12:05/12:12 真机)。
    // 本通道取每次成功请求的瞬时吞吐中位数(bytes/HTTP 耗时,不发请求不产生样本 → 满缓冲期不衰减,
    // 中位数抗 TCP 爬升/小段单笔噪声),仅喂**升档**判据与 effective 取大;降档仍走 effective(卡死不降
    // 防线不动)、4K 顶档 sus×1.1 闸不动(防 4K 死亡行军复发)。
    val capacityFloor = (bandwidthMeter as? SabrBandwidthMeter)?.getRefillCapacityEstimate() ?: -1L
    val upgradeEstFloor = if (capacityFloor > 0L) maxOf(effective, capacityFloor) else effective
    // 2026-08-30(声明口径修正,见类头):declared 现为 averageBitrate=真实平均消耗,
    // required = 裸声明;calib 采样折算(实测消耗/声明)机制整体取消。
    // alpha.9Z(升档滞回,防降档后横跳):带宽估计在档位临界值附近抖动时,无滞回会 308↔315 反复切轨
    // (每次切轨都要拉新 init 段,还丢已缓冲的高档数据)。升档要求 ①活跃 est ≥ 声明门槛
    // ②持续带宽 ≥ 声明门槛
    // ③降档后:缓冲 ≥30s 才许升(首次选档 lastDowngrade=0 不受此限,起播爬档不被卡)。
    // 2026-08-30(用户决策):**3min 升档冷却取消**——22:11-22:14 真机:急救降回 1080p 后缓冲已填满
    // 45s、门槛 12.7M 明明可升,却被冷却硬锁到 22:14:57,用户被迫手动切档。横跳防护由「缓冲 ≥30s
    // 才许升 + 升档后 10s 禁止 est 回降 + 重锚基线」承担,不再需要冷却。
    // 2026-08-31 冷启动锁档 10s(用户拍板):selection 实例创建 ≈ cap 释放重建(样本队列整体丢弃)
    // 时刻,重建窗口内连升两档=新档 init/段请求(带 2s 服务端 backoff)全挤进重灌期 → 视频轨永不
    // 激活 → 看门狗重载死循环(20:45 真机 pos=1569s 续播 3 轮,死亡窗口 8.8s)。实例创建后 10s 内
    // 禁升档,期满梯子自由爬(档内 ABR 切换不丢队列、无缝);原「首档豁免」取消,锁覆盖全部升档。
    val canUpgrade = nowMs - createdElapsedMs >= COLD_START_LADDER_LOCK_MS &&
      (lastDowngradeElapsedMs == 0L || bufferedDurationUs >= UPGRADE_MIN_BUFFERED_US)
    var best = length - 1
    var bestHeight = -1
    // 2026-09-01 满缓冲试探:最终选中的升档是否经试探放行(驱动 lastUpgradeWasTrial → 失败冷却)
    var bestIsTrial = false
    // 最高档(height 2160/4K)额外 sustained 门槛(2026-08-30 方案B→口径修正重标):4K 真平均就是
    // 实需,起步窄选期低档样本对 4K 无参考价值,且 4K 的 pacing 有效供给本就贴地 — 边缘反复获批/
    // 漏光/急救 → 315↔308 分钟级抖动。顶档要求 sustained ≥ declared×1.1(declared 已是真平均,
    // 1.1 挡的是 60s 均值口径下的 VBR 尖峰余量;千兆管道不受损,夜间塌方段 sus 8M 永不批 23M 的 4K)。
    val isTopTier = length > 1 && (0 until length).any { getFormat(it).height >= TOP_TIER_MIN_HEIGHT }
    // 2026-08-31 ②stall 重载记忆:起播期 stall 重载后冷却期内跳过顶档(SabrAbrMemory,跨重载单例)。
    val topTierStallBlocked = isTopTier && SabrAbrMemory.isTopTierStartupBlocked()
    // 2026-08-31 ①逐级爬:升档候选只允许「下一个更高分辨率档」(未排除轨中最小的、严格高于当前的
    // height;同 height 多 codec 变体全部放行)——爆发 est 误判的最坏后果从「一步到顶 4K」降为
    // 「多升一档」,真扛不住由滞回/水位急救接管。降档不在此限(放开全部低档一步落位的既有语义)。
    var nextUpgradeHeight = Int.MAX_VALUE
    for (i in 0 until length) {
      if (isTrackExcluded(i, nowMs)) continue
      if (restrictToServed && i !in servedInGroup!!) continue
      val h = getFormat(i).height
      if (h > currentHeight && h < nextUpgradeHeight) nextUpgradeHeight = h
    }
    // ── P11-286(升档 settle)──────────────────────────────────────────────────────────────
    // 真机 alpha.5 起播(§64):10s 冷启动锁一过,480→720→1080 连跳(目标档只有 init,media 还在途),
    // 播放器实际仍在 480p;每次切档解码器重配 + 旧档被清 → 13s/19.8s BUFFERING。
    // 升档前要求:①当前选中档已经真正交付过视频 media(lastDeliveredVideoItag,-2=通道未接线);
    // ②距上次升档 ≥ UPGRADE_SETTLE_MS。只挡 isUpgrade(普通+试探),降档/同档换 codec 不受影响。
    val lastDeliveredVideoItag =
      (bandwidthMeter as? SabrBandwidthMeter)?.getLastDeliveredVideoItag() ?: -2
    val selectedVideoItag = itagOf(getFormat(selected))
    val currentTierDelivered =
      lastDeliveredVideoItag == -2 || lastDeliveredVideoItag == selectedVideoItag
    val upgradeSettled = currentTierDelivered &&
      (lastUpgradeElapsedMs == 0L || nowMs - lastUpgradeElapsedMs >= UPGRADE_SETTLE_MS)
    // ── P11-295(起播梯子恢复老行为)──────────────────────────────────────────────────────────
    // 真机对照(§66):老 r2187/r2188 在同一台手机上,ABR 1.6s 内连跳 1080→1440,播放器在深缓冲下
    // 只解码 720→1440(中间档被 cleanup 丢掉、从未上屏),换档处零 BUFFERING;P11-286 的逐档 settle
    // 让每档都落地,反而把重配次数从 2 次变成 3–4 次。故:起播前 [STARTUP_RAMP_MS] 内,**非顶档**
    // 升档不套 settle,允许快速连跳;顶档仍走 settle/warm 保护(防 2160 首段漏光重载)。
    val startupRamp = nowMs - createdElapsedMs < STARTUP_RAMP_MS
    // 2026-09-01 满缓冲试探升档(trial upshift):canUpgrade 已含冷启动锁 10s + 降档后缓冲 ≥30s;
    // 试探水位线 = max(15s 地板, 0.8×历史最高水位),要求「升穿」(上一评估在线下)——满缓冲本身
    // 就是供给富余于当前档的硬证据,也是测量型门槛在服务端 pacing 下唯一可补的盲区。
    // 2026-09-01 晚(浅填充防线,21:08:46 真机案例):maxObserved 随实例创建归零,看门狗重载后
    // 新实例试探线跌到 0.8×20s=17s,在 bufS=20s(缓冲远未满)就试探 1440p → 亏空恰逢网络塌方
    // → 重载。修:试探还要求 maxObserved ≥ 25s(本实例见过一次像样的回填)——重载/冷启动后必须
    // 先完整回填一轮才许试探;bufferMax=30s 用户档(fill ~28s)仍可用。失败冷却的封锁在候选
    // 循环里统一做(gated+trial 一起挡,见循环注释),此处不再单查。
    val trialThresholdUs = maxOf(TRIAL_FLOOR_BUFFERED_US, maxObservedBufferedUs * 8 / 10)
    // P11-222:升档缓冲地板**改写**:不再用 `min(30s, 0.8×maxObserved)`,改成
    // **「水位容得下两次本档往返」**——见候选循环内的口径(= max(15s, 2×往返))。
    // 依据(判据链 §40.5.1,dev.r2164 14:05):普通升档被 30s 地板挡住(`bufS=9s < floor=30s`),
    // 而实测缓冲常驻 **9~18s** ⇒ 4K 永远进不了普通路,只有偶然堆到 35s+ 才走「试探」;而
    // 0.8×maxObserved 那一条(本意"防高水位档放水")在 maxObserved=44s 时把地板钉在 30s 上盖,
    // 反而成了"永远爬不上去"的真凶(P11-193 立论的反面)。P11-193 的实质是
    // 「升档后新档要现拉 init+段,往返一抖就饿」——那件事可以直接量化:**容得下两次往返**即可
    // (与 P11-203 在降档闸用的 ROUND_TRIP_RUNWAY_FACTOR=2 同一口径)。
    val trialUpgrade = canUpgrade &&
      maxObservedBufferedUs >= TRIAL_MIN_CEILING_US &&
      bufferedDurationUs >= trialThresholdUs &&
      prevBufferedUsForTrial < trialThresholdUs
    for (i in 0 until length) {
      if (isTrackExcluded(i, nowMs)) continue
      if (restrictToServed && i !in servedInGroup!!) continue
      val f = getFormat(i)
      val isUpgrade = f.height > currentHeight
      // 2026-08-31 ①逐级爬:越级候选(高于下一档)跳过。非顶档升档在冷启动(sustained=-1 证据不足)
      // 也放行——`sustained in 0 until required` 对 -1 不成立,梯子靠活跃 est 门(required>effective)
      // + 本逐级约束跑,最坏多升一档(便宜可回退);顶档由下方 ×1.1 闸(-1 恒被挡)单独看死。
      if (isUpgrade && f.height > nextUpgradeHeight) continue
      // P11-286:settle —— 当前档 media 还没到 / 距上次升档太近,本轮不允许再爬。
      // P11-295:起播梯子(前 STARTUP_RAMP_MS)的非顶档升档豁免 settle —— 恢复老的快速连跳,
      // 让播放器深缓冲下跳过中间档、减少解码器重配;顶档仍受 settle 保护。
      if (isUpgrade && !upgradeSettled && !(startupRamp && f.height < TOP_TIER_MIN_HEIGHT)) {
        if (!upgradeSettleHoldLogged) {
          upgradeSettleHoldLogged = true
          Log.i(
            "YtSabrAbr",
            "upshift held (settle, P11-286): current itag$selectedVideoItag " +
              "delivered=$lastDeliveredVideoItag " +
              "age=${nowMs - lastUpgradeElapsedMs}ms < settle=${UPGRADE_SETTLE_MS}ms " +
              "— 等当前档 media 到手/退避",
          )
        }
        continue
      }
      // 2026-08-31 ②顶档 stall 冷却:起播 stall 重载后 3min 内顶档不进候选(低档升降照常)。
      if (isUpgrade && topTierStallBlocked && f.height >= TOP_TIER_MIN_HEIGHT) {
        if (!topTierStallBlockLogged) {
          topTierStallBlockLogged = true
          Log.i(
            "YtSabrAbr",
            "top-tier startup-stall cooldown: skip itag${itagOf(f)}(${f.height}p), " +
              "remain ${SabrAbrMemory.topTierStartupBlockedRemainSec()}s"
          )
        }
        continue
      }
      // 2026-08-31 降档滞回:仅当前档的降档判据放宽 ×0.85(15% 死区),升档/降档候选档保持全额
      // required——est 巡航骑在门槛 ±10% 时(declared=真平均后常态)不再每周期穿线切档。
      // 两分支统一 Long(Int×Long 若不显式 toLong 会推断成 Number&Comparable<*> 星投影,CompareTo 禁用)。
      // ── P11-200:基准由裸 declared 换成 [tierNeedBps](min(declared, 实测交付码率))──────────────
      // declared 在 itagItem 缺失的视频上是 VBR 峰值(§39.11.1),拿它当"实需"会把买得起的档判成买不起;
      // 系数(当前档 ×0.85 滞回)与两侧闸(est 门、容量门、超容量门)全部不动。
      val required: Long =
        if (i == selected) tierNeedBps(f) * DOWNSHIFT_MARGIN_PERMILLE / 1000L else tierNeedBps(f)
      // 2026-09-01 晚(失败冷却统一封锁,gated 与试探一起挡):降档已证明该档不可持续(饥饿或 est
      // 崩塌),而冷却期 est/sus/cap 读到的恰是试探期/旧档 pacing 样本(虚高,22:17:14 真机 14s 后
      // 绕冷却重批 1440p)——两种路都不批,期满恢复原判据。锁的是「被降出的那一档」,非全梯子
      // (8/30 被取消的全局冷却不复辟):更低档升降、更高档试探、手动选档照常。
      if (isUpgrade && SabrAbrMemory.isTrialFailBlocked(f.height, System.currentTimeMillis())) continue
      // 2026-09-01 重填容量:升档候选用 max(effective, 容量中位数) 过门;当前档(降档判据)与低档候选
      // 仍用 effective——降档口径不变(alpha.9Z「卡死不降档」防线)。
      if (!isUpgrade) {
        // 降档口径不变(alpha.9Z「卡死不降档」防线):当前档与低档候选仍用 effective。
        // ── P11-237:「缓冲够就不降档」——本档 **est 滞回**降档再叠一道缓冲标准 ──────────────────
        // `bufferHoldsCurrentTier`(`bufS ≥ max(本档急救线, 本档升档地板)`)为真时,本分支不刷掉任何
        // 候选 ⇒ 本档留在 `best` 上(比较器只向上取 height);缓冲真的低到地板以下时,est 照旧反应,
        // 更低则交给水位急救 A(见函数外 P11-237 注释与 docs §42)。
        if (required > effective) {
          // ── P11-300:持续不足 ≥10s ⇒ 解除缓冲 hold ────────────────────────────────────────────
          // 计时只跟「选中档」;est 回到 need 以上即清零(见下面 else 分支)。切档(升/降)也清零。
          if (i == selected) {
            if (shortfallTierItag != itagOf(f)) {
              shortfallTierItag = itagOf(f)
              shortfallSinceMs = nowMs
              shortfallReleaseLogged = false
            }
          }
          val shortfallLong = i == selected && shortfallSinceMs > 0L &&
            nowMs - shortfallSinceMs >= DOWNGRADE_SHORTFALL_MAX_MS
          if (!bufferHoldsCurrentTier || shortfallLong) {
            if (shortfallLong && !shortfallReleaseLogged) {
              shortfallReleaseLogged = true
              Log.i(
                "YtSabrAbr",
                "downgrade hold released (P11-300): shortfall=${(nowMs - shortfallSinceMs) / 1000}s " +
                  "≥ ${DOWNGRADE_SHORTFALL_MAX_MS / 1000}s, est=${effective / 1000}K " +
                  "required=${required / 1000}K bufS=${bufferedDurationUs / 1_000_000}s; " +
                  "缓冲够也要降 —— 切档要 2×往返,hold 到 8s 已没有跑道",
              )
            }
            continue
          }
          if (i == selected && !downgradeHoldLogged) {
            downgradeHoldLogged = true
            Log.i(
              "YtSabrAbr",
              "est-hysteresis downgrade held (P11-237/240 缓冲标准): " +
                "itag${itagOf(f)}(${f.height}p) bufS=${bufferedDurationUs / 1_000_000}s " +
                "≥ floor=${downgradeHoldFloorUs / 1_000_000}s " +
                "(=本档水位急救线,P11-240:不再叠升档地板); " +
                "est=${effective / 1000}K < required=${required / 1000}K ⇒ 缓冲够,不降档",
            )
          }
        } else if (i == selected) {
          // est 恢复 ⇒ 持续不足计时清零(P11-300)。
          shortfallSinceMs = 0L
          shortfallTierItag = -1
          shortfallReleaseLogged = false
        }
      } else {
        // ── P11-193:升档的**缓冲地板**(理判据链后补上的那条缺口)────────────────────────────
        // 缺口:`canUpgrade` 里 `lastDowngradeElapsedMs == 0L` 的豁免本意是「起播首爬别被 30s 门槛卡」,
        // 但它与门槛是**或**关系 ⇒ 只要本实例从未真正降过档(饥饿那一枪被 P11-168/177 闸 suppress、
        // 或读数无效没开枪),豁免**永久成立** ⇒ 10 秒缓冲也能爬 4K。
        // 真机 `logs_live_20261003_212240.log`(`jeHP-rT5E7U`,alpha.4)两次 stall 都是这条:
        //   21:19:43 实例创建后 66s,`bufS=3.8s`(随后 -1.0 无效)时 1080p→1440p→**2160p**;
        //   21:22:05 实例创建后 122s,`bufS=10.4s` 时 1440p→**2160p**;
        // 换轨又 `cleanup dropped formats` 丢光旧轨缓冲 ⇒ 新 4K 档要从零拉(实测单笔 26~47MB /
        // 11.8~24s)⇒ 8s 看门狗整场重载 ⇒ 重载后梯子再爬同一堵墙 = **连续重载**。
        // 口径(P11-222 改写):地板 = **max(15s, 2×本候选档往返)** —— 见循环内的实现注释;
        // 旧口径 `min(30s, 0.8×maxObserved)` 会在 maxObserved 高时把地板钉在 30s 上盖,而缓冲常驻
        // 9~18s ⇒ 普通升档结构性进不去(dev.r2164 实证)。「容得下两次往返」才是 P11-193 立论的量化版。
        // 读数无效(`bufS=-1`,own-range-null 家族)按**不达标**处理:证明不了缓冲够就不爬。
        // 与 P11-188「无效 = 没有证据」同源但方向相反 —— P11-188 是「不因无效读数降档」,此处是
        // 「不因无效读数升档」;升降档的保守方向本就相反。
        // **豁免只给真起播首爬**:实例创建 [STARTUP_CLIMB_WINDOW_MS] 内且目标 ≤ [STARTUP_CLIMB_MAX_HEIGHT]
        // (1080p)。重载后的实例同样从头算,但重载后爬 4K 发生在 1~2 分钟后 ⇒ 必被本闸拦住,
        // 爬档改由「缓冲真的填起来」驱动(填够地板即放行,不是永久封锁)。
        // ── P11-392(2026-12-28 真机):豁免只给**真起播**的首爬,不给「播到一半重载」──────────
        // 实例创建时间在中途重载(seek 后 stall、手动换档、会话重建)时同样被重置,于是重载后
        // 30s 内的爬档全部绕过 15s 地板。真机 `logs_live_20261228_000029.log`:
        //   23:57:19 用户拖到 76.8s,bufS 归零;
        //   23:57:22 `upshift (cold-start ladder): itag303(1080p)` —— 缓冲只有 0.3s;
        //   23:57:28 bufS=0s ⇒ buffer-critical 降回 720p(+ P11-386 取消在途 302 数据);
        //   23:57:34 stall ⇒ 整场重载。重载后 23:57:52 又同样在 4.8s 缓冲升 720p,再降回 480p。
        // 判据:起播豁免额外要求**播放头在开头**(< [STARTUP_CLIMB_MAX_POSITION_MS])。
        // 中途重载的播放头必然已过开头 ⇒ 走正常 15s 地板;缓冲填够自然放行,不是永久封锁。
        val startupClimb = nowMs - createdElapsedMs < STARTUP_CLIMB_WINDOW_MS &&
          f.height <= STARTUP_CLIMB_MAX_HEIGHT &&
          playbackPositionUs < STARTUP_CLIMB_MAX_POSITION_MS * 1000L
        // P11-222:地板按**本候选档**的往返算 —— 证据来自 fetcher 按 itag 记的往返(成功=下载耗时、
        // 失败=计满;`getLastRoundTripMs`)。未知(-1)⇒ 退回 15s 基础地板(不再像旧口径那样用
        // maxObserved 把它抬到 30s 上盖)。
        val rtForClimbMs = (bandwidthMeter as? SabrBandwidthMeter)?.getLastRoundTripMs(itagOf(f)) ?: -1L
        // P11-225(用户口径「升 4K 要更厚的垫子,缓冲延长到 20」):**顶档(≥2160)地板 = 20s**。
        // 依据(dev.r2168 实测):4K 一笔往返 4.9~9.2s ⇒ 判据要的垫子是 2×往返 ≈ **18.4~20s**;
        // 而 15s 地板让它在"水位 10s、往返 9.2s"时也升上去 ⇒ 10 秒后必被水位急救降回(纯抖动、白切一次轨)。
        // 20s 与「一笔搬 3 段」配套(见 SabrMediaFetcher.streamMargin 的 P11-225):先让水位真能到 20s,
        // 再要求 20s ⇒ 升上去就站得住。非顶档维持 15s 基础地板(它们的往返 0.7~2s,垫子绰绰有余)。
        // ── P11-251(2026-10-12 真机)**撤回上面的顶档 20s**:它与 P11-230 的「高档缓冲上限 20s」同值相撞,
        // 而 1440 正好是上限生效的最低档 ⇒ 停在 1440p 时缓冲被压在 19.9s,顶档候选连闸都不评就被
        // continue ⇒ 4K 结构性进不去(真机 `logs_live_20261012_211617.log`,dev.r2194)。P11-225 立论里
        // 真正量化的那一项是 `2×往返`,它在 [climbFloorUsFor] 里是独立一项、原样保留;20s 只是它的固定
        // 上盖(与 §40.6 撤掉的「固定 30s 上盖」同形态)。4K 的防线改由 ×1.1 sustained 闸 + 起播 stall
        // 冷却 + 不试探三条独立把守。判据链全文见 docs/youtube-sabr-abr-upshift-notes.md §54。
        // P11-237/240:算式抽成 [climbFloorUsFor](单点定义防漂移);此处保留 `rtForClimbMs` 仅供日志显示。
        // **只用于升档** —— 守档地板已改为「本档水位急救线」(P11-240,见函数外 downgradeHoldFloorUs):
        // 「升进这一档要多少垫子」是切换成本,与「当前算不算饿」是两个问题。
        val climbFloorUs = climbFloorUsFor(itagOf(f))
        if (!startupClimb && !trialUpgrade && bufferedDurationUs < climbFloorUs) {
          if (!climbBufferFloorLogged) {
            climbBufferFloorLogged = true
            Log.i(
              "YtSabrAbr",
              "upshift held (buffer floor, P11-251 全档一致): " +
                "itag${itagOf(f)}(${f.height}p) bufS=${bufferedDurationUs / 1_000_000}s " +
                "< floor=${climbFloorUs / 1_000_000}s " +
                "(=max(15s, 2×往返${if (rtForClimbMs > 0L) "${rtForClimbMs}ms" else "未知"})); " +
                "startupClimb=$startupClimb trial=$trialUpgrade; 等缓冲填起来再爬",
            )
          }
          continue
        }
        // 2026-09-01 满缓冲试探:容量/持续闸失真(服务端 pacing,见类头)时凭满缓冲放行;
        // 起播 stall 冷却不试探、顶档不试探(4K 死亡行军/起播死循环防线不松)。
        // P11-255:顶档那条「不试探」从原来的 `topTierGateFail` 摘出来,改由 `isTopTierCandidate`
        // 独立表达(见下)——撤掉的是顶档专属的**判据**,不是它的**路径限制**。
        // ── P11-326(2026-11-14,用户口径「升档用稳定判断,主要是 2160,画质越高越严」)──────────
        // 旧口径对所有档统一 `required > max(est, cap)` ⇒ 峰值/突发即可爬档(19:47 真机 cap=58447K
        // 让 2160p 在 8s 内合法通过,随后供给塌到 3.2Mbps)。本轮按目标档高度分级:
        //   ≤1080p:维持旧口径(低档段小、切换便宜,快速爬档利大于弊);
        //   1440p :供给改用 60s sustained(证据不足退回 cap),并否决近 15s 有断流的轮次;
        //   2160p :要求 sustained 有原值证据,且 min(sustained, cap) ≥ need×1.1,并否决近 20s 断流。
        // 满缓冲试探(trial)仍可绕过本闸(顶档除外)——它是 pacing 会话唯一的测量治愈口。
        val stableGateFail = stableUpshiftGateFail(f, required, nowWallMs)
        val capacityGateFail = required > upgradeEstFloor || stableGateFail
        val sustainedGateFail = !canUpgrade || (sustained in 0 until required)
        // ── P11-194 的顶档 ×1.1 sustained 闸:**已由 P11-255 撤销**(保留这段只为记住来龙去脉)──────
        // 这道闸的旧写法 `isTopTier && i == 0 && …` 建立在「组索引 0 = 最高码率档」的**错误假设**上:
        //   · `isTopTier` 旧义 = `getFormat(0).height >= 2160`,而实测第 0 档是**会话 primary**
        //     (真机两组:`135(0)`/480p 与 `136(0)`/720p)⇒ 恒 false;
        //   · `i == 0` 同样指 primary 档,不是顶档候选。
        // P11-194 把它修活(`isTopTier` 改判「组内存在顶档」、本行改判「该候选是顶档候选」),
        // 让「实测供给没到位就不进 4K」这条防线真正开火。
        // P11-255 撤销它的理由见下方长注释:它与其他档的**真实差别**是「-1(证据不足)时挡住顶档」,
        // 而真机上它既没挡住该挡的(22 秒后照样放行)、又是个特例。**顶档死亡行军的防线现在靠
        // `isTopTierCandidate` 的「不试探」与起播 stall 冷却两条,以及与其他档相同的底链。**
        // ── P11-255(2026-10-12,用户口径「升档与其他档依据一致」):**顶档升档不再另设依据** ──────────
        // 原实现顶档候选额外要求 `sustained ≥ tierNeedBps(候选) × TOP_TIER_SUSTAINED_PERMILLE(1100)`。
        // 与其他档的**真实差别**不在那 10%,而在 `sustained = -1`(证据不足)时:
        //   · 其他档:`sustained in 0 until required` 为 false ⇒ **放行**(设计明写「非顶档升档在冷启动
        //     sustained=-1 也放行,梯子靠活跃 est 门 + 逐级约束跑」);
        //   · 顶档:`-1 < need×1.1` 为 true ⇒ **挡住**。
        // 真机 `logs_live_20261012_232409.log`(alpha.2,`Ji0JA2CqpRw`)23:15:23 那一拒正是它;22 秒后
        // `sus` 被**过去 60 秒墙钟平均**(含低档时段的小段突发)抬到 23.35M 才放行,而放行那笔 4K 实测
        // 只有 **9.9Mbps**(14.5MB/11.7s)⇒ 缓冲抽到 7s 被降回、一帧没上屏,还赔上 180s+90s 冷却。
        // 即:这条依据既没挡住该挡的,又是个特例 —— 故撤掉,顶档回到底链
        // (`逐级爬 → 冷却/排除 → 缓冲地板 → 容量闸 → sustained 闸`,与其他档逐条相同)。
        // **保留的顶档特例只剩两条,都不是「依据」**:起播 stall 后 3min 冷却(`:1189`,冷却类)、
        // 以及「不参与满缓冲试探」(`isTopTierCandidate` 那两处,路径选择类)。
        // ⚠️ 这条改动**不修**本场那个失败(链路只有 ~10Mbps 喂不动 4K)—— 见 docs §55.4/§55.6。
        val isTopTierCandidate = isTopTier && f.height >= TOP_TIER_MIN_HEIGHT
        // P11-194 取证保留口径、P11-255 改挂点:原来挂在被撤掉的那道闸上,现改挂「顶档候选被底链刷掉」。
        // **撤掉判据不能连观测一起撤**(吃过 P11-194「这道闸一类日志都没有」的亏),四个分量一次打全。
        if (isTopTierCandidate && (capacityGateFail || sustainedGateFail) && !topTierGateRefusedLogged) {
          topTierGateRefusedLogged = true
          Log.i(
            "YtSabrAbr",
            "top-tier candidate skipped (P11-255): itag${itagOf(f)}(${f.height}p) declared=${f.bitrate / 1000}K " +
              "need=${tierNeedBps(f) / 1000}K sustained=${if (sustained >= 0L) "${sustained / 1000}K" else "-1(证据不足)"} " +
              "est=${bandwidthMeter.getBitrateEstimate() / 1000}K cap=${upgradeEstFloor / 1000}K " +
              "(capacityFail=$capacityGateFail sustainedFail=$sustainedGateFail, trial=$trialUpgrade) — " +
              "顶档与其他档同一条底链;顶档仍不试探",
          )
        }
        // P11-153(②,r2048 TV 真机):**试探放行也要有上限** —— 满缓冲只该"绕过偏悲观的估计",
        // 不该授权"超过实测容量 1.5 倍"的跳档。依据:23:15:55 `trial upshift … → itag302(720p)
        // declared=18619097`(18.6M)而实测容量 `cap≈9M` ⇒ 超容量 2 倍 ⇒ 切轨后新轨喂不动、老轨缓冲
        // 又被 `cleanup dropped formats=[244]` 丢掉 ⇒ **视频冻 33 秒**(音频靠自己缓冲继续播)。
        val trialOverCapacity = trialUpgrade &&
          required > upgradeEstFloor * TRIAL_MAX_OVER_CAPACITY_PERMILLE / 1000L
        if (capacityGateFail || sustainedGateFail) {
          if (trialOverCapacity && !trialOverCapacityLogged) {
            trialOverCapacityLogged = true
            Log.i(
              "YtSabrAbr",
              "trial refused (over-capacity): itag${itagOf(f)}(${f.height}p) declared=${f.bitrate / 1000}K " +
                "> floor=${upgradeEstFloor / 1000}K×${TRIAL_MAX_OVER_CAPACITY_PERMILLE / 1000} — " +
                "满缓冲只绕过悲观估计,不授权超容量跳档(P11-153)",
            )
          }
          // ── P11-300:试探不得绕过「sustained 有证据但低于需求」────────────────────────────────
          // 真机 2026-10-28 00:17:25:`sus=5870K`、1440p need≈13330K,持续闸已判不足;但试探路径
          // (满缓冲上穿)放行 → 下一笔 1440p 请求 23s 超时,缓冲 28→0,看门狗重载。
          // 满缓冲是**历史**,sustained 是**过去 60s 的真实交付**;两者矛盾时以 sustained 为准。
          // sustained = -1(证据不足)时仍放行,保持 P11-255「非顶档冷启动放行」语义。
          // P11-306:服务端 pacing 证据成立时,sustained 是「请求窗口」封顶的产物,不作否决 ——
          // 这正是 §71 的 1080p 钉死场景(请求每笔 2~4s 早停、交付 ~10s 内容,但 sus 只有 5~9M)。
          val pacingOverridesSustained =
            serverPacedSpeedPermille > 0L && sustained >= 0L && sustained < required
          val sustainedRefusesTrial =
            sustained >= 0L && sustained < required && !pacingOverridesSustained
          if ((isTopTierCandidate || !trialUpgrade || trialOverCapacity || sustainedRefusesTrial)) {
            if (sustainedRefusesTrial && !sustainedTrialRefusedLogged) {
              sustainedTrialRefusedLogged = true
              Log.i(
                "YtSabrAbr",
                "trial refused (sustained low, P11-300): itag${itagOf(f)}(${f.height}p) " +
                  "sustained=${sustained / 1000}K < need=${required / 1000}K " +
                  "est=${bandwidthMeter.getBitrateEstimate() / 1000}K bufS=${bufferedDurationUs / 1_000_000}s — " +
                  "满缓冲不能替代持续带宽证据",
              )
            }
            continue
          }
          bestIsTrial = true
          if (pacingOverridesSustained && !pacingOverrideLogged) {
            pacingOverrideLogged = true
            Log.i(
              "YtSabrAbr",
              "trial sustained-veto lifted (server pacing, P11-306): " +
                "itag${itagOf(f)}(${f.height}p) sustained=${sustained / 1000}K < need=${required / 1000}K " +
                "但 pace=${serverPacedSpeedPermille / 1000}.${(serverPacedSpeedPermille % 1000) / 100}x " +
                "(最近几笔请求段均提前到手且交付时长 ≥ 实际耗时) — 服务端按档位供流,持续带宽不作否决",
            )
          }
        }
      }
      // 选声明码率可负担的最高分辨率档;同 height 多 codec(VP9/H264)2026-09-01 起改粘全组顶档
      // codec(VP9 粘性,见 isTopCodecVariant——旧「保留高码率变体」让 1080p 选 avc(299>303),爬到
      // 1440p(仅 VP9)必然跨 codec 换解码器,赌设备 codec 回收坑)。
      // ── P11-192:比较器首关键字换成「是否当前编码组」────────────────────────────────────
      // 同族优先后,315(VP9 2160p)被冷却挡住时选中的是族内 308(1440p),而不是跨族的 401
      // (AV01 2160p)—— 换组只由 [maybeSwitchFamily] 显式决定。activeFamily 为 null(梯子无可辨族,
      // 如纯 avc)时 inActiveFamily 恒真 ⇒ 与旧行为逐字节等价。
      if ((inActiveFamily(f) && !inActiveFamily(getFormat(best))) ||
        (inActiveFamily(f) == inActiveFamily(getFormat(best)) &&
          (f.height > bestHeight ||
            (f.height == bestHeight && isTopCodecVariant(f) && !isTopCodecVariant(getFormat(best)))))
      ) {
        best = i
        bestHeight = f.height
      }
    }
    // 2026-08-30 升档后 10s 禁止 est 回降(修「升 308 后 1s 内被打回 303 → 3min 冷却锁死」):
    // 重锚把 est 精确锚在新档门槛上,新档 init/段请求期的 0 供给 gap 样本立刻把 est 拽到 required
    // 以下 → 打回旧档,再被 3min 冷却锁死(21:27:31-32 真机,21:29:30 用户手动切 1440 才恢复)。
    // 回降宽限 10s:est 基线若真守不住,10s 内水位急救路径(5s 宽限)会接管,不依赖本禁令。
    if (best != selected &&
      getFormat(best).height < getFormat(selected).height &&
      nowMs - lastUpgradeElapsedMs < UPGRADE_DOWNGRADE_GRACE_MS
    ) {
      best = selected
    }
    selected = best
    when {
      // 降档(height 变小)记时间,驱动升档冷却
      getFormat(selected).height < currentHeight -> {
        lastDowngradeElapsedMs = nowMs
        lastDowngradeTargetIndex = selected
        // P11-151(诊断):降档**原因**一行 —— 22:00 那场真机里降档只留下周期性的 `sel=` 行,
        // 看不出「为什么连 720p 都不选」(是被锁 / 被 served 收窄 / est 太低 / 饥饿)。
        Log.i(
          "YtSabrAbr",
          "downgrade ${currentHeight}p → ${getFormat(selected).height}p: " +
            "est=${bandwidthMeter.getBitrateEstimate() / 1000}K " +
            "sus=${if (sustained >= 0L) "${sustained / 1000}K" else "-1"} " +
            "bufS=${bufferedDurationUs / 1_000_000}s freeze=$freezeEpisodeActive " +
            "blockedFrom=${SabrAbrMemory.isTrialFailBlocked(currentHeight)} " +
            "opEvent=${SabrAbrMemory.recentOperationEvent()} silenceHang=$silenceHang(P11-178)",
        )
        markDowngradeFromTrial(nowMs, currentHeight)
        // P11-300:切档后「持续不足」计时归零(新档重新累积)。
        shortfallSinceMs = 0L
        shortfallTierItag = -1
        shortfallReleaseLogged = false
      }
      // 2026-08-30 升档重锚:est 基准重锚到「新档声明码率」。declared 已是 averageBitrate=真实平均
      // 消耗,无需再校准折算;锚在实需值后,扛不住时真实带宽样本塌下来 est 快速下探降档,扛得住才
      // 允许继续爬。
      getFormat(selected).height > currentHeight -> {
        lastUpgradeElapsedMs = nowMs
        lastUpgradeWasTrial = bestIsTrial
        // P11-300:升档后「持续不足」计时也归零(新档需要重新累积证据)。
        shortfallSinceMs = 0L
        shortfallTierItag = -1
        shortfallReleaseLogged = false
        // P11-286:新升档开始 → 重置 settle 一次性日志,下一段被拦时再打。
        upgradeSettleHoldLogged = false
        // P11-173:记「本场爬上去过」的最高档(跨重载记忆) —— stall 重载时这一档进冷却,
        // 新实例不再 40~90s 内爬回同一堵墙(只记升上来的档,seed 起始档最高 720P 不记)。
        SabrAbrMemory.noteReachedHeight(getFormat(selected).height)
        if (bestIsTrial) {
          // 2026-09-01 满缓冲试探取证:est/sus 此刻仍是低档 pacing 失真值,升入后服务端按新档
          // pace 供流,sus/cap 被喂到真实量级(1440p 手切会话 cap=22475K 实证)。active 记入
          // SabrAbrMemory——看门狗重载路径据此把「试探期被打死」转记失败冷却。
          SabrAbrMemory.noteTrialActive(getFormat(selected).height)
          Log.i(
            "YtSabrAbr",
            "trial upshift (buffer-full probe): bufS=${bufferedDurationUs / 1_000_000}s " +
              "threshold=${trialThresholdUs / 1_000_000}s → " +
              "itag${itagOf(getFormat(selected))}(${getFormat(selected).height}p) " +
              "declared=${getFormat(selected).bitrate} " +
              "est=${bandwidthMeter.getBitrateEstimate() / 1000}K " +
              "sus=${if (sustained >= 0L) "${sustained / 1000}K" else "-1"} " +
              "pace=${
                if (serverPacedSpeedPermille > 0L) {
                  "${serverPacedSpeedPermille / 1000}.${(serverPacedSpeedPermille % 1000) / 100}x"
                } else {
                  "-"
                }
              }"
          )
        } else {
          // 2026-09-01:试探档向上离开(gated 升档)→ 试探成功闭环,清 active 不记冷却。
          SabrAbrMemory.noteTrialActive(-1)
        }
        val newDeclared = getFormat(selected).bitrate.toLong()
        // 2026-08-31 冷启动梯子跳过重锚:sustained 证据不足(-1)时的升档是「爆发 est + 逐级爬」的
        // 冷启动梯子,重锚把 est 压到新档声明值会拖死下一步爬升(20:28 真机:升 1080 锚 5.7M,est 从
        // 2.8M 爬回 13.4M 门槛花了 ~2min 才到 1440p);梯子误判由水位急救/滞回兜底。证据成熟后的
        // 升档(稳态会话)保持重锚语义不变。
        if (sustained >= 0L) {
          // ── P11-153(①b,2026-09-20 r2048 TV 真机):**重锚不得锚到垃圾声明值** ────────────────
          // 重锚的初衷是「est 从新档的真实消耗起步」;但当声明的 `bitrate` 本身失真(那场 720p60 声明
          // **18.6M**,144p 声明 4.7M —— vp9 轨缺 ItagItem 时回落 VBR 峰值,见
          // [YoutubePlaybackResolver.newPipeVideoRaw]),重锚等于把 est 一夜抬到 18.6M,后续所有判据
          // 都建立在假数据上(`upshift reseed: est baseline → 18619097`)。
          // 故:有实测容量时以它为上限(容量是"真给过多少"的证据,比声明可信),夹住再锚。
          val capacity = (bandwidthMeter as? SabrBandwidthMeter)?.getRefillCapacityEstimate() ?: -1L
          val anchor = if (capacity > 0L) minOf(newDeclared, capacity * RESEED_MAX_OVER_CAPACITY_PERMILLE / 1000L)
          else newDeclared
          (bandwidthMeter as? SabrBandwidthMeter)?.reseedToBitrate(anchor)
          Log.i(
            "YtSabrAbr",
            "upshift reseed: est baseline → $anchor" +
              (if (anchor != newDeclared) " (声明 $newDeclared 失真,按实测容量 $capacity 夹住)" else "") +
              " (declared=${getFormat(selected).bitrate} itag${itagOf(getFormat(selected))})",
          )
        } else {
          Log.i(
            "YtSabrAbr",
            "upshift (cold-start ladder, reseed skipped): " +
              "itag${itagOf(getFormat(selected))}(${getFormat(selected).height}p) declared=${getFormat(selected).bitrate}"
          )
        }
      }
    }
  }

  override fun getSelectedIndex(): Int = selected

  /** P11-225:当前选中档的高度(0 = 未知)—— 供 fetcher 的早停余量按档位分叉。 */
  fun selectedHeightNow(): Int = getFormat(selected).height

  /** P11-232:当前选中**视频档的 itag**(-1 = 未知)。早停余量只对这一档生效,见 SabrMediaFetcher.marginFor。 */
  fun selectedItagNow(): Int = itagOf(getFormat(selected))

  /**
   * 2026-08-30:从 media3 Format.id 解析 itag。id 不保证是裸 itag——media3 的 Merging/TrackGroup 层
   * 会给子源格式加序号前缀(真机重锚日志实证 id="0:302",ToInt 直接失败 → 校准系数恒 1.0 死锁)。
   * 取最后一个冒号后段兼容 "0:302"/"302"/null。
   */
  private fun itagOf(f: Format): Int {
    val id = f.id ?: return -1
    // P11-342:合成 MPD(直链全阶梯/自合成 DASH)的 Format.id 形态是 "0_135"(mimeType 分组的
    // AdaptationSet 前缀 + Representation itag)——只按冒号段解析会全得 itag=-1,判据里按 itag
    // 的实测/记忆/容量/校准逻辑整片失明(18:48 真机冷启动梯子日志全部 itag-1 实锤)。
    // 先冒号段(SABR "2:303"、Merging "0:302"),再下划线段(合成 MPD "0_135"),纯解析兼容。
    id.substringAfterLast(':', id).toIntOrNull()?.let { return it }
    return id.substringAfterLast('_').toIntOrNull() ?: -1
  }

  /**
   * P11-237:**本档的升档缓冲地板**。
   *
   * = `max(15s, 2×本档最近一次往返)` —— **全档一致**(顶档的 20s 上盖已由 P11-251 撤回,见下)。
   * **只服务升档**:回答「升进这一档要预留多少垫子」(切换要现拉 init + 首次段,往返一抖就饿)。
   * 守档(「当前算不算饿」)在 P11-240 起改用本档水位急救线,见 `updateSelectedTrack` 的
   * `downgradeHoldFloorUs` —— 真机证明把升档垫子当守档闸会把 4K 在 `bufS=11.1s` 时判成「可以让 est 补刀」。
   * 往返未知(-1)按 0 处理(只剩基础地板)。
   *
   * ── P11-251(2026-10-12 真机,撤回顶档 20s)──────────────────────────────────────────────
   * 原实现顶档(≥2160)用 `TOP_TIER_CLIMB_FLOOR_US = 20s` 作基础地板,依据是 P11-225 的
   * 「4K 一笔往返 4.9~9.2s ⇒ 垫子要 `2×往返` ≈ 18.4~20s」。但 **`2×往返` 本来就是下面独立的一项**,
   * 20s 只是给这一项加的**固定上盖** —— 而它与 P11-230 的**高档缓冲上限 20s**(`SabrAbrMemory.
   * heavyTierBufferedCapUs`,≥1440p 生效)同值相撞:1440 恰好是顶档下面那一档,停在 1440p 时
   * `bufferedDurationUs` 被压在 <20s(真机实测钉在 **19.9s** 80+ 秒)⇒ 顶档候选**连闸都不评**就被
   * `continue`(地板判据排在所有闸之前),4K 结构性进不去。
   * 真机 `logs_live_20261012_211617.log`(dev.r2194):进 1440p 后顶档闸先拒(`meas(315)=0` ⇒ need
   * 退回声明 28.12M),P11-247 的同族折算锚要到 1440p 首段交付(进 1440p 后 22s)才到手,而那时
   * 缓冲已被播放消费到 19.9s ⇒ **差 0.1s,永久按死**;对照 §52 那场锚 5s 就到、升档时 bufS=28.4s ⇒ 过。
   * 撤回后 4K 的门槛仍由三条独立防线守着(**当时**一字未动):`topTierGateFail`(`sustained ≥ tierNeedBps×1.1`)、
   * 起播 stall 后 3min 顶档冷却、以及「顶档不试探」。判据链全文见
   * docs/youtube-sabr-abr-upshift-notes.md §54。
   * ⚠️ 其中第一条(`topTierGateFail`)已由 **P11-255 撤销**(顶档升档与其他档统一依据,见 §55),
   * 现存的顶档特例只剩「起播 stall 冷却」与「不试探」两条。
   */
  private fun climbFloorUsFor(itag: Int): Long {
    val rtMs = (bandwidthMeter as? SabrBandwidthMeter)?.getLastRoundTripMs(itag) ?: -1L
    return maxOf(
      TRIAL_FLOOR_BUFFERED_US,
      if (rtMs > 0L) rtMs * ROUND_TRIP_RUNWAY_FACTOR * 1000L else 0L,
    )
  }

  /**
   * P11-237:本次评估「本档是否被缓冲标准守住」(est 因此不得降档)。供 `sel=` 那行日志取证 ——
   * 没有它,「这一次评估为什么没降档」在日志里就是一段安静(吃过 P11-194 无日志的亏)。
   */
  fun downgradeHeldByBufferNow(): Boolean = lastDowngradeHeldByBuffer

  /**
   * P11-326:升档稳定闸(docs §76)。只对目标档 ≥[STABLE_UPSHIFT_MIN_HEIGHT] 生效;≤1080p 返回 false
   * (维持旧的 `max(est, cap)` 口径)。
   *
   * 为什么要按高度分级:低档段小、切一次轨道只丢几秒缓冲,快速爬档收益大;高档段大(2160p 单段
   * 10~20MB),一次误升就是 30s 缓冲漏光 + 8s 看门狗整场重载。用户口径「画质越高越严」。
   *
   * 供给口径:
   *   · 1440p:`sustained`(60s 墙钟、已扣被迫空转);证据不足(-1)退回 `cap`(近期请求吞吐中位数)。
   *   · 2160p:必须 `sustained ≥ 0`,且 `min(sustained, cap)` 容得下 `need×1.1` —— 均值与近期容量
   *     两条腿都要过,任一条被突发撑高都不够。
   * 断流否决:近 [STABLE_UPSHIFT_GAP_WINDOW_MS]/[TOP_TIER_STABLE_GAP_WINDOW_MS] 内有一次
   * 「在途中途断流或请求失败」⇒ 本轮不爬档(抖动期不升,等它稳定下来再说)。
   */
  private fun stableUpshiftGateFail(f: Format, required: Long, nowWallMs: Long): Boolean {
    val height = f.height
    if (height < STABLE_UPSHIFT_MIN_HEIGHT) return false
    val meter = bandwidthMeter as? SabrBandwidthMeter ?: return false
    val sus = meter.getSustainedBitrateEstimateRaw()
    val cap = meter.getRefillCapacityEstimate()
    val isTopTierCandidate = height >= TOP_TIER_MIN_HEIGHT
    val gapWindowMs =
      if (isTopTierCandidate) TOP_TIER_STABLE_GAP_WINDOW_MS else STABLE_UPSHIFT_GAP_WINDOW_MS
    val lastGapWallMs = meter.getLastSupplyGapWallMs()
    val recentGap = lastGapWallMs > 0L && nowWallMs - lastGapWallMs in 0 until gapWindowMs
    val fail = if (isTopTierCandidate) {
      if (sus < 0L) {
        true
      } else {
        val supply = if (cap > 0L) minOf(sus, cap) else sus
        recentGap || required * TOP_TIER_STABLE_MARGIN_PERMILLE / 1000L > supply
      }
    } else {
      val supply = if (sus >= 0L) sus else cap
      // 两条证据都缺(刚起播)⇒ 交给旧口径,不在冷启动额外加一道死闸。
      supply > 0L && (recentGap || required > supply)
    }
    if (fail && !stableUpshiftGateLogged) {
      stableUpshiftGateLogged = true
      Log.i(
        "YtSabrAbr",
        "upshift held (stable gate, P11-326): itag${itagOf(f)}(${height}p) " +
          "need=${required / 1000}K sus=${if (sus >= 0L) "${sus / 1000}K" else "-1(证据不足)"} " +
          "cap=${if (cap > 0L) "${cap / 1000}K" else "-1"} " +
          "gap=${if (recentGap) "${nowWallMs - lastGapWallMs}ms ago" else "none"} " +
          "est=${bandwidthMeter.getBitrateEstimate() / 1000}K — 高档要稳定供给证据,抖动期不爬",
      )
    }
    return fail
  }

  /**
   * P11-200:**档位实需基准** —— 这一档到底要多少带宽。
   *
   * 背景(§39.10/§39.11,真机 `logs_live_20261005_213214.log`):`f.bitrate` 是
   * [YoutubePlaybackResolver] 给的 declared,而 declared 在 `stream.itagItem == null` 时**回落 VBR
   * 峰值**(见 `newPipeVideoRaw` 的 P11-153 警告)。该视频 19 个 itag 全部命中回落 ⇒ 整条梯子的
   * 「实需」都是峰值:720p VP9(302)声明 8243818,而 app 自算的实测交付码率只有 2677~2772K
   * (逐段字节复算 1.84MB/5.33s 段 = 2.76Mbps)。后果两条同源:
   *   ①降档/trial-fail 判据 `required=8243818 > est`(3.2~4.9M)⇒ 720p 永远"买不起",钉死 480p;
   *   ②P11-168/177 的 suppress 闸要求 `meas ≥ declared` ⇒ 峰值声明下**结构性恒 false**,闸形同虚设。
   * 2026-08-30 的「声明口径修正」把 calib 折算整个删掉,前提是 declared=averageBitrate=真平均 ——
   * 该前提在 itagItem 缺失的视频上不成立,本函数即补回那层折算,只是数据源换成**app 自己的实测**。
   *
   * 口径:
   *   · **只降权不抬权** —— `min(declared, meas)`。实测高于声明时不抬高门槛(抬高会让本该保留的档
   *     被误降;真断流由活跃 est 与水位急救接管,不需要这里加码)。
   *   · **不叠余量** —— meas 已是「真需求」,余量交给各闸自己的系数(estHasMargin ×1.15、顶档 ×1.1、
   *     试探超容量 ×1.5),在这里再乘一次会与它们重复放大(§39.11.3-2)。
   *   · **本档无实测时借同族实测比例**(P11-247,原口径「`meas ≤ 0` ⇒ 返回 declared」已改)——
   *     见 [borrowedNeedAnchorIndex] 的注释:那是「初次」才有的事,而初次恰恰是最需要修正的一刻。
   *
   * 刻意**不用**于:升档重锚锚点(已有 `cap×1.2` 夹取,P11-153①b)与冷却「提前解除」判据(那是
   * 「要不要给刚判失败的档翻案」,宁严勿松 —— 见 §39.11.3-6)。
   */
  private fun tierNeedBps(f: Format): Long {
    val declared = f.bitrate.toLong()
    if (declared <= 0L) return declared
    val itag = itagOf(f)
    val meas = (bandwidthMeter as? SabrBandwidthMeter)?.getMeasuredBitrateBps(itag) ?: -1L
    // ── P11-247(用户口径「改吧,但是只针对初次,按实测修正」)──────────────────────────────────
    // 本档**还没有自己的实测**(=「初次」,`meas ≤ 0`)时,不再直接退回 VBR 峰值声明,而是借
    // **同编码族里已实测档的「实测/声明」比例**把它折回真实量级。原口径「证据不足即退回旧行为」
    // (§39.11)在**顶档**上成了死锁:顶档进不去 ⇒ 永远没有自己的 meas ⇒ 基准永远是峰值 ⇒ 更进不去
    // (§48/§50 真机:TV 该视频声明 46.49M 而实测只有 7.3M,虚高 6.4×,顶档两道闸全按 46.49M 立)。
    // 只对「初次」生效:一旦本档有了 `meas`,下面走原口径 `min(declared, meas)`,行为不变。
    if (meas <= 0L) {
      val anchorIdx = borrowedNeedAnchorIndex(f)
      if (anchorIdx < 0) return declared
      val anchor = getFormat(anchorIdx)
      val anchorItag = itagOf(anchor)
      val anchorMeas = (bandwidthMeter as? SabrBandwidthMeter)?.getMeasuredBitrateBps(anchorItag) ?: -1L
      if (anchorMeas <= 0L || anchor.bitrate <= 0L) return declared
      val borrowed = declared * anchorMeas / anchor.bitrate
      val borrowedNeed = minOf(declared, borrowed) // 只降权不抬权(P11-200 口径不变)
      if (borrowedNeed < declared && borrowedNeedLogged.add(itag)) {
        Log.i(
          "YtSabrAbr",
          "tier need borrowed (P11-247 同族实测折算·仅初次): itag$itag(${f.height}p) " +
            "declared=$declared × ${anchorMeas.toDouble() / anchor.bitrate} " +
            "(锚 itag$anchorItag(${anchor.height}p) meas=$anchorMeas/declared=${anchor.bitrate}) " +
            "→ need=$borrowedNeed",
        )
      }
      return borrowedNeed
    }
    val need = minOf(declared, meas)
    if (need < declared && tierNeedCalibratedLogged.add(itag)) {
      // 比值用整数十分位拼,避免 String.format 走默认 Locale(某些区域会输出逗号小数点)。
      val ratioTenths = (declared * 10L + meas / 2L) / meas
      Log.i(
        "YtSabrAbr",
        "tier need calibrated (P11-200): itag$itag(${f.height}p) declared=$declared meas=$meas → " +
          "need=$need(声明虚高 ${ratioTenths / 10}.${ratioTenths % 10}×)",
      )
    }
    return need
  }

  /**
   * P11-247:**「初次」折算的锚档** —— 找一个「同编码族 + 已有实测(`meas > 0`)+ 声明可用」的档,
   * 用它把本档的峰值声明折回真实量级。返回索引,`-1` = 找不到(那就只能退回声明)。
   *
   * **为什么是「同族」**:峰值/平均的比值是**编码侧的属性**(该 rendition 的 VBR 配置),所以同族
   * (同 codec)的档最有参考价值 —— 真机两条实测:TV 该视频同族各档的比例是 0.179/0.333/0.237
   * (720p/1080p/1440p),手机另一场是 0.585(720p)/0.729(1440p)。跨族(如 avc 对 vp9)比例差得远,不用。
   *
   * **为什么取「高度最接近」**:越是同分辨率的档,编码配置越相近(同一档的变体尤其)。平手时取
   * **实测段数更多**的(样本更成熟;`meas` 是运行中累积量,刚过 3 段时偏低估)。
   *
   * **不做的事**:不抬权(调用方仍 `min(declared, …)`)、不动有实测的档(调用方只在 `meas ≤ 0` 时走这里)、
   * 不跨族、不看冷却表(冷却与否不影响「这一档真实要多少」这件事)。
   */
  private fun borrowedNeedAnchorIndex(f: Format): Int {
    val fam = codecFamilyOf(f) ?: return -1
    val meter = bandwidthMeter as? SabrBandwidthMeter
    var best = -1
    var bestHeightDelta = Int.MAX_VALUE
    var bestSegs = -1L
    for (i in 0 until length) {
      val o = getFormat(i)
      if (codecFamilyOf(o) != fam) continue
      if (o.bitrate <= 0L) continue
      val oItag = itagOf(o)
      if ((meter?.getMeasuredBitrateBps(oItag) ?: -1L) <= 0L) continue
      val delta = kotlin.math.abs(o.height - f.height)
      val segs = meter?.getMeasuredSegmentCount(oItag) ?: 0L
      if (delta < bestHeightDelta || (delta == bestHeightDelta && segs > bestSegs)) {
        best = i
        bestHeightDelta = delta
        bestSegs = segs
      }
    }
    return best
  }

  /**
   * 2026-09-01 满缓冲试探:降档离开某档时记失败冷却。2026-09-01 晚一致化(用户拍板「既然要
   * 锁三分钟不要例外」):**降档即记冷却,不区分试探/gated/普通降档**——饥饿(buffer-critical)与
   * est 崩塌(滞回)都是该档不可持续的证据,冷却期内该档 gated 与试探一起挡(见候选循环);
   * 冷却本体记 [SabrAbrMemory](墙钟,跨重载有效——21:13 真机案例重载洗掉实例冷却后立即重试)。
   *
   * **P11-151(a,2026-09-20)按原因定时长**:上面那条「不区分」的口径在
   * `logs_live_20260920_220043.log` 出了反例 —— 一次降档(紧跟 seek/操作事件,缓冲从 46s 掉到 9.9s)
   * 就把 720p 锁 180 秒,期间**任何升档路径都碰不到它** ⇒ 画面钉在 144p 而缓冲一直有 25~28 秒。
   * 故:操作事件(seek/手动选档,见 [SabrAbrMemory.recentOperationEvent])后的降档只记
   * [SabrAbrMemory.OPERATION_EVENT_COOLDOWN_MS] 的短冷却(它不代表该档不可持续);
   * 其余(真饥饿/est 崩塌)记 [TRIAL_FAIL_COOLDOWN_MS](180s→**90s**,并可由 (b) 提前解除)。
   */
  private fun markDowngradeFromTrial(nowMs: Long, fromHeight: Int) {
    val opEvent = SabrAbrMemory.recentOperationEvent()
    val cooldownMs = if (opEvent) SabrAbrMemory.OPERATION_EVENT_COOLDOWN_MS else TRIAL_FAIL_COOLDOWN_MS
    val reason = when {
      opEvent -> "op-event(seek/手动选档,非供给不足)"
      lastUpgradeWasTrial -> "trial-fail"
      else -> "supply(gated/普通降档)"
    }
    Log.i(
      "YtSabrAbr",
      "downgrade fail cooldown: ${fromHeight}p excluded ${cooldownMs / 1000}s " +
        "reason=$reason(remain ${SabrAbrMemory.trialFailBlockedRemainSec()}s, survives reload)",
    )
    SabrAbrMemory.noteTrialFail(fromHeight, cooldownMs)
    lastUpgradeWasTrial = false
  }

  // P11-295:companion 改 internal —— DefaultSabrChunkSource 要读 TOP_TIER_MIN_HEIGHT
  // 判断「非顶档升档走快速路径」。仅模块内可见,不扩大公开 API。
  internal companion object {
    /** alpha.9Z:升档所需的最低缓冲水位(us)——降档自救后缓冲重建到这一水位前,不允许弹回高档。 */
    const val UPGRADE_MIN_BUFFERED_US = 30_000_000L
    /**
     * 2026-08-31:冷启动梯子锁(ms)——selection 实例创建(≈cap 释放重建、队列整丢)后这段时间内
     * 禁升档。20:45 真机死亡窗口 8.8s(重建→看门狗),10s 覆盖之;用户拍板起播锁 10s 可接受。
     * 期满档内 ABR 切换不丢样本队列,梯子无缝爬。
     */
    const val COLD_START_LADDER_LOCK_MS = 10_000L
    /** alpha.9Z:降档后升档所需最低缓冲水位(us)——缓冲重建到这一水位前不允许弹回高档。 */
    const val DOWNGRADE_BUFFERED_US = 8_000_000L
    // P11-239:**`TOP_TIER_CRITICAL_BUFFERED_US = 20s`(2026-08-31 B1)已删除** —— 它与补货线
    // (P11-197,11~17s)相撞,导致顶档每个补货周期被判一次饿(§43.7/§43.8)。顶档自此与所有档
    // 共用 [DOWNGRADE_BUFFERED_US];顶档独有的差别只剩「冲顶失败后二次升档的坎」(见其注释)。
    /** 2026-08-30:升档后的水位急救宽限(ms)——新档刚起步缓冲未回填,不能立刻按同一水位反弹降档。 */
    const val DOWNGRADE_AFTER_UPGRADE_GRACE_MS = 5_000L

    // ── P11-326:挂死期间强制评估/降档(docs §76)──────────────────────────────────────────────
    /**
     * 在途视频段 ETA > runway × 本系数(千分比)⇒ 判「来不及落地」。
     * 0.8 与 P11-203 的 `ROUND_TRIP_RUNWAY_FACTOR=2` 同思路:手里要留有裕量,不能等 ETA 恰好等于缓冲。
     */
    const val FORCED_STARVE_ETA_PERMILLE = 800L
    /** 首字节后静默 ≥ 此值 = 硬挂死(此时 fetcher 的 ETA 已返回 -1,只能靠静默本身判)。 */
    const val FORCED_STARVE_SILENCE_MS = 3_000L
    /**
     * P11-329:ETA 腿的最小观察窗口(ms)。请求刚发出 1~2s 时 TCP 慢启动,速率 1~1.5Mbps,
     * ETA 会被高估到 29~77s ⇒ 误降 480p(dev.r2326 真机连续三次)。静默腿不受此限。
     */
    const val FORCED_STARVE_MIN_ELAPSED_MS = 5_000L
    /** 硬挂死分支只在 runway ≤ 此值时才取消(缓冲还厚时给慢滴一点机会,交给 P11-305 让路)。 */
    const val FORCED_STARVE_MAX_RUNWAY_MS = 12_000L
    /** 两次强制取消的最小间隔(ms):防同一段反复 cancel → 反复重发。 */
    const val FORCED_CANCEL_MIN_INTERVAL_MS = 4_000L
    /**
     * P11-385:在途视频载荷 ≥ 此值 = 「大段」(4K 一段 10~46MB;1440p 段约 4~7MB;1080p 及以下
     * 都在 3MB 内)。只有大段的前几秒速率才会被服务端铺量/慢启动严重低估。
     */
    const val FORCED_STARVE_LARGE_PAYLOAD_BYTES = 6L * 1024 * 1024
    /** P11-385:大段在途的观察窗口(ms)——窗口内不按 ETA 判饿,到点仍未读出 1/4 才允许判。 */
    const val FORCED_STARVE_LARGE_OBSERVE_MS = 12_000L
    /** P11-385:缓冲只剩这么多 runway 时不再等(救急优先于「样本是否可信」)。 */
    const val FORCED_STARVE_LARGE_MIN_RUNWAY_MS = 3_000L

    /**
     * P11-312(A):普通降档后的水位急救宽限(ms)。历史校核(§72.6):35 次 `buffer-critical → 360p`
     * 里大多数是「720→480 普通降档 → 1~2s 内再降 360」;切档丢旧档缓冲造成的低水位不是新档供给不足。
     * 2s 覆盖历史上绝大多数双降间隔;超过 2s 的残余由 [SWITCH_ARTIFACT_MEAS_GRACE_MS] 那条兜。
     */
    const val DOWNGRADE_AFTER_DOWNGRADE_GRACE_MS = 2_000L

    /**
     * P11-312(B):刚降到的新档「meas 未知」按切换伪影处理的窗口(ms)。新档从 init 到攒够
     * 3 条实测需要时间;窗口内若 est 有余量且往返容得下缓冲,不再按 P11-188
     * 的「未知 ⇒ 不 suppress」放行水位急救。只对上次降档的目标档生效(index 精确匹配)。
     */
    const val SWITCH_ARTIFACT_MEAS_GRACE_MS = 5_000L

    /**
     * P11-177:水位急救降档的带宽闸余量(千分比)。`est` 必须 ≥ 当前档声明码率 × 1.15 才算
     * 「带宽真撑得住」。理由:升档重锚会把 est 基线设成**恰好等于**新档声明值
     * (`upshift reseed: est baseline → 3801810`),旧口径 `est >= 声明` 因此恒真 ⇒ 每次升档后
     * 都必然 suppress 掉急救降档(真机 2026-09-23 连成 60~90s 一轮的重载循环)。
     */
    const val BUFFER_CRITICAL_GATE_MARGIN_PERMILLE = 1150L

    /**
     * P11-321:水位急救降档**改选目标档**的门槛(千分比)。相邻低档的声明码率 >
     * 实测供给 × 本系数才改选「码率 ≤ 供给」的最高低档;否则保持相邻档,避免边界多降。
     * 实测供给 = max(活跃 est, 60s susRaw)。历史校核(299 份日志,去重后 128 次可评估
     * `buffer-critical downgrade`):严格口径只改 14 次,1 次真修复(23:22:22 1440p→1080p@9.2M,
     * 而 est=5913K/susRaw=6317K)、1 次疑似误伤;若 cap 再留 0.9 余量会多降 27 次、7 次 est
     * 边界多降 ⇒ 取 1.15、不留额外余量。
     */
    const val DOWNGRADE_TARGET_SUPPLY_MARGIN_PERMILLE = 1150L

    /**
     * P11-203:水位急救降档闸的**交付节奏**余量(倍)。闸除「平均带宽够」之外还要求
     * `水位 ≥ 最近一次本档往返 × 本系数` —— 即水位至少容得下两次往返(下一段在路上时手里还得有货)。
     * 依据(真机 2026-10-06):4K 档单笔往返 4.6~7.4s、水位 3s,`est/meas` 全达标却结构性供不上,
     * 每轮都以 8s 看门狗整场重载收场(见 docs §39.12)。取 2:一次往返在途、一次兜底。
     */
    const val ROUND_TRIP_RUNWAY_FACTOR = 2L

    /**
     * P11-178:零字节挂死证据的有效窗口(ms)——本档最近一次静默超时在此窗口内,即视同供给证据
     * (视同跌破水位线 + 免掉带宽闸 + 免掉「仍在回落」判据)。见 updateSelectedTrack 的证据注释:
     * 窗口存在的原因是「挂死期间不会有评估」,证据必须在**挂死结束后的第一次评估**仍然成立;20s
     * 覆盖静默超时(8s)+ 重试交付(实测 17.3s)这一段,更长则由 8s 水位线判据自然接管。
     */
    const val SILENCE_HANG_EVIDENCE_MS = 20_000L

    /**
     * P11-331:挂死证据能绕过缓冲标准的上限(us)。缓冲 ≥ 此值时,一笔挂死不足以降档。
     * 历史 32 次 `silenceHang=true` 降档:15 次 <8s、3 次 10~11s、约 14 次 ≥15s(最大 41s);
     * 12s 覆盖前两组(含 P11-178 原始 9.9s 案例),剔除健康缓冲误降。
     */
    const val SILENCE_HANG_MAX_BUFFER_US = 12_000_000L

    /** 2026-08-30:升档后禁止 est 回降宽限(ms)——重锚精确锚在新档门槛,起步期小样本会立刻打回。 */
    const val UPGRADE_DOWNGRADE_GRACE_MS = 10_000L

    /**
     * P11-286:两次升档之间的最小间隔(ms)+「当前档必须已交付 media」的 settle 窗口。
     * 真机 alpha.5 起播 480→720→1080 在 3s 内连跳,新档 media 全挤在途 → 13s/19.8s BUFFERING。
     * 4s 覆盖一次 init+首段的正常往返;快速链路只是晚几秒到 1440p,换取起播不抖。
     */
    const val UPGRADE_SETTLE_MS = 4_000L

    /**
     * P11-295:起播梯子快速连跳窗口(ms)。窗口内**非顶档**升档不套 settle,恢复 P11-286 前
     * 「ABR 跑在播放器前面、深缓冲下中间档被跳过」的行为(老日志 r2187/r2188 实测 1.6s 连跳
     * 1080→1440、解码器只重配 720→1440)。稳态与顶档仍走 settle。
     */
    const val STARTUP_RAMP_MS = 60_000L
    /** 2026-08-30 方案B:顶档(4K 级)定义高度门槛——组内最高档 height ≥ 此值时启顶档 sustained 加码。 */
    const val TOP_TIER_MIN_HEIGHT = 2160

    // ── P11-326:升档分级稳定闸(docs §76)──────────────────────────────────────────────────────
    /** 从这个高度起启稳定闸(≤1080p 维持旧的 max(est, cap) 口径)。 */
    const val STABLE_UPSHIFT_MIN_HEIGHT = 1440
    /** 1440p 升档的断流否决窗口(ms):窗口内有过在途中途断流/请求失败 ⇒ 本轮不爬。 */
    const val STABLE_UPSHIFT_GAP_WINDOW_MS = 15_000L
    /** 2160p 升档的断流否决窗口(ms):顶档段更大,窗口取更长。 */
    const val TOP_TIER_STABLE_GAP_WINDOW_MS = 20_000L
    /** 2160p 的稳定供给余量(千分比):need×1.1 ≤ min(sustained, cap) 才许升。 */
    const val TOP_TIER_STABLE_MARGIN_PERMILLE = 1100L

    /**
     * P11-192:换组的滑窗(ms)——窗口内某族被记满 [FAMILY_FAIL_THRESHOLD] 次「不可持续」才考虑换组。
     * 取 10min 是**刻意跨过 90/180s 冷却**:同一族的两枪常被冷却隔到几分钟开外(真机 15:44:52 与
     * 15:50:22 相隔 5.5min),窗口短了就永远攒不到两枪。
     */
    const val FAMILY_FAIL_WINDOW_MS = 600_000L

    /** P11-192:换组阈值(次)。1 次太敏感(一次抖动就换解码器),2 次 = 同一堵墙撞两回。 */
    const val FAMILY_FAIL_THRESHOLD = 2

    /** P11-192:换出后原组的冷静期(ms)——与顶档冷却同量级,期满允许回退(用户拍板)。 */
    const val FAMILY_SWITCH_COOLDOWN_MS = 180_000L

    /**
     * P11-193:升档缓冲地板的**豁免窗口**(ms)——selection 实例创建后这段窗口内,爬到
     * [STARTUP_CLIMB_MAX_HEIGHT] 及以下不需要 [UPGRADE_MIN_BUFFERED_US] 缓冲,保住「起播首爬不被卡」。
     * 取 30s:真机两次致死的 4K 攀爬分别发生在实例创建后 66s / 122s,均在窗口外。
     */
    const val STARTUP_CLIMB_WINDOW_MS = 30_000L

    /** P11-193:豁免窗口内允许免缓冲爬到的最高档。再往上(1440p/2160p)一律要缓冲地板。 */
    const val STARTUP_CLIMB_MAX_HEIGHT = 1080

    /**
     * P11-392:起播豁免还要求**播放头在开头**(ms)。中途重载(seek 后 stall / 手动换档 / 会话重建)
     * 同样会重置实例创建时间,但播放头早已不在开头 —— 那种情况必须走 15s 缓冲地板。
     * 真机 r2476 23:57:22 在 0.3s 缓冲上"冷启动爬档"升 1080p,随后立刻降回并整场重载。
     */
    const val STARTUP_CLIMB_MAX_POSITION_MS = 30_000L
    // P11-255:原 `TOP_TIER_SUSTAINED_PERMILLE = 1100L`(顶档升档 sustained ≥ 声明×1.1)已删 ——
    // 顶档升档不再另设依据,与其他档同一条底链。理由见 updateSelectedTrack 里 P11-255 的长注释与
    // docs/youtube-sabr-abr-upshift-notes.md §55。

    /**
     * P11-153:满缓冲试探允许的最大「超容量」倍率(千分比)。
     *
     * 满缓冲试探的初衷是绕过**偏悲观**的 est/sus 估计(pacing 失真),不是授权跳到喂不动的档;
     * 超过实测容量这一倍率的跳档已被真机证明会把画面冻住(见 [trialOverCapacity] 处注释)。
     */
    const val TRIAL_MAX_OVER_CAPACITY_PERMILLE = 1500L

    /**
     * P11-300(2026-10-28 真机):选中档 `required > effective` 连续该时长后,解除「缓冲够就不降档」
     * 的 hold。切档要 `2×往返`(本场 roundTrip=16.9s,2×≈34s;缓冲 hold 到 8s 才降已没有跑道)。
     * 取 10s:足够排除单笔抖动(P11-240 的原始顾虑),又能在缓冲见底前留出切换时间。
     */
    const val DOWNGRADE_SHORTFALL_MAX_MS = 10_000L

    /**
     * P11-153(①b):重锚(升档重锚 est 基线)允许的最大「超实测容量」倍率(千分比)。
     * 声明值本身失真时,以实测容量为准夹住,别把假数据锚进 est 基线。
     */
    const val RESEED_MAX_OVER_CAPACITY_PERMILLE = 1200L
    /**
     * 2026-08-30:顶档定向冷却时长(ms)——水位急救从顶档降下后,顶档 excludeTrack 这段时间,
     * 防「重填突发过门槛→升 4K→贴地漏光→又降」边缘横跳(23:28-31 真机 3.5min 两轮循环)。
     * 只锁顶档,低档升降不受影响;3min 覆盖一个完整误批-回填周期(周期 ~55-85s)。
     */
    const val TOP_TIER_BUFFER_CRITICAL_COOLDOWN_MS = 180_000L
    /**
     * 2026-08-31:当前档降档判据滞回余量(千分位)——降档门槛 = required×0.85,升档门槛 = required
     * 全额,双阈值差 15% 作死区。est 巡航骑在相邻档门槛 ±10% 时(00:01-00:04 真机 1440p↔1080p
     * 每周期穿线)不再切;真饿(est < required×0.85)照降,水位急救兜底。与「升档后 10s 禁回降」互补:
     * 那管升档起步期,本滞回管稳态临界期(不限时)。
     */
    const val DOWNSHIFT_MARGIN_PERMILLE = 850L
    /**
     * 2026-09-01:试探水位线地板(us)——「满缓冲=供给富余」证据的最低可信线;30s bufferMax 档
     * (0.8×28s≈22s)也在线上,地板只在更小水位时兜底。
     *
     * P11-225 曾在此并列一个 `TOP_TIER_CLIMB_FLOOR_US = 20s`(顶档升档地板)—— **P11-251 已删**:
     * 它与 P11-230 的「高档缓冲上限 20s」同值相撞(1440 是上限生效的最低档)⇒ 停在 1440p 时缓冲
     * 被压在 19.9s,顶档永远凑不够地板 ⇒ 4K 结构性进不去。全档统一用 [TRIAL_FLOOR_BUFFERED_US],
     * 顶档的 `2×往返` 项由 [climbFloorUsFor] 独立给出。见 docs §54。
     */
    const val TRIAL_FLOOR_BUFFERED_US = 15_000_000L
    /**
     * 2026-09-01:试探失败档冷却(ms)——试探扛不住的档冷却这段时间,防每轮回填都重试同一堵墙;
     * 与顶档定向冷却同值(3min 覆盖一个完整误批-回填周期)。
     */
    const val TRIAL_FAIL_COOLDOWN_MS = 90_000L

    /**
     * P11-151(b):提前解除降档冷却所需的**健康缓冲水位**。缓冲回到这一水位且实测带宽已超过被锁档的
     * 声明码率(×1.1)⇒ 解除该档冷却,不再死等 [TRIAL_FAIL_COOLDOWN_MS]。
     */
    const val EARLY_CLEAR_BUFFERED_US = 20_000_000L
    /**
     * 2026-09-01 晚(浅填充防线):试探准入的本实例历史最高水位下限——重载/冷启动后 maxObserved
     * 归零会令试探线跌到 17s(21:08:46 真机在 bufS=20s 就试探 1440p),必须先见过一次像样回填
     * (≥25s)才许试探。bufferMax=30s 用户档(fill ~28s)仍可用。
     */
    const val TRIAL_MIN_CEILING_US = 25_000_000L
    /**
     * 2026-09-01 晚(试探熔断,21:14 真机 bufS=0s 案例):试探档缓冲跌破此线且仍在下漏 → 无视
     * 水位急救阈值与 5s 宽限立即降档。试探是自己批准的,亏空秒退。
     */
    const val TRIAL_ABORT_BUFFERED_US = 15_000_000L
    /** 2026-09-01 晚:试探熔断宽限(ms)——升档后首个评估循环内不熔断(防重锚瞬间误判)。 */
    const val TRIAL_ABORT_GRACE_MS = 2_000L
    /**
     * 2026-09-03:缓冲读数塌方守门余量(us)——两次评估间水位衰减超过「墙钟时长 + 此余量」判为
     * 服务端 bufferedRange reset 伪降档证据(23:44:15 真机 17s 内掉 48.8s),跳过本轮水位降档。
     * 余量吸收评估时戳与水位读数的轻微异步;真饿(≤1s/s 自然回落)与 seek 后的合法骤减
     * (下一轮即恢复正常速率)不受影响。
     */
    const val BUFFER_COLLAPSE_MARGIN_US = 2_000_000L
  }

  override fun getSelectionReason(): Int = androidx.media3.common.C.SELECTION_REASON_ADAPTIVE

  override fun getSelectionData(): Any? = null
}

/**
 * 注入 DefaultTrackSelector 的 factory:混合 mime 视频组(DefaultSabrChunkSource 建的 5 轨自适应组)
 * 走 [createAdaptiveTrackSelection] 返回按 height 选档的 selection;单轨组仍由父类 Factory 返回
 * FixedTrackSelection;音频等无 height 组由 selection 内部退化给父类码率选档。
 */
class HeightAwareAdaptiveTrackSelectionFactory : AdaptiveTrackSelection.Factory() {

  /**
   * P11-128:起播档**锁高**(可空;非空 = 只允许该高度的档上屏,语义 = 旧 `setMinVideoSize(…,H)` +
   * `setMaxVideoSize(…,H)` 双锁)。
   *
   * **为什么搬到选择内部**:旧做法改的是 `TrackSelectionParameters`,那是 `DefaultTrackSelector` 的
   * **选择集**输入 —— cap 一变就换出一个「轨道集不同的新 selection」,media3 无法沿用 →
   * `SabrMediaPeriod.releaseDisabledStreams` 释放 ChunkSampleStream、`selectNewStreams` 重建
   * (**样本队列整体丢弃**)。真机实测(2026-09-20 `logs_live_20260920_091404.log`):首帧后 32ms 松开 cap
   * → `init trackType=2 trackSelLen=3→6` → `bufS=0.0` + `videoFmt=null` + `loadPositionMs=0` 重装 →
   * **1.16s 后才重新出帧**;文档 §19.2 早已把它记为「每次会话必经的队列整丢点」。
   * 搬到选择内部后选择集自始至终不变,松开只是「允许选更高档」→ **原地换档,零重建**。
   *
   * 写入时机:player 在 `prepare()` 前赋 [startupLockHeight];释放:首帧回调调 [releaseStartupLock]。
   * 选择类每次 `updateSelectedTrack` 现读本值,故释放无需通知已创建的实例。
   */
  @Volatile var startupLockHeight: Int? = null

  /**
   * P11-133:用户选的 YouTube 解码器族(`YoutubeCodecPreference.codecKey`;null = Auto)。
   * 与 [startupLockHeight] 同时机写入(player 在 prepare 前),选择类每次评估现读。
   */
  @Volatile var preferredCodecFamily: String? = null

  /**
   * 2026-09-20(C1):当前播放的视频 id —— 供 selection 从 [SabrStreamRegistry.serverServedItags] 读
   * 「该视频上服务端推过的 itag」。由播放器在 prepare 前写入(与 [startupLockHeight] 同时机)。
   */
  @Volatile var serverServedVideoId: String? = null

  /** P11-128:松开起播锁高(首帧后调)。下一次 `updateSelectedTrack` 即生效,无重建。 */
  fun releaseStartupLock() {
    startupLockHeight = null
  }

  override fun createAdaptiveTrackSelection(
    group: TrackGroup,
    tracks: IntArray,
    type: Int,
    bandwidthMeter: BandwidthMeter,
    adaptationCheckpoints: ImmutableList<AdaptiveTrackSelection.AdaptationCheckpoint>,
  ): AdaptiveTrackSelection =
    HeightAwareAdaptiveTrackSelection(
      group, tracks, bandwidthMeter, { startupLockHeight }, { preferredCodecFamily },
      { com.kirin.mt.core.youtube.sabr.SabrStreamRegistry.serverServedItags(serverServedVideoId) },
      { com.kirin.mt.core.youtube.sabr.SabrStreamRegistry.hasMaterialSession(serverServedVideoId) },
      // P11-164:选择集重建时继承「当前档」(进程级记忆,按 serverServedVideoId)。
      { com.kirin.mt.core.youtube.sabr.SabrStreamRegistry.rememberedVideoItag(serverServedVideoId) },
      { itag -> com.kirin.mt.core.youtube.sabr.SabrStreamRegistry.rememberVideoItag(serverServedVideoId, itag) },
    )
}
