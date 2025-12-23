package com.smartgrc.backend.app.risk.dto;

public record RiskHeatmapCell(
        int likelihood,   // 1..5
        int impact,       // 1..5
        long count
) {}
