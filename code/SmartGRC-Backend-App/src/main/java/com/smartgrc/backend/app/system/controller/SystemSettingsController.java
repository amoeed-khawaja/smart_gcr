package com.smartgrc.backend.app.system.controller;

import com.smartgrc.backend.app.system.dto.ConfigChangeLogResponse;
import com.smartgrc.backend.app.system.dto.SystemSettingRequest;
import com.smartgrc.backend.app.system.dto.SystemSettingResponse;
import com.smartgrc.backend.app.system.service.SystemSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/system/settings")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class SystemSettingsController {

    private final SystemSettingsService settingsService;

    @PostMapping
    public ResponseEntity<SystemSettingResponse> createSetting(@RequestBody SystemSettingRequest request) {
        return ResponseEntity.ok(settingsService.createSetting(request));
    }

    @PutMapping("/{key}")
    public ResponseEntity<SystemSettingResponse> updateSetting(
            @PathVariable String key, @RequestBody SystemSettingRequest request) {
        return ResponseEntity.ok(settingsService.updateSetting(key, request));
    }

    @GetMapping("/{key}")
    public ResponseEntity<SystemSettingResponse> getSetting(@PathVariable String key) {
        return ResponseEntity.ok(settingsService.getSetting(key));
    }

    @GetMapping
    public ResponseEntity<List<SystemSettingResponse>> getAllSettings() {
        return ResponseEntity.ok(settingsService.getAllSettings());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<SystemSettingResponse>> getSettingsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(settingsService.getSettingsByCategory(category));
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deleteSetting(@PathVariable String key) {
        settingsService.deleteSetting(key);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{key}/change-logs")
    public ResponseEntity<List<ConfigChangeLogResponse>> getChangeLogs(@PathVariable String key) {
        return ResponseEntity.ok(settingsService.getChangeLogs(key));
    }

    @GetMapping("/change-logs")
    public ResponseEntity<List<ConfigChangeLogResponse>> getChangeLogsByDateRange(
            @RequestParam Instant fromDate,
            @RequestParam Instant toDate) {
        return ResponseEntity.ok(settingsService.getChangeLogsByDateRange(fromDate, toDate));
    }
}

