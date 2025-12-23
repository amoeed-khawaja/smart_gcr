package com.smartgrc.backend.app.compliance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "control_frameworks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlFramework {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "ISO 27001:2013"
    @Column(nullable = false, length = 150)
    private String name;

    // e.g. "ISO27001-2013"
    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(length = 500)
    private String description;

    public ControlFramework(String name, String code, String description) {
        this.name = name;
        this.code = code;
        this.description = description;
    }
}
