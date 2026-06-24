package com.smartgrc.backend.app.standard.repository;

import com.smartgrc.backend.app.standard.entity.ImportRow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportRowRepository extends JpaRepository<ImportRow, Long> {
    List<ImportRow> findByImportJobIdOrderByRowNumber(Long importJobId);
}

