package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplyVO {

    private Long id;
    private Long fromUser;
    private Integer status;
    private LocalDateTime createTime;
    private String username; // 申请人用户名
    private String avatar;   // 申请人头像（签名 URL）
}
