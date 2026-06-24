package com.smartgrc.backend.app.project.service;

import com.smartgrc.backend.app.project.dto.*;
import com.smartgrc.backend.app.project.entity.*;
import com.smartgrc.backend.app.project.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-J1, UC-J2: Project Management Service Implementation
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectLinkRepository projectLinkRepository;
    private final ProjectTaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final TaskStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;

    // UC-J1: Projects
    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        // Business Rule: Owner required
        if (request.getOwnerId() == null) {
            throw new RuntimeException("Project owner is required");
        }
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        // Business Rule: Due date required
        if (request.getDueDate() == null) {
            throw new RuntimeException("Project due date is required");
        }

        Project project = Project.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : ProjectStatus.PLANNING)
                .priority(request.getPriority() != null ? request.getPriority() : ProjectPriority.MEDIUM)
                .owner(owner)
                .startDate(request.getStartDate())
                .dueDate(request.getDueDate())
                .budget(request.getBudget())
                .businessUnit(request.getBusinessUnit())
                .sponsor(request.getSponsor())
                .notes(request.getNotes())
                .isTemplate(request.getIsTemplate() != null ? request.getIsTemplate() : false)
                .templateName(request.getTemplateName())
                .progressPercentage(0)
                .build();
        project.setCreatedAt(Instant.now());
        project.setUpdatedAt(Instant.now());
        project = projectRepository.save(project);

        // Add links if provided
        if (request.getLinks() != null) {
            for (ProjectLinkRequest linkRequest : request.getLinks()) {
                createProjectLink(project.getId(), linkRequest);
            }
        }

        return mapToProjectResponse(project);
    }

    @Override
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new RuntimeException("Owner not found"));
            project.setOwner(owner);
        }

        if (request.getName() != null) project.setName(request.getName());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
            if (request.getStatus() == ProjectStatus.COMPLETED && project.getCompletionDate() == null) {
                project.setCompletionDate(LocalDate.now());
            }
        }
        if (request.getPriority() != null) project.setPriority(request.getPriority());
        if (request.getStartDate() != null) project.setStartDate(request.getStartDate());
        if (request.getDueDate() != null) project.setDueDate(request.getDueDate());
        if (request.getBudget() != null) project.setBudget(request.getBudget());
        if (request.getBusinessUnit() != null) project.setBusinessUnit(request.getBusinessUnit());
        if (request.getSponsor() != null) project.setSponsor(request.getSponsor());
        if (request.getNotes() != null) project.setNotes(request.getNotes());
        if (request.getIsTemplate() != null) project.setIsTemplate(request.getIsTemplate());
        if (request.getTemplateName() != null) project.setTemplateName(request.getTemplateName());

        project.setUpdatedAt(Instant.now());
        project = projectRepository.save(project);
        return mapToProjectResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return mapToProjectResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> searchProjects(String searchTerm) {
        return projectRepository.searchProjects(searchTerm).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByOwner(Long ownerId) {
        return projectRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByStatus(ProjectStatus status) {
        return projectRepository.findByStatus(status).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getOverdueProjects() {
        return projectRepository.findOverdueProjects(LocalDate.now()).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectTemplates() {
        return projectRepository.findByIsTemplateTrue().stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponse createProjectFromTemplate(Long templateId, ProjectRequest request) {
        Project template = projectRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        
        if (!template.getIsTemplate()) {
            throw new RuntimeException("Project is not a template");
        }

        // Create new project based on template
        ProjectRequest newProjectRequest = new ProjectRequest();
        newProjectRequest.setCode(request.getCode());
        newProjectRequest.setName(request.getName() != null ? request.getName() : template.getName());
        newProjectRequest.setDescription(request.getDescription() != null ? request.getDescription() : template.getDescription());
        newProjectRequest.setOwnerId(request.getOwnerId());
        newProjectRequest.setDueDate(request.getDueDate());
        newProjectRequest.setStartDate(request.getStartDate());
        newProjectRequest.setPriority(request.getPriority() != null ? request.getPriority() : template.getPriority());
        newProjectRequest.setStatus(ProjectStatus.PLANNING);
        newProjectRequest.setIsTemplate(false);

        return createProject(newProjectRequest);
    }

    @Override
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    // UC-J1: Project Links
    @Override
    public ProjectLinkResponse createProjectLink(Long projectId, ProjectLinkRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        ProjectLink link = ProjectLink.builder()
                .project(project)
                .linkType(request.getLinkType())
                .linkedEntityId(request.getLinkedEntityId())
                .linkedEntityCode(request.getLinkedEntityCode())
                .linkedEntityTitle(request.getLinkedEntityTitle())
                .description(request.getDescription())
                .relationshipType(request.getRelationshipType())
                .build();
        link.setCreatedAt(Instant.now());
        link.setUpdatedAt(Instant.now());
        link = projectLinkRepository.save(link);
        return mapToProjectLinkResponse(link);
    }

    @Override
    public ProjectLinkResponse updateProjectLink(Long id, ProjectLinkRequest request) {
        ProjectLink link = projectLinkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project link not found"));

        if (request.getDescription() != null) link.setDescription(request.getDescription());
        if (request.getRelationshipType() != null) link.setRelationshipType(request.getRelationshipType());
        if (request.getLinkedEntityCode() != null) link.setLinkedEntityCode(request.getLinkedEntityCode());
        if (request.getLinkedEntityTitle() != null) link.setLinkedEntityTitle(request.getLinkedEntityTitle());

        link.setUpdatedAt(Instant.now());
        link = projectLinkRepository.save(link);
        return mapToProjectLinkResponse(link);
    }

    @Override
    public void deleteProjectLink(Long id) {
        projectLinkRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectLinkResponse> getLinksByProject(Long projectId) {
        return projectLinkRepository.findByProjectId(projectId).stream()
                .map(this::mapToProjectLinkResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectLinkResponse> getLinksByEntity(ProjectLinkType linkType, Long linkedEntityId) {
        return projectLinkRepository.findByLinkTypeAndLinkedEntityId(linkType, linkedEntityId).stream()
                .map(this::mapToProjectLinkResponse)
                .collect(Collectors.toList());
    }

    // UC-J2: Tasks
    @Override
    public ProjectTaskResponse createTask(Long projectId, ProjectTaskRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Business Rule: Task ownership required
        if (request.getAssigneeId() == null) {
            throw new RuntimeException("Task assignee is required");
        }
        User assignee = userRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new RuntimeException("Assignee not found"));

        ProjectTask task = ProjectTask.builder()
                .project(project)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .assignee(assignee)
                .dueDate(request.getDueDate())
                .estimatedHours(request.getEstimatedHours())
                .priority(request.getPriority())
                .isBlocked(request.getIsBlocked() != null ? request.getIsBlocked() : false)
                .blockedReason(request.getBlockedReason())
                .dependencies(request.getDependencies())
                .progressPercentage(request.getProgressPercentage() != null ? request.getProgressPercentage() : 0)
                .build();

        if (request.getMilestoneId() != null) {
            Milestone milestone = milestoneRepository.findById(request.getMilestoneId())
                    .orElseThrow(() -> new RuntimeException("Milestone not found"));
            task.setMilestone(milestone);
        }

        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        task = taskRepository.save(task);
        return mapToTaskResponse(task);
    }

    @Override
    public ProjectTaskResponse updateTask(Long taskId, ProjectTaskRequest request) {
        ProjectTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getEstimatedHours() != null) task.setEstimatedHours(request.getEstimatedHours());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getIsBlocked() != null) task.setIsBlocked(request.getIsBlocked());
        if (request.getBlockedReason() != null) task.setBlockedReason(request.getBlockedReason());
        if (request.getDependencies() != null) task.setDependencies(request.getDependencies());
        if (request.getProgressPercentage() != null) task.setProgressPercentage(request.getProgressPercentage());

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));
            task.setAssignee(assignee);
        }

        if (request.getMilestoneId() != null) {
            Milestone milestone = milestoneRepository.findById(request.getMilestoneId())
                    .orElseThrow(() -> new RuntimeException("Milestone not found"));
            task.setMilestone(milestone);
        }

        task.setUpdatedAt(Instant.now());
        task = taskRepository.save(task);
        return mapToTaskResponse(task);
    }

    @Override
    public ProjectTaskResponse updateTaskStatus(Long taskId, UpdateTaskStatusRequest request, Long currentUserId) {
        ProjectTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        TaskStatus oldStatus = task.getStatus();
        TaskStatus newStatus = request.getNewStatus();

        // UC-J2: Status workflow configured - record status change
        if (!oldStatus.equals(newStatus)) {
            TaskStatusHistory history = TaskStatusHistory.builder()
                    .task(task)
                    .oldStatus(oldStatus)
                    .newStatus(newStatus)
                    .changedAt(Instant.now())
                    .comments(request.getComments())
                    .progressPercentage(request.getProgressPercentage() != null ? request.getProgressPercentage() : task.getProgressPercentage())
                    .build();

            if (currentUserId != null) {
                User changedBy = userRepository.findById(currentUserId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                history.setChangedBy(changedBy);
            }

            statusHistoryRepository.save(history);
        }

        task.setStatus(newStatus);
        if (request.getProgressPercentage() != null) {
            task.setProgressPercentage(request.getProgressPercentage());
        }
        if (newStatus == TaskStatus.COMPLETED && task.getCompletedDate() == null) {
            task.setCompletedDate(LocalDate.now());
        }
        task.setUpdatedAt(Instant.now());
        task = taskRepository.save(task);
        return mapToTaskResponse(task);
    }

    @Override
    public void deleteTask(Long taskId) {
        taskRepository.deleteById(taskId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTaskResponse> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTaskResponse> getTasksByAssignee(Long assigneeId) {
        return taskRepository.findByAssigneeId(assigneeId).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTaskResponse> getOverdueTasks() {
        return taskRepository.findOverdueTasks(LocalDate.now()).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTaskResponse> getTasksByProjectAndStatus(Long projectId, TaskStatus status) {
        return taskRepository.findByProjectIdAndStatus(projectId, status).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    // UC-J2: Milestones
    @Override
    public MilestoneResponse createMilestone(Long projectId, MilestoneRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Milestone milestone = Milestone.builder()
                .project(project)
                .name(request.getName())
                .description(request.getDescription())
                .targetDate(request.getTargetDate())
                .sequenceOrder(request.getSequenceOrder())
                .isCompleted(false)
                .build();
        milestone = milestoneRepository.save(milestone);
        return mapToMilestoneResponse(milestone);
    }

    @Override
    public MilestoneResponse updateMilestone(Long milestoneId, MilestoneRequest request) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new RuntimeException("Milestone not found"));

        if (request.getName() != null) milestone.setName(request.getName());
        if (request.getDescription() != null) milestone.setDescription(request.getDescription());
        if (request.getTargetDate() != null) milestone.setTargetDate(request.getTargetDate());
        if (request.getSequenceOrder() != null) milestone.setSequenceOrder(request.getSequenceOrder());

        milestone = milestoneRepository.save(milestone);
        return mapToMilestoneResponse(milestone);
    }

    @Override
    public MilestoneResponse completeMilestone(Long milestoneId) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new RuntimeException("Milestone not found"));

        milestone.setIsCompleted(true);
        milestone.setCompletedDate(LocalDate.now());
        milestone = milestoneRepository.save(milestone);
        return mapToMilestoneResponse(milestone);
    }

    @Override
    public void deleteMilestone(Long milestoneId) {
        milestoneRepository.deleteById(milestoneId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MilestoneResponse> getMilestonesByProject(Long projectId) {
        return milestoneRepository.findByProjectIdOrderBySequenceOrderAsc(projectId).stream()
                .map(this::mapToMilestoneResponse)
                .collect(Collectors.toList());
    }

    // UC-J2: Task Status History
    @Override
    @Transactional(readOnly = true)
    public List<TaskStatusHistoryResponse> getTaskStatusHistory(Long taskId) {
        return statusHistoryRepository.findByTaskIdOrderByChangedAtDesc(taskId).stream()
                .map(this::mapToStatusHistoryResponse)
                .collect(Collectors.toList());
    }

    // Mapper methods
    private ProjectResponse mapToProjectResponse(Project project) {
        List<ProjectLinkResponse> links = projectLinkRepository.findByProjectId(project.getId()).stream()
                .map(this::mapToProjectLinkResponse)
                .collect(Collectors.toList());

        List<ProjectTaskResponse> tasks = taskRepository.findByProjectId(project.getId()).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());

        List<MilestoneResponse> milestones = milestoneRepository.findByProjectId(project.getId()).stream()
                .map(this::mapToMilestoneResponse)
                .collect(Collectors.toList());

        return ProjectResponse.builder()
                .id(project.getId())
                .code(project.getCode())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .priority(project.getPriority())
                .ownerId(project.getOwner() != null ? project.getOwner().getId() : null)
                .ownerUsername(project.getOwner() != null ? project.getOwner().getUsername() : null)
                .startDate(project.getStartDate())
                .dueDate(project.getDueDate())
                .completionDate(project.getCompletionDate())
                .budget(project.getBudget())
                .actualCost(project.getActualCost())
                .progressPercentage(project.getProgressPercentage())
                .businessUnit(project.getBusinessUnit())
                .sponsor(project.getSponsor())
                .notes(project.getNotes())
                .isTemplate(project.getIsTemplate())
                .templateName(project.getTemplateName())
                .links(links)
                .tasks(tasks)
                .milestones(milestones)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    private ProjectLinkResponse mapToProjectLinkResponse(ProjectLink link) {
        return ProjectLinkResponse.builder()
                .id(link.getId())
                .projectId(link.getProject() != null ? link.getProject().getId() : null)
                .linkType(link.getLinkType())
                .linkedEntityId(link.getLinkedEntityId())
                .linkedEntityCode(link.getLinkedEntityCode())
                .linkedEntityTitle(link.getLinkedEntityTitle())
                .description(link.getDescription())
                .relationshipType(link.getRelationshipType())
                .createdAt(link.getCreatedAt())
                .updatedAt(link.getUpdatedAt())
                .build();
    }

    private ProjectTaskResponse mapToTaskResponse(ProjectTask task) {
        List<TaskStatusHistoryResponse> history = statusHistoryRepository.findByTaskIdOrderByChangedAtDesc(task.getId()).stream()
                .map(this::mapToStatusHistoryResponse)
                .collect(Collectors.toList());

        return ProjectTaskResponse.builder()
                .id(task.getId())
                .projectId(task.getProject() != null ? task.getProject().getId() : null)
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeUsername(task.getAssignee() != null ? task.getAssignee().getUsername() : null)
                .dueDate(task.getDueDate())
                .completedDate(task.getCompletedDate())
                .progressPercentage(task.getProgressPercentage())
                .estimatedHours(task.getEstimatedHours())
                .actualHours(task.getActualHours())
                .priority(task.getPriority())
                .isBlocked(task.getIsBlocked())
                .blockedReason(task.getBlockedReason())
                .dependencies(task.getDependencies())
                .milestoneId(task.getMilestone() != null ? task.getMilestone().getId() : null)
                .milestoneName(task.getMilestone() != null ? task.getMilestone().getName() : null)
                .statusHistory(history)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    private MilestoneResponse mapToMilestoneResponse(Milestone milestone) {
        return MilestoneResponse.builder()
                .id(milestone.getId())
                .projectId(milestone.getProject() != null ? milestone.getProject().getId() : null)
                .name(milestone.getName())
                .description(milestone.getDescription())
                .targetDate(milestone.getTargetDate())
                .completedDate(milestone.getCompletedDate())
                .isCompleted(milestone.getIsCompleted())
                .sequenceOrder(milestone.getSequenceOrder())
                .createdAt(milestone.getCreatedAt())
                .updatedAt(milestone.getUpdatedAt())
                .build();
    }

    private TaskStatusHistoryResponse mapToStatusHistoryResponse(TaskStatusHistory history) {
        return TaskStatusHistoryResponse.builder()
                .id(history.getId())
                .taskId(history.getTask() != null ? history.getTask().getId() : null)
                .oldStatus(history.getOldStatus())
                .newStatus(history.getNewStatus())
                .changedAt(history.getChangedAt())
                .changedById(history.getChangedBy() != null ? history.getChangedBy().getId() : null)
                .changedByUsername(history.getChangedBy() != null ? history.getChangedBy().getUsername() : null)
                .comments(history.getComments())
                .progressPercentage(history.getProgressPercentage())
                .build();
    }
}

