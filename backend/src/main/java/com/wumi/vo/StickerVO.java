package com.wumi.vo;

import lombok.Data;

/** 表情包 VO */
@Data
public class StickerVO {
    private Long id;
    private String url;       // 签名 URL
    private String tag;
    private Integer status;   // 我的列表时返回（0待审核/1已通过/2已驳回）
    private Integer useCount;
}
