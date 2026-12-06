package com.wumi.service;

import java.util.Map;

public interface NotificationService {

    Map<String, Object> list(int pageNum, int pageSize);

    void read(Long id);

    Map<String, Object> unreadCount();

    void notifyLike(Long postId, Long actorId);

    void notifyComment(Long postId, Long actorId, String commentContent);

    void notifyFriendRequest(Long toUserId, Long fromUserId);

    void notifyCheckinReminder(Long userId);

    void notifyMention(Long postId, Long actorId, Long mentionedUserId);

    void notifyCommentMention(Long postId, Long actorId, Long mentionedUserId);

    void notifyMentionDenied(Long postId, Long actorId, Long mentionedUserId);

    void markFriendRequestRead(Long userId, Long actorId);
}
