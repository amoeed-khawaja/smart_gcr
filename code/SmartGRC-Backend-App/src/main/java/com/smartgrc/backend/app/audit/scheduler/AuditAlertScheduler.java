package com.smartgrc.backend.app.audit.scheduler;

import com.smartgrc.backend.app.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * UC-U4: Scheduled task to generate overdue action item alerts.
 * Runs daily at 9 AM to check for overdue and approaching due date action items.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAlertScheduler {

    private final AuditService auditService;

    @Scheduled(cron = "0 0 9 * * ?") // Daily at 9 AM
    public void generateOverdueAlerts() {
        log.info("Starting scheduled task: Generate overdue action item alerts");
        try {
            auditService.generateOverdueAlerts();
            log.info("Completed scheduled task: Generate overdue action item alerts");
        } catch (Exception e) {
            log.error("Error generating overdue alerts", e);
        }
    }
}

