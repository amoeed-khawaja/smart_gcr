package com.smartgrc.backend.app.dashboard.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-D1: KPI Query - Configuration for KPI metric calculations
 */
@Entity
@Table(name = "kpi_queries")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KPIQuery extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name; // e.g., "Total Risks", "Compliance Percentage"

    @Column(length = 500)
    private String description;

    @Column(name = "query_type", length = 50)
    private String queryType; // SQL, JPQL, SERVICE_METHOD

    @Column(name = "query_string", columnDefinition = "TEXT")
    private String queryString; // The actual query or method reference

    @Column(name = "target_value")
    private Double targetValue; // Target KPI value

    @Column(name = "unit", length = 50)
    private String unit; // e.g., "%", "count", "$"

    @Column(name = "refresh_interval_seconds")
    private Integer refreshIntervalSeconds = 300; // How often to refresh (5 min default)

    @Column(name = "is_active")
    private Boolean isActive = true;
}

