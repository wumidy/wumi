package com.wumi.service;

import com.wumi.vo.CheckinDayVO;

import java.util.List;

/** 打卡服务：打卡日历。 */
public interface CheckinService {

    /** 查询某年某月的打卡日历。 */
    List<CheckinDayVO> calendar(int year, int month);
}
