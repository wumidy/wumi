package com.wumi.mapper;

import com.wumi.entity.CircleInvite;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 圈子邀请码 Mapper：邀请码生成、查询与失效。 */
@Mapper
public interface CircleInviteMapper {

    @Insert("INSERT INTO circle_invites(circle_id, code, status, created_by, create_time) VALUES(#{circleId}, #{code}, 1, #{createdBy}, NOW())")
    int insert(CircleInvite invite);

    // 按邀请码查有效（status=1）邀请
    @Select("SELECT * FROM circle_invites WHERE code = #{code} AND status = 1")
    CircleInvite findByCode(String code);

    // 作废该圈子所有未使用的邀请码
    @Update("UPDATE circle_invites SET status = 0 WHERE circle_id = #{circleId} AND status = 1")
    int invalidateByCircle(Long circleId);
}
