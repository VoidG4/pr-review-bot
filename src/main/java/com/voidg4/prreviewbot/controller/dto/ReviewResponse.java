package com.voidg4.prreviewbot.controller.dto;

import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;

/**
 * Response DTO for a completed code review.
 */
public record ReviewResponse(
        String model,
        StructuredReviewResult result
) {}