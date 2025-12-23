package com.smartgrc.backend.app.compliance.repository;

import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplianceRequirementRepository extends JpaRepository<ComplianceRequirement, Long> {
}
