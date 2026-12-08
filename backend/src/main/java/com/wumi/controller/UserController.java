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

/** 用户接口：个人信息、资料修改、主页与密码修改。 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 当前登录用户信息。返回用户 VO；需登录。 */
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(userService.me());
    }

    /** 修改个人资料。入参：req 资料更新请求；返回空；需登录。 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        userService.updateProfile(req);
        return Result.ok();
    }

    /** 用户主页。入参：id 用户ID；返回主页数据；需登录。 */
    @GetMapping("/{id}")
    public Result<UserHomeVO> home(@PathVariable Long id) {
        return Result.ok(userService.home(id));
    }

    /** 修改密码。入参：body.oldPassword 旧密码、body.newPassword 新密码；返回空；需登录。 */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        userService.changePassword(body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }
}
