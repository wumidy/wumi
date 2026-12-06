package com.wumi.mapper;

import com.wumi.entity.CircleInvite;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CircleInviteMapper {

    @Insert("INSERT INTO circle_invites(circle_id, code, status, created_by, create_time) VALUES(#{circleId}, #{code}, 1, #{createdBy}, NOW())")
    int insert(CircleInvite invite);

    @Select("SELECT * FROM circle_invites WHERE code = #{code} AND status = 1")
    CircleInvite findByCode(String code);

    @Update("UPDATE circle_invites SET status = 0 WHERE circle_id = #{circleId} AND status = 1")
    int invalidateByCircle(Long circleId);
}
