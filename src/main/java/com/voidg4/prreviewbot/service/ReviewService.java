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
 * For multi-file reviews, uses {@link ChunkedReviewService} which performs
 * per-file analysis followed by cross-file analysis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final OllamaClient ollamaClient;
    private final ChunkedReviewService chunkedReviewService;
    private final ReviewParserService reviewParserService;
    private final PromptBuilderService promptBuilderService;
    private final ReviewSessionRepository reviewSessionRepository;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;

    /**
     * Performs a single-file code review and persists the session.
     *
     * @param request the review request containing code and optional language
     * @return the structured review response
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
     * Performs a multi-file chunked review and persists the session.
     *
     * @param files    map of filename to file content
     * @param language the programming language
     * @param repo     the GitHub repository name
     * @param prNumber the Pull Request number
     * @return the structured review response
     */
    public ReviewResponse reviewFiles(Map<String, String> files, String language, String repo, Integer prNumber) {
        StructuredReviewResult structured = chunkedReviewService.review(files, language);
        String modelUsed = ollamaClient.review("").model(); // get current model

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