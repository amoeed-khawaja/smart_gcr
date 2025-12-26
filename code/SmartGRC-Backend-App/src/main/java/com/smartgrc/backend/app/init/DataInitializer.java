package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.entity.PolicyCategory;
import com.smartgrc.backend.app.policy.entity.PolicyStatus;
import com.smartgrc.backend.app.policy.entity.PolicyVersion;
import com.smartgrc.backend.app.policy.repository.PolicyCategoryRepository;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.policy.repository.PolicyVersionRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Order(4) // after users & standards & controls
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PolicyCategoryRepository policyCategoryRepository;
    private final PolicyRepository policyRepository;
    private final PolicyVersionRepository policyVersionRepository;

    @Override
    public void run(String... args) {
        if (policyRepository.count() > 0) {
            System.out.println(">>> DataInitializer: policies already exist, skipping policy seeding.");
            return;
        }

        User adminUser = userRepository.findByUsername("admin").orElse(null);
        if (adminUser == null) {
            System.out.println(">>> DataInitializer: admin user not found, cannot seed policies.");
            return;
        }

        initPolicies(adminUser);
    }

    private void initPolicies(User adminUser) {

        System.out.println(">>> DataInitializer: seeding Policy Categories and a sample Policy...");

        // Check if categories already exist to avoid duplicates
        PolicyCategory isCategory = policyCategoryRepository.findByName("Information Security 1")
                .orElse(new PolicyCategory(
                        "Information Security 1",
                        "All ISO 27001 / ISMS related policies"
                ));
        PolicyCategory hrCategory = policyCategoryRepository.findByName("Human Resources")
                .orElse(new PolicyCategory(
                        "Human Resources",
                        "Policies related to employees, HR, and conduct"
                ));

        if (isCategory.getId() == null) {
            isCategory = policyCategoryRepository.save(isCategory);
        }
        if (hrCategory.getId() == null) {
            hrCategory = policyCategoryRepository.save(hrCategory);
        }

        Policy isPolicy = new Policy(
                "IT_SEC_001",
                "Information Security Policy",
                "High-level information security policy for the organization.",
                isCategory,
                adminUser
        );
        isPolicy.setStatus(PolicyStatus.APPROVED);
        isPolicy.setCurrentVersionNumber(1);

        isPolicy = policyRepository.save(isPolicy);

        PolicyVersion v1 = new PolicyVersion(isPolicy, 1, "This is the initial content of the Information Security Policy for SmartGRC.", "Initial approved version.", adminUser);
        policyVersionRepository.save(v1);

        System.out.println(">>> DataInitializer: seeded Policy IT_SEC_001 with 1 version.");
    }
}
