package com.wumi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CommentRequest {

    @NotBlank(message = "回应内容不能为空")
    @Size(max = 500, message = "回应不能超过 500 字")
    private String content;

    private List<Long> mentions; // @提及的用户ID
}
