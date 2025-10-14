package com.onlinechat.repository;


import com.onlinechat.domain.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for notifications.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByReceiver_IdOrderByCreatedAtDesc(UUID receiverId, Pageable pageable);

    Page<Notification> findByRoom_IdOrderByCreatedAtDesc(UUID roomId, Pageable pageable);

    /**
     * Global notifications (not tied to a receiver nor a room) e.g. system-wide announcements.
     */
    @Query("select n from Notification n where n.receiver is null and n.room is null order by n.createdAt desc")
    Page<Notification> findGlobalNotifications(Pageable pageable);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.user.id = :userId")
    void markAllAsRead(@Param("userId") UUID userId);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.read = false")
    long countUnread(@Param("userId") UUID userId);

}
