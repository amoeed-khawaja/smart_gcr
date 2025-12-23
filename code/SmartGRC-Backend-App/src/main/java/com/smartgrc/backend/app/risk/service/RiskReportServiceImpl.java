package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.dashboard.dto.HeatmapCell;
import com.smartgrc.backend.app.risk.dto.RiskHeatmapResponse;
import com.smartgrc.backend.app.risk.dto.RiskReportRow;
import com.smartgrc.backend.app.risk.dto.RiskReportRowView;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
public class RiskReportServiceImpl implements RiskReportService {

    private final RiskRepository riskRepository;
    private final RiskExcelExporter riskExcelExporter;
    private final RiskPdfExporter riskPdfExporter;

    public RiskReportServiceImpl(RiskRepository riskRepository,
                                 RiskExcelExporter riskExcelExporter,
                                 RiskPdfExporter riskPdfExporter) {
        this.riskRepository = riskRepository;
        this.riskExcelExporter = riskExcelExporter;
        this.riskPdfExporter = riskPdfExporter;
    }


    public int parseLevel(String s) {
        if (s == null) return 0;

        // If enums stored as "LOW/MEDIUM/HIGH" -> map to 1..5 (customize)
        String v = s.trim().toUpperCase();

        // If your likelihood/impact enums are like LEVEL_1..LEVEL_5 or ONE..FIVE,
        // adjust this mapping accordingly.
        return switch (v) {
            case "VERY_LOW", "LOW", "LEVEL_1", "ONE", "1" -> 1;
            case "LEVEL_2", "TWO", "2" -> 2;
            case "MEDIUM", "LEVEL_3", "THREE", "3" -> 3;
            case "HIGH", "LEVEL_4", "FOUR", "4" -> 4;
            case "VERY_HIGH", "LEVEL_5", "FIVE", "5" -> 5;
            default -> 0;
        };
    }

    public List<RiskReportRow> fetchRiskRegister() {

        return riskRepository.fetchRiskRegister()
                .stream()
                .map(this::map)
                .toList();
    }

    @Override
    public RiskReportRow map(RiskReportRow r) {
        return null;
    }

    public RiskReportRow map(RiskReportRowView r) {

        return new RiskReportRow(
                r.getCode(),
                r.getTitle(),
                r.getCategory(),
                enumToString(r.getStatus()),
                enumToString(r.getLikelihood()),
                enumToString(r.getImpact()),
                toDouble(r.getInherentScore()),
                toDouble(r.getResidualScore()),
                calculateRating(r.getResidualScore()),
                r.getOwner()
        );
    }

    public String enumToString(Enum<?> e) {
        return e == null ? "" : e.name();
    }

    public Double toDouble(BigDecimal v) {
        return v == null ? null : v.doubleValue();
    }

    public String calculateRating(BigDecimal score) {
        if (score == null) return "";
        if (score.compareTo(BigDecimal.valueOf(16)) >= 0) return "HIGH";
        if (score.compareTo(BigDecimal.valueOf(9)) >= 0) return "MEDIUM";
        return "LOW";
    }

    @Override
    public List<HeatmapCell> getHeatmap() {
        // keep your working heatmap logic here (for now compile-safe)
        return Collections.emptyList();
    }

    @Override
    public List<RiskReportRowView> getRiskRegister() {
        return riskRepository.fetchRiskRegister(); // ✅ returns List<RiskReportRowView>
    }

    @Override
    public byte[] exportRiskRegisterExcel() {
        List<RiskReportRowView> rows = riskRepository.fetchRiskRegister(); // ✅
        return riskExcelExporter.export(rows); // ✅ exporter must accept RowView
    }

    @Override
    public byte[] exportRiskRegisterPdf() {
        List<RiskReportRowView> rows = riskRepository.fetchRiskRegister(); // ✅
        return riskPdfExporter.export(rows); // ✅ exporter must accept RowView
    }

    @Override
    public RiskHeatmapResponse getHeatmap(Long categoryId, Long ownerId, RiskStatus status) {

        var rows = riskRepository.fetchHeatmapRaw(status, categoryId, ownerId);

        var cells = rows.stream()
                .map(r -> new com.smartgrc.backend.app.risk.dto.RiskHeatmapCell(
                        ((Number) r[0]).intValue(),
                        ((Number) r[1]).intValue(),
                        ((Number) r[2]).longValue())).toList();

        return new RiskHeatmapResponse(1, 5, 1, 5, cells);
    }
}
