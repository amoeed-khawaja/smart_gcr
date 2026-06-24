package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.asset.entity.*;
import com.smartgrc.backend.app.asset.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * UC-S1, UC-S2, UC-S3: Data seeder for asset management use cases.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(12)
public class AssetDataSeeder implements CommandLineRunner {

    private final AssetRepository assetRepository;
    private final AssetClassificationRepository classificationRepository;
    private final DataFlowRepository dataFlowRepository;
    private final DataFlowNodeRepository nodeRepository;
    private final ProcessorRepository processorRepository;
    private final AssetLinkRepository assetLinkRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (assetRepository.count() > 0) {
            log.info("Assets already exist, skipping seeder");
            return;
        }

        log.info("Seeding asset management data...");

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            log.warn("No users found, skipping asset seeder");
            return;
        }

        User owner1 = users.get(0);
        User owner2 = users.size() > 1 ? users.get(1) : users.get(0);
        User processOwner = users.size() > 2 ? users.get(2) : users.get(0);

        // UC-S1: Create asset classifications
        AssetClassification publicClass = AssetClassification.builder()
                .name("Public")
                .description("Publicly accessible information")
                .level(1)
                .requiresEncryption(false)
                .requiresAccessControl(false)
                .isActive(true)
                .build();
        publicClass = classificationRepository.save(publicClass);

        AssetClassification internalClass = AssetClassification.builder()
                .name("Internal")
                .description("Internal use only")
                .level(2)
                .requiresEncryption(false)
                .requiresAccessControl(true)
                .isActive(true)
                .build();
        internalClass = classificationRepository.save(internalClass);

        AssetClassification confidentialClass = AssetClassification.builder()
                .name("Confidential")
                .description("Confidential information requiring protection")
                .level(4)
                .requiresEncryption(true)
                .requiresAccessControl(true)
                .isActive(true)
                .build();
        confidentialClass = classificationRepository.save(confidentialClass);

        AssetClassification restrictedClass = AssetClassification.builder()
                .name("Restricted")
                .description("Highly sensitive information with strict access controls")
                .level(5)
                .requiresEncryption(true)
                .requiresAccessControl(true)
                .isActive(true)
                .build();
        restrictedClass = classificationRepository.save(restrictedClass);

        // UC-S1: Create assets
        Asset app1 = Asset.builder()
                .code("AST-001")
                .name("Customer Portal Application")
                .description("Web-based customer portal for account management")
                .type(AssetType.APPLICATION)
                .status(AssetStatus.ACTIVE)
                .classification(confidentialClass)
                .owner(owner1)
                .businessUnit("IT")
                .location("AWS US-East")
                .vendor("Internal")
                .version("2.5.1")
                .criticality("High")
                .confidentialityLevel("High")
                .integrityLevel("Medium")
                .availabilityLevel("High")
                .acquisitionDate(LocalDate.now().minusYears(2))
                .nextReviewDate(LocalDate.now().plusMonths(6))
                .isRetired(false)
                .build();
        app1.setCreatedAt(java.time.Instant.now());
        app1.setUpdatedAt(java.time.Instant.now());
        app1 = assetRepository.save(app1);

        Asset db1 = Asset.builder()
                .code("AST-002")
                .name("Customer Database")
                .description("Primary database storing customer information")
                .type(AssetType.DATABASE)
                .status(AssetStatus.ACTIVE)
                .classification(restrictedClass)
                .owner(owner1)
                .businessUnit("IT")
                .location("AWS US-East")
                .vendor("Amazon RDS")
                .version("PostgreSQL 14")
                .hostname("customer-db.internal")
                .criticality("Critical")
                .confidentialityLevel("Critical")
                .integrityLevel("Critical")
                .availabilityLevel("Critical")
                .acquisitionDate(LocalDate.now().minusYears(3))
                .nextReviewDate(LocalDate.now().plusMonths(3))
                .isRetired(false)
                .build();
        db1.setCreatedAt(java.time.Instant.now());
        db1.setUpdatedAt(java.time.Instant.now());
        db1 = assetRepository.save(db1);

        Asset server1 = Asset.builder()
                .code("AST-003")
                .name("Web Server Cluster")
                .description("Load-balanced web server cluster")
                .type(AssetType.SERVER)
                .status(AssetStatus.ACTIVE)
                .classification(internalClass)
                .owner(owner2)
                .businessUnit("IT")
                .location("AWS US-East")
                .vendor("Amazon EC2")
                .operatingSystem("Linux Ubuntu 22.04")
                .ipAddress("10.0.1.0/24")
                .criticality("High")
                .confidentialityLevel("Medium")
                .integrityLevel("High")
                .availabilityLevel("High")
                .acquisitionDate(LocalDate.now().minusYears(1))
                .nextReviewDate(LocalDate.now().plusMonths(6))
                .isRetired(false)
                .build();
        server1.setCreatedAt(java.time.Instant.now());
        server1.setUpdatedAt(java.time.Instant.now());
        server1 = assetRepository.save(server1);

        Asset process1 = Asset.builder()
                .code("AST-004")
                .name("Payment Processing Workflow")
                .description("Business process for handling payment transactions")
                .type(AssetType.PROCESS)
                .status(AssetStatus.ACTIVE)
                .classification(confidentialClass)
                .owner(owner1)
                .businessUnit("Finance")
                .criticality("Critical")
                .confidentialityLevel("High")
                .integrityLevel("Critical")
                .availabilityLevel("High")
                .acquisitionDate(LocalDate.now().minusMonths(6))
                .nextReviewDate(LocalDate.now().plusMonths(3))
                .isRetired(false)
                .build();
        process1.setCreatedAt(java.time.Instant.now());
        process1.setUpdatedAt(java.time.Instant.now());
        process1 = assetRepository.save(process1);

        // UC-S2: Create data flow
        DataFlow flow1 = DataFlow.builder()
                .code("DF-001")
                .name("Customer Data Collection Flow")
                .description("Data flow from customer portal to database and analytics")
                .purpose("Customer account management and analytics")
                .legalBasis("Contract - Customer agreement")
                .dataCategories("Personal data, Contact information, Account details")
                .retentionPeriodDays(2555) // 7 years
                .requiresReview(true)
                .lastReviewDate(LocalDate.now().minusMonths(6))
                .nextReviewDate(LocalDate.now().plusMonths(6))
                .status("ACTIVE")
                .processOwner(processOwner)
                .build();
        flow1.setCreatedAt(java.time.Instant.now());
        flow1.setUpdatedAt(java.time.Instant.now());
        flow1 = dataFlowRepository.save(flow1);

        // UC-S2: Create data flow nodes
        DataFlowNode sourceNode = DataFlowNode.builder()
                .dataFlow(flow1)
                .nodeType(DataFlowNodeType.SOURCE)
                .asset(app1)
                .description("Customer portal collects user input")
                .sequenceOrder(1)
                .dataProcessed("Personal information, account details")
                .processingPurpose("User registration and account management")
                .build();
        nodeRepository.save(sourceNode);

        DataFlowNode storageNode = DataFlowNode.builder()
                .dataFlow(flow1)
                .nodeType(DataFlowNodeType.STORAGE)
                .asset(db1)
                .description("Customer database stores collected data")
                .sequenceOrder(2)
                .dataProcessed("All customer data")
                .processingPurpose("Persistent storage")
                .build();
        nodeRepository.save(storageNode);

        DataFlowNode destNode = DataFlowNode.builder()
                .dataFlow(flow1)
                .nodeType(DataFlowNodeType.DESTINATION)
                .referenceName("Analytics Platform")
                .referenceType("EXTERNAL_SYSTEM")
                .description("Data exported to analytics platform")
                .sequenceOrder(3)
                .dataProcessed("Aggregated, anonymized customer data")
                .processingPurpose("Business analytics and reporting")
                .build();
        nodeRepository.save(destNode);

        // UC-S2: Create processors
        Processor processor1 = Processor.builder()
                .dataFlow(flow1)
                .name("Cloud Analytics Provider")
                .organization("Analytics Corp")
                .contactPerson("John Doe")
                .email("contact@analyticscorp.com")
                .phone("+1-555-0100")
                .address("123 Tech Street, San Francisco, CA")
                .processingPurpose("Data analytics and business intelligence")
                .dataCategories("Aggregated customer data, usage statistics")
                .contractReference("CONTRACT-2024-001")
                .contractStartDate(LocalDate.now().minusYears(1))
                .contractEndDate(LocalDate.now().plusYears(2))
                .isSubProcessor(false)
                .location("United States")
                .complianceCertifications("SOC 2 Type II, ISO 27001")
                .status("ACTIVE")
                .build();
        processorRepository.save(processor1);

        // UC-S3: Create asset links
        // Link asset to risk (assuming risk ID 1 exists)
        AssetLink riskLink = AssetLink.builder()
                .asset(app1)
                .linkType(AssetLinkType.RISK)
                .linkedEntityId(1L)
                .linkedEntityCode("RISK-001")
                .linkedEntityTitle("Data Breach Risk")
                .notes("Customer portal is vulnerable to data breaches")
                .relationshipType("AFFECTS")
                .isActive(true)
                .assetWasRetired(false)
                .build();
        riskLink.setCreatedAt(java.time.Instant.now());
        riskLink.setUpdatedAt(java.time.Instant.now());
        assetLinkRepository.save(riskLink);

        // Link asset to control (assuming control ID 1 exists)
        AssetLink controlLink = AssetLink.builder()
                .asset(db1)
                .linkType(AssetLinkType.CONTROL)
                .linkedEntityId(1L)
                .linkedEntityCode("CTRL-001")
                .linkedEntityTitle("Database Encryption Control")
                .notes("Database encryption protects customer data")
                .relationshipType("PROTECTS")
                .isActive(true)
                .assetWasRetired(false)
                .build();
        controlLink.setCreatedAt(java.time.Instant.now());
        controlLink.setUpdatedAt(java.time.Instant.now());
        assetLinkRepository.save(controlLink);

        log.info("Asset management data seeded successfully");
    }
}

