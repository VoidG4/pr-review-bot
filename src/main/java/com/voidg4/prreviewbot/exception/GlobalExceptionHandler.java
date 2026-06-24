package com.voidg4.prreviewbot.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Global exception handler for the PR Review Bot API.
 *
 * <p>Catches unhandled exceptions and returns structured
 * error responses with custom error codes.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles illegal argument exceptions (e.g. missing required fields).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return buildError("CRB-BE-001", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles all unhandled exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage());
        return buildError("CRB-BE-500", "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<Map<String, Object>> buildError(String code, String message, HttpStatus status) {
        Map<String, Object> body = Map.of(
                "code", code,
                "message", message,
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value()
        );
        return ResponseEntity.status(status).body(body);
    }
}