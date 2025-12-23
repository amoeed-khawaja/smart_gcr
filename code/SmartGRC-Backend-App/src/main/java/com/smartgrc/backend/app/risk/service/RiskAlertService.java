package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.entity.RiskAlert;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import com.smartgrc.backend.app.risk.repository.RiskAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RiskAlertService {

    private final RiskAlertRepository alertRepo;

    public void checkAndRaiseAlerts(Risk risk) {

        if (risk.getResidualScore() != null && risk.getResidualScore() >= 15) {
            createAlert(risk, "SCORE",
                    "Residual risk score crossed critical threshold");
        }

        if (risk.getTreatmentDueDate() != null &&
                risk.getTreatmentDueDate().isBefore(LocalDate.now()) &&
                risk.getTreatmentStatus() != TreatmentStatus.COMPLETED) {

            createAlert(risk, "SLA",
                    "Risk treatment overdue");
        }

        if (risk.getStatus() == RiskStatus.ESCALATED) {
            createAlert(risk, "STATUS",
                    "Risk has been escalated");
        }
    }

    private void createAlert(Risk risk, String type, String msg) {
        alertRepo.save(RiskAlert.builder()
                .risk(risk)
                .alertType(type)
                .message(msg)
                .createdAt(Instant.now())
                .acknowledged(false)
                .build());
    }
}
