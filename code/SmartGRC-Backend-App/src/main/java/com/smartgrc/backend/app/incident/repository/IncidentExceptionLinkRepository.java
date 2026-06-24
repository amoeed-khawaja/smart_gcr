package com.smartgrc.backend.app.incident.repository;

import com.smartgrc.backend.app.incident.entity.IncidentExceptionLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentExceptionLinkRepository extends JpaRepository<IncidentExceptionLink, Long> {
    List<IncidentExceptionLink> findByIncidentId(Long incidentId);
    List<IncidentExceptionLink> findByExceptionId(Long exceptionId);
}

