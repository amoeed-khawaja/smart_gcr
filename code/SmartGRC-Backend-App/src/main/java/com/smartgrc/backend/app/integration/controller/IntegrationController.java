package com.smartgrc.backend.app.integration.controller;

import com.smartgrc.backend.app.integration.dto.*;
import com.smartgrc.backend.app.integration.entity.WebhookEvent;
import com.smartgrc.backend.app.integration.service.IntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/integrations")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class IntegrationController {

    private final IntegrationService integrationService;

    @PostMapping
    public ResponseEntity<IntegrationConfigResponse> createIntegration(@RequestBody IntegrationConfigRequest request) {
        return ResponseEntity.ok(integrationService.createIntegration(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IntegrationConfigResponse> updateIntegration(
            @PathVariable Long id, @RequestBody IntegrationConfigRequest request) {
        return ResponseEntity.ok(integrationService.updateIntegration(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IntegrationConfigResponse> getIntegration(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.getIntegration(id));
    }

    @GetMapping
    public ResponseEntity<List<IntegrationConfigResponse>> getAllIntegrations() {
        return ResponseEntity.ok(integrationService.getAllIntegrations());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIntegration(@PathVariable Long id) {
        integrationService.deleteIntegration(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<IntegrationConfigResponse> activateIntegration(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.activateIntegration(id));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<IntegrationConfigResponse> deactivateIntegration(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.deactivateIntegration(id));
    }

    @PostMapping("/{id}/tokens")
    public ResponseEntity<ApiTokenResponse> createApiToken(
            @PathVariable Long id, @RequestBody ApiTokenRequest request) {
        return ResponseEntity.ok(integrationService.createApiToken(id, request));
    }

    @PutMapping("/tokens/{tokenId}")
    public ResponseEntity<ApiTokenResponse> updateApiToken(
            @PathVariable Long tokenId, @RequestBody ApiTokenRequest request) {
        return ResponseEntity.ok(integrationService.updateApiToken(tokenId, request));
    }

    @GetMapping("/{id}/tokens")
    public ResponseEntity<List<ApiTokenResponse>> getApiTokens(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.getApiTokens(id));
    }

    @DeleteMapping("/tokens/{tokenId}")
    public ResponseEntity<Void> deleteApiToken(@PathVariable Long tokenId) {
        integrationService.deleteApiToken(tokenId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sync")
    public ResponseEntity<SyncJobResponse> triggerSync(
            @PathVariable Long id,
            @RequestParam String syncType,
            @RequestParam String entityType) {
        return ResponseEntity.ok(integrationService.triggerSync(id, syncType, entityType));
    }

    @GetMapping("/{id}/sync-jobs")
    public ResponseEntity<List<SyncJobResponse>> getSyncJobs(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.getSyncJobs(id));
    }

    @GetMapping("/sync-jobs/{jobId}")
    public ResponseEntity<SyncJobResponse> getSyncJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(integrationService.getSyncJob(jobId));
    }

    @PostMapping("/{id}/webhooks")
    public ResponseEntity<Void> processWebhook(
            @PathVariable Long id,
            @RequestParam String eventType,
            @RequestBody String payload) {
        integrationService.processWebhook(id, eventType, payload);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/webhooks")
    public ResponseEntity<List<WebhookEvent>> getWebhookEvents(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.getWebhookEvents(id));
    }
}

