package com.wumi.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 动态实体，type 区分普通/打卡，精品与公告为可叠加标志位
 */
@Data
public class Post {

    private Long id;    // 主键
    private Long userId;    // 发布者用户ID
    private Integer type;          // 0普通/1打卡
    private String content;    // 动态正文
    private Integer visibility;    // 0仅自己/1仅好友/2仅圈子/3广场
    private Integer isFeatured;    // 是否精品
    private Integer isAnnouncement;// 是否公告
    private Integer streakDays;    // 打卡连续天数
    private String theme;          // 打卡主题
    private LocalDate checkinDate; // 打卡日期（type=1 时写入）
    private Integer checkinStatus; // 打卡状态 0进行中/1已完结
    private Integer imageCount;    // 图片数量
    private Integer likeCount;    // 点赞数
    private Integer commentCount;    // 评论数
    private Integer isEdited;    // 是否已编辑 0否/1是
    private LocalDateTime createTime;    // 创建时间
    private LocalDateTime updateTime;    // 更新时间
}
