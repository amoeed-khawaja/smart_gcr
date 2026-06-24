package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.program.entity.CrossMapping;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.CrossMappingRepository;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Seeder for UC-P1 (Programs & Standards) and UC-P4 (Cross-Mappings)
 */
@Component
@RequiredArgsConstructor
@Order(4) // After standards and controls
public class ProgramDataSeeder implements CommandLineRunner {

    private final ProgramRepository programRepository;
    private final StandardRepository standardRepository;
    private final StandardRequirementRepository requirementRepository;
    private final CrossMappingRepository crossMappingRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (programRepository.count() > 0) {
            System.out.println(">>> ProgramDataSeeder: programs already exist, skipping.");
            return;
        }

        System.out.println(">>> ProgramDataSeeder: seeding programs, standard mappings, and cross-mappings...");

        // Get admin user as program owner
        User admin = userRepository.findByUsername("admin")
                .orElseThrow(() -> new RuntimeException("Admin user not found. Run UserDataSeeder first."));

        // Get standards
        List<Standard> standards = standardRepository.findAll();
        Standard iso27001 = findStandard(standards, "ISO/IEC 27001");
        Standard iso27002 = findStandard(standards, "ISO/IEC 27002");
        Standard soc2 = findStandard(standards, "SOC 2 Type II");
        Standard pci = findStandard(standards, "PCI DSS");

        // UC-P1: Create Programs
        Program ismsProgram = Program.builder()
                .name("Information Security Management System (ISMS)")
                .description("Comprehensive ISMS program covering ISO 27001 and ISO 27002 compliance")
                .owner(admin)
                .status("ACTIVE")
                .startDate(LocalDate.now().minusMonths(6))
                .targetMaturity("Level 3 - Defined")
                .standards(new HashSet<>())
                .build();
        ismsProgram = programRepository.save(ismsProgram);

        Program complianceProgram = Program.builder()
                .name("Multi-Standard Compliance Program")
                .description("Program covering SOC 2, PCI DSS, and ISO 27001 requirements")
                .owner(admin)
                .status("ACTIVE")
                .startDate(LocalDate.now().minusMonths(3))
                .targetMaturity("Level 2 - Managed")
                .standards(new HashSet<>())
                .build();
        complianceProgram = programRepository.save(complianceProgram);

        // UC-P1: Map Standards to Programs
        if (iso27001 != null) {
            ismsProgram.getStandards().add(iso27001);
            System.out.println("  → Mapped ISO 27001 to ISMS Program");
        }
        if (iso27002 != null) {
            ismsProgram.getStandards().add(iso27002);
            System.out.println("  → Mapped ISO 27002 to ISMS Program");
        }
        ismsProgram = programRepository.save(ismsProgram);

        if (iso27001 != null) {
            complianceProgram.getStandards().add(iso27001);
        }
        if (soc2 != null) {
            complianceProgram.getStandards().add(soc2);
        }
        if (pci != null) {
            complianceProgram.getStandards().add(pci);
        }
        complianceProgram = programRepository.save(complianceProgram);

        // UC-P4: Create Cross-Mappings between requirements
        // Reload program to ensure standards are loaded
        ismsProgram = programRepository.findById(ismsProgram.getId())
                .orElseThrow(() -> new RuntimeException("Failed to reload ISMS program"));
        
        if (ismsProgram.getStandards() != null && ismsProgram.getStandards().size() >= 2) {
            createCrossMappings(ismsProgram);
        }

        System.out.println(">>> ProgramDataSeeder: completed seeding programs and mappings.");
    }

    private Standard findStandard(List<Standard> standards, String name) {
        return standards.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    private void createCrossMappings(Program program) {
        List<StandardRequirement> allRequirements = requirementRepository.findAll();
        
        // Find some requirements from different standards
        StandardRequirement reqA51 = findRequirement(allRequirements, "A.5.1");
        StandardRequirement reqA52 = findRequirement(allRequirements, "A.5.2");
        StandardRequirement req5 = findRequirement(allRequirements, "5");
        StandardRequirement req8 = findRequirement(allRequirements, "8");

        // Create cross-mappings
        if (reqA51 != null && req5 != null && 
            belongsToProgram(reqA51, program) && belongsToProgram(req5, program)) {
            CrossMapping mapping1 = CrossMapping.builder()
                    .program(program)
                    .sourceRequirement(reqA51)
                    .targetRequirement(req5)
                    .mappingType("EQUIVALENT")
                    .notes("Both cover organizational policy requirements")
                    .active(true)
                    .build();
            crossMappingRepository.save(mapping1);
            System.out.println("  → Created cross-mapping: " + reqA51.getCode() + " ↔ " + req5.getCode());
        }

        if (reqA52 != null && req8 != null &&
            belongsToProgram(reqA52, program) && belongsToProgram(req8, program)) {
            CrossMapping mapping2 = CrossMapping.builder()
                    .program(program)
                    .sourceRequirement(reqA52)
                    .targetRequirement(req8)
                    .mappingType("SIMILAR")
                    .notes("Both relate to policy review and technological controls")
                    .active(true)
                    .build();
            crossMappingRepository.save(mapping2);
            System.out.println("  → Created cross-mapping: " + reqA52.getCode() + " ↔ " + req8.getCode());
        }
    }

    private StandardRequirement findRequirement(List<StandardRequirement> requirements, String code) {
        return requirements.stream()
                .filter(r -> r.getCode().equalsIgnoreCase(code))
                .findFirst()
                .orElse(null);
    }

    private boolean belongsToProgram(StandardRequirement requirement, Program program) {
        return program.getStandards().stream()
                .anyMatch(s -> s.getId().equals(requirement.getStandard().getId()));
    }
}

