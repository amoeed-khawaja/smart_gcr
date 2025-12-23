package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyDocumentDTO;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.entity.PolicyDocument;
import com.smartgrc.backend.app.policy.mapper.PolicyDocumentMapper;
import com.smartgrc.backend.app.policy.repository.PolicyDocumentRepository;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class PolicyDocumentServiceImpl implements PolicyDocumentService {

    private final PolicyRepository policyRepository;
    private final PolicyDocumentRepository documentRepository;
    private final PolicyDocumentStorageService storageService;
    private final PolicyDocumentMapper mapper;

    public PolicyDocumentServiceImpl(PolicyRepository policyRepository,
                                     PolicyDocumentRepository documentRepository,
                                     PolicyDocumentStorageService storageService,
                                     PolicyDocumentMapper mapper) {
        this.policyRepository = policyRepository;
        this.documentRepository = documentRepository;
        this.storageService = storageService;
        this.mapper = mapper;
    }

    @Override
    public PolicyDocumentDTO uploadDocument(Long policyId,
                                            String title,
                                            String description,
                                            String docType,
                                            MultipartFile file) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        PolicyDocumentStorageService.StoredFileInfo stored = storageService.store(policyId, file);

        PolicyDocument document = new PolicyDocument();
        document.setPolicy(policy);
        document.setTitle(title);
        document.setDescription(description);
        document.setDocType(docType);
        document.setOriginalFileName(stored.getOriginalFileName());
        document.setStoredFileName(stored.getStoredFileName());
        document.setContentType(stored.getContentType());
        document.setFileSizeBytes(stored.getFileSize());
        document.setStoragePath(stored.getStoragePath());
        document.setUploadedAt(Instant.now());
        document.setUploadedBy("system"); // later integrate with security / current user

        PolicyDocument saved = documentRepository.save(document);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDocumentDTO> getDocumentsForPolicy(Long policyId) {
        List<PolicyDocument> docs =
                documentRepository.findByPolicy_IdOrderByUploadedAtDesc(policyId);
        return mapper.toDtoList(docs);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadDocument(Long policyId, Long documentId) {
        PolicyDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Policy document not found: " + documentId));

        if (!document.getPolicy().getId().equals(policyId)) {
            throw new IllegalArgumentException("Document does not belong to policy: " + policyId);
        }

        Path filePath = storageService.loadAsPath(policyId, document.getStoredFileName());
        if (!Files.exists(filePath)) {
            throw new IllegalStateException("Stored file not found on disk: " + filePath);
        }

        return new FileSystemResource(filePath);
    }

    @Override
    public void deleteDocument(Long policyId, Long documentId) {
        PolicyDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Policy document not found: " + documentId));

        if (!document.getPolicy().getId().equals(policyId)) {
            throw new IllegalArgumentException("Document does not belong to policy: " + policyId);
        }

        documentRepository.delete(document);

        // Optional: delete physical file as well
        Path filePath = storageService.loadAsPath(policyId, document.getStoredFileName());
        try {
            Files.deleteIfExists(filePath);
        } catch (Exception ex) {
            // log & ignore; we don't want to rollback DB transaction just for file delete
        }
    }
}
