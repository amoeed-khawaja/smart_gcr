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

    // ----------------------------------------------------------------------
    // UC-I2: Incident Workflow & Status
    // ----------------------------------------------------------------------
    IncidentResponse updateIncidentStatus(Long id, com.smartgrc.backend.app.incident.dto.UpdateIncidentStatusRequest request, Long currentUserId);
    List<com.smartgrc.backend.app.incident.dto.IncidentStatusHistoryResponse> getStatusHistory(Long incidentId);
    IncidentResponse reopenIncident(Long id, String reason, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-I3: Root Cause & Lessons Learned
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse createRootCauseRecord(Long incidentId, com.smartgrc.backend.app.incident.dto.RootCauseRecordRequest request, Long currentUserId);
    com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse updateRootCauseRecord(Long recordId, com.smartgrc.backend.app.incident.dto.RootCauseRecordRequest request, Long currentUserId);
    com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse getRootCauseRecord(Long incidentId);
    com.smartgrc.backend.app.incident.dto.LessonLearnedResponse createLessonLearned(Long incidentId, com.smartgrc.backend.app.incident.dto.LessonLearnedRequest request, Long currentUserId);
    com.smartgrc.backend.app.incident.dto.LessonLearnedResponse updateLessonLearned(Long lessonId, com.smartgrc.backend.app.incident.dto.LessonLearnedRequest request, Long currentUserId);
    void deleteLessonLearned(Long lessonId);
    List<com.smartgrc.backend.app.incident.dto.LessonLearnedResponse> getLessonsLearned(Long incidentId);

    // ----------------------------------------------------------------------
    // UC-I4: Exceptions Lifecycle with Incident Context
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkResponse linkExceptionToIncident(Long incidentId, com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkRequest request);
    void unlinkExceptionFromIncident(Long linkId);
    List<com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkResponse> getIncidentExceptions(Long incidentId);
    void triggerExceptionAutoReview(Long incidentId); // UC-I4: Auto review when incident closed
}
