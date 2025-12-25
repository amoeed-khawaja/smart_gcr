package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.AssessmentException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentExceptionRepository extends JpaRepository<AssessmentException, Long> {
    // UC-M1: Find exceptions by assessment item
    List<AssessmentException> findByAssessmentItemId(Long assessmentItemId);
}
