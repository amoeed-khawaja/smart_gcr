package com.smartgrc.backend.app.assessment.controller;

import com.smartgrc.backend.app.assessment.dto.ControlAssessmentDetailResponse;
import com.smartgrc.backend.app.assessment.dto.ControlAssessmentSummaryResponse;
import com.smartgrc.backend.app.assessment.dto.CreateControlAssessmentRequest;
import com.smartgrc.backend.app.assessment.dto.UpdateControlAssessmentItemRequest;
import com.smartgrc.backend.app.assessment.entity.ControlAssessmentStatus;
import com.smartgrc.backend.app.assessment.service.ControlAssessmentService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments/controls")
@CrossOrigin
@RequiredArgsConstructor
public class ControlAssessmentController {

    private final ControlAssessmentService service;
    private final AuthorizationService authorizationService;

    // ---------------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateControlAssessmentRequest request,
                                    HttpServletRequest httpRequest) {

        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        // You can make this stricter if you like (e.g. ROLE_ADMIN, ROLE_COMPLIANCE)
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE required");
        }

        ControlAssessmentDetailResponse response =
                service.create(request, user.getId());

        return ResponseEntity.ok(response);
    }

    // ---------------------------------------------------------------------
    // GET DETAIL
    // ---------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<ControlAssessmentDetailResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    // ---------------------------------------------------------------------
    // LIST
    // ---------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<ControlAssessmentSummaryResponse>> list(
            @RequestParam(required = false) Long programId,
            @RequestParam(required = false) Long standardId,
            @RequestParam(required = false) ControlAssessmentStatus status
    ) {
        return ResponseEntity.ok(service.list(programId, standardId, status));
    }

    // ---------------------------------------------------------------------
    // UPDATE ITEM
    // ---------------------------------------------------------------------
    @PutMapping("/{assessmentId}/items/{itemId}")
    public ResponseEntity<?> updateItem(@PathVariable Long assessmentId,
                                        @PathVariable Long itemId,
                                        @RequestBody UpdateControlAssessmentItemRequest request,
                                        HttpServletRequest httpRequest) {

        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE required");
        }

        ControlAssessmentDetailResponse response =
                service.updateItem(assessmentId, itemId, request, user.getId());

        return ResponseEntity.ok(response);
    }
}
