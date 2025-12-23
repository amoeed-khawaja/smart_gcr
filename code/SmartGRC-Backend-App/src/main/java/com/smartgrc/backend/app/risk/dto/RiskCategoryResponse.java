package com.smartgrc.backend.app.risk.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RiskCategoryResponse {
    private Long id;
    private String title;
    private String summary;
}
