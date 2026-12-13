package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.dto.LoginRequest;
import com.wumi.dto.RegisterRequest;
import org.springframework.web.multipart.MultipartFile;
import com.wumi.entity.User;
import com.wumi.mapper.UserMapper;
import com.wumi.service.AuthService;
import com.wumi.service.OssService;
import com.wumi.util.JwtUtil;
import com.wumi.vo.LoginVO;
import com.wumi.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 认证服务：注册申请（验证题+待审核）、登录鉴权（失败锁定）与 JWT 签发。
 */
@Service
public class AuthServiceImpl implements AuthService {

    // 注册验证题答案：私密小圈子的入门门槛，答错直接拒绝申请
    private static final Set<String> QUIZ_ANSWERS = Set.of("雾弥", "雾弥东隅", "雾弥雾");

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final OssService ossService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(UserMapper userMapper, JwtUtil jwtUtil, OssService ossService) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.ossService = ossService;
    }

    /** 注册提交：验证题校验 + 用户名/邮箱唯一性，密码 BCrypt 加密，初始状态待审核。 */
    @Override
    public void register(RegisterRequest req, MultipartFile avatar) {
        if (!QUIZ_ANSWERS.contains(req.getQuiz())) {
            throw new BusinessException("验证题回答错误，无法提交申请");
        }
        if (userMapper.findByUsername(req.getUsername()) != null) {
            throw new BusinessException("用户名已被占用");
        }
        if (userMapper.findByEmail(req.getEmail()) != null) {
            throw new BusinessException("邮箱已被注册");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        String dn = req.getDisplayName() == null ? null : req.getDisplayName().trim();
        user.setDisplayName(dn == null || dn.isEmpty() ? null : dn);
        user.setPassword(encoder.encode(req.getPassword()));
        user.setEmail(req.getEmail());
        // status=0 待审核：需管理员通过后才能登录
        user.setStatus(0);
        user.setIsAdmin(0);
        user.setLoginFailCount(0);
        String key = avatar == null ? null : ossService.uploadAvatar(avatar).get("key");
        user.setAvatar(key);
        try {
            userMapper.insert(user);
        } catch (RuntimeException e) {
            if (key != null) ossService.deleteObject(key);
            throw e;
        }
    }

    /** 登录：校验密码，失败累计 5 次锁定 10 分钟，成功后签发 JWT。 */
    @Override
    public LoginVO login(LoginRequest req) {
        User user = userMapper.findByUsername(req.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        // 锁定期间拒绝尝试，防暴力破解
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException("尝试次数过多，请稍后再试");
        }
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            int fail = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            // 连续失败 5 次：锁定 10 分钟
            if (fail >= 5) {
                userMapper.incrFailCountAndLock(user.getId(), LocalDateTime.now().plusMinutes(10));
                throw new BusinessException("尝试次数过多，请稍后再试");
            }
            userMapper.incrFailCount(user.getId());
            throw new BusinessException("用户名或密码错误");
        }
        // 登录态校验：0待审核 / 2驳回 / 3禁用 均不可登录
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException("账号待审核中，请等待管理员审核");
        }
        if (user.getStatus() == 2) {
            throw new BusinessException("账号申请未通过");
        }
        if (user.getStatus() == 3) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        userMapper.resetFailCount(user.getId());
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.createToken(user.getId()));
        vo.setUser(toUserVO(user));
        return vo;
    }

    private UserVO toUserVO(User u) {
        UserVO vo = new UserVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setEmail(u.getEmail());
        vo.setAvatar(u.getAvatar() == null ? null : ossService.signUrl(u.getAvatar()));
        vo.setBio(u.getBio());
        vo.setIsAdmin(u.getIsAdmin());
        return vo;
    }
}
