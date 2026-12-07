-- ============================================================
-- wumi 数据库建表脚本
-- 依据：开发文档/数据库设计.md
-- 执行：mysql -u root -p < schema.sql （或 DataGrip 中执行）
-- 注意：库名 wumi 为默认值，可自行修改
-- ============================================================

CREATE DATABASE IF NOT EXISTS wumi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE wumi;

-- 1. 用户表
CREATE TABLE users (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username          VARCHAR(20)  NOT NULL COMMENT '用户名(3-20字符,唯一)',
    display_name      VARCHAR(30)  DEFAULT NULL COMMENT '显示名(可空,空则用username)',
    password          VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    email             VARCHAR(100) NOT NULL COMMENT '邮箱',
    avatar            VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    bio               VARCHAR(200) DEFAULT NULL COMMENT '简介',
    status            TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核/1已启用/2已驳回/3已禁用',
    is_admin          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否管理员 0否/1是',
    login_fail_count  INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    lock_until        DATETIME     DEFAULT NULL COMMENT '锁定截止时间',
    create_time       DATETIME     NOT NULL COMMENT '创建时间',
    update_time       DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 注册邀请码
CREATE TABLE invite_codes (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    code        VARCHAR(50) NOT NULL COMMENT '邀请码',
    inviter_id  BIGINT      NOT NULL COMMENT '邀请人用户ID',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1有效/0作废',
    create_time DATETIME    NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='注册邀请码';

-- 3. 圈子邀请码
CREATE TABLE circle_invites (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    circle_id   BIGINT      NOT NULL COMMENT '圈子ID',
    code        VARCHAR(50) NOT NULL COMMENT '邀请码',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1有效/0作废',
    created_by  BIGINT      NOT NULL COMMENT '创建人(圈主)用户ID',
    create_time DATETIME    NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_circle (circle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='圈子邀请码';

-- 4. 直接好友关系
CREATE TABLE friendships (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id     BIGINT   NOT NULL COMMENT '用户(较小ID)',
    friend_id   BIGINT   NOT NULL COMMENT '好友(较大ID)',
    create_time DATETIME NOT NULL COMMENT '建立时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_pair (user_id, friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='直接好友关系';

-- 5. 圈子
CREATE TABLE circles (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '圈子ID',
    name        VARCHAR(20) NOT NULL COMMENT '圈子名(2-20字符)',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '圈子头像URL',
    owner_id    BIGINT      NOT NULL COMMENT '圈主用户ID',
    create_time DATETIME    NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='圈子';

-- 6. 圈子成员
CREATE TABLE circle_members (
    id        BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    circle_id BIGINT   NOT NULL COMMENT '圈子ID',
    user_id   BIGINT   NOT NULL COMMENT '用户ID',
    role      TINYINT  NOT NULL DEFAULT 0 COMMENT '1圈主/0成员',
    join_time DATETIME NOT NULL COMMENT '加入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_circle_user (circle_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='圈子成员';

-- 7. 动态/帖子
CREATE TABLE posts (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '动态ID',
    user_id         BIGINT       NOT NULL COMMENT '作者用户ID',
    type            TINYINT      NOT NULL DEFAULT 0 COMMENT '0普通/1打卡',
    content         TEXT         DEFAULT NULL COMMENT '富文本正文(HTML)',
    visibility      TINYINT      NOT NULL COMMENT '0仅自己/1仅好友/2仅圈子/3广场',
    is_featured     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否精品',
    is_announcement TINYINT      NOT NULL DEFAULT 0 COMMENT '是否公告',
    streak_days     INT          DEFAULT NULL COMMENT '打卡连续天数',
    theme           VARCHAR(50)  DEFAULT NULL COMMENT '打卡主题',
    checkin_date    DATE         DEFAULT NULL COMMENT '打卡日期(仅type=1时写入,用于防刷唯一约束)',
    checkin_status  TINYINT      NOT NULL DEFAULT 0 COMMENT '打卡状态(0进行中/1已完结)',
    image_count     INT          NOT NULL DEFAULT 0 COMMENT '图片数(冗余)',
    like_count      INT          NOT NULL DEFAULT 0 COMMENT '喜欢数(冗余)',
    comment_count   INT          NOT NULL DEFAULT 0 COMMENT '回应数(冗余)',
    is_edited       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已编辑',
    create_time     DATETIME     NOT NULL COMMENT '发布时间',
    update_time     DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_visibility_time (visibility, create_time),
    KEY idx_user_time (user_id, create_time),
    KEY idx_type_time (type, create_time),
    UNIQUE KEY uk_checkin (user_id, theme, checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态/帖子';

-- 8. 动态媒体（图片 + 视频外链）
CREATE TABLE posts_media (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    post_id          BIGINT       NOT NULL COMMENT '动态ID',
    type             TINYINT      NOT NULL COMMENT '0图片/1视频外链',
    url              VARCHAR(500) NOT NULL COMMENT '图片OSS URL或视频外链URL',
    thumb_url        VARCHAR(500) DEFAULT NULL COMMENT '缩略图URL',
    sort_order       INT          NOT NULL DEFAULT 0 COMMENT '排序',
    position_in_body INT          DEFAULT NULL COMMENT '正文插入位置标记',
    create_time      DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_post_order (post_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态媒体';

-- 9. 「仅圈子」动态的圈子关联
CREATE TABLE post_circles (
    id        BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    post_id   BIGINT NOT NULL COMMENT '动态ID',
    circle_id BIGINT NOT NULL COMMENT '圈子ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_circle (post_id, circle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仅圈子动态的圈子关联';

-- 10. @提及关联
CREATE TABLE mentions (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    post_id     BIGINT   NOT NULL COMMENT '动态ID',
    comment_id  BIGINT   DEFAULT NULL COMMENT '评论ID(评论@时写入,帖子@为NULL)',
    user_id     BIGINT   NOT NULL COMMENT '被提及用户ID',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_comment_user (post_id, comment_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='@提及关联';

-- 11. #引用关联
CREATE TABLE quotes (
    id             BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    post_id        BIGINT   NOT NULL COMMENT '新帖ID(引用者)',
    quoted_post_id BIGINT   NOT NULL COMMENT '被引用原帖ID',
    create_time    DATETIME NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_post (post_id),
    KEY idx_quoted (quoted_post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='#引用关联';

-- 12. 点赞
CREATE TABLE likes (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    post_id     BIGINT   NOT NULL COMMENT '动态ID',
    user_id     BIGINT   NOT NULL COMMENT '点赞用户ID',
    create_time DATETIME NOT NULL COMMENT '点赞时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_user (post_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞';

-- 13. 回应/评论
CREATE TABLE comments (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    post_id     BIGINT       NOT NULL COMMENT '动态ID',
    user_id     BIGINT       DEFAULT NULL COMMENT '回应用户ID(AI评论为空)',
    content     VARCHAR(500) DEFAULT NULL COMMENT '回应内容(纯表情包时为空)',
    sticker_id  BIGINT       DEFAULT NULL COMMENT '表情包ID(回应里发表情包时用)',
    is_ai       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否AI评论 0否/1是',
    create_time DATETIME     NOT NULL COMMENT '回应时间',
    PRIMARY KEY (id),
    KEY idx_post_time (post_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回应/评论';

-- 14. 收藏
CREATE TABLE favorites (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID(单调递增,游标分页用)',
    post_id     BIGINT   NOT NULL COMMENT '动态ID',
    user_id     BIGINT   NOT NULL COMMENT '收藏用户ID',
    create_time DATETIME NOT NULL COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_user (post_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏';

-- 15. 表情包
CREATE TABLE stickers (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    url         VARCHAR(500) NOT NULL COMMENT '表情包图片URL',
    uploader_id BIGINT       NOT NULL COMMENT '上传者用户ID',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核/1已通过/2已驳回',
    tag         VARCHAR(20)  DEFAULT NULL COMMENT '标签',
    use_count   INT          NOT NULL DEFAULT 0 COMMENT '使用次数',
    create_time DATETIME     NOT NULL COMMENT '上传时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表情包';

-- 16. 通知
CREATE TABLE notifications (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id     BIGINT       NOT NULL COMMENT '接收者用户ID',
    type        VARCHAR(30)  NOT NULL COMMENT 'friend_request/like/comment/mention/mention_denied/quote/circle_member/announcement',
    actor_id    BIGINT       DEFAULT NULL COMMENT '触发者用户ID',
    post_id     BIGINT       DEFAULT NULL COMMENT '关联动态ID',
    circle_id   BIGINT       DEFAULT NULL COMMENT '关联圈子ID',
    content     VARCHAR(500) DEFAULT NULL COMMENT '通知文案',
    is_read     TINYINT      NOT NULL DEFAULT 0 COMMENT '0未读/1已读',
    create_time DATETIME     NOT NULL COMMENT '通知时间',
    PRIMARY KEY (id),
    KEY idx_user_read_time (user_id, is_read, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知';

-- 17. AI 聊天记录
CREATE TABLE ai_chat_messages (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id     BIGINT      NOT NULL COMMENT '用户ID',
    role        VARCHAR(10) NOT NULL COMMENT 'user/assistant',
    content     TEXT        NOT NULL COMMENT '消息内容',
    post_id     BIGINT      DEFAULT NULL COMMENT '关联帖子(解读上下文)',
    create_time DATETIME    NOT NULL COMMENT '时间',
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI聊天记录';

-- 18. 好友申请（补表：好友申请流程单独存，friendships 只存已建立好友）
CREATE TABLE friend_requests (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    from_user   BIGINT   NOT NULL COMMENT '申请发起人',
    to_user     BIGINT   NOT NULL COMMENT '接收人',
    status      TINYINT  NOT NULL DEFAULT 0 COMMENT '0待处理/1同意/2拒绝/3忽略',
    create_time DATETIME NOT NULL COMMENT '申请时间',
    PRIMARY KEY (id),
    KEY idx_to_status (to_user, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友申请';

-- 19. AI 调用限流记录
CREATE TABLE ai_usage (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id     BIGINT      NOT NULL COMMENT '触发用户ID(type=auto时为帖子作者)',
    type        VARCHAR(16) NOT NULL COMMENT 'chat聊天/summon召唤/auto主动评论',
    create_time DATETIME    NOT NULL COMMENT '触发时间',
    PRIMARY KEY (id),
    KEY idx_user_type_time (user_id, type, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI调用限流记录';
