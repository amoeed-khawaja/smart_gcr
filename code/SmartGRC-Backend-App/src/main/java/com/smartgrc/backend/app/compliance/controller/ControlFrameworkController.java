package com.smartgrc.backend.app.compliance.controller;

import com.smartgrc.backend.app.compliance.dto.ControlFrameworkDto;
import com.smartgrc.backend.app.compliance.service.ControlFrameworkService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance/frameworks")
@CrossOrigin
public class ControlFrameworkController {

    private final ControlFrameworkService service;
    private final AuthorizationService authorizationService;

    public ControlFrameworkController(ControlFrameworkService service,
                                      AuthorizationService authorizationService) {
        this.service = service;
        this.authorizationService = authorizationService;
    }

    @GetMapping
    public List<ControlFrameworkDto> getAll() {
        return service.getAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ControlFrameworkDto dto,
                                    HttpServletRequest request) {
        User user = authorizationService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN required");
        }
        return ResponseEntity.ok(service.create(dto));
    }
}
