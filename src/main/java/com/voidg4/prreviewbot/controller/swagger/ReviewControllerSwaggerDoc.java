package com.voidg4.prreviewbot.controller.swagger;

import com.voidg4.prreviewbot.controller.ReviewController;
import com.voidg4.prreviewbot.controller.dto.ReviewRequest;
import com.voidg4.prreviewbot.controller.dto.ReviewResponse;
import com.voidg4.prreviewbot.entity.ReviewSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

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

    @Operation(
            summary = "Retrieve review history",
            description = "Fetches a comprehensive audit trail of all past code review sessions. " +
                    "Results are returned in descending chronological order (newest first)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "History retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ReviewSession.class))
                    )
            )
    })
    ResponseEntity<List<ReviewSession>> history();
}