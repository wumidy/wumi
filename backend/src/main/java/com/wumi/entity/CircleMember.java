package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CircleMember {

    private Long id;
    private Long circleId;
    private Long userId;
    private Integer role; // 1圈主/0成员
    private LocalDateTime joinTime;
}
