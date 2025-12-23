package com.smartgrc.backend.app.policy.workflow.repository;

import com.smartgrc.backend.app.policy.workflow.entity.PolicyWorkflowHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyWorkflowHistoryRepository extends JpaRepository<PolicyWorkflowHistory, Long> {

    List<PolicyWorkflowHistory> findByPolicy_IdOrderByPerformedAtDesc(Long policyId);
}
