package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.ApprovalDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalDecisionRepository extends JpaRepository<ApprovalDecision, Long> {
    List<ApprovalDecision> findByPolicyVersionIdOrderByDecisionDateDesc(Long policyVersionId);
    
    List<ApprovalDecision> findByApproverIdAndDecisionDateIsNull(Long approverId);
    
    List<ApprovalDecision> findByApprovalType(String approvalType);
}

