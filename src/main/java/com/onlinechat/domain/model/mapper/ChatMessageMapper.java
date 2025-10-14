package com.onlinechat.domain.model.mapper;

import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.domain.model.ChatMessage;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {

    public ChatMessageDTO toDto(ChatMessage message) {
        if (message == null) return null;

        return ChatMessageDTO.builder()
                .id(message.getId())
                .roomId(message.getRoom() != null ? message.getRoom().getId() : null)
                .senderId(message.getSender() != null ? message.getSender().getId() : null)
                .senderUsername(message.getSender() != null ? message.getSender().getUsername() : null)
                .content(message.getContent())
                .type(message.getType())
                .timestamp(message.getTimestamp())
                .build();
    }

    public ChatMessage fromDto(ChatMessageDTO dto) {
        if (dto == null) return null;

        ChatMessage message = new ChatMessage();
        message.setId(dto.getId());
        message.setContent(dto.getContent());
        message.setType(dto.getType());
        message.setTimestamp(dto.getTimestamp());
        return message;
    }
}
