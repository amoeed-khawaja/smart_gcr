package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.ApprovalDecisionRequest;
import com.smartgrc.backend.app.control.dto.ApprovalRequest;
import com.smartgrc.backend.app.control.dto.ApprovalResponse;
import com.smartgrc.backend.app.control.entity.*;
import com.smartgrc.backend.app.control.repository.ControlApprovalRepository;
import com.smartgrc.backend.app.control.repository.ControlImplementationRepository;
import com.smartgrc.backend.app.control.repository.ControlRepository;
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
 * UC-C4: Implementation of approval workflow for controls and implementations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ControlApprovalServiceImpl implements ControlApprovalService {

    private final ControlApprovalRepository approvalRepository;
    private final ControlRepository controlRepository;
    private final ControlImplementationRepository implementationRepository;
    private final UserRepository userRepository;

    @Override
    public ApprovalResponse submitForApproval(Long controlId, Long implementationId, ApprovalRequest request, Long requestedById) {
        User requester = userRepository.findById(requestedById)
                .orElseThrow(() -> new EntityNotFoundException("Requester not found"));

        // Business Rule: Approval required for "Mandatory" controls
        if (controlId != null) {
            Control control = controlRepository.findById(controlId)
                    .orElseThrow(() -> new EntityNotFoundException("Control not found"));

            // Check if there's already a pending approval
            Optional<ControlApproval> existing = approvalRepository.findByControlIdAndStatus(
                    controlId, ApprovalStatus.PENDING);
            if (existing.isPresent()) {
                throw new IllegalArgumentException("Control already has a pending approval request");
            }

            // Set workflow status
            control.setWorkflowStatus(ControlEnums.ControlWorkflowStatus.PENDING_APPROVAL);
            controlRepository.save(control);

            // Determine approver (use provided or default to GRC_ADMIN)
            User approver = request.getApproverId() != null
                    ? userRepository.findById(request.getApproverId())
                            .orElseThrow(() -> new EntityNotFoundException("Approver not found"))
                    : findDefaultApprover();

            // Business Rule: Separation of duties - approver cannot be requester
            if (approver.getId().equals(requestedById)) {
                throw new IllegalArgumentException(
                        "Separation of duties violation: Approver cannot be the same as requester");
            }

            ControlApproval approval = ControlApproval.builder()
                    .control(control)
                    .approver(approver)
                    .requestedBy(requester)
                    .status(ApprovalStatus.PENDING)
                    .comments(request.getComments())
                    .approvalType("CONTROL")
                    .requestedAt(Instant.now())
                    .dueDate(Instant.now().plusSeconds(7 * 24 * 60 * 60)) // 7 days default
                    .build();

            ControlApproval saved = approvalRepository.save(approval);
            return toResponse(saved);
        } else if (implementationId != null) {
            ControlImplementation impl = implementationRepository.findById(implementationId)
                    .orElseThrow(() -> new EntityNotFoundException("Implementation not found"));

            Optional<ControlApproval> existing = approvalRepository.findByImplementationIdAndStatus(
                    implementationId, ApprovalStatus.PENDING);
            if (existing.isPresent()) {
                throw new IllegalArgumentException("Implementation already has a pending approval request");
            }

            impl.setWorkflowStatus(ControlEnums.ControlWorkflowStatus.PENDING_APPROVAL);
            implementationRepository.save(impl);

            User approver = request.getApproverId() != null
                    ? userRepository.findById(request.getApproverId())
                            .orElseThrow(() -> new EntityNotFoundException("Approver not found"))
                    : findDefaultApprover();

            if (approver.getId().equals(requestedById)) {
                throw new IllegalArgumentException(
                        "Separation of duties violation: Approver cannot be the same as requester");
            }

            ControlApproval approval = ControlApproval.builder()
                    .implementation(impl)
                    .approver(approver)
                    .requestedBy(requester)
                    .status(ApprovalStatus.PENDING)
                    .comments(request.getComments())
                    .approvalType("IMPLEMENTATION")
                    .requestedAt(Instant.now())
                    .dueDate(Instant.now().plusSeconds(7 * 24 * 60 * 60))
                    .build();

            ControlApproval saved = approvalRepository.save(approval);
            return toResponse(saved);
        } else {
            throw new IllegalArgumentException("Either controlId or implementationId must be provided");
        }
    }

    @Override
    public ApprovalResponse makeDecision(Long approvalId, ApprovalDecisionRequest request, Long approverId) {
        ControlApproval approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new EntityNotFoundException("Approval request not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new EntityNotFoundException("Approver not found"));

        // Verify approver matches
        if (!approval.getApprover().getId().equals(approverId)) {
            throw new IllegalArgumentException("Only the assigned approver can make this decision");
        }

        // Verify status is PENDING
        if (approval.getStatus() != ApprovalStatus.PENDING) {
            throw new IllegalArgumentException("Approval request is not pending");
        }

        // Validate REQUEST_CHANGES requires details
        if (request.getDecision() == ApprovalDecision.REQUEST_CHANGES &&
                (request.getChangeRequestDetails() == null || request.getChangeRequestDetails().isBlank())) {
            throw new IllegalArgumentException("Change request details are required when requesting changes");
        }

        approval.setDecision(request.getDecision());
        approval.setComments(request.getComments());
        approval.setChangeRequestDetails(request.getChangeRequestDetails());
        approval.setDecisionDate(Instant.now());

        // Update status and workflow
        if (request.getDecision() == ApprovalDecision.APPROVE) {
            approval.setStatus(ApprovalStatus.APPROVED);
            updateItemStatus(approval, ControlEnums.ControlWorkflowStatus.APPROVED);
        } else if (request.getDecision() == ApprovalDecision.REJECT) {
            approval.setStatus(ApprovalStatus.REJECTED);
            updateItemStatus(approval, ControlEnums.ControlWorkflowStatus.REJECTED);
        } else if (request.getDecision() == ApprovalDecision.REQUEST_CHANGES) {
            approval.setStatus(ApprovalStatus.CHANGES_REQUESTED);
            updateItemStatus(approval, ControlEnums.ControlWorkflowStatus.CHANGES_REQUESTED);
        }

        ControlApproval saved = approvalRepository.save(approval);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalResponse> getPendingApprovals(Long approverId) {
        List<ControlApproval> approvals = approvalRepository.findByApproverId(approverId).stream()
                .filter(a -> a.getStatus() == ApprovalStatus.PENDING)
                .collect(Collectors.toList());
        return approvals.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalResponse> getApprovalHistory(Long controlId, Long implementationId) {
        List<ControlApproval> approvals;
        if (controlId != null) {
            approvals = approvalRepository.findByControlId(controlId);
        } else if (implementationId != null) {
            approvals = approvalRepository.findByImplementationId(implementationId);
        } else {
            throw new IllegalArgumentException("Either controlId or implementationId must be provided");
        }
        return approvals.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ApprovalResponse getCurrentApprovalRequest(Long controlId, Long implementationId) {
        Optional<ControlApproval> approval;
        if (controlId != null) {
            approval = approvalRepository.findByControlIdAndStatus(controlId, ApprovalStatus.PENDING);
        } else if (implementationId != null) {
            approval = approvalRepository.findByImplementationIdAndStatus(implementationId, ApprovalStatus.PENDING);
        } else {
            throw new IllegalArgumentException("Either controlId or implementationId must be provided");
        }
        return approval.map(this::toResponse).orElse(null);
    }

    private void updateItemStatus(ControlApproval approval, ControlEnums.ControlWorkflowStatus workflowStatus) {
        if (approval.getControl() != null) {
            Control control = approval.getControl();
            control.setWorkflowStatus(workflowStatus);
            // If approved and enforcement is MANDATORY, activate the control
            if (workflowStatus == ControlEnums.ControlWorkflowStatus.APPROVED &&
                    control.getEnforcement() == ControlEnums.EnforcementCategory.MANDATORY) {
                control.setStatus(ControlEnums.ControlStatus.ACTIVE);
            }
            controlRepository.save(control);
        } else if (approval.getImplementation() != null) {
            ControlImplementation impl = approval.getImplementation();
            impl.setWorkflowStatus(workflowStatus);
            // If approved, set status to IN_PLACE if not already set
            if (workflowStatus == ControlEnums.ControlWorkflowStatus.APPROVED &&
                    impl.getStatus() == ControlEnums.ImplementationStatus.PLANNED) {
                impl.setStatus(ControlEnums.ImplementationStatus.IN_PLACE);
            }
            implementationRepository.save(impl);
        }
    }

    private User findDefaultApprover() {
        // Find a user with GRC_ADMIN or COMPLIANCE_OFFICER role
        // For now, return admin as default
        return userRepository.findByUsername("admin")
                .orElse(userRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> new EntityNotFoundException("No approver found")));
    }

    private ApprovalResponse toResponse(ControlApproval approval) {
        return ApprovalResponse.builder()
                .id(approval.getId())
                .controlId(approval.getControl() != null ? approval.getControl().getId() : null)
                .implementationId(approval.getImplementation() != null ? approval.getImplementation().getId() : null)
                .approverId(approval.getApprover() != null ? approval.getApprover().getId() : null)
                .approverName(approval.getApprover() != null ? approval.getApprover().getUsername() : null)
                .requestedById(approval.getRequestedBy() != null ? approval.getRequestedBy().getId() : null)
                .requestedByName(approval.getRequestedBy() != null ? approval.getRequestedBy().getUsername() : null)
                .decision(approval.getDecision())
                .status(approval.getStatus())
                .comments(approval.getComments())
                .changeRequestDetails(approval.getChangeRequestDetails())
                .approvalType(approval.getApprovalType())
                .requestedAt(approval.getRequestedAt())
                .decisionDate(approval.getDecisionDate())
                .dueDate(approval.getDueDate())
                .build();
    }
}

