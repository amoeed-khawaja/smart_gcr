package com.smartgrc.backend.app.dashboard.dto;

import lombok.Data;
import java.util.List;

@Data
public class DashboardLayoutRequest {
    private String name;
    private String description;
    private String roleName;
    private List<Long> roleIds;
    private Boolean isDefault;
    private String layoutConfig;
    private List<Long> widgetIds;
    private Boolean isActive;
}

