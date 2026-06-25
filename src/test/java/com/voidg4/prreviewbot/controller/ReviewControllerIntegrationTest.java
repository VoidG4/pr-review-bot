package com.voidg4.prreviewbot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.rest.dto.OllamaReviewResult;
import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ReviewControllerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OllamaClient ollamaClient;

    @Test
    void shouldReturnStructuredReviewResult() throws Exception {
        StructuredReviewResult mockResult = new StructuredReviewResult(List.of());
        when(ollamaClient.review(anyString()))
                .thenReturn(new OllamaReviewResult("qwen2.5-coder:3b", "{\"issues\": []}"));

        ReviewRequest request = new ReviewRequest("public int divide(int a, int b) { return a / b; }", "java");

        mockMvc.perform(post("/api/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("qwen2.5-coder:3b"))
                .andExpect(jsonPath("$.result.issues").isArray());
    }

    @Test
    void shouldReturnReviewHistory() throws Exception {
        mockMvc.perform(get("/api/review/history"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}