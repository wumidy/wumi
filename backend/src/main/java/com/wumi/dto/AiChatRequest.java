package com.wumi.dto;

import lombok.Data;

/** AI 哈基弥聊天请求体 */
@Data
public class AiChatRequest {

    private String message;   // 用户输入
    private Long postId;      // 可选：带入解读的帖子ID
}
