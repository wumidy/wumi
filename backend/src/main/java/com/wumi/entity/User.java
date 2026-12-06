package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {

    private Long id;
    private String username;
    private String displayName;      // 显示名（可空，空则用 username）
    private String password;
    private String email;
    private String avatar;
    private String bio;
    private Integer status;          // 0待审核/1已启用/2已驳回/3已禁用
    private Integer isAdmin;         // 0否/1是
    private Integer loginFailCount;
    private LocalDateTime lockUntil;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
