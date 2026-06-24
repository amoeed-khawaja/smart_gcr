package com.smartgrc.backend.app.project.repository;

import com.smartgrc.backend.app.project.entity.ProjectTask;
import com.smartgrc.backend.app.project.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProjectTaskRepository extends JpaRepository<ProjectTask, Long> {
    List<ProjectTask> findByProjectId(Long projectId);
    List<ProjectTask> findByAssigneeId(Long assigneeId);
    List<ProjectTask> findByStatus(TaskStatus status);
    List<ProjectTask> findByMilestoneId(Long milestoneId);
    
    @Query("SELECT t FROM ProjectTask t WHERE t.dueDate < :date AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    List<ProjectTask> findOverdueTasks(@Param("date") LocalDate date);
    
    @Query("SELECT t FROM ProjectTask t WHERE t.project.id = :projectId AND t.status = :status")
    List<ProjectTask> findByProjectIdAndStatus(@Param("projectId") Long projectId, @Param("status") TaskStatus status);
}

