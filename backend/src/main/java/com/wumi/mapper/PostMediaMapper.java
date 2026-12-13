package com.wumi.mapper;

import com.wumi.entity.PostMedia;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 动态媒体 Mapper：图片媒体的增查删。 */
@Mapper
public interface PostMediaMapper {

    @Insert("INSERT INTO posts_media(post_id, type, url, thumb_url, sort_order, position_in_body, create_time) " +
            "VALUES(#{postId}, #{type}, #{url}, #{thumbUrl}, #{sortOrder}, #{positionInBody}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostMedia media);

    // 按排序取某动态全部媒体
    @Select("SELECT * FROM posts_media WHERE post_id = #{postId} ORDER BY sort_order")
    List<PostMedia> findByPostId(Long postId);

    @Delete("DELETE FROM posts_media WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Delete("DELETE FROM posts_media WHERE post_id=#{id} AND type=1")
    void deleteVideos(Long id);

    @Select("SELECT COUNT(*) FROM posts_media WHERE type=0 AND (url=#{key} OR thumb_url=#{key})")
    int referencesKey(String key);
}
