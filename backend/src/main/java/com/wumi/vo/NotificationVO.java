package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 通知列表项 VO */
@Data
public class NotificationVO {

    private Long id;
    private String type; // like/comment/friend_request/checkin_reminder/mention/mention_denied
    private Long actorId;
    private String actorName;
    private String actorAvatar;
    private Long postId;
    private Long circleId;
    private String content;
    private Integer isRead; // 0未读/1已读
    private LocalDateTime createTime;
}
