package com.smartgrc.backend.app.importexport.service;

import com.smartgrc.backend.app.importexport.dto.ImportJobRequest;
import com.smartgrc.backend.app.importexport.dto.ImportJobResponse;
import com.smartgrc.backend.app.importexport.dto.ImportRowErrorResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImportExportService {
    ImportJobResponse createImportJob(ImportJobRequest request, MultipartFile file);
    ImportJobResponse getImportJob(Long id);
    List<ImportJobResponse> getAllImportJobs();
    ImportJobResponse startImport(Long id);
    ImportJobResponse cancelImport(Long id);
    void rollbackImport(Long id);
    
    List<ImportRowErrorResponse> getImportErrors(Long importJobId);
    
    String exportData(String entityType, String format);
}

