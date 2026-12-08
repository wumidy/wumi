package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 好友申请列表项 VO */
@Data
public class ApplyVO {

    private Long id;
    private Long fromUser;
    private Integer status; // 0待处理/1同意/2拒绝/3忽略
    private LocalDateTime createTime;
    private String username; // 申请人用户名
    private String avatar;   // 申请人头像（签名 URL）
}
