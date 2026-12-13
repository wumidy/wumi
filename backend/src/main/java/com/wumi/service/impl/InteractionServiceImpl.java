package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.entity.Comment;
import com.wumi.entity.Favorite;
import com.wumi.entity.Post;
import com.wumi.entity.Sticker;
import com.wumi.entity.User;
import com.wumi.mapper.CircleMemberMapper;
import com.wumi.mapper.CommentMapper;
import com.wumi.mapper.FavoriteMapper;
import com.wumi.mapper.FriendshipMapper;
import com.wumi.mapper.LikeMapper;
import com.wumi.mapper.MentionMapper;
import com.wumi.mapper.PostMapper;
import com.wumi.mapper.StickerMapper;
import com.wumi.mapper.UserMapper;
import com.wumi.service.InteractionService;
import com.wumi.service.NotificationService;
import com.wumi.service.PostService;
import com.wumi.vo.FeedVO;
import com.wumi.vo.PostVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 互动服务：点赞、回应（文本/表情包/@提及）、收藏及其列表。
 */
@Service
public class InteractionServiceImpl implements InteractionService {

    private static final int MAX_LIMIT = 50;

    private final LikeMapper likeMapper;
    private final CommentMapper commentMapper;
    private final FavoriteMapper favoriteMapper;
    private final PostMapper postMapper;
    private final PostService postService;
    private final NotificationService notificationService;
    private final MentionMapper mentionMapper;
    private final FriendshipMapper friendshipMapper;
    private final CircleMemberMapper circleMemberMapper;
    private final UserMapper userMapper;
    private final StickerMapper stickerMapper;

    public InteractionServiceImpl(LikeMapper likeMapper, CommentMapper commentMapper, FavoriteMapper favoriteMapper,
                                  PostMapper postMapper, PostService postService, NotificationService notificationService,
                                  MentionMapper mentionMapper, FriendshipMapper friendshipMapper,
                                  CircleMemberMapper circleMemberMapper, UserMapper userMapper,
                                  StickerMapper stickerMapper) {
        this.likeMapper = likeMapper;
        this.commentMapper = commentMapper;
        this.favoriteMapper = favoriteMapper;
        this.postMapper = postMapper;
        this.postService = postService;
        this.notificationService = notificationService;
        this.mentionMapper = mentionMapper;
        this.friendshipMapper = friendshipMapper;
        this.circleMemberMapper = circleMemberMapper;
        this.userMapper = userMapper;
        this.stickerMapper = stickerMapper;
    }

    /** 点赞/取消点赞：切换后同步更新动态点赞计数，点赞时发通知。 */
    @Override
    @Transactional
    public Map<String, Object> toggleLike(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = checkPost(postId);
        if (likeMapper.exists(postId, userId) > 0) {
            likeMapper.delete(postId, userId);
            postMapper.incrLikeCount(postId, -1);
            return Map.of("liked", false, "likeCount", Math.max(0, post.getLikeCount() - 1));
        } else {
            likeMapper.insert(postId, userId);
            postMapper.incrLikeCount(postId, 1);
            notificationService.notifyLike(postId, userId);
            return Map.of("liked", true, "likeCount", post.getLikeCount() + 1);
        }
    }

    /** 发表回应：文本与表情包至少一项；表情包审核态校验；含 @提及处理。 */
    @Override
    @Transactional
    public Long comment(Long postId, String content, Long stickerId, List<Long> mentions) {
        Long userId = UserContext.getRequired();
        Post post = checkPost(postId);
        String c = content == null ? null : content.trim();
        if ((c == null || c.isEmpty()) && stickerId == null) {
            throw new BusinessException("回应内容和表情包不能同时为空");
        }
        if (c != null && c.length() > 500) {
            throw new BusinessException("回应不能超过 500 字");
        }
        if (stickerId != null) {
            Sticker sticker = stickerMapper.findById(stickerId);
            if (sticker == null) {
                throw new BusinessException("表情包不存在");
            }
            // 表情包审核态：2 驳回不可用；0 待审核仅上传者本人可用
            if (sticker.getStatus() != null && sticker.getStatus() == 2) {
                throw new BusinessException("表情包已驳回");
            }
            if (sticker.getStatus() != null && sticker.getStatus() == 0 && !sticker.getUploaderId().equals(userId)) {
                throw new BusinessException("表情包待审核，仅上传者可用");
            }
            stickerMapper.incrUseCount(stickerId);
        }
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(c == null || c.isEmpty() ? null : c);
        comment.setStickerId(stickerId);
        comment.setIsAi(0);
        commentMapper.insert(comment);
        postMapper.incrCommentCount(postId, 1);
        notificationService.notifyComment(postId, userId, c == null ? "" : c);
        processCommentMentions(post, comment.getId(), userId, mentions);
        return comment.getId();
    }

    // 处理评论里的 @ 提及（复用帖子 @ 的校验与通知逻辑）
    private void processCommentMentions(Post post, Long commentId, Long userId, List<Long> mentions) {
        if (mentions == null || mentions.isEmpty()) {
            return;
        }
        Set<Long> unique = new LinkedHashSet<>();
        for (Long m : mentions) {
            if (m != null) {
                unique.add(m);
            }
        }
        if (unique.contains(userId)) {
            throw new BusinessException("不能 @ 自己");
        }
        for (Long mentionedId : unique) {
            User mentioned = userMapper.findById(mentionedId);
            if (mentioned == null) {
                throw new BusinessException("被提及的用户不存在");
            }
            boolean isFriend = friendshipMapper.isDirectFriend(userId, mentionedId) > 0
                    || circleMemberMapper.hasCommonCircle(userId, mentionedId) > 0;
            if (!isFriend) {
                throw new BusinessException("只能 @ 好友");
            }
            mentionMapper.insert(post.getId(), commentId, mentionedId);
            if (postService.canView(post.getId(), mentionedId)) {
                notificationService.notifyCommentMention(post.getId(), userId, mentionedId);
            } else {
                notificationService.notifyMentionDenied(post.getId(), userId, mentionedId);
            }
        }
    }

    /** 删除自己的回应并回退计数。 */
    @Override
    @Transactional
    public void deleteComment(Long commentId) {
        Long userId = UserContext.getRequired();
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new BusinessException("回应不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的回应");
        }
        commentMapper.delete(commentId);
        postMapper.incrCommentCount(comment.getPostId(), -1);
    }

    /** 收藏/取消收藏（公告不可收藏）。 */
    @Override
    @Transactional
    public Map<String, Object> toggleFavorite(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = checkPost(postId);
        if (post.getIsAnnouncement() != null && post.getIsAnnouncement() == 1) {
            throw new BusinessException("公告不能收藏");
        }
        if (favoriteMapper.exists(postId, userId) > 0) {
            favoriteMapper.delete(postId, userId);
            return Map.of("favorited", false);
        } else {
            favoriteMapper.insert(postId, userId);
            return Map.of("favorited", true);
        }
    }

    /** 我的收藏列表（按收藏 id 倒序游标分页）。 */
    @Override
    public FeedVO favorites(Long cursorId, int limit) {
        Long userId = UserContext.getRequired();
        int limitClamped = Math.min(Math.max(limit, 1), MAX_LIMIT);
        // 旧收藏或退圈后失权的记录不占页容量，游标仅跨过已处理的记录。
        List<PostVO> list = new ArrayList<>();
        FeedVO vo = new FeedVO();
        vo.setList(list);
        Long cursor = cursorId;
        while (true) {
            List<Favorite> batch = favoriteMapper.findByUser(userId, cursor, limitClamped + 1);
            for (Favorite f : batch) {
                PostVO post = postService.getPostVO(f.getPostId());
                if (post != null && post.getIsAnnouncement() == 0) {
                    if (list.size() == limitClamped) {
                        vo.setNextCursor(String.valueOf(cursor));
                        return vo;
                    }
                    list.add(post);
                }
                cursor = f.getId();
            }
            if (batch.size() <= limitClamped) return vo;
        }
    }

    private Post checkPost(Long postId) {
        Post post = postMapper.lockById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        if (!postService.canView(postId)) {
            throw new BusinessException("无权查看该动态");
        }
        return post;
    }
}
