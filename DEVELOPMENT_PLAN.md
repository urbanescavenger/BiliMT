# BiliMT 开发计划

## 目录

- [目标](#目标)
- [目标成果](#目标成果)
- [当前边界与暂缓内容](#当前边界与暂缓内容)
- [项目布局](#项目布局)
- [技术栈](#技术栈)
- [设计语言](#设计语言)
- [首页主题与玻璃视觉专项](#首页主题与玻璃视觉专项)
- [设计令牌](#设计令牌)
- [架构](#架构)
- [AI 实施约束](#ai-实施约束)
- [确定性焦点系统](#确定性焦点系统)
- [Media3 播放数据源规范](#media3-播放数据源规范)
- [PlayerView Surface 策略](#playerview-surface-策略)
- [图片解码和缓存策略](#图片解码和缓存策略)
- [弹幕帧循环规范](#弹幕帧循环规范)
- [生命周期保存策略](#生命周期保存策略)
- [B 站网络兼容规范](#b-站网络兼容规范)
- [Baseline Profile 策略](#baseline-profile-策略)
- [从 Flutter 到原生的功能映射](#从-flutter-到原生的功能映射)
- [里程碑](#里程碑)
  - [Phase 1：原生工程骨架](#phase-1原生工程骨架)
  - [Phase 2：核心 API 和 Session 层](#phase-2核心-api-和-session-层)
  - [Phase 3：首页和 TV 导航](#phase-3首页和-tv-导航)
  - [Phase 4：点播播放器](#phase-4点播播放器)
  - [Phase 5：弹幕和快进预览](#phase-5弹幕和快进预览)
  - [Phase 6：收尾与发布](#phase-6收尾与发布)
  - [Phase 7：剩余页面和设置](#phase-7剩余页面和设置)
  - [Phase 8：构建、体积和性能收尾](#phase-8构建体积和性能收尾)
- [当前可用范围](#当前可用范围)
- [移动端 UI 移植(mobile 分支)](#移动端-ui-移植mobile-分支)
  - [背景与决策](#背景与决策)
  - [已完成（均走云编译闭环，alpha tag 发布）](#已完成均走云编译闭环alpha-tag-发布)
  - [后续路线图（按优先级）](#后续路线图按优先级)
  - [已知问题 / 后续待修](#已知问题--后续待修)
  - [待修：空降助手首次进入识别不到广告段](#待修空降助手首次进入识别不到广告段)
  - [工程约束（移动端专用）](#工程约束移动端专用)
- [YouTube 内容集成（P11）](#youtube-内容集成p11)
  - [已定方案](#已定方案)
  - [播放（P11-09）实现要点](#播放p11-09实现要点)
  - [播放高清（P11-14）实现要点](#播放高清p11-14实现要点)
  - [反爬与废弃端点（实测关键）](#反爬与废弃端点实测关键)
  - [里程碑](#里程碑-1)
  - [TV 版 vs 移动端 YouTube 功能差异待办（P11-19）](#tv-版-vs-移动端-youtube-功能差异待办p11-19)
  - [发布](#发布)
- [测试计划](#测试计划)
- [发布策略](#发布策略)
- [风险清单](#风险清单)
- [已知崩溃 / 待修问题](#已知崩溃--待修问题)
  - [C-01 应用内更新下载 SSL 握手失败崩溃](#c-01-应用内更新下载-ssl-握手失败崩溃)
  - [Y-01 YouTube SABR 播放 RELOAD_PLAYER_RESPONSE 终端失败（部分视频无法播放）](#y-01-youtube-sabr-播放-reload_player_response-终端失败部分视频无法播放)
  - [F-01 TV 视频退出后焦点被头像抢占（播放后焦点消失）](#f-01-tv-视频退出后焦点被头像抢占播放后焦点消失)
- [实现原则](#实现原则)
- [NDK / so 引入原则](#ndk--so-引入原则)
- [已定决策](#已定决策)

## 目标

将 BiliTV 重写为原生 Android TV 应用，技术栈使用 Kotlin 和 Jetpack Compose，同时保留当前 Flutter 项目作为行为参考和回退版本。BiliMT 基于 BiliTVNative 1.0.0 继续开发。

这次重写的目标是改善电视遥控器操作响应、降低安装包体积和空闲内存，并保持现有播放行为兼容。

## 目标成果

- 使用 Kotlin 和 Jetpack Compose 构建原生 Android TV 应用。
- 与当前 Flutter 版 BiliTV 达成功能等价。
- D-pad 遥控器焦点导航更快、更可预测。
- 第一版主发 `armeabi-v7a` 发布 APK，体积小于当前 Flutter 构建。
- 低端 Android TV 设备上的空闲内存更低。
- B 站播放、登录、历史、搜索、弹幕和设置流程稳定可用；直播后续单独评估。

## 当前边界与暂缓内容

- 跨平台支持。
- 复刻完整插件系统。
- 复用 Flutter UI 代码。
- 直播播放和直播弹幕，直到用户明确要求恢复。
- 在当前单 app 模块稳定前拆分多 Gradle 模块。
- 引入 Room、Koin 或 Compose Navigation；当前代码没有使用这些依赖，只有出现明确需求时再评估。

## 项目布局

原生项目放在 Flutter 项目旁边：

```text
C:\Users\Kirin\OneDrive\Code\
  BiliTV\             # 现有 Flutter 实现，保留作为参考
  BiliMT\       # 新 Kotlin + Compose 实现
```

当前 Android 包名：

```text
com.kirin.mt
```

当前源码布局：

```text
BiliMT/
  app/
    src/main/java/com/kirin/bilitv/
      BiliTvApplication.kt
      MainActivity.kt
      core/
        app/
        auth/
        cache/
        i18n/
        image/
        model/
        network/
        player/
        settings/
        storage/
      ui/
        account/
        common/
        feed/
        focus/
        glass/
        home/
        i18n/
        login/
        player/
        search/
        settings/
        shell/
        theme/
```

初期使用单 Android app 模块。等主流程稳定后，再考虑拆分多模块。

## 技术栈

核心：

- Kotlin 2.x
- JDK 17
- Android Gradle Plugin 9.x
- Gradle 版本目录 / `libs.versions.toml` 统一管理依赖版本
- minSdk 当前为 23；如果 Compose、Media3 和目标设备测试都稳定，再评估降到 21
- compileSdk / targetSdk 当前为 36

UI：

- Jetpack Compose
- Compose for TV / `androidx.tv:tv-material`
- 当前不使用 Compose Navigation；页面级路由由 `AppShell`、`AppDestination` 和显式焦点恢复状态管理
- 自定义 TV 焦点工具，覆盖 D-pad 网格、侧边栏、播放器浮层和弹窗面板

播放：

- AndroidX Media3 ExoPlayer
- Media3 DASH 支持 B 站点播
- 需要时使用 Media3 HLS 支持直播流
- Media3 专用 `OkHttpDataSource.Factory`，统一注入 B 站播放请求头和 Cookie
- `PlayerView` 通过 Compose `AndroidView` 承载
- 控制栏、画质选择、面板和播放状态使用 Compose 叠加层

网络：

- OkHttp 负责 HTTP 和 WebSocket
- Kotlin coroutines 负责异步任务
- Kotlin Flow 负责状态更新
- kotlinx.serialization 负责 JSON 解析

存储：

- DataStore Preferences 存设置、auth/session、搜索历史、WBI key、播放进度和弹幕设置等小型状态
- 当前不使用 Room；只有播放进度、历史、本地元数据或缓存索引需要复杂查询/清理/同步时再迁移
- Android 文件缓存存图片和雪碧图缓存

图片：

- Coil 2.x / Coil Compose 负责图片加载
- 明确限制内存缓存和磁盘缓存
- 海报、头像请求必须约束目标尺寸
- TV 卡片离屏后懒加载，避免一次性解码太多图
- 列表海报缩略图允许使用 `Bitmap.Config.RGB_565` 降低内存
- 详情大图、头像、透明图和需要高质量显示的图片默认保留高质量配置

弹幕：

- 使用 XML pull parser 解析 B 站弹幕 XML
- 使用已确认的字节跳动 `danmaku-render-engine` `DanmakuView` 作为原生叠加层渲染高频弹幕
- 避免把每条弹幕渲染成一个 Compose 节点
- 弹幕 XML 解析、轨道分配和碰撞计算不能放在 UI 线程
- 第一版将轨道分配、碰撞和帧节奏委托给字节跳动弹幕引擎；若后续替换为自研 Canvas，再使用 Kotlin 预计算轨道和时间窗口缓存
- 恢复直播后，直播弹幕使用队列上限和帧预算控制 drain 频率

构建：

- 第一版主发 `armeabi-v7a` 包；工程保留 `arm64-v8a` 构建能力
- 发布构建开启 R8 代码压缩
- 发布构建开启资源裁剪
- 当前已有保守 Baseline Profile，发布构建已包含 `baseline.prof` / `baseline.profm`
- 发布签名前先沿用 debug 签名

## 设计语言

采用自定义 `BiliTV 设计系统`，底座使用 Material 3 for TV / Compose for TV，视觉层使用 B 站品牌风格。

原则：

- 使用 MD3 和 TV Material 的组件能力，但不照搬默认 Material 长相。
- 固定品牌色，不使用 Material You 动态取色。
- 面向电视远距离观看，优先保证焦点清晰、字号可读、层级明确。
- 视觉方向更接近媒体电视客户端，而不是普通 Android 设置应用。
- 焦点状态是核心视觉语言，不只改变颜色，还要包含缩放、边框、阴影和内容抬升。
- 动效可以比手机端更积极，但必须短、稳、可预测。

建议视觉基准：

- 左侧导航 + 横向内容轨道 + 大海报/沉浸式选中预览。
- 播放器控制层使用半透明暗色底，减少遮挡视频内容。
- 主要品牌色使用 B 站粉。
- 背景以深灰黑为主，避免大面积纯黑和大面积纯粉。
- 卡片、面板和按钮圆角统一从 token 读取。
- 焦点动画建议控制在 120-180ms。

## 首页主题与玻璃视觉专项

本专项覆盖首页、搜索、动态、历史、设置、侧边导航、主页标签栏和共享焦点控件。播放器视频内容和 `SurfaceView` 本体不参与主页主题、液态玻璃采样、裁切或变换；播放器覆盖层控件可以在液态玻璃开启时使用同一套单层玻璃 fallback，但不能影响视频 surface。

目标视觉方向：

- 做接近电视媒体客户端的深色玻璃质感，而不是普通 Material 卡片。
- 使用“假玻璃”为基础：半透明深色面板、细边框、渐变高光、轻阴影和背景氛围色。
- 高配置设备再启用环境高光、焦点流光和更强玻璃层次；不把实时模糊作为基础能力。
- Android 9-11 设备必须能显示合理 fallback，不依赖 `RenderEffect` 或系统级 Liquid Glass。
- Android 13+ 设备可以通过独立开关试验 AndroidLiquidGlass；当前仅在精致档允许启用，Android 13 以下持久化读取和写入都会强制关闭，并保留自绘玻璃边缘作为 fallback。
- 卡片列表禁止每张卡片持续实时模糊，避免滚动和换行焦点掉帧。
- 焦点缩放保持克制，建议不超过 `1.055`；主要反馈来自边框、提亮、文字颜色和一次性高光。

主页主题预设固定为 4 种：

- 默认粉：保留 B 站粉作为焦点色和主要强调色。
- 深黑：更低亮度背景，适合 OLED、夜间和高对比电视。
- 高级灰：接近参考图的灰蓝玻璃氛围，突出半透明层次。
- 蓝灰：偏电视系统 UI，降低粉色面积，适合长期观看。

视觉性能模式固定为 3 档：

- 流畅：保留当前低配置策略。关闭动画、模糊、流光、阴影和平滑滚动；缩略图使用低尺寸和 RGB_565；禁用图片内存缓存和预取。
- 均衡：默认推荐档。启用主题色、假玻璃、轻缩放、边框和文字颜色过渡、封面轻提亮；不启用实时模糊，流光默认关闭或极轻。
- 精致：手动开启的高视觉档。在均衡基础上启用更强玻璃氛围、环境高光、跟随主题色的焦点卡片斜向流光、液态玻璃感边缘、轻微放大、卡片上浮、更高质量缩略图和更大的图片缓存。

首次启动默认策略：

- 设备总内存低于 1GB：默认流畅。
- 设备总内存 1GB-2GB：默认均衡。
- 设备总内存高于 2GB：默认均衡，不自动打开精致。
- 精致模式必须由用户手动开启，避免电视系统虚标内存或 GPU 较弱导致卡顿。

当前已实现要点：

1. 主页主题、视觉性能模式、液态玻璃开关均通过 DataStore 持久化。
2. `HomeColorScheme` / `LocalHomeColors` 负责主页域主题，播放器视频内容不纳入主题。
3. 设置页按 `播放设置`、`UI/UX`、`系统设置` 分组；视觉效果档位、液态玻璃控件和主页主题属于 `UI/UX`。
4. 首页背景、侧边栏、分区胶囊、视频卡片、设置/搜索共享控件均支持液态玻璃开启/关闭两条路径。
5. 精致模式包含焦点卡片流光、上浮、轻微放大和液态玻璃感边缘；流畅模式关闭高成本动画、预取、阴影和内存缓存。
6. 播放器覆盖层控件可使用液态玻璃表面，视频 `SurfaceView`、弹幕引擎和播放链路不参与视觉采样。

## 设计令牌

从第一版开始建立统一 token 文件，所有颜色、尺寸、圆角、动画时长、焦点缩放和阴影都从 token 读取，页面内不散写魔法值。

建议文件：

```text
app/src/main/java/com/kirin/mt/ui/theme/BiliTokens.kt
```

建议初始内容：

```kotlin
object BiliColors {
    val BiliPink = Color(0xFFFB7299)
    val Background = Color(0xFF101014)
    val Surface = Color(0xFF1A1A20)
    val SurfaceElevated = Color(0xFF24242C)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xB3FFFFFF)
}

object BiliSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
}

object BiliRadius {
    val Card = 12.dp
    val Panel = 16.dp
    val Pill = 999.dp
}

object BiliMotion {
    const val FocusMs = 140
    const val PanelMs = 180
    const val OverlayMs = 160
    val FocusEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
}

object BiliFocus {
    const val CardScale = 1.06f
    val BorderWidth = 2.dp
}
```

命名规则：

- 品牌粉统一命名为 `BiliPink`，值为 `#FB7299`。
- 新增颜色必须先进入 token 文件，再被页面引用。
- 组件默认尺寸、间距、圆角、动画时长必须优先使用 token。
- 焦点缩放、焦点动画和面板动画必须使用 `BiliMotion` 中的时长和 easing。
- 特殊页面可以新增局部 token，但不能在 Composable 内直接散写关键视觉值。

## 架构

采用简单分层：

```text
UI 页面 / AppShell 状态
  -> Repository / Store
  -> API / DataStore / 文件缓存
```

规则：

- Screen 只渲染上层传入或本地状态持有器暴露的状态对象，避免在 UI 内散落跨页面全局状态。
- 当前没有引入 ViewModel 层；只有页面状态复杂到需要生命周期外持有、复用或测试时再增加 ViewModel，并用 `StateFlow` 暴露状态。
- Repository 负责数据加载、缓存策略和请求重试。
- Store 负责 DataStore 持久化和小型状态读写。
- API / Repository 行为尽量贴近现有 Flutter service，方便做等价校验。
- 播放器状态必须和普通页面状态隔离，避免播放中频繁大范围重组。

## AI 实施约束

后续开发会长期由 AI 辅助执行，因此必须把实现边界写清楚，避免过度发散、提前抽象和一次性生成不可维护的大文件。

约束：

- 实际开发时只执行用户指定的任务。
- 未要求进入下一项功能前，不生成后续功能代码。
- 不为了未来功能提前创建无实际调用的抽象层。
- 复杂模块先定义接口、数据结构和调用边界，再实现具体逻辑。
- 不一次性输出几千行复杂文件。
- Compose UI 必须优先使用 `BiliTokens.kt` 中的 token。
- 禁止在 Composable 中散写十六进制颜色、随机 `dp`、随机动画时长和临时视觉常量。
- 必要的新视觉值必须先进入 token 文件，再被页面引用。
- 每个阶段结束时优先保证可构建、可运行、可验证，而不是追求一次性完整。

项目根目录应保留 `AGENTS.md`，用于约束后续 AI 开发行为。`DEVELOPMENT_PLAN.md` 负责描述产品和架构计划，`AGENTS.md` 负责描述执行规则和代码约束。

## 确定性焦点系统

TV 焦点不能依赖默认最近邻搜索。复杂页面必须显式定义焦点路径，避免长按 D-pad 或从弹窗返回时跳到不可预测位置。

焦点系统要求：

- 在 `ui/focus` 下建立统一焦点工具。
- 侧边栏进入内容区必须使用 `FocusRequester` 指定进入点。
- 内容区返回侧边栏必须回到当前 tab 对应的侧边栏项。
- LazyRow、LazyGrid、播放器面板和设置弹窗必须定义边界行为。
- 弹窗关闭后必须恢复到打开弹窗前的焦点。
- 不在复杂网格中依赖系统默认 `FocusDirection.Right/Left/Up/Down` 最近邻搜索。
- 焦点移动逻辑和焦点视觉状态分离，避免为了视觉动画破坏导航确定性。

当前工具：

```text
ui/focus/BiliFocusableSurface.kt
ui/home/TvVideoGrid.kt
ui/shell/AppShell.kt
ui/player/PlayerOverlay.kt
ui/settings/SettingsScreen.kt
```

验收：

- 长按方向键不丢焦点。
- 从侧边栏进入内容区时总是进入当前页面的首个合理内容项。
- 从播放器面板、设置弹窗、画质选择弹窗返回后焦点可恢复。
- 焦点不跳到屏幕外、不可见项或错误 tab。

## Media3 播放数据源规范

B 站播放请求对请求头和 Cookie 敏感。播放器的数据源必须独立封装，不能散落在各个播放器调用处。

要求：

- 在 `core/player` 中建立 `BiliMediaDataSourceFactory`。
- 使用 Media3 `OkHttpDataSource.Factory`。
- 所有播放分片请求必须统一注入 `User-Agent`、`Referer`、`Origin` 和 Cookie。
- 播放请求头应尽量和 Flutter 版当前行为保持一致，便于排查 403。
- 点播和直播可以共享底层 OkHttpClient，但播放数据源配置必须显式。
- 画质切换、分 P 切换和重试必须复用同一套 header 策略。

建议初始 header：

```text
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36
Referer: https://www.bilibili.com/
Origin: https://www.bilibili.com
Cookie: SESSDATA=...
```

播放器缓冲策略：

- 电视端允许用适度内存换取弱网流畅。
- 第一版建立 `TvPlaybackLoadControl`，比 Media3 默认值略积极。
- 不无脑放大 buffer，避免高码率 DASH 播放、画质切换和低内存设备出现反效果。
- buffer 参数必须通过实际设备播放测试再调。

## PlayerView Surface 策略

Android TV 播放器默认使用 `SurfaceView`，优先保证硬解性能、稳定性和兼容性。

约束：

- 默认视频渲染使用 `SurfaceView`。
- 不追求视频本体的圆角裁切、透明度动画、缩放变换或复杂 Compose 特效。
- 控制栏、弹幕、画质面板和提示层必须作为独立叠加层位于 `PlayerView` 上方。
- 不对视频 View 本身做复杂变换，避免 SurfaceView 在 Compose `AndroidView` 中出现黑屏、穿透或层级异常。
- 如未来必须做复杂视频变换，再单独评估 `TextureView`，不能默认切换。

验收：

- 播放器控制层和弹幕能稳定覆盖在视频上方。
- 退出播放器后 Surface 和 player 资源能释放。
- 播放器页面不因圆角、透明或层级效果导致黑屏。

## 图片解码和缓存策略

图片内存治理不只限制尺寸，也要控制解码格式、缓存窗口和预取策略。

策略：

- 首页和列表海报缩略图优先约束宽高，并可在低内存设备上使用 `RGB_565`。
- 详情大图、头像、透明图、渐变图和快进预览图默认不强制 `RGB_565`。
- Coil 内存缓存和磁盘缓存必须设置上限。
- 首页只预取当前可见窗口附近内容，不预取全部分类。
- 进入播放器时释放非必要首页图片引用。
- 低内存模式可以进一步降低图片缓存、预取数量和海报解码质量。

验收：

- 首页滚动不会因为图片解码出现明显卡顿。
- 低端设备上图片缓存不会持续增长。
- 海报远距离观看无明显不可接受的色带或锯齿。

## 弹幕帧循环规范

弹幕刷新必须由字节跳动弹幕引擎或系统帧时钟驱动，避免用固定 `delay()` 驱动重绘导致 TV 上卡顿、撕裂或节奏不稳。

约束：

- 使用字节跳动 `DanmakuView` 时由引擎负责绘制循环；自研 Canvas 时必须使用 Android `Choreographer` 或 Compose `withFrameNanos`。
- 不使用 coroutine `delay(16)`、`Timer` 或固定 sleep 作为主绘制节拍。
- UI 线程只承载已解析数据到渲染引擎的更新，不做 XML 解码、解析或额外重型排布计算。
- XML 解析、轨道分配、碰撞计算和过滤规则在后台线程完成。
- 播放暂停、seek、倍速切换后必须重置弹幕时间窗口。

验收：

- 弹幕移动节奏和屏幕刷新率同步。
- seek 后弹幕能快速重新定位。
- 高弹幕量下 UI 线程没有持续重型计算。

## 生命周期保存策略

Android TV 设备内存较小，应用进入后台后容易被系统杀掉。核心状态不能只依赖 `onStop` 或 `onDestroy` 保存。

约束：

- 播放进度必须在 `onPause` 触发保存。
- 当前 BVID、CID、播放位置、画质、倍速和弹幕开关等播放器关键状态应尽早持久化或缓存。
- auth/session/settings 变更后立即写入 DataStore；当前未使用数据库。
- 二维码登录轮询必须感知生命周期，应用进入后台时暂停轮询，回到前台后重新判断二维码状态。
- WebSocket、播放器和后台任务必须在对应生命周期中停止或降级，避免回前台后状态错乱。

验收：

- 播放时切到系统设置或主页，再回到 app 后不丢关键状态。
- App 后台被杀后重新进入，登录态和主要设置仍存在。
- 二维码登录页后台暂停后不会继续无意义轮询。

## B 站网络兼容规范

B 站 API 和播放链路对压缩格式、签名和请求头敏感，原生实现必须从第一版就保留兼容策略。

要求：

- OkHttp API client 必须支持 Brotli 响应，必要时引入 `okhttp-brotli`。
- 恢复直播后，直播 WebSocket 包体 Brotli 解码需要显式处理。
- WBI 签名使用纯 Kotlin 实现 MD5、参数过滤、排序和 URL encode。
- 不为了 WBI 签名引入原生加密库或 C/C++。
- WBI key 缓存策略应参考 Flutter 版行为，避免每次启动重复请求。
- TV 登录签名和 WBI 签名分别实现，不混用。
- 播放请求头与普通 API 请求头分开管理，播放走 `BiliMediaDataSourceFactory`。

验收：

- 推荐、搜索、空间投稿等 WBI API 能稳定返回。
- 遇到 `Content-Encoding: br` 时 JSON 解析不乱码。
- 播放分片请求不因缺少请求头/Cookie 出现 403。

## Baseline Profile 策略

Compose 项目冷启动和首屏性能受类加载、Compose 运行时和主路径编译状态影响。当前发布构建已包含保守 Baseline Profile；后续只有在主路径明显变化或实测启动性能回退时再更新。

策略：

- 保留当前 profile 覆盖启动、首页、搜索、设置和播放器主路径。
- 发布构建必须继续产出 `assets/dexopt/baseline.prof` 和 `assets/dexopt/baseline.profm`。
- UI 频繁微调时不反复生成无效 profile；等交互稳定后再补。
- 直播路径在恢复直播阶段再补。

目标路径：

- 冷启动到首页。
- 侧边栏切换到首页内容。
- 首页首屏海报渲染。
- 搜索进入结果页。
- 视频卡片进入播放器。
- 播放器控制层显示和隐藏。

## 从 Flutter 到原生的功能映射

现有 Flutter 区域迁移关系：

- `AuthService` -> `core/auth`
- `BilibiliApi` 和 API service 文件 -> `core/network` 和 repositories
- `SettingsService` -> `core/storage`，使用基于 DataStore 的设置仓库
- `LocalServer` 和 `MpdGenerator` -> 优先尝试 Media3 原生 DASH 处理，只在必要时保留本地 MPD 回退方案
- `PlaybackProgressCache` -> 首个发布版使用 DataStore；如果播放进度/历史需要查询、清理或同步，再迁移到 Room。
- `canvas_danmaku` 用法 -> 字节跳动 `DanmakuView` 原生叠加层
- `HomeScreen` 和标签页 -> `AppShell` / `AppDestination` 状态路由和 Lazy 布局
- `PlayerScreen` 和播放器组件 -> Media3 播放器宿主 + Compose 叠加层
- 直播 socket service -> 暂缓；恢复直播时使用 OkHttp WebSocket 服务

## 里程碑

### Phase 1：原生工程骨架

预计时间：1-2 天

交付物：

- 在 `BiliMT` 下新建 Gradle Android 项目。
- 引入 `libs.versions.toml` 管理依赖版本。
- 配置 Compose 和 TV Material。
- 预留 Baseline Profile 配置。
- 应用能在 Android TV 上启动。
- 基础启动页。
- 侧边栏壳：搜索、首页、动态、历史、用户/设置；直播暂缓，不放入首个发布版导航。
- D-pad 焦点高亮可用。
- 每个页面有空状态内容。

验收：

- debug 构建可安装并启动。
- 遥控器上/下键能在侧边栏移动。
- 返回键行为可退出应用。
- 依赖版本集中在 Version Catalog 中。

### Phase 2：核心 API 和 Session 层

预计时间：3-5 天

交付物：

- 带 B 站请求头和 Cookie 处理的 OkHttp client。
- 推荐、视频信息、播放地址、历史、搜索、动态、登录相关 JSON models；直播 models 后续恢复直播阶段再补。
- 二维码登录后端逻辑。
- 基于 DataStore 的 auth/session 持久化。
- 带基础错误处理的 Repository 封装。

验收：

- 能获取推荐列表。
- 能搜索视频。
- 能获取视频详情和播放地址。
- 能完成二维码登录，或至少能轮询二维码状态。
- Flutter 和原生 API 结果的关键字段一致。

### Phase 3：首页和 TV 导航

预计时间：4-7 天

交付物：

- 首页推荐页。
- 分区横向列表和视频卡片。
- 尺寸稳定的可聚焦 TV 卡片。
- LazyRow/LazyGrid 渲染。
- 通过 Coil 加载图片，并限制目标尺寸。
- 列表缩略图支持低内存解码策略。
- 侧边栏到内容区、内容区回侧边栏的焦点切换。
- 复杂网格使用确定性焦点路径，不依赖默认最近邻搜索。
- 基础视频卡片进入播放器。

验收：

- 首页可完全用遥控器操作。
- 长按 D-pad 不丢焦点。
- 侧边栏、内容区、弹窗返回焦点可预测。
- 目标 TV 硬件上滚动顺滑。
- 图片缓存不会无限增长。

### Phase 4：点播播放器

预计时间：7-10 天

交付物：

- Media3 ExoPlayer 集成。
- `BiliMediaDataSourceFactory` 集成。
- B 站 DASH 视频/音频播放。
- 播放请求支持 header 和 cookie。
- `TvPlaybackLoadControl` 初版缓冲策略。
- 编码偏好和回退。
- 画质列表和画质切换。
- 播放/暂停、seek、快进、快退。
- 控制层自动隐藏。
- 续播进度。
- 上报播放进度。
- 分 P 切换。

验收：

- H.264 播放正常。
- 设备支持时 H.265 播放正常。
- AV1 回退行为正确。
- 播放分片请求稳定携带 B 站所需请求头和 Cookie。
- DASH 音视频保持同步。
- 画质切换后能从接近原位置继续播放。
- 返回退出播放器后能释放内存。

### Phase 5：弹幕和快进预览

预计时间：5-8 天

交付物：

- 弹幕 XML 获取和解析。
- 弹幕排布和碰撞由字节跳动弹幕引擎处理，应用层负责数据转换和配置。
- 字节跳动 `DanmakuView` 原生叠加层。
- 弹幕设置：开关、透明度、字号、显示区域、速度、顶部/底部过滤。
- 弹幕和播放进度时间同步。
- Videoshot API 迁移。
- 雪碧图加载和滑动淘汰窗口。
- 快进预览 UI。

验收：

- seek 后弹幕仍能同步。
- 高弹幕量下 UI 没有明显卡顿。
- UI 线程不做 XML 解码、解析或额外重型排布计算。
- 快进预览不会一次性预加载所有雪碧图。
- 离开播放器后内存可释放。

### Phase 6：收尾与发布

预计时间：5-8 天

交付物：

- 发布构建配置。
- 按 ABI 过滤的 APK 任务。
- R8 和资源裁剪规则。
- Baseline Profile 配置和保守 profile。
- 图标、TV 横幅、语言切换和发布前稳定性修复。
- 直播播放暂缓，后续单独开启时再补分区页、房间列表、HLS/WebSocket 和直播弹幕。

验收：

- `armeabi-v7a` 发布 APK 可构建并安装到目标电视。
- `arm64-v8a` 发布 APK 保持可构建。
- 发布构建启动无 R8 反射崩溃。
- 长按 D-pad、首页/设置/播放器主路径保持可用。

### Phase 7：剩余页面和设置

预计时间：8-12 天

交付物：

- 搜索 UI 和搜索历史。
- 历史页面。
- 动态页面。
- 登录/用户页面。
- 设置页面。
- 播放设置。
- 界面设置。
- 缓存清理。
- 空降助手设置开关。

验收：

- 主流程达到足够替代日常使用的功能等价。
- 设置重启后仍能持久化。
- 缓存清理可用。
- 登录/退出不会破坏已存 session。

### Phase 8：构建、体积和性能收尾

预计时间：3-5 天

交付物：

- 发布构建配置。
- 按 ABI 过滤的 APK 任务。
- R8 和资源裁剪规则。
- 首个可用版本稳定后，如有必要加入 Baseline Profile。
- 与 Flutter 版本的性能对比报告。

验收目标：

- `armeabi-v7a` APK：目标 14-17 MB。
- `arm64-v8a` APK：暂不作为第一版主发包；保留构建能力，后续如遇到 64-bit-only 设备再发布。
- 首页空闲 PSS 至少比 Flutter 目标构建低 20 MB。
- 播放态 PSS 更低或接近，同时保持稳定。
- 目标 TV 上冷启动到首页可操作低于 2 秒。
- 长按 D-pad 时焦点移动稳定。

## 当前可用范围

当前原生版本已包含：

- 侧边栏、首页推荐/分区、搜索结果、动态、历史、设置和账号登录入口。
- TV 二维码登录、session 持久化、搜索历史、WBI key、播放进度、弹幕设置和应用设置。
- 点播 DASH 播放、画质/编码偏好、分 P、UP 主更多视频、相关推荐、播放完成动作、播放心跳和续播。
- 字节跳动 `DanmakuView` 弹幕叠加层、弹幕样式设置、快进预览雪碧图和空降助手。
- 三档视觉性能模式、四种主页主题、Android 13+ 液态玻璃控件、迷你进度条开关、关于展示面板和缓存清理。
- `armeabi-v7a` / `arm64-v8a` 发布构建能力、R8、资源裁剪和保守 Baseline Profile。

当前仍不包含：

- 直播播放、直播房间列表和直播弹幕。
- 独立插件中心。
- Room 数据库、Koin 依赖注入和 Compose Navigation。

## 移动端 UI 移植(mobile 分支)

在 `mobile` 分支上参照 [BV](https://github.com/aaa1115910/bv) `feature/mobile` 的设计，把触屏移动端 UI 移植进 BiliTVNative。由于架构差异巨大（BV 多模块 + `dev.aaa1115910.bv` 命名空间 + 自研 player lib；BiliTVNative 单模块 + `com.kirin.mt` + Media3/ExoPlayer + 手搓 DI），这是**设计移植（重新实现），不是代码拷贝**。

### 背景与决策

- **单 APK 通吃 TV + 手机**：`applicationId com.kirin.mt` 不变。`MainActivity` 运行时用 `isTvUi()`（`UI_MODE_TYPE_TELEVISION` 或 `FEATURE_LEANBACK`）选 `BiliTvApp`（TV，零改动）或 `BiliMobileApp`（手机）。Manifest 挂 `LAUNCHER` + `LEANBACK_LAUNCHER` 双桌面入口，同一个 APK 出现在 TV 桌面和手机桌面。
- `AppContainer`/DataStore（设置/登录/播放进度）TV 与手机共享同一份，不拆包、不调整桌面入口。
- 移动端 UI 放 `ui/mobile/` 包，复用 `core/*` 全部引擎（网络/播放/auth/settings/storage/update），触屏交互替换 TV 焦点机制；TV 端零改动（仅个别 `private` helper 提升 `internal` 以供复用）。

### 已完成（均走云编译闭环，alpha tag 发布）

| tag | 内容 |
|---|---|
| v2.0.0-alpha.1 | 自适应外壳（`NavigationSuiteScaffold`）+ 触屏首页分区网格 |
| v2.0.0-alpha.2 | QR 登录 + 卡片式设置（`SettingsActivity`） |
| v2.0.0-alpha.3 | 触屏播放器（复用 Media3/ExoPlayer + `PlayerDanmakuLayer` + 进度/心跳/完成上报） |
| v2.0.0-alpha.4 | SMS WebView 登录 + 应用名改回 BiliMT |
| v2.0.0-alpha.5 | 登录改 SMS-only（移除移动端 QR，因 TV QR 接口在手机扫不出）+ 加固 WebView |
| v2.0.0-alpha.6 | 短信"点一下即完成"（时序修复）+ 动态 tab（关注 feed 网格 + offset 分页） |
| v2.0.0-alpha.7 | 搜索 tab（取代底栏 PGC 占位）+ 修播放器返回键退出 + 顶部留状态栏 inset |
| v2.0.0-alpha.8 | 状态栏透明+浅色图标 + 播放全屏（activity 旋转 + configChanges + 沉浸） |
| v2.0.0-alpha.9 | 底栏重复点"推荐"触发刷新+滚顶 |
| v2.0.0-alpha.10 | 后台播放（前台 service + PlayerHolder + 通知控件，去 ON_PAUSE 暂停） |
| v2.0.0-alpha.11 | 播放器设置弹窗（画质/倍速/弹幕，activeRequest 驱动 load 重载） |
| v2.0.0-alpha.12 | 选集（分P）侧栏弹窗 |
| v2.0.0-alpha.13 | 自动连播下一集（nextEpisodeCompletion） |
| v2.0.0-alpha.14 | UP 主空间页（头像/签名/关注 + 投稿网格，入口:播放器顶栏标题/"UP"） |
| v2.0.0-alpha.15 | 后台播放通知改 MediaStyle（MediaSessionService）+ 请求 POST_NOTIFICATIONS + 内容页下滑刷新 |
| v2.0.0-alpha.16 | 修通知不显示（改回普通 Service + 手动 MediaSession + 显式 startForeground + MediaStyle） |
| v2.0.0-alpha.17 | （播放器手势前序，release 已发，未单独记 notes） |
| v2.0.0-alpha.18 | 播放器手势优化（点中央暂停/长按 2x/横拖 seek 松手恢复） |
| v2.0.0-alpha.19 | 空降助手 AirJump（SponsorBlock 自动跳过广告/片头/片尾） |
| v2.0.0-alpha.20 | 播放器底栏按钮图标化（参考 TV 版） |
| v2.0.0-alpha.21 | 修拖拽 seek 松手后意外暂停 |
| v2.0.0-alpha.22 | 播放器推荐视频按钮 + 修内容页下拉刷新无效 |
| v2.0.0-alpha.23 | 修下拉刷新方向反了（上滑触发→下拉触发） |
| v2.0.0 | 稳定版：移动端 UI 移植完成，合并 mobile → mort_debug → main，单 APK 双桌面入口 |
| v2.0.1-alpha.1 | 播放器加视频分享 |
| v2.0.1-alpha.2 | 修加载列表时两个圈（顶部静止圈 + 居中转圈） |
| v2.0.1-alpha.3 | 首页内容区左右滑动切顶部 tab |
| v2.0.1-alpha.4 | 动态 tab 补 历史/收藏/追番 子 tab + 追番进季详情选集 |
| （当前分支，未打 tag） | **离线下载播放器对齐在线播放器**：`MobileOfflinePlayerScreen` 从极简裸 ExoPlayer 升级为功能对齐在线——后台播放通知（PlayerHolder+PlaybackService，抽公共 `startPlaybackService` 到 `core/player/PlaybackServiceHelper.kt`）、进度保存/续播（复用 Room `playbackRepository`，在线/离线互通）、倍速（ModalBottomSheet 七档）、画面点击暂停/拖拽 seek（`detectPlayerGestures`）、全屏/非全屏两种布局（沉浸+方向）、相关视频=已下载视频列表（2 列 `MobileVideoCard` 点击切换）、ExoPlayer 配置对齐（`createTvPlaybackLoadControl` + `setHandleAudioBecomingNoisy` + AudioAttributes）。数据源仍本地文件（合理差异）。 |
| （当前分支，未打 tag） | **离线下载列表交互对齐卡片页**：`MobileDownloadsScreen` 卡片主体 `combinedClickable`——**单击播放**（可播时）、**长按弹底部操作菜单**（YouTube「加入播放列表」复用 `MobilePlaylistPickerDialog` + 全部源「删除」）；右侧按钮列瘦身只保留下载控制（下载中/排队→暂停/取消，暂停/失败→续传，完成/取消→无按钮），播放/删除改走单击/长按。 |
| （当前分支，未打 tag） | **下载管理批量删除**：`SettingsTopBar` 加可选 `trailing` 槽；下载管理右上角**三点 `⋮`**（`Icons.Filled.MoreVert`）进入批量模式——列表项复选框、点卡勾选/取消、底部栏「已选 N/全选/删除所选」、删除二次确认后逐条 `downloadManager.delete`；顶部三点变「完成」退出。`SettingsActivity` 持有 `downloadsBatchMode`+`selectedDownloadIds`，注入 `MobileDownloadsScreen`。 |
| v3.0.5-alpha.3 | **多语言支持**：语言设置 3→6 档，新增 English / Español / Português。`ChineseTextVariant` 泛化（拉丁语系 identity，简繁只对中文变体）；`localizedContext()` locale 映射；两套设置页语言项；**移动端三入口补 LocalContext 包裹**（此前移动端 stringResource 走系统 locale，设置不生效）；数字本地化 `CountFormatter`（万/亿↔K/M/B，除数差异是代码逻辑）；`values-en` 全量英文翻译 654 key + `values-es`/`values-pt` 骨架；硬编码 UI 中文收口（UI 标签抽 stringResource，日志/来源数据保留中文） |
| （当前分支，未打 tag） | **播放列表详情批量移除**：`PlaylistDetailScreen` 编辑模式（顶栏「编辑/完成」）升级为批量移除——每卡前置复选框、点卡勾选/取消、底部栏「已选 N/全选/删除所选」、二次确认后 `store.removeVideos` 一次性过滤移除；**保留**卡片右侧单「移除」按钮（单选即时删，同时从选中集剔除）。选中集/确认弹窗局部状态持有；`YoutubePlaylistStore` 加批量 `removeVideos(playlistName, ids)`。批量字符串沿用简体（playlist 现有串本来只在 values）。 |

当前移动端能力：首页分区网格、**动态 tab 四子 tab（动态关注 feed / 历史 / 收藏（切夹）/ 追番（番剧·影视 + 想看·在看·看过筛选））**、搜索（历史/联想/排序/结果网格）、卡片式设置、短信登录、触屏播放器（播放/暂停/seek/弹幕开关/返回 + **全屏横屏沉浸** + **画质/倍速/弹幕设置弹窗** + **分P选集侧栏** + **自动连播下一集** + **UP 空间入口** + **空降助手** + **推荐视频切播** + **手势**）、**追番进季详情选集（`MobilePgcSeasonScreen`：封面/简介/同系列季切换/正片+花絮分集 → PGC PlaybackRequest）**、**后台播放（主流 MediaStyle 通知:封面+播放/暂停+锁屏控件,显式 startForeground 保活）**、**离线下载播放器（本地源,对齐在线：后台播放通知/进度续播互通/倍速/画面手势/全屏/已下载视频列表切换）**、**离线下载列表（卡片单击播放、长按加播放列表/删除,下载控制按钮居右,右上角三点批量删除）**、**播放列表详情（编辑模式批量移除：复选框+底部栏「已选 N/全选/删除所选」+单移除按钮保留）**、状态栏透明浅色图标、底栏重复点推荐刷新、内容页下拉刷新。底栏 PGC 仍为"开发中"占位（搜索已取代其位置）。

### 后续路线图（按优先级）

**P0 —— 补齐四个主 tab**

1. **PGC（影视）tab**：复用 `VideoRepository.getPgcFeed/getPgcSeasonInfo/getPgcIndex` + `PgcType`/`PgcIndexFilters`；类型横滚 tab → 季网格 → 季详情选集 → `toPlaybackRequest(epId=, seasonId=, subType=)` 开触屏播放器（PGC 分支 `MergingMediaSource` 已支持）。**（待做）**
2. ~~搜索 tab~~ **✅ 已完成（alpha.7）**。

**P1 —— 播放器 v2 + UP 空间**

3. ~~播放器增强（画质/倍速/弹幕设置弹窗、分P选集侧栏、自动连播）~~ **✅ 已完成（alpha.11/12/13）**；~~空降助手~~ **✅ 已完成（alpha.19）**；在线人数（可选，待做）。
4. ~~UP 空间~~ **✅ 已完成（alpha.14）**。

**P2 —— 个人内容 + 评论**

5. ~~历史/收藏/追番（`getHistoryPage`/`getFavoriteFolderVideos`/`getFollowingSeasons`）~~ **✅ 已完成（v2.0.1-alpha.4，动态 tab 四子 tab + 季详情选集）**。
6. 评论（`getComments`）。**（待做）**
7. 动态点赞/稍后再看（`likeDynamic`/`addToView`）。**（待做）**

**P3 —— 打磨与发布**

8. 主题（深色/跟随系统、首页 `HomeThemes` 适配手机）、失败重试、横屏/平板、启动闪屏、应用图标。**（部分完成:移动端已接入 4 套暗色主题 + 独立明/暗模式 Dark/Light/Auto,把 HomeThemes 映射成 Material 深浅 scheme;失败重试/横屏/平板/闪屏/图标待做——播放器为显式黑底白字）**
9. 2.0.0 稳定后按"大版本才合 main"规则合 `mobile` → `main`（届时打 `v2.0.0` 稳定 tag，二次确认后推）。**（当前 mobile 已合并到 mort_debug;main 待 2.0.0 稳定）**

### 已知问题 / 后续待修

- 后台播放通知样式已主流化（alpha.16），真机需确认已授予通知权限。
- PGC tab 仍占位（底栏已换成搜索,影视入口待 P0 补）。
- 内容页浅色主题未统一为深色（无 MaterialTheme 包装）,P3 主题阶段处理。**（已解决:移动端加 BiliMobileTheme 包装,映射成 Material 深浅 scheme）**
- 在线人数未做（P1 可选项；空降助手已做）。
- **YouTube SABR「挂死期间无评估点」(P11-178 的遗留项)**：ABR 只在 `getNextChunk` 被咨询
  (`DefaultSabrChunkSource.kt:336`)，挂死阻塞期与满缓冲排空期**零评估** —— 真机
  `logs_live_20260923_233549` 里 1440p 从满缓冲漏到 0 的 42s 内一次评估都没有，8s 看门狗整场重载（35s
  黑屏，而成功重试只差 4s）。已用「挂死证据跨评估周期存活」绕开（P11-178①），**未做**的是给看门狗对
  「在途且有字节进展的 fetch」加宽限 —— 需产品权衡（放宽会削弱 P11-167 那条「慢滴挂死」兜底）。

### 待修：空降助手首次进入识别不到广告段

**现象**：很多 B 站视频要二次进入播放器，绿色跳过标记/自动跳过才生效。

**根因**：`AirJumpRepository.getAirJumpSegments` 每次进入播放器拉一次，且对第三方镜像 `bsbsb.top` 是冷连接（DNS+TLS+服务端），首击慢/失败时被 `LaunchedEffect` 里 `runCatching{}.getOrDefault(emptyList())` 静默吞成空 → 整次播放无段不跳；二次进入复用了 OkHttp keep-alive 热连接秒回才正常。

**修复方向**（计划全做）：
1. 失败自动重试（短退避），不再静默吞错。
2. 按 bvid 内存缓存，成功（含真无段 404）才缓存 → 再次进入秒回；冷连接首击靠重试保证成功，等效「预取+热连接」。
3. 失败/重试打日志，成功打条数日志。
4. TV `PlayerScreen` 与移动 `MobilePlayerScreen` 共用 repository 重试+缓存，拉段仍组合即启动（与拉流并行）。

### 待做：在线播放器命中缓存播放本地源（手机端）

**目标**：在线刷到已下载/缓存的视频，点进去视频区直接播本地缓存文件，简介/评论/弹幕仍走在线，与在线播放完全一致。B 站 + YouTube 都合并。

**方案**：`MobilePlayerScreen.loadRequest` 在 `getPlaybackInfo` 网络解析前查缓存命中（`downloadManager.downloads.first()` 按 `videoId==request.bvid && isPlayable` 匹配）。命中 → 自包含早返回块：用 `playbackFiles(id)` 建本地 `Progressive/MergingMediaSource`（镜像离线页），跳过网络取流；元数据/简介/评论/弹幕照常在线加载。缓存不命中 → 原网络路径零改动。

**决策**（用户已定）：
- 只做手机端；TV 无下载功能不涉及。
- 命中缓存即跳过网络解析，直接本地播。
- 清晰度只读：命中缓存时 HD 按钮+菜单换成静态文字（显示缓存 `qualityLabel`），不可切换。
- 已缓存即隐藏下载入口按钮。

**改动点**（全在 `MobilePlayerScreen.kt`）：
1. 新增状态 `usingCachedPlayback` / `cachedDownloadId`。
2. `loadRequest` 加缓存命中早返回块（合成 `PlaybackInfo`：qualities=[缓存清晰度]、tracks 空；本地 MediaSource）。
3. 清晰度菜单块（1416 行）命中缓存时渲染静态文字。
4. 下载按钮（1512 行）加 `&& !usingCachedPlayback`。

**边界**：只匹配 `isPlayable`（媒体分件全 COMPLETED）；部分下载回落在线；进度续播复用 `saveProgress/getSavedProgress`（bvid/cid 正确，与在线互通）。缓存命中按 `videoId + cid` 双匹配——多 P 视频只命中已下载的那个分P，其它分P正常走在线。

### 工程约束（移动端专用）

- 本地无 Android SDK，走云编译闭环；`mobile` 分支 push 不触发 CI（只有 main/master/mort_debug + tag 触发），先 push 再打 alpha tag 验证。
- 每阶段流程：实现 → commit/push `mobile` → `gh workflow run android-build.yml --ref mobile`（debug 验证编译）→ 绿后打 `v2.0.0-alpha.N` 并在 `RELEASE_NOTES.md` 加段 → release 构建绿 → 真机验收。
- alpha tag 可直接推；稳定版 tag 推送前二次确认。每次打 tag 递增，不删旧 tag 重建同名。
- **连续打 tag 必须等上一个 release CI 的 Create Release 步骤完成再推下一个**：工作流有"Delete tags without releases"步骤会删"远端有 tag 但无 release 且非当前 tag"的孤儿 tag,连推会撞清理竞态把刚推的新 tag 删掉(alpha.12/13 曾被误删,已补回)。
- 复用 `core/*` 引擎，不重写；TV 端零改动（除非提升 helper 可见性）。

## YouTube 内容集成（P11）

> 目标：把 YouTube 内容加进原生 搜索 / 首页热门 / 动态 三个入口。数据来自 FreeTube / YouTube.js（MIT）的 InnerTube 私有 API。**关键技术约束：InnerTube 逻辑全在 JS，且 FreeTube 本体是 AGPL（biliMT 是 MIT），只能 Kotlin 独立重写协议，不复用其代码。** 详见 `docs/youtube-api-notes.md`。

### 已定方案
- **内容数据**：原生 Kotlin 重写 InnerTube（guest 认证，无需 key）。
- **动态源**：手动配置频道列表，逐频道拉最新视频合并（免登录）。**（P11-13）动态页把 B 站动态 + YouTube 关注统一成一条流：B 站秒出、YouTube 后台 5s 兜底合并按 pubdate 倒序；移除独立「YouTube 关注」tab；无频道时动态纯 B 站。**
- **播放（P11-09）**：`POST /player`（WEB→ANDROID 回退）+ `n` 解密，用隐藏 WebView 执行 JS。主路径为无 PO token 直连（多数视频可播）；PO token（jnn WASM VM）best-effort，真机迭代。

### 播放（P11-09）实现要点
- `YoutubePlaybackResolver`：`/player` 解析 `adaptiveFormats`，按 codec 偏好挑视频 + 最佳音频，产出 progressive `PlaybackInfo`（segmentBase=null）。
- 播放器复用：TV/移动走 progressive `MergingMediaSource`（镜像 PGC），门控 B 站专属副作用（heartbeat/元数据/弹幕）。
- `YoutubeJsExecutor`：隐藏 WebView JS 引擎（eval 桥、懒建、会话级复用），SMS 登录同款机制。
- `YoutubeNDecryptor`：拉 base.js + 隐藏 WebView 整体 eval + 正则识别 transform 解密 `n`（AST 解析未移植，正则法可能需真机调）。
- `YoutubeBotGuard`：jnn PO token 结构占位，失败降级不阻塞直连。
- **运行时依赖真机**：`n` 解密（base.js 结构常变）与 PO token（jnn WASM 完整性校验）无法用云编译验证，需真机手测迭代。

### 播放高清（P11-14）实现要点
- **现状**：YouTube 实际最高只到 720p（Case B 优先单个合并 progressive 流 itag 18/22，≤720p）；`adaptiveFormats` 里的 1080P/2K/4K 已解析但选不到，且 `signatureCipherUrl` 只回填未签名 url、`s` 解密未实现（403）。
- **Tier 1（核心）**：① 复用 `YoutubeJsExecutor` 做 `s` 签名解密（拉 base.js 识别签名函数执行）→ 解锁 adaptive 高清直链；② `pickVideo` 把可解 adaptive 高清提到 progressive 之前 + 复用 `CodecCapabilityProbe` 过滤设备解不了的轨道 + `buildInfo` 把全部可播 quality 写进 `PlaybackInfo.qualities`（面板出 1080P/2K/4K 多档）；③ `parseFormat` 补解析 `initRange`/`indexRange` 填进 `PlaybackTrack.segmentBase` → 自动进 `PlayerScreen.kt:1407` DASH 分支（现有 `buildDashManifest` 已正确处理 SegmentBase/Initialization，零改动喂流）。
- **Tier 2（增强）**：PO token（jnn，`YoutubeBotGuard`）跑通，覆盖「YouTube 剥光所有 adaptive url」的极端场景。
- **Out of scope**：DRM 保护内容、8K、HDR（同 B 站理由：TV 面板普遍不支持，探测不到会黑屏）。
- 详见 `docs/youtube-hd-playback.md`。

### 反爬与废弃端点（实测关键）
- `hl`/`gl` 用 `zh-CN/CN` 触发反爬（搜索返回 `backgroundPromoRenderer`「出了点问题」）；必须用 `en/US`。
- 通用热门 `FEtrending` 已被 YouTube 废弃（400，`/feed/trending` 已移除）；改用 topic 热门（游戏/体育/播客）。
- renderer 因端点/客户端而异：WEB 搜索 `videoRenderer`、topic 热门 `gridVideoRenderer`、ANDROID `compactVideoRenderer`、频道页 `lockupViewModel`。

### 里程碑
| ID | 任务 | 状态 |
| --- | --- | --- |
| P11-01 | InnerTube 数据层（core/youtube 包 + source 字段 + DI） | ✅ Done |
| P11-02 | 搜索 B站/YouTube 来源切换（TV+移动） | ✅ Done |
| P11-03 | 首页 YouTube 热门分区 | ✅ Done |
| P11-04 | 动态页 YouTube 关注 tab（TV+移动，免登录） | ✅ Done |
| P11-05 | 首页迁移自动启用 YouTube 分区 | ✅ Done |
| P11-06 | 反爬与 renderer 解析修复（搜索/热门可用，用户确认） | ✅ Done |
| P11-07 | YouTube API 笔记文档 | ✅ Done |
| P11-08 | 设置页 YouTube 频道管理（TV+移动） | ✅ Done（v2.0.8-alpha.4，频道解析 + 双端面板） |
| P11-09 | Phase 2 YouTube 播放（InnerTube /player + n 解密，隐藏 WebView JS 引擎） | ✅ Done（v2.0.9-alpha，编译绿；n/PO token 运行时待真机迭代） |
| P11-10 | 移动播放器 YouTube 简介/评论 Tab | ✅ Done（编译绿，运行时待真机） |
| P11-11 | 移动端 UP主页关注/加入播放列表/动态播放列表tab | ✅ Done（v2.0.8-alpha.11，编译绿，运行时待真机） |
| P11-12 | 多播放列表（长按弹菜单→选列表/新建）+ 播放列表两层+长按拖动排序 + 播放器◀▶/去弹幕/相关视频=列表后续 | 实施中（编译绿待云编译，运行时待真机） |
| P11-13 | 动态页统一流：B 站动态 + YouTube 关注合并（TV+移动，5s 兜底，移除独立 YouTube tab） | 实施中 |
| P11-14 | YouTube 高清播放（Tier 1：`s` 解密 + adaptive 首选 + DASH 播放 + 硬件过滤 + 多档清晰度；Tier 2：PO token） | Pending（方案见 `docs/youtube-hd-playback.md`） |
| P11-15 | WebDAV 备份/还原 YouTube 关注频道（跨设备复用关注列表） | 实施中（代码改完待云编译） |
| P11-16 | YouTube 多语言配音修复 + 音轨切换 + 默认画质 | ✅ Done（云编译绿，详见 `docs/youtube-hd-playback.md` §6.11） |
| P11-17 | YouTube 播放历史 + 断电续播（`PlaybackProgressStore` 守卫放宽 + `YoutubeHistoryStore` + 移动端历史子 tab） | ✅ Done（云编译绿，详见 `docs/youtube-hd-playback.md` §6.12） |
| P11-18 | YouTube 历史并入「历史」tab（本地历史与 B 站历史**混合按播放时间倒序**、YouTube 绿框，未登录也显示本地历史；移除独立「YouTube 历史」子 tab） | ✅ Done（云编译绿） |
| P11-19 | TV 版 YouTube 功能补全（见下方「TV 版 vs 移动端 YouTube 功能差异待办」分项表） | 待办 |
| P11-20 | YouTube 相关视频（对齐 LibreTube：`/next` secondaryResults 的 compactVideoRenderer，TV 相关视频面板 + 移动简介 tab 相关视频区 + 播完自动连播） | 实施中（代码改完待云编译，运行时待真机） |
| P11-21 | YouTube 搜索排序对齐 B 站 4 项（综合/最多播放/最新发布/评分，key 复用 `YoutubeSearchParams`，TV+移动两端排序条放开到 YouTube 源，切源重置默认「综合」） | 实施中（代码改完待云编译，运行时待真机） |

### TV 版 vs 移动端 YouTube 功能差异待办（P11-19）

> 2026-08-10 对比 `ui/`（TV）与 `ui/mobile/`（移动端）的 YouTube 实现所得。**核心层（`YoutubeRepository` / `YoutubePlaybackResolver` / `SabrClient` / `InnerTubeClient` / `YoutubeBotGuard` 等 ~4000+ 行）两端 100% 共用，播放/协议能力完全对等（SABR DASH 4K、多语言音轨、WebVTT 字幕、倍速、续播、画质、PO Token、n/s 解密）。缺口全在 UI 交互层与"内容组织/发现"层。** 播放/设置核心项（默认画质、默认倍速、字幕、弹幕、空降助手）两端均已对齐 LibreTube 三项设置，无差异。

按优先级排列的 TV 版补全待办：

| 优先级 | 待办 | 移动端参照 | 说明 |
| --- | --- | --- | --- |
| 🔴 P0 | **YouTube 频道主页** | `MobileYoutubeChannelScreen.kt`（244 行）+ `MobileYoutubeChannelUiState.kt` | TV 版无专门频道页，无法浏览单频道视频/原地关注/看头像简介，仅能在设置页管列表 + 动态页看聚合流。复用 `YoutubeRepository.getChannelVideos` + `TvVideoGrid` + D-pad 焦点移植。 |
| 🔴 P1 | **YouTube 播放列表管理** | `MobileYoutubePlaylistPage.kt`（378 行）+ `MobileYoutubePlaylistDialogs.kt`（239 行） | TV 版完全无播放列表概念（创建/编辑/拖动排序/连播队列）。`YoutubePlaylistStore` 核心层已存在但仅移动端消费。D-pad 模拟长按拖动重排可参照 `SettingsYoutubeChannelsColumn.kt` 的 `ReorderableLazyColumn`。 |
| 🟡 P2 | **搜索联想 + 搜索历史** | `MobileSearchScreen.kt`（联想 250ms 防抖 + `SearchHistoryStore` 持久化） | TV 搜索（`SearchScreen.kt`，1279 行）用屏幕键盘 `TvKeyboardInput`，但无下拉联想、无历史记录入口。复用 `VideoRepository.getSearchSuggestions` + `SearchHistoryStore`。 |
| 🟡 P2 | **队列/连播 + 听视频模式** | `MobilePlayerScreen.kt`（`onStartPlaylist` 整列表连播 + 顶栏耳机按钮禁视频轨） | TV 版 `PlayerScreen` 单视频播放，无播放队列；无音频-only 入口。连播可接 P1 播放列表落地后做。 |
| 🟢 P3 | **首页 YouTube 热门挂载核实** | `HomeSection.YoutubeTrending` enum 已存在 | `HomeSection.YoutubeTrending` 已定义但需核实 `HomeScreen.kt` 是否真正渲染该 section；若未挂载则补齐（复用 `YoutubeRepository.getTrending(tab)`）。 |

**说明**：以下差异为 TV/移动端形态必然产物，不算缺陷，不列入待办——屏幕键盘 vs 软键盘、D-pad 焦点 vs 触屏手势、`PlayerOverlay` 覆盖层 vs 底栏 DropdownMenu、发送弹幕内联输入（TV 无软键盘不便）。两端 YouTube 源排序已由 P11-21 对齐 B 站（综合/最多播放/最新发布/评分）。

### 发布
- 测试版 `v2.0.8-alpha.1/.2/.3` 已发布验证；搜索/热门可用。

## 测试计划

手工设备检查：

- 冷启动。
- 遥控器焦点导航。
- 侧边栏 tab 切换。
- 搜索。
- 视频播放。
- 画质切换。
- seek。
- 续播进度。
- 弹幕开关。
- 从播放器返回。
- 直播播放（当前暂缓，恢复直播阶段再测）。
- 登录态重启后保持。

命令行检查：

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:assembleRelease
adb install -r $env:USERPROFILE\.gradle\bilitv-native-build\app\outputs\apk\debug\app-debug.apk
adb shell dumpsys meminfo com.kirin.mt
adb shell dumpsys gfxinfo com.kirin.mt
```

回归对比：

- Flutter 和原生版本使用同一个 BVID 对比。
- 对比视频 URL 选择、CID、画质列表、编码和播放请求头。
- 对比弹幕数量和时间点。
- 对比历史/进度上报行为。

## 发布策略

初期原生 app 包名定为：

```text
com.kirin.mt
```

Flutter 参考 app 继续保留在原项目中，用于行为对照和回退参考。

原生功能等价足够后：

1. 如有需要，加入 auth/session/settings 迁移逻辑。
2. 第一版主发 `armeabi-v7a` 发布包。
3. 保留 `arm64-v8a` 构建能力，遇到 64-bit-only 设备需求再发布。
5. 在原生播放稳定前，继续保留 Flutter app 作为回退参考。

## 风险清单

高风险：

- B 站 DASH 播放在不同 Android TV 设备上的兼容性。
- 播放请求头和 Cookie 行为正确性。
- 弹幕如果用太多 Compose 节点实现，会导致性能问题。
- 嵌套 LazyRows、网格和播放器面板中的 TV 焦点回归。

中风险：

- 二维码登录流程等价。
- 直播 WebSocket 包解析和心跳行为（后续恢复直播时处理）。
- 画质切换后没有 player 泄漏。
- 低内存设备上的图片缓存调优。

低风险：

- 静态设置页面。
- 基础搜索和历史页面。
- 应用壳和侧边栏 UI。

## 已知崩溃 / 待修问题

> 记录真机/日志发现的崩溃，先记问题、以后再修。每条含现象、根因、复现环境、修复方向。

### C-01 应用内更新下载 SSL 握手失败崩溃

- **现象**：`UpdateDownloader.download` 抛 `javax.net.ssl.SSLHandshakeException: connection closed`（根因 `java.io.EOFException: connection closed`），触发 UncaughtException 崩溃。
- **复现环境**：v2.0.8-alpha.14，Sony XQ-EC72（Android 16），下载 GitHub Releases 更新包时。
- **根因**：下载更新包时 SSL 握手被服务端/网络中断（GitHub Releases 下载域名 `objects.githubusercontent.com` 可能被墙/限流，或网络抖动）。
- **修复方向**（未做）：
  - 更新下载加 SSL 重试 + 超时处理，失败降级为「提示手动下载」而非崩溃。
  - 检查设备能否访问 GitHub Releases 下载域名；必要时走代理/CDN 镜像。
  - 用 `runCatching`/`try-catch` 包裹下载，避免 SSL 异常冒泡到 UncaughtException。
- **状态**：待修（与 YouTube 高清无关，独立问题）。

### Y-01 YouTube SABR 播放 RELOAD_PLAYER_RESPONSE 终端失败（部分视频无法播放）

- **现象**：部分 YouTube 视频（实测 2160p 的 `jNl6YkkzKxw`）起播即失败，播放器报 `ERROR_CODE_IO_UNSPECIFIED` / `Source error`，无法播放。
- **复现环境**：v3.0.2-alpha.3，Sony BRAVIA 4K AE2（Android 14），播放 2160p YouTube 视频时。
- **根因**：
  1. WEB `/player` 返回的 38 个 adaptive format 全部被 PO token 锁死（`parsedAdaptive=0`、`firstUrl=EMPTY`、`firstCipher=none`），普通直链路径走不通 → 回退 SABR。
  2. SABR 会话在第一段请求（seg=0）就收到 `RELOAD_PLAYER_RESPONSE`（part 46），video（itag=313）/audio（itag=139）两条流都收到。
  3. 代码把 `RELOAD_PLAYER_RESPONSE` 当终端错误（`SabrMediaFetcher.kt:154` → `SabrDataSource.kt:49-52`）→ evict 会话 → 抛 `Source error`。
  4. 播放器 `onPlayerError` 直接进 Failed 状态，无自动重试。
  - ⚠️ **根因更正（已推翻 itag/poToken 归因，见 `docs/youtube-hd-playback.md`「alpha.83 更正」段）**：经多轮排查确认 RELOAD 真因**不在** itag 选择/分类、**不在** SABR 端 poToken、也**不在** visionOS ClientInfo（LibreTube `SabrClient` 同样硬编码 visionOS ClientInfo）。真因是 **ustreamerConfig 来源**：我们走 NewPipe visionOS 客户端拿到**未 attested 的 visionOS-bound** ustreamerConfig，对需要 attestation 的视频（jNl6YkkzKxw）服务端直接 RELOAD（不可续命，到不了 status=2）；LibreTube **默认走 Piped 后端**（`/streams/{id}` 自带 poToken → 回已 attested 的 WEB-bound ustreamerConfig）故能播，差异纯粹在 ustreamerConfig 来源。RELOAD_PLAYER_RESPONSE 语义是「streams expired or new config」（会话/配置被判无效），attestation 走 `STREAM_PROTECTION_STATUS status=2/3` 另一通道，勿混为一谈。alpha.10「两次选轨不一致」、alpha.13「poToken contentBinding」、alpha.82/83「itag248 音频误分类」均被推翻。**修复方向**：接 Piped 后端产出 SABR 会话（对齐 LibreTube 默认路径），下游 SABR 机制不变。
- **修复方向**（治本）：
  - `RELOAD_PLAYER_RESPONSE` 是 YouTube 明令「player response 过期，去重载 /player 拿新 formats/poToken/sabrUrl」的信号，**不是** backoff、也不该当 terminal 直接失败。
  - 把 `RELOAD_PLAYER_RESPONSE` 从「terminal → evict → 失败」改成「触发一次 player response 重载（重新 harvest，拿新 poToken/sabrUrl/formats）后重试」。
  - 这是 SABR 结构性改动，风险较高，需单独规划（涉及重新调 /player + 重建 SABR 会话 + 重试）。
- **状态**：待修。

### F-01 TV 视频退出后焦点被头像抢占（播放后焦点消失）

- **现象**：退出视频后，焦点恢复 effect 成功把焦点拉回原视频卡片（`restore success`），但约 250~300ms 后头像又抢走焦点（`avatar focused ... openMyPage=true`），用户看到焦点环跳到头像/「我的」页 = 「焦点消失」。
- **复现环境**：v3.0.2-alpha.3，Sony BRAVIA 4K AE2，每次退出视频稳定复现。
- **根因**：
  1. 恢复 effect 成功把焦点拉到视频卡片。
  2. 恢复一成功，`clearFocusRestoreRequest` 立即把 `playbackFocusRestoreDestination` 置 null → `suppressAccountAutoConfirm` 变 false。
  3. 但约 250~300ms 后，Compose 焦点系统在内容从 `SaveableStateHolder` 还原后做了一次「延迟焦点回落」，把焦点落到侧栏第一个可聚焦节点（头像）。
  4. 此时抑制已撤，头像 `autoConfirmOnFocus=true` → 直接 `openMyPage=true`。
  5. 关键：现有 `suppressAccountAutoConfirm` 只抑制了头像的 autoConfirm（不打开「我的」页），**没阻止头像「接收焦点」**，所以焦点环仍跳到头像。
- **修复计划**（治本，两处改动，一次提交）：

  **改动 1：`AppSidebar.kt` — 抑制时侧栏真正不可聚焦**
  - `AppNavItem` 加 `suppressAutoConfirm: Boolean = false` 参数。
  - `AppNavItem` 调用点（AppSidebar 内 193-207 行）传 `suppressAutoConfirm = suppressAccountAutoConfirm`（`AccountNavItem` 已传，见 177 行）。
  - `AccountNavItem` 与 `AppNavItem` 的 `BiliFocusableSurface` modifier 链上，当 `suppressAutoConfirm` 为 true 时加 `Modifier.focusProperties { canFocus = false }`（需 import `androidx.compose.ui.focus.focusProperties`），让延迟焦点回落无处可落，只能留在视频卡片。

  **改动 2：`AppShell.kt` — 延长抑制窗口覆盖延迟回落**
  - 新增常量 `PlaybackFocusRestoreSuppressHoldMs = 400L`。
  - `clearFocusRestoreRequest`（354-363 行）里，把立即清 `playbackFocusRestoreDestination = null` 改成延迟清：`coroutineScope.launch { delay(PlaybackFocusRestoreSuppressHoldMs); if (playbackFocusRestoreDestination == destination && key == playbackFocusRestoreRequestKey) playbackFocusRestoreDestination = null }`。
  - 延迟清不会让恢复 effect 重跑（`restoreFocusRequestKeyFor` 返回的 key 不变），backstop（600 帧 ≈ 10s）也远长于 400ms 不会误清。

- **实施步骤**：① 改 `AppShell.kt`（改动 2）→ ② 改 `AppSidebar.kt`（改动 1）→ ③ 云编译绿 → ④ 打测试 alpha tag → ⑤ 真机验证。

- **验收标准**：
  1. 真机日志每次 `restore success` 后不再出现 `avatar focused`。
  2. 退出视频后焦点环稳定停在原视频卡片，不跳头像、不打开「我的」页。
  3. 回归：正常侧栏导航（头像/导航项聚焦、autoConfirm 打开「我的」页）不受影响。

- **验证方式**：云编译绿 → 打测试 alpha tag → 真机装 debug 版，退出视频后 grep `BiliMT:Focus` 确认无 `avatar focused`。

- **状态**：待修。

## 实现原则

- 先匹配 Flutter 行为，再改善架构。
- 播放器状态和页面状态隔离。
- 优先使用 Media3 原生能力，再考虑本地服务器回退方案。
- 从第一版就限制图片尺寸。
- D-pad 焦点必须确定性，不在复杂网格中依赖默认焦点搜索。
- 播放中避免大范围重组。
- 先测量，再优化包体或内存。
- 电视端优先级为流畅、美观、内存合理，功耗不作为主要约束。
- 不为了省电牺牲焦点动画、图片预取和播放器体验。
- 资源使用仍然必须有上限，避免缓存、弹幕和图片解码导致 UI 卡顿。

## NDK / so 引入原则

第一版默认不使用 C/C++ 或自定义 so。优先使用 Kotlin、Media3、OkHttp、Coil 和系统硬解能力完成重写。

不建议第一版引入 NDK 的原因：

- 增加 ABI 包体。
- 增加 Gradle 和 CMake 构建复杂度。
- JNI 边界会增加调试成本。
- 原生崩溃排查成本高于 Kotlin 崩溃。
- 大多数业务逻辑和 UI 性能瓶颈不需要 C/C++ 解决。

只有满足以下条件之一，才考虑引入 C/C++：

- 弹幕轨道分配、碰撞计算等纯计算热点在 Kotlin 优化后仍然明显卡顿。
- 需要复刻某些 native 签名、加密、压缩或二进制协议算法。
- 某个纯计算模块稳定占用过多 CPU，并且能被清晰隔离。
- 必须接入现成 native 库，例如特殊解码、特殊压缩或协议解析。

播放器不自研原生解码，优先交给 Media3 ExoPlayer 和系统硬解。弹幕第一版使用字节跳动 `danmaku-render-engine` 原生叠加层；如后续压测仍有瓶颈，再评估是否替换为自研 Canvas，或只把轨道分配、碰撞计算抽成原生 so。

## 已定决策

- 最终包名：`com.kirin.mt`。
- 最低 Android 版本：初步定为 minSdk 23；可以为覆盖更老电视评估 minSdk 21，但不能因此牺牲美观、流畅度和核心库选择。
- ABI 策略：第一版主发 `armeabi-v7a`；工程保留 `arm64-v8a` 构建能力，不把实现锁死在 32 位。
- 更新检查：仅做手动检查（设置 → 系统设置 → 程序更新），从 GitHub Releases API 拉取最新 tag 与本地 versionCode 对比，按设备 ABI 选 asset；不接入自动/后台检查。
- 插件策略：不做可扩展插件系统，不保留独立插件标签页；只保留空降助手，在设置页提供开关。
| P11-62 | Crashlytics 集成 + 日志手动「上报」(日志查看页一键把日志尾部送 Crashlytics 非致命报告) | 实施中(代码完成待云编译;google-services.json 未就位时插件条件禁用,待用户在 Firebase 控制台建项目后放入 app/ 目录自动激活) |
| P11-67 | 声明码率口径修正:ABR 带宽改用 averageBitrate(真平均)优先,peak 回落;calib 采样折算机制整体取消(required=裸声明=实需);顶档 sustained 门槛 0.6→×1.1(真平均口径 VBR 尖峰余量);升档重锚锚裸声明。缘起:23:00 真机 4K 升档失败复盘——`bitrate` 字段是 VBR 峰值(比真平均高 ~60-75%),calib/0.6 gate 连环补偿注定失真 | 实施中(代码完成待云编译,详见 `docs/youtube-hd-playback.md` §6.25 与 `docs/youtube-sabr-abr-upshift-notes.md` §16) |
| P11-68 | 顶档定向冷却:水位急救从顶档(2160p)降下时 excludeTrack 该顶档 3min,防「重填突发过门槛→升 4K→贴地漏光→又降」边缘横跳(23:28-31 真机 3.5min 两轮循环、每次级联切档卡顿);只锁顶档,1440p/1080p 升降照常(与已取消的全档冷却本质不同) | 实施中(代码完成待云编译,详见 `docs/youtube-sabr-abr-upshift-notes.md` §17) |
| P11-69 | TV YouTube 播放列表详情页「正在播放」标记(用户反馈:进列表看不出播过哪条):播放历史 lastPlayedAtMs 最新的视频行,序号换粉色 ▶ + 标题变粉(全列表唯一,从未播过无标记) | 实施中(代码完成待云编译) |
| P11-70 | ABR 降档滞回余量 ×0.85(双阈值死区):当前档降档判据放宽到 required×0.85,升档/候选档保持全额——修「1440p↔1080p 临界来回切」(00:01-04 真机:est 15.8M vs 门槛 16.76M 差 6% 即降,3 分钟三轮;declared=真平均后 est 巡航天然骑在门槛 ±10%)。真饿(est<×0.85)照降,水位急救兜底 | 实施中(代码完成待云编译,详见 `docs/youtube-sabr-abr-upshift-notes.md` §18) |
| P11-72 | YouTube 字幕 URL 预检后入列:修「视频转圈加载不出/官方可播」(00:25-26 真机:timedtext 字幕 URL 响应头 81s 不回,MergingMediaSource 等全部 child prepare 拖死主源,SABR fetch 零发送)——NewPipe 字幕逐条 3s callTimeout 探测,不通的丢弃(宁缺毋拖死);SabrAwareDataSource 加 youtube/googlevideo 路由诊断日志 | 实施中(代码完成待云编译) |
| P11-73 | TV YouTube 字幕下线(用户决策:字幕不重要,核心是音视频):PlayerScreen 字幕 MergingMediaSource 整块移除(timedtext 被掐时不再有 child 挂死主源的可能),字幕轨数据仍在 PlaybackInfo 传递留待未来「预检+不阻塞」方案;P11-72 的 resolver 预检撤销(不再消费);SabrAwareDataSource 路由诊断日志保留 | 实施中(代码完成待云编译) |
| P11-71 | TV 播放列表详情页「进入无焦点」修复:初焦单发改验证+重试 —— 单发 `withFrameNanos`+`requestFocus` 在覆盖层环境会撞「FocusRequester is not initialized」(真机 logs_live 23:58:32/00:04:42 同款异常实锤),被 `runCatching` 吞掉后整页永远无焦点且焦点留在被盖住的频道页卡片后面;改为拉焦点后等一帧确认 `screenHasFocus`(根节点 onFocusChanged),未确认继续拉,至多 30 帧,焦点已在屏上立即停;空列表/加载失败初焦落返回 chip。另加 `focusDiag("playlist-detail")` 根标签与频道页播放列表网格 `focusDiag("channel-playlists")`,下次真机日志可直接定位焦点落点 | 实施中(代码完成待云编译+真机) |
| P11-72 | TV 播放列表详情页聚焦高亮改硬渲染:P11-52 玻璃高亮真机不可见(焦点已实锤进屏 GAINED [playlist-detail]、OK 可播,用户仍报整页无高亮;唯一变色的是 P11-69 正在播放标记,不跟焦点走)。列表行+播放全部按钮弃用 playerFocusedLiquidGlassSurface 玻璃链路,改纯粉半透明(35%)直画 background + 3dp 粉边框(不依赖玻璃管线/性能策略,用户选定样例 A);行 onFocusChanged 补 glass=/backdrop= 诊断日志,一次真机日志即可分辨「焦点回调没触发」vs「玻璃没画」 | 实施中(代码完成待云编译+真机) |
| P11-72b | TV 播放列表详情页焦点链补全:r1757(alpha.4)真机日志实锤——初焦重试生效(GAINED [playlist-detail] 于数据到达后 ~100ms),但整个 3.3s 会话**零次 playlist-row 聚焦回调**=焦点全程停在「播放全部」按钮,用户按 ↓ 焦点没到列表行(覆盖层默认焦点搜索丢失,P11-50/51 同款),用户视角=「列表没有变色的是焦点」。改动:①「播放全部」↓ 显式 requestFocus 首行(不交给默认搜索);②首行 ↑ 显式回「播放全部」(成对防丢逃);③节点级诊断补全:playall/back chip onFocusChanged 打日志,初焦重试循环结束打 attempts/confirmed/target 结论行——下轮日志可完整还原焦点落点 | 实施中(代码完成待云编译+真机) |
| P11-72c | TV 播放列表详情页「焦点被简介 clickable 吃掉」修复:r1761 真机日志铁证——initial done 循环自称成功(attempts=1 confirmed=true),但 playall/row/back 三个节点级聚焦回调**全零**,子树 hasFocus=true 的唯一无日志可聚焦节点=简介 Text 的 clickable(TV 参与焦点且视觉零高亮)。改动:①简介 Text focusProperties canFocus=false(简介展开非焦点目标,防它吃初焦与搜索焦点)+诊断 tripwire;②初焦重试成功判据从根 hasFocus 改为「合法落点(播放全部/行/返回 chip)真拿到焦点」(anyRowFocused/backFocused 上报到 screen 层),焦点卡简介时 requestFocus 强行抢回即自愈;③结论日志补 playAll=/row=/back= 三态 | 实施中(代码完成待云编译+真机) |
| P11-72d | TV 播放列表详情页焦点谜团取证+根级自愈:r1762 真机日志——initial done attempts=30 confirmed=false(30 次 requestFocus 全部静默失败),playAll/row/back 全 false,desc 日志未出现,但 screenHasFocus=true=焦点确实在子树里且不在四个已监控节点上。子树可聚焦节点全集已穷举(返回chip/播放全部/视频行),矛盾指向更底层。改动:①requestFocus 失败原因落日志(区分「FocusRequester 未挂载」vs 静默拒焦);②根节点 onPreviewKeyEvent 按键日志(key/类型/焦点三态)+根级自动纠焦——按键到达且合法落点无焦点时强制 requestFocus 拉回播放全部;③下轮日志可判定:按键是否到达本屏、requestFocus 抛不抛、纠焦后聚焦是否生效 | 实施中(代码完成待云编译+真机) |
| P11-72e | TV 播放列表详情页焦点真根因修复:onFocusChanged 顺序——官方文档「onFocusChanged 只监听它之后第一个 focusTarget」,本屏 playAll/视频行反写成 `.focusable().onFocusChanged{}`=绑定不到本节点,焦点回调全瞎、聚焦状态永远 false、高亮永不亮;P11-52「OK 可播但无高亮」与 72b/c/d「节点零回调/简介吃焦点/静默拒焦」全系同一监测盲区的假象,焦点其实一直成功落在播放全部(GAINED 于循环中触发可证)。改动:playAll+行 onFocusChanged/onPreviewKeyEvent 移到 focusable 前(对齐全库规范),诊断日志保留待真机闭环 | 实施中(代码完成待云编译+真机) |
| P11-47 | TV 端两次返回退出彻底退出不留后台:AppShell 退出 BackHandler 由 finish() 改 finishAffinity()+killProcess+exitProcess(0),进程不再驻留缓存后台 | Done(代码完成待云编译+真机) |
| P11-77 | TVBox 搜索 spike(内置白名单零配置):可行性研究结论(实测 3 份真实 config)——TVBox 站点 70% csp_jar / 22% drpy2 JS 需执行第三方代码(排除),type 0/1 纯 MacCMS 采集站 REST API 零代码执行可用(`ac=detail&wd=` 一步直出含 vod_play_url 的结果);config 只是地址簿,砍掉,内置量子/非凡/暴风/极速/索尼等配置重合白名单 6-8 站。TvboxRepository 并行扇出搜索(6 并发、单站 8s 超时、失败静默),同名同年份跨站合并=多线路卡(容灾对齐 IPTV 镜像心智);TV/移动 SearchScreen source toggle 加第三态「影视库」;播放走直链 m3u8;不执行任何 jar/js,零默认 config | 实施中(代码完成待云编译) |
| P11-78 | 移动端播放器横屏底栏对齐 B 站官方(用户选定范围 A,只动全屏态、竖屏不动):控制行重排为 ⏸/⏭下一集(有下一项才显示,computeNextRequest 记忆化防 500ms tick 重算)/弹幕开关/弹幕设置/弹幕胶囊输入(BiliStyle BasicTextField,占据中部弹性空间)/选集(文字按钮→底部弹层,metadata.pages>1 才显示,与简介 Tab 共用 selectEpisode)/倍速(文字按钮→菜单,非 1.0x 显当前倍速)/画质文字按钮(显示实际播放档,抽 PlaybackQualityMenu 与竖屏 HD 图标共用);时间合并单处显示在进度条上方;发送弹幕动作抽 sendDanmakuAction 两态共用;全屏退出按钮保留行尾(显式退出入口);新图标 ic_player_next + 6 locale 字符串(player_control_next_episode/player_speed_label/player_control_play/player_control_pause) | 实施中(代码完成待云编译) |
| P11-79 | B 站搜索新增番剧分类(TV+移动):类型循环按钮 视频→番剧→UP主(B站)/视频⇄频道(YouTube);SearchVideoRepository.searchBangumi(search_type=media_bangumi,WBI 签名+无签名 fallback);结果卡复用 VideoSummary(新增 seasonId 字段,bvid=ss{season_id} 去重 key,声优占 UP 主位),点击壳层拦截 seasonId>0 → PgcSeasonScreen 季详情(复用现成 PGC 播放链路),非视频类型隐藏排序 chip,切源时番剧类型回退视频,6 locale 字符串 search_type_bangumi/search_empty_bangumi | 实施中(代码完成待云编译) |
| P11-79b | 移动端搜索对齐官方 UI:类型行改三 tab 并排(综合/番剧/UP主,YouTube 综合/频道,选中粉色+下划线)+ 行尾筛选漏斗 → 底部弹层(排序方式/发布时间(最近一天/一周/半年)/内容时长(0-10/10-30/30-60/60+)),searchVideos 接口加 duration/pubtime_begin_s/pubtime_end_s 参数;TV 保持循环按钮不动 | 实施中(代码完成待云编译) |
| P11-80 | 番剧详情/选集面板对齐官方(移动端):选集改两列紧凑卡(第N话+标题+会员角标+当前集粉色高亮+顶部进度条,详情页+播放器选集弹层)、选集标题行显更新状态(newEpDesc)、>50集话数分组快捷跳(50/组,1051-1100式)、头部数据行(播放/追番/弹幕,stat)+季badge;PgcEpisode.badge/PgcSeason.stat+badge/PlaybackEpisode.badge+indexLabel 新字段 | 实施中(代码完成待云编译) |
| P11-80b | 竖屏播放器简介 tab 选集同样对齐官方:TextButton 纵列改与横屏选集弹层同款两列紧凑卡(EpisodeSheetCard 复用) | 实施中(代码完成待云编译) |
| P11-81 | TVBox 配置化(删内嵌源):删除 TvboxBuiltInSites 5 站白名单,影视库源改为用户设置里填 TVBox 配置 URL → 拉取解析 sites(kotlinx 1.9.0 allowComments 原生吃 JSONC 注释,禁按行截断),过滤 type 0/1 且 searchable≠0;TvboxRepository 注入 client+appSettingsStore、Mutex+TTL 5min 缓存、sourceStatus StateFlow(NotConfigured/Failed/Ready)、validateConfig 保存校验报站数;TV SettingsTvboxDialog+移动 MobileTvboxSection 镜像 IPTV 模式;搜索空态分流引导;manifest 开 usesCleartextTraffic(采集站 m3u8 常 http,播放走 DefaultHttpDataSource 不受 OkHttp Platform 补丁影响) | Done(代码完成,CI 绿,待真机) |
| P11-82 | WebDAV 备份/还原纳入 TVBox 配置:新增 WebDavBackupItem.Tvbox,备份 tvboxConfigUrl 到 bilitv/tvbox_config.json,还原写回 setTvboxConfigUrl(缺文件/解析失败跳过);TV/移动选择弹窗还原列表加 Tvbox 项;strings 4 locale | Done(代码完成,CI 绿,待真机) |
| P11-83 | 红果短剧内置源(新第四搜索源,零配置):spike 实锤 hongguoduanju.com 网页端全链路免签名——搜索 `/search/{kw}?__loader=search_(keyword)/page` 出纯 JSON(10 条/次,SSR 页 254KB 对比 15KB,含 series_id/标题/封面/vid_list 一步直出),播放页 `/player/{series}/{vid}` SSR 内嵌 `main_url` 明文 MP4 直链(qznovelvod CDN,裸请求 200+Accept-Ranges,无 DRM/无签名;第三方解析接口生态已全灭:cenguigui api-v2 无 A 记录/mov 返回占位文本,故选自持网页解析)。**关键限制:网页匿名端每部剧只放开前 3 集**(实测 20/20 部剧 accessible_episode_cnt=3,详情页 vid_list 虽全量但第 4 集起播放页全 404,搜索 loader 的 vid_list=可播集全集;角标按可看集数改写,登录解锁不在 v1 范围)。HongguoRepository 搜索 → VideoSummary(source=SourceHongguo,bvid=hongguo:{series_id},单线路 TvboxLine 分集=播放页 URL);PlaybackRequest.isTvbox 扩容含 hongguo(线路=清晰度面板、选集=线路内,播放 UI 全套复用);TvboxRepository.resolveLineUrl 红果分支提取 main_url(缓存同 m3u8 懒解析);播放走 ProgressiveMediaSource 分支(dummy 轨 segmentBase=null,remoteHls 置 null 防 isHlsManifest 截胡),裸头;TV 源按钮循环 B站→YouTube→TVBox→红果,移动端加第 4 chip;strings 4 locale | Done(代码完成,CI 绿,待真机) |
| P11-84 | 番剧播放记录并入历史 tab:历史接口本就返回 business=pgc 条目但 fromHistory 只读 history.bvid(pgc 时为空)被静默丢弃——按 BV HistoryData.kt + bilibili-API-collect 补解析:history.oid=该集 avid、history.epid=剧集 id、顶层 kid=季 id、cid=该集 cid;VideoSummary 新增 epId 字段,bvid 承载 "ep{epId}" 作网格 key(移动端 LazyGrid 按 bvid 做 key,空串多条相撞);toPlaybackRequest 加 epId>0 分支走 PGC playurl(ep_id+cid,bvid 置空——此时是网格 key 非稿件号),startPositionMs 门控同 UGC(看完重播/续播);heartbeat reportProgress 放宽 avid/bvid 二选一(BV sendHeartbeat 同语义,pgc 无 bvid 用 aid);PGC 季类型历史条目不带 → PlaybackVideoMetadata 新增 seasonSubType(season.type),播放器 withResolvedMetadata+TV launch effect 回填 activeRequest.subType 供 sub_type 上报;durationText 改 seasonId>0 且 duration<=0 才隐藏(番剧历史卡带该集真实时长);TV/移动历史 UI 零改动(条目自然混入既有网格) | 实施中(代码完成待云编译) |
| P11-85 | TV 设置页 TVBox 行焦点跳顶修复(SettingsItemTvbox=41 与 Account 撞号,settingsItemToLazyIndex when 先命中 Account→0 致 TVBox 分支永不可达,修 Tvbox=42)+ SABR 续播黑屏治理(09-07 真机三案:历史续播位置冻结永不 READY 重试 8+ 轮全挂;修:看门狗重试耗尽后「深度重试」evict 会话+续播点前推 10s 每视频一次,DefaultSabrChunkSource 首段裁剪诊断行取证) | Done(代码完成,待云编译) |
| P11-85b | SABR 续播黑屏根因修复:buildBufferedRanges 上报 {start:0,dur:0} 垃圾(visionOS MEDIA_HEADER.startMs/durationMs 恒 0),续播 playerTimeMs>0 时服务端回落判定被带偏 → 位置冻结;修:init 解出的段表时间网格回喂 fetcher,上报真实 startMs/durMs,无网格零风险回退 | Done(代码完成,待云编译) |
| P11-87 | TV 启动初始焦点死区修复(RecommendScreen 初始焦点兜底:Failed→重试按钮、Loading/Empty→分区 tab,Success 由网格首卡 effect 接管;FeedStatusScreen 可选 actionFocusRequester)+ 推荐预加载拆出 isLoggedIn key(LaunchedEffect(Unit),登录态翻转不再取消预拉;动态预加载保持原 key)+ loader 诊断日志(BiliMT:Home) | Done(代码完成,待云编译) |
| P11-88 | 应用图标重绘「哔哩MT」:5 版设计稿(A=BV同款白底粉机/B=官方风粉底白机/C=现款爆点渐变迭代/D=夜间深色/E=极简字形屏内MT)→用户选 E 去文字+精修(球状天线/机身投影/斜向渐变+高光/双层渐变屏/MT 100 字重800)→headless Edge 切 mipmap 五密度+adaptive 前景五密度,adaptive 背景改渐变 drawable | Done(代码完成,待真机看桌面) |
| P11-99 | DASH 兜底不生效修复:TV onPlayerError 自动重试(对齐移动端,bump retryKey 重 resolve)+ SabrDataSource RELOAD 快速失败(reloadCount>0 不再发请求)+ SabrMediaFetcher 暴露 videoId;链路:RELOAD→快速失败→source error→自动重试→alpha.93 守卫→DASH/HLS 兜底 | Done(代码完成,待云编译+真机) |
| P11-100 | YouTube 会员专属视频不再过滤,展示进 feed 并打「会员」角标(YoutubeParsers parseLockupViewModel/parseVideoRenderer 两处 isMembersOnly 命中由 return null 改为置 badge="会员",badge 经 toVideoSummary 透传,TV VideoCard/移动端 MobileVideoCard 既有角标渲染复用) | Done(代码完成,待云编译+真机) |
| P11-99b | P11-99 复测收尾:SabrDataSource fast-fail NPE 修复(transferInitializing 先行)+ DASH 兜底直链 403 判死标记(registry videoId 集合,TV/移动 2004+YouTube 时标)→ resolve 跳过自合成 DASH 直落 dashMpdUrl/HLS(visionOS HLS 不走 attestation 门控)+ 直链参数键诊断 | Done(代码完成,待云编译+真机) |
| P11-99c | 降级链预算:onPlayerError 独立 errorRetryCount=3(TV+移动,isPlaying 清零)+ 2004 标记移出预算分支(最后一击也标记) | Done(代码完成,待云编译+真机) |
| P11-101 | WEB-DASH 兜底:Step 0 撤 HLS 兜底(media3 createFallbackOptions FATAL+段 403)+ Phase 1 判别探针 probeWebDashChain(WEB /player 带 token → dashManifestUrl 参数 → n/s decipher verdict → +pot GET 200);Phase 2 修订:真机实测 dashManifestUrl ABSENT+SABR-only 剥直链但 serverAbrStreamingUrl 在 → 探针转测 WEB SABR 变体;Phase 2b:打包 yt-dlp solver(meriyah+astring+core,WebView 内)+ YoutubeSolverDecipherer(n/s decipher);Phase 2c:buildWebSabrFallback 接为判死分支正式兜底(r1921 探针全链通:transformed → init POST MEDIA ok) | Phase 2c(代码完成,待云编译+真机) |
| P11-103 | PO token 挑战源修复:桌面 UA 抓 watch 页(移动 UA 被 302 且无 ytAtN → 三次 mint 全落 create → token attestation 链占位 → SABR 逐请求 status=2、60s 升 status=3)+ findYtAtN 平衡括号提取 + parseLooseJson(bgutils-js 同款 loose JSON)+ 主页 fallback(FreeTube 9637)+ interpreter Referer | Done(真机验证通过:ytAtN=true + source=page-bgChallenge) |
| P11-104 | WEB-SABR 请求体对齐 FreeTube HAR 实测形状:clientInfo 砍到 4 字段+bandwidthEstimate 真实值+显式零值省略+bitfield video 省略(webShape 按 clientName==1 分流,visionOS 路径不动) | Done(真机判读:形状非 nag 判据) |
| P11-105 | GenerateIT 裸发:撤 row 34 的 Cookie+X-Goog-Visitor-Id(FreeTube cookie-less partition + FreeTubeAndroid bgwebview 双参照实证裸发;跨会话 visitor 绑定 = attestation 链断点)+ UA 对齐桌面链 | Done(真机判读:绑定非 nag 判据,裸发保留)
| P11-106 | WEB-SABR 会话身份全链桌面化:/player context + clientInfo + UA + cookie/visitor 换桌面 watch 页 ytcfg 的 INNERTUBE_CONTEXT(FreeTube buildSessionFromYtConfig 同款,身份与挑战同源;postJson 加 contextOverride;无桌面身份回退旧行为,visionOS 不动) | Done(真机判读:身份生效但 nag 依旧) |
| P11-107 | WEB-SABR POST 撤 HTTP Cookie/X-Goog-Visitor-Id 头(FreeTube HAR 实测:SABR POST 无任何 HTTP 身份头,身份全在 protobuf playbackCookie/poToken) | Done(真机判读:HTTP 头非判据) |
| P11-108 | WEB-SABR 字节级取证:webShape 前 2 请求 bodyHex+potHex dump,本地与 FreeTube HAR 逐字节对比 | Done(取证完成) |
| P11-109 | WEB-SABR 时间语义:顶层 f4 不发(FreeTube 31 请求全无)+ f28=0 省略 + bwEstimate 恒发默认 1M(字节级 diff 定案) | Done(真机判读:时间语义非判据) |
| P11-110 | interpreter <script src> 标签加载(两参照同款;eval 兜底保留,create 路径无 URL 落兜底) | Done(真机判读:VM 加载非判据) |
| P11-111 | WEB-SABR bufferedRanges 截断到请求段(PipePipe Track.bufferedThrough=next-1;预取缓存不上报;业界 #52/#66 双佐证) | Done(真机判读:会话寿命 5s→30s 但 nag 依旧) |
| P11-112 | 诊断:sabrUrl 参数键 dump(对比 FT HAR,判 /player 签发信任度差异) | Done(判读:缺 cpn) |
| P11-113 | WEB-SABR cpn 客户端生成注入(FT Watch.js L659/L1740 同款;缺它服务端无法配对 playbackCookie) | Done(P11-111 已闭环;cpn 路径待 WEB-SABR 实际触发时验证) |
| P11-115 | /player cookie/visitor 桌面页会话配对(消除混搭身份;postJson 加 override 参数) | Done(代码完成,待云编译+真机) |
| P11-114 | 播放优先级设置补全:三档 SABR/DASH/WEB-SABR(枚举+resolver webSabrFirst 分支+两端 UI+4 语言) | Done(代码完成,待云编译+真机) |
| P11-116 | WEB-SABR pot-less 判别实验:会话 `streamerContext.poToken` 置空,判别「服务端拒绝我们的 token 内容」vs「WEB 会话其他维度」 | Done(真机判读:**仍 nag → token 洗清**;带 token(r1949)与 pot-less(r1950)对同一 rn 的响应**逐字节一致**,`status=1` 全程 0 次。详见 docs/youtube-web-sabr.md §3) |
| P11-117 | WEB-SABR 对齐修复(FreeTube 审计后重排):①埋点(`/att/get` 进 diag 门 + diag 加 `ua=`/`desktopVis=`/`jarVis=` + sabrUrl `c`/`n` dump + jsUrl 打内容)②`postJson` 加 `uaOverride` —— **桌面 UA 首次真正上线**(此前无入口)③`/att/get` 与挑战同源(FreeTube 形态:body 带 context 无 eacrToken + `X-Goog-Visitor-Id`/`X-Youtube-Client-Version`/`X-Youtube-Client-Name` + override)④`postPlayer` 加 `forceOkHttp`,让 /player 走唯一真带 Cookie/UA 的传输 | 实施中(计划见 docs/youtube-web-sabr.md §6;判据 G0→G1→G2,停止条件 S1/S3) |
| P11-118 | 复活 WebView harvest 作「已知可通配置 + 尺子」(阶段 2;第一步只采集打日志不接播放栈) | 实施中(S1 已命中:r1951/r1952 连续两构建 G1 达标而 `status=1×0`;取回 396 行未改 + AppContainer/resolver 接线 + 后台探针) |
| P11-120 | YouTube 字幕回归(A1 懒加载方案)+ 两端字幕 UI:①`SubtitleTracks`(字幕轨懒加载挂载 + 独立 5s/8s 短超时 client + 失败即弃 + 默认关闭);②`SubtitleLazyLoadingSupport`(同包直调 media3 包私有 `enableLazyLoadingWithSingleTrack`,反射兜底)+ proguard keep;③TV Main 面板「字幕」项 + Subtitle 面板(关闭/语言轨);④移动端设置弹层「字幕」段 | 实施中(代码完成待云编译+真机) |
| P11-121 | 移动端「会员」角标对齐 TV:新增共用 `SourceBadge`(BiliPink 粉底胶囊)替换三处内联 Text,位置左上→右上(卡片/在线播放列表行/自定义播放列表行);在线播放列表行「已看完」让位到左下;自定义播放列表行补上原先完全缺失的角标(编辑模式隐藏);播放器「播放列表后续」行补角标 | 已发 v3.0.13-alpha.5(云编译绿;待真机验证) |
| P11-122 | 修「WEB-SABR 会话全部在首帧后 0.14-1.7s 被自己的看门狗杀掉」:两个看门狗计时器跨起播期累加,首帧渲染那一轮同时触发「25s 档→8s 档」阈值切换与 `bufferingPosAdvanced` 置真 → 「刚播起来」立刻被判成「挂死」→ 重载死循环(`PlayerScreen` 轮询检测 `frameRendered` false→true 跳变,那一刻清零计时器) | Done(真机验证通过:r1985,`logs_live_20260919_230913.log` 全日志看门狗零开火;含 20.5s 慢起播与 0x0 重建 blip 自愈两处实证) |
| P11-123 | TV 播放器底栏直连「画质」「字幕」入口(**先做 YouTube**):`PlayerControl` 新增 `Quality`/`Subtitle`(枚举位置在 `Related` 之后 → 控制行顺序 [选集][UP][相关][画质][字幕][互动…][评论][设置]) + 新增 `PlayerValueButton`(图标 + 当前值文本、宽度自适应、液态玻璃焦点态) + 画质文案从右下状态区**移入按钮**(「占原显示位」:`showQualityText = Quality !in availableControls`,状态区只剩在看/弹幕) + 字幕按钮按 `hasSubtitleChoice(info)` 条件出现(与 Main 面板同判据) | 实施中 |
| P11-124 | B站 播放器 UI 对齐官方客户端(云视听小电视):顶部区块重做(标题 2 行 + 元信息单行「UP主 · 播放 · 弹幕 · 点赞 · 收藏 · 投币 · 发布于」+ 动作行「点赞/收藏/投币/稍后再看/评论」)+ 底部控制条重排(倍速文案 `1.0x` → UP主页/刷新/字幕/弹幕开关/播放列表/相关视频/画质/设置;裸图标 + 白描边焦点环,撤掉液态玻璃方块)+ 焦点模型扩成三级(动作行 → 进度条 → 控制行)+ 删掉 B站 右下状态文案 + 新增「刷新」入口 | 实施中(代码完成待云编译+真机) |
| P11-125 | harvest 采集腿取证 + 空壳页丢实例重建(09-19 真机 `logs_live_20260919_211811` 整场 0 捕获的响应):①`postPlayer` rethrow 前落**耗时 + 异常类名/message/栈**(真机三次 WEB-SABR `/player` 在 identity 日志后 1ms 内失败却零日志,分不清「瞬时抛错」与「网络超时」);②`buildWebSabrFallback` 两处调用点补 `.onFailure` 落证(整条链此前只剩一句 `abort`);③harvest 侧主文档/子资源错误**无条件**累计 + fail-fast/timeout 时汇总打 `mainFrameErr=`/`httpErr=`/`last=`(旧实现只记 URL 含 youtube/googlevideo,主文档走了别的 host 就漏);④PAGE diag 补 `dl=`(documentElement.outerHTML 长度)/`rs=`/`ytcfg=`,新增 `DOC_LEN_JS` 走 evaluateJavascript **同步回传**长度(空壳判定不能等 console);⑤空壳页判据扩一条「onPageFinished **已触发**但主文档 <20KB」(旧逻辑只判「未触发」,「完成了但空」会干耗满 30s);⑥`invalidateWebView()` 丢弃实例 + 下次 harvest 重建(alpha.61 长期存活的前提是实例健康;重建后仍空壳 ⇒ 判死实例层假设,直指网络/风控层) | 实施中(代码完成待云编译+真机) |
| P11-126 | 修「30s 起播预算杀掉整条 launch,连兜底会话也白建」(P11-125 真机判读的直接遗留项):①**预算按交付档给**(新 `YoutubeLaunchBudget` 单一真源):B站/影视库/IPTV/红果保持 30s、YouTube SABR/DASH 45s、YouTube WEB-SABR 优先 90s;`PlayerScreen` 按 `youtubeDeliveryPriority`(P11-126 起从 AppShell 透传)取预算,并把绝对 `deadlineMs` 透传 `getPlaybackInfo`→`resolve`(带默认值 0=不限,既有调用点零改动)。②**预算不足早退**:进 WEB-SABR 优先/兜底前先看剩余预算,低于 `MinWebSabrFirstBudgetMs`(45s)整条跳过直落 NewPipe;`harvestSessionMaterial` 两次尝试从硬编码 40s/30s 改为 `min(硬上限, 剩余-FallbackReserveMs 12s)`,剩余不足 3s 干脆不发(不再烧注定被砍的 WebView/solver)。③**预算耗尽可见**:`withTimeoutOrNull` 返 null 时打 `launch timeout after Nms (step=…)`(此前静默),超时文案从写死「起播超时 30s」改带真实秒数(4 locale)。④**harvest WebView 启动预热**:`prewarm()` 把冷启(建实例+载首页,真机 10.9s)移出起播;`AppContainer.startYoutubeHarvestPrewarm()` 启动后延迟 8s,只在 WEB-SABR 优先档做;`ensureWebView` 加 `webViewMutex` 串行化创建。⑤**空壳页取证探针**:`FORENSIC_JS` + `runForensicProbe`(包 `NonCancellable`,否则取消态下证据打不出来)拿四组数据——文档内容 / `performance` 导航 `encodedBodySize`(判「服务端只发 39 字节」vs「发了 1.4MB 但文档空」)/ `navigator.userAgentData` 与 UA 是否自相矛盾 / 页内同源 fetch 能力,外加 cookie jar 的 SOCS/CONSENT 与主文档请求头。社区线索(Sec-CH-UA 矛盾 / consent cookie / `; wv)`)见 docs §3.6,**本轮只取证不改行为** | 实施中(云编译绿 25d587d4;待真机) |
| P11-127 | WEB-SABR 转**全移动自洽身份**(Stage 1):①采集 WebView UA 桌面→移动(+补 m.youtube.com cookie seed + 身份自证探针);②`/player` 撤掉桌面 context/cookie/visitor/UA 四件套、SABR 会话恒用 `sabrClientInfo()`(clientName=1 + Android osName)+ 移动 UA;③WEB-SABR 的 token 换**移动 minter**(`PoTokenWebView`/LibreTube 链),不再用「桌面 watch 页取挑战 + att/get 桌面 ctx」那条链(移动 UA 下 watch 页 302 且无 `ytAtN`,该链结构性不可用);④删 `webDesktopSabrClientInfo` | 实施中(代码完成待云编译+真机;判据 G0-G5/M1-M3 + kill K1-K4 见 PROGRESS) |
| P11-128 | 起播档**锁高搬进选择内部**,消除「松 cap 必重建」:新增 `HeightAwareAdaptiveTrackSelectionFactory.startupLockHeight`(选择类每次评估现读),选择类初始档取锁高档 + `selected` 写入统一过锁高夹取;两端 player 撤掉 `setMinVideoSize/setMaxVideoSize`,首帧回调改调 `releaseStartupLock()` | 实施中(代码完成待云编译+真机;验收:日志 `init trackType=… trackSelLen=N` 只在起播出现一次、`updateTrackSelection: sel X → sel Y` 接管后续换档、起播后 `bufS` 不再归零) |
| P11-129 | 清晰度菜单对齐 B站/LibreTube:**只列分辨率**——SABR 路径按 height 去重(同 height 多 codec/帧率变体合并),标签只留 `"${h}p"`;代表轨由**「解码器」设置**(`PlaybackCodecPreference`)决定(手动选中 → codec 偏好 → 码率),换设置仍停在同一分辨率 | 实施中(代码完成待云编译+真机) |
| P11-130 | 升档预加载:chunk source 在「下一档可负担 + 缓冲≥20s」时把候选档报给 fetcher;fetcher 把它写进请求 `preferredVideoFormatIds`、**不报它的 bufferedRange**(报"没有"=请推数据)、并在清理非当前格式时保住它 → 服务端把候选档 init(+段)推回来缓存,切档那刻命中缓存不现拉 | **未闭环(真机证伪:候选档未被服务端采纳,bufS/升档耗时与改动前同档;见 PROGRESS)** |
| P11-131 | 设置重构:**「YouTube 设置」可折叠一级分组**(两端)+ **解码器/默认倍速各拆成 B站·YouTube 两份独立值**:①`AppSettings` 加 `youtubePlaybackCodecPreference`/`youtubeDefaultSpeed`(键 `youtube_playback_codec_preference`/`youtube_default_speed`),**不写迁移**——读取端 `preferences[新] ?: preferences[旧]` 回退(沿用 `low_spec_mode`→`visual_performance_mode` 既有范式)⇒ 存量用户零变化、首次改动后两端独立;②`PlaybackRepository.getPlaybackInfo` **末尾**加 `youtubeCodecPreference = codecPreference`(位置实参调用点 `DownloadUrlResolver`/`MobileApp` 零改动),`isYoutube` 分支改用;B站 路径(fnval/轨道过滤/comparator/缓存键)仍走共享值;③倍速:TV `PlayerScreen` 起播按 `request.isYoutube` 选值(`remember` 保持无 key,不打断播放中手改);**移动端播放器仍写死 1f(本次不修,见 P11-132)**;④TV 首个可折叠分组:新增可聚焦 `SettingsCollapsibleSectionTitle`,`settingsItemToLazyIndex` 拆成 `expandedItemToLazyIndex` + 包装(组内 9 行按 `SettingsYoutubeGroupItems` 集合判 -1,组后行整体 `-size` 上移,`YoutubeGroupHeaderLazyIndex=26`),新常量 47/48/49 且加常量唯一性运行时守卫,**默认展开**(默认折叠若组头焦点坏 = YouTube 设置全不可达);⑤移动端并入同一分组(`MobileYoutubeSabrSection` → `MobileYoutubeSettingsSection`,默认折叠);⑥文案 6 locale 加 7 键;⑦`WebDavBackupService` 不动(只备份 Piped 配置) | 云编译绿(7c479824);待真机验收 |
| P11-132 | 移动端播放器读「默认倍速」:`MobilePlayerScreen.kt:401` 把起播倍速写死 `1f`,**从未消费 `defaultPlaybackSpeed`** ⇒ 移动端该设置一直失效。修=按内容源读 B站/YouTube 两份值 | 待办(P11-131 已把两份值备好) |
| P11-133 | **YouTube 解码器独立值域(含 VP9)+ ABR 梯子跟随**:①新枚举 `YoutubeCodecPreference(auto/vp9/av1/h264/h265)`,`codecKey` 映射到既有 `codecRank`/`codecKeyOfItag` 的族键(vp9/av01/avc/hevc);key 字符串**沿用旧共享键**只新增 `vp9` ⇒ 从 `playback_codec_preference` 回退读取时存量用户的 H264/H265/AV1 原样映射,不会退化成 Auto。②`AppSettings`/`AppSettingsStore`/`PlaybackRepository`/两端 player/shell 全线换型;`isSupportedBy(capability)` 在 repository 与两端 shell 拦一道(解不了→Auto,防代表轨钉在解不出的 codec 上全档零帧)。③`codecRank` 改「选中族置顶 + Auto 顺序兜底」,Auto 行为与改前逐字节等价。④**粘性梯子锚点跟随**(用户拍板):`HeightAwareAdaptiveTrackSelection` 加 `preferredCodecFamilyProvider` + `codecFamilyOf(Format.codecs)`(avc/av01 同为 video/mp4,只能靠 codecs 串区分),非空且**本组确有该族变体**时锚点从「全组顶档 codec」换成用户选的族——粘性照旧(整场单 codec 不跨族重建),Auto 走历史 mime 判据不变;组内无该族则退回 Auto 锚点(否则 `bestIndexOf` 只剩码率兜底,同 height 各挑各的 codec 反而制造跨族换解码器)。⑤两端设置页该行改用新枚举(移动端不过滤、TV 按 `isSupportedBy` 过滤,各自沿用本平台既有做法);⑥文案 6 locale 加 5 个选项键 + 重写描述(B站 那句「自动优先 AV1 > H.265 > H.264」与 YouTube 无关,不再复用) | 实施中(代码完成待云编译+真机;**H.265 项已按真机判读移除**——全部日志零 HEVC 轨) |
| P11-134 | **移动端补回 stall 看门狗 + SABR POST 整调用上限**:①移动端 `MobilePlayerScreen` 的 500ms 轮询循环里补回 TV 那套看门狗(位置冻结 `StallThresholdMs=8s`/未出首帧 `StartupStallThresholdMs=25s`;视频冻结 `VideoFreezeThresholdMs=12s`——BUFFERING 但位置仍前进=音频时钟活着、视频渲染挂死),新增 `frameRendered` 状态作档位开关(loadRequest 清零、onRenderedFirstFrame 置位+清零计时器,防「续播慢起播被自己判死」的 P11-122 死循环),起播期 stall 额外 evict SABR 会话换新(P11-95);②`SabrMediaFetcher` 的 SABR POST 加 `SabrCallTimeoutMs=40_000L` 整调用上限(playback client 是 `callTimeout(0)`+per-read 15s ⇒ 慢滴永不超时) | 实施中(代码完成待云编译+真机) |
| P11-180 | **B站图文动态移植 · 切片1:数据层(纯诊断,不碰 UI)** —— 关注流看不到图文不是接口不给:① `getDynamicFeed(type="video")` 服务端只回视频投稿;② `fromDynamicItem` 只收 `MAJOR_TYPE_ARCHIVE`/`live_rcmd`,图文/纯文字/转发/专栏一律 drop;③ `VideoSummary` 是视频形态,正文与多图无处安放。本轮只做数据层:新增 `DynamicImage` + `VideoSummary.dynamicKind/dynamicText/dynamicImages/dynamicTextHasMore`,`fromDynamicItem` 增 `DYNAMIC_TYPE_DRAW` 分支(**两条载荷分支兜底**:文案 `desc.text ?: major.opus.summary.text`、图片 `major.draw.items ?: major.opus.pics`;宽高在 draw.items 是**字符串**、opus.pics 是**数字**,统一走 `BiliNumberParser`),仓库层加每页类型占比打点 `dynamic feed type=… items=… returned=… draw=… drawWithText=… kinds={…}`。**UI/行为零变化**:图文仍被 `bvid.isNotBlank()` 过滤(卡片还没做),TV「动态·全部」与移动端动态 tab 表现不变。切片2 = 图文卡 + 九宫格 + 展开/收起 + 点图看大图(看图器自研最小集);切片3 = 详情页(opus 全文 + 计数)+ 动态评论 `type=11`(楼中楼先不做)。点击行为对齐 BV:点卡片进详情页、点图片看大图 | 实施中(代码完成待云编译) |
| P11-181 | **B站图文动态移植 · 切片2:图文卡 + 移动端动态 tab 放开图文**(切片1 已让数据层能解析图文,本切片把它显示出来) —— ① 取数口径:移动端动态 tab 由 `type=video` 切 `type=all` + `includeDraw=true`(服务端 `type=video` 时**根本不返回图文**);请求加 `features=itemOpusStyle`(不加则图文正文恒为空 —— 实测两次独立采样正文长度全 0,加了才有 231/132/115… 字;该值取 BV 的最小集合,且实测视频动态既有字段完整度不变、archive 未被挪进 opus);② 新卡片 `MobileDynamicDrawCard`:作者块 → 正文(6 行折叠 + 展开/收起)→ 九宫格(1 图 2:1 / 2 图并排 / ≥3 前 3 张 + 「+N」)→ 点赞/评论/转发计数;图片每格显式拼 CDN 尺寸后缀(九图否则拉 9 张原图)并跟随性能档(RGB_565 + 内存缓存开关);③ 列表 key/去重换 `VideoSummary.feedKey`(图文无 bvid,回退 dynId);④ 6 locale 新增展开/收起/转发计数文案。**本轮整卡与图片不响应点击**(点卡片进详情页、点图看大图分别在后续切片接);作者块仍可点进 UP 主页 | 实施中(代码完成待云编译) |
| P11-182 | **移动端动态卡对齐官方参照图**(用户提供官方关注流截图作参照:视频卡 = 作者行 + **动态正文** + 缩略图(左下「时长·播放·弹幕」覆盖)+ 标题 + 卡底互动计数行;图文卡 = 作者行 + 正文 + 图片 + 同款计数行) —— ① **视频动态此前丢了自己的文案**:`fromArchiveDynamic` 只取 `archive.title`(视频标题),UP 的 `module_dynamic.desc.text` 从未解析 ⇒ 参照图里最显眼的那段话我们完全没有。已补 `dynamicText`(desc.text,opus 兜底);② 作者行的「时间 · 播放量」改为**只留时间**,播放/弹幕挪到缩略图左下角覆盖行(`%1$s播放` / `%1$s弹幕` 复用既有字符串 + `durationText()`),对齐官方「13:08 · 4.2万播放 · 55弹幕」;③ 卡底补互动计数行(转发/评论/点赞,带 `ic_player_share`/`ic_player_comment`/`ic_player_like` 图标),仅 `dynId` 非空的动态条目显示;④ 新增共用 `DynamicActionRow`,图文卡与视频动态卡同款(图文卡原来的纯文字计数行替换掉)。改动全部落在 `feedLayout=true` 这条分支(仅动态 tab 使用),首页/搜索/频道页不受影响 | 实施中(代码完成待云编译) |
| P11-183 | **动态正文里的 B站 表情(表情包)内联渲染** —— 真机反馈「图文可以,但是表情包无法显示」:正文里自定义表情只显示成 `[池年x悠米·双生回响动态表情包_贴贴]` 这类**占位文字**。原因:B站 正文是 `rich_text_nodes[]`,话题/@/网页链接这些节点自带可读 `text`,**唯独表情不行** —— 它的 `text` 就是占位文案,真图在 `emoji.icon_url`;而我们此前只取 `desc.text`/`summary.text` 平文本。**实测**(本机 wbi 签名,8 个 UP):节点类型分布 TEXT 37 / EMOJI 12 / AT 2 / TOPIC 1 / WEB 1;表情节点形如 `{text:"[保佑]", emoji:{icon_url:"https://i0.hdslb.com/bfs/emote/….png", size:1, …}}` ⇒ ① **`emoji.size` 是档位不是像素**(样本值 1),尺寸该用固定 token;② **hdslb 的 emote URL 同样吃尺寸后缀**(原图 PNG 1989B → `@60w_60h_1c.webp` 1202B)。**修法**:模型加 `DynamicTextNode(text, emojiUrl)` + `VideoSummary.dynamicTextNodes`;映射层 `textNodesOf()` 解析 `rich_text_nodes`(仅当存在表情时才返回节点,否则退回平文本,行为与改动前等价),图文与视频动态两条分支都接;新增共用 `DynamicRichText`(Compose `InlineTextContent` 把表情内联成 `BiliSizing.DynamicEmojiSize` 的小图,其余节点拼文本),图文卡与视频动态卡的正文都改走它 | 实施中(代码完成待云编译) |
| P11-184 | **动态大图查看器**(点图文图片看大图) —— 自研最小集,不引第三方看图库:全屏 `Dialog`(同 TV 评论页范式,不必把状态提到 shell 层就能盖住底栏)+ `HorizontalPager` 左右翻页 + 双指缩放/双击放大/放大后拖动,底部页码指示。**关键取舍**:① `Modifier.transformable` 默认会吞掉单指拖动(那会抢走 Pager 翻页),改用带 `canPan` 门控的重载 —— 1x 时不接管拖动、放大后才允许拖;② 大图请求**只给宽不给高**(`@Wx.webp`),带高会追加 `_1c` 变成居中裁切,大图必须保持整图比例(新增 `buildFullImageRequest`);③ 缩放档位进 token(`BiliFocus.ImageViewerDoubleTapScale` / `ImageViewerMaxScale`);④ 点「+N」角标直接从第 4 张起开。交互:单击关闭、双击 1x⇄放大、双指缩放到上限 | 实施中(代码完成待云编译) |
| P11-185 | **动态详情页**(点图文卡正文/计数区打开) —— 全屏 `Dialog`(与查看器同范式),单条滚动列表:作者行 → **正文不折叠**(列表卡折 6 行)+ 截断提示 → 九宫格(点图开查看器)→ 互动计数 → 评论区。**评论复用**:把播放器的 `MobileCommentList` 参数化成 `CommentTarget`(Video/Dynamic),`oid=dynId&type=11` 走同一个 `/x/v2/reply`;`SortChip`/`CommentItem`/`CommentListFooter`/两个 loader 放开为 internal 直接复用(零重复);评论列表参数化后播放器调用点改为传 target(PGC → null 显示占位)。**九宫格抽共享件** `DynamicImageGrid.kt`(列表卡与详情页同一套渲染)。**详情数据不发新请求**:实测 `x/polymer/web-dynamic/v1/detail` 离线回 `-352`,直接用列表已解析的那条;超长正文可能被服务端截断,`has_more` 时给一行提示 | 实施中(代码完成待云编译) |
| P11-186 | **动态流:B站 拉到尽头时不再让更旧的 YouTube 内容成片占满尾部** —— 以「当前拉到的最早一条 B站 动态」为界截断 YouTube,后续 B站 翻页拉到更早的动态后边界随之后移、更旧的 YouTube 项自然重新出现(即「以最早的 B站 动态为准,后续再拉再叠加」)。改法:①`mergeByPubdate` 加截断(B站 为空时保持原样直接给 YouTube,不清空)+ 顺带按 `feedKey` 去重(图文无 bvid、offset 翻页偶有重叠);②移动端 `DynamicState.Success` 留存 `youtubeVideos`,**翻页时用「现有 B站 条目 + 新页」与留存 YouTube 集整体重合并**(此前是往合并结果里追加,边界不会后移);③B站 条目按 `dynId` 非空识别(三类动态映射都设了 dynId)。TV 端首屏合并同受益(其分页仍是追加,暂不重合并) | 实施中(代码完成待云编译) |
| P11-192 | **SABR ABR 编码组(codec family)= 切换单元** —— itag 按 codec 族分组(`codecFamilyOf`:vp9/av01/avc),ABR 平时**只在当前组内**升降档(组内换高度=同解码器,便宜);换组(VP9→AV01/AVC)改成一次**独立、显式**的决定,只在当前组被判「不合适」时发生,换出后原组冷却 180s、期满允许回退。判据:①**当前组在候选集里一档都没有**(服务端不推该族 / 整族被解码器能力过滤);②**当前组滑窗(10min)内饥饿降档 ≥2 次**,且另一族在**同高度有更省的档**(真机即 315 VP9 2160p@24.9M 反复饿 → 401 AV01 2160p@20.6M)。实现取**偏好序**(所有候选比较器首关键字 = 是否属于当前组)而非硬过滤 —— 硬过滤会制造「组内该高度无档 ⇒ 候选集空 ⇒ 不降档 ⇒ 卡死」(P11-146 结构性死锁的另一副面孔)。 | 实施中(待云编译) |
| P11-193 | **升档缓冲地板(修「连续重载」的致死缺口)** —— 起因:`logs_live_20261003_212240.log`(alpha.4,`jeHP-rT5E7U`)3 次整场重载,其中两次是「重载 → 起播 720p → 冷启动梯子 1 分钟内爬到 4K → `bufS≈0` → 8s 看门狗整场重载」的**连续重载**。理判据链后定位:`canUpgrade` 里 `lastDowngradeElapsedMs == 0L` 的豁免本意是「起播首爬别被 30s 门槛卡」,但与门槛是**或**关系 ⇒ 循环里 ABR 从不真正降档(饥饿那一枪被 P11-168/177 闸 suppress/读数无效没开枪)⇒ 豁免**永久成立** ⇒ `bufS=10.4s` 也能爬 4K;换轨又 `cleanup dropped formats` 丢光旧轨缓冲,新 4K 档要从零拉(单笔 26~47MB / 11.8~24s)⇒ 必 stall。(另有两条同源失效判据记在 §39.3 待办:`isTopTier = getFormat(0).height ≥ 2160` 恒 false、`topTierGateFail` 的 `i == 0` 也不是顶档。) 修法:新增升档缓冲地板 `climbBufferFloorUs = min(30s, 试探线)`,**豁免只给真起播首爬**(实例创建 30s 内且目标 ≤1080p)/试探,其余 `bufS` 不达标就不升(填够即放行,非永久封锁);`bufS=-1` 按不达标处理(证明不了缓冲够就不爬)。**同时立规**:以后改升档/档位逻辑先把判据链理一遍查冲突(docs §39 判据表)。 | 实施中(待云编译) |
| P11-194 | **顶档 ×1.1 sustained 闸复活(修 §39.3-(3) 那条从未开枪的死判据)** —— 起因:P11-192 + P11-193 都已生效的 dev.r2127 真机(`logs_live_20261003_214158.log`,`XjqafXGN3ck`)**仍有一次整场重载**:21:39:26 `trial upshift (buffer-full probe) → itag401(2160p) declared=9127940 est=8844K **sus=6679K**` —— 持续供给 6.7M 明显低于该档要的 9.1M,而「×1.1 顶档闸与起播 stall 冷却**不试探**」本是设计明写的 4K 死亡行军防线 ⇒ 进了 4K → 单笔 `46371131B 22888ms` / `25583811B 26383ms` 把缓冲从 41s 抽到 6.6s → 降档换轨丢缓冲 → 9s 空窗 → 8s 看门狗整场重载。闸没开枪的原因:`isTopTier = getFormat(0).height >= 2160`(实测第 0 档是会话 primary=135/480p、136/720p ⇒ 恒 false)+ `topTierGateFail` 里 `i == 0`(同样指 primary,不是顶档候选),两处都建立在「组索引 0 = 最高码率档」的错误假设上。**修**:`isTopTier` 改判「组内存在 ≥2160 的档」、`topTierGateFail` 改判「**该候选**是顶档候选」,并补一次性取证日志 `top-tier gate refused (P11-194)`(这道闸此前无日志,修了也无从验收)。**复活的两条防线**:×1.1 顶档闸(gated + 试探两路都挡)、起播 stall 后 180s 禁爬顶档(P11-173/178,同一 isTopTier 的另一消费者)。**副作用**:VP9 4K(21.1M)要求 sustained ≥23.2M、AV01 4K(9.1M)≥10.0M ⇒ 自动 4K 明显更难上(实测支持这个保守);手动选 4K 不受影响。 | 实施中(待云编译) |
| P11-195 | **换组判据②加「天花板守卫」(修「一直 1080p」)** —— 现象(`logs_live_20261005_104903.log`,dev.r2129):10:23:05 起**连续 23 分钟**画面停在 1920x1080,同段 `bufS` 中位 29s/最高 53s、`bw` 27~43M(缓冲与带宽都充足),手动选 1440p 立刻正常。根因是 P11-192 判据②(`family starved x2 -> cheaper same-height tier`)在 **480p** 上触发(两族仅差 ~2%),而 **AVC 是唯一没有 1440p/2160p 的族** ⇒ 换过去后「同族优先」比较器把 1440p 的 VP9/AV01 候选全压掉 ⇒ **画面上限被砍到 1080p**。§39.2 写的「不做换到天花板更低的族」只实现在判据①(`pickFamilyAnyHeight`),判据② 漏了。**修**:判据② 加天花板守卫(目标族天花板 < 当前族天花板 ⇒ 不换),补一次性取证日志 `codec group switch held (ceiling guard, P11-195)`,换组成功日志带上 `(ceiling Xp → Yp)`。**残留观察(未做)**:判据② 只要求「更省」不要求「明显更省」,480p 差 2% 也会白换一次解码器(不再砍上限);要收紧可加比例门槛(如 ≤0.85×)。 | 实施中(待云编译) |
| P11-196 | **动态翻页的 YouTube 合成(两端)+ YouTube 搜索续页触发/判据** —— 用户报「动态二次加载(翻到底自动加载下一页)只有 B 站视频,没有合成 YouTube 动态」+「YouTube 搜索视频到底不会自动加载(移到/滚到最后一行后没有任何新结果)」,两端都有。①**动态**:TV `loadDynamicNextPage` 只 `appendUnique(page.videos)`(P11-186 commit 自记的已知差异);两端 YouTube 侧都只有**首屏那一次快照**(§4.10.1 订阅流不翻页,每频道 15~30 条)⇒ 边界后移能放出来的更旧 YouTube 项要么已在首屏、要么被插到列表中部,用户翻到的那一屏看不到。修=首屏与翻页统一改走 `youtubeHomeFeedPage(previousContinuation)`(**唯一回传每频道续页 token 的 API**),状态留存 `youtubeVideos` + `youtubeContinuation`;翻页时与 B 站页并行拉 YouTube 更早一页再整体重合并,两侧都到底才算 `endReached`(TV 首屏 + AppShell 动态预热同步改)。②**搜索**:真机同款身份实打 InnerTube(`clientVersion=2.20261002.01.00` + 真 visitorData)证明取数层没问题(首屏 13~34 条都带 continuation、续页 12~13 条零重叠且带新 token、频道搜索同样有 token)⇒ 问题在 UI 触发/判据:移动端搜索近底触发是布尔 `distinctUntilChanged()`(§4.10.3 记录过、移动端频道页已改成 `(last,total)` 对的坑),TV 频道结果列表同样;另两端都把 YouTube 续页的「一次零新增」直接判成永久到底。修=近底触发改发 `(last,total)` 对(移动端再把 source/searchType 进 key),续页判据改「token 为 null 才一定到底;零新增但 token 换了新值不判死(token 原样返回才算死循环)」。③两端搜索路径补 `YtSearch` 诊断日志(continuation/items/nextToken,此前搜索取数零日志)。**已知取舍**:动态页不再用 `youtubeSubscriptionsFeed` 的 RSS 门控(`cachedLatestByChannel`)——门控跳过 InnerTube 就拿不到续页 token,缓存快照保留作失败兜底 | 实施中(待云编译+真机) |
| P11-197 | **「2160 卡顿不降档」复盘(P11-197):判据链复核后结论=不是 ABR 判据的锅,是请求节奏;本轮只补证据** —— 用户报「为什么在 2160 起播、多次卡顿不降档」(`logs_live_20261005_193932.log`,dev.r2135,BRAVIA 4K,`xqSyhtQIsKQ`)。①**事实纠正**:6 个 SABR 会话全 720p 起播,「2160 起播」实为冷启动梯子 43 秒爬到 itag401(2160p AV01 23.1M);唯一开播即非 720p 的通路是**手动选档**(只建选中 itag 单轨 `videoTracks=1/all=24`),那时 ABR 只有一档、物理上无法降档,是刻意设计。②**判据链逐条复核**(§39.1/§39.3 表):P11-193 缓冲地板正常拦过一次、P11-194 顶档闸成立但证据被"停顿"抬高、P11-168/177 带宽闸连开四枪压住水位急救(est 51~60M、meas 28.2~31.9M,而 2160p 要 26.6M/23.1M)、看门狗在缓冲 0 处开枪整场重载、stall 冷却 90s 到期即被爬回。③**病灶定位**:带宽与供给都在(单笔 61.4MB/6.6s、73.5MB/7.9s = 74Mbps,降档换轨还要再花一次往返,救不了),缺的是**读前量** —— 上一笔响应 19:07:06 交付完(61MB≈21s 4K 媒体)→ 下一笔请求 19:07:23/27 才发(前方缓冲只剩 4.6s)→ 往返 7.9s,数据到手比 8s 看门狗晚 0.9 秒。④**顺带查实三条待办**:meas 口径是"平均段字节÷名义段长"=已交付媒体码率(日志恒 ≈ 声明×1.2,measCoversTier 近乎恒真);顶档 sustained 闸的"需求空闲扣减"前提被请求节奏缺陷破坏(那 17s 空档被当成需求空闲 ⇒ sus 仍 33M ⇒ 放行第二次爬 4K);stall 冷却从 stall 时刻起算(重载 24s+爬梯 81s≈105s>90s)。⑤**本轮改动=纯诊断**:请求行补 `sincePrevRespMs`+`bufAheadMs`(读前量的直接证据)。候选修法(读前量阈值/顶档地板按码率比放大/冷却从重启起算)与否证线写在 §39.8.5,按规矩**先写口径再改代码** | 实施中(待云编译+真机取证) |
| P11-198 | **SABR 读前量:按实测往返抬高续拉门槛(方案 A,P11-197 的修复轮)** | 实施中(待云编译+真机) | **背景**:P11-197 的诊断字段实锤「续拉门槛 = media3 内置 10s,而 SABR 单笔往返 7.5~12s」⇒ 请求发出时缓冲已所剩无几,往返一抖即归零 stall → 整场重载(§39.9)。**修法(用户拍板方案 A)**:①[SabrAbrMemory](app/src/main/java/com/kirin/mt/core/youtube/sabr/media/SabrAbrMemory.kt) 记最近一次 SABR 往返耗时(`noteSabrResponseMs`),`readAheadMinBufferUs()` = `max(10s, 往返×1.5+3s)`、封顶 25s、样本保鲜 15min、无 SABR 活动返回 0(= 完全退回 media3 原生);②新增 [SabrReadAheadLoadControl](app/src/main/java/com/kirin/mt/core/player/SabrReadAheadLoadControl.kt) 包装 `DefaultLoadControl`,**只**拦 `shouldContinueLoading`(`buffered < 门槛 ⇒ 继续取段`),起播门槛/分配器/停止取段全委托 —— **不碰任何 ABR 档位判据**;③`createTvPlaybackLoadControl` 加 `readAheadMinBufferUs` provider 参数,TV/移动端播放器传 `{ SabrAbrMemory.readAheadMinBufferUs() }`(core.player 不反向依赖 sabr 包,故 provider 注入;离线播放器不传 = 原生行为);④`SabrMediaFetcher` 在 REAL 与 异常/超时两处喂样本(超时按最坏情况≈调用上限记)。**验收**(真机):日志出现 `YtSabrReadAhead: read-ahead threshold = Ns (last SABR round trip Mms …)`;此后请求行 `bufAheadMs` ≥ 门槛(不再恒为 9992/9994 一类"恰好 10s");4K 档不再「发请求时缓冲 <10s → 往返超时 → 归零 stall → 整场重载」。**否证**:①门槛抬到 25s 仍 stall ⇒ 往返不是唯一缺口,回交付/交接侧;②4K 多驻留 40~80MB 若引发 GC 卡顿(alpha.11 前科)⇒ 降上限或与 maxBuffer 联动。**文档**:docs/youtube-sabr-abr-upshift-notes.md §39.9.1 |
| P11-200 | **ABR 档位基准改用「实测交付码率」:修「一直 480p」(声明码率是 VBR 峰值)** | 实施中(待云编译+真机) | **现象**(用户报「一直 480」,`logs_live_20261005_213214.log`,dev.r2137,BRAVIA AE2,`6Tx9e1D-5Oc` 20min):8 个会话渲染分辨率绝大多数时间停在 854x480,`video size: 1280x720` 全场只出现两次各数秒。**病根(§39.10/§39.11)**:`f.bitrate`(declared)在 `stream.itagItem == null` 时**回落 VBR 峰值**(`newPipeVideoRaw` 的 P11-153 警告),该视频 **19 个 itag 全部命中回落** ⇒ 整条梯子的「实需」都是峰值:720p VP9(302)声明 **8243818**,而 app 自算的实测交付码率只有 **2677~2772K**(逐段字节复算 1.84MB/5.33s 段 = 2.76Mbps)。两条同源后果:①降档/trial-fail 判据 `required=8243818 > est`(3.2~4.9M)⇒ 720p 永远"买不起";②P11-168/177 suppress 闸要求 `meas ≥ declared` ⇒ 峰值声明下**结构性恒 false**,闸形同虚设(33s 缓冲照降)。**前证**:21:31:17 试升 720p 后 18 秒内 `bufS` 33.6s→49.2s **单调上升**,21:31:35 满着缓冲仍被 `downgrade 720p → 480p: est=3227K meas=2729K reason=trial-fail` 撤回 —— meas < est,链路明明给得起。**修法(§39.11.4)**:新增 `tierNeedBps(f)` = `min(declared, meas)`(只降权不抬权、不叠余量、`meas ≤ 0` 退回 declared = 旧行为;走既有 `getMeasuredBitrateBps` 通道),替换三处基准:①主候选循环 `required`;②suppress 闸 `curBitrateForGate`;③顶档 ×1.1 sustained 闸。所有闸的**系数/豁免/冷却时长一律不动**。刻意**不改**:升档重锚锚点(已有 `cap×1.2` 夹取)、冷却「提前解除」判据(那是「要不要给刚判失败的档翻案」,宁严勿松,§39.11.3-6)。新增每 itag 一次性日志 `tier need calibrated (P11-200)`。**验收**(真机):①日志见 `tier need calibrated (P11-200)`:`itag302(720p) declared=8243818 meas≈2.7M → need≈2.7M(声明虚高 3.0×)`;②不再出现「meas < est 却判买不起」的 `downgrade 720p → 480p`/`reason=trial-fail`;③低水位 suppress 闸开始生效(`buffer-critical downgrade **suppressed** … meas=…K`,bufS 30s+)。**否证**:①出现「升 720p 立刻饥饿降档」循环 ⇒ meas 低估真实需求 ⇒ 退回 `min(declared, meas×1.25)` 或按视频维度取 P90;②VP9 4K 顶档闸校准后批进 4K 又饿死 ⇒ 顶档闸单独退回 declared 基准。**文档**:docs/youtube-sabr-abr-upshift-notes.md §39.10(判读)+ §39.11(判据链复核与改动清单) |
| P11-201 | **YouTube 频道页补画质角标(4K/8K):改从 TVHTML5 客户端补拉一路 + 沿 TV 上传列表翻页** | 实施中(第二轮,待云编译+真机;首轮 37405552585 绿) | **需求**(用户报「youtube 频道里不显示角标 比如 4k」,追问确认为「现在没有 4K 角标,要显示出来」,TV 频道页 + 移动端频道页都要)。**取数层实测(2026-10-06,PC 直连 guest,`hl=en&gl=US`)**:①项目现用 `WEB` 客户端 `/browse` 频道 videos tab(lockupViewModel)**零画质角标** —— `metadataRows[].badges[].badgeViewModel.badgeText` 只有 Members only/Premium/Fundraiser/Free with ads/CC(抽查 MKBHD/LinusTechTips/Mrwhosetheboss/UnboxTherapy/T-Series/PewDiePie 六频道,popular tab 同样零 4K);②youtube.com 自己的 `@mkbhd/videos` 网页 ytInitialData 同样零 4K ⇒ **不是解析漏字段,是数据源没有**;③**`TVHTML5` `/browse` 同一频道返回 326 个 `tileRenderer`(152 唯一 videoId),其中 120 个带 `4K`**(对齐 YouTube TV app 频道页角标);④4K 角标的另一处来源是 `/search` 的 `videoRenderer.badges[].metadataBadgeRenderer.label` —— 这正是 BiliMT 搜索页一直有 4K 胶囊、频道页没有的原因。**修法**:①`YoutubeParsers.parseChannelTileQualityBadges` 解析 `tileRenderer.contentId` + `metadata.tileMetadataRenderer.lines[].lineRenderer.items[].lineItemRenderer.badge.metadataBadgeRenderer.label`,只收画质类(`^\d+K$|HD|HDR`);②`YoutubeRepository.getChannelVideos` 在「视频 tab(最新/最热两种 params)+ 首屏」时**并行**多发一路 `Client.TVHTML5` `/browse`(OkHttp 直连、无需 PO token),按 videoId 并回 WEB 列表,`badge` 只补空位(会员/直播角标优先,不被 4K 顶掉);续页/Shorts/直播/播放列表不发;失败 `feedCatching` 静默降级,列表照常;③纯数据层改动,两端 UI 零改动。**为什么不能直接换客户端**:TV 响应无 continuation、无视排序 params、不返回 tab 列表,结构与 lockupViewModel 完全两套 ⇒ 只能补充,不能替换主列表。**代价**:每次进频道页首屏 +1 请求(并行,不串行等待);覆盖实测 25/30。**验收**(真机):日志 `YoutubeChannel: getChannelVideos qualityBadges channelId=… tiled=N matched=M` 且 M>0;两端频道页卡片右上角出现「4K」胶囊。**否证**:①`tiled=0` ⇒ TVHTML5 `/browse` 真机被拦(probe 是 PC 直连)⇒ 改走 WebView 或放弃;②`matched` 远小于 M ⇒ TV 多 shelf 覆盖与「最新」列表错位太多 ⇒ 按 shelf 定位「最新」那一条。**文档**:docs/youtube-api-notes.md §4.16 | **第二轮(真机反馈「只有最新的一部分有角标,更早的还没有」)**:TV 频道页首屏的「Videos」shelf 只给最新 24 条,只拉一页必然越往后越少;复查发现 **TV shelf 能翻页**,token 在 `shelfRenderer.content.horizontalListRenderer.continuations[].nextContinuationData.continuation`(旧格式,不是 `continuationCommand`——首轮按后者找漏了)。实测每翻一页 24 条全新、全带 4K。改法:`parseChannelTilePage` 输出 shelves(顺序 id + token + 目标 browseId),`tvQualityBadges` 按 `served`/`walked` 按需翻页(单次 ≤4 页,没推进即收手),shelf 挑「目标 UC… + 与 WEB 页 id 重叠最大」并认第一次的目标;缓存 TTL 10min/最多 4 频道/Semaphore(1);基页仍与 WEB 并行。成本:首屏 +2 请求(覆盖 48),每多滚一页 ≈ +1。**验收**:`matched=M page=P` 的 M 随 P 涨,滚动到更早的视频也有 4K 胶囊。 |
| P11-365 | **YouTube 账号登录（WebView 登录 + cookie/SAPISIDHASH 注入）+ WebDAV 备份还原新增 YouTube 账号** | 已实施(云编译绿 run 50464882430;真机 dev.r2434 已见登录 cookie 检测) | **背景**:2026-12-19 上午 YouTube 对匿名客户端临时统一返回 LOGIN_REQUIRED(TK/RAK 强制 IPv4 实测 VISIONOS/WEB/ANDROID/NewPipe 全挂,13:28 自动恢复,已记入 docs/youtube-anonymous-client-probe.md §10)。**改动**:①新增 core/youtube/YoutubeAccount.kt:YoutubeAuth(解析 cookie、SAPISIDHASH/1P/3P 授权头、DATASYNC_ID userSessionId)、YoutubeAccountStore(DataStore 持久化 cookie+poToken)、clearYoutubeAccount(清登录态+WebView cookie);②新增 Settings/YoutubeLoginActivity:WebView 移动 UA 打开 youtube.com/signin,轮询 LOGIN_INFO+SAPISID 判登录,载入 watch 页截 googlevideo 的 pot 参数存 poToken;③InnerTubeClient 已登录时 postJson/postVisionOsPlayerReload 带账号 Cookie+X-Goog-Visitor-Id(取 cookie VISITOR_INFO1_LIVE)+Authorization/X-Origin,body context visitorData 同步;④TV YouTube 设置面板 + 移动 YouTube 设置分组新增账号登录开关(登出清 WebView cookie);⑤WebDavBackupService 新增 WebDavBackupItem.YoutubeAccount → bilitv/youtube_session.json,还原写回 store 并同步 WebView cookie;TV/移动选择弹窗加入「YouTube 账号」且默认不勾选(与 B站账号同敏感级);⑥6 个 locale 新增文案。**待验证**:真机 WebView 登录能否过 Google 校验、登录态 /player 是否恢复 adaptive、备份→另一设备还原后播放。 |
| P11-366 | **YouTube WebView 登录提示密码错误:登录页 UA 改为 PipePipe 同款 + 登录流程日志** | 已实施(云编译绿 run 50464882430;真机 dev.r2434 登录页与登录成功日志已出) | **反馈**:新开小号在内置浏览器输入正确密码仍提示密码错误(P11-365 用 YoutubeConstants.MobileUserAgent=Pixel7/Chrome126,与 BotGuard 模拟 UA 相同,可能被 Google 登录风控判定为机器人/异常客户端)。**改动**:YoutubeLoginActivity 登录 WebView UA 改为 PipePipe 同款 Android 10 Mobile Chrome/91;开启 javaScriptCanOpenWindowsAutomatically;新增 BiliMT:YoutubeLogin 日志(onPageStarted/onPageFinished 仅记录 scheme+host+path 不记 query、mainFrameError、登录 cookie 命中),便于下次真机日志判读是否被 Google 判为 WebView/机器人；修编译：Activity 的 tag 字段改名 logTag（WebView.apply 内被 WebView.tag: Any! 遮蔽，Log.i 参数类型不匹配）。 |
| P11-367 | **真机复核 YouTube WebView 登录成功 + 播放恢复** | 已确认(dev.r2434 日志) | **日志1** logs_live_20261219_164011.log(dev.r2434):16:30 首次打开仍到 accounts.google.com 登录页；16:38 重试经 gds.google.com landing/homeaddress → m.youtube.com → accounts.google.co.jp/accounts/SetSID；16:39:54 BiliMT:YoutubeLogin: login cookie detected; loading watch page for pot；16:39:58 m.youtube.com pageFinished loggedIn=true。**日志2** logs_live_20261219_164158.log:进程重启后 16:41:21 VISIONOS direct /player(poTokenArg=null) → resolve ok 480p itag=135，16:41:26 BUFFERING→16:41:32 READY(854x480 vp9)；16:41:40 短暂 BUFFERING→16:41:46 READY；无 LOGIN_REQUIRED/崩溃。 |
| P11-368 | **修 YouTube 登录态可能未落盘：检测到 cookie 立即保存 + 返回/onDestroy 兜底 + 账号请求日志** | 已实施(云编译绿 run 50467935609;真机 dev.r2440 登录态保持 account=logged) | **判读**(logs_live_20261219_164011/164158.log,dev.r2434):16:39:54 WebView 检测到登录 cookie，16:40:04 已回到 MainActivity(约 10s,未到 20s 截 pot 超时)，旧逻辑只在截到 pot 或超时才 finishAndSave；若返回时 Activity 销毁则 cookie 未写入 DataStore，进程重启后(16:41 PID 9585)登录态不保留。**改动**:①检测到登录 cookie 立即 persistCookiesNow(先存 cookie,poToken 可空),后续截到 pot 再覆盖;②返回键在已登录时走 finishAndSave(保存并结束),不再丢弃;③onDestroy 兜底异步保存;④watch 页改 dQw4w9WgXcQ、超时 20s→12s;⑤InnerTubeClient postJson 日志加 account=logged/anon 便于验证登录态是否生效(仍不打印 cookie);修编译:persistCookiesNow 前加 cookies!=null 智能转换、finishAndSave 用 savedCookies 非空局部变量。 |
| P11-369 | **登录态 VISIONOS GAPIS /player HTTP 400:去掉 GAPIS 的 X-Origin 头** | 已实施(云编译绿 run 50469152295;真机 dev.r2440 VISIONOS direct 成功) | **日志**(logs_live_20261219_170746.log,dev.r2437):登录保持正常:17:06:31 account cookie saved len=2010 / 17:06:43 account saved len=2298(poToken=false);17:07:04 与 17:07:09 postJson /player client=VISION_OS account=logged,但 www.googleapis.com/youtubei/v1/player 返回 HTTP 400(186ms),随后回落 NewPipe SABR/DASH 成功出 480p。**定位**:TK 节点匿名实测 www.googleapis.com GAPIS /player 加 X-Origin 返回 400(auth1/auth3 均 200,xorigin 400,305B;auth3+xorigin 400);GAPIS 不认 X-Origin。**改动**:InnerTubeClient postJson 仅在 !useGapis(base=www.youtube.com)时加 X-Origin;Authorization 仍带;postVisionOsPlayerReload(GAPIS)同步去掉 X-Origin。 |
| P11-370 | **登录态 VISIONOS 仍失败第二因:登录 cookie 的 VISITOR_INFO1_LIVE 是 11 位短 ID(非长 visitorData proto)** | 已实施(云编译绿 run 50470140468;真机 dev.r2440 account=logged resolve ok 360p) | **证据**(WebDAV youtube_session.json 实测,23 条 cookie,poToken_len=0):cookie 的 VISITOR_INFO1_LIVE 值仅 11 字符;TK 匿名实测 GAPIS VISIONOS:长 visitorData(leng>40,Cg开头) 两端一致 200/74728B OK;短 visitorData 放 body+header 200 但仅 747B(无流/错误);短 body+长 header 200/74586B OK。**根因**:YoutubeAccount.visitorData 直接取 cookie V1L 短值,登录态 postJson 把短串塞进 context.client.visitorData + X-Goog-Visitor-Id,YouTube 返回错误包。**改动**:YoutubeAccount.visitorData 仅接受 length>=40 且 Cg 开头的长 proto;否则 InnerTubeClient 回退 sw.js_data 真实 currentVisitorData;新增 YoutubeAuth.withVisitorCookie 把账号 cookie 的 VISITOR_INFO1_LIVE 替换为当前长 visitorData(配对会话);postVisionOsPlayerReload 同步。 |
| P11-371 | **debug 更新显示有安装包/下载不成功:固定 debug asset 被新 CI 覆盖竞态** | 已实施(云编译绿 run 50474602243;更新下载待真机验证) | **现象**(用户反馈+最新日志 logs_live_20261219_180427.log dev.r2438):检查到 debug release dev.r2439(1002439) 可用,但下载 r2438 途中 r2439 编译完成覆盖固定 asset;且日志无 BiliMT:Update 下载日志、清缓存只清 cacheDir(cacheDir 有旧 updates(d)),filesDir/updates 未清,UI 状态未重置,可能旧包/半包被当已下载。**改动**:①workflow debug release 增版本化 asset BiliMT-<versionName>.apk(保留最近3个+固定 BiliMT-debug.apk 兼容手动下载),上传顺序:版本化→固定→最后改 notes,避免 notes 指向新版本而 asset 未替换窗口;②UpdateRepository.checkDebugLatest 优先选含 versionName 的版本化 asset;③UpdateManager 增加 refresh/downloadedFile 状态日志、downloadedFile 尺寸不符时回落 Available、resetAfterCacheClear;④AppCacheManager 清缓存同时清 filesDir/updates 并计入缓存大小,TV/移动清缓存后重置更新状态;⑤UpdateDownloader 缓存命中打日志。 |
| P11-372 | **已登录时播放自动优先 VISIONOS 直链(修手机默认 NewPipe 优先跳过登录态)** | 实施中(待云编译/真机) | **日志**(logs_live_20261219_212918.log,4.0.1-alpha.4 手机):21:23/21:29 两次点播仅见 YoutubeDetail 的 VISIONOS /player(account=logged)失败(videoDetails=false),播放 resolver 没有任何 VISIONOS direct diag/unplayable 日志,直接落 NewPipe 匿名并报 LOGIN_REQUIRED——因手机 youtubeDeliveryPriority 为默认 Sabr(NewPipe优先),directArm=null,登录态只注入 InnerTubeClient 但默认主链根本不用 VISIONOS。**改动**:YoutubePlaybackResolver 构造注入 YoutubeAccountStore;resolve 时 account.isLoggedIn 即强制 directArm=VISIONOS/GAPIS 最优先(打印 prefer VISIONOS direct first),失败再落用户所选优先级现有链;匿名行为不变。**另查**:158 passwall YB 规则→s573DVz1「RK节点」socks 1083,其实际 xray 出站为 9m7djPht bag stable→cz.bagst.mortshome.com:443(vmess+xhttp+TLS,CF 前置),并非 RAK 直连;158 SSH 本机出口 64.110.116.58(Oracle Osaka)对匿名/账号 cookie 均 LOGIN_REQUIRED。 |
| P11-383 | **YouTube 账号开关关闭保留凭据：重新打开直接恢复，仅凭据失效才丢弃** | 已实施(云编译绿 run 51373693130;真机待验证) | **反馈**:登录后关闭「YouTube 账号登录」开关再打开又提示要登录（旧实现关闭即调用 `clearYoutubeAccount` 清空 cookie + WebView cookie）。**改动**:①`YoutubeAccount` 增 `enabled`（DataStore key `youtube_account_enabled`，默认 true 兼容旧数据）与 `hasCredentials`（cookie 结构有效）；`isLoggedIn = enabled && hasCredentials`，全部使用方自动按启用状态生效；②`YoutubeAccountStore.save()` 保存凭据同时置 enabled=true；新增 `setEnabled` 只改开关、`restoreOrInvalidate()` 打开开关时有有效凭据即恢复启用否则判失效入登录、`discardIfInvalid()` 仅 cookie 存在且不再满足登录态结构时清理；③TV（AppShell）与移动端（SettingsActivity）开关关闭改调 `setEnabled(false)`，打开先 `restoreOrInvalidate()`，需登录才启动 `YoutubeLoginActivity`；④应用启动后台 `sanitizeYoutubeAccountOnStartup()` 只清理失效凭据；移除不再使用的 `clearYoutubeAccount`。 |
| P11-382 | **Pipe 路径完全复刻 PipePipe 原版：常驻 WebView + Local DOM PO token minter + 预热/缓存 WebView ejs decoder + MWEB /player 原版请求** | 已实施(云编译绿 run 50594717374;真机 dev.r2462 验证通过:起播 15s/status=1) | **背景**(见 docs/youtube-web-sabr.md §5.11.37): Pipe 档旧实现(arm B = watch 页 harvest + mobile minter + 每次现解析 solver)起播 40s~1min 且中途退出会把取消当失败 `markWebSabrFailed`。**改动**:新增 core/youtube/pipe/(SharedWebViewRuntime/LocalDomPoTokenProvider/WebViewJavaScriptDecoder/PipeYoutubePlayer),移植 PipePipe v5.7.0:①启动预热常驻无头 WebView(本地文档+JS 桥,blockNetworkLoads),Local DOM minter 拉首页 ytcfg/ytAtN 建持久 BotGuard 会话,点播直接 mint content-bound token(无 watch 页 harvest/广告桩等待);②WebView decoder 用 ejs ES5 资产 + player.js 磁盘缓存 24h + prewarm,批量解 sig/n;③MWEB /player 按 PipePipe 同款 body(context/clientName=MWEB+visitorData/serviceIntegrityDimensions.poToken/cpn/signatureTimestamp)+headers(X-YouTube-Client-Name=2、clientVersion、Cookie+Authorization SAPISIDHASH+X-Origin+DNT),响应校验 playability=OK/videoDetails.videoId 后解 serverAbrStreamingUrl 的 n;④建 SabrSession(MWEB clientInfo en-US/US、poToken 字节、cpn 同源、无 cookie/visitor 头),refreshPoToken 走 LocalDom 按代次 invalidate+重铸;⑤resolve 在 pipeFirst 提前分支(不再跑 botGuard/mobile minter/solver/harvest),取消原样重抛不判死;WEB-SABR 兜底不再接管 Pipe 档;下载复用同一 Pipe 解析;⑥账号登录/退出/还原时 invalidate PO minter。 |
