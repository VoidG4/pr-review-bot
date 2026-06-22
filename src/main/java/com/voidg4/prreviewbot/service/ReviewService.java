package com.voidg4.prreviewbot.service;

import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.rest.dto.OllamaReviewResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final OllamaClient ollamaClient;

    public ReviewResponse review(ReviewRequest request) {
        String prompt = buildPrompt(request.code(), request.language());
        OllamaReviewResult result = ollamaClient.review(prompt);
        return new ReviewResponse(result.model(), result.response());
    }

    private String buildPrompt(String code, String language) {
        String lang = language != null ? language : "unknown";
        return "Language: " + lang + "\n\n" + code;
    }
}