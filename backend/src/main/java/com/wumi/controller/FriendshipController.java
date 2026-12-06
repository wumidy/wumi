package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.FriendshipService;
import com.wumi.vo.ApplyVO;
import com.wumi.vo.FriendVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @GetMapping("/friends")
    public Result<Map<String, Object>> friends() {
        List<FriendVO> list = friendshipService.friends();
        return Result.ok(Map.of("total", list.size(), "list", list));
    }

    @GetMapping("/users/search")
    public Result<Map<String, Object>> search(@RequestParam String keyword) {
        return Result.ok(Map.of("list", friendshipService.search(keyword)));
    }

    @PostMapping("/friends/apply")
    public Result<Void> apply(@RequestBody Map<String, Long> body) {
        friendshipService.apply(body.get("userId"));
        return Result.ok();
    }

    @GetMapping("/friends/applies")
    public Result<Map<String, Object>> applies() {
        return Result.ok(Map.of("list", friendshipService.applies()));
    }

    @PostMapping("/friends/applies/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, String> body) {
        friendshipService.handle(id, body.get("action"));
        return Result.ok();
    }

    @DeleteMapping("/friends/{id}")
    public Result<Void> deleteFriend(@PathVariable Long id) {
        friendshipService.deleteFriend(id);
        return Result.ok();
    }
}
