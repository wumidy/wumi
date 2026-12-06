package com.wumi.vo;

import lombok.Data;

@Data
public class CircleVO {

    private Long id;
    private String name;
    private String avatar;
    private Long ownerId;
    private Integer memberCount;
}
