package com.auth.config;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.auth.model.Permission;
import com.auth.model.Role;
import com.auth.model.User;
import com.auth.model.UserRole;
import com.auth.repository.PermissionRepository;
import com.auth.repository.RoleRepository;
import com.auth.repository.UserRepository;
import com.auth.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
	

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // ======= 1️⃣ Define all permissions dynamically =======
        Map<String, List<String>> permissionCategories = new LinkedHashMap<>();

        permissionCategories.put("User Management", Arrays.asList(
                "View Users", "Create Users", "Edit Users", "Delete Users"
        ));
        permissionCategories.put("Role Management", Arrays.asList(
                "View Roles", "Create Roles", "Edit Roles", "Delete Roles"
        ));
        permissionCategories.put("Analytics & Reports", Arrays.asList(
                "View Analytics", "Export Reports", "Advanced Analytics"
        ));
        permissionCategories.put("Navigation Management", Arrays.asList(
                "View Routes", "Create Routes", "Edit Routes", "Delete Routes"
        ));
        permissionCategories.put("System Administration", Arrays.asList(
                "System Settings", "View Logs", "Backup Management", "Maintenance Mode"
        ));

        // ======= 2️⃣ Save all permissions if not already exists =======
        for (Map.Entry<String, List<String>> entry : permissionCategories.entrySet()) {
            String category = entry.getKey();
            for (String permissionName : entry.getValue()) {
                if (!permissionRepository.existsByName(permissionName)) {
                    Permission permission = Permission.builder()
                            .name(permissionName)
                            .description("Can perform " + permissionName.toLowerCase())
                            .category(category)
                            .build();
                    permissionRepository.save(permission);
                    System.out.println("✅ Added permission: " + permissionName + " (" + category + ")");
                }
            }
        }

        // ======= 3️⃣ Create default roles if not exist =======
        List<String> defaultRoles = Arrays.asList("ADMIN", "SUB_ADMIN", "USER");
        for (String roleName : defaultRoles) {
            roleRepository.findByRoleName(roleName).orElseGet(() -> {
                Role newRole = Role.builder()
                        .roleName(roleName)
                        .description("This is the role which have all authorities")
                        .permissions(new HashSet<>())
                        .build();
                roleRepository.save(newRole);
                System.out.println("✅ Added role: " + roleName);
                return newRole;
            });
        }

        // ======= 4️⃣ Assign permissions to ADMIN role =======
        Role adminRole = roleRepository.findByRoleName("ADMIN").orElseThrow();
        List<Permission> allPermissions = permissionRepository.findAll();
        adminRole.setPermissions(new HashSet<>(allPermissions));
        roleRepository.save(adminRole);
        System.out.println("🔐 Assigned all permissions to ADMIN role");

        // ======= 5️⃣ Create default admin user if not exists =======
        String adminEmail = "admin@example.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .username("admin")
                    .fullName("System Administrator")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("Admin@123"))
                    .status(true)
                    .isActive(true)
                    .isDeleted(false)
                    .build();

            userRepository.save(admin);

            UserRole userRole = UserRole.builder()
                    .user(admin)
                    .role(adminRole)
                    .build();
            userRoleRepository.save(userRole);

            System.out.println("✅ Default admin user created: " + adminEmail);
        } else {
            System.out.println("ℹ️ Admin user already exists, skipping creation.");
        }
    }
   
}
