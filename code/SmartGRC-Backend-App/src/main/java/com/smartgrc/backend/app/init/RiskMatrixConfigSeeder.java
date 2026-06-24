package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.risk.entity.RiskMatrixConfig;
import com.smartgrc.backend.app.risk.repository.RiskMatrixConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-R3: Seeder for default risk matrix configuration.
 */
@Component
@RequiredArgsConstructor
@Order(5) // After risks
public class RiskMatrixConfigSeeder implements CommandLineRunner {

    private final RiskMatrixConfigRepository matrixConfigRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (matrixConfigRepository.count() > 0) {
            System.out.println(">>> RiskMatrixConfigSeeder: matrix configs already exist, skipping.");
            return;
        }

        System.out.println(">>> RiskMatrixConfigSeeder: seeding default risk matrix configuration...");

        // Default 5x5 Matrix
        RiskMatrixConfig defaultConfig = RiskMatrixConfig.builder()
                .name("Default 5x5 Matrix")
                .version("v1.0")
                .isActive(true)
                .likelihoodScaleMin(1)
                .likelihoodScaleMax(5)
                .impactScaleMin(1)
                .impactScaleMax(5)
                .criticalThresholdMin(20) // Score >= 20 = Critical
                .highThresholdMin(12)     // Score >= 12 = High
                .mediumThresholdMin(6)    // Score >= 6 = Medium
                .description("Default risk matrix: 5x5 scale (likelihood 1-5, impact 1-5). Score = likelihood × impact. Ratings: Critical (20+), High (12-19), Medium (6-11), Low (1-5)")
                .build();
        matrixConfigRepository.save(defaultConfig);

        // ISO 27005-style Matrix (alternative)
        RiskMatrixConfig iso27005Config = RiskMatrixConfig.builder()
                .name("ISO 27005 Style Matrix")
                .version("v1.0")
                .isActive(false)
                .likelihoodScaleMin(1)
                .likelihoodScaleMax(5)
                .impactScaleMin(1)
                .impactScaleMax(5)
                .criticalThresholdMin(20)
                .highThresholdMin(12)
                .mediumThresholdMin(6)
                .description("ISO 27005-inspired risk matrix with 5x5 scale")
                .build();
        matrixConfigRepository.save(iso27005Config);

        System.out.println(">>> RiskMatrixConfigSeeder: completed seeding " + matrixConfigRepository.count() + " matrix configurations.");
    }
}

