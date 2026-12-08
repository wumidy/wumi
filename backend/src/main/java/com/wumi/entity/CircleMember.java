package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 圈子成员实体，记录用户与圈子的归属关系及角色
 */
@Data
public class CircleMember {

    private Long id;    // 主键
    private Long circleId;    // 圈子ID
    private Long userId;    // 成员用户ID
    private Integer role; // 1圈主/0成员
    private LocalDateTime joinTime;    // 入圈时间
}
