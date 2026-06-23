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
 *
 * <p>Instead of sending all files at once (which overwhelms the LLM context window),
 * each file is reviewed independently. The individual summaries are then
 * combined and sent for a cross-file analysis to detect architectural
 * and consistency issues across the entire Pull Request.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChunkedReviewService {

    private final OllamaClient ollamaClient;
    private final PromptBuilderService promptBuilderService;
    private final ReviewParserService reviewParserService;

    /**
     * Reviews multiple files using chunked summarization.
     *
     * <p>Each file is reviewed independently first, then all summaries
     * are combined for a cross-file analysis.
     *
     * @param files a map of filename to file content
     * @param language the programming language
     * @return a combined {@link StructuredReviewResult} with all issues
     */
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

            allIssues.addAll(fileResult.issues());

            // build summary for cross-file analysis
            summaries.append("File: ").append(filename).append("\n");
            summaries.append("Issues found: ").append(fileResult.issues().size()).append("\n");
            fileResult.issues().forEach(issue ->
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
            allIssues.addAll(crossFileResult.issues());
        }

        return new StructuredReviewResult(allIssues);
    }
}