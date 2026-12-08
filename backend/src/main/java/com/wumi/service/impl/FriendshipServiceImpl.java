package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.entity.FriendRequest;
import com.wumi.mapper.CircleMemberMapper;
import com.wumi.mapper.FriendRequestMapper;
import com.wumi.mapper.FriendshipMapper;
import com.wumi.mapper.UserMapper;
import com.wumi.service.FriendshipService;
import com.wumi.service.NotificationService;
import com.wumi.service.OssService;
import com.wumi.vo.ApplyVO;
import com.wumi.vo.FriendVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 好友服务：好友列表（直接好友 ∪ 圈子成员）、搜索、申请与处理、删除好友。
 */
@Service
public class FriendshipServiceImpl implements FriendshipService {

    private final FriendshipMapper friendshipMapper;
    private final CircleMemberMapper circleMemberMapper;
    private final FriendRequestMapper friendRequestMapper;
    private final UserMapper userMapper;
    private final OssService ossService;
    private final NotificationService notificationService;

    public FriendshipServiceImpl(FriendshipMapper friendshipMapper, CircleMemberMapper circleMemberMapper,
                                 FriendRequestMapper friendRequestMapper, UserMapper userMapper, OssService ossService,
                                 NotificationService notificationService) {
        this.friendshipMapper = friendshipMapper;
        this.circleMemberMapper = circleMemberMapper;
        this.friendRequestMapper = friendRequestMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
        this.notificationService = notificationService;
    }

    /** 好友列表：直接好友与圈子成员合并去重（好友 = 直接好友 ∪ 圈子成员）。 */
    @Override
    public List<FriendVO> friends() {
        Long userId = UserContext.getRequired();
        List<FriendVO> direct = friendshipMapper.findDirectFriends(userId);
        List<FriendVO> circle = circleMemberMapper.findCircleFriends(userId);
        Map<Long, FriendVO> map = new LinkedHashMap<>();
        for (FriendVO f : direct) {
            f.setSource(1);
            f.setAvatar(signAvatar(f.getAvatar()));
            map.put(f.getId(), f);
        }
        for (FriendVO f : circle) {
            if (!map.containsKey(f.getId())) {
                f.setSource(2);
                f.setAvatar(signAvatar(f.getAvatar()));
                map.put(f.getId(), f);
            }
        }
        return new ArrayList<>(map.values());
    }

    /** 按用户名搜索用户（用于加好友），排除自己。 */
    @Override
    public List<FriendVO> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        Long me = UserContext.getRequired();
        List<FriendVO> list = userMapper.search(me, keyword.trim());
        for (FriendVO f : list) {
            f.setAvatar(signAvatar(f.getAvatar()));
        }
        return list;
    }

    /** 发送好友申请：校验非自己、用户存在、非好友、无待处理申请。 */
    @Override
    public void apply(Long userId) {
        Long me = UserContext.getRequired();
        if (userId.equals(me)) {
            throw new BusinessException("不能加自己为好友");
        }
        if (userMapper.findById(userId) == null) {
            throw new BusinessException("用户不存在");
        }
        if (friendshipMapper.isDirectFriend(me, userId) > 0) {
            throw new BusinessException("你们已经是好友");
        }
        if (friendRequestMapper.existsPending(me, userId) > 0) {
            throw new BusinessException("已发送过申请，请等待对方处理");
        }
        FriendRequest req = new FriendRequest();
        req.setFromUser(me);
        req.setToUser(userId);
        friendRequestMapper.insert(req);
        notificationService.notifyFriendRequest(userId, me);
    }

    /** 我收到的好友申请列表。 */
    @Override
    public List<ApplyVO> applies() {
        Long me = UserContext.getRequired();
        List<ApplyVO> list = friendRequestMapper.findApplies(me);
        for (ApplyVO a : list) {
            a.setAvatar(signAvatar(a.getAvatar()));
        }
        return list;
    }

    /** 处理好友申请：同意时写入无向好友关系（小 id 在前），拒绝/忽略仅改状态。 */
    @Override
    @Transactional
    public void handle(Long requestId, String action) {
        Long me = UserContext.getRequired();
        FriendRequest req = friendRequestMapper.findById(requestId);
        if (req == null) {
            throw new BusinessException("申请不存在");
        }
        if (!req.getToUser().equals(me)) {
            throw new BusinessException("无权处理该申请");
        }
        if ("agree".equals(action)) {
            // 好友关系存为无向边：小 id 在前，保证唯一、便于双向查询
            long a = Math.min(req.getFromUser(), req.getToUser());
            long b = Math.max(req.getFromUser(), req.getToUser());
            friendshipMapper.insert(a, b);
            friendRequestMapper.updateStatus(requestId, 1);
            notificationService.markFriendRequestRead(me, req.getFromUser());
        } else if ("reject".equals(action)) {
            friendRequestMapper.updateStatus(requestId, 2);
            notificationService.markFriendRequestRead(me, req.getFromUser());
        } else if ("ignore".equals(action)) {
            friendRequestMapper.updateStatus(requestId, 3);
        } else {
            throw new BusinessException("未知操作");
        }
    }

    /** 删除好友关系。 */
    @Override
    public void deleteFriend(Long friendId) {
        Long me = UserContext.getRequired();
        if (friendshipMapper.isDirectFriend(me, friendId) == 0) {
            throw new BusinessException("你们不是好友");
        }
        friendshipMapper.delete(me, friendId);
    }

    private String signAvatar(String avatar) {
        return (avatar == null || avatar.isEmpty()) ? avatar : ossService.signUrl(avatar);
    }
}
