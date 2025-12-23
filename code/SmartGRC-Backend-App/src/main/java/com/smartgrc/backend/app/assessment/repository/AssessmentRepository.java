package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    List<Assessment> findByProgramId(Long programId);

    List<Assessment> findByProgramIdAndStandardId(Long programId, Long standardId);
}
