package com.smartgrc.backend.app.incident.repository;

import com.smartgrc.backend.app.incident.entity.Incident;
import com.smartgrc.backend.app.incident.entity.IncidentTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentTaskRepository extends JpaRepository<IncidentTask, Long> {

    List<IncidentTask> findByIncident(Incident incident);

    List<IncidentTask> findByIncidentId(Long id);
}
