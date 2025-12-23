package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyDocumentDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PolicyDocumentService {

    PolicyDocumentDTO uploadDocument(Long policyId,
                                     String title,
                                     String description,
                                     String docType,
                                     MultipartFile file);

    List<PolicyDocumentDTO> getDocumentsForPolicy(Long policyId);

    Resource downloadDocument(Long policyId, Long documentId);

    void deleteDocument(Long policyId, Long documentId);
}
