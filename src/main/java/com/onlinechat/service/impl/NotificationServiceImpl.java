package com.onlinechat.service.impl;

import com.onlinechat.domain.dto.NotificationAckDTO;
import com.onlinechat.domain.dto.NotificationDTO;
import com.onlinechat.domain.dto.websoket.NotificationWSDTO;
import com.onlinechat.domain.model.ChatMessage;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Notification;
import com.onlinechat.domain.model.mapper.NotificationMapper;
import com.onlinechat.exception.ResourceNotFoundException;
import com.onlinechat.repository.ChatMessageRepository;
import com.onlinechat.repository.ChatRoomRepository;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.NotificationRepository;
import com.onlinechat.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final ChatUserRepository userRepository;
    private final ChatRoomRepository roomRepository;
    private final ChatMessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;


    @Override
    @Transactional
    @PreAuthorize("#dto.senderId == principal.id or hasRole('ADMIN')")
    public NotificationDTO sendNotification(NotificationDTO dto) {
        Notification notification = NotificationMapper.toEntity(dto);

        if (dto.getSenderId() != null) {
            ChatUser sender = userRepository.findById(dto.getSenderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sender not found: " + dto.getSenderId()));
            notification.setSender(sender);
        }

        if (dto.getReceiverId() != null) {
            ChatUser receiver = userRepository.findById(dto.getReceiverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Receiver not found: " + dto.getReceiverId()));
            notification.setReceiver(receiver);
        }

        if (dto.getRoomId() != null) {
            ChatRoom room = roomRepository.findById(dto.getRoomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + dto.getRoomId()));
            notification.setRoom(room);
        }

        if (dto.getId() != null && dto.getMessageId() != null) {
            ChatMessage message = messageRepository.findById(dto.getMessageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + dto.getMessageId()));
            notification.setMessage(message);
        }

        notification.setCreatedAt(Instant.now());
        Notification saved = notificationRepository.save(notification);
        return NotificationMapper.toDTO(saved);
    }



    @Override
    @PreAuthorize("#userId == principal.id")
    public List<NotificationDTO> getNotificationsForUser(UUID userId, Pageable pageable) {
        return notificationRepository.findByReceiver_IdOrderByCreatedAtDesc(userId, pageable)
                .stream()
                .map(NotificationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal.username) or hasRole('ADMIN')")
    public List<NotificationDTO> getNotificationsForRoom(UUID roomId, org.springframework.data.domain.Pageable pageable) {
        return notificationRepository.findByRoom_IdOrderByCreatedAtDesc(roomId, pageable)
                .stream()
                .map(NotificationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationDTO> getGlobalNotifications(org.springframework.data.domain.Pageable pageable) {
        return notificationRepository.findGlobalNotifications(pageable)
                .stream()
                .map(NotificationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @PreAuthorize("#userId == principal.id")
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Override
    public long countUnread(UUID userId) {
        return notificationRepository.countUnread(userId);
    }

    // NEW: mark one notification delivered (ACKs from clients)
    @Override
    @Transactional
    public void markDelivered(UUID notificationId, UUID userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));
        // optionally verify userId matches n.getUser() or receiver
        if (n.getUser() != null && !n.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User mismatch");
        }
        n.setDelivered(true);
        notificationRepository.save(n);
    }




    // NEW helper: send realtime WS notification
    @Override
    public void sendRealtime(NotificationDTO dto) {
        NotificationWSDTO ws = NotificationWSDTO.builder()
                .id(dto.getId())
                .type(dto.getType())
                .content(dto.getContent())
                .roomId(dto.getRoomId())
                .messageId(dto.getMessageId())
                .createdAt(dto.getCreatedAt())
                .build();

        // If notification is targeted to a user (receiver) — send to user topic
        if (dto.getReceiverId() != null) {
            messagingTemplate.convertAndSend("/topic/user/" + dto.getReceiverId(), ws);
            return;
        }

        // If targeted to a room
        if (dto.getRoomId() != null) {
            messagingTemplate.convertAndSend("/topic/room/" + dto.getRoomId(), ws);
            return;
        }

        // Fallback: global topic
        messagingTemplate.convertAndSend("/topic/global", ws);
    }



}

