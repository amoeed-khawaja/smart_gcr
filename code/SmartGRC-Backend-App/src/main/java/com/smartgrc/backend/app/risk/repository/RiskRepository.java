package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.dashboard.dto.HeatmapCell;
import com.smartgrc.backend.app.risk.dto.RiskReportRow;
import com.smartgrc.backend.app.risk.dto.RiskReportRowView;
import com.smartgrc.backend.app.risk.entity.Risk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RiskRepository extends JpaRepository<Risk, Long>,
        JpaSpecificationExecutor<Risk> {
    
    Optional<Risk> findByCode(String code);

   /* @Query("""
    SELECT new com.smartgrc.backend.app.risk.dto.RiskReportRow(
      r.code,
      r.title,
      c.title,
      r.status,
      r.likelihood,
      r.impact,
      r.inherentScore,
      r.residualScore,
      CASE
        WHEN r.residualScore IS NULL THEN ''
        WHEN r.residualScore >= 16 THEN 'HIGH'
        WHEN r.residualScore >= 9  THEN 'MEDIUM'
        ELSE 'LOW'
      END,
      o.username
    )
    FROM Risk r
    LEFT JOIN r.category c
    LEFT JOIN r.owner o
    """)
    List<RiskReportRow> fetchRiskRegister();*/


    @Query("""
    SELECT new com.smartgrc.backend.app.dashboard.dto.HeatmapCell(
        r.likelihood, r.impact, COUNT(r)
    )
    FROM Risk r GROUP BY r.likelihood, r.impact
    """)
    List<HeatmapCell> buildHeatmap();


    @Query("""
        SELECT
          r.code AS code,
          r.title AS title,
          c.title AS category,
          r.status AS status,
          r.likelihood AS likelihood,
          r.impact AS impact,
          r.inherentScore AS inherentScore,
          r.residualScore AS residualScore,
          o.username AS owner
        FROM Risk r
        LEFT JOIN r.category c
        LEFT JOIN r.owner o
    """)
    List<RiskReportRowView> fetchRiskRegister();

    @Query("""
   SELECT
     r.likelihood AS likelihood,
     r.impact AS impact,
     COUNT(r.id) AS count
   FROM Risk r
   WHERE (:status IS NULL OR r.status = :status)
     AND (:categoryId IS NULL OR r.category.id = :categoryId)
     AND (:ownerId IS NULL OR r.owner.id = :ownerId)
   GROUP BY r.likelihood, r.impact
""")
    List<Object[]> fetchHeatmapRaw(
            @Param("status") com.smartgrc.backend.app.risk.entity.RiskStatus status,
            @Param("categoryId") Long categoryId,
            @Param("ownerId") Long ownerId
    );

}
