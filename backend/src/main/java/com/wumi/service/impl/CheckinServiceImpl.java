package com.wumi.service.impl;

import com.wumi.common.UserContext;
import com.wumi.mapper.PostMapper;
import com.wumi.service.CheckinService;
import com.wumi.vo.CheckinDayVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * 打卡服务：提供打卡日历查询。
 */
@Service
public class CheckinServiceImpl implements CheckinService {

    private final PostMapper postMapper;

    public CheckinServiceImpl(PostMapper postMapper) {
        this.postMapper = postMapper;
    }

    /** 查询某月打卡日历：每天是否打卡及当天最大连续天数。 */
    @Override
    public List<CheckinDayVO> calendar(int year, int month) {
        Long userId = UserContext.getRequired();
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        return postMapper.findCheckinCalendar(userId, start, end);
    }
}
