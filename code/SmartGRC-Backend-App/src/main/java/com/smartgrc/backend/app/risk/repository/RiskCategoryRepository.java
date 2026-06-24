package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskCategoryRepository extends JpaRepository<RiskCategory, Long> {
    Optional<RiskCategory> findByTitle(String title);
}
