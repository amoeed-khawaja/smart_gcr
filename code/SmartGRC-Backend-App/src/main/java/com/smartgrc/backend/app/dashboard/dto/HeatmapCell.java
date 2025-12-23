package com.smartgrc.backend.app.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HeatmapCell {
    private Integer likelihood;
    private Integer impact;
    private Long count;
}
