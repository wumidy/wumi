package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.dto.CommentRequest;
import com.wumi.service.InteractionService;
import com.wumi.vo.FeedVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/posts/{id}/like")
    public Result<Map<String, Object>> like(@PathVariable Long id) {
        return Result.ok(interactionService.toggleLike(id));
    }

    @PostMapping("/posts/{id}/comments")
    public Result<Long> comment(@PathVariable Long id, @Valid @RequestBody CommentRequest req) {
        return Result.ok(interactionService.comment(id, req.getContent(), req.getStickerId(), req.getMentions()));
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        interactionService.deleteComment(id);
        return Result.ok();
    }

    @PostMapping("/posts/{id}/favorite")
    public Result<Map<String, Object>> favorite(@PathVariable Long id) {
        return Result.ok(interactionService.toggleFavorite(id));
    }

    @GetMapping("/favorites")
    public Result<FeedVO> favorites(@RequestParam(required = false) Long cursor,
                                    @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(interactionService.favorites(cursor, limit));
    }
}
