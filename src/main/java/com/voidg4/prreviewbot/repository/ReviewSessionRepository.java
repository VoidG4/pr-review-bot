package com.voidg4.prreviewbot.repository;

import com.voidg4.prreviewbot.entity.ReviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link ReviewSession} persistence operations.
 */
@Repository
public interface ReviewSessionRepository extends JpaRepository<ReviewSession, Long> {

    /**
     * Returns all review sessions for a specific repository,
     * ordered by creation date descending.
     *
     * @param repo the GitHub repository name (e.g. "org/repo")
     * @return list of review sessions
     */
    List<ReviewSession> findByRepoOrderByCreatedAtDesc(String repo);

    /**
     * Returns all review sessions ordered by creation date descending.
     *
     * @return list of all review sessions
     */
    List<ReviewSession> findAllByOrderByCreatedAtDesc();
}