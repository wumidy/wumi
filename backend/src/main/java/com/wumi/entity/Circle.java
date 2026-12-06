package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Circle {

    private Long id;
    private String name;
    private String avatar;
    private Long ownerId;
    private LocalDateTime createTime;
}
