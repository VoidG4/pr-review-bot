package com.voidg4.prreviewbot.service.dto;

import lombok.Builder;
import java.util.List;

/**
 * Structured result of a code review containing all issues found.
 */
@Builder
public record StructuredReviewResult(
        List<ReviewIssue> issues
) {}