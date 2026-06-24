package com.smartgrc.backend.app.dashboard.controller;

import com.smartgrc.backend.app.dashboard.dto.*;
import com.smartgrc.backend.app.dashboard.service.DashboardLayoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard/layouts")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DashboardLayoutController {

    private final DashboardLayoutService layoutService;

    @PostMapping
    public ResponseEntity<DashboardLayoutResponse> createLayout(@RequestBody DashboardLayoutRequest request) {
        return ResponseEntity.ok(layoutService.createLayout(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DashboardLayoutResponse> updateLayout(@PathVariable Long id, @RequestBody DashboardLayoutRequest request) {
        return ResponseEntity.ok(layoutService.updateLayout(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DashboardLayoutResponse> getLayout(@PathVariable Long id) {
        return ResponseEntity.ok(layoutService.getLayout(id));
    }

    @GetMapping("/role/{roleName}")
    public ResponseEntity<DashboardLayoutResponse> getLayoutForRole(@PathVariable String roleName) {
        return ResponseEntity.ok(layoutService.getLayoutForRole(roleName));
    }

    @GetMapping
    public ResponseEntity<List<DashboardLayoutResponse>> getAllLayouts() {
        return ResponseEntity.ok(layoutService.getAllLayouts());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLayout(@PathVariable Long id) {
        layoutService.deleteLayout(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/widgets")
    public ResponseEntity<WidgetResponse> createWidget(@RequestBody WidgetResponse request) {
        return ResponseEntity.ok(layoutService.createWidget(request));
    }

    @PutMapping("/widgets/{id}")
    public ResponseEntity<WidgetResponse> updateWidget(@PathVariable Long id, @RequestBody WidgetResponse request) {
        return ResponseEntity.ok(layoutService.updateWidget(id, request));
    }

    @GetMapping("/widgets/{id}")
    public ResponseEntity<WidgetResponse> getWidget(@PathVariable Long id) {
        return ResponseEntity.ok(layoutService.getWidget(id));
    }

    @GetMapping("/widgets")
    public ResponseEntity<List<WidgetResponse>> getAllWidgets() {
        return ResponseEntity.ok(layoutService.getAllWidgets());
    }

    @DeleteMapping("/widgets/{id}")
    public ResponseEntity<Void> deleteWidget(@PathVariable Long id) {
        layoutService.deleteWidget(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/kpis")
    public ResponseEntity<List<KPIValueResponse>> getKPIValues(@RequestParam List<String> kpiNames) {
        return ResponseEntity.ok(layoutService.getKPIValues(kpiNames));
    }

    @GetMapping("/kpis/{kpiName}")
    public ResponseEntity<KPIValueResponse> getKPIValue(@PathVariable String kpiName) {
        return ResponseEntity.ok(layoutService.getKPIValue(kpiName));
    }
}

