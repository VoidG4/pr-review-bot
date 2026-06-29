package com.voidg4.prreviewbot.service;

import com.voidg4.prreviewbot.rest.OllamaClient;
import com.voidg4.prreviewbot.service.dto.ReviewIssue;
import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for performing chunked code reviews.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChunkedReviewService {

    private final OllamaClient ollamaClient;
    private final PromptBuilderService promptBuilderService;
    private final ReviewParserService reviewParserService;

    public StructuredReviewResult review(Map<String, String> files, String language) {
        List<ReviewIssue> allIssues = new ArrayList<>();
        StringBuilder summaries = new StringBuilder();

        // Step 1: review each file independently
        for (Map.Entry<String, String> entry : files.entrySet()) {
            String filename = entry.getKey();
            String code = entry.getValue();

            log.info("Reviewing file: {}", filename);

            String prompt = promptBuilderService.buildFileReviewPrompt(code, language);
            String raw = ollamaClient.review(prompt).response();
            StructuredReviewResult fileResult = reviewParserService.parse(raw);

            List<ReviewIssue> mappedIssues = fileResult.issues().stream()
                    .map(i -> new ReviewIssue(filename, i.line(), i.severity(), i.description(), i.suggestion()))
                    .toList();

            allIssues.addAll(mappedIssues);

            // build summary for cross-file analysis usando τα mappedIssues
            summaries.append("File: ").append(filename).append("\n");
            summaries.append("Issues found: ").append(mappedIssues.size()).append("\n");
            mappedIssues.forEach(issue ->
                    summaries.append("  - [").append(issue.severity()).append("] ")
                            .append(issue.description()).append("\n")
            );
            summaries.append("\n");
        }

        // Step 2: cross-file analysis
        if (files.size() > 1) {
            log.info("Running cross-file analysis for {} files", files.size());
            String crossFilePrompt = promptBuilderService.buildCrossFilePrompt(summaries.toString());
            String crossFileRaw = ollamaClient.review(crossFilePrompt).response();
            StructuredReviewResult crossFileResult = reviewParserService.parse(crossFileRaw);

            List<ReviewIssue> mappedCrossIssues = crossFileResult.issues().stream()
                    .map(i -> new ReviewIssue("Cross-File", i.line(), i.severity(), i.description(), i.suggestion()))
                    .filter(crossIssue -> allIssues.stream()
                            .noneMatch(existing -> existing.description().equals(crossIssue.description())))
                    .toList();

            allIssues.addAll(mappedCrossIssues);
        }

        return new StructuredReviewResult(allIssues);
    }
}