package com.smartgrc.backend.app.standard.service;

import com.smartgrc.backend.app.standard.dto.ImportRequest;
import com.smartgrc.backend.app.standard.dto.ImportResponse;
import com.smartgrc.backend.app.standard.dto.ImportValidationResponse;
import org.springframework.web.multipart.MultipartFile;

public interface StandardImportService {
    ImportValidationResponse validateImport(MultipartFile file, ImportRequest request);
    ImportResponse executeImport(MultipartFile file, ImportRequest request, Long userId);
    ImportResponse getImportJob(Long jobId);
    ImportResponse cancelImport(Long jobId);
}

