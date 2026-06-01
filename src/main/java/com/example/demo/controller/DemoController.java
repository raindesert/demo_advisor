package com.example.demo.controller;

import com.example.demo.dto.DemoRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @PostMapping
    public Map<String, Object> create(@RequestBody DemoRequest request) {
        return Map.of(
                "code", 200,
                "message", "ok",
                "data", Map.of(
                        "name", request.getName(),
                        "date", request.getDate()
                )
        );
    }

    /**
     * 故意抛异常的接口，用于验证 @ExceptionHandler(Exception.class) 兜底
     */
    @PostMapping("/boom")
    public Map<String, Object> boom() {
        throw new IllegalStateException("故意触发的异常");
    }
}
