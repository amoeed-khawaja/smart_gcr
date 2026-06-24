package com.smartgrc.backend.app.integration.service;

import com.smartgrc.backend.app.integration.dto.*;
import com.smartgrc.backend.app.integration.entity.*;
import com.smartgrc.backend.app.integration.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class IntegrationServiceImpl implements IntegrationService {

    private final IntegrationConfigRepository integrationConfigRepository;
    private final ApiTokenRepository apiTokenRepository;
    private final SyncJobRepository syncJobRepository;
    private final WebhookEventRepository webhookEventRepository;

    @Override
    public IntegrationConfigResponse createIntegration(IntegrationConfigRequest request) {
        IntegrationConfig config = IntegrationConfig.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .status(IntegrationStatus.INACTIVE)
                .baseUrl(request.getBaseUrl())
                .apiVersion(request.getApiVersion())
                .configJson(request.getConfigJson())
                .syncDirection(request.getSyncDirection())
                .syncFrequencyMinutes(request.getSyncFrequencyMinutes())
                .rateLimitPerMinute(request.getRateLimitPerMinute())
                .build();

        config = integrationConfigRepository.save(config);
        return toIntegrationResponse(config);
    }

    @Override
    public IntegrationConfigResponse updateIntegration(Long id, IntegrationConfigRequest request) {
        IntegrationConfig config = integrationConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Integration not found"));

        if (request.getName() != null) config.setName(request.getName());
        if (request.getDescription() != null) config.setDescription(request.getDescription());
        if (request.getType() != null) config.setType(request.getType());
        if (request.getBaseUrl() != null) config.setBaseUrl(request.getBaseUrl());
        if (request.getApiVersion() != null) config.setApiVersion(request.getApiVersion());
        if (request.getConfigJson() != null) config.setConfigJson(request.getConfigJson());
        if (request.getSyncDirection() != null) config.setSyncDirection(request.getSyncDirection());
        if (request.getSyncFrequencyMinutes() != null) config.setSyncFrequencyMinutes(request.getSyncFrequencyMinutes());
        if (request.getRateLimitPerMinute() != null) config.setRateLimitPerMinute(request.getRateLimitPerMinute());

        config = integrationConfigRepository.save(config);
        return toIntegrationResponse(config);
    }

    @Override
    @Transactional(readOnly = true)
    public IntegrationConfigResponse getIntegration(Long id) {
        IntegrationConfig config = integrationConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Integration not found"));
        return toIntegrationResponse(config);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IntegrationConfigResponse> getAllIntegrations() {
        return integrationConfigRepository.findAll().stream()
                .map(this::toIntegrationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteIntegration(Long id) {
        integrationConfigRepository.deleteById(id);
    }

    @Override
    public IntegrationConfigResponse activateIntegration(Long id) {
        IntegrationConfig config = integrationConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Integration not found"));
        config.setStatus(IntegrationStatus.ACTIVE);
        config = integrationConfigRepository.save(config);
        return toIntegrationResponse(config);
    }

    @Override
    public IntegrationConfigResponse deactivateIntegration(Long id) {
        IntegrationConfig config = integrationConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Integration not found"));
        config.setStatus(IntegrationStatus.INACTIVE);
        config = integrationConfigRepository.save(config);
        return toIntegrationResponse(config);
    }

    @Override
    public ApiTokenResponse createApiToken(Long integrationId, ApiTokenRequest request) {
        IntegrationConfig config = integrationConfigRepository.findById(integrationId)
                .orElseThrow(() -> new RuntimeException("Integration not found"));

        ApiToken token = ApiToken.builder()
                .integrationConfig(config)
                .name(request.getName())
                .tokenType(request.getTokenType())
                .tokenValue(request.getTokenValue()) // TODO: Encrypt
                .expiresAt(request.getExpiresAt())
                .isActive(true)
                .scopes(request.getScopes())
                .rateLimitPerMinute(request.getRateLimitPerMinute())
                .build();

        token = apiTokenRepository.save(token);
        return toTokenResponse(token);
    }

    @Override
    public ApiTokenResponse updateApiToken(Long id, ApiTokenRequest request) {
        ApiToken token = apiTokenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("API token not found"));

        if (request.getName() != null) token.setName(request.getName());
        if (request.getTokenType() != null) token.setTokenType(request.getTokenType());
        if (request.getTokenValue() != null) token.setTokenValue(request.getTokenValue()); // TODO: Encrypt
        if (request.getExpiresAt() != null) token.setExpiresAt(request.getExpiresAt());
        if (request.getScopes() != null) token.setScopes(request.getScopes());
        if (request.getRateLimitPerMinute() != null) token.setRateLimitPerMinute(request.getRateLimitPerMinute());

        token = apiTokenRepository.save(token);
        return toTokenResponse(token);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApiTokenResponse> getApiTokens(Long integrationId) {
        return apiTokenRepository.findByIntegrationConfigId(integrationId).stream()
                .map(this::toTokenResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteApiToken(Long id) {
        apiTokenRepository.deleteById(id);
    }

    @Override
    public SyncJobResponse triggerSync(Long integrationId, String syncType, String entityType) {
        IntegrationConfig config = integrationConfigRepository.findById(integrationId)
                .orElseThrow(() -> new RuntimeException("Integration not found"));

        SyncJob job = SyncJob.builder()
                .integrationConfig(config)
                .status(SyncJobStatus.PENDING)
                .syncType(syncType)
                .entityType(entityType)
                .maxRetries(3)
                .build();

        job = syncJobRepository.save(job);

        // TODO: Trigger actual sync in background
        job.setStatus(SyncJobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        job = syncJobRepository.save(job);

        return toSyncJobResponse(job);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SyncJobResponse> getSyncJobs(Long integrationId) {
        return syncJobRepository.findByIntegrationConfigId(integrationId).stream()
                .map(this::toSyncJobResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SyncJobResponse getSyncJob(Long id) {
        SyncJob job = syncJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sync job not found"));
        return toSyncJobResponse(job);
    }

    @Override
    public void processWebhook(Long integrationId, String eventType, String payload) {
        IntegrationConfig config = integrationConfigRepository.findById(integrationId)
                .orElseThrow(() -> new RuntimeException("Integration not found"));

        WebhookEvent event = WebhookEvent.builder()
                .integrationConfig(config)
                .eventType(eventType)
                .sourceSystem(config.getName())
                .payload(payload)
                .receivedAt(Instant.now())
                .status("RECEIVED")
                .build();

        event = webhookEventRepository.save(event);

        // TODO: Process webhook payload
        event.setStatus("PROCESSED");
        event.setProcessedAt(Instant.now());
        webhookEventRepository.save(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.integration.entity.WebhookEvent> getWebhookEvents(Long integrationId) {
        return webhookEventRepository.findByIntegrationConfigId(integrationId);
    }

    private IntegrationConfigResponse toIntegrationResponse(IntegrationConfig config) {
        return IntegrationConfigResponse.builder()
                .id(config.getId())
                .name(config.getName())
                .description(config.getDescription())
                .type(config.getType())
                .status(config.getStatus())
                .baseUrl(config.getBaseUrl())
                .apiVersion(config.getApiVersion())
                .configJson(config.getConfigJson())
                .syncDirection(config.getSyncDirection())
                .syncFrequencyMinutes(config.getSyncFrequencyMinutes())
                .lastSyncAt(config.getLastSyncAt())
                .lastSyncStatus(config.getLastSyncStatus())
                .lastSyncError(config.getLastSyncError())
                .rateLimitPerMinute(config.getRateLimitPerMinute())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    private ApiTokenResponse toTokenResponse(ApiToken token) {
        return ApiTokenResponse.builder()
                .id(token.getId())
                .integrationConfigId(token.getIntegrationConfig().getId())
                .name(token.getName())
                .tokenType(token.getTokenType())
                .expiresAt(token.getExpiresAt())
                .isActive(token.getIsActive())
                .lastUsedAt(token.getLastUsedAt())
                .scopes(token.getScopes())
                .rateLimitPerMinute(token.getRateLimitPerMinute())
                .createdAt(token.getCreatedAt())
                .updatedAt(token.getUpdatedAt())
                .build();
    }

    private SyncJobResponse toSyncJobResponse(SyncJob job) {
        return SyncJobResponse.builder()
                .id(job.getId())
                .integrationConfigId(job.getIntegrationConfig().getId())
                .integrationName(job.getIntegrationConfig().getName())
                .status(job.getStatus())
                .syncType(job.getSyncType())
                .entityType(job.getEntityType())
                .recordsProcessed(job.getRecordsProcessed())
                .recordsSuccessful(job.getRecordsSuccessful())
                .recordsFailed(job.getRecordsFailed())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .errorMessage(job.getErrorMessage())
                .transactionLog(job.getTransactionLog())
                .retryCount(job.getRetryCount())
                .nextRetryAt(job.getNextRetryAt())
                .build();
    }
}

