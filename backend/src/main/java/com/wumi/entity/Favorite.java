package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏实体，id 单调递增供收藏列表游标分页使用
 */
@Data
public class Favorite {

    private Long id;        // favorites.id 单调递增（游标用）
    private Long postId;    // 被收藏动态ID
    private Long userId;    // 收藏用户ID
    private LocalDateTime createTime;    // 收藏时间
}
