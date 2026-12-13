package com.wumi.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/** 发布动态请求体 */
@Data
public class PostRequest {

    @Size(max = 20000, message = "正文过长")
    private String content;

    private Integer visibility; // 0仅自己/1仅好友/2仅圈子/3广场

    private Integer type;       // 0普通/1打卡
    @Size(max = 50, message = "打卡主题不能超过 50 字")
    private String theme;       // 打卡主题（type=1 时必填，≤50 字）
    private Boolean finish;     // 是否完结打卡（type=1 时用）

    private List<Long> circleIds; // visibility=2 时传，所选圈子

    private Boolean featured;     // 精品标志（仅管理员）
    private Boolean announcement; // 公告标志（仅管理员）

    private List<PostImageRequest> images;
    private List<VideoLink> videos;

    private List<Long> mentions;   // @提及的用户ID列表

    private List<Long> quotes;     // #引用的帖子ID列表
}
