package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ControlEnums.ControlCategory;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlFrequency;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlStatus;
import com.smartgrc.backend.app.control.entity.ControlEnums.ControlType;
import com.smartgrc.backend.app.control.entity.ControlEnums.EnforcementCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating/updating a Control.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlRequest {

    @NotBlank(message = "Control code is required")
    @Size(max = 100, message = "Code must be at most 100 characters")
    private String code;

    @NotBlank(message = "Control name is required")
    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @NotNull(message = "Control type is required")
    private ControlType type;

    @NotNull(message = "Control category is required")
    private ControlCategory category;

    @NotNull(message = "Enforcement category is required")
    private EnforcementCategory enforcement;

    private ControlStatus status;       // optional, default in service if null

    @NotNull(message = "Control frequency is required")
    private ControlFrequency frequency;

    private Long ownerId;               // optional for now
}
