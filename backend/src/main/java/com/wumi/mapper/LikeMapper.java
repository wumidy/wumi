package com.wumi.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LikeMapper {

    @Select("SELECT u.username FROM likes l JOIN users u ON l.user_id = u.id WHERE l.post_id = #{postId} ORDER BY l.create_time ASC LIMIT 3")
    List<String> findTopNames(@Param("postId") Long postId);

    @Insert("INSERT INTO likes(post_id, user_id, create_time) VALUES(#{postId}, #{userId}, NOW())")
    int insert(@Param("postId") Long postId, @Param("userId") Long userId);

    @Delete("DELETE FROM likes WHERE post_id = #{postId} AND user_id = #{userId}")
    int delete(@Param("postId") Long postId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM likes WHERE post_id = #{postId} AND user_id = #{userId}")
    int exists(@Param("postId") Long postId, @Param("userId") Long userId);
}
