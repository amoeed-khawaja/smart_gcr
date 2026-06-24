package com.smartgrc.backend.app.asset.repository;

import com.smartgrc.backend.app.asset.entity.AssetLink;
import com.smartgrc.backend.app.asset.entity.AssetLinkType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetLinkRepository extends JpaRepository<AssetLink, Long> {
    List<AssetLink> findByAssetId(Long assetId);
    List<AssetLink> findByAssetIdAndIsActiveTrue(Long assetId);
    List<AssetLink> findByLinkTypeAndLinkedEntityId(AssetLinkType linkType, Long linkedEntityId);
    
    @Query("SELECT al FROM AssetLink al WHERE al.linkType = :linkType AND al.linkedEntityId = :linkedEntityId AND al.isActive = true")
    List<AssetLink> findActiveLinksByTypeAndEntity(@Param("linkType") AssetLinkType linkType, @Param("linkedEntityId") Long linkedEntityId);
    
    @Query("SELECT al FROM AssetLink al WHERE al.asset.id = :assetId AND al.linkType = :linkType")
    List<AssetLink> findByAssetIdAndLinkType(@Param("assetId") Long assetId, @Param("linkType") AssetLinkType linkType);
}

