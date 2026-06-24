package com.smartgrc.backend.app.importexport.service;

import com.smartgrc.backend.app.importexport.dto.*;
import com.smartgrc.backend.app.importexport.entity.ImportJob;
import com.smartgrc.backend.app.importexport.entity.ImportJobStatus;
import com.smartgrc.backend.app.importexport.entity.ImportRowError;
import com.smartgrc.backend.app.importexport.repository.ImportExportJobRepository;
import com.smartgrc.backend.app.importexport.repository.ImportRowErrorRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ImportExportServiceImpl implements ImportExportService {

    private final ImportExportJobRepository importJobRepository;
    private final ImportRowErrorRepository importRowErrorRepository;
    private final UserRepository userRepository;
    private static final String UPLOAD_DIR = "uploads/imports";

    @Override
    public ImportJobResponse createImportJob(ImportJobRequest request, MultipartFile file) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Save file
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, file.getBytes());

            ImportJob job = ImportJob.builder()
                    .importType(request.getImportType())
                    .status(ImportJobStatus.PENDING)
                    .fileName(file.getOriginalFilename())
                    .filePath(filePath.toString())
                    .fileSize(file.getSize())
                    .columnMapping(request.getColumnMapping())
                    .validationRules(request.getValidationRules())
                    .allowsRollback(request.getAllowsRollback() != null ? request.getAllowsRollback() : false)
                    .build();

            // TODO: Set requestedBy from security context
            job = importJobRepository.save(job);
            return toResponse(job);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save import file", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ImportJobResponse getImportJob(Long id) {
        ImportJob job = importJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Import job not found"));
        return toResponse(job);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportJobResponse> getAllImportJobs() {
        return importJobRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ImportJobResponse startImport(Long id) {
        ImportJob job = importJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Import job not found"));

        if (job.getStatus() != ImportJobStatus.PENDING) {
            throw new RuntimeException("Import job is not in PENDING status");
        }

        job.setStatus(ImportJobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        job = importJobRepository.save(job);

        // TODO: Execute import in background
        // For now, just mark as completed
        job.setStatus(ImportJobStatus.COMPLETED);
        job.setCompletedAt(Instant.now());
        job.setProcessedRows(job.getTotalRows());
        job.setSuccessfulRows(job.getTotalRows());
        job = importJobRepository.save(job);

        return toResponse(job);
    }

    @Override
    public ImportJobResponse cancelImport(Long id) {
        ImportJob job = importJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Import job not found"));

        if (job.getStatus() == ImportJobStatus.COMPLETED || job.getStatus() == ImportJobStatus.FAILED) {
            throw new RuntimeException("Cannot cancel completed or failed import job");
        }

        job.setStatus(ImportJobStatus.CANCELLED);
        job.setCompletedAt(Instant.now());
        job = importJobRepository.save(job);

        return toResponse(job);
    }

    @Override
    public void rollbackImport(Long id) {
        ImportJob job = importJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Import job not found"));

        if (!job.getAllowsRollback()) {
            throw new RuntimeException("Rollback is not allowed for this import job");
        }

        // TODO: Implement rollback logic
        throw new RuntimeException("Rollback not yet implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportRowErrorResponse> getImportErrors(Long importJobId) {
        return importRowErrorRepository.findByImportJobIdOrderByRowNumberAsc(importJobId).stream()
                .map(this::toErrorResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public String exportData(String entityType, String format) {
        // TODO: Implement export logic
        throw new RuntimeException("Export not yet implemented");
    }

    private ImportJobResponse toResponse(ImportJob job) {
        return ImportJobResponse.builder()
                .id(job.getId())
                .importType(job.getImportType())
                .status(job.getStatus())
                .requestedById(job.getRequestedBy() != null ? job.getRequestedBy().getId() : null)
                .requestedByUsername(job.getRequestedBy() != null ? job.getRequestedBy().getUsername() : null)
                .fileName(job.getFileName())
                .fileSize(job.getFileSize())
                .totalRows(job.getTotalRows())
                .processedRows(job.getProcessedRows())
                .successfulRows(job.getSuccessfulRows())
                .failedRows(job.getFailedRows())
                .columnMapping(job.getColumnMapping())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .errorMessage(job.getErrorMessage())
                .resultSummary(job.getResultSummary())
                .errorFilePath(job.getErrorFilePath())
                .allowsRollback(job.getAllowsRollback())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    private ImportRowErrorResponse toErrorResponse(ImportRowError error) {
        return ImportRowErrorResponse.builder()
                .id(error.getId())
                .importJobId(error.getImportJob().getId())
                .rowNumber(error.getRowNumber())
                .rowData(error.getRowData())
                .errorType(error.getErrorType())
                .errorMessage(error.getErrorMessage())
                .fieldName(error.getFieldName())
                .fieldValue(error.getFieldValue())
                .createdAt(error.getCreatedAt())
                .build();
    }
}

