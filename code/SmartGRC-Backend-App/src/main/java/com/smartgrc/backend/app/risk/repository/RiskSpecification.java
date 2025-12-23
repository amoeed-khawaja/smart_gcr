package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.risk.dto.RiskSearchRequest;
import com.smartgrc.backend.app.risk.entity.Risk;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class RiskSpecification {

    private RiskSpecification() {}

    public static Specification<Risk> build(RiskSearchRequest req) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            /* -------------------------------------------------
             * 1. Keyword (code / title / description)
             * ------------------------------------------------- */
            if (req.getKeyword() != null && !req.getKeyword().isBlank()) {
                String pattern = "%" + req.getKeyword().toLowerCase().trim() + "%";

                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("code")), pattern),
                                cb.like(cb.lower(root.get("title")), pattern),
                                cb.like(cb.lower(root.get("description")), pattern)
                        )
                );
            }

            /* -------------------------------------------------
             * 2. Category (FIXED – see Issue #2 below)
             * ------------------------------------------------- */
            if (req.getCategoryId() != null) {
                predicates.add(
                        cb.equal(root.get("category").get("id"), req.getCategoryId())
                );
            }

            /* -------------------------------------------------
             * 3. Risk Type
             * ------------------------------------------------- */
            if (req.getType() != null) {
                predicates.add(
                        cb.equal(root.get("type"), req.getType())
                );
            }

            /* -------------------------------------------------
             * 4. Risk Status
             * ------------------------------------------------- */
            if (req.getStatus() != null) {
                predicates.add(
                        cb.equal(root.get("status"), req.getStatus())
                );
            }

            /* -------------------------------------------------
             * 5. Rating (residualRating)
             * ------------------------------------------------- */
            if (req.getRating() != null && !req.getRating().isBlank()) {
                predicates.add(
                        cb.equal(
                                cb.lower(root.get("residualRating")),
                                req.getRating().toLowerCase().trim()
                        )
                );
            }

            /* -------------------------------------------------
             * 6. Owner
             * ------------------------------------------------- */
            if (req.getOwnerId() != null) {
                predicates.add(
                        cb.equal(root.get("owner").get("id"), req.getOwnerId())
                );
            }

            /* -------------------------------------------------
             * 7. Linked Control
             * ------------------------------------------------- */
            if (req.getControlId() != null) {
                Join<Risk, Control> controlJoin =
                        root.join("relatedControls", JoinType.LEFT);

                predicates.add(
                        cb.equal(controlJoin.get("id"), req.getControlId())
                );

                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
