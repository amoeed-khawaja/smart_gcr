package com.smartgrc.backend.app.compliance.repository;

import com.smartgrc.backend.app.compliance.entity.Control;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceControlRepository extends JpaRepository<Control, Long> {
}
