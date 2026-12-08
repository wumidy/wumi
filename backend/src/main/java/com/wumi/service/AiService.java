package com.wumi.service;

import com.wumi.vo.AiChatVO;

/** AI 助手「哈基弥」服务：聊天解读、手动召唤评论与随机自动评论。 */
public interface AiService {

    /** 场景2：单轮聊天/解读（可带帖子上下文），已校验权限 + 限流。 */
    AiChatVO chat(Long userId, String message, Long postId);

    /** 场景1：手动召唤哈基弥到自己帖子下评论，返回评论内容。 */
    String summon(Long userId, Long postId);

    /** 场景1：发帖后随机（30%）触发 AI 主动评论，超限则跳过。 */
    void maybeAutoComment(Long postId);
}
