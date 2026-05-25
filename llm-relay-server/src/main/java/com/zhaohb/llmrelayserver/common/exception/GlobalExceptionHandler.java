package com.zhaohb.llmrelayserver.common.exception;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBizException(BizException ex) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, HttpMessageNotReadableException.class})
    public ApiResponse<Void> handleBadRequestException(Exception ex) {
        String message = "请求参数错误";
        if (ex instanceof MethodArgumentNotValidException validEx && validEx.getBindingResult().hasFieldErrors()) {
            message = Objects.requireNonNull(validEx.getBindingResult().getFieldError()).getDefaultMessage();
        } else if (ex instanceof BindException bindEx && bindEx.getBindingResult().hasFieldErrors()) {
            message = Objects.requireNonNull(bindEx.getBindingResult().getFieldError()).getDefaultMessage();
        }
        return ApiResponse.fail(400, message);
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ApiResponse<Void> handleDateTimeParseException(DateTimeParseException ex) {
        return ApiResponse.fail(400, "时间格式错误，请使用 yyyy-MM-dd HH:mm:ss");
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception ex) {
        log.error("Unhandled exception", ex);
        return ApiResponse.fail(500, "服务器内部错误");
    }
}
