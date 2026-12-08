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

/** 好友接口：好友列表、搜索、申请与处理。 */
@RestController
@RequestMapping("/api")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    /** 好友列表（直接好友 ∪ 圈子成员）。返回 {total, list}；需登录。 */
    @GetMapping("/friends")
    public Result<Map<String, Object>> friends() {
        List<FriendVO> list = friendshipService.friends();
        return Result.ok(Map.of("total", list.size(), "list", list));
    }

    /** 按用户名搜索用户。入参：keyword 关键词；返回 {list}；需登录。 */
    @GetMapping("/users/search")
    public Result<Map<String, Object>> search(@RequestParam String keyword) {
        return Result.ok(Map.of("list", friendshipService.search(keyword)));
    }

    /** 发送好友申请。入参：body.userId 目标用户ID；返回空；需登录。 */
    @PostMapping("/friends/apply")
    public Result<Void> apply(@RequestBody Map<String, Long> body) {
        friendshipService.apply(body.get("userId"));
        return Result.ok();
    }

    /** 收到的好友申请列表。返回 {list}；需登录。 */
    @GetMapping("/friends/applies")
    public Result<Map<String, Object>> applies() {
        return Result.ok(Map.of("list", friendshipService.applies()));
    }

    /** 处理好友申请。入参：id 申请ID、body.action（agree/reject/ignore）；返回空；需登录。 */
    @PostMapping("/friends/applies/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, String> body) {
        friendshipService.handle(id, body.get("action"));
        return Result.ok();
    }

    /** 删除好友。入参：id 好友ID；返回空；需登录。 */
    @DeleteMapping("/friends/{id}")
    public Result<Void> deleteFriend(@PathVariable Long id) {
        friendshipService.deleteFriend(id);
        return Result.ok();
    }
}
