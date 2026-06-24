package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-M2: Repository for status history.
 */
@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByAssessmentItemIdOrderByChangedAtDesc(Long assessmentItemId);
}

