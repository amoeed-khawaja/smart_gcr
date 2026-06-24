package com.smartgrc.backend.app.dashboard.dto;

import com.smartgrc.backend.app.dashboard.entity.WidgetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WidgetResponse {
    private Long id;
    private String name;
    private String description;
    private WidgetType type;
    private String queryConfig;
    private String displayConfig;
    private Integer defaultWidth;
    private Integer defaultHeight;
    private Boolean isActive;
    private String requiresPermission;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

