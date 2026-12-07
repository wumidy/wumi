package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.StickerService;
import com.wumi.vo.StickerVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stickers")
public class StickerController {

    private final StickerService stickerService;

    public StickerController(StickerService stickerService) {
        this.stickerService = stickerService;
    }

    @PostMapping
    public Result<Long> upload(@RequestBody Map<String, String> body) {
        return Result.ok(stickerService.upload(body.get("url"), body.get("tag")));
    }

    @GetMapping
    public Result<List<StickerVO>> list() {
        return Result.ok(stickerService.list());
    }

    @GetMapping("/mine")
    public Result<List<StickerVO>> mine() {
        return Result.ok(stickerService.mine());
    }
}
