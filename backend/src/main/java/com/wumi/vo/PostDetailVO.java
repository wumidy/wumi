package com.wumi.vo;

import lombok.Data;

import java.util.List;

/** 动态详情响应 VO */
@Data
public class PostDetailVO {

    private PostVO post;
    private List<String> likeNames;
    private List<CommentVO> comments;
}
