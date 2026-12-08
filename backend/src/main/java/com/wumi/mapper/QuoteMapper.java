package com.wumi.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** #引用 Mapper：帖子引用关系。 */
@Mapper
public interface QuoteMapper {

    @Insert("INSERT INTO quotes(post_id, quoted_post_id, create_time) VALUES(#{postId}, #{quotedPostId}, NOW())")
    int insert(@Param("postId") Long postId, @Param("quotedPostId") Long quotedPostId);

    // 帖子引用的原帖 id 列表
    @Select("SELECT quoted_post_id FROM quotes WHERE post_id = #{postId}")
    List<Long> findQuotedPostIds(Long postId);
}
