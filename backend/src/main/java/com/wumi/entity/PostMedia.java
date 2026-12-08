package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 动态媒体实体，图片存 OSS key，视频为外链 URL
 */
@Data
public class PostMedia {

    private Long id;    // 主键
    private Long postId;    // 所属动态ID
    private Integer type;          // 0图片/1视频外链
    private String url;            // OSS key（图片）
    private String thumbUrl;       // 缩略图 key（占位同 url）
    private Integer sortOrder;    // 媒体排序
    private Integer positionInBody;    // 在正文中的插入位置
    private LocalDateTime createTime;    // 创建时间
}
