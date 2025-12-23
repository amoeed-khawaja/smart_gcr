package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.AssessmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentItemRepository extends JpaRepository<AssessmentItem, Long> {

    List<AssessmentItem> findByAssessmentId(Long assessmentId);
}
