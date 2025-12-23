package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.audit.entity.*;
import com.smartgrc.backend.app.audit.repository.AuditEvidenceRepository;
import com.smartgrc.backend.app.audit.repository.AuditFindingRepository;
import com.smartgrc.backend.app.audit.repository.AuditRepository;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.compliance.repository.ComplianceRequirementRepository;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Order(6) // after users, standards, controls, policies, incidents, risks/compliance
public class AuditDataSeeder implements CommandLineRunner {

    private final AuditRepository auditRepository;
    private final AuditFindingRepository findingRepository;
    private final AuditEvidenceRepository evidenceRepository;

    private final UserRepository userRepository;
    private final ControlRepository controlRepository;
    private final ComplianceRequirementRepository complianceRequirementRepository;
    private final PolicyRepository policyRepository;
    private final RiskRepository riskRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (auditRepository.count() > 0) {
            System.out.println(">>> AuditDataSeeder: audits already exist, skipping seeding.");
            return;
        }

        System.out.println(">>> AuditDataSeeder: seeding sample audits, findings, and evidence...");

        // --- Resolve some reference entities (best-effort, all optional except users) ---

        User leadAuditor = userRepository.findByUsername("auditor").orElse(null);
        User grcAdmin    = userRepository.findByUsername("grc_admin").orElse(null);
        User riskManager = userRepository.findByUsername("risk_manager").orElse(null);

        if (leadAuditor == null || grcAdmin == null) {
            System.out.println(">>> AuditDataSeeder: required users (auditor / grc_admin) not found. Skipping.");
            return;
        }

        Optional<Control> anyControlOpt = controlRepository.findAll().stream().findFirst();
        Optional<ComplianceRequirement> anyCrOpt = complianceRequirementRepository.findAll().stream().findFirst();
        Optional<Policy> anyPolicyOpt = policyRepository.findAll().stream().findFirst();
        Optional<Risk> anyRiskOpt = riskRepository.findAll().stream().findFirst();

        Control sampleControl = anyControlOpt.orElse(null);
        ComplianceRequirement sampleCr = anyCrOpt.orElse(null);
        Policy samplePolicy = anyPolicyOpt.orElse(null);
        Risk sampleRisk = anyRiskOpt.orElse(null);

        // ----------------------------------------------------
        // AUDIT 1 – ISO 27001 Internal ISMS Audit (Major NC)
        // ----------------------------------------------------
        Audit audit1 = Audit.builder()
                .code("AUD-ISO27001-INT-2025-01")
                .title("Internal ISMS Audit – Q1 2025")
                .description("Internal ISO/IEC 27001:2022 audit of information security management system.")
                .type(AuditType.INTERNAL)
                .status(AuditStatus.IN_PROGRESS)
                .scope("Organization-wide ISMS scope including network, applications, and cloud services.")
                .objectives("Assess conformity with ISO 27001:2022, internal policies, and effectiveness of controls.")
                .criteria("ISO/IEC 27001:2022 clauses; internal ISMS policies and procedures.")
                .standard("ISO/IEC 27001:2022")
                .plannedStartDate(LocalDate.now().minusDays(10))
                .plannedEndDate(LocalDate.now().plusDays(5))
                .actualStartDate(LocalDate.now().minusDays(8))
                .actualEndDate(null)
                .leadAuditor(leadAuditor)
                .auditeeOwner(grcAdmin)
                .build();

        audit1 = auditRepository.save(audit1);

        // Major NC finding linked to a control / requirement / policy / risk (if available)
        AuditFinding f1 = AuditFinding.builder()
                .audit(audit1)
                .referenceCode("NC-001")
                .clauseRef("A.9.2.3")
                .type(NonconformityType.MAJOR)
                .status(FindingStatus.OPEN)
                .statement("User access reviews are not performed at least quarterly for critical systems.")
                .rootCause("Lack of formal ownership and scheduling for periodic access reviews.")
                .correctiveAction("Define and implement a quarterly access review process and responsibilities.")
                .correctiveActionPlan("Implement access review workflow in ITSM, assign owners, and train staff.")
                .targetClosureDate(LocalDate.now().plusDays(30))
                .actualClosureDate(null)
                .control(sampleControl)
                .complianceRequirement(sampleCr)
                .policy(samplePolicy)
                .risk(sampleRisk)
                .build();

        f1 = findingRepository.save(f1);

        AuditEvidence e1 = AuditEvidence.builder()
                .finding(f1)
                .title("Current user access listing – ERP")
                .description("Export of ERP user accounts and roles as of last month.")
                .evidenceType("DOCUMENT")
                .location("SharePoint:/ISMS/Evidence/ERP/AccessList_2025-01.xlsx")
                .receivedDate(LocalDate.now().minusDays(2))
                .providedBy(riskManager != null ? riskManager : grcAdmin)
                .build();
        evidenceRepository.save(e1);

        // ----------------------------------------------------
        // AUDIT 2 – External ISO Audit (Minor NC / Observation)
        // ----------------------------------------------------
        Audit audit2 = Audit.builder()
                .code("AUD-ISO27001-EXT-2025-01")
                .title("External ISO 27001 Surveillance Audit – 2025")
                .description("Certification body surveillance audit for ISO/IEC 27001:2022.")
                .type(AuditType.CERTIFICATION)
                .status(AuditStatus.PLANNED)
                .scope("ISMS certified scope as per Statement of Applicability.")
                .objectives("Maintain certification and confirm ongoing effectiveness of the ISMS.")
                .criteria("ISO/IEC 27001:2022, ISO/IEC 27002:2022, certification body requirements.")
                .standard("ISO/IEC 27001:2022")
                .plannedStartDate(LocalDate.now().plusDays(20))
                .plannedEndDate(LocalDate.now().plusDays(23))
                .actualStartDate(null)
                .actualEndDate(null)
                .leadAuditor(leadAuditor)
                .auditeeOwner(grcAdmin)
                .build();

        audit2 = auditRepository.save(audit2);

        AuditFinding f2 = AuditFinding.builder()
                .audit(audit2)
                .referenceCode("NC-002")
                .clauseRef("A.7.2.2")
                .type(NonconformityType.MINOR)
                .status(FindingStatus.OPEN)
                .statement("Some new joiner training records are missing sign-off for ISMS awareness module.")
                .rootCause("HR onboarding checklist not consistently followed.")
                .correctiveAction("Update and enforce onboarding checklist including mandatory ISMS training.")
                .correctiveActionPlan("Update HR SOP, communicate to HR team, monitor completion for 3 months.")
                .targetClosureDate(LocalDate.now().plusDays(45))
                .actualClosureDate(null)
                .control(sampleControl)
                .complianceRequirement(sampleCr)
                .policy(samplePolicy)
                .risk(sampleRisk)
                .build();
        findingRepository.save(f2);

        AuditFinding f3 = AuditFinding.builder()
                .audit(audit2)
                .referenceCode("OBS-001")
                .clauseRef("A.5.1")
                .type(NonconformityType.OBSERVATION)
                .status(FindingStatus.OPEN)
                .statement("Information security policy review is planned annually but last review was 14 months ago.")
                .rootCause("Review calendar not integrated with corporate governance calendar.")
                .correctiveAction("Align ISMS policy reviews with corporate governance and board calendar.")
                .correctiveActionPlan("Update ISMS schedule and communicate to policy owner.")
                .targetClosureDate(LocalDate.now().plusDays(60))
                .actualClosureDate(null)
                .control(sampleControl)
                .complianceRequirement(sampleCr)
                .policy(samplePolicy)
                .risk(sampleRisk)
                .build();
        findingRepository.save(f3);

        System.out.println(">>> AuditDataSeeder: seeding completed.");
    }
}
