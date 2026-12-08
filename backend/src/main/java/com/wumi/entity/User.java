package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，含注册审核、管理员标记与登录锁定信息
 */
@Data
public class User {

    private Long id;    // 主键
    private String username;    // 用户名（登录用）
    private String displayName;      // 显示名（可空，空则用 username）
    private String password;    // 密码（加密存储）
    private String email;    // 邮箱
    private String avatar;    // 头像
    private String bio;    // 个人简介
    private Integer status;          // 0待审核/1已启用/2已驳回/3已禁用
    private Integer isAdmin;         // 0否/1是
    private Integer loginFailCount;    // 登录失败次数（连续5次锁定10分钟）
    private LocalDateTime lockUntil;    // 锁定截止时间
    private LocalDateTime createTime;    // 创建时间
    private LocalDateTime updateTime;    // 更新时间
}
