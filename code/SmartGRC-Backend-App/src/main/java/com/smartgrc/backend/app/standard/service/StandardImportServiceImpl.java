package com.smartgrc.backend.app.standard.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartgrc.backend.app.standard.dto.*;
import com.smartgrc.backend.app.standard.entity.*;
import com.smartgrc.backend.app.standard.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StandardImportServiceImpl implements StandardImportService {

    private final ImportJobRepository importJobRepository;
    private final ImportRowRepository importRowRepository;
    private final StandardRepository standardRepository;
    private final StandardRequirementRepository standardRequirementRepository;
    private final StandardService standardService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public ImportValidationResponse validateImport(MultipartFile file, ImportRequest request) {
        List<ImportValidationResponse.ValidationError> errors = new ArrayList<>();
        List<String> detectedColumns = new ArrayList<>();
        int validRows = 0;
        int invalidRows = 0;

        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader)) {

            // Detect columns
            detectedColumns = new ArrayList<>(parser.getHeaderMap().keySet());

            int rowNum = 1; // Start from 1 (header is row 0)
            for (CSVRecord record : parser) {
                rowNum++;
                List<String> rowErrors = validateRow(record, request.getFieldMapping(), rowNum);
                
                if (rowErrors.isEmpty()) {
                    validRows++;
                } else {
                    invalidRows++;
                    for (String error : rowErrors) {
                        errors.add(ImportValidationResponse.ValidationError.builder()
                                .rowNumber(rowNum)
                                .message(error)
                                .severity("ERROR")
                                .build());
                    }
                }
            }

            // Suggest field mapping if not provided
            ImportRequest.FieldMapping suggestedMapping = request.getFieldMapping();
            if (suggestedMapping == null) {
                suggestedMapping = suggestFieldMapping(detectedColumns);
            }

            return ImportValidationResponse.builder()
                    .isValid(invalidRows == 0)
                    .totalRows(rowNum - 1) // Exclude header
                    .validRows(validRows)
                    .invalidRows(invalidRows)
                    .errors(errors)
                    .detectedColumns(detectedColumns)
                    .suggestedMapping(suggestedMapping)
                    .build();

        } catch (Exception e) {
            log.error("Error validating import file", e);
            errors.add(ImportValidationResponse.ValidationError.builder()
                    .rowNumber(0)
                    .message("Failed to parse CSV file: " + e.getMessage())
                    .severity("ERROR")
                    .build());
            return ImportValidationResponse.builder()
                    .isValid(false)
                    .totalRows(0)
                    .validRows(0)
                    .invalidRows(0)
                    .errors(errors)
                    .detectedColumns(detectedColumns)
                    .build();
        }
    }

    @Override
    @Transactional
    public ImportResponse executeImport(MultipartFile file, ImportRequest request, Long userId) {
        ImportJob job = ImportJob.builder()
                .type(ImportJob.ImportType.STANDARDS)
                .status(ImportJob.ImportStatus.PENDING)
                .requestedBy(userId)
                .fileName(file.getOriginalFilename())
                .description(request.getDescription())
                .dryRun(request.getDryRun() != null && request.getDryRun())
                .rows(new ArrayList<>())
                .build();

        job = importJobRepository.save(job);

        try {
            job.setStatus(ImportJob.ImportStatus.PROCESSING);
            job = importJobRepository.save(job);

            int totalRows = 0;
            int successfulRows = 0;
            int failedRows = 0;

            try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
                 CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader)) {

                ImportRequest.FieldMapping mapping = request.getFieldMapping();
                if (mapping == null) {
                    mapping = suggestFieldMapping(new ArrayList<>(parser.getHeaderMap().keySet()));
                }

                Standard currentStandard = null;
                int rowNum = 1;

                for (CSVRecord record : parser) {
                    rowNum++;
                    totalRows++;

                    ImportRow importRow = ImportRow.builder()
                            .importJob(job)
                            .rowNumber(rowNum)
                            .rawData(String.join(",", record.toList()))
                            .status(ImportRow.RowStatus.PENDING)
                            .build();

                    try {
                        // Process row
                        ProcessResult result = processRow(record, mapping, request.getOptions(), currentStandard);
                        
                        if (result.standard != null) {
                            currentStandard = result.standard;
                        }

                        if (result.success) {
                            importRow.setStatus(ImportRow.RowStatus.PROCESSED);
                            importRow.setCreatedEntityId(result.entityId);
                            importRow.setCreatedEntityType(result.entityType);
                            successfulRows++;
                        } else {
                            importRow.setStatus(ImportRow.RowStatus.FAILED);
                            importRow.setErrorMessage(result.errorMessage);
                            failedRows++;
                        }
                    } catch (Exception e) {
                        log.error("Error processing row {}", rowNum, e);
                        importRow.setStatus(ImportRow.RowStatus.FAILED);
                        importRow.setErrorMessage(e.getMessage());
                        failedRows++;
                    }

                    importRow = importRowRepository.save(importRow);
                    job.getRows().add(importRow);
                }
            }

            job.setTotalRows(totalRows);
            job.setSuccessfulRows(successfulRows);
            job.setFailedRows(failedRows);
            job.setStatus(ImportJob.ImportStatus.COMPLETED);

            // Store result summary
            Map<String, Object> result = new HashMap<>();
            result.put("totalRows", totalRows);
            result.put("successfulRows", successfulRows);
            result.put("failedRows", failedRows);
            job.setResultJson(objectMapper.writeValueAsString(result));

        } catch (Exception e) {
            log.error("Error executing import", e);
            job.setStatus(ImportJob.ImportStatus.FAILED);
            job.setResultJson("{\"error\": \"" + e.getMessage() + "\"}");
        }

        job = importJobRepository.save(job);
        return toImportResponse(job);
    }

    @Override
    @Transactional(readOnly = true)
    public ImportResponse getImportJob(Long jobId) {
        ImportJob job = importJobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Import job not found: " + jobId));
        return toImportResponse(job);
    }

    @Override
    @Transactional
    public ImportResponse cancelImport(Long jobId) {
        ImportJob job = importJobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Import job not found: " + jobId));
        
        if (job.getStatus() == ImportJob.ImportStatus.PROCESSING || 
            job.getStatus() == ImportJob.ImportStatus.PENDING) {
            job.setStatus(ImportJob.ImportStatus.CANCELLED);
            job = importJobRepository.save(job);
        }
        
        return toImportResponse(job);
    }

    private List<String> validateRow(CSVRecord record, ImportRequest.FieldMapping mapping, int rowNum) {
        List<String> errors = new ArrayList<>();

        if (mapping == null) {
            errors.add("Field mapping not provided");
            return errors;
        }

        // Validate required fields
        if (mapping.getRequirementCode() != null && !mapping.getRequirementCode().isEmpty()) {
            String code = getValue(record, mapping.getRequirementCode());
            if (code == null || code.trim().isEmpty()) {
                errors.add("Requirement code is required");
            }
        }

        if (mapping.getRequirementTitle() != null && !mapping.getRequirementTitle().isEmpty()) {
            String title = getValue(record, mapping.getRequirementTitle());
            if (title == null || title.trim().isEmpty()) {
                errors.add("Requirement title is required");
            }
        }

        return errors;
    }

    private ProcessResult processRow(CSVRecord record, ImportRequest.FieldMapping mapping, 
                                     ImportRequest.ImportOptions options, Standard currentStandard) {
        ProcessResult result = new ProcessResult();

        try {
            // Get or create standard
            if (currentStandard == null || shouldCreateNewStandard(record, mapping)) {
                String standardName = getValue(record, mapping.getStandardName());
                String standardCode = getValue(record, mapping.getStandardCode());

                if (standardName != null && !standardName.trim().isEmpty()) {
                    // Check if standard exists
                    Optional<Standard> existing = standardRepository.findByCode(standardCode);
                    if (existing.isPresent()) {
                        currentStandard = existing.get();
                    } else if (options != null && options.getCreateStandardIfNotExists()) {
                        // Create new standard
                        StandardRequest standardRequest = new StandardRequest();
                        standardRequest.setName(standardName);
                        standardRequest.setCode(standardCode != null ? standardCode : generateStandardCode(standardName));
                        standardRequest.setType(getValue(record, mapping.getStandardType()) != null ? 
                                getValue(record, mapping.getStandardType()) : "FRAMEWORK");
                        standardRequest.setVersion(getValue(record, mapping.getStandardVersion()));
                        standardRequest.setSource(getValue(record, mapping.getStandardSource()));
                        standardRequest.setDescription(getValue(record, mapping.getStandardDescription()));
                        standardRequest.setActive(true);

                        StandardResponse standardResponse = standardService.createStandard(standardRequest);
                        currentStandard = standardRepository.findById(standardResponse.getId())
                                .orElseThrow(() -> new RuntimeException("Failed to create standard"));
                    } else {
                        result.errorMessage = "Standard not found and creation not allowed";
                        return result;
                    }
                }
            }

            if (currentStandard == null) {
                result.errorMessage = "Standard is required";
                return result;
            }

            // Create requirement
            String reqCode = getValue(record, mapping.getRequirementCode());
            String reqTitle = getValue(record, mapping.getRequirementTitle());

            if (reqCode == null || reqCode.trim().isEmpty()) {
                result.errorMessage = "Requirement code is required";
                return result;
            }

            if (reqTitle == null || reqTitle.trim().isEmpty()) {
                result.errorMessage = "Requirement title is required";
                return result;
            }

            // Check for duplicate code
            if (standardRequirementRepository.existsByStandardIdAndCodeIgnoreCase(
                    currentStandard.getId(), reqCode)) {
                if (options != null && options.getSkipDuplicates()) {
                    result.errorMessage = "Duplicate requirement code - skipped";
                    result.success = false;
                    return result;
                } else {
                    result.errorMessage = "Duplicate requirement code";
                    return result;
                }
            }

            StandardRequirementRequest reqRequest = new StandardRequirementRequest();
            reqRequest.setCode(reqCode);
            reqRequest.setTitle(reqTitle);
            reqRequest.setDescription(getValue(record, mapping.getRequirementDescription()));
            reqRequest.setCategory(getValue(record, mapping.getRequirementCategory()));

            StandardResponse standardResponse = standardService.addRequirement(currentStandard.getId(), reqRequest);
            result.success = true;
            result.entityId = standardResponse.getRequirements().stream()
                    .filter(r -> r.getCode().equals(reqCode))
                    .findFirst()
                    .map(StandardResponse.RequirementSummary::getId)
                    .orElse(null);
            result.entityType = "Requirement";
            result.standard = currentStandard;

        } catch (Exception e) {
            log.error("Error processing row", e);
            result.errorMessage = e.getMessage();
        }

        return result;
    }

    private boolean shouldCreateNewStandard(CSVRecord record, ImportRequest.FieldMapping mapping) {
        // Create new standard if standard name/code changes
        String standardName = getValue(record, mapping.getStandardName());
        return standardName != null && !standardName.trim().isEmpty();
    }

    private String getValue(CSVRecord record, String columnName) {
        if (columnName == null || columnName.isEmpty()) {
            return null;
        }
        try {
            return record.get(columnName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private ImportRequest.FieldMapping suggestFieldMapping(List<String> columns) {
        ImportRequest.FieldMapping mapping = new ImportRequest.FieldMapping();
        
        // Auto-detect common column names
        for (String col : columns) {
            String lowerCol = col.toLowerCase();
            if (lowerCol.contains("standard") && lowerCol.contains("name")) {
                mapping.setStandardName(col);
            } else if (lowerCol.contains("standard") && lowerCol.contains("code")) {
                mapping.setStandardCode(col);
            } else if (lowerCol.contains("requirement") && lowerCol.contains("code")) {
                mapping.setRequirementCode(col);
            } else if (lowerCol.contains("requirement") && (lowerCol.contains("title") || lowerCol.contains("name"))) {
                mapping.setRequirementTitle(col);
            } else if (lowerCol.contains("requirement") && lowerCol.contains("description")) {
                mapping.setRequirementDescription(col);
            } else if (lowerCol.contains("category")) {
                mapping.setRequirementCategory(col);
            }
        }
        
        return mapping;
    }

    private String generateStandardCode(String name) {
        return name.toUpperCase().replaceAll("[^A-Z0-9]", "_").substring(0, Math.min(50, name.length()));
    }

    private ImportResponse toImportResponse(ImportJob job) {
        List<ImportResponse.ImportRowResponse> rowResponses = job.getRows().stream()
                .map(row -> ImportResponse.ImportRowResponse.builder()
                        .id(row.getId())
                        .rowNumber(row.getRowNumber())
                        .status(ImportResponse.ImportRowStatus.valueOf(row.getStatus().name()))
                        .errorMessage(row.getErrorMessage())
                        .createdEntityId(row.getCreatedEntityId())
                        .createdEntityType(row.getCreatedEntityType())
                        .build())
                .collect(Collectors.toList());

        return ImportResponse.builder()
                .id(job.getId())
                .type(job.getType())
                .status(job.getStatus())
                .requestedBy(job.getRequestedBy())
                .fileName(job.getFileName())
                .description(job.getDescription())
                .totalRows(job.getTotalRows())
                .successfulRows(job.getSuccessfulRows())
                .failedRows(job.getFailedRows())
                .dryRun(job.getDryRun())
                .createdAt(LocalDateTime.from(job.getCreatedAt()))
                .rows(rowResponses)
                .build();
    }

    private static class ProcessResult {
        boolean success = false;
        String errorMessage;
        Long entityId;
        String entityType;
        Standard standard;
    }
}

