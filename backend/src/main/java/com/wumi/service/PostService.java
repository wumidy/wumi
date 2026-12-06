package com.wumi.service;

import com.wumi.dto.PostRequest;
import com.wumi.vo.FeedVO;
import com.wumi.vo.PostDetailVO;
import com.wumi.vo.PostVO;

public interface PostService {

    Long publish(PostRequest req);

    void update(Long postId, PostRequest req);

    void delete(Long postId);

    FeedVO feed(String view, Long circleId, Long userId, String cursor, int limit);

    PostDetailVO detail(Long postId);

    boolean canView(Long postId);

    PostVO getPostVO(Long postId);

    void unfeature(Long postId);

    void unannounce(Long postId);

    void adminDelete(Long postId);
}
