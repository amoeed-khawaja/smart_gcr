package com.smartgrc.backend.app.compliance.controller;

import com.smartgrc.backend.app.compliance.dto.ComplianceRequirementRequest;
import com.smartgrc.backend.app.compliance.dto.ComplianceRequirementResponse;
import com.smartgrc.backend.app.compliance.service.ComplianceRequirementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/core/compliance-requirements")
@RequiredArgsConstructor
@CrossOrigin
public class ComplianceRequirementController {

    private final ComplianceRequirementService complianceRequirementService;

    @PostMapping
    public ResponseEntity<ComplianceRequirementResponse> create(
            @RequestBody ComplianceRequirementRequest dto) {

        Long currentUserId = 1L; // TODO: from JWT / SecurityContext
        ComplianceRequirementResponse created =
                complianceRequirementService.create(dto, currentUserId);

        return ResponseEntity
                .created(URI.create("/api/core/compliance-requirements/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComplianceRequirementResponse> update(
            @PathVariable Long id,
            @RequestBody ComplianceRequirementRequest dto) {

        Long currentUserId = 1L; // TODO: from JWT
        ComplianceRequirementResponse updated =
                complianceRequirementService.update(id, dto, currentUserId);

        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplianceRequirementResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(complianceRequirementService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ComplianceRequirementResponse>> getAll() {
        return ResponseEntity.ok(complianceRequirementService.getAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        complianceRequirementService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
