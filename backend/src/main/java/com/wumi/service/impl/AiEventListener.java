package com.wumi.service.impl;

import com.wumi.common.PostPublishedEvent;
import com.wumi.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 动态发布事件监听器：事务提交后异步触发 AI 随机评论。
 * 独立组件（不实现接口）以便 @Async 走 CGLIB 代理，@TransactionalEventListener 方法可见。
 */
@Component
@RequiredArgsConstructor
public class AiEventListener {

    private final AiService aiService;

    /** 动态发布后（事务已提交）异步触发，判断是否让 AI 随机评论。 */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPostPublished(PostPublishedEvent event) {
        aiService.maybeAutoComment(event.postId());
    }
}
