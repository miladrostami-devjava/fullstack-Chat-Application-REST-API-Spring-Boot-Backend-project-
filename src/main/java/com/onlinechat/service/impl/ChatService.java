package com.onlinechat.service.impl;


import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.domain.model.ChatMessage;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Notification;
import com.onlinechat.domain.model.enums.MessageType;
import com.onlinechat.repository.ChatMessageRepository;
import com.onlinechat.repository.ChatRoomRepository;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatUserRepository userRepository;
    private final ChatRoomRepository roomRepository;
    private final ChatMessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    private final NotificationRepository notificationRepository;

    @Transactional
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal.id) or hasRole('ADMIN')")
    public ChatMessage sendMessage(UUID roomId, UUID senderId, String content) {
        ChatUser sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        ChatMessage message = ChatMessage.builder()
                .content(content)
                .sender(sender)
                .room(room)
                .type(MessageType.CHAT)
                .timestamp(Instant.now())
                .build();

        messageRepository.save(message);

        // 🔹 ایجاد Notification برای سایر اعضا
        room.getParticipants().stream()
                .filter(u -> !u.getId().equals(senderId))
                .forEach(u -> {
                    var notification = new Notification();
                    notification.setUser(u);
notification.setMessage(message);
                    notification.setContent("New message from " + sender.getUsername() + " in " + room.getName());
                    notification.setCreatedAt(Instant.now());
                    notification.setRead(false);
                    notificationRepository.save(notification);
                });

        // 🔹 انتشار پیام از طریق WebSocket
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);

        return message;
    }






    /**
     * ارسال پیام به روم مشخص
     */
    @Transactional
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal.id) or hasRole('ADMIN')")
    public ChatMessage sendMessageToRoom(UUID roomId, UUID senderId, String content) {
        ChatUser sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        ChatMessage message = ChatMessage.builder()
                .content(content)
                .sender(sender)
                .room(room)
                .type(MessageType.CHAT)
                .timestamp(Instant.now())
                .build();

        messageRepository.save(message);

        // انتشار پیام به subscribers روم
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);

        return message;
    }

    /**
     * ثبت حضور کاربر در روم
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @chatRoomService.isOwner(#roomId, principal.id)")
    public void registerUserToRoom(UUID roomId, UUID userId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        ChatUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        room.getParticipants().add(user);
        roomRepository.save(room);

        // اطلاع‌رسانی ورود کاربر
        ChatMessage joinMessage = ChatMessage.builder()
                .type(MessageType.JOIN)
                .sender(user)
                .room(room)
                .content(user.getUsername() + " joined the room")
                .timestamp(Instant.now())
                .build();

        messagingTemplate.convertAndSend("/topic/room/" + roomId, joinMessage);
    }

    /**
     * ثبت خروج کاربر از روم
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @chatRoomService.isOwner(#roomId, principal.id)")
    public void removeUserFromRoom(UUID roomId, UUID userId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        ChatUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        room.getParticipants().remove(user);
        roomRepository.save(room);

        // اطلاع‌رسانی خروج کاربر
        ChatMessage leaveMessage = ChatMessage.builder()
                .type(MessageType.LEAVE)
                .sender(user)
                .room(room)
                .content(user.getUsername() + " left the room")
                .timestamp(Instant.now())
                .build();

        messagingTemplate.convertAndSend("/topic/room/" + roomId, leaveMessage);
    }

    /**
     * دریافت پیام‌های اخیر روم
     */
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal.id) or hasRole('ADMIN')")
    public Iterable<ChatMessage> getRecentMessages(UUID roomId, int limit) {
        return messageRepository.findLatestMessages(roomId, Pageable.ofSize(limit));
    }
}
