package com.wumi.controller;

import com.wumi.common.Result;
import com.wumi.service.OssService;
import com.wumi.vo.ImageVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final OssService ossService;

    public UploadController(OssService ossService) {
        this.ossService = ossService;
    }

    @PostMapping("/image")
    public Result<ImageVO> image(@RequestParam("file") MultipartFile file) {
        return Result.ok(ossService.uploadImage(file));
    }

    @PostMapping("/avatar")
    public Result<Map<String, String>> avatar(@RequestParam("file") MultipartFile file) {
        return Result.ok(ossService.uploadAvatar(file));
    }
}
