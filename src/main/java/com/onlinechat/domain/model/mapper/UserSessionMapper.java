package com.onlinechat.domain.model.mapper;


import com.onlinechat.domain.dto.UserSessionDTO;
import com.onlinechat.domain.model.UserSession;
import org.springframework.stereotype.Component;

@Component
public class UserSessionMapper {

    public UserSessionDTO toDTO(UserSession session) {
        if (session == null) return null;
        return UserSessionDTO.builder()
                .id(session.getId())
                .sessionId(session.getSessionId())
                .userId(session.getUser() != null ? session.getUser().getId() : null)
                .roomId(session.getRoom() != null ? session.getRoom().getId() : null)
                .lastActiveAt(session.getLastActiveAt())
                .build();
    }

    public static UserSessionDTO toDTOWithStatic(UserSession session) {
        if (session == null) return null;
        return UserSessionDTO.builder()
                .id(session.getId())
                .sessionId(session.getSessionId())
                .userId(session.getUser() != null ? session.getUser().getId() : null)
                .roomId(session.getRoom() != null ? session.getRoom().getId() : null)
                .lastActiveAt(session.getLastActiveAt())
                .build();
    }


    public static UserSession toEntity(UserSessionDTO dto) {
        if (dto == null) return null;
        return UserSession.builder()
                .id(dto.getId())
                .sessionId(dto.getSessionId())
                .lastActiveAt(dto.getLastActiveAt())
                // user و room باید توسط Service ست شود
                .build();
    }
}
