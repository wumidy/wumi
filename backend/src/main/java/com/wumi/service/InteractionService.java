package com.wumi.service;

import com.wumi.vo.FeedVO;

import java.util.List;
import java.util.Map;

/** 互动服务：点赞、评论、收藏。 */
public interface InteractionService {

    /** 点赞/取消点赞，返回 {liked, likeCount} */
    Map<String, Object> toggleLike(Long postId);

    /** 回应，返回 commentId */
    Long comment(Long postId, String content, Long stickerId, List<Long> mentions);

    /** 删除回应（作者本人） */
    void deleteComment(Long commentId);

    /** 收藏/取消收藏，返回 {favorited} */
    Map<String, Object> toggleFavorite(Long postId);

    /** 收藏列表（游标分页，游标为 favorites.id） */
    FeedVO favorites(Long cursorId, int limit);
}
