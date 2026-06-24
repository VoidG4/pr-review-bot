package com.voidg4.prreviewbot.controller.swagger;

import com.voidg4.prreviewbot.entity.AuditLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * Swagger/OpenAPI documentation interface for {@link com.voidg4.prreviewbot.controller.AdminController}.
 */
@Tag(name = "Admin", description = "Admin-only endpoints for audit log access. Requires X-API-Key header.")
public interface AdminControllerSwaggerDoc {

    @Operation(
            summary = "Get all audit logs",
            description = "Returns all audit log entries ordered by date descending. Requires valid X-API-Key header."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Audit logs returned successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid or missing API key")
    })
    ResponseEntity<List<AuditLog>> getAuditLogs(@RequestHeader("X-API-Key") String key);

    @Operation(
            summary = "Get audit logs for a specific repo",
            description = "Returns audit log entries for a specific GitHub repository. Requires valid X-API-Key header."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Audit logs returned successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid or missing API key")
    })
    ResponseEntity<List<AuditLog>> getAuditLogsByRepo(@RequestHeader("X-API-Key") String key, @PathVariable String repo);
}