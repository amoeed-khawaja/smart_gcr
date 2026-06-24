package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-M3: Repository for evidence.
 */
@Repository
public interface EvidenceRepository extends JpaRepository<Evidence, Long> {
    List<Evidence> findByAssessmentItemId(Long assessmentItemId);
    List<Evidence> findByAssessmentItemIdOrderByUploadedAtDesc(Long assessmentItemId);
}

