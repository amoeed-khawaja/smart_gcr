package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.JobStatus;
import com.smartgrc.backend.app.assessment.entity.ReportJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-M5: Repository for report jobs.
 */
@Repository
public interface ReportJobRepository extends JpaRepository<ReportJob, Long> {
    List<ReportJob> findByRequestedByIdOrderByRequestedAtDesc(Long requestedById);
    List<ReportJob> findByStatus(JobStatus status);
}

