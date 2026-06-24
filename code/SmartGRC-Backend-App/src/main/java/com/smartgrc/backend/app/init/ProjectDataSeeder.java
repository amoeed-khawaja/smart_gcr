package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.project.entity.*;
import com.smartgrc.backend.app.project.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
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
 * UC-J1, UC-J2: Data seeder for project management use cases.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(13)
public class ProjectDataSeeder implements CommandLineRunner {

    private final ProjectRepository projectRepository;
    private final ProjectLinkRepository projectLinkRepository;
    private final ProjectTaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final TaskStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (projectRepository.count() > 0) {
            log.info("Projects already exist, skipping seeder");
            return;
        }

        log.info("Seeding project management data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping project seeder");
            return;
        }

        User owner1 = users.get(0);
        User owner2 = users.size() > 1 ? users.get(1) : users.get(0);
        User assignee1 = users.size() > 2 ? users.get(2) : users.get(0);

        // UC-J1: Create projects
        Project project1 = Project.builder()
                .code("PROJ-001")
                .name("Implement Multi-Factor Authentication")
                .description("Deploy MFA across all critical systems to enhance security posture")
                .status(ProjectStatus.IN_PROGRESS)
                .priority(ProjectPriority.HIGH)
                .owner(owner1)
                .startDate(LocalDate.now().minusMonths(2))
                .dueDate(LocalDate.now().plusMonths(2))
                .budget(50000.0)
                .businessUnit("IT Security")
                .sponsor("CISO")
                .progressPercentage(45)
                .isTemplate(false)
                .build();
        project1.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        project1.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        project1 = projectRepository.save(project1);

        Project project2 = Project.builder()
                .code("PROJ-002")
                .name("Data Encryption Enhancement")
                .description("Upgrade encryption standards for data at rest and in transit")
                .status(ProjectStatus.PLANNING)
                .priority(ProjectPriority.CRITICAL)
                .owner(owner2)
                .startDate(LocalDate.now().plusMonths(1))
                .dueDate(LocalDate.now().plusMonths(6))
                .budget(75000.0)
                .businessUnit("IT Security")
                .sponsor("CTO")
                .progressPercentage(10)
                .isTemplate(false)
                .build();
        project2.setCreatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        project2.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        project2 = projectRepository.save(project2);

        // UC-J1: Create project template
        Project template1 = Project.builder()
                .code("TEMPLATE-001")
                .name("Security Control Implementation Template")
                .description("Template for implementing new security controls")
                .status(ProjectStatus.PLANNING)
                .priority(ProjectPriority.MEDIUM)
                .owner(owner1)
                .startDate(LocalDate.now())
                .dueDate(LocalDate.now().plusMonths(3))
                .isTemplate(true)
                .templateName("Security Control Implementation")
                .build();
        template1.setCreatedAt(Instant.now());
        template1.setUpdatedAt(Instant.now());
        template1 = projectRepository.save(template1);

        // UC-J1: Create project links (link to risks, controls, findings)
        ProjectLink link1 = ProjectLink.builder()
                .project(project1)
                .linkType(ProjectLinkType.RISK)
                .linkedEntityId(1L)
                .linkedEntityCode("RISK-001")
                .linkedEntityTitle("Unauthorized Access Risk")
                .description("MFA implementation addresses unauthorized access risk")
                .relationshipType("MITIGATES")
                .build();
        link1.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        link1.setUpdatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        projectLinkRepository.save(link1);

        ProjectLink link2 = ProjectLink.builder()
                .project(project1)
                .linkType(ProjectLinkType.CONTROL)
                .linkedEntityId(1L)
                .linkedEntityCode("CTRL-001")
                .linkedEntityTitle("Access Control")
                .description("MFA strengthens access control implementation")
                .relationshipType("IMPLEMENTS")
                .build();
        link2.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        link2.setUpdatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        projectLinkRepository.save(link2);

        // UC-J2: Create milestones
        Milestone milestone1 = Milestone.builder()
                .project(project1)
                .name("Phase 1: Planning Complete")
                .description("Project planning and requirements gathering completed")
                .targetDate(LocalDate.now().minusMonths(1))
                .sequenceOrder(1)
                .isCompleted(true)
                .completedDate(LocalDate.now().minusMonths(1))
                .build();
        milestoneRepository.save(milestone1);

        Milestone milestone2 = Milestone.builder()
                .project(project1)
                .name("Phase 2: Implementation")
                .description("MFA deployment in progress")
                .targetDate(LocalDate.now().plusMonths(1))
                .sequenceOrder(2)
                .isCompleted(false)
                .build();
        milestone2 = milestoneRepository.save(milestone2);

        Milestone milestone3 = Milestone.builder()
                .project(project1)
                .name("Phase 3: Testing & Rollout")
                .description("Testing and full rollout")
                .targetDate(LocalDate.now().plusMonths(2))
                .sequenceOrder(3)
                .isCompleted(false)
                .build();
        milestoneRepository.save(milestone3);

        // UC-J2: Create tasks
        ProjectTask task1 = ProjectTask.builder()
                .project(project1)
                .title("Define MFA Requirements")
                .description("Document MFA requirements for all systems")
                .status(TaskStatus.COMPLETED)
                .assignee(assignee1)
                .dueDate(LocalDate.now().minusMonths(1))
                .completedDate(LocalDate.now().minusMonths(1))
                .estimatedHours(40.0)
                .actualHours(38.0)
                .priority("High")
                .progressPercentage(100)
                .milestone(milestone1)
                .build();
        task1.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        task1.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        task1 = taskRepository.save(task1);

        ProjectTask task2 = ProjectTask.builder()
                .project(project1)
                .title("Select MFA Solution Vendor")
                .description("Evaluate and select MFA solution provider")
                .status(TaskStatus.COMPLETED)
                .assignee(assignee1)
                .dueDate(LocalDate.now().minusDays(20))
                .completedDate(LocalDate.now().minusDays(20))
                .estimatedHours(20.0)
                .actualHours(22.0)
                .priority("High")
                .progressPercentage(100)
                .milestone(milestone1)
                .build();
        task2.setCreatedAt(Instant.now().minus(50, ChronoUnit.DAYS));
        task2.setUpdatedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        task2 = taskRepository.save(task2);

        ProjectTask task3 = ProjectTask.builder()
                .project(project1)
                .title("Deploy MFA to Production Systems")
                .description("Deploy MFA solution to critical production systems")
                .status(TaskStatus.IN_PROGRESS)
                .assignee(assignee1)
                .dueDate(LocalDate.now().plusMonths(1))
                .estimatedHours(80.0)
                .actualHours(35.0)
                .priority("Critical")
                .progressPercentage(45)
                .milestone(milestone2)
                .build();
        task3.setCreatedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        task3.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        task3 = taskRepository.save(task3);

        ProjectTask task4 = ProjectTask.builder()
                .project(project1)
                .title("User Training & Documentation")
                .description("Train users on MFA usage and create documentation")
                .status(TaskStatus.TODO)
                .assignee(assignee1)
                .dueDate(LocalDate.now().plusMonths(2))
                .estimatedHours(40.0)
                .priority("Medium")
                .progressPercentage(0)
                .milestone(milestone3)
                .build();
        task4.setCreatedAt(Instant.now().minus(10, ChronoUnit.DAYS));
        task4.setUpdatedAt(Instant.now().minus(10, ChronoUnit.DAYS));
        task4 = taskRepository.save(task4);

        // UC-J2: Create task status history
        TaskStatusHistory history1 = TaskStatusHistory.builder()
                .task(task3)
                .oldStatus(TaskStatus.TODO)
                .newStatus(TaskStatus.IN_PROGRESS)
                .changedAt(Instant.now().minus(15, ChronoUnit.DAYS))
                .changedBy(owner1)
                .comments("Started deployment work")
                .progressPercentage(0)
                .build();
        statusHistoryRepository.save(history1);

        TaskStatusHistory history2 = TaskStatusHistory.builder()
                .task(task3)
                .oldStatus(TaskStatus.IN_PROGRESS)
                .newStatus(TaskStatus.IN_PROGRESS)
                .changedAt(Instant.now().minus(1, ChronoUnit.DAYS))
                .changedBy(owner1)
                .comments("Updated progress - 45% complete")
                .progressPercentage(45)
                .build();
        statusHistoryRepository.save(history2);

        log.info("Project management data seeded successfully");
    }
}

