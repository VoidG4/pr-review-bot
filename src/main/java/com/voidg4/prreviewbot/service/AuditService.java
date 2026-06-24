package com.voidg4.prreviewbot.service;

import com.voidg4.prreviewbot.entity.AuditLog;
import com.voidg4.prreviewbot.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service responsible for persisting audit log entries.
 *
 * <p>Records every review action with timing, model used,
 * and final status for observability and debugging purposes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Logs a completed action.
     *
     * @param action     the action performed (e.g. "PR_REVIEW", "MANUAL_REVIEW")
     * @param repo       the GitHub repository name
     * @param prNumber   the Pull Request number (nullable)
     * @param model      the model used
     * @param durationMs how long the action took in milliseconds
     * @param status     the final status ("SUCCESS" or "FAILURE")
     */
    public void log(String action, String repo, Integer prNumber,
                    String model, long durationMs, String status) {
        try {
            AuditLog entry = AuditLog.builder()
                    .action(action)
                    .repo(repo)
                    .prNumber(prNumber)
                    .model(model)
                    .durationMs(durationMs)
                    .status(status)
                    .build();
            AuditLog saved = auditLogRepository.save(entry);
            log.info("Audit log saved with id: {}", saved.getId());
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", e.getMessage());
        }
    }
}