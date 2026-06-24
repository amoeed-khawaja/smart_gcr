package com.smartgrc.backend.app.exception.controller;

import com.smartgrc.backend.app.exception.dto.*;
import com.smartgrc.backend.app.exception.service.ExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exceptions")
@RequiredArgsConstructor
public class GeneralExceptionController {

    private final ExceptionService service;

    @PostMapping
    public ExceptionResponse create(@RequestBody ExceptionCreateRequest req) {
        return service.create(req);
    }

    @PostMapping("/{id}/submit")
    public void submit(@PathVariable Long id) {
        service.submit(id);
    }

    @PostMapping("/{id}/approve")
    public void approve(@PathVariable Long id, @RequestParam boolean approved) {
        service.approve(id, approved);
    }

    @GetMapping
    public List<ExceptionResponse> list() {
        return service.list();
    }
}

