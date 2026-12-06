package com.wumi.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {

    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Integer isAi;
    private List<MentionVO> mentions; // @提及的用户（高亮跳转用）
    private LocalDateTime createTime;
}
