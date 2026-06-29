package com.voidg4.prreviewbot.service.dto;

import lombok.Builder;

/**
 * Represents a single issue found during a code review.
 */
@Builder
public record ReviewIssue(
        String file,
        int line,
        String severity,
        String description,
        String suggestion) {}