package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.ActionItemAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActionItemAlertRepository extends JpaRepository<ActionItemAlert, Long> {
    List<ActionItemAlert> findByActionItemIdOrderByTriggeredAtDesc(Long actionItemId);
    
    List<ActionItemAlert> findByStatus(ActionItemAlert.AlertStatus status);
    
    List<ActionItemAlert> findByRecipientIdAndStatus(Long recipientId, ActionItemAlert.AlertStatus status);
}

