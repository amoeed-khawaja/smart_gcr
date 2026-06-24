package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.ReportGenerationRequest;
import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;

/**
 * UC-M5: Implementation for report generation.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReportServiceImpl implements ReportService {

    private final ReportJobRepository reportJobRepository;
    private final ReportArtifactRepository artifactRepository;
    private final UserRepository userRepository;
    private final AssessmentRepository assessmentRepository;

    private static final String REPORT_STORAGE_PATH = "reports/";

    @Override
    public ReportJob generateReport(ReportGenerationRequest request, Long currentUserId) {
        User requestedBy = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        ReportJob job = ReportJob.builder()
                .name(request.getName())
                .reportType(request.getReportType())
                .programId(request.getProgramId())
                .standardId(request.getStandardId())
                .status(JobStatus.PENDING)
                .requestedBy(requestedBy)
                .requestedAt(Instant.now())
                .build();

        ReportJob saved = reportJobRepository.save(job);

        // UC-M5: Generate report asynchronously (simplified - actual generation would be async)
        generateReportAsync(saved, request);

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportJob getReportJob(Long jobId) {
        return reportJobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException("Report job not found: " + jobId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportJob> getReportJobsByUser(Long userId) {
        return reportJobRepository.findByRequestedByIdOrderByRequestedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadReportArtifact(Long jobId) {
        ReportJob job = reportJobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException("Report job not found: " + jobId));

        if (job.getStatus() != JobStatus.COMPLETED || job.getArtifact() == null) {
            throw new IllegalStateException("Report not ready for download");
        }

        try {
            Path filePath = Paths.get(job.getArtifact().getFilePath());
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read report file", e);
        }
    }

    private void generateReportAsync(ReportJob job, ReportGenerationRequest request) {
        // UC-M5: Simplified report generation (actual implementation would use async processing)
        job.setStatus(JobStatus.PROCESSING);
        reportJobRepository.save(job);

        try {
            // Generate report content based on type
            byte[] reportContent = generateReportContent(job, request);

            // Save artifact
            String fileName = job.getName().replaceAll("[^a-zA-Z0-9]", "_") + 
                    (request.getFileFormat() == FileFormat.PDF ? ".pdf" : ".xlsx");
            String filePath = REPORT_STORAGE_PATH + fileName;

            // Create directory if not exists
            Path dir = Paths.get(REPORT_STORAGE_PATH);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            // Write file
            Files.write(Paths.get(filePath), reportContent);

            ReportArtifact artifact = ReportArtifact.builder()
                    .reportJob(job)
                    .fileFormat(request.getFileFormat())
                    .filePath(filePath)
                    .fileName(fileName)
                    .fileSize((long) reportContent.length)
                    .generatedAt(Instant.now())
                    .mimeType(request.getFileFormat() == FileFormat.PDF ? "application/pdf" : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .build();

            artifactRepository.save(artifact);
            job.setArtifact(artifact);
            job.setStatus(JobStatus.COMPLETED);
            job.setCompletedAt(Instant.now());
            reportJobRepository.save(job);

        } catch (Exception e) {
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            reportJobRepository.save(job);
        }
    }

    private byte[] generateReportContent(ReportJob job, ReportGenerationRequest request) {
        // UC-M5: Simplified report generation (actual implementation would use OpenPDF/Apache POI)
        // This is a placeholder - actual implementation would generate proper PDF/Excel
        String content = "Compliance Report: " + job.getName() + "\n" +
                "Type: " + job.getReportType() + "\n" +
                "Generated: " + Instant.now() + "\n";
        return content.getBytes();
    }
}

