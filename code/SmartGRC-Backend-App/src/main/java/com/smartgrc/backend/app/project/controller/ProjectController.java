package com.smartgrc.backend.app.project.controller;

import com.smartgrc.backend.app.project.dto.*;
import com.smartgrc.backend.app.project.entity.ProjectLinkType;
import com.smartgrc.backend.app.project.entity.ProjectStatus;
import com.smartgrc.backend.app.project.entity.TaskStatus;
import com.smartgrc.backend.app.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-J1, UC-J2: Project Management Controller
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProjectController {

    private final ProjectService projectService;

    // UC-J1: Projects
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.createProject(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long id, @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProject(id));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> searchProjects(@RequestParam String q) {
        return ResponseEntity.ok(projectService.searchProjects(q));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByOwner(@PathVariable Long ownerId) {
        return ResponseEntity.ok(projectService.getProjectsByOwner(ownerId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByStatus(@PathVariable ProjectStatus status) {
        return ResponseEntity.ok(projectService.getProjectsByStatus(status));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<ProjectResponse>> getOverdueProjects() {
        return ResponseEntity.ok(projectService.getOverdueProjects());
    }

    @GetMapping("/templates")
    public ResponseEntity<List<ProjectResponse>> getProjectTemplates() {
        return ResponseEntity.ok(projectService.getProjectTemplates());
    }

    @PostMapping("/templates/{templateId}/create")
    public ResponseEntity<ProjectResponse> createProjectFromTemplate(
            @PathVariable Long templateId, @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.createProjectFromTemplate(templateId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    // UC-J1: Project Links
    @PostMapping("/{projectId}/links")
    public ResponseEntity<ProjectLinkResponse> createProjectLink(
            @PathVariable Long projectId, @RequestBody ProjectLinkRequest request) {
        return ResponseEntity.ok(projectService.createProjectLink(projectId, request));
    }

    @PutMapping("/links/{id}")
    public ResponseEntity<ProjectLinkResponse> updateProjectLink(
            @PathVariable Long id, @RequestBody ProjectLinkRequest request) {
        return ResponseEntity.ok(projectService.updateProjectLink(id, request));
    }

    @DeleteMapping("/links/{id}")
    public ResponseEntity<Void> deleteProjectLink(@PathVariable Long id) {
        projectService.deleteProjectLink(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/links")
    public ResponseEntity<List<ProjectLinkResponse>> getLinksByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getLinksByProject(projectId));
    }

    @GetMapping("/links")
    public ResponseEntity<List<ProjectLinkResponse>> getLinksByEntity(
            @RequestParam ProjectLinkType linkType, @RequestParam Long linkedEntityId) {
        return ResponseEntity.ok(projectService.getLinksByEntity(linkType, linkedEntityId));
    }

    // UC-J2: Tasks
    @PostMapping("/{projectId}/tasks")
    public ResponseEntity<ProjectTaskResponse> createTask(
            @PathVariable Long projectId, @RequestBody ProjectTaskRequest request) {
        return ResponseEntity.ok(projectService.createTask(projectId, request));
    }

    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<ProjectTaskResponse> updateTask(
            @PathVariable Long taskId, @RequestBody ProjectTaskRequest request) {
        return ResponseEntity.ok(projectService.updateTask(taskId, request));
    }

    @PutMapping("/tasks/{taskId}/status")
    public ResponseEntity<ProjectTaskResponse> updateTaskStatus(
            @PathVariable Long taskId, @RequestBody UpdateTaskStatusRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(projectService.updateTaskStatus(taskId, request, currentUserId));
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        projectService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/tasks")
    public ResponseEntity<List<ProjectTaskResponse>> getTasksByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getTasksByProject(projectId));
    }

    @GetMapping("/tasks/assignee/{assigneeId}")
    public ResponseEntity<List<ProjectTaskResponse>> getTasksByAssignee(@PathVariable Long assigneeId) {
        return ResponseEntity.ok(projectService.getTasksByAssignee(assigneeId));
    }

    @GetMapping("/tasks/overdue")
    public ResponseEntity<List<ProjectTaskResponse>> getOverdueTasks() {
        return ResponseEntity.ok(projectService.getOverdueTasks());
    }

    @GetMapping("/{projectId}/tasks/status/{status}")
    public ResponseEntity<List<ProjectTaskResponse>> getTasksByProjectAndStatus(
            @PathVariable Long projectId, @PathVariable TaskStatus status) {
        return ResponseEntity.ok(projectService.getTasksByProjectAndStatus(projectId, status));
    }

    // UC-J2: Milestones
    @PostMapping("/{projectId}/milestones")
    public ResponseEntity<MilestoneResponse> createMilestone(
            @PathVariable Long projectId, @RequestBody MilestoneRequest request) {
        return ResponseEntity.ok(projectService.createMilestone(projectId, request));
    }

    @PutMapping("/milestones/{milestoneId}")
    public ResponseEntity<MilestoneResponse> updateMilestone(
            @PathVariable Long milestoneId, @RequestBody MilestoneRequest request) {
        return ResponseEntity.ok(projectService.updateMilestone(milestoneId, request));
    }

    @PostMapping("/milestones/{milestoneId}/complete")
    public ResponseEntity<MilestoneResponse> completeMilestone(@PathVariable Long milestoneId) {
        return ResponseEntity.ok(projectService.completeMilestone(milestoneId));
    }

    @DeleteMapping("/milestones/{milestoneId}")
    public ResponseEntity<Void> deleteMilestone(@PathVariable Long milestoneId) {
        projectService.deleteMilestone(milestoneId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/milestones")
    public ResponseEntity<List<MilestoneResponse>> getMilestonesByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getMilestonesByProject(projectId));
    }

    // UC-J2: Task Status History
    @GetMapping("/tasks/{taskId}/status-history")
    public ResponseEntity<List<TaskStatusHistoryResponse>> getTaskStatusHistory(@PathVariable Long taskId) {
        return ResponseEntity.ok(projectService.getTaskStatusHistory(taskId));
    }
}

