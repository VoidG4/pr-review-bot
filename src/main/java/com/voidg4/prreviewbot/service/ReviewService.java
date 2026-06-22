package com.voidg4.prreviewbot.service;

import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.rest.dto.OllamaReviewResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service class for handling code review requests.
 * It uses the OllamaClient to send code for review and returns the result.
 * The service builds a prompt based on the provided code and language, sends it to the OllamaClient,
 * and constructs a ReviewResponse with the model used and the review result.
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final OllamaClient ollamaClient;

    /**
     * Reviews the provided code using the OllamaClient.
     * @param request the review request containing the source code and optional language
     * @return a {@link ReviewResponse} containing the model used and the structured review result
     */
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