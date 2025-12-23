package com.smartgrc.backend.app.exception.dto;

import java.time.LocalDate;

public record ExceptionCreateRequest(
        String title,
        String justification,
        LocalDate startDate,
        LocalDate expiryDate,
        String objectType,
        Long objectId
) {}

