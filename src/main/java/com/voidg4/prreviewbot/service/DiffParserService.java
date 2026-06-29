package com.voidg4.prreviewbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service responsible for parsing raw GitHub PR diffs.
 * * <p>It reads the Git hunk headers (@@ -x,y +start,count @@) to calculate
 * the exact real line numbers of the modified files. It ignores deleted lines
 * and formats the output as "LineNumber | Code" for the LLM.
 */
@Slf4j
@Service
public class DiffParserService {

    // Pattern to extract the starting line number of the new/modified code block
    private static final Pattern HUNK_HEADER_PATTERN = Pattern.compile("@@ -\\d+(?:,\\d+)? \\+(\\d+)(?:,\\d+)? @@");

    public Map<String, String> parse(String rawDiff) {
        Map<String, String> files = new LinkedHashMap<>();
        if (rawDiff == null || rawDiff.isBlank()) return files;

        String[] lines = rawDiff.split("\n");
        String currentFile = null;
        StringBuilder currentContent = new StringBuilder();
        int targetLineNumber = 0;

        for (String line : lines) {
            if (line.startsWith("diff --git")) {
                if (currentFile != null) {
                    files.put(currentFile, currentContent.toString());
                }
                String[] parts = line.split(" ");
                currentFile = parts[parts.length - 1].replaceFirst("^b/", "");
                currentContent = new StringBuilder();
                targetLineNumber = 0;
            } else if (line.startsWith("@@")) {
                Matcher matcher = HUNK_HEADER_PATTERN.matcher(line);
                if (matcher.find()) {
                    targetLineNumber = Integer.parseInt(matcher.group(1));
                }
            } else if (currentFile != null) {
                // Keep added (+) and unchanged ( ) lines, ignore deleted (-) lines
                if (line.startsWith("+") || line.startsWith(" ")) {
                    String cleanLine = line.length() > 1 ? line.substring(1) : "";
                    currentContent.append(targetLineNumber).append(" | ").append(cleanLine).append("\n");
                    targetLineNumber++;
                } else if (!line.startsWith("-") && !line.equals("\\ No newline at end of file")) {
                    // Fallback for context lines that might not have a prefix space in some diff formats
                    currentContent.append(targetLineNumber).append(" | ").append(line).append("\n");
                    targetLineNumber++;
                }
            }
        }

        if (currentFile != null && !currentContent.isEmpty()) {
            files.put(currentFile, currentContent.toString());
        }

        log.info("Parsed diff: {} files found", files.size());
        return files;
    }
}