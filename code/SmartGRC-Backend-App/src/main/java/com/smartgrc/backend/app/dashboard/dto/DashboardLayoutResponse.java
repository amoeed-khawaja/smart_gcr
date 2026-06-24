package com.smartgrc.backend.app.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardLayoutResponse {
    private Long id;
    private String name;
    private String description;
    private String roleName;
    private List<String> roleNames;
    private Boolean isDefault;
    private String layoutConfig;
    private List<WidgetResponse> widgets;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

