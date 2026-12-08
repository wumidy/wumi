package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.common.UserContext;
import com.wumi.dto.AiChatRequest;
import com.wumi.service.AiService;
import com.wumi.vo.AiChatVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** AI 助手「哈基弥」接口：聊天解读与手动召唤评论。 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    /** AI 聊天/解读（可带帖子上下文）。入参：req.message 消息、req.postId 可选帖子ID；返回 AI 回复；需登录。 */
    @PostMapping("/chat")
    public Result<AiChatVO> chat(@RequestBody AiChatRequest req) {
        return Result.ok(aiService.chat(UserContext.getRequired(), req.getMessage(), req.getPostId()));
    }

    /** 手动召唤哈基弥到指定帖子下评论。入参：postId 帖子ID；返回 {comment: 评论内容}；需登录。 */
    @PostMapping("/posts/{postId}/summon")
    public Result<Map<String, Object>> summon(@PathVariable Long postId) {
        String comment = aiService.summon(UserContext.getRequired(), postId);
        return Result.ok(Map.of("comment", comment));
    }
}
