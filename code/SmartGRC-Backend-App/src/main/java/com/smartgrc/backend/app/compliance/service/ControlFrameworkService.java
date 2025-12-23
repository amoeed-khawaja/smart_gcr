package com.smartgrc.backend.app.compliance.service;

import com.smartgrc.backend.app.compliance.dto.ControlFrameworkDto;
import com.smartgrc.backend.app.compliance.entity.ControlFramework;
import com.smartgrc.backend.app.control.repository.ControlFrameworkRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ControlFrameworkService {

    private final ControlFrameworkRepository repository;

    public ControlFrameworkService(ControlFrameworkRepository repository) {
        this.repository = repository;
    }

    public List<ControlFrameworkDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ControlFrameworkDto create(ControlFrameworkDto dto) {
        ControlFramework entity = new ControlFramework(dto.getName(), dto.getCode(), dto.getDescription());
        return toDto(repository.save(entity));
    }

    private ControlFrameworkDto toDto(ControlFramework f) {
        return new ControlFrameworkDto(f.getId(), f.getName(), f.getCode(), f.getDescription());
    }
}
