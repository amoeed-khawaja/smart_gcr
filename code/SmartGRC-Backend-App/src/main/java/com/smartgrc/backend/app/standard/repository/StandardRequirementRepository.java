package com.smartgrc.backend.app.standard.repository;

import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StandardRequirementRepository extends JpaRepository<StandardRequirement, Long> {

    List<StandardRequirement> findByStandardId(Long standardId);

    boolean existsByStandardIdAndCodeIgnoreCase(Long standardId, String code);

    Optional<Object> findByCode(String s);
}
