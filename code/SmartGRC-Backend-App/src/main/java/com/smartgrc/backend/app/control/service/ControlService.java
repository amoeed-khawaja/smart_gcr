package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.*;

import java.util.List;

public interface ControlService {

    ControlResponse createControl(ControlRequest request);

    ControlResponse updateControl(Long id, ControlRequest request);

    ControlResponse getControl(Long id);

    List<ControlResponse> getAllControls();

    void deleteControl(Long id);

    ControlResponse addMappings(Long controlId, ControlMappingRequest request);

    ControlResponse removeMapping(Long controlId, Long mappingId);

    List<ControlImplementationResponse> getImplementations(Long controlId);

    // Lifecycle Management (UC-C1)
    ControlResponse updateStatus(Long id, String status);
}
