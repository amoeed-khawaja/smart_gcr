package com.smartgrc.backend.app.importexport.dto;

import com.smartgrc.backend.app.importexport.entity.ImportType;
import lombok.Data;
import java.util.Map;

@Data
public class ImportJobRequest {
    private ImportType importType;
    private String fileName;
    private String columnMapping; // JSON string
    private String validationRules; // JSON string
    private Boolean allowsRollback;
}

