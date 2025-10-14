package com.onlinechat.domain.dto.websoket;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PresenceDTO {
    private UUID roomId;
    private String username;
    private List<String> onlineUsernames; // یا تعداد و لیست
}