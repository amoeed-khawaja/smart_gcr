package com.smartgrc.backend.app.compliance.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "compliance_standards")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ComplianceStandard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;   // "ISO27001", "SOC2", "PCI-DSS"

    @Column(nullable = false)
    private String name;   // "ISO 27001:2022 Information Security"

    private String version; // "2022", "4.0", etc.

    @Column(length = 2000)
    private String description;
}
