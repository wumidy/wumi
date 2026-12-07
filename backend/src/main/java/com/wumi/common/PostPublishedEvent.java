package com.wumi.common;

/**
 * 动态发布成功事件（事务提交后触发，用于异步 AI 随机评论）。
 */
public record PostPublishedEvent(Long postId) {
}
