package com.smartgrc.backend.app.integration.repository;

import com.smartgrc.backend.app.integration.entity.IntegrationConfig;
import com.smartgrc.backend.app.integration.entity.IntegrationStatus;
import com.smartgrc.backend.app.integration.entity.IntegrationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntegrationConfigRepository extends JpaRepository<IntegrationConfig, Long> {
    List<IntegrationConfig> findByType(IntegrationType type);
    List<IntegrationConfig> findByStatus(IntegrationStatus status);
    List<IntegrationConfig> findByStatusAndSyncFrequencyMinutesIsNotNull(IntegrationStatus status);
}

