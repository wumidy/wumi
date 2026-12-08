package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 圈子实体，熟人小圈，成员上限 15 人
 */
@Data
public class Circle {

    private Long id;    // 主键
    private String name;    // 圈子名称
    private String avatar;    // 圈子头像
    private Long ownerId;    // 圈主用户ID
    private LocalDateTime createTime;    // 创建时间
}
