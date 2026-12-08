package com.wumi.common;

import lombok.Data;

/**
 * 统一响应体：code 1=成功 / 0=失败
 */
@Data
public class Result<T> {

    private int code;
    private String message;
    private T data;

    /** 成功响应（无数据） */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /** 成功响应（带数据） */
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 1;
        r.message = "成功";
        r.data = data;
        return r;
    }

    /** 失败响应 */
    public static <T> Result<T> fail(String message) {
        Result<T> r = new Result<>();
        r.code = 0;
        r.message = message;
        return r;
    }
}
