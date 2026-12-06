package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Notification {

    private Long id;
    private Long userId;      // 接收者用户ID
    private String type;      // like/comment/friend_request
    private Long actorId;     // 触发者用户ID
    private Long postId;      // 关联动态ID
    private Long circleId;    // 关联圈子ID
    private String content;   // 通知文案
    private Integer isRead;   // 0未读/1已读
    private LocalDateTime createTime;
}
