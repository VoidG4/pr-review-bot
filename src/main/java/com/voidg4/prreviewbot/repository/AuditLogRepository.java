package com.voidg4.prreviewbot.repository;

import com.voidg4.prreviewbot.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link AuditLog} persistence operations.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Returns all audit logs ordered by creation date descending.
     *
     * @return list of all audit log entries
     */
    List<AuditLog> findAllByOrderByCreatedAtDesc();

    /**
     * Returns all audit logs for a specific repository.
     *
     * @param repo the GitHub repository name
     * @return list of audit log entries for the repo
     */
    List<AuditLog> findByRepoOrderByCreatedAtDesc(String repo);
}