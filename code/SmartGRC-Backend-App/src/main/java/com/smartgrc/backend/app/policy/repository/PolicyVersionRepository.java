package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.entity.PolicyVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PolicyVersionRepository extends JpaRepository<PolicyVersion, Long> {

    List<PolicyVersion> findByPolicy_IdOrderByVersionNumberDesc(Long policyId);

    Optional<PolicyVersion> findByPolicy_IdAndVersionNumber(Long policyId, Integer versionNumber);
    
    // UC-Y1, UC-Y2: Enhanced queries
    Optional<PolicyVersion> findByPolicyIdAndIsPublishedTrue(Long policyId);
    
    List<PolicyVersion> findByIsPublishedTrue();
    
    List<PolicyVersion> findByIsArchivedTrue();
    
    List<PolicyVersion> findByStatus(String status);
    
    Optional<PolicyVersion> findByPolicyIdAndActiveTrue(Long policyId);
}
