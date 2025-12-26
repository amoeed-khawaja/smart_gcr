package com.smartgrc.backend.app.asset.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-S1: Asset classification levels (e.g., Public, Internal, Confidential, Restricted)
 */
@Entity
@Table(name = "asset_classifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetClassification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name; // e.g., "Public", "Internal", "Confidential", "Restricted"

    @Column(length = 500)
    private String description;

    @Column(name = "level", nullable = false)
    private Integer level; // 1-5, where 5 is most sensitive

    @Column(name = "requires_encryption")
    private Boolean requiresEncryption = false;

    @Column(name = "requires_access_control")
    private Boolean requiresAccessControl = true;

    @Column(name = "is_active")
    private Boolean isActive = true;
}

