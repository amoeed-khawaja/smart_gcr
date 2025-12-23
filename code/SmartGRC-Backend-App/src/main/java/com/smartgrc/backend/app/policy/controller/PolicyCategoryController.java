package com.smartgrc.backend.app.policy.controller;

import com.smartgrc.backend.app.policy.dto.PolicyCategoryDTO;
import com.smartgrc.backend.app.policy.service.PolicyCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policy-categories")
public class PolicyCategoryController {

    private final PolicyCategoryService service;

    public PolicyCategoryController(PolicyCategoryService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PolicyCategoryDTO> create(@RequestBody PolicyCategoryDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PolicyCategoryDTO> update(@PathVariable Long id,
                                                    @RequestBody PolicyCategoryDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PolicyCategoryDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PolicyCategoryDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
}
