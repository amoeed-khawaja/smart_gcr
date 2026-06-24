package com.smartgrc.backend.app.importexport.controller;

import com.smartgrc.backend.app.importexport.dto.ImportJobRequest;
import com.smartgrc.backend.app.importexport.dto.ImportJobResponse;
import com.smartgrc.backend.app.importexport.dto.ImportRowErrorResponse;
import com.smartgrc.backend.app.importexport.service.ImportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/import-export")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ImportExportController {

    private final ImportExportService importExportService;

    @PostMapping("/import")
    public ResponseEntity<ImportJobResponse> createImportJob(
            @RequestPart("file") MultipartFile file,
            @RequestPart("request") ImportJobRequest request) {
        return ResponseEntity.ok(importExportService.createImportJob(request, file));
    }

    @GetMapping("/import/{id}")
    public ResponseEntity<ImportJobResponse> getImportJob(@PathVariable Long id) {
        return ResponseEntity.ok(importExportService.getImportJob(id));
    }

    @GetMapping("/import")
    public ResponseEntity<List<ImportJobResponse>> getAllImportJobs() {
        return ResponseEntity.ok(importExportService.getAllImportJobs());
    }

    @PostMapping("/import/{id}/start")
    public ResponseEntity<ImportJobResponse> startImport(@PathVariable Long id) {
        return ResponseEntity.ok(importExportService.startImport(id));
    }

    @PostMapping("/import/{id}/cancel")
    public ResponseEntity<ImportJobResponse> cancelImport(@PathVariable Long id) {
        return ResponseEntity.ok(importExportService.cancelImport(id));
    }

    @PostMapping("/import/{id}/rollback")
    public ResponseEntity<Void> rollbackImport(@PathVariable Long id) {
        importExportService.rollbackImport(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/import/{id}/errors")
    public ResponseEntity<List<ImportRowErrorResponse>> getImportErrors(@PathVariable Long id) {
        return ResponseEntity.ok(importExportService.getImportErrors(id));
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportData(
            @RequestParam String entityType,
            @RequestParam(defaultValue = "CSV") String format) {
        return ResponseEntity.ok(importExportService.exportData(entityType, format));
    }
}

