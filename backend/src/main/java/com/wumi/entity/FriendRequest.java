package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友申请实体，记录申请双方与处理状态
 */
@Data
public class FriendRequest {

    private Long id;    // 主键
    private Long fromUser;    // 发起申请的用户ID
    private Long toUser;    // 接收申请的用户ID
    private Integer status; // 0待处理/1同意/2拒绝/3忽略
    private LocalDateTime createTime;    // 申请时间
}
