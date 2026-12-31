# B站 space(UP 主页)接口风控 / 频控笔记

本文件记录 **实测确认过** 的 `api.bilibili.com` space 系接口行为,供以后排查
「UP 页资料/统计/投稿列表显示 0 或空」这类问题时直接对照,不必重新试错。

## 1. 进一次 UP 页会打出哪些请求

`UpSpaceScreen` / `MobileUserSpaceScreen` 打开时会**在同一秒**发出:

| 调用 | 接口 | 签名 | 由谁发 |
| --- | --- | --- | --- |
| 资料 | `x/space/acc/info`(`mid` + `platform=web` + `web_location=333.1387`) | wbi(`w_rid`) | `SpaceProfileRepository.fetchAccInfo` |
| 统计 | `x/relation/stat`(`vmid`) | **无签名** | `SpaceProfileRepository.fetchRelationStat` |
| 投稿列表 | `x/space/wbi/arc/search` | wbi | `SpaceVideoRepository` |
| 关注态 | `x/relation`(`fid`) | — | `VideoRepository.checkFollowStatus` |

四个请求同一秒落地,足以触发 B站 对 space 接口的**频控**。

**P11-325(2026-11-14)起串行化**:资料 + 统计 + 关注态先跑,`profileLoadedMid/RetryKey`
写回后才启动投稿列表;移动端同理(键加 `profileLoadedMid`)。目的不是省请求,而是把
「同秒 4 发」压成「先 2~3 发、落定后再 1 发」,避开 -799/412 的触发窗口。

## 2. 风控 / 频控码语义(实测)

| 码 | 含义 | 是否瞬态 | 处置 |
| --- | --- | --- | --- |
| `-799` | 请求过于频繁(**频控**) | 是,~2s 窗口 | 退避重试 |
| `412`(HTTP) | 风控页(HTML body) | 是 | 退避重试 |
| `-352` | 风控校验失败(指纹/buvid 不满足) | 多数是 | 退避重试,必要时刷新 buvid/wbi key |
| `452` / `-452` | 首进 warm-up 软风控 | 是 | 退避重试 |
| `-401` | 非法访问(**完全不带 cookie 时**) | 否 | 不重试 |
| `-101` | 账号未登录(`x/relation/followings` 需要登录) | 否 | 不重试 |

判据统一收敛在 `SpaceHttpSupport`:可重试码 `-352/-799/452/-452` + HTTP `412/429/5xx`,
梯子 `InteractiveRetryDelaysMs = 2s/4s/8s/12s`(P11-325 由 2s/4s/6s 拉长,见 §5)、
`RecoveryRetryDelaysMs = 1.2s/2.4s`、`RecoveryFallbackRetryDelaysMs = 1.2s`。
**新加 space 调用必须复用这套策略,不要自判**。

## 3. 2026-09-25 实测结论(避免以后走弯路)

同款请求(同 UA / space `Referer`+`Origin` / `sec-ch-ua` / 走 `x/frontend/finger/spi` 拿真
`buvid3`+`buvid4` 再带上)在本机复现:

- **`x/space/acc/info` 旧路径没坏**:带 buvid 时 `code=0` + 正确昵称(`影视飓风`);
  **不要**切成 `x/space/wbi/acc/info` —— 它反而返回 `-352`(签名)/ `-403`(无签名),需要比
  buvid 更完整的指纹参数。
- **`x/relation/stat` 无需签名、无需登录**:裸请求即返回真实 `following`/`follower`。
  抽查 117 个 UP,仅 3 个 `following:0` —— 那 3 个是 UP 自己关了「公开我的关注列表」
  (空间隐私设置),属**服务端真 0**,不是 bug。
- **`-799` 与 buvid 有效性无关**:间隔 70s 的三发 A/B(无 cookie / 伪造 buvid / spi 真 buvid)
  分别拿到 `-401` / `code=0` / `-799` ⇒ 它随**请求节奏**波动,是瞬时频控而非身份问题。
  ⇒ 唯一的正确处置是**退避重试**,不是换接口/换 cookie。

## 4. 已知坑

- `SpaceProfileState.Failed` 目前**没有 UI 渲染分支**(TV 只有视频列表失败才有 `FeedStatusScreen`),
  资料请求失败时页面静默回落到视频卡带来的昵称头像 + 统计行 `0/0`。P11-179 已让
  `acc/info` 失败但 `relation/stat` 成功时返回「空资料 + 真统计」,不再让统计一起变 0;
  若要再加可见的「加载失败 + 重试」入口,需同时改 TV / 移动端两套页面与 6 个 locale 字符串。
- `x/relation/stat` 的 `whisper` / `black` 只对本人有意义(他人恒 0),别拿来当数据源。
- 排查时先看这三个日志:
  `BiliSpaceProfile`(资料:每级 fallback + `profile mid=… ok/partial fans=… following=…`)、
  `BiliVideoRepository`(投稿列表:`retry attempt=N delayMs=…` / `ok … videos=N`)、
  `BiliSpaceHttp`(buvid 供给:`buvid ready source=spi/fallback`)。

## 5. 2026-11-14:412 窗口约 20s(用户「进入B站主页不定时会有412 加载失败」)

真机日志 `logs_live_20261114_195004.log`(3.1.3-alpha.3):

- 17:01:00 进 UP 主页(mid=703057028):同一秒 `acc/info` 返回 **-799**,`arc/search` 返回
  **HTTP 412**(HTML「请求被拒绝」)×4,旧梯子 2s/4s/6s 全部撞 412,12s 后放弃 → 页面显示加载失败。
- 18:01:09 进 mid=3546619609876957:同样 412×4(12s 内);**18:01:29 同一 mid 再请求即
  `ok raw=30`** —— 风控窗口约 **20s**,旧 12s 梯子刚好差一口气。
- 结论:412 是**节奏型瞬时风控**,与签名/buvid 无关(同一请求 20s 后原样成功);处置是
  ①进页串行化请求(§1);②重试梯子覆盖 ≥20s(§2 的 2s/4s/8s/12s)。两处均已在 P11-325 改。

## 6. 社区方案(2026-11-14 查证并落地)

参考:[yt-dlp #9119](https://github.com/yt-dlp/yt-dlp/issues/9119)(412 主因是缺 buvid cookie)、
[RSSHub 26c5fa2](https://github.com/DIYgod/RSSHub/commit/26c5fa28)(无需浏览器构造匿名 cookie +
换接口兜底)、B站 -352 风控逆向(签名/UA/dm_img_*/IP 多维度)。

- **免签名兜底接口(已落地,P11-326)**:`GET https://api.bilibili.com/x/series/recArchivesByKeywords
  ?mid=<mid>&keywords=&ps=30&pn=1&orderby=senddate` —— 不需要 WBI 签名、不需要 `dm_img_*`,匿名实测
  `code=0` 并返回同一 UP 的全部投稿(含 bvid/title/pic/pubdate/duration/stat.view/aid/upMid)。
  限制:只按发布时间排序(click/stow 会退化成 senddate),无 owner 昵称/头像(页面头部来自 acc/info)。
  本项目实现:主接口**先单发一次**,命中 `SpaceHttpSupport.isRetryableFailure` 就立即切该兜底
  (不用等满 2/4/8/12s 梯子);兜底也失败才回到原重试 / Recovery 链。
- **完整访客 cookie(未落地,候选)**:RSSHub 用 `x/frontend/finger/spi` + `GenWebTicket` 组装
  `buvid3/buvid4/b_nut/_uuid/b_lsid/buvid_fp/bili_ticket`;yt-dlp 结论是 412 的直接诱因是缺 `buvid3`。
  本项目 space 投稿请求当前**只带 SESSDATA**(对齐 BV 的"多带反而触发风控"),与社区结论存在冲突;
  若后续兜底接口也被限流,再评估给主接口补 buvid3/buvid4(已有 `SpaceHttpSupport.ensureBuvidCookies`)。
- **其余已知维度**:WBI 签名必须正确、UA 用常见浏览器值、`dm_img_list/dm_img_str/dm_cover_img_str`
  不能是异常值、控制翻页频率、避免机房 IP。

## 7. 2026-12-31:点视频"都报 412"——先补可观测性(P11-393)

真机 `logs_live_20261231_235801.log`(4.0.2-alpha.3,SM-S9480,23:18:03~23:58:01):

- 23:29:37 / 23:57:06 `BV1hNUfz9Ewz`、23:57:50 `BV1VT2tzNEcR` 三次点播,日志里都只有
  `MobilePlayer: loadRequest ... cid=0`,之后**没有任何 B站请求、状态码或异常日志**。
- 同时段 23:57:33 `BiliDynamicFeed: dynamic feed items=21` 正常 ⇒ 账号/`SESSDATA` 有效;
  本机直连 (无登录) 请求同一 BVID 的 `x/web-interface/view` 返回 `HTTP 200 / code=0` ⇒ 不是 B站全站 412。
- 用户关掉系统代理后仍报 412;随后实测**同一账号切手机流量即可正常播放** ⇒ 账号/`SESSDATA`
  没问题,问题在**家庭宽带出口 IP** 被 B站风控(与同一时段 Google 对该 IP 回 sorry 验证页吻合)。
  注意本机(同一家庭网络)匿名请求 view 接口仍是 200 ⇒ 更像"被标记 IP + 登录态请求"组合触发,
  而不是该 IP 对所有请求一律拦截;具体落在 `view` 还是 `playurl` 待下面的日志确认。
- 用户补充:故障期间**简介(view)、评论(reply)、播放(playurl)三条不同接口一起失败**,而
  动态流(23:57:33)能过 ⇒ 不是单个接口的参数/签名问题,是这条网络路径上"带登录态的 B站 API
  请求"整体被风控(动态流阈值不同);同一 Wi-Fi 下"先切移动再切回"即可恢复,`release` 从未切网
  ⇒ 一直 412,说明卡的是本机首次建连时的那套网络状态(系统代理/连接池/DNS),不是持续 IP 封禁。

**P11-393 上线后真机复现(dev.r2480,01-01 00:10:14,Wi-Fi)**

```
W BiliMT:BiliApi: GET api.bilibili.com/x/web-interface/view -> http=412 sess=false
  body=<!DOCTYPE html> <html lang="zh-cn"> <head> <meta http-equiv="Access-Control-Allow-Origin" ...
W BiliMT:MobilePlayer: loadRequest failed bvid=BV1xe21z6Ewo cid=0: Bilibili request failed with status 412
```

- 卡在 **`x/web-interface/view`**(取简介/元数据与 cid),不是 `playurl`,更不是 CDN;body 是 B站风控 HTML。
- 这次 `sess=false`(debug 包未登录也能复现),说明**匿名 view 也 412**,不是账号/登录态触发。
- 同一时刻本机(同一家庭网络)用**同样的桌面 UA + Referer、不带 cookie**请求同一 URL:
  IPv4 `223.111.252.67` 与 IPv6 `2409:8c20:5624::57` 都是 `HTTP 200 / code=0` ⇒ **家庭出口 IP 没有被 B站封**。
- 同进程 3 秒前 `api warmup ok: 168ms`(`x/frontend/finger/spi`)成功 ⇒ 同一 host 的可达性正常,
  是 `view` 这类接口的风控阈值不同。
- 00:10 同一份日志里 YouTube 走的是 `proxy=HTTP @ 127.0.0.1:10808`(系统代理开着,且 sw.js_data 200),
  而手机流量下没有这个系统代理、播放正常 ⇒ 最可能是**手机 Wi-Fi 流量经系统代理节点出去**,该节点
  出口 IP 被 B站风控(动态/buvid 等宽容接口能过,view/playurl 不行)。

失败不可见的原因(本次改动修掉):

1. `BiliApiClient` 全类没有日志,`BiliNetworkException` 只把
   `Bilibili request failed with status 412` 抛给上层;
2. `MobilePlayerScreen.loadRequest` 的 `catch` 只把 `error.message` 写进 `Failed` 状态,不落日志;
3. 因此"UI 显示 412、日志一片空白"。

P11-393 改动:`createApiClient()` 增加非 2xx 记账拦截器(`BiliMT:BiliApi`,
方法 + host + path + status + `sess=` + body 前 160 字,不含 Cookie/query);移动端
`loadRequest` 失败补 `loadRequest failed bvid/cid: message` 带栈。复现后即可确定 412
落在 `view` 还是 `playurl`,再决定是按 §5 的"节奏型风控"加退避,还是按 §6 补 buvid/签名维度。

### 7.1 P11-395:view 按 Web 客户端身份发

同一酒店 Wi-Fi 下(01-01 凌晨)浏览器打开 B站 页面/官方 App 正常,而我们 App 的 `view` 412。
差别在请求身份:原来的 `x/web-interface/view` 是一条**零 cookie、无 WBI、无 dm_img** 的裸请求。

改动(`PlaybackRepository.fetchVideoView`):

- 参数补 `dm_img_list/dm_img_str/dm_cover_img_str`(与 space 主路径同款、已验证可用);
- WBI 签名(取 key 失败退回原样);
- cookie 附 `buvid3/buvid4`(`SpaceHttpSupport.ensureBuvidCookies`);带登录态时仍只附
  `SESSDATA`(对齐 BV,不塞 DedeUserID);
- `BiliPlaybackHeaders` 新增 `buvid3/buvid4/webApi` 开关,`webApi=true` 才补
  `Accept/Accept-Language/sec-ch-ua/Sec-Fetch-*`(取流 CDN 不受影响);
- 命中 412 退避 1.5s 重试一次(覆盖瞬时限流窗口)。

评论接口(`x/v2/reply`)目前仍是裸 `SESSDATA`,若同样 412 可按本节的同一套身份补齐。
