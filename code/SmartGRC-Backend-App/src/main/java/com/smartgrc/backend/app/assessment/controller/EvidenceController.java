package com.smartgrc.backend.app.assessment.controller;

import com.smartgrc.backend.app.assessment.dto.EvidenceRequest;
import com.smartgrc.backend.app.assessment.dto.EvidenceResponse;
import com.smartgrc.backend.app.assessment.dto.EvidenceTagResponse;
import com.smartgrc.backend.app.assessment.service.EvidenceService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-M3: Controller for evidence management.
 */
@RestController
@RequestMapping("/api/assessments")
@CrossOrigin
@RequiredArgsConstructor
public class EvidenceController {

    private final EvidenceService evidenceService;
    private final AuthorizationService authorizationService;

    // ----------------------------------------------------------------------
    // Evidence CRUD
    // ----------------------------------------------------------------------
    @PostMapping("/items/{itemId}/evidence")
    public ResponseEntity<?> createEvidence(@PathVariable Long itemId,
                                            @RequestBody EvidenceRequest request,
                                            HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        EvidenceResponse response = evidenceService.createEvidence(itemId, request, user.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/evidence/{evidenceId}")
    public ResponseEntity<?> updateEvidence(@PathVariable Long evidenceId,
                                            @RequestBody EvidenceRequest request,
                                            HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        EvidenceResponse response = evidenceService.updateEvidence(evidenceId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/evidence/{evidenceId}")
    public ResponseEntity<?> deleteEvidence(@PathVariable Long evidenceId,
                                            HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        evidenceService.deleteEvidence(evidenceId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/items/{itemId}/evidence")
    public ResponseEntity<List<EvidenceResponse>> getEvidenceByItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(evidenceService.getEvidenceByItem(itemId));
    }

    @GetMapping("/evidence/{evidenceId}")
    public ResponseEntity<EvidenceResponse> getEvidenceById(@PathVariable Long evidenceId) {
        return ResponseEntity.ok(evidenceService.getEvidenceById(evidenceId));
    }

    // ----------------------------------------------------------------------
    // Evidence Tags
    // ----------------------------------------------------------------------
    @PostMapping("/evidence/tags")
    public ResponseEntity<?> createTag(@RequestBody EvidenceTagRequest request,
                                       HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        EvidenceTagResponse response = evidenceService.createTag(
                request.getName(), request.getDescription(), request.getColor());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/evidence/tags")
    public ResponseEntity<List<EvidenceTagResponse>> getAllTags() {
        return ResponseEntity.ok(evidenceService.getAllTags());
    }

    @GetMapping("/evidence/tags/{tagId}")
    public ResponseEntity<EvidenceTagResponse> getTagById(@PathVariable Long tagId) {
        return ResponseEntity.ok(evidenceService.getTagById(tagId));
    }

    // DTO for tag creation request
    private static class EvidenceTagRequest {
        private String name;
        private String description;
        private String color;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
    }
}

