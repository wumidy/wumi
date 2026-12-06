package com.wumi.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CheckinDayVO {
    private LocalDate date;   // 打卡日期
    private Integer streak;   // 当天最大连续天数
}
