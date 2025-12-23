package com.smartgrc.backend.app.exception.service;

import com.smartgrc.backend.app.auditlog.service.AuditLogService;
import com.smartgrc.backend.app.exception.dto.*;
import com.smartgrc.backend.app.exception.entity.*;
import com.smartgrc.backend.app.exception.repository.ExceptionRepository;
import com.smartgrc.backend.app.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExceptionServiceImpl implements ExceptionService {

    private final ExceptionRepository repository;
    private final AuditLogService auditLogService;

    @Override
    public ExceptionResponse create(ExceptionCreateRequest req) {

        ExceptionEntity ex = ExceptionEntity.builder()
                .title(req.title())
                .justification(req.justification())
                .startDate(req.startDate())
                .expiryDate(req.expiryDate())
                .objectType(req.objectType())
                .objectId(req.objectId())
                .status(ExceptionStatus.DRAFT)
                .build();

        repository.save(ex);

        auditLogService.log(
                "EXCEPTION",
                "CREATE",
                req.objectType(),
                req.objectId(),
                req.title(),
                "SUCCESS",
                "Exception created"
        );

        return map(ex);
    }

    @Override
    public void submit(Long id) {
        ExceptionEntity ex = repository.findById(id).orElseThrow();
        ex.setStatus(ExceptionStatus.SUBMITTED);
        repository.save(ex);
    }

    @Override
    public void approve(Long id, boolean approved) {
        ExceptionEntity ex = repository.findById(id).orElseThrow();
        ex.setStatus(approved ? ExceptionStatus.APPROVED : ExceptionStatus.REJECTED);
        ex.setDecisionDate(LocalDate.now());
        repository.save(ex);
    }

    @Override
    public List<ExceptionResponse> list() {
        return repository.findAll().stream().map(this::map).toList();
    }

    private ExceptionResponse map(ExceptionEntity e) {
        return new ExceptionResponse(
                e.getId(),
                e.getTitle(),
                e.getStatus(),
                e.getExpiryDate(),
                e.getOwner() != null ? e.getOwner().getUsername() : "SYSTEM"
        );
    }
}
