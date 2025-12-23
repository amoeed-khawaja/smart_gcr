package com.smartgrc.backend.app.compliance.controller;

import com.smartgrc.backend.app.compliance.dto.ControlRequirementDto;
import com.smartgrc.backend.app.compliance.dto.CreateControlRequirementRequest;
import com.smartgrc.backend.app.compliance.service.ControlRequirementService;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.service.AuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance/control-requirements")
@CrossOrigin
public class ControlRequirementController {

    private final ControlRequirementService service;
    private final AuthorizationService authorizationService;

    public ControlRequirementController(ControlRequirementService service,
                                        AuthorizationService authorizationService) {
        this.service = service;
        this.authorizationService = authorizationService;
    }

    @GetMapping
    public List<ControlRequirementDto> getAll() {
        return service.getAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateControlRequirementRequest req,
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
}
