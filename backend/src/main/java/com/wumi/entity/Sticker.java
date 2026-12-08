package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 表情包实体，用户上传后需管理员审核方可使用
 */
@Data
public class Sticker {

    private Long id;    // 主键
    private String url;          // OSS 存储 key
    private Long uploaderId;     // 上传者用户 ID
    private Integer status;      // 0待审核/1已通过/2已驳回
    private String tag;          // 标签（搞笑/日常/动物）
    private Integer useCount;    // 使用次数
    private LocalDateTime createTime;    // 创建时间
}
