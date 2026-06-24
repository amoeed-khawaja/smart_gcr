package com.smartgrc.backend.app.integration.repository;

import com.smartgrc.backend.app.integration.entity.SyncJob;
import com.smartgrc.backend.app.integration.entity.SyncJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SyncJobRepository extends JpaRepository<SyncJob, Long> {
    List<SyncJob> findByIntegrationConfigId(Long integrationConfigId);
    List<SyncJob> findByStatus(SyncJobStatus status);
    List<SyncJob> findByStatusOrderByStartedAtDesc(SyncJobStatus status);
}

