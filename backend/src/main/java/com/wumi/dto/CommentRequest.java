package com.wumi.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CommentRequest {

    @Size(max = 500, message = "回应不能超过 500 字")
    private String content;

    private Long stickerId; // 表情包ID（纯表情包回应时 content 可空）

    private List<Long> mentions; // @提及的用户ID
}
