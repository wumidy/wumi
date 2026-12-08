package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.dto.PostRequest;
import com.wumi.service.PostService;
import com.wumi.vo.PostDetailVO;
import com.wumi.vo.PublishResultVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 动态（帖子）接口：发布、更新、删除、详情及取消精品/公告。 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /** 发布动态。入参：req 发布请求（内容/可见性/媒体等）；返回发布结果；需登录。 */
    @PostMapping
    public Result<PublishResultVO> publish(@Valid @RequestBody PostRequest req) {
        return Result.ok(postService.publish(req));
    }

    /** 更新动态。入参：id 动态ID、req 更新请求；返回空；需登录（作者本人）。 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PostRequest req) {
        postService.update(id, req);
        return Result.ok();
    }

    /** 删除动态。入参：id 动态ID；返回空；需登录（作者本人）。 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return Result.ok();
    }

    /** 动态详情。入参：id 动态ID；返回详情；需登录。 */
    @GetMapping("/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.ok(postService.detail(id));
    }

    /** 取消精品标记。入参：id 动态ID；返回空；需登录（作者/管理员）。 */
    @PostMapping("/{id}/unfeature")
    public Result<Void> unfeature(@PathVariable Long id) {
        postService.unfeature(id);
        return Result.ok();
    }

    /** 取消公告标记。入参：id 动态ID；返回空；需登录（作者/管理员）。 */
    @PostMapping("/{id}/unannounce")
    public Result<Void> unannounce(@PathVariable Long id) {
        postService.unannounce(id);
        return Result.ok();
    }
}
