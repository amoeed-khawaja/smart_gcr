package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.entity.StandardType;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.standard.repository.StandardRequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Order(2) // after users, before controls
public class StandardDataSeeder implements CommandLineRunner {

    private final StandardRepository standardRepository;
    private final StandardRequirementRepository requirementRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (standardRepository.count() > 0) {
            System.out.println(">>> StandardDataSeeder: standards already exist, skipping standard seeding.");
            return;
        }

        System.out.println(">>> StandardDataSeeder: seeding ISO 27001 / 27002 sample standards...");

        // ISO 27001
        Standard iso27001 = Standard.builder()
                .name("ISO/IEC 27001")
                .code("ISO27001-2022")
                .type(StandardType.FRAMEWORK)
                .version("2022")
                .source("ISO")
                .description("Information security management systems — Requirements")
                .active(true)
                .build();
        iso27001 = standardRepository.save(iso27001);

        createReq(iso27001, "A.5.1", "Information security policy", "POLICY");
        createReq(iso27001, "A.5.2", "Review of policies for information security", "POLICY");
        createReq(iso27001, "A.6.1", "Organization of information security", "ORG");

        // ISO 27002
        Standard iso27002 = Standard.builder()
                .name("ISO/IEC 27002")
                .code("ISO27002-2022")
                .type(StandardType.FRAMEWORK)
                .version("2022")
                .source("ISO")
                .description("Information security, cybersecurity and privacy protection — Information security controls")
                .active(true)
                .build();
        iso27002 = standardRepository.save(iso27002);

        createReq(iso27002, "5", "Organizational controls", "DOMAIN");
        createReq(iso27002, "8", "Technological controls", "DOMAIN");

        // UC-P2: Additional Standards for comprehensive testing
        // SOC 2 Type II
        Standard soc2 = Standard.builder()
                .name("SOC 2 Type II")
                .code("SOC2-TYPE2")
                .type(StandardType.FRAMEWORK)
                .version("2022")
                .source("AICPA")
                .description("Service Organization Control 2 - Trust Services Criteria")
                .active(true)
                .build();
        soc2 = standardRepository.save(soc2);

        createReq(soc2, "CC1.1", "Control Environment", "GOVERNANCE");
        createReq(soc2, "CC2.1", "Communication and Information", "COMMUNICATION");
        createReq(soc2, "CC6.1", "Logical and Physical Access Controls", "ACCESS_CONTROL");
        createReq(soc2, "CC7.1", "System Operations", "OPERATIONS");

        // PCI DSS
        Standard pci = Standard.builder()
                .name("PCI DSS")
                .code("PCI-DSS")
                .type(StandardType.REGULATION)
                .version("4.0")
                .source("PCI SSC")
                .description("Payment Card Industry Data Security Standard")
                .active(true)
                .build();
        pci = standardRepository.save(pci);

        createReq(pci, "Req 1", "Install and maintain network security controls", "NETWORK_SECURITY");
        createReq(pci, "Req 2", "Apply secure configurations to all system components", "SYSTEM_CONFIG");
        createReq(pci, "Req 3", "Protect stored cardholder data", "DATA_PROTECTION");
        createReq(pci, "Req 4", "Protect cardholder data with strong cryptography during transmission", "ENCRYPTION");
        createReq(pci, "Req 5", "Protect all systems and networks from malicious software", "MALWARE_PROTECTION");
        createReq(pci, "Req 6", "Develop and maintain secure systems and software", "SECURE_DEVELOPMENT");

        // NIST CSF (for additional cross-mapping examples)
        Standard nist = Standard.builder()
                .name("NIST Cybersecurity Framework")
                .code("NIST-CSF")
                .type(StandardType.FRAMEWORK)
                .version("2.0")
                .source("NIST")
                .description("Framework for Improving Critical Infrastructure Cybersecurity")
                .active(true)
                .build();
        nist = standardRepository.save(nist);

        createReq(nist, "ID.AM-1", "Physical devices and systems within the organization are inventoried", "IDENTIFY");
        createReq(nist, "PR.AC-1", "Identities and credentials are issued, managed, verified, revoked, and audited", "PROTECT");
        createReq(nist, "DE.AE-1", "A baseline of network operations and expected data flows is established", "DETECT");
        createReq(nist, "RS.CO-1", "Personnel know their roles and order of operations when a response is needed", "RESPOND");

        // Additional comprehensive standards
        // GDPR
        Standard gdpr = Standard.builder()
                .name("GDPR")
                .code("GDPR-EU")
                .type(StandardType.REGULATION)
                .version("2018")
                .source("EU")
                .description("General Data Protection Regulation - EU data protection law")
                .active(true)
                .build();
        gdpr = standardRepository.save(gdpr);

        createReq(gdpr, "Art. 5", "Principles relating to processing of personal data", "DATA_PROTECTION");
        createReq(gdpr, "Art. 6", "Lawfulness of processing", "LEGAL_BASIS");
        createReq(gdpr, "Art. 25", "Data protection by design and by default", "PRIVACY_BY_DESIGN");
        createReq(gdpr, "Art. 32", "Security of processing", "SECURITY");
        createReq(gdpr, "Art. 33", "Notification of a personal data breach to the supervisory authority", "BREACH_NOTIFICATION");

        // HIPAA
        Standard hipaa = Standard.builder()
                .name("HIPAA")
                .code("HIPAA-US")
                .type(StandardType.REGULATION)
                .version("2023")
                .source("HHS")
                .description("Health Insurance Portability and Accountability Act")
                .active(true)
                .build();
        hipaa = standardRepository.save(hipaa);

        createReq(hipaa, "164.308", "Administrative safeguards", "ADMINISTRATIVE");
        createReq(hipaa, "164.310", "Physical safeguards", "PHYSICAL");
        createReq(hipaa, "164.312", "Technical safeguards", "TECHNICAL");
        createReq(hipaa, "164.314", "Organizational requirements", "ORGANIZATIONAL");

        // COBIT 2019
        Standard cobit = Standard.builder()
                .name("COBIT 2019")
                .code("COBIT-2019")
                .type(StandardType.FRAMEWORK)
                .version("2019")
                .source("ISACA")
                .description("Control Objectives for Information and Related Technologies")
                .active(true)
                .build();
        cobit = standardRepository.save(cobit);

        createReq(cobit, "EDM01", "Ensure Governance Framework Setting and Maintenance", "GOVERNANCE");
        createReq(cobit, "APO01", "Manage the IT Management Framework", "MANAGEMENT");
        createReq(cobit, "BAI01", "Manage Programs and Projects", "PROJECT_MANAGEMENT");
        createReq(cobit, "DSS01", "Manage Operations", "OPERATIONS");

        // ISO 27017 (Cloud Security)
        Standard iso27017 = Standard.builder()
                .name("ISO/IEC 27017")
                .code("ISO27017-2015")
                .type(StandardType.FRAMEWORK)
                .version("2015")
                .source("ISO")
                .description("Code of practice for information security controls for cloud services")
                .active(true)
                .build();
        iso27017 = standardRepository.save(iso27017);

        createReq(iso27017, "CLD.6.3.1", "Shared roles and responsibilities within a cloud computing environment", "CLOUD_GOVERNANCE");
        createReq(iso27017, "CLD.8.1.1", "Removal of cloud service customer data", "DATA_REMOVAL");
        createReq(iso27017, "CLD.9.5.1", "Segregation in virtual computing environments", "VIRTUALIZATION");

        // ISO 27018 (Cloud Privacy)
        Standard iso27018 = Standard.builder()
                .name("ISO/IEC 27018")
                .code("ISO27018-2019")
                .type(StandardType.FRAMEWORK)
                .version("2019")
                .source("ISO")
                .description("Code of practice for protection of personally identifiable information in public clouds")
                .active(true)
                .build();
        iso27018 = standardRepository.save(iso27018);

        createReq(iso27018, "A.5.1.1", "Consent and choice", "PRIVACY");
        createReq(iso27018, "A.5.1.2", "Purpose legitimacy and specification", "PRIVACY");
        createReq(iso27018, "A.5.1.3", "Collection limitation", "PRIVACY");

        // Add more ISO 27001 requirements
        createReq(iso27001, "A.7.1", "Screening", "HR_SECURITY");
        createReq(iso27001, "A.7.2", "Terms and conditions of employment", "HR_SECURITY");
        createReq(iso27001, "A.7.3", "Management responsibilities", "HR_SECURITY");
        createReq(iso27001, "A.8.1", "Inventory of information and other associated assets", "ASSET_MANAGEMENT");
        createReq(iso27001, "A.8.2", "Ownership of information and other associated assets", "ASSET_MANAGEMENT");
        createReq(iso27001, "A.9.1", "Business requirements of access control", "ACCESS_CONTROL");
        createReq(iso27001, "A.9.2", "User access management", "ACCESS_CONTROL");
        createReq(iso27001, "A.9.3", "User responsibilities", "ACCESS_CONTROL");
        createReq(iso27001, "A.9.4", "System and application access control", "ACCESS_CONTROL");
        createReq(iso27001, "A.10.1", "Cryptographic controls", "CRYPTOGRAPHY");
        createReq(iso27001, "A.11.1", "Physical and environmental security", "PHYSICAL_SECURITY");
        createReq(iso27001, "A.12.1", "Operational procedures and responsibilities", "OPERATIONS");
        createReq(iso27001, "A.12.2", "Protection from malware", "MALWARE_PROTECTION");
        createReq(iso27001, "A.12.3", "Backup", "BACKUP");
        createReq(iso27001, "A.12.4", "Logging and monitoring", "MONITORING");
        createReq(iso27001, "A.12.5", "Control of operational software", "SOFTWARE_CONTROL");
        createReq(iso27001, "A.12.6", "Technical vulnerability management", "VULNERABILITY_MANAGEMENT");
        createReq(iso27001, "A.12.7", "Information systems audit considerations", "AUDIT");

        // Add more ISO 27002 requirements
        createReq(iso27002, "5.1", "Policies for information security", "POLICY");
        createReq(iso27002, "5.2", "Review of policies for information security", "POLICY");
        createReq(iso27002, "5.3", "Roles and responsibilities", "ORGANIZATION");
        createReq(iso27002, "5.4", "Segregation of duties", "ORGANIZATION");
        createReq(iso27002, "5.5", "Management responsibilities", "ORGANIZATION");
        createReq(iso27002, "5.6", "Contact with special interest groups", "ORGANIZATION");
        createReq(iso27002, "5.7", "Threat intelligence", "ORGANIZATION");
        createReq(iso27002, "5.8", "Information security in project management", "PROJECT_MANAGEMENT");
        createReq(iso27002, "5.9", "Inventory of information and other associated assets", "ASSET_MANAGEMENT");
        createReq(iso27002, "5.10", "Acceptable use of information and other associated assets", "ASSET_MANAGEMENT");
        createReq(iso27002, "5.11", "Return of assets", "ASSET_MANAGEMENT");
        createReq(iso27002, "5.12", "Classification of information", "INFORMATION_CLASSIFICATION");
        createReq(iso27002, "5.13", "Labelling of information", "INFORMATION_CLASSIFICATION");
        createReq(iso27002, "5.14", "Disposal of information", "INFORMATION_LIFECYCLE");
        createReq(iso27002, "5.15", "Access control", "ACCESS_CONTROL");
        createReq(iso27002, "5.16", "Identity management", "IDENTITY_MANAGEMENT");
        createReq(iso27002, "5.17", "Authentication information", "AUTHENTICATION");
        createReq(iso27002, "5.18", "Access rights", "ACCESS_CONTROL");
        createReq(iso27002, "5.19", "Information security in supplier relationships", "SUPPLIER_MANAGEMENT");
        createReq(iso27002, "5.20", "Addressing information security within supplier agreements", "SUPPLIER_MANAGEMENT");
        createReq(iso27002, "5.21", "Managing information security in the ICT supply chain", "SUPPLIER_MANAGEMENT");
        createReq(iso27002, "5.22", "Monitoring, review and change management of supplier services", "SUPPLIER_MANAGEMENT");
        createReq(iso27002, "5.23", "Information security for use of cloud services", "CLOUD_SECURITY");
        createReq(iso27002, "5.24", "Information security incident management planning and preparation", "INCIDENT_MANAGEMENT");
        createReq(iso27002, "5.25", "Assessment and decision on information security events", "INCIDENT_MANAGEMENT");
        createReq(iso27002, "5.26", "Response to information security incidents", "INCIDENT_MANAGEMENT");
        createReq(iso27002, "5.27", "Learning from information security incidents", "INCIDENT_MANAGEMENT");
        createReq(iso27002, "5.28", "Collection of evidence", "INCIDENT_MANAGEMENT");
        createReq(iso27002, "5.29", "Information security continuity", "BUSINESS_CONTINUITY");
        createReq(iso27002, "5.30", "ICT readiness for business continuity", "BUSINESS_CONTINUITY");
        createReq(iso27002, "5.31", "Legal, statutory, regulatory and contractual requirements", "LEGAL_COMPLIANCE");
        createReq(iso27002, "5.32", "Intellectual property rights", "LEGAL_COMPLIANCE");
        createReq(iso27002, "5.33", "Protection of records", "RECORDS_MANAGEMENT");
        createReq(iso27002, "5.34", "Privacy and protection of personally identifiable information", "PRIVACY");
        createReq(iso27002, "5.35", "Independent review of information security", "AUDIT");
        createReq(iso27002, "5.36", "Compliance with policies, rules and standards for information security", "COMPLIANCE");
        createReq(iso27002, "5.37", "Documented operating procedures", "OPERATIONS");

        System.out.println(">>> StandardDataSeeder: completed seeding " + standardRepository.count() + " standards with " + requirementRepository.count() + " requirements.");
    }

    private void createReq(Standard standard,
                           String code,
                           String title,
                           String category) {

        StandardRequirement req = StandardRequirement.builder()
                .code(code)
                .title(title)
                .category(category)   // assumes category field exists (as per your DTO)
                .description(null)
                .standard(standard)
                .build();

        requirementRepository.save(req);

        // Keep bidirectional mapping in memory if collection initialized
        if (standard.getRequirements() != null) {
            standard.getRequirements().add(req);
        }
    }
}
