package com.wumi.vo;

import lombok.Data;

import java.util.List;

@Data
public class CircleDetailVO {

    private Long id;
    private String name;
    private String avatar;
    private Long ownerId;
    private List<CircleMemberVO> members;
}
