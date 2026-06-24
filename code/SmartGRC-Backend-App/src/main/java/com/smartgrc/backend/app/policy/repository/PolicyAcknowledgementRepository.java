package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyAcknowledgementRepository extends JpaRepository<PolicyAcknowledgement, Long> {
    List<PolicyAcknowledgement> findByPolicyVersionId(Long policyVersionId);
    
    List<PolicyAcknowledgement> findByUserId(Long userId);
    
    Optional<PolicyAcknowledgement> findByPolicyVersionIdAndUserId(Long policyVersionId, Long userId);
    
    @Query("SELECT pa FROM PolicyAcknowledgement pa WHERE pa.acknowledgementDeadline < :date AND pa.acknowledgedAt IS NULL")
    List<PolicyAcknowledgement> findOverdueAcknowledgements(LocalDate date);
    
    List<PolicyAcknowledgement> findByUserIdAndIsOverdueTrue(Long userId);
}

