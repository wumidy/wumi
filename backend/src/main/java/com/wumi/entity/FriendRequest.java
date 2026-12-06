package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendRequest {

    private Long id;
    private Long fromUser;
    private Long toUser;
    private Integer status; // 0待处理/1同意/2拒绝/3忽略
    private LocalDateTime createTime;
}
