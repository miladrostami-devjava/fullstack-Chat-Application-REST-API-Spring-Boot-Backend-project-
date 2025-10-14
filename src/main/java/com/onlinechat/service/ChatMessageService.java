package com.onlinechat.service;

import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.domain.dto.MessageReactionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ChatMessageService {

    // ارسال پیام (از REST یا WebSocket)
    ChatMessageDTO sendMessage(ChatMessageDTO dto, String senderUsername);


    // دریافت پیام‌ها با pagination (جدیدترین اول)
    Page<ChatMessageDTO> getMessages(UUID roomId, Pageable pageable);

    // چند پیام اخیر (limit)
    List<ChatMessageDTO> getRecentMessages(UUID roomId, int limit);

    // جستجوی متن در روم
    Page<ChatMessageDTO> searchInRoom(UUID roomId, String term, Pageable pageable);

    // حذف پیام‌های یک روم
    void deleteMessagesByRoom(UUID roomId);

    long countMessagesInRoom(UUID roomId);

    ChatMessageDTO getLastMessageInRoom(UUID roomId);




    // 1️⃣ Edit Message
    ChatMessageDTO editMessage(UUID messageId, String newContent, String editorUsername);

    // 2️⃣ Delete Message
    void deleteMessage(UUID messageId, String requesterUsername, boolean hardDelete);

    // 3️⃣ Thread / Reply
    ChatMessageDTO replyToMessage(UUID parentMessageId, ChatMessageDTO dto, String senderUsername);

    // 4️⃣ Reactions
    void addReaction(UUID messageId, String emoji, String username);
    void removeReaction(UUID messageId, String emoji, String username);
    List<MessageReactionDTO> getReactions(UUID messageId);

    // 5️⃣ Flag / Report (اختیاری)
    void reportMessage(UUID messageId, String reason, String reporterUsername);

    // 6️⃣ Pin / Star پیام‌ها (اختیاری)
    void pinMessage(UUID messageId, String username);
    void unpinMessage(UUID messageId, String username);
    List<ChatMessageDTO> getPinnedMessages(UUID roomId);

}
