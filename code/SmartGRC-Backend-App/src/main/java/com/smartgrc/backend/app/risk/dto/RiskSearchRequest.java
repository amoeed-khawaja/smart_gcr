package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.RiskType;
import lombok.Data;

@Data
public class RiskSearchRequest {

    // free-text search on code/title/description
    private String keyword;

    // filter by category
    private Long categoryId;

    // filter by type (enum RiskType)
    private RiskType type;

    // filter by status (enum RiskStatus)
    private RiskStatus status;

    // filter by rating (residualRating)
    // expected values: "Low", "Medium", "High", "Critical"
    private String rating;

    // filter by Risk Owner (User.id)
    private Long ownerId;

    // filter by linked Control (Control.id)
    private Long controlId;

    // pagination
    private int page = 0;     // default page index
    private int size = 20;    // default page size
}
