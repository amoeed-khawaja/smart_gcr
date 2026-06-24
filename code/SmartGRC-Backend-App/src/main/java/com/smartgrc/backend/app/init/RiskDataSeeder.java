package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlImplementation;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.risk.entity.*;
import com.smartgrc.backend.app.risk.repository.RiskLinkRepository;
import com.smartgrc.backend.app.risk.repository.RiskMitigationRepository;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.risk.repository.RiskReviewRepository;
import com.smartgrc.backend.app.risk.repository.RiskCategoryRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * UC-R1 & UC-R2: Comprehensive risk data seeder with full lifecycle examples.
 */
@Component
@RequiredArgsConstructor
@Order(5) // After controls and programs
public class RiskDataSeeder implements CommandLineRunner {

    private final RiskRepository riskRepository;
    private final RiskLinkRepository linkRepository;
    private final RiskMitigationRepository mitigationRepository;
    private final RiskReviewRepository reviewRepository;
    private final RiskCategoryRepository riskCategoryRepository;
    private final UserRepository userRepository;
    private final ControlRepository controlRepository;
    private final StandardRepository standardRepository;

    @Override
    @Transactional
    public void run(String... args) {
        // Check if seed data already exists
        long existingCount = riskRepository.count();
        if (existingCount > 0) {
            // Check if our seed data already exists
            boolean hasSeedData = riskRepository.findByCode("RISK-001").isPresent();
            if (hasSeedData) {
                System.out.println(">>> RiskDataSeeder: seed data already exists, skipping.");
                return;
            } else {
                // Clear existing data to reseed
                System.out.println(">>> RiskDataSeeder: clearing existing data to reseed...");
                riskRepository.deleteAll();
                riskCategoryRepository.deleteAll();
            }
        }

        System.out.println(">>> RiskDataSeeder: seeding comprehensive risk data...");

        // Always create risk categories first to ensure they exist
        RiskCategory operationalCategory = riskCategoryRepository.findByTitle("Operational Risk")
                .orElseGet(() -> {
                    RiskCategory cat = RiskCategory.builder()
                            .title("Operational Risk")
                            .summary("Risks related to day-to-day business operations")
                            .build();
                    return riskCategoryRepository.save(cat);
                });

        RiskCategory strategicCategory = riskCategoryRepository.findByTitle("Strategic Risk")
                .orElseGet(() -> {
                    RiskCategory cat = RiskCategory.builder()
                            .title("Strategic Risk")
                            .summary("Risks related to strategic business decisions and objectives")
                            .build();
                    return riskCategoryRepository.save(cat);
                });

        RiskCategory complianceCategory = riskCategoryRepository.findByTitle("Compliance Risk")
                .orElseGet(() -> {
                    RiskCategory cat = RiskCategory.builder()
                            .title("Compliance Risk")
                            .summary("Risks related to regulatory and legal compliance")
                            .build();
                    return riskCategoryRepository.save(cat);
                });

        RiskCategory technologyCategory = riskCategoryRepository.findByTitle("Technology Risk")
                .orElseGet(() -> {
                    RiskCategory cat = RiskCategory.builder()
                            .title("Technology Risk")
                            .summary("Risks related to technology infrastructure and systems")
                            .build();
                    return riskCategoryRepository.save(cat);
                });

        RiskCategory peopleCategory = riskCategoryRepository.findByTitle("People Risk")
                .orElseGet(() -> {
                    RiskCategory cat = RiskCategory.builder()
                            .title("People Risk")
                            .summary("Risks related to human resources and personnel")
                            .build();
                    return riskCategoryRepository.save(cat);
                });

        // Get required entities
        User admin = userRepository.findByUsername("admin")
                .orElseThrow(() -> new RuntimeException("Admin user not found. Run UserDataSeeder first."));

        List<Control> controls = controlRepository.findAll();
        Control ctrlAc01 = findControl(controls, "CTRL-AC-01");
        Control ctrlNet01 = findControl(controls, "CTRL-NET-01");
        Control ctrlSec01 = findControl(controls, "CTRL-SEC-01");

        List<Standard> standards = standardRepository.findAll();
        Standard iso27001 = findStandard(standards, "ISO/IEC 27001");
        Standard pci = findStandard(standards, "PCI DSS");

        // UC-R1 & UC-R2: Risk 1 - High Inherent Risk (Data Breach)
        LocalDateTime now = LocalDateTime.now();
        Risk risk1 = Risk.builder()
                .code("RISK-001")
                .title("Unauthorized Data Access - Customer PII")
                .description("Risk of unauthorized access to customer personally identifiable information (PII)")
                .scenario("Malicious actor gains access to customer database through SQL injection or compromised credentials")
                .cause("Insufficient input validation, weak authentication controls, lack of network segmentation")
                .consequence("Data breach affecting 10,000+ customers, regulatory fines up to $2M, reputation damage, customer churn")
                .relatedAssets("Customer Database (DB-PROD-01), Web Application Server (APP-WEB-01), Identity Provider (IDP-AZURE)")
                .category(operationalCategory)
                .type(RiskType.THREAT)
                .status(RiskStatus.OPEN)
                .owner(admin) // UC-R2: Mandatory owner
                .likelihood(4) // High likelihood
                .impact(5) // Critical impact
                .treatmentType(null)
                .treatmentStatus(TreatmentStatus.NOT_STARTED)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk1.setUpdatedAt(now);
        risk1.computeInherentScore(); // Score: 20 (Critical)
        risk1 = riskRepository.save(risk1);

        // Add mitigations
        if (ctrlAc01 != null) {
            RiskMitigation mit1 = RiskMitigation.builder()
                    .risk(risk1)
                    .control(ctrlAc01)
                    .mitigationType("CONTROL")
                    .description("Access control policy and MFA implementation reduces unauthorized access risk")
                    .effectiveness(75)
                    .build();
            mitigationRepository.save(mit1);
        }

        // Add links (UC-R2)
        if (iso27001 != null) {
            RiskLink link1 = RiskLink.builder()
                    .risk(risk1)
                    .linkType(LinkType.STANDARD)
                    .standard(iso27001)
                    .description("Risk relates to ISO 27001 A.9.4.2 - Access control")
                    .relationshipType("REQUIRES")
                    .build();
            linkRepository.save(link1);
        }

        if (ctrlAc01 != null) {
            RiskLink link2 = RiskLink.builder()
                    .risk(risk1)
                    .linkType(LinkType.CONTROL)
                    .control(ctrlAc01)
                    .description("Access control directly mitigates this risk")
                    .relationshipType("MITIGATES")
                    .build();
            linkRepository.save(link2);
        }

        RiskLink link3 = RiskLink.builder()
                .risk(risk1)
                .linkType(LinkType.ASSET)
                .assetReference("DB-PROD-01")
                .description("Primary database containing customer PII")
                .relationshipType("AFFECTS")
                .build();
        linkRepository.save(link3);

        // Recalculate residual after mitigations
        risk1.computeResidualScore();
        risk1.calculateReviewFrequency();
        riskRepository.save(risk1);

        // UC-R1 & UC-R2: Risk 2 - Medium Risk (Network Intrusion)
        Risk risk2 = Risk.builder()
                .code("RISK-002")
                .title("Network Intrusion via Unpatched Systems")
                .description("Risk of network compromise through unpatched vulnerabilities")
                .scenario("Exploitation of known vulnerabilities in network infrastructure due to delayed patching")
                .cause("Insufficient patch management process, lack of automated patching, resource constraints")
                .consequence("Network compromise, lateral movement, potential data exfiltration, service disruption")
                .relatedAssets("Firewall (FW-PERIMETER-01), Network Switches (SW-CORE-01), Domain Controllers (DC-AD-01)")
                .category(operationalCategory)
                .type(RiskType.VULNERABILITY)
                .status(RiskStatus.IN_TREATMENT)
                .owner(admin)
                .likelihood(3) // Medium likelihood
                .impact(4) // High impact
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Implement automated patch management system, establish 30-day SLA for critical patches")
                .treatmentDueDate(LocalDate.now().plusMonths(3))
                .treatmentStatus(TreatmentStatus.IN_PROGRESS)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk2.setUpdatedAt(now);
        risk2.computeInherentScore(); // Score: 12 (High)
        risk2 = riskRepository.save(risk2);

        // Add mitigations
        if (ctrlNet01 != null) {
            RiskMitigation mit2 = RiskMitigation.builder()
                    .risk(risk2)
                    .control(ctrlNet01)
                    .mitigationType("CONTROL")
                    .description("Network firewall configuration restricts unauthorized access")
                    .effectiveness(60)
                    .build();
            mitigationRepository.save(mit2);
        }

        // Add links
        if (pci != null) {
            RiskLink link4 = RiskLink.builder()
                    .risk(risk2)
                    .linkType(LinkType.STANDARD)
                    .standard(pci)
                    .description("PCI DSS Req 1 - Network security controls")
                    .relationshipType("REQUIRES")
                    .build();
            linkRepository.save(link4);
        }

        risk2.computeResidualScore();
        risk2.calculateReviewFrequency();
        riskRepository.save(risk2);

        // UC-R1 & UC-R2: Risk 3 - Low Risk (Security Awareness)
        Risk risk3 = Risk.builder()
                .code("RISK-003")
                .title("Phishing Attacks - Employee Susceptibility")
                .description("Risk of employees falling victim to phishing attacks")
                .scenario("Employee clicks malicious link in phishing email, leading to credential compromise")
                .cause("Lack of security awareness, insufficient training, human error")
                .consequence("Credential theft, potential account compromise, limited data exposure")
                .relatedAssets("Email System (EXCHANGE-01), User Workstations")
                .category(peopleCategory)
                .type(RiskType.PEOPLE)
                .status(RiskStatus.OPEN)
                .owner(admin)
                .likelihood(2) // Low likelihood
                .impact(3) // Medium impact
                .treatmentType(null)
                .treatmentStatus(TreatmentStatus.NOT_STARTED)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk3.setUpdatedAt(now);
        risk3.computeInherentScore(); // Score: 6 (Medium)
        risk3 = riskRepository.save(risk3);

        // Add mitigations
        if (ctrlSec01 != null) {
            RiskMitigation mit3 = RiskMitigation.builder()
                    .risk(risk3)
                    .control(ctrlSec01)
                    .mitigationType("CONTROL")
                    .description("Security awareness training reduces phishing susceptibility")
                    .effectiveness(50)
                    .build();
            mitigationRepository.save(mit3);
        }

        risk3.computeResidualScore();
        risk3.calculateReviewFrequency();
        riskRepository.save(risk3);

        // UC-R2: Risk 4 - Closed Risk with Rationale
        Risk risk4 = Risk.builder()
                .code("RISK-004")
                .title("Legacy System End-of-Life")
                .description("Risk associated with legacy system no longer supported")
                .scenario("Legacy system reaches end-of-life, no security patches available")
                .cause("System decommissioned, replaced by modern alternative")
                .consequence("N/A - system no longer in use")
                .relatedAssets("Legacy Server (LEGACY-APP-01)")
                .category(technologyCategory)
                .type(RiskType.TECHNOLOGY)
                .status(RiskStatus.CLOSED)
                .owner(admin)
                .likelihood(1)
                .impact(1)
                .treatmentType(TreatmentType.AVOID)
                .treatmentPlan("System decommissioned and removed from production")
                .closeRationale("Risk eliminated through system decommissioning. Legacy system removed from production environment on 2024-11-15. No longer applicable.")
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk4.setUpdatedAt(now);
        risk4.computeInherentScore(); // Score: 1 (Low)
        risk4.computeResidualScore();
        risk4 = riskRepository.save(risk4);

        // UC-R2: Risk 5 - Archived Risk
        Risk risk5 = Risk.builder()
                .code("RISK-005")
                .title("Outdated Password Policy")
                .description("Risk from weak password requirements")
                .scenario("Weak passwords allow brute force attacks")
                .cause("Legacy password policy with minimal requirements")
                .consequence("Account compromise, unauthorized access")
                .relatedAssets("Active Directory (AD-DC-01)")
                .category(operationalCategory)
                .type(RiskType.PROCESS)
                .status(RiskStatus.CLOSED)
                .owner(admin)
                .likelihood(2)
                .impact(3)
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Password policy updated to require 12+ characters, complexity, MFA")
                .closeRationale("Risk mitigated through updated password policy and MFA implementation. Policy effective as of 2024-10-01.")
                .isArchived(true)
                .archivedDate(LocalDate.now().minusMonths(2))
                .riskAppetiteThreshold(12)
                .build();
        risk5.setUpdatedAt(now);
        risk5.computeInherentScore(); // Score: 6 (Medium)
        risk5.computeResidualScore();
        risk5 = riskRepository.save(risk5);

        // UC-R1: Add review history for risk1
        RiskReview review1 = RiskReview.builder()
                .risk(risk1)
                .reviewer(admin)
                .reviewDate(LocalDate.now().minusMonths(1))
                .comments("Initial risk assessment completed. High inherent risk identified. Mitigations in place.")
                .inherentScoreSnapshot(20)
                .residualScoreSnapshot(risk1.getResidualScore())
                .inherentRatingSnapshot("Critical")
                .residualRatingSnapshot(risk1.getResidualRating())
                .decision(ReviewDecision.ACCEPT_AS_IS)
                .recommendedStatus(RiskStatus.OPEN)
                .recommendedTreatmentStatus(TreatmentStatus.IN_PROGRESS)
                .nextReviewDate(LocalDate.now().plusMonths(1)) // Monthly for critical
                .appliedToRisk(true)
                .build();
        reviewRepository.save(review1);

        // UC-R1: Risk 6 - Accepted Risk (with justification)
        Risk risk6 = Risk.builder()
                .code("RISK-006")
                .title("Third-Party Vendor Risk")
                .description("Risk from third-party vendor with access to limited non-sensitive data")
                .scenario("Vendor compromise could expose limited non-sensitive operational data")
                .cause("Business requirement for vendor access to operational systems")
                .consequence("Limited exposure of non-sensitive operational data, minimal business impact")
                .relatedAssets("Vendor Portal (VENDOR-PORTAL-01)")
                .category(strategicCategory)
                .type(RiskType.PROCESS)
                .status(RiskStatus.APPROVED)
                .owner(admin)
                .likelihood(2)
                .impact(2)
                .treatmentType(TreatmentType.ACCEPT)
                .treatmentPlan("Risk accepted - vendor access limited to non-sensitive systems, monitored access logs")
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk6.setUpdatedAt(now);
        risk6.computeInherentScore(); // Score: 4 (Low)
        risk6.computeResidualScore();
        risk6.calculateReviewFrequency();
        risk6 = riskRepository.save(risk6);

        // Additional comprehensive risks
        // Operational Risks
        Risk risk7 = Risk.builder()
                .code("RISK-007")
                .title("Ransomware Attack")
                .description("Risk of ransomware attack encrypting critical business systems")
                .scenario("Malicious actor deploys ransomware through phishing email or unpatched vulnerability")
                .cause("Insufficient email security, lack of user awareness, delayed patching")
                .consequence("Business operations halted, data loss, financial impact, reputation damage")
                .relatedAssets("Email System, File Servers, Backup Systems")
                .category(operationalCategory)
                .type(RiskType.THREAT)
                .status(RiskStatus.IN_TREATMENT)
                .owner(admin)
                .likelihood(3)
                .impact(5)
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Implement email security gateway, enhance backup procedures, conduct security awareness training")
                .treatmentDueDate(LocalDate.now().plusMonths(2))
                .treatmentStatus(TreatmentStatus.IN_PROGRESS)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk7.setUpdatedAt(now);
        risk7.computeInherentScore(); // Score: 15 (High)
        risk7 = riskRepository.save(risk7);
        risk7.computeResidualScore();
        risk7.calculateReviewFrequency();
        riskRepository.save(risk7);

        // Strategic Risks
        Risk risk8 = Risk.builder()
                .code("RISK-008")
                .title("Third-Party Vendor Data Breach")
                .description("Risk of data breach through compromised third-party vendor")
                .scenario("Vendor's systems compromised, leading to exposure of shared data")
                .cause("Insufficient vendor security assessments, lack of contractual security requirements")
                .consequence("Data exposure, regulatory fines, customer trust loss, business disruption")
                .relatedAssets("Vendor Systems, Shared Data Repositories")
                .category(strategicCategory)
                .type(RiskType.PROCESS)
                .status(RiskStatus.OPEN)
                .owner(admin)
                .likelihood(2)
                .impact(4)
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Enhance vendor security assessment process, implement vendor risk management program")
                .treatmentStatus(TreatmentStatus.NOT_STARTED)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk8.setUpdatedAt(now);
        risk8.computeInherentScore(); // Score: 8 (Medium)
        risk8 = riskRepository.save(risk8);
        risk8.computeResidualScore();
        risk8.calculateReviewFrequency();
        riskRepository.save(risk8);

        // Compliance Risks
        Risk risk9 = Risk.builder()
                .code("RISK-009")
                .title("GDPR Non-Compliance")
                .description("Risk of GDPR violation leading to regulatory fines")
                .scenario("Failure to comply with GDPR requirements results in regulatory investigation and fines")
                .cause("Insufficient data protection measures, lack of privacy by design, inadequate consent management")
                .consequence("Regulatory fines up to 4% of revenue, legal action, reputation damage")
                .relatedAssets("Customer Data Systems, Privacy Management Systems")
                .category(complianceCategory)
                .type(RiskType.PROCESS)
                .status(RiskStatus.IN_TREATMENT)
                .owner(admin)
                .likelihood(2)
                .impact(5)
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Implement GDPR compliance program, enhance data protection controls, privacy impact assessments")
                .treatmentDueDate(LocalDate.now().plusMonths(6))
                .treatmentStatus(TreatmentStatus.IN_PROGRESS)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk9.setUpdatedAt(now);
        risk9.computeInherentScore(); // Score: 10 (Medium-High)
        risk9 = riskRepository.save(risk9);
        risk9.computeResidualScore();
        risk9.calculateReviewFrequency();
        riskRepository.save(risk9);

        // Technology Risks
        Risk risk10 = Risk.builder()
                .code("RISK-010")
                .title("Cloud Service Provider Outage")
                .description("Risk of extended cloud service provider outage affecting business operations")
                .scenario("Cloud provider experiences extended outage, affecting critical business applications")
                .cause("Single cloud provider dependency, lack of redundancy, insufficient disaster recovery planning")
                .consequence("Business operations disrupted, revenue loss, customer dissatisfaction")
                .relatedAssets("Cloud Infrastructure (AWS/Azure), Business Applications")
                .category(technologyCategory)
                .type(RiskType.TECHNOLOGY)
                .status(RiskStatus.OPEN)
                .owner(admin)
                .likelihood(2)
                .impact(4)
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Implement multi-cloud strategy, enhance disaster recovery capabilities")
                .treatmentStatus(TreatmentStatus.NOT_STARTED)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk10.setUpdatedAt(now);
        risk10.computeInherentScore(); // Score: 8 (Medium)
        risk10 = riskRepository.save(risk10);
        risk10.computeResidualScore();
        risk10.calculateReviewFrequency();
        riskRepository.save(risk10);

        // People Risks
        Risk risk11 = Risk.builder()
                .code("RISK-011")
                .title("Insider Threat - Malicious Employee")
                .description("Risk of malicious insider causing data breach or system damage")
                .scenario("Disgruntled employee with privileged access intentionally causes data breach")
                .cause("Insufficient access controls, lack of monitoring, inadequate background checks")
                .consequence("Data breach, system damage, financial loss, reputation damage")
                .relatedAssets("All Systems, Privileged Accounts")
                .category(peopleCategory)
                .type(RiskType.PEOPLE)
                .status(RiskStatus.OPEN)
                .owner(admin)
                .likelihood(1)
                .impact(4)
                .treatmentType(TreatmentType.MITIGATE)
                .treatmentPlan("Implement privileged access management, enhance monitoring, conduct background checks")
                .treatmentStatus(TreatmentStatus.NOT_STARTED)
                .isArchived(false)
                .riskAppetiteThreshold(12)
                .build();
        risk11.setUpdatedAt(now);
        risk11.computeInherentScore(); // Score: 4 (Low)
        risk11 = riskRepository.save(risk11);
        risk11.computeResidualScore();
        risk11.calculateReviewFrequency();
        riskRepository.save(risk11);

        System.out.println(">>> RiskDataSeeder: completed seeding " + riskRepository.count() + " risks with links, mitigations, and reviews.");
    }

    private Control findControl(List<Control> controls, String code) {
        return controls.stream()
                .filter(c -> code.equals(c.getCode()))
                .findFirst()
                .orElse(null);
    }

    private Standard findStandard(List<Standard> standards, String name) {
        return standards.stream()
                .filter(s -> name.equals(s.getName()))
                .findFirst()
                .orElse(null);
    }
}

