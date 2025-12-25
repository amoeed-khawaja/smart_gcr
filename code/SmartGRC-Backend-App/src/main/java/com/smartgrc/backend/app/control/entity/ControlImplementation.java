package com.smartgrc.backend.app.control.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

import static com.smartgrc.backend.app.control.entity.ControlEnums.ImplementationStatus;

@Entity
@Table(name = "control_implementations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlImplementation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent control
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "control_id")
    private Control control;

    @Column(nullable = false, length = 255)
    private String name; // Implementation Name

    @Column(length = 2000)
    private String description; // what is done, where, by whom

    // For now, we keep related assets as free text; later you can normalize to Asset entity.
    @Column(length = 500)
    private String relatedAssets;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner; // Implementation Owner

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ImplementationStatus status;

    // UC-C4: Workflow status for approval process
    @Enumerated(EnumType.STRING)
    @Column(name = "workflow_status", length = 50)
    private ControlEnums.ControlWorkflowStatus workflowStatus = ControlEnums.ControlWorkflowStatus.DRAFT;

    @Column(length = 2000)
    private String evidenceLinks; // URLs / file references, comma-separated or JSON later

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
