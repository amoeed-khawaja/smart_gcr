package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.*;
import com.smartgrc.backend.app.risk.entity.*;
import com.smartgrc.backend.app.risk.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UC-R6: Implementation of risk treatment approval workflow.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RiskTreatmentApprovalServiceImpl implements RiskTreatmentApprovalService {

    private final RiskTreatmentDecisionRepository decisionRepository;
    private final RiskTreatmentApprovalRepository approvalRepository;
    private final RiskProjectLinkRepository projectLinkRepository;
    private final RiskRepository riskRepository;
    private final UserRepository userRepository;

    @Override
    public TreatmentDecisionResponse createTreatmentDecision(Long riskId, TreatmentDecisionRequest request) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new EntityNotFoundException("Risk not found"));

        // UC-R6: Precondition - Residual assessment must exist
        if (risk.getResidualScore() == null) {
            throw new IllegalArgumentException("Residual assessment must exist before creating treatment decision. Please record residual assessment first.");
        }

        // UC-R6: Business Rule - Above appetite requires explicit approval
        boolean requiresApproval = risk.exceedsAppetite();

        User decidedBy = request.getDecidedById() != null
                ? userRepository.findById(request.getDecidedById())
                        .orElseThrow(() -> new EntityNotFoundException("Decision maker not found"))
                : null;

        // Create treatment decision
        RiskTreatmentDecision decision = RiskTreatmentDecision.builder()
                .risk(risk)
                .treatmentType(request.getTreatmentType())
                .plan(request.getPlan())
                .dueDate(request.getDueDate())
                .justification(request.getJustification())
                .decidedBy(decidedBy)
                .requiresApproval(requiresApproval)
                .approvalStatus(requiresApproval && request.getSubmitForApproval() != null && request.getSubmitForApproval()
                        ? RiskTreatmentDecision.TreatmentDecisionApprovalStatus.PENDING
                        : RiskTreatmentDecision.TreatmentDecisionApprovalStatus.APPROVED) // Auto-approve if not above appetite
                .build();

        decision = decisionRepository.save(decision);

        // UC-R6: If MITIGATE, create project links
        if (request.getTreatmentType() == TreatmentType.MITIGATE && request.getProjectLinks() != null) {
            for (ProjectLinkRequest projectRequest : request.getProjectLinks()) {
                ProjectLink projectLink = ProjectLink.builder()
                        .risk(risk)
                        .treatmentDecision(decision)
                        .projectName(projectRequest.getProjectName())
                        .description(projectRequest.getDescription())
                        .projectReference(projectRequest.getProjectReference())
                        .status(projectRequest.getStatus() != null ? projectRequest.getStatus() : "PLANNED")
                        .owner(projectRequest.getOwner())
                        .linkUrl(projectRequest.getLinkUrl())
                        .build();
                projectLinkRepository.save(projectLink);
            }
        }

        // UC-R6: If requires approval and submitForApproval is true, create approval request
        if (requiresApproval && request.getSubmitForApproval() != null && request.getSubmitForApproval()) {
            User approver = request.getApproverId() != null
                    ? userRepository.findById(request.getApproverId())
                            .orElseThrow(() -> new EntityNotFoundException("Approver not found"))
                    : findDefaultApprover();

            // Business Rule: Separation of duties
            if (decidedBy != null && approver.getId().equals(decidedBy.getId())) {
                throw new IllegalArgumentException(
                        "Separation of duties violation: Approver cannot be the same as decision maker");
            }

            RiskTreatmentApproval approval = RiskTreatmentApproval.builder()
                    .risk(risk)
                    .treatmentDecision(decision)
                    .approver(approver)
                    .requestedBy(decidedBy)
                    .status(RiskTreatmentApproval.TreatmentApprovalStatus.PENDING)
                    .requestedAt(Instant.now())
                    .dueDate(Instant.now().plusSeconds(7 * 24 * 60 * 60)) // 7 days
                    .build();
            approvalRepository.save(approval);
        } else if (requiresApproval) {
            // If above appetite but not submitted, set status to pending
            decision.setApprovalStatus(RiskTreatmentDecision.TreatmentDecisionApprovalStatus.PENDING);
            decisionRepository.save(decision);
        } else {
            // Not above appetite - auto-approve and update risk
            applyTreatmentDecision(risk, decision);
        }

        return toDecisionResponse(decision);
    }

    @Override
    public TreatmentApprovalResponse submitForApproval(Long riskId, Long decisionId, TreatmentApprovalRequest request, Long requestedById) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new EntityNotFoundException("Risk not found"));

        RiskTreatmentDecision decision = decisionId != null
                ? decisionRepository.findById(decisionId)
                        .orElseThrow(() -> new EntityNotFoundException("Treatment decision not found"))
                : decisionRepository.findByRiskIdAndApprovalStatus(riskId, RiskTreatmentDecision.TreatmentDecisionApprovalStatus.PENDING)
                        .orElseThrow(() -> new EntityNotFoundException("No pending treatment decision found for this risk"));

        if (!decision.getRisk().getId().equals(riskId)) {
            throw new IllegalArgumentException("Treatment decision does not belong to this risk");
        }

        // Check if there's already a pending approval
        Optional<RiskTreatmentApproval> existing = approvalRepository.findByRiskIdAndStatus(
                riskId, RiskTreatmentApproval.TreatmentApprovalStatus.PENDING);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Risk already has a pending approval request");
        }

        User requester = userRepository.findById(requestedById)
                .orElseThrow(() -> new EntityNotFoundException("Requester not found"));

        // Determine approver
        User approver = request.getApproverId() != null
                ? userRepository.findById(request.getApproverId())
                        .orElseThrow(() -> new EntityNotFoundException("Approver not found"))
                : findDefaultApprover();

        // Business Rule: Separation of duties
        if (approver.getId().equals(requestedById)) {
            throw new IllegalArgumentException(
                    "Separation of duties violation: Approver cannot be the same as requester");
        }

        // Update decision status
        decision.setApprovalStatus(RiskTreatmentDecision.TreatmentDecisionApprovalStatus.PENDING);
        decisionRepository.save(decision);

        // Create approval request
        RiskTreatmentApproval approval = RiskTreatmentApproval.builder()
                .risk(risk)
                .treatmentDecision(decision)
                .approver(approver)
                .requestedBy(requester)
                .status(RiskTreatmentApproval.TreatmentApprovalStatus.PENDING)
                .comments(request.getComments())
                .requestedAt(Instant.now())
                .dueDate(Instant.now().plusSeconds(7 * 24 * 60 * 60)) // 7 days
                .build();

        RiskTreatmentApproval saved = approvalRepository.save(approval);
        return toApprovalResponse(saved);
    }

    @Override
    public TreatmentApprovalResponse makeDecision(Long approvalId, TreatmentApprovalDecisionRequest request, Long approverId) {
        RiskTreatmentApproval approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new EntityNotFoundException("Approval request not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new EntityNotFoundException("Approver not found"));

        if (!approval.getApprover().getId().equals(approverId)) {
            throw new IllegalArgumentException("Only the assigned approver can make this decision");
        }

        if (approval.getStatus() != RiskTreatmentApproval.TreatmentApprovalStatus.PENDING) {
            throw new IllegalArgumentException("Approval request is not pending");
        }

        // Update approval
        approval.setDecision(request.getDecision());
        approval.setComments(request.getComments());
        approval.setChangeRequestDetails(request.getChangeRequestDetails());
        approval.setDecisionDate(Instant.now());

        RiskTreatmentDecision decision = approval.getTreatmentDecision();
        Risk risk = approval.getRisk();

        // Update status based on decision
        if (request.getDecision() == RiskTreatmentApproval.TreatmentApprovalDecision.APPROVE) {
            approval.setStatus(RiskTreatmentApproval.TreatmentApprovalStatus.APPROVED);
            decision.setApprovalStatus(RiskTreatmentDecision.TreatmentDecisionApprovalStatus.APPROVED);
            // Apply treatment decision to risk
            applyTreatmentDecision(risk, decision);
        } else if (request.getDecision() == RiskTreatmentApproval.TreatmentApprovalDecision.REJECT) {
            approval.setStatus(RiskTreatmentApproval.TreatmentApprovalStatus.REJECTED);
            decision.setApprovalStatus(RiskTreatmentDecision.TreatmentDecisionApprovalStatus.REJECTED);
            decision.setRejectionReason(request.getComments());
        } else if (request.getDecision() == RiskTreatmentApproval.TreatmentApprovalDecision.REQUEST_CHANGES) {
            approval.setStatus(RiskTreatmentApproval.TreatmentApprovalStatus.CHANGES_REQUESTED);
            decision.setApprovalStatus(RiskTreatmentDecision.TreatmentDecisionApprovalStatus.CHANGES_REQUESTED);
            decision.setChangeRequestDetails(request.getChangeRequestDetails());
        }

        approvalRepository.save(approval);
        decisionRepository.save(decision);

        return toApprovalResponse(approval);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreatmentApprovalResponse> getPendingApprovals(Long approverId) {
        List<RiskTreatmentApproval> approvals = approvalRepository.findByApproverIdAndStatus(
                approverId, RiskTreatmentApproval.TreatmentApprovalStatus.PENDING);
        return approvals.stream()
                .map(this::toApprovalResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreatmentApprovalResponse> getApprovalHistory(Long riskId) {
        List<RiskTreatmentApproval> approvals = approvalRepository.findByRiskIdOrderByRequestedAtDesc(riskId);
        return approvals.stream()
                .map(this::toApprovalResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TreatmentApprovalResponse getCurrentApprovalRequest(Long riskId) {
        Optional<RiskTreatmentApproval> approval = approvalRepository.findByRiskIdAndStatus(
                riskId, RiskTreatmentApproval.TreatmentApprovalStatus.PENDING);
        return approval.map(this::toApprovalResponse).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreatmentDecisionResponse> getTreatmentDecisionHistory(Long riskId) {
        List<RiskTreatmentDecision> decisions = decisionRepository.findByRiskIdOrderByCreatedAtDesc(riskId);
        return decisions.stream()
                .map(this::toDecisionResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TreatmentDecisionResponse getCurrentTreatmentDecision(Long riskId) {
        Optional<RiskTreatmentDecision> decision = decisionRepository.findByRiskIdAndApprovalStatus(
                riskId, RiskTreatmentDecision.TreatmentDecisionApprovalStatus.PENDING);
        if (decision.isEmpty()) {
            // Get the most recent approved decision
            List<RiskTreatmentDecision> decisions = decisionRepository.findByRiskIdOrderByCreatedAtDesc(riskId);
            if (!decisions.isEmpty()) {
                return toDecisionResponse(decisions.get(0));
            }
        }
        return decision.map(this::toDecisionResponse).orElse(null);
    }

    /**
     * UC-R6: Apply treatment decision to risk (update risk status, treatment type, etc.)
     */
    private void applyTreatmentDecision(Risk risk, RiskTreatmentDecision decision) {
        risk.setTreatmentType(decision.getTreatmentType());
        if (decision.getPlan() != null) {
            risk.setTreatmentPlan(decision.getPlan());
        }
        if (decision.getDueDate() != null) {
            risk.setTreatmentDueDate(decision.getDueDate());
        }

        // Update status based on treatment type
        if (decision.getTreatmentType() == TreatmentType.MITIGATE) {
            risk.setStatus(RiskStatus.IN_TREATMENT);
            risk.setTreatmentStatus(TreatmentStatus.IN_PROGRESS);
        } else if (decision.getTreatmentType() == TreatmentType.ACCEPT) {
            risk.setStatus(RiskStatus.APPROVED);
        } else if (decision.getTreatmentType() == TreatmentType.AVOID) {
            risk.setStatus(RiskStatus.CLOSED);
        } else if (decision.getTreatmentType() == TreatmentType.TRANSFER) {
            risk.setStatus(RiskStatus.IN_TREATMENT);
        }

        riskRepository.save(risk);
    }

    private User findDefaultApprover() {
        // Find a user with GRC_ADMIN or COMPLIANCE_OFFICER role
        // For now, return admin as default
        return userRepository.findByUsername("admin")
                .orElse(userRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> new EntityNotFoundException("No approver found")));
    }

    private TreatmentDecisionResponse toDecisionResponse(RiskTreatmentDecision decision) {
        List<ProjectLink> projectLinks = projectLinkRepository.findByTreatmentDecisionId(decision.getId());
        List<ProjectLinkResponse> projectLinkResponses = projectLinks.stream()
                .map(this::toProjectLinkResponse)
                .collect(Collectors.toList());

        return TreatmentDecisionResponse.builder()
                .id(decision.getId())
                .riskId(decision.getRisk().getId())
                .treatmentType(decision.getTreatmentType())
                .plan(decision.getPlan())
                .dueDate(decision.getDueDate())
                .justification(decision.getJustification())
                .decidedById(decision.getDecidedBy() != null ? decision.getDecidedBy().getId() : null)
                .decidedByName(decision.getDecidedBy() != null ? decision.getDecidedBy().getUsername() : null)
                .approvalStatus(decision.getApprovalStatus())
                .rejectionReason(decision.getRejectionReason())
                .changeRequestDetails(decision.getChangeRequestDetails())
                .requiresApproval(decision.getRequiresApproval())
                .projectLinks(projectLinkResponses)
                .createdAt(decision.getCreatedAt())
                .updatedAt(decision.getUpdatedAt())
                .build();
    }

    private ProjectLinkResponse toProjectLinkResponse(ProjectLink link) {
        return ProjectLinkResponse.builder()
                .id(link.getId())
                .riskId(link.getRisk().getId())
                .treatmentDecisionId(link.getTreatmentDecision() != null ? link.getTreatmentDecision().getId() : null)
                .projectName(link.getProjectName())
                .description(link.getDescription())
                .projectReference(link.getProjectReference())
                .status(link.getStatus())
                .owner(link.getOwner())
                .linkUrl(link.getLinkUrl())
                .createdAt(link.getCreatedAt())
                .updatedAt(link.getUpdatedAt())
                .build();
    }

    private TreatmentApprovalResponse toApprovalResponse(RiskTreatmentApproval approval) {
        return TreatmentApprovalResponse.builder()
                .id(approval.getId())
                .riskId(approval.getRisk().getId())
                .treatmentDecisionId(approval.getTreatmentDecision() != null ? approval.getTreatmentDecision().getId() : null)
                .approverId(approval.getApprover() != null ? approval.getApprover().getId() : null)
                .approverName(approval.getApprover() != null ? approval.getApprover().getUsername() : null)
                .requestedById(approval.getRequestedBy() != null ? approval.getRequestedBy().getId() : null)
                .requestedByName(approval.getRequestedBy() != null ? approval.getRequestedBy().getUsername() : null)
                .decision(approval.getDecision())
                .comments(approval.getComments())
                .status(approval.getStatus())
                .changeRequestDetails(approval.getChangeRequestDetails())
                .requestedAt(approval.getRequestedAt())
                .decisionDate(approval.getDecisionDate())
                .dueDate(approval.getDueDate())
                .build();
    }
}

