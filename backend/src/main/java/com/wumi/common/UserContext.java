package com.wumi.common;

/**
 * 当前登录用户上下文（ThreadLocal），由 JwtInterceptor 写入、请求结束清理。
 * 业务层一律从这里取用户 ID，不信任前端传入。
 */
public class UserContext {

    private static final ThreadLocal<Long> USER = new ThreadLocal<>();

    /** 写入当前登录用户ID（由 JwtInterceptor 调用） */
    public static void set(Long userId) {
        USER.set(userId);
    }

    /** 获取当前登录用户ID，未登录时可能为 null */
    public static Long get() {
        return USER.get();
    }

    /** 获取当前登录用户ID，未登录时抛业务异常 */
    public static Long getRequired() {
        Long id = USER.get();
        if (id == null) {
            throw new BusinessException("未登录或登录已过期");
        }
        return id;
    }

    /** 清理 ThreadLocal，请求结束时调用，防止内存泄漏 */
    public static void clear() {
        USER.remove();
    }
}
