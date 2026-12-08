package com.wumi.service;

import com.wumi.vo.ImageVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/** 对象存储（OSS）服务：上传图片/头像、签名 URL 与删除。 */
public interface OssService {

    /** 上传头像（私有），返回 {url: 签名URL, key: 存储key} */
    Map<String, String> uploadAvatar(MultipartFile file);

    /** 上传动态图片（私有），返回 url/thumbUrl（签名）+ key（持久化） */
    ImageVO uploadImage(MultipartFile file);

    /** 把 OSS key 转成签名 URL（15 分钟） */
    String signUrl(String key);

    /** 删除 OSS 对象（失败不抛异常） */
    void deleteObject(String key);
}
