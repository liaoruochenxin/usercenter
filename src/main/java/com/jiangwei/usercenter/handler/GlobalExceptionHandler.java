package com.jiangwei.usercenter.handler;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.jiangwei.usercenter.domain.base.RestResult;
import com.jiangwei.usercenter.enums.BusinessExceptionEnum;
import com.jiangwei.usercenter.exception.BusinessException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Throwable.class)
    @ResponseBody
    public RestResult<String> handleException(HttpServletRequest request, HttpServletResponse response,
            Throwable throwable) {
        if (throwable instanceof BindingResult bindingResult) {
            return handleBindingError(request, bindingResult);
        }
        if (throwable instanceof BusinessException businessException) {
            log.info("BusinessException: {}", throwable.getMessage());
            return RestResult.error(businessException.getErrorCode(), businessException.getErrorMassege());
        }
        if (throwable instanceof AccessDeniedException) {
            log.info("AccessDeniedException: {}", throwable.getMessage());
            return RestResult.error(BusinessExceptionEnum.FORBIDDEN.getCode(),
                    BusinessExceptionEnum.FORBIDDEN.getName());
        }
        if (throwable instanceof IllegalArgumentException) {
            log.info("IllegalArgumentException: {}", throwable.getMessage());
            return RestResult.error(BusinessExceptionEnum.BAD_REQUEST.getCode(), throwable.getMessage());
        }
        if (throwable instanceof HttpMessageNotReadableException) {
            log.info("HttpMessageNotReadableException: {}, url:{}", throwable.getMessage(), request.getRequestURI());
            return RestResult.error(BusinessExceptionEnum.BAD_REQUEST.getCode(),
                    BusinessExceptionEnum.BAD_REQUEST.getName());
        }
        if (throwable instanceof NoResourceFoundException) {
            log.info("NoResourceFoundException: {}, url:{}", throwable.getMessage(), request.getRequestURI());
            return RestResult.error(BusinessExceptionEnum.BAD_REQUEST.getCode(),
                    BusinessExceptionEnum.BAD_REQUEST.getName());
        }
        String traceId = UUID.randomUUID().toString();
        log.error("Error occurred!, traceId: {}, url:{}", traceId, request.getRequestURI(), throwable);
        return RestResult.error(BusinessExceptionEnum.INTERNAL_SERVER_ERROR.getCode(), traceId);
    }

    /**
     * 专门处理JSON请求体校验失败异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public RestResult<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e,
            HttpServletRequest request) {
        // 直接使用 e.getBindingResult() 获取绑定结果
        log.error("JSON请求参数校验失败,{}", e.getBindingResult());
        return handleBindingError(request, e.getBindingResult());
    }

    private RestResult<String> handleBindingError(HttpServletRequest request, BindingResult bindingResult) {
        List<ObjectError> allErrors = bindingResult.getAllErrors();
        ObjectError objectError = allErrors.get(0);
        if (objectError instanceof FieldError fieldError) {
            log.warn("request params binding exception. URI={}, object={}, field={}, rejectedValue={}, msg={}",
                    request.getRequestURI(), fieldError.getObjectName(), fieldError.getField(),
                    fieldError.getRejectedValue(), fieldError.getDefaultMessage());
        } else {
            log.warn("request params binding exception. URI={}, object={}, msg={}", request.getRequestURI(),
                    objectError.getObjectName(), objectError.getDefaultMessage());
        }
        return RestResult.error(400, objectError.getDefaultMessage());
    }
}
