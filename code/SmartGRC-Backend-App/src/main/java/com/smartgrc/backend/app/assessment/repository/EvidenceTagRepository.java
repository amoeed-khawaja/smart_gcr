package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.EvidenceTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UC-M3: Repository for evidence tags.
 */
@Repository
public interface EvidenceTagRepository extends JpaRepository<EvidenceTag, Long> {
    Optional<EvidenceTag> findByNameIgnoreCase(String name);
}

