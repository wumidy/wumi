package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.PostService;
import com.wumi.vo.FeedVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Feed 流接口：按视图类型查询动态时间线。 */
@RestController
@RequestMapping("/api")
public class FeedController {

    private final PostService postService;

    public FeedController(PostService postService) {
        this.postService = postService;
    }

    /** 动态 Feed 流。入参：type 视图类型（广场/好友/圈子/个人等）、circleId/userId 可选过滤、cursor 游标、limit 数量；返回 Feed；需登录。 */
    @GetMapping("/feed")
    public Result<FeedVO> feed(@RequestParam String type,
                               @RequestParam(required = false) Long circleId,
                               @RequestParam(required = false) Long userId,
                               @RequestParam(required = false) String cursor,
                               @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(postService.feed(type, circleId, userId, cursor, limit));
    }
}
