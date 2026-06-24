package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.TestResult;
import com.smartgrc.backend.app.audit.entity.TestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-U3: Response for audit test.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditTestResponse {
    private Long id;
    private Long auditControlId;
    private Long controlId;
    private String controlCode;
    private String controlName;

    private String testName;
    private String testProcedure;
    private Integer sampleSize; // UC-U1: Sample size
    private TestResult testResult; // PASS, FAIL, PARTIAL
    private String testResultDetails;
    private String evidence;
    private TestStatus testStatus; // UC-U3: Test status

    private Boolean evidenceUnavailable; // UC-U3: Evidence unavailable
    private String followUpNotes; // UC-U3: Follow-up notes

    private Long testedById;
    private String testedByUsername;
    private Instant testedAt;

    private Instant createdAt;
    private Instant updatedAt;
}

