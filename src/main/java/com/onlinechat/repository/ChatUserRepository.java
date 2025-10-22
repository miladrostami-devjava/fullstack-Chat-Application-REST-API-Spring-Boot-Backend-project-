package com.onlinechat.repository;

import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Repository for ChatUser entity.
 * Includes typical lookups (by username/email) and some search helpers used by UI (search, paging, filtering by status).
 */
@Repository
public interface ChatUserRepository extends JpaRepository<ChatUser, UUID> {

    boolean existsByUsernameAndRoles_NameIgnoreCase(String username, String roleName);
    boolean existsByUsernameAndRoles_NameInIgnoreCase(String username, Set<String> roleNames);



    Optional<ChatUser> findByUsername(String username);

    Optional<ChatUser> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /**
     * Get users by status (e.g. ONLINE) with paging.
     */
    Page<ChatUser> findByStatus(UserStatus status, Pageable pageable);

    /**
     * Simple case-insensitive search on username or email.
     * Good for "search users" autocomplete in frontend.
     */
    @Query("select u from ChatUser u " +
            "where lower(u.username) like lower(concat('%', :q, '%')) " +
            "or lower(u.email) like lower(concat('%', :q, '%'))")
    Page<ChatUser> searchByUsernameOrEmail(@Param("q") String q, Pageable pageable);

    /**
     * List users that are participants of a given room.
     */
    @Query("select u from ChatUser u join u.rooms r where r.id = :roomId")
    List<ChatUser> findByRoomId(@Param("roomId") UUID roomId);


    @Query("SELECT u FROM ChatUser u WHERE u.lastActiveAt >= :time")
    List<ChatUser> findActiveUsersSince(@Param("time") Instant time);

    @Query(value = """
        SELECT u.*
        FROM chat_user u
        JOIN chat_message m ON m.sender_id = u.id
        GROUP BY u.id
        ORDER BY COUNT(m.id) DESC
        LIMIT 10
    """, nativeQuery = true)
    List<ChatUser> findTopActiveUsersByMessageCount();

    @Modifying
    @Query("UPDATE ChatUser u SET u.status = :status WHERE u.id = :id")
    void updateUserStatus(@Param("id") UUID id, @Param("status") UserStatus status);

    Optional<ChatUser> findByPhoneNumber(String emailOrPhone);
}
