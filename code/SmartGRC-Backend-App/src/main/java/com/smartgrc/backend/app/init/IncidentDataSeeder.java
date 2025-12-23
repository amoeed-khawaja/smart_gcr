package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.incident.entity.Incident;
import com.smartgrc.backend.app.incident.entity.IncidentSeverity;
import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import com.smartgrc.backend.app.incident.entity.IncidentType;
import com.smartgrc.backend.app.incident.entity.IncidentTask;
import com.smartgrc.backend.app.incident.repository.IncidentRepository;
import com.smartgrc.backend.app.incident.repository.IncidentTaskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Order(4)
public class IncidentDataSeeder implements CommandLineRunner {

    private final IncidentRepository incidentRepository;
    private final IncidentTaskRepository incidentTaskRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        // Don’t reseed if incidents already exist
        if (incidentRepository.count() > 0) {
            System.out.println(">>> IncidentDataSeeder: incidents already exist, skipping.");
            return;
        }

        // We rely on UserDataSeeder having created these users
        User admin = userRepository.findByUsername("admin").orElse(null);
        User riskManager = userRepository.findByUsername("risk_manager").orElse(null);
        User grcAdmin = userRepository.findByUsername("grc_admin").orElse(null);

        if (admin == null || riskManager == null || grcAdmin == null) {
            System.out.println(">>> IncidentDataSeeder: required users not found (admin / risk_manager / grc_admin). Skipping incident seeding.");
            return;
        }

        System.out.println(">>> IncidentDataSeeder: seeding sample incidents and tasks...");

        // --------------------------------------------------------
        //  INCIDENT 1 – Unauthorized access to admin portal
        // --------------------------------------------------------
        Incident inc1 = Incident.builder()
                .title("Unauthorized access to admin portal")
                .description("Suspicious login to admin portal from unknown IP address outside office hours.")
                .type(IncidentType.SECURITY_INCIDENT)
                .impact("Confidentiality")
                .severity(IncidentSeverity.HIGH)
                .status(IncidentStatus.OPEN)
                .discoveredAt(LocalDateTime.now().minusDays(2))
                .resolvedAt(null)
                .incidentManager(admin)
                .assignee(riskManager)
                .build();

        inc1 = incidentRepository.save(inc1);

        IncidentTask inc1Task1 = new IncidentTask();
        inc1Task1.setIncident(inc1);
        inc1Task1.setTitle("Disable compromised accounts and reset passwords");
        inc1Task1.setDescription("Disable affected user accounts in AD and trigger password reset workflow.");
        inc1Task1.setAssignee(riskManager);
        inc1Task1.setStatus("OPEN");
        inc1Task1.setDueDate(LocalDate.now().plusDays(1));
        incidentTaskRepository.save(inc1Task1);

        IncidentTask inc1Task2 = new IncidentTask();
        inc1Task2.setIncident(inc1);
        inc1Task2.setTitle("Review access logs");
        inc1Task2.setDescription("Review last 30 days of access logs for suspicious activity related to this incident.");
        inc1Task2.setAssignee(grcAdmin);
        inc1Task2.setStatus("OPEN");
        inc1Task2.setDueDate(LocalDate.now().plusDays(3));
        incidentTaskRepository.save(inc1Task2);

        // --------------------------------------------------------
        //  INCIDENT 2 – Phishing email campaign
        // --------------------------------------------------------
        Incident inc2 = Incident.builder()
                .title("Phishing email campaign reported by staff")
                .description("Multiple employees received a phishing email posing as IT support asking for credentials.")
                .type(IncidentType.SECURITY_INCIDENT)
                .impact("Confidentiality")
                .severity(IncidentSeverity.MEDIUM)
                .status(IncidentStatus.IN_PROGRESS)
                .discoveredAt(LocalDateTime.now().minusDays(1))
                .resolvedAt(null)
                .reporter(grcAdmin)
                .assignee(riskManager)
                .build();

        inc2 = incidentRepository.save(inc2);

        IncidentTask inc2Task1 = new IncidentTask();
        inc2Task1.setIncident(inc2);
        inc2Task1.setTitle("Send advisory email to all staff");
        inc2Task1.setDescription("Notify all staff about the phishing campaign and remind them not to click suspicious links.");
        inc2Task1.setAssignee(admin);
        inc2Task1.setStatus("OPEN");
        inc2Task1.setDueDate(LocalDate.now().plusDays(1));
        incidentTaskRepository.save(inc2Task1);

        // --------------------------------------------------------
        //  INCIDENT 3 – ERP production outage
        // --------------------------------------------------------
        Incident inc3 = Incident.builder()
                .title("ERP production outage")
                .description("Main ERP system unavailable for 45 minutes due to database connectivity issues.")
                .type(IncidentType.SERVICE_DISRUPTION)
                .impact("Availability")
                .severity(IncidentSeverity.CRITICAL)
                .status(IncidentStatus.RESOLVED)
                .discoveredAt(LocalDateTime.now().minusHours(10))
                .resolvedAt(LocalDateTime.now().minusHours(9))
                .reporter(riskManager)
                .assignee(grcAdmin)
                .build();

        inc3 = incidentRepository.save(inc3);

        IncidentTask inc3Task1 = new IncidentTask();
        inc3Task1.setIncident(inc3);
        inc3Task1.setTitle("Root cause analysis (RCA)");
        inc3Task1.setDescription("Perform RCA and document corrective and preventive actions.");
        inc3Task1.setAssignee(riskManager);
        inc3Task1.setStatus("IN_PROGRESS");
        inc3Task1.setDueDate(LocalDate.now().plusDays(5));
        incidentTaskRepository.save(inc3Task1);

        System.out.println(">>> IncidentDataSeeder: seeding completed.");
    }
}
