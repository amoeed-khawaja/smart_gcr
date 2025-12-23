package com.smartgrc.backend.app.policy.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "policy_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    public PolicyCategory(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
