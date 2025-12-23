package com.smartgrc.backend.app.common.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ApiError {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;

    private int status;
    private String error;      // e.g. "Bad Request"
    private String message;    // main message
    private String path;       // request URI

    // field-level errors (for validation)
    private List<FieldErrorDetails> fieldErrors;

    @Data
    @Builder
    public static class FieldErrorDetails {
        private String field;
        private String message;
    }
}
