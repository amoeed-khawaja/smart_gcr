package com.smartgrc.backend.app.incident.entity;

import com.smartgrc.backend.app.compliance.entity.Control;
import com.smartgrc.backend.app.risk.entity.Risk;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "incident_links")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id")
    private Control control;

    // Keep assets as free-form reference for now (CMDB id, hostname, etc.)
    @Column(length = 255)
    private String assetReference;
}
