package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskCategoryDto {
    private Long id;
    private String name;
    private String description;
}
