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

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public Result<AiChatVO> chat(@RequestBody AiChatRequest req) {
        return Result.ok(aiService.chat(UserContext.getRequired(), req.getMessage(), req.getPostId()));
    }

    @PostMapping("/posts/{postId}/summon")
    public Result<Map<String, Object>> summon(@PathVariable Long postId) {
        String comment = aiService.summon(UserContext.getRequired(), postId);
        return Result.ok(Map.of("comment", comment));
    }
}
