package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论实体，支持普通文字评论、表情包回应与 AI 评论
 */
@Data
public class Comment {

    private Long id;    // 主键
    private Long postId;    // 所属动态ID
    private Long userId;    // AI 评论时为空
    private String content;    // 评论内容
    private Long stickerId;  // 表情包ID（回应里发表情包）
    private Integer isAi;    // 是否AI评论 0否/1是
    private LocalDateTime createTime;    // 创建时间
}
