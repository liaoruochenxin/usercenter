package com.jiangwei.usercenter.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends RuntimeException {
    private final int errorCode;
    private final String errorMassege;
}
