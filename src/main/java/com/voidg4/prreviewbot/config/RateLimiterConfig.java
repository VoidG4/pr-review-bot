package com.voidg4.prreviewbot.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration for rate limiting using Bucket4j.
 *
 * <p>Each repo gets its own bucket allowing 10 reviews per hour.
 * This prevents abuse and protects the local Ollama instance
 * from being overwhelmed.
 */
@Configuration
public class RateLimiterConfig {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    /**
     * Returns the rate limit bucket for a given repo.
     * Creates a new bucket if one doesn't exist yet.
     *
     * @param repo the GitHub repository name
     * @return the Bucket4j bucket for this repo
     */
    public Bucket resolveBucket(String repo) {
        return buckets.computeIfAbsent(repo, this::createNewBucket);
    }

    private Bucket createNewBucket(String repo) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(10)
                .refillGreedy(10, Duration.ofHours(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}