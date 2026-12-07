package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminStickerVO {
    private Long id;
    private String url;          // 签名 URL
    private Long uploaderId;
    private String uploaderName;
    private String tag;
    private Integer status;
    private Integer useCount;
    private LocalDateTime createTime;
}
