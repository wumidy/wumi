package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 通知接口：通知列表、标记已读与未读数。 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** 通知列表（分页）。入参：pageNum 页码、pageSize 每页数量；返回分页数据；需登录。 */
    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(notificationService.list(pageNum, pageSize));
    }

    /** 标记通知已读。入参：id 可选（为空则标记全部已读）；返回空；需登录。 */
    @PutMapping("/read")
    public Result<Void> read(@RequestParam(required = false) Long id) {
        notificationService.read(id);
        return Result.ok();
    }

    /** 未读通知数量。返回 {count}；需登录。 */
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount() {
        return Result.ok(notificationService.unreadCount());
    }
}
