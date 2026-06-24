package com.smartgrc.backend.app.asset.repository;

import com.smartgrc.backend.app.asset.entity.Asset;
import com.smartgrc.backend.app.asset.entity.AssetStatus;
import com.smartgrc.backend.app.asset.entity.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findByCode(String code);
    List<Asset> findByStatus(AssetStatus status);
    List<Asset> findByType(AssetType type);
    List<Asset> findByOwnerId(Long ownerId);
    List<Asset> findByBusinessUnit(String businessUnit);
    List<Asset> findByIsRetiredFalse();
    
    @Query("SELECT a FROM Asset a WHERE a.classification.id = :classificationId")
    List<Asset> findByClassificationId(@Param("classificationId") Long classificationId);
    
    @Query("SELECT a FROM Asset a WHERE a.name LIKE %:searchTerm% OR a.code LIKE %:searchTerm% OR a.description LIKE %:searchTerm%")
    List<Asset> searchAssets(@Param("searchTerm") String searchTerm);
}

