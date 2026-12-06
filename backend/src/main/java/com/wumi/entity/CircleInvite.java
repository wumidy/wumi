package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CircleInvite {

    private Long id;
    private Long circleId;
    private String code;
    private Integer status; // 1有效/0作废
    private Long createdBy;
    private LocalDateTime createTime;
}
