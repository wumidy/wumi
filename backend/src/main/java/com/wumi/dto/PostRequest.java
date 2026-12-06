package com.wumi.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostRequest {

    @Size(max = 20000, message = "正文过长")
    private String content;

    private Integer visibility; // 0仅自己/1仅好友/2仅圈子/3广场

    private List<Long> circleIds; // visibility=2 时传，所选圈子

    private Boolean featured;     // 精品标志（仅管理员）
    private Boolean announcement; // 公告标志（仅管理员）

    private List<PostImageRequest> images;
}
