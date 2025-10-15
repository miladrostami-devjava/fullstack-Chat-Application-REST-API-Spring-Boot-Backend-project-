package com.onlinechat.repository;

import com.onlinechat.domain.model.UserSession;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for user WebSocket sessions (session management / presence).
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    Optional<UserSession> findBySessionId(String sessionId);

    List<UserSession> findByUser_Id(UUID userId);

    List<UserSession> findByRoom_Id(UUID roomId);

    @Transactional
    @Modifying
    void deleteBySessionId(String sessionId);

    /**
     * Find sessions active since a specific Instant (useful to determine online users).
     */
    @Query("select us from UserSession us where us.lastActiveAt > :since")
    List<UserSession> findActiveSince(@Param("since") Instant since);

    @Query("SELECT s FROM UserSession s WHERE s.lastActiveAt >= :time")
    List<UserSession> findAllOnlineUsers(@Param("time") Instant time);

    @Modifying
    @Query("DELETE FROM UserSession s WHERE s.lastActiveAt < :date")
    void deleteInactiveSessionsOlderThan(@Param("date") Instant date);


    List<UserSession> findByLastActiveAtBefore(LocalDateTime threshold);


}
