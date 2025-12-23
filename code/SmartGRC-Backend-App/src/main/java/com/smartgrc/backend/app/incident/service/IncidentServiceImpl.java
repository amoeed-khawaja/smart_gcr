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

    // --------------------------------------------------
    // INCIDENT CRUD
    // --------------------------------------------------

    @Override
    public IncidentResponse createIncident(IncidentRequest request) {
        Incident incident = new Incident();
        mapToEntity(request, incident);

        if (request.getStatus() == null) {
            incident.setStatus(IncidentStatus.OPEN);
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
}
