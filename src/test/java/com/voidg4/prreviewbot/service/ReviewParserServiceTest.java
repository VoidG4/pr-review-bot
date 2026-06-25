package com.voidg4.prreviewbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voidg4.prreviewbot.service.dto.StructuredReviewResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewParserServiceTest {

    private ReviewParserService reviewParserService;

    @BeforeEach
    void setUp() {
        reviewParserService = new ReviewParserService(new ObjectMapper());
    }

    @Test
    void shouldParseValidJson() {
        String raw = """
                {
                  "issues": [
                    {
                      "line": 1,
                      "severity": "CRITICAL",
                      "description": "Division by zero",
                      "suggestion": "Add null check"
                    }
                  ]
                }
                """;

        StructuredReviewResult result = reviewParserService.parse(raw);

        assertThat(result.issues()).hasSize(1);
        assertThat(result.issues().get(0).severity()).isEqualTo("CRITICAL");
        assertThat(result.issues().get(0).line()).isEqualTo(1);
    }

    @Test
    void shouldStripMarkdownFences() {
        String raw = """
```json
                {
                  "issues": []
                }
```
                """;

        StructuredReviewResult result = reviewParserService.parse(raw);

        assertThat(result.issues()).isEmpty();
    }

    @Test
    void shouldReturnEmptyResultOnInvalidJson() {
        String raw = "this is not json at all";

        StructuredReviewResult result = reviewParserService.parse(raw);

        assertThat(result.issues()).isEmpty();
    }

    @Test
    void shouldReturnEmptyResultOnNullInput() {
        StructuredReviewResult result = reviewParserService.parse(null);

        assertThat(result.issues()).isEmpty();
    }
}