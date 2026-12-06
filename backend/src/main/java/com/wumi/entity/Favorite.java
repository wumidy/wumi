package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Favorite {

    private Long id;        // favorites.id 单调递增（游标用）
    private Long postId;
    private Long userId;
    private LocalDateTime createTime;
}
