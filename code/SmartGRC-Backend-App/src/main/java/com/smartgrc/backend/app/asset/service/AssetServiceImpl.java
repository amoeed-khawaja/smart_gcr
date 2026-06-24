package com.smartgrc.backend.app.asset.service;

import com.smartgrc.backend.app.asset.dto.*;
import com.smartgrc.backend.app.asset.entity.*;
import com.smartgrc.backend.app.asset.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-S1, UC-S2, UC-S3: Asset Management Service Implementation
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;
    private final AssetClassificationRepository classificationRepository;
    private final DataFlowRepository dataFlowRepository;
    private final DataFlowNodeRepository nodeRepository;
    private final ProcessorRepository processorRepository;
    private final AssetLinkRepository assetLinkRepository;
    private final UserRepository userRepository;

    // UC-S1: Asset Classification
    @Override
    public AssetClassificationResponse createClassification(AssetClassificationRequest request) {
        AssetClassification classification = AssetClassification.builder()
                .name(request.getName())
                .description(request.getDescription())
                .level(request.getLevel())
                .requiresEncryption(request.getRequiresEncryption())
                .requiresAccessControl(request.getRequiresAccessControl())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        classification = classificationRepository.save(classification);
        return mapToClassificationResponse(classification);
    }

    @Override
    public AssetClassificationResponse updateClassification(Long id, AssetClassificationRequest request) {
        AssetClassification classification = classificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Classification not found"));
        classification.setName(request.getName());
        classification.setDescription(request.getDescription());
        classification.setLevel(request.getLevel());
        classification.setRequiresEncryption(request.getRequiresEncryption());
        classification.setRequiresAccessControl(request.getRequiresAccessControl());
        if (request.getIsActive() != null) {
            classification.setIsActive(request.getIsActive());
        }
        classification = classificationRepository.save(classification);
        return mapToClassificationResponse(classification);
    }

    @Override
    @Transactional(readOnly = true)
    public AssetClassificationResponse getClassification(Long id) {
        AssetClassification classification = classificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Classification not found"));
        return mapToClassificationResponse(classification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetClassificationResponse> getAllClassifications() {
        return classificationRepository.findAll().stream()
                .map(this::mapToClassificationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteClassification(Long id) {
        // Check if any assets use this classification
        List<Asset> assets = assetRepository.findByClassificationId(id);
        if (!assets.isEmpty()) {
            throw new RuntimeException("Cannot delete classification: " + assets.size() + " assets are using it");
        }
        classificationRepository.deleteById(id);
    }

    // UC-S1: Asset Register
    @Override
    public AssetResponse createAsset(AssetRequest request) {
        // Business Rule: Owner required
        if (request.getOwnerId() == null) {
            throw new RuntimeException("Asset owner is required");
        }
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        // Business Rule: Classification mandatory
        if (request.getClassificationId() == null) {
            throw new RuntimeException("Asset classification is mandatory");
        }
        AssetClassification classification = classificationRepository.findById(request.getClassificationId())
                .orElseThrow(() -> new RuntimeException("Classification not found"));

        Asset asset = Asset.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .status(request.getStatus() != null ? request.getStatus() : AssetStatus.ACTIVE)
                .classification(classification)
                .owner(owner)
                .businessUnit(request.getBusinessUnit())
                .location(request.getLocation())
                .vendor(request.getVendor())
                .version(request.getVersion())
                .ipAddress(request.getIpAddress())
                .hostname(request.getHostname())
                .operatingSystem(request.getOperatingSystem())
                .acquisitionDate(request.getAcquisitionDate())
                .retirementDate(request.getRetirementDate())
                .lastUpdatedDate(request.getLastUpdatedDate())
                .nextReviewDate(request.getNextReviewDate())
                .criticality(request.getCriticality())
                .confidentialityLevel(request.getConfidentialityLevel())
                .integrityLevel(request.getIntegrityLevel())
                .availabilityLevel(request.getAvailabilityLevel())
                .notes(request.getNotes())
                .isRetired(false)
                .build();
        asset = assetRepository.save(asset);
        return mapToAssetResponse(asset);
    }

    @Override
    public AssetResponse updateAsset(Long id, AssetRequest request) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new RuntimeException("Owner not found"));
            asset.setOwner(owner);
        }

        if (request.getClassificationId() != null) {
            AssetClassification classification = classificationRepository.findById(request.getClassificationId())
                    .orElseThrow(() -> new RuntimeException("Classification not found"));
            asset.setClassification(classification);
        }

        if (request.getName() != null) asset.setName(request.getName());
        if (request.getDescription() != null) asset.setDescription(request.getDescription());
        if (request.getType() != null) asset.setType(request.getType());
        if (request.getStatus() != null) asset.setStatus(request.getStatus());
        if (request.getBusinessUnit() != null) asset.setBusinessUnit(request.getBusinessUnit());
        if (request.getLocation() != null) asset.setLocation(request.getLocation());
        if (request.getVendor() != null) asset.setVendor(request.getVendor());
        if (request.getVersion() != null) asset.setVersion(request.getVersion());
        if (request.getIpAddress() != null) asset.setIpAddress(request.getIpAddress());
        if (request.getHostname() != null) asset.setHostname(request.getHostname());
        if (request.getOperatingSystem() != null) asset.setOperatingSystem(request.getOperatingSystem());
        if (request.getAcquisitionDate() != null) asset.setAcquisitionDate(request.getAcquisitionDate());
        if (request.getRetirementDate() != null) asset.setRetirementDate(request.getRetirementDate());
        if (request.getLastUpdatedDate() != null) asset.setLastUpdatedDate(request.getLastUpdatedDate());
        if (request.getNextReviewDate() != null) asset.setNextReviewDate(request.getNextReviewDate());
        if (request.getCriticality() != null) asset.setCriticality(request.getCriticality());
        if (request.getConfidentialityLevel() != null) asset.setConfidentialityLevel(request.getConfidentialityLevel());
        if (request.getIntegrityLevel() != null) asset.setIntegrityLevel(request.getIntegrityLevel());
        if (request.getAvailabilityLevel() != null) asset.setAvailabilityLevel(request.getAvailabilityLevel());
        if (request.getNotes() != null) asset.setNotes(request.getNotes());

        asset = assetRepository.save(asset);
        return mapToAssetResponse(asset);
    }

    @Override
    @Transactional(readOnly = true)
    public AssetResponse getAsset(Long id) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found"));
        return mapToAssetResponse(asset);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getAllAssets() {
        return assetRepository.findAll().stream()
                .map(this::mapToAssetResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> searchAssets(String searchTerm) {
        return assetRepository.searchAssets(searchTerm).stream()
                .map(this::mapToAssetResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getAssetsByOwner(Long ownerId) {
        return assetRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToAssetResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getAssetsByClassification(Long classificationId) {
        return assetRepository.findByClassificationId(classificationId).stream()
                .map(this::mapToAssetResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getAssetsByBusinessUnit(String businessUnit) {
        return assetRepository.findByBusinessUnit(businessUnit).stream()
                .map(this::mapToAssetResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAsset(Long id) {
        assetRepository.deleteById(id);
    }

    @Override
    public AssetResponse retireAsset(Long id, String reason) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found"));
        asset.setIsRetired(true);
        asset.setStatus(AssetStatus.RETIRED);
        if (reason != null) {
            asset.setNotes((asset.getNotes() != null ? asset.getNotes() + "\n" : "") + "Retired: " + reason);
        }
        asset = assetRepository.save(asset);
        
        // UC-S3: Mark all links as having retired asset
        List<AssetLink> links = assetLinkRepository.findByAssetId(id);
        for (AssetLink link : links) {
            link.setAssetWasRetired(true);
            link.setAssetRetirementDate(asset.getRetirementDate());
            assetLinkRepository.save(link);
        }
        
        return mapToAssetResponse(asset);
    }

    // UC-S2: Data Flows
    @Override
    public DataFlowResponse createDataFlow(DataFlowRequest request) {
        DataFlow dataFlow = DataFlow.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .purpose(request.getPurpose())
                .legalBasis(request.getLegalBasis())
                .dataCategories(request.getDataCategories())
                .retentionPeriodDays(request.getRetentionPeriodDays())
                .requiresReview(request.getRequiresReview() != null ? request.getRequiresReview() : false)
                .lastReviewDate(request.getLastReviewDate())
                .nextReviewDate(request.getNextReviewDate())
                .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                .build();

        if (request.getProcessOwnerId() != null) {
            User processOwner = userRepository.findById(request.getProcessOwnerId())
                    .orElseThrow(() -> new RuntimeException("Process owner not found"));
            dataFlow.setProcessOwner(processOwner);
        }

        dataFlow = dataFlowRepository.save(dataFlow);

        // Add nodes if provided
        if (request.getNodes() != null) {
            for (DataFlowNodeRequest nodeRequest : request.getNodes()) {
                addNodeToFlow(dataFlow.getId(), nodeRequest);
            }
        }

        // Add processors if provided
        if (request.getProcessors() != null) {
            for (ProcessorRequest processorRequest : request.getProcessors()) {
                addProcessorToFlow(dataFlow.getId(), processorRequest);
            }
        }

        return mapToDataFlowResponse(dataFlow);
    }

    @Override
    public DataFlowResponse updateDataFlow(Long id, DataFlowRequest request) {
        DataFlow dataFlow = dataFlowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Data flow not found"));

        if (request.getName() != null) dataFlow.setName(request.getName());
        if (request.getDescription() != null) dataFlow.setDescription(request.getDescription());
        if (request.getPurpose() != null) dataFlow.setPurpose(request.getPurpose());
        if (request.getLegalBasis() != null) dataFlow.setLegalBasis(request.getLegalBasis());
        if (request.getDataCategories() != null) dataFlow.setDataCategories(request.getDataCategories());
        if (request.getRetentionPeriodDays() != null) dataFlow.setRetentionPeriodDays(request.getRetentionPeriodDays());
        if (request.getRequiresReview() != null) dataFlow.setRequiresReview(request.getRequiresReview());
        if (request.getLastReviewDate() != null) dataFlow.setLastReviewDate(request.getLastReviewDate());
        if (request.getNextReviewDate() != null) dataFlow.setNextReviewDate(request.getNextReviewDate());
        if (request.getStatus() != null) dataFlow.setStatus(request.getStatus());

        if (request.getProcessOwnerId() != null) {
            User processOwner = userRepository.findById(request.getProcessOwnerId())
                    .orElseThrow(() -> new RuntimeException("Process owner not found"));
            dataFlow.setProcessOwner(processOwner);
        }

        dataFlow = dataFlowRepository.save(dataFlow);
        return mapToDataFlowResponse(dataFlow);
    }

    @Override
    @Transactional(readOnly = true)
    public DataFlowResponse getDataFlow(Long id) {
        DataFlow dataFlow = dataFlowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Data flow not found"));
        return mapToDataFlowResponse(dataFlow);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DataFlowResponse> getAllDataFlows() {
        return dataFlowRepository.findAll().stream()
                .map(this::mapToDataFlowResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DataFlowResponse> searchDataFlows(String searchTerm) {
        return dataFlowRepository.searchDataFlows(searchTerm).stream()
                .map(this::mapToDataFlowResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DataFlowResponse> getDataFlowsRequiringReview() {
        return dataFlowRepository.findFlowsRequiringReview().stream()
                .map(this::mapToDataFlowResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteDataFlow(Long id) {
        dataFlowRepository.deleteById(id);
    }

    // UC-S2: Data Flow Nodes
    @Override
    public DataFlowNodeResponse addNodeToFlow(Long dataFlowId, DataFlowNodeRequest request) {
        DataFlow dataFlow = dataFlowRepository.findById(dataFlowId)
                .orElseThrow(() -> new RuntimeException("Data flow not found"));

        DataFlowNode node = DataFlowNode.builder()
                .dataFlow(dataFlow)
                .nodeType(request.getNodeType())
                .referenceName(request.getReferenceName())
                .referenceType(request.getReferenceType())
                .description(request.getDescription())
                .sequenceOrder(request.getSequenceOrder())
                .dataProcessed(request.getDataProcessed())
                .processingPurpose(request.getProcessingPurpose())
                .build();

        if (request.getAssetId() != null) {
            Asset asset = assetRepository.findById(request.getAssetId())
                    .orElseThrow(() -> new RuntimeException("Asset not found"));
            node.setAsset(asset);
        }

        node = nodeRepository.save(node);
        return mapToNodeResponse(node);
    }

    @Override
    public DataFlowNodeResponse updateNode(Long nodeId, DataFlowNodeRequest request) {
        DataFlowNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new RuntimeException("Node not found"));

        if (request.getNodeType() != null) node.setNodeType(request.getNodeType());
        if (request.getReferenceName() != null) node.setReferenceName(request.getReferenceName());
        if (request.getReferenceType() != null) node.setReferenceType(request.getReferenceType());
        if (request.getDescription() != null) node.setDescription(request.getDescription());
        if (request.getSequenceOrder() != null) node.setSequenceOrder(request.getSequenceOrder());
        if (request.getDataProcessed() != null) node.setDataProcessed(request.getDataProcessed());
        if (request.getProcessingPurpose() != null) node.setProcessingPurpose(request.getProcessingPurpose());

        if (request.getAssetId() != null) {
            Asset asset = assetRepository.findById(request.getAssetId())
                    .orElseThrow(() -> new RuntimeException("Asset not found"));
            node.setAsset(asset);
        }

        node = nodeRepository.save(node);
        return mapToNodeResponse(node);
    }

    @Override
    public void deleteNode(Long nodeId) {
        nodeRepository.deleteById(nodeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DataFlowNodeResponse> getNodesByFlow(Long dataFlowId) {
        return nodeRepository.findByDataFlowIdOrderBySequenceOrderAsc(dataFlowId).stream()
                .map(this::mapToNodeResponse)
                .collect(Collectors.toList());
    }

    // UC-S2: Processors
    @Override
    public ProcessorResponse addProcessorToFlow(Long dataFlowId, ProcessorRequest request) {
        DataFlow dataFlow = dataFlowRepository.findById(dataFlowId)
                .orElseThrow(() -> new RuntimeException("Data flow not found"));

        Processor processor = Processor.builder()
                .dataFlow(dataFlow)
                .name(request.getName())
                .organization(request.getOrganization())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .processingPurpose(request.getProcessingPurpose())
                .dataCategories(request.getDataCategories())
                .contractReference(request.getContractReference())
                .contractStartDate(request.getContractStartDate())
                .contractEndDate(request.getContractEndDate())
                .isSubProcessor(request.getIsSubProcessor() != null ? request.getIsSubProcessor() : false)
                .location(request.getLocation())
                .complianceCertifications(request.getComplianceCertifications())
                .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                .build();

        processor = processorRepository.save(processor);
        return mapToProcessorResponse(processor);
    }

    @Override
    public ProcessorResponse updateProcessor(Long processorId, ProcessorRequest request) {
        Processor processor = processorRepository.findById(processorId)
                .orElseThrow(() -> new RuntimeException("Processor not found"));

        if (request.getName() != null) processor.setName(request.getName());
        if (request.getOrganization() != null) processor.setOrganization(request.getOrganization());
        if (request.getContactPerson() != null) processor.setContactPerson(request.getContactPerson());
        if (request.getEmail() != null) processor.setEmail(request.getEmail());
        if (request.getPhone() != null) processor.setPhone(request.getPhone());
        if (request.getAddress() != null) processor.setAddress(request.getAddress());
        if (request.getProcessingPurpose() != null) processor.setProcessingPurpose(request.getProcessingPurpose());
        if (request.getDataCategories() != null) processor.setDataCategories(request.getDataCategories());
        if (request.getContractReference() != null) processor.setContractReference(request.getContractReference());
        if (request.getContractStartDate() != null) processor.setContractStartDate(request.getContractStartDate());
        if (request.getContractEndDate() != null) processor.setContractEndDate(request.getContractEndDate());
        if (request.getIsSubProcessor() != null) processor.setIsSubProcessor(request.getIsSubProcessor());
        if (request.getLocation() != null) processor.setLocation(request.getLocation());
        if (request.getComplianceCertifications() != null) processor.setComplianceCertifications(request.getComplianceCertifications());
        if (request.getStatus() != null) processor.setStatus(request.getStatus());

        processor = processorRepository.save(processor);
        return mapToProcessorResponse(processor);
    }

    @Override
    public void deleteProcessor(Long processorId) {
        processorRepository.deleteById(processorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcessorResponse> getProcessorsByFlow(Long dataFlowId) {
        return processorRepository.findByDataFlowId(dataFlowId).stream()
                .map(this::mapToProcessorResponse)
                .collect(Collectors.toList());
    }

    // UC-S3: Asset Links
    @Override
    public AssetLinkResponse createAssetLink(AssetLinkRequest request) {
        // Business Rule: Access control must restrict sensitive assets
        Asset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        AssetLink link = AssetLink.builder()
                .asset(asset)
                .linkType(request.getLinkType())
                .linkedEntityId(request.getLinkedEntityId())
                .linkedEntityCode(request.getLinkedEntityCode())
                .linkedEntityTitle(request.getLinkedEntityTitle())
                .notes(request.getNotes())
                .relationshipType(request.getRelationshipType())
                .isActive(true)
                .assetWasRetired(false)
                .build();

        link = assetLinkRepository.save(link);
        return mapToAssetLinkResponse(link);
    }

    @Override
    public AssetLinkResponse updateAssetLink(Long id, AssetLinkRequest request) {
        AssetLink link = assetLinkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset link not found"));

        if (request.getNotes() != null) link.setNotes(request.getNotes());
        if (request.getRelationshipType() != null) link.setRelationshipType(request.getRelationshipType());
        if (request.getLinkedEntityCode() != null) link.setLinkedEntityCode(request.getLinkedEntityCode());
        if (request.getLinkedEntityTitle() != null) link.setLinkedEntityTitle(request.getLinkedEntityTitle());

        link = assetLinkRepository.save(link);
        return mapToAssetLinkResponse(link);
    }

    @Override
    public void deleteAssetLink(Long id) {
        assetLinkRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLinkResponse> getLinksByAsset(Long assetId) {
        return assetLinkRepository.findByAssetIdAndIsActiveTrue(assetId).stream()
                .map(this::mapToAssetLinkResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLinkResponse> getLinksByEntity(AssetLinkType linkType, Long linkedEntityId) {
        return assetLinkRepository.findActiveLinksByTypeAndEntity(linkType, linkedEntityId).stream()
                .map(this::mapToAssetLinkResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLinkResponse> getLinksByAssetAndType(Long assetId, AssetLinkType linkType) {
        return assetLinkRepository.findByAssetIdAndLinkType(assetId, linkType).stream()
                .map(this::mapToAssetLinkResponse)
                .collect(Collectors.toList());
    }

    // Mapper methods
    private AssetClassificationResponse mapToClassificationResponse(AssetClassification classification) {
        return AssetClassificationResponse.builder()
                .id(classification.getId())
                .name(classification.getName())
                .description(classification.getDescription())
                .level(classification.getLevel())
                .requiresEncryption(classification.getRequiresEncryption())
                .requiresAccessControl(classification.getRequiresAccessControl())
                .isActive(classification.getIsActive())
                .createdAt(classification.getCreatedAt())
                .updatedAt(classification.getUpdatedAt())
                .build();
    }

    private AssetResponse mapToAssetResponse(Asset asset) {
        return AssetResponse.builder()
                .id(asset.getId())
                .code(asset.getCode())
                .name(asset.getName())
                .description(asset.getDescription())
                .type(asset.getType())
                .status(asset.getStatus())
                .classification(asset.getClassification() != null ? mapToClassificationResponse(asset.getClassification()) : null)
                .ownerId(asset.getOwner() != null ? asset.getOwner().getId() : null)
                .ownerUsername(asset.getOwner() != null ? asset.getOwner().getUsername() : null)
                .businessUnit(asset.getBusinessUnit())
                .location(asset.getLocation())
                .vendor(asset.getVendor())
                .version(asset.getVersion())
                .ipAddress(asset.getIpAddress())
                .hostname(asset.getHostname())
                .operatingSystem(asset.getOperatingSystem())
                .acquisitionDate(asset.getAcquisitionDate())
                .retirementDate(asset.getRetirementDate())
                .lastUpdatedDate(asset.getLastUpdatedDate())
                .nextReviewDate(asset.getNextReviewDate())
                .criticality(asset.getCriticality())
                .confidentialityLevel(asset.getConfidentialityLevel())
                .integrityLevel(asset.getIntegrityLevel())
                .availabilityLevel(asset.getAvailabilityLevel())
                .notes(asset.getNotes())
                .isRetired(asset.getIsRetired())
                .createdAt(asset.getCreatedAt())
                .updatedAt(asset.getUpdatedAt())
                .build();
    }

    private DataFlowResponse mapToDataFlowResponse(DataFlow dataFlow) {
        List<DataFlowNodeResponse> nodes = nodeRepository.findByDataFlowIdOrderBySequenceOrderAsc(dataFlow.getId()).stream()
                .map(this::mapToNodeResponse)
                .collect(Collectors.toList());

        List<ProcessorResponse> processors = processorRepository.findByDataFlowId(dataFlow.getId()).stream()
                .map(this::mapToProcessorResponse)
                .collect(Collectors.toList());

        return DataFlowResponse.builder()
                .id(dataFlow.getId())
                .code(dataFlow.getCode())
                .name(dataFlow.getName())
                .description(dataFlow.getDescription())
                .purpose(dataFlow.getPurpose())
                .legalBasis(dataFlow.getLegalBasis())
                .dataCategories(dataFlow.getDataCategories())
                .retentionPeriodDays(dataFlow.getRetentionPeriodDays())
                .requiresReview(dataFlow.getRequiresReview())
                .lastReviewDate(dataFlow.getLastReviewDate())
                .nextReviewDate(dataFlow.getNextReviewDate())
                .status(dataFlow.getStatus())
                .processOwnerId(dataFlow.getProcessOwner() != null ? dataFlow.getProcessOwner().getId() : null)
                .processOwnerUsername(dataFlow.getProcessOwner() != null ? dataFlow.getProcessOwner().getUsername() : null)
                .nodes(nodes)
                .processors(processors)
                .createdAt(dataFlow.getCreatedAt())
                .updatedAt(dataFlow.getUpdatedAt())
                .build();
    }

    private DataFlowNodeResponse mapToNodeResponse(DataFlowNode node) {
        return DataFlowNodeResponse.builder()
                .id(node.getId())
                .nodeType(node.getNodeType())
                .assetId(node.getAsset() != null ? node.getAsset().getId() : null)
                .assetName(node.getAsset() != null ? node.getAsset().getName() : null)
                .referenceName(node.getReferenceName())
                .referenceType(node.getReferenceType())
                .description(node.getDescription())
                .sequenceOrder(node.getSequenceOrder())
                .dataProcessed(node.getDataProcessed())
                .processingPurpose(node.getProcessingPurpose())
                .build();
    }

    private ProcessorResponse mapToProcessorResponse(Processor processor) {
        return ProcessorResponse.builder()
                .id(processor.getId())
                .dataFlowId(processor.getDataFlow() != null ? processor.getDataFlow().getId() : null)
                .name(processor.getName())
                .organization(processor.getOrganization())
                .contactPerson(processor.getContactPerson())
                .email(processor.getEmail())
                .phone(processor.getPhone())
                .address(processor.getAddress())
                .processingPurpose(processor.getProcessingPurpose())
                .dataCategories(processor.getDataCategories())
                .contractReference(processor.getContractReference())
                .contractStartDate(processor.getContractStartDate())
                .contractEndDate(processor.getContractEndDate())
                .isSubProcessor(processor.getIsSubProcessor())
                .location(processor.getLocation())
                .complianceCertifications(processor.getComplianceCertifications())
                .status(processor.getStatus())
                .createdAt(processor.getCreatedAt())
                .updatedAt(processor.getUpdatedAt())
                .build();
    }

    private AssetLinkResponse mapToAssetLinkResponse(AssetLink link) {
        return AssetLinkResponse.builder()
                .id(link.getId())
                .assetId(link.getAsset() != null ? link.getAsset().getId() : null)
                .assetCode(link.getAsset() != null ? link.getAsset().getCode() : null)
                .assetName(link.getAsset() != null ? link.getAsset().getName() : null)
                .linkType(link.getLinkType())
                .linkedEntityId(link.getLinkedEntityId())
                .linkedEntityCode(link.getLinkedEntityCode())
                .linkedEntityTitle(link.getLinkedEntityTitle())
                .notes(link.getNotes())
                .relationshipType(link.getRelationshipType())
                .isActive(link.getIsActive())
                .assetWasRetired(link.getAssetWasRetired())
                .assetRetirementDate(link.getAssetRetirementDate())
                .createdAt(link.getCreatedAt())
                .updatedAt(link.getUpdatedAt())
                .build();
    }
}

