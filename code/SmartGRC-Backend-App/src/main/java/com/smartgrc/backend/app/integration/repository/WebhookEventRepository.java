package com.smartgrc.backend.app.integration.repository;

import com.smartgrc.backend.app.integration.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {
    List<WebhookEvent> findByIntegrationConfigId(Long integrationConfigId);
    List<WebhookEvent> findByStatus(String status);
    List<WebhookEvent> findByEventType(String eventType);
}

