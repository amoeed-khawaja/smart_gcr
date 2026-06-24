package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.system.entity.ConfigChangeLog;
import com.smartgrc.backend.app.system.entity.SystemSetting;
import com.smartgrc.backend.app.system.repository.ConfigChangeLogRepository;
import com.smartgrc.backend.app.system.repository.SystemSettingRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * UC-Z1: Data seeder for system settings and configuration change logs.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(17)
public class SystemSettingsDataSeeder implements CommandLineRunner {

    private final SystemSettingRepository settingRepository;
    private final ConfigChangeLogRepository changeLogRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        try {
            // Wait a bit for schema creation to complete
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        try {
            if (settingRepository.count() > 0) {
                log.info("System settings already exist, skipping seeder");
                return;
            }
        } catch (Exception e) {
            log.warn("Table may not exist yet, will retry: {}", e.getMessage());
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }

        log.info("Seeding system settings data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping system settings seeder");
            return;
        }

        User adminUser = users.stream()
                .filter(u -> u.getUsername().equals("admin"))
                .findFirst()
                .orElse(users.get(0));

        // Create system settings
        List<SystemSetting> settings = createSystemSettings();
        
        // Create configuration change logs
        createConfigChangeLogs(settings, adminUser);
        
        log.info("System settings data seeding completed");
    }

    private List<SystemSetting> createSystemSettings() {
        // Risk Management Settings
        SystemSetting riskMatrixScale = SystemSetting.builder()
                .key("risk.matrix.scale")
                .value("5")
                .description("Risk matrix scale (1-5 or 1-10)")
                .category("RISK")
                .dataType("NUMBER")
                .defaultValue("5")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"min\": 1, \"max\": 10, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        riskMatrixScale.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        riskMatrixScale.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        riskMatrixScale = settingRepository.save(riskMatrixScale);

        SystemSetting riskThreshold = SystemSetting.builder()
                .key("risk.threshold.critical")
                .value("16")
                .description("Risk score threshold for critical risks (likelihood * impact)")
                .category("RISK")
                .dataType("NUMBER")
                .defaultValue("16")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"min\": 1, \"max\": 25, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        riskThreshold.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        riskThreshold.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        riskThreshold = settingRepository.save(riskThreshold);

        // Audit Settings
        SystemSetting auditRetentionDays = SystemSetting.builder()
                .key("audit.retention.days")
                .value("2555")
                .description("Number of days to retain audit records (7 years default)")
                .category("AUDIT")
                .dataType("NUMBER")
                .defaultValue("2555")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(true)
                .validationRule("{\"min\": 365, \"max\": 3650, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        auditRetentionDays.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        auditRetentionDays.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        auditRetentionDays = settingRepository.save(auditRetentionDays);

        SystemSetting auditAutoCloseDays = SystemSetting.builder()
                .key("audit.auto-close.days")
                .value("90")
                .description("Automatically close audits after this many days of inactivity")
                .category("AUDIT")
                .dataType("NUMBER")
                .defaultValue("90")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"min\": 30, \"max\": 365, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        auditAutoCloseDays.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        auditAutoCloseDays.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        auditAutoCloseDays = settingRepository.save(auditAutoCloseDays);

        // Notification Settings
        SystemSetting emailEnabled = SystemSetting.builder()
                .key("notification.email.enabled")
                .value("true")
                .description("Enable email notifications")
                .category("NOTIFICATION")
                .dataType("BOOLEAN")
                .defaultValue("true")
                .isEncrypted(false)
                .requiresRestart(true)
                .requiresSuperAdmin(false)
                .validationRule("{\"type\": \"boolean\"}")
                .isActive(true)
                .build();
        emailEnabled.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        emailEnabled.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        emailEnabled = settingRepository.save(emailEnabled);

        SystemSetting emailSmtpHost = SystemSetting.builder()
                .key("notification.email.smtp.host")
                .value("smtp.company.com")
                .description("SMTP server hostname")
                .category("NOTIFICATION")
                .dataType("STRING")
                .defaultValue("smtp.company.com")
                .isEncrypted(false)
                .requiresRestart(true)
                .requiresSuperAdmin(false)
                .validationRule("{\"type\": \"string\", \"maxLength\": 255}")
                .isActive(true)
                .build();
        emailSmtpHost.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        emailSmtpHost.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        emailSmtpHost = settingRepository.save(emailSmtpHost);

        SystemSetting emailSmtpPassword = SystemSetting.builder()
                .key("notification.email.smtp.password")
                .value("encrypted_password_here")
                .description("SMTP server password")
                .category("NOTIFICATION")
                .dataType("STRING")
                .defaultValue("")
                .isEncrypted(true)
                .requiresRestart(true)
                .requiresSuperAdmin(true)
                .validationRule("{\"type\": \"string\"}")
                .isActive(true)
                .build();
        emailSmtpPassword.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        emailSmtpPassword.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        emailSmtpPassword = settingRepository.save(emailSmtpPassword);

        // Security Settings
        SystemSetting sessionTimeout = SystemSetting.builder()
                .key("security.session.timeout.minutes")
                .value("30")
                .description("User session timeout in minutes")
                .category("SECURITY")
                .dataType("NUMBER")
                .defaultValue("30")
                .isEncrypted(false)
                .requiresRestart(true)
                .requiresSuperAdmin(false)
                .validationRule("{\"min\": 5, \"max\": 480, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        sessionTimeout.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        sessionTimeout.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        sessionTimeout = settingRepository.save(sessionTimeout);

        SystemSetting passwordMinLength = SystemSetting.builder()
                .key("security.password.minLength")
                .value("12")
                .description("Minimum password length")
                .category("SECURITY")
                .dataType("NUMBER")
                .defaultValue("12")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(true)
                .validationRule("{\"min\": 8, \"max\": 32, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        passwordMinLength.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        passwordMinLength.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        passwordMinLength = settingRepository.save(passwordMinLength);

        // General Settings
        SystemSetting appName = SystemSetting.builder()
                .key("app.name")
                .value("SmartGRC")
                .description("Application name")
                .category("GENERAL")
                .dataType("STRING")
                .defaultValue("SmartGRC")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"type\": \"string\", \"maxLength\": 100}")
                .isActive(true)
                .build();
        appName.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        appName.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        appName = settingRepository.save(appName);

        SystemSetting appVersion = SystemSetting.builder()
                .key("app.version")
                .value("1.0.0")
                .description("Application version")
                .category("GENERAL")
                .dataType("STRING")
                .defaultValue("1.0.0")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"type\": \"string\", \"pattern\": \"^\\\\d+\\\\.\\\\d+\\\\.\\\\d+$\"}")
                .isActive(true)
                .build();
        appVersion.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        appVersion.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        appVersion = settingRepository.save(appVersion);

        SystemSetting timezone = SystemSetting.builder()
                .key("app.timezone")
                .value("UTC")
                .description("Application timezone")
                .category("GENERAL")
                .dataType("STRING")
                .defaultValue("UTC")
                .isEncrypted(false)
                .requiresRestart(true)
                .requiresSuperAdmin(false)
                .validationRule("{\"type\": \"string\", \"enum\": [\"UTC\", \"America/New_York\", \"Europe/London\", \"Asia/Dubai\"]}")
                .isActive(true)
                .build();
        timezone.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        timezone.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        timezone = settingRepository.save(timezone);

        // Compliance Settings
        SystemSetting complianceReviewFrequency = SystemSetting.builder()
                .key("compliance.review.frequency.months")
                .value("12")
                .description("Default compliance review frequency in months")
                .category("COMPLIANCE")
                .dataType("NUMBER")
                .defaultValue("12")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"min\": 1, \"max\": 24, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        complianceReviewFrequency.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        complianceReviewFrequency.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        complianceReviewFrequency = settingRepository.save(complianceReviewFrequency);

        // Policy Settings
        SystemSetting policyAcknowledgmentRequired = SystemSetting.builder()
                .key("policy.acknowledgment.required")
                .value("true")
                .description("Require user acknowledgment for all published policies")
                .category("POLICY")
                .dataType("BOOLEAN")
                .defaultValue("true")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"type\": \"boolean\"}")
                .isActive(true)
                .build();
        policyAcknowledgmentRequired.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        policyAcknowledgmentRequired.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        policyAcknowledgmentRequired = settingRepository.save(policyAcknowledgmentRequired);

        SystemSetting policyReviewFrequency = SystemSetting.builder()
                .key("policy.review.frequency.months")
                .value("12")
                .description("Default policy review frequency in months")
                .category("POLICY")
                .dataType("NUMBER")
                .defaultValue("12")
                .isEncrypted(false)
                .requiresRestart(false)
                .requiresSuperAdmin(false)
                .validationRule("{\"min\": 6, \"max\": 36, \"type\": \"integer\"}")
                .isActive(true)
                .build();
        policyReviewFrequency.setCreatedAt(Instant.now().minus(90, ChronoUnit.DAYS));
        policyReviewFrequency.setUpdatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        policyReviewFrequency = settingRepository.save(policyReviewFrequency);

        return List.of(
                riskMatrixScale, riskThreshold, auditRetentionDays, auditAutoCloseDays,
                emailEnabled, emailSmtpHost, emailSmtpPassword, sessionTimeout, passwordMinLength,
                appName, appVersion, timezone, complianceReviewFrequency,
                policyAcknowledgmentRequired, policyReviewFrequency
        );
    }

    private void createConfigChangeLogs(List<SystemSetting> settings, User adminUser) {
        // Log changes for risk matrix scale
        SystemSetting riskMatrix = settings.stream()
                .filter(s -> s.getKey().equals("risk.matrix.scale"))
                .findFirst()
                .orElse(null);

        if (riskMatrix != null) {
            ConfigChangeLog log1 = ConfigChangeLog.builder()
                    .setting(riskMatrix)
                    .settingKey(riskMatrix.getKey())
                    .oldValue("4")
                    .newValue("5")
                    .changedAt(Instant.now().minus(30, ChronoUnit.DAYS))
                    .changedBy(adminUser)
                    .changeReason("Upgraded risk matrix to 5x5 scale for better granularity")
                    .requiresRestart(false)
                    .restartApplied(false)
                    .build();
            log1.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
            changeLogRepository.save(log1);
        }

        // Log changes for audit retention
        SystemSetting auditRetention = settings.stream()
                .filter(s -> s.getKey().equals("audit.retention.days"))
                .findFirst()
                .orElse(null);

        if (auditRetention != null) {
            ConfigChangeLog log2 = ConfigChangeLog.builder()
                    .setting(auditRetention)
                    .settingKey(auditRetention.getKey())
                    .oldValue("1825")
                    .newValue("2555")
                    .changedAt(Instant.now().minus(20, ChronoUnit.DAYS))
                    .changedBy(adminUser)
                    .changeReason("Extended retention period to 7 years for regulatory compliance")
                    .requiresRestart(false)
                    .restartApplied(false)
                    .build();
            log2.setCreatedAt(toLocalDateTime(Instant.now().minus(20, ChronoUnit.DAYS)));
            changeLogRepository.save(log2);
        }

        // Log changes for email settings
        SystemSetting emailEnabled = settings.stream()
                .filter(s -> s.getKey().equals("notification.email.enabled"))
                .findFirst()
                .orElse(null);

        if (emailEnabled != null) {
            ConfigChangeLog log3 = ConfigChangeLog.builder()
                    .setting(emailEnabled)
                    .settingKey(emailEnabled.getKey())
                    .oldValue("false")
                    .newValue("true")
                    .changedAt(Instant.now().minus(15, ChronoUnit.DAYS))
                    .changedBy(adminUser)
                    .changeReason("Enabled email notifications for better user engagement")
                    .requiresRestart(true)
                    .restartApplied(true)
                    .build();
            log3.setCreatedAt(toLocalDateTime(Instant.now().minus(15, ChronoUnit.DAYS)));
            changeLogRepository.save(log3);
        }

        // Log changes for session timeout
        SystemSetting sessionTimeout = settings.stream()
                .filter(s -> s.getKey().equals("security.session.timeout.minutes"))
                .findFirst()
                .orElse(null);

        if (sessionTimeout != null) {
            ConfigChangeLog log4 = ConfigChangeLog.builder()
                    .setting(sessionTimeout)
                    .settingKey(sessionTimeout.getKey())
                    .oldValue("60")
                    .newValue("30")
                    .changedAt(Instant.now().minus(10, ChronoUnit.DAYS))
                    .changedBy(adminUser)
                    .changeReason("Reduced session timeout for enhanced security")
                    .requiresRestart(true)
                    .restartApplied(true)
                    .build();
            log4.setCreatedAt(toLocalDateTime(Instant.now().minus(10, ChronoUnit.DAYS)));
            changeLogRepository.save(log4);
        }

        // Log changes for password policy
        SystemSetting passwordMinLength = settings.stream()
                .filter(s -> s.getKey().equals("security.password.minLength"))
                .findFirst()
                .orElse(null);

        if (passwordMinLength != null) {
            ConfigChangeLog log5 = ConfigChangeLog.builder()
                    .setting(passwordMinLength)
                    .settingKey(passwordMinLength.getKey())
                    .oldValue("8")
                    .newValue("12")
                    .changedAt(Instant.now().minus(5, ChronoUnit.DAYS))
                    .changedBy(adminUser)
                    .changeReason("Strengthened password policy to meet security standards")
                    .requiresRestart(false)
                    .restartApplied(false)
                    .build();
            log5.setCreatedAt(toLocalDateTime(Instant.now().minus(5, ChronoUnit.DAYS)));
            changeLogRepository.save(log5);
        }
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}

