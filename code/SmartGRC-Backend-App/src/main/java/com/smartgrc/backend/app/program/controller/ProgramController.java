package com.smartgrc.backend.app.program.controller;

import com.smartgrc.backend.app.program.dto.ProgramRequest;
import com.smartgrc.backend.app.program.dto.ProgramResponse;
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
}
