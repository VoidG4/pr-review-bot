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
     * Sends a pre-built prompt to the Ollama LLM and returns the raw response.
     *
     * <p>Used by {@link com.voidg4.prreviewbot.service.ChunkedReviewService}
     * which builds its own prompts via {@link com.voidg4.prreviewbot.service.PromptBuilderService}.
     *
     * @param prompt the full prompt string
     * @return the raw LLM response with the model used
     */
    public OllamaReviewResult review(String prompt) {
        String model = configuredModel.equals("auto")
                ? modelSelector.selectModel()
                : configuredModel;

        OllamaRequest request = new OllamaRequest(
                model,
                "You are an expert code reviewer. Return only valid JSON, no explanation, no markdown.",
                prompt,
                false
        );

        OllamaResponse response = restClient.post()
                .uri("/api/generate")
                .body(request)
                .retrieve()
                .body(OllamaResponse.class);

        String raw = response != null ? response.response() : "";
        String cleaned = raw
                .replaceAll("```json\\s*", "")
                .replaceAll("```\\s*", "")
                .trim();

        return new OllamaReviewResult(model, cleaned);
    }

    public String getSelectedModel() {
        return configuredModel.equals("auto")
                ? modelSelector.selectModel()
                : configuredModel;
    }
}