package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 使用记录实体，用于统计与限制聊天/召唤/主动评论的用量
 */
@Data
public class AiUsage {

    private Long id;    // 主键
    private Long userId;    // 触发用户ID（type=auto 时为帖子作者）
    private String type;    // chat聊天 / summon召唤 / auto主动评论
    private LocalDateTime createTime;    // 使用时间
}
