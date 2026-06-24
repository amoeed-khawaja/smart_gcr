package com.smartgrc.backend.app.asset.service;

import com.smartgrc.backend.app.asset.dto.*;
import com.smartgrc.backend.app.asset.entity.AssetLinkType;

import java.util.List;

/**
 * UC-S1, UC-S2, UC-S3: Asset Management Service
 */
public interface AssetService {
    // UC-S1: Asset Classification
    AssetClassificationResponse createClassification(AssetClassificationRequest request);
    AssetClassificationResponse updateClassification(Long id, AssetClassificationRequest request);
    AssetClassificationResponse getClassification(Long id);
    List<AssetClassificationResponse> getAllClassifications();
    void deleteClassification(Long id);
    
    // UC-S1: Asset Register
    AssetResponse createAsset(AssetRequest request);
    AssetResponse updateAsset(Long id, AssetRequest request);
    AssetResponse getAsset(Long id);
    List<AssetResponse> getAllAssets();
    List<AssetResponse> searchAssets(String searchTerm);
    List<AssetResponse> getAssetsByOwner(Long ownerId);
    List<AssetResponse> getAssetsByClassification(Long classificationId);
    List<AssetResponse> getAssetsByBusinessUnit(String businessUnit);
    void deleteAsset(Long id);
    AssetResponse retireAsset(Long id, String reason);
    
    // UC-S2: Data Flows
    DataFlowResponse createDataFlow(DataFlowRequest request);
    DataFlowResponse updateDataFlow(Long id, DataFlowRequest request);
    DataFlowResponse getDataFlow(Long id);
    List<DataFlowResponse> getAllDataFlows();
    List<DataFlowResponse> searchDataFlows(String searchTerm);
    List<DataFlowResponse> getDataFlowsRequiringReview();
    void deleteDataFlow(Long id);
    
    // UC-S2: Data Flow Nodes
    DataFlowNodeResponse addNodeToFlow(Long dataFlowId, DataFlowNodeRequest request);
    DataFlowNodeResponse updateNode(Long nodeId, DataFlowNodeRequest request);
    void deleteNode(Long nodeId);
    List<DataFlowNodeResponse> getNodesByFlow(Long dataFlowId);
    
    // UC-S2: Processors
    ProcessorResponse addProcessorToFlow(Long dataFlowId, ProcessorRequest request);
    ProcessorResponse updateProcessor(Long processorId, ProcessorRequest request);
    void deleteProcessor(Long processorId);
    List<ProcessorResponse> getProcessorsByFlow(Long dataFlowId);
    
    // UC-S3: Asset Links
    AssetLinkResponse createAssetLink(AssetLinkRequest request);
    AssetLinkResponse updateAssetLink(Long id, AssetLinkRequest request);
    void deleteAssetLink(Long id);
    List<AssetLinkResponse> getLinksByAsset(Long assetId);
    List<AssetLinkResponse> getLinksByEntity(AssetLinkType linkType, Long linkedEntityId);
    List<AssetLinkResponse> getLinksByAssetAndType(Long assetId, AssetLinkType linkType);
}

