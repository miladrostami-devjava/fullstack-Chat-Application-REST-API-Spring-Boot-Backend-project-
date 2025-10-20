package com.onlinechat.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatUserRequest {
    private String username;
    private String email;
    private String password;
    private Set<UUID> roleIds;
}
