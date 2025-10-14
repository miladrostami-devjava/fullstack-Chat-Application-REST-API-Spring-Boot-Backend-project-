package com.onlinechat.service;

import com.onlinechat.domain.dto.UserSessionDTO;
import com.onlinechat.domain.model.ChatUser;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UserSessionService {

    UserSessionDTO createOrUpdateSession(String sessionId, UUID userId, UUID roomId);

    void deleteSession(String sessionId);

    List<UserSessionDTO> getSessionsByUser(UUID userId);

    List<UserSessionDTO> getSessionsByRoom(UUID roomId);

    List<UserSessionDTO> getActiveSessionsSince(Instant since);

    void deleteInactiveOlderThan(Instant date);
    List<String> getOnlineUsernamesByRoom(UUID roomId);


    List<String> getOnlineUsernames(UUID roomId);
    List<ChatUser> findOfflineParticipants(UUID roomId);

}
