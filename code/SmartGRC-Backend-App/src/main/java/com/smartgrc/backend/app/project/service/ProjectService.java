package com.smartgrc.backend.app.project.service;

import com.smartgrc.backend.app.project.dto.*;
import com.smartgrc.backend.app.project.entity.ProjectLinkType;
import com.smartgrc.backend.app.project.entity.ProjectStatus;
import com.smartgrc.backend.app.project.entity.TaskStatus;

import java.util.List;

/**
 * UC-J1, UC-J2: Project Management Service
 */
public interface ProjectService {
    // UC-J1: Projects
    ProjectResponse createProject(ProjectRequest request);
    ProjectResponse updateProject(Long id, ProjectRequest request);
    ProjectResponse getProject(Long id);
    List<ProjectResponse> getAllProjects();
    List<ProjectResponse> searchProjects(String searchTerm);
    List<ProjectResponse> getProjectsByOwner(Long ownerId);
    List<ProjectResponse> getProjectsByStatus(ProjectStatus status);
    List<ProjectResponse> getOverdueProjects();
    List<ProjectResponse> getProjectTemplates();
    ProjectResponse createProjectFromTemplate(Long templateId, ProjectRequest request);
    void deleteProject(Long id);
    
    // UC-J1: Project Links
    ProjectLinkResponse createProjectLink(Long projectId, ProjectLinkRequest request);
    ProjectLinkResponse updateProjectLink(Long id, ProjectLinkRequest request);
    void deleteProjectLink(Long id);
    List<ProjectLinkResponse> getLinksByProject(Long projectId);
    List<ProjectLinkResponse> getLinksByEntity(ProjectLinkType linkType, Long linkedEntityId);
    
    // UC-J2: Tasks
    ProjectTaskResponse createTask(Long projectId, ProjectTaskRequest request);
    ProjectTaskResponse updateTask(Long taskId, ProjectTaskRequest request);
    ProjectTaskResponse updateTaskStatus(Long taskId, UpdateTaskStatusRequest request, Long currentUserId);
    void deleteTask(Long taskId);
    List<ProjectTaskResponse> getTasksByProject(Long projectId);
    List<ProjectTaskResponse> getTasksByAssignee(Long assigneeId);
    List<ProjectTaskResponse> getOverdueTasks();
    List<ProjectTaskResponse> getTasksByProjectAndStatus(Long projectId, TaskStatus status);
    
    // UC-J2: Milestones
    MilestoneResponse createMilestone(Long projectId, MilestoneRequest request);
    MilestoneResponse updateMilestone(Long milestoneId, MilestoneRequest request);
    MilestoneResponse completeMilestone(Long milestoneId);
    void deleteMilestone(Long milestoneId);
    List<MilestoneResponse> getMilestonesByProject(Long projectId);
    
    // UC-J2: Task Status History
    List<TaskStatusHistoryResponse> getTaskStatusHistory(Long taskId);
}

