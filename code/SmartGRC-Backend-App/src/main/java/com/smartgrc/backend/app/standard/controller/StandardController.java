package com.smartgrc.backend.app.standard.controller;

import com.smartgrc.backend.app.standard.dto.*;
import com.smartgrc.backend.app.standard.service.StandardImportService;
import com.smartgrc.backend.app.standard.service.StandardService;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/standards")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class StandardController {

    private final StandardService standardService;
    private final StandardImportService importService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> createStandard(@RequestBody StandardRequest request) {
        return ResponseEntity.ok(standardService.createStandard(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> updateStandard(@PathVariable Long id,
                                                           @RequestBody StandardRequest request) {
        return ResponseEntity.ok(standardService.updateStandard(id, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER', 'RISK_MANAGER', 'AUDITOR')")
    public ResponseEntity<List<StandardResponse>> getAllStandards(
            @RequestParam(name = "activeOnly", defaultValue = "true") boolean activeOnly) {
        return ResponseEntity.ok(standardService.getAllStandards(activeOnly));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER', 'RISK_MANAGER', 'AUDITOR')")
    public ResponseEntity<StandardResponse> getStandard(@PathVariable Long id) {
        return ResponseEntity.ok(standardService.getStandard(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN')")
    public ResponseEntity<Void> deactivateStandard(@PathVariable Long id) {
        standardService.deactivateStandard(id);
        return ResponseEntity.noContent().build();
    }

    // Requirements

    @PostMapping("/{standardId}/requirements")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> addRequirement(@PathVariable Long standardId,
                                                           @RequestBody StandardRequirementRequest request) {
        return ResponseEntity.ok(standardService.addRequirement(standardId, request));
    }

    @PutMapping("/{standardId}/requirements/{requirementId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> updateRequirement(@PathVariable Long standardId,
                                                              @PathVariable Long requirementId,
                                                              @RequestBody StandardRequirementRequest request) {
        return ResponseEntity.ok(standardService.updateRequirement(standardId, requirementId, request));
    }

    @DeleteMapping("/{standardId}/requirements/{requirementId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> removeRequirement(@PathVariable Long standardId,
                                                              @PathVariable Long requirementId) {
        return ResponseEntity.ok(standardService.removeRequirement(standardId, requirementId));
    }

    // Activate/Publish Standard (UC-P2)
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> activateStandard(@PathVariable Long id) {
        StandardRequest request = new StandardRequest();
        request.setActive(true);
        return ResponseEntity.ok(standardService.updateStandard(id, request));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN')")
    public ResponseEntity<StandardResponse> deactivateStandardEndpoint(@PathVariable Long id) {
        standardService.deactivateStandard(id);
        StandardResponse response = standardService.getStandard(id);
        return ResponseEntity.ok(response);
    }

    // ---------------------------------------------------------------------
    // IMPORT STANDARDS (UC-P3)
    // ---------------------------------------------------------------------
    @PostMapping("/import/validate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ImportValidationResponse> validateImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "fieldMapping", required = false) String fieldMappingJson) {
        try {
            ImportRequest request = new ImportRequest();
            if (fieldMappingJson != null && !fieldMappingJson.isEmpty()) {
                // Parse field mapping from JSON string
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                ImportRequest.FieldMapping mapping = mapper.readValue(fieldMappingJson, ImportRequest.FieldMapping.class);
                request.setFieldMapping(mapping);
            }
            return ResponseEntity.ok(importService.validateImport(file, request));
        } catch (Exception e) {
            throw new RuntimeException("Failed to validate import: " + e.getMessage(), e);
        }
    }

    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ImportResponse> executeImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "dryRun", defaultValue = "false") boolean dryRun,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "fieldMapping", required = false) String fieldMappingJson,
            @RequestParam(value = "options", required = false) String optionsJson) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Long userId = getUserIdFromAuth(auth);

            ImportRequest request = new ImportRequest();
            request.setDryRun(dryRun);
            request.setDescription(description);
            request.setFileName(file.getOriginalFilename());

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            
            if (fieldMappingJson != null && !fieldMappingJson.isEmpty()) {
                ImportRequest.FieldMapping mapping = mapper.readValue(fieldMappingJson, ImportRequest.FieldMapping.class);
                request.setFieldMapping(mapping);
            }
            
            if (optionsJson != null && !optionsJson.isEmpty()) {
                ImportRequest.ImportOptions options = mapper.readValue(optionsJson, ImportRequest.ImportOptions.class);
                request.setOptions(options);
            }

            return ResponseEntity.ok(importService.executeImport(file, request, userId));
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute import: " + e.getMessage(), e);
        }
    }

    @GetMapping("/import/{jobId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ImportResponse> getImportJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(importService.getImportJob(jobId));
    }

    @PostMapping("/import/{jobId}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ImportResponse> cancelImport(@PathVariable Long jobId) {
        return ResponseEntity.ok(importService.cancelImport(jobId));
    }

    private Long getUserIdFromAuth(Authentication auth) {
        if (auth != null && auth.getName() != null) {
            return userRepository.findByUsername(auth.getName())
                    .map(user -> user.getId())
                    .orElse(1L); // Fallback to default user ID
        }
        return 1L; // Default fallback
    }
}
