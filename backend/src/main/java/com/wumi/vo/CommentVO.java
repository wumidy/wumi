package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {

    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Integer isAi;
    private LocalDateTime createTime;
}
