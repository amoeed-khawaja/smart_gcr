package com.smartgrc.backend.app.integration.repository;

import com.smartgrc.backend.app.integration.entity.ApiToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiTokenRepository extends JpaRepository<ApiToken, Long> {
    List<ApiToken> findByIntegrationConfigId(Long integrationConfigId);
    List<ApiToken> findByIsActiveTrue();
    List<ApiToken> findByExpiresAtBeforeAndIsActiveTrue(Instant date);
    Optional<ApiToken> findByIntegrationConfigIdAndIsActiveTrue(Long integrationConfigId);
}

