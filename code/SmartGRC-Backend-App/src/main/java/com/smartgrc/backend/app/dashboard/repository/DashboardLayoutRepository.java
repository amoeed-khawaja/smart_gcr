package com.smartgrc.backend.app.dashboard.repository;

import com.smartgrc.backend.app.dashboard.entity.DashboardLayout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DashboardLayoutRepository extends JpaRepository<DashboardLayout, Long> {
    Optional<DashboardLayout> findByRoleName(String roleName);
    List<DashboardLayout> findByIsDefaultTrue();
    List<DashboardLayout> findByIsActiveTrue();
    
    @Query("SELECT DISTINCT dl FROM DashboardLayout dl JOIN dl.roles r WHERE r.name = :roleName AND dl.isActive = true")
    List<DashboardLayout> findByRoleNameInRoles(@Param("roleName") String roleName);
}

