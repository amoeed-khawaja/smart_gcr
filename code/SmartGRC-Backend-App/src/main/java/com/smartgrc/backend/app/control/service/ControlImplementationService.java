package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.ControlImplementationRequest;
import com.smartgrc.backend.app.control.dto.ControlImplementationResponse;

import java.util.List;

public interface ControlImplementationService {

    ControlImplementationResponse createImplementation(Long controlId, ControlImplementationRequest request);

    List<ControlImplementationResponse> getImplementations(Long controlId);

    ControlImplementationResponse updateImplementation(Long controlId, Long implId, ControlImplementationRequest request);

    void deleteImplementation(Long controlId, Long implId);

    // UC-C3: Explicit retire functionality
    ControlImplementationResponse retireImplementation(Long controlId, Long implId, String reason);
}
