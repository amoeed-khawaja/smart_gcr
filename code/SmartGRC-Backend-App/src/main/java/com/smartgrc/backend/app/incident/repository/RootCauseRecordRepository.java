package com.smartgrc.backend.app.incident.repository;

import com.smartgrc.backend.app.incident.entity.RootCauseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RootCauseRecordRepository extends JpaRepository<RootCauseRecord, Long> {
    Optional<RootCauseRecord> findByIncidentId(Long incidentId);
    List<RootCauseRecord> findByStatus(String status);
}

