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

/** 管理员后台接口：动态/表情包审核、用户管理及动态/评论管理。 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** 分页查询待审核列表（动态与表情包）。入参：pageNum 页码、pageSize 每页数量；返回分页数据；需管理员登录。 */
    @GetMapping("/audits")
    public Result<Map<String, Object>> audits(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(adminService.audits(pageNum, pageSize));
    }

    /** 审核通过指定审核项。入参：id 审核记录ID；返回空；需管理员登录。 */
    @PostMapping("/audits/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        adminService.approve(id);
        return Result.ok();
    }

    /** 审核驳回指定审核项。入参：id 审核记录ID；返回空；需管理员登录。 */
    @PostMapping("/audits/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        adminService.reject(id);
        return Result.ok();
    }

    /** 分页查询用户列表。入参：pageNum 页码、pageSize 每页数量；返回分页数据；需管理员登录。 */
    @GetMapping("/users")
    public Result<Map<String, Object>> users(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(adminService.users(pageNum, pageSize));
    }

    /** 修改用户状态（封禁/解封）。入参：id 用户ID、body.status 目标状态；返回空；需管理员登录。 */
    @PutMapping("/users/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        adminService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    /** 重置用户密码。入参：id 用户ID、body.newPassword 新密码；返回空；需管理员登录。 */
    @PostMapping("/users/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.resetPassword(id, body.get("newPassword"));
        return Result.ok();
    }

    /** 分页查询动态列表（管理视角）。入参：pageNum 页码、pageSize 每页数量；返回分页数据；需管理员登录。 */
    @GetMapping("/posts")
    public Result<Map<String, Object>> posts(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(adminService.posts(pageNum, pageSize));
    }

    /** 删除指定动态（管理端硬删除）。入参：id 动态ID；返回空；需管理员登录。 */
    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        adminService.deletePost(id);
        return Result.ok();
    }

    /** 删除指定评论。入参：id 评论ID；返回空；需管理员登录。 */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        adminService.deleteComment(id);
        return Result.ok();
    }

    /** 分页查询表情包审核列表。入参：pageNum 页码、pageSize 每页数量、status 可选审核状态；返回分页数据；需管理员登录。 */
    @GetMapping("/stickers")
    public Result<Map<String, Object>> stickers(@RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "20") int pageSize,
                                                @RequestParam(required = false) Integer status) {
        return Result.ok(adminService.stickerAudits(pageNum, pageSize, status));
    }

    /** 表情包审核通过。
     * 入参：id 表情包ID；
     * 返回空；需管理员登录。
     * */
    @PostMapping("/stickers/{id}/approve")
    public Result<Void> approveSticker(@PathVariable Long id) {
        adminService.approveSticker(id);
        return Result.ok();
    }

    /** 表情包审核驳回。入参：id 表情包ID；返回空；需管理员登录。 */
    @PostMapping("/stickers/{id}/reject")
    public Result<Void> rejectSticker(@PathVariable Long id) {
        adminService.rejectSticker(id);
        return Result.ok();
    }
}
