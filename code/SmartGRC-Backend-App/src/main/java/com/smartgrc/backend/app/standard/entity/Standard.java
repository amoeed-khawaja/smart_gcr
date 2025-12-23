package com.smartgrc.backend.app.standard.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "standards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Standard extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "ISO/IEC 27001"
    @Column(nullable = false, length = 200)
    private String name;

    // e.g. "ISO27001-2013"
    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(length = 1000)
    private String description;

    // FRAMEWORK / REGULATION / INTERNAL, etc.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StandardType type;

    // e.g. "2013", "2022", "v1.0"
    @Column(length = 50)
    private String version;

    // e.g. "ISO", "NIST", "Internal"
    @Column(length = 255)
    private String source;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(
            mappedBy = "standard",
            cascade = CascadeType.ALL,
            orphanRemoval = false
    )
    @Builder.Default
    private Set<StandardRequirement> requirements = new HashSet<>();
}
