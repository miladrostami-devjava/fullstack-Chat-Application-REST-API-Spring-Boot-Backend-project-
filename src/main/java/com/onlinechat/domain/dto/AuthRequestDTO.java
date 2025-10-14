package com.onlinechat.domain.dto;


import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AuthRequestDTO {
    private String username;
    private String password;
}
