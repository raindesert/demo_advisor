package com.example.demo.advice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证 GlobalExceptionHandler 的三种关键行为：
 * 1. 正常请求
 * 2. 日期格式错误 → HttpMessageNotReadableException
 * 3. 未捕获异常 → Exception 兜底
 */
@SpringBootTest
class GlobalExceptionHandlerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    private MockMvc mockMvc() {
        if (mockMvc == null) {
            mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        }
        return mockMvc;
    }

    @Test
    void shouldReturn200WhenRequestIsValid() throws Exception {
        String body = """
                {"name": "alice", "date": "2026-06-01"}
                """;

        mockMvc().perform(post("/api/demo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void shouldReturn400WhenDateFormatIsWrong() throws Exception {
        // 故意用错误的日期格式，期望被 GlobalExceptionHandler 捕获
        String body = """
                {"name": "alice", "date": "2026/06/01"}
                """;

        mockMvc().perform(post("/api/demo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("yyyy-MM-dd")))
                .andExpect(jsonPath("$.path").value("/api/demo"));
    }

    @Test
    void shouldReturn500WhenUnexpectedExceptionThrown() throws Exception {
        mockMvc().perform(post("/api/demo/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("IllegalStateException")));
    }
}
