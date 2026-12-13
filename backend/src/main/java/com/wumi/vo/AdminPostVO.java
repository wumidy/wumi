package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 后台帖子列表项 VO */
@Data
public class AdminPostVO {

    private Long id;
    private Long postId;
    private String type;
    private String content;
    private String author;
    private LocalDateTime createTime;
}
