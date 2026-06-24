package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * UC-U2: Audit engagement with defined scope (program/standard/controls/units).
 */
@Entity
@Table(name = "audit_engagements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEngagement extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name; // Engagement name

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private EngagementStatus status = EngagementStatus.PLANNED;

    // UC-U2: Scope definition
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id")
    private Program program; // Scope by program

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standard_id")
    private Standard standard; // Scope by standard

    @Column(length = 1000)
    private String scopeDescription; // Free-text scope description

    // UC-U2: Engagement owner and dates
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner; // Engagement owner (mandatory)

    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;

    private LocalDate actualStartDate;
    private LocalDate actualEndDate;

    // UC-U2: Audit team
    @ManyToMany
    @JoinTable(
            name = "engagement_team_members",
            joinColumns = @JoinColumn(name = "engagement_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> teamMembers = new HashSet<>();

    // UC-U1: In-scope controls
    @ManyToMany
    @JoinTable(
            name = "engagement_controls",
            joinColumns = @JoinColumn(name = "engagement_id"),
            inverseJoinColumns = @JoinColumn(name = "control_id")
    )
    private Set<Control> inScopeControls = new HashSet<>();

    // UC-U1: Link to audit execution
    @OneToOne(mappedBy = "engagement", cascade = CascadeType.ALL)
    private Audit audit; // The actual audit execution
}

