package com.smartgrc.backend.app.incident.repository;

import com.smartgrc.backend.app.incident.entity.LessonLearned;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonLearnedRepository extends JpaRepository<LessonLearned, Long> {
    List<LessonLearned> findByIncidentId(Long incidentId);
}

