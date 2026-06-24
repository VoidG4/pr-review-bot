package com.voidg4.prreviewbot.controller.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO representing the GitHub webhook payload for Pull Request events.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubWebhookPayload(
        String action,

        @JsonProperty("pull_request")
        PullRequest pullRequest,

        Repository repository
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PullRequest(
            int number,
            String title,
            Head head
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Head(
            String sha
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Repository(
            @JsonProperty("full_name")
            String fullName
    ) {}
}