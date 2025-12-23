package com.smartgrc.backend.app.program.repository;

import com.smartgrc.backend.app.program.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProgramRepository extends JpaRepository<Program, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<Program> findByNameIgnoreCase(String name);
}
