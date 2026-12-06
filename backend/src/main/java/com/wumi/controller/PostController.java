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

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public Result<PublishResultVO> publish(@Valid @RequestBody PostRequest req) {
        return Result.ok(postService.publish(req));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PostRequest req) {
        postService.update(id, req);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.ok(postService.detail(id));
    }

    @PostMapping("/{id}/unfeature")
    public Result<Void> unfeature(@PathVariable Long id) {
        postService.unfeature(id);
        return Result.ok();
    }

    @PostMapping("/{id}/unannounce")
    public Result<Void> unannounce(@PathVariable Long id) {
        postService.unannounce(id);
        return Result.ok();
    }
}
