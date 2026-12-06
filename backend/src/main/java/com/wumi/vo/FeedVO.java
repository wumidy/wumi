package com.wumi.vo;

import lombok.Data;

import java.util.List;

@Data
public class FeedVO {

    private String nextCursor;
    private List<PostVO> list;
    private PostVO announcement; // 广场视图最新公告
}
