package com.smartgrc.backend.app.asset.controller;

import com.smartgrc.backend.app.asset.dto.*;
import com.smartgrc.backend.app.asset.entity.AssetLinkType;
import com.smartgrc.backend.app.asset.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-S1, UC-S2, UC-S3: Asset Management Controller
 */
@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AssetController {

    private final AssetService assetService;

    // UC-S1: Asset Classification
    @PostMapping("/classifications")
    public ResponseEntity<AssetClassificationResponse> createClassification(@RequestBody AssetClassificationRequest request) {
        return ResponseEntity.ok(assetService.createClassification(request));
    }

    @PutMapping("/classifications/{id}")
    public ResponseEntity<AssetClassificationResponse> updateClassification(
            @PathVariable Long id, @RequestBody AssetClassificationRequest request) {
        return ResponseEntity.ok(assetService.updateClassification(id, request));
    }

    @GetMapping("/classifications/{id}")
    public ResponseEntity<AssetClassificationResponse> getClassification(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.getClassification(id));
    }

    @GetMapping("/classifications")
    public ResponseEntity<List<AssetClassificationResponse>> getAllClassifications() {
        return ResponseEntity.ok(assetService.getAllClassifications());
    }

    @DeleteMapping("/classifications/{id}")
    public ResponseEntity<Void> deleteClassification(@PathVariable Long id) {
        assetService.deleteClassification(id);
        return ResponseEntity.noContent().build();
    }

    // UC-S1: Asset Register
    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(@RequestBody AssetRequest request) {
        return ResponseEntity.ok(assetService.createAsset(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponse> updateAsset(
            @PathVariable Long id, @RequestBody AssetRequest request) {
        return ResponseEntity.ok(assetService.updateAsset(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponse> getAsset(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.getAsset(id));
    }

    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAllAssets() {
        return ResponseEntity.ok(assetService.getAllAssets());
    }

    @GetMapping("/search")
    public ResponseEntity<List<AssetResponse>> searchAssets(@RequestParam String q) {
        return ResponseEntity.ok(assetService.searchAssets(q));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<AssetResponse>> getAssetsByOwner(@PathVariable Long ownerId) {
        return ResponseEntity.ok(assetService.getAssetsByOwner(ownerId));
    }

    @GetMapping("/classification/{classificationId}")
    public ResponseEntity<List<AssetResponse>> getAssetsByClassification(@PathVariable Long classificationId) {
        return ResponseEntity.ok(assetService.getAssetsByClassification(classificationId));
    }

    @GetMapping("/business-unit/{businessUnit}")
    public ResponseEntity<List<AssetResponse>> getAssetsByBusinessUnit(@PathVariable String businessUnit) {
        return ResponseEntity.ok(assetService.getAssetsByBusinessUnit(businessUnit));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/retire")
    public ResponseEntity<AssetResponse> retireAsset(
            @PathVariable Long id, @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(assetService.retireAsset(id, reason));
    }

    // UC-S2: Data Flows
    @PostMapping("/data-flows")
    public ResponseEntity<DataFlowResponse> createDataFlow(@RequestBody DataFlowRequest request) {
        return ResponseEntity.ok(assetService.createDataFlow(request));
    }

    @PutMapping("/data-flows/{id}")
    public ResponseEntity<DataFlowResponse> updateDataFlow(
            @PathVariable Long id, @RequestBody DataFlowRequest request) {
        return ResponseEntity.ok(assetService.updateDataFlow(id, request));
    }

    @GetMapping("/data-flows/{id}")
    public ResponseEntity<DataFlowResponse> getDataFlow(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.getDataFlow(id));
    }

    @GetMapping("/data-flows")
    public ResponseEntity<List<DataFlowResponse>> getAllDataFlows() {
        return ResponseEntity.ok(assetService.getAllDataFlows());
    }

    @GetMapping("/data-flows/search")
    public ResponseEntity<List<DataFlowResponse>> searchDataFlows(@RequestParam String q) {
        return ResponseEntity.ok(assetService.searchDataFlows(q));
    }

    @GetMapping("/data-flows/requiring-review")
    public ResponseEntity<List<DataFlowResponse>> getDataFlowsRequiringReview() {
        return ResponseEntity.ok(assetService.getDataFlowsRequiringReview());
    }

    @DeleteMapping("/data-flows/{id}")
    public ResponseEntity<Void> deleteDataFlow(@PathVariable Long id) {
        assetService.deleteDataFlow(id);
        return ResponseEntity.noContent().build();
    }

    // UC-S2: Data Flow Nodes
    @PostMapping("/data-flows/{dataFlowId}/nodes")
    public ResponseEntity<DataFlowNodeResponse> addNodeToFlow(
            @PathVariable Long dataFlowId, @RequestBody DataFlowNodeRequest request) {
        return ResponseEntity.ok(assetService.addNodeToFlow(dataFlowId, request));
    }

    @PutMapping("/data-flows/nodes/{nodeId}")
    public ResponseEntity<DataFlowNodeResponse> updateNode(
            @PathVariable Long nodeId, @RequestBody DataFlowNodeRequest request) {
        return ResponseEntity.ok(assetService.updateNode(nodeId, request));
    }

    @DeleteMapping("/data-flows/nodes/{nodeId}")
    public ResponseEntity<Void> deleteNode(@PathVariable Long nodeId) {
        assetService.deleteNode(nodeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/data-flows/{dataFlowId}/nodes")
    public ResponseEntity<List<DataFlowNodeResponse>> getNodesByFlow(@PathVariable Long dataFlowId) {
        return ResponseEntity.ok(assetService.getNodesByFlow(dataFlowId));
    }

    // UC-S2: Processors
    @PostMapping("/data-flows/{dataFlowId}/processors")
    public ResponseEntity<ProcessorResponse> addProcessorToFlow(
            @PathVariable Long dataFlowId, @RequestBody ProcessorRequest request) {
        return ResponseEntity.ok(assetService.addProcessorToFlow(dataFlowId, request));
    }

    @PutMapping("/data-flows/processors/{processorId}")
    public ResponseEntity<ProcessorResponse> updateProcessor(
            @PathVariable Long processorId, @RequestBody ProcessorRequest request) {
        return ResponseEntity.ok(assetService.updateProcessor(processorId, request));
    }

    @DeleteMapping("/data-flows/processors/{processorId}")
    public ResponseEntity<Void> deleteProcessor(@PathVariable Long processorId) {
        assetService.deleteProcessor(processorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/data-flows/{dataFlowId}/processors")
    public ResponseEntity<List<ProcessorResponse>> getProcessorsByFlow(@PathVariable Long dataFlowId) {
        return ResponseEntity.ok(assetService.getProcessorsByFlow(dataFlowId));
    }

    // UC-S3: Asset Links
    @PostMapping("/links")
    public ResponseEntity<AssetLinkResponse> createAssetLink(@RequestBody AssetLinkRequest request) {
        return ResponseEntity.ok(assetService.createAssetLink(request));
    }

    @PutMapping("/links/{id}")
    public ResponseEntity<AssetLinkResponse> updateAssetLink(
            @PathVariable Long id, @RequestBody AssetLinkRequest request) {
        return ResponseEntity.ok(assetService.updateAssetLink(id, request));
    }

    @DeleteMapping("/links/{id}")
    public ResponseEntity<Void> deleteAssetLink(@PathVariable Long id) {
        assetService.deleteAssetLink(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{assetId}/links")
    public ResponseEntity<List<AssetLinkResponse>> getLinksByAsset(@PathVariable Long assetId) {
        return ResponseEntity.ok(assetService.getLinksByAsset(assetId));
    }

    @GetMapping("/links")
    public ResponseEntity<List<AssetLinkResponse>> getLinksByEntity(
            @RequestParam AssetLinkType linkType, @RequestParam Long linkedEntityId) {
        return ResponseEntity.ok(assetService.getLinksByEntity(linkType, linkedEntityId));
    }

    @GetMapping("/{assetId}/links/{linkType}")
    public ResponseEntity<List<AssetLinkResponse>> getLinksByAssetAndType(
            @PathVariable Long assetId, @PathVariable AssetLinkType linkType) {
        return ResponseEntity.ok(assetService.getLinksByAssetAndType(assetId, linkType));
    }
}

