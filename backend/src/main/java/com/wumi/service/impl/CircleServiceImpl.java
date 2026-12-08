package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.dto.CircleCreateRequest;
import com.wumi.entity.Circle;
import com.wumi.entity.CircleInvite;
import com.wumi.mapper.CircleInviteMapper;
import com.wumi.mapper.CircleMapper;
import com.wumi.mapper.CircleMemberMapper;
import com.wumi.service.CircleService;
import com.wumi.service.OssService;
import com.wumi.vo.CircleDetailVO;
import com.wumi.vo.CircleMemberVO;
import com.wumi.vo.CircleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 圈子服务：圈子创建、成员管理、邀请码加入与解散（人数上限 15）。
 */
@Service
public class CircleServiceImpl implements CircleService {

    // 圈子人数上限 15 人
    private static final int MAX_MEMBERS = 15;
    // 邀请码字符集：去掉易混淆的 0/O、1/I/L 等
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final CircleMapper circleMapper;
    private final CircleMemberMapper circleMemberMapper;
    private final CircleInviteMapper circleInviteMapper;
    private final OssService ossService;

    public CircleServiceImpl(CircleMapper circleMapper, CircleMemberMapper circleMemberMapper,
                             CircleInviteMapper circleInviteMapper, OssService ossService) {
        this.circleMapper = circleMapper;
        this.circleMemberMapper = circleMemberMapper;
        this.circleInviteMapper = circleInviteMapper;
        this.ossService = ossService;
    }

    /** 创建圈子：创建者自动成为圈主（role=1）。 */
    @Override
    @Transactional
    public Long create(CircleCreateRequest req) {
        Long me = UserContext.getRequired();
        Circle circle = new Circle();
        circle.setName(req.getName().trim());
        circle.setAvatar(req.getAvatar());
        circle.setOwnerId(me);
        circleMapper.insert(circle);
        circleMemberMapper.insert(circle.getId(), me, 1);
        return circle.getId();
    }

    /** 我加入的圈子列表（头像加签）。 */
    @Override
    public List<CircleVO> myCircles() {
        Long me = UserContext.getRequired();
        List<CircleVO> list = circleMemberMapper.findMyCircles(me);
        for (CircleVO c : list) {
            c.setAvatar(signAvatar(c.getAvatar()));
        }
        return list;
    }

    /** 圈子详情：仅成员可见，含成员列表。 */
    @Override
    public CircleDetailVO detail(Long circleId) {
        Long me = UserContext.getRequired();
        Circle circle = circleMapper.findById(circleId);
        if (circle == null) {
            throw new BusinessException("圈子不存在");
        }
        if (circleMemberMapper.isMember(circleId, me) == 0) {
            throw new BusinessException("你不是该圈子成员");
        }
        CircleDetailVO vo = new CircleDetailVO();
        vo.setId(circle.getId());
        vo.setName(circle.getName());
        vo.setAvatar(signAvatar(circle.getAvatar()));
        vo.setOwnerId(circle.getOwnerId());
        List<CircleMemberVO> members = circleMemberMapper.findMembers(circleId);
        for (CircleMemberVO m : members) {
            m.setAvatar(signAvatar(m.getAvatar()));
        }
        vo.setMembers(members);
        return vo;
    }

    /** 凭邀请码加入：校验邀请码有效、未满员、未重复加入。 */
    @Override
    @Transactional
    public Long join(String code) {
        Long me = UserContext.getRequired();
        if (code == null || code.trim().isEmpty()) {
            throw new BusinessException("邀请码不能为空");
        }
        CircleInvite invite = circleInviteMapper.findByCode(code.trim());
        if (invite == null) {
            throw new BusinessException("邀请码无效");
        }
        if (circleMemberMapper.isMember(invite.getCircleId(), me) > 0) {
            throw new BusinessException("你已在圈子中");
        }
        if (circleMemberMapper.countMembers(invite.getCircleId()) >= MAX_MEMBERS) {
            throw new BusinessException("圈子已满 15 人");
        }
        // 邀请加入者默认为普通成员（role=0），圈主为 role=1
        circleMemberMapper.insert(invite.getCircleId(), me, 0);
        return invite.getCircleId();
    }

    /** 退出圈子：圈主不能退圈，只能解散。 */
    @Override
    public void leave(Long circleId) {
        Long me = UserContext.getRequired();
        if (circleMemberMapper.isMember(circleId, me) == 0) {
            throw new BusinessException("你不是该圈子成员");
        }
        Integer role = circleMemberMapper.findRole(circleId, me);
        if (role != null && role == 1) {
            throw new BusinessException("圈主不能退圈，只能解散圈子");
        }
        circleMemberMapper.delete(circleId, me);
    }

    /** 圈主移除成员。 */
    @Override
    public void removeMember(Long circleId, Long userId) {
        Long me = UserContext.getRequired();
        checkOwner(circleId, me);
        if (circleMemberMapper.isMember(circleId, userId) == 0) {
            throw new BusinessException("该成员不在圈子中");
        }
        circleMemberMapper.delete(circleId, userId);
    }

    /** 解散圈子：级联清理成员、失效邀请码、删除圈子。 */
    @Override
    @Transactional
    public void dissolve(Long circleId) {
        Long me = UserContext.getRequired();
        checkOwner(circleId, me);
        circleMemberMapper.deleteByCircle(circleId);
        circleInviteMapper.invalidateByCircle(circleId);
        circleMapper.delete(circleId);
    }

    /** 生成 8 位邀请码（去掉易混淆字符），供他人凭码加入。 */
    @Override
    public Map<String, String> invite(Long circleId) {
        Long me = UserContext.getRequired();
        checkOwner(circleId, me);
        String code = randomCode();
        CircleInvite invite = new CircleInvite();
        invite.setCircleId(circleId);
        invite.setCode(code);
        invite.setCreatedBy(me);
        circleInviteMapper.insert(invite);
        return Map.of("code", code, "url", "https://wumi.local/join?c=" + code);
    }

    /** 作废该圈子全部未使用的邀请码。 */
    @Override
    public void invalidateInvite(Long circleId) {
        Long me = UserContext.getRequired();
        checkOwner(circleId, me);
        circleInviteMapper.invalidateByCircle(circleId);
    }

    private void checkOwner(Long circleId, Long me) {
        Integer role = circleMemberMapper.findRole(circleId, me);
        if (role == null || role != 1) {
            throw new BusinessException("仅圈主可操作");
        }
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < 8; i++) {
            sb.append(CODE_CHARS.charAt(r.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    private String signAvatar(String avatar) {
        return (avatar == null || avatar.isEmpty()) ? avatar : ossService.signUrl(avatar);
    }
}
