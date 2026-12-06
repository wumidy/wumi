package com.wumi.vo;

import lombok.Data;

import java.util.List;

@Data
public class PostDetailVO {

    private PostVO post;
    private List<String> likeNames;
    private List<CommentVO> comments;
}
