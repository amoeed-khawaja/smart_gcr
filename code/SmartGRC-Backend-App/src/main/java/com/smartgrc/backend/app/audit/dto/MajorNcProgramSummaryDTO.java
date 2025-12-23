package com.smartgrc.backend.app.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MajorNcProgramSummaryDTO {

    private Long programId;
    private String programName;
    private long openCount;  // number of open major NCs linked via controls to this program
}
