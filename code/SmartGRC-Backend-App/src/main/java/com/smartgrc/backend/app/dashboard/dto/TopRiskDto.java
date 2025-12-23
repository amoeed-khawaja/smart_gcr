package com.smartgrc.backend.app.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TopRiskDto {
    private Long id;
    private String code;
    private String title;
    private Integer inherentScore;
    private Integer residualScore;
    private String category;
    private String status;
}
