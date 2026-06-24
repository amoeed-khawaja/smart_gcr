package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.ActionItem;
import com.smartgrc.backend.app.audit.entity.ActionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * UC-U4: Repository for action items.
 */
@Repository
public interface ActionItemRepository extends JpaRepository<ActionItem, Long> {
    List<ActionItem> findByFindingId(Long findingId);
    List<ActionItem> findByOwnerId(Long ownerId);
    List<ActionItem> findByStatus(ActionStatus status);
    List<ActionItem> findByDueDateBeforeAndStatusNot(LocalDate date, ActionStatus status);
    List<ActionItem> findByFinding_AuditId(Long auditId);
    default List<ActionItem> findByAuditId(Long auditId) {
        return findByFinding_AuditId(auditId);
    }
    default List<ActionItem> findOverdueActionItems() {
        return findByDueDateBeforeAndStatusNot(LocalDate.now(), ActionStatus.CLOSED);
    }
}

