package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostVO {

    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Integer visibility;
    private Integer imageCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isFeatured;     // 是否精品
    private Integer isAnnouncement; // 是否公告
    private List<Long> circleIds;     // 仅圈子动态所属圈子 id（编辑预选）
    private List<String> circleNames; // 仅圈子动态所属圈子名（卡片标识）
    private List<PostImageVO> images;
    private LocalDateTime createTime;
}
