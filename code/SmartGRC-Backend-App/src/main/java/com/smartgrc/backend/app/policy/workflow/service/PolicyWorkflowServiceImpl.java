package com.smartgrc.backend.app.policy.workflow.service;

import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.policy.workflow.*;
import com.smartgrc.backend.app.policy.workflow.dto.WorkflowHistoryDTO;
import com.smartgrc.backend.app.policy.workflow.dto.WorkflowRequestDTO;
import com.smartgrc.backend.app.policy.workflow.entity.PolicyWorkflowHistory;
import com.smartgrc.backend.app.policy.workflow.repository.PolicyWorkflowHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class PolicyWorkflowServiceImpl implements PolicyWorkflowService {

    private final PolicyRepository policyRepository;
    private final PolicyWorkflowHistoryRepository historyRepo;

    public PolicyWorkflowServiceImpl(PolicyRepository policyRepository,
                                     PolicyWorkflowHistoryRepository historyRepo) {
        this.policyRepository = policyRepository;
        this.historyRepo = historyRepo;
    }

    @Override
    public void performWorkflowAction(Long policyId, WorkflowRequestDTO request, String username) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        PolicyWorkflowState before = policy.getWorkflowState();
        PolicyWorkflowState after = determineNextState(before, request.getAction());

        // Update policy state
        policy.setWorkflowState(after);
        policyRepository.save(policy);

        // Save history
        PolicyWorkflowHistory history = new PolicyWorkflowHistory();
        history.setPolicy(policy);
        history.setAction(request.getAction());
        history.setFromState(before);
        history.setToState(after);
        history.setComment(request.getComment());
        history.setPerformedBy(username);
        history.setPerformedAt(Instant.now());

        historyRepo.save(history);
    }

    private PolicyWorkflowState determineNextState(
            PolicyWorkflowState current,
            PolicyWorkflowAction action) {

        return switch (action) {

            case SUBMIT_FOR_REVIEW -> {
                if (current != PolicyWorkflowState.DRAFT)
                    throw new IllegalStateException("Only DRAFT policies can be submitted.");
                yield PolicyWorkflowState.UNDER_REVIEW;
            }

            case APPROVE -> {
                if (current != PolicyWorkflowState.UNDER_REVIEW)
                    throw new IllegalStateException("Only UNDER_REVIEW policies can be approved.");
                yield PolicyWorkflowState.APPROVED;
            }

            case REJECT -> {
                if (current != PolicyWorkflowState.UNDER_REVIEW)
                    throw new IllegalStateException("Only UNDER_REVIEW policies can be rejected.");
                yield PolicyWorkflowState.REJECTED;
            }

            case PUBLISH -> {
                if (current != PolicyWorkflowState.APPROVED)
                    throw new IllegalStateException("Only APPROVED policies can be published.");
                yield PolicyWorkflowState.PUBLISHED;
            }

            case RETIRE -> {
                if (current != PolicyWorkflowState.PUBLISHED)
                    throw new IllegalStateException("Only PUBLISHED policies can be retired.");
                yield PolicyWorkflowState.RETIRED;
            }
        };
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowHistoryDTO> getWorkflowHistory(Long policyId) {

        List<PolicyWorkflowHistory> historyList =
                historyRepo.findByPolicy_IdOrderByPerformedAtDesc(policyId);

        return historyList.stream().map(h -> {
            WorkflowHistoryDTO dto = new WorkflowHistoryDTO();
            dto.setId(h.getId());
            dto.setPolicyId(h.getPolicy().getId());
            dto.setAction(h.getAction());
            dto.setFromState(h.getFromState());
            dto.setToState(h.getToState());
            dto.setComment(h.getComment());
            dto.setPerformedBy(h.getPerformedBy());
            dto.setPerformedAt(h.getPerformedAt());
            return dto;
        }).toList();
    }
}
