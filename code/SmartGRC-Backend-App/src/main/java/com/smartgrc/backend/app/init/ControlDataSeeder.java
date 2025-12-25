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

        System.out.println(">>> ControlDataSeeder: seeding completed.");
    }

    private StandardRequirement findReq(List<StandardRequirement> list, String code) {
        return list.stream()
                .filter(r -> code.equalsIgnoreCase(r.getCode()))
                .findFirst()
                .orElse(null);
    }
}
