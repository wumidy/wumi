package com.wumi.vo;

import lombok.Data;

/** 好友列表项 VO */
@Data
public class FriendVO {

    private Long id;
    private String username;    // 唯一 handle（@提及用）
    private String displayName; // 显示名（列表展示用）
    private String avatar;
    private Integer source; // 1 直接好友 / 2 圈子成员
}
