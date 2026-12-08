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

/** 文件上传接口：上传图片与头像（后端中转至 OSS）。 */
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final OssService ossService;

    public UploadController(OssService ossService) {
        this.ossService = ossService;
    }

    /** 上传图片（私有，动态用）。入参：file 图片文件；返回图片 VO（签名 URL + key）；需登录。 */
    @PostMapping("/image")
    public Result<ImageVO> image(@RequestParam("file") MultipartFile file) {
        return Result.ok(ossService.uploadImage(file));
    }

    /** 上传头像（私有）。入参：file 图片文件；返回 {url, key}；需登录。 */
    @PostMapping("/avatar")
    public Result<Map<String, String>> avatar(@RequestParam("file") MultipartFile file) {
        return Result.ok(ossService.uploadAvatar(file));
    }
}
