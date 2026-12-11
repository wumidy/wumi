# wumi  —— 项目说明与面试准备

> 本文档用于简历项目介绍与面试复盘，覆盖：项目定位、技术栈、架构、核心功能、技术难点、高频面试题。

---

## 1. 项目一句话简介

**wumi** 是一款面向站主本人及熟人朋友的小众图文分享社交软件（「私密小圈子」），产品基调是「随手、低压力、干净即时、熟人低打扰」。支持动态发布（四档可见性）、Feed 时间线、点赞/评论/收藏、好友与圈子、打卡、@提及、#引用、表情包、管理员后台，以及一个受严格权限约束的 AI 助手「哈基弥」。

---

## 2. 技术栈

| 领域 | 选型 |
|------|------|
| 前端 | 原生 HTML + CSS + JavaScript（无框架）+ WangEditor 富文本编辑器 |
| 后端 | Spring Boot 3.2 + Spring MVC |
| 持久层 | MyBatis（注解式 Mapper）+ PageHelper |
| 数据库 | MySQL 8（snake_case，逻辑外键，业务层级联） |
| 身份认证 | JWT（无状态令牌） |
| 对象存储 | 阿里云 OSS（私有图签名 URL，头像公开） |
| AI 大模型 | DeepSeek（deepseek-chat，OpenAI 兼容接口） |
| 构建 | Maven |
| 其他 | Lombok、FastJSON2、AspectJ（AOP）、Jsoup（XSS 过滤）、JDK 17 |

---

## 3. 系统架构

### 3.1 分层架构

```
Controller（REST 接口，参数校验）
   ↓
Service（接口 + impl，业务逻辑、事务、权限校验）
   ↓
Mapper（MyBatis 注解式 SQL）
   ↓
MySQL 8 / 阿里云 OSS
```

- 实体 `entity`、请求 `dto`、响应 `vo` 分离。
- 统一响应体 `Result<T>`：`{ code, message, data }`，`code` 约定 `1` 成功 / `0` 失败。
- `@RestControllerAdvice` 全局异常处理器：统一处理业务异常、参数校验异常、未登录、无权限，避免到处 try-catch。

### 3.2 请求链路（鉴权 + 数据权限）

```
请求 → JwtInterceptor（校验 Authorization: Bearer <token>）
      → 解析出 userId 写入 ThreadLocal（UserContext）
      → Controller → Service（从 UserContext 取 userId，不信任前端）
      → 请求结束清理 ThreadLocal
```

---

## 4. 核心功能与实现要点

### 4.1 动态发布与可见性模型
- **四档可见性**（四选一互斥）：`0 仅自己 / 1 仅好友 / 2 仅圈子（多选）/ 3 广场`。
- **可见性过滤在后端完成**，禁止只靠前端隐藏：每个 Feed 查询、详情、互动（点赞/评论/收藏）、@提及、#引用都实时调用 `canView` 鉴权。
- **好友 = 直接好友 ∪ 圈子成员**（实时计算，不冗余存储）。
- 公告 = 广场动态勾选「公告」标志，固定置顶最新 1 条；精品 = 管理员发布时勾选「精品」，图片上限 30 张 + 5 个视频外链。

### 4.2 Feed 时间线（游标分页）
- 列表用 PageHelper；**Feed 用游标分页**：`(create_time, id)` 复合游标，`WHERE (create_time < ? OR (create_time = ? AND id < ?)) ORDER BY create_time DESC, id DESC`。
- 为什么不用 offset：数据量大的好友圈 Feed，offset 深翻页性能差且数据变动会重复/漏条。

### 4.3 富文本与 XSS 防御
- 正文用 WangEditor 富文本，HTML 存储。
- **Jsoup `Safelist` 白名单**清洗：只放行白名单标签（H1-H3、加粗/斜体/下划线/删除线、有序无序列表、引用、分割线、链接）+ `a` 的 `href/target` + `http/https` 协议，其余标签和属性一律剥离，防止存储型 XSS。

### 4.4 图片与 OSS
- 上传走**后端中转**（前端 → 后端 → OSS），AccessKey 只存后端（环境变量，不入库）。
- 私有图（动态图）返回**签名 URL**（15 分钟有效期）；头像公开访问。
- 签名 URL 加**本地内存缓存**（`ConcurrentHashMap`，TTL 10 分钟 < 签名 15 分钟），避免头像每次重下闪烁。
- 存储路径用随机 UUID 防遍历；动态删除时级联删除 OSS 图片。

### 4.5 互动（点赞/评论/收藏）
- 喜欢幂等可取消（`toggle`，乐观更新计数）；回应扁平 500 字；收藏记录 ID 单调递增用于游标分页。
- 通知：喜欢按动态聚合、回应单独；前端 30 秒轮询未读数（不 WebSocket，降低复杂度）。

### 4.6 扩展功能
- **打卡贴**：特殊动态复用四档可见性；连续天数 = 昨天同主题 +1 / 断签重置；`uk_checkin(user_id, theme, checkin_date)` 唯一索引兜底防刷；定时任务每天 20:00 提醒「昨天打今天没打」。
- **@提及**：可见性优先（@ 不赋予查看权限）；候选人仅限好友；禁止 @ 自己；无权限时双方都收「无权查看」通知。
- **#引用**：可见性交集实时鉴权——查看者需同时有权看原帖 + 新帖；无权时 `status=1` 连摘要/缩略图都不泄露。
- **表情包**：复用 OSS + 三态审核（待审核/通过/驳回）；评论里可发（`sticker_id`，纯表情包 `content` 为空）；`use_count` 递增用于常用排序。

### 4.7 AI 助手「哈基弥」
- 场景 1 主动评论：发帖后事务提交事件触发，30% 概率随机评论，每天上限 10 条；手动召唤每天 3 次。
- 场景 2 聊天/解读/总结：单轮，可带单条帖子上下文；打卡总结；总结最近帖子。
- **权限红线**：AI 视野 = 用户视野，**只管己不管人**——后端严格校验 `post.author_id == current_user_id`，绝不允许分析他人数据；System Prompt 强约束 + 输出敏感词过滤。
- 限流：每用户每天聊天 10 次，`ai_usage` 表统一计数。

---

## 5. 技术亮点 / 难点（面试可展开）

1. **JWT 无状态鉴权**：登录签发、拦截器统一校验、ThreadLocal 传递用户身份、请求结束清理。
2. **数据权限后置**：一律从 ThreadLocal 取当前用户 ID，不信任前端传的 `userId`，所有查询/更新/删除带用户条件校验。
3. **可见性四档的后端实时鉴权**：`canView` 作为单一入口，互动/引用/提及全部复用，防止越权。
4. **游标分页**：解决深分页性能与数据漂移问题。
5. **XSS 白名单防御**：Jsoup Safelist，白名单优于黑名单。
6. **AOP 公共字段自动填充**：AspectJ/MyBatis 拦截器自动填 `create_time/update_time`，避免每个 Service 手写。
7. **异步 AI 评论**：`@Async` + `@TransactionalEventListener(AFTER_COMMIT)`，保证在发帖事务提交后才触发，且不阻塞发帖请求。
8. **限流与防刷**：唯一索引兜底 + 应用层预检 + 分类型限额（`ai_usage` 表）。
9. **密码安全**：BCrypt 存储，登录失败 5 次锁 10 分钟。

---

## 6. 高频面试题与回答要点

**Q1：介绍下项目整体架构？**
> 前后端分离：前端原生 HTML/CSS/JS + WangEditor，后端 Spring Boot 3 分层（Controller → Service → Mapper），MySQL 持久化，JWT 鉴权，阿里云 OSS 存图片，AI 用 DeepSeek。强调 spec 驱动开发、数据权限后置、可见性四档后端过滤。

**Q2：为什么用 JWT 而不是 Session？**
> 无状态，服务端不存会话，便于前后端分离和水平扩展；前端通过 `Authorization: Bearer <token>` 携带，拦截器解析出 userId 放 ThreadLocal。代价是无状态难主动踢人，适合本项目熟人场景。

**Q3：ThreadLocal 存用户信息要注意什么？**
> 用 `UserContext` 封装，请求开始时 `set`，请求结束 `finally` 里 `clear`，避免线程复用导致的内存泄漏和脏数据（Tomcat 线程池复用线程）。

**Q4：数据权限怎么保证？**
> 后端一律从 ThreadLocal 取当前用户 ID，**不信任前端传的 userId**；查询/更新/删除都带当前用户条件校验，防止横向越权（改别人的数据）。

**Q5：可见性四档怎么设计？后端怎么过滤？**
> 0 仅自己/1 好友/2 圈子/3 广场，四选一互斥。Feed 按视图（广场/好友/圈子/自己/个人主页）用不同 SQL 过滤；详情和互动统一走 `canView` 实时鉴权，好友 = 直接好友 ∪ 圈子成员实时计算。

**Q6：Feed 为什么用游标分页？**
> 传统 offset 深翻页慢（`LIMIT offset, n` 越翻越慢）且数据插入/删除会导致重复或漏条。游标用 `(create_time, id)` 复合游标 + `WHERE ... < 游标 ORDER BY ... DESC`，稳定且可用索引。

**Q7：富文本怎么防 XSS？**
> 存储前用 Jsoup `Safelist` 白名单清洗，只放行允许的标签和属性、协议（http/https），其余剥离；白名单比黑名单更安全，因为攻击向量难穷举。

**Q8：为什么选 MyBatis 而不是 JPA/MyBatis-Plus？**
> SQL 可控，复杂查询（好友∪圈子的可见性过滤、游标分页）手写更直观；注解式 Mapper 减少 XML 配置。团队熟悉度 + 对 SQL 的掌控力是主因。

**Q9：AOP 公共字段自动填充怎么做？**
> 用 MyBatis 的 `MetaObjectHandler`（或 AspectJ 切面），在 insert/update 时自动填 `create_time/update_time`，避免每个 Service 手写重复代码。

**Q10：OSS 私有图怎么鉴权？为什么头像公开？**
> 私有图用签名 URL（15 分钟），访问时校验签名；头像公开避免每次签名和缓存。签名 URL 加本地内存缓存（TTL 10 分钟）减少请求和闪烁。

**Q11：@提及/#引用 的越权怎么处理？**
> 可见性优先：@ 不赋予查看权限；# 引用做可见性交集（查看者需同时有权看原帖和新帖），无权时连摘要/缩略图都不返回（`status=1`），防止信息泄露。

**Q12：AI 助手的「只管己不管人」怎么落地？**
> 后端严格校验 `post.author_id == current_user_id`，只允许分析自己的数据；System Prompt 强制人设约束 + 输出敏感词过滤；AI 评论用 `is_ai=1` + `user_id=null` 标识，跟随帖子可见性。

**Q13：异步 AI 评论怎么实现？为什么不阻塞发帖？**
> 发帖后发布 Spring 事件，`@TransactionalEventListener(AFTER_COMMIT)` + `@Async`，在事务提交后异步执行，30% 概率触发 + 每日上限。既保证帖子已落库，又不阻塞用户发帖响应。

**Q14：限流和防刷怎么做？**
> 唯一索引兜底（打卡 `uk_checkin`）+ 应用层预检 + 分类型计数（`ai_usage` 表按 `type + 当天` 统计，聊天 10 次/天、召唤 3 次/天、主动评论 10 条/天）。

**Q15：统一响应和异常处理怎么设计？**
> `Result<T>{code,message,data}` 统一返回；`@RestControllerAdvice` 全局捕获业务异常、参数校验异常、未登录/无权限，返回统一失败格式，Controller 里不写 try-catch。

**Q16：为什么用 BCrypt 存储密码？登录失败锁定怎么做？**
> BCrypt 自带盐、慢哈希、抗暴力破解；登录失败计数 5 次锁定 10 分钟，成功清零，防止撞库。

---

## 7. 可补充的「优化方向」（体现思考深度）

- 游标分页的冷启动 / 首屏缓存；Feed 的读扩散/写扩散权衡。
- 通知从轮询升级到 SSE/WebSocket 的取舍。
- 大模型成本控制：多轮记忆的缓存与线程控制（MVP 暂单轮）。
- 敏感词过滤的 DFA/AC 自动机优化（当前基础黑名单）。
- 数据库读写分离、索引优化、慢查询治理。
