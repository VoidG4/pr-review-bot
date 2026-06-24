package com.voidg4.prreviewbot.controller.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

/**
 * Swagger/OpenAPI documentation interface for {@link com.voidg4.prreviewbot.controller.WebhookController}.
 */
@Tag(name = "Webhook", description = "Endpoint for receiving GitHub Pull Request webhook events")
public interface WebhookControllerSwaggerDoc {

    @Operation(
            summary = "Receive GitHub PR webhook",
            description = "Accepts Pull Request events from GitHub. " +
                    "Verifies the HMAC-SHA256 signature and processes the review asynchronously. " +
                    "Always returns 200 immediately."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Webhook received and queued for processing"),
            @ApiResponse(responseCode = "401", description = "Invalid webhook signature")
    })
    ResponseEntity<Void> handleWebhook(String signature, String event, String payload);
}