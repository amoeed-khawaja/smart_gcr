package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.PolicyNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyNotificationRepository extends JpaRepository<PolicyNotification, Long> {
    List<PolicyNotification> findByRecipientIdOrderBySentAtDesc(Long recipientId);
    
    List<PolicyNotification> findByRecipientIdAndIsReadFalse(Long recipientId);
    
    List<PolicyNotification> findByPolicyVersionId(Long policyVersionId);
    
    List<PolicyNotification> findByNotificationType(String notificationType);
}

