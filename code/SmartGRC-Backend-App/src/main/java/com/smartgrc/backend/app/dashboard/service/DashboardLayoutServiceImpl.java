package com.smartgrc.backend.app.dashboard.service;

import com.smartgrc.backend.app.dashboard.dto.*;
import com.smartgrc.backend.app.dashboard.entity.DashboardLayout;
import com.smartgrc.backend.app.dashboard.entity.KPIQuery;
import com.smartgrc.backend.app.dashboard.entity.Widget;
import com.smartgrc.backend.app.dashboard.repository.DashboardLayoutRepository;
import com.smartgrc.backend.app.dashboard.repository.KPIQueryRepository;
import com.smartgrc.backend.app.dashboard.repository.WidgetRepository;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DashboardLayoutServiceImpl implements DashboardLayoutService {

    private final DashboardLayoutRepository layoutRepository;
    private final WidgetRepository widgetRepository;
    private final KPIQueryRepository kpiQueryRepository;
    private final RoleRepository roleRepository;

    @Override
    public DashboardLayoutResponse createLayout(DashboardLayoutRequest request) {
        DashboardLayout layout = DashboardLayout.builder()
                .name(request.getName())
                .description(request.getDescription())
                .roleName(request.getRoleName())
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .layoutConfig(request.getLayoutConfig())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            List<Role> roles = roleRepository.findAllById(request.getRoleIds());
            layout.setRoles(roles);
        }

        if (request.getWidgetIds() != null && !request.getWidgetIds().isEmpty()) {
            List<Widget> widgets = widgetRepository.findAllById(request.getWidgetIds());
            layout.setWidgets(widgets);
        }

        layout = layoutRepository.save(layout);
        return toResponse(layout);
    }

    @Override
    public DashboardLayoutResponse updateLayout(Long id, DashboardLayoutRequest request) {
        DashboardLayout layout = layoutRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard layout not found"));

        if (request.getName() != null) layout.setName(request.getName());
        if (request.getDescription() != null) layout.setDescription(request.getDescription());
        if (request.getRoleName() != null) layout.setRoleName(request.getRoleName());
        if (request.getIsDefault() != null) layout.setIsDefault(request.getIsDefault());
        if (request.getLayoutConfig() != null) layout.setLayoutConfig(request.getLayoutConfig());
        if (request.getIsActive() != null) layout.setIsActive(request.getIsActive());

        if (request.getRoleIds() != null) {
            List<Role> roles = roleRepository.findAllById(request.getRoleIds());
            layout.setRoles(roles);
        }

        if (request.getWidgetIds() != null) {
            List<Widget> widgets = widgetRepository.findAllById(request.getWidgetIds());
            layout.setWidgets(widgets);
        }

        layout = layoutRepository.save(layout);
        return toResponse(layout);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardLayoutResponse getLayout(Long id) {
        DashboardLayout layout = layoutRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard layout not found"));
        return toResponse(layout);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardLayoutResponse getLayoutForRole(String roleName) {
        DashboardLayout layout = layoutRepository.findByRoleName(roleName)
                .orElseGet(() -> {
                    List<DashboardLayout> defaults = layoutRepository.findByIsDefaultTrue();
                    return defaults.isEmpty() ? null : defaults.get(0);
                });
        
        if (layout == null) {
            throw new RuntimeException("No dashboard layout found for role: " + roleName);
        }
        
        return toResponse(layout);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DashboardLayoutResponse> getAllLayouts() {
        return layoutRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteLayout(Long id) {
        layoutRepository.deleteById(id);
    }

    @Override
    public WidgetResponse createWidget(WidgetResponse request) {
        Widget widget = Widget.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .queryConfig(request.getQueryConfig())
                .displayConfig(request.getDisplayConfig())
                .defaultWidth(request.getDefaultWidth())
                .defaultHeight(request.getDefaultHeight())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .requiresPermission(request.getRequiresPermission())
                .build();

        widget = widgetRepository.save(widget);
        return toWidgetResponse(widget);
    }

    @Override
    public WidgetResponse updateWidget(Long id, WidgetResponse request) {
        Widget widget = widgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Widget not found"));

        if (request.getName() != null) widget.setName(request.getName());
        if (request.getDescription() != null) widget.setDescription(request.getDescription());
        if (request.getType() != null) widget.setType(request.getType());
        if (request.getQueryConfig() != null) widget.setQueryConfig(request.getQueryConfig());
        if (request.getDisplayConfig() != null) widget.setDisplayConfig(request.getDisplayConfig());
        if (request.getDefaultWidth() != null) widget.setDefaultWidth(request.getDefaultWidth());
        if (request.getDefaultHeight() != null) widget.setDefaultHeight(request.getDefaultHeight());
        if (request.getIsActive() != null) widget.setIsActive(request.getIsActive());
        if (request.getRequiresPermission() != null) widget.setRequiresPermission(request.getRequiresPermission());

        widget = widgetRepository.save(widget);
        return toWidgetResponse(widget);
    }

    @Override
    @Transactional(readOnly = true)
    public WidgetResponse getWidget(Long id) {
        Widget widget = widgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Widget not found"));
        return toWidgetResponse(widget);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WidgetResponse> getAllWidgets() {
        return widgetRepository.findAll().stream()
                .map(this::toWidgetResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteWidget(Long id) {
        widgetRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KPIValueResponse> getKPIValues(List<String> kpiNames) {
        return kpiNames.stream()
                .map(this::getKPIValue)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public KPIValueResponse getKPIValue(String kpiName) {
        KPIQuery kpi = kpiQueryRepository.findByName(kpiName).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("KPI not found: " + kpiName));

        // TODO: Execute query and get actual value
        // For now, return placeholder
        return KPIValueResponse.builder()
                .kpiName(kpiName)
                .currentValue(0.0)
                .targetValue(kpi.getTargetValue())
                .unit(kpi.getUnit())
                .lastUpdated(Instant.now())
                .status("ON_TARGET")
                .build();
    }

    private DashboardLayoutResponse toResponse(DashboardLayout layout) {
        return DashboardLayoutResponse.builder()
                .id(layout.getId())
                .name(layout.getName())
                .description(layout.getDescription())
                .roleName(layout.getRoleName())
                .roleNames(layout.getRoles().stream().map(Role::getName).collect(Collectors.toList()))
                .isDefault(layout.getIsDefault())
                .layoutConfig(layout.getLayoutConfig())
                .widgets(layout.getWidgets().stream().map(this::toWidgetResponse).collect(Collectors.toList()))
                .isActive(layout.getIsActive())
                .createdAt(layout.getCreatedAt())
                .updatedAt(layout.getUpdatedAt())
                .build();
    }

    private WidgetResponse toWidgetResponse(Widget widget) {
        return WidgetResponse.builder()
                .id(widget.getId())
                .name(widget.getName())
                .description(widget.getDescription())
                .type(widget.getType())
                .queryConfig(widget.getQueryConfig())
                .displayConfig(widget.getDisplayConfig())
                .defaultWidth(widget.getDefaultWidth())
                .defaultHeight(widget.getDefaultHeight())
                .isActive(widget.getIsActive())
                .requiresPermission(widget.getRequiresPermission())
                .createdAt(widget.getCreatedAt())
                .updatedAt(widget.getUpdatedAt())
                .build();
    }
}

