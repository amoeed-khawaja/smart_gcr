package com.smartgrc.backend.app.asset.repository;

import com.smartgrc.backend.app.asset.entity.AssetClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetClassificationRepository extends JpaRepository<AssetClassification, Long> {
    Optional<AssetClassification> findByName(String name);
    List<AssetClassification> findByIsActiveTrue();
}

