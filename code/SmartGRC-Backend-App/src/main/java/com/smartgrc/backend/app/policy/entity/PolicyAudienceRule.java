package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.user.entity.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * UC-Y4: Audience rules for policy visibility and access control.
 */
@Entity
@Table(name = "policy_audience_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyAudienceRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_version_id", nullable = false)
    private PolicyVersion policyVersion;

    @Column(name = "rule_type", length = 50, nullable = false)
    private String ruleType; // ROLE_BASED, BUSINESS_UNIT, ALL_USERS, CUSTOM

    @ManyToMany
    @JoinTable(
            name = "policy_audience_roles",
            joinColumns = @JoinColumn(name = "audience_rule_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> allowedRoles = new HashSet<>(); // UC-Y4: Roles that can access

    @Column(name = "business_unit_ids", length = 500)
    private String businessUnitIds; // UC-Y4: Comma-separated BU IDs

    @Column(name = "user_ids", length = 1000)
    private String userIds; // UC-Y4: Comma-separated user IDs for custom rules

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = Instant.now();
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }
}

