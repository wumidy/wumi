package com.wumi.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Post {

    private Long id;
    private Long userId;
    private Integer type;          // 0普通/1打卡
    private String content;
    private Integer visibility;    // 0仅自己/1仅好友/2仅圈子/3广场
    private Integer isFeatured;    // 是否精品
    private Integer isAnnouncement;// 是否公告
    private Integer streakDays;    // 打卡连续天数
    private String theme;          // 打卡主题
    private Integer imageCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isEdited;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
