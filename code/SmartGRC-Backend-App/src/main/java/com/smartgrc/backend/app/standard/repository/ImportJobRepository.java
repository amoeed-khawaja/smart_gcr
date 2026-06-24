package com.smartgrc.backend.app.standard.repository;

import com.smartgrc.backend.app.standard.entity.ImportJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportJobRepository extends JpaRepository<ImportJob, Long> {
    List<ImportJob> findByRequestedByOrderByCreatedAtDesc(Long requestedBy);
    List<ImportJob> findByTypeOrderByCreatedAtDesc(ImportJob.ImportType type);
}

