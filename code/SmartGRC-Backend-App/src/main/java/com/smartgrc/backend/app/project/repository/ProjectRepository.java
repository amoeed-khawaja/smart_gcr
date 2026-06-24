package com.smartgrc.backend.app.project.repository;

import com.smartgrc.backend.app.project.entity.Project;
import com.smartgrc.backend.app.project.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByCode(String code);
    List<Project> findByStatus(ProjectStatus status);
    List<Project> findByOwnerId(Long ownerId);
    List<Project> findByIsTemplateTrue();
    
    @Query("SELECT p FROM Project p WHERE p.dueDate < :date AND p.status NOT IN ('COMPLETED', 'CANCELLED', 'ARCHIVED')")
    List<Project> findOverdueProjects(@Param("date") LocalDate date);
    
    @Query("SELECT p FROM Project p WHERE p.name LIKE %:searchTerm% OR p.code LIKE %:searchTerm% OR p.description LIKE %:searchTerm%")
    List<Project> searchProjects(@Param("searchTerm") String searchTerm);
}

