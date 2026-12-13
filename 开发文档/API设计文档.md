# wumi API 设计文档

> 版本：v1.0 · 日期：2026-12-05 · 依据：`需求文档/` 全部 PRD + `开发文档/数据库设计.md`

## 1. 约定

- **基础路径**：`/api`
- **统一响应**：`{code, message, data}`；`code` 1=成功、0=失败。
- **鉴权**：除「注册」「登录」外，所有接口需在请求头携带 `Authorization: Bearer <token>`（JWT）。
- **当前用户**：后端从 token 解析用户 ID 放入 ThreadLocal，**不信任前端传的 userId**；每个用户只能操作自己的数据。
- **分页**：
  - 列表接口：`pageNum`（默认 1）、`pageSize`（默认 20），返回 `{total, list}`。
  - Feed 接口：游标分页，传 `cursor`（上次最后一条的 `(create_time, id)`）、`limit`，返回 `{next_cursor, list}`。
- **可见性枚举**：0 仅自己 / 1 仅好友 / 2 仅圈子 / 3 广场。

## 2. 接口总览

| 模块 | 接口数 | 编号 |
|------|--------|------|
| 认证 | 3 | 1-3 |
| 用户 | 3 | 4-6 |
| 上传 | 2 | 7-8 |
| 好友 | 6 | 9-14 |
| 圈子 | 9 | 15-23 |
| 动态 / Feed | 7 | 24-30 |
| 互动 | 5 | 31-35 |
| 通知 | 3 | 36-38 |
| 表情包 | 3 | 39-41 |
| AI 助手 | 2 | 42-43 |
| 邀请码 | 1 | 44 |
| 管理员 | 12 | 45-56 |
| 打卡 | 2 | 57-58 |

## 3. 接口详细设计

### 3.1 认证

**1. POST /api/auth/register — 注册申请**
- 说明：申请制注册，提交后进入「待审核」；验证题手动输入，答案三者任一（雾弥/雾弥东隅/雾弥雾）。
- Body：`{ username, password, email, displayName?, quiz }`。有头像时改为 `multipart/form-data` 表单，文本字段同上，文件字段 `avatar`（jpg/jpeg/png/webp，≤2 MB），验证通过后上传。
- 响应：`data = null`

**2. POST /api/auth/login — 登录**
- 说明：仅「已启用」账号可登录；失败 5 次锁 10 分钟；勾选「记住我」保留 7 天，未勾选仅在当前浏览器会话内保留。
- Body：`{ username, password, remember }`
- 响应：`data = { token, user }`

**3. POST /api/auth/logout — 退出登录**
- 说明：清除会话（前端删 token）。
- 响应：`data = null`

### 3.2 用户

**4. GET /api/user/me — 当前用户信息**
- 响应：`data = { id, username, email, avatar, bio, isAdmin }`

**5. PUT /api/user/profile — 编辑资料**
- 说明：改头像、简介；用户名不可改。
- Body：`{ avatar?, bio? }`
- 响应：`data = null`

**6. GET /api/user/{id} — 用户主页**
- 说明：查看他人主页，动态按可见性过滤；含该用户的动态列表。
- 响应：`data = { id, username, avatar, bio, isFriend }`

### 3.3 上传

**7. POST /api/upload/image — 上传图片**
- 说明：OSS 后端中转；动态图 ≤15MB、jpg/jpeg/png/webp/gif。
- Body：`multipart/form-data` 的 file
- 响应：`data = { key, url, thumbUrl }`

**8. POST /api/upload/avatar — 上传头像**
- 说明：头像 ≤2MB、jpg/jpeg/png/webp。文件字段为 `file`。
- 响应：`data = { key, url }`

### 3.4 好友

**9. GET /api/friends — 好友列表**
- 说明：好友 = 直接好友 ∪ 圈子成员（实时计算）。
- 响应：`data = { total, list:[{id, username, avatar, source}] }`（source: 1 直接 / 2 圈子）

**10. GET /api/users/search?keyword= — 搜索用户**
- 说明：按用户名搜索（用于加好友、@提及）。
- 响应：`data = { list:[{id, username, avatar}] }`

**11. POST /api/friends/apply — 发送好友申请**
- 说明：不可加自己、待处理时不可重复申请。
- Body：`{ userId }`
- 响应：`data = null`

**12. GET /api/friends/applies — 收到的好友申请列表**
- 响应：`data = { list:[{id, fromUser, status, createTime}] }`

**13. POST /api/friends/applies/{id}/handle — 处理好友申请**
- 说明：同意/拒绝/忽略。
- Body：`{ action }`（action: agree/reject/ignore）
- 响应：`data = null`

**14. DELETE /api/friends/{id} — 删除好友**
- 说明：双向解除直接好友；同圈子自动好友不在此操作范围。
- 响应：`data = null`

### 3.5 圈子

**15. POST /api/circles — 创建圈子**
- Body：`{ name, avatar? }`
- 响应：`data = { id }`

**16. GET /api/circles — 我的圈子列表**
- 响应：`data = { list:[{id, name, avatar, memberCount}] }`

**17. GET /api/circles/{id} — 圈子详情（含成员）**
- 响应：`data = { id, name, avatar, ownerId, members:[{id, username, avatar, role}] }`

**18. POST /api/circles/join — 加入圈子（邀请码）**
- 说明：满 15 人不可加入；加入后自动与圈内成员互为好友。
- Body：`{ code }`
- 响应：`data = { circleId }`

**19. POST /api/circles/{id}/leave — 退出圈子**
- 说明：普通成员可退圈，圈主不能退（只能解散）。
- 响应：`data = null`

**20. DELETE /api/circles/{id}/members/{userId} — 移除成员**
- 说明：仅圈主。
- 响应：`data = null`

**21. DELETE /api/circles/{id} — 解散圈子**
- 说明：仅圈主；解散后好友关系与可见性实时重算。
- 响应：`data = null`

**22. POST /api/circles/{id}/invite — 生成邀请码**
- 说明：仅圈主；永久有效、无需审批。
- 响应：`data = { code, url }`

**23. DELETE /api/circles/{id}/invite — 作废邀请码**
- 说明：仅圈主；作废后该码不可加入。
- 响应：`data = null`

### 3.6 动态 / Feed

**24. POST /api/posts — 发布动态**
- 说明：富文本 + 图片 + 可见性；支持打卡类型、精品/公告标志、@提及、#引用。
- Body：`{ content, visibility, type?, theme?, finish?, images:[{key}], videos:[{url}], circleIds?, mentions:[userId], quotes:[postId], featured?, announcement? }`
- 图片使用上传接口返回的 key。普通或公告最多 9 张且不允许视频，纯精品最多 30 张和 5 个 B 站或 YouTube HTTPS 外链。编辑时提交要保留的图片，省略媒体字段表示沿用原值。
- 说明：`circleIds` 仅 visibility=2 时传；`featured/announcement` 仅管理员可勾选，且要求 visibility=3。
- @提及：`mentions` 传被 @ 用户 ID（禁止 @ 自己、仅限好友，非好友报错）；@ 不赋予查看权限——被 @ 用户有权查看则发 `mention` 通知，无权则双方各发 `mention_denied` 通知。
- #引用：`quotes` 传被引用帖子 ID；发帖人需有权看原帖（否则报错）；查看者无权看原帖时引用卡片只显示「无权查看」，连摘要都不泄露（可见性交集实时鉴权）。
- 打卡：`type=1` 时 `theme` 必填（≤50 字，前端下拉「学习/早起/健身」+ 可选自定义后缀）；`finish=true` 表示完结打卡（`checkin_status=1`）。后端计算 `streak_days`（昨天同主题打过 → +1，否则重置 1），并写入 `checkin_date`；同一用户+同主题+同自然日只允许一次（数据库唯一索引 `uk_checkin` 兜底，重复返回「今天已打卡过」）。
- 响应：`data = { id, streakDays? }`（打卡贴返回 streakDays 供前端提示「已坚持 N 天」）。

**25. PUT /api/posts/{id} — 编辑动态**
- 说明：作者编辑正文/图片/可见性；精品/公告编辑时可见性锁广场；收窄可见性后无权者互动级联删除。
- Body：同发布。
- 响应：`data = null`

**26. DELETE /api/posts/{id} — 删除动态**
- 说明：作者删自己、管理员删任意；硬删除级联互动+图片+通知。
- 响应：`data = null`

**27. GET /api/posts/{id} — 动态详情**
- 说明：含作者、完整内容、图片/视频、喜欢、回应列表；按可见性鉴权。
- 响应：`data = { post, likeNames, comments }`

**28. GET /api/feed — Feed 列表**
- Query 为 type（square/friends/circle/self/profile/featured）、circleId（圈子必填）、userId（他人主页）、cursor、limit。
- 广场首屏独立返回最新公告 announcement，普通时间流与后续分页排除公告。收藏走 GET /api/favorites。
- 响应 `data = { nextCursor, list:[post], announcement? }`。动态列表、详情、打卡和收藏里的 post 包含当前用户的 liked、favorited 布尔值和 videos 数组（每项含 url）。

**29. POST /api/posts/{id}/unfeature — 取消精品**
- 说明：仅管理员；移除精品标志、图片保留、视频外链删除。
- 响应：`data = null`

**30. POST /api/posts/{id}/unannounce — 取消公告**
- 说明：仅管理员；恢复普通广场动态、不再置顶。
- 响应：`data = null`

### 3.7 互动

**31. POST /api/posts/{id}/like — 点赞 / 取消点赞**
- 说明：首次点击点赞，再次点击取消，返回更新后的状态和计数。
- 响应：`data = { liked, likeCount }`

**32. POST /api/posts/{id}/comments — 回应**
- 说明：扁平评论 ≤500 字；敏感词过滤；可带表情包；支持 @ 提及。
- Body：`{ content, stickerId?, mentions? }`
- 说明：`mentions` 规则同发布动态（禁止 @ 自己、仅限好友、无权则双方 `mention_denied` 提示）。
- 表情包：`stickerId` 传表情包 ID（已通过，或自己上传的待审核可用；驳回不可用）；纯表情包回应时 `content` 可为空；使用后 `use_count+1`。
- 响应：`data = { id }`

**33. DELETE /api/comments/{id} — 删除回应**
- 说明：作者删自己、管理员删任意；同步删除对应通知。
- 响应：`data = null`

**34. POST /api/posts/{id}/favorite — 收藏 / 取消收藏**
- 说明：公告禁收藏。
- 响应：`data = { favorited }`

**35. GET /api/favorites — 收藏列表**
- 说明：按收藏时间倒序，游标分页，仅返回当前可见且允许收藏的动态。
- 响应：`data = { nextCursor, list:[post] }`

### 3.8 通知

**36. GET /api/notifications — 通知列表**
- Query：`pageNum`、`pageSize`、`unreadOnly?`
- 响应：`data = { total, list:[{id, type, actor, post, circle, content, isRead, createTime}] }`

**37. PUT /api/notifications/read — 标记已读**
- 说明：单条或全部。
- Body：`{ id? }`（不传 id 则全部已读）
- 响应：`data = null`

**38. GET /api/notifications/unread-count — 未读数**
- 响应：`data = { count }`

### 3.9 表情包

**39. POST /api/stickers — 上传表情包**
- 说明：单个上传，GIF/PNG/WebP ≤2MB；审核前仅自己可用。
- Body：`{ url, tag }`
- 响应：`data = { id }`

**40. GET /api/stickers — 表情包列表**
- 说明：全站已通过的表情包，按使用次数（常用）排序。
- 响应：`data = { list:[{id, url, tag, useCount}] }`

**41. GET /api/stickers/mine — 我的表情包**
- 说明：含待审核/已通过/已驳回。
- 响应：`data = { list:[{id, url, tag, status, useCount}] }`

### 3.10 AI 助手

**42. POST /api/ai/chat — AI 聊天 / 解读**
- 说明：单轮为主；后端校验只能分析「自己的」数据；可带帖子上下文（哈基弥解读）。
- Body：`{ message, postId? }`
- 响应：`data = { reply }`

**43. POST /api/ai/posts/{id}/summon — 召唤 AI 评论**
- 说明：手动召唤哈基弥到自己帖子下评论；仅作者可召唤；每用户每天限 3 次。
- 响应：`data = { comment }`

### 3.11 邀请码

**44. POST /api/invite — 生成注册邀请码**
- 说明：引导朋友进入注册申请页。
- 响应：`data = { code, url }`

### 3.12 管理员后台

**45. GET /api/admin/audits — 注册审核列表**
- 响应：`data = { total, list:[{id, username, email, createTime}] }`

**46. POST /api/admin/audits/{id}/approve — 通过注册**
- 响应：`data = null`

**47. POST /api/admin/audits/{id}/reject — 驳回注册**
- 响应：`data = null`

**48. GET /api/admin/users — 账号列表**
- Query：`pageNum`、`pageSize`、`keyword?`、`status?`
- 响应：`data = { total, list:[{id, username, email, status}] }`

**49. PUT /api/admin/users/{id}/status — 启用 / 禁用账号**
- Body：`{ status }`（1 启用 / 3 禁用）
- 响应：`data = null`

**50. POST /api/admin/users/{id}/reset-password — 重置密码**
- Body：`{ newPassword }`
- 响应：`data = null`

**51. GET /api/admin/posts — 内容管理列表**
- 说明：按类型（type=post/comment/all/featured，默认 post）、作者用户名或显示名（keyword）、起止时间（ISO 本地时间，左闭右开）和排序（sort=newest/oldest/hot）查询。热度按所属动态的点赞与回应总数计算。无权查看的正文返回 null。
- Query：`pageNum`、`pageSize`、`type?`、`keyword?`、`startTime?`、`endTime?`、`sort?`
- 响应：`data = { total, list:[{id, postId, type, content, author, createTime}] }`

**52. DELETE /api/admin/posts/{id} — 删除动态（管理员）**
- 响应：`data = null`

**53. DELETE /api/admin/comments/{id} — 删除回应（管理员）**
- 响应：`data = null`

**54. GET /api/admin/stickers — 表情包审核列表**
- Query：`pageNum`、`pageSize`、`status?`
- 响应：`data = { total, list:[{id, url, uploader, tag, status, createTime}] }`

**55. POST /api/admin/stickers/{id}/approve — 通过表情包**
- 响应：`data = null`

**56. POST /api/admin/stickers/{id}/reject — 驳回表情包**
- 响应：`data = null`

### 3.13 打卡

**57. GET /api/checkins/calendar — 打卡日历**
- 说明：返回某月每天的打卡记录（跨主题合并，取当天最大连续天数）；用于月历颜色标记。
- Query：`year`、`month`
- 响应：`data = [ { date: "2026-12-06", streak: 5 }, ... ]`

**58. GET /api/checkins — 我的打卡记录**
- 说明：当前用户的打卡记录（type=1 帖子），游标分页。
- Query：`cursor`、`limit`
- 响应：`data = { next_cursor, list:[post] }`

> 打卡提醒：Spring `@Scheduled` 每天 20:00 扫描「昨天打过卡、今天还没打」的用户，插入 `notifications`（type=`checkin_reminder`），复用通知轮询推送，不单设接口。

## 4. 遗漏检查（覆盖确认）

- 注册/登录/退出 ✅（1-3）
- 资料/主页/头像/简介 ✅（4-6、8）
- 图片上传 ✅（7）
- 好友（搜索/申请/处理/删除/列表）✅（9-14）
- 圈子（创建/加入/退出/移除/解散/邀请码）✅（15-23）
- 动态（发布/编辑/删除/详情/Feed/取消精品公告）✅（24-30）
- 互动（点赞/回应/删除回应/收藏）✅（31-35）
- 通知（列表/已读/未读）✅（36-38）
- 表情包（上传/列表/我的）✅（39-41）
- AI（聊天/召唤评论）✅（42-43）
- 注册邀请码 ✅（44）
- 管理员（审核/账号/内容/表情包）✅（45-56）

> 说明：打卡、@提及、#引用、精品/公告均**不单设接口**，而是作为「发布动态」（24）的字段/参数（type、mentions、quotes、featured、announcement）一并提交，符合「复用优于新建」。打卡日历单设查询接口（57）；打卡提醒走定时任务 + 通知轮询，不设接口。
