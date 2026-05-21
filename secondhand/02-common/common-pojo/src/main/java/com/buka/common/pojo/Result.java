package com.buka.common.pojo;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.msg = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(String msg) {
        Result<T> r = new Result<>();
        r.code = 500;
        r.msg = msg;
        r.data = null; // 明确设置为 null
        return r;
    }

    /** 未登录或 Token 失效（与 HTTP 401 配合使用） */
    public static <T> Result<T> unauthorized(String msg) {
        Result<T> r = new Result<>();
        r.code = 401;
        r.msg = msg != null && !msg.isBlank() ? msg : "登录已过期，请重新登录";
        r.data = null;
        return r;
    }
}