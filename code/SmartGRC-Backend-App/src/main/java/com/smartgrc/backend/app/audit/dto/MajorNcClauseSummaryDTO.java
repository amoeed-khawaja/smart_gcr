package com.smartgrc.backend.app.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MajorNcClauseSummaryDTO {

    private String clauseRef;   // e.g. "A.9.2.3"
    private long openCount;     // number of open major NCs
}
