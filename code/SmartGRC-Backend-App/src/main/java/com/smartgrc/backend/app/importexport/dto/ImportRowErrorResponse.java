package com.smartgrc.backend.app.importexport.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportRowErrorResponse {
    private Long id;
    private Long importJobId;
    private Integer rowNumber;
    private String rowData;
    private String errorType;
    private String errorMessage;
    private String fieldName;
    private String fieldValue;
    private LocalDateTime createdAt;
}

