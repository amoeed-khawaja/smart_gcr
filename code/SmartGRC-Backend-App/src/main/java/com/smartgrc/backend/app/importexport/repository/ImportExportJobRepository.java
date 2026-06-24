package com.smartgrc.backend.app.importexport.repository;

import com.smartgrc.backend.app.importexport.entity.ImportJob;
import com.smartgrc.backend.app.importexport.entity.ImportJobStatus;
import com.smartgrc.backend.app.importexport.entity.ImportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportExportJobRepository extends JpaRepository<ImportJob, Long> {
    List<ImportJob> findByImportType(ImportType importType);
    List<ImportJob> findByStatus(ImportJobStatus status);
    List<ImportJob> findByRequestedById(Long userId);
}

