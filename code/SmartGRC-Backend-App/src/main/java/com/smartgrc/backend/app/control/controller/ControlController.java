package com.smartgrc.backend.app.control.controller;

import com.smartgrc.backend.app.control.dto.ControlRequest;
import com.smartgrc.backend.app.control.dto.ControlMappingRequest;
import com.smartgrc.backend.app.control.dto.ControlResponse;
import com.smartgrc.backend.app.control.dto.ControlImplementationResponse;
import com.smartgrc.backend.app.control.service.ControlService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/controls")
@RequiredArgsConstructor
public class ControlController {

    private final ControlService controlService;

    // CREATE
    @PostMapping
    public ResponseEntity<ControlResponse> createControl(@Valid @RequestBody ControlRequest request) {
        return ResponseEntity.ok(controlService.createControl(request));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ControlResponse> updateControl(
            @PathVariable Long id,
            @Valid @RequestBody ControlRequest request) {

        return ResponseEntity.ok(controlService.updateControl(id, request));
    }

    // GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<ControlResponse> getControl(@PathVariable Long id) {
        return ResponseEntity.ok(controlService.getControl(id));
    }

    // LIST
    @GetMapping
    public ResponseEntity<List<ControlResponse>> getAllControls() {
        return ResponseEntity.ok(controlService.getAllControls());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteControl(@PathVariable Long id) {
        controlService.deleteControl(id);
        return ResponseEntity.noContent().build();
    }

    // ADD MAPPINGS
    @PostMapping("/{id}/mappings")
    public ResponseEntity<ControlResponse> addMappings(
            @PathVariable Long id,
            @RequestBody ControlMappingRequest request) {

        return ResponseEntity.ok(controlService.addMappings(id, request));
    }

    // REMOVE MAPPING
    @DeleteMapping("/{controlId}/mappings/{mappingId}")
    public ResponseEntity<ControlResponse> removeMapping(
            @PathVariable Long controlId,
            @PathVariable Long mappingId) {

        return ResponseEntity.ok(controlService.removeMapping(controlId, mappingId));
    }

    // IMPLEMENTATIONS
    @GetMapping("/{id}/implementations")
    public ResponseEntity<List<ControlImplementationResponse>> getImplementations(
            @PathVariable Long id) {

        return ResponseEntity.ok(controlService.getImplementations(id));
    }
}
