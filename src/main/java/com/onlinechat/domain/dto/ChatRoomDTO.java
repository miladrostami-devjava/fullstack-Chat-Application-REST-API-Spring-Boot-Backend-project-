package com.onlinechat.domain.dto;


import com.onlinechat.domain.model.enums.RoomType;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ChatRoomDTO {
    private UUID id;
    private String name;
    private RoomType type; // ← نوع روم: PUBLIC, PRIVATE, PROTECTED
    private Set<String> participantUsernames;
}
