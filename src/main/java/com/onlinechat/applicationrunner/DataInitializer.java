package com.onlinechat.applicationrunner;

import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Permission;
import com.onlinechat.domain.model.Role;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.PermissionRepository;
import com.onlinechat.repository.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final ChatUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           PermissionRepository permissionRepository,
                           ChatUserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        // 1️⃣ ایجاد permissionهای پایه اگر وجود ندارند
        createPermissions();

        // 2️⃣ ایجاد نقش SUPER_ADMIN اگر وجود ندارد
        Role superAdminRole = roleRepository.findByName("SUPER_ADMIN")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("SUPER_ADMIN");
                    role.setDescription("Full access to all features");
                    role.setPermissions(new HashSet<>(permissionRepository.findAll()));
                    return roleRepository.save(role);
                });

        // 3️⃣ ایجاد کاربر SUPER_ADMIN اگر وجود ندارد
        if (!userRepository.existsByUsername("superadmin")) {
            ChatUser superAdmin = new ChatUser();
            superAdmin.setUsername("superadmin");
            superAdmin.setEmail("superadmin@chatapp.com");
            superAdmin.setPassword(passwordEncoder.encode("SuperSecret123!"));
            superAdmin.setRoles(Set.of(superAdminRole));
            userRepository.save(superAdmin);
            System.out.println("SUPER_ADMIN user created successfully");
        }
    }

    private void createPermissions() {
        if (permissionRepository.count() == 0) {
            Permission p1 = new Permission();
            p1.setName("USER_READ");
            p1.setDescription("Read user data");
            Permission p2 = new Permission();
            p2.setName("USER_WRITE");
            p2.setDescription("Modify user data");
            Permission p3 = new Permission();
            p3.setName("ROOM_MANAGE");
            p3.setDescription("Manage chat rooms");
            permissionRepository.saveAll(List.of(p1, p2, p3));
        }
    }
}
