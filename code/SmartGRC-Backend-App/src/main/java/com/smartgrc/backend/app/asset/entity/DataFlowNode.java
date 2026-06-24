package com.smartgrc.backend.app.asset.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-S2: Nodes in a data flow (source, destination, intermediate points)
 */
@Entity
@Table(name = "data_flow_nodes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataFlowNode extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "data_flow_id", nullable = false)
    private DataFlow dataFlow;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private DataFlowNodeType nodeType; // SOURCE, DESTINATION, INTERMEDIATE, STORAGE

    // Link to asset (if the node is an asset)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;

    // Or store as text reference (for external systems, processes, etc.)
    @Column(name = "reference_name", length = 255)
    private String referenceName; // e.g., "Customer Portal", "External API", "Third-party Service"

    @Column(name = "reference_type", length = 100)
    private String referenceType; // e.g., "EXTERNAL_SYSTEM", "PROCESS", "SERVICE"

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "sequence_order")
    private Integer sequenceOrder; // Order in the flow (1, 2, 3...)

    @Column(name = "data_processed", columnDefinition = "TEXT")
    private String dataProcessed; // What data is processed at this node

    @Column(name = "processing_purpose", columnDefinition = "TEXT")
    private String processingPurpose; // Why data is processed here
}

