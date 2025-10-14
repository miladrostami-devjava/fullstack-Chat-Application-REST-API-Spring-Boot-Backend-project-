package com.onlinechat.repository;

import com.onlinechat.domain.model.MessageReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface MessageReactionRepository extends JpaRepository<MessageReaction, UUID> {

    List<MessageReaction> findByMessage_Id(UUID messageId);

    @Transactional
    @Modifying
    @Query("delete from MessageReaction r where r.message.id = :messageId")
    void deleteByMessageId(@Param("messageId") UUID messageId);

    @Transactional
    @Modifying
    @Query("delete from MessageReaction r where r.message.id = :messageId and r.user.id = :userId and r.emoji = :emoji")
    void deleteByMessageAndUserAndEmoji(@Param("messageId") UUID messageId,
                                        @Param("userId") UUID userId,
                                        @Param("emoji") String emoji);
}
