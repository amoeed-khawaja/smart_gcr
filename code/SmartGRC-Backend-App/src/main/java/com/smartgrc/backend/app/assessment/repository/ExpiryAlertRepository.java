package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.ExpiryAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * UC-M4: Repository for expiry alerts.
 */
@Repository
public interface ExpiryAlertRepository extends JpaRepository<ExpiryAlert, Long> {
    List<ExpiryAlert> findByExceptionIdOrderByAlertDateDesc(Long exceptionId);
    List<ExpiryAlert> findByIsAcknowledgedFalse();
    List<ExpiryAlert> findByExpiryDateBeforeAndIsAcknowledgedFalse(LocalDate date);
}

