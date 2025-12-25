package com.smartgrc.backend.app.standard.repository;

import com.smartgrc.backend.app.standard.entity.Standard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StandardRepository extends JpaRepository<Standard, Long> {

    List<Standard> findByActiveTrue();

    boolean existsByNameIgnoreCaseAndVersionIgnoreCase(String name, String version);

    Optional<Standard> findByName(String name);
    
    Optional<Standard> findByCode(String code);
}
