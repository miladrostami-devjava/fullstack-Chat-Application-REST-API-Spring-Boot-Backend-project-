package com.onlinechat.service.impl;

import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.domain.dto.UserSessionDTO;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.UserSession;
import com.onlinechat.domain.model.mapper.UserSessionMapper;
import com.onlinechat.repository.ChatRoomRepository;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.UserSessionRepository;
import com.onlinechat.service.UserService;
import com.onlinechat.service.UserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserSessionServiceImpl implements UserSessionService {

    private final UserSessionRepository sessionRepository;
    private final ChatUserRepository userRepository;
    private final ChatRoomRepository roomRepository;
    private final UserSessionMapper mapper;
    private final UserSessionRepository  userSessionRepository;
    private final UserService userService;
    private static final long ONLINE_THRESHOLD_MINUTES = 5; // کاربر در ۵ دقیقه گذشته آنلاین محسوب می‌شود

    // Threshold: کاربران که بیش از 5 دقیقه غیرفعال بوده‌اند را آفلاین در نظر بگیر
  private final   Instant threshold = Instant.now().minus(Duration.ofMinutes(5));


    // ایجاد یا به‌روزرسانی session
    @PreAuthorize("#userId == principal.id or hasRole('ADMIN')")
    public UserSessionDTO createOrUpdateSession(String sessionId, UUID userId, UUID roomId) {
        ChatUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        ChatRoom room = null;
        if (roomId != null) {
            room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException("Room not found: " + roomId));
        }

        Optional<UserSession> existing = sessionRepository.findBySessionId(sessionId);
        UserSession session;
        if (existing.isPresent()) {
            session = existing.get();
            session.setLastActiveAt(Instant.now());
            session.setUser(user);
            session.setRoom(room);
        } else {
            session = UserSession.builder()
                    .sessionId(sessionId)
                    .user(user)
                    .room(room)
                    .lastActiveAt(Instant.now())
                    .build();
        }

        return mapper.toDTO(sessionRepository.save(session));
    }

    @Override
    @PreAuthorize("#userId == principal.id or hasRole('ADMIN')")
    public void deleteSession(String sessionId) {
        sessionRepository.deleteBySessionId(sessionId);
    }

    @Override
    @PreAuthorize("#userId == principal.id or hasRole('ADMIN')")
    public List<UserSessionDTO> getSessionsByUser(UUID userId) {
        return sessionRepository.findByUser_Id(userId).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserSessionDTO> getSessionsByRoom(UUID roomId) {
        return sessionRepository.findByRoom_Id(roomId).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserSessionDTO> getActiveSessionsSince(Instant since) {
        return sessionRepository.findActiveSince(since).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // پاکسازی session‌های قدیمی
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteInactiveOlderThan(Instant date) {
        sessionRepository.deleteInactiveSessionsOlderThan(date);
    }


    @Override
    public List<String> getOnlineUsernamesByRoom(UUID roomId) {
        // می‌توانیم threshold برای آنلاین بودن درنظر بگیریم، یا فقط active sessions را بگیریم.
        List<UserSessionDTO> sessions = userSessionRepository.findByRoom_Id(roomId)
                .stream()
                .map(UserSessionMapper::toDTOWithStatic)
                .toList();
        return sessions.stream()
                .map(UserSessionDTO::getUserId)
                .map(id -> userService.getById(id).getUsername())
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getOnlineUsernames(UUID roomId) {
        Instant threshold = Instant.now().minusSeconds(ONLINE_THRESHOLD_MINUTES * 60);
        List<UserSessionDTO> sessions;

        if (roomId != null) {
            sessions = sessionRepository.findByRoom_Id(roomId).stream()
                    .filter(s -> s.getLastActiveAt().isAfter(threshold))
                    .map(mapper::toDTO)
                    .toList();
        } else {
            sessions = sessionRepository.findActiveSince(threshold).stream()
                    .map(mapper::toDTO)
                    .toList();
        }

        return sessions.stream()
                .map(UserSessionDTO::getUserId)
                .map(userService::getById)
                .map(UserDTO::getUsername)
                .distinct()
                .toList();
    }


    @Override
    public List<ChatUser> findOfflineParticipants(UUID roomId) {


        // تمام کاربران اتاق
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found: " + roomId));

        List<ChatUser> allParticipants = room.getParticipants(); // فرض بر این‌که در ChatRoom لیست participants داریم

        // کاربران آنلاین در این اتاق
        List<UserSession> activeSessions = userSessionRepository.findByRoom_Id(roomId)
                .stream()
                .filter(s -> s.getLastActiveAt().isAfter(threshold))
                .toList();

        // استخراج ID کاربران آنلاین
        Set<UUID> onlineUserIds = activeSessions.stream()
                .map(s -> s.getUser().getId())
                .collect(Collectors.toSet());

        // کاربران آفلاین = کل کاربران اتاق - کاربران آنلاین
        return allParticipants.stream()
                .filter(user -> !onlineUserIds.contains(user.getId()))
                .toList();
    }



}
