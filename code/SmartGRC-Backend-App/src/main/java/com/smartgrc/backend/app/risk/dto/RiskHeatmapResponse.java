package com.smartgrc.backend.app.risk.dto;

import java.util.List;

public record RiskHeatmapResponse(
        int likelihoodMin,
        int likelihoodMax,
        int impactMin,
        int impactMax,
        List<RiskHeatmapCell> cells
) {}
