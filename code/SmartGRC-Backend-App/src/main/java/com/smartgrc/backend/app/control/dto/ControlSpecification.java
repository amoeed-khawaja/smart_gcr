package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.compliance.entity.Control;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class ControlSpecification {

    public static Specification<Control> search(ControlSearchRequest req) {

        return (root, query, cb) -> {

            Predicate p = cb.conjunction();

            if (req.getKeyword() != null && !req.getKeyword().isEmpty()) {
                String kw = "%" + req.getKeyword().toLowerCase() + "%";
                p = cb.and(p, cb.or(
                        cb.like(cb.lower(root.get("code")), kw),
                        cb.like(cb.lower(root.get("name")), kw),
                        cb.like(cb.lower(root.get("description")), kw)
                ));
            }

            if (req.getType() != null)
                p = cb.and(p, cb.equal(root.get("type"), req.getType()));

            if (req.getCategory() != null)
                p = cb.and(p, cb.equal(root.get("category"), req.getCategory()));

            if (req.getMinEffectiveness() != null)
                p = cb.and(p, cb.ge(root.get("effectivenessScore"), req.getMinEffectiveness()));

            if (req.getMaxEffectiveness() != null)
                p = cb.and(p, cb.le(root.get("effectivenessScore"), req.getMaxEffectiveness()));

            if (req.getAutomated() != null)
                p = cb.and(p, cb.equal(root.get("automated"), req.getAutomated()));

            if (req.getOwnerId() != null)
                p = cb.and(p, cb.equal(root.get("owner").get("id"), req.getOwnerId()));

            if (req.getOrgUnitId() != null)
                p = cb.and(p, cb.equal(root.get("owner").get("orgUnitId"), req.getOrgUnitId()));

            if (req.getPolicyId() != null)
                p = cb.and(p, cb.isMember(req.getPolicyId(),
                        root.join("policies").get("id")));

            if (req.getRiskId() != null)
                p = cb.and(p, cb.isMember(req.getRiskId(),
                        root.join("risks").get("id")));

            return p;
        };
    }
}
