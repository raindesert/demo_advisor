package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class DemoRequest {

    @NotBlank(message = "name 不能为空")
    private String name;

    /**
     * 接受 yyyy-MM-dd 格式，例如 2026-06-01
     * 传入 2026/06/01 会触发 HttpMessageNotReadableException，由 GlobalExceptionHandler 统一处理
     */
    @NotNull(message = "date 不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate date;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
