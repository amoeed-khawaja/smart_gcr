package com.smartgrc.backend.app.system.service;

import com.smartgrc.backend.app.system.dto.ConfigChangeLogResponse;
import com.smartgrc.backend.app.system.dto.SystemSettingRequest;
import com.smartgrc.backend.app.system.dto.SystemSettingResponse;
import com.smartgrc.backend.app.system.entity.ConfigChangeLog;
import com.smartgrc.backend.app.system.entity.SystemSetting;
import com.smartgrc.backend.app.system.repository.ConfigChangeLogRepository;
import com.smartgrc.backend.app.system.repository.SystemSettingRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SystemSettingsServiceImpl implements SystemSettingsService {

    private final SystemSettingRepository settingRepository;
    private final ConfigChangeLogRepository changeLogRepository;
    private final UserRepository userRepository;

    @Override
    public SystemSettingResponse createSetting(SystemSettingRequest request) {
        if (settingRepository.findByKey(request.getKey()).isPresent()) {
            throw new RuntimeException("Setting with key already exists: " + request.getKey());
        }

        SystemSetting setting = SystemSetting.builder()
                .key(request.getKey())
                .value(request.getValue())
                .description(request.getDescription())
                .category(request.getCategory())
                .dataType(request.getDataType())
                .defaultValue(request.getDefaultValue())
                .isEncrypted(request.getIsEncrypted() != null ? request.getIsEncrypted() : false)
                .requiresRestart(request.getRequiresRestart() != null ? request.getRequiresRestart() : false)
                .requiresSuperAdmin(request.getRequiresSuperAdmin() != null ? request.getRequiresSuperAdmin() : false)
                .validationRule(request.getValidationRule())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        setting = settingRepository.save(setting);
        return toResponse(setting);
    }

    @Override
    public SystemSettingResponse updateSetting(String key, SystemSettingRequest request) {
        SystemSetting setting = settingRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Setting not found: " + key));

        String oldValue = setting.getValue();

        if (request.getValue() != null) setting.setValue(request.getValue());
        if (request.getDescription() != null) setting.setDescription(request.getDescription());
        if (request.getCategory() != null) setting.setCategory(request.getCategory());
        if (request.getDataType() != null) setting.setDataType(request.getDataType());
        if (request.getDefaultValue() != null) setting.setDefaultValue(request.getDefaultValue());
        if (request.getIsEncrypted() != null) setting.setIsEncrypted(request.getIsEncrypted());
        if (request.getRequiresRestart() != null) setting.setRequiresRestart(request.getRequiresRestart());
        if (request.getRequiresSuperAdmin() != null) setting.setRequiresSuperAdmin(request.getRequiresSuperAdmin());
        if (request.getValidationRule() != null) setting.setValidationRule(request.getValidationRule());
        if (request.getIsActive() != null) setting.setIsActive(request.getIsActive());

        setting = settingRepository.save(setting);

        // Log the change
        logConfigChange(setting, oldValue, setting.getValue(), null);

        return toResponse(setting);
    }

    @Override
    @Transactional(readOnly = true)
    public SystemSettingResponse getSetting(String key) {
        SystemSetting setting = settingRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Setting not found: " + key));
        return toResponse(setting);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemSettingResponse> getAllSettings() {
        return settingRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemSettingResponse> getSettingsByCategory(String category) {
        return settingRepository.findByCategory(category).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteSetting(String key) {
        SystemSetting setting = settingRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Setting not found: " + key));
        settingRepository.delete(setting);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfigChangeLogResponse> getChangeLogs(String settingKey) {
        return changeLogRepository.findBySettingKey(settingKey).stream()
                .map(this::toChangeLogResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfigChangeLogResponse> getChangeLogsByDateRange(Instant fromDate, Instant toDate) {
        return changeLogRepository.findByDateRange(fromDate, toDate).stream()
                .map(this::toChangeLogResponse)
                .collect(Collectors.toList());
    }

    private void logConfigChange(SystemSetting setting, String oldValue, String newValue, String changeReason) {
        ConfigChangeLog log = ConfigChangeLog.builder()
                .setting(setting)
                .settingKey(setting.getKey())
                .oldValue(oldValue)
                .newValue(newValue)
                .changedAt(Instant.now())
                .changeReason(changeReason)
                .requiresRestart(setting.getRequiresRestart())
                .restartApplied(false)
                .build();

        // TODO: Set changedBy from security context
        changeLogRepository.save(log);
    }

    private SystemSettingResponse toResponse(SystemSetting setting) {
        return SystemSettingResponse.builder()
                .id(setting.getId())
                .key(setting.getKey())
                .value(setting.getValue())
                .description(setting.getDescription())
                .category(setting.getCategory())
                .dataType(setting.getDataType())
                .defaultValue(setting.getDefaultValue())
                .isEncrypted(setting.getIsEncrypted())
                .requiresRestart(setting.getRequiresRestart())
                .requiresSuperAdmin(setting.getRequiresSuperAdmin())
                .validationRule(setting.getValidationRule())
                .isActive(setting.getIsActive())
                .createdAt(setting.getCreatedAt())
                .updatedAt(setting.getUpdatedAt())
                .build();
    }

    private ConfigChangeLogResponse toChangeLogResponse(ConfigChangeLog log) {
        return ConfigChangeLogResponse.builder()
                .id(log.getId())
                .settingId(log.getSetting() != null ? log.getSetting().getId() : null)
                .settingKey(log.getSettingKey())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .changedAt(log.getChangedAt())
                .changedById(log.getChangedBy() != null ? log.getChangedBy().getId() : null)
                .changedByUsername(log.getChangedBy() != null ? log.getChangedBy().getUsername() : null)
                .changeReason(log.getChangeReason())
                .requiresRestart(log.getRequiresRestart())
                .restartApplied(log.getRestartApplied())
                .build();
    }
}

