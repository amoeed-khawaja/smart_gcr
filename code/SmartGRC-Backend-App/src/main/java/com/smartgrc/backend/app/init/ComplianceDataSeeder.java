package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.*;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * UC-M2, M3, M4, M5: Seeder for compliance assessment data.
 */
@Component
@RequiredArgsConstructor
public class ComplianceDataSeeder implements CommandLineRunner {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentItemRepository assessmentItemRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final EvidenceRepository evidenceRepository;
    private final EvidenceTagRepository evidenceTagRepository;
    private final AssessmentExceptionRepository exceptionRepository;
    private final ExceptionApprovalRepository approvalRepository;
    private final ExpiryAlertRepository alertRepository;
    private final ReportJobRepository reportJobRepository;
    private final ReportArtifactRepository artifactRepository;
    private final UserRepository userRepository;
    private final ProgramRepository programRepository;
    private final StandardRepository standardRepository;
    private final ControlRepository controlRepository;

    @Override
    public void run(String... args) {
        if (assessmentRepository.count() == 0) {
            System.out.println(">>> ComplianceDataSeeder: No assessments found, skipping seeder.");
            return;
        }

        System.out.println(">>> ComplianceDataSeeder: Starting...");

        User admin = userRepository.findByUsername("admin").orElse(null);
        User complianceOfficer = userRepository.findByUsername("compliance_officer").orElse(null);
        if (admin == null || complianceOfficer == null) {
            System.out.println(">>> ComplianceDataSeeder: Users not found, skipping.");
            return;
        }

        // UC-M3: Create evidence tags
        createEvidenceTags();

        // Get existing assessment
        List<Assessment> assessments = assessmentRepository.findAll();
        if (assessments.isEmpty()) {
            System.out.println(">>> ComplianceDataSeeder: No assessments found, skipping.");
            return;
        }

        Assessment assessment = assessments.get(0);
        List<AssessmentItem> items = assessmentItemRepository.findByAssessmentId(assessment.getId());
        if (items.isEmpty()) {
            System.out.println(">>> ComplianceDataSeeder: No assessment items found, skipping.");
            return;
        }

        AssessmentItem item1 = items.get(0);
        AssessmentItem item2 = items.size() > 1 ? items.get(1) : item1;

        // UC-M2: Create status history
        createStatusHistory(item1, admin);

        // UC-M3: Create evidence
        createEvidence(item1, item2, admin, complianceOfficer);

        // UC-M4: Create exceptions and approvals
        createExceptions(item1, item2, admin, complianceOfficer);

        // UC-M5: Create report jobs
        createReportJobs(admin, assessment);

        System.out.println(">>> ComplianceDataSeeder: Completed.");
    }

    private void createEvidenceTags() {
        if (evidenceTagRepository.count() > 0) {
            return;
        }

        EvidenceTag tag1 = EvidenceTag.builder()
                .name("Policy")
                .description("Policy document")
                .color("#FF5733")
                .build();
        evidenceTagRepository.save(tag1);

        EvidenceTag tag2 = EvidenceTag.builder()
                .name("Procedure")
                .description("Procedure document")
                .color("#33FF57")
                .build();
        evidenceTagRepository.save(tag2);

        EvidenceTag tag3 = EvidenceTag.builder()
                .name("Screenshot")
                .description("Screenshot evidence")
                .color("#3357FF")
                .build();
        evidenceTagRepository.save(tag3);

        EvidenceTag tag4 = EvidenceTag.builder()
                .name("Audit Log")
                .description("Audit log file")
                .color("#FF33F5")
                .build();
        evidenceTagRepository.save(tag4);

        System.out.println("  → Created evidence tags");
    }

    private void createStatusHistory(AssessmentItem item, User user) {
        if (statusHistoryRepository.findByAssessmentItemIdOrderByChangedAtDesc(item.getId()).size() > 0) {
            return;
        }

        StatusHistory history1 = StatusHistory.builder()
                .assessmentItem(item)
                .previousStatus(ComplianceLevel.NOT_ASSESSED)
                .newStatus(ComplianceLevel.FULLY_COMPLIANT)
                .rationale("Initial assessment completed - all controls in place")
                .changedBy(user)
                .changedAt(Instant.now().minus(Duration.ofDays(30)))
                .notes("Initial compliance check")
                .build();
        statusHistoryRepository.save(history1);

        StatusHistory history2 = StatusHistory.builder()
                .assessmentItem(item)
                .previousStatus(ComplianceLevel.FULLY_COMPLIANT)
                .newStatus(ComplianceLevel.PARTIALLY_COMPLIANT)
                .rationale("Control implementation partially complete")
                .changedBy(user)
                .changedAt(Instant.now().minus(Duration.ofDays(15)))
                .notes("Re-assessment after control update")
                .build();
        statusHistoryRepository.save(history2);

        System.out.println("  → Created status history records");
    }

    private void createEvidence(AssessmentItem item1, AssessmentItem item2, User user1, User user2) {
        if (evidenceRepository.count() > 0) {
            return;
        }

        List<EvidenceTag> tags = evidenceTagRepository.findAll();
        EvidenceTag policyTag = tags.stream().filter(t -> t.getName().equals("Policy")).findFirst().orElse(null);
        EvidenceTag screenshotTag = tags.stream().filter(t -> t.getName().equals("Screenshot")).findFirst().orElse(null);

        Evidence evidence1 = Evidence.builder()
                .assessmentItem(item1)
                .name("Access Control Policy")
                .description("Documented access control policy")
                .evidenceType(EvidenceType.URL)
                .url("https://company.com/policies/access-control")
                .urlReachable(true)
                .uploadedBy(user1)
                .uploadedAt(Instant.now().minus(Duration.ofDays(20)))
                .tags(policyTag != null ? java.util.Set.of(policyTag) : java.util.Set.of())
                .isValidated(true)
                .build();
        evidenceRepository.save(evidence1);

        Evidence evidence2 = Evidence.builder()
                .assessmentItem(item2)
                .name("Security Configuration Screenshot")
                .description("Screenshot of security settings")
                .evidenceType(EvidenceType.SCREENSHOT)
                .fileName("security-config.png")
                .filePath("/evidence/security-config.png")
                .fileType("image/png")
                .fileSize(245760L)
                .uploadedBy(user2)
                .uploadedAt(Instant.now().minus(Duration.ofDays(10)))
                .tags(screenshotTag != null ? new HashSet<>(List.of(screenshotTag)) : new HashSet<>())
                .isValidated(true)
                .build();
        evidenceRepository.save(evidence2);

        System.out.println("  → Created evidence records");
    }

    private void createExceptions(AssessmentItem item1, AssessmentItem item2, User admin, User complianceOfficer) {
        if (exceptionRepository.count() > 0) {
            return;
        }

        AssessmentException exception1 = AssessmentException.builder()
                .assessmentItem(item1)
                .title("Temporary Access Exception")
                .justification("Legacy system requires exception until migration complete")
                .mitigationPlan("Complete system migration by Q2 2025")
                .targetDate(LocalDate.now().plusMonths(6))
                .expiryDate(LocalDate.now().plusMonths(6))
                .status(ExceptionStatus.OPEN)
                .build();
        exception1 = exceptionRepository.save(exception1);

        // Create approval for exception1
        ExceptionApproval approval1 = ExceptionApproval.builder()
                .exception(exception1)
                .approvalStatus(ApprovalStatus.APPROVED)
                .approver(admin)
                .approvedAt(Instant.now().minus(Duration.ofDays(5)))
                .comments("Approved with conditions - must complete migration by expiry date")
                .build();
        approvalRepository.save(approval1);

        AssessmentException exception2 = AssessmentException.builder()
                .assessmentItem(item2)
                .title("Third-Party Service Exception")
                .justification("Third-party service does not meet all requirements but is acceptable risk")
                .mitigationPlan("Implement compensating controls")
                .targetDate(LocalDate.now().plusMonths(3))
                .expiryDate(LocalDate.now().plusMonths(3))
                .status(ExceptionStatus.OPEN)
                .build();
        exception2 = exceptionRepository.save(exception2);

        // Create expiring alert for exception2
        ExpiryAlert alert1 = ExpiryAlert.builder()
                .exception(exception2)
                .alertType(AlertType.EXPIRING_SOON)
                .alertDate(LocalDate.now().minusDays(5))
                .expiryDate(exception2.getExpiryDate())
                .isAcknowledged(false)
                .message("Exception expiring in 3 months - review required")
                .build();
        alertRepository.save(alert1);

        System.out.println("  → Created exceptions, approvals, and alerts");
    }

    private void createReportJobs(User user, Assessment assessment) {
        if (reportJobRepository.count() > 0) {
            return;
        }

        ReportJob job1 = ReportJob.builder()
                .name("Q1 2025 Compliance Posture Report")
                .reportType(ReportType.COMPLIANCE_POSTURE)
                .programId(assessment.getProgram() != null ? assessment.getProgram().getId() : null)
                .standardId(assessment.getStandard() != null ? assessment.getStandard().getId() : null)
                .status(JobStatus.COMPLETED)
                .requestedBy(user)
                .requestedAt(Instant.now().minus(Duration.ofDays(7)))
                .completedAt(Instant.now().minus(Duration.ofDays(6)))
                .build();
        job1 = reportJobRepository.save(job1);

        // Create artifact for job1
        ReportArtifact artifact1 = ReportArtifact.builder()
                .reportJob(job1)
                .fileFormat(FileFormat.PDF)
                .filePath("reports/q1_2025_compliance_posture.pdf")
                .fileName("q1_2025_compliance_posture.pdf")
                .fileSize(1024000L)
                .generatedAt(Instant.now().minus(Duration.ofDays(6)))
                .mimeType("application/pdf")
                .build();
        artifactRepository.save(artifact1);

        ReportJob job2 = ReportJob.builder()
                .name("Gap Analysis - ISO 27001")
                .reportType(ReportType.GAP_ANALYSIS)
                .standardId(assessment.getStandard() != null ? assessment.getStandard().getId() : null)
                .status(JobStatus.PENDING)
                .requestedBy(user)
                .requestedAt(Instant.now().minus(Duration.ofDays(2)))
                .build();
        reportJobRepository.save(job2);

        System.out.println("  → Created report jobs");
    }
}

