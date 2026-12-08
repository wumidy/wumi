package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.dto.UpdateProfileRequest;
import com.wumi.entity.User;
import com.wumi.mapper.CircleMemberMapper;
import com.wumi.mapper.FriendshipMapper;
import com.wumi.mapper.UserMapper;
import com.wumi.service.OssService;
import com.wumi.service.UserService;
import com.wumi.vo.UserHomeVO;
import com.wumi.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 用户服务：我的资料、资料编辑、他人主页（好友判定）、修改密码。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final FriendshipMapper friendshipMapper;
    private final CircleMemberMapper circleMemberMapper;
    private final OssService ossService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserMapper userMapper, FriendshipMapper friendshipMapper, CircleMemberMapper circleMemberMapper, OssService ossService) {
        this.userMapper = userMapper;
        this.friendshipMapper = friendshipMapper;
        this.circleMemberMapper = circleMemberMapper;
        this.ossService = ossService;
    }

    /** 当前登录用户信息。 */
    @Override
    public UserVO me() {
        return toUserVO(userMapper.findById(UserContext.getRequired()));
    }

    /** 更新资料：displayName 为空转 null，头像/简介可为空。 */
    @Override
    public void updateProfile(UpdateProfileRequest req) {
        Long userId = UserContext.getRequired();
        userMapper.updateProfile(userId, trimToNull(req.getDisplayName()), req.getAvatar(), req.getBio());
    }

    /** 他人主页：好友判定 = 直接好友 ∪ 圈子成员。 */
    @Override
    public UserHomeVO home(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Long me = UserContext.getRequired();
        // 好友判定：直接好友 ∪ 同圈成员（自己不算好友）
        boolean isFriend = !userId.equals(me)
                && (friendshipMapper.isDirectFriend(me, userId) > 0
                || circleMemberMapper.hasCommonCircle(me, userId) > 0);

        UserHomeVO vo = new UserHomeVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setDisplayName(user.getDisplayName());
        vo.setAvatar(signAvatar(user.getAvatar()));
        vo.setBio(user.getBio());
        vo.setIsFriend(isFriend);
        vo.setPosts(Collections.emptyList());
        return vo;
    }

    /** 修改密码：校验旧密码，新密码 6-20 字符，BCrypt 加密。 */
    @Override
    public void changePassword(String oldPassword, String newPassword) {
        Long userId = UserContext.getRequired();
        User user = userMapper.findById(userId);
        if (!encoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException("新密码需 6-20 字符");
        }
        userMapper.updatePassword(userId, encoder.encode(newPassword));
    }

    private String displayName(User u) {
        return (u.getDisplayName() != null && !u.getDisplayName().isEmpty()) ? u.getDisplayName() : u.getUsername();
    }

    private String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private UserVO toUserVO(User u) {
        if (u == null) {
            throw new BusinessException("用户不存在");
        }
        UserVO vo = new UserVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setDisplayName(u.getDisplayName());
        vo.setEmail(u.getEmail());
        vo.setAvatar(signAvatar(u.getAvatar()));
        vo.setBio(u.getBio());
        vo.setIsAdmin(u.getIsAdmin());
        return vo;
    }

    private String signAvatar(String avatar) {
        return (avatar == null || avatar.isEmpty()) ? avatar : ossService.signUrl(avatar);
    }
}
