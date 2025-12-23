package com.smartgrc.backend.app.user.service;

import com.smartgrc.backend.app.user.dto.PermissionDto;
import com.smartgrc.backend.app.user.entity.Permission;
import com.smartgrc.backend.app.user.repository.PermissionRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    public List<PermissionDto> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private PermissionDto toDto(Permission p) {
        return new PermissionDto(
                p.getId(),
                p.getCode(),
                p.getDescription()
        );
    }
}
