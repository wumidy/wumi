package com.wumi.entity;

import lombok.Data;

/**
 * 动态-圈子关联实体，可见性为「仅圈子」时记录动态所属圈子
 */
@Data
public class PostCircle {

    private Long id;    // 主键
    private Long postId;    // 动态ID
    private Long circleId;    // 圈子ID
}
