package com.voidg4.prreviewbot.service;


import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.entity.ReviewSession;
import com.voidg4.prreviewbot.repository.ReviewSessionRepository;
import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.rest.dto.OllamaReviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service responsible for orchestrating code review requests.
 *
 * <p>Delegates to {@link OllamaClient} for LLM communication
 * and persists every review session to the database.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final OllamaClient ollamaClient;
    private final ReviewSessionRepository reviewSessionRepository;

    /**
     * Performs a code review and persists the session.
     *
     * @param request the review request containing code and optional language
     * @return the structured review response
     */
    public ReviewResponse review(ReviewRequest request) {
        String prompt = buildPrompt(request.code(), request.language());
        OllamaReviewResult result = ollamaClient.review(prompt);

        ReviewSession session = ReviewSession.builder()
                .code(request.code())
                .language(request.language())
                .model(result.model())
                .result(result.response())
                .build();

        reviewSessionRepository.save(session);
        log.info("Review session saved with id: {}", session.getId());

        return new ReviewResponse(result.model(), result.response());
    }

    private String buildPrompt(String code, String language) {
        String lang = language != null ? language : "unknown";
        return "Language: " + lang + "\n\n" + code;
    }
}