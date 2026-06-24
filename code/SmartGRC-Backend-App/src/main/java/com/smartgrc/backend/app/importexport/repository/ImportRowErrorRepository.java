package com.smartgrc.backend.app.importexport.repository;

import com.smartgrc.backend.app.importexport.entity.ImportRowError;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportRowErrorRepository extends JpaRepository<ImportRowError, Long> {
    List<ImportRowError> findByImportJobId(Long importJobId);
    List<ImportRowError> findByImportJobIdOrderByRowNumberAsc(Long importJobId);
}

