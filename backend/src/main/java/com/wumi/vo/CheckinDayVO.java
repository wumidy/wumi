package com.wumi.vo;

import lombok.Data;

import java.time.LocalDate;

/** 打卡日历某一天 VO */
@Data
public class CheckinDayVO {
    private LocalDate date;   // 打卡日期
    private Integer streak;   // 当天最大连续天数
}
