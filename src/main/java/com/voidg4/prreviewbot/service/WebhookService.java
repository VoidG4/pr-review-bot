package com.voidg4.prreviewbot.service;

import com.voidg4.prreviewbot.config.RateLimiterConfig;
import com.voidg4.prreviewbot.controller.dto.GitHubWebhookPayload;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.rest.GitHubClient;
import com.voidg4.prreviewbot.service.dto.ReviewIssue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service responsible for processing GitHub webhook events.
 *
 * <p>On PR open or synchronize events, fetches the diff,
 * performs a chunked review, and posts inline comments
 * and a summary comment back to the Pull Request.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final GitHubClient gitHubClient;
    private final DiffParserService diffParserService;
    private final ReviewService reviewService;
    private final AuditService auditService;
    private final RateLimiterConfig rateLimiterConfig;

    /**
     * Processes a GitHub Pull Request webhook event asynchronously.
     *
     * <p>Returns immediately to GitHub (200 OK) and performs
     * the review in the background.
     *
     * @param payload the parsed GitHub webhook payload
     */
    @Async
    public void process(GitHubWebhookPayload payload) {
        String action = payload.action();

        if (!"opened".equals(action) && !"synchronize".equals(action)) {
            log.info("Ignoring webhook action: {}", action);
            return;
        }

        String fullName = payload.repository().fullName();
        String[] parts = fullName.split("/");
        String owner = parts[0];
        String repo = parts[1];
        int prNumber = payload.pullRequest().number();
        String commitSha = payload.pullRequest().head().sha();
        long startTime = System.currentTimeMillis();
        String modelUsed = "unknown";

        // rate limiting per repo
        if (!rateLimiterConfig.resolveBucket(fullName).tryConsume(1)) {
            log.warn("Rate limit exceeded for repo: {}", fullName);
            auditService.log("PR_REVIEW", fullName, prNumber, "none", 0, "RATE_LIMITED");
            return;
        }

        log.info("Processing PR#{} for {}", prNumber, fullName);

        try {
            // fetch and parse diff
            String rawDiff = gitHubClient.getPullRequestDiff(owner, repo, prNumber);
            Map<String, String> files = diffParserService.parse(rawDiff);

            if (files.isEmpty()) {
                log.warn("No files found in diff for PR#{}", prNumber);
                auditService.log("PR_REVIEW", fullName, prNumber, modelUsed,
                        System.currentTimeMillis() - startTime, "SKIPPED");
                return;
            }

            // perform chunked review
            ReviewResponse response = reviewService.reviewFiles(files, "auto-detect", fullName, prNumber);
            List<ReviewIssue> issues = response.result().issues();
            modelUsed = response.model();

            // post inline comments for each issue
            for (Map.Entry<String, String> file : files.entrySet()) {
                String path = file.getKey();
                issues.stream()
                        .filter(issue -> path.equals(issue.file()))
                        .filter(issue -> issue.line() > 0)
                        .forEach(issue -> {
                            String body = formatInlineComment(issue);
                            try {
                                gitHubClient.postInlineComment(owner, repo, prNumber, commitSha, path, issue.line(), body);
                            } catch (Exception e) {
                                log.warn("Failed to post inline comment on {}: {}", path, e.getMessage());
                            }
                        });
            }

            // post summary comment
            String summary = buildSummary(issues, response.model());
            gitHubClient.postSummaryComment(owner, repo, prNumber, summary);

            log.info("Review completed for PR#{} — {} issues found", prNumber, issues.size());
            auditService.log("PR_REVIEW", fullName, prNumber, modelUsed,
                    System.currentTimeMillis() - startTime, "SUCCESS");

        } catch (Exception e) {
            log.error("Failed to process PR#{}: {}", prNumber, e.getMessage());
            auditService.log("PR_REVIEW", fullName, prNumber, modelUsed,
                    System.currentTimeMillis() - startTime, "FAILURE");
        }
    }

    private String formatInlineComment(ReviewIssue issue) {
        String emoji = switch (issue.severity()) {
            case "CRITICAL" -> "🔴";
            case "WARNING"  -> "🟡";
            case "INFO"     -> "🔵";
            default         -> "⚪";
        };

        return String.format("""
            %s **%s**
            
            %s
            
            ---
            💡 **Suggestion:** %s
            """,
                emoji, issue.severity(),
                issue.description(),
                issue.suggestion());
    }

    private String buildSummary(List<ReviewIssue> issues, String model) {
        long critical = issues.stream().filter(i -> "CRITICAL".equals(i.severity())).count();
        long warning  = issues.stream().filter(i -> "WARNING".equals(i.severity())).count();
        long info     = issues.stream().filter(i -> "INFO".equals(i.severity())).count();

        StringBuilder sb = new StringBuilder();
        sb.append("## 🤖 PR Review Bot Report\n\n");
        sb.append(String.format("Reviewed by `%s` — **%d issue(s)** found.\n\n", model, issues.size()));

        sb.append("### Summary\n\n");
        sb.append("| Severity | Count |\n");
        sb.append("|----------|-------|\n");
        sb.append(String.format("| 🔴 CRITICAL | %d |\n", critical));
        sb.append(String.format("| 🟡 WARNING  | %d |\n", warning));
        sb.append(String.format("| 🔵 INFO     | %d |\n\n", info));

        if (!issues.isEmpty()) {
            sb.append("### Issues\n\n");
            for (ReviewIssue issue : issues) {
                String emoji = switch (issue.severity()) {
                    case "CRITICAL" -> "🔴";
                    case "WARNING"  -> "🟡";
                    case "INFO"     -> "🔵";
                    default         -> "⚪";
                };
                sb.append(String.format("- %s **[%s]** (line %d): %s\n",
                        emoji, issue.severity(), issue.line(), issue.description()));
            }
            sb.append("\n");
        }

        sb.append("---\n");
        sb.append("> ⚡ Powered by a local Ollama instance. No code left the server.\n");

        return sb.toString();
    }
}