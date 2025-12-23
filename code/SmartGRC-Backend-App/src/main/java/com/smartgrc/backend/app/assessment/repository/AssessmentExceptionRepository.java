package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.AssessmentException;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentExceptionRepository extends JpaRepository<AssessmentException, Long> {
}
