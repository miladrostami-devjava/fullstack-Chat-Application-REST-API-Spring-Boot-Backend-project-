package com.onlinechat.security.util;


import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RoleCheckerUtil {

    private final ChatUserRepository chatUserRepository;
    private final RoleRepository roleRepository;

    /**
     * Checks whether the current authenticated user has the SUPER_ADMIN role.
     * Throws AccessDeniedException if the user is not SUPER_ADMIN.
     */
    public void validateSuperAdminAccess() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("User not authenticated");
        }

        String username = auth.getName();
        ChatUser user = chatUserRepository.findByUsername(username)
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found in database"));

        boolean isSuperAdmin = user.getRoles().stream()
                .anyMatch(role -> "SUPER_ADMIN".equalsIgnoreCase(role.getName()));

        if (!isSuperAdmin) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: Only SUPER_ADMIN can perform this action");
        }
    }



    /**
     * ✅ Validate that the current authenticated user has the given role.
     * Example: validateRole("SUPER_ADMIN");
     */
    public void validateRole(String requiredRole) {
        String username = getCurrentAuthenticatedUsername();

        ChatUser user = chatUserRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("User not found in database"));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase(requiredRole));

        if (!hasRole) {
            throw new AccessDeniedException("Access denied: Required role -> " + requiredRole);
        }
    }

    /**
     * ✅ Validate that the current authenticated user has at least one of the given roles.
     * Example: validateAnyRole(List.of("SUPER_ADMIN", "ADMIN", "MANAGER"));
     */
    public void validateAnyRole(List<String> allowedRoles) {
        String username = getCurrentAuthenticatedUsername();

        ChatUser user = chatUserRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("User not found in database"));

        boolean hasAllowedRole = user.getRoles().stream()
                .anyMatch(role -> allowedRoles.stream()
                        .anyMatch(allowed -> allowed.equalsIgnoreCase(role.getName())));

        if (!hasAllowedRole) {
            throw new AccessDeniedException(
                    "Access denied: Required one of roles -> " + String.join(", ", allowedRoles)
            );
        }
    }


    public void validateRoleDirect(String requiredRole) {
        String username = getCurrentAuthenticatedUsername();
        String cleanRole = requiredRole.replace("ROLE_","");
        if (!roleRepository.existsByNameIgnoreCase(cleanRole)){
            throw new IllegalStateException("Role not found in DB : " + cleanRole);
        }

        // جستجو مستقیم در جدول users و join با roles
       // boolean hasRole = chatUserRepository.existsByUsernameAndRoles_NameIgnoreCase(username, requiredRole);
        boolean hasRole = chatUserRepository.existsByUsernameAndRoles_NameIgnoreCase(username,cleanRole);

        if (!hasRole) {
            throw new AccessDeniedException("Access denied: Required role -> " + cleanRole);
        }
    }



    public void validateRoles(Set<String> allowedRoles) {
        String username = getCurrentAuthenticatedUsername();

        boolean hasRole = chatUserRepository.existsByUsernameAndRoles_NameInIgnoreCase(username, allowedRoles);

        if (!hasRole) {
            throw new AccessDeniedException("Access denied: Required roles -> " + allowedRoles);
        }
    }



    /**
     * 🔹 Helper: returns current authenticated username.
     */
    private String getCurrentAuthenticatedUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth.getName() == null) {
            throw new AccessDeniedException("User not authenticated");
        }

        return auth.getName();
    }


}
