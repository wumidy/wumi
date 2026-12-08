package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 后台用户列表项 VO */
@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String email;
    private Integer status; // 0待审核/1已启用/2已驳回/3已禁用
    private LocalDateTime createTime;
}
