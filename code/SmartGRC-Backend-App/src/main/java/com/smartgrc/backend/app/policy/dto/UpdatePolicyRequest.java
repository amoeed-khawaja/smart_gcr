package com.smartgrc.backend.app.policy.dto;

import com.smartgrc.backend.app.policy.entity.PolicyStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePolicyRequest {
    private String title;
    private String description;
    private Long categoryId;
    private PolicyStatus status;
}
