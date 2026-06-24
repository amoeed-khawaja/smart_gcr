package com.smartgrc.backend.app.program.repository;

import com.smartgrc.backend.app.program.entity.CrossMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CrossMappingRepository extends JpaRepository<CrossMapping, Long> {

    List<CrossMapping> findByProgramIdAndActiveTrue(Long programId);

    List<CrossMapping> findByProgramId(Long programId);

    @Query("SELECT cm FROM CrossMapping cm WHERE cm.program.id = :programId " +
           "AND (cm.sourceRequirement.id = :requirementId OR cm.targetRequirement.id = :requirementId) " +
           "AND cm.active = true")
    List<CrossMapping> findByProgramIdAndRequirementId(@Param("programId") Long programId, 
                                                         @Param("requirementId") Long requirementId);

    Optional<CrossMapping> findByProgramIdAndSourceRequirementIdAndTargetRequirementId(
            Long programId, Long sourceRequirementId, Long targetRequirementId);

    @Query("SELECT cm FROM CrossMapping cm WHERE cm.program.id = :programId " +
           "AND cm.sourceRequirement.standard.id = :standardId " +
           "AND cm.active = true")
    List<CrossMapping> findByProgramIdAndSourceStandardId(@Param("programId") Long programId, 
                                                           @Param("standardId") Long standardId);

    @Query("SELECT cm FROM CrossMapping cm WHERE cm.program.id = :programId " +
           "AND cm.targetRequirement.standard.id = :standardId " +
           "AND cm.active = true")
    List<CrossMapping> findByProgramIdAndTargetStandardId(@Param("programId") Long programId, 
                                                            @Param("standardId") Long standardId);
}

