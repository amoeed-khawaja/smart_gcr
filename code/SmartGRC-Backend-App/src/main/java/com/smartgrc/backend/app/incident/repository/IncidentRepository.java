package com.smartgrc.backend.app.incident.repository;

import com.smartgrc.backend.app.incident.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
}
