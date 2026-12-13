package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.dto.LoginRequest;
import com.wumi.dto.RegisterRequest;
import org.springframework.web.multipart.MultipartFile;
import com.wumi.service.AuthService;
import com.wumi.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 认证接口：注册、登录与登出。 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 用户注册。入参：注册信息（用户名/密码等）；返回空；无需登录。 */
    @PostMapping(value="/register", consumes="application/json")
    public Result<Void> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req, null);
        return Result.ok();
    }

    @PostMapping(value="/register", consumes="multipart/form-data")
    public Result<Void> registerWithAvatar(@Valid @ModelAttribute RegisterRequest req,
                                           @RequestParam("avatar") MultipartFile avatar) {
        authService.register(req, avatar);
        return Result.ok();
    }

    /** 用户登录。入参：用户名/密码；返回登录结果（含 JWT）；无需登录。 */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    /** 用户登出（前端丢弃 token 即可）。返回空；需登录。 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
