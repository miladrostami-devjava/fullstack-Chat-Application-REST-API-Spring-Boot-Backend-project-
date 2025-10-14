package com.onlinechat.domain.dto;


import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AuthResponseDTO {
    private String username;
    private String token;
}
