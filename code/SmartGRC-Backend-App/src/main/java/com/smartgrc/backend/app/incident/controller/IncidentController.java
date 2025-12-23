package com.smartgrc.backend.app.incident.controller;

import com.smartgrc.backend.app.incident.dto.IncidentRequest;
import com.smartgrc.backend.app.incident.dto.IncidentResponse;
import com.smartgrc.backend.app.incident.dto.IncidentTaskRequest;
import com.smartgrc.backend.app.incident.dto.IncidentTaskResponse;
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
}
