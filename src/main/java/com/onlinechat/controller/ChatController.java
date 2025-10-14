package com.onlinechat.controller;

import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.service.impl.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * پیام جدید به روم ارسال شود
     */
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageDTO chatMessageDTO, Authentication authentication) {
        UUID senderId = UUID.fromString(authentication.getName());
        chatService.sendMessage(chatMessageDTO.getRoomId(), senderId, chatMessageDTO.getContent());
    }

    /**
     * ثبت حضور کاربر در روم
     */
    @MessageMapping("/chat.register")
    @SendTo("/topic/room/{roomId}")
    public void registerUser(@Payload ChatMessageDTO chatMessageDTO, Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        chatService.registerUserToRoom(chatMessageDTO.getRoomId(), userId);
    }

    /**
     * خروج کاربر از روم
     */
    @MessageMapping("/chat.leave")
    @SendTo("/topic/room/{roomId}")
    public void leaveRoom(@Payload ChatMessageDTO chatMessageDTO, Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        chatService.removeUserFromRoom(chatMessageDTO.getRoomId(), userId);
    }
}
