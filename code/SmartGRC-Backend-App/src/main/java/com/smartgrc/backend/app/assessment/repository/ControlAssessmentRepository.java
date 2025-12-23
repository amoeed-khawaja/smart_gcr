package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.ControlAssessment;
import com.smartgrc.backend.app.assessment.entity.ControlAssessmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlAssessmentRepository extends JpaRepository<ControlAssessment, Long> {

    List<ControlAssessment> findByProgramId(Long programId);

    List<ControlAssessment> findByStandardId(Long standardId);

    List<ControlAssessment> findByStatus(ControlAssessmentStatus status);

    List<ControlAssessment> findByProgramIdAndStandardIdAndStatus(
            Long programId,
            Long standardId,
            ControlAssessmentStatus status
    );
}
