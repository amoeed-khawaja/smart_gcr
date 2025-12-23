package com.smartgrc.backend.app.compliance.repository;

import com.smartgrc.backend.app.compliance.entity.ControlRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ControlRequirementRepository extends JpaRepository<ControlRequirement, Long> {
}
