package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.dashboard.dto.HeatmapCell;
import com.smartgrc.backend.app.risk.dto.RiskHeatmapResponse;
import com.smartgrc.backend.app.risk.dto.RiskReportRow;
import com.smartgrc.backend.app.risk.dto.RiskReportRowView;
import com.smartgrc.backend.app.risk.entity.RiskStatus;

import java.math.BigDecimal;
import java.util.List;

public interface RiskReportService {

    int parseLevel(String s) ;

    public List<RiskReportRow> fetchRiskRegister() ;

    RiskReportRow map(RiskReportRow r) ;
    String enumToString(Enum<?> e) ;

    Double toDouble(BigDecimal v) ;

    String calculateRating(BigDecimal score) ;

    List<HeatmapCell> getHeatmap();

    public List<RiskReportRowView> getRiskRegister();

    public byte[] exportRiskRegisterExcel();

    public byte[] exportRiskRegisterPdf();

    RiskHeatmapResponse getHeatmap(Long categoryId, Long ownerId, RiskStatus status);
    
    // UC-R7: Enhanced heatmap with filtering
    com.smartgrc.backend.app.risk.dto.HeatmapViewConfigResponse getFilteredHeatmap(
            com.smartgrc.backend.app.risk.dto.HeatmapViewConfigRequest config);

}

