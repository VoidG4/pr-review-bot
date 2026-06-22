package com.voidg4.prreviewbot.controller.dto;

/**
 * Request object for code review.
 * @param code
 * @param language
 */
public record ReviewRequest(
        String code,
        String language
) {}
