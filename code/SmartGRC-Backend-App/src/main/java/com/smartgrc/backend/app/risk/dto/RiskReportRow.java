package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RiskReportRow {

    private String code;
    private String title;
    private String category;

    private String status;
    private String likelihood;
    private String impact;

    private Double inherentScore;
    private Double residualScore;
    private String residualRating;

    private String owner;
}
