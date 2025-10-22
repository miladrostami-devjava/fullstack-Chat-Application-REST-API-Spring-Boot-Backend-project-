package com.onlinechat.applicationrunner;

import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Permission;
import com.onlinechat.domain.model.Role;
import com.onlinechat.domain.model.enums.UserStatus;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.PermissionRepository;
import com.onlinechat.repository.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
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
        // ... داخل متد run، بعد از ساختن superAdminRole:
        if (!userRepository.existsByUsername("superadmin")) {
            ChatUser superAdmin = ChatUser.builder()
                    .username("superadmin") // username متعلق به superadmin
                    .email("superadmin@chatapp.com") // ایمیل اختصاصی superadmin
                    .password(passwordEncoder.encode("SuperSecret123!")) // رمز هش‌شده برای superadmin
                    .phoneNumber("+10000000000") // شماره‌ی تماس اختصاصی superadmin (باید یکتا باشد)
                    .firstName("System") // نام اول: مشخص می‌کند این رکورد مربوط به superadmin است
                    .lastName("Administrator") // نام خانوادگی: نمایش‌دهنده نقش superadmin
                    .dateOfBirth(LocalDate.of(1992, 5, 4)) // تاریخ تولد نمونه مرتبط با superadmin
                    .gender("NotSpecified") // جنسیت برای superadmin
                    .nationality("Global") // ملیت: نشان‌دهنده حساب سیستمی superadmin
                    .country("Global") // کشور: اشاره به حساب سطح سیستمی superadmin
                    .city("SystemCity")
                    .state("SystemState")
                    .postalCode("00000")
                    .addressLine1("SuperAdmin Headquarters") // آدرس مرتبط با superadmin
                    .addressLine2("Managed by System")
                    .profileImageUrl("https://example.com/images/superadmin.png") // عکس پروفایل پیش‌فرض superadmin
                    .biography("Super administrator account. Do not remove. This account owns all system-level permissions.") // بایو که اشاره به superadmin دارد
                    .jobTitle("System Super Administrator") // عنوان شغلی: superadmin
                    .company("OnlineChat System")
                    .website("https://admin.onlinechat.example")
                    .socialFacebook("https://facebook.com/superadmin")
                    .socialTwitter("https://twitter.com/superadmin")
                    .socialLinkedIn("https://linkedin.com/in/superadmin")
                    .socialInstagram("https://instagram.com/superadmin")
                    .language("en")
                    .timezone("UTC")
                    .status(UserStatus.ONLINE) // وضعیت: فعال برای superadmin
                    .lastActiveAt(Instant.now()) // زمان آخرین فعالیت به عنوان حال حاضر برای superadmin
                   // .roles(Set.of(superAdminRole)) // نقش SUPER_ADMIN متصل به کاربر
                    .build();
// اگر roles نال بود، مقداردهی کن
            if (superAdmin.getRoles() == null) {
                superAdmin.setRoles(new HashSet<>());
            }
            // اضافه کردن نقش با متد کمکی برای دوطرفه کردن ارتباط
            superAdmin.addRole(superAdminRole);
          //  userRepository.save(superAdmin);
            userRepository.saveAndFlush(superAdmin);
            System.out.println("SUPER_ADMIN user created successfully with full profile");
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
