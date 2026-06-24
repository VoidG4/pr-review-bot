package com.voidg4.prreviewbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Service responsible for parsing raw GitHub PR diffs.
 *
 * <p>Splits a unified diff into per-file chunks, making it
 * suitable for chunked review via {@link ChunkedReviewService}.
 */
@Slf4j
@Service
public class DiffParserService {

    /**
     * Parses a raw unified diff string into a map of filename to file diff content.
     *
     * @param rawDiff the raw diff string from the GitHub API
     * @return a map where the key is the filename and the value is the file's diff content
     */
    public Map<String, String> parse(String rawDiff) {
        Map<String, String> files = new LinkedHashMap<>();

        if (rawDiff == null || rawDiff.isBlank()) {
            return files;
        }

        String[] lines = rawDiff.split("\n");
        String currentFile = null;
        StringBuilder currentContent = new StringBuilder();

        for (String line : lines) {
            if (line.startsWith("diff --git")) {
                // save previous file
                if (currentFile != null) {
                    files.put(currentFile, currentContent.toString());
                }
                // extract filename from "diff --git a/path/to/file.java b/path/to/file.java"
                String[] parts = line.split(" ");
                currentFile = parts[parts.length - 1].replaceFirst("^b/", "");
                currentContent = new StringBuilder();
            } else if (currentFile != null) {
                currentContent.append(line).append("\n");
            }
        }

        // save last file
        if (currentFile != null && !currentContent.isEmpty()) {
            files.put(currentFile, currentContent.toString());
        }

        log.info("Parsed diff: {} files found", files.size());
        return files;
    }
}