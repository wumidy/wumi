package com.wumi.common;

import lombok.Getter;

/**
 * 业务异常，统一由 GlobalExceptionHandler 转成失败响应
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(0, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
