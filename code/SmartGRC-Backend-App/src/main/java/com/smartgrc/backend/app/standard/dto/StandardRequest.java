package com.smartgrc.backend.app.standard.dto;
import lombok.Data;
@Data
public class StandardRequest {
    private String code;
    private String name;
    private String type;       // EXTERNAL, INTERNAL etc. (as String)
    private String version;
    private String source;
    private String description;
    private boolean active = true;
}

