package com.smartgrc.backend.app.policy.spec;

import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import com.smartgrc.backend.app.policy.entity.Policy;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class PolicySpecification {

    public static Specification<Policy> build(PolicySearchCriteria criteria) {
        return Specification.where(keyword(criteria.getKeyword()))
                .and(category(criteria.getCategoryId()))
                .and(status(criteria.getStatus()))
                .and(active(criteria.getActive()))
                .and(effectiveFromRange(criteria.getEffectiveFromStart(), criteria.getEffectiveFromEnd()));
    }

    private static Specification<Policy> keyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return null;
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("code")), pattern)
            );
        };
    }

    private static Specification<Policy> category(Long categoryId) {
        return (root, query, cb) -> {
            if (categoryId == null) return null;
            return cb.equal(root.get("category").get("id"), categoryId);
        };
    }

    private static Specification<Policy> status(String status) {
        return (root, query, cb) -> {
            if (status == null || status.isBlank()) return null;
            return cb.equal(root.get("status"), status);
        };
    }

    private static Specification<Policy> active(Boolean active) {
        return (root, query, cb) -> {
            if (active == null) return null;
            return cb.equal(root.get("active"), active);
        };
    }

    private static Specification<Policy> effectiveFromRange(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return null;
            if (start != null && end != null) {
                return cb.between(root.get("effectiveFrom"), start, end);
            }
            if (start != null) {
                return cb.greaterThanOrEqualTo(root.get("effectiveFrom"), start);
            }
            return cb.lessThanOrEqualTo(root.get("effectiveFrom"), end);
        };
    }
}
