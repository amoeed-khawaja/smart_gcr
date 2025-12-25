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

        System.out.println(">>> StandardDataSeeder: completed seeding standards & requirements.");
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
