package com.smartgrc.backend.app.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KPIValueResponse {
    private String kpiName;
    private Double currentValue;
    private Double targetValue;
    private String unit;
    private Instant lastUpdated;
    private String status; // ON_TARGET, BELOW_TARGET, ABOVE_TARGET
}

