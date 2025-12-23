package com.smartgrc.backend.app.user.controller;

import com.smartgrc.backend.app.user.dto.RoleDto;
import com.smartgrc.backend.app.user.service.RoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
@CrossOrigin
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<RoleDto> getAllRoles() {
        return roleService.getAllRoles();
    }
}
