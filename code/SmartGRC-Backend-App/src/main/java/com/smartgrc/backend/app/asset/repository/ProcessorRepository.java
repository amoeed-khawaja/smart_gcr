package com.smartgrc.backend.app.asset.repository;

import com.smartgrc.backend.app.asset.entity.Processor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessorRepository extends JpaRepository<Processor, Long> {
    List<Processor> findByDataFlowId(Long dataFlowId);
    List<Processor> findByStatus(String status);
}

