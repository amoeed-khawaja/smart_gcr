package com.smartgrc.backend.app.asset.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * UC-S2: Processor - Third parties that process data in a data flow
 */
@Entity
@Table(name = "processors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Processor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "data_flow_id", nullable = false)
    private DataFlow dataFlow;

    @Column(nullable = false, length = 255)
    private String name; // Processor name (e.g., "Cloud Provider X", "Analytics Vendor Y")

    @Column(length = 255)
    private String organization;

    @Column(length = 255)
    private String contactPerson;

    @Column(length = 255)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(name = "processing_purpose", columnDefinition = "TEXT")
    private String processingPurpose; // What they do with the data

    @Column(name = "data_categories", columnDefinition = "TEXT")
    private String dataCategories; // What data they process

    @Column(name = "contract_reference", length = 255)
    private String contractReference; // Contract or agreement reference

    @Column(name = "contract_start_date")
    private LocalDate contractStartDate;

    @Column(name = "contract_end_date")
    private LocalDate contractEndDate;

    @Column(name = "is_sub_processor")
    private Boolean isSubProcessor = false; // Whether they use sub-processors

    @Column(name = "location", length = 255)
    private String location; // Where processing occurs (country/region)

    @Column(name = "compliance_certifications", columnDefinition = "TEXT")
    private String complianceCertifications; // e.g., "ISO 27001", "SOC 2", "GDPR Compliant"

    @Column(name = "status", length = 50)
    private String status = "ACTIVE"; // ACTIVE, INACTIVE, TERMINATED
}

