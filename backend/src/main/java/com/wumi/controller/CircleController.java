package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.dto.CircleCreateRequest;
import com.wumi.service.CircleService;
import com.wumi.vo.CircleDetailVO;
import com.wumi.vo.CircleVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 圈子接口：创建、查询、加入、退出、成员管理、解散与邀请码。 */
@RestController
@RequestMapping("/api/circles")
public class CircleController {

    private final CircleService circleService;

    public CircleController(CircleService circleService) {
        this.circleService = circleService;
    }

    /** 创建圈子。入参：创建请求（名称等）；返回圈子 ID；需登录。 */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CircleCreateRequest req) {
        return Result.ok(circleService.create(req));
    }

    /** 我的圈子列表。返回 {list: 圈子列表}；需登录。 */
    @GetMapping
    public Result<Map<String, Object>> myCircles() {
        List<CircleVO> list = circleService.myCircles();
        return Result.ok(Map.of("list", list));
    }

    /** 圈子详情。入参：id 圈子ID；返回圈子详情；需登录。 */
    @GetMapping("/{id}")
    public Result<CircleDetailVO> detail(@PathVariable Long id) {
        return Result.ok(circleService.detail(id));
    }

    /** 通过邀请码加入圈子。入参：body.code 邀请码；返回 {circleId}；需登录。 */
    @PostMapping("/join")
    public Result<Map<String, Long>> join(@RequestBody Map<String, String> body) {
        return Result.ok(Map.of("circleId", circleService.join(body.get("code"))));
    }

    /** 退出圈子。入参：id 圈子ID；返回空；需登录。 */
    @PostMapping("/{id}/leave")
    public Result<Void> leave(@PathVariable Long id) {
        circleService.leave(id);
        return Result.ok();
    }

    /** 移除圈子成员。入参：id 圈子ID、userId 成员ID；返回空；需登录（圈主）。 */
    @DeleteMapping("/{id}/members/{userId}")
    public Result<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        circleService.removeMember(id, userId);
        return Result.ok();
    }

    /** 解散圈子。入参：id 圈子ID；返回空；需登录（圈主）。 */
    @DeleteMapping("/{id}")
    public Result<Void> dissolve(@PathVariable Long id) {
        circleService.dissolve(id);
        return Result.ok();
    }

    /** 生成邀请码。入参：id 圈子ID；返回邀请信息；需登录（圈主）。 */
    @PostMapping("/{id}/invite")
    public Result<Map<String, String>> invite(@PathVariable Long id) {
        return Result.ok(circleService.invite(id));
    }

    /** 作废邀请码。入参：id 圈子ID；返回空；需登录（圈主）。 */
    @DeleteMapping("/{id}/invite")
    public Result<Void> invalidateInvite(@PathVariable Long id) {
        circleService.invalidateInvite(id);
        return Result.ok();
    }
}
