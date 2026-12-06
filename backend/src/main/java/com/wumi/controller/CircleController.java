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

@RestController
@RequestMapping("/api/circles")
public class CircleController {

    private final CircleService circleService;

    public CircleController(CircleService circleService) {
        this.circleService = circleService;
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody CircleCreateRequest req) {
        return Result.ok(circleService.create(req));
    }

    @GetMapping
    public Result<Map<String, Object>> myCircles() {
        List<CircleVO> list = circleService.myCircles();
        return Result.ok(Map.of("list", list));
    }

    @GetMapping("/{id}")
    public Result<CircleDetailVO> detail(@PathVariable Long id) {
        return Result.ok(circleService.detail(id));
    }

    @PostMapping("/join")
    public Result<Map<String, Long>> join(@RequestBody Map<String, String> body) {
        return Result.ok(Map.of("circleId", circleService.join(body.get("code"))));
    }

    @PostMapping("/{id}/leave")
    public Result<Void> leave(@PathVariable Long id) {
        circleService.leave(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}/members/{userId}")
    public Result<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        circleService.removeMember(id, userId);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> dissolve(@PathVariable Long id) {
        circleService.dissolve(id);
        return Result.ok();
    }

    @PostMapping("/{id}/invite")
    public Result<Map<String, String>> invite(@PathVariable Long id) {
        return Result.ok(circleService.invite(id));
    }

    @DeleteMapping("/{id}/invite")
    public Result<Void> invalidateInvite(@PathVariable Long id) {
        circleService.invalidateInvite(id);
        return Result.ok();
    }
}
