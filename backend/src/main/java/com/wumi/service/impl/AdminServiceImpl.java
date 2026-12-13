package com.wumi.service.impl;

import com.wumi.dto.AdminContentQuery;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.entity.Comment;
import com.wumi.entity.User;
import com.wumi.mapper.CommentMapper;
import com.wumi.mapper.PostMapper;
import com.wumi.mapper.StickerMapper;
import com.wumi.mapper.UserMapper;
import com.wumi.service.AdminService;
import com.wumi.service.OssService;
import com.wumi.service.PostService;
import com.wumi.vo.AdminPostVO;
import com.wumi.vo.AdminStickerVO;
import com.wumi.vo.AdminUserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 后台管理服务：处理注册审核、用户状态管理、动态/回应删除与表情包审核。
 */
@Service
public class AdminServiceImpl implements AdminService {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PostService postService;
    private final StickerMapper stickerMapper;
    private final OssService ossService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminServiceImpl(UserMapper userMapper, PostMapper postMapper, CommentMapper commentMapper, PostService postService,
                            StickerMapper stickerMapper, OssService ossService) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.postService = postService;
        this.stickerMapper = stickerMapper;
        this.ossService = ossService;
    }

    // 后台操作统一鉴权：非管理员（is_admin=1）一律拒绝
    private void checkAdmin() {
        User me = userMapper.findById(UserContext.getRequired());
        if (me == null || me.getIsAdmin() == null || me.getIsAdmin() != 1) {
            throw new BusinessException("仅管理员可访问后台");
        }
    }

    /** 分页查询待审核（status=0）用户列表。 */
    @Override
    public Map<String, Object> audits(int pageNum, int pageSize) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<AdminUserVO> list = userMapper.findByStatus(0);
        PageInfo<AdminUserVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    /** 通过注册申请（status 置 1）。 */
    @Override
    public void approve(Long id) {
        checkAdmin();
        userMapper.updateStatus(id, 1);
    }

    /** 驳回注册申请（status 置 2）。 */
    @Override
    public void reject(Long id) {
        checkAdmin();
        userMapper.updateStatus(id, 2);
    }

    /** 分页查询全部用户。 */
    @Override
    public Map<String, Object> users(int pageNum, int pageSize) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<AdminUserVO> list = userMapper.findAllUsers();
        PageInfo<AdminUserVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    /** 直接修改用户状态（status：0待审核 1正常 2驳回 3禁用）。 */
    @Override
    public void updateStatus(Long id, int status) {
        checkAdmin();
        userMapper.updateStatus(id, status);
    }

    /** 管理员重置用户密码，密码统一 BCrypt 加密后落库。 */
    @Override
    public void resetPassword(Long id, String newPassword) {
        checkAdmin();
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException("密码需 6-20 字符");
        }
        userMapper.updatePassword(id, encoder.encode(newPassword));
    }

    /** 分页查询全部动态（含作者名，供后台列表）。 */
    @Override
    public Map<String, Object> posts(AdminContentQuery query) {
        checkAdmin();
        PageHelper.startPage(Math.max(1, query.getPageNum()), Math.max(1, Math.min(100, query.getPageSize())));
        List<AdminPostVO> list = postMapper.findAllPosts(query);
        for (AdminPostVO item : list) {
            if (!postService.canView(item.getPostId())) item.setContent(null);
        }
        PageInfo<AdminPostVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    /** 删除任意动态，复用 PostService 的级联删除（媒体/圈子关联）。 */
    @Override
    @Transactional
    public void deletePost(Long id) {
        checkAdmin();
        postService.adminDelete(id);
    }

    /** 删除任意回应，并同步回退所属动态的回应计数。 */
    @Override
    @Transactional
    public void deleteComment(Long id) {
        checkAdmin();
        Comment comment = commentMapper.findById(id);
        if (comment == null) {
            throw new BusinessException("回应不存在");
        }
        commentMapper.delete(id);
        postMapper.incrCommentCount(comment.getPostId(), -1);
    }

    /** 分页查询表情包审核列表，并对图片 URL 生成签名地址。 */
    @Override
    public Map<String, Object> stickerAudits(int pageNum, int pageSize, Integer status) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<AdminStickerVO> list = stickerMapper.findAudits(status);
        for (AdminStickerVO s : list) {
            s.setUrl(ossService.signUrl(s.getUrl()));
        }
        PageInfo<AdminStickerVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    /** 表情包审核通过。 */
    @Override
    public void approveSticker(Long id) {
        checkAdmin();
        stickerMapper.approve(id);
    }

    /** 表情包审核驳回。 */
    @Override
    public void rejectSticker(Long id) {
        checkAdmin();
        stickerMapper.reject(id);
    }
}
