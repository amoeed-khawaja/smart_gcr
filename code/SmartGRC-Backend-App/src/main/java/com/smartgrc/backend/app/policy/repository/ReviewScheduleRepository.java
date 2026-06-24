package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.entity.ReviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewScheduleRepository extends JpaRepository<ReviewSchedule, Long> {
    Optional<ReviewSchedule> findByPolicyId(Long policyId);
    
    @Query("SELECT rs FROM ReviewSchedule rs WHERE rs.nextReviewDate <= :date AND rs.reviewStatus != 'COMPLETED'")
    List<ReviewSchedule> findDueForReview(LocalDate date);
    
    List<ReviewSchedule> findByIsOverdueTrue();
    
    List<ReviewSchedule> findByReviewStatus(String reviewStatus);
}

