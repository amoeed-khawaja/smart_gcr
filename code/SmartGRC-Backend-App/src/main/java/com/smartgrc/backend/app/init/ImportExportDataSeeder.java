package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.importexport.entity.*;
import com.smartgrc.backend.app.importexport.repository.ImportExportJobRepository;
import com.smartgrc.backend.app.importexport.repository.ImportRowErrorRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * UC-X1: Data seeder for import/export jobs and errors.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(15)
public class ImportExportDataSeeder implements CommandLineRunner {

    private final ImportExportJobRepository importJobRepository;
    private final ImportRowErrorRepository importRowErrorRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (importJobRepository.count() > 0) {
            log.info("Import/Export data already exists, skipping seeder");
            return;
        }

        log.info("Seeding import/export data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping import/export seeder");
            return;
        }

        User adminUser = users.stream()
                .filter(u -> u.getUsername().equals("admin"))
                .findFirst()
                .orElse(users.get(0));

        // Create multiple import jobs with different statuses
        createImportJobs(adminUser);
        
        log.info("Import/Export data seeding completed");
    }

    private void createImportJobs(User user) {
        // Completed import job - Controls
        ImportJob completedJob = ImportJob.builder()
                .importType(ImportType.CONTROLS)
                .status(ImportJobStatus.COMPLETED)
                .requestedBy(user)
                .fileName("controls_import_2024_01_15.csv")
                .filePath("/uploads/imports/controls_import_2024_01_15.csv")
                .fileSize(245760L)
                .totalRows(150)
                .processedRows(150)
                .successfulRows(148)
                .failedRows(2)
                .columnMapping("{\"name\": 0, \"description\": 1, \"type\": 2, \"category\": 3}")
                .validationRules("{\"required\": [\"name\", \"type\"], \"maxLength\": {\"name\": 255}}")
                .startedAt(Instant.now().minus(5, ChronoUnit.DAYS))
                .completedAt(Instant.now().minus(5, ChronoUnit.DAYS).plusSeconds(120))
                .resultSummary("{\"success\": 148, \"failed\": 2, \"warnings\": 0}")
                .errorFilePath("/uploads/imports/errors/controls_import_2024_01_15_errors.csv")
                .allowsRollback(true)
                .build();
        completedJob.setCreatedAt(Instant.now().minus(5, ChronoUnit.DAYS));
        completedJob.setUpdatedAt(Instant.now().minus(5, ChronoUnit.DAYS).plusSeconds(120));
        completedJob = importJobRepository.save(completedJob);

        // Create errors for completed job
        ImportRowError error1 = ImportRowError.builder()
                .importJob(completedJob)
                .rowNumber(45)
                .rowData("{\"name\": \"\", \"description\": \"Test Control\", \"type\": \"PREVENTIVE\"}")
                .errorType("VALIDATION_ERROR")
                .errorMessage("Name field is required but was empty")
                .fieldName("name")
                .fieldValue("")
                .build();
        error1.setCreatedAt(toLocalDateTime(Instant.now().minus(5, ChronoUnit.DAYS)));
        importRowErrorRepository.save(error1);

        ImportRowError error2 = ImportRowError.builder()
                .importJob(completedJob)
                .rowNumber(89)
                .rowData("{\"name\": \"Duplicate Control\", \"description\": \"Test\", \"type\": \"DETECTIVE\"}")
                .errorType("DUPLICATE")
                .errorMessage("Control with this name already exists")
                .fieldName("name")
                .fieldValue("Duplicate Control")
                .build();
        error2.setCreatedAt(toLocalDateTime(Instant.now().minus(5, ChronoUnit.DAYS)));
        importRowErrorRepository.save(error2);

        // Partially completed import job - Assets
        ImportJob partialJob = ImportJob.builder()
                .importType(ImportType.ASSETS)
                .status(ImportJobStatus.PARTIALLY_COMPLETED)
                .requestedBy(user)
                .fileName("assets_import_2024_01_20.csv")
                .filePath("/uploads/imports/assets_import_2024_01_20.csv")
                .fileSize(512000L)
                .totalRows(300)
                .processedRows(300)
                .successfulRows(275)
                .failedRows(25)
                .columnMapping("{\"name\": 0, \"type\": 1, \"owner\": 2, \"classification\": 3}")
                .validationRules("{\"required\": [\"name\", \"type\"], \"enum\": {\"type\": [\"APPLICATION\", \"DATABASE\", \"SERVER\"]}}")
                .startedAt(Instant.now().minus(2, ChronoUnit.DAYS))
                .completedAt(Instant.now().minus(2, ChronoUnit.DAYS).plusSeconds(300))
                .errorMessage("25 rows failed validation")
                .resultSummary("{\"success\": 275, \"failed\": 25, \"warnings\": 5}")
                .errorFilePath("/uploads/imports/errors/assets_import_2024_01_20_errors.csv")
                .allowsRollback(true)
                .build();
        partialJob.setCreatedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        partialJob.setUpdatedAt(Instant.now().minus(2, ChronoUnit.DAYS).plusSeconds(300));
        partialJob = importJobRepository.save(partialJob);

        // Create multiple errors for partial job
        for (int i = 1; i <= 5; i++) {
            ImportRowError error = ImportRowError.builder()
                    .importJob(partialJob)
                    .rowNumber(10 + i * 5)
                    .rowData("{\"name\": \"Asset " + i + "\", \"type\": \"INVALID_TYPE\", \"owner\": \"User1\"}")
                    .errorType("VALIDATION_ERROR")
                    .errorMessage("Invalid asset type: INVALID_TYPE. Must be one of: APPLICATION, DATABASE, SERVER")
                    .fieldName("type")
                    .fieldValue("INVALID_TYPE")
                    .build();
            error.setCreatedAt(toLocalDateTime(Instant.now().minus(2, ChronoUnit.DAYS)));
            importRowErrorRepository.save(error);
        }

        // Failed import job - Risks
        ImportJob failedJob = ImportJob.builder()
                .importType(ImportType.RISKS)
                .status(ImportJobStatus.FAILED)
                .requestedBy(user)
                .fileName("risks_import_2024_01_22.csv")
                .filePath("/uploads/imports/risks_import_2024_01_22.csv")
                .fileSize(128000L)
                .totalRows(80)
                .processedRows(15)
                .successfulRows(0)
                .failedRows(15)
                .columnMapping("{\"title\": 0, \"description\": 1, \"likelihood\": 2, \"impact\": 3}")
                .validationRules("{\"required\": [\"title\"], \"numeric\": {\"likelihood\": [1, 5], \"impact\": [1, 5]}}")
                .startedAt(Instant.now().minus(1, ChronoUnit.DAYS))
                .completedAt(Instant.now().minus(1, ChronoUnit.DAYS).plusSeconds(30))
                .errorMessage("Import failed due to invalid data format. All rows contain missing required fields.")
                .resultSummary("{\"success\": 0, \"failed\": 15, \"warnings\": 0}")
                .errorFilePath("/uploads/imports/errors/risks_import_2024_01_22_errors.csv")
                .allowsRollback(false)
                .build();
        failedJob.setCreatedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        failedJob.setUpdatedAt(Instant.now().minus(1, ChronoUnit.DAYS).plusSeconds(30));
        failedJob = importJobRepository.save(failedJob);

        // Pending import job - Policies
        ImportJob pendingJob = ImportJob.builder()
                .importType(ImportType.POLICIES)
                .status(ImportJobStatus.PENDING)
                .requestedBy(user)
                .fileName("policies_import_2024_01_25.csv")
                .filePath("/uploads/imports/policies_import_2024_01_25.csv")
                .fileSize(102400L)
                .totalRows(50)
                .processedRows(0)
                .successfulRows(0)
                .failedRows(0)
                .columnMapping("{\"name\": 0, \"category\": 1, \"content\": 2, \"status\": 3}")
                .validationRules("{\"required\": [\"name\", \"category\"], \"maxLength\": {\"name\": 255}}")
                .allowsRollback(true)
                .build();
        pendingJob.setCreatedAt(Instant.now().minus(1, ChronoUnit.HOURS));
        pendingJob.setUpdatedAt(Instant.now().minus(1, ChronoUnit.HOURS));
        importJobRepository.save(pendingJob);

        // Running import job - Standards
        ImportJob runningJob = ImportJob.builder()
                .importType(ImportType.STANDARDS)
                .status(ImportJobStatus.RUNNING)
                .requestedBy(user)
                .fileName("standards_import_2024_01_26.csv")
                .filePath("/uploads/imports/standards_import_2024_01_26.csv")
                .fileSize(307200L)
                .totalRows(100)
                .processedRows(45)
                .successfulRows(43)
                .failedRows(2)
                .columnMapping("{\"name\": 0, \"description\": 1, \"version\": 2, \"publisher\": 3}")
                .validationRules("{\"required\": [\"name\"], \"numeric\": {\"version\": true}}")
                .startedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .resultSummary("{\"success\": 43, \"failed\": 2, \"warnings\": 0}")
                .allowsRollback(true)
                .build();
        runningJob.setCreatedAt(Instant.now().minus(30, ChronoUnit.MINUTES));
        runningJob.setUpdatedAt(Instant.now().minus(5, ChronoUnit.MINUTES));
        importJobRepository.save(runningJob);

        // Completed import job - Mappings
        ImportJob mappingsJob = ImportJob.builder()
                .importType(ImportType.MAPPINGS)
                .status(ImportJobStatus.COMPLETED)
                .requestedBy(user)
                .fileName("control_standard_mappings_2024_01_10.csv")
                .filePath("/uploads/imports/control_standard_mappings_2024_01_10.csv")
                .fileSize(81920L)
                .totalRows(200)
                .processedRows(200)
                .successfulRows(200)
                .failedRows(0)
                .columnMapping("{\"controlId\": 0, \"standardId\": 1, \"requirementId\": 2}")
                .validationRules("{\"required\": [\"controlId\", \"standardId\"], \"foreignKey\": {\"controlId\": \"controls\", \"standardId\": \"standards\"}}")
                .startedAt(Instant.now().minus(10, ChronoUnit.DAYS))
                .completedAt(Instant.now().minus(10, ChronoUnit.DAYS).plusSeconds(60))
                .resultSummary("{\"success\": 200, \"failed\": 0, \"warnings\": 0}")
                .allowsRollback(true)
                .build();
        mappingsJob.setCreatedAt(Instant.now().minus(10, ChronoUnit.DAYS));
        mappingsJob.setUpdatedAt(Instant.now().minus(10, ChronoUnit.DAYS).plusSeconds(60));
        importJobRepository.save(mappingsJob);
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}

