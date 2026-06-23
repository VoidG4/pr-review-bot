package com.voidg4.prreviewbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service responsible for parsing raw LLM output into
 * a structured {@link StructuredReviewResult}.
 *
 * <p>Handles edge cases where the LLM returns malformed JSON
 * or wraps the response in markdown fences.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewParserService {

    private final ObjectMapper objectMapper;

    /**
     * Parses a raw LLM response string into a {@link StructuredReviewResult}.
     *
     * <p>Strips markdown fences if present and attempts JSON parsing.
     * Returns an empty result if parsing fails.
     *
     * @param raw the raw LLM response
     * @return the parsed structured result
     */
    public StructuredReviewResult parse(String raw) {
        try {
            String cleaned = raw
                    .replaceAll("```json\\s*", "")
                    .replaceAll("```\\s*", "")
                    .trim();
            return objectMapper.readValue(cleaned, StructuredReviewResult.class);
        } catch (Exception e) {
            log.warn("Failed to parse LLM response as structured JSON: {}", e.getMessage());
            return new StructuredReviewResult(java.util.List.of());
        }
    }
}