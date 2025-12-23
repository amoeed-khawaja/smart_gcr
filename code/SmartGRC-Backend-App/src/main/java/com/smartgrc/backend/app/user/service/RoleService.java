package com.smartgrc.backend.app.user.service;

import com.smartgrc.backend.app.user.dto.RoleDto;
import com.smartgrc.backend.app.user.entity.Permission;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.repository.RoleRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<RoleDto> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private RoleDto toDto(Role role) {
        Set<String> permCodes = role.getPermissions().stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet());

        return new RoleDto(
                role.getId(),
                role.getName(),
                role.getDescription(),
                permCodes
        );
    }
}
