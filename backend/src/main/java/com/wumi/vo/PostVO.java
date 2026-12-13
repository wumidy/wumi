package com.wumi.vo;

import com.wumi.dto.VideoLink;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 动态列表项响应 VO */
@Data
public class PostVO {

    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Integer visibility;
    private Integer imageCount;
    private boolean liked;
    private boolean favorited;
    private List<VideoLink> videos;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isFeatured;     // 是否精品
    private Integer isAnnouncement; // 是否公告
    private Integer type;           // 0普通/1打卡
    private String theme;           // 打卡主题
    private Integer streakDays;     // 打卡连续天数
    private Integer checkinStatus;  // 打卡状态 0进行中/1已完结
    private List<MentionVO> mentions; // @提及的用户（前端高亮跳转用）
    private List<QuotedPostVO> quotes; // #引用的帖子卡片
    private List<Long> circleIds;     // 仅圈子动态所属圈子 id（编辑预选）
    private List<String> circleNames; // 仅圈子动态所属圈子名（卡片标识）
    private List<PostImageVO> images;
    private LocalDateTime createTime;
}
