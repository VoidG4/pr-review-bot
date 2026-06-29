package com.voidg4.prreviewbot.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PromptBuilderService {

    private static final String SYSTEM_PROMPT =
            "You are an expert code reviewer. " +
                    "Review the following code. The code is provided with line numbers in the format 'LineNumber | Code'. " +
                    "CRITICAL INSTRUCTION: When reporting an issue, look at the number at the beginning of the line where the issue occurs, and use EXACTLY that number in the \"line\" field of the JSON. " +
                    "Return ONLY a valid JSON object with this exact structure, no explanation, no markdown: " +
                    "{\"issues\": [{\"line\": <exact_line_number_from_text>, \"severity\": \"CRITICAL|WARNING|INFO\", " +
                    "\"description\": \"<what is wrong>\", \"suggestion\": \"<how to fix it>\"}]}. " +
                    "If no issues are found, return {\"issues\": []}.";

    private static final String WHOLE_REVIEW_SYSTEM_PROMPT =
            "You are an expert code reviewer. " +
                    "Review the following code from MULTIPLE files. Each file is preceded by '--- File: <filename> ---' and the code has line numbers. " +
                    "Identify security vulnerabilities, bugs, and architectural issues, especially cross-file mismatched method calls. " +
                    "CRITICAL INSTRUCTION: Return ONLY a valid JSON object. Do not include markdown formatting. " +
                    "Structure: {\"issues\": [{\"file\": \"<exact_filename>\", \"line\": <exact_line_number>, \"severity\": \"CRITICAL|WARNING|INFO\", \"description\": \"...\", \"suggestion\": \"...\"}]}. " +
                    "If no issues are found, return {\"issues\": []}.";

    private static final String SUMMARY_SYSTEM_PROMPT =
            "You are an expert code reviewer. " +
                    "You will receive summaries of individual file reviews from a Pull Request. " +
                    "Identify ONLY cross-file issues (e.g., inconsistent patterns across files, architectural problems, API contract mismatches). " +
                    "CRITICAL INSTRUCTION: DO NOT repeat any of the issues already listed in the individual file summaries. ONLY report NEW issues that arise from the interaction between files. " +
                    "If there are no cross-file issues, you MUST return {\"issues\": []}. " +
                    "Return ONLY a valid JSON object with this exact structure, no explanation, no markdown: " +
                    "{\"issues\": [{\"line\": 0, \"severity\": \"CRITICAL|WARNING|INFO\", " +
                    "\"description\": \"<what is wrong>\", \"suggestion\": \"<how to fix it>\"}]}.";

    public String buildFileReviewPrompt(String code, String language) {
        String lang = language != null ? language : "unknown";
        return SYSTEM_PROMPT + "\n\nLanguage: " + lang + "\n\n" + code;
    }

    public String buildWholeReviewPrompt(Map<String, String> files, String language) {
        StringBuilder sb = new StringBuilder();
        String lang = language != null ? language : "unknown";
        sb.append(WHOLE_REVIEW_SYSTEM_PROMPT).append("\n\nLanguage: ").append(lang).append("\n\n");

        for (Map.Entry<String, String> entry : files.entrySet()) {
            sb.append("--- File: ").append(entry.getKey()).append(" ---\n");
            sb.append(entry.getValue()).append("\n\n");
        }
        return sb.toString();
    }

    public String buildCrossFilePrompt(String summaries) {
        return SUMMARY_SYSTEM_PROMPT + "\n\nFile summaries:\n" + summaries;
    }
}