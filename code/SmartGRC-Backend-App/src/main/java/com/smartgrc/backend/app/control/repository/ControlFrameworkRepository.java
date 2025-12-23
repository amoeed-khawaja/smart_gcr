package com.smartgrc.backend.app.control.repository;

import com.smartgrc.backend.app.compliance.entity.ControlFramework;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ControlFrameworkRepository extends JpaRepository<ControlFramework, Long> {
}
