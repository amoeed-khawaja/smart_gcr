package com.smartgrc.backend.app.dashboard.repository;

import com.smartgrc.backend.app.dashboard.entity.KPIQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KPIQueryRepository extends JpaRepository<KPIQuery, Long> {
    List<KPIQuery> findByIsActiveTrue();
    List<KPIQuery> findByName(String name);
}

