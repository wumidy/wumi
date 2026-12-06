package com.wumi.service;

import com.wumi.dto.CircleCreateRequest;
import com.wumi.vo.CircleDetailVO;
import com.wumi.vo.CircleVO;

import java.util.List;
import java.util.Map;

public interface CircleService {

    Long create(CircleCreateRequest req);

    List<CircleVO> myCircles();

    CircleDetailVO detail(Long circleId);

    Long join(String code);

    void leave(Long circleId);

    void removeMember(Long circleId, Long userId);

    void dissolve(Long circleId);

    Map<String, String> invite(Long circleId);

    void invalidateInvite(Long circleId);
}
