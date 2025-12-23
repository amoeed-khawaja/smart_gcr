package com.smartgrc.backend.app.compliance.controller;

import com.smartgrc.backend.app.compliance.dto.ControlDto;
import com.smartgrc.backend.app.compliance.dto.CreateControlRequest;
import com.smartgrc.backend.app.compliance.dto.UpdateControlRequest;
import com.smartgrc.backend.app.compliance.service.ComplianceControlService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance/controls")
@CrossOrigin
public class ComplianceControlController {

    private final ComplianceControlService service;
    private final AuthorizationService authorizationService;

    public ComplianceControlController(ComplianceControlService service,
                                       AuthorizationService authorizationService) {
        this.service = service;
        this.authorizationService = authorizationService;
    }

    @GetMapping
    public List<ControlDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ControlDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateControlRequest req,
                                    HttpServletRequest request) {
        User user = authorizationService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN required");
        }
        return ResponseEntity.ok(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody UpdateControlRequest req,
                                    HttpServletRequest request) {
        User user = authorizationService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized: missing or invalid token");
        }
        if (!authorizationService.hasRole(user, "ROLE_ADMIN")) {
            return ResponseEntity.status(403).body("Access denied: ADMIN required");
        }
        return ResponseEntity.ok(service.update(id, req));
    }
}
