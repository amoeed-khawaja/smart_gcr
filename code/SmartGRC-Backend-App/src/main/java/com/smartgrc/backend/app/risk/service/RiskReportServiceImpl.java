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

    // UC-R7: Enhanced heatmap with filtering
    @Override
    public com.smartgrc.backend.app.risk.dto.HeatmapViewConfigResponse getFilteredHeatmap(
            com.smartgrc.backend.app.risk.dto.HeatmapViewConfigRequest config) {
        
        // Build query based on filters
        List<com.smartgrc.backend.app.risk.entity.Risk> risks = riskRepository.findAll();
        
        // Apply filters
        java.util.stream.Stream<com.smartgrc.backend.app.risk.entity.Risk> riskStream = risks.stream();
        
        if (config.getCategoryId() != null) {
            riskStream = riskStream.filter(r -> r.getCategory() != null && 
                    r.getCategory().getId().equals(config.getCategoryId()));
        }
        
        if (config.getOwnerId() != null) {
            riskStream = riskStream.filter(r -> r.getOwner() != null && 
                    r.getOwner().getId().equals(config.getOwnerId()));
        }
        
        if (config.getStatus() != null) {
            riskStream = riskStream.filter(r -> r.getStatus() == config.getStatus());
        }
        
        if (config.getFromDate() != null) {
            riskStream = riskStream.filter(r -> r.getCreatedAt() != null && 
                    r.getCreatedAt().isAfter(config.getFromDate().atStartOfDay()));
        }
        
        if (config.getToDate() != null) {
            riskStream = riskStream.filter(r -> r.getCreatedAt() != null && 
                    r.getCreatedAt().isBefore(config.getToDate().plusDays(1).atStartOfDay()));
        }
        
        if (Boolean.FALSE.equals(config.getIncludeArchived())) {
            riskStream = riskStream.filter(r -> !Boolean.TRUE.equals(r.getIsArchived()));
        }
        
        // Filter by program if specified (via RiskLink)
        if (config.getProgramId() != null) {
            final Long programId = config.getProgramId();
            riskStream = riskStream.filter(r -> {
                // Check if risk has a link to the specified program
                return r.getLinks() != null && r.getLinks().stream()
                        .anyMatch(link -> link.getLinkType() == com.smartgrc.backend.app.risk.entity.LinkType.PROGRAM &&
                                (link.getEntityReference() != null && link.getEntityReference().equals(programId.toString())));
            });
        }
        
        List<com.smartgrc.backend.app.risk.entity.Risk> filteredRisks = riskStream.toList();
        
        // Build heatmap cells
        java.util.Map<java.util.Map.Entry<Integer, Integer>, Long> cellMap = new java.util.HashMap<>();
        List<com.smartgrc.backend.app.risk.dto.RiskSummaryForHeatmap> summaries = new java.util.ArrayList<>();
        
        for (com.smartgrc.backend.app.risk.entity.Risk risk : filteredRisks) {
            Integer likelihood, impact, score;
            String rating;
            
            // Use INHERENT or RESIDUAL based on config
            if ("RESIDUAL".equalsIgnoreCase(config.getAssessmentType()) && risk.getResidualScore() != null) {
                likelihood = risk.getLikelihood(); // Could be separate residual likelihood if stored
                impact = risk.getImpact(); // Could be separate residual impact if stored
                score = risk.getResidualScore();
                rating = risk.getResidualRating();
            } else {
                likelihood = risk.getLikelihood();
                impact = risk.getImpact();
                score = risk.getInherentScore();
                rating = risk.getInherentRating();
            }
            
            if (likelihood != null && impact != null && score != null) {
                java.util.Map.Entry<Integer, Integer> key = java.util.Map.entry(likelihood, impact);
                cellMap.put(key, cellMap.getOrDefault(key, 0L) + 1);
                
                // Add to summaries for drill-down
                summaries.add(com.smartgrc.backend.app.risk.dto.RiskSummaryForHeatmap.builder()
                        .id(risk.getId())
                        .code(risk.getCode())
                        .title(risk.getTitle())
                        .likelihood(likelihood)
                        .impact(impact)
                        .score(score)
                        .rating(rating)
                        .status(risk.getStatus() != null ? risk.getStatus().name() : null)
                        .ownerName(risk.getOwner() != null ? risk.getOwner().getUsername() : null)
                        .categoryTitle(risk.getCategory() != null ? risk.getCategory().getTitle() : null)
                        .build());
            }
        }
        
        // Convert to heatmap cells
        List<com.smartgrc.backend.app.risk.dto.RiskHeatmapCell> cells = cellMap.entrySet().stream()
                .map(entry -> new com.smartgrc.backend.app.risk.dto.RiskHeatmapCell(
                        entry.getKey().getKey(), // likelihood
                        entry.getKey().getValue(), // impact
                        entry.getValue() // count
                ))
                .toList();
        
        RiskHeatmapResponse heatmap = new RiskHeatmapResponse(1, 5, 1, 5, cells);
        
        return com.smartgrc.backend.app.risk.dto.HeatmapViewConfigResponse.builder()
                .heatmap(heatmap)
                .filters(config)
                .totalRisks((long) filteredRisks.size())
                .riskSummaries(summaries)
                .build();
    }
}
