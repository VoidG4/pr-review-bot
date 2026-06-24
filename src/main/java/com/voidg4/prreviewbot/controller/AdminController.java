package com.voidg4.prreviewbot.controller;

import com.voidg4.prreviewbot.controller.swagger.AdminControllerSwaggerDoc;
import com.voidg4.prreviewbot.entity.AuditLog;
import com.voidg4.prreviewbot.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only REST controller for audit log access.
 *
 * <p>Protected via a static API key passed in the X-API-Key header.
 * No JWT or user management required — simple and effective for
 * internal tooling.
 *
 * @author VoidG4
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController implements AdminControllerSwaggerDoc {

    private final AuditLogRepository auditLogRepository;

    @Value("${admin.api-key}")
    private String apiKey;

    /**
     * Returns all audit logs. Requires valid X-API-Key header.
     *
     * @return list of all audit log entries
     */
    @GetMapping("/audit")
    public ResponseEntity<List<AuditLog>> getAuditLogs(
            @RequestHeader("X-API-Key") String key) {
        if (!apiKey.equals(key)) {
            log.warn("Unauthorized admin access attempt");
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(auditLogRepository.findAllByOrderByCreatedAtDesc());
    }

    /**
     * Returns audit logs for a specific repo. Requires valid X-API-Key header.
     *
     * @param repo the GitHub repository full name
     * @return list of audit log entries for the repo
     */
    @GetMapping("/audit/{repo}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByRepo(
            @RequestHeader("X-API-Key") String key,
            @PathVariable String repo) {
        if (!apiKey.equals(key)) {
            log.warn("Unauthorized admin access attempt");
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(auditLogRepository.findByRepoOrderByCreatedAtDesc(repo));
    }
}