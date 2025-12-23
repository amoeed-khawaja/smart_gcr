package com.smartgrc.backend.app.exception.dto;

import com.smartgrc.backend.app.exception.entity.ExceptionStatus;
import java.time.LocalDate;

public record ExceptionResponse(
        Long id,
        String title,
        ExceptionStatus status,
        LocalDate expiryDate,
        String owner
) {}
