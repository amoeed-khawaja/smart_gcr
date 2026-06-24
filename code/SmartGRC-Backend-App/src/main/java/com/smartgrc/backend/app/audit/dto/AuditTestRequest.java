package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.TestResult;
import lombok.Data;

/**
 * UC-U3: Request for creating/updating audit test.
 */
@Data
public class AuditTestRequest {
    private String testName;
    private String testProcedure;
    private Integer sampleSize; // UC-U1: Sample size
    private TestResult testResult; // PASS, FAIL, PARTIAL
    private String testResultDetails;
    private String evidence;
    private Boolean evidenceUnavailable; // UC-U3: Evidence unavailable
    private String followUpNotes; // UC-U3: Follow-up notes
}

