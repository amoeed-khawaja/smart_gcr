package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.VersionDiff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VersionDiffRepository extends JpaRepository<VersionDiff, Long> {
    Optional<VersionDiff> findByFromVersionIdAndToVersionId(Long fromVersionId, Long toVersionId);
    
    List<VersionDiff> findByToVersionId(Long toVersionId);
    
    List<VersionDiff> findByFromVersionId(Long fromVersionId);
}

