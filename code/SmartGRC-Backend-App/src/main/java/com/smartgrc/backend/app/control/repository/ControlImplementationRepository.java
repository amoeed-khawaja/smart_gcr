package com.smartgrc.backend.app.control.repository;

import com.smartgrc.backend.app.control.entity.ControlImplementation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlImplementationRepository extends JpaRepository<ControlImplementation, Long> {

    List<ControlImplementation> findByControlId(Long controlId);
}
