package com.voidg4.prreviewbot.rest;

import com.voidg4.prreviewbot.config.ModelSelector;
import com.voidg4.prreviewbot.rest.dto.OllamaRequest;
import com.voidg4.prreviewbot.rest.dto.OllamaResponse;
import com.voidg4.prreviewbot.rest.dto.OllamaReviewResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Client for interacting with the Ollama API. It sends code to be reviewed and receives a structured JSON response containing identified issues.
 * The model used for the review can be configured or automatically selected based on the provided configuration.
 * The review process involves sending a request to the Ollama API with a prompt that instructs the model,
 * to act as an expert code reviewer and return only a JSON object with the specified structure.
 */
@Component
public class OllamaClient {

    private final RestClient restClient;
    private final ModelSelector modelSelector;
    private final String configuredModel;

    /**
     * Constructor for OllamaClient.
     * @param baseUrl The base URL for the Ollama API, injected from application properties.
     * @param configuredModel The model configured for use, injected from application properties. If set to "auto", the model will be selected automatically.
     * @param modelSelector An instance of ModelSelector used to select the appropriate model when configuredModel is set to "auto".
     */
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

    /**
     * Reviews the provided code using the Ollama API. It constructs a request with the appropriate model and prompt, sends it to the API, and processes the response to return a structured result.
     * @param code The code to be reviewed, provided as a string.
     * @return An OllamaReviewResult containing the model used and the JSON response from the API, which includes identified issues in the code.
     */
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