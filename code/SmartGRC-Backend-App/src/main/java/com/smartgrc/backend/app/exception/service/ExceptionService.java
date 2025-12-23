package com.smartgrc.backend.app.exception.service;

import com.smartgrc.backend.app.exception.dto.*;

import java.util.List;

public interface ExceptionService {

    ExceptionResponse create(ExceptionCreateRequest request);

    void submit(Long id);

    void approve(Long id, boolean approved);

    List<ExceptionResponse> list();
}
