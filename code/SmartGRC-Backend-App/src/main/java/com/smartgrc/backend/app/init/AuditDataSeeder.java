package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.audit.entity.*;
import com.smartgrc.backend.app.audit.repository.*;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;

/**
 * UC-U1, UC-U2, UC-U3, UC-U4, UC-U5: Comprehensive audit data seeder.
 */
@Component
@RequiredArgsConstructor
@Order(6) // After risks and compliance
public class AuditDataSeeder implements CommandLineRunner {

    private final AuditEngagementRepository engagementRepository;
    private final AuditRepository auditRepository;
    private final AuditControlRepository auditControlRepository;
    private final AuditTestRepository auditTestRepository;
    private final AuditFindingRepository findingRepository;
    private final ActionItemRepository actionItemRepository;
    private final ActionStatusHistoryRepository actionStatusHistoryRepository;
    private final AuditReportRepository auditReportRepository;
    private final UserRepository userRepository;
    private final ProgramRepository programRepository;
    private final StandardRepository standardRepository;
    private final ControlRepository controlRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (auditRepository.count() > 0) {
            System.out.println(">>> AuditDataSeeder: audits already exist, skipping.");
            return;
        }

        System.out.println(">>> AuditDataSeeder: seeding comprehensive audit data...");

        // Get required entities
        User admin = userRepository.findByUsername("admin")
                .orElseThrow(() -> new RuntimeException("Admin user not found. Run UserDataSeeder first."));

        List<Program> programs = programRepository.findAll();
        Program ismsProgram = findProgram(programs, "Information Security Management System (ISMS)");

        List<Standard> standards = standardRepository.findAll();
        Standard iso27001 = findStandard(standards, "ISO/IEC 27001");

        // Check if required entities exist
        if (ismsProgram == null) {
            System.out.println(">>> AuditDataSeeder: ISMS Program not found. Please run ProgramDataSeeder first.");
            return;
        }
        if (iso27001 == null) {
            System.out.println(">>> AuditDataSeeder: ISO/IEC 27001 Standard not found. Please run StandardDataSeeder first.");
            return;
        }

        List<Control> controls = controlRepository.findAll();
        Control ctrlAc01 = findControl(controls, "CTRL-AC-01");
        Control ctrlNet01 = findControl(controls, "CTRL-NET-01");
        Control ctrlSec01 = findControl(controls, "CTRL-SEC-01");

        // Check if required controls exist
        if (ctrlAc01 == null || ctrlNet01 == null || ctrlSec01 == null) {
            System.out.println(">>> AuditDataSeeder: Required controls not found. Please run ControlDataSeeder first.");
            System.out.println("    Missing controls: " +
                    (ctrlAc01 == null ? "CTRL-AC-01 " : "") +
                    (ctrlNet01 == null ? "CTRL-NET-01 " : "") +
                    (ctrlSec01 == null ? "CTRL-SEC-01 " : ""));
            return;
        }

        // UC-U2: Create Audit Engagement
        AuditEngagement engagement1 = AuditEngagement.builder()
                .name("Q1 2024 ISMS Internal Audit")
                .description("Quarterly internal audit of ISMS controls")
                .status(EngagementStatus.IN_PROGRESS)
                .program(ismsProgram)
                .standard(iso27001)
                .scopeDescription("Full scope ISMS audit covering access controls, network security, and security operations")
                .owner(admin)
                .plannedStartDate(LocalDate.now().minusMonths(1))
                .plannedEndDate(LocalDate.now().plusDays(7))
                .actualStartDate(LocalDate.now().minusMonths(1))
                .teamMembers(new HashSet<>())
                .inScopeControls(new HashSet<>())
                .build();
        engagement1.getTeamMembers().add(admin);
        engagement1.getInScopeControls().add(ctrlAc01);
        engagement1.getInScopeControls().add(ctrlNet01);
        engagement1.getInScopeControls().add(ctrlSec01);
        engagement1.setCreatedBy(admin.getId());
        engagement1 = engagementRepository.save(engagement1);

        // UC-U1: Create Audit linked to engagement
        Audit audit1 = Audit.builder()
                .code("AUD-2024-001")
                .title("Q1 2024 ISMS Internal Audit")
                .description("Internal audit of ISMS controls")
                .type(AuditType.INTERNAL)
                .status(AuditStatus.IN_PROGRESS)
                .scope("ISMS controls - Access Control, Network Security, Security Operations")
                .objectives("Verify effectiveness of ISMS controls")
                .criteria("ISO/IEC 27001:2022")
                .standard("ISO/IEC 27001")
                .plannedStartDate(LocalDate.now().minusMonths(1))
                .plannedEndDate(LocalDate.now().plusDays(7))
                .actualStartDate(LocalDate.now().minusMonths(1))
                .leadAuditor(admin)
                .auditeeOwner(admin)
                .teamMembers(new HashSet<>())
                .findings(new HashSet<>())
                .auditControls(new HashSet<>())
                .isLocked(false)
                .build();
        audit1.getTeamMembers().add(admin);
        audit1.setEngagement(engagement1);
        audit1.setCreatedBy(admin.getId());
        audit1 = auditRepository.save(audit1);

        // Link engagement to audit
        engagement1.setAudit(audit1);
        engagementRepository.save(engagement1);

        // UC-U1: Add controls to audit
        AuditControl auditControl1 = AuditControl.builder()
                .audit(audit1)
                .control(ctrlAc01)
                .testObjective("Verify access control procedures are implemented and effective")
                .isInScope(true)
                .build();
        auditControl1.setCreatedBy(admin.getId());
        auditControl1 = auditControlRepository.save(auditControl1);

        AuditControl auditControl2 = AuditControl.builder()
                .audit(audit1)
                .control(ctrlNet01)
                .testObjective("Verify network security controls are properly configured")
                .isInScope(true)
                .build();
        auditControl2.setCreatedBy(admin.getId());
        auditControl2 = auditControlRepository.save(auditControl2);

        // UC-U3: Create audit tests
        AuditTest test1 = AuditTest.builder()
                .auditControl(auditControl1)
                .testName("Access Control Review")
                .testProcedure("Review access control logs, verify user access rights, test access control procedures")
                .sampleSize(50)
                .testResult(TestResult.PASS)
                .testResultDetails("All tested access controls are functioning correctly")
                .evidence("Access logs, user access matrix, test results")
                .evidenceUnavailable(false)
                .testedBy(admin)
                .testedAt(Instant.now().minus(5, ChronoUnit.DAYS))
                .build();
        test1.setCreatedBy(admin.getId());
        test1 = auditTestRepository.save(test1);

        AuditTest test2 = AuditTest.builder()
                .auditControl(auditControl2)
                .testName("Network Security Configuration Review")
                .testProcedure("Review firewall rules, network segmentation, and security configurations")
                .sampleSize(25)
                .testResult(TestResult.PARTIAL)
                .testResultDetails("Most controls are effective, but some firewall rules need review")
                .evidence("Firewall configuration, network diagrams")
                .evidenceUnavailable(false)
                .testedBy(admin)
                .testedAt(Instant.now().minus(3, ChronoUnit.DAYS))
                .build();
        test2.setCreatedBy(admin.getId());
        test2 = auditTestRepository.save(test2);

        // UC-U1, UC-U3: Create findings with severity
        AuditFinding finding1 = AuditFinding.builder()
                .audit(audit1)
                .referenceCode("AUD-2024-001-F001")
                .clauseRef("A.9.2.3")
                .type(NonconformityType.MINOR)
                .severity(FindingSeverity.MEDIUM)
                .status(FindingStatus.OPEN)
                .statement("Some firewall rules are not properly documented")
                .rootCause("Lack of documentation process for firewall rule changes")
                .correctiveAction("Document all firewall rules and establish change management process")
                .correctiveActionPlan("1. Document existing rules 2. Establish change process 3. Train staff")
                .recommendation("Implement automated firewall rule documentation tool")
                .targetClosureDate(LocalDate.now().plusMonths(1))
                .control(ctrlNet01)
                .auditTest(test2)
                .build();
        finding1.setCreatedBy(admin.getId());
        finding1 = findingRepository.save(finding1);

        AuditFinding finding2 = AuditFinding.builder()
                .audit(audit1)
                .referenceCode("AUD-2024-001-F002")
                .clauseRef("A.9.4.2")
                .type(NonconformityType.MAJOR)
                .severity(FindingSeverity.HIGH)
                .status(FindingStatus.OPEN)
                .statement("Access control review process not followed consistently")
                .rootCause("Lack of awareness and training on access control procedures")
                .correctiveAction("Conduct training and establish regular review schedule")
                .correctiveActionPlan("1. Schedule training 2. Establish quarterly review process 3. Assign owner")
                .recommendation("Automate access control reviews using identity management system")
                .targetClosureDate(LocalDate.now().plusMonths(2))
                .control(ctrlAc01)
                .build();
        finding2.setCreatedBy(admin.getId());
        finding2 = findingRepository.save(finding2);

        // UC-U4: Create action items
        ActionItem action1 = ActionItem.builder()
                .finding(finding1)
                .title("Document Firewall Rules")
                .description("Document all existing firewall rules and establish change management process")
                .status(ActionStatus.IN_PROGRESS)
                .owner(admin)
                .dueDate(LocalDate.now().plusMonths(1))
                .progressPercentage(30)
                .progressNotes("Started documentation, 30% complete")
                .requiresVerification(true)
                .build();
        action1.setCreatedBy(admin.getId());
        action1 = actionItemRepository.save(action1);

        // Record status history
        ActionStatusHistory history1 = ActionStatusHistory.builder()
                .actionItem(action1)
                .newStatus(ActionStatus.IN_PROGRESS)
                .newProgress(30)
                .notes("Action item created and work started")
                .changedBy(admin)
                .changedAt(Instant.now().minus(2, ChronoUnit.DAYS))
                .build();
        actionStatusHistoryRepository.save(history1);

        ActionItem action2 = ActionItem.builder()
                .finding(finding2)
                .title("Access Control Training and Review Process")
                .description("Conduct training on access control procedures and establish quarterly review schedule")
                .status(ActionStatus.OPEN)
                .owner(admin)
                .dueDate(LocalDate.now().plusMonths(2))
                .progressPercentage(0)
                .requiresVerification(true)
                .build();
        action2.setCreatedBy(admin.getId());
        action2 = actionItemRepository.save(action2);

        // UC-U5: Create audit report
        AuditReport report1 = AuditReport.builder()
                .audit(audit1)
                .name("Q1 2024 ISMS Internal Audit Report")
                .reportType(ReportType.DETAILED)
                .status(ReportStatus.DRAFT)
                .summary("Internal audit of ISMS controls identified 2 findings requiring corrective action")
                .generatedBy(admin)
                .generatedAt(Instant.now())
                .build();
        report1.setCreatedBy(admin.getId());
        report1 = auditReportRepository.save(report1);

        System.out.println(">>> AuditDataSeeder: completed seeding audit data.");
        System.out.println("    - Created 1 engagement");
        System.out.println("    - Created 1 audit");
        System.out.println("    - Created 2 audit controls");
        System.out.println("    - Created 2 audit tests");
        System.out.println("    - Created 2 findings");
        System.out.println("    - Created 2 action items");
        System.out.println("    - Created 1 audit report");
    }

    private Program findProgram(List<Program> programs, String name) {
        return programs.stream()
                .filter(p -> name.equals(p.getName()))
                .findFirst()
                .orElse(null);
    }

    private Standard findStandard(List<Standard> standards, String name) {
        return standards.stream()
                .filter(s -> name.equals(s.getName()))
                .findFirst()
                .orElse(null);
    }

    private Control findControl(List<Control> controls, String code) {
        return controls.stream()
                .filter(c -> code.equals(c.getCode()))
                .findFirst()
                .orElse(null);
    }
}
