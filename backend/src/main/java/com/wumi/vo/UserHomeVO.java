package com.wumi.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserHomeVO {

    private Long id;
    private String username;
    private String displayName;
    private String avatar;
    private String bio;
    private Boolean isFriend;
    private List<Object> posts; // 动态列表，T1.4 补
}
