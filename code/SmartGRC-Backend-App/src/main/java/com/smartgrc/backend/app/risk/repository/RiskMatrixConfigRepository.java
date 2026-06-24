package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskMatrixConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UC-R3: Repository for risk matrix configurations.
 */
@Repository
public interface RiskMatrixConfigRepository extends JpaRepository<RiskMatrixConfig, Long> {

    Optional<RiskMatrixConfig> findByIsActiveTrue();

    Optional<RiskMatrixConfig> findByNameAndVersion(String name, String version);
}

