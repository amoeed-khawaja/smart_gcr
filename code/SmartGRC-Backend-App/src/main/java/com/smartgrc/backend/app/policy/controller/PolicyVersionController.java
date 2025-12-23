package com.smartgrc.backend.app.policy.controller;

import com.smartgrc.backend.app.policy.dto.PolicyVersionDTO;
import com.smartgrc.backend.app.policy.service.PolicyVersionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies/{policyId}/versions")
public class PolicyVersionController {

    private final PolicyVersionService service;

    public PolicyVersionController(PolicyVersionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PolicyVersionDTO>> getVersionsForPolicy(
            @PathVariable Long policyId) {
        return ResponseEntity.ok(service.getVersionsForPolicy(policyId));
    }

    @GetMapping("/{versionNumber}")
    public ResponseEntity<PolicyVersionDTO> getVersion(
            @PathVariable Long policyId,
            @PathVariable Integer versionNumber) {
        return ResponseEntity.ok(service.getVersion(policyId, versionNumber));
    }
}
