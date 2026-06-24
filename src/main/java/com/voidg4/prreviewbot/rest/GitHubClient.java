package com.voidg4.prreviewbot.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * REST client for interacting with the GitHub API.
 *
 * <p>Handles reading PR diffs and writing inline review comments.
 * All requests are authenticated via a fine-grained personal access token.
 */
@Slf4j
@Component
public class GitHubClient {

    private final RestClient restClient;

    public GitHubClient(@Value("${github.token}") String token) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Authorization", "Bearer " + token)
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }

    /**
     * Fetches the diff of a Pull Request.
     *
     * @param owner    the repository owner
     * @param repo     the repository name
     * @param prNumber the Pull Request number
     * @return the raw diff string
     */
    public String getPullRequestDiff(String owner, String repo, int prNumber) {
        log.info("Fetching diff for {}/{} PR#{}", owner, repo, prNumber);
        return restClient.get()
                .uri("/repos/{owner}/{repo}/pulls/{prNumber}", owner, repo, prNumber)
                .header("Accept", "application/vnd.github.diff")
                .retrieve()
                .body(String.class);
    }

    /**
     * Posts an inline review comment on a specific line of a Pull Request.
     *
     * @param owner      the repository owner
     * @param repo       the repository name
     * @param prNumber   the Pull Request number
     * @param commitSha  the SHA of the latest commit in the PR
     * @param path       the file path
     * @param line       the line number
     * @param body       the comment body
     */
    public void postInlineComment(String owner, String repo, int prNumber,
                                  String commitSha, String path, int line, String body) {
        Map<String, Object> payload = Map.of(
                "body", body,
                "commit_id", commitSha,
                "path", path,
                "line", line,
                "side", "RIGHT"
        );

        restClient.post()
                .uri("/repos/{owner}/{repo}/pulls/{prNumber}/comments", owner, repo, prNumber)
                .body(payload)
                .retrieve()
                .toBodilessEntity();

        log.info("Posted inline comment on {}/{} PR#{} line {}", owner, repo, prNumber, line);
    }

    /**
     * Posts a general summary comment on a Pull Request.
     *
     * @param owner    the repository owner
     * @param repo     the repository name
     * @param prNumber the Pull Request number
     * @param body     the comment body
     */
    public void postSummaryComment(String owner, String repo, int prNumber, String body) {
        Map<String, Object> payload = Map.of("body", body);

        restClient.post()
                .uri("/repos/{owner}/{repo}/issues/{prNumber}/comments", owner, repo, prNumber)
                .body(payload)
                .retrieve()
                .toBodilessEntity();

        log.info("Posted summary comment on {}/{} PR#{}", owner, repo, prNumber);
    }

    /**
     * Fetches the SHA of the latest commit in a Pull Request.
     *
     * @param owner    the repository owner
     * @param repo     the repository name
     * @param prNumber the Pull Request number
     * @return the commit SHA
     */
    @SuppressWarnings("unchecked")
    public String getLatestCommitSha(String owner, String repo, int prNumber) {
        Map<String, Object> pr = restClient.get()
                .uri("/repos/{owner}/{repo}/pulls/{prNumber}", owner, repo, prNumber)
                .retrieve()
                .body(Map.class);

        Map<String, Object> head = (Map<String, Object>) pr.get("head");
        return (String) head.get("sha");
    }
}