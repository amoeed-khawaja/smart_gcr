package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ControlEnums;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record CreateControlRequest(
        @NotBlank String code,
        @NotBlank String name,
        String description,
        @NotBlank String category,
        @NotNull ControlEnums.ControlStatus status,
        @NotNull ControlEnums.ControlType type,
        @NotEmpty Set<Long> standardRequirementIds
) {}
