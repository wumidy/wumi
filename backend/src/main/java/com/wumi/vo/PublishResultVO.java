package com.wumi.vo;

import lombok.Data;

@Data
public class PublishResultVO {
    private Long id;          // 动态 ID
    private Integer streakDays; // 打卡连续天数（仅打卡贴返回）
}
