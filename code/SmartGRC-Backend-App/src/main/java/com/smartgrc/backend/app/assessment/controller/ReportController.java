package com.smartgrc.backend.app.assessment.controller;

import com.smartgrc.backend.app.assessment.dto.ReportGenerationRequest;
import com.smartgrc.backend.app.assessment.entity.ReportJob;
import com.smartgrc.backend.app.assessment.service.ReportService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-M5: Controller for compliance report generation.
 */
@RestController
@RequestMapping("/api/assessments/reports")
@CrossOrigin
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final AuthorizationService authorizationService;

    @PostMapping("/generate")
    public ResponseEntity<?> generateReport(@RequestBody ReportGenerationRequest request,
                                            HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")
                && !authorizationService.hasRole(user, "ROLE_AUDITOR")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN, COMPLIANCE_OFFICER, or AUDITOR required");
        }

        ReportJob job = reportService.generateReport(request, user.getId());
        return ResponseEntity.ok(job);
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<ReportJob> getReportJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(reportService.getReportJob(jobId));
    }

    @GetMapping("/jobs/user/{userId}")
    public ResponseEntity<List<ReportJob>> getReportJobsByUser(@PathVariable Long userId,
                                                                HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(null);
        }
        // Only allow users to see their own reports, or admins to see all
        if (!user.getId().equals(userId) && !authorizationService.hasRole(user, "ROLE_ADMIN")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(reportService.getReportJobsByUser(userId));
    }

    @GetMapping("/jobs/{jobId}/download")
    public ResponseEntity<byte[]> downloadReportArtifact(@PathVariable Long jobId,
                                                         HttpServletRequest httpRequest) {
        User user = authorizationService.getUserFromRequest(httpRequest).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")
                && !authorizationService.hasRole(user, "ROLE_COMPLIANCE_OFFICER")
                && !authorizationService.hasRole(user, "ROLE_AUDITOR")) {
            return ResponseEntity.status(403).build();
        }

        try {
            byte[] fileContent = reportService.downloadReportArtifact(jobId);
            ReportJob job = reportService.getReportJob(jobId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", job.getArtifact().getFileName());
            headers.setContentLength(fileContent.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}

