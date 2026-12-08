package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 圈子成员 VO */
@Data
public class CircleMemberVO {

    private Long userId;
    private Integer role; // 1圈主/0成员
    private LocalDateTime joinTime;
    private String username;
    private String avatar;
}
