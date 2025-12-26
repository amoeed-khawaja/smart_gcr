package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.incident.entity.*;
import com.smartgrc.backend.app.incident.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.assessment.entity.AssessmentException;
import com.smartgrc.backend.app.assessment.repository.AssessmentExceptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * UC-I1, UC-I2, UC-I3, UC-I4: Data seeder for incident management use cases.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(10)
public class IncidentDataSeeder implements CommandLineRunner {

    private final IncidentRepository incidentRepository;
    private final IncidentTaskRepository incidentTaskRepository;
    private final IncidentStatusHistoryRepository statusHistoryRepository;
    private final RootCauseRecordRepository rootCauseRecordRepository;
    private final LessonLearnedRepository lessonLearnedRepository;
    private final IncidentExceptionLinkRepository exceptionLinkRepository;
    private final UserRepository userRepository;
    private final RiskRepository riskRepository;
    private final ControlRepository controlRepository;
    private final AssessmentExceptionRepository exceptionRepository;

    @Override
    public void run(String... args) {
        if (incidentRepository.count() > 0) {
            log.info("Incidents already exist, skipping seeder");
            return;
        }

        log.info("Seeding incident management data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping incident seeder");
            return;
        }

        User reporter = users.get(0);
        User manager = users.size() > 1 ? users.get(1) : users.get(0);
        User assignee = users.size() > 2 ? users.get(2) : users.get(0);

        // UC-I1: Create sample incidents
        Incident incident1 = Incident.builder()
                .title("Unauthorized Access Attempt")
                .description("Multiple failed login attempts detected from external IP address")
                .type(IncidentType.SECURITY)
                .impact("Confidentiality")
                .severity(IncidentSeverity.HIGH)
                .status(IncidentStatus.IN_PROGRESS)
                .occurrenceDateTime(LocalDateTime.now().minusDays(2))
                .discoveredAt(LocalDateTime.now().minusDays(2))
                .affectedAssets("Web Server (10.0.1.5), Database Server (10.0.1.10)")
                .containmentActions("Blocked IP address, reset affected user passwords, enabled additional monitoring")
                .requiresRegulatoryNotification(true)
                .regulatoryNotificationDeadline(LocalDateTime.now().plusDays(3))
                .requiresSignOff(true)
                .isMajorIncident(true)
                .priority("P1")
                .createdBy(reporter)
                .reporter(reporter)
                .incidentManager(manager)
                .assignee(assignee)
                .build();
        incident1 = incidentRepository.save(incident1);

        Incident incident2 = Incident.builder()
                .title("Data Backup Failure")
                .description("Automated backup process failed for 3 consecutive days")
                .type(IncidentType.OPERATIONAL)
                .impact("Availability")
                .severity(IncidentSeverity.MEDIUM)
                .status(IncidentStatus.RESOLVED)
                .occurrenceDateTime(LocalDateTime.now().minusDays(5))
                .discoveredAt(LocalDateTime.now().minusDays(4))
                .resolvedAt(LocalDateTime.now().minusDays(1))
                .affectedAssets("Backup Server (10.0.2.20), Storage Array")
                .containmentActions("Restored backup service, verified data integrity")
                .resolutionSummary("Backup service restored. Root cause: disk space exhaustion. Fixed by expanding storage.")
                .rootCause("Disk space exhaustion on backup server")
                .postMortemSummary("Lessons learned: Need better monitoring for disk space. Implemented automated alerts.")
                .priority("P2")
                .createdBy(reporter)
                .reporter(reporter)
                .incidentManager(manager)
                .assignee(assignee)
                .build();
        incident2 = incidentRepository.save(incident2);

        Incident incident3 = Incident.builder()
                .title("False Positive: Security Alert")
                .description("Automated security scanner flagged legitimate activity as suspicious")
                .type(IncidentType.SECURITY)
                .impact("None")
                .severity(IncidentSeverity.LOW)
                .status(IncidentStatus.CLOSED)
                .occurrenceDateTime(LocalDateTime.now().minusDays(1))
                .discoveredAt(LocalDateTime.now().minusDays(1))
                .resolvedAt(LocalDateTime.now().minusHours(2))
                .isFalsePositive(true)
                .resolutionSummary("Verified as legitimate activity. Updated scanner rules to prevent future false positives.")
                .priority("P4")
                .createdBy(reporter)
                .reporter(reporter)
                .incidentManager(manager)
                .build();
        incident3 = incidentRepository.save(incident3);

        // UC-I1: Create tasks for incidents
        IncidentTask task1 = new IncidentTask();
        task1.setIncident(incident1);
        task1.setTitle("Investigate source IP address");
        task1.setDescription("Trace the source of unauthorized access attempts");
        task1.setStatus("IN_PROGRESS");
        task1.setDueDate(LocalDateTime.now().plusDays(1).toLocalDate());
        task1.setAssignee(assignee);
        incidentTaskRepository.save(task1);

        IncidentTask task2 = new IncidentTask();
        task2.setIncident(incident1);
        task2.setTitle("Review and update firewall rules");
        task2.setDescription("Ensure firewall rules are properly configured");
        task2.setStatus("OPEN");
        task2.setDueDate(LocalDateTime.now().plusDays(2).toLocalDate());
        task2.setAssignee(assignee);
        incidentTaskRepository.save(task2);

        // UC-I2: Create status history
        IncidentStatusHistory history1 = IncidentStatusHistory.builder()
                .incident(incident1)
                .previousStatus(IncidentStatus.NEW)
                .newStatus(IncidentStatus.IN_PROGRESS)
                .comments("Incident triaged and assigned to security team")
                .reason("Initial triage")
                .changedBy(manager)
                .changedAt(LocalDateTime.now().minusDays(2))
                .build();
        statusHistoryRepository.save(history1);

        IncidentStatusHistory history2 = IncidentStatusHistory.builder()
                .incident(incident2)
                .previousStatus(IncidentStatus.NEW)
                .newStatus(IncidentStatus.IN_PROGRESS)
                .comments("Backup service investigation started")
                .reason("Service restoration")
                .changedBy(manager)
                .changedAt(LocalDateTime.now().minusDays(4))
                .build();
        statusHistoryRepository.save(history2);

        IncidentStatusHistory history3 = IncidentStatusHistory.builder()
                .incident(incident2)
                .previousStatus(IncidentStatus.IN_PROGRESS)
                .newStatus(IncidentStatus.RESOLVED)
                .comments("Backup service restored and verified")
                .reason("Resolution completed")
                .changedBy(assignee)
                .changedAt(LocalDateTime.now().minusDays(1))
                .build();
        statusHistoryRepository.save(history3);

        // UC-I3: Create root cause records
        RootCauseRecord rca1 = RootCauseRecord.builder()
                .incident(incident2)
                .rootCauseAnalysis("The backup server ran out of disk space due to retention policy not being properly configured. The system attempted to write backups but failed silently.")
                .status("COMPLETED")
                .createdBy(manager)
                .completedAt(LocalDateTime.now().minusDays(1))
                .build();
        rootCauseRecordRepository.save(rca1);

        // UC-I3: Create lessons learned
        LessonLearned lesson1 = LessonLearned.builder()
                .incident(incident2)
                .lesson("Need better monitoring for disk space on critical systems")
                .improvementAction("Implement automated disk space alerts with thresholds at 80% and 90%")
                .actionOwnerId(assignee.getId())
                .actionDueDate(LocalDateTime.now().plusDays(7))
                .actionStatus("PENDING")
                .createdBy(manager)
                .build();
        lessonLearnedRepository.save(lesson1);

        LessonLearned lesson2 = LessonLearned.builder()
                .incident(incident2)
                .lesson("Backup failures should trigger immediate alerts, not fail silently")
                .improvementAction("Update backup monitoring to send alerts on any failure")
                .actionOwnerId(assignee.getId())
                .actionDueDate(LocalDateTime.now().plusDays(5))
                .actionStatus("IN_PROGRESS")
                .createdBy(manager)
                .build();
        lessonLearnedRepository.save(lesson2);

        // UC-I4: Link exceptions to incidents (if exceptions exist)
        List<AssessmentException> exceptions = exceptionRepository.findAll();
        if (!exceptions.isEmpty() && incident1 != null) {
            IncidentExceptionLink link1 = IncidentExceptionLink.builder()
                    .incident(incident1)
                    .exception(exceptions.get(0))
                    .linkageReason("Exception created due to security incident requiring temporary access")
                    .build();
            exceptionLinkRepository.save(link1);
        }

        log.info("Incident management data seeded successfully");
    }
}
