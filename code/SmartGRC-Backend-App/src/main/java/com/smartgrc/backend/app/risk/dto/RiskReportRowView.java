package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskImpact;
import com.smartgrc.backend.app.risk.entity.RiskLikelihood;
import com.smartgrc.backend.app.risk.entity.RiskStatus;

import java.math.BigDecimal;

public interface RiskReportRowView {

    String getCode();
    String getTitle();
    String getCategory();

    RiskStatus getStatus();
    RiskLikelihood getLikelihood();
    RiskImpact getImpact();

    BigDecimal getInherentScore();
    BigDecimal getResidualScore();

    String getOwner();
}
