package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体，仅保留 30 天，由前端轮询拉取
 */
@Data
public class Notification {

    private Long id;    // 主键
    private Long userId;      // 接收者用户ID
    private String type;      // like/comment/friend_request
    private Long actorId;     // 触发者用户ID
    private Long postId;      // 关联动态ID
    private Long circleId;    // 关联圈子ID
    private String content;   // 通知文案
    private Integer isRead;   // 0未读/1已读
    private LocalDateTime createTime;    // 创建时间
}
