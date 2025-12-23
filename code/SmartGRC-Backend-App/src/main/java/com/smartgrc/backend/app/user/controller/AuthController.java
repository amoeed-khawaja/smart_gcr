package com.smartgrc.backend.app.user.controller;

import com.smartgrc.backend.app.security.JwtUtil;
import com.smartgrc.backend.app.user.dto.CurrentUserDto;
import com.smartgrc.backend.app.user.dto.JwtRequest;
import com.smartgrc.backend.app.user.dto.JwtResponse;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService,
                          JwtUtil jwtUtil,
                          UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody JwtRequest request) {

        UsernamePasswordAuthenticationToken authRequest =
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword()
                );

        authenticationManager.authenticate(authRequest);

        UserDetails ud = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtUtil.generateToken(ud);

        return ResponseEntity.ok(new JwtResponse(token));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {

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
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));

            Set<String> roles = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            CurrentUserDto dto = new CurrentUserDto(
                    user.getUsername(),
                    user.getEmail(),
                    roles
            );

            return ResponseEntity.ok(dto);

        } catch (Exception ex) {
            return ResponseEntity.status(401).body("Token error: " + ex.getMessage());
        }
    }
}
