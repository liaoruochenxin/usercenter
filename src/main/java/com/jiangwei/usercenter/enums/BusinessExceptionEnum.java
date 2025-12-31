package com.jiangwei.usercenter.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessExceptionEnum {
    BAD_REQUEST(400, "Bad request"),
    UNAUTHORIZED(401, "登录已过期，请重新登录"),
    FORBIDDEN(403, "Forbidden"),
    TOO_MANY_REQUESTS(429, "Too Many Requests"),
    INTERNAL_SERVER_ERROR(500, "Internal server error"),
    ENUM_NOT_FOUND(600, "Enum not found"),
    SYSTEM_BUSY(700, "系统繁忙"),
    ;

    private final int code;
    private final String name;
}
