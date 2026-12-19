# BiliMT 版本发布说明

## 目录

- [v4.0.1](#v401)
- [v4.0.1-alpha.6](#v401-alpha6)
- [v4.0.1-alpha.5](#v401-alpha5)
- [v4.0.1-alpha.4](#v401-alpha4)
- [v4.0.1-alpha.3](#v401-alpha3)
- [v4.0.1-alpha.2](#v401-alpha2)
- [v4.0.1-alpha.1](#v401-alpha1)
- [v4.0.0](#v400)
- [v4.0.0-alpha.13](#v400-alpha13)
- [v4.0.0-alpha.12](#v400-alpha12)
- [v4.0.0-alpha.11](#v400-alpha11)
- [v4.0.0-alpha.10](#v400-alpha10)
- [v4.0.0-alpha.9](#v400-alpha9)
- [v4.0.0-alpha.8](#v400-alpha8)
- [v4.0.0-alpha.7](#v400-alpha7)
- [v4.0.0-alpha.6](#v400-alpha6)
- [v4.0.0-alpha.5](#v400-alpha5)
- [v4.0.0-alpha.4](#v400-alpha4)
- [v4.0.0-alpha.3](#v400-alpha3)
- [v4.0.0-alpha.2](#v400-alpha2)
- [v4.0.0-alpha.1](#v400-alpha1)
- [v3.1.3](#v313)
- [v3.1.3-alpha.5](#v313-alpha5)
- [v3.1.3-alpha.4](#v313-alpha4)
- [v3.1.3-alpha.3](#v313-alpha3)
- [v3.1.3-alpha.2](#v313-alpha2)
- [v3.1.3-alpha.1](#v313-alpha1)
- [v3.1.2](#v312)
- [v3.1.2-alpha.1](#v312-alpha1)
- [v3.1.1](#v311)
- [v3.1.1-alpha.16](#v311-alpha16)
- [v3.1.1-alpha.15](#v311-alpha15)
- [v3.1.1-alpha.14](#v311-alpha14)
- [v3.1.1-alpha.13](#v311-alpha13)
- [v3.1.1-alpha.12](#v311-alpha12)
- [v3.1.1-alpha.11](#v311-alpha11)
- [v3.1.1-alpha.10](#v311-alpha10)
- [v3.1.1-alpha.9](#v311-alpha9)
- [v3.1.1-alpha.8](#v311-alpha8)
- [v3.1.1-alpha.7](#v311-alpha7)
- [v3.1.1-alpha.6](#v311-alpha6)
- [v3.1.1-alpha.5](#v311-alpha5)
- [v3.1.1-alpha.4](#v311-alpha4)
- [v3.1.1-alpha.3](#v311-alpha3)
- [v3.1.1-alpha.2](#v311-alpha2)
- [v3.1.1-alpha.1](#v311-alpha1)
- [v3.1.0](#v310)
- [v3.1.0-alpha.18](#v310-alpha18)
- [v3.1.0-alpha.17](#v310-alpha17)
- [v3.1.0-alpha.16](#v310-alpha16)
- [v3.1.0-alpha.15](#v310-alpha15)
- [v3.1.0-alpha.14](#v310-alpha14)
- [v3.1.0-alpha.13](#v310-alpha13)
- [v3.1.0-alpha.12](#v310-alpha12)
- [v3.1.0-alpha.11](#v310-alpha11)
- [v3.1.0-alpha.10](#v310-alpha10)
- [v3.1.0-alpha.9](#v310-alpha9)
- [v3.1.0-alpha.8](#v310-alpha8)
- [v3.1.0-alpha.7](#v310-alpha7)
- [v3.1.0-alpha.6](#v310-alpha6)
- [v3.1.0-alpha.5](#v310-alpha5)
- [v3.1.0-alpha.4](#v310-alpha4)
- [v3.1.0-alpha.3](#v310-alpha3)
- [v3.1.0-alpha.2](#v310-alpha2)
- [v3.1.0-alpha.1](#v310-alpha1)
- [v3.0.13](#v3013)
- [v3.0.12](#v3012)
- [v3.0.11](#v3011)
- [v3.0.10](#v3010)
- [v3.0.9](#v309)
- [v3.0.13-alpha.25](#v3013-alpha25)
- [v3.0.13-alpha.24](#v3013-alpha24)
- [v3.0.13-alpha.23](#v3013-alpha23)
- [v3.0.13-alpha.22](#v3013-alpha22)
- [v3.0.13-alpha.21](#v3013-alpha21)
- [v3.0.13-alpha.20](#v3013-alpha20)
- [v3.0.13-alpha.19](#v3013-alpha19)
- [v3.0.13-alpha.18](#v3013-alpha18)
- [v3.0.13-alpha.17](#v3013-alpha17)
- [v3.0.13-alpha.16](#v3013-alpha16)
- [v3.0.13-alpha.15](#v3013-alpha15)
- [v3.0.13-alpha.14](#v3013-alpha14)
- [v3.0.13-alpha.13](#v3013-alpha13)
- [v3.0.13-alpha.12](#v3013-alpha12)
- [v3.0.13-alpha.11](#v3013-alpha11)
- [v3.0.13-alpha.10](#v3013-alpha10)
- [v3.0.13-alpha.9](#v3013-alpha9)
- [v3.0.13-alpha.8](#v3013-alpha8)
- [v3.0.13-alpha.7](#v3013-alpha7)
- [v3.0.13-alpha.6](#v3013-alpha6)
- [v3.0.13-alpha.5](#v3013-alpha5)
- [v3.0.13-alpha.4](#v3013-alpha4)
- [v3.0.13-alpha.3](#v3013-alpha3)
- [v3.0.13-alpha.2](#v3013-alpha2)
- [v3.0.13-alpha.1](#v3013-alpha1)
- [v3.0.12-alpha.1](#v3012-alpha1)
- [v3.0.11-alpha.11](#v3011-alpha11)
- [v3.0.11-alpha.10](#v3011-alpha10)
- [v3.0.11-alpha.9](#v3011-alpha9)
- [v3.0.11-alpha.8](#v3011-alpha8)
- [v3.0.11-alpha.7](#v3011-alpha7)
- [v3.0.11-alpha.6](#v3011-alpha6)
- [v3.0.11-alpha.5](#v3011-alpha5)
- [v3.0.11-alpha.4](#v3011-alpha4)
- [v3.0.11-alpha.3](#v3011-alpha3)
- [v3.0.11-alpha.2](#v3011-alpha2)
- [v3.0.11-alpha.1](#v3011-alpha1)
- [v3.0.10-alpha.9](#v3010-alpha9)
- [v3.0.10-alpha.8](#v3010-alpha8)
- [v3.0.10-alpha.7](#v3010-alpha7)
- [v3.0.10-alpha.6](#v3010-alpha6)
- [v3.0.10-alpha.5](#v3010-alpha5)
- [v3.0.10-alpha.4](#v3010-alpha4)
- [v3.0.10-alpha.3](#v3010-alpha3)
- [v3.0.10-alpha.2](#v3010-alpha2)
- [v3.0.10-alpha.1](#v3010-alpha1)
- [v3.0.9-alpha.9](#v309-alpha9)
- [v3.0.9-alpha.8](#v309-alpha8)
- [v3.0.9-alpha.7](#v309-alpha7)
- [v3.0.9-alpha.6](#v309-alpha6)
- [v3.0.9-alpha.5](#v309-alpha5)
- [v3.0.9-alpha.4](#v309-alpha4)
- [v3.0.9-alpha.3](#v309-alpha3)
- [v3.0.9-alpha.2](#v309-alpha2)
- [v3.0.9-alpha.1](#v309-alpha1)
- [v3.0.8](#v308)
- [v3.0.7](#v307)
- [v3.0.8-alpha.6](#v308-alpha6)
- [v3.0.8-alpha.5](#v308-alpha5)
- [v3.0.8-alpha.4](#v308-alpha4)
- [v3.0.8-alpha.3](#v308-alpha3)
- [v3.0.8-alpha.2](#v308-alpha2)
- [v3.0.8-alpha.1](#v308-alpha1)
- [v3.0.7-alpha.16](#v307-alpha16)
- [v3.0.7-alpha.15](#v307-alpha15)
- [v3.0.7-alpha.14](#v307-alpha14)
- [v3.0.7-alpha.13](#v307-alpha13)
- [v3.0.7-alpha.12](#v307-alpha12)
- [v3.0.7-alpha.11](#v307-alpha11)
- [v3.0.7-alpha.10](#v307-alpha10)
- [v3.0.7-alpha.9](#v307-alpha9)
- [v3.0.7-alpha.8](#v307-alpha8)
- [v3.0.7-alpha.7](#v307-alpha7)
- [v3.0.7-alpha.6](#v307-alpha6)
- [v3.0.7-alpha.5](#v307-alpha5)
- [v3.0.7-alpha.4](#v307-alpha4)
- [v3.0.7-alpha.3](#v307-alpha3)
- [v3.0.7-alpha.2](#v307-alpha2)
- [v3.0.7-alpha.1](#v307-alpha1)
- [v3.0.6](#v306)
- [v3.0.6-alpha.13](#v306-alpha13)
- [v3.0.6-alpha.12](#v306-alpha12)
- [v3.0.6-alpha.11](#v306-alpha11)
- [v3.0.6-alpha.8](#v306-alpha8)
- [v3.0.6-alpha.7](#v306-alpha7)
- [v3.0.6-alpha.6](#v306-alpha6)
- [v3.0.6-alpha.5](#v306-alpha5)
- [v3.0.6-alpha.4](#v306-alpha4)
- [v3.0.6-alpha.3](#v306-alpha3)
- [v3.0.6-alpha.2](#v306-alpha2)
- [v3.0.6-alpha.1](#v306-alpha1)
- [v3.0.5](#v305)
- [v3.0.5-alpha.9](#v305-alpha9)
- [v3.0.5-alpha.8](#v305-alpha8)
- [v3.0.5-alpha.7](#v305-alpha7)
- [v3.0.5-alpha.6](#v305-alpha6)
- [v3.0.5-alpha.5](#v305-alpha5)
- [v3.0.5-alpha.4](#v305-alpha4)
- [v3.0.5-alpha.3](#v305-alpha3)
- [v3.0.5-alpha.1](#v305-alpha1)
- [v3.0.4-alpha.9](#v304-alpha9)
- [v3.0.4-alpha.8](#v304-alpha8)
- [v3.0.4-alpha.7](#v304-alpha7)
- [v3.0.4-alpha.6](#v304-alpha6)
- [v3.0.4-alpha.5](#v304-alpha5)
- [v3.0.4-alpha.2](#v304-alpha2)
- [v3.0.4-alpha.1](#v304-alpha1)
- [v3.0.3](#v303)
- [v3.0.3-alpha.3](#v303-alpha3)
- [v3.0.3-alpha.2](#v303-alpha2)
- [v3.0.3-alpha.1](#v303-alpha1)
- [v3.0.2](#v302)
- [v3.0.2-alpha.32](#v302-alpha32)
- [v3.0.2-alpha.31](#v302-alpha31)
- [v3.0.2-alpha.30](#v302-alpha30)
- [v3.0.2-alpha.29](#v302-alpha29)
- [v3.0.2-alpha.26](#v302-alpha26)
- [v3.0.2-alpha.25](#v302-alpha25)
- [v3.0.2-alpha.10](#v302-alpha10)
- [v3.0.2-alpha.9](#v302-alpha9)
- [v3.0.2-alpha.8](#v302-alpha8)
- [v3.0.2-alpha.7](#v302-alpha7)
- [v3.0.2-alpha.6](#v302-alpha6)
- [v3.0.2-alpha.5](#v302-alpha5)
- [v3.0.2-alpha.4](#v302-alpha4)
- [v3.0.2-alpha.3](#v302-alpha3)
- [v3.0.2-alpha.2](#v302-alpha2)
- [v3.0.1](#v301)
- [v3.0.1-alpha.33](#v301-alpha33)
- [v3.0.1-alpha.32](#v301-alpha32)
- [v3.0.1-alpha.31](#v301-alpha31)
- [v3.0.1-alpha.30](#v301-alpha30)
- [v3.0.1-alpha.29](#v301-alpha29)
- [v3.0.1-alpha.28](#v301-alpha28)
- [v3.0.1-alpha.27](#v301-alpha27)
- [v3.0.1-alpha.26](#v301-alpha26)
- [v3.0.1-alpha.25](#v301-alpha25)
- [v3.0.1-alpha.24](#v301-alpha24)
- [v3.0.1-alpha.23](#v301-alpha23)
- [v3.0.1-alpha.22](#v301-alpha22)
- [v3.0.1-alpha.21](#v301-alpha21)
- [v3.0.1-alpha.20](#v301-alpha20)
- [v3.0.1-alpha.19](#v301-alpha19)
- [v3.0.1-alpha.18](#v301-alpha18)
- [v3.0.1-alpha.17](#v301-alpha17)
- [v3.0.1-alpha.16](#v301-alpha16)
- [v3.0.1-alpha.15](#v301-alpha15)
- [v3.0.1-alpha.14](#v301-alpha14)
- [v3.0.1-alpha.13](#v301-alpha13)
- [v3.0.1-alpha.12](#v301-alpha12)
- [v3.0.1-alpha.11](#v301-alpha11)
- [v3.0.1-alpha.10](#v301-alpha10)
- [v3.0.1-alpha.9](#v301-alpha9)
- [v3.0.1-alpha.8](#v301-alpha8)
- [v3.0.1-alpha.7](#v301-alpha7)
- [v3.0.1-alpha.6](#v301-alpha6)
- [v3.0.1-alpha.5](#v301-alpha5)
- [v3.0.1-alpha.4](#v301-alpha4)
- [v3.0.1-alpha.3](#v301-alpha3)
- [v3.0.1-alpha.2](#v301-alpha2)
- [v3.0.1-alpha.1](#v301-alpha1)
- [v3.0.0](#v300)
- [v3.0.0-alpha.10](#v300-alpha10)
- [v3.0.0-alpha.9](#v300-alpha9)
- [v3.0.0-alpha.8](#v300-alpha8)
- [v3.0.0-alpha.7](#v300-alpha7)
- [v3.0.0-alpha.6](#v300-alpha6)
- [v3.0.0-alpha.5](#v300-alpha5)
- [v3.0.0-alpha.4](#v300-alpha4)
- [v3.0.0-alpha.3](#v300-alpha3)
- [v3.0.0-alpha.1](#v300-alpha1)
- [v2.0.10](#v2010)
- [v2.0.9](#v209)
- [v2.0.9-alpha.3](#v209-alpha3)
- [v2.0.9-alpha.2](#v209-alpha2)
- [v2.0.9-alpha.1](#v209-alpha1)
- [v2.0.8](#v208)
- [v2.0.8-alpha.13](#v208-alpha13)
- [v2.0.8-alpha.12](#v208-alpha12)
- [v2.0.8-alpha.11](#v208-alpha11)
- [v2.0.8-alpha.9](#v208-alpha9)
- [v2.0.8-alpha.7](#v208-alpha7)
- [v2.0.8-alpha.6](#v208-alpha6)
- [v2.0.7](#v207)
- [v2.0.6](#v206)
- [v2.0.5](#v205)
- [v2.0.5-alpha.8](#v205-alpha8)
- [v2.0.5-alpha.7](#v205-alpha7)
- [v2.0.5-alpha.5](#v205-alpha5)
- [v2.0.5-alpha.4](#v205-alpha4)
- [v2.0.5-alpha.3](#v205-alpha3)
- [v2.0.4](#v204)
- [v2.0.3](#v203)
- [v2.0.2](#v202)
- [v2.0.1](#v201)
- [v2.0.1-alpha.6](#v201-alpha6)
- [v2.0.1-alpha.5](#v201-alpha5)
- [v2.0.1-alpha.4](#v201-alpha4)
- [v2.0.0](#v200)
- [v2.0.0-alpha.23](#v200-alpha23)
- [v2.0.0-alpha.22](#v200-alpha22)
- [v2.0.0-alpha.21](#v200-alpha21)
- [v2.0.0-alpha.20](#v200-alpha20)
- [v2.0.0-alpha.19](#v200-alpha19)
- [v2.0.0-alpha.18](#v200-alpha18)
- [v2.0.0-alpha.16](#v200-alpha16)
- [v2.0.0-alpha.15](#v200-alpha15)
- [v2.0.0-alpha.14](#v200-alpha14)
- [v2.0.0-alpha.13](#v200-alpha13)
- [v2.0.0-alpha.12](#v200-alpha12)
- [v2.0.0-alpha.11](#v200-alpha11)
- [v2.0.0-alpha.10](#v200-alpha10)
- [v2.0.0-alpha.9](#v200-alpha9)
- [v2.0.0-alpha.8](#v200-alpha8)
- [v2.0.0-alpha.7](#v200-alpha7)
- [v2.0.0-alpha.6](#v200-alpha6)
- [v2.0.0-alpha.5](#v200-alpha5)
- [v2.0.0-alpha.4](#v200-alpha4)
- [v2.0.0-alpha.3](#v200-alpha3)
- [v2.0.0-alpha.2](#v200-alpha2)
- [v2.0.0-alpha.1](#v200-alpha1)
- [v1.1.2](#v112)
- [v1.1.1](#v111)
- [v1.1.1-alpha.8](#v111-alpha8)
- [v1.1.1-alpha.7](#v111-alpha7)
- [v1.1.1-alpha.6](#v111-alpha6)
- [v1.1.1-alpha.5](#v111-alpha5)
- [v1.1.1-alpha.4](#v111-alpha4)
- [v1.1.1-alpha.3](#v111-alpha3)
- [v1.1.1-alpha.2](#v111-alpha2)
- [v1.1.1-alpha.1](#v111-alpha1)
- [v1.1.0](#v110)
- [v1.1.0-alpha.6](#v110-alpha6)
- [v1.1.0-alpha.5](#v110-alpha5)
- [v1.1.0-alpha.2](#v110-alpha2)
- [v1.0.13](#v1013)
- [v1.0.13-alpha.17](#v1013-alpha17)
- [v1.0.13-alpha.16](#v1013-alpha16)
- [v1.0.13-alpha.15](#v1013-alpha15)
- [v1.0.13-alpha.14](#v1013-alpha14)
- [v1.0.13-alpha.13](#v1013-alpha13)
- [v1.0.13-alpha.12](#v1013-alpha12)
- [v1.0.13-alpha.11](#v1013-alpha11)
- [v1.0.13-alpha.10](#v1013-alpha10)
- [v1.0.13-alpha.9](#v1013-alpha9)
- [v1.0.13-alpha.8](#v1013-alpha8)
- [v1.0.13-alpha.7](#v1013-alpha7)
- [v1.0.13-alpha.6](#v1013-alpha6)
- [v1.0.13-alpha.5](#v1013-alpha5)
- [v1.0.13-alpha.4](#v1013-alpha4)
- [v1.0.13-alpha.3](#v1013-alpha3)
- [v1.0.13-alpha.2](#v1013-alpha2)
- [v1.0.13-alpha.1](#v1013-alpha1)
- [v1.0.12](#v1012)
- [v1.0.12-alpha.19](#v1012-alpha19)
- [v1.0.12-alpha.18](#v1012-alpha18)
- [v1.0.12-alpha.17](#v1012-alpha17)
- [v1.0.12-alpha.16](#v1012-alpha16)
- [v1.0.12-alpha.15](#v1012-alpha15)
- [v1.0.12-alpha.14](#v1012-alpha14)
- [v1.0.12-alpha.13](#v1012-alpha13)
- [v1.0.12-alpha.12](#v1012-alpha12)
- [v1.0.12-alpha.11](#v1012-alpha11)
- [v1.0.12-alpha.10](#v1012-alpha10)
- [v1.0.12-alpha.9](#v1012-alpha9)
- [v1.0.12-alpha.8](#v1012-alpha8)
- [v1.0.12-alpha.7](#v1012-alpha7)
- [v1.0.12-alpha.6](#v1012-alpha6)
- [v1.0.12-alpha.5](#v1012-alpha5)
- [v1.0.12-alpha.4](#v1012-alpha4)
- [v1.0.12-alpha.3](#v1012-alpha3)
- [v1.0.12-alpha.2](#v1012-alpha2)
- [v1.0.12-alpha.1](#v1012-alpha1)
- [v1.0.11-alpha.7](#v1011-alpha7)
- [v1.0.11-alpha.6](#v1011-alpha6)
- [v1.0.11-alpha.5](#v1011-alpha5)
- [v1.0.11-alpha.4](#v1011-alpha4)
- [v1.0.11-alpha.3](#v1011-alpha3)
- [v1.0.11-alpha.2](#v1011-alpha2)
- [v1.0.11-alpha.1](#v1011-alpha1)
- [v1.0.10](#v1010)
- [v1.0.9](#v109)
- [v1.0.8](#v108)
- [v1.0.7](#v107)
- [目录](#v录)

## v3.0.13

**稳定版:YouTube 播放链路大修 —— 「自己搭的会话」打通(新播与续播都走通),并连根修掉四类「画质掉下去就回不来」;TV 播放器 UI 全面对齐官方客户端、三源底栏统一;移动端会员角标补齐。** 本版整合 v3.0.13-alpha.1~25 全部改动。

### 变更

**YouTube 播放**

- **「自己搭的会话」真正打通**(alpha.3, 11~17, 23~24,P11-118/139/140/156/158~160,`docs/youtube-web-sabr.md` §5.9~§5.11):YouTube 的播放令牌此前一直用我们自己铸的那一枚,服务端始终当成"临时占位"处理,十几秒后就拒绝并要求换令牌。逐层取证(身份、材料、令牌形态、超时)之后定位到**令牌的来源不对** —— 改成「会话仍是我们自己的(所以服务端供给**我们要的**清晰度),只把播放令牌换成页面上自己铸的那一枚」,并补上两个"放弃得太早"的判据与一处形同虚设的超时上限。真机实测:**连续播放 13 分 24 秒、服务端校验 108 次全部通过、281 个分段、零卡顿零重载**,画质正常升到 1080p;**「继续观看」的续播**同样走通。中途走过一段「借用浏览器材料」的弯路,实测它只提供浏览器当时选中的那两档(我们要的档拿不到),该路线已整段停用。
- **SABR 续播「满缓冲黑屏死锁」根治**(alpha.1,P11-96,`docs/youtube-sabr-abr-upshift-notes.md` §31/§32):续播点落在分段中间时读取被永久锁死 —— 缓冲显示已满、解码器却不喂帧、永远到不了 READY。按官方实现补全协议后,死锁位 5.5 秒起播。
- **画质「掉下去就回不来」的四类原因**(alpha.20~22, 25,P11-151/152/153/164/167/168):①**降档冷却一刀切 180 秒且不分原因**(拖动进度、切换来源造成的降档也被当成"这个清晰度扛不住")→ 按原因定时长,供给不足 180→90 秒、拖动 / 手选只锁 20 秒,缓冲恢复即提前解除;②**「只在服务端给过的档位里选」这条约束被静默套用到所有会话** ⇒ 不去请求 1080p 就永远拿不到 1080p,**死锁在 720p**(手机端「停在 144p 不回升」同源)→ 该约束改为只对采集会话生效;③**「缓冲满就试探升档」跳到了远超实测容量的档**(自报 18.6 Mbps、实测容量约 9 Mbps),切过去喂不动 ⇒ **画面定住、声音靠缓冲继续 33 秒** → 试探升档不得超实测容量的 1.5 倍,且 1080p 及以下的单请求等待上限从 40 秒收到 18 秒;④**开关字幕 / 暂停 / 满缓冲的排空段被误判成"带宽不足"** → 分别修成「选档重建时继承当前档」「长时间需求性空闲不计入带宽估计」「带宽撑得住当前档就不开水位急救这一枪」。
- **音轨可切 + 字幕覆盖三条取流路**(alpha.4,P11-119/120):过去点选音轨毫无变化(主链的签名里根本没有这个参数),并且恒播英语配音轨;字幕整块下线后改为**懒加载**挂载 —— 每条字幕轨在 prepare 期零读取、失败即弃,字幕的任何网络问题都够不到主源。
- **播放稳定性三项**(alpha.8,P11-133/134/135):水位急救降档改为「一次冻结只降一档」;移动端补回 stall 看门狗与 SABR 请求的整调用超时;YouTube 解码器拆成自己的值域(含 VP9),梯子锚点跟随。
- **修「无效流量」**(alpha.9/10,P11-136/137):升档预取会占用服务端响应的预算,把正在播放的那一档的数据挤掉(实测白下 8MB 又整段丢弃、连续 25~33 秒拿不到画面)→ 预取在缓冲变薄时立即撤销。
- **一次约 99 秒的静默卡顿**(alpha.25,P11-162)、**慢启动不再白等 18 秒**(alpha.25,P11-166):逐行核对了 FreeTube 的实现补上三处缺失的超时(其中最长的一处是自己代发请求时没设连接 / 读取超时);「多久没有新字节」的阈值从 18 秒收到 8 秒 —— 实测这种停顿**重试只要 4 秒就能成功**。

**界面与交互**

- **TV 播放器 UI 全面对齐官方客户端 + 三源底栏统一**(alpha.6,P11-124):B站 版式重排为顶部三行(标题 / 元信息 / 动作行),三连从底栏搬到标题下方;新增**刷新**、**画面旋转**(顺 90→180→270,旋转态铺满整屏)、**播放序列**(列表播放 / 单视频循环)三个入口;画质显示改 `HD`、字幕改 `CC` 图标;YouTube 底栏对齐同一套,影视库 / IPTV / 红果 统一为 8 项。
- **移动端会员角标补齐**(alpha.5,P11-121 + alpha.25,P11-169):新增共用组件 `SourceBadge`(粉底胶囊),卡片角标从左上裸白字改为右上胶囊(首页 / 推荐 / 搜索 / 动态 / 收藏 / 历史 / 直播等所有出口一并生效);在线播放列表行的「已看完」让位到左下;自定义播放列表行与播放器「播放列表后续」行补上此前**完全没有**的角标;**频道页与 UP 空间投稿列表**的视频行也补上(此前从来没画过)。
- **TV 设置页遥控器丢焦点**(alpha.18,P11-148):在设置里上下选择时焦点框消失、方向键全部失效,列表深处的 WebDAV「备份」按不到、弹窗里也选不中任何项。根因是滚完只等一帧就抢焦点,而离屏的行根本没组合 → 改为「滚到目标进入布局后按帧重试」,预算用尽则就近把焦点交给可见行,绝不留空焦点树。
- **YouTube 设置独立分组 + 解码器 / 默认倍速拆成两份**(alpha.7/18,P11-127~131):解码器与默认倍速此前 B站 / YouTube 共用一份,改一边会互相影响;现在各自独立,并新增「YouTube 设置」专区(全移动身份、起播锁高、清晰度菜单、升档预加载);随后按真机反馈把折叠组改成**二级面板**(与首页分区、日志、关于同一套机制)。
- **频道页 / 播放列表返回丢焦 + 网格 D-pad 导航**(alpha.2,P11-98/98b/98c):返回时按记录位置恢复焦点(滚动定位 + 等待布局 + 重试);网格顶行 ↑ / 首列 ← 的边界按键不再逃逸到侧栏头像。

### 进展与已知问题

- **起播仍偏慢**:走「借页面令牌」这条路时要先在一个隐藏浏览器里打开 watch 页(约 17.7 秒),整段起播实测约 51 秒。上一版承诺的**并行化已实测回退**(3 场里只有 1 场成功,并出现协程作用域被提前取消的报错),起播提速改由「静默超时 8 秒」拿回一部分;这仍是下一轮的主要目标。
- **部分清晰度的声明码率是假的**(vp9 系回落成 VBR 峰值:144p 报 4.7 Mbps、720p60 报 18.6、2160p 报 71.6,真值约 0.1 / 2~3 / 25)。本版已止血(升档基准按实测容量夹住)并留下诊断日志,**根因(在抓取层按「内容长度 ÷ 时长」补算真实平均码率)尚未处理**。
- **1440p / 2160p**:默认这条路的清晰度天花板实测为 **1080p**(服务端该场只提供 6 个高度);更高档位的路径状态与上一版结论一致,不在本版改动范围内。
- **弱网下「带宽闸」的另一侧尚未取到证据**:目前的真机回归只覆盖「带宽充足时不该降档」;真实带宽不足时是否照旧降档,需要在低带宽场次复测。
- **本版包含两条并行会话的改动**:TV 设置页焦点修复(alpha.18)与「YouTube 设置」二级面板。

---

## v3.0.12

**稳定版:SABR 续播/起播/切轨/时间轴四连稳定性修复 + 推荐页空页面修复 + TV 播放列表下键反弹修复 + debug 构建角标。** 本版整合 v3.0.11-alpha.5~11 全部改动。

### 变更
- **SABR 续播起播黑屏根治三件套**(alpha.11,P11-95,`docs/youtube-sabr-abr-upshift-notes.md` §30):续播起播 bootstrap 首包服务端偶发 16~20.5s 慢撞 8s stall 看门狗 → auto-retry 循环黑屏 ~50s(09-13 两场日志闭环;清缓存与修好无关,换新会话首包 2s 即愈)。修:①Ready 态首帧渲染前显示「正在缓冲...」(转圈此前只绑 Loading 态,黑屏阶段界面零反馈);②起播阶段 stall 阈值 8s→25s(`StartupStallThresholdMs`,出帧后仍 8s);③起播 stall 判死立即 evict SABR 会话换新会话重试(播放中不动会话保 ~6h 复用)。
- **SABR 切轨服务端跳段重载死循环修复**(alpha.9,P11-92,笔记 §29/§29.1):ABR 升档后请求目标段服务端只回「请求段+1/+2」→ 6 连试 terminal evict → 全量重载循环;根因=请求里带旧档 bufferedRange 游标污染(服务端按跨格式游标起推)。修:media() 后 retainAll 清非当前格式(对齐 LibreTube)+ 跳段时空段顶位不再 6 连试 evict。
- **SABR「播3秒跳10s」时间轴翻倍修复**(alpha.8,P11-91,笔记 §28):P11-90 tfdt 补丁遍历 bug(补丁此前全程 no-op,offset 叠在原始绝对 tfdt 上样本时间翻倍)——遍历重写(moof→traf→tfdt 单层+insideTraf 标志)+ offset 按容器分流(webm 保持 0)+ chunk 加载取消不再整会话 evict。
- **SABR 续播位置冻结连环重载修复**(alpha.7,P11-90,笔记 §27):media3 1.10 缺失老 ChunkExtractorWrapper 首样本自校准 → tfdt 相对化 + sampleOffsetUs=段网格起点,复刻 media3<1.10 语义,续播 ~800s 四轮全冻根治。
- **推荐页空页面修复**(alpha.6,P11-89):取消处理器此前无差别 delete,屏幕自身加载被取消时把壳层预拉 Success 成果一并抹掉(推荐页空到重点击)——改只清 Loading 占位不删预加载 Success;附 WebDAV 实时日志备份上传加时间戳文件名(防固定名同名覆盖历史不可追溯)+ RecommendScreen 实例/加载诊断日志。
- **TV YouTube 播放列表详情页下键反弹修复**(alpha.10,P11-93):根级纠焦判据 anyRowFocused 单布尔被无关行入场补发的 isFocused=false 清零(框架焦点实际仍在持焦行)→ 下一按键误判丢焦拽回「播放全部」;修=行聚焦改按行号集合跟踪(无关行 false 变 no-op)。
- **debug 构建桌面图标/TV banner 加 DEBUG 角标**(alpha.10,P11-94):debug 源集资源覆盖,release 零影响;Android TV leanback 桌面显示 banner 补角标。
- **TV 桌面横幅重绘为哔哩MT**(alpha.5~6,P11-88):BV 构图正负片(白底+粉渐变电视屏内 MT 零文字)与图标成对,xhdpi 升真 640x360。

---

## v3.0.11

**稳定版:番剧播放记录并入历史 tab + TV 启动初始焦点死区修复 + SABR 历史续播黑屏根因修复 + 应用图标重绘。** 本版整合 v3.0.11-alpha.1~4 全部改动。

### 变更
- **番剧播放记录并入历史 tab**(alpha.1,P11-84):历史接口本就返回 `business=pgc` 条目但 `fromHistory` 只读 `history.bvid`(pgc 时为空)被静默丢弃——按 BV HistoryData + bilibili-API-collect 补解析(history.oid=该集 avid、history.epid=剧集 id、kid=季 id、cid=该集 cid);`VideoSummary` 新增 epId 字段;PGC playurl 走 ep_id+cid;heartbeat 放宽 avid/bvid 二选一(BV sendHeartbeat 同语义,pgc 无 bvid 用 aid);番剧历史条目自然混入历史网格,支持 PGC 续播。
- **TV 启动初始焦点死区修复**(alpha.4,P11-87):冷启动到首屏数据就绪前(Loading)或首拉失败(Failed/Empty)时,唯一抢焦点的网格首卡 effect 无从生效,TV 上无节点持焦时 D-pad 全部按键无响应——表现为「进首页焦点没默认位置、遥控器像死机」。修:RecommendScreen 初始焦点兜底(初始期 Failed→重试按钮、Loading/Empty→分区 tab 持焦,Success 后网格首卡 effect 照常接管);Down 从 tab 在 Failed 态落重试按钮;`FeedStatusScreen` 加可选 actionFocusRequester。
- **推荐预加载被登录态翻转取消修复**(alpha.4,P11-87):启动时 session 从磁盘异步加载,isLoggedIn false→true 翻转会取消预拉协程(真机日志实锤:Run1 222ms 即被杀,Run2 见屏幕已写 Loading 只能 skip,登录态下推荐预加载全程零贡献)——推荐预加载拆出 isLoggedIn key 改 `LaunchedEffect(Unit)`(推荐免登录可拉与登录态无关);动态预加载保持原 key 靠重跑补拉。另加 RecommendScreen loader 诊断日志(`BiliMT:Home`)。
- **SABR 历史续播黑屏根因修复**(alpha.2~3,P11-85 系列):历史续播位置冻结永不 READY 三案排查实锤——`buildBufferedRanges` 上报 `{start:0,dur:0}` 垃圾(visionOS MEDIA_HEADER.startMs/durationMs 恒 0),续播 playerTimeMs>0 时服务端回落判定被带偏;修:init 解出的段表时间网格回喂 fetcher,上报真实 startMs/durMs,无网格零风险回退;附 tfdt 探针(MEDIA_END 首 media 段扫 fMP4 baseMediaDecodeTime)与深度重试兜底(重试耗尽后 evict 会话+续播点前推 10s,每视频一次)。
- **TV 设置页 TVBox 行焦点跳顶修复**(alpha.2,P11-85):`SettingsItemTvbox=41` 与 Account 撞号,`settingsItemToLazyIndex` when 先命中 Account→0 致 TVBox 分支永不可达,改 Tvbox=42。
- **红果短剧内置源**(alpha.1~3,P11-83/86):网页端免签名解析(搜索 loader 纯 JSON + 播放页 SSR 内嵌 main_url 明文 MP4);后实测网页匿名端每剧仅放开前 3 集且无账号体系,搜索前端摘除红果源(后端链路保留,历史/继续观看已有红果卡片仍可播);起播 403 修复(显式红果域名 Referer/Origin,防播放拦截器注入 B站头触发字节 CDN 防盗链)。
- **应用图标重绘**(alpha.4,P11-88):哔哩MT方案E精修版——粉渐变底白电视壳+屏幕大MT(球状天线/机身投影/背景高光),mipmap 五密度全量替换+adaptive 背景改渐变 drawable。

---

## v3.0.10

**稳定版:TVBox 第三搜索源全系列 + 双端搜索/番剧 UI 官方对齐。** 本版整合 v3.0.10-alpha.1~9 全部改动:搜索新增 TVBox 源(MacCMS 采集站聚合搜索、跨站同名同年份合并多线路卡、线路=清晰度档选档即换线、选集面板、自动连播、断点续播);从内置白名单 spike 演进为完全用户配置驱动(设置填 TVBox 配置 URL,type 0/1 直链采集站过滤,JSONC 注释原生解析,官方播放页剔除,m3u8 存活预检);WebDAV 备份/还原纳入 TVBox 配置;B站搜索番剧分类与移动端三 tab+筛选面板;番剧详情/选集面板对齐官方;移动播放器横屏底栏对齐 B 站官方。

### 变更
- **TVBox 搜索源**(alpha.2~4,P11-77 系列):搜索页第三源(MacCMS 采集站 `?ac=detail&wd=` 聚合搜索,单站失败静默丢弃);同名同年份跨站合并成一张多线路卡;播放走 VOD 播放器(番剧路径),线路=站点(清晰度面板显站名,选档即换线保留进度),share/play HTML 页懒解析三级提取 m3u8(非凡 `const url=`/页内绝对/相对引用);选集面板(合成元数据,分P=线路分集)+自动连播+断点续播;裸头(空 Referer/Origin)防第三方 CDN 防盗链误拒。
- **TVBox 配置化**(alpha.9,P11-81 系列):删除内嵌 5 站白名单,源完全由用户设置里的 TVBox 配置 URL 驱动——拉取解析 `sites` 数组(kotlinx `allowComments` 原生吃 JSONC 注释),只收 type 0/1 纯 MacCMS 直链站(type 3 csp/drpy 蜘蛛与 searchable=0 静默过滤),按 api 去重;Mutex+5 分钟 TTL 缓存;TV/移动两端设置入口(镜像 IPTV 模式),保存即校验并 Toast 报可用站数;搜索空态分流引导(未配置/加载失败);官方播放页(v.qq.com/爱奇艺/优酷/芒果/B站等,JS 播放器无直链可提取)选集期剔除,死线路源头消失;m3u8 存活预检(Range 1 字节轻量探测,解析成功但 CDN 404 的死链起播前顺延下一线路,死判定缓存 5 分钟);UI 命名定版「TVBox」;manifest 开 `usesCleartextTraffic`(采集站 m3u8 常为 http 明文)。
- **WebDAV 备份/还原纳入 TVBox 配置**(alpha.5,P11-82):TVBox 配置 URL 随 WebDAV 备份/还原,镜像 IPTV 项。
- **B站搜索番剧分类**(alpha.7,P11-79):类型循环加「番剧」(`media_bangumi`),结果卡进 PGC 季详情;移动端搜索类型改官方三 tab(综合/番剧/UP主)+ 筛选面板(排序/发布时间/内容时长)。
- **番剧详情/选集面板对齐官方**(alpha.8,P11-80 系列,移动端):选集两列紧凑卡(第 N 话+标题+会员角标+当前集粉色高亮+顶部进度条)、>50 集话数分组快捷跳(50/组)、头部数据行(播放/追番/弹幕)+季 badge、更新状态显示;竖屏播放器简介 tab 选集同款两列卡。
- **移动播放器横屏底栏对齐 B 站官方**(alpha.6,P11-78):⏸⏭/弹幕胶囊(修打字无回显)/选集/倍速/画质文字按钮;空降助手自动连播不识别段修复。
- **更新下载断流修复**(alpha.1 附):callTimeout 按包大小兜底 + Range 断点续传 + 指数退避重试 5 次。
- **动态相对时间多语言解析**(alpha.1):补齐 zh-Hant 小時/分鐘/個月等全语言,修动态整页「1分钟前」+排序乱。

---

## v3.0.9

**稳定版:YouTube SABR 满缓冲试探升档体系(Auto 满缓冲结构性不升档根治) + 4K 死亡行军/跨 codec 换解码器/零帧黑屏连环修复 + 动态长按弹窗下线改直进 UP 主页 + TV 播放器控制栏加稍后再看/评论。** 本版整合 v3.0.9-alpha.1~9 全部改动。

### 变更
- **SABR 满缓冲试探升档**(alpha.4~7,`docs/youtube-sabr-abr-upshift-notes.md` §20-§24):Auto 模式「播 X 档只能测到 ~X 档量级容量」的 pacing 测量死锁根治——满缓冲(升穿 max(15s 地板, 0.8×历史最高水位)且跨线防骑线误触发)且下一档不在失败冷却时,容量/持续闸失真也放行试升一档(逐级爬不动时);试探本身治愈测量(新档 pacing 把 sus/cap 喂到真实量级);配套三修:试探准入 maxObserved≥25s(修 maxObserved 随实例归零致试探线跌落)、失败冷却迁 `SabrAbrMemory` 墙钟(修重载洗掉冷却)、试探期缓冲<15s 仍在下漏 2s 宽限后熔断立即降档(防 20s 缓冲 1-2s 穿底)。
- **ABR 失败冷却一致化**(alpha.7):降档即记 3min 冷却(不区分试探/gated/普通降档——饥饿与 est 崩塌都是不可持续证据),冷却期内该档 gated 与试探一起封锁;锁「被降出的那一档」而非全梯子,更低档升降/更高档试探/手动选档照常,期满恢复原判据。修「冷却只挡试探路径,gated 门读到试探期 pacing 虚高样本,14s/42s 后合法重批同一档,720↔1080↔1440 每 1-3 分钟来回切」。
- **缓冲读数塌方守门**(alpha.7):SABR bufferedRange 周期性 reset 触发假 buffer-critical 误降档(真机 17s 零 fetch 播放 17s,bufS 48.8→0.0 物理不可能仍触发 1080p→720p+180s 冷却钉死低档);水位衰减 > 墙钟+2s 余量判读数塌方,跳过水位降档(试探熔断同源误判一并拦),seek 后合法骤减落同一守门方向无害。
- **4K 死亡行军三层根治**(alpha.1):①顶档在位时 sustained 分母滑行余量 10s→20s(防起播 stall 冷却到期被同批 4K 期突发样本「合法通过」重准入;est 口径不动防千兆满缓冲滑行误伤);②顶档水位急救阈值 8s→20s(串行管道最坏反应线=评估盲窗 14s+staged 积压排空 8s+替换段传输 4s≈26s,8s 结构性必败;非顶档维持 8s);③getNextChunk 的 holder/selectFormat 移到 updateSelectedTrack 之后重读(对齐上游 media3,原顺序切档决策对同次 staged 段无效,白吃一循环生效延迟)。
- **升档跨 codec 换解码器防护**(alpha.2):VP9 粘性梯子(升降档不跨 codec 换解码器,防 1080p↔1440p 跨 H264/VP9 撞 codec 强制回收致帧冻结)+视频冻结看门狗(解码器重建窗口帧停滞兜底整段重载)。
- **全档零帧渲染黑屏画质熔断**(alpha.3):音频正常画面全黑的 READY 态看门狗盲区修复(条件扩展 BUFFERING‖ENDED‖(READY&&!isPlaying))、诊断三件(渲染管线/解码器状态/黑屏判定打点)+黑屏画质熔断(连续零帧自动降档重载)。
- **TV 彻底退出**(alpha.8):两次返回退出改 `finishAffinity`+`killProcess`+`exitProcess(0)`——原 `finish()` 只出 Activity,进程仍以缓存任务驻留后台(盒子任务管理器可见,协程/OkHttp 线程活着);3s 确认窗口与播放中不受影响。
- **移动端播放器竖滑手势**(alpha.8):左半屏上下滑调亮度、右半屏调音量,在线+离线两播放器接入。
- **动态长按弹窗下线,长按直进 UP 主页/频道**(alpha.9,P11-76):动态页长按视频卡片改与其他视频卡片对齐——直接进 UP 主页/B站空间/YouTube 频道。根治弹窗「方向键焦点掉出弹窗」:日志复盘(4 次会话 FocusDiag)证实弹窗内移动正常,焦点丢失发生在确认导航项时弹窗整体卸载、聚焦节点被移除、焦点无主落到侧栏头像并被 autoConfirm 抢开「我的」页;不再用抑制补丁,从根上取消弹窗。
- **TV 播放器控制栏加「稍后再看」「评论」**(alpha.9,P11-76):弹窗功能搬家——「稍后再看」= 控制栏互动按钮(与点赞/投币/收藏同排,成功 toast,非 PGC 且有 aid 时可见);「评论」= 评论页覆盖层直接叠在播放器上不退出播放(Back 回播放),B站与 YouTube 视频都支持;`player_control_comment` 补四语言文案。

## v3.0.8

**稳定版:YouTube SABR 起播 4K 死循环根治 + ABR 码率口径与滞回精修 + TV IPTV 多镜像源判活自动换源。** 本版整合 v3.0.8-alpha.1~7 全部改动:YouTube SABR 起播/续播 4K 无限重载四层连环根治(冷启动防直跳顶档+锁档 10s+stall 重载跨重载记忆+广告白名单丢在途请求);ABR 声明码率换真实平均(averageBitrate)+降档滞回死区+顶档定向冷却;TV YouTube 字幕下线根治「字幕 URL 直连黑洞拖死主源转圈」;TV IPTV 三期判活(启动廉价探活+截帧铁证回写+活源前置重排)与看门狗 READY/ENDED 盲区修复;WebDAV 备份加 IPTV 源配置。

### 变更
- **SABR 起播 4K 死循环根治**(alpha.6,P11-75 系列,四层连环):①冷启动防直跳顶档(sustained 原值不回退爆发假值+顶档 ×1.1 自动挡+升档逐级爬+证据期 15→10s+冷启动免重锚)——修起播 pos=0 一两笔爆发样本直跳 2160p→loader 停发→看门狗重载→同误判再来的 ~16s/轮死循环;②冷启动锁档 10s——修首帧松 cap 重建选组整丢样本队列窗口内连升两档饿死看门狗的续播 3 轮死循环;③stall 重载跨重载记忆(`SabrAbrMemory` 进程级,起播期 stall 后 3min 顶档冷却,打破「重载→全新状态→同样误判」);④广告白名单丢在途请求修复——选轨翻转后在途旧 chunk 响应被当广告丢弃→六连重试独占 fetcher 8.5s 饿死新轨 init,白名单并入在途段请求 itag 集合。排查四轮真机复盘见 `docs/youtube-sabr-abr-upshift-notes.md` §19-§19.3。
- **ABR 码率口径与滞回精修**(alpha.1~3):①声明码率换真实平均(`bitrate` 是 VBR 峰值虚高 ~60-75%,全链路改 `averageBitrate` 优先,NewPipe 路径自算 clen÷dur;calib 采样折算整体取消;顶档 sustained 门槛重标 ×1.1);②降档滞回 ×0.85 双阈值死区(当前档降档判据放宽 15%,修 est 巡航骑在相邻档门槛 ±10% 的临界来回切档;升档门槛保持全额,真饿照降水位急救兜底);③顶档定向冷却(水位急救从 4K 降下后 3min 不回弹,防边缘档反复切档卡顿,非顶档升降照常)。
- **TV IPTV 多镜像源判活+自动换源**(alpha.5~7,`docs/iptv-feasibility.md` 三期):启动后台廉价 m3u8 探活(App 级 store 会话复用,并发 2,首个活源即止,~50MB/千频道)+可见频道截帧多源回退(出帧=拉流解码渲染全链路铁证,判死源跳过,超时永不判死)+urls 活源前置重排(列表/侧栏/断流换源顺序同享,点开直接播活源);stall 看门狗 IPTV 分支优先换镜像源(半死源卡 8s 直接切活源,不再烧满 3 次同源重试);看门狗 READY/ENDED 盲区修复(半死源状态机舞步绕过 8s 计时:唯一段 BUFFERING 态播完→进度前进一路重置→冻结后 0.2s 内翻 READY 清零计时,「有画面不播」25s 靠手动——条件扩展 BUFFERING‖ENDED‖(READY&&!isPlaying),真 ENDED 秒切下一源);截帧并发槽预算 26s 封顶。
- **TV YouTube 字幕下线**(alpha.4,根治「视频转圈加载不出、官方可播」):字幕 URL 响应头被掐(直连黑洞,81s 超时)时字幕 child 拖死 MergingMediaSource 整链路 prepare,主源 fetch 零发送;播放链路里不再存在字幕 child,物理上够不到主源(用户决策:字幕不重要,核心是音视频稳定)。附 `SabrAwareDataSource` youtube/googlevideo 路由诊断日志。
- **TV 播放列表体验**(alpha.2~4):详情页「正在播放」标记(历史最新行粉 ▶+粉标题);进入无焦点修复(初焦验证+重试,修覆盖层环境 FocusRequester 未初始化被吞);聚焦高亮弃玻璃改纯粉实底硬渲染。
- **WebDAV 备份/还原加 IPTV 源配置**(alpha.6):源 URL/账号/密码三件套 `iptv_config.json`,还原写回,四语言文案。
- **Crashlytics toast 如实化**(alpha.5 附):`sendUnsentReports` 会话中调用是无人消费的 no-op,toast 改「下次启动后送达」。
- **语言设置描述补 6 档明示**(stable):设置页语言项描述从仅提「香港和台湾转换标题/弹幕/UP 名」改为明示 6 档语言(简体、港繁、台繁、English、Español、Português),六语言包同步更新——英/西/葡语用户此前无从得知可切换回中文或切其它语言。

---

## v3.0.7

**稳定版:YouTube 播放链路大修(SABR 升档判据/4K)+ Crashlytics 日志远程回收完整链路 + 双端 UI 官方对齐。** 本版整合 v3.0.7-alpha.1~16 全部改动:YouTube SABR 自适应三连修(升档判据改持续带宽、gap 时钟单位 bug、Auto 满缓冲不升 1440);Crashlytics 日志远程回收从接入到上报时机重构一站走完(无需 Google Play Services,AOSP 盒子可上报,手动分享恒即时);TV/移动端频道页、排序、搜索结果对齐 B站/YouTube 官方 UI;修 TV 退桌面直播后台出声与重开 APP 新实例;订阅流提速;普通卡片显示真实观看进度条。

### 变更
- **Crashlytics 日志远程回收链路**(alpha.7~11):接入 Firebase Crashlytics(无需 GMS);日志详情页「上报」按钮把日志尾部(降噪压缩后 ≤56KB 字节预算)以非致命异常上报,控制台 issue 下可查;设置新增「崩溃日志自动上报」(默认关)——开=每次启动检查送行一次送掉崩溃报告积压 + 崩溃日志注入,关=仅手动分享;采集属性恒关使 `sendUnsentReports` 恒生效,手动分享恒即时(修「开关开着要重启才送达」);上传 toast 以真实上传结果为准;R8 full mode 削掉 Crashlytics 组件装配链的 release 包修复(proguard 整包 keep)。配套开发工具:云端日志拉取文档 [docs/crashlytics-log-fetch.md](docs/crashlytics-log-fetch.md) + 脚本 [scripts/fetch_crashlytics_logs.py](scripts/fetch_crashlytics_logs.py)。
- **SABR 升档判据改持续带宽**(alpha.6/9):原判据看瞬时吞吐,升 4K 后服务端 pacing 交付变慢即被降档反复横跳;改「60s 墙钟累计交付」持续带宽,真撑得住才升;分母扣除需求驱动的停闸空闲,修满缓冲时 sustained 恒低于 1440p 声明、永远凑不出升档证据;gap 判定统一时钟源 + 升降档 3min 冷却抑制整段重载黑屏。
- **SABR ABR 升降档换实测码率地基**(alpha.12~16):升降档门槛全面改用 MEDIA_END 挂账实测消耗码率(声明码率虚高 ~2×)校准折算;水位急救降档(缓冲<8s 仍下漏直接降,修 4K 贴地滑行不降致看门狗整段重载);升档 est 重锚+取消升档冷却(急救回档秒级);calib 成熟度地板;顶档 4K 加 sustained≥声明×0.6 防边缘抖动(千兆管道不受损)。
- **双端 UI 对齐官方**(alpha.4/6):TV 搜索结果页 chip 顺序、UP 空间/YouTube 频道页排序改「≡」单按钮 + 「 ▶ 播放全部」连播;YouTube/B站频道页主页 tab 官方式纵向视频行、播放列表卡缩略图/视频数字段迁移修复、播放列表详情页与 TV 版新增(D-pad 纵向,tab 主页/Shorts/直播/播放列表)。
- **TV 生命周期修复**(alpha.5):直播/IPTV 补 ON_PAUSE/ON_RESUME 处理(修退桌面后台仍出声);MainActivity 改 `singleTask`+`alwaysRetainTaskState`(修重开 APP 出现新实例、旧实例压底仍在播)。
- **频道页 Shorts 空修复**(alpha.3):shortsLockupViewModel reel 风格专属解析(videoId 在 reelWatchEndpoint);频道 tab 统一 channelId + 服务端 params。
- **普通卡片真实观看进度条**(alpha.1/3):本地按 bvid 记忆播放位置,首页/推荐/搜索/频道/动态等卡片显示看过比例,无进度数据不显示。
- **YouTube 订阅流提速**(alpha.1):~6.8s→~2.8s(会话预热后台化 + RSS 改 UULF uploads feed)。
- **设置页清理**(alpha.2):隐藏废弃诊断开关与移动端 TV 专属惰性开关(字段保留)。

---

## v4.0.1

**稳定版：YouTube 登录线打通 + 新增「Pipe 优先」播放路径（PipePipe 成熟登录链 + yt-dlp/ejs 0.9.0 solver）+ 简介/下载接入 MWEB SABR + 下载/更新/备份修复。**
本版整合 v4.0.1-alpha.1 ~ alpha.6，逐版本条目见下方 alpha 节。

### 主线一：YouTube 登录与播放（alpha.3 ~ alpha.5）

- **WebView 账号登录（alpha.3）**：TV/移动设置新增 YouTube 账号登录开关；WebView 登录检测 `LOGIN_INFO` + `SAPISID` 后立即可持久化；WebDAV 备份/还原新增「YouTube 账号」项（`bilitv/youtube_session.json`）。
- **账号请求注入（alpha.3）**：InnerTube 请求带账号 `Cookie + Authorization(SAPISIDHASH/1P/3P) + X-Origin`；GAPIS 去 `X-Origin` 避免 400；登录态 visitorData 使用长 proto 并替换短 `VISITOR_INFO1_LIVE`（P11-369/370）。
- **登录态优先 VISIONOS 直链（alpha.4）**：已登录时不再被默认「NewPipe 优先」跳过 VISIONOS 直链；WEB / harvest 通路补账号 Cookie/Authorization（P11-372~374）。
- **新增「Pipe 优先」播放路径（alpha.5，P11-377）**：
  - 设置 → 播放优先级新增「Pipe 优先」，完全复用 PipePipe 成熟登录方案。
  - 新增 `Client.MWEB`（iPad Safari UA、`clientName=MWEB`、`X-YouTube-Client-Name: 2`、`DNT: 1`）与 MWEB SABR `ClientInfo`；登录态带 `Cookie + Authorization + X-Origin`。
  - 自有 MWEB `/player` URL + 完整格式阶梯 + harvest 页面真 token + 新 solver 解 `n` + SABR 会话，不依赖材料 URL，不触发格式墙。
  - yt-dlp/ejs solver 升级到 0.9.0（支持 `player-plasma-es6-tcl` 变体），新增 require shim 并修正 n 响应解析。
  - 真机 dev.r2447 验证：`postJson /player client=MWEB ... account=logged` → `playable=OK`；`solver: ok challenges=1 nChanged=true`；`playerState=3(READY)`，480p 起播自动升档至 1440p / 2160p，全程无 `LOGIN_REQUIRED` / 格式墙。

### 主线二：下载 / 简介 / 播放列表 / WebDAV / 更新（alpha.1 / alpha.2 / alpha.4 / alpha.6）

- **简介/下载接入 Pipe MWEB 登录链（alpha.6，P11-378）**：`getVideoDetail` 登录态优先 `Client.MWEB /player` 解析 `videoDetails/shortDescription`；`resolveForDownload` 登录态新增 Pipe MWEB SABR 分件下载（自有 `/player` URL + 页面 token + 新 solver + `SabrMediaFetcher` init+media 段落盘，离线播放器现场合并视频/音频文件）。真机 dev.r2451 验证 1080p 视频 itag137 + 音频 itag140 全部完成，分段无重复。
- **播放列表手动添加隐藏「下载」（alpha.6，P11-379）**：长按视频「加入播放列表」选择弹窗过滤 `DOWNLOAD_PLAYLIST_NAME`，不再显示也不参与确认差量；「下载」仅由下载完成自动存档。
- **YouTube 下载解析修复（alpha.1，P11-360~362）**：`resolveForDownload` 优先复用 VISIONOS 直链，失败落 NewPipe `getInfo`；App 重启后台强制刷新 TVBox 配置与 IPTV 频道列表（忽略 TTL / 进程内缓存）。
- **WebDAV 优化（alpha.2，P11-363/364）**：WebDAV 强制直连绕过系统代理；日志上传前 gzip 压缩。
- **debug 更新下载竞态修复（alpha.4，P11-371）**：debug release 增加版本化 asset `BiliMT-dev.rN.apk` + 固定 asset；`UpdateManager` 按版本名选 asset、尺寸校验与状态日志；清缓存同时清 `filesDir/updates` 并重置更新状态。

### 验证

- 云编译：alpha.6 代码 run `50513043163`（P11-378）与 `50514250414`（P11-379）通过；alpha.5 run `50509691467`（`7ed37161`）、alpha.4 run `50497928883`、alpha.3 run `50464882430` 等均通过。
- 真机：dev.r2447（Pipe 优先）验证端到端起播 2160p；dev.r2451 验证 MWEB 简介加载（`videoDetails=true descLen=291`）与 SABR 下载（视频 528 段 / 音频 295 段，无重复段）完成。

---

## v4.0.1-alpha.6

**简介/下载接入 Pipe MWEB 登录链（SABR 分段下载）+ 播放列表弹窗隐藏「下载」自动存档（P11-378 ~ P11-379）**

### 简介与下载（P11-378）

- **简介/详情**：登录态优先走 `Client.MWEB /player`（MWEB 客户端 + 账号 Cookie/Authorization/X-Origin），解析 `videoDetails/shortDescription`；受限出口不再因 VISIONOS 登录态被 bot 闸拦而简介空白。真机 dev.r2451 日志：`getVideoDetail MWEB loggedIn videoDetails=true descLen=291`。
- **下载**：登录态且 VISIONOS 直链失败后新增 `resolveDownloadFromPipeSabr`，复用 Pipe 路径的 MWEB `/player` + SABR 会话；下载引擎识别 `sabr://` 分件，使用 `SabrMediaFetcher` 顺序拉取 init + media 段写入本地文件，视频/音频两文件由离线播放器 `MergingMediaSource` 现场合并（无需 ffmpeg）。
  - 真机 dev.r2451 验证：1080p itag137 + audio itag140，视频 528 段 / 362,971,803B、音频 295 段 / 47,631,536B 全部完成；估算大小与实际误差 <1.3KB；分段无重复请求、无 retry/evict。
  - 进度上报包含下载字节/总字节/速度；SABR 会话在进程内存，下载中途进程重启需重新下载该分件。

### 播放列表（P11-379）

- 长按视频「加入播放列表」选择弹窗过滤「下载」自动存档列表，不再显示也不参与确认差量；「下载」仍由下载完成自动入列，不可手动加入/移除。

## v4.0.1-alpha.5

**新增「Pipe 优先」播放路径（PipePipe 成熟登录链）+ yt-dlp/ejs 0.9.0 solver + WEB/harvest 登录态补全（P11-372 ~ P11-377）**

### 新增「Pipe 优先」播放路径（P11-377）

- 设置 → 播放优先级新增「Pipe 优先」选项。
- 完全复用 PipePipe 成熟登录方案：
  - 新增 `Client.MWEB`：iPad Safari UA、`clientName=MWEB`、`X-YouTube-Client-Name: 2`、`X-Youtube-Client-Version`、`DNT: 1`，登录态下带 `Cookie + Authorization(SAPISIDHASH) + X-Origin`。
  - SABR `ClientInfo` 使用 MWEB（`clientName=2`）。
  - 用自有 MWEB `/player` URL + 完整格式阶梯 + harvest 页面真 token + 新 solver 解 `n` + SABR 会话，不依赖 harvest 材料 URL，不触发材料格式墙。
  - 跳过 VISIONOS 直连，避免受限出口上的 `LOGIN_REQUIRED` 空转。
- 真机 dev.r2447 日志验证成功：
  - `Pipe(MWEB) 优先 ... arm=B`
  - `harvest: load watch ... account=logged` → 捕获真 token `87B`
  - `postJson /player client=MWEB ... account=logged` → `playable=OK`
  - `solver: ok challenges=1 nChanged=true` → `n transformed`
  - `playerState=3(READY)`，480p 起播并自动升档到 1440p / 2160p，全程无 `LOGIN_REQUIRED` / 格式墙。

### yt-dlp/ejs solver 升级到 0.9.0（P11-377）

- 替换旧的 `meriyah + astring + yt.solver.core.js`，改用 yt-dlp/ejs 0.9.0 官方 release（`yt.solver.lib.min.js` + `yt.solver.core.min.js`，Unlicense），支持当前 `player-plasma-es6-tcl` 变体。
- 新增 require shim 与 driver 的 `jsc.default` 适配；Kotlin 按 `responses[0]` 解析 n 并打印 solver error（修正旧逻辑在 n 报错时误取 sig 空 result 导致 `challenges=0`）。

### WEB / harvest 登录态补全（P11-372 ~ P11-376）

- **P11-372**：已登录时播放自动优先 VISIONOS 直链，不再被默认「NewPipe 优先」跳过登录态。
- **P11-373**：WEB 通路补登录态——WebView 分支传递账号 Cookie / Authorization / `X-Origin` / `DNT` / `X-Youtube-Bootstrap-Logged-In: true`，并修正 Cookie 头逐条写入 CookieManager。
- **P11-374**：harvest WebView 播种账号 Cookie（长 visitorData 配对），受限出口下 watch 页以登录态起播并采到真 token。
- **P11-375 / P11-376**：新增 WEB 登录态臂 D（直接使用 harvest 完整材料，跳过 n-decrypt solver），对齐材料 served 格式并支持同位置材料复用；作为 Pipe 路径失败时的保留兜底/实验路径。

## v4.0.1-alpha.4

**YouTube 登录线打通（VISIONOS 登录态取流）+ debug 更新下载竞态修复（P11-368 ~ P11-371）**

### YouTube 登录态 VISIONOS 打通

- **登录 cookie 立即落盘（P11-368）**：检测到 `LOGIN_INFO` + `SAPISID` 后立刻保存到 `YoutubeAccountStore`（不再等 watch 页截 pot 或超时）；按返回键/`onDestroy` 兜底保存，避免用户截 pot 前退出导致登录态丢失。
- **GAPIS 去掉 `X-Origin`（P11-369）**：登录态 VISIONOS `/player` 打 `googleapis.com` 带 `X-Origin` 会返回 HTTP 400；现仅 `www.youtube.com` base 带 `X-Origin`，GAPIS 只带 `Authorization`。
- **登录态 visitorData 用长 proto（P11-370）**：WebView 登录 cookie 的 `VISITOR_INFO1_LIVE` 是 11 位短 ID（如 `xp6...`），不能当 visitorData proto 使用（短串会让 `/player` 返回 200 但 747B 错误包无流）；现在只接受 `Cg` 开头的长 proto，否则回退 `sw.js_data` 真实 visitorData，并把账号 cookie 的 `VISITOR_INFO1_LIVE` 替换为长 proto 以配对会话。
- **真机验证（dev.r2440，`logs_live_20261219_181731.log`）**：`postJson /player client=VISION_OS ... account=logged` → `resolve ok: 360p` → `direct playback ready: arm=VISIONOS`，640x360 vp9 正常起播；无 400/747B/`LOGIN_REQUIRED`，登录态跨升级保持。
- 匿名 VISIONOS 主链继续保留；登录态为「有登录优先登录、无登录匿名降级」。SABR / NewPipe 兜底链路暂未注入账号 cookie。

### debug 更新下载竞态修复（P11-371）

- **根因**：debug release 固定 asset `BiliMT-debug.apk` 每次 CI push 原地覆盖，下载 rN 途中 rN+1 编译完成导致 asset 被替换/大小错位；另外清缓存只清 `cacheDir`，`filesDir/updates` 旧包与更新状态未重置。
- **CI**：debug release 新增版本化 asset `BiliMT-dev.rN.apk`（保留最近 3 个）+ 保留固定 `BiliMT-debug.apk`；上传顺序改为「版本化 asset → 固定 asset → 最后改 release notes」，消除 notes 已指向新版本但 asset 尚未上传的窗口。
- **客户端**：`checkDebugLatest` 优先选文件名含 `versionName` 的版本化 asset；`UpdateManager` 补 `BiliMT:Update` 状态日志、`downloadedFile` 尺寸不符时回落 Available、清缓存后重置状态；`AppCacheManager` 清缓存同时清 `filesDir/updates` 并计入缓存大小；`UpdateDownloader` 缓存命中打日志。
- 云编译 run `50474602243` 通过；更新下载/清缓存行为待真机验证。

## v4.0.1-alpha.3

**YouTube 账号登录（WebView）+ 登录态请求注入 + WebDAV 备份还原 YouTube 账号（P11-365 ~ P11-366）**

### YouTube 账号登录（P11-365 ~ P11-366）

- **入口**：TV「YouTube 设置」二级面板与移动端「YouTube 设置」分组新增「YouTube 账号登录」开关；打开后进入内置 WebView 登录，关闭即退出登录（清本地登录态 + WebView YouTube cookie）。
- **登录流程**：移动 Chrome UA 打开 `youtube.com/signin`，轮询 CookieManager，出现 `LOGIN_INFO` + `SAPISID` 家族 cookie 判定登录成功；随后加载 watch 页，截 `googlevideo/videoplayback` 的 `pot` 参数作为 PO token。登录 UA 采用 PipePipe 同款 Android 10 Chrome/91，避免用常见 Pixel7/Chrome126 模拟 UA 被 Google 登录页判为机器人（首轮日志出现 reCAPTCHA 图片验证码打回）。
- **请求注入**：`InnerTubeClient` 在已登录时对 `/player` 等 InnerTube 请求优先使用账号身份：带账号 `Cookie`、`Authorization: SAPISIDHASH/SAPISID1PHASH/SAPISID3PHASH`（对齐 yt-dlp/PipePipe，有 `DATASYNC_ID` 时带 `_u` 后缀）、`X-Origin`，并把 `X-Goog-Visitor-Id` 与 body context 的 visitorData 同步为账号 cookie 的 `VISITOR_INFO1_LIVE`；未登录保持原匿名链路，登录态作为匿名被 `LOGIN_REQUIRED` 拦截时的兜底/优先身份。
- **日志**：新增 `BiliMT:YoutubeLogin` 页面跳转/主帧错误/登录 cookie 命中日志（只记 scheme+host+path，不记 query/cookie）。

### WebDAV 备份还原新增「YouTube 账号」

- 新增可选项 `YouTube 账号`：备份/还原 `bilitv/youtube_session.json`（登录 cookie + PO token），还原后写回 `YoutubeAccountStore` 并同步 WebView cookie；TV/移动选择弹窗均加入，默认不勾选（与 B站账号同为敏感登录态）。
- 6 个 locale 文案补齐。

### 判读与验证

- 2026-12-19 上午匿名客户端全量 `LOGIN_REQUIRED` 窗口：TK/RAK 强制 IPv4 实测 VISIONOS/WEB/ANDROID/NewPipe 全挂，13:28 同节点同匿名流程恢复（媒体 Range GET 206）；判为 YouTube 临时灰度窗口，详见 `docs/youtube-anonymous-client-probe.md §10`。
- 云编译 run `50464882430` 通过；真机 dev.r2434 日志（`logs_live_20261219_164158.log`）：16:39:54 `login cookie detected`，随后 16:41 VISIONOS direct `resolve ok: 480p` 起播成功。

## v4.0.1-alpha.2

**WebDAV 备份优化：强制直连绕过系统代理 + 日志 gzip 压缩（P11-363 ~ P11-364）**

### WebDAV 强制直连，不再跟随系统代理（P11-363）

- **问题**：WebDAV 使用共享的 `downloadHttpClient`，OkHttp 默认跟随 Android 系统代理；
  盒子开代理时日志上传也走代理，2~8MB 日志上传要 24~32s（约 100~280KB/s），直连只需 1~3s。
  实测 158 xray-ui 的 direct 出口本身不慢（本机 loopback 2.34MB/s），慢在代理链路传输。
- **修复**：`WebDavRepository` 构造时由传入 client `newBuilder().proxy(Proxy.NO_PROXY)`
  派生 WebDAV 专用 client（共享连接池），`ping/put/get/mkcol` 及其阶梯重试全部直连；
  不影响更新下载 / IPTV / 视频下载的代理行为，`HealthyDns` 容错恢复生效。

### 日志上传前 gzip 压缩（P11-364）

- 实时日志/手动/崩溃日志均为文本，实测 gzip 压缩比 **7.4~25.5 倍**；
  `uploadLogFile` 现在 IO 线程压缩后再 PUT，上传名为 `logs_live_<时间戳>.log.gz` /
  `<原名>.gz`，进度与速度按压缩后的实际字节显示。
- 全量备份仍在全部上传成功后清空本地日志；单文件「备份」按钮上传成功后也清空/删除该本地日志并刷新列表（上传失败保留本地）。
- 拉取端下载 `.log.gz` 后需 `gzip -d` 解压后再分析。

## v4.0.1-alpha.1

**YouTube 下载解析修复 + 每次重启刷新 TVBox/IPTV + VISIONOS 直链 403 判读（P11-360 ~ P11-362）**

### YouTube「能播不能下」修复（P11-360）

- **现象**：12-15 日志同一视频 `xYBhsUnqQJo` 播放走 VISIONOS direct 成功，下载 `resolveForDownload`
  只调 NewPipe `StreamInfo.getInfo`，被 YouTube bot 闸返回 `LOGIN_REQUIRED` →「无可用直链」。
- **修复**：`resolveForDownload` 优先复用播放同源 VISIONOS `/player`（GAPIS + 当前进程
  visitor/cookie），取 adaptiveFormats 带 url+init/index range 的轨（按 maxHeight/codec 偏好挑
  video、`pickAudio` 挑 audio、progressive 合并流从 `formats` 挑、支持 audioOnly）；失败才落
  NewPipe `getInfo` 兜底；补 `resolveForDownload: VISIONOS direct ok` 日志。
- **验证**：云编译 run `49499850979` 通过；真机下载日志见 `BiliMT:Download` 全链。

### 每次 App 重启刷新 TVBox 配置 + IPTV 频道列表（P11-361）

- `TvboxRepository.refreshNow()` 强制重拉 config（忽略 5min TTL）更新站点缓存/状态，失败保留旧缓存；
- `IptvRepository` 增加进程内频道缓存（按 url+账号+密码取键）与 `Mutex`，`refresh()` 强拉，
  `getChannels(forceRefresh)` 默认命中启动刷新的列表；直播页手动刷新仍强制重拉；
- `AppContainer.refreshTvboxAndIptvOnStartup()` 在 `BiliTvApplication.onCreate` 并行 fire-and-forget，
  与 15s 后的 IPTV 判活扫描共用最新频道缓存。
- **验证**：云编译 run `49547357828` 通过；真机重启日志应有 `BiliMT:Tvbox: startup refresh ok`
  与 `iptv startup refresh ok: channels=N`。

### VISIONOS 直链 403 判读（P11-362，不改码）

- TV 日志 `cicw69oqakg`(426s)、`KcCY7TU2zB8`(981s) 均在 `pos≈60s`（`bufPos=60000/60001ms`）
  收到 403 → `direct ladder 403`；本机 curl 复现证实部分会话签出的 VISIONOS 直链**只允许前
  60 秒媒体**（360p/1080p/audio 阈值分别 ≈3.4MB/36MB/0.95MB，均约 60s → 按时间截断），同 visitor
  连续 5 次结果稳定，另一批会话 URL 全文件 206。非带宽/非过期。
- 影响：直链档播放 60s 必 403；`resolveForDownload` 若拿到 capped URL 下载也会在 ~60s 处失败。
- 修法方向（待实施）：直链 403 标记该视频跳过 direct arm、从当前 pos 走 SABR/NewPipe 主链；
  下载 403 重解析兜底。判读见 `docs/youtube-anonymous-client-probe.md` §13。

---

## v4.0.0

**稳定版：红果短剧 App 端集成 + YouTube 解析/身份/简介修复 + B站分区恢复 + 离线下载可靠性。**
本版整合 v4.0.0-alpha.1 ~ alpha.13，逐版本条目见下方 alpha 节。

### 主线一：红果短剧 App 端（alpha.1~4 / alpha.7 / alpha.10）

- 新增 GPL-3.0-only `:hongguo-core`（匿名设备 + v3/v5 签名 + CENC）；搜索合并 App + 网页前两页，
  免费分集可播超过网页 3 集；播放改 Media3 `HongguoDataSource` 流式边读边解，新增「红果推荐」Tab。
- 定时弹幕预取、分集评论 App 接口分页 + 网页兜底、设备身份持久化；画质面板填真实档位、
  相关视频喂红果热榜；本地播放记录融入历史列表（TV/移动按时间混排）。
- 修复：设备注册失败（DNS 黑洞 + 持久化）；点播 HTTP 200 空响应（移植上游 0.16.12~0.16.30
  协议/签名/分集目录修复）；分集目录改走 App 接口；应用内更新包改存 `filesDir/updates`。

### 主线二：YouTube 播放与解析（alpha.5/6 / alpha.9 / alpha.11 / alpha.12）

- 直链优先级改 visionOS 直链优先（全阶梯入 MPD、起播锁意图档后 HeightAware 自由爬档），
  IOS 直链档因需 GVS token 删除；OkHttp DNS 改 IPv4 优先（IPv6 保留兜底）。
- SABR 切档后取消已作废旧档的后台 drain，降档立即生效；失败路径取消不再被 `runCatching` 吞掉，
  bot 拦截（`LOGIN_REQUIRED`）首発即失败并映射本地化文案，不再走多余兜底。
- 每次进程启动清 WebView cookie 重建 visitorData（修长期复用 visitor 被 bot 闸标记的问题）。
- 简介加载改走 VISIONOS `/player` + NewPipe `StreamInfo` 兜底，与可播源同源。

### 主线三：B站 / TV / 下载 / 备份

- B站首页分区与轮播图请求补 buvid cookie，修全分区空白（HTTP 412）。
- TV 账号操作弹窗改真 `Dialog` 并把初焦落到「取消」；TVBox 切线路/切源修复与社区源收敛。
- 离线下载修复（alpha.13）：DASH 续传剩余字节按当前起点扣减已修越界/416；`streamBody` 增加
  Range 200 拒绝、206 Content-Range 校验与闭区间截断；入队加在途保留集与二次查重；下载列表与
  通知进度条改组级 `Σ已下/Σ总量`；`finalizeGroup` 重读分件状态；新增 `BiliMT:Download` 全链日志。
- WebDAV 日志上传显示进度/速度，>4MB 跳过 8s 档，423 Locked 等 5s 重试。

### 验证

- alpha.13 云编译 `49490888705`（`b411e5ec`）通过；真机 `logs_live_20261215_161607.log`
  （dev.r2418）复测离线下载 44.2MB 共 24 个 Range 请求全部 `206` 且 `got == expected`，
  零重试/零越界，`finalize ... video:completed, audio:completed`。
- 各 alpha 真机验证与判读记录见对应 alpha 节及 `DEVELOPMENT_PROGRESS.md` P11-333~359。

---

## v4.0.0-alpha.13

**离线下载：修续传越界 / Range 200 防护 / 入队竞态 / 组级进度 + 下载链日志（P11-359）**

### 现象

12-15 用户反馈离线下载 400M 内容出战流量约 1G，且速度显示与总量变化不一致。
最新完整日志 `logs_live_20261215_151942.log`（dev.r2414，15:10:34 一次 YouTube
`resolveForDownload`，通知 15:10:37~15:18:19 连续无暂停）说明**本次没有重复任务/自动重试**，
但下载路径几乎没有日志，无法证明请求字节；代码审阅另有四处确定性缺陷。

### 修复

- **DASH 续传越界**：`DownloadEngine.downloadPart` 的 `mediaTotal` 改为
  `totalSize - mediaStart`（扣除已下字节）；旧实现用全量导致续传末尾越过 EOF，
  最后一块字节数不足被判失败，已下完的文件再续传直接 416，只能删任务重下。
  另加「文件长度已达 targetTotal 直接判完成」自愈分支。
- **Range 响应防线**：`streamBody` 在 `start>0` 收到 200（CDN 忽略 Range 回整包）直接拒绝；
  206 校验 `Content-Range` 起点；闭区间按 `expected` 截断读取，服务端多发也不多读/多写。
- **重复入队竞态**：`DownloadManager.enqueueOnIo` 加 `enqueueInFlight` 保留集
  （`Collections.newSetFromMap` 兼容 minSdk 23），解析完成后再次 `existsActive`，修网络解析期间连点插两条任务。
- **进度/速度口径**：移动端下载列表与前台通知进度条改按组级 `Σ已下/Σ总量`，不再取最后上报分件的
  `fraction`（视频+音频并发来回跳/音频先完成瞬间 100%）；已下字节未收到事件时按本地文件长度兜底；
  速度 0 也写入覆盖，避免停顿残留虚高速度。
- **收尾状态**：`finalizeGroup` 重读最新分件状态，不再用下载前快照把已完成组留在 RUNNING 多跑一轮。
- **日志**：新增 `BiliMT:Download` 全链日志（probe、part 起止、每个 Range 请求 HTTP code /
  Content-Range / got / expected / 续传偏移、chunk 失败），URL 脱敏只记 host + 末段路径；
  `DownloadMgr` 补 enqueue/queue pass/item start-end/finalize。

### 验证

- 云编译：`49490888705`（commit `b411e5ec`）通过。
- 真机 `logs_live_20261215_161607.log`（dev.r2418）复测 YouTube `_kO0dTsVs2o` 720p 下载：
  video `36145658` 字节 19 个请求、audio `8099513` 字节 5 个请求，全部 `206` 且
  `got == expected`，0 mismatch / 0 abort / 0 io error；`finalLen == target`，
  `finalize ... items=video:completed, audio:completed`。

---

## v4.0.0-alpha.12

**YouTube 失败路径 / 访客身份 / 简介来源 + WebDAV 上传进度（P11-355 ~ P11-358）**

### 解析链取消与 bot 拦截（P11-355）

**现象**：12-14 真机上用户退出播放后，已取消的解析链仍打印 `fallback OkHttp` 并继续走兜底；
同时 NewPipe 的 `LOGIN_REQUIRED` 只进日志，最终错误退化成 `YouTube no decodable video/audio formats`，
屏幕上看不到「bot 拦截」，看起来像解码器坏了。

**修复**：
- `runCatching` 不再吞 `CancellationException`（新增 `runCatchingCancellable`），`postPlayer` 改
  `try/catch` 并在入口 `ensureActive()`；被 composition 取消后立即停，不再发 fallback 请求。
- NewPipe `getInfo` 的失败原因写回 `lastError`；主链第一发命中 `LOGIN_REQUIRED` 就抛
  `YoutubePlaybackBlockedException`，不再走 DASH/WEB last resort、也不再重复调 NewPipe。
- 移动/TV 播放器映射为本地化「YouTube 拒绝匿名播放，请稍后重试或切换网络」。
- `playable=OK` 但 adaptive/progressive 解析为 0 时也保留原因，避免再次退化成 no decodable。

### 每次进程启动重建 YouTube visitor（P11-357）

**对照**：同一台 SM-S9480、同一个 VPN 节点、几乎同一时间——release 包复用持久化
`cookieV1L=b5y4KGYmz7Q` → `LOGIN_REQUIRED`；debug 包 WebView cookie 为空，每次进程生成新
visitor（`Cgti…`/`Cgt1…`）→ 正常播放。被 YouTube bot 闸标记的是**长期复用的 visitor 身份**，
不是出口 IP 本身。

**修复**：`BiliTvApplication.onCreate` 调 `YoutubeSessionReset.resetOnProcessStart()`，
`CookieManager.removeAllCookies + flush`；每次冷启动拿到新的 `VISITOR_INFO1_LIVE`。
播放会话内保持同一 visitor（PO token / SABR / cookie 的绑定锚点），只在进程边界换。
B 站登录态在 `SessionStore`，不受影响。

### 简介加载失败（P11-358）

**现象**：视频能播、评论能看，只有简介 Tab 失败。日志（`logs_live_20261214_163422.log`）：
`getVideoDetail` 发 WEB 无 token `/player` 返回 200，但 `renderer=false keys=N/A`、没有
`videoDetails` → `parseVideoDetail` 返回 null。同一时刻播放走 VISIONOS `/player` 成功、
评论走 `/next` 成功。

**修复**（对齐 LibreTube `getStreams` 的单一数据源思路）：
1. 首选 VISIONOS `/player` + GAPIS（与当前能播的 direct arm 同源）；
2. 失败/无 `videoDetails` → NewPipe `StreamInfo.getInfo`（title/description/uploadDate/头像）；
3. 两者都失败才返回 null（UI 显示重试）。
不再使用 WEB 无 token 的 `/player` 作为简介来源，并补 `videoDetails=true/false` 诊断日志。

### WebDAV 日志上传进度/速度（P11-356）

- `WebDavRepository.put` 增加 64KB 分块的进度回调；`WebDavBackupService` 用 `StateFlow` 推送
  文件名/已传/总量/实时速度，TV 与移动端共用进度弹窗（200ms 限频）。
- >4MB 的 body 从 15s/25s 档起步，不再先撞 8s；`423 Locked` 等 5s 重试，不再立即放弃。
- 未做 gzip：会改变服务器上的日志格式，影响现有读取工具。

### 备注

- 真机验证：`logs_live_20261214_161354.log`（dev.r2413）两段播放均成功；第一段首次媒体连接
  卡 25s 后由看门狗 auto-retry 恢复，属 158/bag 上行到 googlevideo 的偶发问题。
- 云编译：`49246470907`（commit `2ab9d180`）通过。
- 上游核对：`libre-tube/LibreTube` 自 2026-11-29 无新提交；`libre-tube/NewPipeExtractor`
  pin `3e863d7c` 落后 dev 2 个提交（n-sig 解析、频道 tab），无 visionOS 相关变更；
  FreeTube 为 googlevideo 5.2.0 补了 `partialSegments`（段内续传，对当前链路无必要）。
- 12-14 的 export 复盘见 `docs/youtube-anonymous-client-probe.md` §10 / §11。

---

## v4.0.0-alpha.11

**SABR 切档降档及时生效 + TV 账号弹窗焦点（P11-352 / P11-353）**

### SABR：切档后旧档 drain 立即让位（P11-352）

**现象**：2160p 饥饿时 ABR 已经下了强制降档，但画面仍停在 2160p、继续掉缓冲，最后 stall
重载。真机日志 `logs_live_20261213_121119.log` 里 10:43:18 / 10:49:09 / 10:56:19 / 11:00:13
四次降档决定后，新档请求都要等旧 2160p 响应 drain 完（5.1 / 11.9 / 6.7 / 19.0s）；
11:00 那次决定后 19s 才发 1440p 请求，0.8s 后缓冲见底 → 11:00:33 重载。

**根因**：`SabrMediaFetcher` 是单流语义，下一笔请求默认等上一笔后台 drain 结束。旧档切走后
剩余的 13~38MB 响应已没有播放价值，却仍占着单流槽位。

**修复**：增加抢占分支——上一笔 drain 是视频档且已不是当前选中档时，
`activeCall.cancel() + prev.cancel()`，立即发新档请求；仍保持同一时刻只有一条 POST，
不动 ABR 升降档判据链。日志新增 `drain preempt: format switch …`。

**历史校核**（`scripts/verify_drain_block.py`，351 份日志 / 314 次降档决定）：旧 drain 在
决定后仍活跃 >2s 共 **19 次**，`drain_end−决定` 中位 7.26s / p90 15.89s / max 19.01s，
全部是视频档（308/315/303/137），无音频档；其中 3 次 30s 内 stall。

### TV：账号操作弹窗焦点（P11-353）

**现象**：点「我的」页账号行弹出退出登录后，焦点仍在背后的账号行/设置列表，D-pad 选不中
弹窗按钮。

**修复**：弹窗从普通 Box 叠层改为真 `Dialog`（独立 window 焦点根，D-pad 不会逃回背景），
初焦用 `requestFocusWithRetry` 落到「取消」（破坏性操作的安全默认档）；返回交给
`Dialog.onDismissRequest`。

### 备注

- 2026-12-13 TV 端 YouTube 新视频全挂的判读（P11-354）：YouTube 对匿名 visionOS/NewPipe
  客户端返回 `LOGIN_REQUIRED`，WEB `/player` 仍 `playable=OK` 但只给 SABR URL；先换干净出口
  （优先强制 IPv4）再复测。详见 `docs/youtube-anonymous-client-probe.md` §9。
- 云编译：`49068221075`（commit `ffab98fd`）通过。

---

## v4.0.0-alpha.10

**红果点播恢复 + 应用内更新安装包保留（P11-349 / P11-350）**

### 红果：点播 HTTP 200 空响应（P11-349）

**现象**：2026-12-08 真机日志（`logs_live_20261208_222952.log`）中连续 4 次点播全部失败，
报「播放接口暂时返回空响应」，主路径 `preload` 与回退 `video_tab` 都是
`HTTP 200 + 0 字节`（`video-tab-empty G:b=200/0B/h2`）；推荐流、详情、分集正常。

**根因**：上游 hongguoTV 0.16.30（`b993185`）已定位——旧签名的两处 wire 字段会让
新注册的匿名设备返回空响应：`field21` 应为 369（zigzag 738，7.4.7.32 网络格式）；
medusa envelope flags 应为 8 字节全零（旧值 `4480000000000000` 可复现 200/0B）。

**修复**：按上游逐字移植这两处常量（`V5Constants.field21` 312→369、
`Signer.medusaV5` flags 改全零），其余签名逻辑不动。上游 0.16.28/29 的
B→HL→LF 三路由回退暂未移植。

**验证**：云编译 `48257563391`（commit `25523f66`）通过；真机点任意红果剧集应能起播，
日志不再出现 `video-tab-empty … 200/0B`。

### 应用内更新：安装包装完消失（P11-350）

**现象**：应用内更新下载的 APK 在装完/重启后从缓存里消失，重装或安装失败重试都要整包重下。

**根因**：安装包原先放在 `cacheDir/updates`。`cacheDir` 是系统可随时回收的缓存，
存储紧张、部分电视盒的包安装器装完清理输入、设置页「清除缓存」都会把它删掉；应用代码本身没有删除逻辑。

**修复**：原包改存 `filesDir/updates`（应用私有、不会被系统当缓存回收）；安装前复制一份到
`cacheDir/updates/install/` 交给系统安装器，安装器即使删输入也碰不到原包；每次下载成功后
只保留本次下载的安装包；`file_paths.xml` 增加 `<files-path path="updates/">` 供 FileProvider 授权。

**验证**：云编译 `48259410840`（commit `6f15502d`）通过；真机更新并重启后
`filesDir/updates/BiliMT-debug.apk` 仍在，再次点「安装」无需重新下载。

## v4.0.0-alpha.9

**YouTube 播放：OkHttp DNS 改为 IPv4 优先，规避 IPv6 出口被 Google 判 bot（P11-347）**

### 现象

2026-12-05 真机日志（`logs_live_20261205_120429.log`）：YouTube 播放全链失败，
VISIONOS 直链、NewPipe getInfo、DASH 兜底、WEB `/player` 全部返回
`LOGIN_REQUIRED: Sign in to confirm you're not a bot`。

### 根因

同一节点、同一视频对照实测：IPv4 出口匿名 `status=OK`（VISIONOS 22 条直链，4K 实拉 HTTP 206），
IPv6 出口 watch 页即带 bot 文本、`/player` 返回 `LOGIN_REQUIRED`。被标的是**出口地址/节点**，
不是客户端版本，也不是会话 cookie（用日志里 app 实际复用的 `VISITOR_INFO1_LIVE` 在 IPv4 复测仍 OK）。
Android/OkHttp 默认 IPv6 优先且 IPv6 能正常建连，不会自动切到 IPv4，于是整条链都撞在被标地址上。

后续 TV 真机日志进一步确认：链式代理场景下，最终出口节点才是被标对象；app 侧只能控制本机这一段，
链式出口需要在对应节点或路由上另行强制 IPv4。

### 修复

- `YoutubeNetDiag.dns.lookup()`：对 DNS 结果稳定排序，**IPv4 地址优先**，IPv6 保留兜底
  （IPv6-only 网络仍可用）。覆盖 InnerTube、NewPipe、SABR 媒体、Piped、n 解密等所有
  `youtubeHttpClient` 请求。
- DNS 日志追加 `ipv4-first` 标记，便于真机确认排序生效。

### 验证

- 云编译 `47477830851`（commit `3000dc67`）通过。
- 真机日志应出现 `dns <host> -> <IPv4 在前> (... ipv4-first)`，且不再出现
  `LOGIN_REQUIRED: Sign in to confirm you're not a bot`。

## v4.0.0-alpha.8

**B站首页分区恢复：分区/轮播图请求补 buvid cookie，修复全部空白（P11-346）**

### 现象

首页所有 B 站分区 tab(动画/音乐/游戏……)切进去全是空白，推荐位正常。

### 根因

`region/feed/rcmd` 无 WBI 签名，B 站按 buvid 风控：请求缺 buvid3/buvid4 时直接返回
**HTTP 412 风控页(HTML)**，app 解析失败后被 `catch` 静默吞掉 → 空列表。分区从 2026-06-28 起
单点依赖该接口（同期删除了 dynamic/region 兜底，该接口现已 -404 下线），推荐位走 WBI 签名不受影响。

### 修复

- 分区 feed 与分区轮播图请求统一带 buvid3/buvid4（+ Referer/Origin/UA，沿用直播/空间接口同款
  `SpaceHttpSupport.ensureBuvidCookies`）；未登录也正常发出（buvid 匿名实测 200，分区为公开内容）。
- 失败不再静默：`BiliMT:Home` 日志输出 tid/page/异常原因；成功输出 `region feed rcmd tid=.. -> N items`。

## v4.0.0-alpha.7

**红果播放全线修复：分集目录取回 + 空响应根治 + 失败日志可定位（P11-344 / P11-345）**

### 背景与现象

2026-11-26 起红果所有取流失败。先后观测到三个阶段（本机日志复盘）：

1. 「播放设备注册失败」——播放前的匿名设备注册请求 `log5-applog-lf.fqnovel.com` 被本机网络 DNS 黑洞
   （解析为 `0.0.0.0`/`::`，UDP 公共 DNS 同样被劫持；DoH 可查真实 IP）。DNS 修复后注册失败归零。
2. 「播放接口暂时返回空响应」——DNS 修好后所有取流 `HTTP 200 + 0 字节`。根因经上游
   hongguoTV 实锤：①旧 `player/v1` 自 2026-11-02 起全域名回空；②Medusa v5 签名 device
   envelope 只填 14/38 个字段（缺 f5/f16 设备令牌与计数器），服务端不报错直接回空；③App 请求
   画像与注册画像不一致（注册 25053RT47C/Android 16/update_64，播放却谎报 vivo PGT-AN10）。
3. 「详情失败：分集数据异常」——2026-11-27 起网页 SSR `vid_list` 仅剩 3 个预览密文 id
   （`v1_…`），不再是数字分集 id，App 校验全灭。

### 修复内容

- **主取流协议迁移**（上游 0.16.14/0.16.17）：`reading.snssdk.com/novel/player/multi_video_model/preload/v1`，
  设备画像统一 7.4.5.32 / 25053RT47C / Android 16 / update_64，`device_level=4`、`dr_scene=preload`。
- **Medusa v5 device envelope 补齐**（上游 0.16.15）：f5/f16 设备令牌、字段 7–38 全量、counter 块、
  flags `4480000000000000`、env 子消息。
- **空响应自动回退**：主模型空 → v5 签名 `GET reading/bookapi/video_tab/multi_video_model/v1/`
  （MD5 空体摘要、去 POST 头，0.16.12）；仅剩 bytevc2 时换备用域名再试（0.16.13）。
- **分集目录 API**（上游 0.16.20，本版核心）：网页 vid_list 仅当全部数字且数量达标才采用；否则走
  `GET reading/bookapi/directory/all_items/v/?book_id=<series_id>&need_version=true`（浏览签名、免登录免播放注册；
  双域名 api5-normal-sinfonlinea/b）拿 `data.item_data_list[].item_id` 数字 vid，按服务端顺序回填分集。
- **RemoteVideo**：主 CDN 故障自动切备用片源（上游 0.16.10 #72）；取流失败日志补
  `model-miss/empty-rows/no-fallback-api/compat-empty` 结构化诊断；HongguoApp 失败日志输出
  `EmptyPlaybackResponseException.detail` 与 suppressed。
- **P11-343**：TVBox 切线路/切源无效——同址线路折叠 + 同源短路重载。

### TVBox 社区源名单（聚合源/IPK）

- recommended 终态 7 站：成人源过滤（社区词表 + 实测补漏，15→13）、人工判定 5 站入黑名单、
  辣椒家族排除；IPK 多版本打包修复（21.02 SDK 预检/FORCE）。

### 已知边界

- 红果播放依赖字节系域名可达（`log5-applog*.fqnovel.com`、`reading.snssdk.com` 等）；本机若再黑洞
  这些域名会退回「播放设备注册失败/空响应」。Pi-hole/AdGuard 用户需放行。
- 分集目录接口与播放接口同属服务端风控范围，如再出现空响应，日志已带诊断字段，按 stage 定位。

## v4.0.0-alpha.6

**YouTube 直链档定稿：visionOS 直链档全阶梯 ABR + IOS 档删除 + 直链起播/切档口径统一（P11-342 收口）。**

### visionOS 直链档（播放优先级第 4 档，现为唯一直链档）

- **IOS 直链档删除**：社区实锤 2026-08 起 IOS/ANDROID_VR 需 GVS proof-of-origin token，无 token
  仅 ~1MB 冷启动配额（真机两次 stall 精确 pos=61.5s = 1MB÷码率 吻合；yt-dlp 判 "ios will never
  be fixed"）；**VISIONOS = 社区验证的豁免 client** → 播放优先级回 4 档（NewPipe / DASH /
  FreeTube / visionOS 直链优先），设备旧 ios 选择自动回落 NewPipe。
- **全阶梯入 MPD + ABR 爬档**：visionOS 档 14~22 轨全分辨率入组，起播锁意图档、首帧后交
  HeightAware 判据引擎自由爬（真机 720→1080 爬档、14 轨、itag 真值日志坐实）。
- **深度 seek 豁免实证**：拖到 704s 起播成功（IOS 档同操作 59s 即死于配额墙）。

### 直链档起播与手动选档口径

- 起播选档统一 P11-173：手动 > 起播画质上限取最高 > 默认画质上限 > 双自动取最低档（直链双档
  与 NewPipe DASH 优先档一并对齐；修直链档恒 2160/144 起播）。
- 手动切档 ladder 收窄到选中分辨率组（对齐 NewPipe DASH 手动语义），修「切档无效被 ABR 拉回」。
- 起播锁直链档补锁（此前仅 SABR 锁 → 直链初始选轨落 144）。

### 诊断与健壮性

- `itagOf` 兼容合成 MPD 的 `0_135` 形态（修直链档全判据 itag=-1 半盲）。
- 直链 403 测试期停自动重载：显式失败 + 满取证日志（参数键/Range/dataSpec 位置）。
- 直链 403 不再误标 `markDashFallbackFailed`（防连坐跳过 NewPipe 兜底）。
- activeVideo 升降判读日志（当前渲染轨单值）。

## v4.0.0-alpha.5

**YouTube 播放优先级新增直链双档：「IOS 直链优先」「visionOS 直链优先」（P11-342）+ 起播档口径统一。**

### 播放优先级 5 档：匿名免 token 直链双档

- 新增两档直链路径：**IOS 直链优先**（IOS client，www base + iOS UA）与 **visionOS 直链优先**
  （GAPIS base + visionOS UA），选中即 `resolve` 最优先直通；单臂失败自动落现有链
  （NewPipe 主链），不进兜底链。TV/移动两套设置页同步出现，共 5 档。
- 直链臂复用经典解析管线（选档/codec 硬件过滤 → 合成 MPD），**签名直链 url 原样直通**，
  绕过已废的 n-decrypt；清晰度菜单按分辨率去重（代表轨 P11-129 挑法：选中置顶 → codec 偏好 → 码率）。
- 实测（RAC/TK 与 RAK 节点 2026-11-18）：两 client 匿名即给全阶梯签名直链（144p→2160p，
  普通视频 16~28 条、attestation 视频 18~40 条），4K 实拉 HTTP 206；真机首测能播。

### 起播档口径统一（修两直链档恒 2160 起播）

- 直链双档与 **NewPipe DASH 优先档**的起播选档全部对齐 SABR 侧既有 P11-173 口径：
  手动选档 > 起播画质上限内取最高（全超取最低保可播）> 默认画质上限 > 双自动取最低档。
- 真机复验：起播画质 480P → 480p/360p 起播（初版误用 `pickVideo` 的 Auto→最高档恒 2160）。

### 文档

- 新增 `docs/youtube-anonymous-client-probe.md`：客户端探测矩阵、2026 社区时间线对照、
  LibreTube poToken 缓存对照、RAK 候选 client 实测（TV 系匿名全灭、visionOS/IOS×attestation 通过）。

## v4.0.0-alpha.4

**红果本地播放记录融入历史列表（P11-341）。**

### 本地历史存储

- 新增 `HongguoHistoryStore`（照抄 YouTube 本地历史的 DataStore 范式）：按 `seriesId`
  前置去重，**一部剧一张卡**（cap 100），记录最近分集 vid/序号、进度、时长与播放时间。
- 写入：TV/移动播放器起播时记录（切集/切档自动更新最近分集；网页回退分集不记录）；
  播放期间周期回填进度与时长，播完写满进度使卡片判已看完、下次从头播。

### 历史列表混合（B站在线历史插入复用既有路径）

- TV「动态→历史」tab 与移动「底栏动态→历史」页：红果 + 本地 YouTube 作为本地条目，
  与 B站在线历史统一按 **viewAt（秒）** 倒序穿插——与 YouTube 历史并入 B站历史同一条合并路径；
  B站分页游标恒更旧，插入不重排已显示内容；未登录跳过 B站请求、本地条目照显 + 登录提示。

### 续播

- 历史卡带最近分集：点击经红果详情补拉后按 `hongguo-app:<vid>` 定位续播集
  （vid 失配回退序号、再失配落首集），起点=卡片进度，接近播完从头。
- TV 动态/历史 tab 与移动动态/历史页补上此前缺失的红果详情补拉分支；
  全部红果详情补拉点统一走 `toHongguoPlaybackRequest` helper。

边界：暂无历史清空/删除 UI；B站历史清空不影响本地两条。

---

## v4.0.0-alpha.3

**红果播放器对齐 B站：画质切换 + 相关视频实义 + 影视库空相关按钮移除（P11-340）。**

### 画质切换（TV + 移动双端）

- v5 取流 ladder 的全档（如 480P/720P/1080P）填进画质面板，HD 按钮不再只有一行线路名；
  选档复用 B站 同一套机制：重取流并保持播放进度。
- 取流上限：手动选过档优先；首播回退设置页全局默认画质
  （Highest/Q1080→1080、Q720→720、Q480→480）。
- 红果是单档固定流，跳过按实际解码高度重映射，HD 回显恒 = 请求档。

### 相关视频

- 红果相关请求键改 `hongguo:<series>`（红果 request 没有 bvid），面板喂「红果推荐」热榜
  并排除当前剧；点行自动补剧集详情再起播。
- 影视库/IPTV 控制行移除恒空的「相关视频」——无 bvid 永远查空，按钮无实义。

边界：播完自动相关仍仅 B站/YouTube；弹幕超预取窗口的时间窗跟随仍遗留。

---

## v4.0.0-alpha.2

**红果播放对齐：只读定时弹幕 + 分集评论；修复 v5 播放「设备注册失败」。**

### 弹幕

- `TimedComments` 按播放时间窗预取前 5 分钟（最多 20 个窗口），映射 `DanmakuEntry`，
  复用现有 DanmakuRenderEngine。
- TV 红果控制行新增「弹幕开关」；移动端原有弹幕开关直接生效。

### 评论

- `AppCommentPages` 游标分页；首屏失败回退 `PublicComments`（网页公开评论/剧评）。
- TV 红果控制行新增「评论」，`CommentScreen` 增加红果分支；移动播放器评论 Tab 自动切
  `MobileHongguoCommentList`。
- 只读，不支持发送弹幕/评论。

### 设备身份修复

- v5 播放每次冷启动重新注册设备，测试频繁时被上游频控，表现为
  `播放设备注册失败，请稍后重试`；评论因走固定签名不受影响。
- `PlaybackDeviceSession` 增加 `PlaybackIdentityStore`，持久化
  device_id/install_id/device_token/cookies；播放与定时弹幕共用同一 session；
  注册失败 1s 后重试一次。
- 若上游频控窗口未过仍可能失败；一次成功后持久化，后续冷启动不再注册。

### 验证

- P11-337 云编译绿 44119614558；P11-338 云编译 44127480255。
- TV/移动实机待复测。

## v4.0.0-alpha.1

**红果短剧 App 端集成（移动端 + TV）：搜索突破网页 3 集、流式播放、推荐 Tab。**

### 红果 core

- 新增独立 `:hongguo-core` Android library，移植 N3urda/hongguoTV `kotlin-tv/core`
  （GPL-3.0-only，来源与版权见 `hongguo-core/NOTICE.md`）：匿名设备注册、v3/v5 签名、
  `player/v1` 取流、CENC 解密。
- 许可：包含该模块的发行物整体按 GPL-3.0-only 分发；原 MIT 文本保留为 `LICENSE-MIT`。

### 搜索

- 移动端与 TV 搜索源加入「红果短剧」。
- App 搜索 + 网页 `searchAll` 前两页合并，不按 genre 过滤；实测「新星」等漫剧/主流标题
  从 0 条恢复到 10 条以上。
- 搜索卡点开时补全 `vid_list`，免费分集可播放超过网页匿名端 3 集。

### 流式播放

- `HongguoDataSource` 实现 Media3 `BaseDataSource`：`moov`/样本表按需拉取，Range 读取时
  用 `MediaCrypto` 边读边解 CENC；首帧不再等整集下载，seek 走新的 Range。
- `PlaybackInfo.hongguoStream` 透传；TV/移动播放器按需切换数据源，B 站/YouTube/SABR 路径不变。

### 推荐 Tab

- 新增 `HomeSection.Hongguo`（「红果推荐」），TV/移动共用。
- 主源综合热榜（约 20 条/页、5 页）；官方 App 推荐流每页仅 2~3 条，降为兜底；
  再失败回退网页首页推荐。
- 老安装通过 `HomeSectionsHongguoMigrationV1` 一次性启用，可在设置里关闭。

### 验证

- P11-333~336 云编译绿；移动端真机已验证搜索、第 4 集以后播放、流式首帧与推荐 Tab。
- TV 端本版补齐搜索源与点击补详情，随本版构建；电视实机待复测。
- 判读与边界见 `docs/hongguo-app-port.md`。

## v3.1.3

**稳定版：YouTube SABR 交付面与抖动降档收口 + B站播放稳定性三修 + UP 主页风控修复。** 本版整合
v3.1.3-alpha.1 ~ alpha.5，逐版本条目见下方 alpha 节。

### 主线一：SABR 交付面与降档判据

- **请求段交付提前到 `MEDIA_END`**（alpha.1）：读循环移出 loader 调用栈，margin 后继段后台续读，
  单流串行语义不变；移除 1.5s join 超时；runway 覆盖不了就只等请求段。4K 弱链路单笔响应
  24~44MB → 10~18MB，无整场重载。
- **低档多搬 + 带宽口径修正**（alpha.2）：720–1440 水位足时 margin=3（一次 4 段）；带宽样本改
  首字节→末字节（TTFB 只作延迟证据），<100KB 响应不入账；会话首笔样本暂存到第二笔一起入账，
  启动不再被单笔样本打成 480p。
- **抖动降档收口**（alpha.5）：挂死期间用 `shouldCancelChunkLoad` 评估点及时降档（取消不 evict）；
  升档按档高分级（1440p 用持续带宽、2160p 更严）；ETA 覆盖后继段、请求段到手后最多等 5s；
  音频响应不再参与视频档位判据；挂死证据加 12s 缓冲上限；proactive 强制降档只下一档。
  修「无卡顿但频繁掉 480p/240p 再爬」。

### 主线二：B站播放稳定性（alpha.3）

- stall 自动重试后弹幕永久消失：弹幕按 `bvid+cid` 归属，重载保留，不再漏到新视频。
- B站直连 DASH stall 恢复：先拉黑当前 CDN host 3 分钟换节点，再把画质降一档（每次只降一档，
  续播位置不变）。
- 空降助手改多节点轮换（bsbsb.top → bsbsb.cc → IP mirror），并按 `bvid+cid` 过滤多分P分段。

### 主线三：UP 主页风控（alpha.4）

- 资料/统计/关注/投稿四请求同秒并发触发 `-799` 频控 + HTTP 412 风控；投稿请求改为等资料+关注
  落定后再发，重试梯子拉长到 2/4/8/12s（累计 26s），覆盖实测约 20s 的风控窗口。

### 验证

- P11-326~332 云编译均绿（43593985531 / 43596316812 / 43599300240 / 43601652426 /
  43603567870 / 43605215089）；B站三修与 UP 主页 412 修复各有真机日志/云编译记录。
- 最新抖动降档构建仍待真机复测，详细判读见各 alpha 节与
  `docs/youtube-sabr-abr-upshift-notes.md` §75–81。

## v3.1.3-alpha.5

**YouTube SABR 抖动降档收口：不再频繁掉 480p/240p，掉档必须「真饿」。**

- **挂死期间也能及时降档（P11-326）**：ABR 原本只在段完成时评估，大段请求挂死时整段饥饿零评估，只能等 8s 看门狗整场重载。利用 Media3 `reevaluateBuffer → shouldCancelChunkLoad` 在挂死期间仍被周期性调用的现成评估点：`runway≤12s` 且（ETA 来不及 / 首字节后静默≥3s）时取消在途段并重评估，取消不再 evict 会话。升档按档高分级：≤1080p 维持原口径，1440p 用 60s 持续带宽 + 近 15s 无断流，2160p 要求持续证据 + `need×1.1 ≤ min(sustained, cap)` + 近 20s 无断流。
- **进度条显示缓冲段（P11-327）**：TV 主进度条原来就在画缓冲段，但 `ProgressBuffered` 比轨道还暗，等于不可见；改为比轨道亮、比已播段暗。TV 迷你进度条与移动端在线/离线滑块补画缓冲段。
- **后继段等待收口（P11-328/329）**：ETA 改为累加本响应已宣告的全部视频段（原来只记第一个，请求段一到手 ETA 就归零，P11-305 让路误判）；请求段到手后最多再等后继段 5s（缓冲 <20s 时），到点早停、把单发槽让给下一笔；强制降档加 5s 最小观察窗口，避免 TCP 慢启动阶段的 1~1.5Mbps 假速率触发误降。
- **不把音频请求当视频请求（P11-330）**：SABR 音频响应会顺带推视频段，旧口径「响应里出现过视频段头」就把音频请求当视频请求，音频静默 3s 会触发视频档位降档，并用音频的 350K 速率选出 240p。改为按 `req.formatItag` 绑定视频请求，音频响应体不再参与视频档位判据。
- **挂死证据不再无条件绕过缓冲（P11-331）**：304 份日志校核，32 次 `silenceHang=true` 降档中约 14 次缓冲在 15~41s；改为缓冲 ≥12s 时不因单笔挂死降档。
- **proactive 强制降档只下一档（P11-332）**：5s 观察窗内的单笔速率仍会被慢启动/服务端 pacing 压低（真机 597~706K 而 est 12~15M），fit-to-supply 会一步跳 240p；强制降档改为只降相邻一档，深降只留给缓冲真的 <8s 的常规水位急救。
- **验证**：P11-326~332 云编译均绿（43593985531 / 43596316812 / 43599300240 / 43601652426 / 43603567870 / 43605215089）。真机 dev.r2326~r2330 逐步收敛：19:47/20:00 的 2160/1440 连续重载 → 21:33 的 240p 误降 → 22:24/22:27 的 240p 深跳，逐项修复；最新构建仍待真机复测。判读见 `docs/youtube-sabr-abr-upshift-notes.md` §75–81。

## v3.1.3-alpha.4

**UP 主页「412 加载失败」修复。**

- **进页同秒并发触发风控（P11-325）**：`UpSpaceScreen` / `MobileUserSpaceScreen` 打开时资料、统计、关注态、投稿列表四个请求同一秒落地。2026-11-14 真机日志 17:01:00 同一秒出现 `acc/info` 返回 `-799 请求过于频繁`、`space/wbi/arc/search` 返回 HTTP 412（B站风控页「请求被拒绝」）×4，旧梯子 2s/4s/6s 共 12s 全部撞墙 → 页面显示 412 加载失败。
- **风控窗口实测约 20s**：18:01:09 另一 mid 同样 412×4，18:01:29 同一 mid 再请求就 `ok raw=30`，说明与签名/buvid 无关，是节奏型瞬时风控；原 12s 梯子刚好差一口气。
- **改动**：①投稿请求串行化——等资料 + 关注请求落定后再打 `arc/search`（TV / 移动端两套页面同步改）；②`SpaceHttpSupport.InteractiveRetryDelaysMs` 由 2s/4s/6s 拉长到 2s/4s/8s/12s（累计 26s，覆盖 ~20s 窗口）。
- **验证**：云编译 run 43592286343（c3e93ddc）绿；真机应不再出现同秒 `-799` + `412`，即使偶发 412 也会在 20s 内重试成功。判读见 `docs/bilibili-space-risk-control.md` §1/§2/§5。

## v3.1.3-alpha.3

**B站播放稳定性三修：弹幕、卡顿恢复、空降助手。**

- **stall 重试后弹幕永久消失（P11-322）**：launch effect 每次重跑都清空 `danmakuEntries`，而弹幕加载 effect 的键是 `(enabled, cid)`，自动重试不改这两个键 ⇒ 不再重新加载，只能手动关/开弹幕开关找回。改为重载保留弹幕，并用 `danmakuLoadedCid` 标记归属（换视频且新 cid 未解析时不会把上一支视频的弹幕漏到新画面）。真机证据：20:55:19 / 20:57:27 两次 `stall detected, auto-retry` 后到下次手动切开关前无任何 `Loaded danmaku`，渲染引擎零 draw 记录。
- **B站直连 DASH 卡顿恢复（P11-323）**：stall 重载原本重放同一个 playurl（缓存命中同一 CDN），节点与画质都不变，4K 贴边码率会反复补缓冲（真机 124 个探针 9 次 BUFFERING、`fwdBuf` 中位 6.5s/最低 0ms、两次重载）。①`CdnSelector` 新增 `avoidHosts()`：stall 时把当前主用 host 拉黑 3 分钟，缓存按 miss 重测、候选过滤，真正换到备用节点（手动指定 CDN 不受影响）；②已起播的 stall 再把请求画质降一档（从服务端 `accept_quality` 里取低一档，2160 → 1080P60 → 1080P+ → 1080P → 720P），每次只降一档，续播位置保持卡住点。
- **空降助手「有些加载不出」（P11-324）**：①三次重试全打同一个 `bsbsb.top` + 共享客户端 15s 超时，节点抖动时 45s+ 全失败；改为 `bsbsb.top → bsbsb.cc → IP mirror` 轮换、单次 6s 超时，失败上限约 20s。②请求不带 `cid` 时镜像返回所有分P的段，多分P视频会提前跳到别的分P的广告起点；改为按 `bvid+cid` 请求与缓存，响应带 cid 时再过滤一次，TV/Mobile 的 effect 键补 `cid`。
- **验证**：云编译 run 43577454195（d5af0318）绿；真机验收见 `docs/bilibili-stall-recovery.md`、`docs/airjump-segments.md` 与 `DEVELOPMENT_PROGRESS.md` P11-322/323/324。

## v3.1.3-alpha.2

**低档多搬 + 三面诊断 + 带宽口径修正。** 接在 alpha.1 的交付面重构之后，修「启动被单笔样本误判降档」和「低档小段被 RTT 主导、升档估计偏低」。

- **低档多搬 + handoff 感知 margin 闸（P11-318）**：水位 ≥20s、档位 720–1440 且非小堆时 margin=3（一次 4 段），4K 仍按 2 段/水位门；修正 P11-317 过保守的 runway 闸——handoff 后 margin 只延长后台预取，不再拖住请求段交付，只有缓冲 < 3/4 段墙钟才砍到 0。同视频对照：旧版 margin=1 单笔 30~44MB、4K 实测 20~42Mbps、自动档到 1440p；B1 margin=0 单笔 13~23MB、4K 仅 11~30Mbps、自动档只到 1080p。
- **三面诊断日志（P11-319）**：`fetch rn=… REAL` 追加 `ttfb/body/bodyRate/pace/media`，异常行追加 `ttfb/read`，`resp summary` 追加 `early/media`。判读：TTFB 占比高且 bodyRate ≫ 整体 Mbps ⇒ 延迟型；bodyRate ≈ 整体 < 码率 ⇒ 带宽型；pace > 1 表示服务端供得比播放快。
- **带宽样本改正文口径（P11-320 M1）**：分母改用首字节→末字节，TTFB 只作延迟证据；<100KB 的 init/纯音频/慢小响应不再进带宽账。r2309 的 244 笔成功请求中，<1MB 响应的 bodyRate/总耗时中位 2.73×（65% ≥2×），≥1MB 仅 1.29×。
- **启动首笔样本暂存（P11-320 M2）**：会话第一笔成功样本先暂存，第二笔到达时一起入账；暂存期间 est 回退起播 seed，不再用上一场 `lastRealBps` 的低值。r2309 的 14 个会话中 4 个在启动 8s 内 720p→480p（est 1.54–2.51Mbps，同会话前 3 笔 bodyRate 5.1–11.5Mbps），造成 <720p 约 72s（≈5.5% 播放时间）；r2310 真机两场 Auto 均无启动降档，720p→2160 分别约 18.3s / 19.8s。
- **验证**：云编译 run 42982269846 绿（969e6d93）；真机 dev.r2310 两场（`OwGemVUAUOQ` 18:53、`SmteHN8UZoY` 19:00）均 Auto 自动到 2160，无 downgrade/cooldown/stall；2160 期间 est 38–53Mbps、meas 22–26Mbps。判读见 `docs/youtube-sabr-streaming-refactor.md` §1.6。

## v3.1.3-alpha.1

**SABR 交付面重构（A）+ 按需抢占（C 第一步）+ runway 驱动 margin（B1）。** 目标是把“请求段到手”
从“整笔响应结束”提前到“该段 `MEDIA_END`”，减少 4K 弱链路下的额外等待。

- **交接面（P11-315）**：读循环移出 loader 调用栈，会话级 readerScope 后台读；`getNextSegment` 只等
  请求段落地，margin 后继段继续读进缓存；单流串行语义不变（fetchMutex + 等上一笔 drain），
  同轨远距离 seek 才取消旧响应；段缓存改 `ConcurrentHashMap`；MediaSource 释放时取消后台读。
- **热修**：移除“顺序请求 join 1.5s 超时取消”（会 cancel 另一路在途响应，造成 1.5s 取消风暴）；
  `streamNeedSatisfied` 计入 `bufferedSegments`（否则早交付后永不早停）；init 请求后的首笔媒体
  请求不再误判 far seek。
- **按需抢占（P11-316）**：视频缓冲 <10s 且挡路的是音频请求、音频已跑 ≥800ms 时，取消音频 drain
  让视频先走；不做并发第二条 POST（避免破坏服务端游标）。真机尚未触发该路径，待观察。
- **runway 驱动 margin（P11-317）**：用实测带宽 + 该 itag 平均段字节估每段墙钟；水位覆盖不了
  “margin+1 段”的预估耗时（×1.2 + 1s）就逐级降 margin，最低 0（只等请求段）。
  实测：4K 场 42/43 笔早停为“请求段本身”，单笔响应 24~44MB → 10~18MB。
- **验证**：dev.r2302/2304/2305 真机；4K 弱链路（20~30 Mbps）无重载，卡顿由“单段下载 5~9s >
  缓冲 3~7s”的带宽瓶颈决定；交接面每笔省 1.7~5.8s。详细判据见 `docs/youtube-sabr-streaming-refactor.md`。

## v3.1.2

**稳定版:YouTube 起播/切档/带宽链路收口 + SABR 会话稳定性 + 网络与 TV/移动端体验修复。** 本版整合
v3.1.2-alpha.1 ~ alpha.14，并包含 alpha.14 之后合入的起播 360 宽限(P11-312)与移动端看门狗同源(P11-313)；
逐版本条目见下方各 alpha 节。

### 主线一:YouTube 起播与切档

- **起播不再被慢首包砸到 144p**（alpha.5）：首段交付前的第一次视频请求失败只保留诊断、不计入 active est；
  随后 alpha.6 加起播升档 settle 并保留最后交付档，alpha.9 把读前量/档位 cap 限定 YouTube。
- **切档不再冻 5 秒**（alpha.3/alpha.7/alpha.9）：切档期保留旧档、恢复「旧档保到新档 pending」的清理时序，
  降档 grace 加「旧档下一段必须在本地」前提；切档 warm 后台化，不再阻塞 loader 18–40s。
- **带宽估计不再被污染**（alpha.4/alpha.11）：修 delegate 回退；新增「服务端按档供流」pacing 证据
  （`pace=交付内容时长/实际耗时`），测量型门槛不再把真管道误判成低带宽。
- **起播 360 过度降档修复**（alpha.14 之后，P11-312）：降档后 2s 宽限 + 切档伪影豁免，避免 720→480→360
  在 1.6 秒内连降两级并钉死；历史 29 个现行事件中 15 个过度降档不再复现。
- **首次握手超时 5s 换地址**（alpha.2）、**缓冲趋势控制**（alpha.9）：缓冲在掉时抬高续拉门槛，不让 loader 空转。

### 主线二:SABR 会话与音频

- **音频请求不再被同响应视频段拖死**（alpha.11/alpha.12）：音频/非选中格式 margin 恒 0；请求段已入库后
  超时按成功返回，不再 evict 整条会话。
- **会话重建判据改为缓冲见底**（alpha.12）：撤掉「吞吐峰值塌陷」判决，改为会话龄>20s + 缓冲见底(≤1s) +
  零交付超时；有缓冲交给 ABR 降档，8s stall 看门狗仍是硬重载兜底。
- **移动端与 TV 播放看门狗同源**（alpha.14 之后，P11-313）：新增共用 `PlaybackStallWatchdog`，移动端补上
  慢滴让路(P11-305)；两端 stall/视频冻结/重试预算行为一致。

### 主线三:网络与 TV/移动端体验

- **DNS 只回坏 IP 时用 DoH 补全候选**（alpha.10）：WebDAV/IPTV 不再「连续连不上服务器」。
- **已看完视频重播从头**（alpha.13）：清除已看完角标与尾部进度，再次点开不再直接 ENDED。
- **TV 设置弹窗输入框可读**（alpha.14）：深色主题下为 Material3 输入框显式配色。
- **播放优先级改名 + NewPipe 取流层升级**（alpha.1）：SABR 优先→NewPipe 优先、WEB-SABR 优先→FreeTube 优先
  （DataStore key 不变，已选设置不丢）。

## v3.1.2-alpha.1

**播放优先级按实际参考实现命名 + NewPipe 取流层同步更新**(P11-271)。

### 变更

- **设置命名更准确**:「播放优先级」的 `SABR 优先` 改为 **`NewPipe 优先`**,`WEB-SABR 优先` 改为
  **`FreeTube 优先`**。两项原本就分别对应 NewPipe 取流层与 FreeTube 对齐的 WEB 认证路径,只是名称
  没体现;DataStore key 保持 `sabr`/`websabr` 不变,已选设置不会丢。设置描述同步更新 4 个 locale。
- **NewPipeExtractor 升级**:`738c3d4` → LibreTube fork dev HEAD `3e863d7c`。
  - `Allow extraction of SABR-only streams`:只有 SABR 流时不再误抛 `Could not get any stream`。
  - `Add missing playability check`:playability 非 OK 时报告具体原因,而不是笼统的
    `VISIONOS player response is not valid`。
- **下载失败判读**:排查「能播放不能下载」时确认,`VISIONOS player response is not valid` 的根因是
  **出口 IP 声誉**——同一构建换出口节点后下载立即恢复;播放因走 FreeTube 档的 WebView 真实会话,
  不受该拦截影响。判读与诊断规则已写入 `docs/youtube-hd-playback.md` §6.7 row 102。

### 注意

- 本次 NewPipeExtractor 升级**不改变** `isPlayerResponseNotValid` 判据:被标记的出口 IP 仍会让
  NewPipe 下载失败,遇到时先换出口 IP(或关 IPv6 只走 IPv4)复测。

---

## v3.1.1

**稳定版:4K 全自动播放收口 + 网络层抗坏 IP + 移动端/电视端体验修复。** 本版整合
v3.1.1-alpha.1 ~ alpha.16，逐版本条目见下方各节。

### 主线一:YouTube 4K 全自动

- **4K 不用再手切**（alpha.1）：一版修掉两个独立的坑 —— ①「连续重载」真因是切档时音频段被灌进了
  视频字节（音频段 60KB 变 2.4MB，播放器解析报错后整场重载），改成「每笔响应一份段编号表 + 实收
  字节必须等于声明长度」；②「4K 永远升不上去」是两个 20 秒互相顶死，升档垫子改为全档统一
  `max(15s, 2×本档往返)`，顶档不再单独加 20 秒（4K 的三条守门员未放松）。
- **带宽记账修正**（alpha.6）：`sus`（持续带宽）分母扣错了不在窗口里的空闲时间，38 Mbps 的管子上报
  127 Mbps；改为样本带区间、窗口单点滚动、只扣与窗口有交集的空闲，并补 `susRaw=` 取证。
- **WEB-SABR 首启不崩**（alpha.4）：harvest 采集 WebView 的预热从「进程启动后 8 秒」挪到「启动稳定
  + 用户空闲」的后台窗口，避开首屏最挤的主线程，修掉切档后连崩三次。
- **动态页 YouTube 卡补齐提示**（alpha.7）：后台按频道补 TVHTML5 的 4K 角标（原位只改 badge、只补
  空位，不重拉首屏），并把绿框改画在内容之上，不再被不透明封面盖住。

### 主线二:网络与更新稳定性

- **WebDAV 备份不再「按好几次才成」**（alpha.5）：真正搬数据的 `put`/`get` 接上与 `ping` 相同的
  8s→15s→25s 阶梯重试，只有网络异常与 5xx 才重试，失败语义统一为返回失败而不是抛异常。
- **DNS 结果优选 + 坏 IP 短期拉黑**（alpha.15）：DNS 答案里混入被本网络 RST 的任播 IP 时，OkHttp
  的阶梯重试会全撞同一个坏 IP；新增 `HealthyDns` 把连接失败的地址拉黑 5 分钟并排到最后，恢复后
  自动解除，覆盖 WebDAV / IPTV 频道表 / 下载 / 更新。
- **移动端下载更新失败不再崩溃**（alpha.12）：补 try/catch + Toast；顺带修 `callTimeout` 单位
  bug（毫秒值按秒传入，兜底形同虚设）、读缓冲 8KB→64KB、进度回调改 200ms 节流。

### 主线三:搜索与电视端焦点

- **搜索补「影视」类型**（alpha.10）：B站搜索在番剧之外接上 `media_ft`，结果与番剧共用季详情链路。
- **TV 搜索类型与焦点**（alpha.9 / alpha.13 / alpha.14）：类型切换从单枚循环按钮改为并与排序同排的
  chip，`clear()` 复位类型；影视搜索结果 ↓ 不再逃到侧栏番剧分区，首卡聚焦改按帧重试，解决「选不到
  结果」。
- **TV 历史点番剧卡报 -400**（alpha.8）：AppShell 文件内私有的 `toPlaybackRequest` 漏了 PGC 分支，
  历史里番剧条目的伪 BV 号被当普通稿件打给 playurl；删掉私有实现改用共享版（超集）。

### 主线四:移动端体验

- **下拉刷新只认用户手势**（alpha.16）：惯性 fling 的剩余增量（`SideEffect`）也被当成下拉距离，
  下滑甩回顶部就自动刷新；改为只累加 `UserInput` 的下拉余量，并补上滑回退。
- **动态页返回不再丢焦/重拉**（alpha.2 / alpha.3）：页面重建不再触发首屏刷新，刷新只由切子 tab /
  侧栏重点击等明确动作触发；判据与 DataStore 频道表首帧解耦。

### 已知

- **4K 升档窗口机制仍在**：持续带宽闸需要先拿到「同编码族实测锚」，锚到手慢的场次仍要等。
- **白名单与预取仍自相矛盾**：向服务端点名要来的候选档仍会被判成「未请求的格式」整段丢弃。
- **B站 只有一档两种编码**：按 height 的降档判据恒空，唯一「降档」动作可能退化成换 codec。
- 电视端 4K 仍受盒子内存约束（Java 堆约 448MB），叠加其他重负载时需留意。
- alpha.1 ~ alpha.16 各节里记的其他已知项不变。

---

## v3.1.1-alpha.16

**移动端下拉刷新误触:下滑甩回顶部就自动刷新**(P11-270)。

### 变更

- **现象**:移动端历史页往下滑(把列表甩回顶部)就会触发刷新,而不是列表到顶后**再按住下拉**才刷新。
- **根因**:所有移动端页面共用的 `PullToRefreshLayout` 在 `onPostScroll` 里没有区分滚动来源。Compose
  的惯性 fling 以 `NestedScrollSource.SideEffect` 派发增量,下滑甩回顶部后列表消费不完的剩余增量也被
  累加成下拉距离,松手时一过 160dp 阈值就刷新。另有一个次要问题:下拉过半再推回去,松手仍按最大
  距离触发。
- **改动**:①只累加 `NestedScrollSource.UserInput` 的下拉余量,惯性余量不再计入(对齐 material3
  `PullToRefresh` 只响应 UserInput);②新增 `onPreScroll`:用户上滑时先把已有下拉量退回,退回部分才
  消费,平时上滑滚动列表不受影响;③阈值、最大拉动距离、触发时机均未改。
- **真机判据**:历史页下滑甩到顶后不自动刷新,到顶后再次按住下拉越过阈值才刷新;下拉后松手前推回去
  不刷新;首页/动态/收藏/追番/UP 页等复用同一容器的页面行为一致。

---

## v3.1.1-alpha.15

**WebDAV / IPTV「连续连不上服务器」:DNS 结果优选 + 坏 IP 短期拉黑**(P11-269)。

### 变更

- **现象**:21:00–21:12 期间 WebDAV ping 63 次全失败、84 条 `Connection reset`,IPTV 频道表同主机
  也失败;整段只有 21:24 一次成功。B站 / YouTube 不受影响。
- **定位**:不是解析失败(没有 `UnknownHostException`,连接在 ~200ms 内被 RST)。本机同局域网直连
  复现:`cf.19961226.xyz` 解析出两个 Cloudflare A —— `104.21.3.225` 正常、`172.67.153.187`
  3/3 被 reset(TLS 都没开始,SNI 直接用 IP 也 reset ⇒ IP 级);IPv6 正常。
- **根因**:DNS 答案里含一个被本网络 RST 的任播 IP,Android DNS 缓存保持同一顺序,而 OkHttp 的
  默认 Dns + 单次调用内路由重试让应用侧 3 次阶梯重试**全撞同一个坏 IP**。
- **改动**:新增 `core/network/HealthyDns.kt`:
  - `HealthyDns` 包装 `Dns.SYSTEM`,`connectFailed` 的地址按 IP 拉黑 5 分钟并排到最后(全部拉黑时
    仍返回全部,防整域锁死),`connectionAcquired` 自动解除;
  - `HealthyDnsEventListener` 把实际 TCP/TLS 失败地址喂给它;
  - `createDownloadClient()`(WebDAV / IPTV 频道表 / 下载 / 更新)接上二者;
  - 新增 `BiliMT:Dns` 日志(lookup 顺序 + 拉黑/恢复),此前这一层零可观测性。
- **真机判据**:坏 IP 环境下第一轮 ping 的第 2 次重试即成功;日志出现
  `lookup … (bad=172.67.153.187)`、`ip marked bad` / `ip recovered`。
- **未动**:IPTV 拉流的 `Ipv4OnlyDns`(可后续复用同一健康排序);B站 / YouTube client。

---

## v3.1.1-alpha.14

**影视搜索结果按 ↓ 焦点逃到侧栏「番剧」、进不了结果网格**(P11-267 / P11-268)。

### 变更

- **现象**:影视搜到结果后,焦点停在「影视」类型 chip,按 ↓ 直接跳到侧栏的「番剧」分区,结果卡片选不中。
- **根因一(P11-267)**:`TvVideoGrid.moveFocus` 末行 ↓ 找不到下一行时返回 `false`,把按键漏给 Compose
  默认焦点遍历;遍历按几何在网格外找 focusable,侧栏分区列表正好可选 ⇒ 焦点逃出网格。原注释以为
  「没有 footer 时遍历找不到下方焦点」,实测不成立。影视结果通常只有一行,所以最先暴露。
- **根因二(P11-268)**:结果首卡只挂 `firstResultFocusRequester`(item 0),单帧 `requestFocus` 在网格
  刚重建/首项尚未挂载时会落空;而自动聚焦那条 effect 落空后照样消费 `focusFirstResult` ⇒ 焦点永远停在
  类型 chip 上。之后每次 ↓ 也只是重复失败。
- **改动**:①末行 ↓ 只在**有 footer**(加载失败重试按钮)时漏给默认遍历,`footer == None` 时吞掉按键;
  ②新增按帧重试(`FirstResultFocusRetryCount = 12`,≈200ms):标题 / 排序 chip / 类型 chip 的 ↓ 都会重试
  请求首卡焦点,无论成败都吞掉按键;③自动聚焦 effect 同样重试,成功才 `break`,循环结束才消费标志。
- **真机判据**:影视搜索出结果后,从「影视」chip 按 ↓ 能进结果网格并选中卡片;结果只有一行时末行 ↓
  焦点不动;任何时刻焦点都不会跳到侧栏分区。

---

## v3.1.1-alpha.13

**TV 搜索的类型切换改回单行:排序项即视频域**(P11-266)。

### 变更

- **起因**:alpha.9 把类型改成两行并排后,用户更希望单行;并指出视频类型不需要独立 chip ——
  排序项本身就是视频域,切到排序选项就等同于选中视频。
- **布局**:排序 chip 与类型 chip 同排 —— 综合 / 最多播放 / 最新 / 最多弹幕 + 番剧 / 影视 / UP主
  (YouTube 为 排序 + 频道);影视库 / 红果源整行隐藏。
- **语义**:视频类型不再单独占 chip;焦点落到任一排序 chip 即切回视频,并按该排序重搜
  (排序 chip 沿用「焦点即选中」)。番剧 / 影视 / UP主 仍是聚焦只高亮、OK 才切,防焦点扫过误切。
- **焦点**:非视频模式下排序 chip 不高亮;结果网格 ↑ 回到当前类型 chip(不会一按上就跳回视频);
  单行行尾 Right 消费、行首 Left 回侧栏。
- **真机判据**:单行显示上述 chip;番剧模式下焦点落到任一排序 chip 立即回视频并按该排序重搜;
  番剧模式结果网格按 ↑ 回到「番剧」chip;OK 才切番剧 / 影视 / UP主。
- **注**:本条目最初编为 P11-265,与并发会话的「移动端下载更新失败不再崩溃」撞号,已改为 P11-266。

---

## v3.1.1-alpha.12

**移动端「下载更新」失败不再崩溃**(P11-265)。用户在移动端设置页下载更新时,如果网络
中途断开,应用会直接崩溃并重启(表现为「重载」)。

### 变更

- **崩溃修复**:下载重试耗尽后 `UpdateManager.download()` 会把异常重新抛出。TV 端一直有
  `try/catch`,移动端 `MobileSettingsScreen` 没有,异常从 `rememberCoroutineScope().launch`
  逃逸成 `FATAL EXCEPTION: main`。现补上与 TV 一致的处理:失败只弹 toast,不再杀进程。
- **下载日志**:新增 `BiliMT:Update` 日志 —— 开始(包名 / 大小 / URL)、每次尝试失败
  (异常类型 + 已下字节)、成功(耗时 + 平均 KB/s)、最终放弃。此前下载路径零日志,
  失败和慢速都无法取证。
- **`callTimeout` 单位修正**:原代码把毫秒值按 `TimeUnit.SECONDS` 传入,整调用上限实际
  是 600000 秒(约 7 天),兜底形同虚设;改为毫秒,保持 10~30 分钟。
- **下载效率**:读缓冲 8KB → 64KB;进度回调从「每 8KB 一次」改为 200ms 时间节流,
  减少读循环与设置页高频重组的互相拖累。
- **判读文档**:`docs/update-download-notes.md` 记录本次崩溃链、慢速归因(设备所有出站
  请求走本地代理 `127.0.0.1:10808`)与日志判读方法。

### 真机判据

- 断网或代理异常时点击「下载更新」:只出现下载失败 toast,应用不崩溃、不重启;
- 正常网络下载一次成功,实时日志出现 `download complete ... avg=...KB/s`;
- 断流场景日志出现 `attempt=n/5 failed ... partial=x/y`,续传后字节数继续增长。

---

## v3.1.1-alpha.11

**本次只有文档,无代码变更**(功能与 v3.1.1-alpha.10 一致)。

### 文档

- `docs/youtube-hd-playback.md` §6.7 row 101:补 `LOGIN_REQUIRED (bot)` 真因判读 ——
  全视频同时失败时先查**出口 IP 声誉**(本次为机房 IPv6 AS63150),与单机播放量无关;
  同 IP 下真实浏览器会话仍 `SABR POST status=200` ⇒ IP 未硬封,被拦的是合成客户端;
  换 VPS 出口后同构建立即恢复。并修正 row 86「排除 IP 级限流」的适用范围。

---

## v3.1.1-alpha.10

**B站搜索补上「影视」类型**(P11-264)。B站官方搜索的媒体分类除了番剧(`media_bangumi`),
还有影视(`media_ft`:电影 / 纪录片 / 综艺等),之前只接了前者。

### 变更

- **类型选项**:B站源下第二行现在是 视频 / 番剧 / **影视** / UP主 四枚并排(TV 与移动端一致);
  YouTube 仍是 视频 / 频道。切到非 B 站源时,番剧与影视都会回退成视频类型。
- **数据层**:`SearchVideoRepository.searchBangumi` 泛化为 `searchPgc(keyword, page, searchType)`,
  番剧与影视共用同一套 WBI 签名 + 无签名回退;`VideoRepository` 新增 `searchMediaFt`。
  两者响应字段一致(`season_id` / `cover` / `title` / `cv` / `index_show`),映射合并为
  `fromSearchPgc`,bvid 仍用 `ss{season_id}` 作网格去重 key。
- **首屏 / 翻页 / 空态文案**三处分支同时接上影视,空态复用新文案(未找到相关影视)。
- **点击链路不变**:影视卡 `seasonId > 0`,与番剧卡同走 PGC 季详情,选集播放复用现有链路。
- **资源**:6 locale 新增 `search_type_media_ft` / `search_empty_media_ft`。
- **真机判据**:TV 搜索第二行出现 4 枚类型 chip;搜影视名出季卡,点击进季详情并可选集播放;
  翻页正常;切到 YouTube / 影视库源类型回到视频。
- **待观察**:若个别 `media_ft` 条目不带 `season_id`,该卡无法进季详情,后续按 `media_id` 兜底。

---

## v3.1.1-alpha.9

**TV 搜索的类型切换改成两行并排,并修「再进搜索还停在番剧、没内容就切不回视频」**(P11-263)。

### 变更

- **问题**:把搜索类型切到「番剧」后离开搜索页,再点侧栏的「搜索」,类型仍是番剧 —— 而输入页
  (还没出结果)不渲染类型行,于是没有任何入口切回视频。根因是 TV 的 `SearchUiState` 挂在 AppShell 上
  跨页面存活,侧栏进搜索时调的 `clear()` 只清了搜索词和结果、**漏了 `searchType`**。移动端的状态是
  屏幕内 `remember`,离开即销毁,所以只有 TV 有这个残留。
- **为什么切换是循环按钮**:P11-53 把原来的「视频 / UP主」两枚 chip 改成了单枚开关(修「焦点扫过
  chip 就自动选中并重搜」);P11-79 加入番剧后,这枚按钮变成 视频→番剧→UP主 的三态轮转。移动端
  P11-79b 已经改成第二行并排 tab,TV 一直没跟上。
- **改法**:①`clear()` 里复位 `searchType = 视频`;②结果页拆成两行 —— 第一行排序 chip(仅视频类型
  组合,非视频类型整行不组合 = 不可选),第二行类型 chip 常驻(视频 / 番剧 / UP主;YouTube 为
  视频 / 频道),每个类型一个焦点落点;③仍是**聚焦只高亮、OK 才切**(保留 P11-53 的防误切);
  ④焦点路径:标题↓→选中排序 chip(视频)/当前类型 chip(非视频),排序行↓→当前类型 chip,
  类型行↑→选中排序 chip(视频)/标题(非视频),类型行↓→结果首卡;两行行尾 Right 都消费、
  行首 Left 移侧栏;⑤删除不再使用的 `nextSearchType`。
- **真机判据**:切到番剧→切走→再进搜索,类型回到视频;结果为空时第二行仍在,可直接切回视频;
  三枚类型 chip 并排可见、选中粉色;只有 OK 才切类型(聚焦扫过不触发重搜),切换时焦点不掉到侧栏头像。
- **未动**:移动端(已经是并排 tab);输入页仍无类型入口(要改属于另一项)。

---

## v3.1.1-alpha.8

**TV 历史里点番剧卡报 -400,从番剧页进却正常** —— 同一个「卡片 → 播放请求」的构造函数在 TV 上有两份,
历史 tab 用的那份漏了番剧分支(P11-262)。

### 变更

- **根因(P11-262)**:TV 端存在两份 `VideoSummary.toPlaybackRequest` —— 带番剧(PGC)分支的共享版
  (`PlayerLaunchSupport.kt`),与 `AppShell.kt` 文件内那份私有实现(只有 IPTV / 影视库 / 红果 / 直播 /
  普通稿件五条分支)。AppShell 只 import 了播放器组件、没 import 共享版,于是 TV 上所有
  `video.toPlaybackRequest()` 都落到私有版,历史 tab 的点击也在其中。
- **为什么是 400**:历史接口里番剧条目的 `history.bvid` 是空的,映射层为了给网格当稳定 key,把它
  伪造成 `"ep{epId}"`。私有版没有番剧分支,就把这个假 BV 号当真稿件号打给了普通
  `/x/player/wbi/playurl` ⇒ 服务端返回 `code -400 请求错误`。(那次元数据请求同样是拿假 bvid 打的,
  只是它的报错被 `runCatching` 吞掉了,所以冒到失败页的只有播放接口这条。)
- **从番剧页为什么没事**:番剧页选集走的是另一条构造,带真实的 `bvid/cid/aid` 与
  `epId/seasonId/subType` ⇒ 判定为番剧 ⇒ 走 `/pgc/player/web/playurl`(带 `ep_id`)。两条路径的差异
  **只在入口构造**,之后的 playurl 解析完全同路。移动端历史用的是共享版,所以一直正常。
- **改动**:删掉 AppShell 文件内那份私有实现,改用共享版(它是超集:多 `coverUrl`(后台播放通知封面)、
  `channelId`(频道跳转),以及本就需要补上的番剧分支),并清掉随之失效的两个 import。
- **真机判据**:TV 历史点番剧卡能起播;日志出现 `playurl pgc qn requested=… epId=… cid=…`;
  失败页 `isPgc=` 为 true(修复前为 false),不再出现 `Bilibili playurl failed with code -400`。
- **未动**:`PlayerScreen.kt` 里还有第三份同名私有实现(只服务播放器内的相关视频/队列切换),不在本
  问题路径上,留待单独评估。

---

## v3.1.1-alpha.7

**动态页的 YouTube 卡补齐两个「看不见」的提示:4K 角标 + 识别绿框** —— 一个是从没取过那路数据
(P11-260),一个是被卡片的背景层盖掉了(P11-261)。

### 变更

- **4K/8K 画质角标(P11-260)**:起点是用户报「TV端角标在动态里是不是没显示」→「似乎不显示 4K 角标」。
  判读:画质角标**只存在于 TVHTML5 的响应里**,而项目里只有**频道页视频 tab** 会额外拉那一路
  (`getChannelVideos(withQualityBadges=true)` → TV 基页 + 按覆盖续翻);动态的 YouTube 侧走的是
  **订阅流**(每频道 RSS + WEB InnerTube `/browse`),那条路从不发 TVHTML5,而 WEB 频道页的
  `metadataRows[].badges[]` 里 4K 零条(文档 §4.16 实测矩阵)⇒ 动态里的 YouTube 卡只会有 WEB 自带的
  会员/直播/首映角标。同一函数也是 TV 首页 YouTube 流与移动端首页/动态的来源,故那几处一样没有;
  能看见 4K 的只有频道页视频 tab 与 YouTube 搜索页(WEB `/search` 自带 `badges[].label`)。
- **改法**:新增 `YoutubeRepository.tvQualityBadgesFor(...)`,按频道分组复用频道页那套(与频道页
  **共用缓存**,先进过频道页再进动态几乎零请求);动态页在首屏/翻页落地后**后台**补,拿到
  `videoId → 文案` 后**原位只改 badge 字段、只补空位**(会员/直播等不被顶掉)。两道闸,因为订阅流的
  频道数是用户配的(可能几十上百),而原实现是按单频道设计的:①只补 TV **基页**、不沿上传列表翻页
  ⇒ 每频道每轮 ≤1 个请求(同一缓存代内 0 个);②每轮最多 8 个频道 + 起点轮转 ⇒ 请求量恒定,且不会
  永远只补前排那几个。
- **不重拉首屏、不丢焦**:首屏加载那条 `LaunchedEffect` 的键里**没有列表**(只有 repository / 登录态 /
  子 tab / 频道 id)⇒ 改写列表只触发重组、不重跑取数;补丁不改顺序/条数/bvid ⇒ 网格行 key
  (`row-$row-<行首项 key>`)不变 ⇒ LazyColumn 不重建行,保焦 effect 也因此直接早退。写入前重读当前
  列表、只按 videoId 补空位,并按「列表落地代数」丢弃过期结果 —— 防的是竞态覆盖(同 P11-253 那类
  列表被截断的事故)。
- **YouTube 识别绿框(P11-261)**:用户报「TV端 youtube动态 好像没有绿边框提示」。根因是**画的位置**:
  绿框原来挂在传给 `BiliFocusableSurface` 的 modifier 上,而那个组件会在调用方 modifier **之后**再画
  一层 `surfaceColor` 背景 + 自己的焦点边框色(同一条 2dp 边环);更关键的是**两者都画在子内容之下**,
  卡内不透明封面与半透明信息条会把这类边环整片盖掉(聚焦态 3dp 的 accent 边框更是完全压住)。移动端
  之所以看得见,是因为它挂在卡片根 Column 上、周边没有不透明层。改法:绿框改画在**内容之上**
  (`drawWithContent` 在 `drawContent()` 之后描边),线宽 2.dp、内缩半个线宽,保证整条线落在卡片边界内。

### 待验证(真机)

- 动态「视频」子 tab 的 YouTube 卡右上出现 **4K 胶囊**、卡片带**绿色 2dp 边框**。
- 日志应有 `BiliMT:DynamicFeed: dynamic quality badges applied: matched=… videos=…`,且**不该**出现
  `feed first-page decision: autoRefresh=true`(出现即说明首屏被重拉,焦点会掉);列表条数与焦点位置
  也不应变化。

### 未做

- **首页订阅流没接**:TV 首页 YouTube 流、移动端首页/动态仍无 4K 角标(它们与动态共用同一个取数函数,
  接上只需在调用处补一行;先等动态这条真机验证过)。超出 TV 基页最新 ~24 条的视频不补角标。

## v3.1.1-alpha.6

**修一个把「管道能力」算错的记账 bug:38 Mbps 的管子上报 127 Mbps** —— 这条读数(`sus`,持续带宽)
是升档判据里唯一一条「长期扛不扛得住」的证据,虚高会让自动档去尝试它其实喂不动的档位(P11-258)。

### 变更

- **背景(判读,P11-257)**:真机问「为什么没升 4K」。日志(`logs_live_20261014_212516.log`,BRAVIA 4K AE2)
  给出的答案不是「没升」——**自动档升上屏了三次**(21:09:40 / 21:15:49 / 21:23:08),但每次只撑
  **2 分 39 秒 ~ 3 分 18 秒**就被水位急救打回 1440p,再等 180 秒顶档冷却才允许重进 ⇒ 一个完整来回
  **≈6.5~7.4 分钟**(4K 段与 1440p 段几乎等长)。打回本身是对的:那两段的**墙钟有效交付**只有
  26.2 / 21.9 Mbps,而 4K 自报实需 21.8~27.5 Mbps ⇒ 缓冲从 40s 单调漏到 5~6s,急救开枪没错。
- **问题**:同一批样本,升档闸读到的却是 30~43 Mbps(`est`)**和 100~127 Mbps**(`sus`)。
  21:16:07 那一行 `sus=127204K` 是**物理不可能值** —— 同一 60 秒窗口里的字节÷墙钟只有 **38.4 Mbps**
  (逐笔在途 31~38 Mbps),链路在途上限就是 ~38。
- **根因**:`sus` 的分母是「墙钟跨度 − 需求驱动的停闸空闲」。两个减数**各自按自己的记录时刻**滚出
  60 秒窗口,而空闲样本记的是 `[上次响应结束 → 本次请求发出]` 那段、**记录时刻却是本次请求完成的时刻**
  ⇒ 它覆盖的空闲区间整体落在分母窗口起点**之前**,等于**减掉了不在分母里的时间**。本例少掉的 41.4 秒
  正是同一刻那笔 `raw=41189ms` 空窗。同一根因还有另一面:扣完后跨度不足 10 秒会返回「证据不足」,
  而那个值在升档闸里是**放行**方向 ⇒ 一个记账缺陷同时制造「虚高的假证据」和「无证据」两类放行。
- **改法**(只修记账,**不动任何阈值/冷却/口径**):①样例带**区间**(空闲段归集在请求间隔**尾部**);
  ②窗口滚动**单点定义**(字节按区间起点滚、空闲按区间结束滚),删掉两处各写一份的漂移源;
  ③分母改成「**只扣与窗口有交集的那部分空闲**」;④ABR 心跳日志新增 `susRaw=`(扣减前裸值),
  与 `sus=` 并排 —— 以后「修好没」不用靠猜。
- **自检**(本地无 Android SDK,手算复核):同一时刻旧版模型 125.5 Mbps(日志 127.2,吻合),
  新版 **35.6 Mbps**(与在途 31~38、`est=37394K`、`cap=35838K` 同量级);真滑行样本仍全额扣减,语义没丢。

### 待验证(真机)

- 日志里 `sus=` 不再出现比 `susRaw=` 高 2~3 倍的不可能值,二者同量级;满缓冲真滑行的场次仍应
  看到 `sus > susRaw`(扣减语义还在)。
- 升降档的**时序**应与本版无差(本版只改输入量的记账,不改任何门槛)。
- **本版不修横跳**:按判读回放,那三处 4K 放行的判决不会翻转(修后 `sus≈38M` 仍高于 4K 实需 23~26M)。
  横跳主因是**口径**——升档闸量的是「在途吞吐」,不看「在途占空比」(那两段只有 68~76%),
  `est` 还明确把请求之间的空窗排除在外。**若修完横跳周期不变,是预期结果**。

### 已知

- **未做**:升档判据改用「墙钟有效交付」(口径改动,待拍板);「升进顶档后 60~90 秒观察期若缓冲净漏
  则回退、且不进 180 秒冷却」(治横跳观感);冷却分级(供给 vs 挂死)。
- 判读与算式逐条核对、本次改动的判据链复核与否证线,全部记在
  `docs/youtube-sabr-abr-upshift-notes.md` §56(判读)/§57(实施)。

## v3.1.1-alpha.5

**WebDAV 备份不再「按好几次才成」** —— 探测早就有三档重试(8s→15s→25s),但真正搬数据的上传/下载是**单发一次**;这次把同一套阶梯补到传输路径上(P11-256)。

### 变更

- **问题**:备份到 WebDAV 常要按好几次才成功。真机(`logs_live_20261012_235118.log`,主机经 Cloudflare 前置)
  同一份 **5MB** 实时日志:`put code=201 bytes=5050714 elapsed=12090ms`(边缘热,12 秒一次成)
  vs `put failed elapsed=169824ms SocketTimeoutException`、`32051ms`、`36234ms`(边缘冷),
  **同一分钟内试了 3~4 次**才成;探测侧同签名 —— `ping attempt=1/3 failed elapsed=8753ms timeout=8s`
  → `attempt=2/3 ok elapsed=2498ms timeout=15s`。
- **根因**:连通探测(`ping`)早就有 8s→15s→25s 的三档阶梯(就是为了「一次用户操作内熬过冷启动,而不是
  让用户反复按键撞运气」),但上传 `put` / 下载 `get` 是**单发无重试** —— 冷边缘一次超时,整轮备份就失败,
  用户只能自己再按一次。
- **改法**:`put`/`get` 接上同一套阶梯重试。① 只有**网络异常**(超时/断连)和 **5xx**(Cloudflare 边缘
  冷启常见的 502/503/504)才重试;其余 HTTP 码(401/403/404 等)是服务器的明确回答,**立即返回不空耗**;
  ② 失败语义统一:阶梯跑完仍失败就返回失败,**不再向上抛异常** —— 调用方给出带上下文的提示
  (如「日志上传失败:logs_live_xxx.log」),细节留在日志里:`put attempt=2/3 failed elapsed=… timeout=15s …`
  / `put give-up attempts=3 last=…`;③ 同名 **PUT 覆盖是幂等的**,所以「服务端已收但响应超时」时重发整包
  不会损坏数据。

### 待验证(真机)

- 对冷边缘连按三次「备份」:**每次要么一次成功、要么同一条档案里自己跨到第 2/3 档成功**,不该再需要手动再按。
- 日志应能看到 `put attempt=N/M …` 的阶梯轨迹;彻底失败时是 `put give-up attempts=3 last=…`,
  而不是旧的裸 `put failed … SocketTimeoutException` 单行。
- 热连接下行为不变:第 1 档 8 秒内 `code=201`。

### 已知

- **未做**:分块 / 可续传(dufs 支持 `PATCH + X-Update-Range`、copyparty 支持分块上传,客户端侧还没接)、
  建目录 `mkcol` 未上阶梯(紧跟成功的探测、请求体为空,实测从未失败)、传输超时未按文件体积自适应。
- 服务端选型与契约整理进了新文档 `docs/webdav-backup.md`:有 VPS/NAS 推荐 **dufs**(要续传/校验用
  **copyparty**);聚合型 **OpenList** 谨慎(安全评分偏低);**不建议**用 Nextcloud/Seafile/Cloudreve
  这类完整网盘做这件事(小文件上传吞吐慢 1~2 个数量级);另建议**别套 Cloudflare** —— 上面那串超时就是
  边缘回源冷启。

## v3.1.1-alpha.4

**「WEB-SABR 优先」档不再一开就崩** —— 把 harvest 采集 WebView 的预热从启动高峰挪到「启动稳定 + 用户空闲」的后台窗口(P11-254)。本版接在 [v3.1.1-alpha.3](#v311-alpha3) 之后,那一版修的是动态页返回丢焦的判据。

### 变更

- **崩溃不是崩在代码里,是崩在时机上(P11-254)**:切到「WEB-SABR 优先」档后应用**连崩三次**
  (真机 `logs_live_20261012_232242.log`:40 秒内换三个进程,每个都活不过 7~15 秒)。日志里没有
  Java 崩溃栈、也没有 native 信号,只有 `Wrote stack traces to tombstoned`(系统在写 ANR 现场)与
  `Choreographer: Skipped 246~287 frames`(每次冻 4~5 秒)。
  **旧机制**:预热是「进程启动后延迟 **8 秒**」——而这块盒子启动后 10~15 秒正是自家首页 / 动态 /
  YouTube 三路首屏最挤、画面本来就在连跳 200 多帧的时候;预热里的 WebView 冷启(实测 **7029ms**)
  还只能跑在主线程,两下一叠就超过系统的输入分发超时 ⇒ **用户一按遥控器就 ANR** ⇒ 应用被关掉 ⇒
  重启又撞。**反证很干净**:三个短命进程都死在「8 秒延迟 + 7 秒冷启」这个窗口里,而唯一把预热
  **跑完**的那个进程活了下来。
- **新机制**:预热改成等**两个条件**都满足才开跑 ——
  ① **启动已稳定**:窗口真的上屏之后,再等 20 秒(首屏那波请求落地);
  ② **用户此刻没在动**:最近 3 秒没有按键、且没有视频在播(播放器是主线程第一优先消费者)。
  不满足就每 2 秒看一眼,最多让 2 分钟**然后照做** —— 绝不跳过(跳过等于让 WEB-SABR 档的首次起播
  自己付 10.9 秒冷启,那正是当初做出这个预热的理由)。档位闸不变:仍只在「WEB-SABR 优先」档做,
  SABR / DASH 档不白起 WebView、不拉那 1.4MB 首页。

### 同版附带

- 本版代码里同时包含 **P11-255(顶档升档判据与其他档统一,撤掉顶档专属的 `sustained ≥ need×1.1`)**
  —— 那是另一路实施的内容,其真机验证见它自己的文档条目,本节不做结论。

### 待验证(真机)

- 切到「WEB-SABR 优先」档后重启:**启动 20 秒内不应再出现 `prewarm: 采集 WebView 冷启完成`**,
  也不应再出现「冻 4 秒以上 + `Wrote stack traces to tombstoned`」的连崩。
- 预热真正开跑前应能看到 `youtube harvest prewarm start: 启动已稳定,等空闲 <N>ms`。
- WEB-SABR 首次起播仍不应自己付冷启(harvest 只剩导航 watch 页那 1~2 秒)。
- 逃生(老版本自救):设置 → 播放设置 → YouTube 交付优先级 切回 SABR / DASH 优先。

## v3.1.1-alpha.3

**动态页那条修了第二遍 —— alpha.2 的判据被「键抖动」绕过去了**(P11-253,同一个 bug 的第二次尝试)。

### 变更

- **alpha.2 为什么没修好**:alpha.2 的判据是「这次组合里是不是第一次跑」,首次就不刷新。真机
  (`logs_live_20261012_230948`,3.1.1-alpha.2)实测:每次从播放器返回**照样在 0.2~0.5 秒后重拉首屏**
  (23:07:53.241 返回 → 53.967 首屏落地 → 56.187 YouTube 首屏完成),列表 75→21 后 56.205 焦点掉侧栏、
  56.333 被兜底夹到**最后一张卡**。原因:这个 effect 的键里含「已配置频道列表」,而那份列表来自
  DataStore —— 刚组合时先给一个**空表**、随后才发出真实表 ⇒ **同一次组合里必定多跑一遍**;那一遍
  已经不算「首次」,于是又刷新了。(debug 包不复现:那里没配频道、列表恒空,没有这次重跑。)
- **alpha.3 的判据(与键抖动解耦)**:**只有用户真的切了子 tab 才刷新**(子 tab 只有 tab 行的确认键会改)。
  从播放器返回、从别的页面进来、频道表首帧 / 头像回填 / 登录态变化 —— 一律沿用已有列表,不重拉。
  另留一行判据日志,每次决策都记下来,后续判读直接看它:
  `feed first-page decision: tab=… tabSwitched=… autoRefresh=… switchOn=… channels=N loggedIn=…`
- 刷新的正路不变:侧栏重点击「动态」(手动刷新)、切子 tab(开着「切换时自动刷新」时)、
  以及频道首次就绪时补拉 YouTube。

### 待验证(真机)

- 从动态页点卡看视频 → 返回:日志 `video exit` 与 `restore success` 之间**不得**再出现 `BiliDynamicFeed`;
  返回后不得再出现 `feed first-page decision … autoRefresh=true`;焦点回原来那张卡,列表长度(`videos=`)不缩水。
- 前提:release 包(`com.kirin.mt`)+「切换时自动确认」「切换时自动刷新」都开着(debug 包默认设置复现不了)。

### 已知

- **alpha.2 的发布说明里「返回不再重载」那段结论已被本次推翻**,以本节为准。
- 本轮仍只治「不该发生的重载」这一条。若将来有别的路径在用户翻页途中替换整表(例如关注流增量合并
  重排),深处的焦点仍可能被夹到就近的卡片。

## v3.1.1-alpha.2

**动态页「看完视频返回、焦点乱跳或丢焦」修好了** —— 顺带解决「每次回到动态页，已经翻过的页全没了」。

### 变更

- **返回播放器时不该重载列表（P11-253）**。真机日志（`logs_live_20261012_213427.log`）里这条链是连着的：
  21:22:57 从播放器返回动态页（此刻列表 **75** 条）→ 21:22:57.9 起拉了一次「动态首屏」
  （B 站 20 条 + YouTube 关注流，`getSubscriptionsPage first done` 21:23:00.593）→ 21:23:00.6 首屏
  合并落地，**列表被换成 21 条** → 用户此刻在第 46 位（刚按了 ↓），那一行连同卡片被列表销毁 ⇒
  **焦点掉出网格掉到侧栏**，兜底机制随后只能把它夹到**最后一张卡**（`merge refocus: 46 → 20`），
  末卡又立刻触发一次「加载更多」多拉一页（21:23:01）。
  **真因**：动态页的首屏加载把**「页面被重建」也当成了「切 tab」**——电视端为给播放器让路，
  播放期间**整个内容层会被卸载**（返回时重建），于是「返回」必然触发一次强制刷新（仅在开着
  「切换时自动确认 + 切换时自动刷新」时；该机开着）。**修法**：页面重建（冷组合）不再刷新，
  **一律沿用已有列表**；刷新只由明确动作触发 —— 侧栏重点击「动态」、切子 tab（以及频道首次就绪
  时补拉 YouTube，原样保留）。
- **同源的另一半**：以前**每次进动态页**都会重拉首屏（实测 20:26 / 21:18 / 21:23 各一次），
  已经翻过的页全部丢弃、得重新往下滚；本次一并修掉（进页面沿用原列表）。
- 判读过程另有两条被**排除**的可能：①「末行按 ↓ 逃逸到侧栏」——10-09～10-12 全部日志里
  每一处动态网格失焦都能归到主动导航或本次重载，没有一次是 ↓ 逃逸；②「焦点掉到头像后被
  自动确认送进我的页」——日志里所有 `openMyPage=true` 都是用户主动按确认。

**更正(alpha.3)**:本节「返回不再重载」的结论已被推翻 —— 判据被 DataStore 频道表首帧的键抖动绕过,详见 [v3.1.1-alpha.3](#v311-alpha3)。

### 待验证（真机）

- 从动态页点卡看视频 → 返回：日志 `video exit` 与 `restore success` 之间**不应**再出现
  `BiliDynamicFeed … items=20` / `getSubscriptionsPage first done`；焦点应回到原来那张卡，
  列表长度（`videos=`）不缩水。
- 切子 tab、侧栏重点击「动态」仍正常刷新；频道增删 / 登录态变化后仍按设置刷新。
- **复现前提**：这个 bug 只在 release 包（`com.kirin.mt`）+「切换时自动确认」「切换时自动刷新」
  都开启时出现。固定 URL 的 debug 包是默认设置（`avatar focused: autoConfirm=false`），
  改前改后都不会复现，别拿它判。

### 已知

- 本轮只治「不该发生的重载」这一条。若将来出现别的路径在用户翻页途中替换整表（例如关注流增量
  合并重排），深处的焦点仍可能被夹到就近的卡片；那条兜底判据（滚动中是否让位）本轮按用户要求未动。

## v3.1.1-alpha.1

**4K 改成「全自动」：不用再手切** —— 一版修掉两个各自独立的坑：一个让视频**连续重载**，
一个让 4K **永远升不上去**。

### 变更

- **「连续重载」的真因（P11-250）**：切档时**音频段被灌进了视频字节**。日志证据很直接——音频段
  正常是 **60KB**，出问题那一刻变成 **2.4MB**，播放器解析到这块假音频当场报错
  （`Skipping atom with length > 2147483647`）→ 整场重载 → 重载后又爬档又炸，看着就是「连续重载」。
  根因在取流层：服务端给每段媒体编的临时编号（`headerId`）**每笔响应都会从 0 重新排**，
  而我们把它记在了一张**跟着会话活**的表里。以前响应是整包读完的，每段都能对上号，所以撞不上；
  上一版之前改成「边收边用、拿够就停」之后，被截断的响应会留下**没有收尾的段**，
  下一笔响应里**被跳过的格式**恰好复用同一个编号 ⇒ 那些视频字节就被追加进了残留的音频段里。
  修法是把这张表降级成**每笔响应自己的一份**（响应结束即作废），顺带按参考实现补上一道
  「实收字节必须等于声明长度」的校验当告警器。
- **4K 永远升不上去的真因（P11-251）**：**两个「20 秒」互相顶死了**。升 4K 要求缓冲垫到 20 秒，
  而 1440p 及以上又有一条「缓冲到 20 秒就停止预取」的上限——两条同值，而 1440p 正好是上限生效的
  最低档 ⇒ 停在 1440p 时缓冲被压在 19.9 秒，**永远差那 0.1 秒**，连带宽判据都没机会评。而且这条
  上限**只停预取、不抽缓冲**，排空靠播放 ⇒ 从低档带上来的高水位大约 20 秒就被消费掉，
  **这 20 秒成了升 4K 的唯一窗口**，窗口内条件凑齐就升、错过就永久按死（真机两场差的就是这个：
  一场 5 秒就凑齐、一场 22 秒才凑齐）。修法：升档垫子**全档统一为「15 秒 与 两次本档往返取大」**，
  顶档不再单独加 20 秒。**这不是放松要求**——4K 真正的守门员是另三条、一字未动：持续带宽须
  ≥ 该档实需 ×1.1、起播卡顿后 3 分钟内不爬顶档、以及顶档不做「满缓冲试探」。

### 已验证（真机）

- **电视（BRAVIA AE2）**：同一支视频**全自动**跑通 —— 720p → 1080p → 1440p → **2160p**，
  `video size: 3840x2160` 上屏，之后 `sel=0` **稳定 2 分 24 秒以上**，**零降档、零卡死、零重载**。
  升档那一刻缓冲只有 **19.9 秒**（按旧口径正是被按死的数值）。
- **重载那条**：同一场里 `auto-retry`、残留编号告警、长度不符告警、被跳过的格式——**全部为 0**；
  整场只有**一个**取流会话，四条会话回收全部发生在退出播放器那一刻。
- **顺带验到**：持续带宽闸先拒绝了一次（24.0Mbps < 门槛 30.9Mbps，因为该档此时只有声明值可用），
  拿到实测锚后门槛降到 26.1Mbps、实测 33.6Mbps 才放行 —— 说明守门员是真在工作，不是被绕过去。

### 已知

- **白名单与预取仍然自相矛盾**（未做）：升档时会向服务端点名要候选档，收到后又判成「未请求的格式」
  整段丢弃——花带宽买回来再扔，也一直在制造上面那个「被跳过的 header」。要做就得连同「预取窗口
  可撤销」一起上（历史上出现过预取数据把正在播的段挤掉、25~33 秒零可用数据），需实测证据再动。
- **4K 升档的窗口机制仍在**：地板不再是瓶颈，但持续带宽闸要先拿到「同编码族实测锚」才按真实量级
  评估——锚到手慢的场次（本场 22 秒）依然要等。这一条本轮未改。
- 「升进 4K 后 10 秒内被水位急救降回」这个反例本场没出现，但只跑了 2 分 24 秒，更长场次待观察。
- v3.1.0-alpha.18 的已知项仍未变。

## v3.1.0

**主线：YouTube 4K 自动升档从「升不上去 / 升上去就掉下来」做到「电视和手机都能自动上屏并稳住」**，
另加 B站 动态流补齐与电视端焦点收口。本版整合 v3.1.0-alpha.1 ~ alpha.18，逐版本条目见下方各节。

### 主线一：4K 自动升档（alpha.5 ~ alpha.18）

- **不再只能手切**（alpha.14）：自动升档能升上去了，缓冲比过去厚一倍。
- **不再「升上去就掉下来」**（alpha.17）：降档判据重做，**缓冲时长成为强制标准** —— 此前有一条
  降档通道完全不看缓冲（20 秒窗口的带宽估计一跌破门槛就降，哪怕缓冲 30 秒还在涨，还连带封 90 秒）；
  同时 4K 的水位线从 20 秒撤回、与所有档统一 8 秒（它原本与「按往返耗时算的补货线」相撞，
  导致 4K 每个补货周期都被判一次「饿」）。
- **电视上也通了**（alpha.18）：修掉「声明码率虚高 → 顶档永远进不去 → 更测不到」的死锁 ——
  某档还没有实测时，改用**同编码族已测出的「实测 / 声明」比例**折算它的真实需求（只降权不抬权）。
- **卡顿真凶**（alpha.16）：一段 4K 视频在拼装时是**平方级内存分配**（18MB 的一段要分配 5GB 以上，
  每秒约 1GB 垃圾），电视盒子被 GC 追着跑 ⇒ 改为一次分配 + 逐块拷入，交接时间从 9~16 秒降到 1 秒上下。
- **判据按实测校准**（alpha.8）：平台给的码率在拿不到媒体元数据时会**回落到 VBR 峰值**（真机见过
  声明 46.49Mbps 而实际内容 7.26Mbps），档位需求改为取 `min(声明, 实测)`。
- **按编码分组**（alpha.5 ~ alpha.7）：修掉「清晰度在 4K 与 1440p 之间反复横跳、最后自动重载」，
  以及它带进来的「一直停在 1080p、手切 1440p 却没问题」。
- **取流与续播**（alpha.12、alpha.13）：大响应**边收边用、拿够就停**（不再整批收完才用）；
  续播 / 切清晰度不再从片子开头重新拉；顺带修掉「起播就被自己降一档还锁 90 秒」。
- **不再看几分钟整场重载一次**（alpha.10）：带宽够 ≠ 供得上 —— 加「交付节奏」判据 + seek 后 15 秒宽限。

### 主线二：B站 动态流（alpha.2 ~ alpha.3）

- 补上**图文动态**（此前一条都看不到）、看大图 / 进详情 / 看评论；YouTube 关注流不再淹没动态时间线。

### 主线三：电视端焦点（alpha.1、alpha.4、alpha.9、alpha.11）

- 卡片开始**记住自己是谁**（列表销毁重建或重排后焦点回到原来那张卡）；UP 页连续下翻不再突然跳回顶部；
  从播放列表起播后返回不再丢焦点；「正在看动态却突然被弹回设置页」修掉。

### 其他

- **频道页**：最新 / 最热 / 最早排序真正生效（含按语言本地化的 chip 文案），首屏「4K」胶囊补齐（alpha.15 等）。
- 起播遇到会话被判死不再白等 10 秒，判死后的等待从半分钟压到 17 毫秒（alpha.4、alpha.14）。
- 播放器 UP 面板「关注」在 YouTube 源上不再是死按钮（alpha.15）。

### 已知

- **声明码率虚高 3~6 倍那种视频**（4K 声明 46.49Mbps / 实测 7.26Mbps）在新判据下**尚未复测**；
  已复测的两场 4K 声明本来就准，折算只起了边际作用。
- 「初次折算」目前的实际语义是「**本档当前没有实测**就借用同族比例」—— 切轨离开某档时它的实测会随
  缓存清理失效，下次评估会再次借用；与「只在本档第一次」的字面不同（行为上是有意为之）。
- **一笔主动放弃的请求会砸塌带宽估计**（未处理）：缓冲偏低时 fetcher 主动把等待上限压到 8 秒，一次这样
  的超时会往 20 秒窗口塞「零字节、8 秒」的样本，把估计从 28Mbps 拽到 14.3Mbps，而同期视频段其实正常入队。
- 顶档**独有的差别只剩「冲顶失败后二次升档的坎」**：失败后该档封 180 秒、降档后须缓冲 ≥30 秒才许再升、
  持续带宽须 ≥ 声明 × 1.1、升档垫子 20 秒。
- 电视端 4K 仍受盒子内存约束（Java 堆约 448MB），叠加其他重负载时仍需留意。
- alpha.1 ~ alpha.18 各节里记的其他已知项不变。

## v3.1.0-alpha.18

**电视上也通了：自动升 4K 第一次真正上屏** —— 修掉了「声明码率虚高 → 顶档永远进不去 → 更测不到」
这个闭环。

### 变更

- **「初次」的档位实需按同编码族的实测比例折算**（P11-247）。平台返回的码率有时是 **VBR 峰值**而不是
  平均（真机实测过极端例子：4K 声明 **46.49Mbps**，而实际内容只有 **7.26Mbps**，虚高 6 倍多）。
  此前一个档还没被播放过时，判据只能拿这个峰值当真，于是 4K 的两道门槛都被抬到 `峰值 × 1.1`——
  而 4K 又因为门槛高而进不去、进不去就没有实测、没有实测门槛就永远是峰值，形成死锁。
  现在：某档**还没有自己的实测**时，借用**同编码族（同 codec）里已经测出来的「实测 / 声明」比例**
  把它折回真实量级；一旦本档有了实测，立刻回到原来的口径。**只降权不抬权**（折算结果高于声明时
  仍用声明）。

### 已验证（真机）

- **电视（BRAVIA AE2）**：自动档依次升 1080p → 1440p → **2160p**，`video size: 3840x2160` 上屏，
  之后连续 **67 秒以上** `sel=0`、缓冲 41 秒，**期间零降档、零卡死**。折算日志与实测接手都能看到
  （`tier need borrowed (P11-247 …)` → 8 秒后 `tier need calibrated (P11-200 …)`）。
- **手机（XQ-EC72）**：4K 自动上屏并稳住 **3 分 18 秒**；期间带宽估计一度跌到 **19.4Mbps**
  （低于 4K 门槛 21.3Mbps）—— 被 alpha.17 加的「缓冲够就不降档」拦下（当时缓冲 12 秒），
  这条闸在这次真机里**第一次开火**。
- 上一版报的「4K 自动上屏」与「降档以缓冲为强制标准」两条，本版均继续成立。

### 已知

- **本版最重要的那个场景还没复测**：上面两场网络都够好（或声明码率本来就准，折算只起了 2% 的边际
  作用）。**声明虚高 3~6 倍那种视频**（就是 §50 那个 46.49Mbps 的）需要再测一次，才能确认折算真的
  把它救回来了。
- 「初次」目前的实际语义是「**本档当前没有实测**就借用同族比例」—— 一旦切轨离开某档，它的实测会
  随缓存清理一起失效，下次评估该档时会再次借用。与「只在本档第一次」的字面不同（行为上是想要的：
  清理之后立刻有可用估计，而不是退回峰值），是否收窄待定。
- **一笔主动放弃的请求会砸塌带宽估计**（仍未处理）：缓冲偏低时 fetcher 会主动把等待上限压到 8 秒，
  一次这样的超时会往 20 秒窗口里塞一个「零字节、8 秒」的样本，把估计从 28Mbps 拽到 14.3Mbps——
  而同一瞬间视频段其实是正常入队的。低档不受影响，对 4K 是致命的。
- 顶档**独有的差别只剩「冲顶失败后二次升档的坎」**：失败后该档封 180 秒、降档后须缓冲 ≥30 秒才许
  再升、持续带宽须 ≥ 声明 × 1.1、升档垫子 20 秒。
- alpha.17 / alpha.16 的已知项仍未变。

## v3.1.0-alpha.17

**4K 自动升档：从「升上去就掉下来」到「稳得住」** —— 这一版把降档的判据重做了一遍，并修掉了
4K 一直上不去的那道门。

### 变更

- **降档从此以「缓冲时长」为强制标准**（P11-237、P11-239、P11-241）。此前有一条降档通道完全不看
  缓冲：只要 **20 秒窗口**的带宽估计跌破当前档门槛，哪怕缓冲有 30 秒、而且**还在涨**，也会被降档，
  还连带把这一档封 90 秒。真机实测过这样一枪：`缓冲 30s、持续带宽 33Mbps`，却被 20 秒窗口的
  `19.3Mbps` 打回了 1440p，而同一批数据算下来是「交付 29.7Mbps 对需求 24.8Mbps」。现在改为：
  **缓冲够（≥ 本档水位线）就不降档**，只有水位真的跌破才由水位急救接管。
- **4K 的水位线撤回 20 秒、与所有档统一（8 秒）**（P11-239）。20 秒这条线是常量，而「补货线」是按
  往返耗时算的（11~17 秒）——**只要往返快于 11.3 秒，20 秒线就永远在补货线之上**，于是 4K 的缓冲
  每个补货周期都会穿过它一次，而判据恰好只在缓冲最低点被评估 ⇒ **每个周期都判一次「饿」**。
  同一场、同一台机器的对照：1440p 的缓冲低谷 11.5 秒（在 8 秒线之上）全程零降档；2160p 的低谷
  10.9 秒（在 20 秒线之下）升上去 13 秒就被降回。
- **修掉「4K 自动永远升不上去，只能手切」**（P11-244）。低档在升上去之前，有一条现成的通道会把
  下一档的数据提前取回来（预取），顺带把这一档的**实测码率**测出来；而顶档被这道通道自己的门槛
  挡住了——旧门槛要求「**声明码率 ≤ 实测带宽 × 0.8**」，也就是「已经买得起才许预取」，比升档门槛
  本身还严 14%。结果是 4K 从来没有被预取过、实测码率恒为 0，档位需求只能退回**虚高 1.3~1.5 倍的
  声明值**（VBR 峰值），两道测量门槛就都按假数据立着。现在：门槛放宽到 1.5 倍口径，并且**一次
  失败不再等于本场放弃**（此前评估失败仍会被登记为「已预取」，从此再不重试，而且不留日志）。

### 已知

- **真机已验证**（dev.r2188，同一视频 `DwWwXEeiumg`，网络余量只有约 1.3 倍的中等场次）：
  顶档第一次被预取（`prefetch: 候选档 itag315`，改前 0 次）⇒ **4K 的实测码率从恒 0 变成
  23.9~25.4Mbps**，声明虚高从 1.3~1.5 倍降到 **1.0 倍**；**4K 自动上屏并稳住**，期间带宽估计
  一度跌到 19.4Mbps（低于 4K 门槛 21.3Mbps）—— `est-hysteresis downgrade held` **首次开火**把
  它拦住（缓冲 12 秒 ≥ 8 秒线），到日志尾仍在 4K、缓冲 18.3 秒，**零降档、零卡死、零冷却**。
- P11-244 的效果依赖一个前提：预取是「搭下一笔请求的顺风车」送出的，缓冲满时可能隔几十秒才发出。
  所以它把「不可能」变成「可行」，**不保证**顶档在升档前一定拿到实测（本次拿到了，但依赖时机）；
  若某些场次仍拿不到，下一步给预取一条独立通道。
- **一笔主动放弃的请求会砸塌带宽估计**（上一轮判读发现、本次未处理）：缓冲偏低时 fetcher 会主动
  把等待上限压到 8 秒，一次这样的超时会往 20 秒窗口里塞一个「零字节、8 秒」的样本，把估计从
  28Mbps 拽到 14.3Mbps——而同一瞬间视频段其实是正常入队的。低档碰到这笔不受影响（它们门槛低），
  但对 4K 是致命的。留给后续处理。
- 顶档此后**独有的差别只剩「冲顶失败后二次升档的坎」**：失败后该档封 180 秒、降档后须缓冲 ≥30 秒
  才许再升、持续带宽须 ≥ 声明 × 1.1、升档垫子 20 秒。
- alpha.16 的已知项仍未变。

## v3.1.0-alpha.16

**4K 连续播放卡顿的根因找到了** —— 不是带宽不够，也不是缓冲区太小，是一段 4K 视频在拍平时把内存烧穿了。

### 变更

- **4K 连续卡顿的真凶：拍平视频段的代码是平方级的**（P11-235）。YouTube 一段 4K 视频在协议里由
  **500~700 个小块**组成（720p 只有 24~31 块），而把它们拼成一条连续流的代码是「每拼一块就把已拼好的
  部分整段复制一次」——一段 18MB 的 4K 视频因此要分配 **5GB 以上**（23MB 那段约 8GB），每 5 秒一段
  ⇒ 每秒约 1GB 的垃圾内存，电视盒子被 GC 追着跑，画面就一顿一顿。改成**一次分配 + 逐块拷入**后，
  真机实测 4K 的「数据到手 → 交给播放器」从 **9~16 秒降到 1 秒上下**，视频缓冲水位从卡死在 5 秒
  涨到 **40 秒级**，GC 警告消失。这也解释了为什么只有 4K 出问题：块数随段大小增长，平方项只在
  段变大时爆炸，720p/手机上都感知不到。
- **电视端不再「一笔多搬一段」**，读块改为池化复用（P11-234）。4K 大段本来就贵，多搬会让 GC 窗口
  更长；现在按设备堆位宽自动判断，**移动端保持原有行为与 50 秒缓冲不变**。
- **修掉「一笔音频请求赔掉整条会话」**（P11-232）。此前音频请求会为了多等一个音频段而把唯一的流
  押在十几 MB 的视频段上，撞上超时上限后整条会话被丢弃 ⇒ 视频断流、判定卡死、整场重载。现在
  「多等一段」只对当前选中的视频轨生效。
- **频道页「最热 / 最早」排序**不再报「视频加载失败」，也不再静默降级到「最新」（P11-231、P11-233）。

### 已知

- 电视端 ≥1440p 的缓冲上限（alpha.14 加的 20 秒）在真机日志里未观察到生效（4K 缓冲仍能涨到 ~39 秒）。
  本次已从分配源头解决内存问题，该上限暂留观察，不急于调整。
- 电视端 4K 仍受盒子内存约束（Java 堆约 448MB）：4K 缓冲堆到 40 秒约占百余 MB，属可用范围但不宽裕；
  若后续在播放中叠加其他重负载，仍需留意。
- alpha.5~alpha.15 里记的已知项仍未变。

## v3.1.0-alpha.15

**频道页三处一起修好** —— 「最新 / 最热 / 最早」排序真正生效，首屏的「4K」胶囊也不再缺；另外修掉播放器 UP 面板那颗从不生效的「关注」。

### 变更

- **首屏的 4K 胶囊不再缺**（P11-229）。画质角标只存在于 YouTube TV 端返回的频道页里（网页版没有这个数据），所以一直是「额外拉一路 TV 页 + 按需往下翻」。此前那条「还要不要继续翻」的判据看的是**条数**，不是**覆盖**：TV 页偶尔会返回不含上传列表的退化形状，那时翻页会顺着别的栏（推荐位之类）走 —— 条数一页页涨（每次 +24），正在显示的那些视频却一条都没被覆盖，于是**首屏始终没有角标、翻到下一页才有**。现在改成按「正在显示的视频被覆盖了多少」判断：翻页不再增加覆盖就立即收手，并且判定基页退化时**重新取一次**基页（同频道同一请求实测会返回不同的栏组合），一次即可把整屏救回。正常情况不多发请求。
- **频道「最新 / 最热 / 最早」排序真正生效**（P11-227、P11-228）。此前「最热」一直是假的：服务端早已无视那个排序参数（返回的其实是首页列表，根本不是按播放量排的）。现在改用响应里现铸的排序按钮 token（三档都在其中），TV 端那颗排序按钮改为三档循环、移动端是下拉三选一；顺带把 YouTube 自带的「最早发布」也接上。
- **播放器 UP 面板的「关注」不再是死按钮**（P11-226）。

### 已知

- 频道页排序的 token 是每次响应现铸的（内含随机 id），摘不到时按「最新发布」降级，不会出现空列表。
- 频道页角标依赖 YouTube TV 端那一份数据；若某次响应整体不含上传列表且重取仍如此，该屏会少几条角标（日志 `qualityBadgesDetail` 会记下 `covered/wanted` 与 `baseRetry`）。
- alpha.5~alpha.14 里记的已知项仍未变。

## v3.1.0-alpha.14

**4K 不再只能手切** —— 自动升档能升上去了，而且缓冲比过去厚一倍；顺带把「判死后白等半分钟」压到 17 毫秒。

### 变更

- **升档的地板改成「容得下两次本档往返」**（P11-222）。此前要求「缓冲 ≥30 秒」，而按需拉取让缓冲常驻 9~18 秒 ⇒ 普通升档**结构性**进不去 4K（只有偶然堆到 35 秒以上才走「试探」路）。现在 4K 的地板按**它自己的实测往返**算（4K 往返 7 秒 ⇒ 地板 15 秒），真机实测 4K 开始能自动升上去。
- **升 4K 加厚垫子 + 高档一笔多搬一段**（P11-225）。真机发现：自动升的 4K **每次 10 秒后被降回来**（切轨等待期把 ~10 秒垫子耗光），根因是「每笔只搬 2 段、往返 9.2 秒 ⇒ **净攒只有 1.8 秒** ⇒ 水位永远到不了升档门槛」。现在 ≥1440p 在水位健康时**一笔搬 3 段**（净攒 +7.3 秒），顶档（4K）升档地板提到 **20 秒**。真机实测：缓冲从常驻 6~12 秒变为**最高 49.6 秒**（30 个采样里 18 个 ≥20 秒）。
- **判死立即上抛**（P11-223）。SABR 会话被判死（InvalidPoToken / RELOAD / SABR_ERROR）后，取流侧早已停止发请求，但错误在播放器眼里只是「一次分片失败」⇒ 媒体框架按自己的节拍继续重试，实测**判死到上抛要 3.05 / 13.96 / 31.87 秒**，那段时间用户就是干等。现在终态错误标成不可重试 ⇒ **实测 17 毫秒**。
- **单笔上限不再随缓冲缩**（P11-224，回退上一版的错向改动）。实测那一刀会把 4K/1440p 的**大段慢传**（本来 7~13 秒）在 3 秒切断，而每次读超时都会丢掉整个会话 ⇒ 会话反复重建。现在余量逻辑改用在**静默**（多久没有新字节）上：慢滴有字节在传 ⇒ 不触发；真挂死才按缓冲余量提前切。
- **空窗不再算进带宽，并让「有请求没回复」可见**（P11-221）。两次请求之间本来就不会有新流量，过去那段空窗会被当成「低带宽」把估计拉低（每次满缓冲停拉都要中招）；现在只记日志、不入账，同时把「一笔请求一个媒体字节都没拿到」单列成一类证据（日志 `zero-reply #N`）。

### 已知

- **换会话必然有一段时间画面停住**（实测 7.8~20.7 秒）：会话在构建播放源时被绑定，无法就地替换；而挂死时服务端不会给「换节点」的重定向 ⇒ 只能整场重建。下一步计划：**同一会话连续 3 笔零回复 ⇒ 提前触发重建**（把「反复卡顿两分钟」换成「一次冻结」）。
- pot-less 会话仍会概率性被服务端判 `status=3`（与 token、与形状无关）。
- 4K 的垫子现在够厚了，但**一次零字节挂死会把该档的「往返证据」污染成最坏值**，于是垫子够厚时也会判降档；待改（失败样本不参与「垫子够不够」的判据）。
- 内存：4K 单笔峰值从 31MB 升到 47MB（+50%），记录在案。
- alpha.5~alpha.13 里记的已知项仍未变。

---

## v3.1.0-alpha.13

**YouTube 的取流不再"整批收完才用"** —— 大响应边收边用、拿够就停；顺带修掉「起播就被自己降一档、还锁 90 秒」。

### 变更

- **SABR 响应改成流式读**（P11-217）。以前是"把整包读完才开始解析"，服务端一次推 25~65MB 时，播放器在 11~31 秒里拿不到任何一段（真机实测一笔 `64.95MB / 31073ms`，而 25 秒启动看门狗先把它整个重载掉了）。现在**边收边解、段一完成就交给播放器，拿够（请求段 + 一层余量）就停止读流**。同一场景实测：`38.49MB / 6498ms`，首帧明显前移。中途异常时**已经到手的段会留下**（以前是整批作废、颗粒无收）。
- **起播期只等"请求段本身"**（P11-218）。手选 2160p 的首笔实测从 `38.49MB / 6.5s` 降到 **`13.19MB / 3.2s`**；已开播后仍留一层余量（下一轮往返要时间，只拿一段会让缓冲在往返期间见底）。真机：点 2160p → **13.6 秒出画**，全场 0 stall。
- **修「起播就被自己降一档、还把中间档锁 90 秒」**（P11-220，来自 P11-219 的判据链复盘）。起播时"缓冲 = 0"是必然状态，却触发了水位急救降档，并顺手把该档 90 秒禁选 —— 后果是**中间层消失**：之后降档只能跨级跳（1080p→480p）、升档要多爬一级，用户看到"清晰度来回跳"。现在水位急救要求"本会话曾缓冲过"（零字节挂死这种独立证据不受影响）。真机复测：起播不再出现 `buffer-critical downgrade: bufS=0s`，整场只有升档、没有降档/冷却/跨级。

### 已知

- **4K 自动升档仍很难触发**（下一步做）：升档要求"缓冲 ≥ 30 秒"，而按需拉取让缓冲常驻 9~18 秒 —— 只有"刚收完一大笔"的尖峰才够，而那一刻 loader 停拉、没有评估点。**手动选 2160p 不受此限**（实测可正常起播）。计划：把带宽判据改成**按每笔请求记账**（应得/实得/有效时间/零回复），让"交付速率"不再被停拉空窗和慢样本扭曲，再把地板改成"覆盖两次本档往返"。
- pot-less 会话仍会概率性被服务端判 `status=3`（与 token、与形状无关），自动重载恢复。
- 判死后到播放器上抛错误之间还有约 30 秒的等待（媒体框架自己的重试节拍），待改。
- alpha.5~alpha.12 里记的已知项仍未变。

---

## v3.1.0-alpha.12

**YouTube 续播 / 切清晰度不再从片子开头重新拉** —— 一次 POST 回来的那几十 MB 里，不再有一半到全部是播放头之前的内容。

### 变更

- **续播与切档的首包带上「我播到哪了」**（P11-213 / P11-215 / P11-216）。真机证据：手动切 2160p（从 14620ms 处续播）时，服务端推回来的是 `seq=1,2,3,4`（全片开头 → 覆盖 0~21.6 秒、共 49.9MB），**其中只有 25.2MB 落在播放头之后**（日志里 `bufS=6.9` 正好对上）；续播到 301276ms 的那一场更极端，整包一点没用上。原因是 SABR 的**第一个请求**是 init/bootstrap，它的 `playerTimeMs` 按定义是 0 —— 等于告诉服务端「我在开头」。现在把「本次播放的续播位置」在建会话时种进去（TV 与移动端对称），init 请求带上真实位置。
  - 真机验证（dev.r2155）：首包推的段从 `seq=1,2,3,4` 变成 **`seq=3,4,5,6`**（正是含锚点的那一段），**首包字节 49.9MB → 7.99MB**。
  - 音视频两条轨各发一次 init，所以这个位置一直保留到「播放头第一次有效」为止 —— 否则音频那条会把位置用掉、视频那条又从头拉。
  - 只动 init 这一笔：中段请求本来就对齐（实测请求 `seg=72` → 推 `seq=72,73`），一行没碰。
- **修「首帧出来了却一直播不出」**（P11-210）。真机日志里有过一次：渲染了首帧，却**从未进 `READY`**（同场只有一个 ExoPlayer 实例、`onPlaybackStateChanged` 每次状态变化都打，8.2 秒里一次都没打），位置钉在 seek 落点一动不动 —— 那一帧只是 **seek 之后的 preroll 渲染**。看门狗据此把宽限从 25 秒档掉到 8 秒档，而开枪前 1.4 秒其实刚收到一笔 36.5MB。现在起播判据改用 `playerState=3(READY)`，不再拿「出没出首帧」当凭证；日志行同时打 `startup=` 与 `frame=` 两个字段。
- **切清晰度后的 WEB 会话不再回落「自铸 token」**（P11-208）。采集窗口（45 秒）内第二次建会话时，此前会把刚采到的材料丢掉、改用我们自己铸的 token —— 真机上那条路首笔必被服务端当占位级，**第 4 笔就整会话判死**（33 秒卡死 + 一次整场重载）。现在窗口内直接复用那份材料。真机验证：切 2160p 时复用 40.3 秒前的材料 → 首笔 `status=1` → 4K 正常起播。

### 已知

- **4K 起播仍可能在慢窗口里失败**（本轮未修）。真机实测那一笔响应最大 **64.95MB / 31 秒**（16Mbps），而启动看门狗是 25 秒 —— 问题不在「拉错了内容」，而在「一次收太多、收完才肯用」。下一步做**边收边解、拿够就停**。
- **单笔请求的超时上限仍是固定值**（饥饿档 ≥1440p 为 12 秒），会大于小缓冲场景下的可用缓冲（实测缓冲 6.9 秒），于是「挂一笔就等死」；待改成随缓冲余量收缩。
- pot-less 会话仍会概率性被服务端判 `status=3`（与 token 无关，见 docs/youtube-web-sabr.md §5.11.21）。
- alpha.5~alpha.11 里记的已知项仍未变。

---

## v3.1.0-alpha.11

**UP 页连续下翻时焦点不再突然跳回顶部** —— 上一版引入的「网格焦点记忆」在分页合并时反复抢焦的收尾修复。

### 变更

- **修「B站 UP 页连续下翻，焦点会突然上跳」**（P11-204）。真机日志（`logs_live_20261006_182944`，3.1.0-alpha.10，BRAVIA AE2）里症状有很干净的签名：一次访问中成对出现、间隔 140~190ms 的两行
  `grid-memory restore start: id=grid:space target=4 videos=30 → success`（入场恢复，正确）
  与 `grid-memory restore start: … videos=60/90/120/…`（**每翻一页都重来一次**，而此刻用户已经在第 115 张卡上，target 却恒为入场那第 4 张）。
  - **缺陷一**：恢复 effect 以「视频条数」为 key，而恢复目标取自组合期记住的固定值（永远指向入场卡）⇒ 之后每次分页合并都会再跑一遍恢复，把列表往入场卡拽。
  - **缺陷二**：真正的让位判据排在滚动**之后** ⇒ 那 140~190ms 里列表已经被滚到目标行（第 4 张在第 1 行，视口直接跳到顶部），后面的 abort 只挡住了请求焦点，**没挡住那次滚动**。而键盘输入标记一旦置位就再不回退，于是入场恢复之后的每次滚动都必然命中这条废路径。
  - **修法**：把让位判据提到滚动之前（新增日志 `grid-memory restore|relay abort(before-scroll)`）；主路径再加两道闸——本组合一旦有用户按键就不再碰列表、焦点确实落到目标卡才置「已恢复」标记（数据未就绪的 skip 不置闸，保留「数据到了再补一次」的原意）。
  - 本次**只动 TV 网格的这两处**，其它焦点路径、滚动与分页逻辑一律未变。

### 已知

- 本条**待真机验收**：UP 页连续下翻时不应再出现 `grid-memory restore start … videos=N`（N>30）这种分页触发的重复恢复，也不应出现「焦点突然上跳」；若用户自己按键后仍见恢复日志，则判据没挡住，需要再看早退点。
- **同源隐患（本轮刻意未改）**：管线 effect 同样以「视频条数」为 key、同样无条件滚动，只是 UP 页的恢复 index 会跟着当前卡实时解析、暂未复现；改动它会牵动网格主路径，留待真机证据再动。
- alpha.5~alpha.10 里记的已知项（编码分组/缓冲地板/顶档闸/档位基准待复测；频道页 4K 角标续翻、4K 整场重载修复待复测；转发、专栏动态不渲染、话题/@ 不可点等）仍未变。

---

## v3.1.0-alpha.10

**YouTube 4K 不再「看几分钟就整场重载一次」** —— 顺带让频道页的画质角标跟上更早的视频。

### 变更

- **修「4K 连着整场重载」**(P11-203)。真机日志里那 4 次重载**没有一次是播放器报错**,全部是本机看门狗开的枪(播放位置冻结 8 秒 → 自动重载)。逐个定位下来是两条各自独立的判据问题:
  - **带宽够 ≠ 供得上**。降档路径上有一道闸,判据是「平均带宽撑得住这一档 ⇒ 低水位只是排空/切轨,不必降档」。而 4K 档单次要下 10~40MB、往返 4.6~7.4 秒,实测交付 28~30Mbps 对着该档 25.5Mbps 只剩约一成余量 —— **平均带宽达标、水位却只有 3 秒**,下一段结构性来不及送到,这道闸却据此把 4K 钉住不让降,最后只能由 8 秒看门狗整场重载收场。现在这道闸多一条**交付节奏**判据:水位得容得下至少两次本档的实际往返耗时,否则照常降档。
  - **seek 之后的误杀**。SABR 源拖动进度条会从新位置重新取段,4K 那一段往返要 7.2 秒;这期间播放位置停在目标点不动,正好撞上 8 秒的「位置冻结」判据 —— 真机那次数据 16:22:10 已经到手,看门狗 16:22:11 开枪,**只差 1.7 秒**。现在 seek 之后有 15 秒宽限,期内改用起播阈值(25 秒)判定,不再把一次正常拖动判成挂死。
  - 本次**只动这两条判据**,升档/降档的其它门槛、系数、冷却时长一律未变。
- **频道页画质角标覆盖到更早的视频**(P11-201 第二轮)。此前角标来自 YouTube TV 客户端的频道页,而它首屏只给最新的一批视频,越往后越没有角标。现在发现这条列表**本身可以翻页**,于是按你滚到哪儿补到哪儿,单次最多翻 4 页,滚到更早的视频同样能看到「4K」胶囊。

### 已知

- 本条两项**待真机验收**。4K 那条重点看:`stall detected` 行应出现 `seekGrace=true`(seek 宽限生效)、`buffer-critical downgrade` 行应带 `roundTrip=`;4K 在位且往返耗时超过水位一半时**不应**再出现 `suppressed`,而应看到正常降档(`buffer-critical downgrade: 2160p → 1440p`);「4K ↔ 整场重载」的循环应消失。
- 频道页角标那条:日志 `getChannelVideos qualityBadges … matched=M page=P` 的 M 应随 P 增长;滚动到更早的视频也有 4K 胶囊。
- alpha.5~alpha.9 里记的已知项(编码分组/缓冲地板/顶档闸/档位基准待复测;转发、专栏动态不渲染、话题/@ 不可点等)仍未变。

---

## v3.1.0-alpha.9

**TV 端焦点更稳** —— 卡片开始「记住自己是谁」,列表被销毁重建或重排后,焦点回到**原来那张卡**。

### 变更

- **网格身份锚定**(P11-202)。此前 TV 的焦点恢复靠页面级存一个「稳定 key」+ 侧栏/播放器一串显式计数器触发,卡片本身不参与身份记忆:网格一被销毁,网格内部那份记忆就没了;每接一个新页面还得再穿一条恢复管线。现在新增一份挂在 AppShell 的**网格焦点记忆**,所有用共用视频网格的页面(推荐/动态/搜索/直播/UP 主页/YouTube 频道)一起受益。
  - 判据是「**网格自己发起过跳转、且焦点再没回到任何卡片**」,而不是「销毁前网格是否持有焦点」。后者在 Compose 里无法可靠判定:`hasFocus=false` 有三种成因(网格被销毁 / 焦点移到侧栏 / 覆盖层抢焦),后两者一个是「应该拒绝恢复」、一个是「应该恢复」,语义正好相反。
  - 显式恢复管线仍然是主路径。新机制**只在管线跑完仍没把焦点落到目标卡时接力补一刀**(慢布局把重试预算耗尽、焦点被头像抢走、或页面初焦把焦点落到了第 0 张卡)。用户一按方向键立刻让位,绝不抢焦。
- **修「动态页合并 YouTube 关注流后焦点落到别的卡」**。动态页的列表 key 里编了行下标,一旦重排必然失配、只能退回旧下标 —— 而旧下标上很可能已经是另一条视频。现在先按**不含下标的稳定身份**找,找不到才退回下标。
- **统一三份重复的「卡片身份」实现**,并补上原先算不出身份的类别:**图文/纯文字动态**(此前四个分支全落空、返回空串,等于永远锚不住)与**本地 YouTube 历史**(videoId 为空时用播放时刻作身份)。顺带修掉一个空列表时的下标越界异常。

### 已知

- 本条**待真机验收**。该恢复的场合应见 `grid-memory relay` → `success` 且紧随 `GAINED [<网格名>]`,全程不出现头像被自动确认(`avatar focused … openMyPage=true`);**不该恢复**的场合(侧栏切走再切回、切子 tab、侧栏重点击手动刷新、重新搜索)应见 `grid-memory clear: id=… reason=…` 且整轮没有恢复动作。日志 tag 仍是 `BiliMT:Focus`。
- **IPTV 分区天然不适用**:IPTV 卡片没有可用的稳定身份,行为与之前一致(从第 0 行开始),这是已知限制不是缺陷。
- alpha.5~alpha.8 里记的已知项(编码分组/缓冲地板/顶档闸/档位基准待复测;转发、专栏动态不渲染、话题/@ 不可点等)仍未变。

---

## v3.1.0-alpha.8

**修掉「清晰度一直停在 480p」** —— 自适应码率把「这一档要多少带宽」读错了数据源。

### 变更

- **档位门槛改用「实测交付码率」,不再信声明码率**(P11-200)。播放器给每一档标的「声明码率」,在拿不到媒体元数据时会**回落到 VBR 峰值**(不是平均值)。真机那个视频**全部 19 条轨道都命中了回落** ⇒ 整条清晰度梯子的「需求」都是峰值:720p 的 VP9 档声明 **8.24 Mbps**,而实际交付只有 **2.7 Mbps**(逐段字节复算:1.84MB ÷ 5.33 秒/段 = 2.76 Mbps)。后果两条同源:①升/降档判据按 8.24 Mbps 比,链路的 3.2~4.9 Mbps 永远「买不起」⇒ 钉死 480p;②「带宽撑得住就不降档」那道闸要求实测 ≥ 声明,峰值声明下这条**永远不成立**,闸等于不存在(33 秒缓冲也照降)。现在档位需求取 `min(声明, 实测交付码率)`:只降权不抬权、不叠余量、**实测证据不足时完全退回声明值(等同旧行为)**。所有闸的门槛系数、豁免和冷却时长一律未动。
- 顺带把顶档(4K)的持续带宽闸也换成同一基准,同样是峰值声明导致它按假数据判。
- 新增一次性日志 `tier need calibrated (P11-200)`,打印每档的声明值、实测值与校准结果,便于复测核对。

### 已知

- 本条**待真机复测**。判据:日志出现 `tier need calibrated (P11-200): itag302(720p) declared=8243818 meas≈2.7M → need≈2.7M(声明虚高 3.0×)`;不再出现「实测交付码率已经低于当前带宽、却仍被判买不起」的降档(形如 `downgrade 720p → 480p … est=3227K meas=2729K`);低水位防降档闸开始生效(`buffer-critical downgrade **suppressed**`)。
- 一个**刻意未做**的不对称:冷却「提前解除」判据仍按声明值(它回答的是「要不要给刚判失败的档翻案」,宁严勿松),与本条的放宽方向故意相反,免得刚失败的档立刻回爬。
- 另一个**刻意未做**:同高度的更省编码族仍被 P11-195 的天花板守卫挡着(见 alpha.7)—— 本轮只解决「同一档位判据读错数」,不碰编码分组。
- alpha.5~alpha.7 里记的已知项(编码分组/缓冲地板/顶档闸待复测;转发、专栏动态不渲染、话题/@ 不可点等)仍未变。

---

## v3.1.0-alpha.7

**修掉「一直停在 1080p、手动切 1440p 却没问题」** —— 这是 alpha.5「按编码分组」带进来的回归。

### 变更

- **清晰度不再被「换编码」这件事砍掉上限**(P11-195)。alpha.5 引入了「自适应码率只在同一编码组内升降档,换组必须是有理由的决定」,其中一条换组理由写的是「另一族在同一分辨率上有更省的档」。这条理由的本意是 4K 场景(同一 2160p,VP9 版要 22Mbps、AV1 版只要 12.4Mbps,换过去更扛得住),但「更省」在任何分辨率上都成立 —— 真机上它在一个 **480p** 档位上触发了(两个编码只差约 2%),而 **H.264 是唯一没有 1440p/2160p 的编码**。换过去之后,「同组优先」的规则只认 H.264 的档,**1440p 的 VP9/AV1 候选全被压住选不上** ⇒ 画面上限被硬砍到 1080p:日志里 10:23 起连续 **23 分钟**停在 1920x1080,而同段缓冲中位数 29 秒、最高 53 秒,带宽 27~43Mbps —— 缓冲和带宽都富余,纯粹是被这条规则挡住了。现在换组多一道**天花板守卫**:目标编码的上限低于当前编码的上限就不换(宁可在同一编码内升降档)。原型 4K 场景不受影响(VP9 与 AV1 的上限同为 2160p)。

### 已知

- 本条**待真机复测**。判据:不再出现「VP9 → H.264」这类**换到更低上限编码**的换组;若某次换组被守卫挡下,日志会打 `codec group switch held (ceiling guard, P11-195)`;画面上限不应再被换组砍掉(手动选档不受影响)。
- 一个**未做**的小瑕疵:那条换组理由只要求「更省」、不要求「明显更省」,所以 480p 差 2% 也仍会换来换去一次(白换一次解码器,但不会再砍上限)。要收紧就是加一条比例门槛。
- alpha.5/alpha.6 里记的已知项(编码分组与缓冲地板/顶档闸待复测;转发/专栏动态不渲染、话题/@ 不可点等)仍未变。

---

## v3.1.0-alpha.6

**电视端看 YouTube 时「看着看着突然自己重载」的两个根因修掉了(承接 alpha.5 的「按编码分组」)。**

### 变更

- **升到高清晰度之前必须先有缓冲**(P11-193)。真机上两次重载相隔只有 2 分 36 秒,形状一模一样:重载 → 起播 720p → 一两分钟内自己爬到 4K → 缓冲见底 → 8 秒判死、整场重载 → 重载后继续爬同一堵墙。根因是一条「起播第一爬免缓冲门槛」的豁免:它和门槛是「或者」的关系,而这类循环里自适应码率**从来不真正降档**(该降的那一枪被另一条带宽闸按掉了)⇒ 豁免**一直成立** ⇒ 只有 10 秒缓冲也批准升 4K;换档又把已下好的缓冲丢掉,4K 得从零拉(实测单笔 46MB 要 22.9 秒、25MB 要 26.4 秒)⇒ 8 秒看门狗必开枪。现在高档攀爬要求缓冲到位(地板随本场实际水位浮动,填够就放行,不是锁死),缓冲读数无效时一律不升。
- **让「持续带宽不够就别进 4K」这条闸真正生效**(P11-194)。这条闸本来就写着「4K 死亡行军防线」,但它一直没开过枪:判断「本场有没有 4K 档」时读的是轨列表里**第一档**的分辨率,而第一档实际是这一场会话的主档(720p/480p),于是恒为「没有 4K 档」;同一条闸里还有第二处按「第一档=最高码率」写的判断,同样落空。改成按真实高度判断后,实测供给没到位的 4K 试升会被拒(真机那场是持续供给 6.7Mbps、4K 档要 9.1Mbps),同时「刚重载过就 3 分钟内不许再爬 4K」这条保护也一并恢复。

### 已知

- alpha.5 的编码分组、alpha.6 这两条**都待真机复测**。判据:重载后一两分钟内不该再出现爬 4K;若被拦,日志应出现 `upshift held (buffer floor, P11-193)` 或 `top-tier gate refused (P11-194)`,并且要看到缓冲/持续带宽到位后才有下一次升档。
- **体感变化(有意为之)**:自动档进 4K 明显比以前难 —— 现在要求实测持续供给达到 4K 档需要的 1.1 倍(这台设备上 AV1 4K 约需 10Mbps、VP9 4K 约需 23Mbps),而以前只凭一个容易虚高的瞬时估计。手动在画质菜单里选 4K 不受影响。
- 还有一个已知但**未动**的洞:换档(含降档)时会把已下好的缓冲丢掉,新档第一个数据块落地前若超过 8 秒仍会被判死重载。这次没改看门狗,先观察。
- alpha.4/alpha.5 里记的已知项(焦点抢回待复测、转发/专栏动态不渲染、话题/@ 不可点、评论不含楼中楼等)仍未变。

---

## v3.1.0-alpha.5

**电视端看 YouTube 4K 视频时「清晰度在 4K 与 1440p 之间反复横跳、频繁卡顿、最后自动重载」修掉了。**

### 变更

- **自适应码率按「编码」分组,不再把「换个编码的同一分辨率」当成降档之外的免费选项**(P11-192)。现象是看 4K 视频时画面反复在 4K 与 1440p 之间切换、频繁卡顿,十几分钟后卡死并自动重载。真机日志(`FL8-Sw8PjJA`,14 分钟)显示:清晰度升到 4K → 缓冲被吃空、降到 1440p → 缓冲回满、又升回 4K,这样来回 **6 轮**,分辨率切换 **11 次**,最密的一段 **37 秒切了 4 次**;最后一轮升上 4K 后,那一段的请求**零字节挂了 40 秒**,看门狗才判定卡死并整场重载。根因不是带宽不够(同期实测吞吐 43~72 Mbps,1440p 档只需 11 Mbps):饥饿降档时给「刚降下来的那一档」加的 3 分钟冷却**只锁一个 itag**,而同分辨率的另一个编码版本(VP9 ↔ AV1)照常可选 —— 于是每次饥饿都顺手换了一次编码,而**换编码意味着解码器重建**,是最贵的一种切档(日志里两种编码的交替时刻与各自冷却到期时间逐一吻合)。改法是把 itag 按编码族分组,自适应码率平时**只在当前组内**升降档(组内换分辨率 = 同解码器,便宜);**换组变成一次独立、显式的决定**,只在当前组确实不合适时发生(该组在可选集合里一档都没有,或该组在 10 分钟内被判「扛不住」两次而另一组在同一分辨率上有更省的档),换出后原组冷却 3 分钟。选择逻辑用「同组优先」的排序而非硬性过滤,避免出现「本组没有这一档 ⇒ 无档可选 ⇒ 卡死不降」的死锁。

### 已知

- 本条已云编译通过,**待真机复测**。判据:不再出现「4K 的 VP9 被冷却后 19 秒内又升到 4K 的 AV1」这类同分辨率跨编码跳跃;若 VP9 反复扛不住,应只出现**一条**换组日志,此后分辨率切换全部落在同一编码内(4K↔1440p)。
- 顺带发现一处**未修**的判据缺陷:顶档保护(4K 的升档门槛、重载后 3 分钟禁爬 4K)用的是「解码组里第 0 档的分辨率是否 ≥ 4K」,而该组第 0 档实际是本会话的默认档(720p/480p)⇒ 这些保护在 Auto 起播的会话里**可能整场不生效**。已在 docs/youtube-sabr-abr-upshift-notes.md §38 记录,待单独一轮处理。
- alpha.4 里记的已知项(焦点抢回待复测、转发/专栏动态不渲染、话题/@ 不可点、评论不含楼中楼等)仍未变。

---

## v3.1.0-alpha.4

**电视端「正在看动态,人却突然被弹回设置页」修掉了;另一起播遇到会话被判死时不再白等 10 秒。**

### 变更

- **动态页不再无端丢焦跳「我的」页**(P11-191)。现象是:焦点在动态网格上,没按任何键,焦点突然消失,人被送到「我的」(=设置)页。真机日志抓到了指纹 —— 每次都紧跟 YouTube 关注流拉取完成之后 15 毫秒内,且中间没有任何按键。根因是动态首屏会把 YouTube 关注流并进 B站 动态流,一次性换掉整张列表并按时间重排;而电视端 4 列网格的**行身份由「这一行第一张卡的标识」决定**,重排后即使你聚焦的那张卡位置没变,只要同一行的第一张换了人,整行就会被列表控件销毁重建 ⇒ 焦点被清 ⇒ 落到布局里第一个可聚焦节点(左侧头像)⇒ 头像的「自动确认」立刻开「我的」页。三处一起改:①网格在列表被换新后,按视频标识把焦点抢回同一张卡(行首换人这一类此前完全没被兜住);②头像的「自动确认」只认「在侧栏里按方向键移过去」的焦点,被动落焦不再跳页;③首屏合并在途期间压住头像的自动确认,不再只压返回瞬间的 400 毫秒(那段窗口和真正的危险时刻完全错开)。
- **起播被会话判死时立即失败,不再白等 10 秒**(P11-190)。SABR 会话被服务端判定为 token 无效(状态 3)后,旧实现判死点本身是立即抛出的,但**后续请求还会照发** —— 播放器每次重试都先真发一笔 HTTP、再吃服务端 2 秒退避,连撞 10 秒才把错误上抛。改成在取段入口就判死。真机判据:起播遇状态 3 时应只见**一条**判死日志 + 一次会话回收,不再出现连续的重试与退避行。

### 已知

- 以上两条都已云编译通过,但**都待真机复测**:焦点那条的判据是「关注流拉取完成之后不再出现丢焦→落头像」,且列表真换行时应出现一条焦点抢回日志;SABR 那条的判据是重试与退避行消失。
- alpha.3 里记的已知项(转发/专栏动态不渲染、话题/@ 不可点、评论不含楼中楼等)仍未变。

---

## v3.1.0-alpha.3

**B站 动态流补齐「看大图 / 进详情 / 看评论」,YouTube 关注流不再淹没动态时间线;播放器 SABR 反复整场重载收口。** 两条线:①动态流这一版把官方客户端的点击行为补齐了 —— 点图片看大图、点卡片进详情、详情里能看评论(还顺带把图文表情和 YouTube 挤占时间线两件事一起修了);②播放器侧按真机日志把「同一视频反复整场重载」拆成三条独立缺陷修掉。

### 变更

- **点图文图片看大图**(P11-184)。全屏黑底、左右翻页、双击放大、双指缩放、放大后拖动、单击关闭;多图动态点右下角「+N」直接从第 4 张起开。自研实现,图片按屏宽取自 B站 CDN 的等比缩放版(不裁切)。
- **点卡片进动态详情页**(P11-185)。正文**不折叠**(列表卡是 6 行折叠)、图片可点开大图、转发/评论/点赞计数、底部一级评论(热门/最新可切、滚到底按游标续拉)。超长正文若被服务端截断会给一行提示。
- **图文动态评论区打通**(P11-185)。这条一共四层,每层都靠真机日志定位:端点(动态评论必须走 `x/v2/reply/wbi/main`,旧端点不吃动态类型)→ 加载闸门(此前一次请求都没发出去)→ 评论 oid(要用动态的 `comment_id_str`,不是动态 id,否则服务端回「啥都木有」)→ 参数/响应模型(已逐项对照参考实现)。
- **视频动态卡对齐官方版式**(P11-182)。补上 UP 的**动态正文**(此前只显示视频标题,动态文案整段丢失)、缩略图左下的**时长**与右下的**播放 / 弹幕**(图标 + 紧凑数字)、卡底的**转发 / 评论 / 点赞**计数行。
- **正文里的自定义表情(表情包)内联成小图**(P11-183),不再显示成 `[保佑]` 这类占位文字。
- **YouTube 关注流按「最早一条 B站 动态」截断**(P11-186)。此前 B站 动态翻到头之后,列表尾部会成片出现更旧的 YouTube 内容;现在以当前拉到的最早一条 B站 动态为界,后续翻页拉到更早的动态时边界随之后移,更旧的 YouTube 项才按时间穿插进来。
- **同一视频反复整场重载**(P11-188 / P11-189)。真机抓到 32 分钟内 9 次整场重载,拆成三条独立缺陷:水位急救降档的带宽闸只看虚高的估计值(实测未知被当成放行,552 次抑制里 534 次是「实测未知」)、早解判据把 stall 冷却顺手清掉(冷却实际只活 4~5 秒,ABR 立刻爬回最高档再饿死)、同一档反复撞墙缺少递增惩罚。修后同一设备 26 分钟内重载 3 次,抑制 552 → 3,真降档 9 → 12。

### 已知

- 动态流里**转发、专栏类型暂不渲染**(接口会返回,当前静默丢弃);正文里的话题 / @ / 网页链接暂不可点跳转。
- 动态详情的评论**不含楼中楼**(二级评论);超长正文的超出一段依赖服务端的截断版本。
- **TV 端**的动态流同样受益于 YouTube 截断,但其翻页仍是追加,边界不会随翻页后移。
- 播放器侧剩 3 次重载的真因都在**服务端供给层**(慢滴 32.9s、新轨零字节挂死 21.6s),不在决策层,另开一轮处理。

---

## v3.1.0-alpha.2

**B站 动态流补上一大块内容 + 播放器两处 ABR 缺口** —— 这一版两条线。①B站 动态页此前**一条图文动态都看不到**,原因不是接口不给,是我们自己在三处丢掉了(取数只请求视频类动态、解析只认视频/直播、模型也只有视频字段);现在图文动态可以正常显示,视频动态卡也照官方版式补齐了。②YouTube 播放器两条 ABR 缺口(连续重载不降档、挂死期间没有评估点)按真机日志修掉。

### 变更

- **B站 图文动态现在能看了**(P11-180 ~ P11-183)。此前动态页一条图文都没有:取数只请求视频类动态(服务端因此根本不返回图文)、解析只认视频/直播两种类型、数据模型也只有视频字段。这一版把三处都补上,并按官方版式做卡片:
  - 图文卡片:作者 + 正文(默认 6 行折叠,可展开)+ 图片九宫格(1 图整宽、2 图并排、3 张以上取前 3 张并在右下角标「+N」)+ 转发/评论/点赞计数;
  - 正文里的**自定义表情(表情包)内联成小图**渲染,不再显示成 `[保佑]` 这类占位文字;
  - 视频动态卡补齐官方版式的三处:UP 的**动态正文**(此前只显示视频标题,动态文案整段丢失)、缩略图左下角的**时长 + 播放 + 弹幕**(时长带底板,播放/弹幕为压在底部渐变上的纯文字)、卡底的**转发/评论/点赞**计数行。
- **UP 主页「粉丝/关注」恒显示 0**(P11-179)。真机日志抓到根因:打开 UP 主页时同一秒会发出三四个 space 接口请求,B站 频控回 `-799 请求过于频繁`;而这一路的"重试"只是换个签名密钥后 **65ms** 就再发一次(等于没有退避),于是资料请求整体失败,页面把统计静默显示成 0(TV 端「粉丝:0 关注:0」、移动端「粉丝 0」)。修:退避策略统一收口并补上 `-799`,且统计接口成功时不再被连坐丢弃。
- **YouTube 连续重载且不降档**(P11-177)。真机日志显示每次升档后,水位急救降档会被一条恒真的带宽判据挡住,只剩超时看门狗把整场重来,于是 60~90 秒重载一轮。修:判据改看「实测吞吐 + 余量」。真机复测:全天看门狗仅触发 1 次,降档路径多次正常开火。
- **YouTube 挂死期间没有任何评估点**(P11-178)。满缓冲排空的那 40 多秒里播放器阻塞在取段调用上,既没有评估点、挂死证据又被之后的成功样本抹平,只能等看门狗重载。修:把静默挂死按轨道记成独立证据喂给 ABR,冷却目标档改记「饿死瞬间正在播的那一档」。

### 已知

- **图文动态的「转发」「专栏」类型暂不渲染**(接口会返回,当前静默丢弃,转发在样本里约占一成);正文里的话题 / @ / 网页链接暂不可点跳转。
- **「点图看大图」与「点卡片进详情页」尚未实现** —— 按官方客户端的点击行为对齐是下一步。
- P11-178(挂死证据进 ABR)与 P11-179(UP 主页统计)待真机复测;P11-177 已真机复测通过;图文动态相关改动已在真机逐条复测(九宫格「+N」角标、表情内联、覆盖行、计数行)。

---

## v3.1.0-alpha.1

**焦点、重载、备份三件事一起收口** —— 这一版的主线是你连报的三个体验问题:从播放列表起播后返回焦点会丢、YouTube 高画质播放中途反复重载、WebDAV 备份要连试很多次才成功。三个问题都拿到了真机日志、定位到具体机制并做了修复;其中焦点那条改到了根上(数据结构层面),不再只是补丁。

### 变更

- **从播放列表起播、返回后不再丢焦点,也不再重新加载列表**(P11-171 / P11-172 / P11-175)。真机日志显示完整链条:起播瞬间详情页整页被卸载 → 返回时列表是空的、必须重新拉取 → 那段时间里既没有可聚焦的行,焦点还会落到左侧头像并**直接把用户送进「我的」页**。本版三层修:①返回时先把焦点落在「返回」按钮上,不再出现整页无焦点;②恢复期间不再让头像抢走焦点(此前只有部分返回路径做了这层保护);③**把列表数据提到播放器之上存活** —— 返回时列表与翻页进度原样还原,不再重新加载,焦点直接回到你起播的那一行。
- **YouTube 播放中途反复重载**(P11-173)。真机日志里两场同签名:播放器在突发测速的鼓励下从 720p 一路爬到 1440p,而链路实际撑不住(单笔请求要 20 秒以上),缓冲耗尽 → 看门狗把整场重来 → 重来后又爬回同一档。本版按三个方向修:①**重载后给「刚上过的那一档」加 90 秒冷却**(此前只有最高档有此保护),不再重载后 40~90 秒内又爬回同一堵墙;②**缓冲见底时把请求上限收紧到 8 秒**(而非 18 秒),让播放器在缓冲耗尽之前先降档自救,而不是等看门狗把整场重载;③**起播档与显示对齐设置里的「起播画质」**(此前网页取流路用「默认画质上限」,默认不限时会把会话绑到 2160p,屏幕显示 2160p 而实际在放 720p)。
- **WebDAV 备份「连不上服务器,连试很多次才成功」**(P11-174 / P11-176)。日志一上线就给出答案:那台服务器空闲后**第一笔请求要 15 秒以上**才回(边缘/源站冷启),而探测只有 8 秒一档 —— 冷启时必败,手动重试撞上「已经热了」的一次才成。本版:①探测改三档 8s → 15s → 25s,一次操作内足以熬过冷启;②**App 启动时后台先替你把连接热好**(仅已配置时),把冷启挪出你按键那一刻 —— 真机实测第一档 3.6 秒即通;③探测层补上逐次日志(此前这一层完全没有日志,失败无迹可查),并把「405 也算可达」纳入判定(部分 WebDAV 服务器拒绝对目录发起 GET)。

### 进展与已知问题

- **待你验证**:播放列表起播 → 返回那条路径,改动后**我这边还没有拿到真机日志**,请复测确认(期望:不再出现重新加载、焦点回到起播那一行;日志应出现 `playlist-detail restore … confirmed=true rows=[N]`)。
- **未修**:焦点落到左侧头像后 autoConfirm 直接打开「我的」页 —— 本版只在「有恢复在身」时抑制(已覆盖所有返回路径);你主动用方向键把焦点移到头像上时,仍会按你的设置自动打开「我的」页。
- **未解**:重载循环里「ABR 被突发测速拉高」这一环仍在(缓冲健康闸按你的决定本轮未做);另外「单笔响应 10~30MB 且客户端整包读取」这条(疑似重载的更深层原因)**只完成了取证方案**,未实施。
- **未证实**:是否存在「一次返回被处理成两级」的迟到返回事件 —— 本轮新增的日志尚未在真机上取到对应样本。

## v3.0.13-alpha.25

**画质不再乱掉** —— 上一版把续播打通之后,反馈集中在另一类症状上:画质会莫名其妙掉到最低档,而且**掉下去就回不来**。这一版连着修了三个不同的原因,并且都拿到了真机回归;另外移动端频道页补上了此前缺失的会员角标。

### 变更

- **开字幕会掉到 144p**(P11-164)。开关字幕会让播放器重新选一次档,而重选时的「初始档」取的是列表最后一个 —— 也就是**最低档**。现在记住当前正在播的档,重选时先回到它。这个问题不只字幕能触发:任何一次选档重建都会踩到,字幕只是最常见的那个。
- **暂停一会儿之后砸到 144p**(P11-167)。暂停时不再拉流,这段空白被带宽估计当成了「网络一个字节都收不到」,于是判定带宽归零、直落最低档。现在把这类长时间的「需求性空闲」(暂停、切后台)与真正的「供给不足」区分开:前者不计入带宽估计。
- **带宽明明够,画质却钉在低档**(P11-168)。这条最隐蔽:播放器升到高画质的那一刻缓冲水位偏低(满缓冲主动停拉的正常排空段),被「水位急救降档」误当成告急,于是**降回去、并把高档禁用 90 秒**;此后每一轮升档都撞同一堵墙。现在给这个急救降档加了一道带宽闸 —— **当前带宽连这一档的码率都撑得住时,不开这一枪**。真饿(带宽确实低于当前档码率)时照旧降档。
- **移动端频道页、UP 空间投稿列表补会员角标**(P11-169)。会员专属视频的角标数据一直是好的,只是这两处的视频行**从来没画过角标**(同一页的 Shorts/直播 tab 和 TV 端都有)。现在复用首页卡那枚粉底胶囊,贴在封面右上角,与全 App 其余位置样式一致。
- **修一次约 99 秒的静默卡顿**(P11-162)。逐行核对了 FreeTube 的实现,补上三处缺失的超时(其中最长的一处是自己代发请求时没设连接/读取超时,阻塞读把线程占满,连兜底都没法触发)。
- **慢启动时不再白等 18 秒**(P11-166)。「首包偶发十几秒一个字节都不发」时,原来会等到 18 秒上限才切断重试;实测这种停顿**重试只要 4 秒就能成功**,所以把「多久没有新字节」的阈值收到 8 秒 —— 停顿 8 秒就立刻重发。
- **内部**:采集到的「冷启占位令牌」不再被兜底路径放行进入会话(P11-165)。

### 进展与已知问题

- **真机回归(带宽闸)**:连续一场约 3 分钟,视频轨**只升降一次**(720p → 1080p)并稳定在 1080p;全程**零降档、零门禁、零卡顿、零重载、零报错**;那唯一一次水位急救降档被带宽闸挡下 —— 正是它没被降档,才没有触发 90 秒禁用,升档随后顺利完成。上一版遗留的「上不去」到此消失。
- **仍未验证的一侧**:目前的证据只覆盖「该挡时挡得住」。**弱网下「真饿时该挡不挡」还没有取到证据**,需要在低带宽场次复测。
- **上一版承诺的「起播并行化」已回退**(P11-161)。实测 3 场里只有 1 场成功、并出现协程作用域被提前取消的报错,整笔回退;起播提速改由上面那条「静默超时 8 秒」拿回一部分。
- **起播仍偏慢**(承接上一版):借令牌环节约 17.7 秒,是下一轮的主要目标。
- 本次回归场的清晰度天花板是 **1080p**(服务端该场只提供 6 个高度);1440p/2160p 的路径状态与上一版结论一致,不在本版改动范围内。

## v3.0.13-alpha.24

**「继续观看」也能用自己搭的会话播了** —— 接着上一版那条线收尾。上一版让 YouTube 改走我们自己搭的会话(实测连续播 **13 分 24 秒**、1080p);这一版补上**续播**,并修掉两个「放弃得太早」的判据和一个「上限形同虚设」的配置问题。

### 变更

- **续播失败之一:把好页当坏页**(P11-158)。借令牌前要先在一个隐藏浏览器里打开 watch 页。实测那次页面**其实已经完整加载**(82 万字节),但「8 秒内没收到页面完成信号」就被判成空白页丢弃;而同机成功的那一次,页面完成信号是 **8.1 秒**才来的 —— **差 0.1 秒**。现在改成**看证据**:文档不是空的就继续等,不再只凭「时间到没到」判死。
- **续播失败之二:只肯等 6 秒**(P11-159)。页面放**前贴片广告**时只发「占位令牌」,真令牌要等内容起播才铸出来。原实现「拿到占位令牌后再等 6 秒」就放弃,而实测真令牌是在 **8.5 秒**后出现的 —— **差 2.5 秒就漏掉**。现在改为**等满本轮采集窗口**(窗口本身有预算上限,不会无限等)。
- **修「上限形同虚设」**(P11-160)。播放请求走的是通用网络配置(15 秒超时,那是给小接口定的),导致我们给播放设的「按清晰度 18 秒 / 40 秒」上限**根本轮不到生效**:服务端偶发慢启动时(正常首包 3.5~7.2 秒,慢的时候 16.5 秒一个字节都没发),请求会在 15 秒被切断、整个会话重建。现在把播放请求的超时与那个上限对齐。

### 进展与已知问题

- **实测结果**:连续续播 3 场,**2 场直接成功、1 场偶发失败后自动重试成功**;服务端校验 `status=1` ×32、被拒 **0** 次,末笔画质升到 **1080p / 1440p**。新播那边(上一版)是连播 13 分 24 秒。
- **起播仍偏慢**:续播实测约 **51 秒**才出画面(其中借令牌 17.7 秒,前面还有约 22 秒的准备)。下一版做并行化。
- **仍未根治**:vp9 系清晰度的「真实平均码率」需要在抓取层补算(取内容长度÷时长)。
- 降档/升档偶有摆动(上一版处理过的「画面定住」那条线的邻居问题),与本版改动无关。
- **本版同时包含**并行会话的设置页改动。

## v3.0.13-alpha.23

**「自己搭一条 YouTube 会话」这条路真正打通了**。真机实测:连续播放 **13 分 24 秒**、服务端校验 **108 次全部通过**、281 个分段、**零卡顿零重载**,画质正常升到 **1080p**。此前同一套链路每个视频只能撑十几秒就被服务端要求换令牌。

### 变更

- **YouTube 的播放令牌改成「借页面自己铸的那一枚」**(P11-156)。根因是**令牌的来源不对**:我们一直用**自己铸造**的令牌,而服务端始终把它当"临时占位"处理(实测第一笔请求就被降级),于是十几秒后彻底拒绝;而**页面自己铸造**的那一枚(真机实测 88 字节)一直被接受。历史数据也一致 —— 能长时间播放的那几次,用的都是页面铸的令牌。
  现在:**会话本身仍是我们自己的**(所以服务端会供给**我们要的清晰度**,不会像"整份借用浏览器那次会话"那样只给少数几档),**只把播放令牌换成页面铸的那一枚**。
- **借不到就退回原路,失败仍立刻让位**(P11-156)。采集没拿到真令牌时,回落成自己铸的令牌(与改动前行为一致);任何一次失败都立刻切到 NewPipe 主链 —— 不会出现"连试多条路线、期间一直不能播"的情况。

### 进展与已知问题

- **起播多花约 20 秒**。借令牌前要先在一个隐藏浏览器里打开 watch 页、等播放器把令牌铸出来;首次尝试实测会撞上"空白页"而被判超时,重建后重试才成功(两次页面就绪实测都在 **~8 秒**,而放弃阈值也正好是 **8 秒**,卡在边界上)。下一轮专门处理。
- **仍未根治**:vp9 系清晰度的「真实平均码率」仍需在抓取层补算(取内容长度÷时长),属单独一轮。
- 降档/升档偶有摆动(alpha.22 处理过的「画面定住」那条线的邻居问题),与本版改动无关。
- **本版同时包含**并行会话的设置页改动。

## v3.0.13-alpha.22

**修「看着看着画面定住、声音还在」**。真机实测:画面定住 **33 秒**直到手动退出,而声音一直在放。三条原因叠在一起,这一版全部处理。

### 变更

- **清晰度升档不再跳到「喂不动」的档**(P11-153)。「缓冲满就试探升档」这条机制**凭缓冲满就放行**,这次跳到了一个**远超实测容量**的档(它自报 18.6 Mbps,而实测容量只有 ~9 Mbps)——切过去之后数据喂不动,而旧档已缓冲的视频又被丢弃 ⇒ 画面定格、声音靠自己的缓冲继续。现在**试探升档不得超实测容量的 1.5 倍**。
- **挂死时的等待时间缩短**(P11-153)。单个请求原本有 **40 秒**上限(那是给 4K 大段留的余量),于是低清晰度请求也要白等 40 秒才切走 —— 你就是在这个窗口里退出的。现在 **1080p 及以下收紧到 18 秒**,1440p/4K 仍保留 40 秒(大段本来就可能传很久)。
- **修「有些清晰度的声明码率是假的」**(P11-153)。部分清晰度(vp9 系)拿不到真实的平均码率,于是**回落成了 VBR 峰值**——实测:144p 报 4.7 Mbps、720p60 报 **18.6**、2160p 报 **71.6**(真值约 0.1 / 2~3 / 25)。选档与升档全部建立在这份假数据上,这正是上面那条跳档的土壤。本版:①**升档后的带宽基准改为按实测容量夹住**,不再锚到失真的声明值;②给这类回落**加了一行诊断日志**,以便把范围查清后从根上补算。

### 进展与已知问题

- **仍未根治**:vp9 系清晰度的「真实平均码率」需要在抓取层补算(取内容长度÷时长),属于单独一轮;本版先止血并留下证据(日志里会明确列出哪些清晰度回落成了峰值)。
- **仍未解决**:WEB-SABR 仍不能作为日常主路(能真播约 17 秒后被服务端要求新令牌);默认已是「单次尝试 + 失败即让位主链」,不影响观看。
- **本版同时包含**并行会话的设置页改动。

## v3.0.13-alpha.21

**修「画面清楚、播放稳定,但清晰度就是上不去」**。真机实测:视频本身有 **1080p / 1440p / 2160p** 可选,带宽也足够(实测 3.8~5.3 Mbps,而 1080p 只需 3.0),缓冲甚至堆到 **43~49 秒** —— 画面却**全程停在 720p**,怎么都不升。

### 变更

- **「只在服务端给过的档位里选」这条约束改为只对采集会话生效**(P11-152)。这条约束原本是为「用采集材料建的会话」设计的 —— 那种会话服务端**只提供浏览器当时选中的档位**,所以要收窄候选。但它此前被套用到**所有**会话,而普通会话服务端点播是**要什么给什么**:于是候选集合永远只剩「已经请求过的那一档」——
  **我们不去请求 1080p ⇒ 服务端也就不推它 ⇒ 集合永远不变 ⇒ 死锁在 720p**(手机端此前「停在 144p 不回升」同源)。现在普通会话恢复自由升档,采集会话仍按老规矩收窄。
- 附带一次编译修复(把「是否采集会话」改由工厂闭包传入 —— 该字段在选择器内部不可见)。

### 进展与已知问题

- **背景**:这条约束是本轮为「采集会话」加的(见 alpha.19 之前那条线),属于**为 A 场景造的约束被静默套到 B 场景**的典型 —— 它的死法看起来不像 bug(播放稳定、只是永远低档),所以拖到现在才被你看出来。
- **仍未解决**:WEB-SABR 仍不能作为日常主路(能真播约 17 秒后被服务端要求新令牌);默认已是「单次尝试 + 失败即让位主链」,不影响观看。

## v3.0.13-alpha.20

**修「清晰度被钉在最低档、怎么都不回升」**。实测现象很明确:缓冲一直有 **25~28 秒**(网络完全够),画面却在约 2 分钟里一直停在 **144p**。

### 变更

- **降档后的「冷却」不再一刀切 180 秒,而是按原因定时长**(P11-151)。原来只要发生一次降档,就把刚离开的那个清晰度**锁 180 秒**,而且**不区分原因** —— 拖动进度、切换来源、会话重建这些操作造成的降档,也被当成「这个清晰度扛不住」的证据。于是掉下去之后就再也升不回来。现在:**只有真正的供给不足**(带宽确实不够)才记长冷却(**180 秒 → 90 秒**);**拖动/手动选档**引起的降档只锁 **20 秒**。
- **缓冲恢复后提前解除冷却**(P11-151):缓冲回到 **20 秒以上**、且实测带宽超过该清晰度的声明码率(×1.1)时,**立即解除**该档冷却(不再死等),日志会打 `cooldown cleared early: …`。
- **每次降档多打一行原因**(P11-151):清晰度从哪到哪、当时的带宽/持续带宽/缓冲、是否被锁、是否刚拖动过 —— 便于继续定位剩余的档位问题。

### 进展与已知问题

- **背景**:这三处属于「降档护栏」的既有机制(快小样本过滤、滑行豁免、降档冷却)之一 —— 前两道实测工作正常(42 秒的空窗里豁免了 33 秒),**问题出在第三道的触发条件过宽、惩罚期过长**;本版只改这一道,不动带宽统计口径(那条经多轮调校,待新日志证据再动)。
- **仍未解决**:WEB-SABR 仍不能作为日常主路(能真播约 17 秒后被服务端要求新令牌);默认已是「单次尝试 + 失败即让位主链」,不影响观看。

## v3.0.13-alpha.19

**把「为取证而改的行为」全部收回开关里**:上一版为了让四条候选路线做对照,把轮换装在了默认路径上 —— 实测发现**每条会话都能建起来、但约 20 秒后会被服务端判死,而且不让位给能播的主链**,导致整场看不到画面。本版默认恢复「单次尝试、失败立刻让位」,**几秒内就能看到画面**;需要对照取证时,开发构建里把开关打开即可。

### 变更

- **对照实验收进默认关闭的开关**(P11-150)。默认:WEB-SABR 只试一次(我们自己的会话 + 自铸令牌,约 2.6 秒、不做采集),失败**立刻**让位给能播的主链;开发构建把开关打开才会依次轮换四条路线。
- **不再回落到已淘汰的令牌来源**(P11-149)。移动端令牌铸造器还没产出时,此前会退回使用桌面挑战链的令牌 —— 实测那个组合会让播放器判定「不可播放」。现在最多等 6 秒,等不到就直接跳过这条路线。
- **采集只拿到「占位令牌」时不再白跑第二次采集**(P11-149):实测白烧 36 秒,而结果一样(仍然只有占位令牌)。
- **四条路线失败时打一行汇总**(P11-149),便于从日志判读。

### 进展与已知问题

- **WEB-SABR 现状(诚实交代)**:它**能真播** —— 实测约 **17 秒**、每笔响应 **100% 可用**、视频与音频两条轨都送到了解码器;但服务端在约 **29 秒**处就会要求一枚它认可的令牌,而我们手上没有(自己铸的被拒;采集腿当天两次尝试都没采到真令牌)。**所以 WEB-SABR 仍不能作为日常播放主路** —— 失败后会立刻换到能播的主链(主链实测 `status=1`、零错误、媒体段 100% 可用)。
- **仍待解决**:如何取得一枚服务端认可的令牌(社区结论指向「铸造时的网页上下文」)。按计划这条线再给 ≤2 个构建,**拿不到「零 `status=3` 且连续播放 >60 秒」就降级为可选档**,精力转回主链与画质/起播。
- **本版同时包含**并行的 TV 改动:YouTube 设置折叠组改成二级面板 + 焦点修复。

## v3.0.13-alpha.18

**这一版修 TV 端设置页的遥控器焦点问题**:在设置里上下选择时会突然「丢焦点」—— 焦点框消失、方向键全部没反应,列表深处的 WebDAV「备份」行因此按不到、弹窗里也选不中任何项。

### 变更

- **修掉「上下一跳就丢焦点」**(P11-148)。设置列表滚动到目标行后,只在下一帧就去抢焦点,而 LazyColumn 里**滚出屏幕的行根本没有被创建**,那一刻抢焦点必然落空;同时原来持焦点的行又被这次滚动回收掉了,于是整个界面**没有任何控件持有焦点**,方向键自然全部失灵。现在改成:先确认目标行真的画出来,再抢焦点,并**按帧重试**;万一仍然抢不到,就把焦点交给旁边一个**确实可见**的行 —— 不再留「无人持有焦点」的状态。
- **同一个毛病在 5 个设置弹窗里一并修掉**(P11-148):WebDAV 配置 / IPTV 源 / TVBox 源 / Piped / 备份还原选择。弹窗刚打开时若第一次抢焦点落空,整个弹窗的方向键就全哑(表现为「无法在 TV 上勾选要备份的项目」),现在会重试到拿到焦点为止。
- **日志补全**:设置页从此有明确的焦点落点轨迹(`BiliMT:Settings` 选行日志,外加焦点诊断里新增的 `[settings]` 区域标签),下次真机若仍丢焦点,日志能直接分出「焦点彻底丢光」还是「焦点跑到别处」。

### 进展与已知问题

- **本版结论由代码判读得出**(本机取不到 TV 日志,近期日志全是移动端),**待真机验证**:一路按 ↓ 应能到 WebDAV「备份」并在弹窗内勾选 + 确认。若仍丢焦点,请把 `BiliMT:Settings` 那几行(尤其 `focus retry exhausted` / `focus fallback`)发回来。
- 「YouTube 设置」折叠分组(P11-131)本身没有错:它只是把散落各处的 YouTube 项并成一个 10 行大块,让原本偶发的跨屏跳转变成日常操作,从而把这个潜伏已久的缺陷放大成必现;本版修的是那个缺陷本身。

## v3.0.13-alpha.17

**这一版是 WEB-SABR 的「对照取证版」**:把四条可能的路线放进同一个包里轮换,让一次真机测试就能分出哪条能通;顺带修掉一个**从没生效过**的选档约束和一个**会挡住后三条路线**的闸门。

### 变更

- **起播选档改为服从「服务端实际会提供的档位」**(P11-146)。此前有一条「只在服务端真会推的档位里选」的约束,但它只在中途生效,**起播那一刻会被「起播锁」夹回一个服务端根本不提供的档位** —— 于是第一笔请求就要一个永远不会来的档,首帧永远等不到,锁也永远不松(结构性死锁)。现在起播锁也服从那份档位表。
- **「选档推动」加了核验**(P11-146):给采集页推清晰度这件事此前注入得太早(那一刻播放器还没起播,日志里读出来是 `unknown`),现在会在 4 秒后**再读一次**,能真正判出「推上去了没有」。
- **修掉一条会挡住对照实验的闸门**(P11-147):WEB-SABR 一旦运行时报错就会给该视频打上「不再重试」的标记,导致对照实验的后三条路线**一次都轮不到**。现在改成:四条路线各给一次机会,都试过之后才恢复「失败即永久让位」。

### 进展与已知问题

- **本版是取证版,行为上刻意多试**:同一个视频反复重试会依次走四条路线(其中两条需要先采集,各等 9~40 秒)。**日常观看不受影响**:任一路线失败都会自动换到能播的路线(alpha.11 起)。
- **实测确认(本版相关)**:「我们自铸的令牌」已被服务端当占位处理,四次复现无例外;而**采集页铸的那枚令牌**在当天早先几轮里拿到过正常状态并真正播放过(两场分别 35 / 115 个媒体块)。本版把「采集页令牌 + 我们自己的会话」也列为一条路线。
- **仍未通**:WEB-SABR 尚未打通;当前能播靠的是 NewPipe 主链(实测 `status=1`、零错误、媒体段 100% 可用)。
- **历史结论修正**:文档里「令牌与播放无关」这条旧结论已标注推翻 —— 它是在「刷新令牌时编码有 bug」的时期得出的,今天的数据与它相反。

## v3.0.13-alpha.16

**这一版是「取证版」**:把两条可疑路线放进同一个构建里对照跑,并加厚日志,好让一次真机测试就能读出结论。

### 变更

- **同一视频内自动对照两条会话路线**(P11-144):同一个视频第一次播放走「采集材料建会话」,被判定失败重试时改走「我们自己的会话」,如此轮换 —— 于是**同一视频、同一网络、相隔数十秒**就能拿到两条路线的同条件对比,不必再拿不同场次的日志拼结论。
- **服务端提示「需要更新播放令牌」时不再换令牌**(P11-144)。此前一收到该提示就把令牌换成新铸的一枚;实测换成的那枚**紧接着就被服务端判为无效**,整个会话随之报废。现在改为**保留当前令牌继续用**,并在日志里记下「刻意不刷新」与令牌年龄 —— 这样下一笔请求的结果就能把「换令牌才是祸首」与「提示本身等于终止」两种情况分开。
- **日志加厚**:每笔响应新增一行摘要(我们请求的档位 / 服务端真正给的档位 / 可用字节),请求日志新增令牌年龄;这两样把「格式对不上」与「令牌不被接受」两类问题在日志里一眼分开。

### 进展与已知问题

- **上一版结论保持**:用自己的会话播能拿到我们的档位与真实媒体段(两条轨都送到解码器),而用采集材料建的会话两个媒体块都拿不到。
- **代价(刻意)**:对照轮换意味着每个视频第一次播放会先走采集路线(要吃 9~40 秒采集,且大概率失败),重试后才走自己的会话。
- **仍未修**:程序自己铸的令牌呈「每次变长」的异常形态(实测 +65 字节/次,涨到 1300+ 字节),且铸造时缺少网页原生上下文 —— 这两条已有明确修法方向(重建铸造环境 + 补上下文),下一版处理。

## v3.0.13-alpha.15

**「用自己的会话播」这条路第一次真正跑通** —— 播放质量与起播速度同时改善。本版把此前充当播放来源的「采集回来的会话材料」整段停用:实测它只提供浏览器当时自己选的那两档(我们的档从头到尾拿不到),而**我们自己的会话提供的就是我们要的档**。

### 变更

- **不再采集、不再用采集材料建会话,播放一律走我们自己的会话**(P11-143)。同一场实测对比:用采集材料建的会话**一个可用媒体块都拿不到**(服务端重复回同一条数据 6 次 / 12 次,全部被丢弃),而自己的会话拿到 **14 个媒体块**、播放器进入 **READY** 并正常出画(720p),音频也正常(4 个音频块)。
- **起播明显变快**:自己的会话从开始到就绪实测 **约 2.6 秒**;采集流程每场要 **9.5 秒以上**(有时 30 秒+)。采集停用后这段时间直接省掉。

### 进展与已知问题

- **上一版(令牌解码)在真机确认生效**:刷新日志回到正确的解码比例(如 `88B → 154B`),整场「令牌无效」判决 **0 次**;本版跑通的自造会话全程 `status=3` **0 次**、`Playback error` **0 次**、无重载。
- **这条弯路的原因已定案**:「用自己的会话播」此前被判死的现象,根源是我们自己刷新令牌时的编码 bug(alpha.13 修掉)—— 于是才绕去用采集材料;现在前提消失,采集停用。
- **仍未动**:① 应用启动时仍会预热采集用的 WebView(实测 3~15 秒),采集停用后它已是纯开销,下轮摘除;② 程序铸出的令牌仍呈「占位形态」(字节数每次 +65 增长、首字节固定),不是签名令牌,单独跟进。
- **WEB-SABR 仍作为可选档**;失败时会自动换到能播的路线(alpha.11 起),日常观看不受影响。

## v3.0.13-alpha.14

**上一版修掉的「令牌被判无效」已确认生效**;这一版处理它暴露出来的下一层问题 —— 采集回来的会话材料**只提供浏览器当时自己选的那两档**,而我们固定要另外两档,两边永远对不上,会话每次都在 20 秒内被判废。本版让「只采到占位令牌」的采集结果**直接作废**,把播放交回**我们自己的会话**(它提供的才是我们要的档位)。

### 变更

- **采集结果只拿到「占位令牌」时不再使用**(P11-142)。网页在选定档位之前会先发一个**占位令牌**(实测 10 字节);等不到真令牌(实测 88 字节)时,此前会把这份占位结果当会话材料用掉 —— 后果有两个:① 服务端全程回「等待验证」(实测一场 114 次),永远进不了正常状态;② 更关键的是它**顶掉了我们自己那条路**(用材料建的会话只提供浏览器那一场绑定的档位)。现在这种结果直接丢弃,播放改用**我们自己的会话**。

### 进展与已知问题

- **上一版修复已确认生效**:服务端的「令牌无效」判决从 22 次降到 **0 次**,令牌刷新日志也回到正确的编码比例(如 `468B → 349B`,恰好 3/4 = 已解码)。
- **用材料建的会话仍有一个未解问题**:即便拿到**真令牌**的材料,它提供的档位仍是浏览器那一场绑定的 —— 实测一场里视频数据正常到达(1.7MB + 3.8MB)、服务端状态也正常,但**我们的音频档从头到尾没有被提供过**,最终仍被判废。本版先绕开它(改用我们自己的会话),材料会话的档位对齐留到下一轮。
- **代价**:丢弃占位材料后,程序会**再试一次采集**,然后才回落到自己的会话 —— 起播大约多 6 秒。
- **采集到的令牌本身还有一个待查问题**:程序自己铸出来的令牌呈「占位形态」(刷新日志里字节数单调增长 `154 → … → 1324`,每次 +65,首字节恒为同一值并带自增计数),不是签名过的真令牌。这条单独跟进。
- **WEB-SABR 仍不作为日常播放主路**;会话被判死时会自动换到能播的路线(alpha.11 起)。

## v3.0.13-alpha.13

**找到「能播,但每隔一阵子就重载一次」的真凶**:服务端要求更新播放令牌时,我们**把令牌的文本形式当成了令牌本身**发出去 —— 服务端必然判它无效,于是整场会话被处决。本版修掉这一处,并把它收敛成唯一入口,防止再分叉。

### 变更

- **令牌更新改为「先解码、再发送」**(P11-141)。服务端要求更新令牌时(会话内状态 `status=2`),我们换上去的那枚令牌此前是**原样的文本**(实测日志里「208 字节」正好等于「208 个字符」—— 完全没有解码),而正确形态是解码后的**字节**。会话**创建**时早就是这么做的,**只有刷新这条路径漏了**:于是服务端每要求刷新一次,我们就把一枚本来能用的令牌换成必被拒的字节,紧接着的每个请求都被判「令牌无效」,会话一路走到死(重载)。
- **刷新日志带上更新前后的字节数**(形如 `120B → 88B`),「有没有解码」从此在日志里一眼可判 —— 这正是本轮判读的依据,也留给下一轮当验收判据。

### 进展与已知问题

- **本轮排除掉一个此前的主要怀疑**:刷新用的令牌铸造器与首次铸造是**同一个实例、没有重建**,访客标识也相同 ⇒ 不是「用另一套身份铸令牌」,问题纯粹出在编码。
- **同一份日志留下三项未修的问题,下轮处理**:①采集材料所建的会话只提供「浏览器当时自己选的那两档」格式(实测两分钟内 275 次被丢弃的格式全是它们),而我们固定要另外两档 ⇒ 两边永远对不上;②「跟着服务端实际提供的档位选档」这一策略会被**起播期的锁档**夹回固定档位,等于从未生效;③采集材料所建的会话在**音频**侧也无法满足我们(材料只供一种音频格式)。反面证据同时拿到:用**我们自己的**会话地址 + 采集来的令牌,格式是正常供的 ⇒ 问题在会话地址(服务端按采集那一场绑定格式供流),不在令牌。
- **WEB-SABR 仍不作为日常播放主路**;会话被判死时会自动换到能播的路线(alpha.11 起),日常观看不受影响。

## v3.0.13-alpha.12

**把 WEB-SABR 会话的「身份与形状」整体对齐到采集回来的浏览器材料**(P11-140)。这一版不改变外观,但它把 WEB-SABR 从「服务端直接判我们不合法」推进到「只剩一个具体缺口」,并首次拿到了**决定性证据**说明后续该往哪走。

### 变更

- **WEB-SABR 会话的身份与形状改为「以采集材料为准」**。此前我们用自己的身份字段去发这个会话,而服务端认定它不合法(每个请求都回「令牌无效」)。现在把采集到的浏览器原始请求里的**身份信息**与**能力/偏好字段**原样带过去 —— 于是**静态部分与浏览器逐字段一致**,而我们没建模的那十来个字段也不必猜(原样透传)。
- **进度与计时仍由我们给当前值**。材料是「采集那一刻」的快照,照抄等于向服务端谎报播放进度;真实客户端也会推进这些值。所以:身份/能力/偏好以材料为准,播放进度/计时以当前值为准,而**播放器实际要播的清晰度**仍由我们决定(照抄材料的选定档会引发重载,已有实测)。
- **「选了哪些轨」的两个字段(轨道类型位、音轨 id)归属修正**:它们属于「请求语义」而不是「身份/偏好」,本版拿回由我们自己填 —— 上一版把它们一并交给材料是分类错了。

### 进展与已知问题

- **服务端判决已升级(关键进展)**:同一视频、同一形态,从 `InvalidPoToken`(身份被判无效、会话直接死)变成 `sabr.no_audio_selected`(一个明确的语义错误)。也就是说**身份与形状这一层已经通过**,剩下的是一个具体缺口。本版已针对该缺口修正了字段归属,待真机验证。
- **判别实验首次拿到结论**:把「浏览器亲手产生、服务端已回 200」的那份材料经我们的通道原样重放,得到 `status=1` + 完整媒体段(755KB)。⇒ **材料是好的,差异在我们自己的会话构造** —— 这直接说明「继续逐字段对齐」是正确方向,不必去动会话轮换或身份这条更重的杠杆。
- **WEB-SABR 目前仍不能直接播**;但会话被判死时会自动换到能播的路线(alpha.11 起),实测同一场靠兜底正常播放 20 段,所以日常观看不受影响。
- **取证工具修了两处**(仅影响日志):我们自己的请求体日志此前被系统单行长度上限截断(丢掉的正好是**身份段**),采集回来的浏览器请求体内容此前**根本没进日志**(只有长度)—— 两处都改为分段输出,「我们的请求 vs 浏览器的请求」逐字段对比才第一次成立。**这份对比正是本轮定位的依据。**
- 历史遗留不变:升档预取本身仍未生效(其副作用已在 alpha.9 止住);移动端播放器不读「默认播放倍速」。

## v3.0.13-alpha.11

**WEB-SABR 失败一次即自动换到能播的路线**;并补齐了「把 WEB-SABR 做通」所需的取证工具 —— 借它跑出了首个双方字节对比,定位到首要嫌疑:**采集回来的材料是 MWEB 身份,而我们的会话是 WEB 身份**(令牌与身份不同源)。

### 变更

- **WEB 会话被服务端拒时,自动换到能播的路线**(P11-138)。此前「WEB-SABR 优先」档下若服务端把会话判死(每个请求都回 `status=3` 令牌无效),程序会**反复重建同一种注定失败的会话**,直到试满重试次数 —— 实测一次 5 个会话、0 个可用分段,表现就是「完全播不了」。现在这种「建起来了但每笔请求都被拒」的失败会被记住,下次直接跳过 WEB-SABR 走 pot-less 主路(实测可播),**不必再手动去设置里切**。
- **取证工具补齐三处**(P11-139):①我们自己的请求体日志此前**被系统单行长度上限截断**(丢掉的正好是请求体最后那段**身份信息**),改为分段输出;②**采集回来的浏览器请求体内容此前根本没进日志**(只有长度),补上对称的分段输出 —— 有了这两样,"我们的请求 vs 浏览器的请求"逐字段对比才第一次成立;③那条「把浏览器材料原样重放、看服务端是否接受」的判别实验此前只在特定失败分支里跑,现在挂到了必然会经过的位置。

### 已知问题

- **WEB-SABR 仍然播不了,但原因首次被定位到字节层**:对比同一份日志里的双方请求体,我们与浏览器在**客户端身份**上不一致 —— 浏览器(采集来源)是 **MWEB**(`clientName=2`、带 `deviceMake/deviceModel`、URL 里 `c=MWEB`),我们的会话是 **WEB**(`clientName=1`、4 字段 clientInfo、URL 里 `c=WEB`)。也就是说,**浏览器那枚令牌是在 MWEB 身份下铸的,我们却以 WEB 身份使用它**,服务端判为无效。这正是文档里早先记下的残留(当时那轮还能通过,所以被判为「不是判据」);现在有字节证据,它升为首要嫌疑。对齐方案已定,但按既有警告**必须连同请求体形状一起改**(身份与形状是耦合的),单开一轮验证。
- **升档预取本身仍未生效**(历史遗留):它要回来的数据仍会被丢弃,「切档命中缓存」未达成;alpha.9 起已止住它抢占响应的副作用。
- **移动端播放器不读「默认播放倍速」**:`MobilePlayerScreen` 把起播倍速写死 1.0x,单独跟进修复。

## v3.0.13-alpha.10

**上一版(alpha.9)的预取撤销没生效** —— 真机复测发现它挂在了故障时**根本不会被走到**的那条路上。本版把它搬到真正会走到的地方,并补上丢弃流量的取证。

### 变更

- **预取改为「一发现没拿到数据就撤销」(P11-137)**。alpha.9 的撤销挂在"取下一块数据"的入口上,但故障发生时加载器正卡在**重试同一个分段**的循环里,那个入口**一次都不会被调用**(实测 32 秒里只有 1 次),于是整场没打出一条撤销日志、暴风照旧:一次 12 次重试、每次白下约 7.6MB(合计 ≈91MB),缓冲从 29.5 秒被吃空到 5.8 秒,卡顿 2.6 秒。现在撤销挂在**每一笔重试都会经过**的位置:**只要本次响应里没有我们要的分段,立刻撤销预取** —— 下一笔重试就能把分段拿回来,不必干等 30 秒窗口自然过期(那之前每笔都在白下 8MB)。
- **新增诊断:被丢弃的流量取证**。日志会打出 `discarded media: XB of YB (itags=[…])` —— 量化每笔响应里"下载完又整段丢掉"的字节量,用来决定带宽统计口径要不要跟着改。**本版只观测,不改口径。**
- **诊断可读性三项**:播放状态日志补上状态名(`playerState=3(READY)` 而不是只打数字 —— 这正是之前复盘读反、把正常播放当成卡死窗口的原因);两个重试预算的日志分开喊名并带上限(此前都写 "counter reset",分不清清的是哪一个)。

### 已知问题

- **升档预取本身仍未生效**:它要回来的数据依然会被整段丢弃(格式不在"当前播放的格式"里),「切档命中缓存、不必现拉」这个目标仍未达成。本版依旧只是止住它抢占响应的副作用。**若这次真机复测仍不能止住,按既定决策直接删掉预取**(把带宽还给正在播放的清晰度),升档维持现拉(720→1080 约 2.9s、1080→1440 约 6.6s、1440→2160 约 14.3s)。
- **移动端播放器不读「默认播放倍速」**:`MobilePlayerScreen` 把起播倍速写死 1.0x,该设置在移动端一直失效,单独跟进修复。
- **服务端偶发改推其它清晰度 / 跳过所请求的分段**:这条仍未处理,与预取是两回事(见 docs §34.3 / §34.4)。

## v3.0.13-alpha.9

**修「无效流量」根因**:升档预取会占用服务端响应的预算,把正在播放的清晰度的数据挤掉(实测一次白下 8MB 又整段丢弃、连续 25~33 秒拿不到画面)。本次让预取在缓冲变薄时立即撤销。

### 变更

- **预取在缓冲变薄时立即撤销**(P11-136)。此前的预取窗口只看一次:进入时缓冲够厚(≥20 秒)就开启,之后 30 秒内每个请求都会向服务端点名索要「下一档」的数据,哪怕缓冲已经塌到 0。真机两场实测的后果是:**服务端照办**(每个响应约 **7.87MB 全是下一档的数据**),而当前只认正在播放的格式,于是整段丢弃 —— 更糟的是响应预算被这些数据占满,**当次真正需要的分段挤不进来**,连着 6 次重试、每次再下 8MB,最后服务端会话被重置、重来一遍。两场「连续 32.8 秒 / 25 秒零可用画面」的时间窗与预取窗口**逐帧吻合**。现在进入线仍是 20 秒,但缓冲跌破 **15 秒**就立即撤销,不再与正在播放的清晰度抢响应预算。
- **本版的两次卡顿与上一版无关**:上面那两次「零可用画面」窗口的起因就是本次修的预取抢占(上一版 alpha.8 已修掉降档级联自己把缓冲吃干的那次卡顿)。

### 已知问题

- **升档预取本身仍未生效**:它向服务端要回来的数据目前会被白名单整段丢弃(格式不在「当前播放的格式」里),所以「切档命中缓存、不必现拉」这个目标还没达成 —— 实测候选档是 1080p 而缓存内容也对不上同分辨率的其它变体。本次只是先止住它抢占响应的副作用;让它真正生效(白名单放行 + 候选档与实际升档目标对齐)在下一轮验证。
- **升档代价仍是现拉**:720→1080 约 2.9s、1080→1440 约 6.6s、1440→2160 约 14.3s。
- **移动端播放器不读「默认播放倍速」**:`MobilePlayerScreen` 把起播倍速写死 1.0x,该设置在移动端一直失效,单独跟进修复。
- **服务端偶发改推其它清晰度 / 跳过所请求的分段**:这仍是上面那类「零可用画面」的诱因之一(本次修的是我们自己的预取抢占,服务端行为本身仍未处理)。

## v3.0.13-alpha.8

**播放稳定性三项**:ABR 水位急救「一次冻结只降一档」(P11-135)、移动端补回 stall 看门狗 + SABR 请求整调用超时(P11-134)、YouTube 解码器拆成自己的值域(含 VP9)+ 梯子锚点跟随(P11-133)。

### 变更

- **ABR:一段饥饿只降一档**(P11-135)。真机实测:缓冲漏干复播时水位只剩 **5.8 秒**,而 ABR 在接下来 **5.7 秒的正常播放**里连做了 **4 次降档**(720p→480p→360p→240p→144p)——每次切档要 1.5~3.4 秒拉新档首个数据、期间不放任何画面,于是仅剩的 5.8 秒被三次纯开销切档吃光,**6 秒后再次卡住(3.48 秒)**;落到 144p 后更是 **112 秒**再也升不回去,而带宽、持续带宽、缓冲水位全部远超上一档的门槛(缓冲峰值 34.8s、多次 ≥30s)。原因有二:①水位急救的「仍在下漏」判据每次评估重新判一遍、且**没有降档后宽限**,同一段饥饿被算了四次账;②级联沿途把 720p/480p/360p/240p 逐档各记一笔 180 秒冷却,而升档只允许逐级爬,下一级(240p)被锁住等于**唯一出口被封 180 秒**。现在同一段饥饿只降一档,水位回到阈值以上才允许下一次;真饿仍由带宽估计通道兜底逐级下探,不受影响。真机已验:降一档后即打出「suppressed」不再级联,该次切档耗时 2.855 秒、被水位覆盖,**切换前后均未卡顿**。
- **服务端要求的退避不计入带宽统计**(P11-135)。服务端有时会要求客户端等待(如 2 秒)后再请求,这段等待此前被当成「链路没供上数据」计入带宽估计,把估计值往下拽(实测 23752K→17926K→13836K)。现改为原样剔除,既不算供给损失也不算需求空闲。
- **移动端补回 stall 看门狗 + SABR 请求整调用超时**(P11-134)。此前移动端遇到「请求发出去既不返回也不报错」的挂死时,三条兜底(报错重试、看门狗、请求超时)一条都不会触发,播放会一直冻着直到手动退出(实测冻了 54 秒)。现补回与 TV 端同阈值的看门狗(卡顿 8 秒 / 起播 25 秒 / 视频冻结 12 秒),并给 SABR 请求加 40 秒整调用上限。
- **YouTube 解码器拆成自己的值域**(P11-133)。此前 YouTube 与 B站 共用同一套解码器选项,而 YouTube 大量使用 **VP9**——旧选项里根本没有 VP9。现 YouTube 有独立的解码器菜单(自动 / VP9 / AV1 / H.264),选中的解码器会同时决定升档时走哪一族轨道(整场不跨族切换,避免切档撞解码器重建卡顿)。**H.265 从 YouTube 菜单移除**:实测本应用的 YouTube 身份从不收到 HEVC 轨道,留着等于挂一个永远无效的项;B站 侧不受影响。
- **升级兼容**:存量用户此前选过的 H.264 / AV1 会原样映射到新的 YouTube 解码器设置,不会因换菜单而降级成「自动」。

### 已知问题

- **升档预加载(P11-130)仍未生效**:候选档只写进了请求的候选列表第二位,服务端每个响应只推主格式,升档仍是现拉(720→1080 约 2.9s、1080→1440 约 6.6s、1440→2160 约 14.3s)。继续跟进。
- **服务端偶发改推其它清晰度 / 跳过所请求的分段,数据被整段丢弃**:实测播放中请求某个视频分段时,服务端改推了**另一个清晰度**的数据(或干脆不给这个分段),而白名单只认已选中的轨道,于是每次完整下载约 8MB 后整段丢弃——**32.8 秒**拿不到可用视频数据(这是上面第一项那次卡顿的起因),另一次同样形态卡了 4.8 秒。本轮改动不会阻止第一次降档(那是正确反应),只让它止步一档;服务端行为本身待单独处理。
- **移动端播放器不读「默认播放倍速」**:`MobilePlayerScreen` 把起播倍速写死 1.0x,该设置在移动端一直失效,单独跟进修复。

## v3.0.13-alpha.7

**设置页新增「YouTube 设置」折叠分组 + 解码器/默认倍速拆成 B站·YouTube 两份**(P11-131)；另含 WEB-SABR 全移动身份、起播锁高、清晰度菜单、升档预加载四项 YouTube 侧改动(P11-127 ~ P11-130)。

### 变更

- **设置页：新增「YouTube 设置」可折叠一级分组**(TV + 移动端同款)。此前 YouTube 项散在两处——TV 端 2 项在「播放设置」、5 项在「YouTube 内容」节；移动端 3 项在「播放设置」、3 项埋在「YouTube SABR 实验」折叠区。现全部收拢为一个分组：默认画质、起步画质、默认倍速、解码器、频道管理、内容地区、Piped 实例、启用 Piped 后端、播放优先级。TV 端默认**展开**(折叠若组头焦点异常会让整组不可达)，移动端沿用既有惯例默认**折叠**。
- **解码器、默认播放倍速各拆成两份独立值**。此前 B站 与 YouTube 共用一个值，改一边影响另一边。现 YouTube 有自己的一份，**首次改动前沿用旧的共享值**——升级后不碰设置的话观感与之前完全一致，在 YouTube 那两行动过一次之后才各自独立。
- **清晰度菜单只列分辨率**(P11-129)：SABR 路径按 height 去重(同一分辨率下的多个 codec / 帧率变体合并成一项)，标签只留 `1080p` 这样的分辨率；同一分辨率用哪条轨由「YouTube 解码器」设置决定。
- **起播档锁高搬进选轨内部**(P11-128)：消除「松 cap 必重建」——此前调整画质上限会重建样本队列并整丢约 1.16s。
- **升档预加载**(P11-130)：在当前请求里带上「下一档候选」，请服务端把它的 init 与段一起推回来缓存，目标是切档那一刻直接命中缓存、不再现拉。
- **WEB-SABR 转全移动自洽身份**(P11-127)：采集页与 `/player` 统一走移动 UA(Android WebView 改不了 Client Hints，伪装桌面必然自相矛盾)，会话恒用移动 clientInfo，token 换移动 minter，并重新启用 status=2 的同步 token 刷新；harvest 优先取带真 token 的 SABR POST，冷启桩(10B)只作兜底。

### 已知问题

- **升档预加载(P11-130)真机取证显示未生效**：候选档只写进了请求的 `preferredVideoFormatIds` 第二位，服务端每个响应只推主格式、不推候选档(日志里候选 itag 只出现在 prefetch 那三行本身，零 FORMAT_INIT / 零 MEDIA_HEADER)。升档仍是冷启动现拉，实测 720→1080 约 2.9s、1080→1440 约 6.6s、1440→2160 约 14.3s，与改动前的构建同档。该场播放因缓冲够深没出现可见卡顿，但机制本身未生效，继续跟进。
- **移动端播放器不读「默认播放倍速」**：`MobilePlayerScreen` 把起播倍速写死 1.0x，从未消费该设置——移动端这一项一直是失效的。本次只保证新拆的两份设置口径一致(都失效)，单独跟进修复。
- **解码器「自动」的偏好顺序在两个平台不一致**：B站 侧为 AV1 > H.265 > H.264(界面描述即此)，YouTube 侧实际为 H.264 > VP9 > AV1 > H.265。新版为 YouTube 单列了描述文案，B站 那句未动。

## v3.0.13-alpha.6

**TV 播放器 UI 全面对齐官方客户端 + 三源底栏统一**(P11-124)

### 变更
- **B站 播放器版式重排**(对齐官方客户端):①**顶部三行**——标题(28sp、最多 2 行)→ 元信息单行(`UP主 · 播放量 · 弹幕数 · 点赞 · 收藏 · 投币 · 发布于 <时间>`,以 ` · ` 串联、值为 0 的项整项跳过、超长直接裁掉)→ **动作行**(点赞 / 收藏 / 投币 / 稍后再看 / 评论;图标 + 文字、**不带计数**——计数在上一行);三连由此**从底栏搬走**。②**底栏重排**——最左是倍速文案 `1.0x`,其后一排**裸图标**(UP主页 / 画面旋转 / 刷新 / 字幕 / 弹幕开关 / 播放序列 / 播放列表 / 相关视频 / 画质 / 设置),按内容宽紧挨、整行靠左;右下角的「在看 / 弹幕 / 画质」状态文案整块去掉。③**焦点扩成三级**:控制行 ⟷ 进度条 ⟷ 顶部动作行(↑ 逐级向上、↓ 逐级回),任何时刻只有一处高亮。
- **底栏新增三个入口**:「**刷新**」(重新解析并重载当前视频,**保持当前播放点**)、「**画面旋转**」(按一次顺时针 +90°:0→90→180→270,旋转后画面**铺满整屏**)、「**播放序列**」(列表播放 / 单视频循环两态,图标 `repeat` / `repeat_one` 按状态切换)。
  - 旋转踩过一个硬坑:**Android 的 SurfaceView 不支持旋转变换**(只吃尺寸/位置变化,180° 同样无效)——这是「按下没反应」的根因。修法:旋转态改由 **TextureView** 承载(`PlayerView` 的 `surface_type` 只能从 XML 传,故新增 `res/layout/view_player_texture.xml`),并改由**视图自己的 `View.rotation`** 驱动(Compose 的 `graphicsLayer` 在这条链上根本落不下去);0° 时仍回默认 SurfaceView,不牺牲默认播放性能。
  - 单视频循环用 `REPEAT_MODE_ONE`,并在 prepare 完成后**重设一次**(刷新 / 切清晰度 / 切音轨都会重建会话,不重设会丢态);循环时播完链路(下一 P / 自动推荐 / 播完退出)被显式挡掉。
- **画质显示改成文字 `HD`、字幕改成 CC 图标**(未选字幕轨时图标压暗;真实档位与当前字幕轨改由无障碍描述承载);**暂停图标从屏幕正中挪到右下角**。
- **YouTube 底栏对齐同一套**(11 项:`1.0x | UP主页 | 画面旋转 | 刷新 | 字幕 | 播放序列 | 播放列表 | 相关视频 | 评论 | HD | 设置`;YouTube 无弹幕故没有弹幕开关,评论留在底栏);**影视库(TVBox)/ IPTV / 红果 统一为 8 项**(`1.0x | 画面旋转 | 刷新 | 播放序列 | 播放列表 | 相关视频 | HD | 设置`——去掉 UP主页与字幕:这三个源没有 UP 信息、多数视频也无字幕轨;字幕仍可从设置面板进)。三份项集**显式维护**,不再受枚举声明顺序影响(顺带修掉「倍速文案排到设置之后」的顺序错位)。
- **清理**:删掉旧底栏那套渲染(`PlayerBottomOverlay` / 玻璃方块按钮 / 状态文案 / `TvProgressBar` 等,净约 -480 行,均全仓确认 0 引用);「在看」在线人数的**空转轮询**(状态 / job / 定时器 / 接口调用)整条清除——它已无消费者,数据源保留在仓库未接回;直播人气是另一条路,未动。

### 真机判据
- B站:顶部三行齐全(标题 2 行 / 元信息 / 动作行),底栏 11 项且 `1.0x` 在最左、右下无状态文案;↑ 从控制行走到进度条再到动作行,动作行内 ←→ 移动、OK 触发(点赞直投 / 投币弹确认 / 收藏夹 / 稍后再看 / 评论),↓ 逐级退回。
- 旋转:按一下顺时针 90°,再按 180 / 270 / 0;旋转后铺满整屏(只看得到源中间约 1/3 横条,这是「铺满」的必然裁切);旋转态下弹幕 / 控制层 / seek 预览**不跟转**。
- 播放序列:切到单视频循环后播完应循环,不跳下一 P、不自动推荐、不自动退出。
- YouTube 与影视库 / IPTV / 红果:底栏项集与顺序如上,旋转 / 刷新 / 播放序列在它们上面同样可用;焦点为两级(无顶部动作行)。
- 「在看」在线人数在点播播放器任何源都不再出现。

## v3.0.13-alpha.5

**移动端「会员」角标对齐 TV + 自定义播放列表补角标**(P11-121)

### 变更
- **新增共用组件 `SourceBadge`**:BiliPink 粉底圆角胶囊 + 白粗体,对应 TV `VideoCard` 的 `VideoBadge`。此前 TV 与移动端的源角标各写各的、无共用组件,移动端三处是各自内联的裸 `Text`(位置与样式都不一致)。
- **封面卡片角标改右上**(`MobileVideoCard` 紧凑卡 + 动态卡):原先贴**左上且是裸白字、无底色**,压在亮色封面上看不清;现贴右上、粉底胶囊。首页/推荐/搜索/动态/收藏/历史/直播/稍后再看/离线/相关视频等所有走 `MobileVideoCard` 的出口一并生效。
- **在线播放列表详情行**:角标左上 → **右上**;「已看完」右上 → **左下**(已看完时不画进度条,左下本就空着,右下仍留给时长)。原先「右上撞车所以退到左上」的约束就此解掉。
- **自定义播放列表详情行补角标**:这是用户报的「播放列表里不显示会员角标」——该行封面 `Box` 里**从来没有写过 badge 渲染**(只有进度条 + 已看完)。现补上右上角标;**编辑模式自动隐藏**(右上让位给既有的「✕ 移除」按钮)。
- **播放器「播放列表后续」行补角标**:YouTube 播放器「简介」Tab 里这段单列缩略图行原先是裸 `AsyncImage`,整块无任何角标;从自定义播放列表起播时它显示的正是列表内容,一并补上。
- **直播角标 `LiveBadge` 按用户选择保持左上**(TV 的直播角标走 `VideoBadge` 在右上,此地两端仍不一致,如需统一可后续再改)。
- 真机判据:会员专属视频在卡片/在线播放列表/自定义播放列表上角标均应在**右上**且为**粉底胶囊**;自定义播放列表进编辑模式角标消失、退出恢复;已看完的列表行角标在**左下**,不与右下时长重叠。

## v3.0.13-alpha.4

**音轨可切 + 字幕覆盖三条取流路**(P11-119~119e / P11-120)

### 变更
- **音轨切换打通全链**(P11-119/119c):此前只有 WEB-SABR 路消费 `preferredAudioTrackId`,而 SABR 主链(默认「SABR 优先」档走的正是它)签名里**根本没有 request** ⇒ 点选音轨毫无变化;现 WEB-SABR / NewPipe 主链 / Piped 三路 + 缓存会话复用全部消费偏好。
- **修「恒播英语配音」**(P11-119b):原声轨判定过去是拿 **base64 串**做 `acont=original` 子串匹配(恒不命中 → 永远落列表第一条 = 英语配音轨),改为**解 xtags proto**(`acont`/`lang`);缓存复用判据补 **xtags**(多音轨视频各轨共用同一 itag,只比 itag 会把切轨判成「无变化」直接跳过)。
- **TV 端音轨面板**(P11-119):仅多音轨视频出现,镜像清晰度面板。
- **字幕回归**(P11-120):P11-73 整块下线后改**懒加载**挂载——每条字幕轨 `enableLazyLoadingWithSingleTrack`(prepare 期零读取、未选中不发请求)+ 独立 5s/8s 短超时 client + 失败即弃 + 默认关闭,字幕任何网络问题都**够不到主源**;TV(设置弹层)与移动端(播放器设置)补字幕 UI,含「人工 vs 自动生成(asr)」同语言重轨区分。
- **TTML 须改写 vtt**(P11-120b):NewPipe 给的是 **TTML/XML** URL,须改写 `fmt=vtt`,否则 media3 抛 `Expected WEBVTT` 把该轨静默 disable(用户视角「有选项没效果」)。
- **字幕覆盖三条取流路**(P11-119d):WEB-SABR 从 WEB `/player` 的 `captions` 取轨(该路不调 `getInfo`,此前无字幕入口)、DASH 兜底两个出口(自合成/远程 MPD)带上 NewPipe 字幕、NewPipe 字幕构造抽成共用函数。
- **WEB 字幕补 pot**(P11-119e):WEB 的 `captionTracks` 带 **`exp=xpe`**(PO token 灰度标记),**不带 `pot` 时 `/api/timedtext` 回空 200**,按 yt-dlp 补 `potc=1&pot=&c=WEB`(与既有的「缺签名=空 200」症状相同、根因不同)。
- **harvest 两条重载链**(P11-118g):去重改 45s 时间窗(重载后能重新采集)、会话默认档一律走阶梯默认档(对齐播放器实际选档)。
- 真机判据:`WEB-SABR audio switch:` / `subtitleTracks(N)` 与 `NewPipe SABR audio switch:` 均按预期出现。

## v3.0.13-alpha.3

**WEB-SABR 打通(harvest 形态)**(P11-118)

### 变更
- **路线转向**(P11-118):15 轮「原生对齐」全部落空后,按 FreeTube 源码审计转**「材料」路线**——WEB 会话逐请求 `status=2` nag → 第 4 个响应必升 `status=3` 处决,身份 / 请求体 / 时间语义 / VM / token 字节全试过。
- **真机 replay 实证**:浏览器亲手产出的 SABR 材料(**sabrUrl + body + 原 cpn**)经我们的 OkHttp 原样重放即得 `status=1` + 完整媒体段(761KB/1.4MB),且「补 / 不补 Cookie+visitor」两种传输形态结果完全相同 ⇒ **nag 差异只在材料,不在身份/传输**。
- **接成会话来源**:取回 alpha.61 的 `YoutubeSabrHarvester`(**未改一行**)+ 新增 `SabrSession.fromSabrBytes` 直收字节(消除退役代码 STANDARD 编码 → 现在 URL_SAFE 解码的 base64 往返损坏)+ 有材料时跳过 n-decrypt 与自造 cpn 注入。
- 真机 r1958:`USING HARVEST MATERIAL` → `status=1 ×6`、**零 status=3、零 Playback error**、16~19Mbps 在流。
- **同批修复**:采集完 `about:blank` 硬停(修「退出后音频仍在响」「视频没加载出来」)、采集页强制静音、status=2 不再重铸 token(对齐 FreeTube)、桌面身份首次真正上线(`uaOverride` + `/att/get` 同源——14 轮里声称做过、实际从未上线)、poToken 按 FreeTube `base64ToU8` 解码、harvest 冷启动就地重试。
- **同批并入的可播性修复**(本 tag 提交范围内):
  - **降级链闭环**(P11-99/99b/99c):RELOAD → fast-fail → source error → onPlayerError 自动重试(独立预算 3 次)→ 死循环守卫跳过 SABR → 自合成 DASH 兜底;DASH 直链 403 时标记并自动降级 HLS。
  - **会员专属视频不再过滤**(P11-100):展示进 feed 并打「会员」角标;播放列表详情页视频行补源角标渲染(TV 右上/移动端左上;移动端已于 alpha.5 统一改为右上粉底胶囊,P11-121)。
  - **bufferedRanges 截断到请求段**(P11-111):PipePipe `Track.bufferedThrough=next-1` 同款,预取缓存不上报;真机判读截断生效、会话寿命 5s→30s。
  - **播放优先级新增 WEB-SABR 档**(P11-114):`YoutubeDeliveryPriority` 增 WEB-SABR 选项(SABR / DASH / WEB-SABR 三档,两端设置 UI 自动枚举,4 语言描述更新)。
- **已知待完善**:①选定档落阶梯默认(720p)——body 的 formatId 字段搬家(`bodyFields=1:204B 5:1318B 19:72B`,选择在字段 1 子消息里),待 dump 子字段;②起播延迟 = harvest 12~40s(仅 `WebSabr 优先` 档/兜底触发,默认档不受影响)。详见 `docs/youtube-web-sabr.md`。

## v3.0.13-alpha.2

**频道页/播放列表详情页返回丢焦根治 + 网格 D-pad 导航修复**(P11-98/98b/98c)

### 变更
- **返回丢焦根治**(P11-98):onBack 分支补播放列表详情层(此前误归频道层,详情页冷重组无恢复焦点丢)+ 详情页新增 restore 机制(离开前落点 hoist 跨播放存活,scroll 定位+等布局+重试)+ 频道播放列表网格 restore 对齐 TvVideoGrid 完整防御(单发加固)。
- **网格 D-pad 边界逃逸**(P11-98b):网格顶行↑/首列← 边界回调失败时吞键不漏默认遍历(曾逃到 sidebar avatar 误开「我的主页」),↓ 末行 fall-through 保留。
- **网格 ↑ 焦点转移卡顿**(P11-98c):按帧重试修「按多次才挪一格」(滚动后目标行未组合单发 requestFocus 必败)+ 频道 follow chip 顶行↑吞键防逃逸。
- **按键级日志**:TvVideoGrid 加 grid-key 按键级日志,焦点问题可精确定位到键。
- 真机验证:restore 链路三处秒成,←→↓ 导航正常。

## v3.0.13-alpha.1

**SABR 续播「满缓冲黑屏死锁」根治**(P11-96)

### 变更
- **根因**(P11-96):media3 1.10 新增 initial-discontinuity 协议,续播点落在段中间时 ChunkSampleStream 锁死 readData 等待 period 消费,而 LibreTube(1.9.2)移植的 SabrMediaPeriod 消费逻辑残缺(early-return 只消费第一个流 + 评估推迟竞态)→ 满缓冲 52s、解码器不喂帧、永不 READY。
- **修**:完整适配协议(对齐官方 DashMediaPeriod:全流压读 + 全量消费 + all-sync 豁免 + 首次选轨限定),真机验证死锁位 823000ms 5.5s 起播、协议重对齐链路完整走通。
- **起播诊断打点**(P11-96):startup probe / onTracksChanged / prepare startPos / 清缓存日志,fwdBuf+rendered 据此戳破 buffered=% 假象。
- **SABR 会话绑定档与自动选轨对齐**(P11-97):绑起始画质首轨替代默认画质上限(自动画质下 4K 视频不再绑 4K 会话撞 RELOAD,ABR 爬档走全表不受影响),顺带判别 RELOAD 归因(绑定档高度 vs 响应级 ustreamerConfig),4K 视频待真机复测。详见 SABR 笔记 §31/§32。
- 本 tag 提交范围内仅文档对齐(README 条目 + SABR 笔记 §31/§32),代码基线同 v3.0.12-alpha.1。

## v3.0.12-alpha.1

**SABR 续播「满缓冲黑屏」根治:完整适配 media3 1.10 initial-discontinuity 协议 + 会话绑定档与自动选轨对齐**

### 变更
- **起播「满缓冲黑屏」诊断打点**(P11-96):onTracksChanged + startup probe(补真实前向缓冲 + 视频渲染帧计数)+ prepare startPos + 清缓存日志——buffered=% 是位置假象,fwdBuf+rendered 才是真凭据。
- **根因定位**(P11-96b):media3 1.10 新增 initial-discontinuity 协议,续播点落在段中间时 ChunkSampleStream 锁死 readData 等待 period 消费,而 LibreTube(1.9.2)移植的 SabrMediaPeriod 消费逻辑残缺(early-return 只消费第一个流 + 评估推迟竞态)→ 满缓冲 52s、解码器不喂帧、永不 READY。先退出协议恢复 1.9.2 语义 + readDiscontinuity 全量消费。
- **完整适配协议**(P11-96c,取代退出方案):对齐官方 DashMediaPeriod——全流压读 + 全量消费 + all-sync 豁免 + 首次选轨限定。真机验证通过:死锁点 pnsTunF6LM0@823000ms 首帧 5.5s、协议重对齐链路完整走通(二次首段重对齐为协议设计行为)。
- **SABR 会话绑定档与自动选轨对齐**(P11-97):绑起始画质首轨替代默认画质上限(自动画质下 4K 视频不再绑 4K 会话撞 RELOAD,ABR 爬档走全表不受影响),顺带判别 RELOAD 归因(绑定档高度 vs 响应级 ustreamerConfig),4K 视频待真机复测。详见 SABR 笔记 §31/§32。

## v3.0.11-alpha.11

**SABR 续播起播黑屏根治三件套**(P11-95)

### 变更
- **根因**:续播起播 SABR bootstrap 首包服务端偶发 16~20.5s 慢(rr5 节点,同包恒定 1673519B)撞 8s stall 看门狗,数据在途被杀轮 → auto-retry 循环黑屏 ~50s,换新会话首包 2s 即愈(09-13 两场日志闭环,清缓存与修好无关)。
- **起播缓冲提示**:Ready 态首帧前显示「正在缓冲...」(转圈此前只绑 Loading 态,黑屏阶段界面零反馈)。
- **看门狗起播宽限**:起播阶段 stall 阈值 8s→25s(`StartupStallThresholdMs`,出帧后仍 8s)。
- **起播 stall 换新会话**:起播 stall 判死立即 evict SABR 会话换新会话重试(播放中不动会话,保 ~6h 复用)。
- **日志读法修正**:stall 的 buffered=% 是 seek 位置非真实缓冲;`ENDED @pos=0 duration=MIN` 是重载拆卸回声非提前 EOF。详见 SABR 笔记 §30。

## v3.0.11-alpha.10

**TV YouTube 播放列表详情页下键反弹修复 + debug 构建 DEBUG 角标**(P11-93/94)

### 变更
- **下键反弹根治**(P11-93):根级纠焦判据 anyRowFocused 单布尔被无关行入场补发的 isFocused=false 清零(框架焦点实际仍在持焦行)→ 下一按键误判丢焦 → 焦点拽回「播放全部」+ ↓ 重放 = 弹回顶/原行,连按赶在误判窗口前才连续;修=行聚焦改按行号集合跟踪(无关行 false 变 no-op)。
- **DEBUG 角标**(P11-94):debug 构建桌面图标 / TV banner 加 DEBUG 角标(debug 源集资源覆盖,release 零影响;TV 桌面显示 banner 非图标)。

## v3.0.11-alpha.9

**SABR 切轨重载死循环修复**(P11-92)

### 变更
- **症状**:ABR 升档(如 1440p)后服务端只回「请求段+1/+2」永不回请求段 → 6 连试 terminal evict → 全量重载循环(09-13 三轮、09-10 271、09-09 137/247 同签名)。
- **根因**:请求里带着旧档 bufferedRange 污染(服务端按跨格式游标起推,请求体无显式段号);手切没事实证 = 重建会话锁单轨后 bufferedRanges 只带自身格式。
- **修①**:media() 后 retainAll 清非当前格式(对齐 LibreTube)。
- **修②**:服务端跳段时空段顶位不再 6 连试 evict。详见 SABR 笔记 §29/§29.1。

## v3.0.11-alpha.8

**SABR「播3秒跳10s」时间轴翻倍修复**(P11-91)

### 变更
- **根因三连**:①tfdt 补丁遍历写错(wanted==TFDT 时命中分支恒假,被当容器继续递归找 traf)→ 补丁此前全程 no-op;②补丁 no-op 后 sampleOffsetUs=段网格起点叠在**原始绝对 tfdt** 上(与网格一致,2×起点实测)→ 时间轴翻倍、播放到段尾即跳下一段;③webm(VP9/AV1)轨无 tfdt,MatroskaExtractor cluster 时间戳本身是绝对值,加 offset 同样翻倍。
- **修**:①遍历重写(walkContainer 单层遍历 + insideTraf 标志,moof→traf→tfdt 用标志位传递);②offset 按容器分流(webm 保持 0,mp4 用相对化后的 startTimeUs);③chunk 加载取消(CancellationException)不再整会话 evict,仅记日志按普通 load 取消上抛。详见 SABR 笔记 §28。

## v3.0.11-alpha.7

**推荐页空页面修复 + WebDAV 日志时间戳 + SABR 续播位置冻结连环重载修复**(P11-89/90)

### 变更
- **推荐页空页面修复**(P11-89):取消处理器只清 Loading 占位不删预加载 Success——此前屏幕自身加载被取消时无差别 delete 会抹掉壳层预拉成果,推荐页空到重点击;附 RecommendScreen 实例身份 / load effect 诊断打点。
- **WebDAV 实时日志备份加时间戳文件名**(P11-89):`logs_live_YYYYMMDD_HHMMSS.log`,防固定名同名覆盖致历史不可追溯。
- **SABR 续播位置冻结连环重载修复**(P11-90):补回 media3 1.10 缺失的老 ChunkExtractorWrapper 首样本自校准语义——tfdt 相对化 + `sampleOffsetUs`=段网格起点。详见 SABR 笔记 §27。
- 首页加载实例诊断日志。

## v3.0.11-alpha.6

**TV 桌面横幅卡重绘为哔哩MT**(P11-88)

### 变更
- TV 桌面横幅卡改哔哩MT 方案(旧哔哩TV 爆点图替换),BV 构图正负片:白底+粉渐变电视屏内 MT 零文字,与图标成对;xhdpi 升真 640x360。

## v3.0.11-alpha.5

**文档:README 对齐 v3.0.11-alpha.4**

### 变更
- README 补 v3.0.9 / v3.0.10 / v3.0.11-alpha 全部版本条目 + 主要功能对齐(TVBox 影视库/番剧历史/移动搜索三 tab/触屏手势/番剧选集官方对齐);P11-88 应用图标重绘计划与进度登记。

## v3.0.11-alpha.4

**TV 启动初始焦点死区修复 + 应用图标重绘**(P11-87)

### 变更
- **启动初始焦点死区**:初始期 Failed→重试按钮、Loading/Empty→分区 tab 持焦(此前唯一抢焦点的是网格首卡 effect,仅 Success 后生效,数据未就绪/首拉失败时遥控器全无反应),Success 后网格首卡照常接管。
- **推荐预加载拆出登录态 key**:此前启动时 session 磁盘加载翻转 isLoggedIn 会把预拉协程中途取消,登录态下预加载全程零贡献;附 loader 诊断日志。
- **应用图标重绘**:哔哩MT 方案E精修(粉渐变底白电视壳+屏幕大 MT,mipmap 五密度全量替换)。

## v3.0.11-alpha.3

**SABR 历史续播黑屏根因修复 + 红果短剧从搜索前端摘除**(P11-85b/86)

### 变更
- **SABR 历史续播黑屏根因**(P11-85b):bufferedRanges 上报真实段时间——此前 visionOS 头恒报 `{0,0}` 垃圾,带偏服务端续播回落判定致位置冻结;附 tfdt 探针诊断(MEDIA_END 首 media 段扫 fMP4 tfdt baseMediaDecodeTime)。
- **红果短剧从搜索前端摘除**(P11-86):网页匿名端每剧仅 3 集且无登录体系,后端链路保留。

## v3.0.11-alpha.2

**TVBox 设置行焦点跳顶修复 + SABR 历史续播黑屏深度重试兜底 + 红果起播 403 修复**(P11-85/83)

### 变更
- **TV 设置页 TVBox 行焦点跳顶**(P11-85):常量与 Account 撞号致分支不可达。
- **SABR 历史续播黑屏深度重试兜底**(P11-85):重试耗尽后 evict 会话 + 续播点前推 10s,每视频一次。
- **红果起播 403 修复**(P11-83):显式红果 Referer/Origin,防播放拦截器注入 B站头触发字节 CDN 防盗链。

## v3.0.11-alpha.1

**番剧播放记录并入历史 tab + 红果短剧内置第四搜索源**(P11-84/83/81e)

### 变更
- **番剧播放记录并入历史 tab**(P11-84):pgc 条目解析 + PGC 续播 + heartbeat 放宽。
- **红果短剧内置第四搜索源**(P11-83):网页端免签名解析,零配置;AppContainer 补 HongguoRepository import(修 CI Unresolved reference)。
- **TVBox UI 命名回调**(P11-81e):源按钮/设置/Toast/空态 8 key × 4 locale。

## v3.0.10-alpha.9

**TVBox 配置化收尾 + m3u8 存活预检 + WebDAV 纳入 TVBox 配置**(P11-81/81b/81c/81d/82)

### 变更
- **影视库源改 TVBox 配置驱动**(P11-81):删除内嵌 5 站白名单,设置页填配置 URL 聚合采集站。
- **搜索空态引导修复**(P11-81b):tvboxSourceStatus 透传进 SearchResultsView(此前在子函数作用域,空态引导拿不到)。
- **官方播放页选集期剔除**(P11-81c):v.qq.com 等无效线路源头筛掉。
- **m3u8 存活预检**(P11-81d):解析成功但 CDN 404 的死链也顺延下一线路。
- **WebDAV 备份/还原纳入 TVBox 配置 URL**(P11-82):镜像 IPTV 项。

## v3.0.10-alpha.8

**竖屏播放器简介 tab 选集改两列卡**(P11-80b)

### 变更
- 竖屏简介 tab 选集改两列卡,对齐横屏弹层/官方。

## v3.0.10-alpha.7

**番剧详情/选集面板对齐官方**(P11-80)

### 变更
- **两列选集卡**:第N话 + 标题 + 会员角标 + 当前集粉色高亮 + 顶部进度条。
- **话数分组快捷跳**:>50 集按 50/组(套 coroutineScope,animateScrollToItem 是 suspend)。
- **头部数据行**:播放 / 追番 / 弹幕 + 季 badge。

## v3.0.10-alpha.6

**移动端搜索对齐官方**(P11-79b)

### 变更
- 三 tab(综合 / 番剧 / UP主)+ 筛选面板(排序 / 时间 / 时长)。

## v3.0.10-alpha.5

**移动端横屏底栏对齐 B 站官方 + B站搜索新增番剧分类**(P11-78/79)

### 变更
- **横屏底栏对齐 B 站官方**(P11-78):⏸⏭ / 弹幕胶囊 / 选集 / 倍速 / 画质文字。
- **横屏弹幕胶囊打字无回显修复**(P11-78):decorationBox 漏渲染 inner()。
- **B站搜索新增番剧分类**(P11-79):media_bangumi 结果进 PGC 季详情。
- **TV 端选集链路诊断日志**:面板打开 / 切集动作 / 合成元数据,定位切集黑屏。

## v3.0.10-alpha.4

**TVBox 选集上线**(P11-77c)

### 变更
- 线路=站点(清晰度面板),选集=线路内分集列表;附 CI 编译修复(searchSite 过滤改用 parseEpisodeList、PlayerScreen 补 PlaybackEpisode import)。

## v3.0.10-alpha.3

**TVBox 播放改走 VOD PlayerScreen(番剧路径)**(P11-77b)

### 变更
- TVBox 播放改走 VOD PlayerScreen(番剧路径);线路直链/懒解析修 share 页当 m3u8 喂死。

## v3.0.10-alpha.2

**TVBox 影视库搜索(spike)+ 更新下载断流卡死修复**(P11-77)

### 变更
- **TVBox 影视库搜索**:内置 MacCMS 采集站白名单聚合搜索 + 跨站多线路直链播放。
- **更新下载断流卡死修复**:callTimeout 按包大小兜底 + Range 断点续传 + 指数退避重试 5 次。

## v3.0.10-alpha.1

**动态相对时间多语言解析补齐 + 空降助手自动连播不识别段修复**(P11-37)

### 变更
- **动态相对时间多语言解析补齐**:zh-Hant 小時/分鐘/個月等全语言,修整页「1分钟前」+ 排序乱。
- **空降助手自动连播不识别段修复**:AirJump 效果键去掉 cid,消灭重启竞态。

## v3.0.9-alpha.9

**动态长按弹窗下线改直进 UP 主页/频道 + 缓冲读数塌方守门**

### 变更
- **动态长按弹窗下线**:改直进 UP 主页/频道,稍后再看/评论挪进 TV 播放器控制栏——修方向键焦点掉出弹窗(根因:弹窗卸载时聚焦节点被移除,焦点无主落到侧栏头像被 autoConfirm 抢开「我的」;不抑制,直接取消弹窗);动态两 tab onCardLongPress 对齐 History/Favorite;删 BiliActionSheet 及相关接线/死字符串;PlayerControl 加 ToView(addToView+toast)/Comment(onOpenComments 复用 AppShell commentRequest 覆盖层,叠播放器上不退出,YouTube 也支持)。
- **缓冲读数塌方守门**:SABR bufferedRange 周期性 reset 触发假 buffer-critical 误降(真机 17s 零 fetch 播放 17s,bufS 48.8→0.0 物理不可能,1080p 误降 720p + 180s 冷却钉死低档到会话结束,手切 1440 新会话才恢复 54-79Mbps 稳跑)。守门:水位衰减 > 墙钟+2s 余量判读数塌方跳过水位降档(试探熔断同源误判一并拦),下轮速率恢复自然放行,真饿最多晚一轮急救;seek 后合法骤减落同一守门方向无害。

## v3.0.9-alpha.8

**移动端竖滑手势:亮度/音量**

### 变更
- 左半屏上下滑调亮度、右半屏调音量,在线 + 离线两播放器接入。

## v3.0.9-alpha.7

**失败冷却一致化 + TV 两次返回彻底退出杀进程**

### 变更
- **失败冷却一致化**:降档即记冷却、gated + 试探一起封锁——alpha.6 复盘残留泄漏:冷却只挡试探路径,gated 门读到的恰是试探期 pacing 样本(虚高),14s/42s 后即「合法」重批同一档,720↔1080↔1440 每 1-3 分钟来回切;修=降档即记冷却(不区分试探/gated/普通降档),冷却期内该档 gated 与试探一起封锁(候选循环 isTrialFailBlocked 直接 continue),锁「被降出的那一档」非全梯子,更低档升降/更高档试探/手动选档照常。
- **TV 两次返回退出改彻底退出杀进程**:finish() 只出 Activity,进程仍以缓存任务驻留后台(盒子任务管理器可见,协程/OkHttp 线程活着);改 finishAffinity + killProcess + exitProcess(0),3s 确认窗口与播放中不受影响。

## v3.0.9-alpha.6

**试探升档首验三修**(alpha.5 真机 4 轮重载复盘)

### 变更
- **根因**:直接原因是网络塌方窗口(单笔 fetch 24-36s 慢滴/无响应,callTimeout=0 既有取舍),试探三缺陷放大伤害。
- **试探准入加 maxObserved≥25s**(`TRIAL_MIN_CEILING_US`):maxObserved 随实例归零致试探线跌到 17s,在 bufS=20s 就试探 1440p(sus 7.15M vs 需 13.3M)。
- **失败冷却迁 SabrAbrMemory 墙钟跨重载记忆**:试探失败冷却是实例字段,重载洗掉(重载发生在试探期,降档没跑冷却根本没记);PlayerScreen 看门狗重载调 onStallReload 把 activeTrial 转记失败冷却。
- **试探熔断防穿底**:试探档缓冲<15s 且仍在下漏,2s 宽限后无视阈值立即降档(`TRIAL_ABORT_*`)——试探期无熔断时亏空 9M/s 下 20s 缓冲 1-2s 穿底,5s 宽限+8s 阈值来不及救。
- 试探机制本身按设计工作:优雅降档零重载、试探治愈测量(gated 合法升 1080p)。

## v3.0.9-alpha.5

**Auto 满缓冲不升档 pacing 真根因——满缓冲试探升档**

### 变更
- **真根因**:同网络对照证据(Auto cap 3129K vs 手切 1440 REAL 22-24Mbps)——播 X 档只能测到 ~X 档量级容量,测量型门槛结构性看不到真管道,前一轮 cap 重填容量通道也逃不掉(它测的仍是服务端供给节奏)。
- **修:满缓冲试探升档(trial upshift)**:缓冲升穿 max(15s 地板, 0.8×历史最高水位)且跨线(防首填单调期骑线误触发)+ canUpgrade(冷启动锁/降档水位不豁免)+ 下一档不在失败冷却时,容量/持续闸失真也升一档(逐级爬不动);试探本身治愈测量(新档 pacing 把 sus/cap 喂到真实量级)。
- **失败回收**:重锚 + 滞回 + 水位急救回收并记 3min 失败冷却(期满重新试探);×1.1 顶档 sustained 闸与起播 stall 冷却不试探(4K 死亡行军/起播死循环防线不松)。

## v3.0.9-alpha.4

**Auto 满缓冲结构性不升档根治**

### 变更
- 重填容量中位数通道(cap=)。

## v3.0.9-alpha.3

**全档零帧渲染(音频正常画面黑)诊断三件 + 黑屏画质熔断**

### 变更
- 全档零帧渲染诊断三件;READY 态看门狗盲区修复 + 黑屏画质熔断。

## v3.0.9-alpha.2

**升档跨 codec 换解码器撞 codec 强制回收修复**

### 变更
- **VP9 粘性梯子**:同高度多 codec 变体粘全组顶档 codec,起播/升降档全程单 codec 零重建(此前升档跨 codec 换解码器撞 MTK codec 强制回收,~5s 冻结、1440p 零帧)。
- **视频冻结看门狗 12s**:BUFFERING 挂死但位置仍前进 = 音频驱动时钟逃过 8s 位置看门狗。

## v3.0.9-alpha.1

**4K 死亡行军三层根治**(A/B1/B2)

### 变更
- **背景**:起播 stall 冷却到期 2s 即回 4K,凭 1440p 期突发 sus(30670≥26.6M×1.1)「合法通过」;4K pacing 有效供给仅 ~16M(活跃 est 30-36M 只计传输窗口、fetcher 排队间隔被 10s 滑行余量扣成 coast)→ 缓冲 26.3s→7.0s 漏 49s 全程无降档证据;7.0s 水位急救动手时已在途载 4K 段(39MB/7.6s),输 0.6s → 缓冲见底 → 看门狗整段重载。
- **A 顶档 sustained 分母滑行余量 10s→20s**:4K 失败期排队间隔进 sus,防冷却到期被同一批突发样本重准入(est 口径不动,防千兆满缓冲滑行误伤)。
- **B1 顶档水位急救阈值 8s→20s**:串行管道最坏反应线 = 评估盲窗 14s + staged 积压排空 8s + 替换段传输 4s ≈ 26s,8s 结构性必败;非顶档维持 8s。
- **B2 getNextChunk 换档决策重读对齐上游 media3**:holder/selectFormat 移到 updateSelectedTrack 之后(原顺序切档决策对同次 staged 段无效,白吃一循环生效延迟)。详见 SABR 笔记 §20。
- **设置页语言项描述明示 6 档语言**(简体/港繁/台繁/English/Español/Português),六语言包同步。

## v3.0.8-alpha.6

**YouTube SABR 起播 4K 无限重载根治(四层连环修复)+ WebDAV 备份 IPTV 源配置 + IPTV 真机首验两洞修复**。排查全程四轮真机复盘见 `docs/youtube-sabr-abr-upshift-notes.md` §19-§19.3。

### 变更
- **SABR 起播 4K 死循环根治**(P11-75 系列,四层):
  - **冷启动防直跳顶档**:旧 `getSustainedBitrateEstimate` 在持续带宽证据不足(<10s)时回退到被 1-2 笔爆发样本撑高的活跃 est(真机 720p 两段爆发 33-58M 直接过 4K 门槛),起播 pos=0 一步直跳 2160p → 切轨后 loader 停发永不 READY → 看门狗重载 → 同误判再来,~16s/轮无限循环。修:sustained 改原值获取(-1 不回退),顶档 ×1.1 闸在冷启动自动挡 4K;升档**逐级爬**(只许下一个更高分辨率档,同 height 多 codec 变体不受限),爆发误判最坏后果从「直跳 4K」降为「多升一档」;证据成熟期 15s→10s(落在首灌窗口内);冷启动升档跳过 est 重锚(锚点拖梯子)。
  - **冷启动锁档 10s**:首帧松 cap 重建选组会整丢样本队列,重建窗口内连升两档会把新档 init/段请求挤进重灌期饿死看门狗(续播 pos=1569s 真机 3 轮死循环)——selection 实例创建后 10s 内禁升档,期满档内 ABR 切换不丢队列、无缝爬。
  - **stall 重载跨重载记忆**(`SabrAbrMemory` 进程级单例):YouTube 起播期(pos<30s)stall 重载记时间戳,重载后新 ABR 实例 3min 内跳过顶档候选,打破「重载→全新状态→同样误判」无记忆循环;低档升降/手动选档不受影响。
  - **广告白名单丢在途请求修复**(续播饿死真凶):重建后选组初始档翻转使 `videoFormat` 变更,processPart 广告白名单把**在途旧 chunk 请求的响应数据当广告丢弃** → `hasSegment` 永假六连重试独占串行 fetcher 8.5s → 新轨 init 差 0.7s 没赶上 8s 看门狗。修:白名单=当前选中格式+**在途段请求 itag 集合**(getNextSegment 进入加/finally 移除),广告防御语义不变(从未被请求过的 itag 照丢)。
  - 附带:`YtSabrAbr` 日志 sus= 改打原值(-1 证据不足曾整除显示成 0K 误导取证);`DefaultSabrChunkSource` 补切轨/交付/取消/拒发四类取证日志(下轮再遇「切轨后停发」直接界定 media3 loader 侧 vs chunk source 侧)。
- **WebDAV 备份/还原增加 IPTV 源配置项**(P11-74):`IptvBackupData`(源 URL/账号/密码)上传 `bilitv/iptv_config.json`,还原写回三 setter(缺失/解析失败跳过不炸整体);两端选择弹窗还原列表补 IPTV 项,四语言文案;IPTV 无本地频道存储,备份即源配置(对齐 Piped 模式)。
- **IPTV 真机首验两洞修复**:①stall 看门狗 IPTV 分支改**优先换镜像源**——半死源(m3u8 活但 ts 段超时)同源重挂烧满 3 次重试救不回,卡 8s 直接 `selectedQn++` 切活源(单源台/末源退回同源重载);②截帧多源回退并发槽浪费——在截 URL 被防重入误判失败开第二路同频道双占槽,改让位等首次协程回填;单频道截帧总预算 26s 封顶(原来半死频道逐源 3×22s=66s 霸死 3 并发槽,首屏缩略图全排队)。

### 真机验证点
- **续播**(pos>30s):进入后 1-3s 出画面,720p 起步稳 ~10s(锁档期),然后无缝逐级爬升(720→1080→1440,4K 仅持续带宽 ≥ 声明×1.1 放行),全程零 stall 零重载。
- 日志不再出现:`skip ad/unrequested` 丢在途 itag、`getNextSegment: no seg (retry)` 连发、起播期 `upshift` 突现顶档。
- WebDAV 备份勾 IPTV 后服务器出现 `iptv_config.json`,还原后设置页 IPTV 源三件套恢复。
- IPTV 半死源频道卡住 ~8s 自动切活源,不再烧满重试;首屏缩略图排队明显缩短。

## v3.0.8-alpha.5

**TV IPTV 多镜像源判活 + 自动换源:载入列表即切可用源,点开直接播活源**(不再"首开线路1 黑屏 → 报错才轮询换源")。方案与实现详见 `docs/iptv-feasibility.md` 三期。

### 变更
- **分层判活**(成本核算:截帧探活全量是 GB 级/数十分钟,不可行):
  - **第一层·启动后台廉价 m3u8 探活**:App 启动延迟 15s 后台扫全列表,仅多源频道、顺序 GET 拉 m3u8(~10-100 KB/次)、首个活源即止、并发 2、单频道补试上限 3(约 50 MB/千频道)。探活 client 与拉流同栈(IPv4-only DNS + 裸 IP 明文放行,否则裸 IP http 源必假死);校验 peek 前 2 KB 像 m3u8,防 200 回 HTML 错误页误判活。结果存 app 级 store,**判活一次本次启动全程复用**。
  - **第二层·截帧多源回退**:可见频道截帧(现有缩略图功能)urls[0] 出不了帧(段 403/解码失败)顺序补试下一镜像,出帧 = 拉流+解码+渲染全链路铁证可播,回写 store;判死源跳过不浪费 22s。**截帧超时永不判死**(22s 慢源假死),只有 m3u8 都拉不到的硬失败才标死。
- **urls 活源前置重排**(`[活]+[未探]+[死]` 稳定分区):TV 列表加载即重排,判活结果流式到达 debounce 回写(滚动途中也生效);播放器频道侧栏切源、断流自动换源(`selectedQn++`)顺序同享;点开 `selectedQn=0` 直接播活源。
- **仅 TV 端**,移动端本轮不动(构造默认参数,行为与旧版一致)。
- 附带:Crashlytics 上报 toast 如实化(`sendUnsentReports` 会话中调用是无人消费的 no-op,改「下次启动后送达」)+ `fetch_crashlytics_logs.py` token 过期 ms/秒单位错判修复。

### 真机验证点
- 冷启动 15s 后 logcat `BiliMT:IptvProbe`:逐频道 `probe alive/dead` + 结尾 `sweep done: channels=N aliveUrls=X deadUrls=Y`;未配置源时 `url blank -> empty` 安静退出(fire-and-forget)。
- 死镜像排前的频道点开应直接播活源,不再先黑屏报错。
- IPTV 列表滚动,urls[0] 段损坏的频道应自动换镜像截出图。

## v3.0.8-alpha.4

**TV YouTube 字幕下线(根治「视频转圈加载不出、官方可播」)+ 播放列表聚焦高亮硬化**。

### 变更
- **字幕 MergingMediaSource 整块移除**(用户决策:字幕不重要,核心是音视频稳定性):旧实现把 4 条 WebVTT 字幕以 ProgressiveMediaSource 并入 MergingMediaSource,媒体3 等所有 child prepare 才 selectTracks——timedtext 字幕 URL 响应头被掐(直连黑洞,Http2Stream 等头 81s 超时;官方走自有通道可播)时,字幕 period 挂死拖死主源,SABR `fetch rn=` 零发送,整页转圈。probe 预检方案(过渡版)堵不干净:小探头 3s 偶尔通过,prepare 全量 GET 照样挂。终局:播放链路里不再存在字幕 child,任何字幕网络问题物理上够不到主源;字幕轨数据仍在 PlaybackInfo 传递(未来回归须先「预检+不阻塞主源」)。
- **路由诊断日志**(`SabrAwareDataSource`):非 sabr 直拉请求中 youtube/googlevideo 域记 host+path 缩略行——以后"直拉被掐"一眼定位(00:25/00:38 两轮诊断靠它收口)。
- **播放列表聚焦高亮修复**(并行):playlist 视频行/「播放全部」的聚焦玻璃面在覆盖层环境真机渲染不出(焦点实锤进屏仍无高亮),弃玻璃链路改纯粉 35% 实底直画 + 3dp 粉框硬渲染;详情页/频道页网格加 focus 诊断;另含播放列表详情页进入无焦点(初焦验证+重试)修复。
- 排查证据见 `docs/youtube-sabr-abr-upshift-notes.md` §16-§18 与 CHANGELOG 上下文(P11-52/P11-72/P11-73)。

## v3.0.8-alpha.3

**ABR 降档滞回 ×0.85 双阈值死区(修「1440p↔1080p 临界来回切」)+ TV 播放列表详情页进入无焦点修复**。

### 变更
- **降档滞回**(`HeightAwareAdaptiveTrackSelection`):declared=真平均后,est 巡航值(供给滑动估计,含 pacing/gap 样本)天然骑在相邻档门槛 ±10% 区间——这是常态而非异常。旧判据 `required > est` 无降档滞回,单样本穿线即降;降档后缓冲 ≥30s 升档立即放行,est 回线即弹回 → 临界档循环(est 15.8M vs 门槛 16.76M 差 6% 就切,3 分钟三轮,全程 buffer 34-40s 充足)。修法:**当前档(i==selected)降档判据 = required×0.85**(预留 15% 死区),升档候选门槛保持全额(上严下调)。真饿(est < ×0.85)照降,水位急救(<8s)兜底。ABR 四层分工:临界抖动→本滞回(不限时)、真饿→水位急救、升档起步期→10s 禁回降、4K 边缘回弹→顶档定向冷却。
- **TV 播放列表详情页进入无焦点修复**(`YoutubePlaylistDetailScreen` + 频道页播放列表网格):初焦单发 `requestFocus` 在覆盖层环境撞「FocusRequester is not initialized」被 runCatching 吞掉后整页永久无焦点(真机同款异常实锤)——改验证+重试(拉焦点后确认本屏持有,未确认至多重试 30 帧,用户手动移动过不抢);空列表/加载失败改初焦落返回 chip。
- 排查证据见 `docs/youtube-sabr-abr-upshift-notes.md` §18;附 alpha.3 前一版编译修复(if Long/Int 分支推断星投影)。

## v3.0.8-alpha.2

**顶档定向冷却(防 4K 边缘档反复切档卡顿)+ TV 播放列表「正在播放」标记**。

### 变更
- **顶档定向冷却**(`HeightAwareAdaptiveTrackSelection`):水位急救从顶档(2160p)降下时 `excludeTrack` 该顶档 3 分钟——alpha.1 真机(23:28-31)证明口径修正后门槛全部按设计工作(重载/stall 零次),但供给(27-42M)贴着 4K 实际消耗(~30M)的边缘档会震荡:重填期突发 est/sus 过门槛升 4K → 边播边吸 pacing 供给 ~30M,buffer 漏到 5-6s → 水位急救级联(315→308→299,每步切档卡一次)→ 低档重填 → 再升,3.5 分钟两轮。冷却后 3min 内顶档不参与候选,1440p/1080p 升降完全照常(与已取消的「全档 3min 冷却」本质不同:那锁死全部升降);冷却自然到期再试顶档,想立即回 4K 手动切档。非顶档的水位降档不加冷却。
- **TV YouTube 播放列表「正在播放」标记**(`YoutubePlaylistDetailScreen`,用户反馈进列表看不出播过哪条):播放历史 `lastPlayedAtMs` 最新的视频行序号换成粉色 ▶ + 标题变粉(全列表唯一,从未播过无标记),播放器写进度返回列表即实时亮起。
- 排查证据见 `docs/youtube-sabr-abr-upshift-notes.md` §17。

## v3.0.8-alpha.1

**声明码率口径修正:换真实平均(averageBitrate)+ calib 整体取消 + 顶档门槛 ×1.1**。

### 变更
- **根因定位**:ABR 一直拿 `/player` 的 `bitrate` 当"声明码率",但该字段是 **VBR 峰值**(比真实平均高 ~60-75%);真实平均是 `averageBitrate`(≈ contentLength/时长)。23:00 真机 4K 失败复盘:声明 32.3M(peak)的 4K 档实测消耗仅 ~23.4M,calib(0.779 外推)与顶档 0.6 gate 连环补偿下"全部合法"放行,随后网络塌方降档一步没救回 → 整段重载回 720p——失真在口径本身,补偿层注定顾此失彼。
- **带宽换真平均**(`YoutubePlaybackResolver`):SABR/classic DASH 全链路 `buildSabrTrack`/`parseFormat` 改 `averageBitrate` 优先、peak 回落。WEB /player 原生带该字段;NewPipe 路径自算 `contentLength×8/approxDurationMs`(extractor ItagItem 已解析);Piped 无字段回落 peak(旧行为)。
- **calib 采样折算机制整体取消**(用户决策):declared=真平均后 required=裸声明=实需(降档判据=供给 vs 消耗本征比较),成熟期 calib 本就收敛 ≈1,取消去掉未熟期折算噪声与解析 bug 面(采样/成熟度地板全删)。
- **顶档门槛保留、基准重标**(`HeightAwareAdaptiveTrackSelection`):4K 升档 sustained 门槛 0.6→**×1.1**(declared 已是真平均,1.1 是 60s 均值口径的 VBR 尖峰余量);升档重锚锚裸声明。
- 其余 ABR 机制(水位急救降档、升档冷却、10s 禁回降、逐步候选升降)不变。
- 口径查证与排查全程见 `docs/youtube-sabr-abr-upshift-notes.md` §16、`docs/youtube-hd-playback.md` §6.25。

## v3.0.7-alpha.16

**SABR Auto 收尾:取消升档冷却 + calib 成熟度地板 + 顶档 4K 防抖**。

### 变更
- **3min 升档冷却取消**(用户决策):水位急救降回后,缓冲一满、门槛可负担即秒级回档——修「救回来后缓冲 45s 仍被冷却硬锁 3 分钟,被迫手动切档」;横跳防护由「缓冲 ≥30s 才许升 + 升档后 10s 禁止 est 回降 + 重锚基线」承担。
- **calib 成熟度地板**:实测 <5 段门槛地板 0.65、<12 段 0.5、≥12 段 0.35——刚升档的新采样(噪声)不再把高档门槛拉穿,修「升 308 后 3s 内 4K(105M 声明)按 0.35=36.9M 误批→漏光缓冲」。
- **顶档(4K 级)防抖(方案B)**:升入组内最高档(2160p)额外要求 sustained ≥ 声明×0.6——4K pacing 有效供给本就贴着真实消耗(~20M vs 21M),不加码会分钟级获批/漏光/急救抖动;千兆管道(sustained >63M)不受损照常上 4K。
- 真机验证(r1735):降/升 7 秒完成、零 watchdog 重载、4K 稳 45s+。

## v3.0.7-alpha.15

**SABR Auto 升降档换实测码率地基(修「卡 1080p/720p 不升、升完打回锁死、4K 贴地滑行不降致重载」)**。

### 变更
- **实测消耗码率**(`SabrMediaFetcher`):MEDIA_END 挂账 per-itag bytes/段数(单调 seq 去重),实测消耗码率 = bytes ÷(段数×平均段时长);≥3 段才报数。真机证明声明码率虚高约 2×(302 声明 11.25M 实测 6.3M)。
- **校准门槛**(`HeightAwareAdaptiveTrackSelection`):升/降档全部候选门槛改为 `declared × calib`(当前档实测消耗/声明,clamp [0.35,1],未实测退声明行为),升档乘数(×1.25/×1.1)取消——声明虚高 + est 被污染读低的双失真下乘数永远卡临界;降档判据落到真实消耗,est 起伏不再每个停闸周期误降。
- **水位急救降档**:缓冲 <8s 且仍在下漏时无视带宽估计直接降一档(水位是比 est 更硬的供给证据),修「升 4K 后贴地滑行缓冲 36s→4s 不降档→stall 看门狗整段重载」。
- **升档 est 重锚**:升入新档瞬间清空活跃 est 窗口、以新档 declared×calib 为基线,旧档突发高估样本立即失效;配合升档后 10s 禁止 est 回降(修「升 1440p 后 1s 被打回→3min 冷却锁死在 1080p」)。
- **修复**:`Format.id` 被 media3 改写为 "0:302" 复合格式致 itag 解析失败、校准系数恒 1.0 死锁(itag 取最后冒号后段);持续带宽 gap 扣减后跨度 <15s 返回 -1(修 500M+ 垃圾尖峰);runway 负值(快照滞后)不再全额计入 0 供给样本。
- 诊断:YtSabrAbr 行新增 `meas=`(实测码率)与重锚日志 `calib=`。
- 排查全程与真机逐案证据见 `docs/youtube-sabr-abr-upshift-notes.md`(§9-§14)。

## v3.0.7-alpha.14

**设置页「关于」归位到程序更新组(TV)+ 移动端补「关于」折叠区**。

### 变更
- **TV**(`SettingsScreen`):「关于」行从「日志」之后移入程序更新节,作为列表最末行(当前版本 → 最新版本 → 更新日志 → 关于);`settingsItemToLazyIndex` 相应重排——更新日志条件项固定 44,关于行按更新日志是否显示取 44/45(条件项不再是列尾,须联动偏移);`SettingsFocusableItems` 焦点循环顺序同步。
- **移动端**(`MobileSettingsScreen`):补充「关于」折叠面板(镜像 IPTV/WebDAV 折叠区结构),置于程序更新节之后——项目名称/简介、项目地址(点击跳浏览器)、开源协议、依赖库清单(点击打开项目主页)。信息与 TV 关于面板同源:`SettingsAboutProjectUrl`/`SettingsAboutLibraries`/`SettingsAboutLibrary` 放开为 `internal` 复用,不复制清单;TV 端二维码不带上(移动端直接可点)。

## v3.0.7-alpha.13

**设置页布局调整:「程序更新」节移到设置列表最末尾(TV + 移动端对齐)**。

### 变更
- **TV**(`SettingsScreen`):「程序更新」节(当前版本/最新版本合并行/更新日志条件项)从「界面与交互」之后移到列表最末尾(崩溃日志自动上报之后);`settingsItemToLazyIndex` 全量重排(更新节移走后中间各行索引固化,删除 `updateExtraItemCount` 偏移计算,更新日志成为末尾条件项不再推移其它行);`SettingsFocusableItems` 焦点循环顺序同步。
- **移动端**(`MobileSettingsScreen`):「程序更新」区块从「首页分区」之后移到 YouTube SABR 实验区之后,与 TV 端同为最后一段。

## v3.0.7-alpha.12

**TV 搜索切「频道/UP主」类型退到头像修复**。

### 变更
- **类型开关补稳定 key**(`SearchResultsHeader`):真机日志取证,OK 切类型后聚焦中的类型 chip 节点被 LazyRow 销毁重建(item 无显式 key,切类型时排序 chip 整组出入组合树、位置从行尾挪到行首),焦点逃出搜索屏落到侧栏头像,`autoConfirm` 直接打开「我的」页——即「切频道退到头像」。`item(key = "type_toggle")` 令节点跨重组存活,焦点留在 chip 上。

## v3.0.7-alpha.11

**上报时机重构:采集恒关 + 启动检查送行(修「开关开着手动分享要重启才送达」)**。

### 变更
- **采集属性恒关**(`FirebaseLogSender` 内 `isCrashlyticsCollectionEnabled=false`,不再跟随设置开关):SDK 官方语义是自动采集开启时 `sendUnsentReports()` 为故意的 no-op、真实上传只剩「下次启动/退后台」——TV 常驻前台 + 直接杀进程等于手动分享也要等重启才送达(r1711 实测 12 事件延迟 11~36 分钟)。恒关后所有上传都走显式送行,会话内零杂耍。
- **开关语义重定义**:「崩溃日志自动上报」开=每次启动无条件 `sendUnsentReports` 一次,送掉崩溃报告/上一会话 recordException 积压(崩溃报告由捕获链崩溃时持久化,天然跨启动,启动送行即送达);关=不主动上报仅手动分享。开关只控制「启动送行 + 崩溃日志注入」,手动「分享并上报」不受开关影响、恒即时。

## v3.0.7-alpha.10

**Crashlytics 日志注入降噪 + 字节预算修复(修云端只剩噪音行)**。

### 变更
- **日志分享/崩溃上报注入前降噪压缩**(`FirebaseLogSender.selectLinesForInjection`):Crashlytics 日志环形缓冲按**字节**计(~64KB,超出丢最旧),r1700 实测 1500 行注入云端只截到 82 行且整段是 HWUI「Image decoding logging dropped」刷屏——SABR/ABR 关键行一没带上。修复:①连续重复行折叠(按剥离时间戳/pid/tid 的业务内容判重);②已知刷屏噪音 tag 整类丢弃(HWUI/CCodecConfig/CCodecBuffers/CCodec/DisplayData);③按 56KB 字节预算从尾往前装,高价值 tag(YtSabr/YtResolver/MobilePlayer/FATAL 等)无条件保留,普通行装满即止;时间序保持旧→新,最新行最后注入最不容易被残余截断。
- **Crashlytics 云端日志程序化拉取配套**(开发用,不影响包体):新增 [docs/crashlytics-log-fetch.md](docs/crashlytics-log-fetch.md) 与 [scripts/fetch_crashlytics_logs.py](scripts/fetch_crashlytics_logs.py)(token 运行时读本地 configstore、自动续期),云端 issue/event 里 `logs[]` 即当时注入的日志体;`customKeys.log_file/log_size` 可与本地文件对账。

## v3.0.7-alpha.9

**Release 包 Crashlytics 组件被 R8 削掉的修复 + SABR Auto 满缓冲不升 1440 修复**。

### 变更
- **proguard 整包保护 Firebase 组件装配链**(`com.google.firebase.**` + `com.google.android.gms.tasks.**`):AGP 9 默认 R8 full mode 把只被组件元数据/反射引用的 Crashlytics 类判为未引用删除,release 包(minify)在 `FirebaseCrashlytics.getInstance()` 抛 `FirebaseCrashlytics component is not present` → 手动上报/崩溃自动上报全部失败;debug 包不混淆无此问题,alpha.8 真机实测暴露。整包 keep 规避逐类排查,体积换取确定性。
- **SABR Auto 满缓冲不升 1440 修复**:持续带宽(升档门②)分母原为全墙钟跨度,pinned 低档 + 满缓冲时「补一段等 30s」的停闸空窗全摊入 → sustained≈当前档消耗(实测 8-10M,恒低于 1440p 声明 13.4M),从低档永远凑不出升档证据(手动切 1440 实测持续 20M+ 证明管子够)。分母改为扣除需求驱动的停闸空闲(与活跃 est 的 gap 滑行扣减同口径);GC/断流/服务端 pacing 期间仍照旧压低 sustained,升 4K 防卡死意图不变。新增 `sus=` 诊断日志列。

## v3.0.7-alpha.8

**Crashlytics 上报可靠性收尾 + 网络排查闭环**。

### 变更
- **上报 toast 以真实上传结果为准**:入队成功不再显示「已上报 Crashlytics」(之前日志里 `Couldn't open connection` 也能假成功);toast 跟随 SDK 上传任务完成回调,失败带原因(如 500/连接失败)。
- **手动上报 always 即时送行**:`sendUnsentReports()` 无条件显式调用,不再等 SDK 批量时机(TV 常驻前台会拖到 app 回后台);删掉 `checkForUnsentReports` 门控——该 API 在自动采集模式下恒返回 false,会误跳过送行。
- **上报链路全程诊断日志**:开始/注入行数/入队/送行触发/上传任务成败(SDK 回调)逐环节落 logcat,配合远程排障。
- **路由器侧已验证**:passwall 补 `crashlyticsreports-pa.googleapis.com`(真实上传端点)与 `firebaseinstallations.googleapis.com` 后,配置拉取/事件上传全通,控制台可见日志尾部与崩溃报告。

## v3.0.7-alpha.7

**Firebase Crashlytics 日志回收 + 崩溃自动上报开关(默认关)**。

### 变更
- **日志远程回收**:接入 Firebase Crashlytics(无需 Google Play Services,AOSP 盒子可上报);`google-services`/`crashlytics` 插件在 `google-services.json` 就位时自动激活,注册包名 `com.kirin.mt` 与 `com.kirin.mt.debug`。
- **日志详情页「上报」按钮(TV + 移动端)**:把当前查看的日志尾部(≤1500 行)以非致命异常上报,控制台对应 issue 的「日志/键」标签页可查;未配置 Firebase 时 toast 提示不崩溃,不影响其它功能。
- **设置新增「崩溃日志自动上报」,默认关**(TV 主设置列表 + 移动端设置页):关闭时崩溃数据不自动出网,崩溃日志仅本地留存;开启后未捕获崩溃的日志尾部自动注入崩溃报告。
- **既有能力不变**:日志列表「分享」仍为系统分享面板;WebDAV 备份日志入口照旧。

## v3.0.7-alpha.6

**SABR 升档判据两连修 + TV 搜索/空间页 UI 对齐移动端**。

### 变更
- **SABR 升档判据改用持续带宽,根治升 4K 后 pacing 必卡**:原判据看瞬时吞吐,升到 4K 后服务端 pacing 交付变慢,瞬时值跌回阈值内又被降档,反复横跳;改为「60s 墙钟累计交付字节数」的持续带宽判据,带宽真撑得住才升档。
- **SABR gap 计时时钟单位 bug 修复 + 降档冷却**:gap 起点用 epoch 墙钟、比较却用 `elapsedRealtime`,单位错位导致 gap 判定被击穿;修正为同一时钟源。另升档/降档加 3 分钟冷却,抑制反复升降带来的整段重载黑屏。
- **TV 搜索结果页 chip 顺序对齐移动端**:由「视频/UP主 在前、排序在后」改为「综合/最多播放/最新发布/最多弹幕 在前、视频/UP主 在后」(与移动端一致);焦点链跟随调整(标题↓落当前选中排序 chip,避免「焦点即选中」误切档重搜)。
- **TV UP 空间/YouTube 频道页主页排序改单按钮切换**:`最新发布/最多播放` 双 chip(聚焦即切换,扫过就重拉)改为「≡ 当前档位」单按钮右置,OK 在两档间翻转;「▶ 播放全部」左置(UP 空间/频道页均加,整份已加载视频作连播队列第一条起播),对齐移动端头部行;两 chip 抽共享组件 `TvSortChips`。
- **TV YouTube 频道页主页 tab 加「▶ 播放全部」**:排序行最前粉色药丸,聚焦只高亮不误触,OK 连播;Shorts/直播/播放列表 tab 不显示。

## v3.0.7-alpha.5

**TV 退桌面直播仍后台出声 + 重开 APP 出现新实例修复**。

### 变更
- **直播/IPTV 退桌面不再后台出声**:`LivePlayerScreen` 此前完全没有生命周期处理,TV 端又不启动 PlaybackService(前台服务注释明确「仅移动端使用,TV 不启动」),按 Home 回桌面后进程存活、直播/IPTV 音频照播。补 `ON_PAUSE → pause` / `ON_RESUME → 续播`,对齐点播 `PlayerScreen` 的既有处理;且只恢复按 Home 前本来在播的台(`player.isPlaying` 判定),用户手动暂停过的不被拉起。
- **重开 APP 复用同一实例,不再出现新界面**:`MainActivity` 原为默认 `standard` 启动模式,而整个 UI 状态都在 Compose `remember` 里、无任何跨实例保存——盒子桌面启动器重开时常重建 Activity/新开 task:状态全丢回到首页(「新界面」),旧实例压在底下仍在播,退出新实例又掉进旧播放页。Manifest 改 `launchMode="singleTask"` + `alwaysRetainTaskState="true"`,从桌面重开永远复用同一 task/实例,把旧界面直接带回前台。

## v3.0.7-alpha.4

**YouTube/B站频道页对齐官方 UI + YouTube 播放列表解析修复(TV 端同步 4 tab)**。

### 变更
- **YouTube 播放列表卡缩略图/视频数修复**(字段迁移):封面已挪进 `contentImage.collectionThumbnailViewModel.primaryThumbnail.thumbnailViewModel.image.sources[]`(旧直连 `thumbnailViewModel` 拿空 → 频道页播放列表卡只剩"▶"占位块);视频数挪到缩略图角标 badge("141 个视频",metadataRows 现在只有更新时间/"View full playlist",旧取首行会错显示更新时间)。`parseChannelPlaylists` 新路径优先旧直连兜底、badge 优先 metadataRows 兜底,curl 实测 21/21 全命中。
- **播放列表详情页作者/视频数恒空修复**:viewModel text 节点须先读 `content` 键(`runsText` 只认 runs、`simpleText` 只认 simpleText,都不认 content → owner 空串/count null);作者行改结构性判定(avatarStack part 即创建者,剥 by/创建者：/建立者： 语言前缀),视频数=含数字且含 video/视频/影片/動画 词的文本。
- **播放列表详情页简介上移**:顺序改为 封面→标题→作者·视频数→简介(120 字截断点击展开)→播放全部→视频行(用户定稿)。
- **移动端 YouTube 频道页主页 tab 对齐 B站官方**(用户提供官方截图定稿):tab「视频」改名「主页」;主页 tab 内容区从双列网格换**官方式纵向视频行**(封面左+时长角标,右标题/日期/播放量,行间分割线);新增「▶ 播放全部」(已加载列表作连播队列从第一条起播)+「≡ 最新发布/最多播放」右对齐排序入口(DropdownMenu 选中打✓),删独立排序按钮行;Shorts/直播 tab 保持网格。
- **B站移动端 UP 主空间投稿区同样对齐官方**:投稿区换官方式纵向行(复用 ChannelVideoRow 带 💬 弹幕数)+「▶ 播放全部」(连播队列)+「≡ 排序」菜单;共享字符串「最热门」→「最多播放」(官方措辞)。
- **TV 端 YouTube 频道页对齐移动端**:头部加内容 tab 行(主页/Shorts/直播/播放列表,聚焦只高亮 OK 才切换);**视频保留网格**(TV 刻意),排序仅主页 tab;播放列表 tab 新增焦点卡片网格(封面+标题+视频数,近底自动翻页,返回焦点恢复);**新增 TV 播放列表详情页**(D-pad 纵向列表:封面/作者·视频数/可展开简介/播放全部/带序号视频行;TV 无连播队列单视频起播);数据走服务端 tab params(header 失败回退 resolveChannel+getChannelTabs)。

## v3.0.7-alpha.3

**频道页 Shorts 空修复 + 普通卡片显示真实观看进度条**。

### 变更
- **修复移动端频道页 Shorts tab 空**(shortsLockupViewModel reel 风格):真机日志 dump 出短视频节点无 `contentId`,视频 ID 在 `onTap.innertubeCommand.reelWatchEndpoint.videoId`,直接套 `parseLockupViewModel` 首行就 return null 致空。新增专属 `parseShortsLockupViewModel`(取 videoId/标题/播放量/封面,播放量词单位 thousand/million/billion 转 K/M/B),Shorts tab 不再空。
- **频道页 tab 统一用 channelId + 服务端 params**:放弃 UUSH/UULV 系统播放列表 browseId(真机返 400),Shorts/Live 走 `parseChannelTabs` 反解的服务端 tab params。
- **普通卡片显示真实观看进度条**:本地 `PlaybackProgressStore` 按 bvid 存最近 position,`VideoRepository` 仅在无进度数据(`ProgressUnset`)时填进 progress(秒),历史/稍后再看已填服务端进度与直播跳过;套在首页/推荐/搜索/频道/动态/稍后再看/收藏/相关视频 + YouTube 订阅/搜索。看过→真实比例,没看过→不显示条。
- **修复无进度数据卡片误显满条进度条**:`progress=-1`(未设进度默认)被当已看完致所有普通卡满条;普通卡默认 `progressUnsetIsCompleted=false` 无数据返回 0,History 卡保留 B站 -1=已看完 语义。

## v3.0.7-alpha.2

**设置页清理:隐藏已废弃的「锁定会话视频轨」诊断开关 + 移动端 7 个 TV 专属惰性开关**。

### 变更
- **隐藏「锁定会话视频轨」**(sabrForceSessionVideoItag):SABR 诊断使命完成(alpha.83 已证伪"某 itag 是 RELOAD 根因"红绯鱼),此项从 TV + 移动端设置页移除;字段/存储/偏好逻辑保留,需再作诊断可恢复。
- **移动端隐藏 7 个 TV 专属惰性开关**:seek 预览缩略图、退出播放确认、自动连播下一集、自动连播相关视频、看完回首页、播放器时钟、显示迷你进度条——这些仅 TV 播放器生效,移动端播放器不消费,从移动端设置页移除(字段与 TV 逻辑保留)。

## v3.0.7-alpha.1

**YouTube 动态订阅流大幅提速 + 首刷新收敛为一次合并 + 视频卡片已播放进度条**。

### 变更
- **YouTube 动态订阅流提速(~6.8s→~2.8s 冷启动)**：
  - **会话预热**：app 启动后台跑一次 sw.js_data + 首页 cookie 建立真实会话,feed 首屏 `/browse` 不再阻塞 ~3s 会话建立(冷启动 RSS 全 404 走 InnerTube 兜底时这段在关键路径上)。
  - **RSS 改 UULF**：`feeds/videos.xml` 的 `channel_id=UC...` 变体自 2025-12 起 YouTube 侧大面积间歇性 404/500,改用 uploads 播放列表 feed `playlist_id=UULF<后缀>`,走不同后端更稳、更新近实时。
  - **RSS 门控跳过 InnerTube**：有缓存时先拉 RSS,若 RSS 最新视频 ≤ 缓存最新则跳过 InnerTube 只付 RSS 成本(对齐 LibreTube `hasNewerUploads`);无缓存首次仍并行拉全保正确性。修复门控在 RSS 空/失败时误跳过 InnerTube 致动态全空的 bug。
  - **并发与防节流对齐 LibreTube**：InnerTube 并发 4→5 消除每批空转一轮(约快 33-37%),防节流改 `>=50`+重置。
- **移动端动态首刷新收敛**：冷启动先空频道只拉 B 站、频道到位再重拉 B 站+YouTube 造成双拉;改 nullable `channelsState` 传 `channelsReady`,等 store 发出首值才触发一次合并两源。
- **视频卡片已播放进度条**：TV VideoCover 非 History 模式 + 移动端 Compact/Feed 布局,缩略图底部叠细条宽=progress/duration;直播/无进度不显示,看完铺满。
- **移动端稍后再看闭环**：动态分页加列表 tab + 播放器添加入口,修 `addToView` 指向 `/add` 补 buvid。

## v3.0.6

**稳定版:移动端「已看完」闭环 + YouTube SABR 带宽驱动升降档 + 播放器/交互修复聚合。** 3.0.6 alpha 线合入稳定版。移动端看完的视频卡片标「已看完」角标并纳入 WebDAV 备份/还原,新增「已看完自动删除缓存」开关看完自动清下载;YouTube SABR 双修(带宽样本计入段间等待根治「8K 缓冲掉不降档」、Auto 选档改按 height 优先根治「卡 1080p 不升」),真机 1080p→1440p→4K 自然爬升;播放列表长按拖动排序修复(边缘自动滚动 + 方向相邻槽位,根治拖到顶/底无法换位);播放列表相关视频恒为列表后续 + 进度条末端误触防护;播放器加全屏吞噬层点缓存清晰度不再误开设置页;启动后台预加载首页推荐+动态免二次点击;YouTube 历史/简介频道头像对齐 LibreTube 权威源回填;设置弹窗 D-pad 焦点根治(真 Dialog 窗口);WebDAV 备份/还原新增已看完列表 + B 站账号项。

### 变更
- **「已看完」闭环**:移动端视频卡片右下角「已看完」角标(`WatchedStore` + CompositionLocal,B站 bvid/YouTube videoId 统一承载),纳入 WebDAV 备份/还原(`bilitv/watched.json`,移动端+TV 弹窗都加,还原可选);新增「已看完自动删除缓存」开关(设置→播放),播放到结尾自动删该视频下载(`DownloadManager.deleteByVideoId`,含分件+「下载」播放列表存档),实际删了才弹 Toast。
- **YouTube SABR 带宽驱动选档**:新建 `SabrBandwidthMeter` 返回 SabrMediaFetcher 实测真实带宽(中位数),根治媒体3带宽计被 SabrDataSource 内存读样本污染(1M↔437M 跳变)致 ABR 钉死低档;带宽样本计入段间等待,根治「8K 缓冲掉不降档」;Auto 选档改按 height 优先、bitrate 只当带宽门槛(`HeightAwareAdaptiveTrackSelection`),根治「Auto 卡 1080p 不升」。
- **播放器/交互**:播放器全屏吞噬层 `consumeAllGestures()` 盖住底栏,点缓存「清晰度位置」不再误开设置页;播放列表长按拖动排序边缘自动滚动+方向相邻槽位(顶/底都能逐格拖);播放列表相关视频=列表后续 + 进度条末端误触防误连播;启动后台加载首页推荐+动态免二次点击。
- **YouTube 头像**:历史/简介频道头像对齐 LibreTube 权威 `uploaderAvatars` 源回填,不再恒空。

### 已知遗留
- ceiling 门控迭代器对 media3 1.10.0 失效,待改 `trackSelection.excludeTrack`(见 docs/youtube-hd-playback.md §6.23.2),稳定版先带出。

## v3.0.6-alpha.13

**播放列表长按拖动排序修复:根治「上移到当前可见前两行自动填入」与「最上面视频无法下拖」**。

### 变更
- **边缘自动滚动**:拖拽带(`startOffset+size`,viewport 固定坐标)越出视口顶/底时 `scrollBy` 自动滚动,列表在拖拽项底下滚动,不再卡在当前可见前两行自动填入顶槽。
- **目标方向邻位判定**:选目标卡只取拖拽方向的相邻相邻(from+1 下拖 / from-1 上拖,拖过相邻中心才换格)。原「最近中心」算法在手指未离原槽时把目标钉回原槽,致最上面视频拖不下去被弹回;方向判定单调反向不弹回,顶/底都能逐格拖。
- 编译坑:拖拽列表 `scrollBy` 是 `ScrollableState` 扩展需 import `androidx.compose.foundation.gestures.scrollBy`。

## v3.0.6-alpha.12

**启动后台加载首页推荐+动态 + 动态初始加载空修复 + 移动端「已看完」角标补全**。

### 变更
- **启动后台加载**:AppShell 启动即拉首页推荐(`getHomeSectionVideos(Recommend)`)与动态(B站 `getDynamicFeed`+YouTube `youtubeSubscriptionsFeed` 合并)写入 state,切到对应 tab 数据已就绪免二次点击;推荐免登录可拉、动态需登录(未登录跳过,登录后 effect 因 `isLoggedIn` 变化重跑补拉);取消必须向上抛(runCatching 吞 CancellationException 误写 Empty 卡死推荐);诊断日志 `BiliMT:Preload` 打 start/成功/失败/跳过。
- **动态初始加载空修复**:首载时 `youtubeChannels` 还是 emptyList 只拉 B 站并置 `loadedOnce`,频道发出来后 `loadedOnce` 挡住 YouTube 合并→初始空;加 `youtubeMerged` 标志区分「频道首次就绪需补拉 YouTube」与「后续头像回填等频道变化(不应重载)」,TV `LaunchedEffect` key 改稳定 `channelId` 列表(头像回填不触发重启)+`youtubeMerged=false` 时补拉合并。
- **移动端角标补全**:播放列表/离线管理列表补「已看完」角标(`CompletedBadge` 改 internal 复用),离线列表显示缓存大小(`totalSize`)。

### 其它
- TV 设置二级菜单只在其归属一级项持有焦点时显示;TV 搜索结果模式顶部 source pill 的 Down 落结果标题(原落未挂载输入框致焦点卡死)。

## v3.0.6-alpha.11

**播放器加全屏吞噬层盖住底栏——点缓存"清晰度位置"不再误开设置页**。

### 根因
播放器全屏 Box 是 Scaffold 的兄弟节点,`fillMaxSize().background(Black)` 已铺满全窗(含底栏区域),但 `background` **只画不吞指针事件**。缓存视频的"清晰度位置"是无 `onClick` 的静态文字,该处播放器无点击目标 → 点击**穿透**黑底命中底下 Scaffold 的"设置"tab → 打开设置页(非全屏同样存在,非 debug/release 差异)。

### 变更
- 播放器 Box 内新增一层 `fillMaxSize` 的 `consumeAllGestures()` 吞噬层,把整个播放器区域的**所有指针事件全部吞掉**,盖住并屏蔽其下任何层(底部导航/页面/空间/未来新增)。播放器控件叠于其上仍正常响应;无点击目标处(如缓存清晰度文案)的点击被吞、不落穿。
- 回退此前的"播放时隐藏底栏"方案——隐藏只处理已知的底栏,不鲁棒;覆盖(吞掉指针)才对任何背后内容都生效。

## v3.0.6-alpha.8

**播放列表相关视频恒为列表后续 + 进度条末端误触不再误连播**。

### 变更
- **播放列表相关视频=列表后续**：播放列表(含下载播放列表)播放时,简介 Tab「相关视频」原走在线 `/next` 优先、在线失败才回退播放队列——在线通(debug)显示在线相关、在线断(release)碰巧显示列表,与自动连播(`computeNextRequest`,恒走 `playQueue`)不一致,行为随网络飘。现改为:播放列表场景相关视频恒取 `playQueue.drop(cur+1)`(与自动连播同源同序,不依赖在线接口);历史/动态/搜索等单视频入口仍走在线相关(YouTube `/next` / B站 related)。
- **进度条末端误触防护**：缓存视频清晰度为静态文字、紧贴进度条右侧,点"清晰度"实际落到进度条末端 → seek 到末尾 → `STATE_ENDED` → 误触发自动连播切下一集(缓存 360p 误成 480p)。`routeSeek` 加末端钳制,目标落在末尾 3s 内退到结束前 3s,点到最末不再进 `STATE_ENDED`、不再误连播(SABR 中段 seek 不受影响)。

## v3.0.6-alpha.7

**移动端移除播放列表「上一个/下一个」按钮,根治缓存视频点清晰度误触切下一集**。

### 变更
- **移除播放列表 ◀▶ 按钮**：播放列表(含下载播放列表)里「下一个(▶)」紧挨缓存清晰度静态文字,点"清晰度"位置易误触 ▶ 切到下一集(缓存 360p 点成 480p,且无「点清晰度」日志、走 AirJump 加载下一个)。现移除 ◀▶,进度条行只留清晰度/音轨入口,与在线播放器对齐。`playQueue` 自动连播/相关视频切换逻辑保留(非按钮触发)。
- 根因:非 debug/release 差异,而是**单视频(无 ▶)vs 播放列表队列(有 ▶)**上下文差异;日志证明缓存命中后清晰度为静态文字、无重载、无点清晰度事件。
- ⚠️ 本 tag 仍含 alpha.6 的 2 处临时诊断日志(缓存命中日志、点清晰度瞬间日志),定位完成后移除。

## v3.0.6-alpha.6

**移动端纯音频缓存也命中在线播放器 + 进设置不再自动检查更新**。

### 变更
- **纯音频缓存命中在线播放器**：`MobilePlayerScreen.findCachedPlayable` 原排除纯音频下载(audio-only,video/muxed 均无),导致已缓存的仅音频视频打开时不走缓存、回落网络完整流,且带可点的清晰度菜单、点击重载。现已放开:只要 `isPlayable`(媒体分件全 COMPLETED)即命中;`buildLocalMediaSource` 支持 `videoFile==null` 时只播本地音频轨(镜像离线播放器)。
- **进设置不再自动检查更新**：改回仅手动点击「检查更新」才发起检查(保留发现更新直接出下载)。
- ⚠️ 本 tag 含 **2 处临时诊断日志**(缓存命中日志、点清晰度瞬间日志),为排查「已缓存视频点清晰度重载」保留,确认后移除。

## v3.0.6-alpha.5

**YouTube 历史/简介频道头像恒空修复(对齐 LibreTube)**:根因是 YouTube `/player` 接口不返回作者头像字段,导致历史卡片与播放器简介 Tab 的频道头像恒为空白(需重播才愈合,或压根不显示)。现已对齐 LibreTube 用 NewPipe `StreamInfo` 的权威频道头像 `uploaderAvatars` 作为数据源,起播即存入历史库;旧的历史空白条目在打开历史页时后台自动回填,无需逐个重播。

### 变更
- **`YoutubeRepository.getVideoDetail`**:复用 NewPipe `StreamInfo.getInfo` 的 `uploaderAvatars.maxBy { it.height }.url` 填 `channelAvatarUrl`(LibreTube 同源同 API)。`getInfo` 是同步阻塞网络调用,改在 `Dispatchers.IO` 线程执行,修复此前主线程抛 `NetworkOnMainThreadException` 致头像兜底恒失败的隐患。
- **移动端 `recordPlay`**:YouTube 条目头像改取权威 `youtubeDetail.channelAvatarUrl`(原取 `activeRequest.ownerFace`,因 YouTube 无 B 站 metadata 恒空填不了)。
- **`YoutubeHistoryStore.updateChannel`**:新增原地回填(只填空白位、不改列表位置)。
- **移动端历史页后台回填**:打开历史页时把头像为空的条目按频道分组,每组解析一次权威头像,回填该组全部空白条目,不重播即愈合;已处理条目记录在案,避免重复请求。

## v3.0.6-alpha.4

**设置弹窗 D-pad 焦点根治**:WebDAV 编辑/IPTV/Piped 三个弹窗由内联叠层改为真 `Dialog` 窗口(独立 window 自带焦点根),备份/还原选择弹窗重构为「固定顶底 + 滚动中段」——顶部全选与底部开始/取消锁定常显,中间选项随焦点滚动,滚到底才进底部按钮。

### 变更
- **`SettingsWebDavDialog.kt` / `SettingsIptvDialog.kt` / `SettingsPipedDialog.kt`**:内联叠层 → 真 `Dialog`(独立 window 自带焦点根),根治 D-pad 上键/左键焦点逃出到弹窗背后的设置页。WebDAV 保留保存前连通校验。
- **`SettingsWebDavSelectionDialog.kt`(备份/还原)**:重构为固定顶底+滚动中段——顶部「标题+全选」与底部「开始/取消」锁定常显,中间选项列表改 `LazyColumn`(`weight(1f, fill=false)` 内容自适应/填满滚动),随焦点移动滚到底才进底部按钮。根治更多选项下底部按钮被裁出窗口、焦点高亮不可见。

## v3.0.6-alpha.3

**SABR 可持续带宽 + 分辨率优先选档根治两处选档问题**:①带宽样本计入段间等待,根治「8K 缓冲掉不降档」(瞬时吞吐高估可持续带宽);②Auto 选档改按分辨率(height)优先、bitrate 只当带宽门槛,根治「Auto 卡 1080p 不升」(YouTube 声明 bitrate 与 height 错位)。

### 变更
- **`SabrMediaFetcher.kt`**:带宽样本计入段间等待——`bps = bytes/(elapsed + gapSinceLastFetchEnd)`,根治「8K 缓冲掉不降档」。此前 `bytes/elapsed` 只计下载耗时,漏掉段间 gap(8K 段 4.6s 下载后等 23-30s 才拉下一段,瞬时吞吐 84M vs 可持续 ~15M),媒体3 拿高估带宽误判 8K 可负担、缓冲耗尽仍不降档。加 `lastFetchEndRealtimeMs` 墙钟锚点。
- **`HeightAwareAdaptiveTrackSelection.kt`(新)**:Auto 选档按 height 优先、bitrate 只当带宽门槛。media3 `AdaptiveTrackSelection` 按 bitrate 降序选档(bitrate 兼当画质顺序+带宽门槛),而 YouTube 声明 bitrate 与 height 错位(308 1440p 13.9M < 303 1080p 14.4M),带宽够也停在 1080p。本类 override public `updateSelectedTrack` 自算 `effective=getBitrateEstimate()`(可持续中位数,不再乘 0.7)+ 按 height 选最高可负担档,override public `getSelectedIndex()` 写回(父类选档全 private 不可复用);`HeightAwareAdaptiveTrackSelectionFactory` override protected `createAdaptiveTrackSelection`(5 参)注入,音频等无 height 组退化父类按码率选档。
- **`PlayerScreen.kt` / `MobilePlayerScreen.kt`**:`DefaultTrackSelector(context)` → `DefaultTrackSelector(context, HeightAwareAdaptiveTrackSelectionFactory())`。
- **待真机复测**:Auto 从 1080p 自然升 1440p/4K、带宽不足能降档、无黑屏无看门狗重载;8K 起播即降到可负担档、缓冲掉能降档。详见 [docs/youtube-sabr-abr-upshift-notes.md](docs/youtube-sabr-abr-upshift-notes.md) §5/§8。

## v3.0.6-alpha.2

**SABR 带宽驱动选档根治升降档**:媒体3 带宽计被 SabrDataSource 内存读样本污染(`getBitrateEstimate` 真机 1M↔437M 1000 倍跳变)致 effectiveBitrate 不可信、ABR 钉死低档不升;新建 `SabrBandwidthMeter` 让带宽计返回 SabrMediaFetcher 实测真实带宽(中位数),媒体3 原生 ABR 按可信带宽自动选最高可负担档,升降全自动。真机复测 1080p→1440p→4K 自然爬升,无震荡、无黑屏、无看门狗重载。

### 变更
- **`SabrBandwidthMeter.kt`(新)**:包装 `DefaultBandwidthMeter` 的 `BandwidthMeter`,`getBitrateEstimate()` 返回 SabrMediaFetcher 实测真实带宽(中位数);无真实样本时回落 delegate。TV+移动端播放器用 wrapper 建带宽计,注入 ExoPlayer 与 `SabrMediaSource`。
- **`DefaultSabrChunkSource.kt`**:删除 ceiling/force-climb exclude 补丁(force-climb 真机反致掉 480p,exclude 路不干净),改向带宽计注入真实带宽来源,让媒体3 原生 ABR 选档;保留相邻档合成 iterator 供 ABR 看到备选轨。
- **`SabrMediaSource.kt`**:Factory 带宽计类型 `DefaultBandwidthMeter`→`BandwidthMeter`。
- **`PlayerScreen.kt` / `MobilePlayerScreen.kt`**:`SabrBandwidthMeter(DefaultBandwidthMeter...)` 建带宽计,取流、初始档锁、升降档两端实现完全一致。
- **`SabrMediaFetcher.kt`**:实测真实带宽(段下载字节/时长,最近 8 样本中位数,100KB 起样本)。
- **真机验证**(2026-08-24):`bw=` 稳定平滑(912K→12M→25M,不再 27K↔232M 狂跳);会话1 真实带宽 12-28M 直接选顶档 4K(299@6.2M)稳定钉住;会话2 带宽 886K→6M→9.7M→11M 时 1080p→1440p→4K 自然爬升。详见 [docs/youtube-sabr-abr-upshift-notes.md](docs/youtube-sabr-abr-upshift-notes.md) §8。

## v3.0.6-alpha.1

**移动端「已看完」闭环**:看完的视频卡片右下角标「已看完」角标,并纳入 WebDAV 备份/还原;新增「已看完自动删除缓存」开关,看完自动清掉该视频下载文件。

### 变更
- **`WatchedStore.kt`(新)**:DataStore 存已看完视频 id 集合(B站 bvid / YouTube videoId 统一承载),`markCompleted` 幂等写入、cap 300;`all()`/`replaceAll()` 供备份/还原全量读写。
- **`MobileVideoCard.kt`**:`LocalWatchedIds` CompositionLocal 下发已看完集合,卡片缩略图右下角渲染「已看完」角标(直播/IPTV 不标)。
- **`WebDavBackupService.kt`**:`WebDavBackupItem` 加 `Watched`,备份/还原 `bilitv/watched.json`;移动端+TV 备份弹窗都加「已看完列表」项(还原可选,日志仍只备份不还原)。
- **`AppSettings`/`AppSettingsStore`**:加 `autoDeleteWatchedCache`(key `auto_delete_watched_cache`,默认关)。
- **`DownloadManager.kt`**:加 `deleteByVideoId(videoId)`,按 bvid/videoId 删该视频所有下载(含分件+「下载」播放列表存档),返回实际删除任务数。
- **`MobilePlayerScreen.kt`**:播放到结尾且开关开时自动删该视频下载,实际删了才弹 Toast「已看完,已自动删除该视频的下载缓存」。
- **`MobileSettingsScreen.kt`**:设置「播放」节加「已看完自动删除缓存」开关(仅移动端)。

### 待真机验证
- WebDAV 备份勾选「已看完列表」→ 还原到新设备,「已看完」角标恢复。
- 下载某视频 → 开开关 → 播到结尾 → 该下载从「下载」列表消失、文件释放 + Toast;关开关则看完不删。直播/IPTV 不触发。

---

## v3.0.5

**稳定版:多语言 6 档落地 + YouTube SABR 升降档控制 + 真机兼容性打磨。** 3.0.5 alpha 线合入稳定版。多语言从仅中文扩展到 6 档语言(简中/港繁/台繁 + English / Español / Português),数字与相对时间本地化(中文 万/亿,拉丁 K/M/B),并修复 localeFilters 剪包真因(原只列 zh 变体把 `values-en/es/pt` 整个剪掉,补全后拉丁资源真正进包,ES/PT 骨架补为全量翻译);YouTube SABR 自动档位升级修复(混合 H264/VP9 不再坍缩成单轨,自动档可从 360p 逐步升到 1080p)与起始挡位设置生效(`setMaxVideoSize` 起播 cap + 首帧后 `clearVideoSizeConstraints` 松开,公开 API 绕开 `selectedIndex` private 难点,alpha.8 seed 方案真机失效后替代)+ ceiling 降档滞回防震荡(ceiling 门控对 media3 1.10.0 失效,待改 `excludeTrack`);YouTube 点赞数改从 `/player` `microformat.likeCount` 直取;S905X5M 等 Amlogic 盒子解码器误判仅 H264 修复(`ALL_CODECS` + `isHardwareAccelerated || !isSoftwareOnly`);TV 备份/还原选择弹窗崩溃修复 + 日志分享加备份单文件上传 + YouTube 搜索排序对齐 B 站 4 项。

### 变更
- **多语言 6 档**(简中/港繁/台繁/English/Español/Português):界面骨架文案可切拉丁语,中文动态内容保持原样;`CountFormatter` 数字本地化(中文 万/亿,拉丁 K/M/B);localeFilters 补 `en/es/pt` 修拉丁资源剪包真因。
- **YouTube SABR 升降档**:混合 H264/VP9 显式开自适应修自动档坍缩;起始挡位改 `setMaxVideoSize` + `onRenderedFirstFrame` 松开(seed 方案真机失效替代);ceiling 降档滞回(降档排除源档及以上候选,relax 窗口 `bufferMaxMs/2`)。
- **YouTube 点赞数**:改从 `/player` `microformat.likeCount` 直取(原 `/next` 真机取不到),`/next` 保留兜底。
- **解码器兼容**:`CodecCapabilityProbe` 改 `ALL_CODECS` + `isHardwareAccelerated || !isSoftwareOnly`,修 Amlogic 盒子厂商 AV1/HEVC 硬解组件漏判。
- **备份/搜索**:TV 备份/还原弹窗崩溃修复;日志分享加备份上传;YouTube 搜索排序对齐 B 站 4 项(综合/最多播放/最新发布/评分)。
- **3.0.4 线并入**:YouTube 订阅流 continuation 分页、频道最新/最热排序、下载批量删除、播放列表批量移除、在线播放命中缓存播本地源、YouTube 播放优先级(SABR/DASH)、TV 覆盖层/长按弹窗返回焦点恢复。

### 已知遗留
- ceiling 门控(迭代器塞 EMPTY)对 media3 1.10.0 失效,待改 `trackSelection.excludeTrack`(见 docs/youtube-hd-playback.md §6.23.2)。

---

## v3.0.5-alpha.9

**SABR 升降档控制**:不稳定网络下反复升降档 → 看门狗整段重载黑屏。两点改进:
1. **起始挡位改用公开 API**:alpha.8 的 seed 方案真机失效(首段仍恒最高档,重新 resolve 出 4K 后首段直接拉 4K)。改用 `DefaultTrackSelector.Parameters.setMaxVideoSize(Int.MAX_VALUE, startHeight)` 在起播阶段把 ABR 视频高度临时 cap 在起始挡,`Player.Listener.onRenderedFirstFrame()` 首帧渲染后 `clearVideoSizeConstraints()` 松开——首段**必落起始挡**(不靠带宽估计),公开 API 绕开 `AdaptiveTrackSelection.selectedIndex` private 无法强制起始档的难点。
2. **ceiling 降档滞回(部分,待修)**:检测到降档把源档及以上升档候选 iterator 置 EMPTY,relax 窗口 `bufferMaxMs/2`=25s;但真机日志证实 `sel` 无视 ceiling 爬满 4K(ceiling=4 时 sel=0 itag299 被选中并下载),根因 media3 `AdaptiveTrackSelection` 选档=「≤带宽估计×0.7 的最高码率挡」不依赖喂的 iterator。待改用 `trackSelection.excludeTrack` 排除。

### 变更
- **`PlayerScreen.kt` / `MobilePlayerScreen.kt`**:起播阶段 `setMaxVideoSize(Int.MAX_VALUE, startHeight)` 卡起始挡 + `onRenderedFirstFrame` 后 `clearVideoSizeConstraints()` 松开;带宽计抽命名 `val bandwidthMeter` 复用(既给 ExoPlayer 又传 `SabrMediaSource.Factory`)。
- **`DefaultSabrChunkSource.kt`**:新增 ceiling 降档滞回(降档排除源挡及以上候选、带宽持续达标 `bufferMaxMs/2` 放回一挡)。
- **`SabrMediaSource.kt`**:Factory 透传 `bufferMaxMs` + `bandwidthMeter`。

### 待真机验证
- 弱网下降档后不再秒回高挡震荡(ceiling 生效,修 excludeTrack 后);稳定网起播首段落起始挡后爬到默认画质。

### 已知遗留
- ceiling 门控(迭代器塞 EMPTY)对 media3 1.10.0 失效,待改 `trackSelection.excludeTrack`(见 docs/youtube-hd-playback.md §6.23.2)。

---

## v3.0.5-alpha.8

**YouTube 起始挡位设置生效**:设置项「YouTube 起播挡位(youtubeStartQuality)」此前无效——无论设 480P/720P 还是 Auto,起播首段总停在同一挡。根因是 media3 1.10.0 的 `AdaptiveTrackSelection` 初始选轨**纯带宽驱动**且 `BaseTrackSelection` 构造器**内部强制按码率降序重排**轨道——resolver 把目标挡挪到 index0 的顺序对选轨完全无效;初始选轨实际由 `determineIdealSelectedIndex`(「≤带宽估计×0.7 的最高码率挡」)决定。修复:在 `YoutubeStartQuality` 新增 `seedBps()`,把每个起始挡映射到「目标挡典型码率/0.7」的初始带宽估计,TV+移动两 player 建 `ExoPlayer` 时用 `DefaultBandwidthMeter.setInitialBitrateEstimate(...)` seed——首段正好落在目标挡,之后带宽实测自然爬升。这是 §6.21 结论的正确方向(降低起播挡而非硬钳制 chunk 取档)。

### 变更
- **`YoutubeStartQuality.kt`**:新增 `seedBps()`(Auto/144→250k、240→500k、360→900k、480→1.8M、720→3.5M 有效码率,seed 再÷0.7)。
- **`PlayerScreen.kt` / `MobilePlayerScreen.kt`**:建 player 时 `DefaultBandwidthMeter.Builder(context).setInitialBitrateEstimate(youtubeStartQuality.seedBps()).build()` 并 `.setBandwidthMeter(...)`。
- **`YoutubePlaybackResolver.kt`**:修正过时注释(index0 重排对 1.10.0 选轨无效,仅作轨道呈现)。

### 待真机验证
- 设 480P/720P 后,YouTube 起播首段落在目标挡(而非恒 240p/360p 或直接顶最高档)。

---

## v3.0.5-alpha.7

**YouTube 点赞数显示修复**:真机 YouTube 视频简介区只有「观看 · 时间」没有「点赞」。点赞数原靠 `getVideoDetail` 在 `/player` 之外另发一次 `/next` 从 `videoActions` 工具栏解析回写,但该 `/next` 路径真机取不到(诊断日志 `likes videoId=` 不出现),`detail.likeCount` 恒 null,UI 的 `likeCountInt > 0` 判断把点赞段丢弃。实测 `/player` 的 `microformat` 本身就带 `likeCount` 字段(keys 含该字段,原始数字串),修复改为在 `parseVideoDetail` 里直接用 `parseCount(mf.likeCount)` 读取,免去不稳定往返、更快更稳;`/next` 仍保留作兜底(真能取到则覆盖)。

### 变更
- **`YoutubeParsers.parseVideoDetail`**:新增 `likeCount = mf?.stringOrNull("likeCount")?.let(::parseCount)` 并在返回的 `YoutubeVideoDetail` 里带上,不再恒留 null。

### 待真机验证
- 移动端 YouTube 视频简介区显示「观看 · 点赞 · 时间」;点赞数与 B 站客户端一致。

---

## v3.0.5-alpha.6

**TV 备份/还原选择弹窗崩溃修复 + 日志分享面板加备份 + YouTube 搜索排序对齐 + 暂停控制栏自动隐藏**:真机「设置→备份」一点就崩、弹窗未弹、无日志,崩溃日志定位到 Compose 布局异常 `Vertically scrollable component was measured with an infinity maximum height constraints`——`SettingsWebDavSelectionDialog` 的 Column 带 `verticalScroll` 却没给有限 max 高度,弹窗在无限高约束下测量滚动容器直接抛 `IllegalStateException`。修复:在 `verticalScroll` 前补 `.heightIn(max=680.dp)`,与正常工作的 WebDav 配置弹窗一致。随行按用户要求给 TV 日志分享面板补「备份」按钮(单文件上传 WebDAV bilitv/logs,只上传不删本地);另含 YouTube 搜索排序对齐 B 站 4 项(综合/最多播放/最新发布/评分,TV+移动端)、暂停状态 5s 无操作控制栏也自动隐藏(TV 与移动全屏同步)。

### 变更
- **根因修复 `SettingsWebDavSelectionDialog.kt`**:`Column` modifier 由 `.width(600.dp).verticalScroll(...)` 改为 `.width(600.dp).heightIn(max=680.dp).verticalScroll(...)`,滚动容器受有限 max 高约束,弹窗不再崩溃。
- **日志备份 `backupLogFile`**:`WebDavBackupService` 新增单文件日志上传(先 `mkcol bilitv/logs` 再 `put`,只上传不删本地);`SettingsLogPanel`/`SettingsScreen`/`AppShell` 接线,每个日志文件行新增「备份」按钮。
- **搜索排序对齐 B 站 4 项**:综合/最多播放/最新发布/评分,TV+移动端。
- **暂停控制栏自动隐藏**:暂停状态 5s 无操作控制栏也隐藏,播放结束保持常显供重播/下一集。

### 待真机验证
- 索尼 7 系:设置→备份弹窗正常弹出、可勾选并执行备份/还原不再崩溃;日志面板每个文件行「备份」单文件上传成功。
- YouTube 搜索排序 4 项可切换并返回对应结果;暂停后 5s 控制栏自动隐藏。

---

## v3.0.5-alpha.5

**S905X5M 等 Amlogic 盒子解码器误判仅 H264 修复**:用户在 X96M200(S905X5M 芯片)上发现「设置→解码器」固定为 H264 无法切换,该芯片支持 HEVC/AV1 硬解且隔壁 BV 可正常播 AV1,用 H264 看 4K 高码率很卡。根因 `CodecCapabilityProbe` 用 `MediaCodecList.REGULAR_CODECS` + `isHardwareAccelerated` 过滤硬件解码器,但 Amlogic 厂商 AV1/HEVC 硬解组件(`c2.aml.*`)常不置 `isHardwareAccelerated` 或被排除出 REGULAR 列表,导致 `supportsAv1/supportsH265` 误判 false → 选项列表只剩 `[Auto, H264]`。修复:改用 `ALL_CODECS` 枚举 + Q+ 硬件判定放宽为 `isHardwareAccelerated || !isSoftwareOnly`(对齐 BV 的 `!isSoftwareOnly` 判定);真正软解(dav1d/c2.android.*)`isSoftwareOnly=true` 仍被排除,无回归。修复后解码器出现 Auto/AV1/H265/H264 四项,播放链路 `buildFnval`/`isPlayable` 随之正确请求并过滤 AV1/HEVC。

### 变更
- **根因修复 `CodecCapabilityProbe.kt`**:`decoderMimeTypes()` 的 `MediaCodecList(REGULAR_CODECS)` → `ALL_CODECS`;`isHardwareDecoderInfo()` Q+ 分支 `return info.isHardwareAccelerated` → `info.isHardwareAccelerated || !info.isSoftwareOnly`,预-Q 名称判定不变。

### 待真机验证
- S905X5M 上设置→解码器显示 Auto/AV1/H265/H264,切 AV1 后 4K 高码率硬解不再卡;`BiliMT:Codec` 日志 `h264/h265/av1` 三标志全 true。

---

## v3.0.5-alpha.4

**多语言三语补齐 + localeFilters 剪包真因修复**:上一版 alpha.3 的英文真机始终不切——真因**不是** Compose/Context,而是 `build.gradle.kts` `androidResources.localeFilters` 原只列 `zh/zh-rHK/zh-rTW` 三个值,把 `values-en/es/pt` 从 APK 里**整个剪掉**(APK `resources.arsc` 字节搜索证实只含默认+zh-rTW/zh-HK 的串,英文设置永远回落默认中文)。补 `en/es/pt` 进 filter 后英文真机切换生效。ES/PT 由骨架补为**全量 664 key 翻译**,三语(默认/en/es/pt)key 集合零缺失零多余、占位符逐一核对零错位、无裸 `%`/`&`/悬空 `%`,aapt 安全。清掉语言切换 toast 的运行时诊断日志。

### 变更
- **根因修复 `build.gradle.kts`**:`androidResources.localeFilters` 由 `zh/zh-rHK/zh-rTW` 补为 `zh/zh-rHK/zh-rTW/en/es/pt`,拉丁资源真正进包。
- **`values-es`/`values-pt` 全量翻译**:各 664 key,相对时间 → "hace %1$d días"/"%1$d dias atrás",数字走 K/M/B(由 locale 感知 `CountFormatter` 分发)。
- **清理**:移除 `MobileSettingsScreen` 语言切换 toast 的 `BiliMT:i18n` 诊断日志与 `Log`/`Locale` import。

### 待真机验证
- 切 Español / Português 抽查首页/搜索/设置/播放器/下载,标签应为西语/葡语;相对时间本地化(hace %d días / %d dias atrás);数字 "1.2M"。

---

## v3.0.5-alpha.3

**多语言支持(EN 全量 + ES/PT 骨架 + 硬编码中文收口 + 数字本地化)**:语言设置从仅简体/港繁/台繁扩展为 6 档,新增 **English / Español / Português**。界面骨架文案(导航、设置、播放器、动态、评论、下载等)可切为拉丁语言,中文动态内容(视频标题、UP 名)保持原样。EN 全量翻译 654 条;ES/PT 本期建骨架并接通(缺 key 落默认中文,翻译后补)。

### 变更
- **`ChineseTextVariant` 枚举泛化**:新增 `English/Spanish/Portuguese` 三值;`ChineseTextConverter.forVariant` 对拉丁语系返回 identity(原样返回,简繁转换只对中文变体生效)。
- **`localizedContext()` locale 映射**:English→`Locale.ENGLISH`,Spanish→`Locale("es")`,Portuguese→`Locale("pt")`,`stringResource` 自动命中对应 `values-<locale>`。
- **两套设置页语言项**:TV `SettingsScreen` 与移动 `MobileSettingsScreen` 各加 3 个语言自名选项(`settings_language_english/spanish/portuguese`, 显示 "English"/"Español"/"Português")。
- **移动端 LocalContext 包裹**:`MobileApp`/`SettingsActivity`/`LoginActivity` 三个入口补 `localizedContext()` + `LocalChineseTextConverter` 包裹(此前移动端 `stringResource` 走系统 locale,语言设置不生效)。
- **数字本地化 `CountFormatter`**:统一 4 处分散的紧凑计数格式化为一个 locale 感知函数——中文变体 `万/亿`(除 1e4/1e8),拉丁变体 `K/M/B`(除 1e3/1e6/1e9);除数差异是代码逻辑,无法靠翻译字符串表达。
- **`values-en/strings.xml` 全量英文翻译**:654 key 与默认 key 完全对齐,保留 `%1$s/%d` 占位符;相对时间 → "3 days ago",数字 → "1.2M/120M"。
- **`values-es`/`values-pt` 骨架**:先放关键自名文案,其余缺 key 落默认中文。
- **硬编码 UI 中文收口**:扫描 ~671 处 CJK 字面量,按用途甄别——UI 标签抽进 `stringResource`(纳入翻译),日志/诊断文案与来源数据(分区名、B 站数据)保留中文。

### 待真机验证
- 切英文设置后抽查首页/搜索/设置/播放器/下载的标签为英文;视频标题、UP 名仍为中文原样;相对时间显示 "3 days ago";数字 "1.2M"。
- 中文变体(简/繁)回归不受影响;ES/PT 切后多数界面落中文属预期(后续填翻译)。

---

## v3.0.5-alpha.1

**YouTube SABR 自动档位升级不上去修复**:自动模式此前卡在最低档(360p/itag243)不升档,手动切档正常;根因是媒体源自合成的 DASH 清单里 H264 + VP9 混合 mime 组被 `DefaultTrackSelector` 默认策略坍缩成单轨,自适应组只剩一条轨,无档可升。现在 TV/移动端播放器显式启用混合 mime 自适应,自动档可逐步升到 1080p。

### 变更
- **`Representation.fromTrack`**:每条轨 `Format.Builder().setId(formatId.itag)`——此前 id 全 null,破坏轨身份导致自适应组构建坍缩成单轨。
- **`PlayerScreen` / `MobilePlayerScreen`**:ExoPlayer 显式挂 `DefaultTrackSelector`,开 `setAllowVideoMixedMimeTypeAdaptiveness(true)` + `setAllowVideoNonSeamlessAdaptiveness(true)` + `setAllowMultipleAdaptiveSelections(true)`,让混合 H264/VP9 组可自适应选轨升档。
- **诊断叠层**(真机验证后保留,仅日志):`YtSabrManifest`(清单轨数)、`YtSabrChunk`(选中轨 itag/bitrate)、`YtSabrAbr`(升档轨迹)、`YtSabrTracks`(每轨 support/selected)。

### 待真机验证
- 自动档:播放器 **自动** 从 360p 起步,~8s 内逐步升到 1080p(实测 `trackSelLen=5`,完整 144p→480p→1080p 升档)。
- 手动切 720p/1080p 精准锁档不受影响。

---

## v3.0.4-alpha.9

**YouTube 频道页「最新 / 最热」排序**:对齐 B 站 UP 空间,频道页视频 tab 支持最新/最热双档切换。

### 变更
- **数据层**:`YoutubeConstants` 加 `ChannelPopularParams = "EgZwb3B1bGFy"`(最热,解码 field1="popular")与 `ChannelVideoOrder` 枚举(Latest/Popular);`YoutubeRepository.getChannelVideos` 参数化 `params`(默认最新,翻页 continuation 与排序无关)。
- **TV 端**:`YoutubeChannelScreen` header 加「最新发布 / 最热门」sort chips,聚焦即切换、`loadedOrder` 守卫切排序强制重拉第一页。
- **移动端**:`MobileYoutubeChannelScreen` header 加两个 OutlinedButton 切换,`loadedOrder` 守卫同 TV。

### 待真机验证
- 频道页 header 出现「最新发布 / 最热门」;切「最热门」列表按播放量排序、续页正常;TV D-pad 能聚焦排序 chips 并下移网格。
- 最热参数 `EgZwb3B1bGFy` 来自 rustypipe/invidious 文档、未实测,若首屏不按播放量排序需改用 order continuation token 方案。

---

## v3.0.4-alpha.8

**下载管理批量删除 + 播放列表批量移除**:下载管理右上角三点进入批量模式,播放列表编辑模式升级为批量移除,一次清理多个任务/视频。

### 变更
- **下载管理批量删除**:右上角三点 `⋮` 进入批量模式——卡片前复选框、点卡勾选/取消、底部栏「已选 N/全选/删除所选」、删除二次确认后逐条 `downloadManager.delete`(删本地文件+DB 行)并退出模式;顶部三点变「完成」。
- **播放列表详情批量移除**:编辑模式(顶栏「编辑/完成」)升级为批量移除——每卡前置复选框、点卡勾选/取消、底部栏「已选 N/全选/删除所选」、二次确认后 `store.removeVideos` 一次性过滤移除;保留卡片右侧单「移除」按钮(单选即时删,同步从选中集剔除);「完成」退出清空选中。
- **`YoutubePlaylistStore` 加批量 `removeVideos(playlistName, ids)`**:单次写盘过滤多个 bvid。

### 待真机验证
- 下载管理:三点进批量模式,勾选/全选/删除所选(含本地文件),完成/Back 退出;非批量单击播放/长按菜单不受影响。
- 播放列表:编辑模式复选框勾选、底部栏批量移除、单「移除」保留;长按拖动排序不受影响。

---

## v3.0.4-alpha.7

**在线播放器命中缓存播本地源**:在线刷到已下载/缓存的视频,点进去视频区直接播本地缓存文件,简介/评论/弹幕仍走在线,与在线播放完全一致。B站 + YouTube 都合并。

### 变更
- **`MobilePlayerScreen` 缓存命中分支**:`loadRequest` 在 `getPlaybackInfo` 网络解析前查缓存(`videoId + cid` 双匹配 + `isPlayable`),命中 → 用 `playbackFiles` 建本地 `Progressive/MergingMediaSource`(镜像离线播放器),跳过网络取流;元数据/简介/评论/弹幕照常在线加载。
- **清晰度只读**:命中缓存时 HD 画质按钮+菜单换成静态文字(显示缓存 `qualityLabel`),不可切换(本地源无多轨)。
- **隐藏下载入口**:已缓存(命中本地源)时不再显示下载按钮。
- **多 P 安全**:`videoId + cid` 双匹配,只命中已下载的那个分P,其它分P正常走在线。
- **进度续播**:复用 `saveProgress/getSavedProgress`,与在线互通。

### 待真机验证
- 在线刷到已下载视频,点进去视频区播本地文件、简介/评论/弹幕仍在线;清晰度只读、无下载按钮;切到未缓存视频恢复正常在线播放。

---

## v3.0.4-alpha.6

**离线播放器底栏对齐在线播放器**:去掉进度条下方独立的播放/暂停按钮,底栏收敛为单行(时间 + 进度条 + 时长),与在线播放器 MobilePlayerScreen 一致。播放/暂停仍通过点击视频画面中央触发(与在线一致)。

### 变更
- **`MobileOfflinePlayerScreen` 底栏**:删除进度条下方居中的播放/暂停图标按钮行,底栏改为单行布局(时间 + SlimSeekSlider + 时长)。
- 清理随之不再使用的 `Arrangement` / `clickable` 导入。

---

## v3.0.4-alpha.5

**YouTube 播放优先级设置(SABR 优先 / DASH 优先)**:真机日志确认一次视频播放中断——SABR 首段在慢服务器上 ~11s 才送达,而播放器 stall 看门狗阈值 8s 无启动宽限,首段刚到前误判 → 完整 teardown+重建会话(「卡住→重新加载视频」)。新增手动逃生通道:默认 **SABR 优先**(行为完全不变),切 **DASH 优先** 先走 DASH 自合成兜底(NewPipe 已解密直链拼 MPD,能出 4K VP9),避开慢 SABR 首段被看门狗误杀。根因修复(启动宽限 / auto-retry 不 teardown)另议。

### 变更
- **新设置项「播放优先级」**(TV + 移动端两态循环选择器):SABR 优先(默认)⇄ DASH 优先。
- **`YoutubePlaybackResolver` 按优先级分派**:DASH 优先时先 `buildDashFallbackFromNewPipe` 成功直接 return;SABR 优先时保留原路径(SABR 失败才走 DASH 兜底)。

### 待真机验证
- 切 DASH 优先播放走 `NewPipe-first(DASH 优先) → DASH/HLS playback ready`;切回 SABR 优先日志 `source=NewPipe(primary)` 不变。

---

## v3.0.4-alpha.2

**YouTube 首页订阅流接真实 continuation 分页**:此前「YouTube 首页/热门 tab」实际是**关注频道订阅流**（RSS + InnerTube `/browse` 按 `videoId` 合并），但只有**单页**——每频道合并后硬截断 `take(perChannel)`（默认 15 条），且 `/browse` 第一页的 **continuation token 被丢弃**，更早/最早的视频结构性不可达。对照 LibreTube 也无订阅流续页可抄（它用「30 天时间窗 + 每频道只拉各 tab 第一页 + `cleanUpOlderThan` 清库」解决）。现自己给聚合流加真 continuation 分页，滚动到底可逐页逼近最早视频。

### 变更
- **数据层**：新增 `YoutubeSubscriptionsPage(videos, perChannelContinuation)`（`endReached = 所有频道 token 皆 null`）；`YoutubeRepository.getSubscriptionsPage` 首屏沿用 RSS+InnerTube 合并但**记录每频道 InnerTube 首屏 continuation**，续页只对 token 非 null 的频道拉更早一页；抽 `getChannelVideosRawPage`（首屏 browseId+params / 续页 continuation）与 `fillChannelInfo`（补频道名/id/头像）复用。
- **转发层**：`VideoRepository.youtubeHomeFeedPage(previousContinuation)` 读关注频道、空→空页；头像回写 store 在此处理，UI 无感知。
- **UI（TV `RecommendScreen` + 移动 `HomeScreen` 共用）**：`Success.youtubeContinuation` 字段；首屏 `endReached=page.endReached`；续页 `(current+page).distinctBy{it.bvid}.sortedByDescending{it.pubdate}`、`endReached=page.endReached`。滚动到底连续追加更早视频。
- **缓存保持简单**：Room 缓存只存首屏快照、**不落盘 continuation**；10min 内 cache 命中视为单页到底不续翻（现状不变）。
- **CI 稳健性**：`android-build.yml` debug 发布步骤（`gh release edit/upload`）加退避重试，不再被 GitHub API 偶发 503/EOF 标红。

### 待真机验证
- TV 首页 YouTube 热门 tab：下滑触底后**每次到底追加一批更早视频**，能逐页逼近最早，`endReached` 不再误判。
- 移动端首页 YouTube 分区：下滑触底连续翻页；切走再切回保留续页状态。
- 缓存路径：10min 内冷启动显示缓存快照、单页到底（不变）；动态 tab 关注流仍正常合并进 B 站动态。

---

## v3.0.4-alpha.1

**TV 覆盖层/长按弹窗返回焦点恢复**:UP 主页、YouTube 频道主页(内容来源)返回与动态长按操作菜单(`BiliActionSheet`)关闭后,焦点不再丢失。这两处都是**屏内覆盖层**(非 `Dialog`),关闭时聚焦节点被移除,Compose 不会自动把焦点还给底下网格 → 返回后焦点停在空白处(侧栏头像)。现统一走网格 `restoreFocusRequestKey` 恢复,精确拉回进入覆盖层前的那张卡片。

### 变更
- **UP 主页 / YouTube 频道主页返回恢复卡片焦点**:新增 `requestContentGridRestore`,内容来源覆盖层返回走网格恢复(而非落 tab 后被延迟焦点回落清掉),焦点回到进入前的卡片。
- **动态长按操作菜单关闭恢复卡片焦点**:`BiliActionSheet` 关闭(Back / 点赞 / 稍后再看)复用 `focusRestoredItemKey` 拉回刚长按的卡片;选中会跳转的项(评论 / 去 UP 主页)置 navigating 跳过恢复,避免焦点被抢到菜单底下隐藏的网格上。
- **覆盖层返回期间抑制侧栏头像 autoConfirm**:防覆盖层关闭后的延迟焦点回落把焦点丢到头像并 autoConfirm 打开「我的」页。

### 待真机验证
- TV 从 YouTube 频道主页返回后,焦点是否落在进入前那张卡片。
- 动态长按弹窗按 Back 关闭后,焦点是否回到刚长按的卡片。

---

## v3.0.3

**稳定版:YouTube 评论/相关视频接入 + TV 焦点打磨 + 更新稳定性。** 对齐 LibreTube 补全 YouTube 评论区(TV + 移动端双端展示)与相关视频(`/next` secondaryResults 的 `compactVideoRenderer`);TV 动态长按操作菜单从 `Dialog` 改屏内覆盖层并加显式焦点陷阱,修 D-pad 上下键丢焦点逃逸到网格;修 YouTube 主页视频时长误读固定值(主页全部视频统一显示 2:58——`parseDuration` 把缩略图宽高等单段纯数字当秒,现收紧为只接受含冒号的真实时长);GitHub 在线更新 `/releases` 大响应间歇性 504(改 `per_page=30` 分页 + 5xx/网络错指数退避重试);WebDAV 备份/还原新增 Piped 配置(`piped_config.json`,含 `youtubeUsePiped` 开关 + 实例 URL)。

### 变更
- **YouTube 评论展示**(TV + 移动端):对齐 LibreTube `/next` 评论区解析渲染。
- **YouTube 相关视频**(TV + 移动端):`/next` secondaryResults 的 `compactVideoRenderer`。
- **TV 动态长按菜单焦点修复**:`BiliActionSheet` 改屏内覆盖层 + 显式焦点陷阱,修 D-pad 上下键丢焦点。
- **YouTube 主页时长误读修复**:`parseDuration` 只接受含冒号的真实时长,拒绝缩略图宽高等单段纯数字,修全部视频显示 2:58。
- **GitHub 更新 504 修复**:`/releases` 改 `per_page=30` 分页 + 5xx/网络错指数退避重试。
- **WebDAV 备份/还原含 Piped 配置**:新增 `piped_config.json`,旧备份缺文件静默跳过。

---

## v3.0.3-alpha.3

**YouTube 主页视频时长误读固定值**:YouTube 主页(热门→关注动态)卡片时长走 `parseLockupViewModel`,用 `collectStrings` 把整个封面子树所有字符串叶子(含缩略图 `width`/`height`/`backgroundColor` 等**纯数字**)都扫一遍,再取第一个"像时长"的字符串。而 `parseDuration` 把单段纯数字直接当成秒,于是首个匹配到的是同一响应里所有卡片都一致的缩略图尺寸数值,导致整个主页所有视频时长都显示成同一个常量 `2:58`(178 秒),真实时长角标 `thumbnailBadgeViewModel.text` 根本没被读到。本版 `parseDuration` 改为只接受**含冒号**的真实时长格式(`MM:SS`/`HH:MM:SS`)并校验秒位在 0..59,单段纯数字一律拒绝,各卡片时长恢复各自真实值。

### 变更
- **`parseDuration` 收紧**:必须含冒号 + 秒位 0..59,拒绝缩略图宽高等单段纯数字,修 YouTube 主页全部视频时长统一显示 2:58。

### 待真机验证
- YouTube 主页各卡片时长是否各显示各的真实值(不再统一 2:58)。

---

## v3.0.3-alpha.2

**TV 动态长按操作菜单显式焦点陷阱(续修)**:alpha.1 把 `BiliActionSheet` 改成屏内覆盖层后,D-pad 上下键会把焦点逃逸到弹窗背后的网格卡片——覆盖层只在首/末项拦截方向键,中间项放行给 Compose 默认焦点遍历,而遍历会解析到背后网格,一按上下高亮即消失(丢焦点)。本版改为显式焦点陷阱:每项各自持有 `FocusRequester`,上下/左右键全部消费并手动在启用项间移焦(越过禁用项、到边界即停),Back 交回外层 `BackHandler`,焦点永远锁在菜单内,不再依赖默认遍历。

### 变更
- **`BiliActionSheet` 显式焦点陷阱**:每项独立 `FocusRequester` + 方向键全消费手动移焦,修上下键丢焦点逃逸到背后网格。

### 待真机验证
- 动态长按菜单:弹出后 D-pad 上下在「查看评论/点赞/稍后再看/UP主空间」间移动不再丢焦点,OK 触发,Back 关闭。

---

## v3.0.3-alpha.1

**TV 动态长按操作菜单焦点修复**:动态页长按卡片弹出的操作菜单(`BiliActionSheet`)原用 `Dialog` 独立窗口,TV 上窗口焦点不切过去,D-pad 下键被背后网格的 `onPreviewKeyEvent` 拦截,焦点一直卡在首项「查看评论」无法选其它项。改为屏内覆盖层(Box 蒙层 + `BackHandler`),对齐 `SpeedTestDialog` 等 TV 弹窗模式,焦点回到同一窗口内,D-pad 上下可在菜单项间正常移动。

**YouTube 相关视频解析(诊断中)**:相关视频解析 `root.keys` 是属性非函数,改 `root.keys.take(8)` 修编译错误;加诊断日志定位评论区/相关视频区解析为 0(parseCommentPage 打 section/renderer 计数、parseRelatedVideos 打 twoCol/secondary/parsed/rootCompact 计数)。

### 变更
- **TV 动态长按菜单改屏内覆盖层**(`BiliActionSheet`):`Dialog` → Box 覆盖层 + `BackHandler`,修 D-pad 焦点卡首项无法移动。

### 待真机验证
- 动态长按菜单:弹出后 D-pad 上下可在「查看评论/点赞/稍后再看/UP主空间」间移动,OK 触发,Back 关闭。

---

## v3.0.2

**稳定版**:YouTube 播放链路加固 + 关注流可扩展。自 v3.0.1 稳定版后的全部 alpha 修复与功能(alpha.1–alpha.32)合入。

### 主要变更
- **YouTube 播放器清晰度选择恢复**:DASH 自合成兜底支持多档清晰度(全 videoCandidates 多 Representation + 手动选档),清晰度菜单按分辨率去重(每 height 一档,对齐 LibreTube getAvailableResolutions)。
- **DASH 切清晰度播放失败修复**(两个独立失败点):①自合成 MPD 多 codec 变体 Representation id 重复(全 `0_0`)→ `buildVideoTrack` 改 `id=v.itag`;②混合容器(H264 MP4 + VP9 WebM)塞同一 AdaptationSet 致 ExoPlayer 用错 extractor 解析 init 段 EOF → `buildDashManifest` 视频轨按 mimeType 分组独立 AdaptationSet。
- **SABR RELOAD 死循环守卫**:attestation 视频 RELOAD 后直接落 ≤1080p DASH/HLS 兜底,不再死循环。
- **NewPipe-first 主路径**:resolve 先走 visionOS NewPipe SABR→DASH 兜底,解耦坏 WEB WebView 收割门卫。
- **关注流分批增量拉取 + Room 逐频道缓存**:几百频道可扩展,对齐 LibreTube LocalFeedRepository。
- **在线更新装旧缓存 APK 修复** + **更新后启动清空实时日志**。

### 待真机验证
- 切清晰度(1080p VP9+AVC 两轨)后不再 EOF,VP9/H264 各用正确 extractor。
- 回归:默认/Auto 多 Representation 自动选轨、4K(2160p VP9)仍可播、关注流几百频道不空白。

---

## v3.0.2-alpha.32

**DASH 切清晰度 init 段 EOF 修复(自合成 MPD 混合容器塞同一 AdaptationSet)**:alpha.31 的 `id=v.itag` 修复已应用,但真机日志显示切到 1080p 时**初始 init 段加载就 EOF**(不是段边界切 codec)——能播 VP9 轨(`videoFmt=Format(0_243,...,video/webm,vp9)`),但切到 H264(MP4)轨 init 段就 `InitializationChunk.load` → `FragmentedMp4Extractor.readAtomPayload` → `java.io.EOFException`。根因是 `buildDashManifest` 把**全部视频轨(H264 MP4 + VP9 WebM 混合)塞进一个 `<AdaptationSet>`**,其 `mimeType` 取第一条轨(VP9→`video/webm`),ExoPlayer 按 AdaptationSet mimeType 选单一 extractor,加载 H264(MP4)轨 init 段时用 MatroskaExtractor 解析 MP4 → EOF。对照 LibreTube `DashHelper.createManifest` 按 `stream.mimeType` 分组建独立 AdaptationSet,修复为 `buildDashManifest` 视频轨按 mimeType 分组到独立 AdaptationSet(id 0,1,2…),audio 单独一个。详见 docs/youtube-dash-fallback-plan.md「alpha.98」。

### 变更
- **DASH 自合成 MPD 视频轨按容器分组**(`buildDashManifest`):`info.videoTracks.groupBy { it.mimeType }` 每组生成独立 `<AdaptationSet>`,H264 MP4 / VP9 WebM 各得正确 extractor,不再用错 extractor 解析 init 段。

### 待真机验证(切清晰度,读 `logs_live.log`)
- 切 1080p(VP9+AVC 两轨)后初始 init 段不再 `EOFException`,VP9/H264 轨各用正确 extractor 加载。
- 回归:默认/Auto 多 Representation 自动选轨、4K(2160p VP9)仍可播。

---

## v3.0.2-alpha.31

**DASH 切清晰度播放失败修复(自合成 MPD 多 codec 变体 Representation id 重复)**:真机日志实锤切到 1080p 后 MPD 有 VP9+AVC 两轨,ExoPlayer 段边界(~9.6s)自动切 codec 时 `InitializationChunk.load` → `FragmentedMp4Extractor.readAtomPayload` → `java.io.EOFException`,每次重试都在 pos=9644ms 确定性失败。根因是 `buildDashFallbackFromNewPipe` 的 `buildVideoTrack` 所有视频轨 `id=0`,MPD 里多个 `<Representation id="0_0">` 重复 ID——alpha.97 把手动选档从「单轨」改成「该分辨率全部 codec 变体」后,1080p 两轨都叫 `0_0`,ExoPlayer 切轨时加载错 init 段 → EOF。对照 LibreTube `DashHelper.createVideoRepresentation` 不给 `<Representation>` 设 `id`(ExoPlayer 自动分配唯一 ID),修复为 `buildVideoTrack` 改 `id=v.itag`(对齐 SABR 路径),保证每个 Representation ID 唯一。详见 docs/youtube-dash-fallback-plan.md「alpha.98」。

### 变更
- **DASH 自合成 Representation id 唯一化**(`buildDashFallbackFromNewPipe`):`buildVideoTrack` 的 `id` 从 `0` 改为 `v.itag`,多 codec 变体同分辨率时 MPD 不再有重复 `<Representation id="0_0">`,ExoPlayer 切轨加载正确 init 段。

### 待真机验证(切清晰度,读 `logs_live.log`)
- 切 1080p(VP9+AVC 两轨)后不再 `EOFException`,段边界 codec 切换正常,不再 pos=9644ms 反复重试。
- 回归:默认/Auto 多 Representation 自动选轨、4K(2160p VP9)仍可播。

---

## v3.0.2-alpha.30

**YouTube 4K 恢复 + 播放器清晰度选择(兜底提前 + DASH 多档,对齐 LibreTube)**:真机实锤 DASH 自合成兜底能出 4K(2160p VP9,推翻「4K 两路全堵/接受 ≤1080p」终态——alpha.86 那两路都是 SABR 协议路径,DASH 直链是第三条路绕开 attestation)。本版把 4K 可用性从「SABR 死循环 8 次 RELOAD 等 ~27s 才掉 DASH」提到「首次 RELOAD 即落」,并补回 alpha.81 移除的清晰度选择。

### 变更
- **兜底提前**(`SabrMediaFetcher`):`processPart` 的 `RELOAD_PLAYER_RESPONSE` 分支在 `storeReloadTokenSlot` 后**立即抛 `SabrTerminalException`**,不再等读完响应里 ~8 个 RELOAD part → 首次 RELOAD 即 evict → 重进 resolve 见 `reloadCount>0` → DASH 兜底出 4K。等待从 ~27s 降到一次 RELOAD。
- **RELOAD 计数稳健化**(`SabrStreamRegistry`):`Entry` 加 `videoId`(registerByVideoId 填充),fetcher 计数改用**会话自己的 videoId**(恒可得),替代 payload 解码 `f4=videoId`(36B 短变体解出 null → 旧逻辑计数恒 0 → 死循环守卫永不触发隐患)。`videoId` 字段放 `Entry` 参数末尾(否则挤错 `windowStartMs` 位置实参编译失败)。
- **SABR 清晰度选择恢复**:`buildSabrPlaybackInfo` 手动选档(`preferredQualityId != null`)时 `videoTracks` 只建选中 itag 单条(真正生效),默认/Auto 保持 alpha.81 多 Representation 自动选轨(不回归)。TV 端 Main 面板加回「清晰度」项 → Quality 面板各档切换;移动端底栏加回 HD 按钮 + 下拉菜单。
- **DASH 自合成多档 + 按分辨率去重**(`buildDashFallbackFromNewPipe`):自合成分支从单档改全 `videoCandidates` 多 Representation(每条带 range 的视频流各构一条 `PlaybackTrack`,`buildDashManifest` 合成多 Representation MPD);**清晰度菜单按 `height` 去重**(对齐 LibreTube `getAvailableResolutions`,每分辨率一档纯 `"720p"`,codec 由 ExoPlayer 按设备硬解能力自动选);手动选档回该分辨率全部 codec 变体,默认/Auto 回全部自动选轨。原 `PlaybackQuality(0,"XXXp DASH 兜底")` 单档删除。

### 待真机验证(播 `jNl6YkkzKxw`,读 `logs_live.log`)
- 只一次 `RELOAD_PLAYER_RESPONSE`(count=1)即 `SABR dead-loop guard` → `自合成DASH` itag313 2160p,首帧出现时间明显早于之前。
- 画质菜单:720p 只一个选项(不再 VP9/H264 重复);选 720p/1080p 实际播对应分辨率(SABR 路径),选 2160p → RELOAD 后落 DASH 出 4K;已落 DASH 的视频菜单列各分辨率可降档。
- 回归 `D2kXTmSPUJo`(≤1080p 不需要 attestation)确认 SABR 正常播、无 RELOAD、清晰度菜单可选档。

---

## v3.0.2-alpha.29

**YouTube 关注流改分批增量拉取 + Room 逐频道缓存(对齐 LibreTube LocalFeedRepository,几百频道可扩展)**:旧模型一次性 async+awaitAll + 外层 withTimeoutOrNull 预算(动态 10s 上限/TV 固定 5s)在几百频道下结构性必超时整批空白。重构为:①`getSubscriptionsFeed` 按频道 `chunked(5)` 分批并发,每批就绪回调 `onChunkReady`(调用方拉到一批 merge 一批),每累计 50 频道 delay 500-1500ms 防节流,单频道独立容错**无外层全局超时**;②缓存从 DataStore 单 key 全量 JSON 换 **Room(SQLite)逐频道行**(`YoutubeFeedEntity`/`YoutubeFeedDao`/`FeedDatabase`,新增 KSP2 2.3.11 + Room 2.8.0),增量刷新只写当前频道行;③动态 tab + TV 增量 merge,home 放宽超时 per-channel 容错。详见 docs/youtube-dash-fallback-plan.md「alpha.98」。

## v3.0.2-alpha.26

**NewPipe-first 主路径(alpha.93,解耦坏 WEB WebView 收割门卫)**:alpha.25 的自合成 DASH 因 resolve 仍先走 WEB+WebView harvest(该收割已坏——真机 ssl handshake failed / browser session load 两次失败)→ 被挡在门外**触达不到**。本版把 NewPipe 提为一级路径(对齐 LibreTube 直调 `StreamInfo.getInfo`):resolve() 在 signatureTimestamp 后、WEB client loop 前,先试 visionOS NewPipe SABR → 自合成 DASH/HLS 兜底,全失败才落 WEB /player last resort(classic reload-closure/DASH n-decrypt)。纯复用现有函数零新逻辑,播放器零改动。alpha.91 Fix A(status=2 用 PoTokenWebView 重铸)+ Fix B(getIosClientPoToken→null)在此主路径生效。SABR 播不了的 attestation/RELOAD 视频现在真正落到 alpha.92 自合成 DASH。详见 docs/youtube-dash-fallback-plan.md「alpha.93」。

## v3.0.2-alpha.25

**复活自合成 DASH 主兜底(对齐 LibreTube createDashSource)**:SABR 播不了的 attestation/RELOAD 视频,改走自合成 DASH——从 NewPipe 流顶层读已解密 URL(content)+ init/index range 拼 `<SegmentBase>` 合成 MPD,提为主兜底(优先于 dashMpdUrl/HLS)。当初放弃基于诊断误判(itagItem.toString 看不出字段,实则在 stream 顶层,同 fork `738c3d4` 可读)。播放器零改动复用 buildDashManifest→DashMediaSource,带 range 守卫零回归。详见 docs/youtube-hd-playback.md row 100。

## v3.0.2-alpha.10

> ⚠️ **更正(已推翻)**:本条「两次选轨不一致致 RELOAD」的归因**已被推翻**——活动路径 `SabrMediaFetcher` 已把播放器选中的 videoFormat 编码进 `preferredVideoFormatIds` 发出,对齐 `session.videoFormatId` 是 no-op;RELOAD 真因是 NewPipe visionOS 拿到**未 attested 的 ustreamerConfig**(LibreTube 默认走 Piped 拿已 attested 的 WEB-bound config 故能播),与 itag 选择无关。详见 `docs/youtube-hd-playback.md`「alpha.83 更正」段。本条保留作历史排查记录,不再代表当前认识。

**SABR 会话 videoFormatId 与播放轨道 itag 不匹配 → RELOAD 死循环修复**(测试 alpha):真机日志第一个视频 qPR91wHXPvo 能播、第二个 jNl6YkkzKxw 无限 `RELOAD_PLAYER_RESPONSE`。根因是**两次选轨不一致**——harvest 盲取最高分辨率首条作会话 `videoFormatId`(jNl6YkkzKxw → itag313 2160p VP9),`buildSabrPlaybackInfo` 按 `youtubeDefaultQuality.maxHeight` 上限选播放轨道(itag136 720p H.264)。服务端会话绑 313、客户端请求 136 → RELOAD 死循环;visionOS reload 重打 /player 后新会话仍绑 313,循环不止。第一个视频能播是因为其最高分辨率(itag137)恰好等于播放选轨。

### 变更
- **harvest 选轨对齐播放选档**(`YoutubePlaybackResolver`):把 `youtubeDefaultQuality` 传进 `buildSabrSessionFromNewPipe` / `buildSabrSessionFromReloadPlayer`,用与 `buildSabrPlaybackInfo` 完全相同的 `maxHeight` 选档逻辑选会话 `videoFormatId`,而非盲取最高分辨率首条。两条 harvest 路径(NewPipe + visionOS reload)都修。
- **诊断日志**:harvest 选轨结果(`NewPipe SABR harvest: ... defaultItag=... firstVideo=itag...`)+ `buildSabrPlaybackInfo` 日志补 `sessionVideo=itag...`,真机确认会话格式与播放轨道匹配。

### 待真机验证(播 `jNl6YkkzKxw`,读 `logs_live.log`)
- `NewPipe SABR harvest: ... defaultItag=136 firstVideo=itag136(720p)` — harvest 选轨与播放一致。
- `SABR PlaybackInfo: ... sessionVideo=itag136 selected=itag136` — 会话格式 == 播放轨道。
- 不再出现 `RELOAD_PLAYER_RESPONSE` 死循环,视频正常出帧。

---

## v3.0.2-alpha.9

**SABR RELOAD 双线诊断 Phase 2 修复 + Fix T 取证定论**(测试 alpha,诊断不改默认播放行为):alpha.8 真机日志**一次 Phase 2 reload 尝试都没发过**——`storeReloadToken` 对每次 RELOAD part(rn=0..7,单次尝试约 8 个)都 +1 且从不重置,resolve 重跑时 count 已 16 > MAX=3,reload 尝试永远被 cap 跳过。本版修复该计数污染,**并** Fix T 取证一锤定音。

### 变更
- **reload cap 计数污染修复**(`YoutubePlaybackResolver`):每次 `consumeReloadToken` 到 token 就把 count 归零 → 每个 resolve 周期**恰好尝试一次** visionOS /player reload。consume 本就是原子 one-shot-per-token,累积 count 对 loop 兜底冗余,cap 只挡诊断不改行为。`MAX_RELOADS` 保留待完整闭环(DASH 落底)用。
- **Fix T 取证定论**:`NewPipeHolder: PoTokenProvider set` 但整个日志 **`BiliTvPoToken` 零条入口日志**——`getWebClientPoToken`/`getIosClientPoToken` 一次没被调,而 NewPipe visionOS `getInfo` 明明跑了(建出 `NewPipe SABR session`)。→ **visionOS getInfo 完全绕开 `BiliTvPoTokenProvider`**,`cached` 恒空是必然。**根治方向改道**:不是修 provider cache,而是 resolver 自铸 token **注入 visionOS /player**(正与 Phase 2 回传同一件事)。若 Phase 2 回传成功则无需另做注入。

### 待真机验证(播 `jNl6YkkzKxw`,读 `logs_live.log`)
- **Phase 2**(`YtResolver`):这次应看到 `SABR reload path: videoId=jNl6YkkzKxw reload#0 tokenLen=138` → `SABR reload session: sabrUrl present=YES/NO` → YES 则 `SABR reload playback ready: sid=...` + `FORMAT_INITIALIZATION_METADATA`/`MEDIA_END` → **起播 = Phase 2 成立**;NO 则转 Fix T 注入方向。

---

## v3.0.2-alpha.8

**SABR RELOAD 双线诊断**(测试 alpha,诊断级不改默认播放行为):alpha.7 崩溃修复后 RELOAD 诊断稳定(reloadTokenLen=144 恒定)。本版并行取证两条修复路径——Fix T(根治 token 缓存链路)+ Phase 2(RELOAD 回传重打 visionOS /player),一轮云编译同时看两边真机日志。

### 变更
- **Fix T 取证**(纯日志):`BiliTvPoTokenProvider` 各 provider 方法加入口/结果日志——定位 getInfo 期间到底哪个被调、缓存为何空(疑:visionOS 走 `getIosClientPoToken`→null→缓存恒空→回退 resolve-minted 128B **WEB** token 与 visionOS 绑定的 ustreamerConfig 不匹配→RELOAD)。
- **Phase 2 取证**(RELOAD 回传,成功即试用):
  - `SabrStreamRegistry`:新增 `pendingReloads`(reloadToken 停车,独立于 sessions,**evict 不清**)+ `reloadCounts`/`MAX_RELOADS=3` 计数防死循环。
  - `SabrMediaFetcher.processPart` RELOAD 分支:把 reloadToken 停车进 registry。
  - `InnerTubeClient`:新增 `Client.VISION_OS`(镜像 NewPipe visionOS client)+ `postVisionOsPlayerReload`(GAPIS + body + `playbackContext.reloadPlaybackContext.reloadPlaybackParams.token`)。
  - `YoutubePlaybackResolver`:`parseSabrData` + `buildSabrSessionFromReloadPlayer` + resolve() 重进时 `consumeReloadToken` → 重打 visionOS /player 换新会话,成功即注册播放。reloadToken 是 reload 凭证,**不是** poToken 替代(StreamerContext 仍用 provider-cached/resolve-minted 128B)。
- **不改默认播放行为**:RELOAD 仍 terminal → evict → 错误重试;仅当 reload 回传成功建会话时才试用新会话。完整闭环(UI error-budget 解耦 + MAX_RELOADS 落 DASH)留诊断通过后。

### 待真机验证(播 `jNl6YkkzKxw`,读 `logs_live.log`)
- **Fix T 侧**(`BiliTvPoToken`):getInfo 期间看到 `getIosClientPoToken → null`(或 visionOS provider 入口)→ 证实缓存为何空,定根治方向。
- **Phase 2 侧**(`YtResolver`):`storeReloadToken ... tokenLen=144` → `SABR reload session: sabrUrl present=YES/NO` → YES 则 `SABR reload playback ready: sid=...` + 后续 `FORMAT_INITIALIZATION_METADATA`/`MEDIA_END` → **起播 = Phase 2 成立**;NO 则查 body 复刻或转 Fix T。

---

## v3.0.2-alpha.7

**RELOAD 解码崩溃修复**(测试 alpha):alpha.6 真机(`jNl6YkkzKxw`)每次 fetch 都抛 `IndexOutOfBoundsException: toIndex (N) is greater than size (M)`(N=279775/443615/5623/80,M=100/11),播放器 retry 3 次后放弃。根因=alpha.6 新增的 `decodeReloadPlayer` 对 base64 解出的**非 protobuf 字节**用 `ProtoReader` 遍历,读到越界 LEN 长度 → `ProtoWire.kt:119 data.copyOfRange(s,s+len)` 抛(项目唯一 to 可 > size 的 copyOfRange)。本版加两层防御:通用越界保护 + 诊断解析 try-catch,崩溃消失、RELOAD 诊断稳定。仍按 Phase 1 evict(诊断中间态,播放修复在 Phase 2 回传 reload context 重打 /player)。

### 变更
- **`ProtoReader` WIRE_LEN 越界保护**(`ProtoWire.kt`):`s+len>end` 时跳到结尾返回空字节,不 `copyOfRange`——通用防任何坏/截断 proto 崩(RELOAD 内层 base64 解出的非 protobuf 字节即触发源)。
- **`decodeReloadPlayer` 整体 try-catch**(`SabrProto.kt`):解析失败返回空 dump 不抛,`processPart` 仍打 RELOAD 日志,诊断稳定。
- **不改播放行为**:RELOAD 仍按现逻辑 terminal(Phase 1),Phase 2 才回传 reload context。

### 待真机验证
- 播 `jNl6YkkzKxw`,读 `logs_live.log`,确认**不再出现** `IndexOutOfBoundsException: toIndex`,且 `RELOAD_PLAYER_RESPONSE` 诊断行稳定(不因 payload 内容差异崩溃)。

---

## v3.0.2-alpha.6

**RELOAD 解码对齐权威 schema + 定位正确修复方向**(测试 alpha,诊断不改播放行为):alpha.5 的 RELOAD 解析真机发现新格式把 videoId/token 套进额外一层 field1(原解析只看顶层→全 null),本版改**递归下钻**;并**联网查证 LuanRT/googlevideo 权威 proto**,坐实 `ReloadPlaybackParams.token` = 整串 base64(要回传新 /player 的凭证,非 poToken),纠正了「token-swap 重试」的错误方向——正确修复是回传 reload context 重打 /player 换新 sabrUrl。

### 变更
- **`SabrProto.decodeReloadPlayer` 递归下钻**:兼容新旧嵌套(新格式 f4/f5 套在额外 field1 里),输出 `reloadToken`(整串 base64,ReloadPlaybackParams.token)+ 再解一层的 `videoId`/`innerToken`/`field7`。
- **对齐权威 schema**(`reload_player_response.proto`):`ReloadPlaybackContext{reload_playback_params:{token}}`。reloadToken 是服务端下发的 reload 凭证,**不是 poToken**;27B 短串是内层子 token,非凭证。
- **`SabrMediaFetcher` log**:`reloadTokenLen`/`reloadTokenDecodedHex`/`innerToken`/`innerTokenDecodedHex`/`field7Hex`。
- **不改播放行为**:RELOAD 仍按现逻辑 terminal,不引入回归。
- **docs §6.16 补权威处理流程**:`SabrStreamingAdapter` 收到 RELOAD → 回调消费方 → 重打 /player(带 reloadPlaybackContext)换新 sabrUrl+ustreamerConfig → 清 formats 重试;Phase 2 改走此路径。

### 待真机验证
- 播 `jNl6YkkzKxw`,读 `logs_live.log` 的 `RELOAD_PLAYER_RESPONSE` 行,确认 `reloadToken` 长度/稳定性/含 videoId,为 Phase 2(visionOS /player 重打 + 回传 reload context)定实现。

---

## v3.0.2-alpha.5

**SABR RELOAD_PLAYER_RESPONSE 结构化解析(诊断,不改播放行为)**(测试 alpha):定位 YouTube 视频 `jNl6YkkzKxw` 无法播放的根因链路——WEB `/player` 全被 PO 锁死 → 回退 SABR → 首段即收到 RELOAD_PLAYER_RESPONSE → 代码当 terminal → 播放失败。本版新增结构化解析,证明服务端 RELOAD payload 内层 base64 解出的 proto 含 **videoId + 一枚新 token(field5) + field7 raw**,而非泛泛的「重打 /player」指令,为后续「token 换入同 sabrUrl 重试」(Fix A)铺路。

### 变更
- **`SabrProto.decodeReloadPlayer` 新增**:结构化解析 RELOAD payload(顶层 `f1{f1:base64}`,base64 再解一层),提取 `field4=videoId` / `field5=token`(+再解码 hex) / `field7=hex`,多 base64 变体候选优先取带 videoId 的。
- **`SabrMediaFetcher` RELOAD 分支打全量 log**:`videoId`/`token`/`tokenDecodedHex`/`field7Hex`,真机一次判哪字段是可用的 poToken。
- **不改播放行为**:RELOAD 仍按现逻辑 terminal,不引入回归。

### 待真机验证
- 播 `jNl6YkkzKxw`,读 `logs_live.log` 的 `RELOAD_PLAYER_RESPONSE` 行,确认 field5 再解出的字节 vs field7 哪个是可用的 poToken,据此定 Fix A 的 token 提取字段。

---

## v3.0.2-alpha.4

**TV 视频退出焦点被头像抢占根治**(测试 alpha):退出视频后焦点恢复 effect 成功把焦点拉回原视频卡片,但约 250~300ms 后 Compose 焦点系统在内容从 `SaveableStateHolder` 还原后做了一次「延迟焦点回落」,把焦点落到侧栏第一个可聚焦节点(头像),用户看到焦点环跳到头像/「我的」页 = 「焦点消失」。根因是现有 `suppressAccountAutoConfirm` 只抑制了头像的 autoConfirm(不打开「我的」页),**没阻止头像「接收焦点」**,且抑制在 `restore success` 那一刻就被撤掉,比延迟回落早。

### 变更
- **`BiliFocusableSurface` 加 `enabled` 参数**:false 时在 `focusable()`/`clickable()` 之后加 `focusProperties { canFocus = false }`,让节点真正不可聚焦(而非仅抑制 autoConfirm)。
- **`AppSidebar` 抑制时侧栏不可聚焦**:视频退出恢复窗口内,头像 + 导航项传 `enabled = !suppressAccountAutoConfirm`,延迟焦点回落无处可落,只能留在视频卡片。
- **`AppShell` 延长抑制窗口**:`clearFocusRestoreRequest` 从立即清 `playbackFocusRestoreDestination` 改成延迟 400ms 清(新增 `PlaybackFocusRestoreSuppressHoldMs`),覆盖 ~250~300ms 的延迟回落;延迟清不会让恢复 effect 重跑,backstop(600 帧 ≈ 10s)也远长于 400ms 不会误清。

### 待真机验证
- 退出视频后焦点稳定停在原视频卡片,不跳头像、不打开「我的」页。
- 日志 grep `BiliMT:Focus` 确认 `restore success` 后不再出现 `avatar focused`。
- 回归:正常侧栏导航(头像/导航项聚焦、autoConfirm 打开「我的」页)不受影响。

---

## v3.0.2-alpha.3

**YouTube 订阅流全面修复排序与完整性**(测试 alpha):移动端「动态」合并 YouTube 关注的排序不对 + 不全,根因 5 个,本版逐一修掉,并把 TV 首页「YouTube 热门」tab 对齐成关注动态。

### 变更
- **订阅流 RSS + InnerTube 并行拉取后按 videoId 合并**:每频道并发发轻量 RSS GET 与 InnerTube `/browse`,RSS 提供精确 `publishedAt`,InnerTube 补全 `duration`/`liveNow`/`isUpcoming`/`badge`/`viewCount`/头像。修复 RSS 优先策略丢弃 Shorts/直播/首映、duration 全为 0 的问题;任一路失败降级用另一路,互不影响。
- **`perChannel` 8→15**:对齐 RSS 实际返回量,不再静默丢第 9-15 条。
- **`pubdate` 兜底为当前时间**:直播/首映/解析异常视频不再沉底到 1970 年。
- **可观测性**:RSS 拉取失败、InnerTube 失败、合并统计日志(`YoutubeFeed` tag);RSS 解析失败日志(`YoutubeRSS` tag)。
- **TV 首页「YouTube 热门」tab 对齐关注动态**:`getHomeSectionVideos(YoutubeTrending)` 从拉 YouTube 热门改为拉关注频道订阅流,与移动端首页/动态一致;未关注/超时返回空。

### 待真机验证
- 移动端「动态」tab:YouTube 关注视频正常展示,无沉底 1970 年视频;直播/首映预告卡片出现;duration 正确;高产频道视频数比之前多。
- TV 首页「YouTube 热门」tab:显示关注频道的订阅流。

---

## v3.0.2-alpha.2

**发布构建合并为单一 universal APK**:发布阶段不再按 ABI 拆成 `arm64-v8a`/`armeabi-v7a` 两个包,改产出一个同时含两个 ABI 的 `BiliMT-<版本>.apk`,一个包同时适配 TV、手机和两种盒子架构,免去用户挑 ABI、下错装不上。`app/build.gradle.kts` 的 `targetAbi` 本地单 ABI 调试参数保留,debug 构建本就是 universal 不受影响。

---

## v3.0.1

**稳定版:IPTV 完整接入 + TV 交互打磨**(v3.0.0 稳定版后的 patch 线提升为稳定版)。自 v3.0.0 起 100 个提交,核心是 IPTV 从零到完整落地(TV + 移动端双端),以及 TV 端搜索/历史/设置/焦点交互的系统性打磨。

### 主要变更
- **IPTV 完整接入(TV + 移动端)**:设置页源配置(URL/账号/密码 + 连通性校验 + 自动补 https)、直播页 IPTV tab、TV 端 TVBox 式频道列表侧栏(确认键开关/左右切台/上下切线路)、断流自动切镜像源、强制 IPv4 明文数据源(302 重定向按客户端 IP 族选节点,IPv6 不可路由真机黑屏根因)。
- **IPTV 频道缩略图拉流截帧**:进 IPTV tab 懒加载截当前可见频道,会话级缓存每次进列表重截;截帧方案从 ImageReader(本机 codec 私有格式 0x7fa30c06 与 RGBA_8888 不匹配全失败)切到 SurfaceTexture+EGL 离屏 glReadPixels,并修掉 stall 看门狗误杀慢源(6s 启动宽限期)、并发截帧(信号量 3)、HandlerThread 同线程约束等。
- **TV 搜索栏 5 项优化**:源切换单按钮循环、键盘自适应、IME 输入、返回重搜、侧栏重置。
- **TV 历史合并本地 YouTube**(未登录也显示)+ YouTube 卡片绿框识别。
- **YouTube 增强**:字幕接入(WebVTT 直拉)、TV 端默认画质/默认倍速设置、gl/hl 内容地区设置、TVHTML5 client 取流试验、退役 classic SABR n-decrypt 兜底。
- **TV 设置/UI 打磨**:侧栏+设置页焦点循环导航、设置焦点乱序修复、WebDAV 保存前校验+自动补 scheme、备份还原动画、视频退出焦点恢复。

---

## v3.0.1-alpha.33

**IPTV 缩略图截帧换方案——ImageReader 在本机不可行,切 SurfaceTexture+EGL 离屏(测试 alpha)**:alpha.32 真机日志 `logs_live.log` 实锤另一层根因,10 个频道截帧全抛同一异常:
```
UnsupportedOperationException: The producer output buffer format 0x7fa30c06
doesn't match the ImageReader's configured buffer format 0x1
```
`0x7fa30c06` = 这台电视硬件解码器的**私有/YUV 输出格式**,`0x1` = RGBA_8888(ImageReader 请求的)。解码器往 ImageReader 的 Surface 写帧时 codec 输出 buffer 格式必须与 ImageReader 配置格式一致,本机给的是私有格式 → 直接抛异常,0 成功。**不是 stall 看门狗、不是慢源、不是超时**——是 ImageReader 方案本身在这台设备从根上不可行,阈值再调也救不回。

### 变更
- **新增 `IptvThumbnailCapturerEgl`(方案一)**:`SurfaceTexture` 接解码器输出(不要求格式协商,接受私有格式)→ EGL 离屏 pbuffer surface + OES 外部纹理 + shader 画全屏 quad → `glFinish` → `glReadPixels` 读回 RGBA 转 Bitmap。这是 media3 播放器截帧的标准真离屏路径,格式问题在源头不存在。
- **`IptvThumbnailManager` 切到 EGL capturer**(`IptvThumbnailCapturerEgl`);ImageReader 版 `IptvThumbnailCapturer` 保留对照不删。
- **复用 alpha.32 全部修复**:`IptvDataSourceFactory` 强制 IPv4、`LiveLoadErrorHandlingPolicy` 重试 7 次、stall 看门狗 6s 启动宽限期 + 4s 真 stall 重挂(帧可用信号改 `OnFrameAvailableListener`)、22s 总超时、静音、专用 HandlerThread 同线程约束。

### 待真机验证
- IPTV 列表缩略图能陆续出图(EGL 离屏路径绕开 ImageReader 格式协商;慢源最多 ~22s 内出)。

---

## v3.0.1-alpha.32

**IPTV 缩略图截帧全失败根因修复——stall 看门狗误杀慢源(测试 alpha)**:真机日志 `logs_live.log` 实锤截帧 **3 次尝试 0 成功**,全是 `stall 0% reload #1/2/3` → `timeout (no ready frame)`。而真机播放器对 CCTV-4 源 1 秒内就到 `READY video=avc1.640028`——同一套 `IptvDataSourceFactory`,证明机制能连、是截帧逻辑自身 bug。

根因:①**stall 看门狗阈值太激进(3s)**——mobaibox 这类慢源从请求到首帧要 ~8s(解码器 :08 才连上 surface),看门狗 3s 就判 stall 并 `clearMediaItems`+重挂,等于每次把还在正常启动的慢源**打断重来**,永远 READY 不了 → 15s 超时回退台标;②**ready 条件绑死 `player.videoSize.width`**——某些源 videoSize 报 0,即便已 READY 也会空转到超时。

### 变更
- **`IptvThumbnailCapturer` 启动宽限期**:`StartupGraceMs=6s` 内**绝不判 stall、绝不重挂**——慢源正常启动期 reload 只会打断它;宽限期后仍卡 BUFFERING 且进度不动才重挂源拉活(`StallReloadMs` 3s→4s、`MaxStallReloads` 3→2)。
- **ready 判断改用帧可用信号**:加 `ImageReader.setOnImageAvailableListener` 置 `AtomicBoolean frameReady`,ready 条件从 `videoSize.width==0` 改成 `!frameReady`,拿到"真的出了帧"的信号而非依赖 videoSize。
- **超时 15s → 22s**:给慢源足够启动时间。

### 待真机验证
- IPTV 列表缩略图能陆续出图(慢源最多 ~22s 内出,不死源能真正等到画面);死源仍超时回退台标但不阻塞整批。

---

## v3.0.1-alpha.31

**IPTV 缩略图截帧改并发(测试 alpha)**:真机观察"第一张缩略图失败/慢,后续都不出图"。排查发现消费循环是**串行 for**——每张 `getThumbnail` 挂起等上一张截完(单张最坏 15s 超时 + 3 次 stall 重挂 ≈ 20s+),死源把整批缩略图串行堵在身后,看起来像"第一张失败就全不生成"。实际每 URL 独立、失败不污染后续,只是并发没起来。

### 变更
- **`IptvThumbnailManager` 并发上限 2 → 3**:`Semaphore(MaxConcurrent)` 提到 3,允许同时拉 3 个流截帧。
- **TV `LiveScreen` + 移动端 `MobileLiveScreen` 消费循环改并发**:`onVisibleRangeChange`/`captureVisibleIptv` 的串行 for 改成 `async` 并发启动(先 `mapNotNull` 取 URL,再逐个 `await` 收结果)。死源/慢源只占一个并发槽,不再堵住整批;信号量 3 并发首次真正用满(此前串行恒为 1,信号量形同虚设)。

### 待真机验证
- IPTV 列表含死源/慢源(如 `mobaibox.com`/`223.110.x.x`):该频道缩略图可失败,其余频道应照常出图,不再等第一张截完才出下一张。

---

## v3.0.1-alpha.30

**IPTV 缩略图截帧静音 + stall 自动重挂(测试 alpha)**:真机日志定位"退出直播后仍有音频"与"缩略图仍全回退台标"两处根因,均在截帧器。

### 变更
- **截帧器静音(修退出直播后仍有音频)**:`IptvThumbnailCapturer` 为拿画面会真播一条流,此前未静音 → 每个缩略图截帧都从扬声器放声(2 并发、最长 15s)。进 IPTV 列表/退出直播后列表仍在持续截帧,用户听到的"残留音频"其实是截帧器在放声,非直播 player 未释放。现 `player.setVolume(0f)` 静音,截帧只取画面。
- **截帧器加 stall 自动重挂(修缩略图仍回退台标)**:日志显示截帧器仍每次卡满 15s `timeout (no ready frame)`——真实播放器能出画面靠的是其 stall 看门狗(卡 BUFFERING 且进度不前进但**不报错**,重试策略不触发时主动重挂源),截帧器此前无此机制只能被动干等。现等 READY 循环内加同款检测:卡 3s → `clearMediaItems + setMediaSource + prepare` 重挂,最多 3 次。

### 待真机验证
- IPTV 列表缩略图:卡 BUFFERING 的源(如 `mobaibox.com`/`223.110.x.x`)自动重挂后应出实况图,不再全回退台标。
- 播放一条 IPTV 直播后退出:扬声器应静音,无残留截帧放声。

---

## v3.0.1-alpha.29

**IPTV 播放失败 + 缩略图全回退台标(测试 alpha)**:真机日志定位两处导致 IPTV 无法播放/缩略图失败的根因。

### 变更
- **裸 IP 源明文放行(修播放黑屏)**:IPTV CDN 节点(tsfile/gitv/cntv 的 `223.110.x.x`/`61.x`/`183.x`)多是 `IP:port` 直连。明文放行此前只在 DNS 解析(`Ipv4OnlyDns.lookup`)时注册 host,而 OkHttp 对**裸 IP 字面量不查 Dns** → 永不注册 → connect 前被系统网络安全策略拦(`CLEARTEXT communication to ... not permitted`)→ 移动端 IPTV 黑屏播放失败。`IptvCleartextPlatform.isCleartextTrafficPermitted` 现对裸 IP 字面量直接放行(`isLiteralIp` 判 IPv4/IPv6)。
- **截帧器补重试策略(修缩略图回退台标)**:`IptvThumbnailCapturer` 的 `HlsMediaSource` 挂上 `LiveLoadErrorHandlingPolicy`(重试 7 次 + 指数退避),与真实播放器对齐。此前域名源(如 `mobaibox.com`)首载 403/断连时截帧器无重试 → 卡 BUFFERING 到 15s 超时 → 缩略图回退台标。

### 待真机验证
- 移动端/TV 端播 IPTV 裸 IP 源:不再黑屏,能到 READY 出画面。
- IPTV 列表缩略图:IP 源(明文放行)与域名源(重试策略)截帧都应出实况图,不再全回退台标。

---

## v3.0.1-alpha.28

**IPTV 缩略图截帧崩溃修复(测试 alpha)**:alpha.26 引入的 IPTV 频道缩略图拉流截帧在真机加载 IPTV 列表时崩溃——`IptvThumbnailCapturer.capture` 在 `Dispatchers.IO` 线程创建并访问 ExoPlayer,而 media3 要求 Player 的所有方法(含 `playbackState`/`videoSize` 读取)必须在**带 Looper 的同一线程**上调用,IO 线程无 Looper 直接抛 `IllegalStateException: Player is accessed on the wrong thread`,主线程 FATAL。

### 变更
- **`IptvThumbnailCapturer.capture` 改专用 HandlerThread**:每次截帧开一个 `HandlerThread("IptvThumbCapture")`,用 `handler.asCoroutineDispatcher()` 跑整个截帧流程,`ExoPlayer.Builder(context).setLooper(handlerThread.looper)` 显式绑定该 looper,创建/访问/`release()` 全在同一线程,`finally` 后 `quitSafely()` 收尾。既不上主线程阻塞 UI,又满足 media3 同线程约束。

### 待真机验证
- 真机移动端进 IPTV tab:频道卡片应正常显示拉流截帧缩略图,不再崩溃;滚动到新频道也截帧;已截的滚动回来直接显示(内存缓存)。日志 `BiliMT:IptvThumb` 输出截帧成功/失败。

---

## v3.0.1-alpha.27

**IPTV 同步移植到移动端(测试 alpha)**:TV 端 IPTV 功能(直播页 IPTV tab + 频道卡片 + 播放 + 设置源)此前只在 TV UI 上。核心逻辑(拉 m3u、解析、连通性校验、强制 IPv4 + 明文放行、拉流截帧)全在共享包,移动端直接复用,这次补的是移动端 UI 集成层,并把 IPTV 频道封面也做成**同步拉流截帧**(对齐 TV,而非仅用 m3u logo)。

### 变更
- **`MobileLiveScreen` 加 IPTV tab**:直播页 tab 在「推荐」后插入「IPTV」。该 tab 走 `iptvRepository.getChannels()` → `toVideoSummary()`,无分页;空列表显示 `live_iptv_empty`。频道卡片封面用 `IptvThumbnailManager` 对当前可见频道**拉流截帧**(懒加载、会话级缓存、离开 tab clear),复用 TV 的 `IptvThumbnailCapturer`(ImageReader 截帧)。
- **`MobileVideoCard` 支持封面覆盖**:加 `coverOverride` 参数(镜像 TV `VideoCard`),IPTV 分支传截帧 Bitmap 作 Coil data,非 IPTV 视频不受影响。
- **播放路由**:`MobileApp` 播放器路由从 `request.isLive` 改为 `request.isLive || request.isIptv`,IPTV 请求走共享 `LivePlayerScreen`(`isMobile=true` 已支持)。
- **设置页 IPTV 源配置**:`MobileSettingsScreen` 加「IPTV 源」区块,URL/账号/密码编辑弹窗(复用 `normalizeIptvUrl` 补全),保存时 `checkSourceReachable` 弹 Toast 提示连通性。
- 网格 key 修正:IPTV 频道 `liveRoomId` 全为 0,用 `iptvUrls.firstOrNull()` 作 key 避免重复 key 崩溃。

### 待真机验证
- 真机移动端:直播页出现 IPTV tab → 频道卡片显示截帧实时缩略图 → 点击能起播出画面(源切换/断流自动切源)→ 设置页配置 IPTV 源 → 保存后连通性 Toast。B站直播/点播回归不受影响。

---

## v3.0.1-alpha.26

**IPTV 频道缩略图——拉流截帧(测试 alpha)**:IPTV 频道列表封面 = m3u 的 `tvg-logo`,很多源没 logo → 卡片显示纯色占位,观感差。新增:进 IPTV tab 自动后台对当前可见频道**拉直播流截一帧**做缩略图,懒加载(只截当前显示的频道,不一次性截几百个),会话级内存缓存(每次进列表重新截,不永久磁盘缓存)。

### 变更
- **`IptvThumbnailCapturer`**:单个频道截帧。复用 `IptvDataSourceFactory`(强制 IPv4 + 明文放行,保证能连上源)。media3 1.10 无 `getVideoFrameAtTime`,改用 `ImageReader` 作为 ExoPlayer 视频输出 Surface,播放到 READY 出画面后 `acquireLatestImage()` 截一帧转 Bitmap(处理 rowStride 行填充)。超时 15s 回吐 null,失败频道保持占位不阻塞列表。
- **`IptvThumbnailManager`**:会话级(每次进 IPTV tab 新建,离开 clear 清缓存)。并发限 2 个 + inFlight 去重,避免快速滚动触发重复截帧。
- **`VideoCard`/`TvVideoGrid`**:加 `coverOverride`/`coverOverrides` 参数,IPTV 分支传截帧 Bitmap 显示封面;`TvVideoGrid` 加 `onVisibleRangeChange` 回调(snapshotFlow 监听可见范围)驱动懒加载。
- **`LiveScreen`**:IPTV 分支接入截帧——进 tab 自动后台截,只截当前可见频道,截完更新卡片封面。

### 待真机验证
- 真机装此版本进 IPTV tab:当前可见频道卡片应逐渐从占位变成直播画面缩略图;滚动到新频道也截帧;已截的滚动回来直接显示(内存缓存);离开 IPTV tab 再进重新截。日志 `BiliMT:IptvThumb` 输出截帧成功/失败。
- 回归:B站直播/点播列表封面不受影响(coverOverrides 仅 IPTV 分支传,非 IPTV 视频 key 不命中)。

---

## v3.0.1-alpha.25

**IPTV 黑屏修复续——302 重定向目标(IP 字面量)也放行明文(测试 alpha)**:alpha.24 真机日志确认明文放行已生效(`connectStart ott.mobaibox.com:80 family=v4`、`response`/`responseEnd code=302` 首次出现),但播放仍 0 track ENDED。日志显示 m3u8 302 重定向到 CDN 节点 `http://223.110.246.83:80/...`——重定向目标是 **IP 字面量**,不走 DNS,不触发 `Ipv4OnlyDns.lookup` 注册 → 明文检查仍拦 → 反复重试原 host 拿 302,永远到不了 CDN 节点。

### 修复
- **302 重定向目标也注册明文放行**:`IptvEventListener.responseHeadersEnd` 里,当响应是 3xx 且带 `Location` 时,解析 Location 的 host 注册进 `IptvCleartextHosts`。OkHttp 随后 follow 重定向时明文检查即通过。IP 字面量(如 `223.110.246.83`)与域名重定向目标都覆盖。

### 待真机验证
- 真机装此版本播 IPTV,日志应出现对重定向目标 `223.110.246.83:80` 的 `connectStart`(alpha.24 只有原 host 的 connectStart,重定向目标从未连上),播放器应能到 READY 出画面;B站直播/点播(https)回归不受影响。

---

## v3.0.1-alpha.24

**IPTV 黑屏根因修复——动态放行 IPTV 源明文 HTTP(测试 alpha)**:alpha.23 真机日志(DNS 解析正常但 connectStart 从不触发、无 connectFailed、0 track 直接 ENDED)定位到真根因——IPTV 流 URL 是 `http://` 明文,而 app `targetSdk=36` 且 manifest 未开 `usesCleartextTraffic`,Android 9+ 默认禁明文 → OkHttp 在 `RealConnection.connect()` 开头、`connectStart` 之前抛 `CLEARTEXT communication not permitted` → 黑屏。TVBox 能播同一源,因其 manifest 开了明文。修:自定义 OkHttp `Platform` 只对 IPTV 源 host 动态放行明文,其余仍走系统 NetworkSecurityPolicy(不影响 B站 https)。

### 修复
- **动态放行 IPTV 源明文 HTTP**:新增 `IptvCleartextHosts`(线程安全 host 集合)+ `IptvCleartextPlatform`(子类化基类 `Platform`,把全部方法委托给替换前捕获的原始 `AndroidPlatform` 实例,仅重写 `isCleartextTrafficPermitted` 对已注册 host 放行明文)。`Ipv4OnlyDns.lookup()` 里注册 host——DNS 发生在 `findConnection`(先于 `connect()` 的明文检查),注册后即通过;302 重定向到新 host 时新 host 的 DNS 也会注册,天然覆盖。`BiliTvApplication.onCreate` 用 `Platform.resetForTests(IptvCleartextPlatform(Platform.get()))` 设置单例(OkHttp 4.12 唯一公开入口)。
- **不能直接子类化 `AndroidPlatform`**:该类是 final,首版直接子类化编译失败,改委托方案。

### 待真机验证
- 真机装此版本播 IPTV,`Y:\download\bilitv\logs` 日志应出现 `connectStart ... family=v4`、`response`/`responseEnd`(alpha.23 完全没有),播放器应能到 READY 出画面(不再 0 track ENDED);B站直播/点播(https)回归不受影响。

---

## v3.0.1-alpha.23

**IPTV 黑屏网络诊断(测试 alpha)**:alpha.22 的数据源强制 IPv4 已在真机验证仍黑屏(ExoPlayer 模块列表已含 `media3.datasource.okhttp`,证明 `IptvDataSourceFactory` 已生效但 BUFFERING 依旧、0 轨道)。为定位真因,给 IPTV 的 OkHttpClient 加 `EventListener` + `Ipv4OnlyDns` 网络诊断日志,真机日志输出 DNS 解析族(过滤后 IPv4 数量)、连接实际走 v4/v6、连接失败与响应失败的具体异常、m3u8 302 重定向目标——用于判断黑屏是"没走到拉流"还是"走了但连不上"。

### 变更
- **IPTV 数据源加网络诊断日志**:`IptvDataSourceFactory` 的 OkHttpClient 挂 `IptvEventListener`,日志 tag `BiliMT:IptvNet`,记录 `dns lookup <host> -> <addrs> (filtered v6=... kept=N)`、`connectStart ... family=v4|v6`、`connectFailed`(协议+异常类名+消息)、`responseFailed`、`response`/`responseEnd`(含 302 `Location`)。若真机日志无任何 `BiliMT:IptvNet` 输出,则说明数据源没被走到,黑屏另有原因;若 `connectStart family=v6` 则 IPv4 强制未生效。
- **修复 `connectFailed` override 签名缺 `proxy` 参数**:EventListener 的 `connectFailed` 必须带 `proxy: java.net.Proxy` 参数,上一版漏参导致编译失败(仅编译修复,无行为变化)。

### 待真机验证
- 真机装此版本播放 IPTV,`Y:\download\bilitv\logs` 日志中出现 `BiliMT:IptvNet` 系列输出,据其判断:是否走到了 `IptvDataSourceFactory`、连接走的 IP 族、失败的具体异常,据此定位黑屏根因。

---

## v3.0.1-alpha.22

**IPTV 播放黑屏修复 + TV 侧栏/设置页焦点循环导航(测试 alpha)**:两个独立改动——① IPTV 频道播放黑屏,根因是源 m3u8 302 重定向到 IPv6 节点,真机(Sony BRAVIA)常处"IPv6 已启用但不可路由"网络连不上,播放器一直 BUFFERING 0 轨道到不了 READY;② TV 侧栏与设置页在焦点边界要能循环(最上按上→最底,最底按下→最上)。

### 修复
- **IPTV 播放黑屏——数据源强制 IPv4**:实测源 `cf.19961226.xyz/iptv/` 的 m3u8 会 302 重定向,重定向目标按客户端 IP 族选择——走 IPv6 回 IPv6 字面量节点,走 IPv4 回 IPv4 节点。真机拿到 IPv6 重定向连不上 → HLS 内部重试一直 BUFFERING 不报错 → 黑屏。新增 `IptvDataSourceFactory`,用只返回 A 记录(过滤 AAAA)的 `Ipv4OnlyDns` 强制客户端走 IPv4,服务端即回 IPv4 节点;`LivePlayerScreen` IPTV 分支从裸 `DefaultDataSource` 换成它。B站直播不受影响(仍走 `BiliMediaDataSourceFactory`)。
- **TV 侧栏焦点循环导航**:侧栏根 `Column` 加 `onPreviewKeyEvent`,仅在边界拦截——头像(最上)按上→跳到最底导航项(Live),最底 Live 按下→跳回头像;其余交给默认焦点遍历。`AccountNavItem`/`AppNavItem` 上报各自焦点 index。
- **TV 设置页焦点循环导航**:`SettingsScreen.moveSettingFocus` 越界时取模回绕,首项按上→末项、末项按下→首项,跳过不可聚焦项,循环跳转时滚动方向取反把远端项滚进视口。

### 待真机验证
- Live → IPTV tab → 选频道能起播出画面(之前黑屏);源切换/断流自动切源正常。
- 侧栏头像按上→Live、Live 按下→头像;设置页首项按上→末项、末项按下→首项;非边界上下移动仍正常;autoConfirm 聚焦选中行为不变。

---

## v3.0.1-alpha.21

**设置弹窗焦点恢复 + IPTV 主线程网络异常修复(测试 alpha)**:两个独立问题——① WebDAV/IPTV 编辑弹窗关闭后焦点丢失落到侧栏头像;② IPTV 的 `getChannels`/`checkSourceReachable` 在主线程协程里直接跑阻塞 `execute()`,抛 `NetworkOnMainThreadException`,导致 IPTV 频道加载不出、连通性探测永远失败(这也解释了 alpha.19/alpha.20 的探测超时改动在真机上没生效——探测根本没跑起来)。

### 修复
- **设置弹窗关闭后焦点回到对应行**:WebDAV 编辑弹窗 `onDismiss`、IPTV 编辑弹窗 `onSave`/`onDismiss` 关闭后调用 `focusSettingItem` 把焦点恢复到打开它的设置行(WebDAV 行 / IPTV 行),不再落到侧栏头像。根因是弹窗内 URL 字段随弹窗移除,Compose 焦点回退到应用外壳第一个可聚焦项(头像)。
- **IPTV 阻塞网络调用切 IO 线程**:`IptvRepository.getChannels`/`checkSourceReachable` 的阻塞 `client.newCall(...).execute()` 包进 `withContext(Dispatchers.IO)`(与 `WebDavRepository` 一致),修复主线程协程直接 `execute()` 抛 `NetworkOnMainThreadException`。

### 待真机验证
- 设置 → WebDAV 编辑弹窗保存/取消、IPTV 编辑弹窗保存/取消后,焦点回到对应设置行而非侧栏头像。
- 设置 → IPTV 源地址填 `https://cf.19961226.xyz/iptv/`(用户名/密码留空)→ 保存提示"连接成功" → Live 页 IPTV tab 列出频道(之前主线程异常永远空/永远失败)。

---

## v3.0.1-alpha.20

**IPTV 源连通性探测超时修复(测试 alpha)**:alpha.19 把探测改成独立短超时 GET 后,`https://cf.19961226.xyz/iptv/` 这类源仍误报"连接失败"。实测该源服务器响应慢且不稳定——TTFB 可达 9s+、偶发 SSL 连接失败,10s 探测超时在真机网络下会超时误判。

### 修复
- **探测超时 10s→20s**:`checkSourceReachable` 的独立探测 client 超时从 10s 提到 20s,兼顾慢源与快速回吐。
- **加诊断日志**:`IptvRepository` 加 `BiliMT:Iptv` 标签日志,记录 URL、HTTP 状态码、异常类型+消息、解析频道数,便于真机排查。

### 待真机验证
- 设置 → IPTV 源地址填 `https://cf.19961226.xyz/iptv/`(用户名/密码留空)→ 保存提示"连接成功" → Live 页 IPTV tab 列出频道。

---

## v3.0.1-alpha.19

**IPTV 源连通性校验修复(测试 alpha)**:设置里保存 IPTV 源地址时,`https://cf.19961226.xyz/iptv/` 这类源误报"连接失败"。根因是连通性探测复用了 download 的 300s read 超时 client,而该源服务器对 HEAD 请求直接挂起不响应——先 HEAD 再回退 GET 时,HEAD 要卡满 300s 才轮到 GET,保存像死掉一样,最终误报失败。

### 修复
- **连通性探测改独立短超时 GET**:`checkSourceReachable` 不再复用 download 的 300s read client,改用独立 10s 短超时 client 直接 GET(只判响应码不读 body,代价与 HEAD 相当)。对"只回 GET"的服务器一步到位,源不可达时 10s 内快速回吐,不再干等。

### 待真机验证
- 设置 → IPTV 源地址填 `https://cf.19961226.xyz/iptv/`(用户名/密码留空)→ 保存几秒内提示"连接成功" → Live 页 IPTV tab 列出频道。

---

## v3.0.1-alpha.18

**TV 设置页交互重构 + YouTube 频道面板崩溃修复(测试 alpha)**:设置页回归真正的两层架构——右侧二级菜单(关于/首页分区/YouTube 频道/日志)只由对应行**点击**开合,聚焦(仅把焦点移到该项)不再自动展开右侧面板;同时修复 YouTube 频道面板打开时自动抢焦点导致「点击展开后按方向键」崩溃。

### 修复
- **设置两层架构**:`onSettingFocused` 聚焦只记录最近项(供面板返回焦点),不再设置 `rightPanel`;About/首页分区/YouTube 频道/日志 四个二级面板统一由点击 toggle(点开/再点收起/点其它项切换)。日志面板原来只靠聚焦展开、点击走空回调,现已正常点击开合。
- **YouTube 频道面板不抢焦点**:移除面板打开时 `LaunchedEffect` 自动 `requestFocus`,与 HomeSections 等右面板一致(焦点留左侧列表,按右键进入面板);修点击展开后按方向键崩溃(焦点竞态)。

### 待真机验证
- 设置页左侧 D-pad 上下导航,右侧面板不再随聚焦弹出;点确认才开对应二级菜单,按右键进入,再点收起。
- 设置 → YouTube 频道:点行开面板 → 右键进入 → 点展开 → 方向键上下遍历键盘/频道列表不崩。

---

## v3.0.1-alpha.17

**TV 设置栏焦点导航乱序修复(测试 alpha)**:TV 端设置页 D-pad 上下移动焦点时顺序错乱——从「迷你进度条」往下按会一步跳到列表最末尾的「播放器日志叠层」,中间整片设置项全被跳过;且聚焦「日志/关于/播放器日志叠层」时滚动到错误行。根因是 `SettingsFocusableItems` 里 `SettingsItemPlayerLogOverlay` 重复出现(第 15 位 + 末尾各一次),以及加 IPTV 后 Logs/About/PlayerLogOverlay 三个 lazy 索引没同步 +1(与 Iptv 撞索引 34)。

### 修复
- **删重复焦点项**:`SettingsFocusableItems` 移除第 15 位的重复 `SettingsItemPlayerLogOverlay`,焦点顺序与渲染顺序重新对齐。
- **索引补 +1**:`settingsItemToLazyIndex` 中 Logs/About/PlayerLogOverlay 分别从 34/35/36 修正为 35/36/37,不再与 Iptv 撞索引。

### 待真机验证
- 设置页 D-pad 上下移动,焦点按列表顺序逐项走(迷你进度条 → 视觉性能 → … → IPTV → 日志 → 关于 → 播放器日志叠层),不再跳项。

---

## v3.0.1-alpha.16

**IPTV 纳入直播一期(TV 版,测试 alpha)**:直播页新增「IPTV」标签页,读取设置里配置的远程 m3u 播放列表,把 IPTV 频道当直播间播放。同名频道(多个镜像 URL)合并成一个直播间,播放器里用现成的清晰度面板当**源切换面板**(线路1/线路2/...),断流自动切下一镜像。

### 新增
- **设置 → IPTV 源地址**:URL/账号/密码三字段弹窗(镜像 WebDAV),URL 不带 `http://`/`https://` 自动补 `https://`,保存后校验连通性并 Toast 提示"连接成功/连接失败"。
- **Live 页 IPTV tab**:一次拉全量频道(按 group-title 分组),未配置源显示"请先在设置中配置 IPTV 源地址"。
- **IPTV 播放**:直链 m3u8 走直播播放器,清晰度面板切源,断流自动切下一镜像,不持久化源索引(每频道独立)。

### 待真机验证
- 设置填源地址(如 `https://cf.19961226.xyz/iptv/`)→ 保存提示连接成功 → Live 页 IPTV tab 列频道 → 点频道起播线路1 → 清晰度面板切线路 → 断流自动切下一镜像。

---

**设置区 3 项优化(测试 alpha)**:

1. **WebDAV 保存前校验连通 + 自动补 scheme**:设置 → WebDAV 弹窗保存时先校验连通性,URL 不带 `http://`/`https://` 自动补全(https 优先、http 兜底),必须 2xx 才算连通(401/403/404 不算);连通才落库并 Toast"连接成功,已保存",两个候选都不通则弹窗内提示"无法连接服务器",不落库。移动端 WebDAV 编辑弹窗同步此逻辑。
2. **TV YouTube 频道管理默认折叠**:设置 → YouTube 频道管理面板默认折叠,只显示标题/描述 + "点击展开"区头,点击才展开(焦点落「添加」按钮而非自动切到字母键盘),展开后显示"收起"可折叠。
3. **TV 更新区常驻当前版本**:设置 → 程序更新「最新版本」行默认显示当前版本号,点「检查更新」再一起刷新最新版本;不再需要先下载最新更新才看到版本信息。

### 待真机验证
- WebDAV 填不带 scheme 的地址(如 `dav.example.com`)→ 保存自动补 https 并校验,连通提示成功、不通提示失败;填 `http://` 显式 scheme 只试该一个。
- YouTube 频道管理面板默认折叠,点击展开后焦点落「添加」按钮,可输入 @handle/UC... 添加、确认键删除频道。
- 更新区「最新版本」行默认显示当前版本,点「检查更新」后刷新为最新版本。

## v3.0.1-alpha.15

**TV 长按 YouTube 视频进 UP 主页修复(测试 alpha)**:TV 端对 YouTube 视频长按确认键(OK/Enter)本应打开卡片操作菜单进入该 UP 主频道主页,但长按条件原要求 `video.ownerMid > 0L`——YouTube 视频无 B 站 mid(`ownerMid` 恒为 0),导致长按永远不触发,进不了 UP 主页(B 站视频正常)。改为 `ownerMid > 0L || (source == SourceYoutube && channelId.isNotBlank())`,YouTube 视频长按也能进频道页,B 站视频行为不变。

### 修复
- **长按判定补 YouTube 分支**:`TvVideoGrid` 长按触发条件从 `ownerMid > 0L` 扩展为同时认 YouTube 的 `channelId`,YouTube 视频长按进 `YoutubeChannelScreen`(UP 主页)。

### 待真机验证
- 主页/搜索/动态对 YouTube 视频长按确认键约 0.5s 进入 UP 主页;B 站视频长按行为不变。

## v3.0.1-alpha.14

**TV 历史合并本地 YouTube + YouTube 卡片绿框识别(测试 alpha)**:

1. **历史 tab 合并本地 YouTube 历史**:TV 动态页「历史」子 tab 与移动端对齐,把本地 `YoutubeHistoryStore`(免登录)数据与 B 站观看历史**混合,按播放时间倒序**显示。未登录时不再只显示 B 站登录提示,而是显示本地 YouTube 历史 + 登录提示;登录后 B 站历史并入。点击 YouTube 历史项自动续播。
2. **YouTube 卡片标绿框识别**:TV 动态/历史子 tab 的 YouTube 内容卡片加绿色边框(同移动端 `#00C853`),一眼区分来源。首页/搜索/频道不标,避免整行泛绿。

### 待真机验证
- 历史混合排序(YouTube 与 B 站按播放时间倒序)、YouTube 卡片续播、绿框在动态/历史的渲染需真机确认。

## v3.0.1-alpha.13

**TV 搜索栏 5 项交互优化(测试 alpha)**:

1. **顶栏源切换单按钮**:B站/YouTube 两个 pill 合并为单个占满居中的按钮,显示当前源(BILIBILI/YOUTUBE),点击循环切换。
2. **键盘区自适应**:6×6 键盘区改 weight 弹性伸缩,输入框/清空退格/搜索按钮固定在顶部/底部,搜索按钮不再被挤出可视区(修复底部搜索按钮只显示一半)。
3. **IME 中文输入**:输入框从只读 `Text` 换 `BasicTextField`,聚焦唤起系统 IME 可输入中文汉字;IME 激活时自绘键盘隐藏、焦点移开恢复;布局加 `imePadding` 避让 IME;聚焦加背景高亮反馈。
4. **返回重新搜索**:结果标题改为可聚焦点击项,聚焦显示「按确认键重新搜索」提示,点击返回键盘重新搜索(Back 键仍保留)。
5. **侧栏搜索重置**:侧栏选中「搜索」总是重置到初始搜索界面(清空上次查询/结果)。

### 待真机验证
- IME 唤起/自绘键盘隐藏与恢复、焦点流转(输入框 ↔ 建议面板 ↔ 键盘)需真机确认。

## v3.0.1-alpha.12

**TV 设置崩溃修复(测试 alpha)**:v3.0.1-alpha.10 开放 gl/hl 内容地区设置时,TV `SettingsScreen` 新增的「内容地区」循环行漏把 `SettingsItemYoutubeContentRegion` 加进 `settingFocusRequesters` 焦点表,该行 modifier 用 `Map.getValue()` 取焦点请求器时抛 `NoSuchElementException`。LazyColumn 预组合视口附近 item,往下滚到「关注管理」(youtube-channels) 时紧邻其下的内容地区行被拉进组合即崩。移动端用 `MobileEnumPickerRow` 无焦点表,不受影响。

### 修复
- **焦点表补 key**:`settingFocusRequesters` 加 `SettingsItemYoutubeContentRegion to FocusRequester()`,消除 `getValue` 崩溃。单行,不碰其它逻辑。

## v3.0.1-alpha.11

**4K60 VP9 黑屏修复(largeHeap + 降缓冲,测试 alpha)**:Sony BRAVIA 7 系(Google TV,硬解 h264/h265/av1 全支持)播 YouTube 2160p VP9(itag315,4K60 ~26Mbps)切 2160p 后黑屏卡死,1080p 正常;用户观察"其他 4K 视频能播"(能播的是 AV1/HEVC 4K,黑屏的是 VP9 4K)。真机日志定位为 50s SABR 缓冲 × 26Mbps ≈ 162MB 撑爆 app 默认堆(~170MB,manifest 无 largeHeap)→ GC 连续阻塞主线程 70~240ms → 解码/渲染吞吐崩塌 → `stall detected buffered=0%` → `player state=ENDED tracks=0 video=vp9`。itag315 选中 26 次 ENDED 18 次。详见 `docs/youtube-hd-playback.md` §6.14。

### 修复
- **加 largeHeap**:`AndroidManifest.xml` 加 `android:largeHeap="true"`,堆提至 512MB 给 4K60 VP9 缓冲留空间。单行,不碰解码器/SABR/画质。
- **降 SABR MaxBuffer 50s→15s**:`TvPlaybackLoadControl.MaxBufferMs` 50_000→15_000;15s×26Mbps≈48MB 默认堆都放得下,largeHeap 更绰绰有余。alpha.68 同步刷新 status=2 已解 60s 重启,不再需 alpha.64 的 50s 大缓冲规避 60s 断崖。

### 待真机验证
- 装 alpha.11 测 itag315 是否还黑屏(堆不爆应能持续播过 60s)。若仍黑屏说明除堆外还有 4K60 VP9 实时解码吞吐瓶颈,再上 `setMaxBufferBytes` 或选档 4K 优先 AV1/HEVC(`codecKeySupported` 对 vp9 一律放行不探,4K 选档 `maxBy height` 不区分编码,见 §6.11)。

## v3.0.1-alpha.10

**开放 gl/hl 为用户可调内容地区设置(TV+移动端,测试 alpha)**:YouTube 内容地区(gl)/语言(hl)此前不可调,现 TV+移动端设置页可调。

### 新增
- **内容地区设置**:新增 `YoutubeContentRegion`/`YoutubeContentLocale`,`InnerTubeClient` 按 gl/hl 请求,TV(`SettingsScreen`)+移动端(`MobileSettingsScreen`)设置页接入,`AppShell`/`MobileApp` 接线回调。

## v3.0.1-alpha.9

**SABR 主路径应用默认画质上限(测试 alpha)**:`youtubeDefaultQuality` 设置项(自动/4K/2K/1080P/720P/480P)从 UI→DataStore→`resolve()` 形参全程接通,但 `resolve()` 内仅 DASH 兜底分支 `pickVideo` 消费 `maxHeight`;SABR 主路径(YouTube 实际取流方式)`buildSabrPlaybackInfo` 选档固定用会话首条 itag,完全不读 `maxHeight`,致默认画质设置存了没用(TV/移动端共用 resolver 故两端都不生效)。详见 `docs/youtube-hd-playback.md` §6.11。

### 修复
- **SABR 选档按 `maxHeight` 选默认档**:`YoutubePlaybackResolver.buildSabrPlaybackInfo` 加 `youtubeDefaultQuality` 形参;选档逻辑 `preferredQualityId` 命中优先(播放中手动切清晰度行为不变),否则 `maxHeight!=null` 取 `height<=maxHeight` 最高 itag(全部超上限取最低档保证可播),Auto 取 `maxBy height`(对齐 DASH 分支 `pickVideo` 的 Auto 最大化语义);兜底会话首条 itag。`resolve()` 调用处透传。会话构建 `buildSabrSessionFromNewPipe` 不动(`videoFormats` 全量保留供清晰度菜单,同 sid 换 itag 即换清晰度,选非首条 itag 安全)。

## v3.0.1-alpha.8

**退役 classic SABR n-decrypt 兜底(测试 alpha)**:真机观察 YouTube 取流只有 Path C(NewPipe SABR)有效,classic(n-decrypt 兜底)会卡住——classic 用 resolve() 顶部铸的 poToken 与 SABR init minter 不一致致 status=3 60s 卡死,且 plasma player.js 把 n/sig 移进 WASM 致 `decipherSabrUrl` 正则结构性失效。退役 classic 分支,NewPipe 失败直接落 DASH 兜底。详见 `docs/youtube-hd-playback.md` 与 `DEVELOPMENT_PROGRESS.md` P11-21。

### 修复
- **退役 classic(Path 2)SABR n-decrypt 兜底**:`YoutubePlaybackResolver` SABR 闸门内删 classic `else if (nTransformed)` 分支及仅服务于它的局部变量(`videoFormats`/`sabrUrlDeciphered`/`nTransformed`/`vFmt`/`aFmt`)+ `DecipherN` 进度 emit;删死方法 `decipherSabrUrl`;ready 日志去掉 `source`/`nTransformed`。NewPipe 返回 null 时 `sabrSession` 保持 null → 直接落 DASH 兜底(日志 `SABR: NewPipe 无 SABR 数据 → 落 DASH 兜底(classic n-decrypt 已退役...)`)。
- `nDecryptor` 保留(经典 DASH `resolveStreamUrl` 解 legacy 直链仍用);缓存复用、Path C 不动。
- 副作用:画质菜单里偶现的 VP9/H264 字样(仅 classic 路径 raws 含 `codecs=` 才拼上)随之消失,正常播放统一纯 "1080p"。

## v3.0.1-alpha.7

**TVHTML5 试验回退(测试 alpha)**:v3.0.1-alpha.6 TVHTML5 client 真机证伪——TVHTML5 viaWebView `TypeError: Failed to fetch`(没拿到 /player 响应),且污染共享 browserSession 致 WEB 回退也 Failed → 完全无法播放。回退 `PlayerScreen` TVHTML5 传入(`preferredYoutubeClient=null`→WEB-only),恢复 alpha.4 能播。TVHTML5 代码保留待修 session 隔离。详见 `docs/youtube-hd-playback.md` §6.13。

### 修复
- **回退 TV 端 YouTube TVHTML5 client**:`PlayerScreen` 去掉 `preferredYoutubeClient=TVHTML5` 传入,恢复默认 WEB-only(无 TVHTML5 前置污染,WEB viaWebView 恢复成功取流 + SABR)。
- TVHTML5 代码(`InnerTubeClient.Client.TVHTML5` / `YoutubePlaybackResolver` clients 逻辑 / `YoutubeConstants` TVHTML5 常量 / `PlaybackModels.preferredYoutubeClient` 字段)全部保留,注释说明试验结论 A,待修 viaWebView session 隔离后再启用。

## v3.0.1-alpha.6

**TV 端 YouTube 取流 TVHTML5 client 试验(测试 alpha)**:TV 端 YouTube /player 从 WEB 改试 TVHTML5 client(对齐 YouTube 官方 TV 端),失败/被拦自动回退 WEB 走现有 SABR,最坏=现状。移动端不变。

### 试验
- **TV 端 YouTube 切 TVHTML5 client**:`InnerTubeClient.Client` 加 TVHTML5(clientName=TVHTML5/id=7/Cobalt UA);TV `PlayerScreen` YouTube 请求传 `preferredYoutubeClient=TVHTML5`;resolver clients 列表 `[TVHTML5, WEB]`(失败回退 WEB);SABR 门控放宽含 TVHTML5;TVHTML5 走 viaWebView(Chromium 原生网络栈破拦截,OkHttp 直连大概率被拦)。
- **加载日志**:TV 端播 YouTube 时 logcat tag `YtResolver` 打 `resolve clients=[TVHTML5, WEB] preferred=TVHTML5` + `TVHTML5 formats:`/`TVHTML5 diag:` 行,对照 WEB 看 TVHTML5 /player 是否给带 url adaptive / 更多清晰度。
- 移动端 `MobilePlayerScreen` 不改(默认 WEB+SABR,行为不变)。

### 风险/预期
- §6.5 实测无 token TVHTML5 失败;visitorData 与 WEB session(2.x)不配对可能被拒;TVHTML5 经典路径 adaptive url 大概率仍剥空(整个 §6.7 证明 WEB 也剥空)→ 最可能退回 SABR 无收益,但安全可回退。详见 `docs/youtube-hd-playback.md` §6.13。
- 改动文件:`YoutubeConstants.kt`、`InnerTubeClient.kt`、`YoutubePlaybackResolver.kt`、`PlaybackModels.kt`、`PlayerScreen.kt`。

## v3.0.1-alpha.5

**TV 视频退出焦点恢复修复 + BiliMT:Focus 诊断日志(测试 alpha)**:退出视频后焦点不再停在侧栏头像,优先回到原视频卡片;并加 `BiliMT:Focus` 日志,下次退出可在实时日志直接看到焦点落点与失败原因。

### 修复
- **退出视频焦点停在头像**:退出时 Android TV 把默认焦点分配给侧栏第一个可聚焦项(头像),靠 `TvVideoGrid` 恢复 effect 抢回原视频卡片。原 effect 在目标卡片首帧布局完成前就盲重试 `requestFocus`,退出卡顿(实测 ExoPlayer teardown + 首页重组 + 弹幕 draw 挤主线程,734ms Davey + 33 dropped frames)时连续失败,90 帧用完后清掉 destination → suppress 关闭 → 焦点留在头像。改为**先等目标行进入 `visibleItemsInfo` 布局就位再 `requestFocus`**,把"按帧数盲重试"改成"等布局就位再抢"。
- 兜底清理 `PlaybackFocusRestoreCleanupFrameCount` 120→240(必须 > 等 90 + 抢 90 = 180),避免兜底在恢复 effect 途中提前清 destination 致 suppress 关闭。

### 技术
- `TvVideoGrid` 恢复 effect 重构:先 `scrollRow` 到目标行,再 `while` 轮询 `listState.layoutInfo.visibleItemsInfo` 直到目标行出现(最多 `TvGridRestoreFocusWaitLayoutFrames=90` 帧),最后 `repeat(90)` 抢 `requestFocus`;成功/超时均调 `onRestoreFocusHandled`。
- 新增 `BiliMT:Focus` 日志贯穿退出恢复链:`onBack` 设置 restore/suppress、恢复 start/layout(waitedFrames/rowVisible)/success(attempt)/failed、backstop 兜底清理、`AccountNavItem.onFocused`(含 autoConfirm/suppress/openMyPage 状态)。日志 tag 与 `BiliMT:Player` 同族,实时日志 `logs_live.log` 可直接 grep `BiliMT:Focus`。
- 改动文件:`TvVideoGrid.kt`、`AppShell.kt`、`AppSidebar.kt`。不涉及布局/焦点路径,仅恢复 effect 时序与日志。

## v3.0.1-alpha.4

**TV 搜索源 pill 点击当前源循环切换(测试 alpha)**:点 BILIBILI 直接切到 YOUTUBE,不再「没反应」。

### 修复
- 搜索源切换用双 pill(BILIBILI + YOUTUBE),`selectSource` 有 `source == newSource` 守卫——默认就在 BILIBILI 上时再点 BILIBILI 直接 return,界面毫无反应,用户困惑「点 B站 切不到 YouTube」。改为**点击已选中的源 pill 就循环切到另一个源**:点 BILIBILI 恒切到 YOUTUBE,点 YOUTUBE 恒切到 BILIBILI,与点另一源选中的效果一致(从任一源点任一 pill 都落到另一源)。

### 技术
- `SearchSourceToggle` 点击时算 `targetSource`:若点击的 pill 已是当前源,取另一个源(与 `SourceBili` 比较);否则取点击的 pill。改动仅 `onClick` 一行逻辑,不涉及布局/焦点。

## v3.0.1-alpha.3

**TV 搜索初始界面接通 D-pad 焦点(测试 alpha)**:源切换按钮(B站/YouTube)+ 输入框可选中。

### 修复
- **源切换按钮够不到**:源切换按钮(B站/YouTube)在搜索界面最顶部,但 D-pad 焦点路径没连到它——初始界面焦点落在「清空」按钮上,只有左键回导航栏,没有上键到源切换按钮的路径,遥控器永远够不到,自然切不了 B站/YouTube 搜索范围。给 `SearchSourceToggle` 加 `FocusRequester`,键盘顶部「上键 → 源切换按钮」,按钮「下键 → 输入框」。
- **输入框无法选中**:输入框只是显示文本的 `Text`,没有 `focusable()`,焦点落不到它上面。给 `SearchInputText` 加 `focusable()` + 聚焦边框(聚焦时 accent 描边),上键回源切换按钮,下键回键盘。
- **键盘「清空」按钮**:加 `onMoveUp` 支持,上键回输入框。

### 技术
- 焦点路径打通为:**源切换按钮 → 输入框 → 键盘(清空/字母键)→ 搜索按钮**,全程遥控器可导航。
- `SearchKeyboardButton` 新增 `onMoveUp` 参数(与既有 `onMoveLeft` 并列),`onPreviewKeyEvent` 用 `when` 分支处理上键/左键。

## v3.0.1-alpha.2

**对齐 LibreTube:YouTube 三项设置补齐(测试 alpha)**:TV 端 YouTube 默认画质 + 默认播放倍速 + YouTube 字幕接入。

### 新增
- **TV 端「YouTube 默认画质」**:核心层 `youtubeDefaultQuality` 早已支持(移动端设置已有),但 TV 设置界面缺行、TV 播放链路恒走 Auto。设置页加「YouTube 默认画质」行(自动/2160/1440/1080/720/480 循环切换),`AppShell` 接线回调、`PlayerScreen` 透传,新开 YouTube 视频按所选画质上限起播。
- **默认播放倍速**:TV 播放器倍速此前硬编码 `1.0f` 无持久化。新建 `DefaultPlaybackSpeed` enum(0.5~2.0 六档,对齐播放器倍速菜单),设置页加「默认播放倍速」行,起播按所选倍速初始化。
- **YouTube 字幕接入(路线 A:WebVTT URL 直拉,不走 SABR 服务端)**:`PlaybackInfo` 加 `subtitleTracks` 槽位,`YoutubePlaybackResolver` 读 NewPipe `info.subtitles`(fork 实际类型 `SubtitlesStream`)映射成 WebVTT 轨(语言码用 `getLanguageTag()`);`PlayerScreen` 主源构建后用 `SubtitleExtractor` 转 MEDIA3_CUES 再 `MergingMediaSource` 合并,PlayerView 内置 SubtitleView 自动渲染字幕。字幕轨选择/语言切换 UI 后续迭代。

### 技术
- 字幕 fork 类型确认:`com.github.libre-tube:NewPipeExtractor`(`738c3d4`)的 `info.subtitles` 返回 `List<SubtitlesStream>`(非上游 `SubtitleInfo`),语言访问器为 `getLanguageTag()`(无 `getLanguageCode()`),`Stream.getUrl()` 返回 `String?` 需空安全。
- Media3 1.10:默认 `DefaultExtractorsFactory` 不含字幕 Extractor,必须显式传 `ExtractorsFactory` + `SubtitleExtractor`(对齐 LibreTube `OnlinePlayerService`)。

## v3.0.1-alpha.1

**YouTube 频道页两处修复(测试 alpha)**:首屏去重防 key 崩溃 + 频道头像补全。

### 修复
- **频道页首屏去重防崩溃**:`MobileYoutubeChannelScreen.loadFirst()` 直接 `uiState.items = page.items` 不去重,而 `loadNext()` 翻页有 `distinctBy { it.bvid }`——不一致。当频道第一页返回同一视频 ID 两次(YouTube 推荐流里同一视频/短片重复出现很常见),`LazyVerticalGrid` 的 `key = { it.bvid }` 撞 key,Compose 抛 `IllegalArgumentException: Key "..." was already used` 崩溃。给 `loadFirst()` 也加 `distinctBy { it.bvid }`,与翻页一致。
- **频道页头像补全**:频道页视频走 `parseLockupViewModel`(新格式),该 renderer **不携带 `channelAvatarUrl`**,卡片 `ownerFace` 恒空、头像永远走占位圆。`LaunchedEffect` 里 `resolveChannel` 已能解析出频道头像(`parseChannelInfo` 的 `avatarUrl`),但只用了 `.name`;改为把头像存进 `uiState.avatar`,在 `displayItems` 注入到视频 `ownerFace`(空时补本频道头像),与现有 channelId/ownerName 注入一致,一处覆盖首屏+翻页。

### 技术
- 崩溃 key 为 11 位 YouTube 视频 ID(非 B站 `BV`+10 位),日志确认崩溃发生在频道页网格。

## v3.0.0

**稳定版**:YouTube 内容集成完整落地 + 移动端交互打磨。从 v2.0.10 稳定版后的 alpha 迭代线(alpha.1→alpha.10)正式发布。

### 主要功能
- **YouTube 多语言配音修复**:中文视频不再误播英文配音,`pickAudio` 优先原声轨;播放器加音轨切换按钮(仅多音轨视频显示);设置加 YouTube 默认画质。
- **YouTube 播放历史 + 断电续播**:修复 `cid=0` 守卫致进度不落盘,TV/移动端续播恢复;新建 `YoutubeHistoryStore`,移动端历史 tab 混合 B站+YouTube 按播放时间倒序。
- **听视频模式(音频-only)**:移动端顶栏耳机按钮禁用视频轨只播音频,对 B站 DASH/PGC/YouTube SABR 均成立。
- **YouTube UP 头像完整实现**:视频卡片/播放器简介页/评论/动态关注 tab 全部真实显示头像,评论头像选最高分辨率,动态关注旧频道懒解析回填。
- **YouTube 搜索与动态加载优化**:首页与动态共享关注缓存、动态请求去重、保留旧数据后台刷新、搜索请求去重/取消。
- **动态 feed 卡片 B站动态样式 + 单列**:顶行作者块 + 缩略图独占整行 + 标题,全宽展示。
- **UP 主页缓存机制**:从空间/频道起播退出播放器回到主页不再重载,滚动位置保留。
- **后台播放自动连播修复**:列表/播放列表后台播完自动播下一个不再崩溃。
- **短信登录页两处重叠修复**:顶栏不再盖网页顶部;网页内"我已阅读并同意用户协议"不再叠登录按钮。

### 技术
- 对齐 LibreTube 参考实现:共享 feed 缓存、请求去重/取消、UP 头像解析、SABR 单流。
- 移动端 UI 参照 BV `feature/mobile` 设计移植,复用 `core/*` 全部引擎。

## v3.0.0-alpha.10

**短信登录页两处重叠修复(测试 alpha)**:移动端短信登录页顶栏不再盖住网页顶部,网页内"我已阅读并同意用户协议"不再叠在登录按钮上。

### 修复
- **顶栏不再盖网页**:`MobileSmsWebViewPanel` 顶栏从 `Box`+`align(TopCenter)` 覆盖改成 `Column` 上下排,顶栏占自己高度,不再挡住 B站 登录页顶部(logo/tab 切换)。
- **协议文字不再叠登录按钮**:诊断确认 passport-h5 短信登录页协议文字 `.explain-tips` 是 `position:absolute`,被固定定位到 y=291,叠在登录按钮(y=301-352)上重叠 ~29px。注入 CSS 把 `.explain-tips` 改 `position:static !important` 回到正常文档流,排在按钮下方。

### 技术
- **视口设置**:WebView 加 `setUseWideViewPort(true)` + `setLoadWithOverviewMode(true)` 按屏幕宽度渲染(对重叠 2 无效——根因是页面内部绝对定位,但保留无副作用)。
- **诊断升级(临时)**:`BILI_DOM_DUMP` 诊断 JS 升级——dump 关键元素(登录按钮/协议文字/获取验证码)的 `getBoundingClientRect` + `position/z-index`,并加轮询等登录按钮有非零尺寸(最多 5s)再 dump,解决 SPA(Vant)异步渲染导致 rect 全 0 的问题。

## v3.0.0-alpha.9

**YouTube UP 头像完整实现(测试 alpha)**:对齐 LibreTube,让 YouTube 频道头像在视频卡片、播放器简介页、评论、动态关注 tab 全部真实显示(此前数据层硬编码空串,UI 永远走占位圆)。

### 功能
- **视频卡片 UP 头像**:`parseVideoRenderer` 解析 InnerTube `channelThumbnail`(含 `channelThumbnailWithAvatarRenderer` 回退),`toVideoSummary` 填入 `ownerFace`,搜索/热门/频道页卡片显示真实头像。
- **播放器简介页频道头像**:`/player` 无频道头像字段,回退卡片携带的 `ownerFace`。
- **评论作者头像清晰**:评论头像从取最小缩略图改为选最高分辨率(对齐 LibreTube `maxByOrNull { it.height }`)。
- **动态关注 tab 头像**:`getSubscriptionsFeed` 对旧频道(无头像)懒解析一次 `/browse` 回填并持久化,新频道在 `resolveChannel` 时已带头像;卡片 `ownerFace` 为空时补所属频道头像。

### 技术
- **数据层**:`YoutubeVideo` 加 `channelAvatarUrl`;`parseChannelInfo` 返回类型扩展为 `ChannelInfo`(含 `avatarUrl`,从 `c4TabbedHeaderRenderer`/`channelMetadataRenderer` 取);`YoutubeChannel` 加 `avatar` 字段 + `updateAvatar`(DataStore 回写,`ignoreUnknownKeys` 保证旧数据反序列化安全)。
- **图片加载**:`buildOwnerAvatarRequest` 识别 YouTube 头像 URL(`yt3.ggpht.com`/`yt3.googleusercontent.com`/含 `ggpht`)走裸 Coil 请求——不拼 B 站 CDN `@Nw.webp` 后缀、不加 B 站请求头(否则破坏 yt3 URL、B 站 Referer 被拒);B 站头像不受影响。
- **动态关注回填**:`youtubeSubscriptionsFeed` 加 `onChannelAvatarResolved` 回调,经 `VideoRepository` 透传到移动端动态/首页、TV 动态,懒解析成功后 `updateAvatar` 回写。

### 诊断(临时)
- **短信登录页 DOM dump**:`MobileSmsWebViewPanel` 在 `onPageFinished` 注入 JS,把 passport-h5 可见 DOM 结构(标题/按钮/勾选框/输入框/正文文本)以 `BILI_DOM_DUMP` 前缀 dump 到 console,由 `onConsoleMessage` 打进日志——先拿真实布局证据再设计干净布局,拿到后可移除。

## v3.0.0-alpha.8

**YouTube 搜索与动态加载优化(测试 alpha)**:对齐 LibreTube 参考实现,消除重复网络请求、首页与动态共享关注缓存、刷新时保留旧数据。

### 优化
- **首页共享关注缓存**:首页 YouTube 区块与动态 tab 共享同一份 `YoutubeFeedCacheStore`(10min TTL),进动态 tab 后回首页秒出缓存、不再重复拉全量频道。
- **动态请求去重**:动态 tab 快速连点底栏/下拉刷新时不再并发重拉全量频道(已有拉取在进行则跳过)。
- **保留旧数据后台刷新**:动态 tab 有旧数据时刷新不再闪 Loading,由下拉指示器提示,失败保留旧数据兜底。
- **搜索请求去重/取消**:移动端搜索快速切 source/重复提交/重试时取消在途请求,不再竞态覆盖结果。

### 技术
- **共享缓存**:`MobileHomeScreen` 新增 `youtubeFeedCacheStore` 参数,`loadYoutubeTrending(forceRefresh)` 非强制刷新读缓存秒出、成功写回(对齐 LibreTube Home/Subscriptions 共享 feed 缓存)。
- **请求去重**:`MobileDynamicScreen` 新增 `feedJob` 守卫(`refreshFeed` 活跃则跳过);`MobileSearchScreen` 新增 `searchJob`,`loadFirstPage`/`loadNextPage` 前取消在途请求(对齐 LibreTube mapLatest 取消旧请求)。
- **保留旧数据**:`MobileDynamicScreen.loadFirstBody` 有旧 `Success` 时不置 Loading,由 `isRefreshing` 驱动下拉指示器,失败保留旧数据兜底。

## v3.0.0-alpha.7

**UP 主页缓存机制(测试 alpha)**:从 B 站空间 / YouTube 频道点进视频,退出播放器回到主页时不再重新加载,页面内容与滚动位置保留。

### 修复
- **UP 主页返回不重载**:此前从空间/频道起播后退出播放器,页面会重新拉取(网络重载)。根因是空间/频道页状态全在 composable 局部 `remember`,起播时显示门控把页面移出组合、局部状态销毁,返回时重组合重载。现把状态提升到 shell 层,返回时守卫命中跳过重载。

### 技术
- **状态提升**:新建 `MobileUpSpaceUiState`(B站空间)与 `MobileYoutubeChannelUiState`(YouTube 频道),在 `MobileApp.kt` shell 层 `remember`,离开组合仍存活;含 `LazyGridState` 保留滚动位置 + loaded 守卫(`profileLoadedMid`/`videoLoadedMid`/`videoLoadedOrder`/`loadedChannelId`)。
- **守卫逻辑**:`LaunchedEffect` 仅当 mid/channelId 或 order 变化时才重载;从播放器返回同 mid+order 命中守卫跳过。切不同 UP/频道或排序切换仍正常重载。

## v3.0.0-alpha.6

**动态 tab 点击刷新修复(测试 alpha)**:点击底栏「动态」tab(含重复点击)现在会同时刷新 B 站动态 + YouTube 关注,不再只有下拉刷新才能两者一起更新。

### 修复
- **动态 tab 点击刷新**:此前点击底栏「动态」只刷新 B 站动态,YouTube 关注靠 10 分钟缓存 + 后台协程(切走即取消)易丢;新增 `dynamicRefreshKey`,每次点击「动态」tab 自增,驱动 `MobileDynamicScreen` 的 `LaunchedEffect(isLoggedIn, dynamicRefreshKey)` 重新 `loadFirstBody()`,同时刷新 B 站 + YouTube。

### 技术
- **刷新键**:`MobileApp.kt` 底栏点击对「动态」tab 自增 `dynamicRefreshKey`(镜像「推荐」的 `recommendRefreshKey` 与 TV 的 `dynamicManualRefreshKey`),经 `MobileFeedScreen` 传入 `MobileDynamicScreen`。

## v3.0.0-alpha.5

**动态 feed 卡片改单列(测试 alpha)**:动态页视频卡片从两列网格改为单列,卡片占满整行,配合 B 站动态样式(顶行作者块 + 缩略图独占整行 + 标题)全宽展示。

### 功能
- **动态 feed 单列**:`MobileDynamicScreen` 的 `LazyVerticalGrid` 用 `GridCells.Fixed(1)`,卡片占满整行宽度,不再分两列。

## v3.0.0-alpha.4

**后台播放自动连播修复 + 历史 tab 混合排序 + 动态 feed 卡片样式(测试 alpha)**:修复播放列表后台播放完不自动播下一集(实际是崩溃),历史 tab 改为 B 站与 YouTube 历史混合按播放时间倒序,动态 feed 卡片改 B 站原版动态样式并显示相对时间发布日期。

### 功能
- **动态 feed 卡片改版**:卡片改 B 站动态样式——顶行作者块(头像跨两行 + UP 名 + 发布时间·播放量)→ 缩略图独占整行 → 标题;发布时间用相对时间(3分钟前/昨天/5天前)。仅动态 feed 生效,首页/搜索/空间卡片不变。
- **历史 tab 混合排序**:「动态」底栏「历史」子 tab 中 B 站观看历史与本地 YouTube 历史**混合、按播放时间倒序**(YouTube 卡片绿框),未登录仍显示本地 YouTube 历史。

### 修复
- **后台播放自动连播**:播放列表视频后台播放完不再崩溃断链——根因是 `STATE_ENDED` 时无条件 `stopService` 再重启触发 `ForegroundServiceStartNotAllowedException`(后台禁止启动前台服务);改为保持服务跨自动连播存活,仅列表播完才停止。

### 技术
- **卡片布局**:`MobileVideoCard` 加 `feedLayout` 参数(默认紧凑布局),动态页置 true 用新布局;相对时间复用现有 `video_relative_*` 字符串(3 种语言已齐)。
- **混合排序**:`MobileHistoryPage` 的 `toVideoSummary` 给 YouTube 条目填 `viewAt=lastPlayedAtMs/1000`(epoch 秒),与 B 站历史 `viewAt` 同单位,合并后 `sortedByDescending` 渲染;两列表本已按该键倒序,新加载分页不重排已显示内容。
- **自动连播**:`MobilePlayerScreen` 改安全 `startPlaybackService`(catch `IllegalStateException`)保服务存活。

## v3.0.0-alpha.3

**YouTube 播放历史 + 断电续播(测试 alpha)**:新增 YouTube 播放历史记录与断电续播。根因是 YouTube 播放请求 `cid` 恒为 0,被 `PlaybackProgressStore.saveProgress` 的 `cid <= 0L` 守卫拦截,进度从未落盘;放宽守卫后 TV/移动端播放器既有保存/读取逻辑即恢复续播。

### 功能
- **YouTube 断电续播**:播到中途退出 → 重开同一视频从上次位置续播;播完的视频重开从 0 起播(完成态不保存进度)。
- **YouTube 播放历史**:移动端「动态」底栏新增「YouTube 历史」子 tab,网格展示最近播放的 50 条,点击续播、点头像进频道。

### 技术
- **根因修复**:`PlaybackProgressStore.saveProgress` 守卫 `cid <= 0L` → `cid < 0L`(允许 cid=0);B站视频 cid 恒 >0 不受影响。
- **历史存储**:新建 `core/youtube/YoutubeHistoryStore.kt`(DataStore 列表存储,cap 50 按 `lastPlayedAtMs` 倒序),TV 与移动端播放器 Ready 时 `recordPlay`、暂停/退出时 `updatePosition`。
- **`PlaybackRequest` 加 `channelId`**:供历史列表开频道;顺带修复 TV 播放器私有 `toPlaybackRequest` 未填 `source` 的缺口(YouTube 相关视频丢失来源)。

### 听视频模式(音频-only)
- **功能**:移动端播放器顶栏右上角新增耳机按钮,开启后**只听音频**——禁用视频轨,不再下载/解码视频段,只保留音频(省流量 + 锁屏/后台只听)。开启时视频画面叠黑底 + "听视频模式"指示,弹幕隐藏;播放列表自动连播保留(下一集仍保持听视频模式)。
- **技术**:`toggleAudioOnly` 用 `player.setTrackSelectionParameters(...setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, audioOnly))` 禁用/启用视频轨,不重新解析、不重建 MediaSource。对三种源均成立:B站 DASH / PGC 合并流走标准 Media3 轨道选择;YouTube SABR 单流由 `SabrMediaPeriod` 释放被禁用的视频流 + `SabrMediaFetcher` 退化为纯音频拉取。`loadRequest` 重载后重新应用视频轨禁用(覆盖切集/切画质/自动连播)。新增 `ic_player_audio` 耳机图标。

### 多语言配音修复
- **功能**:修复「中文视频误播英文配音」——根因是 YouTube multi-audio 下同一 itag 按语言重复出现、`pickAudio` 盲取第一条可能拿到配音轨;`pickAudio` 优先 `audioTrack.audioIsDefault=true`(原声轨)、SABR 路径优先 `AudioTrackType.ORIGINAL`。播放器控制栏加音轨切换按钮(仅 YouTube 多音轨视频显示),`availableAudioTracks` 暴露全部音轨、选中即 `preferredAudioTrackId` 重解析(经典+SABR 统一);设置加 YouTube 默认画质(`YoutubeDefaultQuality` 按 `maxHeight` 上限选档)。

## v3.0.0-alpha.1

**UI 交互修复(测试 alpha)**:修复 WebDAV 弹窗按钮被系统键盘遮住、移动端 WebDAV 展开后备份/还原按钮需手动下滑、TV 搜索源切换箭头歧义三处交互问题。

### 修复
- **TV WebDAV 编辑弹窗按钮被键盘遮住**:弹窗内容加 `verticalScroll`,系统输入法弹出后 保存/取消 按钮可滚动到可见区(此前被 IME 顶出屏幕外看不到);第二按钮 关闭→取消,与移动端一致。
- **移动端 WebDAV 展开自动上移**:展开后等动画完成再 `bringIntoView()`,备份/还原按钮自动滚进可视区(此前在折叠线以下需手动下滑)。
- **TV 搜索源切换还原双 pill**:由单 pill ⇄ 循环改回 BILIBILI + YOUTUBE 两个 pill 同时显示、选中高亮,去掉左右箭头歧义。

## v2.0.10

**YouTube SABR 高清播放完整落地(P12 系列)**:从 v2.0.9 的 PO token 高清取流进一步演进——YouTube 对 guest+token 会话不再给 legacy DASH 签名直链,拿流机制改为 **SABR(Server-Assisted Bandwidth Regulation)**。本版完整实现 SABR 协议引擎、WebView harvest 破 n-decrypt、NewPipeExtractor fork 取流层,并逐层修掉 60s 断崖/重启、黑屏、无声、全视频加载不出等真机问题,最终音视频稳定播放。

### 功能
- **SABR 取流**:YouTube 新拿流机制,替代 legacy DASH 直链;`server_abr_streaming_url` + `ustreamerConfig` 双闸驱动。
- **多清晰度选择**:poToken 会话级不绑 itag,`sabr://` 带 itag + videoId 缓存复用免重 harvest。
- **主动会话轮换**:服务端每会话 ~60s 服务量上限,到点主动开新会话锚定播放头无缝续播,破 60s 断崖。
- **移动端**:WebDAV 备份区默认折叠、清理缓存功能、YouTube 加载步骤 UI 提示。
- **debug 云编译发布到固定 release 'debug'**:固定 URL 覆盖更新,手机免登录下载最新 debug 包。

### 技术
- **SABR 协议引擎**:`UmpReader`(YouTube 自定义 varint + part 流)+ `CompositeBuffer` + `ProtoWire` + `SabrProto`(VideoPlaybackAbrRequest 全链编码,字段号严格对齐 googlevideo/protos)。
- **WebView harvest 破 n-decrypt**:plasma WASM 把 n/sig 移进 WASM,正则方案结构性失效;用 WebView 嵌入采集器 harvest 浏览器已 transform 的 sabrUrl + body,彻底打破 n-decrypt 阻塞。
- **path C:NewPipeExtractor fork 取流层**:引入 LibreTube 的 NewPipeExtractor fork(`738c3d4`)作为 SABR 取流唯一数据源,退役 harvest;取流完全对齐 LibreTube,根除跨 minter/会话绑定。
- **SABR MediaSource 单流**:完整移植 LibreTube 自定义 SABR MediaSource 单流替换 DASH 双流,根治 60s 断崖。
- **60s 重启根因修复**:跨 minter status=3(init=harvested 10B、refresh=128B 不同 minter)→ path A 统一 128B;status=2 同步刷新对齐 LibreTube;取消 stall 看门狗。
- **黑屏/无声修复**:音频 codec 从 NewPipe `stream.codec` 读取(容器 MIME 非解码器 MIME),visionOS client info 对齐 LibreTube。

### 说明
- SABR 运行时正确性依赖真机验证;若某视频仍异常,看 logcat `YtSabr` 的 `fetch rn=`/`MEDIA_HEADER`/`STREAM_PROTECTION_STATUS` 行定位。
- 真机日志目录固定 `Y:\download\bilitv\logs\logs_live.log`。

## v2.0.9

**YouTube 全链路 + 高清播放(P11 系列)**:从数据层到播放器完整接入 YouTube,支持关注流/搜索/UP 主页/播放列表/评论/多档清晰度切换,并实现 PO token(jnn) 高清取流。另含 WebDAV 备份、移动端日志、空降段修复等。

### 功能
- **YouTube 关注流**:动态页 B站动态 + YouTube 关注合并为一条流(TV+移动),免登录,空频道回退热门。
- **YouTube 搜索/UP 主页**:InnerTube 数据层,UP 主页关注/加入播放列表/动态播放列表 tab。
- **YouTube 播放器**:简介/评论 tab、多播放列表、◀▶/去弹幕/相关视频=列表后续、后台播放自动连播。
- **YouTube 高清播放**:多档清晰度(1080P/2K/4K)实时切换,adaptive 高清首选,`s`/`n` 签名解密,DASH 播放,硬件能力过滤。
- **PO token(jnn)**:bgutils-js 打包进隐藏 WebView 完整铸取流程,注入 /player 取高清;任一步失败降级 360p 不阻塞。
- **WebDAV 备份/还原**:YouTube 关注频道 + 日志一起备份上传。
- **移动端日志**:设置页日志查看/导出。
- **空降段修复**:广告空降段拉取加重试+缓存,首次进入即生效。

### 技术
- **WEB /player 走 WebView 原生网络栈(Chromium)**:对齐 FreeTubeAndroid 主 WebView,带真实浏览器头/cookie/TLS 指纹,破 "The page needs to be reloaded" 拦截;ANDROID 客户端保持 OkHttp 直连作回退。
- **真实 visitorData**:从 sw.js_data 拉真实 visitorData + 当前 client version,共享同一 InnerTubeClient 实例 + Mutex 双检锁,保证铸 token 与 /player 用同一 visitorData。
- **PO token 放请求顶层** `serviceIntegrityDimensions`(对齐 youtubei.js),非 context 内。
- **contentPlaybackContext** 注入 `signatureTimestamp`(从 base.js 正则提取+缓存)。

### 说明
- YouTube 高清运行时正确性依赖真机验证;若某视频仍 360p,看 logcat `YtResolver` 的 `WEB/ANDROID formats: adaptive=N progressive=M` 定位。

## v2.0.9-alpha.3

**YouTube 高清 PO token(jnn)实现**:无 PO token 时 YouTube 剥掉 adaptive 高清 url(只剩 360p),PO token 是高清唯一前置。本版打包 bgutils-js(MIT)进 WebView 实现完整 PO token 流程。

### 技术
- **bgutils-js 打包**:`assets/youtube/bgutils.js`(esbuild 打包 v4.0.3,暴露 `__runSnapshot`/`__mint`)。
- **`YoutubeBotGuard` 完整流程**:`POST /api/jnn/v1/Create`(requestKey=`O43z0dpjhgX20SCx4KAo`)→ descramble → interpreter JS 加载进隐藏 WebView → snapshot → `Waa/GenerateIT` → mint → 视频 ID 绑定 PO token。
- **注入**:resolver 生成 token 后注入 `/player` 的 `serviceIntegrityDimensions.poToken`。
- **降级**:任一步失败返回 null,走无 token 直连(360p),不阻塞主路径。

### 说明
- **脆弱点需真机**:snapshot 的 contentBinding `c` 值当前为占位(`b=PLACEHOLDER&hh=PLACEHOLDER`),需对照真实 player 响应钉死;interpreter JS/WASM 校验、GenerateIT 响应结构待真机验证。真机看 logcat `YtBotGuard` 行(`challenge ok` / `PO token minted` / `PO token JS error` / `PO token poll timeout`)定位。
- 云编译仅验编译绿,PO token 运行时正确性必须真机迭代。

## v2.0.9-alpha.2

修复 alpha.1 的 **YouTube 仍只有 360p** 问题(高清 Tier 1 补丁)。

### 技术
- **合并 WEB + ANDROID 客户端取高清**:无 PO token 时 WEB guest 剥离 adaptive 高清 url(只剩 progressive 360p);合并 ANDROID 客户端(NewPipe 同款,guest 取流更宽容,常直接返回带 url 的高清 adaptive)候选,统一选最高 adaptive,progressive 仅兜底。
- **pickVideo 最大化分辨率**:旧逻辑按 codec 优先级(Auto 先选 avc)取第一个非空组,会「avc@360p 压过 vp9@1080p」;改成分辨率优先,codec 偏好仅作同分辨率打破平局。
- 新增 `YtResolver` 日志:每客户端打印 `WEB/ANDROID formats: adaptive=N progressive=M`,便于真机定位取流情况。

### 说明
- 高清(DASH + `s`/`n` 解密)仍依赖真机验证;若仍拿不到高清,看 logcat `YtResolver` 行的 adaptive/progressive 数定位。

## v2.0.9-alpha.1

**YouTube 高清播放(Tier 1)**:把 YouTube 实际播放从最高 720p 提升到 1080P,视设备与取流可得性常到 2K/4K。方案详见 `docs/youtube-hd-playback.md`(P11-14)。

### 功能
- **YouTube 多档清晰度**:清晰度面板从「只有一项」变为列出全部可播档(1080P/2K/4K),可实时切换。
- **adaptive 高清设为首选**:优先取分离的视频+音频高清流,progressive 合并流(≤720p)仅作兜底。

### 技术
- **`s` 签名解密**:`signatureCipher` 形式返回的高清流,复用隐藏 WebView JS 引擎解密 `s`(与 `n` 解密同款机制,最佳努力)。
- **DASH 播放**:解析 `initRange`/`indexRange` 填充 `segmentBase`,YouTube adaptive 流走合成 MPD 的 `DashMediaSource` 分支(此前恒走 ProgressiveMediaSource,对 fMP4 分片会解析失败)。
- **硬件能力过滤**:复用 `CodecCapability` 过滤设备解不了的 4K VP9/AV1 轨道,无硬解时自动回退,避免黑屏/卡顿。
- **MPD 修复**:净化 YouTube mimeType(去掉 `; codecs=...` 尾缀),避免写进 `<AdaptationSet>` 破坏 MPD 解析;`combined` 判定改用原始 mime 串。

### 说明
- `s` 解密与 DASH 出帧**依赖真机**(base.js 结构常变),云编译仅验证编译绿,运行时需真机手测迭代。
- versionCode 由 CI 从 tag 推导:vc=2,009,101。

## v2.0.8

v2.0.7 后主打 **YouTube 内容集成**:搜索/热门/动态关注/播放全链路接入 YouTube,移动端设置加账号与关注管理,动态页统一 B 站动态 + YouTube 关注为一条流,并优化关注流加载性能。合并 mort_debug → main 打稳定 tag。

### YouTube 内容集成(移动端 + TV 双端)
- **搜索/热门来源切换**:搜索与首页热门可看 YouTube 内容(独立实现 InnerTube 私有 API,guest 认证免登录,复用 FreeTube/youtubei.js 协议形状)。
- **YouTube 播放(P11)**:搜索/热门/动态里的 YouTube 视频可播放。`POST /player`(WEB→ANDROID 回退)解析 `adaptiveFormats`/`formats`,无 PO token 时优先 progressive 合并流(itag 18/22 真实 mp4),adaptive 高清双轨作兜底;含 `n` 参数解密(隐藏 WebView JS 引擎)+ PO token 结构 best-effort。默认 360p。
- **频道管理**:设置页可添加/移除关注频道(`resolveChannel` 解析 UC ID / @handle / 名称 / 完整 URL),TV + 移动双端面板。
- **UP 主页进频道可关注**:点 YouTube 视频卡片 UP 头像进频道主页,频道名 + 关注按钮 + 视频网格(continuation 分页)。
- **多播放列表**:本地多命名播放列表(预置「默认」),长按 YouTube 卡片/播放器简介 tab 加入;动态「播放列表」tab 两层浏览、长按拖动排序、编辑删除;从播放列表起播后播放器出现 ◀▶ 连播、相关视频即列表后续。
- **播放器去弹幕**:YouTube 无弹幕,播放器不再显示发弹幕按钮(仅 B 站保留)。

### 账号与关注管理(移动端)
- 设置顶部账号信息卡(B站头像/昵称/UID/VIP 角标,未登录显示登录入口);点卡弹「B站关注 / YouTube关注 / 退出登录」,列表逐条取消关注。

### 动态页统一关注流
- 动态页把 **B站动态 + YouTube 关注合并为一条流**(TV + 移动),5s 兜底;移除独立 tab。
- 首页 YouTube「最热」分区换为关注流 + 超时提示。
- 关注流逐频道**并行化**(限并发防 InnerTube 风控)+ 动态超时 + 持久化缓存(增删频道自动失效)+ 移动端绿框。

### 关注流加载性能(本版收尾)
- **RSS 优先加载关注流**:每频道走轻量 GET `/feeds/videos.xml`(不计 InnerTube 配额、无 429、无 lockupViewModel 渲染器变更风险),失败/空回退 InnerTube `/browse`;并发放宽到 8。RSS 缺 duration/live,由回退补全。

### versionCode 说明
本版 vc=2,008,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `v2.0.8-alpha.*`(2,008,101~2,008,117)高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.8** 升级(沿用历版同策略,不改 `labelOrder`)。

### 安装包
- `BiliMT-v2.0.8-arm64-v8a.apk`
- `BiliMT-v2.0.8-armeabi-v7a.apk`

## v2.0.8-alpha.13

移动端设置页升级：**账号信息头 + B站/YouTube 关注管理**。

### 功能
- **账号信息卡**:设置顶部显示当前 B站账号头像/昵称/UID(登录态),VIP 角标;未登录显示登录入口。
- **关注管理**:登录后点账号卡弹底部选择「B站关注 / YouTube关注 / 退出登录」;进入对应列表可逐条「取消关注」。
  - **B站关注**:我的关注用户列表,分页加载,头像+昵称+签名,点「取消关注」即时移除。
  - **YouTube关注**:复用频道管理面板(取关/添加,免登录)。

### 技术
- 新增 B 站关注列表接口 `x/relation/followings` + `VideoRepository.getFollowingUsers`。
- 新增 `MobileFollowManageScreen`,B站列表逐条 `setFollowStatus(false)` 取消关注并即时移除。
- SettingsActivity 内接关注管理子屏(免新增 Activity / 改 manifest)。

## v2.0.8-alpha.12

移动端 YouTube **多播放列表** 与 **播放器列表连播增强**。

### 功能
- **多播放列表**:播放列表支持多个命名列表,预置「默认」。长按 YouTube 视频卡片弹出菜单,点「加入播放列表」选已有列表或新建列表;播放器"简介"tab 的加入按钮同样走选列表弹窗。
- **播放列表两层浏览**:动态"播放列表"tab 先选列表,点进某列表后单列展示;长按视频可拖动排序,编辑模式删除。
- **播放器 ◀▶ 连播**:从播放列表起播后,控制栏出现「上一个/下一个」按钮切播列表内视频;相关视频即列表后续视频。
- **YouTube 去弹幕**:YouTube 无弹幕,播放器不再显示发送弹幕按钮(仅 B 站保留)。

### 技术
- `YoutubePlaylistStore` 重写为多命名列表(`youtube_playlists`),旧单列表自动迁移进「默认」。
- 长按拖动排序用 `detectDragGesturesAfterLongPress`,结束后 `replaceVideos` 持久化。
- 播放器 `playQueue` 驱动 ◀▶ 与相关视频(就地切 `activeRequest`,保留列表上下文)。

## v2.0.8-alpha.11

移动端 YouTube 三件套：**UP 主页进频道可关注**、**视频可加入播放列表**、**动态新增播放列表 tab**。

### 功能
- **YouTube UP 主页**:点 YouTube 视频卡片 UP 头像进频道主页,显示频道名 + 关注按钮 + 视频网格(continuation 分页)。关注写入本地频道列表(免登录),动态"YouTube 关注"tab 即时生效。
- **加入播放列表**:YouTube 视频卡片长按 / 播放器"简介"tab 里的"加入播放列表"按钮,可加/移除到本地播放列表(免登录,DataStore 持久化)。
- **动态播放列表 tab**:动态底栏新增"播放列表",展示已存视频;"编辑"模式或长按可删减;从播放列表起播后播完自动连播下一项。

### 技术
- `VideoSummary` 加 `channelId`(YouTube 卡片进频道);新建 `YoutubePlaylistStore` 本地播放列表。
- 播放列表连播复用播放器完成连播机制(`playQueue` 队列)。

## v2.0.8-alpha.9

修 YouTube 播放「接口未返回可用音视频轨」误报：合并 progressive 流(itag 18/22,音视频一体)`audioTracks` 为空属正常,播放器空轨检查对 progressive 视频轨放行(B 站 DASH 仍严格要求音频轨)。

## v2.0.8-alpha.7

修 YouTube 播放音频接口报错：adaptive 流(fMP4 分片)不能喂 `ProgressiveMediaSource`(按普通 mp4 解会解析失败)。改为优先用 `formats`(progressive)合并流(itag 18/22,真实 mp4),adaptive 双轨仅作最后兜底。

## v2.0.8-alpha.6

YouTube 内容集成(P11)收尾——**YouTube 播放**。搜索/热门/动态里的 YouTube 视频现在可播放(默认 360p)。

### 功能
- **YouTube 播放(P11-09)**:从搜索/热门/动态进 YouTube 视频可播放。无 PO token 时走 ANDROID 客户端 `formats`(progressive,itag 18 360p)直链;设备网络好、adaptive 直链齐备时走高清双轨。
- 复用手动配置频道 + 反爬规避(`en/US` locale)。

### 技术实现
- `POST /player`(WEB→ANDROID 回退)解析 `adaptiveFormats`/`formats`,按 codec 偏好挑流。
- 隐藏 WebView JS 引擎(`YoutubeJsExecutor`)+ `n` 参数解密(`YoutubeNDecryptor`)+ PO token 结构(`YoutubeBotGuard`,best-effort)。
- TV/移动播放器走 progressive `MergingMediaSource`(镜像 PGC),门控 B 站专属副作用(heartbeat/元数据/弹幕)。

### 已知限制
- **高清(720p+)需 PO token**:YouTube 未带 PO token 时剥离 adaptive 高清 URL,仅保留 360p progressive。PO token(jnn WASM)在隐藏 WebView 里通过完整性校验难度大,暂未接通,后续迭代。
- `n` 解密为正则法,base.js 结构常变,可能需真机迭代。

## v2.0.7

v2.0.6 后移动端播放器非全屏三态布局重做 + 全屏/暂停控制栏修复 + 直播间播放地址兜底 + TV 焦点/选中态打磨。合并 mort_debug → main 打稳定 tag。

### 移动端播放器非全屏布局重做
- **三态统一**:非全屏播放/暂停都顶栏贴顶 + 视频底部对齐屏幕中线 + 底栏从中线开始 + 简介/评论 Tab 占下半。顶栏 `onSizeChanged` 测高,上黑 Spacer 按中线扣顶栏高自适应(`H/2 - V - 顶栏高`),顶栏随 `controlsVisible` 显隐时视频底部始终落中线。
- **视频上移**:播放态上黑从 `(H-V)/2`(整体居中)改为 `H/2 - V`(视频底部在中线),底栏+简介/评论 Tab 占下半。
- **播放态复用简介/评论 Tab**:播放态原仅"简介小条"(无评论/相关视频)升级为与暂停态同款简介/评论 Tab 分栏(抽 `ColumnScope.MobilePlayerIntroCommentTabs` 两态复用),播放时也能看评论、相关视频、点赞投币收藏分享。
- **非全屏视频贴底/居中**:消除视频与底栏间黑边,底栏紧跟视频下,简介填底;几轮迭代(贴底→垂直居中→底栏紧跟+简介填底)。

### 全屏/暂停控制栏修复
- **全屏控制栏丢失**:535582c 把全屏 `videoModifier` 从 `weight(1f)` 改 `fillMaxSize` 挤掉底栏,改回 `weight(1f)` 让位(控制栏可见时视频占顶栏/底栏间剩余,隐藏时视频占满沉浸)。
- **进全屏 controlsVisible 不重置**:`LaunchedEffect(fullscreen)` 进/出全屏都重置 `controlsVisible=true`(原仅退出全屏重置,非全屏手动隐栏后进全屏栏不回)。
- **暂停简介/评论分栏消失**:535582c 内层 `Column` 无条件 `fillMaxSize` 把 `BoxWithConstraints` 撑满屏高挤出外层分栏,暂停态改 `fillMaxWidth`(wrap 内容高)留剩余给外层 Tab。

### 直播
- **部分直播间无播放地址**:加日志/自动降级/`durl` 兜底/分区接口补 buvid,减少"直播间打不开"。

### TV 焦点/选中态
- 侧栏/顶部 tab 焦点态与选中态明确区分;视频退出后焦点不再跳到侧栏头像;切 tab/侧栏后列表回顶部不再停旧位置;长视频退出后焦点不再停头像(恢复 effect 加大重试上限);重点击当前 tab/侧栏刷新回顶部。

### versionCode 说明
本版 vc=2,007,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `v2.0.7-alpha.1~18`(2,007,101~2,007,118)高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.7** 升级(沿用历版同策略,不改 `labelOrder`)。

### 安装包
- `BiliMT-v2.0.7-arm64-v8a.apk`
- `BiliMT-v2.0.7-armeabi-v7a.apk`

## v2.0.6

v2.0.5 后继续打磨移动端与 TV 端体验:正直播 UP 头像点进直播间、移动端播放器缓冲/全屏/返回体验优化、首页分区配置与 TV 同步、设置面板折叠。合并 mort_debug → main 打稳定 tag。

### 正直播 UP 头像(TV + 移动)
- 直播推荐流中"正直播"的 UP 头像加直播标记;TV 端与移动端主页头像点击可直接切进对应直播间。

### TV 导航选中态指示条
- 顶部 tab / 侧栏导航选中态加强调色指示条,焦点位置更清晰。

### 移动端播放器体验
- **缓冲期加载图标 + 控制栏**:全屏拖拽快进后缓冲(`STATE_BUFFERING`)期间显示加载图标并强制显示控制栏,不再黑屏"什么都控制不了";播放恢复后照常 4s 自动隐藏。
- **全屏跟随设备方向**:全屏 `requestedOrientation` 由强制横/竖屏改为 `SCREEN_ORIENTATION_SENSOR`,调转手机自动切横/竖屏(`configChanges` 已声明,旋转不重建 Activity、不丢播放);清理据此失效的 VideoSize 死代码。
- **放大返回图标**:顶栏返回由极小的 `‹` 文字按钮换为 IconButton + 白色 chevron(48dp 触控区),易点中。

### 移动端首页分区配置(与 TV 同步)
- 移动端首页分区 tab 顺序 + 显隐改读共享 `AppSettings.homeSectionsOrder`/`enabledHomeSections`(原硬编码 `DefaultOrder`),与 TV 用同一份 DataStore 配置,两端双向同步。
- 移动端设置新增「首页分区」面板(Switch 显隐 + ▲/▼ 排序),镜像 TV 的 `SettingsHomeSectionsColumn`;默认折叠,点标题才展开 33 行列表,不占满设置页。

### 修复
- 修首进 UP 主页 452 错误。
- 移除移动端直播/推荐页冗余底部标题。

### versionCode 说明
本版 vc=2,006,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `v2.0.6-alpha.1~9`(2,006,101~2,006,109)高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.6** 升级(沿用历版同策略,不改 `labelOrder`)。

### 安装包
- `BiliMT-v2.0.6-arm64-v8a.apk`
- `BiliMT-v2.0.6-armeabi-v7a.apk`

## v2.0.5

v2.0.3 后主打**看直播**(TV + 移动),并补齐直播分区浏览。合并 mort_debug → main 打稳定 tag。

### 看直播(TV + 移动)
- 新增直播入口:TV 侧栏 + 移动端底栏均新增"直播",拉 B 站直播推荐流(`xlive/web-interface/v1/index/getList`,WBI 签名),合并 `recommend_room_list` + `room_list` 模块按 roomid 去重。
- 独立直播播放器(区别于点播 PlayerScreen):HLS/FLV 取流(`xlive/web-room/v2/index/getRoomPlayInfo`),清晰度切换(原画/蓝光/超清/高清/流畅),跨房间持久化默认画质。
- 过 -352 风控:直播接口补 WBI 签名 + buvid cookie + live Referer + web_location;播放地址去 WBI 签名。

### 直播播放器 UI 对齐视频界面
- 玻璃质感渐变顶栏(主播名/人气 meta + 清晰度入口 + 时钟)、Canvas 双竖杠暂停指示器、玻璃清晰度面板(选中对勾 + TV 焦点驱动)。
- 统一 D-pad 按键路由(中心/方向/媒体键)+ 层级关闭(面板→控件→退出)+ `BiliMotion` 自动隐藏常量与守卫。
- 移动端直播播放器底栏:直播中红点指示 + 画质下拉 + 预留弹幕按钮 + 全屏(强制横屏 + 沉浸式)。
- 直播卡片:红色"直播"pill 角标 + 红点在线人数 + 分区名。

### 直播分区浏览(移动 + TV)
- 移动端:顶部可滚动 tab 行("推荐" + 一级父分区) + HorizontalPager 左右切换,每个 tab 独立网格、下拉刷新、底部翻页。
- TV: capsule tab 行("推荐" + 一级父分区) + 单网格,D-pad 焦点在 tab↔网格间互通。
- 分区 tab 用**一级父分区**(网游/手游/单机/虚拟主播/娱乐/电台/赛事/聊天室/生活/知识/帮我玩/互动玩法/购物),而非 438 个叶子子分区(游戏类 388 个会霸屏、非游戏类要到第 389 个 tab 才出现)。
- 分区树 `getWebAreaList`(解析 `data.data` 双层嵌套);分区房间 `getRoomList`,支持父分区模式(`parent_area_id`+`area_id=0` 拉该大类所有房间)。

### 修复
- 移动端直播页全屏空白:`getAreaList()` 解析 `getWebAreaList` 的 `data.data` 形状(原按顶层 `data` 取数组致空 → 移动端整屏"暂无直播"遮罩)。
- 移动端直播推荐 tab 初始为空:分区树加载完成后主动加载当前 tab 内容。
- 分区房间列表改用旧版公开接口 `/room/v1/Area/getRoomList` 过 -352。
- 直播长时间播放报错且重试无效:为 HLS/FLV 添加 `LiveLoadErrorHandlingPolicy`,网络/HTTP 错误指数退避重试 + stall 检测自动重载。

### 安装包
- `BiliMT-v2.0.5-arm64-v8a.apk`
- `BiliMT-v2.0.5-armeabi-v7a.apk`

## v2.0.5-alpha.8

v2.0.5-alpha.7 后直播分区 tab 改用**一级父分区**(TV + 移动同步)。原移动端把 438 个叶子子分区全铺成 tab,游戏类(网游 111+手游 188+单机 89=388)排最前,非游戏类(娱乐/电台/生活/知识…)要到第 389 个 tab 才出现,看起来全是游戏;TV 之前只有推荐、无分区 tab。

### 修改
- 移动端 `MobileLiveScreen`:tab 从叶子子分区改为"推荐"+一级父分区(网游/手游/单机/虚拟主播/娱乐/电台/赛事/聊天室/生活/知识/帮我玩/互动玩法/购物),非游戏类立即可见。
- TV `LiveScreen`:从单推荐流改为镜像 `RecommendScreen` 的 capsule tab 行 + 单网格结构,新增"推荐"+一级父分区 tab,D-pad 焦点在 tab↔网格间互通;新增 `liveTabFocusRequester` 接线。
- `LiveRepository.getLiveListByArea`:支持父分区模式(`parent_area_id`+`area_id=0` 拉该大类所有房间,已实测可行),短路条件改为两者都 0 才空。

### 安装包
- `BiliMT-v2.0.5-alpha.8-arm64-v8a.apk`
- `BiliMT-v2.0.5-alpha.8-armeabi-v7a.apk`

## v2.0.5-alpha.7

v2.0.5-alpha.6 后修复移动端直播页"什么都没有"的问题:`getAreaList()` 解析 `getWebAreaList` 响应时按顶层 `data` 取数组,但实测返回 `{"code":0,"data":{"data":[...]}}`(父分区数组在 `data.data`),导致解析为空 → 分区树为空 → 移动端 `MobileLiveScreen` 顶层 `when(areaListState)` 走 Empty 全屏遮罩,tab/pager/推荐全不渲染;TV 不调该接口故不受影响。双兼容 `data:[...]` 与 `data.data` 防上游漂移。

### 修复
- 移动端直播页全屏空白:`getAreaList()` 改读 `data.data`(兼容 `data` 直接为数组),分区树正常返回 → "推荐"+分区 tab 与房间列表恢复显示。

### 安装包
- `BiliMT-v2.0.5-alpha.7-arm64-v8a.apk`
- `BiliMT-v2.0.5-alpha.7-armeabi-v7a.apk`

## v2.0.5-alpha.5

v2.0.5-alpha.4 后修复移动端直播页默认列表为空的问题:HorizontalPager 初始化后 `targetPage` 未变化,导致"推荐"tab 未触发加载;现于 tabs 可用后立即主动加载当前页一次。

### 修复
- 移动端直播推荐 tab 初始为空:分区树加载完成后立即加载当前 tab 内容,确保"推荐"页正常显示房间列表。

### 安装包
- `BiliMT-v2.0.5-alpha.5-arm64-v8a.apk`
- `BiliMT-v2.0.5-alpha.5-armeabi-v7a.apk`

## v2.0.5-alpha.4

v2.0.5-alpha.3 后移动端直播页加分区 tab:顶部可滚动 tab 行("推荐" + B 站直播分区) + HorizontalPager 左右切换,每个 tab 独立网格、下拉刷新与底部翻页;复用已有 `LiveRepository.getAreaList()` 与 `getLiveListByArea()` 接口。

### 新增
- 移动端直播分区浏览:tab 行展示所有二级分区,推荐 tab 保留原有推荐流,分区 tab 按 `parent_area_id`/`area_id` 分页拉房间列表。

### 安装包
- `BiliMT-v2.0.5-alpha.4-arm64-v8a.apk`
- `BiliMT-v2.0.5-alpha.4-armeabi-v7a.apk`

## v2.0.5-alpha.3

v2.0.5-alpha.2 后继续强化直播能力并修复长时间播放报错问题。

### 新增
- 直播分区接口:后端新增 `LiveAreaList`/`LiveAreaRoomList` 端点、`LiveArea`/`LiveAreaGroup` 模型,`LiveRepository` 支持 `getAreaList()` 与 `getLiveListByArea()`。

### 修复
- 直播长时间播放报错且重试无效:为 HLS/FLV 添加 `LiveLoadErrorHandlingPolicy`,对网络/HTTP 错误指数退避重试;增加 stall 检测与自动重载;错误日志补充 `errorCode`/`errorCodeName` 便于诊断。

### 安装包
- `BiliMT-v2.0.5-alpha.3-arm64-v8a.apk`
- `BiliMT-v2.0.5-alpha.3-armeabi-v7a.apk`

## v2.0.4

v2.0.3 后主打**看直播**:TV 与移动端新增直播入口与独立直播播放器,过 -352 风控(WBI 签名 + buvid cookie + live Referer);直播播放器 UI 对齐视频界面(玻璃质感顶栏/Canvas 暂停指示器/统一 D-pad 按键路由);移动端直播列表补齐(标题条/骨架/错误重试/翻页失败提示)、直播卡片红 pill 角标 + 红点在线人数 + 分区名、移动端直播播放器底栏(画质下拉/预留弹幕/全屏)、直播画质跨房间持久化;TV 修动态页 tab→Down 焦点失效、自动刷新跳首项、切 tab 抢首项焦点。合并 mort_debug → main 打稳定 tag。

### 看直播(TV + 移动端)
- 新增直播 tab:TV 侧栏 + 移动端底栏均新增"直播"入口,拉 B 站直播推荐流(`xlive/web-interface/v1/index/getList`,WBI 签名),合并 `recommend_room_list` + `room_list` 模块按 roomid 去重。
- 直播播放器(独立于点播 PlayerScreen):HLS/FLV 取流(`xlive/web-room/v2/index/getRoomPlayInfo`),清晰度切换(原画/蓝光/超清/高清/流畅)。
- 过 -352 风控:直播接口补 buvid cookie + live Referer + web_location + WBI 签名;播放地址去 WBI 签名。

### 直播播放器 UI 对齐视频界面
- 玻璃质感渐变顶栏(主播名/人气 meta + 清晰度入口 + 时钟)、Canvas 双竖杠暂停指示器、玻璃清晰度面板(选中对勾 + TV 焦点驱动)。
- 统一 D-pad 按键路由(中心/方向/媒体键)+ 层级关闭(面板→控件→退出)+ `BiliMotion` 自动隐藏常量与守卫(暂停/面板/下拉时不隐藏)。
- 移除开发期诊断叠层;PlayerView 补 `keepScreenOn` + `RESIZE_MODE_FIT`。

### 移动端直播界面
- 直播播放器底栏控制条(移动专用,`isMobile` 门控):直播中红点指示 + 画质下拉 + 预留弹幕按钮(暂未开放,Toast 占位)+ 全屏(强制横屏 + 沉浸式)。
- 直播列表补齐:顶部"直播"标题条、骨架屏加载态、带重试按钮的错误态、翻页失败可点重试、点头像进 UP 空间。
- 直播卡片:红色"直播"pill 角标 + 红点在线人数 + 分区名。

### 直播画质持久化
- 新增 `LiveQualityPreferenceStore`(DataStore):记住用户上次选的直播清晰度,下次进任何直播间默认沿用(TV/移动共用,`initialResolved` 门控防双加载)。

### TV
- 修动态页 tab→Down 焦点失效(离屏 index0 requester 脱离)。
- 修自动刷新不再跳到第一个视频(保留焦点/滚动位置)。
- 修切 tab 重组不再用持久 `focusFirstItemKey` 抢首项焦点。

### versionCode 说明
本版 vc=2,004,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `v2.0.4-alpha.1~8`(2,004,101~2,004,108)高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.4** 升级(沿用 v2.0.0~v2.0.3 同策略,不改 `labelOrder`)。

### 安装包
- `BiliMT-v2.0.4-arm64-v8a.apk`
- `BiliMT-v2.0.4-armeabi-v7a.apk`

## v2.0.3

v2.0.2 后移动端播放器继续打磨:竖屏视频自动全屏居中、画质入口下移、发送弹幕(本地插入+粉色描边识别)、弹幕数量档位、播放卡死自愈、后台播放音频焦点/耳机断开自动暂停;TV 修切回首页焦点抢走。合并 mort_debug → main 打稳定 tag。

### 竖屏视频全屏居中 + 非全屏布局
- 竖屏视频播放**自动全屏居中**(上下留黑),暂停回退分栏显示简介/评论。
- 非全屏默认播放视频区铺满高度居中(16:9 视频上下留黑)、隐藏简介;暂停回退 16:9 + 简介/评论分栏。用 `userPaused` 而非 `isPlaying` 判断,避免缓冲中回退分栏抖动。
- 非全屏保留顶/底栏,仅全屏沉浸式自动隐藏系统栏与控件。

### 画质入口下移
- 画质入口从设置 sheet 移至底栏进度条与全屏之间(HD 按钮 + 下拉),常用操作更近手。

### 发送弹幕
- 底栏新增弹幕输入栏,WBI 签名 POST `/x/v2/dm/post` 发送;接键盘发送键,失败 toast 带 B站错误码诊断。
- 本地插入用实时播放头 + 1s 前置偏移使刚发的弹幕立即可见;自己发的弹幕加**粉色粗描边**识别特效。
- 修弹幕多的视频自己发的被限流截掉:isMine 弹幕必保留。

### 弹幕数量档位
- 设置加弹幕数量档位:**标准 / 宽松 / 极致 / 无限**(TV + mobile),按档位调整同屏弹幕上限。

### 播放卡死自愈
- 修播放卡死:播放 client 去 callTimeout,加 stall 自动重载续播。

### 后台播放音频焦点 / 耳机断开
- 别的应用抢音频焦点→自动暂停,焦点回来→自动续播;耳机/蓝牙音频设备断开(AUDIO_BECOMING_NOISY)→自动暂停不自动续。
- 启用 Media3 内置 `setAudioAttributes(handleAudioFocus=true)` + `setHandleAudioBecomingNoisy(true)`,构建期两行;前台服务随 `isPlaying` 自动启停。仅移动端。

### TV
- 修切回首页焦点不再被第一个视频抢走。

### versionCode 说明
本版 vc=2,003,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `v2.0.3-alpha.*`(2,003,101~2,003,111)高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.3** 升级(沿用 v2.0.0/v2.0.1/v2.0.2 同策略,不改 `labelOrder`)。

### 安装包
- `BiliMT-v2.0.3-arm64-v8a.apk`
- `BiliMT-v2.0.3-armeabi-v7a.apk`

## v2.0.2

v2.0.1 后移动端播放器大改版:简介/评论双 Tab、点赞投币收藏分享、播放器顶/底栏重构不遮视频、全屏自适应横竖屏、检查更新内联;TV 端补点赞投币收藏与检查更新镜像移动端。合并 mort_debug → main 打稳定 tag。

### 移动端播放器重构
- 播放器下方改**简介/评论双 Tab**:简介 Tab 含视频详情 + 点赞/投币/收藏/分享互动行(简介 desc);评论 Tab 复用评论列表,标题显示评论总数。
- 顶/底栏**不再遮视频**:视频区固定 16:9,两栏作为额外高度叠在上下;进度条换自绘瘦身滑块;顶/底栏内缩统一变薄纯黑底,顶留状态栏。
- **底栏瘦身 + 设置聚合**:底栏只留一行进度条 + 全屏(全屏并到进度行最右);设置入口移到顶栏右端;弹幕与分享并入设置 sheet(画质/倍速/弹幕/分享四合一);选集并入简介 Tab(多分P 在相关视频位置列分P,单P 仍显示相关视频)。
- **全屏按视频比例自适应**:竖屏视频全屏切竖屏,横屏仍横屏;非全屏保持 16:9。
- 暂停:去底栏播放按钮,改点画面暂停 + 中央常驻暂停图标(点击闪现黄色图标 + 圆角);暂停点击区中间 2/3;弹幕开启时点视频不暂停(手势层提至 z 序最顶)。

### 点赞/投币/收藏/分享
- 简介页视频详情下增点赞/投币/收藏/分享互动行,显示真实计数与已操作状态。
- 修各端点:点赞端点修正、投币带 buvid3、view 接口带 sessData 取 req_user 状态(不可靠改用专门 check 端点取已赞/已投/已藏)、投币/收藏失败透出 B站真实错误(如硬币不足/已投币)。
- TV 端控制栏加点赞/投币/收藏(移植移动端,投币居中弹窗,收藏右侧面板多选收藏夹;PGC 隐藏);主播放路径拿到新 metadata 时同步真实计数,同 bvid 重试不同步避免回退用户互动。

### 检查更新 + 性能
- 移动端检查更新:下载/进度/安装内联进最新版本行,去单独下载栏。
- TV 端检查更新镜像移动端:最新版本合并行内联下载/进度/安装 + 进度条,复用 UpdateManager,无新增下载逻辑。
- 预热 api.bilibili.com 连接池:启动后台拉 BuvidSpi 暖 DNS+TCP+TLS,首开 UP 主主页等接口省冷建连(fire-and-forget 失败静默)。

### versionCode 说明
本版 vc=2,002,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `v2.0.2-alpha.*`(2,002,101~2,002,117)高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.2** 升级(与 v2.0.0/v2.0.1 同策略,不改 `labelOrder`)。

### 安装包
- `BiliMT-v2.0.2-arm64-v8a.apk`
- `BiliMT-v2.0.2-armeabi-v7a.apk`

## v2.0.1

v2.0.0 后移动端 UI 继续打磨：视频详情改上下分栏 + 评论列表、动态 tab 四子 tab、番剧季上次看到位置、首页/播放器多处体验修复。合并 mort_debug → main 打稳定 tag。

### 视频详情上下分栏 UI + 评论列表
- 点入视频由整屏播放器覆盖改为**竖屏上下分栏**：上半 16:9 播放器 + 下半评论列表；点底栏全屏按钮切横屏全屏沉浸（评论隐藏），退出回竖屏分栏。
- 评论列表 `MobileCommentList` 复用 `VideoRepository.getComments`（`/x/v2/reply`），滚动到底自动翻页、热门/最新排序切换；aid 取自 `PlaybackVideoMetadata`（卡片不带 aid），白底深字。PGC 暂占位"暂无评论"。

### 动态 tab 四子 tab + 季详情选集
- "动态"底栏 tab 改为动态/历史/收藏/追番四子 tab（`PrimaryScrollableTabRow` + `HorizontalPager` 左右滑动）。历史双游标分页续播、收藏夹 chip 切换、追番两组筛选。
- 触屏季详情外壳 `MobilePgcSeasonScreen`：封面/简介 + 同系列季切换 + 正片/花絮分集列表，续播高亮上次集，进/切季自动滚到上次看到的位置并叠主色进度条。

### 播放器与卡片体验
- 播放底栏加 UP 主页图标、视频分享；视频卡片 UP 名旁加头像可点进 UP 主页；UP 主页进视频返回回 UP 主页而非首页。
- 首页内容区左右滑动切顶部 tab；首页下滑到底不自动加载（PageSize 30→20）；加载列表两圈合并；全屏点击视频不暂停修复（width 缓存失真）。

### versionCode 说明
本版 vc=2,001,000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`，故 `v2.0.1-alpha.*`（2,001,101~2,001,106）高于本稳定版——已装 alpha 的用户需**手动安装 v2.0.1** 升级（与 v2.0.0 同策略，不改 `labelOrder`）。

### 安装包
- `BiliMT-v2.0.1-arm64-v8a.apk`
- `BiliMT-v2.0.1-armeabi-v7a.apk`

## v2.0.1-alpha.6

v2.0.1-alpha.5 后:修评论不显示 + 评论背景改白底。

### 修评论不显示
- `toPlaybackRequest` 未带 aid、卡片除动态外也不带 aid,导致 `activeRequest.aid` 恒为 0,`MobileCommentList` 永远走"暂无评论"占位。
- 改 aid 取自 `PlaybackVideoMetadata.aid`(播放器加载 `/x/web-interface/view` 后就绪):metadata 加载前显示加载圈(不再误判"暂无评论"),加载后自动拉评论;PGC 用 `isPgc` 占位(本期不接 PGC 评论)。

### 评论背景改白底
- 评论区背景由深色改为白色,配深色文字;不再套局部深色 `MaterialTheme`,自带浅色 `CommentColor` token。

### 安装包
- `BiliMT-v2.0.1-alpha.6-arm64-v8a.apk`
- `BiliMT-v2.0.1-alpha.6-armeabi-v7a.apk`

## v2.0.1-alpha.5

v2.0.1-alpha.4 后:移动端视频详情改上下分栏 UI + 补评论列表;番剧季详情补上次看到的位置。

### 视频详情上下分栏 UI + 评论列表
- 点入视频后由"整屏播放器覆盖"改为**竖屏上下分栏**:上半 16:9 播放器 + 下半评论列表;点底栏全屏按钮切横屏全屏沉浸播放(评论区隐藏),退出全屏回竖屏分栏。
- 新增 `MobileCommentList`(嵌入播放器下半区):复用 `VideoRepository.getComments`(`/x/v2/reply`, oid=aid、type=1),滚动到末尾自动翻页,顶部热门/最新排序切换重载;楼中楼本期仅显示回复计数(对齐 TV `CommentScreen`)。
- 评论列表局部套深色 `MaterialTheme`,深色背景下文字可读(全局内容页主题统一属 P3,不在本期)。
- `MobilePlayerScreen` 根布局改为 `Column`,player Box 在非全屏时 `aspectRatio(16/9).fillMaxWidth()`;PGC 等无 aid 内容评论占位"暂无评论"。外层 `Column` 引入 `ColumnScope` 致内层 `Box` 里的 `AnimatedVisibility` 三义,改全限定顶层调用修复。
- aid 随换 P / 切相关视频变化,`LaunchedEffect(aid, sort)` 自动重载评论。

### 番剧季详情补上次看到的位置
- 进季详情/切季后 `LazyColumn` 自动滚到 `progress.lastEpId` 那一集(对齐 TV 端初始焦点);该集封面底部叠主色进度条(`lastTime/duration`);badge 文案由"上次观看"改为"上次看到 mm:ss",`lastTime=0` 回退原文案。复用 `Int.formatDurationSeconds` 与 TV `VideoCard` 进度条样式,不动模型/网络/播放器。

### 安装包
- `BiliMT-v2.0.1-alpha.5-arm64-v8a.apk`
- `BiliMT-v2.0.1-alpha.5-armeabi-v7a.apk`

## v2.0.1-alpha.4

v2.0.1-alpha.3 后:移动端"动态"tab 补 历史/收藏/追番 三个子 tab + 追番进季详情选集。

### 动态 tab 四子 tab(动态/历史/收藏/追番)
- "动态"底栏 tab 改为 4 个子 tab(动态/历史/收藏/追番),`PrimaryScrollableTabRow` + `HorizontalPager` 左右滑动切换,镜像首页分区范式。未登录整体显示登录入口。
- **历史**:`getHistoryPage` 双游标(viewAt/max)分页,历史项 `VideoSummary` 带 cid/progress/historyPage,`toPlaybackRequest` 自动用 progress 作 startPositionMs 续播。
- **收藏**:顶部收藏夹 chip 切换(`getFavoriteFolders` + `getFavoriteFolderVideos`),page 分页,默认全部收藏夹。
- **追番**:番剧/影视 + 全部/想看/在看/看过 两组筛选(`getFollowingSeasons`),季映射 `VideoSummary` 渲染,page 分页;季非 UGC,点击走 `onSeasonSelected`。

### 追番进季详情选集
- 新增触屏季详情外壳 `MobilePgcSeasonScreen`:封面/简介 + 同系列其它季切换 + 正片与花絮分集列表,续播高亮上次集,选集回调 `onPlayEpisode`。
- `MobileApp` 加 `pgcSeasonRequest` 状态 + z 序(镜像 space),`onPlayEpisode` 照 TV `AppShell` 范式构造 PGC `PlaybackRequest`(epId/seasonId/subType/续播 startMs)。移动端播放器已支持 PGC,无需改播放器。

### 安装包
- `BiliMT-v2.0.1-alpha.4-arm64-v8a.apk`
- `BiliMT-v2.0.1-alpha.4-armeabi-v7a.apk`

## v2.0.0

2.0.0 稳定版:移动端 UI 移植完成。在 `mobile`/`mort_debug` 分支参照 [BV](https://github.com/aaa1115910/bv) `feature/mobile` 设计,把触屏移动端 UI 移植进**单 APK**(运行时 `isTvUi()` 选 TV `BiliTvApp` 或手机 `BiliMobileApp`,Manifest 双桌面入口),TV 端零改动,复用全部 `core/*` 引擎。本版合并 mobile → mort_debug → main,打稳定 tag。

### 移动端能力(alpha.1 ~ alpha.23 汇总)
- **外壳**:`NavigationSuiteScaffold` 自适应 + 状态栏透明浅色图标 + 内容页下滑刷新(下拉触发)。
- **内容页**:首页分区网格、动态关注 feed 网格、搜索(历史/联想/排序/结果网格)、卡片式设置、短信登录。
- **触屏播放器**:Media3/ExoPlayer + 弹幕层 + 进度/心跳/完成上报;**手势**(点中央播放/暂停、长按 2x、横拖 seek 松手自动恢复、控件 4s 自动隐藏);**画质/倍速/弹幕设置弹窗**;**分P选集**;**自动连播下一集**;**UP 空间入口**;**空降助手**(SponsorBlock 自动跳过广告/片头/片尾);**后台播放**(主流 MediaStyle 通知:封面+播放/暂停+锁屏控件);**全屏横屏沉浸**;**底栏图标按钮**(播放/弹幕/选集/推荐视频/设置/全屏);**推荐视频**(相关视频)切播。
- PGC 分支 `MergingMediaSource` 已支持。

### versionCode 说明
本版 vc=2000000。`computeVersionCode` 对 prerelease 加 `labelOrder*100+pre`,故 `2.0.0-alpha.*` 的 vc(2000101~2000123)高于本稳定版——已装 alpha 的用户需**手动安装 2.0.0** 升级(alpha 不自动提示)。后续如需让稳定版 vc 高于其 alpha,再调 `computeVersionCode` 的 stable labelOrder。

### 安装包
- `BiliMT-v2.0.0-arm64-v8a.apk`
- `BiliMT-v2.0.0-armeabi-v7a.apk`

## v2.0.0-alpha.23

v2.0.0-alpha.22 后:修下拉刷新方向反了(上滑触发→应为下拉触发)。

### 修下拉刷新方向
- 根因:`PullToRefreshLayout.onPostScroll` 原判 `available.y < 0` 触发,但 Compose 约定 `available.y > 0` = 手指下拖/下拉(见官方 PullToRefresh 样板 onPostScroll),`< 0` 是上滑 → 刷新错触在上滑方向。
- 修法:改成 `available.y > 0` 触发,累加 `available.y`(正值)。下拉时顶部指示器向下展开、达阈值松手刷新。`onPostFling` 阈值判定与指示器偏移不变。

### 安装包
- `BiliMT-v2.0.0-alpha.23-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.23-armeabi-v7a.apk`

## v2.0.0-alpha.22

v2.0.0-alpha.21 后:播放器加推荐视频按钮 + 修内容页下拉刷新无效。

### 播放器推荐视频(相关视频)按钮
- 底栏加"推荐视频"图标按钮(常驻,复用 `ic_player_related`),点击弹深色 `ModalBottomSheet`,2 列列出当前视频的相关视频(`VideoRepository.getRelatedVideos(bvid)`),点击切播(不关播放器,`playbackRequest = video.toPlaybackRequest()` 重载)。
- sheet 内容用 `MaterialTheme(darkColorScheme())` 包一层让 `MobileVideoCard` 文字在深色底可读。`MobilePlayerScreen` 加 `videoRepository`/`onPlayVideo` 参数,`MobileApp` 传 `toPlaybackRequest` 切播。选集守卫保持(单 P 不显示)。

### 修下拉刷新无效
- 根因:首页/动态/搜索三页把 `PullToRefreshLayout` 放在 `when(state)` 的 Success 分支内,`isRefreshing = state is Loading` 在 Success 分支求值永远 false;onRefresh 触发后 state→Loading,上层 `when` 切 Loading 分支用全屏转圈**替换掉整个 PullToRefreshLayout**(列表滚动位置、指示器一起销毁)→ 体感"下滑无效"。
- 修法:三页照 `MobileUserSpaceScreen` 范式重构——`PullToRefreshLayout` 提到 `when` 外、`isRefreshing` 顶层求值真值、Loading/Empty/Failed 内联为 grid `item(span=GridItemSpan(maxLineSpan))`,刷新时容器不卸载、滚动位置与顶部指示器保留。
- 次修:`PullToRefreshLayout` 的 `remember{object:NestedScrollConnection}` 捕获陈旧 isRefreshing/onRefresh,改用 `rememberUpdatedState` 持最新值。

### 安装包
- `BiliMT-v2.0.0-alpha.22-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.22-armeabi-v7a.apk`

## v2.0.0-alpha.21

v2.0.0-alpha.20 后:修播放中拖拽 seek 松手后意外暂停。

### 拖拽松手自动恢复播放
- 之前:播放中横拖 / 拖进度条 seek,松手后 `player.seekTo` 不保证恢复播放,会出现停在 seek 点不继续放。
- 修法:拖拽起点记录 `player.playWhenReady`(播放意图),松手 seek 后若之前在播放就 `player.play()` 恢复;暂停态下拖拽仍保持暂停。手势横拖与 Slider 两条路径都修。

### 安装包
- `BiliMT-v2.0.0-alpha.21-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.21-armeabi-v7a.apk`

## v2.0.0-alpha.20

v2.0.0-alpha.19 后:移动端播放器底栏按钮图标化(参考 TV 版)。

### 底栏按钮重设计
- 5 个文字按钮(⏸/▶、弹 开/弹 关、全屏、选集、设置)改为**图标按钮**,移动端扁平半透明风格(40dp 圆角半透明底 + 22dp 图标),参考 TV 版 `PlayerIconButton` 图标化思路但不搬液态玻璃/焦点(触屏不需要)。
- 图标:复用现有 `ic_player_subtitles`(弹幕)、`ic_player_playlist`(选集)、`ic_nav_settings`(设置);新增 `ic_player_play`/`ic_player_pause`/`ic_player_fullscreen`/`ic_player_fullscreen_exit` 四枚矢量图(沿用 32dp/viewport32/白色风格)。
- 状态高亮对齐 `BiliColors`:弹幕开=BiliPink、关=TextSecondary;播放/暂停、全屏按状态切图标。新增 `MobilePlayerIconButton` Composable。
- 功能集不变(倍速/画质仍走设置 sheet,空降/UP/相关本次不做)。

### 安装包
- `BiliMT-v2.0.0-alpha.20-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.20-armeabi-v7a.apk`

## v2.0.0-alpha.19

v2.0.0-alpha.18 后:移动端播放器接入空降助手(自动跳过广告/片头/片尾段)。

### 空降助手(AirJump)
- **自动跳过**:播放进度轮询每 tick 检查当前位置是否落在 SponsorBlock 段内(`sponsor`/`intro`/`outro`/`interaction`/`selfpromo`),命中则 seek 到段末。入段前 3.5s 弹"即将跳过广告"Toast,跳过后弹"已跳过广告"(距末尾 ≤1.5s 抑制)。回退超过 2s 重置段去重状态,允许再次触发。
- **数据来源**:第三方 SponsorBlock 镜像 `https://bsbsb.top/api/skipSegments?videoID=<bvid>`,按 bvid 拉取,独立于播放元数据。
- **设置开关**:复用移动端已有的"空降助手"设置项(`MobileSettingsScreen`),`MobileApp` 接通 `settings.airJumpAssistantEnabled` 传入播放器;关闭时不拉取、不跳过。
- 镜像 TV `PlayerScreen` 的 `handleAirJumpPosition` 与加载/重置 effect,复用共享层 `PlaybackRepository.getAirJumpSegments` / `AirJumpSegment`。不做进度条段标注(移动端 Material3 Slider,后续可加)。

### 安装包
- `BiliMT-v2.0.0-alpha.19-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.19-armeabi-v7a.apk`

## v2.0.0-alpha.18

v2.0.0-alpha.16 后:移动端播放器手势优化,符合手机使用习惯。

### 播放器手势
- **点中央播放/暂停**:点击画面中央三分之一区域切换播放/暂停(对齐 TV `togglePlayback` 语义——暂停显控件、播放隐控件),并闪现居中 ▶/⏸ 反馈图标(800ms)。
- **点边缘切控件**:点击左右三分之一区域切换顶/底栏控件显隐。
- **长按 2 倍速**:长按屏幕临时 2.0x,松手恢复原倍速,顶部显示"2.0x"提示。
- **横向拖动 seek**:左右拖动调整进度,画面中央显示目标时间气泡,松手 seek。
- **控件自动隐藏**:播放中控件可见时 4s 后自动隐(对齐 TV `PlayerControlsAutoHideMs`),暂停时保持可见。

### 实现备注
- 新增 `MobilePlayerGestures.kt`:单个 `pointerInput` 内手写 `awaitPointerEventScope` 循环,按「超时→长按、越过 touchSlop→拖拽、抬起→单击」分支互斥判定,避免 `detectTapGestures` + `detectHorizontalDragGestures` 双 detector 抢 down 事件。长按阈值(500ms)与 touchSlop(8dp.toPx())用 Compose 默认值硬编码,避开不同 Compose 版本 `ViewConfiguration` 成员名差异(`pointerSlop`/`touchSlop`、`longPressTimeout`/`*Millis`)。
- `MobilePlayerScreen` 抽出 `togglePlayback()`(底栏按钮与中央点击共用),复用现有 `isPlaying`/`seekPreviewMs`/`playbackSpeed`/`player.seekTo` 状态。TV 端、后台播放通知不动。

### 安装包
- `BiliMT-v2.0.0-alpha.18-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.18-armeabi-v7a.apk`

## v2.0.0-alpha.16

v2.0.0-alpha.15 后:修复后台播放通知不显示。

### 通知不显示修复
- 根因:`alpha.15` 用 `MediaSessionService`,但本应用从不连 `MediaController`(PGC `MergingMediaSource` 不能走 MediaController),`MediaSessionService` 无 controller 时不保证及时 `startForeground` → 通知不显示。
- 修法:`PlaybackService` 改回**普通 `Service`** + 手动 `MediaSession` + `MediaStyleNotificationHelper.MediaStyle(session)`(主流样式:封面 + 播放/暂停 + 锁屏控件)+ **显式 `startForeground`**(保证 5s 内显示)+ "停止"按钮;Manifest 去掉 `MediaSessionService` intent-filter。
- 保留:封面下载(`MediaItem.mediaMetadata.artworkData`)、`POST_NOTIFICATIONS` 运行时权限请求、下滑刷新。真机需确认已授予通知权限。

### 安装包
- `BiliMT-v2.0.0-alpha.16-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.16-armeabi-v7a.apk`

## v2.0.0-alpha.15

v2.0.0-alpha.14 后:后台播放通知改主流 MediaStyle + 内容页下滑刷新。

### 后台播放通知(MediaStyle 主流样式)
- `PlaybackService` 改 `MediaSessionService`,`MediaSession` 绑 `PlayerHolder.player`(composable 的 ExoPlayer),自动前台化 + 默认 MediaStyle 通知(**视频封面 + 标题/UP + 播放/暂停 + 锁屏媒体控件**),随播放状态自动更新。
- 封面:`PlaybackRequest` 加 `coverUrl`(`toPlaybackRequest` 带 `VideoSummary.pic`),加载时用 `playbackHttpClient` 下载 bytes 设 `MediaItem.mediaMetadata.artworkData`(UGC `buildDashMediaItem.buildUpon` + PGC `MediaItem` 带 metadata)。
- Manifest 加 `MediaSessionService` intent-filter;`MobileApp` 请求 `POST_NOTIFICATIONS` 运行时权限(Android 13+,此前未请求导致通知不显示)。加 `media3-session` 依赖。
- 上一版通知不显示根因:POST_NOTIFICATIONS 未运行时请求。

### 内容页下滑刷新
- 新增自定义 `PullToRefreshLayout`(foundation `nestedScroll`,版本无关——material3 无 `PullToRefreshBox` 符号):列表到顶继续下拉越过阈值松手触发 onRefresh,顶部转圈指示器。
- 接入首页/动态/搜索结果/UP 空间四个网格页(onRefresh 复用各自首屏重载)。

### 安装包
- `BiliMT-v2.0.0-alpha.15-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.15-armeabi-v7a.apk`

## v2.0.0-alpha.14

v2.0.0-alpha.13 后:UP 主空间页 —— P1 收尾。

### UP 主空间页
- 新增 `MobileUserSpaceScreen`:资料头(头像/名/签名/粉丝数)+ 关注按钮(`checkFollowStatus`/`setFollowStatus`)+ 投稿网格(`getSpaceVideos`,最新/最热排序,page 分页滚到底自动翻页,复用 `MobileVideoCard`),浅色底。
- **入口**:`MobilePlayerScreen` 顶栏标题与"UP"按钮(`ownerMid > 0`)→ `onOpenUpSpace` → `MobileApp` 的 `spaceRequest` 覆盖层(`BackHandler` 关,点视频先关空间再开播放器)。
- 复用 `VideoRepository.getSpaceVideos/getSpaceUserProfile/checkFollowStatus/setFollowStatus` 与 `ui.space.UpSpaceRequest`。TV 不动。

### 安装包
- `BiliMT-v2.0.0-alpha.14-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.14-armeabi-v7a.apk`

## v2.0.0-alpha.13

v2.0.0-alpha.12 后:自动连播下一集。

### 自动连播
- 播放完成(`completionReported`)后 `LaunchedEffect(completionReported)` 按 `metadata.pages` 取下一分P(`activeRequest.nextEpisodeCompletion(metadata, selectedQualityId)`),延迟 3s 切 `activeRequest` 重载(镜像 TV `PlayerCompletionPlanner`)。切走/手动换集时 `completionReported` 复位,effect 重键取消,不会误触。复用 `ui.player` 包 `internal nextEpisodeCompletion` 扩展。单 P 视频无下一集不触发。

### 安装包
- `BiliMT-v2.0.0-alpha.13-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.13-armeabi-v7a.apk`

## v2.0.0-alpha.12

v2.0.0-alpha.11 后:选集(分P)侧栏弹窗。

### 选集侧栏
- 多 P 视频(`metadata.pages.size > 1`)底栏显示"选集"按钮,弹 `ModalBottomSheet` 列分P,选中高亮(`cid`/`epId` 匹配),点击 `activeRequest.copy(cid, epId, forceStartPosition, historyPage, preferredQualityId)` 重载(镜像 TV `PlayerScreen.Episodes`)。单 P 不显示按钮。

### 安装包
- `BiliMT-v2.0.0-alpha.12-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.12-armeabi-v7a.apk`

## v2.0.0-alpha.11

v2.0.0-alpha.10 后:播放器设置弹窗(画质/倍速/弹幕)—— P1 开始。

### 播放器设置弹窗
- `MobilePlayerScreen` 底栏加"设置"按钮,弹 `ModalBottomSheet`:
  - **画质**:列 `info.qualities`,选中高亮;切换改 `activeRequest.preferredQualityId` + 携带当前位置 → load effect 重载(镜像 TV,`getPlaybackInfo` 按 qn 重取)。
  - **倍速**:`[0.5..3.0]x`,实时 `player.setPlaybackSpeed` + 弹幕层 `playbackSpeed` 同步。
  - **弹幕**:开关 + 不透明度/字号/显示区域/速度滑块 + 顶部/底部开关,经 `DanmakuSettingsStore` 持久化。
- 引入 `activeRequest`/`metadata`/`selectedQualityId`/`playbackSpeed` 状态,load effect 改 keyed `activeRequest`(支持画质/分P 切换重载);sheet 深色底 + 白字/品牌粉高亮。

### 安装包
- `BiliMT-v2.0.0-alpha.11-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.11-armeabi-v7a.apk`

## v2.0.0-alpha.10

v2.0.0-alpha.9 后:后台播放(前台 service 保活 + 通知控件)。

### 后台播放
- 新增 `PlaybackService`(前台 service,`foregroundServiceType=mediaPlayback`)+ `PlayerHolder`:播放器仍由 `MobilePlayerScreen` 持有,服务经 `PlayerHolder` 操作同一个 ExoPlayer,负责后台保活 + 通知控件(播放/暂停/停止)。
- `MobilePlayerScreen` 去掉 `ON_PAUSE` 的 `player.pause()`(仅存进度,心跳继续每 15s 上报),app 进后台/息屏**音频继续**;播放开始/标题变化启动 service,播放结束/出错/关播放器停 service。
- Manifest 加 `FOREGROUND_SERVICE`/`FOREGROUND_SERVICE_MEDIA_PLAYBACK`/`POST_NOTIFICATIONS` 权限与 service 声明。仅移动端启动,TV 不动。

### 安装包
- `BiliMT-v2.0.0-alpha.10-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.10-armeabi-v7a.apk`

## v2.0.0-alpha.9

v2.0.0-alpha.8 后:底栏重复点击"推荐"触发刷新。

### 推荐 tab 重复点击刷新
- 之前底栏重复点击已选中的"推荐"无反应(内容不刷新)。`MobileApp` 检测 Recommend 重复点击 → bump `recommendRefreshKey`,`MobileHomeScreen` 新增 `refreshKey` 参数,`LaunchedEffect(refreshKey>0)` 对当前分区 `loadSection(forceRefresh=true)` 并 `gridState.scrollToItem(0)`(滚顶 + 重载,参照 BV `navigate` 对 Home 的 `animateScrollToItem(0)`+重载)。仅移动端,TV 不动。

### 安装包
- `BiliMT-v2.0.0-alpha.9-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.9-armeabi-v7a.apk`

## v2.0.0-alpha.8

v2.0.0-alpha.7 后:状态栏透明+浅色图标 + 播放全屏。

### 状态栏透明 + 浅色图标
- 上一版顶部留了 inset,但状态栏条是深色、图标不可见。`MainActivity`/`SettingsActivity`/`LoginActivity` 的 `enableEdgeToEdge()` 改传 `SystemBarStyle.dark(Color.TRANSPARENT)`(状态栏 + 导航栏):透明系统栏背景 + 强制**浅色(白)图标**,深色 app 上白时钟/电量清晰可见。TV 仍 `!tvUi` 闸住,不动。

### 播放全屏
- `MainActivity` 加 `configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden"`:旋转不 recreate activity,`remember` 的 ExoPlayer 与状态存活。
- `MobilePlayerScreen` 加 `fullscreen` 状态 + 底栏"全屏/退出全屏"按钮:`DisposableEffect(fullscreen)` 设 `requestedOrientation`(LANDSCAPE/UNSPECIFIED)+ `WindowInsetsControllerCompat` 隐藏/显示系统栏(沉浸 `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`),`onDispose` 兜底恢复 —— 关播放器不卡横屏、主页不残留沉浸。

### 安装包
- `BiliMT-v2.0.0-alpha.8-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.8-armeabi-v7a.apk`

## v2.0.0-alpha.7

v2.0.0-alpha.6 后:移植搜索 tab(取代底栏影视占位)+ 修播放器返回键退出 + 顶部留状态栏 inset。

### 搜索 tab(新增,取代底栏 PGC 占位)
- **`MobileSearchScreen`**:底栏"影视"占位换成"搜索",新增触屏搜索页。顶部 `OutlinedTextField`(系统软键盘 + IME 搜索),输入态显示搜索历史 / 联想(防抖 250ms,复用 `SearchHistoryStore` 与 `VideoRepository.getSearchSuggestions`);结果态显示排序 chip(综合/播放/发布/弹幕)+ `LazyVerticalGrid` 复用 `MobileVideoCard`,page-number 分页(PageSize=20,滚到底自动翻页,按 bvid 去重)。
- **点卡片**走 `onVideoSelected → toPlaybackRequest → MobilePlayerScreen`,复用触屏播放器进度上报。
- **TV 端零改动**:排序选项移动端私有复制,不动 TV `SearchScreen`;`AppDestination.Search` 入口与 `search_*` 字符串本就存在。
- 历史清除、清空输入、结果态系统返回回输入态(BackHandler)。

### 播放器返回键修复
- **返回不再退 app**:之前播放器覆盖层没有 `BackHandler`,系统返回无人消费 → activity finish 退 app。现 `MobileApp` 播放器覆盖层加 `BackHandler { playbackRequest = null }`,组合在 `NavigationSuiteScaffold` 内容之后、`OnBackPressedDispatcher` 栈更靠顶,系统返回优先**关播放器回选片页**。搜索结果进播放器再返回也正确关播放器(而非回搜索输入态)。

### 顶部状态栏 inset
- **内容不再压在状态栏下**:`MainActivity` 仅移动端 `enableEdgeToEdge()`(TV 不动),`MobileApp` 的 `NavigationSuiteScaffold` 加 `statusBarsPadding()`;`SettingsActivity` 根 `Surface`、`LoginActivity` 的 `MobileLoginScreen` 同补顶部 inset。播放器覆盖层保持全屏不动。

### 安装包
- `BiliMT-v2.0.0-alpha.7-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.7-armeabi-v7a.apk`

## v2.0.0-alpha.6

v2.0.0-alpha.5 后:短信登录时序修复 + 移植动态 tab。

### 短信登录时序修复
- **"点一下即完成"**:B站"登录"是异步,之前点"完成登录"太早会读空 cookie 要点第二下。现点一下后自动每 400ms 重试 ~5s,cookie 一出现立刻完成;自动轮询也从 1s 缩到 500ms,B站登录完成更快自动返回。

### 动态 tab(新增)
- **`MobileDynamicScreen`**:底栏"动态"不再是占位,显示关注动态视频网格(复用 `VideoRepository.getDynamicFeed(type=video)` + `MobileVideoCard`),滑到底按 offset 自动分页(按 bvid 去重,`hasMore` 判结束)。点卡片进触屏播放器。
- **未登录态**:动态 tab 未登录时显示"未登录 + 登录"按钮,点进短信登录页。
- **卡片统计**:动态项 `view=0`,卡片尾统计改显示点赞数(`likeCount`),不再显示"0";首页视频(`view>0`)不变。

### 安装包
- `BiliMT-v2.0.0-alpha.6-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.6-armeabi-v7a.apk`

## v2.0.0-alpha.5

v2.0.0-alpha.4 后:移动端登录改 SMS-only + 修短信"点登录没反应"。

### 移动端登录
- **去掉二维码登录**:移动端 TV QR 接口一直扫不出来,登录页只留短信登录(WebView 托管 B站 登录页)。`MobileLoginScreen` 简化为直接渲染 `MobileSmsWebViewPanel`。TV 端 `AccountScreen` 的 QR 不受影响。
- **加固 SMS WebView**(修"点 B站 登录没反应"):
  - 顶部覆盖 **返回 / 完成登录** 栏——B站"登录"无自动返回时,点"完成登录"读 cookie 完成(`SESSDATA`+`bili_jct` 存 session + 刷新资料 + 返回);没抓到则 Toast 提示。
  - WebView 设置补全:`WebChromeClient`(开 console)、第三方 cookie、JS 可开窗、`onReceivedError` 日志 → logcat tag `BiliMT:SmsLogin` 便于 `adb logcat` 定位 B站页面卡点。
  - 扩大 cookie 域读取:`passport.bilibili.com` / `www.bilibili.com` / `m.bilibili.com`。
  - 自动轮询(1s)保留,与手动按钮共用 `completeLogin`。

### 安装包
- `BiliMT-v2.0.0-alpha.5-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.5-armeabi-v7a.apk`

## v2.0.0-alpha.4

v2.0.0-alpha.3 后:移动端 SMS 短信登录 + 应用名改回 BiliMT。

### 移动端短信登录(WebView 托管)
- **`MobileSmsWebViewPanel`**:WebView 打开 B站登录页(`https://passport.bilibili.com/login`),用户在 B站自己的页面完成 手机号 + 极验滑块 + 短信;轮询 `CookieManager` 抓 `SESSDATA`/`bili_jct`(+`buvid3/4`)存进 `SessionStore` 并 `refreshUserProfile`,成功自动 `finish` 回设置页。**不引入极验 SDK、不逆向 B站 sms/captcha API**——B站改 API 不受影响。启动先清旧 cookie 以便检测本次新登录。
- **登录页加 扫码登录 / 短信登录 Tab 切换**:QR 抽成 `QrLoginPanel`,与短信 WebView 并列。

### 应用名
- **改回 BiliMT**:此前 alpha 版本按"moblie版本叫BiliMO"改名为 BiliMO,现恢复 BiliMT(三个 locale 一并)。`applicationId`(`com.kirin.mt`)不动。单 APK,Tv/手机共用。

### 安装包
- `BiliMT-v2.0.0-alpha.4-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.4-armeabi-v7a.apk`

## v2.0.0-alpha.3

v2.0.0-alpha.2 后的 Phase 3:移动端触屏播放器。

### 触屏播放器
- **`MobilePlayerScreen`**:复用 BiliTVNative 的 Media3/ExoPlayer 引擎(`PlaybackRepository.getPlaybackInfo` → DASH/PGC `MediaSource` + `PlayerDanmakuLayer`),输入层换触屏——点击切换控件、`Slider` 拖动 seek、播放/暂停、弹幕开关、返回。
- **复用 TV load 序列**:CDN 并发选择、`saveProgress`/`reportProgress` 心跳上报(每 15s)、播放完成上报(`CompletedProgressSeconds=-1`)、`ON_PAUSE` 暂停存进度、屏幕常亮。弹幕复用 `PlayerDanmakuLayer`。
- **引擎复用改造**:把 `PlayerScreen.kt` 的 `buildDashMediaItem`/`buildDashManifest`/`toRepresentation`/`withResolvedMetadata` 从 `private` 提升为 `internal`(零行为风险);新增 `PlayerLaunchSupport.kt` 提供 `VideoSummary.toPlaybackRequest()`(TV/移动端共用)。
- **接入**:首页点视频 → `toPlaybackRequest()` → 全屏 `MobilePlayerScreen` 覆盖层,返回清除。`MainActivity` 透传播放引擎依赖。

### 暂未覆盖(Phase 3 v2)
- 画质/倍速/弹幕设置弹窗(当前用设置里的画质/编码/CDN 偏好与默认弹幕设置)
- 自动连播下一集 / 空降助手 / 在线人数 / 选集侧栏

### 安装包
- `BiliMT-v2.0.0-alpha.3-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.3-armeabi-v7a.apk`

## v2.0.0-alpha.2

v2.0.0-alpha.1 后的 Phase 2:移动端登录 + 卡片式设置。

### 移动端登录(QR)
- **`MobileLoginScreen` + `LoginActivity`**:复用 `AuthRepository` TV QR 流程(`generateTvQrCode`/`pollTvLogin`)+ `createQrCodeBitmap`,触屏 Material3 布局;扫码成功自动写入 session 并 `finish()` 回设置页。
- **短信登录暂未支持**:引擎(`AuthRepository`)无 SMS 路径,需另建 B站 SMS + geetest 验证流程(引擎工作,非 UI 移植),登录页留占位提示。

### 卡片式设置
- **`MobileSettingsScreen` + `SettingsActivity`**:Material3 卡片行 + 开关行 + 单选对话框,四组——账号 / 播放设置 / 界面与交互 / 程序更新。复用 `AppSettingsStore` 逐字段 `setX()` 写入(与 TV 共用同一 DataStore)。
- **程序更新卡**:复用 `UpdateManager` + `ApkInstaller.startInstall` 实现检查更新 / 下载 / 安装。
- **账号行**:显示登录态(用户名/uid)+ 登录 / 退出登录。

### 外壳
- **Settings tab 点击直接 `startActivity(SettingsActivity)`**:不切走当前内容,设置以独立 Activity 承载。`LoginActivity`/`SettingsActivity` 注册到 Manifest(复用 `AppTheme`)。

### 安装包
- `BiliMT-v2.0.0-alpha.2-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.2-armeabi-v7a.apk`

## v2.0.0-alpha.1

首个 **2.0.0 大版本**：参照 [BV](https://github.com/aaa1115910/bv) `feature/mobile` 分支设计，移植触屏移动端 UI。本版为 alpha.1（Phase 1：外壳 + 首页），后续阶段补登录/卡片式设置/触屏播放器。独立 `mobile` 分支，应用显示名 **BiliMO**。

### 构建形态
- **一个 APK 适配 TV + 手机**：`MainActivity` 新增 `isTvUi()` 检测（`UI_MODE_TYPE_TELEVISION` 或 `FEATURE_LEANBACK`），TV 设备走原 `BiliTvApp`（零改动），手机/平板走新 `BiliMobileApp`。
- **应用名 BiliMO**：mobile 分支 `app_name` 改为 BiliMO（`applicationId` 不变，不影响签名/升级）。

### 移动端外壳
- **`NavigationSuiteScaffold` 自适应导航**（`androidx.compose.material3:material3-adaptive-navigation-suite:1.4.0`）：窄屏底部 `NavigationBar`，宽屏侧边 `NavigationRail`，`layoutType` 由 scaffold 自动从 `WindowAdaptiveInfo` 推导。底栏复用 `AppDestination`（推荐/动态/影视/设置）。
- **触屏首页**：`PrimaryScrollableTabRow` 分区标签（推荐/热门/动画…，复用 `home_section_*` 文案）+ `LazyVerticalGrid` 可点卡片网格 + 滑到底自动分页，复用 `VideoRepository`/`HomeSection`/`VideoSummary` 加载引擎，去掉所有 `FocusRequester`/`onPreviewKeyEvent` 焦点逻辑。
- 其余 tab（动态/影视/设置）占位「功能开发中」，触屏播放器留待 Phase 3（点视频暂以 Toast 提示）。

### 依赖
- 新增 `androidx.compose.material3:material3-adaptive-navigation-suite` 1.4.0（Compose BOM 不覆盖该 artifact，显式 pin；`NavigationSuiteScaffold` 在主 material3 group，非 `androidx.compose.material3.adaptive` 点分 group）。

### 安装包
- `BiliMT-v2.0.0-alpha.1-arm64-v8a.apk`
- `BiliMT-v2.0.0-alpha.1-armeabi-v7a.apk`

## v1.1.2

v1.1.1 稳定版后的 alpha.1 ~ alpha.8 汇总。本版聚焦动态/追番页 UI 精简、PGC 番剧播放与进度上报对齐 BV、PGC/UGC 焦点导航修正。详细逐条见下方各 alpha 段。

### 动态页
- **「动态」tab 拆成「视频 / 综合」两个一级 tab**（alpha.1）：tab 行变 视频 综合 历史 收藏 追番（`BiliCapsuleTabRow` 横滚），删掉第二行「全部/视频」类型过滤 pill；`dynamic` state 拆成 `dynamicVideo` + `dynamicAll` 各自缓存；网格首行 Up 回 tab 行当前 pill。
- **追番 tab 去掉二次分区筛选行**（alpha.7）：删掉网格上方「番剧/影视 + 全部/想看/在看/看过」pill 行，直接显示卡片；上键回顶部 tab 行，与其它 tab 一致。保留 `番剧/全部` 默认值供 Bili follow 接口（必须带 `type`，无「全部」）。
- **追番卡片去掉分区行、标题完整显示**（alpha.4）：新增 `VideoCardMode.Bangumi`，不渲染第二行分区标签，标题 `maxLines = 2` 完整显示；其它 tab 卡片布局不变。

### PGC 番剧详情页
- **正片选集行 sticky 置顶常驻**（alpha.2）：`PgcSeasonScreen` 正片选集行改 `stickyHeader`，滚动简介/花絮时常驻顶部；花絮 section 行保持普通 item 随内容滚动。
- **☰ 选集按钮横滑不动**（alpha.3）：`PgcEpisodeRow` 把 ☰「选集」按钮从 `LazyRow` 内移到外层固定左栏，剧集卡片在右 `LazyRow` 独立横滑；回退 alpha.2 误做的整行垂直 sticky。

### PGC 番剧播放
- **播放进度上报带 PGC 字段 + 周期 heartbeat（对齐 BV）**（alpha.5）：`reportProgress` 对 PGC 在 `/x/click-interface/web/heartbeat` 附 `type=4/epid/sid/sub_type/aid`，服务端据此更新该季 `user_status.progress.last_ep_id/last_time`，退出后再进季页上次播放集焦点更新。新增播放中每 15s 周期 heartbeat（仅 `isPlaying` 时），退出前服务端即已最新。
- **`is_drm` 不再拦截**（alpha.8）：去掉 `is_drm=true` 时 `PGC content requires DRM` 硬拦截，对齐 BV 直接播返回的清晰 DASH（playurl 请求本就不带 `drm_tech_type`/`from_client`，服务端返回清晰流）。

### PGC / UGC 焦点导航
- **PGC 左键只在最左列跳侧栏**（alpha.4）：`PgcCard` 新增 `isFirstColumn`，左键仅最左列跳侧栏，其它列走默认遍历切左邻番剧卡；`PgcScreen` + `PgcIndexScreen` 一并修。
- **PGC 上键非首行不跳 tab**（alpha.6）：`PgcCard` 新增 `isFirstRow`，上键仅第一行回 tab，其它行上移一行。
- **UGC 网格长按进 UP 主页**（alpha.6）：推荐 / 搜索 `TvVideoGrid` 补 `onCardLongPress = { video -> onOwnerSelected(video) }`，长按确认键直接进 UP 主主页，与动态页历史/收藏 tab 一致。

### 检查更新
- **alpha 用户能收到更新的 alpha**（alpha.2）：`UpdateRepository.checkLatest` 改用 GitHub `/releases` 列表（含 prerelease）按 versionCode 取最大；稳定版/dev 用户只在稳定版里挑，alpha/beta/rc 用户在全部 release 里挑（能收新 alpha，也能毕业到新稳定版）。

### CI / 发布流程
- **alpha tag 标 `--prerelease`**（alpha.2）：`gh release create` 按 tag 含 `-` 判定 prerelease；「Delete old prereleases」minor 权重 1e4→1e5 与 `computeVersionCode` 三处统一，避免 patch≥10 跨 minor 时 prerelease 新旧顺序误判。

### 安装包
- `BiliMT-v1.1.2-arm64-v8a.apk`
- `BiliMT-v1.1.2-armeabi-v7a.apk`

## v1.1.1

v1.1.0-alpha.1 ~ alpha.6 稳定版汇总 + alpha 后续修复。本版聚焦动态页（Dynamic feed）体验完善与 PGC 番剧选集改进。

### 动态页
- **收藏 / 追番 tab**：动态页 tab 行新增「收藏」「追番」入口，复用现有收藏夹与追番基建。
- **动态卡片社交计数 + 长按操作菜单**（Phase A，alpha.2）：卡片展示点赞 / 评论 / 分享数；长按弹出操作面板（点赞 / 稍后再看 / 去 UP 主主页）。对照 BV 源码后自写 API（BV mobile 端这些均为 `notYetImplemented()` 桩，无可抄实现）。
- **类型过滤 pill 行**（Phase B，alpha.5）：顶部「全部 / 视频」胶囊 pill，默认「视频」，切换重载；网格 Up 落类型行、类型行 Up 回侧栏、Down 进网格。
- **网格 footer + 未读红点 + 收藏排序透传**（Phase C，alpha.5）：列表末尾 footer（加载中 / 没有更多了 / 加载失败 + 可聚焦重试）；侧栏 Dynamic 图标未读红点；`getFavoriteFolderVideos` 加 `order` 参数（默认 `mtime`，排序 pill UI 推迟）。
- **动态详情评论全屏页**（Phase D，alpha.6）：长按菜单「查看评论」进入全屏评论页，热门 / 最新排序、焦点驱动翻页，尾部 footer 复用 Phase C 模式；楼中楼二级回复本期仅显示回复数。

### PGC 番剧选集
- **选集弹窗每页 20 → 100**：抽出 `EPISODES_PER_PAGE = 100` 常量替换 4 处硬编码 `20`，绝大多数番剧一页搞定，不再翻 tab。
- **默认聚焦上次播放集**：用服务端 `user_status.progress.last_ep_id` 定位初始焦点，重新进入看过的番剧焦点直接停在上次那一集并滚动可见；无记录 / 找不到回退第 1 集正片。BV 源码只给对应集打进度徽标、未自动定位焦点，本版补强。

### 修复
- **`TvVideoGrid` footer 漏 `import Box`**：alpha.3 / alpha.4 编译失败根因，补齐导入（两个 tag 已被 CI 孤儿清理）。
- **`UserFeedScreen` 首个 `LaunchedEffect` 关闭**：避免重复加载副作用。
- **`UpdateRepository` versionCode 公式与 build.gradle 对齐**：应用内更新版本对比与构建期 versionCode 计算一致，稳定版 / prerelease 都能正确识别新旧关系。

### 安装包
- `BiliMT-v1.1.1-armeabi-v7a.apk`
- `BiliMT-v1.1.1-arm64-v8a.apk`

## v1.1.1-alpha.8

v1.1.1-alpha.7 后的修复：部分 PGC 番剧因 `is_drm=true` 被硬拦截起播即失败，现在对齐 BV 直接播返回的清晰 DASH。

### PGC 番剧播放
- **`is_drm` 不再拦截**：`parsePlaybackInfo` 原先在 PGC playurl 响应 `is_drm=true` 时抛 `PGC content requires DRM, which is not supported yet`，导致部分番剧起播即失败。对齐 BV：BV 也没有 Widevine、不请求 `drm_tech_type`/`from_client`，服务端对 `fnval` DASH 请求仍返回清晰流，`is_drm` 只是「该标题有 DRM 版本可用」的标志，BV 直接忽略它播 DASH。本应用 playurl 请求参数本就和 BV 一致（无 `drm_tech_type`/`from_client`），返回的也是清晰 DASH，故去掉该硬拦截、仅记 warning，让清晰 DASH 正常起播。若服务端真给加密流（理论不会）会在解码层失败，与 BV 行为一致。

## v1.1.1-alpha.7

v1.1.1-alpha.6 后的修复：追番 tab 去掉二次分区筛选行，直接显示卡片。

### 追番
- **去掉顶部二次分区筛选行**：`BangumiFollowContent` 原本在网格上方多一行 `BiliCapsuleTabRow`（番剧/影视 类型 + 全部/想看/在看/看过 状态两组 pill）做二次分区，与其它 tab 不一致。现删除该筛选行、对应 `filterFocusRequester` 与筛选 reload `LaunchedEffect`，直接显示卡片。`BangumiGrid` 上键 `onMoveUpFromFirstRow` 改回 `tabFocusRequester`（顶部 tab 行），与视频/综合/历史/收藏 tab 一致。保留 `selectedType=番剧 / selectedStatus=全部` 默认值供 API 调用（Bili follow 接口必须带 `type`，无「全部」），即显示所有状态的追番番剧。

## v1.1.1-alpha.6

v1.1.1-alpha.5 后的两个 UI 修复：PGC 上键非首行不再跳 tab + UGC 网格长按进 UP 主页。

### PGC 番剧
- **上键非首行不再直接跳顶部 tab**：`PgcCard.onPreviewKeyEvent` 的 `DirectionUp` 原先无条件 `onMoveUpToTab()`，非首行按上也跳 tab。新增 `isFirstRow`（`index < columns`），仅第一行上键回 tab，其它行返回 `false` 走默认焦点遍历上移一行，与右键/左键修法对称。`PgcScreen` 与 `PgcIndexScreen` 两处 `itemsIndexed` 一并传 `isFirstRow`。

### UGC 视频
- **推荐 / 搜索网格长按确认键进 UP 主页**：`TvVideoGrid` 早支持长按确认键调 `onCardLongPress`，但推荐 `RecommendScreen`、搜索 `SearchScreen` 之前没传，长按无反应。现补 `onCardLongPress = { video -> onOwnerSelected(video) }`，长按确认键直接进 UP 主主页，与动态页历史/收藏 tab 一致。`UpSpaceScreen` 本就在 UP 主页内，不加。

## v1.1.1-alpha.5

v1.1.1-alpha.4 后的对齐 BV 修复：PGC 番剧播放退出后「上次播放」记录现在能更新到服务端。

### PGC 番剧播放
- **播放进度上报带 PGC 字段（对齐 BV）**：`PlaybackRepository.reportProgress` 原先对 PGC 也只发 UGC heartbeat（`/x/click-interface/web/heartbeat`，仅 `bvid/cid/played_time/start_ts/csrf`），服务端不会把进度记到该季 `user_status.progress.last_ep_id/last_time`，退出后再进番剧页焦点仍停在上次的集。现在 PGC 时附 `type=4`、`epid`、`sid`、`sub_type`（= `season.type`，1番剧/2电影/3纪录/4国创/5电视剧/7综艺）、`aid`，服务端据此更新该季上次播放集。复用 BV Web 端同一个 heartbeat 端点，未启用仓内废弃的 `PgcHeartbeat` 常量。
- **`PlaybackRequest` 新增 `subType`**：`AppShell.onPlayEpisode` 传 `subType = season.type`；切集路径（自动续播下一集、选集面板切集）经 `copy(...)` 保留 `seasonId/subType`，仅覆盖 `epId/cid`，无需额外改动。
- **`reportProgressNow` 透传 PGC 字段**：`PlayerScreen.reportProgressNow` 从当前 `activeRequest` 取 `epId/seasonId/subType/aid` 一并下发，退出 / 暂停 / 切集 / 完成等所有上报点自动生效。
- **播放中周期 heartbeat（对齐 BV）**：新增 `LaunchedEffect`，播放 Ready 时每 15s（仅 `isPlaying` 时）发一次 heartbeat（`BiliMotion.PlayerHeartbeatIntervalMs`）。BV 同款机制：保证退出前服务端已是最新 `last_ep_id`，`finishPlayer` 退出时那发 best-effort heartbeat 即便被取消也不影响。`PgcSeasonScreen` 退出后本就会重挂载重拉 `getPgcSeasonInfo`，服务端已更新即可刷新上次播放集焦点。

## v1.1.1-alpha.4

v1.1.1-alpha.3 后的两个 UI 修正：追番卡片去掉分区行 + PGC 页左键只在最左列跳侧栏。

### 追番
- **卡片去掉分区行、标题完整显示**：追番 tab 卡片改用新增的 `VideoCardMode.Bangumi`，不再渲染第二行 `MetadataRow`（空头像 + `seasonTypeName` 分区标签如「影视/番剧」+ 日期，对追番数据基本无用），标题改为 `maxLines = 2` 直接在卡片里换行完整显示，不挂跑马灯也能看全。视频 / 综合 / 历史 / 收藏等 tab 卡片仍保持原两行布局不变。

### PGC 番剧
- **页面左键只在最左列跳侧栏**：`PgcCard.onPreviewKeyEvent` 原先对 `DirectionLeft` 无条件 `onMoveLeftToNav()`，导致非首列卡片按左也直接跳侧栏。改为新增 `isFirstColumn`（`index % columns == 0`），仅最左列跳侧栏，其它列返回 `false` 走默认焦点遍历切到左邻番剧卡，与右键行为对称。`PgcScreen` 与 `PgcIndexScreen`（索引/筛选页）共用 `PgcCard`，一并修正，`items` 改 `itemsIndexed` 拿 index。

## v1.1.1-alpha.3

v1.1.1-alpha.2 后的修正：☰ 选集按钮横滑不动 + 回退上轮误做的整行垂直 sticky。

### PGC 番剧详情页
- **☰ 选集按钮横滑不动**：`PgcEpisodeRow` 把 ☰「选集」按钮（点开 `PgcEpisodesDialog` 批量跳集）从 `LazyRow` 内移到外层 `Row` 的固定左栏，剧集卡片在右边 `LazyRow`（`weight 1f`）里独立横滑。左右滑卡片时 ☰ 按钮钉在行最左不动，随时可点开批量跳集弹窗，不用先滑回最左。正片行 + 各花絮 section 行共用此布局，一致生效。
- **回退上轮整行垂直 sticky**：alpha.2 误把正片选集整行做 `stickyHeader` 垂直置顶（方向和范围都错了），已回退为普通 `item` 随页面垂直滚动。
- 同步修正滚动到目标集的 index 偏移：☰ 按钮不再占 LazyRow item 0，`scrollToItem(focusIndex)` 去掉 +1。

## v1.1.1-alpha.2

v1.1.1-alpha.1 后的改进：PGC 选集行常驻 + alpha 用户检查更新能收到新 alpha + 两个 CI 修复。

### PGC 番剧详情页
- **正片选集行 sticky 置顶常驻**：`PgcSeasonScreen` 把正片选集行从 `LazyColumn` 普通 item 改成 `stickyHeader`，滚动简介/花絮时它始终钉在顶部可见，换集不用先滚回顶部找回选集行。外层套页面底色 `BiliColors.VideoBlack` 背景遮挡滚动内容。花絮 section 行保持普通 item 随内容滚动。
- 注：Compose BOM 2026.05.00（Foundation ≥1.8.0）里 `LazyListScope.stickyHeader` 已稳定为成员，无需 `@OptIn(ExperimentalFoundationApi)`。

### 检查更新
- **alpha 用户能收到更新的 alpha**：`UpdateRepository.checkLatest` 改用 GitHub `/releases` 列表（含 prerelease）按 versionCode 取最大者，取代只返回非 prerelease 的 `/releases/latest`。新增 `includePrereleases` 参数：稳定版/dev 用户只在稳定版里挑（不推 alpha），alpha/beta/rc 用户在全部 release 里挑（能收新 alpha，也能毕业到新稳定版）。`UpdateManager.refresh` 按安装版本 versionName 含 `-` 判定预发布用户。

### CI / 发布流程
- **alpha tag 标 `--prerelease`**：`gh release create` 按 tag 含 `-` 判定 prerelease 加 `--prerelease`，与「Delete old prereleases」稳定版判定一致。修复 alpha 在 GitHub 上显示为普通 release、且被 `/releases/latest` 当成最新发布推给稳定用户的 bug。
- **「Delete old prereleases」minor 权重 1e4→1e5**：与 build.gradle `computeVersionCode` 和 `UpdateRepository.parseTagVersion` 三处统一，避免 patch≥10 跨 minor 时 prerelease 新旧顺序误判。

## v1.1.1-alpha.1

v1.1.1 稳定版后的第一个 alpha。把动态页两行结构合并成一行：动态 tab 拆成「视频」「综合」两个一级 tab，删掉第二行的类型过滤 pill。

### 动态页
- **「动态」tab 拆成「视频 / 综合」两个一级 tab**：tab 行变为 视频 综合 历史 收藏 追番（5 个，`BiliCapsuleTabRow` 横滚）。「视频」= `type=video`（默认），「综合」= `type=all`。
- **删掉第二行类型过滤 pill**：原来「动态」tab 下方还有一行「全部 / 视频」pill，与本端只渲染 archive 视频动态的现实冲突（选「全部」非视频类型被 `fromDynamicItem` 丢弃，结果与「视频」几乎一致）。拆成一级 tab 后语义清晰，不再有"选了等于没选"的困惑。
- **状态独立**：`dynamic` state 拆成 `dynamicVideo` + `dynamicAll`，各自缓存（切 tab 不丢已加载内容）；`DynamicFeedUiState.selectedType` 删除，type 改由 tab 决定、加载函数外部传入。
- **焦点**：网格首行 Up 直接回 tab 行当前选中 pill（原先是回到第二行类型 pill）；tab 行 Down 进网格、Up/Left 回左侧栏。
- **文案**：新增 `nav_dynamic_video` / `nav_dynamic_all`，TW/HK 繁体「影片 / 綜合」；删掉无用的 `feed_type_all` / `feed_type_video`。
- **「综合」tab 预留**：当前与「视频」可见结果接近，作为后续专栏 / 番剧等多类型动态渲染的入口。

## v1.1.0

v1.0.13-alpha.8 ~ alpha.17 稳定版汇总。焦点/布局/分区设置全面对齐 BV。

### 焦点与导航
- **UGC/PGC 侧键进入先落顶部 tab**（alpha.8/11）：侧键进 UGC/PGC 焦点先落顶部分区 tab 行（选中那个 pill），不直接进网格，对齐动态/BV。Down 进内容、Up 回侧栏。
- **PGC tab 焦点即选中**（alpha.13）：焦点落某 PgcType tab 即选中、grid 切到它的内容，无需先 Enter。
- **PGC 全屏详情页/索引页按 Back 显示侧键**（alpha.9）：番剧/索引全屏 overlay 按 Back 关闭回带侧栏基页（含分集对话框/滤镜的嵌套 Back）。
- **UGC 分区显隐面板 Up/Down 修复**（alpha.10）：33 行面板显式 D-pad 纵向导航 + 滚入视野 + 排序后焦点跟随。
- **UP 主页起播返回焦点无法选中修复**（alpha.16）：从 UP 主页起播返回后焦点落回离开时那张卡片。

### 布局与样式
- **UGC/PGC/动态 上部 tab 样式统一**（alpha.11）：提取共享 `BiliCapsuleTabRow` + `BiliPillTab`（玻璃胶囊 pill），三页顶部 tab 视觉一致。
- **PGC 网格 5 列**（alpha.14）：主内容网格 + index 网格改 5 列（PGC 专用 `PgcGridColumns`），一屏约 5×2。
- **PGC 海报比例 3:4**（alpha.15）：`PgcCard`/季详情封面改固定 3:4（`PgcPosterAspect=0.75`），不拉伸海报，对齐 BV。

### 分区设置
- **UGC 新增分区显隐切换修复**（alpha.12）：24 个新 UGC 分区关不掉的 bug（前向兼容每次补回）经一次性迁移修复。
- **UGC 排序显示的排前面**（alpha.17）：`homeSectionsOrder` 维持 enabled-first 不变式（显示的分区排前、隐藏排后），toggle 即时重排 + 重启检测。

### 构建
- **`computeVersionCode` minor 权重 1e4→1e5**：使 v1.1.0 的 versionCode（1,100,000）高于 v1.0.13（1,013,000），避免 patch≥10 时 minor bump 反而降级。历史 v1.0.x 的 versionCode 不变（minor=0）。

## v1.1.0-alpha.6

动态详情页 + 评论(Phase D):长按菜单「查看评论」进入全屏评论页,热门/最新排序、焦点驱动翻页。

### 新增
- **评论 API**：新增 `BiliApiEndpoints.CommentReply`(`/x/v2/reply`,`pn` 分页),`UserFeedRepository.getComments(aid, page, sort)` + `Comment` 模型(`rpid/uname/avatar/mid/content/like/reply_count/ctime`)+ `fromComment` mapper,`VideoRepository.getComments` 代理。oid=视频 aid、type=1。
- **评论页 `CommentScreen`**：Dialog 全屏覆盖层。顶部标题 + 热门(sort=1)/最新(sort=0)排序 pill(复用 `BiliCapsuleTabRow`/`BiliPillTab`),切换排序重载首页。`LazyColumn` 评论项(头像/用户名/相对时间/正文/点赞数/回复数),焦点驱动翻页(聚焦到倒数第 3 项触发 `loadCommentsNextPage`),尾部 footer(加载中/没有更多了/失败+重试,复用 Phase C footer 模式)。空/失败/重试复用 `FeedStatusScreen`。Back 关闭 Dialog。楼中楼二级回复本期不展开,仅显示回复数。
- **菜单「查看评论」入口**：`BiliActionSheet` 在点赞前加「查看评论」项(`video.aid > 0` 才启用),`UserFeedScreen` 加 `onCommentSelected` 回调;AppShell 用 `commentRequest: CommentRequest?(aid,title)` 状态驱动(参照 `spaceRequest` 模式),渲染 `CommentScreen` 覆盖层。

### 已知待验(真机,无 BV 参照)
- 评论 API `/x/v2/reply` 是否需要 wbi 签名:若返回 code!=0(被风控),需改走 wbi 或 `/x/v2/reply/main` cursor。先按非 wbi GET 实现,真机抓包确认。
- 长按动态 → 菜单「查看评论」→ 全屏评论页打开;热门/最新切换重载;翻到底部加载更多;Back 关闭回动态页。
- 评论项 D-pad 上下移动、排序 pill 与列表间焦点切换正常。
- 仅视频动态有 aid 可进评论;无 aid 的菜单项置灰。

## v1.1.0-alpha.5

动态页体验完善(Phase C)+ 按类型过滤(Phase B)合并发布。(alpha.3/alpha.4 因 `TvVideoGrid` footer 漏 `import Box` 编译失败,tag 已被 CI 孤儿清理,本 alpha 修复并合并。)

### 修复
- **`TvVideoGrid` 补 `import androidx.compose.foundation.layout.Box`**：footer 的重试按钮用到 `Box` 但原文件未导入 Box,导致 alpha.3/alpha.4 编译失败(Unresolved reference 'Box' + 级联 @Composable 报错)。

### 新增(Phase C)
- **网格尾部 footer**：`TvVideoGrid` 在列表末尾追加 footer 项,展示「加载中… / 没有更多了 / 加载失败 + 重试」。`UserFeedState.Success` 已有的 `loadingMore/endReached/loadMoreError` 之前未渲染,现经 `GridFooterState` 透传到网格。失败态的重试按钮可聚焦,OK 触发 `onLoadMore` 重试;`moveFocus` 末行 Down 改为不消费,让默认焦点遍历落到 footer 重试按钮。
- **未读动态红点**：新增 `VideoRepository.getDynamicUnread()`(端点 `DynamicUnread`,读 `data.new_default`/`new`)。AppShell 在登录态/切 tab/手动刷新时各拉一次,`AppSidebar` 在 Dynamic 导航项右上角叠红点(`NavUnreadDotSize=8dp`),未读为 0 不显示。
- **收藏排序 order 透传**：`getFavoriteFolderVideos` 加 `order` 参数(默认 `mtime`),`FavoriteFeedUiState.currentOrder` 字段就位。本期无 UI 设置,默认 `mtime` 行为不变;排序 pill 行(最近收藏/最多播放)推迟到后续,因其焦点接线需真机调试。

### 新增(Phase B)
- **动态类型过滤 pill 行**：新建 `DynamicFeedContent` 包装器(仿 `FavoriteFeedContent`),在 Dynamic tab 网格上方加 `BiliCapsuleTabRow`(全部=all / 视频=video)。`DynamicFeedUiState.selectedType` 默认 `video`;切换 type → `loadDynamicFirstPage(forceRefresh=true)` 重载。`getDynamicFeed(type, offset)` 把 `type` 透传给 `/x/polymer/web-dynamic/v1/feed/all`(原来硬编码 `all`)。网格 `onMoveUpFromFirstRow` 改指类型 pill 行的 `typeFocusRequester`(与收藏夹 pill 行同一焦点模式)。
- **默认 type 从 `all` 改 `video`**：本端只渲染 archive 视频动态,`video` 是更干净的连续视频流(`all` 会把图文/专栏等类型也拉回但被 `fromDynamicItem` 丢弃,offset 有空耗)。

### 已知局限
- 非 archive 类型(图文/专栏/转发/番剧)的卡片渲染不在本期范围,「全部」与「视频」可见集合基本一致(差异仅在 `all` 模式下非视频动态占用 offset 槽位)。专栏/番剧动态渲染(番剧可复用项目已有 PGC 播放基建)见后续,需给 `VideoSummary` 加 `epid/seasonId` 并改卡片点击路由。

### 已知待验(真机)
- 翻到网格底部:footer 显示「加载中…」→ 加载完显示「没有更多了」;加载更多失败时显示「加载失败」+ 可聚焦重试按钮,OK 重试;末行 Down 落到重试按钮、Up 回末行卡片。
- 登录后侧栏 Dynamic 图标右上角红点(有未读动态时);切 Dynamic tab / 手动刷新后更新;无未读不显示。
- Dynamic tab 顶部 全部/视频 pill,默认「视频」;切换重载;网格 Up 落类型行、类型行 Up 回侧栏、Down 进网格。
- 网格 D-pad 焦点/翻页加载/焦点恢复未回归(footer 注入 + moveFocus 末行 Down 改动 + 类型 pill 行)。

## v1.1.0-alpha.2

动态页（Phase A）增强：卡片展示动态社交计数 + 长按操作菜单（点赞 / 稍后再看 / 去 UP 主主页）。对照 BV 源码后补齐动态页缺失的社交属性——BV mobile 端的点赞/评论/分享均为 `notYetImplemented()` 桩，无可抄实现，本次自写 API 调用。

### 新增
- **动态卡片展示点赞/评论计数**：`fromDynamicItem` 补取 `module_stat.like/comment/forward.count` 与 `id_str`、`archive.aid`；`VideoSummary` 加 `dynId/aid/likeCount/commentCount/forwardCount` 字段（其它来源默认 0，不影响推荐/历史/收藏卡片）。`VideoCard` 封面元数据行在播放/弹幕后追加点赞、评论计数（>0 才显示，自然仅动态卡可见），新增 `ic_video_like_count` / `ic_video_comment_count` 矢量图标。
- **长按操作菜单**：动态卡片长按 OK（≥500ms）从「直接进 UP 主主页」改为弹出 `BiliActionSheet` 模态菜单（D-pad 上下选、OK 确认、Back 关闭、首项自动聚焦）。菜单项：点赞、稍后再看、去 UP 主主页。历史/收藏 tab 长按仍直接进 UP 主主页（无动态 id/aid，保留原行为）。
- **点赞 API**：新增 `BiliApiEndpoints.DynamicLike`（`/x/polymer/web-dynamic/v1/like/like`），`UserFeedRepository.likeDynamic(dynId)` 走 `postFormJson`（`dyn_id`+`csrf`），命中后 toast 提示。
- **稍后再看 API**：新增 `BiliApiEndpoints.ToviewAdd`（`/x/v2/history/toview`），`UserFeedRepository.addToView(aid)`（`aid`+`csrf`）；动态 archive 的 `aid` 已在 mapper 取出，无 aid 时菜单项置灰。
- **未读动态端点**：新增 `BiliApiEndpoints.DynamicUnread` + `UserFeedRepository.getDynamicUnread()`（读 `data.new_default`/`new`），为 Phase C 红点功能铺路（本期 UI 暂未接入）。

### 已知待验（真机，BV 无参照）
- 动态点赞 web 端点 `like/like` 入参/返回形状（疑似切换型）：菜单点「点赞」后 toast 显示「已点赞」即调用成功，需真机确认是否真翻转点赞态（接口可能为切换型，重复点击会取消）。
- 稍后再看 `toview` 端点：点「稍后再看」后到 B 站「稍后再看」列表确认是否出现。
- 长按菜单 D-pad 焦点是否正常在菜单项间移动、Back 是否关闭、蒙层外点击是否关闭。
- 动态卡片点赞/评论计数是否正确显示（来自 `module_stat`）。
- 短按仍起播、头像点击仍进 UP 主主页、网格 D-pad 焦点/翻页加载未回归。

## v1.0.13

### 修复
- **PGC（番剧）播放黑屏——彻底修复**：经过 alpha.9–alpha.19 多轮调试，定位到真根因：PGC 季详情接口 `/pgc/view/web/season` 的 payload 包在根级 `result` 字段下（和 PGC playurl 一样，BV 的 `BiliResponse.getResponseData()` 也是 `data?:result`），而 `getSeasonInfo`/`getPgcVideoMetadata` 只读 `data` → 拿到 null → 季详情加载失败 → PGC 卡在季详情页「正在加载…」根本进不了播放器。修：两处都改成读 `data ?: result`。PGC 现在能正常加载季详情、进播放器播放。

### 改进（本轮 alpha 累积）
- **实时日志**（alpha.11/14）：常驻滚动 logcat 写 `logs_live.log`，上限 10MB 丢弃最旧，每行 flush；设置→日志可查看/分享，播放器诊断叠层实时滚动。
- **播放器日志叠层**（alpha.13–16）：开关开启后，播放器/季详情页把实时日志 + 内存态（state/step/请求信息）盖在画面上，黑屏时直接排查，不用退出。
- **PGC 起播超时兜底**（alpha.14）：HTTP 客户端加 `callTimeout(15s)`，launch 协程包 `withTimeoutOrNull(30s)`，季详情 fetch 包 `withTimeoutOrNull(20s)`——不再无限卡 Loading，超时跳 Failed。
- **PGC playurl SDR fnval + 排除杜比视界**（alpha.10）：PGC 用 SDR fnval，轨道选择排除 dvhe/未知 codec。
- **PGC playurl 用 MergingMediaSource**（alpha.12）：对齐 BV，绕开合成 DASH MPD 的 SegmentBase 拼接风险。
- **网络层 Referer 对齐 BV**（alpha.18）：`https://www.bilibili.com`（去尾斜杠）。

### 调试基础设施
- 季详情/播放器 fetch 异常不再被吞，错误码显示在叠层 `ERR:` 行 + 失败页。
- PGC 季详情 fetch 区分「真超时」/「返回空(data=null)」/「异常」三种失败模式。

## v1.0.13-alpha.17

### 新增
- **UGC 排序:显示的分区排前面**：分区排序设置里，设为「显示」(enabled)的分区排在前面、「隐藏」(disabled)的排在后面，各自保持相对顺序。在 `homeSectionsOrder` 上维持 enabled-first 不变式（stable partition）：`setHomeSectionsOrder` 持久化前 re-partition（▲/▼ 同组内换序正常，隐藏分区无法跨进显示区）；`setHomeSectionEnabled` toggle 后即时 re-partition（面板里关掉立即落到隐藏区、开了回到显示区）；新增 `ensureEnabledSectionsFirst()` 重启时检测排序（idempotent），AppShell `LaunchedEffect` 每次启动调一次。排序面板和首页 tab 行读 `homeSectionsOrder` 不改，持久化顺序满足 enabled-first 后两端自然显示对。

### 已知待验（真机）
- 设置→首页分区：显示的分区排上半、隐藏的排下半，各自相对顺序保留。
- 关掉一个显示分区 → 立即落到隐藏区；再开 → 回显示区上半末尾。
- ▲/▼ 在显示区内换序正常；隐藏区内换序正常；隐藏分区无法 ▲ 进显示区。
- 首页 tab 行只显示 enabled 分区，顺序与面板显示区一致。
- 重启 app：顺序仍 enabled-first（脏顺序启动时修好）。

## v1.0.13-alpha.16

### 修复
- **从 UP 主页起播返回后焦点无法选中**：从 UP 主页（`UpSpaceScreen`，`spaceOrigin == Content`）点视频卡片起播，播完返回时焦点悬空、无法选中。根因：播放期间 UpSpace overlay 被拆除，返回后可见层是 UpSpace 网格，但 `PlayerScreen.onBack` 无脑 arm 内容网格的 restore（`playbackFocusRestoreRequestKey`），从不 bump UpSpace 的 `spaceFocusRestoreRequestKey` → `TvVideoGrid` 的 restore effect（gated on key>0）早退 → 没人 `requestFocus()` → 焦点悬空。现 `PlayerScreen.onBack` 加 Content-origin 分支：`spaceRequest != null && spaceOrigin == Content` 时 `playbackRequest = null` + `spaceFocusRestoreRequestKey += 1`（arm UpSpace 网格 restore，落回离开时聚焦的卡片），跳过内容网格 restore。Player-origin 不动。

### 已知待验（真机）
- 内容页点 UP 主头像进 UP 主页；聚焦某张卡片（非首张，可滚到屏外）→ Enter 起播 → Back 返回 → 焦点落回离开时那张卡片（可选中、Enter 能再起播），不再「无法选中」。
- 离开时聚焦的卡片在屏外时，返回应自动滚到该行再聚焦。
- 从内容页直接起播（不经 UP 主页）返回仍正常恢复内容网格焦点（不回归）。
- 从玩家内开 UP 主页（Player-origin）再返回，行为不变（不回归）。

## v1.0.13-alpha.15

### 修复
- **PGC 海报比例修正为固定 3:4**：用户指出「核心在比例，番剧海报有固定比例」。`PgcCard` 封面（`PgcScreen`）和季详情封面（`PgcSeasonScreen`）原用 `aspectRatio(0.7f)`，不是 B 站番剧季海报的标准比例，会拉伸/裁切海报。加固定比例 token `PgcPosterAspect = 0.75f`（3:4，B 站真实海报比例 + 对齐 BV `SeasonCard`），两处改用它。`PgcCard` 被主内容网格和 index 网格共用，两网格海报都正。0.75 比 0.7 略矮（高度 1.333w vs 1.428w），5×2 布局更易容下 2 行。分集缩略图（16:9）不动。

### 已知待验（真机）
- PGC 主内容网格、index 网格的季海报显示为 3:4 竖图，不拉伸/不裁切（对比 0.7 时略偏长）。
- 季详情页顶部封面也是 3:4。
- 5 列布局下 2 行更易容下。
- 分集缩略图仍 16:9（不回归）。

## v1.0.13-alpha.14

### 改进
- **PGC 网格改 5 列（对齐 BV 密度，一屏约 5×2）**：PGC 两个网格（主内容季度卡片网格 `PgcScreen` PgcGrid、index 索引网格 `PgcIndexScreen`）原都用 `BiliSizing.VideoGridColumns = 4`（与 UGC 共用）。加 PGC 专用 `PgcGridColumns = 5` token，两个 PGC 网格改用 5 列，一屏约 5×2=10 张可见，对齐 BV 更密的网格风格。仅布局调整：cursor feed / index 分页无限滚不变，卡片 aspect（0.7）/间距/padding 不变。UGC/推荐网格仍 4 列、PGC 分集对话框仍 4 列（不回归）。

### 已知待验（真机）
- PGC 主内容网格、index 索引网格都 5 列；Down 无限滚加载不变；一屏约 10 张可见。
- UGC/推荐网格仍 4 列；PGC 分集对话框仍 4 列（不回归）。
- 若一屏不是约 2 行，可再调 `PgcCard` cover aspect（现 0.7）或网格 vertical spacing 微调。

## v1.0.13-alpha.13

### 修复
- **PGC 上部 tab 焦点即选中（对齐 UGC/BV）**：alpha.11 把 PGC 侧键进入改成先落顶部 tab 并统一到 `BiliPillTab`，但 PGC 的 PgcType pill 没传 `onFocused`，焦点落到非选中 tab 不切 `selectedTab`，下方 grid 仍显示原 tab 内容，必须先按 Enter 选中才能进对应内容（用户反馈「只有先选中才能进入下部主页」）。现给 PgcType pill 加 `onFocused = { onSelect(type) }`，对齐 UGC `onSectionFocused` / BV `TopNav` onFocus：焦点落某 PgcType tab 即选中、grid 切到它的内容，Down 直接进该 tab grid，无需先 Enter。侧键进入焦点落已选中 tab（`selected=true`），`onFocused` 不触发，无多余切换；index 按钮不加（Enter 才开 index 页）。

### 已知待验（真机）
- 侧键进 PGC → 焦点落选中 PgcType tab；按 Down 直接进该 tab grid（无需先 Enter）。
- tab 行 Right 移焦点到另一 PgcType tab → 该 tab 立即变选中、grid 切内容；再 Down 进该 tab grid。
- 快速 Left/Right 扫过多个 tab → 依次选中、grid 跟切（已访问不重载、未访问加载）。
- index 按钮：焦点移上去不自动开 index 页，Enter 才开；tab Up 回侧栏、grid Up 回 tab 不回归。

## v1.0.13-alpha.12

### 修复
- **UGC 新增分区显隐切换不生效**：设置→首页分区面板里，alpha.6 新增的 24 个 UGC 分区（鬼畜/影视/娱乐/…/神秘学）按 Enter 关不掉、chip 永远卡在"开"。根因：`AppSettingsStore` 读 `enabledHomeSections` 时每次都把这 24 个新 key 补成启用（前向兼容 `newlyAddedHomeSectionKeys` 缺失就补），导致 `setHomeSectionEnabled(section, false)` 从持久化集合 `remove` 一个本不在集合里的 key（no-op），下次发射又被补回。原 9 个老 key 不在该集合里，故切换正常。alpha.10 修的 Up/Down 导航不受影响。
  - 修法（一次性迁移）：加 `HomeSectionsUgcMigrationV1` 标志；读路径前向兼容改为仅迁移未跑时才补；新增 `ensureHomeSectionsMigration()` 把 24 个新 key 写进持久化启用集合 + 置标志，`AppShell` 首启 `LaunchedEffect` 调一次。迁移后持久化集合即真相，`remove` 找得到 key、写回不含该 key、下次发射不再补回 → 切换生效。升级路径不变（首启仍默认启用新分区）。

### 已知待验（真机）
- 把 24 个新分区之一（如 鬼畜/神秘学）按 Enter 关掉 → 立即变未选，离开设置回来仍禁用；再按 Enter 开 → 持久化。
- 老 9 个分区切换仍正常（不回归）。
- 首页 `RecommendHeader` tab 行只显示启用的分区；只剩 1 个启用时关不掉（守卫不变）。
- 从老版本升级 → 首启 24 个新分区仍默认启用（可见状态不变），之后可正常切换。

## v1.0.13-alpha.11

### 新增
- **PGC 入口侧键先进入上部 tab**：镜像 alpha.8 对 UGC 做的，侧键进 PGC 焦点现在落顶部分区 tab 行（选中的 PgcType pill），不落 grid 首项。`AppShell` hoist `pgcTabFocusRequester`（与 `pgcFocusRequester` 分离），`requestDestinationFocus(Pgc)` 指向它；`PgcScreen` 接收 `tabFocusRequester` + `onMoveDownFromTab`，`PgcTabRow` 把 requester 绑到**选中的 PgcType pill**（原来是 index 按钮）、加 Down→grid。冷启动 grid 焦点不变。

### 重构
- **UGC/PGC/动态 上部 tab 样式统一**：三页顶部 tab 之前各用一套样式（UGC 玻璃胶囊+40dp/19sp/3 层色；PGC/动态 裸 Row+15sp/cardSurface 底）。现提取 UGC 的胶囊样式为共享组件 `BiliCapsuleTabRow`（玻璃胶囊容器+可横滚 pill 行）+ `BiliPillTab`（pill 项：透明底、focused=accent 边框+微底色、3 层文字色 selected=accent/focused=textPrimary/resting=textSecondary、19sp Bold when selected/focused），置于 `ui/common/BiliCapsuleTab.kt`。`RecommendHeader`/`PgcTabRow`/`UserFeedTabRow` 三处改用共享组件，删各自的 `HomeSectionTab`/`BiliFocusableSurface` pill 重复。`BiliPillTab` 支持 Left/Up 逃逸 + Down→grid 可选 hook，各页保留原逃逸方向（UGC=Left 首项、PGC/动态=Up）。PGC 的 index 按钮现在作为普通 pill 进胶囊。项目未依赖 `androidx.tv:tv-material`，故手写复用 `LocalHomeColors`，不引 TV-Material3。

### 已知待验（真机）
- PGC 侧键进入：焦点落选中 PgcType pill；tab 按 Down 进 grid；grid 按 Up 回 tab；tab 按 Up 回侧栏。
- 三页顶部 tab 视觉一致：都套玻璃胶囊容器、pill 同高(40dp)同字号(19sp)同配色；UGC 33 tab 横滚、PGC 6 type+index、动态 2 tab 在胶囊内排布。
- 三页 tab 的 Left/Right 移动、逃逸回侧栏、Down 进内容行为不回归。

## v1.0.13-alpha.10

### 修复
- **UGC 分区显隐面板 Up/Down 失效**：设置 → 首页分区的显隐/排序面板（`SettingsHomeSectionsColumn`）原本只靠 Compose 默认空间焦点遍历做纵向导航——无 `FocusRequester`、无 Up/Down 键处理、无 scroll-into-view。alpha.6 把分区从 2 个扩到 33 个后 `LazyColumn` 要滚动，默认遍历在屏外行失效，表现为上下键无反应、31 个新增 UGC 分区够不着也滚不到。现把左侧设置列那套 D-pad 纵向导航模式（`SettingsFocus.kt`）套过来：
  - 每行 `FocusRequester` 按 `HomeSection` 枚举身份建（reorder 后仍稳定），挂到每行 chip。
  - Row 级 `onPreviewKeyEvent` 拦 Up/Down → `moveRowFocus`（`scrollItemIntoComfortableView` + `requestFocus`），屏外行自动滚入视野；Left/Right 放行（chip 的 Left 逃逸、▲/▼ 的左右默认遍历不变）。捕获相 Row 先于子节点，Up/Down 在 Row 拦掉。
  - 外包 `CompositionLocalProvider(LocalBringIntoViewSpec provides SettingsBringIntoViewSpec)`，`requestFocus` 也能把屏外行带入视野（双保险）。
  - ▲/▼ 排序后焦点跟随：swap 后重新滚到新位置并聚焦移动的行（枚举身份不变，requester 仍有效）。
- **编译修复**：`LocalBringIntoViewSpec` 是实验 foundation API，给 `SettingsHomeSectionsColumn` 加 `@OptIn(ExperimentalFoundationApi::class)`（同 `SettingsBehaviorColumn`）。

### 已知待验（真机）
- 设置 → 首页分区，Right 进面板，焦点落第一行 chip。
- 按 Down 逐行下移到第 33 行（神秘学），屏外行自动滚入视野；按 Up 反向回走。
- 任意新分区行 Enter 切换显隐；▲/▼ Enter 排序，焦点跟随移动的行到新位置；首页 `RecommendHeader` tab 顺序对应变化。
- chip 按 Left 回左侧设置列（不变）；▲/▼ 按 Left 仍走默认遍历到 chip/▲（不变）。

## v1.0.13-alpha.9

### 修复
- **PGC 全屏详情页按 Back 显示侧键**：点番剧进 `PgcSeasonScreen`（全屏 overlay，盖住侧栏）后，硬件 Back 之前不会关掉详情页，而是落到 shell 的 app-exit 逻辑弹「再按一次退出」toast —— 因为 `PgcSeasonScreen`/`PgcIndexScreen` 的 `onBack` 只绑在 D-pad 左/上键，没绑 Back 键。现给两个全屏 overlay 加 `BackHandler`（镜像 `UpSpaceScreen.kt:109` 同款模式）：Back 关掉 overlay → 回到带侧栏的 PGC 基页（即「显示侧键」）。
  - `PgcSeasonScreen`：`BackHandler { onBack() }` 无条件。分集 `PgcEpisodesDialog` 是独立 `Dialog` window，开时 Back 由对话框 window 消费（多页回当前分页标签 / 单页关对话框），不误关详情页；对话框关掉后 Back 才关详情页。
  - `PgcIndexScreen`：`BackHandler { if (showFilter) showFilter = false else onBack() }`。分类索引的滤镜 `PgcIndexFilterDialog` 是内嵌 `Box` 非独立 window，故须带分支——Back 先关滤镜，再按才关 index 页，否则滤镜开时 Back 会直接关掉整个 index 页。
  - shell 级 app-exit `BackHandler` 不动；overlay 的 BackHandler 后注册（LIFO 优先），overlay 开时 Back 走 overlay，关掉后才回 app-exit。

### 已知待验（真机）
- PGC 基页点番剧 → 全屏详情页；按 Back → 回带侧栏基页。
- 详情页开分集对话框时按 Back → 只关对话框（不关详情页）；再按 Back → 关详情页回基页。
- PGC 基页进 index（分类索引）→ 全屏；按 Back → 回带侧栏基页。
- index 页开滤镜时按 Back → 关滤镜（不关 index 页）；再按 Back → 关 index 页回基页。
- 所有 overlay 都关掉后（PGC 基页）按 Back → 走原 app-exit「再按一次退出」（不变）。

## v1.0.13-alpha.8

### 改进
- **UGC 侧键进入先落顶部分区 Tab（对齐动态）**：从侧栏「推荐/UGC」项进入时，焦点落在顶部分区 Tab 行（选中分区胶囊）而非直接进内容网格——把 alpha.5 给动态做的 `7750ccc` 范式移植到 Recommend。`AppShell` 新增 `recommendTabFocusRequester`（上提自 `RecommendScreen` 内部的 `selectedSectionFocusRequester`），`requestDestinationFocus(Recommend)` 指向它；`Recommend` 从 `usesGridFocusRestore` 移除，侧栏进入改走 pending → `requestDestinationFocus` → Tab 焦点路径。`HomeSectionTab` 新增 ↓ 键显式跳转：有 banner 落 banner、无 banner 落 grid 首项（原靠默认焦点遍历不可靠）。焦点链闭环：tab↓→banner(UGC)/grid(推荐热门)、banner↓→grid、grid↑→banner/tab、banner↑→tab、tab↑/左→侧栏。

### 保持不变
- 冷启动仍在 Recommend 时焦点落 grid（`InitialHomeCardFocusEffect` 未改）。
- 看完视频返回仍走 `playbackFocusRestore` 恢复到离开时的网格卡片。
- 副作用（与动态一致）：从 UP 主空间返回 Recommend 会落 Tab 而非原 grid 卡。

### 已知待验（真机）
- 冷启动：焦点仍在 grid 第一个卡片（不变）。
- 从侧栏切到动态/PGC 再按侧栏回 UGC：焦点落顶部分区 Tab，不落 grid。
- 已在 UGC（grid 有焦）时再按一次侧栏 UGC：焦点跳到分区 Tab。
- 分区 Tab 按 ↓：有 banner 落 banner、无 banner 落 grid 首行；banner 上按 ↓ 落 grid。
- Tab 按 ↑ 回侧栏；首个分区按 ← 回侧栏。
- 看完一个视频返回：仍回原 grid 卡片（播放返回路径未变）。

## v1.0.13-alpha.7

### 新增
- **PGC 选集批量跳转（对齐 BV）**：番剧/影视季详情的分集行原本只能用 D-pad 左右一张张滚动，长番（几百集）跳集极慢。现每行（正片 + 花絮/番外各板块）最前面加一个「选集」入口按钮，点击弹出分页选集对话框——每页 20 集，顶部 `P1-20 / P21-40 / …` 标签焦点驱动切换，下方 4 列封面网格选集起播。完全移植 BV `SeasonInfoScreen` 的 `SeasonEpisodesDialog` 范式（`SeasonInfoScreen.kt:663`），仅把 2 列放大为 4 列以利用 TV 屏宽。
- **焦点衔接**：对话框打开默认聚焦首个分页标签（多页时）或首集（单页时）；网格内按 Back 返回当前分页标签（每个标签独立 `FocusRequester`，回到的是离开时所在页而非首页）；单页时 Back 直接关闭。关闭对话框后焦点回到「选集」按钮。分集行首集左键不再拦截逃逸侧栏，而是自然落到前面的「选集」按钮；侧栏逃逸改由「选集」按钮（行首）承担，对齐 BV「首集左键→ViewModule 按钮」。
- **复用**：对话框网格直接复用 `PgcEpisodeButton`（新增 `fillMaxWidth` 参数使其在网格单元内撑满），播放仍走原 `onPlayEpisode(season, ep)`，播放器自行按 `seasonId` 重建整季播放列表，无需额外传集表。

### 已知待验（真机）
- 选集按钮在正片/各 section 行的显示与点击弹窗；分页标签 `P1-20/…` 文案与数量（ceil(集数/20)）。
- 多页：标签焦点切换应即时翻网格内容；Back 从网格回到当前页标签（不是首页）；左键从首集到选集按钮、选集按钮左键回侧栏（仅正片行）。
- 单页（≤20 集）：不显示标签行，打开直接进网格，Back 关闭。
- 长番（如 500+ 集）标签行可横向滚动并自动滚入聚焦标签。
- 复用 `PgcEpisodeButton` 在 4 列网格中宽度撑满、封面/标题展示正常。

## v1.0.13-alpha.6

### 重构
- **UGC 全量对齐 BV：31 个一级分区 + 顶部轮播 banner + 取消子分区**。原本混在首页 HomeSection Tab 行的 10 个 UGC 分区替换为 BV `UgcTypeV2` 的完整 31 个一级分区（动画/游戏/鬼畜/音乐/舞蹈/影视/娱乐/知识/科技数码/资讯/美食/小剧场/汽车/时尚美妆/体育运动/动物/Vlog/绘画/人工智能/家装房产/户外潮流/健身/手工/旅游出行/三农/亲子/健康/情感/生活兴趣/生活经验/神秘学），顺序按 BV `UgcTopNavItem` 枚举声明顺序。删掉番剧(13)/生活(160)——BV 31 里无此两项（番剧是 PGC、生活拆成 LifeJoy/LifeExperience/Vlog/Emotion 等）。
- **删子分区**：移除 `UgcSubPartition`/`UgcPartitionTree`、`UgcSubPartitionBar`/`Chip`、`activeSubTidBySection`/`selectSubPartition`/`regionTidOverride` 全套子分区数据/UI/路由；三套 strings 删 64 条 `ugc_sub_*`；`BiliTokens` 删子分区尺寸 token。
- **数据层走 feed/rcmd only**：UGC 分区统一走 `/x/web-interface/region/feed/rcmd?from_region=<BV tid>&display_id=<页号>`（BV 唯一接口），删 `dynamic/region` 回退与 `getRegionVideos`/`BiliApiEndpoints.Region`。未登录/失败返回空（app 登录门控，与动态/历史一致）。
- **轮播 banner**：每个 UGC 分区顶部加轮播（`/x/web-show/region/banner?region_id=<tid>`），单张封面自动轮播（获焦暂停）、左右键循环、OK 起播。banner `url` 经移植的 BV `AvBvConverter`(av→bv) 解析为 bvid，cid 由播放器经 `/x/web-interface/view` 解析。`UgcBannerCarousel` 放在原子分区胶囊行位置，仅 UGC 分区显示；焦点链 tab↓→banner→grid、grid↑→banner、banner↑→tab。
- **分区 Tab 行可滚动**：`RecommendHeader` 加 `horizontalScroll`，33 个分区（推荐/热门 + 31 UGC）可横向滚动，聚焦分区自动滚入视野。
- **前向兼容启用集合**：`AppSettingsStore` 读取持久化启用集合时，把本轮 24 个新增分区 key 默认补为启用，不影响用户此前显式禁用的旧分区。

### 已知待验（真机，需登录态）
- 33 个分区 Tab 可滚动、顺序与文案；切到 UGC 分区加载 feed/rcmd 网格。
- 轮播 banner 自动轮播/获焦暂停/左右循环/OK 起播（avid→bvid 转换正确性需重点验证，避免跳错视频）。
- 焦点衔接：tab↓→banner(UGC)/grid(推荐热门)、banner↓→grid、grid↑→banner/tab、banner↑→tab、tab↑→侧栏。
- 未登录 UGC 分区为空（feed/rcmd 无回退，预期）。
- 老用户升级后 24 个新分区默认出现且启用，已禁用的旧分区保持禁用。

## v1.0.13-alpha.5

### 改进
- **侧栏进入合并页焦点落顶部 Tab（对齐 BV）**：从侧栏「动态」项进入合并页时，焦点落在顶部 TabRow（动态/历史）的当前 Tab，而非直接进内容网格——对齐 BV `HomeContent` 从 Drawer 进 Home 焦点落 `TopNav` 的行为。`AppShell` 新增 `feedTabFocusRequester` 绑到选中 Tab 胶囊，`requestDestinationFocus(Dynamic)` 指向它；`Dynamic` 从 `usesGridFocusRestore` 移除，侧栏进入改走 pending → `requestDestinationFocus` → Tab 焦点路径。播放返回仍走 `playbackFocusRestore` 恢复到离开时的网格卡片（不变）。`UserFeedTabRow` 新增 ↓ 键进网格、↑ 键回侧栏，网格首行 ↑ 回 Tab（alpha.4 已加），D-pin 焦点衔接闭环。

### 已知待验（真机）
- 侧栏→合并页：焦点应落在顶部 Tab（动态），按 ↓ 进网格，网格 ↑ 回 Tab，Tab ↑ 回侧栏。
- 播放返回：焦点恢复到播放前那张卡片（不变）。

## v1.0.13-alpha.4

### 新增
- **动态 / 历史合并为单页，顶部 Tab 切换**：侧栏原本「动态」「历史」两个独立入口合并为一个「动态」入口，进入后顶部一行胶囊 Tab（动态 / 历史，默认动态）切换两种内容。合并后的 `UserFeedScreen` 复用 `PgcScreen` 的 `PgcTabRow` 胶囊范式与 `TvVideoGrid.onMoveUpFromFirstRow`，实现网格首行 ↑→顶部 Tab、Tab ↑→侧栏的 D-pad 焦点衔接。每个 Tab 各自保留独立的游标/卡片模式/加载文案：动态走 `x/polymer/web-dynamic/v1/feed/all`（`VideoCardMode.Dynamic`）、历史走 `x/web-interface/history/cursor`（`VideoCardMode.History`，带进度条/已看完 badge），历史 Tab 点卡片仍从历史位置续播（`forceStartPosition=true`），动态 Tab 从头播。切 Tab 用 `key(selectedTab)` 重建网格，内容保留在子 state（`loadedOnce` 守卫不重拉），焦点按各自 `focusedVideoIndex/Key` 恢复。删除 `AppDestination.History` 及其在 `AppShell` 的 focusRequester / state / manualRefreshKey / `when` 分支。

### 已知待验（真机，需登录态）
- 两个 Tab 的加载/分页/卡片展示、Tab 间切换焦点衔接、历史续播位置、未登录态登录提示文案需真机确认。
- 手动刷新（侧栏「动态」项已选中时再按一次）应刷新当前 Tab。

## v1.0.13-alpha.3

### 修复
- **主分区按 OK 不刷新**：`dynamic/region` 是确定性"最新"流，重载几乎不变（实测 `rid=1` 两次调用 9/10 bvid 相同），按 OK 重载视频不变。BV 的 `feed/rcmd` 是推荐流、重载出不同内容。主分区改走 BV 的 `region/feed/rcmd?from_region=<新父tid>`（动画 1005 / 影视 1001 / 游戏 1008 / 知识 1010 / 科技 1012 / 音乐 1003 / 舞蹈 1004 / 美食 1020，带 SESSDATA），重载出新鲜推荐；失败/未登录回退 `dynamic/region` 旧 tid 不阻断。番剧/生活 BV 新体系无对应 UGC 主分类（番剧是 PGC、生活被拆成 vlog/life_joy/emotion 等），留 null 继续走 `dynamic/region` 旧流（确定性重载，边缘已知）。
- **主分区焦点不切显示**：`autoConfirmOnFocus` 默认 false 时三处门控挡住，d-pad 焦点落主分区不切 `activeSectionKey`、显示停在上一分区。解耦：焦点落上就切显示（对齐 BV `TopNav.onSelectedChanged`），已加载秒切不重载、未加载才加载；OK 键仍走 `selectSection(forceRefresh=true)` 强制重载。
- **子分区回退 `dynamic/region`**：alpha.2 的 `4b7bca3` 把子分区误切到 `feed/rcmd?from_region=<旧子tid>`，feed/rcmd 不认旧 tid、返回同质推荐 → 子分区不刷新。回退到 `dynamic/region?rid=<旧子tid>`（实测各子分区返回不同内容：rid=24→MAD、rid=25→MMD，零重叠），切换子分区即刷新。

### 已知待验（真机，需登录态）
- `feed/rcmd?from_region=<新父tid>` 能否在登录态返回新鲜推荐流需真机确认；未登录已自动回退 `dynamic/region`（确定性流，不阻断）。
- 番剧/生活主分区按 OK 内容可能不变（走 `dynamic/region` 旧流，BV 新体系无对应 UGC 主分类）。

## v1.0.13-alpha.2

### 修复
- **UGC 子分区再次点击不刷新**：`selectSubPartition` 有个去重 guard——点击的子分区 tid 等于当前已选 tid 时直接 `return`，导致再次点同一个子分区胶囊不重载、视频不变。主分区 `onSectionSelected` 走 `selectSection(forceRefresh=true)` 无此 guard，子分区行为不一致。删掉 guard，子分区胶囊点击（含重复点击当前子分区）始终强制刷新，与主分区对齐。
- **UGC 子分区内容文不对题**：alpha.1 用子分区 tid 作 `rid` 请求 `/x/web-interface/dynamic/region`，但该接口对子分区 tid 过滤不可靠——实测 `rid=25`（标"动画→MMD·3D"）返回的是游戏区内容，`rid=47`/`rid=17` 也与标签对不上。改对齐 BV 源码：子分区走 `/x/web-interface/region/feed/rcmd?from_region=<tid>`（带 SESSDATA，无需 WBI 签名），主分区仍走 `dynamic/region`。
  - `BiliApiEndpoints` 新增 `RegionFeedRcmd`；`fromArchive` 兼容两种 archive 形状（`owner`/`pic` 与 `author`/`cover`，feed/rcmd 用后者且 author 无 face）。
  - `HomeVideoRepository` 新增 `getRegionFeedRcmdVideos`：子分区（`regionTidOverride != null`）走该接口；未登录（feed/rcmd 会 -400）或接口异常时回退 `dynamic/region`，不阻断浏览。

### 已知待验（真机）
- `region/feed/rcmd` 需登录态，未登录已自动回退 `dynamic/region`（仍是文不对题的旧行为，但不阻断）。登录态下子分区内容是否准确需真机确认。

## v1.0.13-alpha.1

### 新增
- **UGC 子分区导航**：每个 UGC 主分区（动画/番剧/影视/游戏/知识/科技/音乐/舞蹈/生活/美食）下方新增一行子分区胶囊，移植自 BV 源码 `PartitionUtil` 传统 tid 树——如动画→MAD·AMV / MMD·3D / 短片·手书·配音 / 手办·模玩 / 特摄 / 动漫杂谈 / 综合；游戏→单机 / 电竞 / 手游 / 网游 / 桌游棋牌 / GMV / 音游 / Mugen，共 10 主分区 63 子分区。选中子分区后用子分区 tid 作为 `rid` 请求 `/x/web-interface/dynamic/region`，复用现有接口、无需新端点。按主分区记忆选中子分区，切回时恢复；D-pad 焦点衔接：子分区行 ↑→主 Tab、↓→网格，网格 ↑→子分区行（Recommend/热门等无子分区时回退主 Tab）。新增 64 条 `ugc_sub_*` 字符串资源（简体 + 繁体两套）。

### 已知待验（真机）
- `dynamic/region?rid=<子tid>` 返回 `data.archives` 结构需真机确认；若某子分区显示空/报错，后续换 `/x/web-interface/region/dynamic` 或 app 端 `/x/v2/region/dynamic` 兜底（仅接口层一处改动，逻辑层不动）。

## v1.0.12

汇总 v1.0.11-alpha.1 ~ alpha.7 的改动，发布为稳定版 v1.0.12。

### 首页分区设置（新功能）
- 设置页新增「首页分区」入口：点击 toggle 显示/隐藏右侧面板；聚焦普通设置项时左侧列表占满全宽，面板不再常驻占用半屏。
- 分区面板改为竖向列表 + ▲▼ 上移/下移按钮，可自定义首页 tab 的**显隐**与**排列顺序**，顺序持久化到 DataStore（`home_sections_order`），首页 tab 按自定义顺序显示。
- 顺序与显隐数据分离，读取时对持久化顺序补齐缺失分区，前向兼容新增分区。

### 播放器退出卡死修复
- 播放中按返回，第二次退不出去：退出被 `saveProgress`（DataStore IO 异常未兜底）和 `reportProgress`（网络心跳）阻塞。改为先本地保存（`runCatching` 兜底）→ 立即退出 → 网络上报 best-effort 放退出之后，退出不再被存储/网络卡住。

### CDN 测速与起播优化
- **Auto 起播变快**：测速增加 `earlyReturn` 模式，第一个够好的候选一回来就返回，不再被死链 backupUrl 拖到 ~1s；`probeUrl` 改 `enqueue` + 可取消；video/audio 选优并行。
- **测速更诚实**：对话框顶部摘要行区分「接口耗时」与「CDN 首字节」，数字与体感对得上；测速走 `CdnSelector` 实际候选过滤，测完预热缓存，重开同视频跳过重复测速。
- 测速候选按 host 去重，结果行显示 CDN 友好名（官方/阿里云/Akamai/华为云）。
- 起播紧预算（连接/读取 1s、整体 1.5s），playurl 90s 内存缓存，复用同 bvid 元数据。
- 修测速编译错误（`CompletableDeferred` 桥接 OkHttp `enqueue`）、读超时误用 `ConnectTimeoutMs` 等参数问题。

### 首页缩略图
- 封面 `ContentScale` 改 `FillBounds`（对齐 BV 源码 + B 站 `1c` 后缀），不再切边丢画面。

### 设置页交互
- 「首页分区」「关于」入口改为 toggle：点一下显示右侧面板、再点一下隐藏。

### 安装包
- `BiliMT-v1.0.12-arm64-v8a.apk`
- `BiliMT-v1.0.12-armeabi-v7a.apk`

---

以下为 1.0.11 测试版（alpha）的逐版记录：

## v1.0.12-alpha.19

### 修复
- **PGC 季详情「返回空」**：alpha.18 报 `ERR: 返回空(data=null)`——请求成功（code=0）但 `data` 字段为 null。PGC playurl 的 payload 在根级 `result` 下（alpha.9 已修 `data?:result`），BV 的 `getResponseData()` 也是 `data?:result`。PGC 季详情 `/pgc/view/web/season` 同样把 payload 包在 `result` 下，而 `getSeasonInfo` 只读 `data` → 拿不到 → 返回空。`getSeasonInfo` 和 `getPgcVideoMetadata`（PlayerScreen 的 PGC metadata，同问题）都改成读 `data ?: result`。

## v1.0.12-alpha.18

### 改进
- **PGC 季详情对齐 BV + 抓原始响应定论**：alpha.17 加的 WBI 签名偏离了 BV（BV 的 `/pgc/view/web/season` 不签名），回退——PGC 季详情和 PGC playurl 恢复不签名（对齐 BV `getWebSeasonInfo`），Referer 去尾斜杠（`https://www.bilibili.com`）。同时加定论性诊断：`getSeasonInfo` 打印原始响应（code/message/hasData/keys，进实时日志→叠层）；修标签 bug——区分「真超时(HTTP 挂死)」「返回空(data=null)」「异常(含 code)」，不再把返回 null 误标成超时。装上后看叠层 `ERR:` 行 + 日志 `pgc season raw:` 行即可定论 BV 对齐请求的真实结果。

## v1.0.12-alpha.17

### 修复
- **PGC 季详情 fetch 失败（真根因）**：alpha.16 诊断叠层揭示 PGC 卡在 PgcSeasonScreen 的季详情 fetch（`/pgc/view/web/season`，state=失败），根本没到 PlayerScreen——前几轮 PlayerScreen 修复全用不上。猜测 2026-01 B 站关停 API 文档后收紧了 PGC 端点（可能要 w_rid）。给 PGC 季详情和 PGC playurl 都加了 WBI 签名（与 UGC 一致）；并捕获 fetch 异常（BiliApiCodeException 含 code、HTTP status）显示在诊断叠层 `ERR:` 行和失败页，不再被吞。仍失败时能看到真实错误码。

## v1.0.12-alpha.16

### 改进
- **PGC 叠层不渲染决定性诊断**：用户确认 UGC 有叠层、PGC 完全没叠层（连彩色字也没有），同一开关同一 PlayerScreen 按代码不可能——需设备级诊断。PlayerScreen 加内联 DEBUG 行（亮粉底黑字，toggle 开时显示 `isPgc/epId/seasonId/cid/state/step`，放早子节点不走叠层子组合）；叠层背景改不透明深灰+亮粉边框（排除黑底不可见）。PgcSeasonScreen fetch 包 `withTimeoutOrNull(20s)`（不再永远「正在加载…」）并加季详情诊断叠层。用于定位 PGC 到底卡在哪、为何叠层不显示。

## v1.0.12-alpha.15

### 改进
- **PGC 日志叠层改为内存态诊断**：用户反馈 UGC 叠层有日志、PGC 叠层只有「正在加载」没日志。说明叠层/logcat/写入都正常，PGC 是 launch 协程没跑到日志或没运行，靠 logcat 文件分不清。叠层头部现在直接显示**内存态**（不依赖 logcat）：「● 叠层工作中」+ 请求信息（isPgc/epId/seasonId/cid/bvid）+ 状态（Loading/Failed/Ready）+ 当前步骤（metadata/playurl/cdn/prepare）+ 实时日志大小，下方仍保留日志尾部。PGC 卡死时叠层一定有内容，一眼看出卡在哪步、是否识别为 PGC。

## v1.0.12-alpha.14

### 修复
- **PGC 卡在「正在加载」+ 日志叠层不显示**：用户反馈 alpha.13 PGC 黑屏实际是卡在 Loading（不是 Ready），launch 协程没走到 `prepare()`；且打开日志叠层后没有日志。根因：HTTP 客户端只有 readTimeout（按每次 read 重置），慢 drip 服务器能让 `getPlaybackInfo` 永不返回 → 无限 Loading；实时日志写者每 20 行才 flush，稀疏日志不落盘 → 叠层读空；叠层还被 `request.isPgc` 门控。修：
  - HTTP 客户端加 `callTimeout(15s)`，cap 整个调用含 body 读取，治慢 drip 无限挂死。
  - launch 协程包 `withTimeoutOrNull(30s)`，超时跳 Failed「起播超时」，不再永远 Loading；加 `launch step: metadata/playurl/cdn/prepare` 步骤日志，叠层能看出卡哪步。
  - 实时日志改为每行 flush（size 检查每 200 行），稀疏日志立即落盘。
  - 日志叠层去掉 `request.isPgc` 门控（开关开即显示），空时显示提示行。

## v1.0.12-alpha.13

### 新增
- **PGC 黑屏日志叠层**：PGC 黑屏后退出看日志太痛苦，新增「播放器日志叠层」开关（设置→系统设置，列表最底部，默认关）。打开后 PGC 播放时把实时日志尾部直接盖在黑屏上——半透明黑底、等宽小字、每秒刷新、自动滚到底、ERROR/WARN/DEBUG 分色，直接在黑屏上看到 `playurl pgc selected=xxx` 和 ExoPlayer 错误，不用退出。仅 PGC 显示，UGC 不受影响；复用 alpha.11 的常驻实时日志。

## v1.0.12-alpha.12

### 修复
- **PGC 番剧播放黑屏（第三轮）**：联网调研 + BV 源码对比发现，BV 用 `MergingMediaSource(ProgressiveMediaSource×2)` 直接喂视频+音频两条 progressive fMP4 流，而本应用自己拼合成 DASH MPD（`<SegmentBase indexRange/Initialization>`）喂 `DashMediaSource`。UGC 上合成 MPD 跑得通，但 PGC 一直黑屏（状态停 `Ready`、ExoPlayer 不出帧、无 `onPlayerError`），疑似合成 MPD 对 PGC 某字段拼错。现 PGC 改为与 BV 一致的 `MergingMediaSource`，绕开整层合成 MPD 风险；UGC 维持原合成 MPD 不动。

## v1.0.12-alpha.11

### 新增
- **实时日志（常驻滚动）**：应用启动即常驻一个 logcat 进程，持续把日志写入 `logs_live.log`，**上限 10MB，超过自动裁掉最旧部分**（保留较新 9MB，按行对齐）。跨重启累积——PGC 黑屏等问题发生时日志已在盘上，不用再手动开始/停止录制，也不用在黑屏里挣扎退出。日志列表顶部可见「实时」条目（带实时大小），点开查看（大文件只读尾部 2MB 防 OOM，底部「刷新」按钮可重读尾部），可分享。便于定位 PGC 黑屏等问题的 `BiliMT:Playback` 日志。

## v1.0.12-alpha.10

### 修复
- **PGC 番剧播放黑屏（第二轮）**：alpha.9 修复了 playurl 响应解析，但 PGC 仍黑屏。进一步分析返回键行为确认状态停在 `Ready`（parse 成功、`prepare()` 已跑）但 ExoPlayer 不出视频帧。根因：PGC 固定 `fnval=4048` 会请求 HDR/杜比视界/8K/杜比音轨，服务端给大会员返回顶部 HDR/杜比视界清晰度，而设备（编解码探测只覆盖 avc/hevc/av01）渲染不了 → 黑屏无 `onPlayerError`；`isH265` 又把杜比视界 `dvhe` 误判成可解 H.265，manifest 只剩不可解视频轨道。现 PGC 改用与 UGC 一致的 SDR `fnval`（仅 DASH+H265+AV1），并排除杜比视界/未知 codec 轨道。同时增强 `playurl` 日志，打印选中轨道原始 codec，便于后续定位。

## v1.0.12-alpha.9

### 修复
- **PGC 番剧播放黑屏**：对比 BV 源码定位到根因——`/pgc/player/web/playurl` v1 的响应把整个 payload 包在根级 `result` 对象下（其内层 `result` 才是 `"suee"`），而非 UGC 接口的 `data`。原代码固定从 `data` 读取，PGC 响应无 `data` 字段，导致 dash 轨道永远为空、起播直接进入 `Failed(empty_tracks)` 黑屏。现对齐 BV 的 `BiliResponse.getResponseData()`，改为 `data ?: result` 回退，PGC 终于能正确取到 dash 视音频轨道并起播。同时放宽 `result` 字符串校验，接受 `suee`/`success` 两种取值，避免误杀。

## v1.0.12-alpha.8

### 改进
- **日志查看器内嵌到右侧面板**：选中日志文件后不再弹窗，而是直接在设置页右侧面板里显示内容，退出查看即返回文件列表，焦点保持在设置页内。
- **修复日志查看焦点问题**：日志内容区域可独立响应遥控器上下键翻行、PageUp/PageDown 翻页、Home/End 跳顶底，按左键可返回「返回」按钮。

## v1.0.12-alpha.7

### 修复
- **撤销跨线程 prepare**：alpha.6 把 `player.prepare()` 放到 `Dispatchers.IO` 执行，但 ExoPlayer 在主线程创建，跨线程调用会抛 `IllegalStateException`，导致 UGC 和 PGC 都起播失败。已还原为在主线程调用 `prepare()`，同时保留强退逻辑。
- **保留 PGC 黑屏强制退出**：起播过程中（`PlayerScreenState.Loading`）按返回键仍会强制取消起播协程、释放 ExoPlayer 并退出播放页。

## v1.0.12-alpha.6

### 修复
- **PGC 黑屏时无法返回**：起播过程中（`PlayerScreenState.Loading`）按返回键现在会强制取消起播协程、释放 ExoPlayer 并退出播放页，避免 PGC playurl/prepare 阻塞导致 UI 卡死、返回无响应。
- **ExoPlayer prepare 不再阻塞主线程**：`player.prepare()` 改到 `Dispatchers.IO` 执行，降低起播阶段 UI 假死概率。

## v1.0.12-alpha.5

### 新增 / 改进
- **日志录制模式**：手动日志从「一键导出」改为「开始录制 → 复现问题 → 停止录制」的完整流程，能抓到问题发生时的实时 logcat。
- **日志查看器强化**：
  - 完整加载整个日志文件，不再限制 500 行预览。
  - 显示当前可见行范围（如 `当前 1-18 / 12345 行`）。
  - 支持 PageUp/PageDown 翻页（每次 20 行），Home/End 跳转顶部/底部。
  - 按日志级别高亮：ERROR/FATAL 粉色、WARN 绿色、DEBUG 浅灰。

## v1.0.12-alpha.4

### 新增
- **日志系统**：对比 BV 源码引入 `kotlin-logging` + `slf4j-handroid`，崩溃时自动抓取 logcat 保存到应用私有目录。
- **设置页日志入口**：设置页 → 系统设置 → 日志，可列出崩溃/手动日志文件，查看前 500 行内容，或通过系统分享导出日志文件。
- **手动导出日志**：点击「导出当前日志」可即时生成一份 `logs_manual_*.log` 并刷新列表。

## v1.0.12-alpha.3

### 修复
- **PGC 播放仍黑屏（第二轮）**：进一步对齐 BV 的 PGC playurl 请求参数。
  - `fnval` 改为固定 `4048`（BV 同款完整 DASH 能力集），替代原先按 codec 能力动态计算的 `16/80/1040/1104`。
  - 移除 BiliTVNative 自己添加的 `from_client=bilibili-web` 和 `support_multi_audio=true`；这两个参数可能让 B站返回 Web DRM 流或当前播放器无法处理的格式。
  - 增加 PGC 响应关键字段校验：`type` 非 DASH、`is_drm=true`、`is_preview=1`、`result` 异常时直接给出明确错误提示，不再黑屏 silent fail。
  - 增强 ExoPlayer 错误/状态日志，便于后续真机抓 logcat 定位。

## v1.0.12-alpha.2

### 修复
- **PGC 播放黑屏**：对比 BV 源码后发现 `/pgc/player/web/playurl` 的 Cookie 缺少 `DedeUserID`，导致服务端身份校验不通过、返回不可播放的流。`BiliPlaybackHeaders` 现在会携带 `mid`，PGC playurl 的 Cookie 与 UGC 对齐为 `SESSDATA=xxx;DedeUserID=xxx`。

## v1.0.12-alpha.1

### 新增完整 PGC（番剧/影视）
参照 BV 源码把 PGC 剧集体系移植到 BiliTVNative（按本项目 Compose 状态式导航 + Repository 范式改写，不引入 Koin/Activity）。五层闭环：

- **侧边栏「影视」入口**：`AppDestination.Pgc` + 图标 + 文案。
- **6 分区 feed**：番剧/国创/电影/纪录片/电视剧/综艺。番剧国创走 v3 feed（`/pgc/page/web/v3/feed`），其余走 v1 feed；cursor 分页，焦点近底自动加载。
- **索引筛选页**：6 列网格 + 13 维度筛选（排序/方向/类型/配音/地区/状态/版权/付费/季度/出品/年份/发布时间/风格），各维度按分区可用子集暴露；筛选变化清空重载。
- **季详情页**：封面/标题/类型/简介 + 正片分集行 + 花絮 section 行 + 多季选择器（切季重载）。
- **剧集播放**：选集构造 `PlaybackRequest(epId/cid/seasonId/bvid/aid)`，`PlaybackRepository` 走 `/pgc/player/web/playurl`（带 referer/SESSDATA），dash 解析复用；播放器选集面板列出全 ep、连播到下集、带 progress 续播起点。

数据层：`PgcType/PgcSummary/PgcEpisode/PgcSeason/PgcSection` 模型 + `PgcVideoRepository`（getFeed/getSeasonInfo/getPgcIndex）+ `PgcMappers` 手写 JSON 解析。

### v1 简化 / 已知项
- 未做顶部 carousel 轮播、追番/关注、新番时间线表。
- PGC 进度上报心跳暂用 UGC heartbeat（服务端可能不记 PGC 进度，本地 progressStore 仍记）。
- PGC feed/index/season 未 WBI 签名（对齐 BV 旧版）；若 B 站现强制 w_rid，运行时会报错，需真机验证后补签名。
- 焦点/滚动润色较朴素（用 LazyVerticalGrid，未用 TvVideoGrid 行滚动动画）。
- 云编译只保证构建通过，运行时正确性需真机验证。

## v1.0.11-alpha.7

### 设置入口 toggle + 首页分区点击修复
- **首页分区入口点击无反应修复**:上一版入口行的 `onClick` 是空,确认键/点击啥也不做(关于入口因有 `onAboutSelected` 才正常)。补上 `onHomeSectionsSelected` 回调,行为与关于对齐。
- **两个入口都改成 toggle**:「首页分区」和「关于」入口现在点一下显示右侧面板、再点一下隐藏,由 `rightPanel` 状态承载,本次设置页会话内持久。
- 叠加上一版「右侧面板无内容时不占位」,现在聚焦普通设置项时左侧列表占满全宽,点击入口才出现对应面板。

## v1.0.11-alpha.6

### 右侧面板无内容时不占位
上一版把分区面板改成按需进入后,聚焦普通设置项时右侧虽然不显示面板,但仍保留一个空 `Box` 占着 `weight(1f)`,导致右侧半屏留白、左侧列表被压成一半宽度。改为 `None` 时不渲染任何子项,左侧设置列表占满全宽;聚焦「首页分区」/「关于」时面板才出现、左侧收窄。顺手清理了不再使用的 `SettingsEmptyRightPanel`。

## v1.0.11-alpha.5

### 首页分区设置：按需进入 + 可排序
- **分区面板不再常驻右侧**：原来调任何设置项时右侧都占着分区面板,既浪费空间又易误触。改为左侧列表新增「首页分区」入口,聚焦/点击它时右侧才显示分区面板,其余设置项右侧留空。
- **支持调整分区顺序**：分区面板由固定网格改为竖向列表,每行 = 分区名(确认键切显隐)+ ▲/▼ 上移下移按钮,边界行按钮自动禁用。顺序写入 DataStore(`home_sections_order`),首页 tab 按自定义顺序过滤显示。
- 数据模型分离「顺序」与「显隐」:`homeSectionsOrder: List<HomeSection>` 控制排列,`enabledHomeSections: Set<HomeSection>` 控制显隐,二者独立。读取时对持久化顺序补齐缺失分区,前向兼容新增分区。

## v1.0.11-alpha.4

### 修复播放中无法退出
播放时按返回,第一次弹"再按一次退出"toast,第二次却退不出去。根因是 `finishPlayer` 把 `onBack()` 排在 `saveAndReportProgressNow()` 之后:
- `saveProgressNow()` → DataStore.edit 可抛 `IOException`(未兜底),一旦抛出 `onBack()` 永不执行,PlayerScreen 卡死;
- `reportProgressNow()` → 网络心跳 POST,suspend 到完成/超时,慢网下 `onBack()` 被卡数秒,看起来"没反应"。

改为:先本地 save(快、`runCatching` 兜底)→ 立即 `onBack()` 退出 → 网络 `reportProgressNow` best-effort 放退出之后。退出不再被存储/网络阻塞,进度仍保存,完成态上报逻辑保留。

## v1.0.11-alpha.3

### 测速修复与展示改进
- 修编译错误(`suspendCancellableCoroutine` 的 `resume`/`resumeWithException` 在本 kotlinx 版本报错):`probeUrl` 改用 `CompletableDeferred` 桥接 OkHttp `enqueue`;`measureAll` 的 `async` 用 `coroutineScope` 包住;`measureEarly` 用显式 `jobs.forEach { it.cancel() }` 取代 `cancelChildren`。
- 测速候选按 **host 去重**(原来按完整 URL 去重),每 host 只测一个代表 URL,不再出现同一 host 多行结果不同;6 个探测名额也能覆盖更多不同 host。
- `applyMeasurements` 改按 host 匹配,host 去重后缓存预热仍然正确(取本 track 自己在该 host 的签名 URL)。
- 测速结果行显示从原始 host 换成 **CDN 友好名**(官方/阿里云/Akamai/华为云),未识别 host 回退原始 host。

## v1.0.11-alpha.2

### Auto 起播变快
上一版把起播路径测速总超时从 4s 降到 1.5s,但没根治"Auto 慢于指定 CDN"——根因是测速等**所有**候选 probe 结束才返回,winner 83ms 回来了也会被一个死链 backupUrl 拖到 ~1s。

- `CdnSpeedTester.measure` 增加 `earlyReturn` 模式:第一个够好的候选一回来就返回,顺带带走已完成的作 fallback,其余取消。起播路径用 `earlyReturn=true`,设置页测速仍看完整排名。
- `probeUrl` 从阻塞 `execute()` 改成 `enqueue` + `suspendCancellableCoroutine`,协程取消现在真能 abort 卡在 connect 的死链探测。
- video/audio 两次 CDN 选优改并行(`coroutineScope { async }`),省一次串行等待。

### 首页缩略图不再切边
对照 BV 源码:BV 用 `ContentScale.FillBounds` + B 站 `1c` URL 后缀(服务端已强制裁成精确 16:9),不丢画面;这边原来用 `Crop` + `Precision.INEXACT`,解码位图比例略偏就被切边。封面改为 `FillBounds`,与 BV 一致。

## v1.0.11-alpha.1

### 测速更诚实
设置页测速显示 23ms，但实际打开仍要好几秒——因为 23ms 只量了 CDN 最后一跳的首字节时间，真正吃掉几秒的环节（接口解析、起播选优、缓冲）测速根本没覆盖。本轮让数字与体感对得上：

- 对话框顶部新增摘要行 `接口解析 Xms · CDN 首字节 Yms（接口耗时不在 CDN 测速内）`，直接告诉用户几秒花在接口、23ms 花在 CDN。
- 测速改走 `CdnSelector` 的候选过滤（`CdnRewriter` + `isEligibleCandidate`），与播放器实际使用的主机完全一致；非 Auto 偏好下不再给「播放器根本不会用」的主机打高分。
- 测速完成后预热 `CdnSelector` 缓存，下一次打开同一视频直接命中缓存，跳过起播路径的重复测速。

### 减少打开耗时
- 起播路径 Auto 选优改用紧预算（连接/读取 1s，整体 1.5s），坏 CDN 不再阻塞首帧 4s，测空自动回退 `baseUrl + backupUrls`。
- `PlaybackRepository` 为 playurl 解析增加 90s 内存缓存，90s 内重开同一视频或剧集来回切，跳过 1–3s 的 `api.bilibili.com` 往返。
- 起播时若已有同 bvid 元数据则复用，重试 / 切码率 / 切清晰度时省掉 view 接口往返。

### 修复
- `CdnSpeedTester` 读取超时误用 `ConnectTimeoutMs`（2s）而非声明的 `ProbeReadTimeoutMs`（3s），已修正并参数化为 `MeasureOptions.Dialog / Open` 两套预设。

## v1.0.10

验证 release notes 自动生成

## v1.0.9

### 新增与改进

#### 1. 设置内网络测速
设置页 → 播放设置新增"网络测速"入口，复用播放时的 CDN 测速能力：

- 以最后一次播放的视频为样本，取其 playurl 返回的 CDN 候选（baseUrl + backupUrls）并发探测。
- 弹窗按综合评分降序列出节点：排名、节点 host、首字节时间、下载速度（自动切换 KB/s 与 MB/s），并给最快的节点加"最快"标记与高亮。
- 无播放历史时提示先播放任意视频；测速失败或超时给出对应提示。
- 测出最快节点后，可在"CDN 线路"中手动指定对应提供商。

#### 2. CDN 自动测速择优化
`CdnSpeedTester` 的探测策略调整，"自动"模式选 CDN 更快更稳：

- 每个候选独立超时（连接/读取 2s），不再用单一总超时卡住所有候选。
- 只采纳 2s 内返回的结果，整体 4s 超时兜底；移除固定延迟，直接 await 结果。
- 降低读取超时到 2s，避免单个慢节点拖累整体择优。

### 修复
- 搜索、动态、历史视频卡片点击 UP 主头像无响应：补全 `onOwnerSelected` 回调链（Search / Dynamic / History / SearchResultsView）。
- UP 主主页"取消关注"确认对话框按钮焦点穿透：为对话框按钮加 `focusProperties`，避免焦点落到下层。

### CI / 发布流程
- 改用 `gh release create --generate-notes` 生成 GitHub Release 说明，替换原来的 softprops action，发布说明更可控。

### 安装包
- `BiliMT-v1.0.9-armeabi-v7a.apk`
- `BiliMT-v1.0.9-arm64-v8a.apk`

## v1.0.8

### 新增与改进

#### 1. UP 主主页
- 播放器侧栏「查看主页」入口;首页视频卡片长按 OK / 点击 UP 主名字进入。
- 展示头像、昵称、等级、签名、粉丝/关注数、认证信息。
- 「最新发布」/「最热门」排序,自动翻页。
- 关注 / 取消关注(含确认弹窗)。

### 修复
- CDN 自动切换卡死问题。
- 空间接口风控适配。

### CI / 发布流程
- 发布前自动清理孤立 tag。
- 稳定版发布时自动删除旧 prerelease。

## v1.0.7

### 新增与改进

#### 1. 应用内更新（程序更新）
设置页 → 系统设置 → 程序更新现在提供完整的手动更新流程：

- **当前版本展示**：单独显示已安装的版本号和 versionCode。
- **检查更新**：手动向 GitHub Releases 发起一次版本检查，支持稳定版（`v1.0.x`）和 prerelease（`v1.0.x-alpha.N`）。
- **下载更新**：发现新版本后可直接下载 APK；下载过程显示实时进度（百分比 + 已下载 / 总大小）。
- **安装并重启**：下载完成后通过系统安装器安装 APK。
- **查看发布说明**：在浏览器中打开对应 GitHub Release 页面。
- 版本对比统一走 tag 解析后的 `versionCode`，稳定版和 prerelease 都能正确识别新旧关系。

#### 2. CI / 发布流程改进
- **按 ABI 构建 release APK**：打 tag 时 CI 会为 `armeabi-v7a` 和 `arm64-v8a` 分别产出 APK，文件名包含 ABI 后缀。
- **版本号由 tag 自动推导**：无需手动修改 `app/build.gradle.kts`，CI 直接传入 `github.ref_name`。
- **发布稳定版时清理旧 prerelease**：推送非 prerelease tag（如 `v1.0.7`）时，会自动删除所有 versionCode 更低的 prerelease Release，只保留历史稳定版。
- **仅保留最近 10 次 workflow run**：每次构建完成后自动删除更早的 Actions 运行记录，避免仓库运行记录无限增长。

#### 3. 关于页面
- 项目地址二维码和链接从上游 `Hyper-Beast/BiliTVNative` 切换到当前项目 `urbanescavenger/BiliMT`。
- 三种语言的简介文案同步更新，明确 BiliMT 基于 BiliTVNative 继续开发，并涵盖播放稳定性、焦点、弹幕、视觉质感与多硬件档位流畅度等关注点。

### 安装包
- `BiliMT-v1.0.7-armeabi-v7a.apk`
- `BiliMT-v1.0.7-arm64-v8a.apk`

## 目录

- [v3.0.7](#v307)
- [v3.0.7-alpha.16](#v307-alpha16)
- [v3.0.7-alpha.15](#v307-alpha15)
- [v3.0.7-alpha.14](#v307-alpha14)
- [v3.0.7-alpha.13](#v307-alpha13)
- [v3.0.7-alpha.12](#v307-alpha12)
- [v3.0.7-alpha.11](#v307-alpha11)
- [v3.0.7-alpha.10](#v307-alpha10)
- [v3.0.7-alpha.9](#v307-alpha9)
- [v3.0.7-alpha.8](#v307-alpha8)
- [v3.0.7-alpha.7](#v307-alpha7)
- [v3.0.7-alpha.6](#v307-alpha6)
- [v3.0.7-alpha.5](#v307-alpha5)
- [v3.0.7-alpha.4](#v307-alpha4)
- [v3.0.7-alpha.3](#v307-alpha3)
- [v3.0.7-alpha.2](#v307-alpha2)
- [v3.0.7-alpha.1](#v307-alpha1)
- [v3.0.6-alpha.11](#v306-alpha11)
- [v3.0.6-alpha.8](#v306-alpha8)
- [v3.0.6-alpha.7](#v306-alpha7)
- [v3.0.6-alpha.6](#v306-alpha6)
- [v3.0.6-alpha.5](#v306-alpha5)
- [v3.0.6-alpha.4](#v306-alpha4)
- [v3.0.6-alpha.3](#v306-alpha3)
- [v3.0.6-alpha.2](#v306-alpha2)
- [v3.0.6-alpha.1](#v306-alpha1)
- [v3.0.5-alpha.9](#v305-alpha9)
- [v3.0.5-alpha.8](#v305-alpha8)
- [v3.0.5-alpha.7](#v305-alpha7)
- [v3.0.5-alpha.6](#v305-alpha6)
- [v3.0.5-alpha.5](#v305-alpha5)
- [v3.0.5-alpha.4](#v305-alpha4)
- [v3.0.5-alpha.3](#v305-alpha3)
- [v3.0.5-alpha.1](#v305-alpha1)
- [v3.0.4-alpha.9](#v304-alpha9)
- [v3.0.4-alpha.8](#v304-alpha8)
- [v3.0.4-alpha.7](#v304-alpha7)
- [v3.0.4-alpha.6](#v304-alpha6)
- [v3.0.4-alpha.5](#v304-alpha5)
- [v3.0.4-alpha.2](#v304-alpha2)
- [v3.0.4-alpha.1](#v304-alpha1)
- [v3.0.3](#v303)
- [v3.0.3-alpha.3](#v303-alpha3)
- [v3.0.3-alpha.2](#v303-alpha2)
- [v3.0.3-alpha.1](#v303-alpha1)
- [v3.0.2-alpha.32](#v302-alpha32)
- [v3.0.2-alpha.31](#v302-alpha31)
- [v3.0.2-alpha.30](#v302-alpha30)
- [v3.0.2-alpha.29](#v302-alpha29)
- [v3.0.2-alpha.26](#v302-alpha26)
- [v3.0.2-alpha.25](#v302-alpha25)
- [v3.0.2-alpha.10](#v302-alpha10)
- [v3.0.2-alpha.9](#v302-alpha9)
- [v3.0.2-alpha.8](#v302-alpha8)
- [v3.0.2-alpha.7](#v302-alpha7)
- [v3.0.2-alpha.6](#v302-alpha6)
- [v3.0.2-alpha.5](#v302-alpha5)
- [v3.0.2-alpha.4](#v302-alpha4)
- [v3.0.2-alpha.3](#v302-alpha3)
- [v3.0.2-alpha.2](#v302-alpha2)
- [v3.0.1](#v301)
- [v3.0.1-alpha.33](#v301-alpha33)
- [v3.0.1-alpha.32](#v301-alpha32)
- [v3.0.1-alpha.31](#v301-alpha31)
- [v3.0.1-alpha.30](#v301-alpha30)
- [v3.0.1-alpha.29](#v301-alpha29)
- [v3.0.1-alpha.28](#v301-alpha28)
- [v3.0.1-alpha.27](#v301-alpha27)
- [v3.0.1-alpha.26](#v301-alpha26)
- [v3.0.1-alpha.25](#v301-alpha25)
- [v3.0.1-alpha.24](#v301-alpha24)
- [v3.0.1-alpha.23](#v301-alpha23)
- [v3.0.1-alpha.22](#v301-alpha22)
- [v3.0.1-alpha.21](#v301-alpha21)
- [v3.0.1-alpha.20](#v301-alpha20)
- [v3.0.1-alpha.19](#v301-alpha19)
- [v3.0.1-alpha.18](#v301-alpha18)
- [v3.0.1-alpha.17](#v301-alpha17)
- [v3.0.1-alpha.16](#v301-alpha16)
- [v3.0.1-alpha.15](#v301-alpha15)
- [v3.0.1-alpha.14](#v301-alpha14)
- [v3.0.1-alpha.13](#v301-alpha13)
- [v3.0.1-alpha.12](#v301-alpha12)
- [v3.0.1-alpha.11](#v301-alpha11)
- [v3.0.1-alpha.10](#v301-alpha10)
- [v3.0.1-alpha.9](#v301-alpha9)
- [v3.0.1-alpha.8](#v301-alpha8)
- [v3.0.1-alpha.7](#v301-alpha7)
- [v3.0.1-alpha.6](#v301-alpha6)
- [v3.0.1-alpha.5](#v301-alpha5)
- [v3.0.1-alpha.4](#v301-alpha4)
- [v3.0.1-alpha.3](#v301-alpha3)
- [v3.0.1-alpha.2](#v301-alpha2)
- [v3.0.1-alpha.1](#v301-alpha1)
- [v3.0.0](#v300)
- [v3.0.0-alpha.10](#v300-alpha10)
- [v3.0.0-alpha.9](#v300-alpha9)
- [v3.0.0-alpha.8](#v300-alpha8)
- [v3.0.0-alpha.7](#v300-alpha7)
- [v3.0.0-alpha.6](#v300-alpha6)
- [v3.0.0-alpha.5](#v300-alpha5)
- [v3.0.0-alpha.4](#v300-alpha4)
- [v3.0.0-alpha.3](#v300-alpha3)
- [v3.0.0-alpha.1](#v300-alpha1)
- [v2.0.10](#v2010)
- [v2.0.9](#v209)
- [v2.0.9-alpha.3](#v209-alpha3)
- [v2.0.9-alpha.2](#v209-alpha2)
- [v2.0.9-alpha.1](#v209-alpha1)
- [v2.0.8](#v208)
- [v2.0.8-alpha.13](#v208-alpha13)
- [v2.0.8-alpha.12](#v208-alpha12)
- [v2.0.8-alpha.11](#v208-alpha11)
- [v2.0.8-alpha.9](#v208-alpha9)
- [v2.0.8-alpha.7](#v208-alpha7)
- [v2.0.8-alpha.6](#v208-alpha6)
- [v2.0.7](#v207)
- [v2.0.6](#v206)
- [v2.0.5](#v205)
- [v2.0.5-alpha.8](#v205-alpha8)
- [v2.0.5-alpha.7](#v205-alpha7)
- [v2.0.5-alpha.5](#v205-alpha5)
- [v2.0.5-alpha.4](#v205-alpha4)
- [v2.0.5-alpha.3](#v205-alpha3)
- [v2.0.4](#v204)
- [v2.0.3](#v203)
- [v2.0.2](#v202)
- [v2.0.1](#v201)
- [v2.0.1-alpha.6](#v201-alpha6)
- [v2.0.1-alpha.5](#v201-alpha5)
- [v2.0.1-alpha.4](#v201-alpha4)
- [v2.0.0](#v200)
- [v2.0.0-alpha.23](#v200-alpha23)
- [v2.0.0-alpha.22](#v200-alpha22)
- [v2.0.0-alpha.21](#v200-alpha21)
- [v2.0.0-alpha.20](#v200-alpha20)
- [v2.0.0-alpha.19](#v200-alpha19)
- [v2.0.0-alpha.18](#v200-alpha18)
- [v2.0.0-alpha.16](#v200-alpha16)
- [v2.0.0-alpha.15](#v200-alpha15)
- [v2.0.0-alpha.14](#v200-alpha14)
- [v2.0.0-alpha.13](#v200-alpha13)
- [v2.0.0-alpha.12](#v200-alpha12)
- [v2.0.0-alpha.11](#v200-alpha11)
- [v2.0.0-alpha.10](#v200-alpha10)
- [v2.0.0-alpha.9](#v200-alpha9)
- [v2.0.0-alpha.8](#v200-alpha8)
- [v2.0.0-alpha.7](#v200-alpha7)
- [v2.0.0-alpha.6](#v200-alpha6)
- [v2.0.0-alpha.5](#v200-alpha5)
- [v2.0.0-alpha.4](#v200-alpha4)
- [v2.0.0-alpha.3](#v200-alpha3)
- [v2.0.0-alpha.2](#v200-alpha2)
- [v2.0.0-alpha.1](#v200-alpha1)
- [v1.1.2](#v112)
- [v1.1.1-alpha.8](#v111-alpha8)
- [v1.1.1-alpha.7](#v111-alpha7)
- [v1.1.1-alpha.6](#v111-alpha6)
- [v1.1.1-alpha.5](#v111-alpha5)
- [v1.1.1-alpha.4](#v111-alpha4)
- [v1.1.1-alpha.3](#v111-alpha3)
- [v1.1.1-alpha.2](#v111-alpha2)
- [v1.1.1-alpha.1](#v111-alpha1)
- [v1.1.1](#v111)
- [v1.1.0-alpha.6](#v110-alpha6)
- [v1.1.0-alpha.5](#v110-alpha5)
- [v1.1.0-alpha.2](#v110-alpha2)
- [v1.1.0](#v110)
- [v1.0.13-alpha.17](#v1013-alpha17)
- [v1.0.13-alpha.16](#v1013-alpha16)
- [v1.0.13-alpha.15](#v1013-alpha15)
- [v1.0.13-alpha.14](#v1013-alpha14)
- [v1.0.13-alpha.13](#v1013-alpha13)
- [v1.0.13-alpha.12](#v1013-alpha12)
- [v1.0.13-alpha.11](#v1013-alpha11)
- [v1.0.13-alpha.10](#v1013-alpha10)
- [v1.0.13-alpha.9](#v1013-alpha9)
- [v1.0.13-alpha.8](#v1013-alpha8)
- [v1.0.13-alpha.7](#v1013-alpha7)
- [v1.0.13-alpha.6](#v1013-alpha6)
- [v1.0.13-alpha.5](#v1013-alpha5)
- [v1.0.13-alpha.4](#v1013-alpha4)
- [v1.0.13-alpha.3](#v1013-alpha3)
- [v1.0.13-alpha.2](#v1013-alpha2)
- [v1.0.13-alpha.1](#v1013-alpha1)
- [v1.0.13](#v1013)
- [v1.0.12-alpha.19](#v1012-alpha19)
- [v1.0.12-alpha.18](#v1012-alpha18)
- [v1.0.12-alpha.17](#v1012-alpha17)
- [v1.0.12-alpha.16](#v1012-alpha16)
- [v1.0.12-alpha.15](#v1012-alpha15)
- [v1.0.12-alpha.14](#v1012-alpha14)
- [v1.0.12-alpha.13](#v1012-alpha13)
- [v1.0.12-alpha.12](#v1012-alpha12)
- [v1.0.12-alpha.11](#v1012-alpha11)
- [v1.0.12-alpha.10](#v1012-alpha10)
- [v1.0.12-alpha.9](#v1012-alpha9)
- [v1.0.12-alpha.8](#v1012-alpha8)
- [v1.0.12-alpha.7](#v1012-alpha7)
- [v1.0.12-alpha.6](#v1012-alpha6)
- [v1.0.12-alpha.5](#v1012-alpha5)
- [v1.0.12-alpha.4](#v1012-alpha4)
- [v1.0.12-alpha.3](#v1012-alpha3)
- [v1.0.12-alpha.2](#v1012-alpha2)
- [v1.0.12-alpha.1](#v1012-alpha1)
- [v1.0.12](#v1012)
- [v1.0.11-alpha.7](#v1011-alpha7)
- [v1.0.11-alpha.6](#v1011-alpha6)
- [v1.0.11-alpha.5](#v1011-alpha5)
- [v1.0.11-alpha.4](#v1011-alpha4)
- [v1.0.11-alpha.3](#v1011-alpha3)
- [v1.0.11-alpha.2](#v1011-alpha2)
- [v1.0.11-alpha.1](#v1011-alpha1)
- [v1.0.10](#v1010)
- [v1.0.9](#v109)
- [v1.0.8](#v108)
- [v1.0.7](#v107)
