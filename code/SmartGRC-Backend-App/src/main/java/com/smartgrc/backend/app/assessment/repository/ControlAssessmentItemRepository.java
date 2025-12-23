package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.ControlAssessmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlAssessmentItemRepository extends JpaRepository<ControlAssessmentItem, Long> {

    List<ControlAssessmentItem> findByAssessmentId(Long assessmentId);
}
