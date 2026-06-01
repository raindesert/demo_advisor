package com.example.demo.advice;

import com.example.demo.dto.ErrorResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDate;
import java.util.List;

/**
 * 全局异常处理
 * 演示重点：
 * 1. HttpMessageNotReadableException —— JSON 解析失败，最常见的场景就是日期格式错误
 * 2. Exception —— 兜底，捕获未显式处理的异常
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理请求体解析失败
     * 典型场景：LocalDate 字段传入了 2026/06/01（应为 2026-06-01）
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {

        Throwable cause = ex.getCause();
        String message = "请求体格式错误";

        // Jackson 解析具体字段失败时，cause 是 InvalidFormatException
        if (cause instanceof InvalidFormatException ife) {
            String fieldPath = ife.getPath().stream()
                    .map(ref -> ref.getFieldName())
                    .reduce((a, b) -> a + "." + b)
                    .orElse("body");
            Class<?> targetType = ife.getTargetType();
            String value = String.valueOf(ife.getValue());

            // 单独识别 LocalDate 解析失败，给出更友好的提示
            if (targetType != null && LocalDate.class.isAssignableFrom(targetType)) {
                message = String.format("字段 [%s] 的值 [%s] 不是合法的日期格式，期望 yyyy-MM-dd", fieldPath, value);
            } else {
                message = String.format("字段 [%s] 的值 [%s] 类型不合法，期望 %s",
                        fieldPath, value, targetType == null ? "未知" : targetType.getSimpleName());
            }
        }

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 兜底异常处理
     * 注意：实际生产中建议针对常见异常（NullPointerException、IllegalArgumentException 等）单独处理，
     * 这里只是为了演示 @RestControllerAdvice 的统一兜底能力
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex, HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "服务器内部错误: " + ex.getClass().getSimpleName(),
                List.of(ex.getMessage()),
                request.getRequestURI()
        );
        return ResponseEntity.internalServerError().body(body);
    }
}
