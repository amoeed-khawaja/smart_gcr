package com.smartgrc.backend.app.incident.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateIncidentTaskStatusRequest {
    private String status; // OPEN / IN_PROGRESS / COMPLETED
    private String comment; // optional, not persisted yet but you can log later
}

