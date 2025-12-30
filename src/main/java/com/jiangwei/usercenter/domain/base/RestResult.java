package com.jiangwei.usercenter.domain.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestResult<T> {
    private int code;
    private String message;
    private T data;

    public static <T> RestResult<T> ok() {
        return RestResult.ok(null);
    }

    public static <T> RestResult<T> ok(T data) {
        return new RestResult<>(200, "success", data);
    }

    public static <T> RestResult<T> error(int code, String message) {
        return new RestResult<>(code, message, null);
    }
}
