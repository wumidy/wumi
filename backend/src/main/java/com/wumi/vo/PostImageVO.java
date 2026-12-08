package com.wumi.vo;

import lombok.Data;

/** 动态图片 VO */
@Data
public class PostImageVO {

    private String url;
    private String thumbUrl;
    private String key; // 供编辑回填
}
