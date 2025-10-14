package com.onlinechat.repository;

import com.onlinechat.domain.model.Attachment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for attachments (file metadata). Actual file storage typically on filesystem or S3.
 */
@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {

    List<Attachment> findByChatMessage_Id(UUID messageId);

    @Transactional
    @Modifying
    @Query("delete from Attachment a where a.chatMessage.id = :messageId")
    void deleteByChatMessageId(@Param("messageId") UUID messageId);

    @Query("SELECT a FROM Attachment a WHERE a.room.id = :roomId AND a.mimeType LIKE 'image/%'")
    List<Attachment> findImagesByRoom(@Param("roomId") UUID roomId);

    @Query("SELECT a FROM Attachment a WHERE a.mimeType = :mimeType")
    List<Attachment> findByType(@Param("mimeType") String mimeType);

}
