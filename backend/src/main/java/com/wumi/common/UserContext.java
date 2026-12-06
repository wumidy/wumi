package com.wumi.common;

/**
 * 当前登录用户上下文（ThreadLocal），由 JwtInterceptor 写入、请求结束清理。
 * 业务层一律从这里取用户 ID，不信任前端传入。
 */
public class UserContext {

    private static final ThreadLocal<Long> USER = new ThreadLocal<>();

    public static void set(Long userId) {
        USER.set(userId);
    }

    public static Long get() {
        return USER.get();
    }

    public static Long getRequired() {
        Long id = USER.get();
        if (id == null) {
            throw new BusinessException("未登录或登录已过期");
        }
        return id;
    }

    public static void clear() {
        USER.remove();
    }
}
