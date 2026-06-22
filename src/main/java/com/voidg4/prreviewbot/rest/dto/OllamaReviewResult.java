package com.voidg4.prreviewbot.rest.dto;

/**
 * Response object for Ollama API.
 * @param model
 * @param response
 */
public record OllamaReviewResult(String model, String response) {}