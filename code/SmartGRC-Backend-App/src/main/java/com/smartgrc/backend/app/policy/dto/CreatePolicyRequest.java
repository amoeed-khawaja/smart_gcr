package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePolicyRequest {
    private String code;
    private String title;
    private String description;
    private Long categoryId;
    private String ownerUsername;
    private String initialContent;
    private String changeSummary;
}
