package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 评论/回应列表项 VO */
@Data
public class CommentVO {

    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Integer isAi;
    private List<MentionVO> mentions; // @提及的用户（高亮跳转用）
    private String stickerUrl; // 表情包URL（回应里发表情包时）
    private LocalDateTime createTime;
}
