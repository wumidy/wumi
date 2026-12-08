package com.wumi.vo;

import lombok.Data;

import java.util.List;

/** 动态时间线响应 VO */
@Data
public class FeedVO {

    private String nextCursor; // 下一页游标（游标分页）
    private List<PostVO> list;
    private PostVO announcement; // 广场视图最新公告
}
