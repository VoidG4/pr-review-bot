package com.voidg4.prreviewbot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DiffParserServiceTest {

    private DiffParserService diffParserService;

    @BeforeEach
    void setUp() {
        diffParserService = new DiffParserService();
    }

    @Test
    void shouldParseSingleFileDiff() {
        String diff = """
                diff --git a/src/Main.java b/src/Main.java
                index 1234567..abcdefg 100644
                --- a/src/Main.java
                +++ b/src/Main.java
                @@ -1,3 +1,4 @@
                 public class Main {
                +    public static void main(String[] args) {}
                 }
                """;

        Map<String, String> files = diffParserService.parse(diff);

        assertThat(files).hasSize(1);
        assertThat(files).containsKey("src/Main.java");
    }

    @Test
    void shouldParseMultipleFileDiff() {
        String diff = """
                diff --git a/src/Main.java b/src/Main.java
                index 1234567..abcdefg 100644
                --- a/src/Main.java
                +++ b/src/Main.java
                @@ -1,3 +1,4 @@
                 public class Main {}
                diff --git a/src/Utils.java b/src/Utils.java
                index 1234567..abcdefg 100644
                --- a/src/Utils.java
                +++ b/src/Utils.java
                @@ -1,3 +1,4 @@
                 public class Utils {}
                """;

        Map<String, String> files = diffParserService.parse(diff);

        assertThat(files).hasSize(2);
        assertThat(files).containsKeys("src/Main.java", "src/Utils.java");
    }

    @Test
    void shouldReturnEmptyMapOnNullDiff() {
        Map<String, String> files = diffParserService.parse(null);

        assertThat(files).isEmpty();
    }

    @Test
    void shouldReturnEmptyMapOnBlankDiff() {
        Map<String, String> files = diffParserService.parse("   ");

        assertThat(files).isEmpty();
    }
}