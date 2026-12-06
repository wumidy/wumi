package com.wumi.service;

import com.wumi.dto.PostRequest;
import com.wumi.vo.FeedVO;
import com.wumi.vo.PostDetailVO;
import com.wumi.vo.PostVO;
import com.wumi.vo.PublishResultVO;

public interface PostService {

    PublishResultVO publish(PostRequest req);

    void update(Long postId, PostRequest req);

    void delete(Long postId);

    FeedVO feed(String view, Long circleId, Long userId, String cursor, int limit);

    FeedVO checkinFeed(String cursor, int limit);

    PostDetailVO detail(Long postId);

    boolean canView(Long postId);

    boolean canView(Long postId, Long userId);

    PostVO getPostVO(Long postId);

    void unfeature(Long postId);

    void unannounce(Long postId);

    void adminDelete(Long postId);
}
