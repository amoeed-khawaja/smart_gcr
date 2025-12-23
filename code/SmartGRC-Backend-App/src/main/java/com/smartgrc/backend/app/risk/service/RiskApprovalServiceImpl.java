package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskApprovalRequest;
import com.smartgrc.backend.app.risk.dto.RiskApprovalResponse;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.entity.RiskApproval;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.repository.RiskApprovalRepository;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class RiskApprovalServiceImpl implements RiskApprovalService {

    private final RiskRepository riskRepository;
    private final UserRepository userRepository;
    private final RiskApprovalRepository approvalRepository;

    public RiskApprovalServiceImpl(
            RiskRepository riskRepository,
            UserRepository userRepository,
            RiskApprovalRepository approvalRepository) {
        this.riskRepository = riskRepository;
        this.userRepository = userRepository;
        this.approvalRepository = approvalRepository;
    }

    @Override
    public RiskApprovalResponse approveRisk(
            Long riskId,
            Long approverId,
            RiskApprovalRequest request) {

        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new IllegalArgumentException("Approver not found"));

        // ---- Decision Handling ----
        switch (request.getDecision()) {
            case APPROVE -> risk.setStatus(RiskStatus.APPROVED);
            case REJECT -> risk.setStatus(RiskStatus.IN_TREATMENT);
            case ESCALATE -> risk.setStatus(RiskStatus.ESCALATED);
        }

        RiskApproval approval = RiskApproval.builder()
                .risk(risk)
                .approver(approver)
                .decision(request.getDecision())
                .remarks(request.getRemarks())
                .decisionDate(LocalDateTime.now())
                .build();

        approvalRepository.save(approval);
        riskRepository.save(risk);

        return RiskApprovalResponse.builder()
                .approvalId(approval.getId())
                .approver(approver.getUsername())
                .decision(approval.getDecision())
                .remarks(approval.getRemarks())
                .decisionDate(approval.getDecisionDate())
                .build();
    }
}
