package com.smartgrc.backend.app.user.service;

import com.smartgrc.backend.app.security.JwtUtil;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;

@Service
public class AuthorizationService {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;

    public AuthorizationService(JwtUtil jwtUtil,
                                UserDetailsService userDetailsService,
                                UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    public Optional<User> getUserFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Optional.empty();
        }

        String token = authHeader.substring(7);

        try {
            String username = jwtUtil.extractUsername(token);
            UserDetails ud = userDetailsService.loadUserByUsername(username);

            if (!jwtUtil.isTokenValid(token, ud)) {
                return Optional.empty();
            }

            return userRepository.findByUsername(username);
        } catch (Exception ex) {
            System.out.println("[AUTH] Token error: " + ex.getMessage());
            return Optional.empty();
        }
    }

    public boolean hasRole(User user, String roleName) {
        if (user == null || user.getRoles() == null) return false;

        return user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(rn -> rn.equals(roleName));
    }

    public boolean hasAnyRole(User user, String... roleNames) {
        if (user == null || user.getRoles() == null) return false;

        return user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(rn -> Arrays.asList(roleNames).contains(rn));
    }
}
