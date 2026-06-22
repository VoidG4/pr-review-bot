package com.voidg4.prreviewbot.rest.dto;

public record OllamaRequest(
        String model,
        String system,
        String prompt,
        boolean stream
) {}