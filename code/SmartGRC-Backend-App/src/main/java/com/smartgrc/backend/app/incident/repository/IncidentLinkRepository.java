package com.smartgrc.backend.app.incident.repository;

import com.smartgrc.backend.app.incident.entity.Incident;
import com.smartgrc.backend.app.incident.entity.IncidentLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentLinkRepository extends JpaRepository<IncidentLink, Long> {

    List<IncidentLink> findByIncident(Incident incident);
}
