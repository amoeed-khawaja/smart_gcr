package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.user.entity.Permission;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.PermissionRepository;
import com.smartgrc.backend.app.user.repository.RoleRepository;
import com.smartgrc.backend.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Order(1) // seed users & roles first
public class UserDataSeeder implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            System.out.println(">>> UserDataSeeder: users already exist, skipping user seeding.");
            return;
        }

        System.out.println(">>> UserDataSeeder: seeding permissions, roles, and default users...");

        // ----- Permissions -----
        Permission manageUsers      = createPermission("MANAGE_USERS",      "Create/update/deactivate users");
        Permission manageRoles      = createPermission("MANAGE_ROLES",      "Manage roles & permissions");
        Permission manageStandards  = createPermission("MANAGE_STANDARDS",  "Manage standards & requirements");
        Permission manageControls   = createPermission("MANAGE_CONTROLS",   "Create & map controls");
        Permission manageIncidents  = createPermission("MANAGE_INCIDENTS",  "Create & manage incidents");
        Permission viewReports      = createPermission("VIEW_REPORTS",      "View dashboards & reports");

        // ----- Roles -----
        Role superAdmin = createRole("SUPER_ADMIN", "Full system access",
                Set.of(manageUsers, manageRoles, manageStandards, manageControls, manageIncidents, viewReports));

        Role grcAdmin = createRole("GRC_ADMIN", "Configure GRC program",
                Set.of(manageStandards, manageControls, manageIncidents, viewReports));

        Role complianceOfficer = createRole("COMPLIANCE_OFFICER", "Run compliance & evidence collection",
                Set.of(manageControls, manageIncidents, viewReports));

        Role riskManager = createRole("RISK_MANAGER", "Manage risks & incidents",
                Set.of(manageIncidents, viewReports));

        Role auditor = createRole("AUDITOR", "Read-only + evidence view",
                Set.of(viewReports));

        // ----- Users -----
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@smartgrc.local");
        admin.setFullName("System Super Admin");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setEnabled(true);
        admin.setRoles(new HashSet<>(Set.of(superAdmin)));

        User grcUser = new User();
        grcUser.setUsername("grc_admin");
        grcUser.setEmail("grc.admin@smartgrc.local");
        grcUser.setFullName("GRC Administrator");
        grcUser.setPassword(passwordEncoder.encode("GrcAdmin@123"));
        grcUser.setEnabled(true);
        grcUser.setRoles(new HashSet<>(Set.of(grcAdmin)));

        User complianceUser = new User();
        complianceUser.setUsername("compliance");
        complianceUser.setEmail("compliance@smartgrc.local");
        complianceUser.setFullName("Compliance Officer");
        complianceUser.setPassword(passwordEncoder.encode("Compliance@123"));
        complianceUser.setEnabled(true);
        complianceUser.setRoles(new HashSet<>(Set.of(complianceOfficer)));

        User riskUser = new User();
        riskUser.setUsername("risk_manager");
        riskUser.setEmail("risk.manager@smartgrc.local");
        riskUser.setFullName("Risk Manager");
        riskUser.setPassword(passwordEncoder.encode("Risk@123"));
        riskUser.setEnabled(true);
        riskUser.setRoles(new HashSet<>(Set.of(riskManager)));

        User auditorUser = new User();
        auditorUser.setUsername("auditor");
        auditorUser.setEmail("auditor@smartgrc.local");
        auditorUser.setFullName("Auditor");
        auditorUser.setPassword(passwordEncoder.encode("Auditor@123"));
        auditorUser.setEnabled(true);
        auditorUser.setRoles(new HashSet<>(Set.of(auditor)));

        userRepository.saveAll(List.of(admin, grcUser, complianceUser, riskUser, auditorUser));

        System.out.println(">>> UserDataSeeder: created default users (admin, grc_admin, compliance, risk_manager, auditor).");
    }

    private Permission createPermission(String code, String desc) {
        return permissionRepository.findByCode(code)
                .orElseGet(() -> {
                    Permission p = new Permission();
                    p.setCode(code);
                    p.setName(code); // keep name = code for now
                    p.setDescription(desc);
                    return permissionRepository.save(p);
                });
    }

    private Role createRole(String name, String desc, Set<Permission> perms) {
        return roleRepository.findByName(name)
                .orElseGet(() -> {
                    Role r = new Role();
                    // Use the role name as a stable, non-null code for DB constraint
                    r.setCode(name);
                    r.setName(name);
                    r.setDescription(desc);
                    r.setPermissions(perms);
                    return roleRepository.save(r);
                });
    }
}
