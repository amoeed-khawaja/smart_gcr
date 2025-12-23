package com.smartgrc.backend.app.policy.controller;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.policy.dto.PolicyDTO;
import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import com.smartgrc.backend.app.policy.service.PolicyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    @PostMapping("/search")
    public ResponseEntity<PagedResponse<PolicyDTO>> search(@RequestBody PolicySearchCriteria criteria) {
        PagedResponse<PolicyDTO> result = service.search(criteria);
        return ResponseEntity.ok(result);
    }


    @PostMapping
    public ResponseEntity<PolicyDTO> create(@RequestBody PolicyDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PolicyDTO> update(@PathVariable Long id,
                                            @RequestBody PolicyDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PolicyDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PolicyDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<PolicyDTO>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(service.getByCategory(categoryId));
    }

    // GET all risks linked to a policy
    @GetMapping("/{id}/risks")
    public ResponseEntity<List<PolicyRiskSummary>> getRisksForPolicy(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRisksForPolicy(id));
    }

    // ATTACH risks to a policy
    @PostMapping("/{id}/risks")
    public ResponseEntity<Void> attachRisks(
            @PathVariable Long id,
            @RequestBody List<Long> riskIds) {

        service.attachRisks(id, riskIds);
        return ResponseEntity.ok().build();
    }

    // DETACH one risk from a policy
    @DeleteMapping("/{policyId}/risks/{riskId}")
    public ResponseEntity<Void> detachRisk(
            @PathVariable Long policyId,
            @PathVariable Long riskId) {

        service.detachRisk(policyId, riskId);
        return ResponseEntity.noContent().build();
    }

}
