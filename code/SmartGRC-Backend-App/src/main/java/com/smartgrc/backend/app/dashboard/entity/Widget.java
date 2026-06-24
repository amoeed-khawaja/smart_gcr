package com.smartgrc.backend.app.dashboard.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-D1: Dashboard Widget - Individual widgets displayed on dashboards
 */
@Entity
@Table(name = "widgets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Widget extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private WidgetType type;

    @Column(name = "query_config", columnDefinition = "TEXT")
    private String queryConfig; // JSON configuration for data query

    @Column(name = "display_config", columnDefinition = "TEXT")
    private String displayConfig; // JSON configuration for display (chart type, colors, etc.)

    @Column(name = "default_width")
    private Integer defaultWidth = 4; // Grid width (1-12)

    @Column(name = "default_height")
    private Integer defaultHeight = 3; // Grid height

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "requires_permission", length = 100)
    private String requiresPermission; // Permission required to view this widget
}

