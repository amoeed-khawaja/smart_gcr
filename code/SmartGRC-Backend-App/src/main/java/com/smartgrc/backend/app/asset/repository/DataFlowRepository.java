package com.smartgrc.backend.app.asset.repository;

import com.smartgrc.backend.app.asset.entity.DataFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DataFlowRepository extends JpaRepository<DataFlow, Long> {
    Optional<DataFlow> findByCode(String code);
    List<DataFlow> findByStatus(String status);
    List<DataFlow> findByProcessOwnerId(Long processOwnerId);
    
    @Query("SELECT df FROM DataFlow df WHERE df.requiresReview = true AND (df.nextReviewDate IS NULL OR df.nextReviewDate <= CURRENT_DATE)")
    List<DataFlow> findFlowsRequiringReview();
    
    @Query("SELECT df FROM DataFlow df WHERE df.name LIKE %:searchTerm% OR df.code LIKE %:searchTerm% OR df.description LIKE %:searchTerm%")
    List<DataFlow> searchDataFlows(@Param("searchTerm") String searchTerm);
}

