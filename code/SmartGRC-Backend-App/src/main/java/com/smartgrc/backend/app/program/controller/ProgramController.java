package com.smartgrc.backend.app.program.controller;

import com.smartgrc.backend.app.program.dto.*;
import com.smartgrc.backend.app.program.service.CrossMappingService;
import com.smartgrc.backend.app.program.service.ProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
@CrossOrigin
public class ProgramController {

    private final ProgramService programService;
    private final CrossMappingService crossMappingService;

    // ---------------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------------
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ProgramResponse> create(@RequestBody ProgramRequest request) {
        ProgramResponse created = programService.createProgram(request);
        return ResponseEntity
                .created(URI.create("/api/programs/" + created.getId()))
                .body(created);
    }

    // ---------------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------------
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ProgramResponse> update(@PathVariable Long id,
                                                  @RequestBody ProgramRequest request) {
        return ResponseEntity.ok(programService.updateProgram(id, request));
    }

    // ---------------------------------------------------------------------
    // GET BY ID
    // ---------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<ProgramResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(programService.getProgram(id));
    }

    // ---------------------------------------------------------------------
    // LIST ALL
    // ---------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<ProgramResponse>> getAll() {
        return ResponseEntity.ok(programService.getAllPrograms());
    }

    // ---------------------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------------------
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        programService.deleteProgram(id);
        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------------------
    // STANDARD MAPPING (UC-P1, UC-P4)
    // ---------------------------------------------------------------------
    @PostMapping("/{programId}/standards/{standardId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ProgramResponse> addStandardToProgram(
            @PathVariable Long programId,
            @PathVariable Long standardId) {
        return ResponseEntity.ok(programService.addStandardToProgram(programId, standardId));
    }

    @DeleteMapping("/{programId}/standards/{standardId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<ProgramResponse> removeStandardFromProgram(
            @PathVariable Long programId,
            @PathVariable Long standardId) {
        return ResponseEntity.ok(programService.removeStandardFromProgram(programId, standardId));
    }

    @GetMapping("/{programId}/standards")
    public ResponseEntity<List<ProgramResponse.ProgramStandardSummary>> getProgramStandards(
            @PathVariable Long programId) {
        ProgramResponse program = programService.getProgram(programId);
        return ResponseEntity.ok(program.getStandards());
    }

    // ---------------------------------------------------------------------
    // CROSS-MAPPING (UC-P4)
    // ---------------------------------------------------------------------
    @PostMapping("/{programId}/cross-mappings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<CrossMappingResponse> createCrossMapping(
            @PathVariable Long programId,
            @RequestBody CrossMappingRequest request) {
        CrossMappingResponse created = crossMappingService.createCrossMapping(programId, request);
        return ResponseEntity
                .created(URI.create("/api/programs/" + programId + "/cross-mappings/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{programId}/cross-mappings/{mappingId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<CrossMappingResponse> updateCrossMapping(
            @PathVariable Long programId,
            @PathVariable Long mappingId,
            @RequestBody CrossMappingRequest request) {
        return ResponseEntity.ok(crossMappingService.updateCrossMapping(programId, mappingId, request));
    }

    @DeleteMapping("/{programId}/cross-mappings/{mappingId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<Void> deleteCrossMapping(
            @PathVariable Long programId,
            @PathVariable Long mappingId) {
        crossMappingService.deleteCrossMapping(programId, mappingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{programId}/cross-mappings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<CrossMappingResponse>> getCrossMappings(
            @PathVariable Long programId) {
        return ResponseEntity.ok(crossMappingService.getCrossMappingsByProgram(programId));
    }

    @GetMapping("/{programId}/cross-mappings/overlaps")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<CrossMappingResponse>> findOverlappingRequirements(
            @PathVariable Long programId) {
        return ResponseEntity.ok(crossMappingService.findOverlappingRequirements(programId));
    }

    @GetMapping("/{programId}/cross-mappings/requirement/{requirementId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<List<CrossMappingResponse>> getCrossMappingsByRequirement(
            @PathVariable Long programId,
            @PathVariable Long requirementId) {
        return ResponseEntity.ok(crossMappingService.getCrossMappingsByRequirement(programId, requirementId));
    }
}
