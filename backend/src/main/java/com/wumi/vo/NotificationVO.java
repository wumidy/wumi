package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationVO {

    private Long id;
    private String type;
    private Long actorId;
    private String actorName;
    private String actorAvatar;
    private Long postId;
    private Long circleId;
    private String content;
    private Integer isRead;
    private LocalDateTime createTime;
}
