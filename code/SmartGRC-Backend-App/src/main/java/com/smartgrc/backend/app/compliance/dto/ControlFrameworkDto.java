package com.smartgrc.backend.app.compliance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlFrameworkDto {

    private Long id;
    private String name;
    private String code;
    private String description;
}
