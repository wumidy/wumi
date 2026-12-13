package com.wumi.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;

/** 在动态写事务中清理失效的互动。保留其他动态指向已删除原帖的引用占位。 */
@Mapper
public interface PostCleanupMapper {
    @Select("""
        SELECT user_id FROM likes WHERE post_id=#{postId}
        UNION SELECT user_id FROM favorites WHERE post_id=#{postId}
        UNION SELECT user_id FROM comments WHERE post_id=#{postId} AND user_id IS NOT NULL AND is_ai=0
        UNION SELECT user_id FROM notifications WHERE post_id=#{postId} AND type='mention'
        """)
    List<Long> participants(Long postId);

    @Delete("""
        DELETE c,m FROM comments c LEFT JOIN mentions m ON m.comment_id=c.id
        WHERE c.post_id=#{postId} AND c.user_id=#{userId} AND c.is_ai=0
        """)
    void removeComments(@Param("postId") Long postId, @Param("userId") Long userId);

    @Delete("""
        DELETE FROM notifications WHERE post_id=#{postId} AND
        ((actor_id=#{userId} AND type IN ('comment','favorite','mention')) OR (user_id=#{userId} AND type='mention'))
        """)
    void removeNotices(@Param("postId") Long postId, @Param("userId") Long userId);

    @Update("""
        UPDATE posts SET like_count=(SELECT COUNT(*) FROM likes WHERE post_id=#{id}),
          comment_count=(SELECT COUNT(*) FROM comments WHERE post_id=#{id}) WHERE id=#{id}
        """)
    void recount(Long id);

    @Select("SELECT user_id FROM likes WHERE post_id=#{postId} AND user_id != #{owner} ORDER BY id DESC")
    List<Long> otherLikes(@Param("postId") Long postId, @Param("owner") Long owner);

    @Select("SELECT id FROM notifications WHERE post_id=#{id} AND type='like' ORDER BY id DESC LIMIT 1")
    Long latestLikeNotice(Long id);

    @Delete("DELETE FROM notifications WHERE post_id=#{postId} AND type='like' AND (#{keep} IS NULL OR id != #{keep})")
    void clearLikes(@Param("postId") Long postId, @Param("keep") Long keep);

    @Update("UPDATE notifications SET actor_id=#{actor}, content=#{text} WHERE id=#{id}")
    void reviseLike(@Param("id") Long id, @Param("actor") Long actor, @Param("text") String text);

    @Delete("DELETE FROM favorites WHERE post_id=#{id}")
    void clearFavorites(Long id);

    @Delete("DELETE FROM notifications WHERE post_id=#{id}")
    void clearNotifications(Long id);

    @Delete("DELETE FROM notifications WHERE post_id=#{id} AND type='announcement'")
    void clearAnnouncements(Long id);

    @Delete("DELETE FROM comments WHERE post_id=#{id}")
    void clearComments(Long id);

    @Delete("DELETE FROM likes WHERE post_id=#{id}")
    void clearPostLikes(Long id);

    @Delete("DELETE FROM mentions WHERE post_id=#{id}")
    void clearMentions(Long id);

    @Delete("DELETE FROM quotes WHERE post_id=#{id}")
    void clearQuotes(Long id);
}
