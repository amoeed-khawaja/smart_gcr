package com.smartgrc.backend.app.policy.controller;

import com.smartgrc.backend.app.policy.dto.PolicyDocumentDTO;
import com.smartgrc.backend.app.policy.entity.PolicyDocument;
import com.smartgrc.backend.app.policy.repository.PolicyDocumentRepository;
import com.smartgrc.backend.app.policy.service.PolicyDocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/policies/{policyId}/documents")
public class PolicyDocumentController {

    private final PolicyDocumentService documentService;
    private final PolicyDocumentRepository documentRepository;

    public PolicyDocumentController(PolicyDocumentService documentService,
                                    PolicyDocumentRepository documentRepository) {
        this.documentService = documentService;
        this.documentRepository = documentRepository;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PolicyDocumentDTO> uploadDocument(
            @PathVariable Long policyId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "docType", required = false) String docType,
            @RequestPart("file") MultipartFile file) {

        PolicyDocumentDTO dto = documentService.uploadDocument(policyId, title, description, docType, file);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<PolicyDocumentDTO>> getDocuments(
            @PathVariable Long policyId) {
        return ResponseEntity.ok(documentService.getDocumentsForPolicy(policyId));
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long policyId,
            @PathVariable Long documentId) {

        Resource resource = documentService.downloadDocument(policyId, documentId);

        // find metadata for Content-Disposition
        PolicyDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Policy document not found: " + documentId));

        String contentType = doc.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getOriginalFileName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long policyId,
            @PathVariable Long documentId) {

        documentService.deleteDocument(policyId, documentId);
        return ResponseEntity.noContent().build();
    }
}
