package com.smartgrc.backend.app.dashboard.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import com.smartgrc.backend.app.user.entity.Role;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * UC-D1: Dashboard Layout - Role-based dashboard configurations
 */
@Entity
@Table(name = "dashboard_layouts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardLayout extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name; // e.g., "Risk Manager Dashboard", "Compliance Officer Dashboard"

    @Column(length = 500)
    private String description;

    @Column(name = "role_name", length = 100)
    private String roleName; // Role this dashboard is for (e.g., "RISK_MANAGER", "COMPLIANCE_OFFICER")

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "dashboard_layout_roles",
            joinColumns = @JoinColumn(name = "layout_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private List<Role> roles = new ArrayList<>();

    @Column(name = "is_default")
    private Boolean isDefault = false;

    @Column(name = "layout_config", columnDefinition = "TEXT")
    private String layoutConfig; // JSON configuration for widget positions

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "dashboard_layout_widgets",
            joinColumns = @JoinColumn(name = "layout_id"),
            inverseJoinColumns = @JoinColumn(name = "widget_id")
    )
    @Builder.Default
    private List<Widget> widgets = new ArrayList<>();

    @Column(name = "is_active")
    private Boolean isActive = true;
}

