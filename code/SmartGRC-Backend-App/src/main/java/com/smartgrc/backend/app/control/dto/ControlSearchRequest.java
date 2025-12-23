package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ControlEnums;
import lombok.Data;

@Data
public class ControlSearchRequest {
    private String keyword;
    private ControlEnums.ControlType type;
    private ControlEnums.ControlCategory category;

    private Integer minEffectiveness;
    private Integer maxEffectiveness;

    private Integer maxCostRating;
    private Integer maxDifficulty;

    private Boolean automated;

    private Long ownerId;
    private Long orgUnitId;

    private Long policyId;
    private Long riskId;

    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "createdAt";
    private String direction = "DESC";
}
