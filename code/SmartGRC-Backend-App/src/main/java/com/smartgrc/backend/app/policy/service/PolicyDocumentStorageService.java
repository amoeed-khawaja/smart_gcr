package com.smartgrc.backend.app.policy.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class PolicyDocumentStorageService {

    private final Path basePath;

    public PolicyDocumentStorageService(
            @Value("${smartgrc.storage.policy-documents-base-path}") String basePathStr) {
        this.basePath = Paths.get(basePathStr).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.basePath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create directory for policy documents: " + this.basePath, e);
        }
    }

    public StoredFileInfo store(Long policyId, MultipartFile file) {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = "";

        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFileName.substring(dotIndex);
        }

        String storedFileName = UUID.randomUUID().toString() + extension;

        Path policyDir = basePath.resolve(String.valueOf(policyId));
        try {
            Files.createDirectories(policyDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create directory for policy: " + policyId, e);
        }

        Path targetLocation = policyDir.resolve(storedFileName);

        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Could not store file " + originalFileName, e);
        }

        StoredFileInfo info = new StoredFileInfo();
        info.setStoredFileName(storedFileName);
        info.setOriginalFileName(originalFileName);
        info.setContentType(file.getContentType());
        info.setFileSize(file.getSize());
        info.setStoragePath(targetLocation.toString());

        return info;
    }

    public Path loadAsPath(Long policyId, String storedFileName) {
        Path policyDir = basePath.resolve(String.valueOf(policyId));
        return policyDir.resolve(storedFileName).normalize();
    }

    // Simple DTO for internal use
    public static class StoredFileInfo {
        private String storedFileName;
        private String originalFileName;
        private String contentType;
        private long fileSize;
        private String storagePath;

        public String getStoredFileName() {
            return storedFileName;
        }

        public void setStoredFileName(String storedFileName) {
            this.storedFileName = storedFileName;
        }

        public String getOriginalFileName() {
            return originalFileName;
        }

        public void setOriginalFileName(String originalFileName) {
            this.originalFileName = originalFileName;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public long getFileSize() {
            return fileSize;
        }

        public void setFileSize(long fileSize) {
            this.fileSize = fileSize;
        }

        public String getStoragePath() {
            return storagePath;
        }

        public void setStoragePath(String storagePath) {
            this.storagePath = storagePath;
        }
    }
}
