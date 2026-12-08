package com.wumi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 创建圈子请求体 */
@Data
public class CircleCreateRequest {

    @NotBlank(message = "圈子名称不能为空")
    @Size(min = 2, max = 20, message = "圈子名称需 2-20 字符")
    private String name;

    private String avatar;
}
