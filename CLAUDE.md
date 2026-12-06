# 私密小圈子 · 项目开发指南

小众熟人社交软件（图文分享），面向站主本人及熟悉朋友。spec 驱动开发。
当前阶段：需求文档完成、原型图基本完成，即将进入接口设计与前后端开发。

**产品基调**：随手、低压力、干净即时、熟人低打扰。

## 技术栈

| 领域 | 选型 |
|------|------|
| 前端（管理端） | 原生 HTML + CSS + JavaScript（基于 `原型图/` 完善）+ WangEditor（富文本） |
| 后端框架 | Spring Boot 3 + Spring MVC |
| 持久层 | MyBatis + PageHelper（分页） |
| 数据库 | MySQL 8 |
| 身份认证 | JWT（无状态令牌） |
| 对象存储 | 阿里云 OSS |
| 大模型 | 国产（DeepSeek / 通义千问，二选一） |
| 构建工具 | Maven |
| 开发辅助 | Lombok、FastJSON2、AspectJ（AOP 公共字段自动填充） |
| JDK | 17 或 21 |

> JSON 序列化统一用 **FastJSON2**（避免 FastJSON 1.x 的反序列化漏洞）。

## 目录结构

```
/backend/    后端代码（Spring Boot）
/frontend/   前端代码（从原型图复制并完善）
/需求文档/   需求文档、用户故事
/开发文档/   接口文档等开发用文档
/原型图/     原型 HTML
/test/       测试（预留）
```

## 环境与工具

- JDK：17 / 21
- Maven：`E:\develop\apache-maven-3.9.4`（或系统默认）
- 后端 IDE：IntelliJ IDEA 2023.2.5；前端：VS Code；数据库：DataGrip 2024.1.1（`E:\develop\DataGrip 2024.1.1\bin`）
- 数据库：MySQL 8

## 后端架构约定

### 分层架构
`Controller → Service（接口 + impl）→ Mapper`。实体类放 `entity`，请求/响应对象放 `dto`/`vo`。

### 统一响应
所有接口返回 `{code, message, data}`，用统一 `Result<T>` 封装。code 取值约定在接口文档统一（建议 `1` 成功、`0` 失败）。用 `@RestControllerAdvice` 全局异常处理器统一处理业务异常、参数校验异常、未登录、无权限。

### 鉴权（JWT）
- 登录签发 JWT；前端通过 `Authorization: Bearer <token>` 携带。
- 拦截器统一校验 token，解析出当前用户 ID 放入 ThreadLocal（如 `UserContext`），请求结束清理。
- 未登录 / token 失效返回统一失败格式。

### 数据权限（重要）
- **每个用户只能查看和操作自己的数据**：后端一律从 ThreadLocal 取当前用户 ID，**不信任前端传入的 userId**；查询 / 更新 / 删除都要带当前用户 ID 条件校验。
- 动态可见性四档（仅自己 / 仅好友 / 仅圈子 / 广场）权限过滤**在后端完成**，禁止仅靠前端隐藏。

### 公共字段自动填充
表统一带 `create_time`、`update_time`。用 AOP（AspectJ）或 MyBatis 拦截器自动填充，避免每个 Service 手写。

### 分页
- 列表用 PageHelper：`PageHelper.startPage(pageNum, pageSize)` 紧跟 Mapper 查询。
- Feed 用游标分页（`(创建时间, 动态ID)` 复合游标），见《动态时间线FeedPRD.md》。

## 数据库约定

- 库 / 表 / 字段命名 snake_case；主键 `id`（bigint 自增）；时间 `datetime`。
- 逻辑关联，不强制物理外键；级联删除在业务层处理。

## 前端约定

- 基于 `原型图/*.html` 完善，主题风格与原型保持一致，复用原型已定义的 CSS 变量（如 `--primary:#5b7cfa`）。
- 富文本编辑器用 **WangEditor**（原生支持 @ 提及，配合打卡/@/# 扩展）。
- JS 用 ES6、变量 camelCase；CSS 用 BEM 命名。

## 部署架构

- **前后端分离**：本地开发 IDEA 跑后端、VS Code 跑前端、DataGrip 管 MySQL；前端 AJAX 调后端 API（需配 CORS）。
- 云端部署：前端静态文件 + 后端 jar + MySQL，独立 IP / 域名访问。
- 通知用**轮询**（前端定时拉取未读通知），不用 WebSocket。

## 代码风格

- Java：camelCase，Lombok 减少样板代码。
- JavaScript：ES6，camelCase。
- CSS：BEM。

## OSS 配置与文件规范

- 配置（AccessKey 走环境变量，**勿硬编码、勿提交版本库**）：
  - endpoint：`https://oss-cn-beijing.aliyuncs.com`
  - bucket：`wumi-2241`
  - region：`cn-beijing`
  - access-key-id / secret：`${OSS_ACCESS_KEY_ID}` / `${OSS_ACCESS_KEY_SECRET}`
- 上传走**后端中转**（前端 → 后端 → OSS），AccessKey 只存后端。
- 私有图（动态图）走签名 URL（15 分钟有效期）；头像公开访问。
- 存储路径用随机 UUID 防遍历。
- 动态删除时级联删除 OSS 图片。

## 安全规范（重要）

- **AccessKey、数据库密码、JWT 密钥等一律不写进代码 / CLAUDE.md / 版本库**，放环境变量或本地配置文件（加入 `.gitignore`）。
- 密码不明文存储；登录失败 5 次锁定 10 分钟；敏感词过滤；富文本做 XSS 白名单过滤。

## 关键业务规则速查（详见 `需求文档/`）

- 可见性四档四选一互斥；好友 = 直接好友 ∪ 圈子成员；圈子 15 人上限。
- 公告 = 广场动态勾选「公告」标志，固定置顶只显示最新 1 条（媒体 9 图、无视频外链）。
- 精品 = 管理员发布时勾选「精品」标志，图片最多 30 张 + 视频外链 5 个。
- 动态数据模型：`type`（普通 / 打卡）+ 独立标志（精品 / 公告，可叠加）；精品 + 公告叠加时媒体取交集（9 图无视频）。
- 图片普通 9 张、单张 ≤15MB；通知 30 天保留；动态删除硬删除并级联。
- 扩展功能（打卡 / @提及 / #引用 / 表情包）见《扩展功能需求.md》，核心原则：可见性地基、复用优先。
- AI 助手「哈基弥」见《AI助手功能需求.md》，核心红线：AI 视野 = 用户视野、只管己不管人。

## 开发流程

1. 需求 → 原型 → 接口文档（`开发文档/`）→ 后端 + 前端并行。
2. 接口改动先同步接口文档。
3. 涉及 3 个以上文件改动时，先输出实施方案确认后再编码。
