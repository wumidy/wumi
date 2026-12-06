package com.wumi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.wumi.common.UserContext;
import com.wumi.entity.Notification;
import com.wumi.entity.Post;
import com.wumi.entity.User;
import com.wumi.mapper.NotificationMapper;
import com.wumi.mapper.PostMapper;
import com.wumi.mapper.UserMapper;
import com.wumi.service.NotificationService;
import com.wumi.service.OssService;
import com.wumi.vo.NotificationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final OssService ossService;

    public NotificationServiceImpl(NotificationMapper notificationMapper, PostMapper postMapper,
                                   UserMapper userMapper, OssService ossService) {
        this.notificationMapper = notificationMapper;
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
    }

    @Override
    public Map<String, Object> list(int pageNum, int pageSize) {
        Long userId = UserContext.getRequired();
        PageHelper.startPage(pageNum, pageSize);
        List<NotificationVO> list = notificationMapper.findList(userId);
        for (NotificationVO n : list) {
            if (n.getActorAvatar() != null && !n.getActorAvatar().isEmpty()) {
                n.setActorAvatar(ossService.signUrl(n.getActorAvatar()));
            }
        }
        PageInfo<NotificationVO> page = new PageInfo<>(list);
        return Map.of("total", page.getTotal(), "list", list);
    }

    @Override
    public void read(Long id) {
        Long userId = UserContext.getRequired();
        if (id == null) {
            notificationMapper.markAllRead(userId);
        } else {
            notificationMapper.markRead(id, userId);
        }
    }

    @Override
    public Map<String, Object> unreadCount() {
        Long userId = UserContext.getRequired();
        return Map.of("count", notificationMapper.unreadCount(userId));
    }

    @Override
    @Transactional
    public void notifyLike(Long postId, Long actorId) {
        Post post = postMapper.findById(postId);
        if (post == null || post.getUserId().equals(actorId)) {
            return;
        }
        String actorName = username(actorId);
        Notification existing = notificationMapper.findLikeNotice(post.getUserId(), postId);
        if (existing != null) {
            int n = Math.max(1, post.getLikeCount());
            notificationMapper.updateLikeNotice(existing.getId(), actorId, actorName + " 等 " + n + " 人赞了你的动态");
        } else {
            Notification notif = new Notification();
            notif.setUserId(post.getUserId());
            notif.setType("like");
            notif.setActorId(actorId);
            notif.setPostId(postId);
            notif.setContent(actorName + " 赞了你的动态");
            notif.setIsRead(0);
            notificationMapper.insert(notif);
        }
    }

    @Override
    @Transactional
    public void notifyComment(Long postId, Long actorId, String commentContent) {
        Post post = postMapper.findById(postId);
        if (post == null || post.getUserId().equals(actorId)) {
            return;
        }
        String text = commentContent == null ? "" : commentContent;
        if (text.length() > 30) {
            text = text.substring(0, 30) + "…";
        }
        Notification notif = new Notification();
        notif.setUserId(post.getUserId());
        notif.setType("comment");
        notif.setActorId(actorId);
        notif.setPostId(postId);
        notif.setContent(username(actorId) + " 回应了你的动态：「" + text + "」");
        notif.setIsRead(0);
        notificationMapper.insert(notif);
    }

    @Override
    @Transactional
    public void notifyFriendRequest(Long toUserId, Long fromUserId) {
        Notification notif = new Notification();
        notif.setUserId(toUserId);
        notif.setType("friend_request");
        notif.setActorId(fromUserId);
        notif.setContent(username(fromUserId) + " 申请添加你为好友");
        notif.setIsRead(0);
        notificationMapper.insert(notif);
    }

    @Override
    @Transactional
    public void notifyCheckinReminder(Long userId) {
        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setType("checkin_reminder");
        notif.setContent("别忘了今天的打卡哦，坚持就是胜利 📅");
        notif.setIsRead(0);
        notificationMapper.insert(notif);
    }

    @Override
    @Transactional
    public void notifyMention(Long postId, Long actorId, Long mentionedUserId) {
        Notification notif = new Notification();
        notif.setUserId(mentionedUserId);
        notif.setType("mention");
        notif.setActorId(actorId);
        notif.setPostId(postId);
        notif.setContent(username(actorId) + " 在动态中提到了你");
        notif.setIsRead(0);
        notificationMapper.insert(notif);
    }

    @Override
    @Transactional
    public void notifyCommentMention(Long postId, Long actorId, Long mentionedUserId) {
        Notification notif = new Notification();
        notif.setUserId(mentionedUserId);
        notif.setType("mention");
        notif.setActorId(actorId);
        notif.setPostId(postId);
        notif.setContent(username(actorId) + " 在回应中提到了你");
        notif.setIsRead(0);
        notificationMapper.insert(notif);
    }

    @Override
    @Transactional
    public void notifyMentionDenied(Long postId, Long actorId, Long mentionedUserId) {
        Notification toMentioned = new Notification();
        toMentioned.setUserId(mentionedUserId);
        toMentioned.setType("mention_denied");
        toMentioned.setActorId(actorId);
        toMentioned.setPostId(postId);
        toMentioned.setContent(username(actorId) + " 提到你的动态，但你无权查看");
        toMentioned.setIsRead(0);
        notificationMapper.insert(toMentioned);

        Notification toActor = new Notification();
        toActor.setUserId(actorId);
        toActor.setType("mention_denied");
        toActor.setActorId(mentionedUserId);
        toActor.setPostId(postId);
        toActor.setContent("你提及的 " + username(mentionedUserId) + " 无权查看该动态");
        toActor.setIsRead(0);
        notificationMapper.insert(toActor);
    }

    @Override
    public void markFriendRequestRead(Long userId, Long actorId) {
        notificationMapper.markFriendRequestRead(userId, actorId);
    }

    private String username(Long userId) {
        User user = userMapper.findById(userId);
        return user == null ? "用户" : user.getUsername();
    }
}
