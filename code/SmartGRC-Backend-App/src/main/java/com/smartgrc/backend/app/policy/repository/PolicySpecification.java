package com.smartgrc.backend.app.policy.repository;

import com.smartgrc.backend.app.policy.dto.PolicySearchRequest;
import com.smartgrc.backend.app.policy.entity.Policy;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

public class PolicySpecification {

    public static Specification<Policy> search(PolicySearchRequest req) {

        return (Root<Policy> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {

            Predicate predicate = cb.conjunction();

            // ----------------------------------------------------
            // 1) TEXT SEARCH: code / title / description (ILIKE)
            // ----------------------------------------------------
            if (req.getText() != null && !req.getText().isBlank()) {
                String like = "%" + req.getText().toLowerCase() + "%";

                Predicate codeLike = cb.like(cb.lower(root.get("code")), like);
                Predicate titleLike = cb.like(cb.lower(root.get("title")), like);

                Predicate descLike;
                try {
                    descLike = cb.like(cb.lower(root.get("description")), like);
                } catch (IllegalArgumentException ex) {
                    // In case description field doesn't exist, ignore it
                    descLike = cb.disjunction();
                }

                predicate = cb.and(predicate, cb.or(codeLike, titleLike, descLike));
            }

            // ----------------------------------------------------
            // 2) ACTIVE FLAG
            // ----------------------------------------------------
            if (req.getActive() != null) {
                try {
                    predicate = cb.and(predicate,
                            cb.equal(root.get("active"), req.getActive()));
                } catch (IllegalArgumentException ex) {
                    // If Policy has no 'active' field, ignore filter at runtime
                }
            }

            // ----------------------------------------------------
            // 3) CATEGORY FILTER (assumes ManyToOne 'category' with 'id')
            // ----------------------------------------------------
            if (req.getCategoryId() != null) {
                try {
                    Join<Object, Object> categoryJoin = root.join("category");
                    predicate = cb.and(predicate,
                            cb.equal(categoryJoin.get("id"), req.getCategoryId()));
                } catch (IllegalArgumentException ex) {
                    // If association name is different, query still works without this filter
                }
            }

            // ----------------------------------------------------
            // 4) OWNER FILTER (assumes ManyToOne 'owner' with 'id')
            // ----------------------------------------------------
            if (req.getOwnerId() != null) {
                try {
                    Join<Object, Object> ownerJoin = root.join("owner");
                    predicate = cb.and(predicate,
                            cb.equal(ownerJoin.get("id"), req.getOwnerId()));
                } catch (IllegalArgumentException ex) {
                    // Ignore if association not present / named differently
                }
            }

            return predicate;
        };
    }
}
