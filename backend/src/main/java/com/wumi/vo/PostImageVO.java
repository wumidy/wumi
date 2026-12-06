package com.wumi.vo;

import lombok.Data;

@Data
public class PostImageVO {

    private String url;
    private String thumbUrl;
    private String key; // 供编辑回填
}
