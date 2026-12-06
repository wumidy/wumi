package com.wumi.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface QuoteMapper {

    @Insert("INSERT INTO quotes(post_id, quoted_post_id, create_time) VALUES(#{postId}, #{quotedPostId}, NOW())")
    int insert(@Param("postId") Long postId, @Param("quotedPostId") Long quotedPostId);

    @Select("SELECT quoted_post_id FROM quotes WHERE post_id = #{postId}")
    List<Long> findQuotedPostIds(Long postId);
}
