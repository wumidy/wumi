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

/** 打卡接口：打卡日历与打卡动态 Feed。 */
@RestController
@RequestMapping("/api/checkins")
public class CheckinController {

    private final CheckinService checkinService;
    private final PostService postService;

    public CheckinController(CheckinService checkinService, PostService postService) {
        this.checkinService = checkinService;
        this.postService = postService;
    }

    /** 查询某年某月打卡日历。入参：year 年份、month 月份；返回当月打卡日列表；需登录。 */
    @GetMapping("/calendar")
    public Result<List<CheckinDayVO>> calendar(@RequestParam int year, @RequestParam int month) {
        return Result.ok(checkinService.calendar(year, month));
    }

    /** 打卡动态 Feed（游标分页）。入参：cursor 游标、limit 数量；返回 Feed；需登录。 */
    @GetMapping
    public Result<FeedVO> list(@RequestParam(required = false) String cursor,
                               @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(postService.checkinFeed(cursor, limit));
    }
}
