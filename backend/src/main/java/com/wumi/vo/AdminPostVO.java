package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminPostVO {

    private Long id;
    private String content;
    private String author;
    private LocalDateTime createTime;
}
