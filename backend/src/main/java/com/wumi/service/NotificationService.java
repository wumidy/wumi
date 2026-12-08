package com.wumi.service;

import java.util.Map;

/** 通知服务：通知列表、已读与各类业务通知发送。 */
public interface NotificationService {

    /** 分页查询当前用户的通知列表。 */
    Map<String, Object> list(int pageNum, int pageSize);

    /** 标记通知已读（id 为空则全部已读）。 */
    void read(Long id);

    /** 查询未读通知数量。 */
    Map<String, Object> unreadCount();

    /** 发送点赞通知。 */
    void notifyLike(Long postId, Long actorId);

    /** 发送评论通知。 */
    void notifyComment(Long postId, Long actorId, String commentContent);

    /** 发送好友申请通知。 */
    void notifyFriendRequest(Long toUserId, Long fromUserId);

    /** 发送打卡提醒通知。 */
    void notifyCheckinReminder(Long userId);

    /** 发送 @提及通知。 */
    void notifyMention(Long postId, Long actorId, Long mentionedUserId);

    /** 发送评论中 @提及通知。 */
    void notifyCommentMention(Long postId, Long actorId, Long mentionedUserId);

    /** 发送 @提及被拒（无权限）通知。 */
    void notifyMentionDenied(Long postId, Long actorId, Long mentionedUserId);

    /** 标记某用户发来的好友申请通知为已读。 */
    void markFriendRequestRead(Long userId, Long actorId);
}
