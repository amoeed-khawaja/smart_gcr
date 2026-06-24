package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.ReportArtifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * UC-M5: Repository for report artifacts.
 */
@Repository
public interface ReportArtifactRepository extends JpaRepository<ReportArtifact, Long> {
}

