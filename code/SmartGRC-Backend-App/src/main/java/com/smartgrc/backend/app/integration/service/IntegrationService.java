package com.smartgrc.backend.app.integration.service;

import com.smartgrc.backend.app.integration.dto.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IntegrationService {
    IntegrationConfigResponse createIntegration(IntegrationConfigRequest request);
    IntegrationConfigResponse updateIntegration(Long id, IntegrationConfigRequest request);
    IntegrationConfigResponse getIntegration(Long id);
    List<IntegrationConfigResponse> getAllIntegrations();
    void deleteIntegration(Long id);
    IntegrationConfigResponse activateIntegration(Long id);
    IntegrationConfigResponse deactivateIntegration(Long id);
    
    ApiTokenResponse createApiToken(Long integrationId, ApiTokenRequest request);
    ApiTokenResponse updateApiToken(Long id, ApiTokenRequest request);
    List<ApiTokenResponse> getApiTokens(Long integrationId);
    void deleteApiToken(Long id);
    
    SyncJobResponse triggerSync(Long integrationId, String syncType, String entityType);
    List<SyncJobResponse> getSyncJobs(Long integrationId);
    SyncJobResponse getSyncJob(Long id);
    
    void processWebhook(Long integrationId, String eventType, String payload);
    List<com.smartgrc.backend.app.integration.entity.WebhookEvent> getWebhookEvents(Long integrationId);
}

