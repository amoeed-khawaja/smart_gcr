package com.smartgrc.backend.app.assessment.controller;

import com.smartgrc.backend.app.assessment.dto.*;
import com.smartgrc.backend.app.assessment.service.AssessmentService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
@CrossOrigin
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final AuthorizationService authorizationService;

    // ----------------------------------------------------------------------
    //  CREATE
    // ----------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> create(@RequestBody AssessmentCreateRequest request,
                                    HttpServletRequest httpRequest) {

        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentResponse response = assessmentService.create(request, user.getId());
        return ResponseEntity.ok(response);
    }

    // ----------------------------------------------------------------------
    //  UPDATE METADATA
    // ----------------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody AssessmentUpdateRequest request,
                                    HttpServletRequest httpRequest) {

        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentResponse response = assessmentService.update(id, request, user.getId());
        return ResponseEntity.ok(response);
    }

    // ----------------------------------------------------------------------
    //  UPDATE ITEMS
    // ----------------------------------------------------------------------
    @PutMapping("/{id}/items")
    public ResponseEntity<?> updateItems(@PathVariable Long id,
                                         @RequestBody List<AssessmentItemUpdateRequest> items,
                                         HttpServletRequest httpRequest) {

        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentResponse response = assessmentService.updateItems(id, items);
        return ResponseEntity.ok(response);
    }

    // ----------------------------------------------------------------------
    //  CREATE EXCEPTION
    // ----------------------------------------------------------------------
    @PostMapping("/items/{itemId}/exceptions")
    public ResponseEntity<?> createException(@PathVariable Long itemId,
                                             @RequestBody AssessmentExceptionRequest request,
                                             HttpServletRequest httpRequest) {

        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentExceptionResponse response =
                assessmentService.createException(itemId, request, user.getId());
        return ResponseEntity.ok(response);
    }

    // ----------------------------------------------------------------------
    //  READ-ONLY
    // ----------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<AssessmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getById(id));
    }

    @GetMapping("/program/{programId}")
    public ResponseEntity<List<AssessmentResponse>> getByProgram(@PathVariable Long programId) {
        return ResponseEntity.ok(assessmentService.getByProgram(programId));
    }

    @GetMapping("/program/{programId}/standard/{standardId}")
    public ResponseEntity<List<AssessmentResponse>> getByProgramAndStandard(@PathVariable Long programId,
                                                                            @PathVariable Long standardId) {
        return ResponseEntity.ok(assessmentService.getByProgramAndStandard(programId, standardId));
    }

    // ----------------------------------------------------------------------
    // UC-M1: Finalize and Reopen Assessment
    // ----------------------------------------------------------------------
    @PostMapping("/{id}/finalize")
    public ResponseEntity<?> finalizeAssessment(@PathVariable Long id,
                                                HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentResponse response = assessmentService.finalizeAssessment(id, user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<?> reopenAssessment(@PathVariable Long id,
                                               HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentResponse response = assessmentService.reopenAssessment(id, user.getId());
        return ResponseEntity.ok(response);
    }

    // ----------------------------------------------------------------------
    // UC-M1: Compliance Summary Report
    // ----------------------------------------------------------------------
    @GetMapping("/{id}/summary")
    public ResponseEntity<com.smartgrc.backend.app.assessment.dto.ComplianceSummaryResponse> getComplianceSummary(
            @PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getComplianceSummary(id));
    }

    // ----------------------------------------------------------------------
    // UC-M2: Bulk Update and Status History
    // ----------------------------------------------------------------------
    @PostMapping("/{id}/items/bulk-update")
    public ResponseEntity<?> bulkUpdateItems(@PathVariable Long id,
                                             @RequestBody com.smartgrc.backend.app.assessment.dto.BulkUpdateRequest request,
                                             HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        request.setAssessmentId(id);
        AssessmentResponse response = assessmentService.bulkUpdateItems(id, request, user.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/items/{itemId}/status-history")
    public ResponseEntity<List<com.smartgrc.backend.app.assessment.dto.StatusHistoryResponse>> getStatusHistory(
            @PathVariable Long itemId) {
        return ResponseEntity.ok(assessmentService.getStatusHistory(itemId));
    }
}
