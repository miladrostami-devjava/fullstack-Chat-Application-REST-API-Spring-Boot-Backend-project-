package com.onlinechat.domain.dto;

import com.onlinechat.domain.model.enums.RoomType;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ChatRoomDetailsDTO {
    private UUID id;
    private String name;
    private RoomType type;
    private List<UserDTO> participants; // از UserDTO موجود استفاده می‌کنیم
    private long messageCount;
}
