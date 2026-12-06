package com.wumi.service;

import com.wumi.vo.CheckinDayVO;

import java.util.List;

public interface CheckinService {

    List<CheckinDayVO> calendar(int year, int month);
}
