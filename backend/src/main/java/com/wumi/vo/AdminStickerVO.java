package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 后台表情包列表项 VO */
@Data
public class AdminStickerVO {
    private Long id;
    private String url;          // 签名 URL
    private Long uploaderId;
    private String uploaderName;
    private String tag;
    private Integer status; // 0待审核/1已通过/2已驳回
    private Integer useCount;
    private LocalDateTime createTime;
}
