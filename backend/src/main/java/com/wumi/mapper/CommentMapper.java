package com.wumi.mapper;

import com.wumi.entity.Comment;
import com.wumi.vo.CommentVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 回应 Mapper：回应列表（联查作者/表情包）与增删查。 */
@Mapper
public interface CommentMapper {

    // 帖子回应列表：LEFT JOIN 作者与表情包；AI 回应 user_id 为空仍能查出
    @Select("SELECT c.id, c.user_id, c.content, c.is_ai, c.create_time, COALESCE(u.display_name, u.username) AS username, u.avatar, s.url AS stickerUrl " +
            "FROM comments c LEFT JOIN users u ON c.user_id = u.id LEFT JOIN stickers s ON c.sticker_id = s.id " +
            "WHERE c.post_id = #{postId} ORDER BY c.create_time ASC")
    List<CommentVO> findByPostId(Long postId);

    @Insert("INSERT INTO comments(post_id, user_id, content, sticker_id, is_ai, create_time) VALUES(#{postId}, #{userId}, #{content}, #{stickerId}, #{isAi}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Delete("DELETE FROM comments WHERE id = #{id}")
    int delete(Long id);

    @Select("SELECT * FROM comments WHERE id = #{id}")
    Comment findById(Long id);
}
