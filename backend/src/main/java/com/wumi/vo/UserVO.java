package com.wumi.vo;

import lombok.Data;

/** 用户信息 VO */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String displayName;
    private String email;
    private String avatar;
    private String bio;
    private Integer isAdmin; // 0否/1是
}
