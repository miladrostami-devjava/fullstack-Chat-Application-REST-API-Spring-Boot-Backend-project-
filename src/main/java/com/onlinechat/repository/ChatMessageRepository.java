package com.onlinechat.repository;


import com.onlinechat.domain.model.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;

/**
 * Repository for messages.
 * Important: message queries are performance-sensitive (pagination, ordering, text search).
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    /**
     * Page messages by room ordered by timestamp desc.
     * EntityGraph loads sender to avoid N+1 when rendering message list.
     * Use pageable for lazy loading (infinite scroll / load more).
     */
    @EntityGraph(attributePaths = {"sender"})
    Page<ChatMessage> findByRoom_IdOrderByTimestampDesc(UUID roomId, Pageable pageable);

    /**
     * Convenience - top N messages (no pageable); useful for initial load if N small.
     */
    List<ChatMessage> findTop50ByRoom_IdOrderByTimestampDesc(UUID roomId);

    /**
     * Count messages in a room (quick statistic).
     */
    long countByRoom_Id(UUID roomId);

    /**
     * Search using LIKE (portable JPQL)
     */
    @Query("select m from ChatMessage m where m.room.id = :roomId " +
            "and lower(m.content) like lower(concat('%', :term, '%')) " +
            "order by m.timestamp desc")
    Page<ChatMessage> searchInRoom(@Param("roomId") UUID roomId, @Param("term") String term, Pageable pageable);

    /**
     * Example of a native full-text search using PostgreSQL tsvector.
     * NOTE: requires a GIN index on to_tsvector('english', content) to be fast.
     * This returns a List — if you need pageable full-text search, provide a countQuery and return Page<>
     */
    @Query(value = "SELECT * FROM chat_messages " +
            "WHERE room_id = :roomId AND to_tsvector('english', content) @@ plainto_tsquery('english', :term) " +
            "ORDER BY ts_rank(to_tsvector('english', content), plainto_tsquery('english', :term)) DESC " +
            "LIMIT :limit",
            nativeQuery = true)
    List<ChatMessage> fullTextSearchInRoom(@Param("roomId") UUID roomId, @Param("term") String term, @Param("limit") int limit);

    /**
     * Find messages in a time range for analytics or export.
     */
    List<ChatMessage> findByRoom_IdAndTimestampBetweenOrderByTimestampAsc(UUID roomId, Instant from, Instant to);



    @Modifying
    @Query("DELETE FROM ChatMessage m WHERE m.room.id = :roomId")
    void deleteByRoomId(@Param("roomId") UUID roomId);

    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.sender.id = :userId")
    long countMessagesByUser(@Param("userId") UUID userId);

    @Query("""
        SELECT m FROM ChatMessage m
        WHERE m.room.id = :roomId
        ORDER BY m.timestamp DESC
        LIMIT 1
    """)
    ChatMessage findFirstByRoom_IdOrderByTimestampDesc(@Param("roomId") UUID roomId);

    List<ChatMessage> findTop5ByRoomIdOrderByTimestampDesc(UUID roomId);

    @Query("SELECT m FROM ChatMessage m WHERE m.room.id = :roomId ORDER BY m.timestamp DESC")
    List<ChatMessage> findLatestMessages(@Param("roomId") UUID roomId, Pageable pageable);


    @Query(value = "SELECT * FROM chat_message WHERE room_id = :roomId ORDER BY timestamp DESC LIMIT :limit", nativeQuery = true)
    List<ChatMessage> findTopMessages(@Param("roomId") UUID roomId, @Param("limit") int limit);


}
