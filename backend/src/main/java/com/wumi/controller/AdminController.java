package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.AdminService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/audits")
    public Result<Map<String, Object>> audits(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(adminService.audits(pageNum, pageSize));
    }

    @PostMapping("/audits/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        adminService.approve(id);
        return Result.ok();
    }

    @PostMapping("/audits/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        adminService.reject(id);
        return Result.ok();
    }

    @GetMapping("/users")
    public Result<Map<String, Object>> users(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(adminService.users(pageNum, pageSize));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        adminService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    @PostMapping("/users/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.resetPassword(id, body.get("newPassword"));
        return Result.ok();
    }

    @GetMapping("/posts")
    public Result<Map<String, Object>> posts(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(adminService.posts(pageNum, pageSize));
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        adminService.deletePost(id);
        return Result.ok();
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        adminService.deleteComment(id);
        return Result.ok();
    }

    @GetMapping("/stickers")
    public Result<Map<String, Object>> stickers(@RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "20") int pageSize,
                                                @RequestParam(required = false) Integer status) {
        return Result.ok(adminService.stickerAudits(pageNum, pageSize, status));
    }

    @PostMapping("/stickers/{id}/approve")
    public Result<Void> approveSticker(@PathVariable Long id) {
        adminService.approveSticker(id);
        return Result.ok();
    }

    @PostMapping("/stickers/{id}/reject")
    public Result<Void> rejectSticker(@PathVariable Long id) {
        adminService.rejectSticker(id);
        return Result.ok();
    }
}
