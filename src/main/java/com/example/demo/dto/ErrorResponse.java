package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统一错误响应体
 */
public class ErrorResponse {

    private int code;
    private String message;
    private List<String> details;
    private LocalDateTime timestamp;
    private String path;

    public ErrorResponse(int code, String message, List<String> details, String path) {
        this.code = code;
        this.message = message;
        this.details = details;
        this.timestamp = LocalDateTime.now();
        this.path = path;
    }

    public ErrorResponse(int code, String message, String path) {
        this(code, message, null, path);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getDetails() {
        return details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getPath() {
        return path;
    }
}
