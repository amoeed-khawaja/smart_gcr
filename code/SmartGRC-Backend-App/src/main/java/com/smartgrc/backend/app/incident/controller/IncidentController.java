package com.smartgrc.backend.app.incident.controller;

import com.smartgrc.backend.app.incident.dto.*;
import com.smartgrc.backend.app.incident.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
@CrossOrigin
public class IncidentController {

    private final IncidentService incidentService;

    // ---------------- INCIDENTS ----------------

    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody IncidentRequest request
    ) {
        IncidentResponse created = incidentService.createIncident(request);
        return ResponseEntity
                .created(URI.create("/api/incidents/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidentResponse> updateIncident(
            @PathVariable Long id,
            @Valid @RequestBody IncidentRequest request
    ) {
        return ResponseEntity.ok(incidentService.updateIncident(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponse> getIncident(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getIncident(id));
    }

    @GetMapping
    public ResponseEntity<List<IncidentResponse>> getAllIncidents() {
        return ResponseEntity.ok(incidentService.getAllIncidents());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncident(@PathVariable Long id) {
        incidentService.deleteIncident(id);
        return ResponseEntity.noContent().build();
    }

    // ---------------- TASKS ----------------

    @GetMapping("/{id}/tasks")
    public ResponseEntity<List<IncidentTaskResponse>> getTasks(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getTasks(id));
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<IncidentTaskResponse> addTask(
            @PathVariable Long id,
            @Valid @RequestBody IncidentTaskRequest request
    ) {
        IncidentTaskResponse created = incidentService.addTask(id, request);
        return ResponseEntity
                .created(URI.create("/api/incidents/" + id + "/tasks/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{incidentId}/tasks/{taskId}")
    public ResponseEntity<IncidentTaskResponse> updateTask(
            @PathVariable Long incidentId,
            @PathVariable Long taskId,
            @Valid @RequestBody IncidentTaskRequest request
    ) {
        return ResponseEntity.ok(incidentService.updateTask(incidentId, taskId, request));
    }

    @DeleteMapping("/{incidentId}/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long incidentId,
            @PathVariable Long taskId
    ) {
        incidentService.deleteTask(incidentId, taskId);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------------
    // UC-I2: Incident Workflow & Status
    // ----------------------------------------------------------------------

    @PostMapping("/{id}/status")
    public ResponseEntity<IncidentResponse> updateIncidentStatus(
            @PathVariable Long id,
            @Valid @RequestBody com.smartgrc.backend.app.incident.dto.UpdateIncidentStatusRequest request
    ) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(incidentService.updateIncidentStatus(id, request, currentUserId));
    }

    @GetMapping("/{id}/status-history")
    public ResponseEntity<List<IncidentStatusHistoryResponse>> getStatusHistory(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(incidentService.getStatusHistory(id));
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<IncidentResponse> reopenIncident(
            @PathVariable Long id,
            @RequestParam String reason
    ) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(incidentService.reopenIncident(id, reason, currentUserId));
    }

    // ----------------------------------------------------------------------
    // UC-I3: Root Cause & Lessons Learned
    // ----------------------------------------------------------------------

    @PostMapping("/{id}/root-cause")
    public ResponseEntity<RootCauseRecordResponse> createRootCauseRecord(
            @PathVariable Long id, @Valid @RequestBody RootCauseRecordRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        RootCauseRecordResponse created =
            incidentService.createRootCauseRecord(id, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/incidents/" + id + "/root-cause/" + created.getId()))
                .body(created);
    }

    @PutMapping("/root-cause/{recordId}")
    public ResponseEntity<com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse> updateRootCauseRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody com.smartgrc.backend.app.incident.dto.RootCauseRecordRequest request
    ) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(incidentService.updateRootCauseRecord(recordId, request, currentUserId));
    }

    @GetMapping("/{id}/root-cause")
    public ResponseEntity<com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse> getRootCauseRecord(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(incidentService.getRootCauseRecord(id));
    }

    @PostMapping("/{id}/lessons-learned")
    public ResponseEntity<LessonLearnedResponse> createLessonLearned(
            @PathVariable Long id,
            @Valid @RequestBody LessonLearnedRequest request
    ) {
        Long currentUserId = 1L; // TODO: Get from JWT
        LessonLearnedResponse created =
            incidentService.createLessonLearned(id, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/incidents/" + id + "/lessons-learned/" + created.getId()))
                .body(created);
    }

    @PutMapping("/lessons-learned/{lessonId}")
    public ResponseEntity<com.smartgrc.backend.app.incident.dto.LessonLearnedResponse> updateLessonLearned(
            @PathVariable Long lessonId,
            @Valid @RequestBody com.smartgrc.backend.app.incident.dto.LessonLearnedRequest request
    ) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(incidentService.updateLessonLearned(lessonId, request, currentUserId));
    }

    @DeleteMapping("/lessons-learned/{lessonId}")
    public ResponseEntity<Void> deleteLessonLearned(@PathVariable Long lessonId) {
        incidentService.deleteLessonLearned(lessonId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/lessons-learned")
    public ResponseEntity<List<com.smartgrc.backend.app.incident.dto.LessonLearnedResponse>> getLessonsLearned(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(incidentService.getLessonsLearned(id));
    }

    // ----------------------------------------------------------------------
    // UC-I4: Exceptions Lifecycle with Incident Context
    // ----------------------------------------------------------------------

    @PostMapping("/{id}/exceptions")
    public ResponseEntity<IncidentExceptionLinkResponse> linkExceptionToIncident(
            @PathVariable Long id,
            @Valid @RequestBody com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkRequest request
    ) {
        IncidentExceptionLinkResponse created =
            incidentService.linkExceptionToIncident(id, request);
        return ResponseEntity
                .created(URI.create("/api/incidents/" + id + "/exceptions/" + created.getId()))
                .body(created);
    }

    @DeleteMapping("/exceptions/{linkId}")
    public ResponseEntity<Void> unlinkExceptionFromIncident(@PathVariable Long linkId) {
        incidentService.unlinkExceptionFromIncident(linkId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/exceptions")
    public ResponseEntity<List<IncidentExceptionLinkResponse>> getIncidentExceptions(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(incidentService.getIncidentExceptions(id));
    }
}
