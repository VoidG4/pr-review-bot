package com.voidg4.prreviewbot.rest;

import com.voidg4.prreviewbot.config.ModelSelector;
import com.voidg4.prreviewbot.rest.dto.OllamaRequest;
import com.voidg4.prreviewbot.rest.dto.OllamaResponse;
import com.voidg4.prreviewbot.rest.dto.OllamaReviewResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OllamaClient {

    private final RestClient restClient;
    private final ModelSelector modelSelector;
    private final String configuredModel;

    public OllamaClient(
            @Value("${ollama.base-url}") String baseUrl,
            @Value("${ollama.model}") String configuredModel,
            ModelSelector modelSelector) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.configuredModel = configuredModel;
        this.modelSelector = modelSelector;
    }

    public OllamaReviewResult review(String code) {
        String model = configuredModel.equals("auto")
                ? modelSelector.selectModel()
                : configuredModel;

        OllamaRequest request = new OllamaRequest(
                model,
                "You are an expert code reviewer. Review the following code and return only a JSON object with this structure: " +
                        "{\"issues\": [{\"line\": <line_number>, \"severity\": \"CRITICAL|WARNING|INFO\", \"description\": \"<what is wrong>\", \"suggestion\": \"<how to fix it>\"}]}. " +
                        "Return only valid JSON, no explanation, no markdown backticks.",
                code,
                false
        );

        OllamaResponse response = restClient.post()
                .uri("/api/generate")
                .body(request)
                .retrieve()
                .body(OllamaResponse.class);

        String raw = response != null ? response.response() : "";
        String cleaned = raw.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();

        return new OllamaReviewResult(model, cleaned);
    }
}