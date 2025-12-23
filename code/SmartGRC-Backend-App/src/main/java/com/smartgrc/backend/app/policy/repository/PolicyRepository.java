package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.dashboard.dto.CountDto;
import com.smartgrc.backend.app.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PolicyRepository extends JpaRepository<Policy, Long>, JpaSpecificationExecutor<Policy> {

    // --------------------------------------------------------------------
    // BASIC
    // --------------------------------------------------------------------
    boolean existsByCodeIgnoreCase(String code);

    // Used by PolicyCategoryServiceImpl
    long countByCategory_Id(Long categoryId);

    // Used by PolicyServiceImpl (e.g., when filtering by category)
    List<Policy> findByCategory_Id(Long categoryId);

    // --------------------------------------------------------------------
    // DASHBOARD: GROUP BY WORKFLOW STATE
    // --------------------------------------------------------------------
    @Query("""
            SELECT new com.smartgrc.backend.app.dashboard.dto.CountDto(
                p.workflowState,
                COUNT(p)
            )
            FROM Policy p
            GROUP BY p.workflowState
            """)
    List<CountDto> groupByWorkflowState();
}
