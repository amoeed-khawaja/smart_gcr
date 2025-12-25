package com.smartgrc.backend.app.control.repository;

import com.smartgrc.backend.app.control.entity.ControlStandardMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlStandardMappingRepository extends JpaRepository<ControlStandardMapping, Long> {

    boolean existsByControlIdAndStandardRequirementIdAndProgramId(Long controlId,
                                                                  Long standardRequirementId,
                                                                  Long programId);

    List<ControlStandardMapping> findByControlId(Long controlId);
    
    // UC-M1: Find controls mapped to a requirement (optionally in a program)
    List<ControlStandardMapping> findByStandardRequirementId(Long standardRequirementId);
    
    List<ControlStandardMapping> findByStandardRequirementIdAndProgramId(Long standardRequirementId, Long programId);
}
