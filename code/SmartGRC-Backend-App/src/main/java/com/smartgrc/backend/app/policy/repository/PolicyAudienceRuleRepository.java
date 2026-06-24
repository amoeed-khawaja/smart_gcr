package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.PolicyAudienceRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyAudienceRuleRepository extends JpaRepository<PolicyAudienceRule, Long> {
    List<PolicyAudienceRule> findByPolicyVersionId(Long policyVersionId);
    
    List<PolicyAudienceRule> findByPolicyVersionIdAndIsActiveTrue(Long policyVersionId);
}

