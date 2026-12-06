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

@Service
public class CircleServiceImpl implements CircleService {

    private static final int MAX_MEMBERS = 15;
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

    @Override
    public List<CircleVO> myCircles() {
        Long me = UserContext.getRequired();
        List<CircleVO> list = circleMemberMapper.findMyCircles(me);
        for (CircleVO c : list) {
            c.setAvatar(signAvatar(c.getAvatar()));
        }
        return list;
    }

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
        circleMemberMapper.insert(invite.getCircleId(), me, 0);
        return invite.getCircleId();
    }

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

    @Override
    public void removeMember(Long circleId, Long userId) {
        Long me = UserContext.getRequired();
        checkOwner(circleId, me);
        if (circleMemberMapper.isMember(circleId, userId) == 0) {
            throw new BusinessException("该成员不在圈子中");
        }
        circleMemberMapper.delete(circleId, userId);
    }

    @Override
    @Transactional
    public void dissolve(Long circleId) {
        Long me = UserContext.getRequired();
        checkOwner(circleId, me);
        circleMemberMapper.deleteByCircle(circleId);
        circleInviteMapper.invalidateByCircle(circleId);
        circleMapper.delete(circleId);
    }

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
