package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.integration.entity.*;
import com.smartgrc.backend.app.integration.repository.*;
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
 * UC-X2: Data seeder for integrations, API tokens, sync jobs, and webhook events.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(16)
public class IntegrationDataSeeder implements CommandLineRunner {

    private final IntegrationConfigRepository integrationConfigRepository;
    private final ApiTokenRepository apiTokenRepository;
    private final SyncJobRepository syncJobRepository;
    private final WebhookEventRepository webhookEventRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (integrationConfigRepository.count() > 0) {
            log.info("Integration data already exists, skipping seeder");
            return;
        }

        log.info("Seeding integration data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping integration seeder");
            return;
        }

        User adminUser = users.stream()
                .filter(u -> u.getUsername().equals("admin"))
                .findFirst()
                .orElse(users.get(0));

        // Create multiple integrations
        createIntegrations(adminUser);
        
        log.info("Integration data seeding completed");
    }

    private void createIntegrations(User user) {
        // Jira Integration (Active)
        IntegrationConfig jiraIntegration = IntegrationConfig.builder()
                .name("Jira Ticket System")
                .description("Integration with Jira for tracking GRC-related tickets and issues")
                .type(IntegrationType.TICKET_SYSTEM)
                .status(IntegrationStatus.ACTIVE)
                .baseUrl("https://company.atlassian.net")
                .apiVersion("3")
                .configJson("{\"projectKey\": \"GRC\", \"issueType\": \"Task\", \"priorityMapping\": {\"HIGH\": \"High\", \"MEDIUM\": \"Medium\", \"LOW\": \"Low\"}}")
                .syncDirection("BIDIRECTIONAL")
                .syncFrequencyMinutes(15)
                .lastSyncAt(Instant.now().minus(5, ChronoUnit.MINUTES))
                .lastSyncStatus("SUCCESS")
                .rateLimitPerMinute(100)
                .build();
        jiraIntegration.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        jiraIntegration.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        jiraIntegration = integrationConfigRepository.save(jiraIntegration);

        // Create API token for Jira
        ApiToken jiraToken = ApiToken.builder()
                .integrationConfig(jiraIntegration)
                .name("Jira API Token")
                .tokenType("BEARER")
                .tokenValue("encrypted_token_abc123xyz")
                .expiresAt(Instant.now().plus(365, ChronoUnit.DAYS))
                .isActive(true)
                .lastUsedAt(Instant.now().minus(5, ChronoUnit.MINUTES))
                .scopes("read:issue,write:issue,read:project")
                .rateLimitPerMinute(100)
                .build();
        jiraToken.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        jiraToken.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        apiTokenRepository.save(jiraToken);

        // Create sync jobs for Jira
        SyncJob jiraSync1 = SyncJob.builder()
                .integrationConfig(jiraIntegration)
                .status(SyncJobStatus.COMPLETED)
                .syncType("PULL")
                .entityType("RISK")
                .recordsProcessed(25)
                .recordsSuccessful(25)
                .recordsFailed(0)
                .startedAt(Instant.now().minus(15, ChronoUnit.MINUTES))
                .completedAt(Instant.now().minus(10, ChronoUnit.MINUTES))
                .transactionLog("{\"pulled\": 25, \"created\": 5, \"updated\": 20}")
                .retryCount(0)
                .maxRetries(3)
                .build();
        jiraSync1.setCreatedAt(toLocalDateTime(Instant.now().minus(15, ChronoUnit.MINUTES)));
        syncJobRepository.save(jiraSync1);

        SyncJob jiraSync2 = SyncJob.builder()
                .integrationConfig(jiraIntegration)
                .status(SyncJobStatus.RUNNING)
                .syncType("PUSH")
                .entityType("FINDING")
                .recordsProcessed(10)
                .recordsSuccessful(8)
                .recordsFailed(2)
                .startedAt(Instant.now().minus(2, ChronoUnit.MINUTES))
                .transactionLog("{\"pushed\": 10, \"success\": 8, \"failed\": 2}")
                .retryCount(0)
                .maxRetries(3)
                .build();
        jiraSync2.setCreatedAt(toLocalDateTime(Instant.now().minus(2, ChronoUnit.MINUTES)));
        syncJobRepository.save(jiraSync2);

        // ServiceNow CMDB Integration (Active)
        IntegrationConfig serviceNowIntegration = IntegrationConfig.builder()
                .name("ServiceNow CMDB")
                .description("Integration with ServiceNow Configuration Management Database for asset synchronization")
                .type(IntegrationType.CMDB)
                .status(IntegrationStatus.ACTIVE)
                .baseUrl("https://company.service-now.com")
                .apiVersion("v1")
                .configJson("{\"table\": \"cmdb_ci\", \"assetMapping\": {\"name\": \"name\", \"type\": \"sys_class_name\", \"owner\": \"owned_by\"}}")
                .syncDirection("PULL")
                .syncFrequencyMinutes(30)
                .lastSyncAt(Instant.now().minus(10, ChronoUnit.MINUTES))
                .lastSyncStatus("SUCCESS")
                .rateLimitPerMinute(200)
                .build();
        serviceNowIntegration.setCreatedAt(Instant.now().minus(45, ChronoUnit.DAYS));
        serviceNowIntegration.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        serviceNowIntegration = integrationConfigRepository.save(serviceNowIntegration);

        ApiToken serviceNowToken = ApiToken.builder()
                .integrationConfig(serviceNowIntegration)
                .name("ServiceNow OAuth Token")
                .tokenType("OAUTH2")
                .tokenValue("encrypted_oauth_token_xyz789")
                .expiresAt(Instant.now().plus(180, ChronoUnit.DAYS))
                .isActive(true)
                .lastUsedAt(Instant.now().minus(10, ChronoUnit.MINUTES))
                .scopes("read:asset,write:asset")
                .rateLimitPerMinute(200)
                .build();
        serviceNowToken.setCreatedAt(Instant.now().minus(45, ChronoUnit.DAYS));
        serviceNowToken.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        apiTokenRepository.save(serviceNowToken);

        SyncJob serviceNowSync = SyncJob.builder()
                .integrationConfig(serviceNowIntegration)
                .status(SyncJobStatus.COMPLETED)
                .syncType("PULL")
                .entityType("ASSET")
                .recordsProcessed(150)
                .recordsSuccessful(148)
                .recordsFailed(2)
                .startedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .completedAt(Instant.now().minus(10, ChronoUnit.MINUTES))
                .errorMessage("2 assets failed validation")
                .transactionLog("{\"pulled\": 150, \"created\": 45, \"updated\": 103, \"skipped\": 2}")
                .retryCount(0)
                .maxRetries(3)
                .build();
        serviceNowSync.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.MINUTES)));
        syncJobRepository.save(serviceNowSync);

        // Azure AD Identity Provider Integration (Active)
        IntegrationConfig azureAdIntegration = IntegrationConfig.builder()
                .name("Azure AD Identity Provider")
                .description("Integration with Azure Active Directory for user and role synchronization")
                .type(IntegrationType.IDP)
                .status(IntegrationStatus.ACTIVE)
                .baseUrl("https://login.microsoftonline.com")
                .apiVersion("v1.0")
                .configJson("{\"tenantId\": \"tenant-123\", \"appId\": \"app-456\", \"userMapping\": {\"email\": \"mail\", \"displayName\": \"displayName\"}}")
                .syncDirection("PULL")
                .syncFrequencyMinutes(60)
                .lastSyncAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .lastSyncStatus("SUCCESS")
                .rateLimitPerMinute(500)
                .build();
        azureAdIntegration.setCreatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        azureAdIntegration.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        azureAdIntegration = integrationConfigRepository.save(azureAdIntegration);

        ApiToken azureAdToken = ApiToken.builder()
                .integrationConfig(azureAdIntegration)
                .name("Azure AD Client Secret")
                .tokenType("OAUTH2")
                .tokenValue("encrypted_client_secret_azure")
                .expiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .isActive(true)
                .lastUsedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .scopes("User.Read.All,Group.Read.All")
                .rateLimitPerMinute(500)
                .build();
        azureAdToken.setCreatedAt(Instant.now().minus(30, ChronoUnit.DAYS));
        azureAdToken.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        apiTokenRepository.save(azureAdToken);

        // SIEM Integration (Inactive)
        IntegrationConfig siemIntegration = IntegrationConfig.builder()
                .name("Splunk SIEM")
                .description("Integration with Splunk SIEM for security event correlation")
                .type(IntegrationType.SIEM)
                .status(IntegrationStatus.INACTIVE)
                .baseUrl("https://splunk.company.com")
                .apiVersion("v2")
                .configJson("{\"index\": \"security\", \"sourcetypes\": [\"incident\", \"alert\"], \"timeRange\": \"24h\"}")
                .syncDirection("PULL")
                .syncFrequencyMinutes(5)
                .lastSyncAt(Instant.now().minus(7, ChronoUnit.DAYS))
                .lastSyncStatus("FAILED")
                .lastSyncError("Authentication failed: Invalid API key")
                .rateLimitPerMinute(50)
                .build();
        siemIntegration.setCreatedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        siemIntegration.setUpdatedAt(Instant.now().minus(7, ChronoUnit.DAYS));
        siemIntegration = integrationConfigRepository.save(siemIntegration);

        ApiToken siemToken = ApiToken.builder()
                .integrationConfig(siemIntegration)
                .name("Splunk API Key")
                .tokenType("API_KEY")
                .tokenValue("encrypted_api_key_splunk")
                .expiresAt(Instant.now().plus(180, ChronoUnit.DAYS))
                .isActive(false)
                .lastUsedAt(Instant.now().minus(7, ChronoUnit.DAYS))
                .scopes("read:event,search:event")
                .rateLimitPerMinute(50)
                .build();
        siemToken.setCreatedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        siemToken.setUpdatedAt(Instant.now().minus(7, ChronoUnit.DAYS));
        apiTokenRepository.save(siemToken);

        // Custom REST API Integration (Testing)
        IntegrationConfig customApiIntegration = IntegrationConfig.builder()
                .name("Custom GRC Tool API")
                .description("Integration with external GRC tool via REST API")
                .type(IntegrationType.CUSTOM_API)
                .status(IntegrationStatus.TESTING)
                .baseUrl("https://api.external-grc.com")
                .apiVersion("v1")
                .configJson("{\"endpoints\": {\"risks\": \"/api/risks\", \"controls\": \"/api/controls\"}, \"auth\": \"bearer\"}")
                .syncDirection("BIDIRECTIONAL")
                .syncFrequencyMinutes(null) // Manual only
                .rateLimitPerMinute(30)
                .build();
        customApiIntegration.setCreatedAt(Instant.now().minus(5, ChronoUnit.DAYS));
        customApiIntegration.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        customApiIntegration = integrationConfigRepository.save(customApiIntegration);

        ApiToken customApiToken = ApiToken.builder()
                .integrationConfig(customApiIntegration)
                .name("Custom API Bearer Token")
                .tokenType("BEARER")
                .tokenValue("encrypted_bearer_token_custom")
                .expiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .isActive(true)
                .scopes("read:all,write:all")
                .rateLimitPerMinute(30)
                .build();
        customApiToken.setCreatedAt(Instant.now().minus(5, ChronoUnit.DAYS));
        customApiToken.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        apiTokenRepository.save(customApiToken);

        // Create webhook events for active integrations
        WebhookEvent webhook1 = WebhookEvent.builder()
                .integrationConfig(jiraIntegration)
                .eventType("risk.created")
                .sourceSystem("Jira")
                .payload("{\"issueKey\": \"GRC-123\", \"summary\": \"New Risk Identified\", \"priority\": \"High\"}")
                .headers("{\"X-Atlassian-Webhook-Identifier\": \"webhook-123\"}")
                .receivedAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .processedAt(Instant.now().minus(1, ChronoUnit.HOURS).plusSeconds(5))
                .status("PROCESSED")
                .correlationId("corr-abc123")
                .build();
        webhook1.setCreatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.HOURS)));
        webhookEventRepository.save(webhook1);

        WebhookEvent webhook2 = WebhookEvent.builder()
                .integrationConfig(jiraIntegration)
                .eventType("finding.updated")
                .sourceSystem("Jira")
                .payload("{\"issueKey\": \"GRC-456\", \"status\": \"Resolved\", \"resolution\": \"Fixed\"}")
                .headers("{\"X-Atlassian-Webhook-Identifier\": \"webhook-123\"}")
                .receivedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .processedAt(Instant.now().minus(30, ChronoUnit.MINUTES).plusSeconds(3))
                .status("PROCESSED")
                .correlationId("corr-def456")
                .build();
        webhook2.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.MINUTES)));
        webhookEventRepository.save(webhook2);

        WebhookEvent webhook3 = WebhookEvent.builder()
                .integrationConfig(serviceNowIntegration)
                .eventType("asset.created")
                .sourceSystem("ServiceNow")
                .payload("{\"sysId\": \"asset-789\", \"name\": \"New Server\", \"type\": \"Server\"}")
                .headers("{\"X-ServiceNow-RequestId\": \"req-xyz\"}")
                .receivedAt(Instant.now().minus(15, ChronoUnit.MINUTES))
                .status("RECEIVED")
                .correlationId("corr-ghi789")
                .build();
        webhook3.setCreatedAt(toLocalDateTime(Instant.now().minus(15, ChronoUnit.MINUTES)));
        webhookEventRepository.save(webhook3);

        // Failed sync job
        SyncJob failedSync = SyncJob.builder()
                .integrationConfig(customApiIntegration)
                .status(SyncJobStatus.FAILED)
                .syncType("PULL")
                .entityType("CONTROL")
                .recordsProcessed(0)
                .recordsSuccessful(0)
                .recordsFailed(0)
                .startedAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .completedAt(Instant.now().minus(2, ChronoUnit.HOURS).plusSeconds(10))
                .errorMessage("Connection timeout: Unable to reach external API")
                .retryCount(2)
                .maxRetries(3)
                .nextRetryAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .build();
        failedSync.setCreatedAt(toLocalDateTime(Instant.now().minus(2, ChronoUnit.HOURS)));
        syncJobRepository.save(failedSync);
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}

