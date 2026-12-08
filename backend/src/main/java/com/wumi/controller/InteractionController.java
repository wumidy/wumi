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

/** 互动接口：点赞、评论、删除评论、收藏与收藏列表。 */
@RestController
@RequestMapping("/api")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    /** 点赞/取消点赞。入参：id 帖子ID；返回 {liked, likeCount}；需登录。 */
    @PostMapping("/posts/{id}/like")
    public Result<Map<String, Object>> like(@PathVariable Long id) {
        return Result.ok(interactionService.toggleLike(id));
    }

    /** 发表评论。入参：id 帖子ID、req（内容/表情包/@提及）；返回评论 ID；需登录。 */
    @PostMapping("/posts/{id}/comments")
    public Result<Long> comment(@PathVariable Long id, @Valid @RequestBody CommentRequest req) {
        return Result.ok(interactionService.comment(id, req.getContent(), req.getStickerId(), req.getMentions()));
    }

    /** 删除评论。入参：id 评论ID；返回空；需登录（作者本人）。 */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        interactionService.deleteComment(id);
        return Result.ok();
    }

    /** 收藏/取消收藏。入参：id 帖子ID；返回 {favorited}；需登录。 */
    @PostMapping("/posts/{id}/favorite")
    public Result<Map<String, Object>> favorite(@PathVariable Long id) {
        return Result.ok(interactionService.toggleFavorite(id));
    }

    /** 收藏列表（游标分页）。入参：cursor 游标、limit 数量；返回 Feed；需登录。 */
    @GetMapping("/favorites")
    public Result<FeedVO> favorites(@RequestParam(required = false) Long cursor,
                                    @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(interactionService.favorites(cursor, limit));
    }
}
