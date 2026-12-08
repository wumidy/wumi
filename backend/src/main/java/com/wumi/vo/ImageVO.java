package com.wumi.vo;

import lombok.Data;

/** 图片上传结果 VO */
@Data
public class ImageVO {

    private String url;      // 签名 URL（立即预览用）
    private String thumbUrl; // 签名 URL（缩略图占位）
    private String key;      // OSS key（持久化用）
}
