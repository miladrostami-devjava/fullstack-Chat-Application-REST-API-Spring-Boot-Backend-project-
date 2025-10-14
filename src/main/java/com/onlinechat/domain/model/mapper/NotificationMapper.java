package com.onlinechat.domain.model.mapper;


import com.onlinechat.domain.dto.NotificationDTO;
import com.onlinechat.domain.model.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public static NotificationDTO toDTO(Notification notification) {
        if (notification == null) return null;
        return NotificationDTO.builder()
                .id(notification.getId())
                .type(notification.getType())
                .content(notification.getContent())
                .senderId(notification.getSender() != null ? notification.getSender().getId() : null)
                .receiverId(notification.getReceiver() != null ? notification.getReceiver().getId() : null)
                .roomId(notification.getRoom() != null ? notification.getRoom().getId() : null)
                .createdAt(notification.getCreatedAt())
                .build();
    }

    public static Notification toEntity(NotificationDTO dto) {
        if (dto == null) return null;
        return Notification.builder()
                .id(dto.getId())
                .type(dto.getType())
                .content(dto.getContent())
                .createdAt(dto.getCreatedAt())
                // sender, receiver, room باید توسط Service ست شود
                .build();
    }
}
