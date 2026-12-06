package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String email;
    private Integer status;
    private LocalDateTime createTime;
}
