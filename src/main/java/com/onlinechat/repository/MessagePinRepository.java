package com.onlinechat.repository;

import com.onlinechat.domain.model.MessagePin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MessagePinRepository extends JpaRepository<MessagePin, UUID> {

    List<MessagePin> findByMessage_Room_Id(UUID roomId);

    void deleteByMessage_IdAndUser_Id(UUID messageId, UUID userId);
}
