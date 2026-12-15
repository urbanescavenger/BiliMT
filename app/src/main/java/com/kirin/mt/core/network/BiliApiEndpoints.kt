package com.kirin.mt.core.network

object BiliApiEndpoints {
  const val ApiBase = "https://api.bilibili.com"
  const val PassportBase = "https://passport.bilibili.com"
  const val AppBase = "https://app.bilibili.com"
  const val LiveBase = "https://api.live.bilibili.com"

  const val WbiNav = "$ApiBase/x/web-interface/nav"
  const val BuvidSpi = "$ApiBase/x/frontend/finger/spi"
  const val BuvidActivate = "$ApiBase/x/internal/gaia-gateway/ExClimbWuzhi"
  const val Recommend = "$ApiBase/x/web-interface/wbi/index/top/feed/rcmd"
  const val Popular = "$ApiBase/x/web-interface/popular"
  const val RegionFeedRcmd = "$ApiBase/x/web-interface/region/feed/rcmd"
  const val RegionBanner = "$ApiBase/x/web-show/region/banner"
  const val View = "$ApiBase/x/web-interface/view"
  const val ArchiveRelated = "$ApiBase/x/web-interface/archive/related"
  const val ArchiveLike = "$ApiBase/x/web-interface/archive/like"
  const val CoinAdd = "$ApiBase/x/web-interface/coin/add"
  const val FavoriteDeal = "$ApiBase/x/v3/fav/resource/deal"
  const val ArchiveHasLike = "$ApiBase/x/web-interface/archive/has/like"
  const val ArchiveCoins = "$ApiBase/x/web-interface/archive/coins"
  const val FavVideoFavoured = "$ApiBase/x/v2/fav/video/favoured"
  const val SpaceArcSearch = "$ApiBase/x/space/wbi/arc/search"
  // 社区方案(RSSHub 26c5fa2):space 投稿接口被 412 风控时的免签名兜底,返回同一 UP 的投稿列表。
  // 只支持按发布时间(orderby=senddate),不支持 click/stow 排序。
  const val SpaceArchivesByKeywords = "$ApiBase/x/series/recArchivesByKeywords"
  const val SpaceAccInfo = "$ApiBase/x/space/acc/info"
  const val Relation = "$ApiBase/x/relation"
  const val RelationModify = "$ApiBase/x/relation/modify"
  const val RelationStat = "$ApiBase/x/relation/stat"
  const val RelationFollowings = "$ApiBase/x/relation/followings"
 const val DynamicFeed = "$ApiBase/x/polymer/web-dynamic/v1/feed/all"
 const val DynamicUnread = "$ApiBase/x/polymer/web-dynamic/v1/feed/unread"
 const val DynamicLike = "$ApiBase/x/polymer/web-dynamic/v1/like/like"
 // 稍后再看列表(GET):/x/v2/history/toview;添加(POST):/x/v2/history/toview/add;删除:del;清空:clear。
 const val ToviewList = "$ApiBase/x/v2/history/toview"
 const val ToviewAdd = "$ApiBase/x/v2/history/toview/add"
 const val HistoryCursor = "$ApiBase/x/web-interface/history/cursor"
 const val FavoriteFolderListAll = "$ApiBase/x/v3/fav/folder/created/list-all"
 const val FavoriteResourceList = "$ApiBase/x/v3/fav/resource/list"
 const val FollowingSeasonList = "$ApiBase/x/space/bangumi/follow/list"
 const val Search = "$ApiBase/x/web-interface/wbi/search/type"
  const val SearchSuggest = "https://s.search.bilibili.com/main/suggest"
  const val PlayUrl = "$ApiBase/x/player/wbi/playurl"
  const val PlayerVideoshot = "$ApiBase/x/player/videoshot"
  const val PlayerDanmaku = "$ApiBase/x/v1/dm/list.so"
  // 发送弹幕(web):POST form body + WBI 签名(w_rid/wts 在 URL query)。csrf=bili_jct。
  const val DmPost = "$ApiBase/x/v2/dm/post"
  const val CommentBase = "https://comment.bilibili.com"
  const val CommentReply = "$ApiBase/x/v2/reply"
  /** 动态评论(旧 /x/v2/reply + type=11 实测回 -404「啥都木有」,必须走 wbi 版)。 */
  const val CommentReplyWbiMain = "$ApiBase/x/v2/reply/wbi/main"
  /**
   * 空降助手（社区版）只读分段接口。上游 hanydd/BilibiliSponsorBlock 于 2026-12-04 停服并清空仓库，
   * 原 bsbsb.top / bsbsb.cc / IP mirror 全部失效；改用社区维护版（yingluom/BilibiliSponsorBlock
   * community-maintained）的节点。与旧接口的差异：必须带 cid，返回 startTime/endTime（秒）逐条记录。
   */
  const val AirJumpSegments =
    "https://bili-community-segments-pilot-20261205.young-heart-7bbd.workers.dev/community/api/segments"
  const val PlayerOnlineTotal = "$ApiBase/x/player/online/total"
  const val PlayerHeartbeat = "$ApiBase/x/click-interface/web/heartbeat"
  const val PgcFeedV3 = "$ApiBase/pgc/page/web/v3/feed"
  const val PgcFeed = "$ApiBase/pgc/page/web/feed"
  const val PgcSeasonView = "$ApiBase/pgc/view/web/season"
  const val PgcPlayUrl = "$ApiBase/pgc/player/web/playurl"
  const val PgcSeasonIndex = "$ApiBase/pgc/season/index/result"
  const val PgcHeartbeat = "$ApiBase/pgc/player/web/heartbeat"
  const val TvQrCode = "$PassportBase/x/passport-tv-login/qrcode/auth_code"
  const val TvQrPoll = "$PassportBase/x/passport-tv-login/qrcode/poll"
  // 直播推荐列表(首页聚合,WBI 端点;无分页)。second/getList 是非 WBI 端点,给它 WBI 签名会 -352。
  const val LiveList = "$LiveBase/xlive/web-interface/v1/index/getList"
  // 直播分区树。公开 GET,无需 WBI 签名。
  const val LiveAreaList = "$LiveBase/xlive/web-interface/v1/index/getWebAreaList"
  // 按分区拉直播间列表。新版 second/getList 裸发也会 -352,改用旧版公开接口。
  const val LiveAreaRoomList = "$LiveBase/room/v1/Area/getRoomList"
  // 直播播放地址(qn 切清晰度;protocol/format/codec 决定返回的流类型)。
  const val LiveRoomPlayInfo = "$LiveBase/xlive/web-room/v2/index/getRoomPlayInfo"

  fun legacyDanmaku(cid: Long): String = "$CommentBase/$cid.xml"
}
