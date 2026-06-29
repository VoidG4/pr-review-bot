package com.voidg4.prreviewbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.entity.ReviewSession;
import com.voidg4.prreviewbot.repository.ReviewSessionRepository;
import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service responsible for orchestrating code review requests.
 *
 * <p>For single-file reviews, delegates directly to {@link OllamaClient}.
 * For multi-file reviews, uses an Adaptive Strategy (Whole vs Chunked) based on token size.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final OllamaClient ollamaClient;
    private final ChunkedReviewService chunkedReviewService;
    private final WholeReviewService wholeReviewService; // <--- ADDED THE NEW SERVICE
    private final ReviewParserService reviewParserService;
    private final PromptBuilderService promptBuilderService;
    private final ReviewSessionRepository reviewSessionRepository;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;

    /**
     * Performs a single-file code review and persists the session. (Manual API)
     */
    public ReviewResponse review(ReviewRequest request) {
        long startTime = System.currentTimeMillis();
        String prompt = promptBuilderService.buildFileReviewPrompt(request.code(), request.language());
        var result = ollamaClient.review(prompt);
        StructuredReviewResult structured = reviewParserService.parse(result.response());

        persist(request.code(), request.language(), result.model(), structured, null, null);

        auditService.log("MANUAL_REVIEW", null, null, result.model(),
                System.currentTimeMillis() - startTime, "SUCCESS");

        return new ReviewResponse(result.model(), structured);
    }

    /**
     * Performs an adaptive multi-file review (Whole or Chunked) and persists the session.
     */
    public ReviewResponse reviewFiles(Map<String, String> files, String language, String repo, Integer prNumber) {
        // 1. Calculate characters and estimate Tokens
        int totalChars = files.values().stream().mapToInt(String::length).sum();
        int estimatedTokens = totalChars / 4;

        String modelUsed = ollamaClient.getSelectedModel();

        // 3. Set the Threshold
        int threshold = modelUsed.contains("14b") ? 20000 : 4000;
        log.info("PR Size: ~{} tokens. Threshold: {}. Model: {}", estimatedTokens, threshold, modelUsed);

        StructuredReviewResult structured;

        // 4. Adaptive Strategy (Routing)
        if (estimatedTokens <= threshold) {
            log.info("▶ Strategy: WHOLE REVIEW (Small/Medium PR - Fits in Context Window)");
            structured = wholeReviewService.review(files, language);
        } else {
            log.info("▶ Strategy: CHUNKED REVIEW (Large PR - OOM Error Protection)");
            structured = chunkedReviewService.review(files, language);
        }

        // 5. Persist session
        persist(null, language, modelUsed, structured, repo, prNumber);

        return new ReviewResponse(modelUsed, structured);
    }

    private void persist(String code, String language, String model,
                         StructuredReviewResult result, String repo, Integer prNumber) {
        try {
            String resultJson = objectMapper.writeValueAsString(result);
            ReviewSession session = ReviewSession.builder()
                    .code(code)
                    .language(language)
                    .model(model)
                    .result(resultJson)
                    .repo(repo)
                    .prNumber(prNumber)
                    .build();
            reviewSessionRepository.save(session);
            log.info("Review session saved — repo: {}, PR: {}", repo, prNumber);
        } catch (Exception e) {
            log.error("Failed to persist review session: {}", e.getMessage());
        }
    }
}