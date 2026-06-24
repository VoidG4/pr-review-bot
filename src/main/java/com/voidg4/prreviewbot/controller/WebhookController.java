package com.voidg4.prreviewbot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voidg4.prreviewbot.controller.dto.GitHubWebhookPayload;
import com.voidg4.prreviewbot.controller.swagger.WebhookControllerSwaggerDoc;
import com.voidg4.prreviewbot.service.WebhookService;
import com.voidg4.prreviewbot.service.WebhookSignatureVerifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for receiving GitHub webhook events.
 *
 * <p>Verifies the HMAC-SHA256 signature of every incoming request
 * to ensure it originates from GitHub. Processing is delegated
 * asynchronously to {@link WebhookService}.
 *
 * @author VoidG4
 */
@Slf4j
@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class WebhookController implements WebhookControllerSwaggerDoc {

    private final WebhookService webhookService;
    private final WebhookSignatureVerifier signatureVerifier;
    private final ObjectMapper objectMapper;

    /**
     * Receives, validates, and dispatches an incoming GitHub Pull Request webhook event.
     *
     * <h3>Endpoint Behavior</h3>
     * <p>This POST endpoint processes event payloads sent by GitHub. To prevent GitHub
     * webhook timeouts (which usually occur after 10 seconds), this method is designed to
     * validate the payload rapidly and return an HTTP 200 OK response immediately,
     * offloading the actual AI review execution to an asynchronous worker pool.</p>
     *
     * <h3>Execution Lifecycle</h3>
     * <ul>
     * <li><strong>Cryptographic Verification:</strong> Compares the incoming {@code X-Hub-Signature-256}
     * header against a local computed HMAC-SHA256 hash of the raw request body using {@link WebhookSignatureVerifier}.</li>
     * <li><strong>Event Filtering:</strong> Inspects the {@code X-GitHub-Event} header. Only {@code pull_request}
     * events are processed; all other operational event types (e.g., ping, push, issue_comment) are safely ignored.</li>
     * <li><strong>Payload Deserialization:</strong> Uses an {@link ObjectMapper} instance to map the raw JSON string
     * into a structured {@link GitHubWebhookPayload} data transfer object.</li>
     * <li><strong>Asynchronous Delegation:</strong> Hands over the parsed payload to the {@link WebhookService}
     * to trigger the background code-analysis sequence via the local Ollama LLM.</li>
     * </ul>
     *
     * <h3>Error Handling & Resiliency</h3>
     * <p>If a payload contains an invalid signature, the method aborts instantly, preventing further processing
     * and minimizing potential Denial of Service (DoS) vectors. If deserialization fails due to an unexpected
     * GitHub API schema change, the exception is isolated, logged comprehensively, and the webhook request is
     * acknowledged to prevent GitHub from retrying a corrupted payload repeatedly.</p>
     *
     * @param signature The HMAC-SHA256 signature provided by GitHub in the {@code X-Hub-Signature-256} header,
     * used to verify that the request payload has not been tampered with.
     * @param event The specific GitHub event type delivered via the {@code X-GitHub-Event} header, ensuring
     * the system only reacts to pull request activities.
     * @param payload The raw, unparsed JSON string containing the full event state directly from the HTTP request body.
     * @return A {@link ResponseEntity} with an empty body:
     * <ul>
     * <li><strong>HTTP 200 (OK):</strong> If the signature is valid, regardless of whether the event was processed or ignored.</li>
     * <li><strong>HTTP 401 (Unauthorized):</strong> If the cryptographic signature validation fails.</li>
     * </ul>
     */
    @PostMapping("/github")
    public ResponseEntity<Void> handleWebhook(
            @RequestHeader("X-Hub-Signature-256") String signature,
            @RequestHeader("X-GitHub-Event") String event,
            @RequestBody String payload) {

        if (!signatureVerifier.verify(payload, signature)) {
            log.warn("Invalid webhook signature received");
            return ResponseEntity.status(401).build();
        }

        if (!"pull_request".equals(event)) {
            log.info("Ignoring event type: {}", event);
            return ResponseEntity.ok().build();
        }

        try {
            GitHubWebhookPayload webhookPayload = objectMapper.readValue(payload, GitHubWebhookPayload.class);
            webhookService.process(webhookPayload);
        } catch (Exception e) {
            log.error("Failed to parse webhook payload: {}", e.getMessage());
        }

        return ResponseEntity.ok().build();
    }
}