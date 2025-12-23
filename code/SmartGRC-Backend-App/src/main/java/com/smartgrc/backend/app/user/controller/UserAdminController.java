package com.smartgrc.backend.app.user.controller;

import com.smartgrc.backend.app.security.JwtUtil;
import com.smartgrc.backend.app.user.dto.AssignRolesRequest;
import com.smartgrc.backend.app.user.dto.UserWithRolesDto;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import com.smartgrc.backend.app.user.service.UserAdminService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin
public class UserAdminController {

    private final UserAdminService userAdminService;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;

    public UserAdminController(UserAdminService userAdminService,
                               JwtUtil jwtUtil,
                               UserDetailsService userDetailsService,
                               UserRepository userRepository) {
        this.userAdminService = userAdminService;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    // 🔹 helper: validate token & check ADMIN role
    private ResponseEntity<?> checkAdmin(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        try {
            String username = jwtUtil.extractUsername(token);
            UserDetails ud = userDetailsService.loadUserByUsername(username);

            if (!jwtUtil.isTokenValid(token, ud)) {
                return ResponseEntity.status(401).body("Invalid or expired token");
            }

            User user = userRepository.findByUsername(username)
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(401).body("User not found for token subject");
            }

            boolean isAdmin = user.getRoles().stream()
                    .map(Role::getName)
                    .anyMatch(rn -> rn.equals("ROLE_ADMIN"));

            if (!isAdmin) {
                return ResponseEntity.status(403).body("Access denied: ADMIN role required");
            }

            // OK
            return null;

        } catch (Exception ex) {
            return ResponseEntity.status(401).body("Token error: " + ex.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllUsers(HttpServletRequest request) {

        ResponseEntity<?> check = checkAdmin(request);
        if (check != null) {
            return check;   // 401/403 with message
        }

        List<UserWithRolesDto> users = userAdminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{userId}/roles")
    public ResponseEntity<?> assignRoles(@PathVariable Long userId,
                                         @RequestBody AssignRolesRequest requestBody,
                                         HttpServletRequest request) {

        ResponseEntity<?> check = checkAdmin(request);
        if (check != null) {
            return check;
        }

        UserWithRolesDto updated = userAdminService.assignRolesToUser(userId, requestBody);
        return ResponseEntity.ok(updated);
    }
}
