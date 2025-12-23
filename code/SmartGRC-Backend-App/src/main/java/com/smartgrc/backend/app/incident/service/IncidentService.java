package com.smartgrc.backend.app.incident.service;

import com.smartgrc.backend.app.incident.dto.IncidentRequest;
import com.smartgrc.backend.app.incident.dto.IncidentResponse;
import com.smartgrc.backend.app.incident.dto.IncidentTaskRequest;
import com.smartgrc.backend.app.incident.dto.IncidentTaskResponse;

import java.util.List;

public interface IncidentService {

    IncidentResponse createIncident(IncidentRequest request);

    IncidentResponse updateIncident(Long id, IncidentRequest request);

    IncidentResponse getIncident(Long id);

    List<IncidentResponse> getAllIncidents();

    void deleteIncident(Long id);

    // Task operations

    IncidentTaskResponse addTask(Long incidentId, IncidentTaskRequest request);

    IncidentTaskResponse updateTask(Long incidentId, Long taskId, IncidentTaskRequest request);

    void deleteTask(Long incidentId, Long taskId);

    List<IncidentTaskResponse> getTasks(Long incidentId);
}
