package com.onlinechat.controller;


import com.onlinechat.domain.dto.NotificationAckDTO;
import com.onlinechat.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class NotificationWsController {

    private final NotificationService notificationService;

    /**
     * Clients should send to /app/notification/ack with payload NotificationAckDTO
     * Server will mark the notification as delivered.
     */
    @MessageMapping("/notification/ack")
    public void ack(@Payload NotificationAckDTO ack, SimpMessageHeaderAccessor accessor) {
        // principal can be extracted if needed: accessor.getUser()
        // prefer server-side principal check in production
        if (ack == null || ack.getNotificationId() == null) return;

        // if userId not provided, try to get from principal
        java.security.Principal p = accessor.getUser();
        java.util.UUID userId = ack.getUserId();
        if (userId == null && p != null) {
            // if Principal name is username, we should look up userId — but here we expect client to send userId
            // alternatively, you can map principal -> userId via a service
        }

        // mark as delivered (service will validate)
        notificationService.markDelivered(ack.getNotificationId(), userId);
    }
}
