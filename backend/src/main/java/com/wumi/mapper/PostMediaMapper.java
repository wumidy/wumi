package com.wumi.mapper;

import com.wumi.entity.PostMedia;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostMediaMapper {

    @Insert("INSERT INTO posts_media(post_id, type, url, thumb_url, sort_order, position_in_body, create_time) " +
            "VALUES(#{postId}, #{type}, #{url}, #{thumbUrl}, #{sortOrder}, #{positionInBody}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostMedia media);

    @Select("SELECT * FROM posts_media WHERE post_id = #{postId} ORDER BY sort_order")
    List<PostMedia> findByPostId(Long postId);

    @Delete("DELETE FROM posts_media WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);
}
