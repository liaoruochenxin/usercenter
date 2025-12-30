package com.jiangwei.usercenter.domain.base;

public class RestResult<T> {
    private int code;
    private String message;
    private T data;

    

    public RestResult() {
    }

    public RestResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> RestResult<T> ok() {
        return RestResult.ok(null);
    }

    public static <T> RestResult<T> ok(T data) {
        return new RestResult<>(200, "success", data);
    }
}
