package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostMedia {

    private Long id;
    private Long postId;
    private Integer type;          // 0图片/1视频外链
    private String url;            // OSS key（图片）
    private String thumbUrl;       // 缩略图 key（占位同 url）
    private Integer sortOrder;
    private Integer positionInBody;
    private LocalDateTime createTime;
}
