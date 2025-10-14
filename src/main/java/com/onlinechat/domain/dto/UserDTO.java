package com.onlinechat.domain.dto;


import com.onlinechat.domain.model.enums.Role;
import com.onlinechat.domain.model.enums.UserStatus;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserDTO {
    private UUID id;
    private String username;
    private Role role;
    private UserStatus status;
}
