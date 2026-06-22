package com.voidg4.prreviewbot.rest.dto;

/**
 * Request object for Ollama API.
 * @param model
 * @param system
 * @param prompt
 * @param stream
 */
public record OllamaRequest(
        String model,
        String system,
        String prompt,
        boolean stream
) {}