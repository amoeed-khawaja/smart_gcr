package com.smartgrc.backend.app.dashboard.service;

import com.smartgrc.backend.app.dashboard.dto.DashboardLayoutRequest;
import com.smartgrc.backend.app.dashboard.dto.DashboardLayoutResponse;
import com.smartgrc.backend.app.dashboard.dto.KPIValueResponse;
import com.smartgrc.backend.app.dashboard.dto.WidgetResponse;

import java.util.List;

public interface DashboardLayoutService {
    DashboardLayoutResponse createLayout(DashboardLayoutRequest request);
    DashboardLayoutResponse updateLayout(Long id, DashboardLayoutRequest request);
    DashboardLayoutResponse getLayout(Long id);
    DashboardLayoutResponse getLayoutForRole(String roleName);
    List<DashboardLayoutResponse> getAllLayouts();
    void deleteLayout(Long id);
    
    WidgetResponse createWidget(WidgetResponse request);
    WidgetResponse updateWidget(Long id, WidgetResponse request);
    WidgetResponse getWidget(Long id);
    List<WidgetResponse> getAllWidgets();
    void deleteWidget(Long id);
    
    List<KPIValueResponse> getKPIValues(List<String> kpiNames);
    KPIValueResponse getKPIValue(String kpiName);
}

