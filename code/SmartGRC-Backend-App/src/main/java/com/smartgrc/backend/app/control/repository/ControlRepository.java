package com.smartgrc.backend.app.control.repository;

import com.smartgrc.backend.app.control.dto.EffectivenessGroupCount;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.dashboard.dto.CountDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ControlRepository extends JpaRepository<Control, Long> {

    boolean existsByCodeIgnoreCase(String code);

    Optional<Control> findByCodeIgnoreCase(String code);

    @Query("""
        SELECT new com.smartgrc.backend.app.control.dto.EffectivenessGroupCount(
            CASE
                WHEN c.effectivenessScore >= 80 THEN 'Strong'
                WHEN c.effectivenessScore >= 50 THEN 'Moderate'
                ELSE 'Weak'
            END,
            COUNT(c)
        )
        FROM Control c
        GROUP BY
            CASE
                WHEN c.effectivenessScore >= 80 THEN 'Strong'
                WHEN c.effectivenessScore >= 50 THEN 'Moderate'
                ELSE 'Weak'
            END
        """)
    List<EffectivenessGroupCount> groupByEffectivenessScore();

}
