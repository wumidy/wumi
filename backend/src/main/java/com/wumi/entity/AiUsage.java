package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiUsage {

    private Long id;
    private Long userId;    // 触发用户ID（type=auto 时为帖子作者）
    private String type;    // chat聊天 / summon召唤 / auto主动评论
    private LocalDateTime createTime;
}
