package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {

    private Long id;
    private Long postId;
    private Long userId;    // AI 评论时为空
    private String content;
    private Long stickerId;  // 表情包ID（回应里发表情包）
    private Integer isAi;
    private LocalDateTime createTime;
}
