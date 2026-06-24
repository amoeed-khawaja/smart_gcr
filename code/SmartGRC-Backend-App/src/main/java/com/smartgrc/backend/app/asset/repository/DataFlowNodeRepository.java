package com.smartgrc.backend.app.asset.repository;

import com.smartgrc.backend.app.asset.entity.DataFlowNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataFlowNodeRepository extends JpaRepository<DataFlowNode, Long> {
    List<DataFlowNode> findByDataFlowId(Long dataFlowId);
    List<DataFlowNode> findByAssetId(Long assetId);
    List<DataFlowNode> findByDataFlowIdOrderBySequenceOrderAsc(Long dataFlowId);
}

