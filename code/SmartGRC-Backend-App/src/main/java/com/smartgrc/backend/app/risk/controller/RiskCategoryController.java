package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskCategoryRequest;
import com.smartgrc.backend.app.risk.dto.RiskCategoryResponse;
import com.smartgrc.backend.app.risk.service.RiskCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/risk-categories")
@RequiredArgsConstructor
public class RiskCategoryController {

    private final RiskCategoryService service;

    @GetMapping
    public List<RiskCategoryResponse> getAll() {
        return service.getAll();   // returns List<RiskCategoryResponse>
    }

    @PostMapping
    public ResponseEntity<RiskCategoryResponse> create(@RequestBody RiskCategoryRequest request) {
        RiskCategoryResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/risk-categories/" + created.getId()))
                .body(created);
    }
}
