package com.voidg4.prreviewbot.controller.dto;

/**
 * Response object for code review.
 * @param model
 * @param result
 */
public record ReviewResponse(
        String model,
        String result
) {}