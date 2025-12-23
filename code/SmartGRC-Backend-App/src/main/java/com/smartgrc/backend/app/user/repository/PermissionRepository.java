package com.smartgrc.backend.app.user.repository;

import com.smartgrc.backend.app.user.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findByCode(String code);

    boolean existsByCode(String code);
    Optional<Permission> findByName(String name);

}
