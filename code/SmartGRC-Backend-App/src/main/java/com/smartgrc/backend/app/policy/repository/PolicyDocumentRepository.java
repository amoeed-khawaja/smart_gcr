package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.PolicyDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyDocumentRepository extends JpaRepository<PolicyDocument, Long> {

    List<PolicyDocument> findByPolicy_IdOrderByUploadedAtDesc(Long policyId);
}
