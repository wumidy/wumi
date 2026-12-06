package com.wumi.mapper;

import com.wumi.entity.Notification;
import com.wumi.vo.NotificationVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("INSERT INTO notifications(user_id, type, actor_id, post_id, circle_id, content, is_read, create_time) " +
            "VALUES(#{userId}, #{type}, #{actorId}, #{postId}, #{circleId}, #{content}, #{isRead}, NOW())")
    int insert(Notification n);

    @Select("SELECT n.id, n.type, n.actor_id, n.post_id, n.circle_id, n.content, n.is_read, n.create_time, " +
            "COALESCE(u.display_name, u.username) AS actor_name, u.avatar AS actor_avatar " +
            "FROM notifications n LEFT JOIN users u ON n.actor_id = u.id " +
            "WHERE n.user_id = #{userId} ORDER BY n.create_time DESC, n.id DESC")
    List<NotificationVO> findList(Long userId);

    @Select("SELECT COUNT(*) FROM notifications WHERE user_id = #{userId} AND is_read = 0")
    int unreadCount(Long userId);

    @Update("UPDATE notifications SET is_read = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notifications SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    int markAllRead(Long userId);

    @Select("SELECT * FROM notifications WHERE user_id = #{userId} AND type = 'like' AND post_id = #{postId} AND is_read = 0 ORDER BY id DESC LIMIT 1")
    Notification findLikeNotice(@Param("userId") Long userId, @Param("postId") Long postId);

    @Update("UPDATE notifications SET actor_id = #{actorId}, content = #{content}, create_time = NOW() WHERE id = #{id}")
    int updateLikeNotice(@Param("id") Long id, @Param("actorId") Long actorId, @Param("content") String content);

    @Update("UPDATE notifications SET is_read = 1 WHERE user_id = #{userId} AND type = 'friend_request' AND actor_id = #{actorId} AND is_read = 0")
    int markFriendRequestRead(@Param("userId") Long userId, @Param("actorId") Long actorId);
}
