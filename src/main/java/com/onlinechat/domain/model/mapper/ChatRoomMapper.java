package com.onlinechat.domain.model.mapper;

import com.onlinechat.domain.dto.ChatRoomDTO;
import com.onlinechat.domain.dto.ChatRoomDetailsDTO;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ChatRoomMapper {

    private final UserMapper userMapper;


    public ChatRoomDTO toDto(ChatRoom room) {
        if (room == null) return null;
        return ChatRoomDTO.builder()
                .id(room.getId())
                .name(room.getName())
                .type(room.getType())
                .participantUsernames(
                        room.getParticipants() != null
                                ? room.getParticipants().stream()
                                .map(ChatUser::getUsername)
                                .collect(Collectors.toSet())
                                : Set.of()
                )
                .build();
    }

    public ChatRoomDetailsDTO toDetailsDto(ChatRoom room) {
        if (room == null) return null;

        return ChatRoomDetailsDTO.builder()
                .id(room.getId())
                .name(room.getName())
                .type(room.getType())
                .participants(
                        room.getParticipants() == null ? null :
                                room.getParticipants().stream()
                                        .map(userMapper::toDto) // instance method, works fine now
                                        .collect(Collectors.toList())
                )
                .messageCount(
                        room.getMessages() == null ? 0L : room.getMessages().size()
                )
                .build();
    }

}
