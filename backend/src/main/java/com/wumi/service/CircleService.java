package com.wumi.service;

import com.wumi.dto.CircleCreateRequest;
import com.wumi.vo.CircleDetailVO;
import com.wumi.vo.CircleVO;

import java.util.List;
import java.util.Map;

/** 圈子服务：创建、加入、退出、成员管理与邀请码。 */
public interface CircleService {

    /** 创建圈子，返回圈子 ID。 */
    Long create(CircleCreateRequest req);

    /** 查询我加入/创建的圈子列表。 */
    List<CircleVO> myCircles();

    /** 查询圈子详情。 */
    CircleDetailVO detail(Long circleId);

    /** 通过邀请码加入圈子，返回圈子 ID。 */
    Long join(String code);

    /** 退出圈子。 */
    void leave(Long circleId);

    /** 移除圈子成员。 */
    void removeMember(Long circleId, Long userId);

    /** 解散圈子。 */
    void dissolve(Long circleId);

    /** 生成邀请信息（邀请码），返回 map。 */
    Map<String, String> invite(Long circleId);

    /** 作废邀请码。 */
    void invalidateInvite(Long circleId);
}
