package com.wumi.service.impl;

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

    private void checkAdmin() {
        User me = userMapper.findById(UserContext.getRequired());
        if (me == null || me.getIsAdmin() == null || me.getIsAdmin() != 1) {
            throw new BusinessException("仅管理员可访问后台");
        }
    }

    @Override
    public Map<String, Object> audits(int pageNum, int pageSize) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<AdminUserVO> list = userMapper.findByStatus(0);
        PageInfo<AdminUserVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    @Override
    public void approve(Long id) {
        checkAdmin();
        userMapper.updateStatus(id, 1);
    }

    @Override
    public void reject(Long id) {
        checkAdmin();
        userMapper.updateStatus(id, 2);
    }

    @Override
    public Map<String, Object> users(int pageNum, int pageSize) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<AdminUserVO> list = userMapper.findAllUsers();
        PageInfo<AdminUserVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    @Override
    public void updateStatus(Long id, int status) {
        checkAdmin();
        userMapper.updateStatus(id, status);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        checkAdmin();
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException("密码需 6-20 字符");
        }
        userMapper.updatePassword(id, encoder.encode(newPassword));
    }

    @Override
    public Map<String, Object> posts(int pageNum, int pageSize) {
        checkAdmin();
        PageHelper.startPage(pageNum, pageSize);
        List<AdminPostVO> list = postMapper.findAllPosts();
        PageInfo<AdminPostVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        checkAdmin();
        postService.adminDelete(id);
    }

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

    @Override
    public void approveSticker(Long id) {
        checkAdmin();
        stickerMapper.approve(id);
    }

    @Override
    public void rejectSticker(Long id) {
        checkAdmin();
        stickerMapper.reject(id);
    }
}
