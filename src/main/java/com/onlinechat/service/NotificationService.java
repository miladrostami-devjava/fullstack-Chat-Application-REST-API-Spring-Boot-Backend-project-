package com.onlinechat.service;

import com.onlinechat.domain.dto.NotificationDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    NotificationDTO sendNotification(NotificationDTO dto);

    List<NotificationDTO> getNotificationsForUser(UUID userId, Pageable pageable);

    List<NotificationDTO> getNotificationsForRoom(UUID roomId, Pageable pageable);

    List<NotificationDTO> getGlobalNotifications(Pageable pageable);

    void markAllAsRead(UUID userId);

    long countUnread(UUID userId);





    // NEW: mark a single notification as delivered (ACK from client)
    void markDelivered(UUID notificationId, UUID userId);

    // NEW: send a WS-only notification (helper) — can be used internally
    void sendRealtime(NotificationDTO dto);



}
