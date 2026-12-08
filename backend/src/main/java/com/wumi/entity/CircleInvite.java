package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 圈子邀请码实体，用于生成邀请链接拉好友入圈
 */
@Data
public class CircleInvite {

    private Long id;    // 主键
    private Long circleId;    // 圈子ID
    private String code;    // 邀请码
    private Integer status; // 1有效/0作废
    private Long createdBy;    // 创建人用户ID
    private LocalDateTime createTime;    // 创建时间
}
