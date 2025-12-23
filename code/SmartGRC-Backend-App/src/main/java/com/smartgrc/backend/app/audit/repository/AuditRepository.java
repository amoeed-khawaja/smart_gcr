package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.Audit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditRepository extends JpaRepository<Audit, Long> {

    boolean existsByCodeIgnoreCase(String code);
}
