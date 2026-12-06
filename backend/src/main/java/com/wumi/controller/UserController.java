package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.dto.UpdateProfileRequest;
import com.wumi.service.UserService;
import com.wumi.vo.UserHomeVO;
import com.wumi.vo.UserVO;
import jakarta.validation.Valid;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(userService.me());
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        userService.updateProfile(req);
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<UserHomeVO> home(@PathVariable Long id) {
        return Result.ok(userService.home(id));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        userService.changePassword(body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }
}
