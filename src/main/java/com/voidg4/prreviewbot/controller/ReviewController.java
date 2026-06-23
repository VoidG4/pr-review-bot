package com.voidg4.prreviewbot.controller;

import com.voidg4.prreviewbot.controller.swagger.ReviewControllerSwaggerDoc;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.entity.ReviewSession;
import com.voidg4.prreviewbot.repository.ReviewSessionRepository;
import com.voidg4.prreviewbot.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller responsible for handling code review requests.
 *
 * <p>Exposes endpoints that accept raw source code and delegate
 * the review logic to {@link ReviewService}, which internally
 * communicates with a locally running Ollama LLM instance.
 *
 * <p>No code ever leaves the server — all processing is performed
 * on-premise, making this suitable for enterprise environments
 * with strict data privacy requirements.
 *
 * @author VoidG4
 */
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
@Tag(name = "Review", description = "Code review endpoints")
public class ReviewController implements ReviewControllerSwaggerDoc {

    private final ReviewService reviewService;
    private final ReviewSessionRepository  reviewSessionRepository;

    @PostMapping
    @Operation(summary = "Submit code for review")
    @Override
    public ResponseEntity<ReviewResponse> review(@RequestBody ReviewRequest request) {
        return ResponseEntity.ok(reviewService.review(request));
    }


    @GetMapping("/history")
    public ResponseEntity<List<ReviewSession>> history() {
        return ResponseEntity.ok(reviewSessionRepository.findAllByOrderByCreatedAtDesc());
    }
}