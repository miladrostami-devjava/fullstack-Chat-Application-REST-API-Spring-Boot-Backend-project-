package com.onlinechat.repository;

import com.onlinechat.domain.model.ChatMessage;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.RoomType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;

/**
 * Repository for chat rooms. Provides find by name, rooms for a user and some aggregated helpers.
 */
@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, UUID> {

    Optional<ChatRoom> findByName(String name);

    /**
     * Find all rooms where a given user participates.
     */
    @Query("select r from ChatRoom r join r.participants p where p.id = :userId")
    List<ChatRoom> findByParticipantId(@Param("userId") UUID userId);

    /**
     * Load room with participants eagerly (useful when showing room details in UI).
     * EntityGraph preferred over fetch join with pageable.
     */
    @EntityGraph(attributePaths = {"participants"})
    Optional<ChatRoom> findWithParticipantsById(UUID id);

    /**
     * Count participants of a room (fast aggregate).
     */
    @Query("select count(p) from ChatRoom r join r.participants p where r.id = :roomId")
    long countParticipants(@Param("roomId") UUID roomId);


    @Query("SELECT r FROM ChatRoom r WHERE r.type = 'PUBLIC'")
    List<ChatRoom> findPublicRooms();

    List<ChatRoom> findByType(RoomType type);

    @Query("""
        SELECT r FROM ChatRoom r
        WHERE r.id IN (
            SELECT m.room.id FROM ChatMessage m
            WHERE m.id NOT IN (
                SELECT n.message.id FROM Notification n WHERE n.user.id = :userId
            )
        )
    """)
    List<ChatRoom> findRoomsWithUnreadMessages(@Param("userId") UUID userId);


    /**
     * Return participants (ChatUser) for a given room id.
     * Useful to fetch full user entities (username, id, etc).
     */
    @Query("select u from ChatUser u join u.rooms r where r.id = :roomId")
    List<ChatUser> findParticipantsByRoomId(@Param("roomId") UUID roomId);

}
