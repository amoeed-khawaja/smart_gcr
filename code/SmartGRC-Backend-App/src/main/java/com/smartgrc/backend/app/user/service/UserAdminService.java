package com.smartgrc.backend.app.user.service;

import com.smartgrc.backend.app.user.dto.AssignRolesRequest;
import com.smartgrc.backend.app.user.dto.UserWithRolesDto;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.RoleRepository;
import com.smartgrc.backend.app.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserAdminService(UserRepository userRepository,
                            RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public List<UserWithRolesDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserWithRolesDto assignRolesToUser(Long userId, AssignRolesRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with id: " + userId));

        Set<Role> roles = new HashSet<>();
        for (String roleName : request.getRoleNames()) {
            Role r = roleRepository.findByName(roleName)
                    .orElseThrow(() ->
                            new RuntimeException("Role not found: " + roleName));
            roles.add(r);
        }

        user.setRoles(roles);
        userRepository.save(user);

        return toDto(user);
    }

    private UserWithRolesDto toDto(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new UserWithRolesDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEnabled(),
                roleNames
        );
    }
}
