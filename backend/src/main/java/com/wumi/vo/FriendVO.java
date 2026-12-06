package com.wumi.vo;

import lombok.Data;

@Data
public class FriendVO {

    private Long id;
    private String username;
    private String avatar;
    private Integer source; // 1 直接好友 / 2 圈子成员
}
