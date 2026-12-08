package com.wumi.common;

import lombok.Getter;

/**
 * 业务异常，统一由 GlobalExceptionHandler 转成失败响应
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;    // 失败码，默认 0

    /** 默认失败码 0 的业务异常 */
    public BusinessException(String message) {
        this(0, message);
    }

    /** 指定失败码的业务异常 */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
