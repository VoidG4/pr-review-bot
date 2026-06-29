package com.voidg4.prreviewbot.service;

import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service responsible for performing a comprehensive review of multiple files in a single API call.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WholeReviewService {

    private final OllamaClient ollamaClient;
    private final PromptBuilderService promptBuilderService;
    private final ReviewParserService reviewParserService;

    public StructuredReviewResult review(Map<String, String> files, String language) {
        log.info("Begins WHOLE review for {} files (1 API Call)...", files.size());

        String prompt = promptBuilderService.buildWholeReviewPrompt(files, language);
        String raw = ollamaClient.review(prompt).response();

        StructuredReviewResult result = reviewParserService.parse(raw);
        log.info("The WHOLE review is done. Found {} issues.", result.issues().size());

        return result;
    }
}