package com.onlinechat.repository;

import com.onlinechat.domain.model.PasswordResetToken;
import com.onlinechat.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository  extends JpaRepository<Role, UUID> {
    Optional<Role> findByName(String superAdmin);
    boolean existsByNameIgnoreCase(String name);
}
