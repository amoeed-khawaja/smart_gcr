package com.smartgrc.backend.app.risk.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "risk_categories")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;     // <-- previously name?
    private String summary;   // <-- previously description?
}

