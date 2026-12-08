package com.wumi.service;

import com.wumi.dto.PostRequest;
import com.wumi.vo.FeedVO;
import com.wumi.vo.PostDetailVO;
import com.wumi.vo.PostVO;
import com.wumi.vo.PublishResultVO;

/** 动态（帖子）核心服务：发布、更新、删除、Feed 流、详情与可见性校验。 */
public interface PostService {

    /** 发布动态，返回发布结果（含动态 ID）。 */
    PublishResultVO publish(PostRequest req);

    /** 更新指定动态。 */
    void update(Long postId, PostRequest req);

    /** 删除指定动态（作者本人，硬删除并级联清理资源）。 */
    void delete(Long postId);

    /** 查询动态 Feed 流（view 区分广场/好友/圈子/个人等视图），游标分页。 */
    FeedVO feed(String view, Long circleId, Long userId, String cursor, int limit);

    /** 查询打卡动态 Feed（游标分页）。 */
    FeedVO checkinFeed(String cursor, int limit);

    /** 查询动态详情。 */
    PostDetailVO detail(Long postId);

    /** 校验当前登录用户是否可查看该动态。 */
    boolean canView(Long postId);

    /** 校验指定用户是否可查看该动态。 */
    boolean canView(Long postId, Long userId);

    /** 获取动态展示对象（VO）。 */
    PostVO getPostVO(Long postId);

    /** 取消精品标记。 */
    void unfeature(Long postId);

    /** 取消公告标记。 */
    void unannounce(Long postId);

    /** 管理员删除动态（硬删除）。 */
    void adminDelete(Long postId);
}
