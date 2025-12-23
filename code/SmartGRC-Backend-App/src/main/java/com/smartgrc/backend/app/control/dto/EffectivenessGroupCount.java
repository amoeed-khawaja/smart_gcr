package com.smartgrc.backend.app.control.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EffectivenessGroupCount {
    private String level;
    private Long count;
}
