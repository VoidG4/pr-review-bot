package com.voidg4.prreviewbot.controller.swagger;

import com.voidg4.prreviewbot.controller.ReviewController;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

/**
 * Swagger/OpenAPI documentation interface for {@link ReviewController}.
 *
 * <p>Separates API documentation concerns from business logic,
 * keeping the controller clean and readable.
 */
@Tag(name = "Review", description = "Endpoints for submitting source code for AI-powered review using a local Ollama model")
public interface ReviewControllerSwaggerDoc {

    @Operation(
            summary = "Submit code for review",
            description = "Sends source code to a local Ollama LLM for review. " +
                    "Returns a structured list of issues with severity, line number, and suggestions. " +
                    "No data leaves the server."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Review completed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReviewResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request — missing or empty code field",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Ollama service is unavailable or model is not loaded",
                    content = @Content
            )
    })
    ResponseEntity<ReviewResponse> review(ReviewRequest request);
}