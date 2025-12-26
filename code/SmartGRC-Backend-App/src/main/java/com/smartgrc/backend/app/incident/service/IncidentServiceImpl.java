package com.smartgrc.backend.app.incident.service;

import com.smartgrc.backend.app.incident.dto.IncidentRequest;
import com.smartgrc.backend.app.incident.dto.IncidentResponse;
import com.smartgrc.backend.app.incident.dto.IncidentTaskRequest;
import com.smartgrc.backend.app.incident.dto.IncidentTaskResponse;
import com.smartgrc.backend.app.incident.entity.Incident;
import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import com.smartgrc.backend.app.incident.entity.IncidentTask;
import com.smartgrc.backend.app.incident.repository.IncidentRepository;
import com.smartgrc.backend.app.incident.repository.IncidentTaskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentTaskRepository incidentTaskRepository;
    private final UserRepository userRepository;
    
    // New repositories for UC-I2, UC-I3, UC-I4
    private final com.smartgrc.backend.app.incident.repository.IncidentStatusHistoryRepository statusHistoryRepository;
    private final com.smartgrc.backend.app.incident.repository.RootCauseRecordRepository rootCauseRecordRepository;
    private final com.smartgrc.backend.app.incident.repository.LessonLearnedRepository lessonLearnedRepository;
    private final com.smartgrc.backend.app.incident.repository.IncidentExceptionLinkRepository exceptionLinkRepository;
    private final com.smartgrc.backend.app.assessment.repository.AssessmentExceptionRepository exceptionRepository;

    // --------------------------------------------------
    // INCIDENT CRUD
    // --------------------------------------------------

    @Override
    public IncidentResponse createIncident(IncidentRequest request) {
        Incident incident = new Incident();
        mapToEntity(request, incident);

        if (request.getStatus() == null) {
            incident.setStatus(IncidentStatus.NEW); // UC-I1: Default to NEW
        } else {
            incident.setStatus(request.getStatus());
        }

        Incident saved = incidentRepository.save(incident);
        return toResponse(saved);
    }

    @Override
    public IncidentResponse updateIncident(Long id, IncidentRequest request) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + id));

        mapToEntity(request, incident);
        if (request.getStatus() != null) {
            incident.setStatus(request.getStatus());
        }

        Incident saved = incidentRepository.save(incident);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentResponse getIncident(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + id));
        return toResponse(incident);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> getAllIncidents() {
        return incidentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteIncident(Long id) {
        if (!incidentRepository.existsById(id)) {
            throw new EntityNotFoundException("Incident not found: " + id);
        }

        // Delete tasks first to avoid FK issues (if cascade not configured)
        List<IncidentTask> tasks = incidentTaskRepository.findByIncidentId(id);
        incidentTaskRepository.deleteAll(tasks);

        incidentRepository.deleteById(id);
    }

    // --------------------------------------------------
    // TASKS
    // --------------------------------------------------

    @Override
    public IncidentTaskResponse addTask(Long incidentId, IncidentTaskRequest request) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + incidentId));

        IncidentTask task = new IncidentTask();
        task.setIncident(incident);
        mapTaskToEntity(request, task);

        IncidentTask saved = incidentTaskRepository.save(task);
        return toTaskResponse(saved);
    }

    @Override
    public IncidentTaskResponse updateTask(Long incidentId, Long taskId, IncidentTaskRequest request) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + incidentId));

        IncidentTask task = incidentTaskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Incident task not found: " + taskId));

        if (!task.getIncident().getId().equals(incident.getId())) {
            throw new IllegalArgumentException("Task does not belong to this incident");
        }

        mapTaskToEntity(request, task);
        IncidentTask saved = incidentTaskRepository.save(task);
        return toTaskResponse(saved);
    }

    @Override
    public void deleteTask(Long incidentId, Long taskId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + incidentId));

        IncidentTask task = incidentTaskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Incident task not found: " + taskId));

        if (!task.getIncident().getId().equals(incident.getId())) {
            throw new IllegalArgumentException("Task does not belong to this incident");
        }

        incidentTaskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentTaskResponse> getTasks(Long incidentId) {
        if (!incidentRepository.existsById(incidentId)) {
            throw new EntityNotFoundException("Incident not found: " + incidentId);
        }

        return incidentTaskRepository.findByIncidentId(incidentId).stream()
                .map(this::toTaskResponse)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private void mapToEntity(IncidentRequest request, Incident incident) {
        incident.setTitle(request.getTitle());
        incident.setDescription(request.getDescription());
        incident.setType(request.getType());
        incident.setImpact(request.getImpact());
        incident.setSeverity(request.getSeverity());
        incident.setDiscoveredAt(request.getDiscoveredAt());
        incident.setResolvedAt(request.getResolvedAt());
        
        // UC-I1: Enhanced fields
        incident.setAffectedAssets(request.getAffectedAssets());
        incident.setContainmentActions(request.getContainmentActions());
        if (request.getRequiresRegulatoryNotification() != null) {
            incident.setRequiresRegulatoryNotification(request.getRequiresRegulatoryNotification());
        }
        incident.setRegulatoryNotificationDeadline(request.getRegulatoryNotificationDeadline());
        if (request.getRequiresSignOff() != null) {
            incident.setRequiresSignOff(request.getRequiresSignOff());
        }
        if (request.getIsFalsePositive() != null) {
            incident.setIsFalsePositive(request.getIsFalsePositive());
        }
        if (request.getIsMajorIncident() != null) {
            incident.setIsMajorIncident(request.getIsMajorIncident());
        }
        incident.setPriority(request.getPriority());
        incident.setOccurrenceDateTime(request.getOccurrenceDateTime());

        if (request.getIncidentManagerId() != null) {
            User manager = userRepository.findById(request.getIncidentManagerId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getIncidentManagerId()));
            incident.setIncidentManager(manager);
        } else {
            incident.setIncidentManager(null);
        }

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getAssigneeId()));
            incident.setAssignee(assignee);
        } else {
            incident.setAssignee(null);
        }

        if (request.getReporterId() != null) {
            User reporter = userRepository.findById(request.getReporterId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getReporterId()));
            incident.setReporter(reporter);
        } else {
            incident.setReporter(null);
        }
    }

    private IncidentResponse toResponse(Incident incident) {

        // We fetch tasks by repository to avoid assuming a collection field on Incident
        List<IncidentTask> tasks = incidentTaskRepository.findByIncidentId(incident.getId());

        return IncidentResponse.builder()
                .id(incident.getId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .type(incident.getType())
                .impact(incident.getImpact())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .discoveredAt(incident.getDiscoveredAt())
                .resolvedAt(incident.getResolvedAt())
                .incidentManagerId(
                        incident.getIncidentManager() != null
                                ? incident.getIncidentManager().getId()
                                : null
                )
                .incidentManagerUsername(
                        incident.getIncidentManager() != null
                                ? incident.getIncidentManager().getUsername()
                                : null
                )
                .assigneeId(
                        incident.getAssignee() != null
                                ? incident.getAssignee().getId()
                                : null
                )
                .assigneeUsername(
                        incident.getAssignee() != null
                                ? incident.getAssignee().getUsername()
                                : null
                )
                .reporterId(
                        incident.getReporter() != null
                                ? incident.getReporter().getId()
                                : null
                )
                .reporterUsername(
                        incident.getReporter() != null
                                ? incident.getReporter().getUsername()
                                : null
                )
                .tasks(
                        tasks.stream()
                                .map(this::toTaskSummary)
                                .collect(Collectors.toList())
                )
                // UC-I1: Enhanced fields
                .affectedAssets(incident.getAffectedAssets())
                .containmentActions(incident.getContainmentActions())
                .requiresRegulatoryNotification(incident.getRequiresRegulatoryNotification())
                .regulatoryNotificationDeadline(incident.getRegulatoryNotificationDeadline())
                .regulatoryNotificationSent(incident.getRegulatoryNotificationSent())
                .regulatoryNotificationDate(incident.getRegulatoryNotificationDate())
                .requiresSignOff(incident.getRequiresSignOff())
                .signedOffById(incident.getSignedOffBy() != null ? incident.getSignedOffBy().getId() : null)
                .signedOffByUsername(incident.getSignedOffBy() != null ? incident.getSignedOffBy().getUsername() : null)
                .signedOffAt(incident.getSignedOffAt())
                .isFalsePositive(incident.getIsFalsePositive())
                .isMajorIncident(incident.getIsMajorIncident())
                .escalatedToManagement(incident.getEscalatedToManagement())
                .priority(incident.getPriority())
                .occurrenceDateTime(incident.getOccurrenceDateTime())
                .resolutionSummary(incident.getResolutionSummary())
                .rootCause(incident.getRootCause())
                .postMortemSummary(incident.getPostMortemSummary())
                .createdAt(Instant.from(incident.getCreatedAt()))
                .updatedAt(Instant.from(incident.getUpdatedAt()))
                .build();
    }

    private IncidentResponse.IncidentTaskSummary toTaskSummary(IncidentTask task) {
        return IncidentResponse.IncidentTaskSummary.builder()
                .id(task.getId())
                .title(task.getTitle())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeUsername(task.getAssignee() != null ? task.getAssignee().getUsername() : null)
                .build();
    }

    private void mapTaskToEntity(IncidentTaskRequest request, IncidentTask task) {
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getAssigneeId()));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }
    }

    private IncidentTaskResponse toTaskResponse(IncidentTask task) {
        return IncidentTaskResponse.builder()
                .id(task.getId())
                .incidentId(task.getIncident() != null ? task.getIncident().getId() : null)
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeUsername(task.getAssignee() != null ? task.getAssignee().getUsername() : null)
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-I2: Incident Workflow & Status
    // ----------------------------------------------------------------------

    @Override
    public IncidentResponse updateIncidentStatus(Long id, com.smartgrc.backend.app.incident.dto.UpdateIncidentStatusRequest request, Long currentUserId) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + id));

        IncidentStatus previousStatus = incident.getStatus();
        IncidentStatus newStatus = request.getNewStatus();

        // UC-I2: Validate status transitions
        validateStatusTransition(previousStatus, newStatus);

        // UC-I2: Validate required fields per status
        validateStatusRequirements(incident, newStatus);

        // Update status
        incident.setStatus(newStatus);

        // UC-I2: Record status history (immutable audit log)
        com.smartgrc.backend.app.incident.entity.IncidentStatusHistory statusHistory = 
            com.smartgrc.backend.app.incident.entity.IncidentStatusHistory.builder()
                .incident(incident)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .comments(request.getComments())
                .reason(request.getReason())
                .changedBy(userRepository.findById(currentUserId)
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId)))
                .build();
        statusHistoryRepository.save(statusHistory);

        // UC-I4: Auto review exceptions when incident closed
        if (newStatus == IncidentStatus.CLOSED) {
            triggerExceptionAutoReview(id);
        }

        Incident saved = incidentRepository.save(incident);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.incident.dto.IncidentStatusHistoryResponse> getStatusHistory(Long incidentId) {
        return statusHistoryRepository.findByIncidentIdOrderByChangedAtDesc(incidentId).stream()
                .map(this::toStatusHistoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public IncidentResponse reopenIncident(Long id, String reason, Long currentUserId) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + id));

        if (incident.getStatus() != IncidentStatus.CLOSED) {
            throw new IllegalStateException("Only closed incidents can be reopened");
        }

        IncidentStatus previousStatus = incident.getStatus();
        incident.setStatus(IncidentStatus.IN_PROGRESS); // Reopen to IN_PROGRESS

        // Record status history
        com.smartgrc.backend.app.incident.entity.IncidentStatusHistory statusHistory = 
            com.smartgrc.backend.app.incident.entity.IncidentStatusHistory.builder()
                .incident(incident)
                .previousStatus(previousStatus)
                .newStatus(IncidentStatus.IN_PROGRESS)
                .comments("Incident reopened")
                .reason(reason)
                .changedBy(userRepository.findById(currentUserId)
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId)))
                .build();
        statusHistoryRepository.save(statusHistory);

        Incident saved = incidentRepository.save(incident);
        return toResponse(saved);
    }

    private void validateStatusTransition(IncidentStatus from, IncidentStatus to) {
        // UC-I2: Business rules for status transitions
        // Allow: NEW -> IN_PROGRESS, IN_PROGRESS -> CONTAINED, CONTAINED -> RESOLVED, RESOLVED -> CLOSED
        // Allow: Any -> CLOSED (for false positives or quick resolution)
        // Allow: CLOSED -> IN_PROGRESS (reopen)
        if (from == IncidentStatus.CLOSED && to != IncidentStatus.IN_PROGRESS) {
            throw new IllegalStateException("Closed incidents can only be reopened to IN_PROGRESS");
        }
        // Add more validation rules as needed
    }

    private void validateStatusRequirements(Incident incident, IncidentStatus status) {
        // UC-I2: Validate required fields per status
        if (status == IncidentStatus.RESOLVED || status == IncidentStatus.CLOSED) {
            if (incident.getResolutionSummary() == null || incident.getResolutionSummary().trim().isEmpty()) {
                throw new IllegalStateException("Resolution summary is required for RESOLVED/CLOSED status");
            }
        }
        if (status == IncidentStatus.CLOSED) {
            // UC-I1: Critical closure requires sign-off if required
            if (Boolean.TRUE.equals(incident.getRequiresSignOff()) && incident.getSignedOffBy() == null) {
                throw new IllegalStateException("Sign-off is required before closing this incident");
            }
        }
    }

    private com.smartgrc.backend.app.incident.dto.IncidentStatusHistoryResponse toStatusHistoryResponse(
            com.smartgrc.backend.app.incident.entity.IncidentStatusHistory history) {
        return com.smartgrc.backend.app.incident.dto.IncidentStatusHistoryResponse.builder()
                .id(history.getId())
                .incidentId(history.getIncident() != null ? history.getIncident().getId() : null)
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .comments(history.getComments())
                .reason(history.getReason())
                .changedById(history.getChangedBy() != null ? history.getChangedBy().getId() : null)
                .changedByUsername(history.getChangedBy() != null ? history.getChangedBy().getUsername() : null)
                .changedAt(history.getChangedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-I3: Root Cause & Lessons Learned
    // ----------------------------------------------------------------------

    @Override
    public com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse createRootCauseRecord(
            Long incidentId, com.smartgrc.backend.app.incident.dto.RootCauseRecordRequest request, Long currentUserId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + incidentId));

        // UC-I3: Business rule - Mandatory RCA for high/critical incidents
        if ((incident.getSeverity() == com.smartgrc.backend.app.incident.entity.IncidentSeverity.HIGH ||
             incident.getSeverity() == com.smartgrc.backend.app.incident.entity.IncidentSeverity.CRITICAL) &&
            rootCauseRecordRepository.findByIncidentId(incidentId).isEmpty()) {
            // This is fine - we're creating it now
        }

        com.smartgrc.backend.app.incident.entity.RootCauseRecord record = 
            com.smartgrc.backend.app.incident.entity.RootCauseRecord.builder()
                .incident(incident)
                .rootCauseAnalysis(request.getRootCauseAnalysis())
                .status(request.getStatus() != null ? request.getStatus() : "PENDING")
                .vendorNotes(request.getVendorNotes())
                .followUpDate(request.getFollowUpDate())
                .createdBy(userRepository.findById(currentUserId)
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId)))
                .build();

        com.smartgrc.backend.app.incident.entity.RootCauseRecord saved = rootCauseRecordRepository.save(record);
        return toRootCauseRecordResponse(saved);
    }

    @Override
    public com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse updateRootCauseRecord(
            Long recordId, com.smartgrc.backend.app.incident.dto.RootCauseRecordRequest request, Long currentUserId) {
        com.smartgrc.backend.app.incident.entity.RootCauseRecord record = rootCauseRecordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Root cause record not found: " + recordId));

        record.setRootCauseAnalysis(request.getRootCauseAnalysis());
        if (request.getStatus() != null) {
            record.setStatus(request.getStatus());
        }
        record.setVendorNotes(request.getVendorNotes());
        record.setFollowUpDate(request.getFollowUpDate());

        if ("COMPLETED".equals(request.getStatus())) {
            record.setCompletedAt(java.time.LocalDateTime.now());
        }

        com.smartgrc.backend.app.incident.entity.RootCauseRecord saved = rootCauseRecordRepository.save(record);
        return toRootCauseRecordResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse getRootCauseRecord(Long incidentId) {
        com.smartgrc.backend.app.incident.entity.RootCauseRecord record = rootCauseRecordRepository.findByIncidentId(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Root cause record not found for incident: " + incidentId));
        return toRootCauseRecordResponse(record);
    }

    private com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse toRootCauseRecordResponse(
            com.smartgrc.backend.app.incident.entity.RootCauseRecord record) {
        return com.smartgrc.backend.app.incident.dto.RootCauseRecordResponse.builder()
                .id(record.getId())
                .incidentId(record.getIncident() != null ? record.getIncident().getId() : null)
                .rootCauseAnalysis(record.getRootCauseAnalysis())
                .status(record.getStatus())
                .vendorNotes(record.getVendorNotes())
                .followUpDate(record.getFollowUpDate())
                .createdById(record.getCreatedBy() != null ? record.getCreatedBy().getId() : null)
                .createdByUsername(record.getCreatedBy() != null ? record.getCreatedBy().getUsername() : null)
                .createdAt(record.getCreatedAt())
                .completedAt(record.getCompletedAt())
                .build();
    }

    @Override
    public com.smartgrc.backend.app.incident.dto.LessonLearnedResponse createLessonLearned(
            Long incidentId, com.smartgrc.backend.app.incident.dto.LessonLearnedRequest request, Long currentUserId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + incidentId));

        com.smartgrc.backend.app.incident.entity.LessonLearned lesson = 
            com.smartgrc.backend.app.incident.entity.LessonLearned.builder()
                .incident(incident)
                .lesson(request.getLesson())
                .improvementAction(request.getImprovementAction())
                .actionOwnerId(request.getActionOwnerId())
                .actionDueDate(request.getActionDueDate())
                .actionStatus(request.getActionStatus() != null ? request.getActionStatus() : "PENDING")
                .createdBy(userRepository.findById(currentUserId)
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId)))
                .build();

        com.smartgrc.backend.app.incident.entity.LessonLearned saved = lessonLearnedRepository.save(lesson);
        return toLessonLearnedResponse(saved);
    }

    @Override
    public com.smartgrc.backend.app.incident.dto.LessonLearnedResponse updateLessonLearned(
            Long lessonId, com.smartgrc.backend.app.incident.dto.LessonLearnedRequest request, Long currentUserId) {
        com.smartgrc.backend.app.incident.entity.LessonLearned lesson = lessonLearnedRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson learned not found: " + lessonId));

        lesson.setLesson(request.getLesson());
        lesson.setImprovementAction(request.getImprovementAction());
        lesson.setActionOwnerId(request.getActionOwnerId());
        lesson.setActionDueDate(request.getActionDueDate());
        if (request.getActionStatus() != null) {
            lesson.setActionStatus(request.getActionStatus());
        }

        com.smartgrc.backend.app.incident.entity.LessonLearned saved = lessonLearnedRepository.save(lesson);
        return toLessonLearnedResponse(saved);
    }

    @Override
    public void deleteLessonLearned(Long lessonId) {
        if (!lessonLearnedRepository.existsById(lessonId)) {
            throw new EntityNotFoundException("Lesson learned not found: " + lessonId);
        }
        lessonLearnedRepository.deleteById(lessonId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.incident.dto.LessonLearnedResponse> getLessonsLearned(Long incidentId) {
        return lessonLearnedRepository.findByIncidentId(incidentId).stream()
                .map(this::toLessonLearnedResponse)
                .collect(Collectors.toList());
    }

    private com.smartgrc.backend.app.incident.dto.LessonLearnedResponse toLessonLearnedResponse(
            com.smartgrc.backend.app.incident.entity.LessonLearned lesson) {
        User actionOwner = lesson.getActionOwnerId() != null ?
            userRepository.findById(lesson.getActionOwnerId()).orElse(null) : null;

        return com.smartgrc.backend.app.incident.dto.LessonLearnedResponse.builder()
                .id(lesson.getId())
                .incidentId(lesson.getIncident() != null ? lesson.getIncident().getId() : null)
                .lesson(lesson.getLesson())
                .improvementAction(lesson.getImprovementAction())
                .actionOwnerId(lesson.getActionOwnerId())
                .actionOwnerUsername(actionOwner != null ? actionOwner.getUsername() : null)
                .actionDueDate(lesson.getActionDueDate())
                .actionStatus(lesson.getActionStatus())
                .createdById(lesson.getCreatedBy() != null ? lesson.getCreatedBy().getId() : null)
                .createdByUsername(lesson.getCreatedBy() != null ? lesson.getCreatedBy().getUsername() : null)
                .createdAt(lesson.getCreatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-I4: Exceptions Lifecycle with Incident Context
    // ----------------------------------------------------------------------

    @Override
    public com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkResponse linkExceptionToIncident(
            Long incidentId, com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkRequest request) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + incidentId));

        com.smartgrc.backend.app.assessment.entity.AssessmentException exception = exceptionRepository.findById(request.getExceptionId())
                .orElseThrow(() -> new EntityNotFoundException("Exception not found: " + request.getExceptionId()));

        com.smartgrc.backend.app.incident.entity.IncidentExceptionLink link = 
            com.smartgrc.backend.app.incident.entity.IncidentExceptionLink.builder()
                .incident(incident)
                .exception(exception)
                .linkageReason(request.getLinkageReason())
                .build();

        com.smartgrc.backend.app.incident.entity.IncidentExceptionLink saved = exceptionLinkRepository.save(link);
        return toExceptionLinkResponse(saved);
    }

    @Override
    public void unlinkExceptionFromIncident(Long linkId) {
        if (!exceptionLinkRepository.existsById(linkId)) {
            throw new EntityNotFoundException("Exception link not found: " + linkId);
        }
        exceptionLinkRepository.deleteById(linkId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkResponse> getIncidentExceptions(Long incidentId) {
        return exceptionLinkRepository.findByIncidentId(incidentId).stream()
                .map(this::toExceptionLinkResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void triggerExceptionAutoReview(Long incidentId) {
        // UC-I4: Auto review exceptions when incident closed
        List<com.smartgrc.backend.app.incident.entity.IncidentExceptionLink> links = 
            exceptionLinkRepository.findByIncidentId(incidentId);

        for (com.smartgrc.backend.app.incident.entity.IncidentExceptionLink link : links) {
            if (!link.getAutoReviewTriggered()) {
                link.setAutoReviewTriggered(true);
                link.setAutoReviewDate(java.time.LocalDateTime.now());
                exceptionLinkRepository.save(link);
            }
        }
    }

    private com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkResponse toExceptionLinkResponse(
            com.smartgrc.backend.app.incident.entity.IncidentExceptionLink link) {
        return com.smartgrc.backend.app.incident.dto.IncidentExceptionLinkResponse.builder()
                .id(link.getId())
                .incidentId(link.getIncident() != null ? link.getIncident().getId() : null)
                .incidentTitle(link.getIncident() != null ? link.getIncident().getTitle() : null)
                .exceptionId(link.getException() != null ? link.getException().getId() : null)
                .exceptionDescription(link.getException() != null ? link.getException().getJustification() : null)
                .linkageReason(link.getLinkageReason())
                .autoReviewTriggered(link.getAutoReviewTriggered())
                .autoReviewDate(link.getAutoReviewDate())
                .createdAt(link.getCreatedAt())
                .build();
    }
}
