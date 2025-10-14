package com.onlinechat.repository;


import com.onlinechat.domain.model.PasswordResetRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface PasswordResetRequestRepository extends JpaRepository<PasswordResetRequest, Long> {

    List<PasswordResetRequest> findByEmailOrPhoneAndRequestAtAfter(        String email, String phone, Instant after
    );
}
