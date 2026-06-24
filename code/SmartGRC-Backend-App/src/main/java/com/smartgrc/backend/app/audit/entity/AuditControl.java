package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-U1: Links controls to audits for testing.
 */
@Entity
@Table(name = "audit_controls")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditControl extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_id", nullable = false)
    private Audit audit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "control_id", nullable = false)
    private Control control;

    @Column(length = 1000)
    private String testObjective; // What we're testing

    @Enumerated(EnumType.STRING)
    @Column(name = "test_status", length = 30)
    private TestStatus testStatus = TestStatus.NOT_STARTED; // UC-U3: Test status

    @Column(name = "is_in_scope")
    private Boolean isInScope = true; // Whether control is in scope for this audit
}

