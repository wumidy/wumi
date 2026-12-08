package com.wumi.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 帖子-圈子关联 Mapper：圈帖归属与可见性判定。 */
@Mapper
public interface PostCircleMapper {

    @Insert("INSERT INTO post_circles(post_id, circle_id) VALUES(#{postId}, #{circleId})")
    int insert(@Param("postId") Long postId, @Param("circleId") Long circleId);

    @Delete("DELETE FROM post_circles WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Select("SELECT circle_id FROM post_circles WHERE post_id = #{postId}")
    List<Long> findCircleIds(Long postId);

    // 查看者是否为该帖任一关联圈子的成员（仅圈子可见性判定）
    @Select("SELECT COUNT(*) FROM post_circles pc JOIN circle_members cm ON pc.circle_id = cm.circle_id WHERE pc.post_id = #{postId} AND cm.user_id = #{userId}")
    int isViewerInCircles(@Param("postId") Long postId, @Param("userId") Long userId);

    // 帖子关联的圈子名（按圈子 id 排序）
    @Select("SELECT c.name FROM post_circles pc JOIN circles c ON pc.circle_id = c.id WHERE pc.post_id = #{postId} ORDER BY c.id")
    List<String> findCircleNames(Long postId);
}
