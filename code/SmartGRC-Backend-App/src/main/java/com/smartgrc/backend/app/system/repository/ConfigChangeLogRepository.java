package com.smartgrc.backend.app.system.repository;

import com.smartgrc.backend.app.system.entity.ConfigChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ConfigChangeLogRepository extends JpaRepository<ConfigChangeLog, Long> {
    List<ConfigChangeLog> findBySettingKey(String settingKey);
    List<ConfigChangeLog> findByChangedById(Long userId);
    
    @Query("SELECT ccl FROM ConfigChangeLog ccl WHERE ccl.changedAt >= :fromDate AND ccl.changedAt <= :toDate ORDER BY ccl.changedAt DESC")
    List<ConfigChangeLog> findByDateRange(@Param("fromDate") Instant fromDate, @Param("toDate") Instant toDate);
}

