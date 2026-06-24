package com.smartgrc.backend.app.system.service;

import com.smartgrc.backend.app.system.dto.ConfigChangeLogResponse;
import com.smartgrc.backend.app.system.dto.SystemSettingRequest;
import com.smartgrc.backend.app.system.dto.SystemSettingResponse;

import java.time.Instant;
import java.util.List;

public interface SystemSettingsService {
    SystemSettingResponse createSetting(SystemSettingRequest request);
    SystemSettingResponse updateSetting(String key, SystemSettingRequest request);
    SystemSettingResponse getSetting(String key);
    List<SystemSettingResponse> getAllSettings();
    List<SystemSettingResponse> getSettingsByCategory(String category);
    void deleteSetting(String key);
    
    List<ConfigChangeLogResponse> getChangeLogs(String settingKey);
    List<ConfigChangeLogResponse> getChangeLogsByDateRange(Instant fromDate, Instant toDate);
}

