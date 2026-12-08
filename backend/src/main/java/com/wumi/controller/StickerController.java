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

/** 表情包接口：上传、公开列表与我的表情包。 */
@RestController
@RequestMapping("/api/stickers")
public class StickerController {

    private final StickerService stickerService;

    public StickerController(StickerService stickerService) {
        this.stickerService = stickerService;
    }

    /** 上传表情包（提交审核）。入参：body.url 图片地址、body.tag 标签；返回表情包 ID；需登录。 */
    @PostMapping
    public Result<Long> upload(@RequestBody Map<String, String> body) {
        return Result.ok(stickerService.upload(body.get("url"), body.get("tag")));
    }

    /** 公开表情包列表（已审核通过）。返回表情包列表；需登录。 */
    @GetMapping
    public Result<List<StickerVO>> list() {
        return Result.ok(stickerService.list());
    }

    /** 我的表情包列表。返回表情包列表；需登录。 */
    @GetMapping("/mine")
    public Result<List<StickerVO>> mine() {
        return Result.ok(stickerService.mine());
    }
}
