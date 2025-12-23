package com.smartgrc.backend.app.standard.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "standard_requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StandardRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String code;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 200)
    private String category;   // <-- added: for things like "Access Control", "Governance", etc.

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standard_id")
    private Standard standard;
}
