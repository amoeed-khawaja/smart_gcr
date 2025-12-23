package com.smartgrc.backend.app.risk.spec;

import com.smartgrc.backend.app.risk.dto.RiskSearchRequest;
import com.smartgrc.backend.app.risk.entity.Risk;
import org.springframework.data.jpa.domain.Specification;

public class RiskSpecification {

    public static Specification<Risk> build(RiskSearchRequest req) {
        return Specification
                .where(keyword(req.getKeyword()))
                .and(category(req))
                .and(type(req))
                .and(status(req))
                .and(rating(req))
                .and(owner(req))
                .and(control(req));
    }

    private static Specification<Risk> keyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("code")), pattern)
            );
        };
    }

    private static Specification<Risk> category(RiskSearchRequest req) {
        return (root, query, cb) -> {
            if (req.getCategoryId() == null) return null;
            return cb.equal(root.get("category"), req.getCategoryId());
        };
    }

    private static Specification<Risk> type(RiskSearchRequest req) {
        return (root, query, cb) -> {
            if (req.getType() == null) return null;
            return cb.equal(root.get("type"), req.getType());
        };
    }

    private static Specification<Risk> status(RiskSearchRequest req) {
        return (root, query, cb) -> {
            if (req.getStatus() == null) return null;
            return cb.equal(root.get("status"), req.getStatus());
        };
    }

    private static Specification<Risk> rating(RiskSearchRequest req) {
        return (root, query, cb) -> {
            if (req.getRating() == null || req.getRating().isBlank()) return null;
            String pattern = req.getRating();
            // Search on residualRating primarily, fallback inherentRating
            return cb.or(
                    cb.equal(root.get("residualRating"), pattern),
                    cb.equal(root.get("inherentRating"), pattern)
            );
        };
    }

    private static Specification<Risk> owner(RiskSearchRequest req) {
        return (root, query, cb) -> {
            if (req.getOwnerId() == null) return null;
            return cb.equal(root.get("owner").get("id"), req.getOwnerId());
        };
    }

    private static Specification<Risk> control(RiskSearchRequest req) {
        return (root, query, cb) -> {
            if (req.getControlId() == null) return null;
            // join risk_controls many-to-many
            var controlsJoin = root.join("relatedControls"); // field name in Risk entity
            return cb.equal(controlsJoin.get("id"), req.getControlId());
        };
    }
}
