package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.PostService;
import com.wumi.vo.FeedVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FeedController {

    private final PostService postService;

    public FeedController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/feed")
    public Result<FeedVO> feed(@RequestParam String type,
                               @RequestParam(required = false) Long circleId,
                               @RequestParam(required = false) Long userId,
                               @RequestParam(required = false) String cursor,
                               @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(postService.feed(type, circleId, userId, cursor, limit));
    }
}
