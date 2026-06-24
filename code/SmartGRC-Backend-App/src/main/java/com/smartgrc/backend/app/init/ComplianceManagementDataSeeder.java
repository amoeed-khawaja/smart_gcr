package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.compliance.entity.ComplianceStandard;
import com.smartgrc.backend.app.compliance.repository.ComplianceRequirementRepository;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Comprehensive Compliance Management Data Seeder
 * Creates compliance standards and requirements with mappings to controls
 */
@Component
@RequiredArgsConstructor
@Order(6) // After controls and risks
public class ComplianceManagementDataSeeder implements CommandLineRunner {

    private final ComplianceRequirementRepository complianceRequirementRepository;
    private final ControlRepository controlRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        // Check if seed data already exists
        long existingCount = complianceRequirementRepository.count();
        if (existingCount > 0) {
            // Check if our seed data already exists by looking for a known requirement
            boolean hasSeedData = complianceRequirementRepository.findAll().stream()
                    .anyMatch(r -> "ISO 27001".equals(r.getFramework()) && "A.5.1".equals(r.getClauseCode()));
            if (hasSeedData) {
                System.out.println(">>> ComplianceManagementDataSeeder: seed data already exists, skipping.");
                return;
            } else {
                // Clear existing data to reseed
                System.out.println(">>> ComplianceManagementDataSeeder: clearing existing data to reseed...");
                complianceRequirementRepository.deleteAll();
            }
        }

        System.out.println(">>> ComplianceManagementDataSeeder: seeding comprehensive compliance data...");

        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            System.out.println(">>> ComplianceManagementDataSeeder: admin user not found. Skipping.");
            return;
        }

        List<Control> controls = controlRepository.findAll();
        Control ctrlAc01 = findControl(controls, "CTRL-AC-01");
        Control ctrlNet01 = findControl(controls, "CTRL-NET-01");
        Control ctrlData01 = findControl(controls, "CTRL-DATA-01");
        Control ctrlIAM01 = findControl(controls, "CTRL-IAM-01");
        Control ctrlVuln01 = findControl(controls, "CTRL-VULN-01");
        Control ctrlInc01 = findControl(controls, "CTRL-INC-01");

        // ISO 27001 Compliance Requirements
        createComplianceRequirement("ISO 27001", "A.5.1", "Information security policy",
                "Documented information security policy approved by management", "Global", "GOVERNANCE", true, null);

        createComplianceRequirement("ISO 27001", "A.9.2.1", "User registration and de-registration",
                "Formal user registration and de-registration process for access to systems", "Global", "ACCESS_CONTROL", true, ctrlAc01);

        createComplianceRequirement("ISO 27001", "A.9.2.2", "User access provisioning",
                "User access rights are provisioned according to business requirements", "Global", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("ISO 27001", "A.9.2.3", "Management of privileged access rights",
                "Privileged access rights are restricted and controlled", "Global", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("ISO 27001", "A.9.2.4", "Management of secret authentication information",
                "Secret authentication information is managed securely", "Global", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("ISO 27001", "A.9.2.5", "Review of user access rights",
                "User access rights are reviewed at regular intervals", "Global", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("ISO 27001", "A.10.1.1", "Cryptographic controls",
                "Cryptographic controls are used to protect information", "Global", "CRYPTOGRAPHY", true, ctrlData01);

        createComplianceRequirement("ISO 27001", "A.12.4.1", "Event logging",
                "Event logs recording user activities are produced and kept", "Global", "MONITORING", true, ctrlInc01);

        createComplianceRequirement("ISO 27001", "A.12.6.1", "Management of technical vulnerabilities",
                "Technical vulnerabilities are identified, assessed and addressed", "Global", "VULNERABILITY_MANAGEMENT", true, ctrlVuln01);

        // GDPR Compliance Requirements
        createComplianceRequirement("GDPR", "Art. 5", "Principles relating to processing of personal data",
                "Personal data shall be processed lawfully, fairly and in a transparent manner", "EU", "DATA_PROTECTION", true, ctrlData01);

        createComplianceRequirement("GDPR", "Art. 25", "Data protection by design and by default",
                "Appropriate technical and organizational measures to implement data protection principles", "EU", "PRIVACY_BY_DESIGN", true, ctrlData01);

        createComplianceRequirement("GDPR", "Art. 32", "Security of processing",
                "Appropriate technical and organizational measures to ensure security of processing", "EU", "SECURITY", true, ctrlNet01);

        createComplianceRequirement("GDPR", "Art. 33", "Notification of a personal data breach",
                "Controller shall notify personal data breach to supervisory authority within 72 hours", "EU", "BREACH_NOTIFICATION", true, ctrlInc01);

        createComplianceRequirement("GDPR", "Art. 35", "Data protection impact assessment",
                "Data protection impact assessment required for high-risk processing", "EU", "PRIVACY", true, null);

        // PCI DSS Compliance Requirements
        createComplianceRequirement("PCI DSS", "Req 1", "Install and maintain network security controls",
                "Firewall and router configurations restrict network access", "Global", "NETWORK_SECURITY", true, ctrlNet01);

        createComplianceRequirement("PCI DSS", "Req 2", "Apply secure configurations",
                "System components configured securely with vendor defaults changed", "Global", "SYSTEM_CONFIG", true, ctrlVuln01);

        createComplianceRequirement("PCI DSS", "Req 3", "Protect stored cardholder data",
                "Cardholder data protected using encryption, truncation, or hashing", "Global", "DATA_PROTECTION", true, ctrlData01);

        createComplianceRequirement("PCI DSS", "Req 4", "Encrypt transmission of cardholder data",
                "Strong cryptography used for cardholder data transmission over open networks", "Global", "ENCRYPTION", true, ctrlData01);

        createComplianceRequirement("PCI DSS", "Req 7", "Restrict access to cardholder data",
                "Access to cardholder data restricted to business need-to-know basis", "Global", "ACCESS_CONTROL", true, ctrlAc01);

        createComplianceRequirement("PCI DSS", "Req 8", "Identify and authenticate access",
                "Users assigned unique ID and authentication mechanisms implemented", "Global", "IDENTITY_MANAGEMENT", true, ctrlIAM01);

        createComplianceRequirement("PCI DSS", "Req 10", "Log and monitor all access",
                "Audit logs maintained and reviewed for all system components", "Global", "MONITORING", true, ctrlInc01);

        // SOC 2 Compliance Requirements
        createComplianceRequirement("SOC 2", "CC1.1", "Control Environment",
                "Board of directors and management establish oversight and governance", "Global", "GOVERNANCE", true, null);

        createComplianceRequirement("SOC 2", "CC6.1", "Logical and Physical Access Controls",
                "System access is restricted to authorized users and processes", "Global", "ACCESS_CONTROL", true, ctrlAc01);

        createComplianceRequirement("SOC 2", "CC6.2", "Prior to issuing system credentials",
                "Prior to issuing credentials, entity registers and authorizes new users", "Global", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("SOC 2", "CC6.3", "Entity removes access",
                "Entity removes access when access is no longer authorized", "Global", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("SOC 2", "CC7.1", "System Operations",
                "System operations are authorized and monitored", "Global", "OPERATIONS", true, ctrlInc01);

        // HIPAA Compliance Requirements
        createComplianceRequirement("HIPAA", "164.308(a)(1)", "Security management process",
                "Policies and procedures to prevent, detect, contain, and correct security violations", "US", "GOVERNANCE", true, null);

        createComplianceRequirement("HIPAA", "164.308(a)(3)", "Workforce security",
                "Procedures for authorization and supervision of workforce members", "US", "ACCESS_CONTROL", true, ctrlAc01);

        createComplianceRequirement("HIPAA", "164.308(a)(4)", "Information access management",
                "Access to ePHI is authorized and established", "US", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("HIPAA", "164.312(a)(1)", "Access control",
                "Unique user identification and emergency access procedures", "US", "ACCESS_CONTROL", true, ctrlIAM01);

        createComplianceRequirement("HIPAA", "164.312(c)(1)", "Integrity controls",
                "Mechanisms to authenticate ePHI and protect from improper alteration", "US", "DATA_INTEGRITY", true, ctrlData01);

        createComplianceRequirement("HIPAA", "164.312(e)(1)", "Transmission security",
                "Technical security measures to guard against unauthorized access during transmission", "US", "ENCRYPTION", true, ctrlData01);

        // Compute readiness scores for all requirements
        List<ComplianceRequirement> allRequirements = complianceRequirementRepository.findAll();
        for (ComplianceRequirement req : allRequirements) {
            req.computeReadinessScore();
            complianceRequirementRepository.save(req);
        }

        System.out.println(">>> ComplianceManagementDataSeeder: completed seeding " + complianceRequirementRepository.count() + " compliance requirements.");
    }

    private void createComplianceRequirement(String framework, String clauseCode, String title,
                                             String description, String region, String domain,
                                             Boolean mandatory, Control control) {
        ComplianceRequirement req = ComplianceRequirement.builder()
                .framework(framework)
                .clauseCode(clauseCode)
                .title(title)
                .description(description)
                .region(region)
                .domain(domain)
                .mandatory(mandatory)
                .build();

        req = complianceRequirementRepository.save(req);

        // Add control mapping if provided (after save to ensure entity is managed)
        if (control != null) {
            // Reload to ensure we have the initialized set
            req = complianceRequirementRepository.findById(req.getId()).orElse(req);
            if (req.getControls() == null) {
                req.setControls(new java.util.HashSet<>());
            }
            req.getControls().add(control);
            complianceRequirementRepository.save(req);
        }

        // Compute readiness score (reload to ensure we have latest state)
        req = complianceRequirementRepository.findById(req.getId()).orElse(req);
        // Ensure both sets are initialized before computing
        if (req.getControls() == null) {
            req.setControls(new java.util.HashSet<>());
        }
        if (req.getPolicies() == null) {
            req.setPolicies(new java.util.HashSet<>());
        }
        req.computeReadinessScore();
        complianceRequirementRepository.save(req);
    }

    private Control findControl(List<Control> controls, String code) {
        return controls.stream()
                .filter(c -> code.equals(c.getCode()))
                .findFirst()
                .orElse(null);
    }
}

