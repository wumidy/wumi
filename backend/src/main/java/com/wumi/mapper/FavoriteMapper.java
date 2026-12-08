package com.wumi.mapper;

import com.wumi.entity.Favorite;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 收藏 Mapper：收藏关系与游标分页列表。 */
@Mapper
public interface FavoriteMapper {

    @Insert("INSERT INTO favorites(post_id, user_id, create_time) VALUES(#{postId}, #{userId}, NOW())")
    int insert(@Param("postId") Long postId, @Param("userId") Long userId);

    @Delete("DELETE FROM favorites WHERE post_id = #{postId} AND user_id = #{userId}")
    int delete(@Param("postId") Long postId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM favorites WHERE post_id = #{postId} AND user_id = #{userId}")
    int exists(@Param("postId") Long postId, @Param("userId") Long userId);

    // 我的收藏（按收藏 id 倒序游标分页）
    @Select("SELECT * FROM favorites WHERE user_id = #{userId} AND (#{cursorId} IS NULL OR id < #{cursorId}) ORDER BY id DESC LIMIT #{limit}")
    List<Favorite> findByUser(@Param("userId") Long userId, @Param("cursorId") Long cursorId, @Param("limit") int limit);
}
