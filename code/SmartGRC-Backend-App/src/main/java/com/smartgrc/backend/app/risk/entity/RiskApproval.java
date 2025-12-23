package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "risk_approvals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Risk risk;

    @ManyToOne(fetch = FetchType.LAZY)
    private User approver;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ApprovalDecision decision; // APPROVE / REJECT / ESCALATE

    @Column(columnDefinition = "TEXT")
    private String remarks;

    private LocalDateTime decisionDate;
}
