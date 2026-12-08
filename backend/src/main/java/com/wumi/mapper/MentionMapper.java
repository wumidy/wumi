package com.wumi.mapper;

import com.wumi.vo.MentionVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** @提及 Mapper：帖子/回应下的提及记录。 */
@Mapper
public interface MentionMapper {

    @Insert("INSERT INTO mentions(post_id, comment_id, user_id, create_time) VALUES(#{postId}, #{commentId}, #{userId}, NOW())")
    int insert(@Param("postId") Long postId, @Param("commentId") Long commentId, @Param("userId") Long userId);

    // 帖子下的提及（comment_id 为空表示帖子级提及）
    @Select("SELECT m.user_id AS userId, u.username AS username " +
            "FROM mentions m LEFT JOIN users u ON m.user_id = u.id WHERE m.post_id = #{postId} AND m.comment_id IS NULL")
    List<MentionVO> findByPostId(Long postId);

    // 某条回应下的提及
    @Select("SELECT m.user_id AS userId, u.username AS username " +
            "FROM mentions m LEFT JOIN users u ON m.user_id = u.id WHERE m.comment_id = #{commentId}")
    List<MentionVO> findByCommentId(Long commentId);
}
