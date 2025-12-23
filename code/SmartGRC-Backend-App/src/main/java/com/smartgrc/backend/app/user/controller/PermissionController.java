package com.smartgrc.backend.app.user.controller;

import com.smartgrc.backend.app.user.dto.PermissionDto;
import com.smartgrc.backend.app.user.service.PermissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/permissions")
@CrossOrigin
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PermissionDto> getAllPermissions() {
        return permissionService.getAllPermissions();
    }
}
