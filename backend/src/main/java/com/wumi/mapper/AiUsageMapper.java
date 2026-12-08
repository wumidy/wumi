package com.wumi.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** AI 调用记录 Mapper：记录每次 AI 调用类型与时间，支撑每日限流统计。 */
@Mapper
public interface AiUsageMapper {

    @Insert("INSERT INTO ai_usage(user_id, type, create_time) VALUES(#{userId}, #{type}, NOW())")
    int insert(@Param("userId") Long userId, @Param("type") String type);

    // 某用户当天某类调用次数
    @Select("SELECT COUNT(*) FROM ai_usage WHERE user_id = #{userId} AND type = #{type} AND create_time >= CURDATE()")
    int countToday(@Param("userId") Long userId, @Param("type") String type);

    // 当天 AI 主动评论总条数（全局）
    @Select("SELECT COUNT(*) FROM ai_usage WHERE type = 'auto' AND create_time >= CURDATE()")
    int countTodayAuto();
}
