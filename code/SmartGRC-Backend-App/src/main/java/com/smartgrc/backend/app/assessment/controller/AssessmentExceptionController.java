package com.smartgrc.backend.app.assessment.controller;

import com.smartgrc.backend.app.assessment.dto.AssessmentExceptionResponse;
import com.smartgrc.backend.app.assessment.dto.ExceptionApprovalRequest;
import com.smartgrc.backend.app.assessment.dto.ExceptionExtendRequest;
import com.smartgrc.backend.app.assessment.dto.ExpiryAlertResponse;
import com.smartgrc.backend.app.assessment.service.ExceptionManagementService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-M4: Controller for exception management.
 */
@RestController
@RequestMapping("/api/assessments/exceptions")
@CrossOrigin
@RequiredArgsConstructor
public class AssessmentExceptionController {

    private final ExceptionManagementService exceptionService;
    private final AuthorizationService authorizationService;

    @PostMapping("/{exceptionId}/extend")
    public ResponseEntity<?> extendException(@PathVariable Long exceptionId,
                                             @RequestBody ExceptionExtendRequest request,
                                             HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        AssessmentExceptionResponse response = exceptionService.extendException(exceptionId, request, user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{exceptionId}/renew")
    public ResponseEntity<?> renewException(@PathVariable Long exceptionId,
                                            @RequestBody ExceptionExtendRequest request,
                                            HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        AssessmentExceptionResponse response = exceptionService.renewException(exceptionId, request, user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{exceptionId}/revoke")
    public ResponseEntity<?> revokeException(@PathVariable Long exceptionId,
                                              @RequestBody RevokeRequest request,
                                              HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        AssessmentExceptionResponse response = exceptionService.revokeException(
                exceptionId, request.getReason(), user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{exceptionId}/submit-approval")
    public ResponseEntity<?> submitForApproval(@PathVariable Long exceptionId,
                                                @RequestBody SubmitApprovalRequest request,
                                                HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        AssessmentExceptionResponse response = exceptionService.submitForApproval(
                exceptionId, request.getApproverId(), user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{exceptionId}/approve")
    public ResponseEntity<?> approveException(@PathVariable Long exceptionId,
                                               @RequestBody ExceptionApprovalRequest request,
                                               HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN or COMPLIANCE_OFFICER required");
        }

        AssessmentExceptionResponse response = exceptionService.approveException(exceptionId, request, user.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<AssessmentExceptionResponse>> getExpiringExceptions(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(exceptionService.getExpiringExceptions(days));
    }

    @GetMapping("/{exceptionId}/alerts")
    public ResponseEntity<List<ExpiryAlertResponse>> getExpiryAlerts(@PathVariable Long exceptionId) {
        return ResponseEntity.ok(exceptionService.getExpiryAlerts(exceptionId));
    }

    @PostMapping("/alerts/{alertId}/acknowledge")
    public ResponseEntity<?> acknowledgeAlert(@PathVariable Long alertId,
                                              HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }

        exceptionService.acknowledgeAlert(alertId, user.getId());
        return ResponseEntity.ok().build();
    }

    // DTOs for requests
    private static class RevokeRequest {
        private String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    private static class SubmitApprovalRequest {
        private Long approverId;
        public Long getApproverId() { return approverId; }
        public void setApproverId(Long approverId) { this.approverId = approverId; }
    }
}

