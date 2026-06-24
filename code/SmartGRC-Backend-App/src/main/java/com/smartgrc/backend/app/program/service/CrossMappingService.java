package com.smartgrc.backend.app.program.service;

import com.smartgrc.backend.app.program.dto.CrossMappingRequest;
import com.smartgrc.backend.app.program.dto.CrossMappingResponse;

import java.util.List;

public interface CrossMappingService {
    CrossMappingResponse createCrossMapping(Long programId, CrossMappingRequest request);
    CrossMappingResponse updateCrossMapping(Long programId, Long mappingId, CrossMappingRequest request);
    void deleteCrossMapping(Long programId, Long mappingId);
    List<CrossMappingResponse> getCrossMappingsByProgram(Long programId);
    List<CrossMappingResponse> getCrossMappingsByRequirement(Long programId, Long requirementId);
    List<CrossMappingResponse> findOverlappingRequirements(Long programId);
}

