package com.wumi.task;

import com.wumi.mapper.PostMapper;
import com.wumi.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * 打卡提醒定时任务
 */
@Component
@RequiredArgsConstructor
public class CheckinReminderTask {

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final PostMapper postMapper;
    private final NotificationService notificationService;

    // 每天 20:00 提醒「昨天打过卡、今天还没打」的用户
    @Scheduled(cron = "0 0 20 * * ?")
    public void remind() {
        LocalDate today = LocalDate.now(ZONE);
        List<Long> userIds = postMapper.findUsersNeedReminder(today.minusDays(1), today);
        for (Long userId : userIds) {
            notificationService.notifyCheckinReminder(userId);
        }
    }
}
