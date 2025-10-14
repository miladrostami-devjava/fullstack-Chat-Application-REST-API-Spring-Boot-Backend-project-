package com.onlinechat.domain.model;


import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "password_reset_requests")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PasswordResetRequest {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String emailOrPhone;

    @Column(nullable = false)
    private Instant requestAt;
    private String email;
    private String phone;


}
