package com.wumi.mapper;

import com.wumi.vo.FriendVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FriendshipMapper {

    @Select("SELECT COUNT(*) FROM friendships WHERE (user_id = #{a} AND friend_id = #{b}) OR (user_id = #{b} AND friend_id = #{a})")
    int isDirectFriend(@Param("a") Long a, @Param("b") Long b);

    @Insert("INSERT INTO friendships(user_id, friend_id, create_time) VALUES(#{a}, #{b}, NOW())")
    int insert(@Param("a") Long a, @Param("b") Long b);

    @Delete("DELETE FROM friendships WHERE (user_id = #{a} AND friend_id = #{b}) OR (user_id = #{b} AND friend_id = #{a})")
    int delete(@Param("a") Long a, @Param("b") Long b);

    @Select("SELECT u.id, u.username AS username, u.display_name AS displayName, u.avatar FROM friendships f JOIN users u ON u.id = CASE WHEN f.user_id = #{userId} THEN f.friend_id ELSE f.user_id END WHERE f.user_id = #{userId} OR f.friend_id = #{userId}")
    List<FriendVO> findDirectFriends(Long userId);
}
