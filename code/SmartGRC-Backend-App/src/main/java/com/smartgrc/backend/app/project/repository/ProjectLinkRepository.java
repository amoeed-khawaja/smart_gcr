package com.smartgrc.backend.app.project.repository;

import com.smartgrc.backend.app.project.entity.ProjectLink;
import com.smartgrc.backend.app.project.entity.ProjectLinkType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectLinkRepository extends JpaRepository<ProjectLink, Long> {
    List<ProjectLink> findByProjectId(Long projectId);
    
    @Query("SELECT pl FROM ProjectLink pl WHERE pl.linkType = :linkType AND pl.linkedEntityId = :linkedEntityId")
    List<ProjectLink> findByLinkTypeAndLinkedEntityId(@Param("linkType") ProjectLinkType linkType, @Param("linkedEntityId") Long linkedEntityId);
}

