package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.ActionStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-U4: Repository for action status history.
 */
@Repository
public interface ActionStatusHistoryRepository extends JpaRepository<ActionStatusHistory, Long> {
    List<ActionStatusHistory> findByActionItemIdOrderByChangedAtDesc(Long actionItemId);
}

