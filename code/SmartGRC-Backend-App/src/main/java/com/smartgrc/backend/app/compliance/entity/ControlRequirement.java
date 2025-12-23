package com.smartgrc.backend.app.compliance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "control_requirements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "A.9.2.3"
    @Column(nullable = false, length = 50)
    private String reference;

    // short label: "Management of privileged access rights"
    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "framework_id", nullable = false)
    private ControlFramework framework;

    public ControlRequirement(String reference, String title, String description, ControlFramework framework) {
        this.reference = reference;
        this.title = title;
        this.description = description;
        this.framework = framework;
    }
}
