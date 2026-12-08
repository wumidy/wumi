package com.wumi.mapper;

import com.wumi.vo.CircleMemberVO;
import com.wumi.vo.CircleVO;
import com.wumi.vo.FriendVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 圈子成员 Mapper：成员关系、同圈判定、圈子列表与成员列表。 */
@Mapper
public interface CircleMemberMapper {

    // 判断两用户是否同属任一圈子（好友判定的一部分）
    @Select("SELECT COUNT(*) FROM circle_members cm1 JOIN circle_members cm2 ON cm1.circle_id = cm2.circle_id WHERE cm1.user_id = #{a} AND cm2.user_id = #{b}")
    int hasCommonCircle(@Param("a") Long a, @Param("b") Long b);

    // 我的所有圈子成员（作为「圈子好友」来源）
    @Select("SELECT DISTINCT u.id, COALESCE(u.display_name, u.username) AS username, u.avatar FROM circle_members cm1 JOIN circle_members cm2 ON cm1.circle_id = cm2.circle_id JOIN users u ON u.id = cm2.user_id WHERE cm1.user_id = #{userId} AND cm2.user_id != #{userId}")
    List<FriendVO> findCircleFriends(Long userId);

    @Insert("INSERT INTO circle_members(circle_id, user_id, role, join_time) VALUES(#{circleId}, #{userId}, #{role}, NOW())")
    int insert(@Param("circleId") Long circleId, @Param("userId") Long userId, @Param("role") int role);

    @Delete("DELETE FROM circle_members WHERE circle_id = #{circleId} AND user_id = #{userId}")
    int delete(@Param("circleId") Long circleId, @Param("userId") Long userId);

    @Delete("DELETE FROM circle_members WHERE circle_id = #{circleId}")
    int deleteByCircle(@Param("circleId") Long circleId);

    // 圈子成员数（加入前判断是否满员）
    @Select("SELECT COUNT(*) FROM circle_members WHERE circle_id = #{circleId}")
    int countMembers(Long circleId);

    @Select("SELECT COUNT(*) FROM circle_members WHERE circle_id = #{circleId} AND user_id = #{userId}")
    int isMember(@Param("circleId") Long circleId, @Param("userId") Long userId);

    // 成员在圈中的角色（1 圈主，0 普通成员）
    @Select("SELECT role FROM circle_members WHERE circle_id = #{circleId} AND user_id = #{userId}")
    Integer findRole(@Param("circleId") Long circleId, @Param("userId") Long userId);

    // 我加入的圈子及成员数
    @Select("SELECT c.id, c.name, c.avatar, c.owner_id, (SELECT COUNT(*) FROM circle_members m WHERE m.circle_id = c.id) AS member_count " +
            "FROM circles c JOIN circle_members cm ON c.id = cm.circle_id WHERE cm.user_id = #{userId} ORDER BY c.create_time DESC")
    List<CircleVO> findMyCircles(Long userId);

    // 圈子成员列表：圈主排前，同角色按加入时间升序
    @Select("SELECT cm.user_id, cm.role, cm.join_time, COALESCE(u.display_name, u.username) AS username, u.avatar " +
            "FROM circle_members cm JOIN users u ON cm.user_id = u.id WHERE cm.circle_id = #{circleId} ORDER BY cm.role DESC, cm.join_time ASC")
    List<CircleMemberVO> findMembers(Long circleId);
}
