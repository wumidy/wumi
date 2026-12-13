package com.wumi.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.service.OssService;
import com.wumi.vo.ImageVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OSS 对象存储服务：上传头像/图片、签名 URL（带缓存）、删除对象。
 */
@Service
public class OssServiceImpl implements OssService {

    private static final Set<String> IMAGE_EXTS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final Set<String> AVATAR_EXTS = Set.of("jpg", "jpeg", "png", "webp");
    private static final long AVATAR_MAX = 2L * 1024 * 1024;
    private static final long IMAGE_MAX = 15L * 1024 * 1024;
    private static final long SIGN_EXPIRE_MILLIS = 15L * 60 * 1000;
    private static final long CACHE_TTL_MILLIS = 10L * 60 * 1000; // 签名 URL 缓存 10 分钟（< 15 分钟有效期）

    private final OSS oss;
    private final Map<String, CacheEntry> signCache = new ConcurrentHashMap<>();

    @Value("${oss.bucket}")
    private String bucket;

    public OssServiceImpl(OSS oss) {
        this.oss = oss;
    }

    /** 上传头像：2MB 内、jpg/jpeg/png/webp，存 avatar/ 目录（公开访问）。 */
    @Override
    public Map<String, String> uploadAvatar(MultipartFile file) {
        checkFile(file, AVATAR_MAX, AVATAR_EXTS, "头像");
        String key = "avatar/" + uuid() + "." + ext(file.getOriginalFilename());
        putObject(key, file);
        return Map.of("url", signUrl(key), "key", key);
    }

    /** 上传动态图片：15MB 内，存 post/ 目录（私有，走签名 URL），返回签名地址与 key。 */
    @Override
    public ImageVO uploadImage(MultipartFile file) {
        checkFile(file, IMAGE_MAX, IMAGE_EXTS, "图片");
        String key = "post/" + UserContext.getRequired() + "/" + uuid() + "." + ext(file.getOriginalFilename());
        putObject(key, file);
        String url = signUrl(key);
        ImageVO vo = new ImageVO();
        vo.setUrl(url);
        vo.setThumbUrl(url);
        vo.setKey(key);
        return vo;
    }

    /** 生成带缓存的签名 URL：缓存 10 分钟（小于 15 分钟有效期），避免频繁请求 OSS。 */
    @Override
    public String signUrl(String key) {
        if (key == null || key.isEmpty()) {
            return key;
        }
        long now = System.currentTimeMillis();
        CacheEntry cached = signCache.get(key);
        if (cached != null && cached.expireAt > now) {
            return cached.url;
        }
        Date expiration = new Date(now + SIGN_EXPIRE_MILLIS);
        String url = oss.generatePresignedUrl(bucket, key, expiration).toString();
        signCache.put(key, new CacheEntry(url, now + CACHE_TTL_MILLIS));
        return url;
    }

    /** 删除对象：失败不影响主流程（动态硬删除时级联调用）。 */
    @Override
    public void deleteObject(String key) {
        if (key == null || key.isEmpty()) {
            return;
        }
        try {
            oss.deleteObject(bucket, key);
            signCache.remove(key);
        } catch (Exception ignored) {
            // 删除 OSS 对象失败不影响主流程
        }
    }

    private void putObject(String key, MultipartFile file) {
        try {
            ObjectMetadata meta = new ObjectMetadata();
            meta.setContentType(file.getContentType());
            oss.putObject(bucket, key, file.getInputStream(), meta);
        } catch (Exception e) {
            throw new BusinessException("上传失败，请稍后重试");
        }
    }

    private void checkFile(MultipartFile file, long max, Set<String> exts, String label) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择" + label + "文件");
        }
        if (file.getSize() > max) {
            throw new BusinessException(label + "大小超出限制");
        }
        if (!exts.contains(ext(file.getOriginalFilename()))) {
            throw new BusinessException(label + "格式不支持");
        }
    }

    private String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String ext(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    private static final class CacheEntry {
        final String url;
        final long expireAt;

        CacheEntry(String url, long expireAt) {
            this.url = url;
            this.expireAt = expireAt;
        }
    }
}
