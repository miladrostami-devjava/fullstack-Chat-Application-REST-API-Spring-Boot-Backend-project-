package com.onlinechat.repository;


import com.onlinechat.domain.model.PasswordResetToken;
import com.onlinechat.domain.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PermissionRepository  extends JpaRepository<Permission, UUID> {
}
