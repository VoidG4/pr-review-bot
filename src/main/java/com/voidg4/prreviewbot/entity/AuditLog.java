package com.voidg4.prreviewbot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing an audit log entry.
 *
 * <p>Records every action performed by the bot including
 * who triggered it, which model was used, and how long it took.
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(length = 255)
    private String repo;

    @Column(name = "pr_number")
    private Integer prNumber;

    @Column(length = 100)
    private String model;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(length = 50)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}