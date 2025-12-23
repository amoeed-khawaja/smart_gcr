package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.PolicyCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PolicyCategoryRepository extends JpaRepository<PolicyCategory, Long> {
    Optional<PolicyCategory> findByName(String name);
}
