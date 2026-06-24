package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.policy.entity.*;
import com.smartgrc.backend.app.policy.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.repository.UserRepository;
import com.smartgrc.backend.app.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * UC-Y1, UC-Y2, UC-Y3, UC-Y4, UC-Y5: Data seeder for policy lifecycle and acknowledgement use cases.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(11)
public class PolicyDataSeeder implements CommandLineRunner {

    private final PolicyRepository policyRepository;
    private final PolicyVersionRepository policyVersionRepository;
    private final PolicyCategoryRepository categoryRepository;
    private final PolicyAcknowledgementRepository acknowledgementRepository;
    private final ReviewScheduleRepository reviewScheduleRepository;
    private final ApprovalDecisionRepository approvalDecisionRepository;
    private final PolicyAudienceRuleRepository audienceRuleRepository;
    private final PolicyNotificationRepository notificationRepository;
    private final VersionDiffRepository versionDiffRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        if (policyVersionRepository.count() > 0) {
            log.info("Policy versions already exist, skipping seeder");
            return;
        }

        log.info("Seeding policy lifecycle data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping policy seeder");
            return;
        }

        User policyOwner = users.get(0);
        User approver = users.size() > 1 ? users.get(1) : users.get(0);
        User endUser = users.size() > 2 ? users.get(2) : users.get(0);

        List<PolicyCategory> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            log.warn("No policy categories found, skipping policy seeder");
            return;
        }
        PolicyCategory category = categories.get(0);

        // UC-Y1: Create sample policies
        Policy policy1 = Policy.builder()
                .code("POL-001")
                .title("Information Security Policy")
                .description("Comprehensive information security policy covering data protection, access controls, and incident response")
                .category(category)
                .status(PolicyStatus.DRAFT)
                .currentVersionNumber(1)
                .owner(policyOwner)
                .build();
        policy1 = policyRepository.save(policy1);

        Policy policy2 = Policy.builder()
                .code("POL-002")
                .title("Data Privacy Policy")
                .description("Policy governing the collection, use, and protection of personal data")
                .category(category)
                .status(PolicyStatus.APPROVED)
                .currentVersionNumber(2)
                .owner(policyOwner)
                .build();
        policy2 = policyRepository.save(policy2);

        // UC-Y1, UC-Y2: Create policy versions
        PolicyVersion version1_1 = PolicyVersion.builder()
                .policy(policy1)
                .versionNumber(1)
                .code("POL-001")
                .title("Information Security Policy")
                .description("Comprehensive information security policy covering data protection, access controls, and incident response")
                .status("DRAFT")
                .content("This is the content of the Information Security Policy version 1.0...")
                .requiresAcknowledgement(true)
                .acknowledgementDeadlineDays(30)
                .active(true)
                .build();
        version1_1.setCreatedAt(Instant.now());
        version1_1.setUpdatedAt(Instant.now());
        version1_1 = policyVersionRepository.save(version1_1);

        PolicyVersion version1_2 = PolicyVersion.builder()
                .policy(policy1)
                .versionNumber(2)
                .code("POL-001")
                .title("Information Security Policy")
                .description("Comprehensive information security policy covering data protection, access controls, and incident response - Updated")
                .status("APPROVED")
                .content("This is the updated content of the Information Security Policy version 2.0 with enhanced security measures...")
                .requiresAcknowledgement(true)
                .acknowledgementDeadlineDays(30)
                .isPublished(true)
                .publishedAt(Instant.now().minus(5, ChronoUnit.DAYS))
                .publishedBy(policyOwner)
                .active(true)
                .build();
        version1_2.setCreatedAt(Instant.now().minus(10, ChronoUnit.DAYS));
        version1_2.setUpdatedAt(Instant.now().minus(5, ChronoUnit.DAYS));
        version1_2 = policyVersionRepository.save(version1_2);

        // Archive old version
        version1_1.setActive(false);
        version1_1.setIsArchived(true);
        version1_1.setArchivedAt(Instant.now().minus(5, ChronoUnit.DAYS));
        policyVersionRepository.save(version1_1);

        PolicyVersion version2_1 = PolicyVersion.builder()
                .policy(policy2)
                .versionNumber(1)
                .code("POL-002")
                .title("Data Privacy Policy")
                .description("Policy governing the collection, use, and protection of personal data")
                .status("APPROVED")
                .content("This is the content of the Data Privacy Policy version 1.0...")
                .requiresAcknowledgement(true)
                .acknowledgementDeadlineDays(14)
                .isPublished(true)
                .publishedAt(Instant.now().minus(20, ChronoUnit.DAYS))
                .publishedBy(policyOwner)
                .active(true)
                .build();
        version2_1.setCreatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        version2_1.setUpdatedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        version2_1 = policyVersionRepository.save(version2_1);

        PolicyVersion version2_2 = PolicyVersion.builder()
                .policy(policy2)
                .versionNumber(2)
                .code("POL-002")
                .title("Data Privacy Policy")
                .description("Policy governing the collection, use, and protection of personal data - Updated for GDPR compliance")
                .status("PENDING_APPROVAL")
                .content("This is the updated content of the Data Privacy Policy version 2.0 with GDPR enhancements...")
                .requiresAcknowledgement(true)
                .acknowledgementDeadlineDays(14)
                .minorChange(false)
                .active(true)
                .build();
        version2_2.setCreatedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        version2_2.setUpdatedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        version2_2 = policyVersionRepository.save(version2_2);

        // UC-Y2: Create version diff
        VersionDiff diff1 = VersionDiff.builder()
                .fromVersion(version1_1)
                .toVersion(version1_2)
                .diffType("TEXT_DIFF")
                .changeSummary("Version 1 to 2: Enhanced security measures and updated incident response procedures")
                .diffContent("{\"old\": \"This is the content of the Information Security Policy version 1.0...\", \"new\": \"This is the updated content of the Information Security Policy version 2.0 with enhanced security measures...\"}")
                .build();
        versionDiffRepository.save(diff1);

        // UC-Y1, UC-Y5: Create acknowledgements
        PolicyAcknowledgement ack1 = PolicyAcknowledgement.builder()
                .policyVersion(version1_2)
                .user(endUser)
                .acknowledgedVersionNumber(2)
                .acknowledgementDeadline(LocalDate.now().plusDays(25))
                .isOverdue(false)
                .reminderSent(false)
                .notes("Acknowledged and understood")
                .build();
        acknowledgementRepository.save(ack1);

        PolicyAcknowledgement ack2 = PolicyAcknowledgement.builder()
                .policyVersion(version2_1)
                .user(endUser)
                .acknowledgedVersionNumber(1)
                .acknowledgementDeadline(LocalDate.now().minusDays(5))
                .isOverdue(true)
                .reminderSent(true)
                .lastReminderSentAt(Instant.now().minus(2, ChronoUnit.DAYS))
                .build();
        acknowledgementRepository.save(ack2);

        // UC-Y3: Create review schedules
        ReviewSchedule review1 = ReviewSchedule.builder()
                .policy(policy1)
                .reviewFrequencyMonths(12)
                .lastReviewDate(LocalDate.now().minusMonths(6))
                .nextReviewDate(LocalDate.now().plusMonths(6))
                .reviewStatus("PENDING")
                .reviewer(approver)
                .isOverdue(false)
                .escalationSent(false)
                .build();
        reviewScheduleRepository.save(review1);

        ReviewSchedule review2 = ReviewSchedule.builder()
                .policy(policy2)
                .reviewFrequencyMonths(12)
                .lastReviewDate(LocalDate.now().minusMonths(13))
                .nextReviewDate(LocalDate.now().minusMonths(1))
                .reviewStatus("OVERDUE")
                .reviewer(approver)
                .isOverdue(true)
                .escalationSent(true)
                .build();
        reviewScheduleRepository.save(review2);

        // UC-Y1, UC-Y3: Create approval decisions
        ApprovalDecision approval1 = ApprovalDecision.builder()
                .policyVersion(version1_2)
                .approver(approver)
                .requestedBy(policyOwner)
                .decision(ApprovalDecision.ApprovalDecisionType.APPROVE)
                .comments("Policy approved for publication")
                .approvalType("POLICY_PUBLICATION")
                .build();
        approvalDecisionRepository.save(approval1);

        ApprovalDecision approval2 = ApprovalDecision.builder()
                .policyVersion(version2_2)
                .approver(approver)
                .requestedBy(policyOwner)
                .decision(ApprovalDecision.ApprovalDecisionType.REQUEST_CHANGES)
                .comments("Please clarify GDPR compliance section before approval")
                .approvalType("POLICY_PUBLICATION")
                .build();
        approvalDecisionRepository.save(approval2);

        // UC-Y4: Create audience rules
        List<Role> roles = roleRepository.findAll();
        if (!roles.isEmpty()) {
            PolicyAudienceRule rule1 = PolicyAudienceRule.builder()
                    .policyVersion(version1_2)
                    .ruleType("ROLE_BASED")
                    .isActive(true)
                    .build();
            rule1.getAllowedRoles().add(roles.get(0));
            if (roles.size() > 1) {
                rule1.getAllowedRoles().add(roles.get(1));
            }
            audienceRuleRepository.save(rule1);

            PolicyAudienceRule rule2 = PolicyAudienceRule.builder()
                    .policyVersion(version2_1)
                    .ruleType("ALL_USERS")
                    .isActive(true)
                    .build();
            audienceRuleRepository.save(rule2);
        }

        // UC-Y4: Create notifications
        PolicyNotification notif1 = PolicyNotification.builder()
                .policyVersion(version1_2)
                .recipient(endUser)
                .notificationType("POLICY_PUBLISHED")
                .subject("New Policy Published: Information Security Policy")
                .message("A new policy 'Information Security Policy' (Version 2) has been published and requires your acknowledgement.")
                .isRead(false)
                .build();
        notificationRepository.save(notif1);

        PolicyNotification notif2 = PolicyNotification.builder()
                .policyVersion(version2_1)
                .recipient(endUser)
                .notificationType("ACKNOWLEDGEMENT_REMINDER")
                .subject("Reminder: Policy Acknowledgement Required")
                .message("You have not yet acknowledged policy: Data Privacy Policy (Version 1). Please acknowledge by " + LocalDate.now().minusDays(5) + ".")
                .isRead(false)
                .build();
        notificationRepository.save(notif2);

        log.info("Policy lifecycle data seeded successfully");
    }
}

