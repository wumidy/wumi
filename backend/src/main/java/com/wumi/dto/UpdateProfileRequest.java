package com.wumi.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/** 修改个人资料请求体 */
@Data
public class UpdateProfileRequest {

    @Size(max = 30, message = "显示名不能超过 30 字")
    private String displayName;

    @Size(max = 255, message = "头像地址过长")
    private String avatar;

    @Size(max = 200, message = "简介不能超过 200 字")
    private String bio;
}
