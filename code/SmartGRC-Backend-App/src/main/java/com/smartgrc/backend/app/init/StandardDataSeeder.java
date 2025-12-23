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
                .type(StandardType.FRAMEWORK)
                .version("2022")
                .source("ISO")
                .description("Information security, cybersecurity and privacy protection — Information security controls")
                .active(true)
                .build();
        iso27002 = standardRepository.save(iso27002);

        createReq(iso27002, "5", "Organizational controls", "DOMAIN");
        createReq(iso27002, "8", "Technological controls", "DOMAIN");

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
