package com.voidg4.prreviewbot.service;

import org.springframework.stereotype.Service;

/**
 * Service responsible for building prompts for the Ollama LLM.
 *
 * <p>Centralizes all prompt templates in one place,
 * making them easy to tune without touching business logic.
 */
@Service
public class PromptBuilderService {

    private static final String SYSTEM_PROMPT =
            "You are an expert code reviewer. " +
                    "Review the following code and return ONLY a valid JSON object with this exact structure, no explanation, no markdown: " +
                    "{\"issues\": [{\"line\": <line_number>, \"severity\": \"CRITICAL|WARNING|INFO\", " +
                    "\"description\": \"<what is wrong>\", \"suggestion\": \"<how to fix it>\"}]}. " +
                    "If no issues are found, return {\"issues\": []}.";

    private static final String SUMMARY_SYSTEM_PROMPT =
            "You are an expert code reviewer. " +
                    "You will receive summaries of individual file reviews from a Pull Request. " +
                    "Identify cross-file issues such as inconsistent patterns, architectural problems, or security concerns. " +
                    "Return ONLY a valid JSON object with this exact structure, no explanation, no markdown: " +
                    "{\"issues\": [{\"line\": 0, \"severity\": \"CRITICAL|WARNING|INFO\", " +
                    "\"description\": \"<what is wrong>\", \"suggestion\": \"<how to fix it>\"}]}.";

    /**
     * Builds a prompt for reviewing a single file.
     *
     * @param code     the source code to review
     * @param language the programming language
     * @return the full prompt string
     */
    public String buildFileReviewPrompt(String code, String language) {
        String lang = language != null ? language : "unknown";
        return SYSTEM_PROMPT + "\n\nLanguage: " + lang + "\n\n" + code;
    }

    /**
     * Builds a prompt for cross-file analysis based on individual file summaries.
     *
     * @param summaries combined summaries of all file reviews
     * @return the full prompt string
     */
    public String buildCrossFilePrompt(String summaries) {
        return SUMMARY_SYSTEM_PROMPT + "\n\nFile summaries:\n" + summaries;
    }
}
