package com.wumi.vo;

import lombok.Data;

/** 圈子列表项 VO */
@Data
public class CircleVO {

    private Long id;
    private String name;
    private String avatar;
    private Long ownerId;
    private Integer memberCount;
}
