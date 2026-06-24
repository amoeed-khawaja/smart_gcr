package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlEnums;
import com.smartgrc.backend.app.control.entity.ControlImplementation;
import com.smartgrc.backend.app.control.entity.ControlStandardMapping;
import com.smartgrc.backend.app.control.entity.ControlEnums.*;

import com.smartgrc.backend.app.control.repository.ControlImplementationRepository;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.control.repository.ControlStandardMappingRepository;

import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.standard.repository.StandardRequirementRepository;

import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Order(3)
public class ControlDataSeeder implements CommandLineRunner {

    private final ControlRepository controlRepository;
    private final ControlStandardMappingRepository mappingRepository;
    private final ControlImplementationRepository implementationRepository;
    private final StandardRepository standardRepository;
    private final StandardRequirementRepository requirementRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {

        if (controlRepository.count() > 0) {
            System.out.println(">>> ControlDataSeeder: controls already exist, skipping.");
            return;
        }

        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            System.out.println(">>> ControlDataSeeder: admin user not found. Skipping.");
            return;
        }

        Optional<Standard> isoOpt = standardRepository.findAll()
                .stream()
                .filter(s -> "ISO/IEC 27001".equalsIgnoreCase(s.getName()))
                .findFirst();

        if (isoOpt.isEmpty()) {
            System.out.println(">>> ISO 27001 not found. Seeding skipped.");
            return;
        }

        Standard iso27001 = isoOpt.get();
        List<StandardRequirement> reqs = requirementRepository.findAll();

        StandardRequirement reqA51 = findReq(reqs, "A.5.1");
        StandardRequirement reqA52 = findReq(reqs, "A.5.2");
        StandardRequirement reqA61 = findReq(reqs, "A.6.1");

        System.out.println(">>> Seeding sample controls...");

        // ---------------- CTRL-AC-01 ----------------
        Control ctrlAc01 = Control.builder()
                .code("CTRL-AC-01")
                .name("Access Control Policy")
                .description("Documented access control policy aligned with ISO 27001 Annex A controls.")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.ANNUAL)
                .owner(admin)
                .build();

        ctrlAc01 = controlRepository.save(ctrlAc01);

        if (reqA51 != null)
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlAc01)
                    .standardRequirement(reqA51)
                    .program(null)
                    .build());

        if (reqA52 != null)
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlAc01)
                    .standardRequirement(reqA52)
                    .program(null)
                    .build());

        // Implementation
        implementationRepository.save(ControlImplementation.builder()
                .control(ctrlAc01)
                .name("Access Control Policy v1.0")
                .description("Approved ISMS access control policy.")
                .relatedAssets("ISMS, AD, VPN")
                .owner(admin)
                .status(ImplementationStatus.IN_PLACE)
                .evidenceLinks("SharePoint:/ISMS/Policies/AccessControlPolicy.pdf")
                .build());

        // ---------------- CTRL-LM-01 ----------------
        Control ctrlLm01 = Control.builder()
                .code("CTRL-LM-01")
                .name("Least Privilege User Access")
                .description("Users are granted minimum access required to perform their duties.")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.QUARTERLY)
                .owner(admin)
                .build();

        ctrlLm01 = controlRepository.save(ctrlLm01);

        if (reqA61 != null)
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlLm01)
                    .standardRequirement(reqA61)
                    .program(null)
                    .build());

        implementationRepository.save(ControlImplementation.builder()
                .control(ctrlLm01)
                .name("Quarterly Access Review")
                .description("Quarterly review of access rights.")
                .relatedAssets("Active Directory, ERP")
                .owner(admin)
                .status(ImplementationStatus.IN_PROGRESS)
                .evidenceLinks("Jira:AC-Review-2025Q1, SharePoint:/ISMS/Reviews/AccessReviewLogs.xlsx")
                .build());

        // UC-C1: Additional Controls with different statuses and mappings
        Control ctrlNet01 = Control.builder()
                .code("CTRL-NET-01")
                .name("Network Firewall Configuration")
                .description("Firewall rules configured to restrict unauthorized network access")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .build();
        ctrlNet01 = controlRepository.save(ctrlNet01);
        ctrlNet01.computeEffectiveness();
        controlRepository.save(ctrlNet01);

        // Control in DRAFT status
        Control ctrlSec01 = Control.builder()
                .code("CTRL-SEC-01")
                .name("Security Awareness Training")
                .description("Quarterly security awareness training for all employees")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.DRAFT)
                .frequency(ControlEnums.ControlFrequency.QUARTERLY)
                .owner(admin)
                .build();
        ctrlSec01 = controlRepository.save(ctrlSec01);
        ctrlSec01.computeEffectiveness();
        controlRepository.save(ctrlSec01);

        // Deprecated control (preserves history) - UC-C1
        Control ctrlLegacy = Control.builder()
                .code("CTRL-LEGACY-01")
                .name("Legacy Password Policy")
                .description("Old password policy - replaced by CTRL-AC-01")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.DEPRECATED)
                .frequency(ControlEnums.ControlFrequency.ON_DEMAND)
                .owner(admin)
                .build();
        ctrlLegacy = controlRepository.save(ctrlLegacy);
        ctrlLegacy.computeEffectiveness();
        controlRepository.save(ctrlLegacy);

        // Map legacy control to requirement (existing mapping preserved even when deprecated)
        if (reqA51 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlLegacy)
                    .standardRequirement(reqA51)
                    .program(null) // Can be mapped to program later via UI
                    .build());
        }

        // Additional comprehensive controls
        // Network Security Controls
        Control ctrlNet02 = Control.builder()
                .code("CTRL-NET-02")
                .name("Intrusion Detection System (IDS)")
                .description("Network-based IDS monitors network traffic for suspicious activity")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.DETECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(3)
                .implementationDifficulty(3)
                .build();
        ctrlNet02 = controlRepository.save(ctrlNet02);
        ctrlNet02.computeEffectiveness();
        controlRepository.save(ctrlNet02);

        // Data Protection Controls
        Control ctrlData01 = Control.builder()
                .code("CTRL-DATA-01")
                .name("Data Encryption at Rest")
                .description("All sensitive data encrypted using AES-256 encryption")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(2)
                .implementationDifficulty(2)
                .build();
        ctrlData01 = controlRepository.save(ctrlData01);
        ctrlData01.computeEffectiveness();
        controlRepository.save(ctrlData01);

        Control ctrlData02 = Control.builder()
                .code("CTRL-DATA-02")
                .name("Data Loss Prevention (DLP)")
                .description("DLP solution monitors and prevents unauthorized data exfiltration")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(4)
                .implementationDifficulty(4)
                .build();
        ctrlData02 = controlRepository.save(ctrlData02);
        ctrlData02.computeEffectiveness();
        controlRepository.save(ctrlData02);

        // Identity and Access Management Controls
        Control ctrlIAM01 = Control.builder()
                .code("CTRL-IAM-01")
                .name("Multi-Factor Authentication (MFA)")
                .description("MFA required for all privileged accounts and remote access")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(2)
                .implementationDifficulty(3)
                .build();
        ctrlIAM01 = controlRepository.save(ctrlIAM01);
        ctrlIAM01.computeEffectiveness();
        controlRepository.save(ctrlIAM01);

        Control ctrlIAM02 = Control.builder()
                .code("CTRL-IAM-02")
                .name("Privileged Access Management (PAM)")
                .description("PAM solution manages and monitors privileged account access")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(4)
                .implementationDifficulty(4)
                .build();
        ctrlIAM02 = controlRepository.save(ctrlIAM02);
        ctrlIAM02.computeEffectiveness();
        controlRepository.save(ctrlIAM02);

        Control ctrlIAM03 = Control.builder()
                .code("CTRL-IAM-03")
                .name("Quarterly Access Review")
                .description("Quarterly review of user access rights and permissions")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.DETECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.QUARTERLY)
                .owner(admin)
                .automated(false)
                .costRating(2)
                .implementationDifficulty(2)
                .build();
        ctrlIAM03 = controlRepository.save(ctrlIAM03);
        ctrlIAM03.computeEffectiveness();
        controlRepository.save(ctrlIAM03);

        // Vulnerability Management Controls
        Control ctrlVuln01 = Control.builder()
                .code("CTRL-VULN-01")
                .name("Vulnerability Scanning")
                .description("Automated vulnerability scanning of all systems monthly")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.DETECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.MONTHLY)
                .owner(admin)
                .automated(true)
                .costRating(2)
                .implementationDifficulty(2)
                .build();
        ctrlVuln01 = controlRepository.save(ctrlVuln01);
        ctrlVuln01.computeEffectiveness();
        controlRepository.save(ctrlVuln01);

        Control ctrlVuln02 = Control.builder()
                .code("CTRL-VULN-02")
                .name("Patch Management Process")
                .description("Formal process for testing and deploying security patches")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.MONTHLY)
                .owner(admin)
                .automated(false)
                .costRating(2)
                .implementationDifficulty(3)
                .build();
        ctrlVuln02 = controlRepository.save(ctrlVuln02);
        ctrlVuln02.computeEffectiveness();
        controlRepository.save(ctrlVuln02);

        // Incident Response Controls
        Control ctrlInc01 = Control.builder()
                .code("CTRL-INC-01")
                .name("Security Incident Response Plan")
                .description("Documented incident response procedures and playbooks")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.CORRECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.ANNUAL)
                .owner(admin)
                .automated(false)
                .costRating(1)
                .implementationDifficulty(2)
                .build();
        ctrlInc01 = controlRepository.save(ctrlInc01);
        ctrlInc01.computeEffectiveness();
        controlRepository.save(ctrlInc01);

        Control ctrlInc02 = Control.builder()
                .code("CTRL-INC-02")
                .name("Security Information and Event Management (SIEM)")
                .description("SIEM solution for centralized log collection and analysis")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.DETECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(5)
                .implementationDifficulty(5)
                .build();
        ctrlInc02 = controlRepository.save(ctrlInc02);
        ctrlInc02.computeEffectiveness();
        controlRepository.save(ctrlInc02);

        // Backup and Recovery Controls
        Control ctrlBackup01 = Control.builder()
                .code("CTRL-BACKUP-01")
                .name("Automated Backup System")
                .description("Daily automated backups of critical systems and data")
                .type(ControlEnums.ControlType.TECHNICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.DAILY)
                .owner(admin)
                .automated(true)
                .costRating(2)
                .implementationDifficulty(2)
                .build();
        ctrlBackup01 = controlRepository.save(ctrlBackup01);
        ctrlBackup01.computeEffectiveness();
        controlRepository.save(ctrlBackup01);

        Control ctrlBackup02 = Control.builder()
                .code("CTRL-BACKUP-02")
                .name("Backup Restoration Testing")
                .description("Quarterly testing of backup restoration procedures")
                .type(ControlEnums.ControlType.ADMINISTRATIVE)
                .category(ControlEnums.ControlCategory.DETECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.QUARTERLY)
                .owner(admin)
                .automated(false)
                .costRating(2)
                .implementationDifficulty(3)
                .build();
        ctrlBackup02 = controlRepository.save(ctrlBackup02);
        ctrlBackup02.computeEffectiveness();
        controlRepository.save(ctrlBackup02);

        // Physical Security Controls
        Control ctrlPhys01 = Control.builder()
                .code("CTRL-PHYS-01")
                .name("Data Center Access Control")
                .description("Biometric access control for data center facilities")
                .type(ControlEnums.ControlType.PHYSICAL)
                .category(ControlEnums.ControlCategory.PREVENTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(3)
                .implementationDifficulty(3)
                .build();
        ctrlPhys01 = controlRepository.save(ctrlPhys01);
        ctrlPhys01.computeEffectiveness();
        controlRepository.save(ctrlPhys01);

        Control ctrlPhys02 = Control.builder()
                .code("CTRL-PHYS-02")
                .name("CCTV Surveillance")
                .description("24/7 CCTV monitoring of critical facilities")
                .type(ControlEnums.ControlType.PHYSICAL)
                .category(ControlEnums.ControlCategory.DETECTIVE)
                .enforcement(ControlEnums.EnforcementCategory.MANDATORY)
                .status(ControlEnums.ControlStatus.ACTIVE)
                .frequency(ControlEnums.ControlFrequency.CONTINUOUS)
                .owner(admin)
                .automated(true)
                .costRating(2)
                .implementationDifficulty(2)
                .build();
        ctrlPhys02 = controlRepository.save(ctrlPhys02);
        ctrlPhys02.computeEffectiveness();
        controlRepository.save(ctrlPhys02);

        // Create implementations for new controls
        if (ctrlNet02 != null) {
            implementationRepository.save(ControlImplementation.builder()
                    .control(ctrlNet02)
                    .name("IDS Deployment - Network Perimeter")
                    .description("Snort-based IDS deployed at network perimeter")
                    .relatedAssets("Firewall (FW-PERIMETER-01), Network Switches")
                    .owner(admin)
                    .status(ImplementationStatus.IN_PLACE)
                    .evidenceLinks("SharePoint:/Security/IDS/DeploymentDoc.pdf")
                    .build());
        }

        if (ctrlData01 != null) {
            implementationRepository.save(ControlImplementation.builder()
                    .control(ctrlData01)
                    .name("Database Encryption - Production")
                    .description("AES-256 encryption enabled on all production databases")
                    .relatedAssets("Database Servers (DB-PROD-01, DB-PROD-02)")
                    .owner(admin)
                    .status(ImplementationStatus.IN_PLACE)
                    .evidenceLinks("SharePoint:/Security/Encryption/Config.pdf")
                    .build());
        }

        if (ctrlIAM01 != null) {
            implementationRepository.save(ControlImplementation.builder()
                    .control(ctrlIAM01)
                    .name("MFA Implementation - Azure AD")
                    .description("Azure AD MFA enabled for all privileged accounts")
                    .relatedAssets("Azure AD, VPN Gateway")
                    .owner(admin)
                    .status(ImplementationStatus.IN_PLACE)
                    .evidenceLinks("SharePoint:/Security/MFA/Implementation.pdf")
                    .build());
        }

        if (ctrlVuln01 != null) {
            implementationRepository.save(ControlImplementation.builder()
                    .control(ctrlVuln01)
                    .name("Nessus Vulnerability Scanner")
                    .description("Nessus scanner configured for monthly automated scans")
                    .relatedAssets("All Network Systems")
                    .owner(admin)
                    .status(ImplementationStatus.IN_PLACE)
                    .evidenceLinks("SharePoint:/Security/Vulnerability/ScanReports/")
                    .build());
        }

        // Map controls to standard requirements
        StandardRequirement reqA91 = findReq(reqs, "A.9.1");
        StandardRequirement reqA92 = findReq(reqs, "A.9.2");
        StandardRequirement reqA93 = findReq(reqs, "A.9.3");
        StandardRequirement reqA94 = findReq(reqs, "A.9.4");
        StandardRequirement reqA101 = findReq(reqs, "A.10.1");
        StandardRequirement reqA111 = findReq(reqs, "A.11.1");
        StandardRequirement reqA124 = findReq(reqs, "A.12.4");
        StandardRequirement reqA126 = findReq(reqs, "A.12.6");

        if (ctrlIAM01 != null && reqA92 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlIAM01)
                    .standardRequirement(reqA92)
                    .program(null)
                    .build());
        }

        if (ctrlIAM02 != null && reqA92 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlIAM02)
                    .standardRequirement(reqA92)
                    .program(null)
                    .build());
        }

        if (ctrlIAM03 != null && reqA93 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlIAM03)
                    .standardRequirement(reqA93)
                    .program(null)
                    .build());
        }

        if (ctrlData01 != null && reqA101 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlData01)
                    .standardRequirement(reqA101)
                    .program(null)
                    .build());
        }

        if (ctrlPhys01 != null && reqA111 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlPhys01)
                    .standardRequirement(reqA111)
                    .program(null)
                    .build());
        }

        if (ctrlInc02 != null && reqA124 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlInc02)
                    .standardRequirement(reqA124)
                    .program(null)
                    .build());
        }

        if (ctrlVuln02 != null && reqA126 != null) {
            mappingRepository.save(ControlStandardMapping.builder()
                    .control(ctrlVuln02)
                    .standardRequirement(reqA126)
                    .program(null)
                    .build());
        }

        System.out.println(">>> ControlDataSeeder: seeding completed. Created " + controlRepository.count() + " controls with " + mappingRepository.count() + " mappings and " + implementationRepository.count() + " implementations.");
    }

    private StandardRequirement findReq(List<StandardRequirement> list, String code) {
        return list.stream()
                .filter(r -> code.equalsIgnoreCase(r.getCode()))
                .findFirst()
                .orElse(null);
    }
}
