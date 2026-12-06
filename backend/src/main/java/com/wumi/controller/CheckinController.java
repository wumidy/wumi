package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.CheckinService;
import com.wumi.service.PostService;
import com.wumi.vo.CheckinDayVO;
import com.wumi.vo.FeedVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/checkins")
public class CheckinController {

    private final CheckinService checkinService;
    private final PostService postService;

    public CheckinController(CheckinService checkinService, PostService postService) {
        this.checkinService = checkinService;
        this.postService = postService;
    }

    @GetMapping("/calendar")
    public Result<List<CheckinDayVO>> calendar(@RequestParam int year, @RequestParam int month) {
        return Result.ok(checkinService.calendar(year, month));
    }

    @GetMapping
    public Result<FeedVO> list(@RequestParam(required = false) String cursor,
                               @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(postService.checkinFeed(cursor, limit));
    }
}
