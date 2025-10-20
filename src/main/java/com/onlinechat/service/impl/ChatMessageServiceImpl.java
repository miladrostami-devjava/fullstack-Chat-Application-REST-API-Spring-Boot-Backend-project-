package com.onlinechat.service.impl;

import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.domain.dto.MessageReactionDTO;
import com.onlinechat.domain.model.*;
import com.onlinechat.domain.model.enums.MessageType;
import com.onlinechat.domain.model.enums.Role;
import com.onlinechat.domain.model.mapper.ChatMessageMapper;
import com.onlinechat.exception.ResourceNotFoundException;
import com.onlinechat.repository.*;
import com.onlinechat.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatRoomRepository roomRepository;
    private final ChatUserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageMapper mapper;
    private final MessageReactionRepository reactionRepository;
    private final MessagePinRepository pinRepository;
    private final MessageReportRepository reportRepository;

    @Override
    @PreAuthorize("@chatRoomService.isParticipant(#dto.roomId, principal.username) or hasRole('ADMIN')")
    public ChatMessageDTO sendMessage(ChatMessageDTO dto, String senderUsername) {
        // 1. پیدا کردن فرستنده و روم
        ChatUser sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found: " + senderUsername));

        ChatRoom room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + dto.getRoomId()));

        // 2. ساخت و ذخیره پیام
        ChatMessage message = ChatMessage.builder()
                .room(room)
                .sender(sender)
                .content(dto.getContent())
                .type(dto.getType() == null ? MessageType.CHAT : dto.getType())
                .timestamp(dto.getTimestamp() == null ? Instant.now() : dto.getTimestamp())
                .systemMessage(false)
                .build();

        message = messageRepository.save(message);

        // 3. ساخت Notification برای سایر اعضا (اختیاری و حرفه‌ای)
        if (room.getParticipants() != null) {
            ChatMessage finalMessage = message;
            room.getParticipants().stream()
                    .filter(u -> !u.getId().equals(sender.getId()))
                    .forEach(u -> {
                        Notification n = new Notification();
                        n.setUser(u);
                        n.setMessage(finalMessage); // رابطه به پیام
                        n.setContent("New message from " + sender.getUsername() + " in " + room.getName());
                        n.setCreatedAt(Instant.now());
                        n.setRead(false);
                        notificationRepository.save(n);
                    });
        }

        // 4. انتشار پیام به subscribers (بر اساس DTO)
        ChatMessageDTO out = mapper.toDto(message);
        messagingTemplate.convertAndSend("/topic/room/" + room.getId(), out);

        return out;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal.username) or hasRole('ADMIN')")
    public Page<ChatMessageDTO> getMessages(UUID roomId, Pageable pageable) {
        Page<ChatMessage> p = messageRepository.findByRoom_IdOrderByTimestampDesc(roomId, pageable);
        return p.map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getRecentMessages(UUID roomId, int limit) {
        Pageable p = PageRequest.of(0, limit, Sort.by("timestamp").descending());
        return messageRepository.findByRoom_IdOrderByTimestampDesc(roomId, p).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    // helper: use repository method with pageable - create method in repo with same signature:
    private List<ChatMessage> findByRoom_IdOrderByTimestampDesc(UUID roomId, Pageable pageable) {
        Page<ChatMessage> p = messageRepository.findByRoom_IdOrderByTimestampDesc(roomId, pageable);
        return p.getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatMessageDTO> searchInRoom(UUID roomId, String term, Pageable pageable) {
        Page<ChatMessage> p = messageRepository.searchInRoom(roomId, term, pageable);
        return p.map(mapper::toDto);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or @chatRoomService.isOwner(#roomId, principal.username)")
    public void deleteMessagesByRoom(UUID roomId) {
        messageRepository.deleteByRoomId(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countMessagesInRoom(UUID roomId) {
        return messageRepository.countByRoom_Id(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public ChatMessageDTO getLastMessageInRoom(UUID roomId) {
        ChatMessage last = messageRepository.findFirstByRoom_IdOrderByTimestampDesc(roomId);
        return last == null ? null : mapper.toDto(last);
    }


    @Override
    @Transactional
    public ChatMessageDTO editMessage(UUID messageId, String newContent, String editorUsername) {
        ChatMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));

        if (!message.getSender().getUsername().equals(editorUsername) && !isAdmin(editorUsername)) {
            throw new AccessDeniedException("Not allowed to edit this message");
        }

        message.setContent(newContent);
        message.setEditedAt(Instant.now());
        messageRepository.save(message);

        return mapper.toDto(message);
    }

    @Override
    @Transactional
    public void deleteMessage(UUID messageId, String requesterUsername, boolean hardDelete) {
        ChatMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));

        if (!message.getSender().getUsername().equals(requesterUsername) && !isAdmin(requesterUsername)) {
            throw new AccessDeniedException("Not allowed to delete this message");
        }

        if (hardDelete) {
            reactionRepository.deleteByMessageId(messageId); // حذف ری‌اکشن‌ها
            messageRepository.delete(message);
        } else {
            message.setContent("Deleted");
            messageRepository.save(message);
        }
    }

/*
    private boolean isAdmin(String username) {
        return userRepository.findByUsername(username)
                .map(user -> "ADMIN".equalsIgnoreCase(user.getRole().getName()))
                .orElse(false);
    }*/



/*
    private boolean isAdmin(String username) {
        return userRepository.findByUsername(username)
                .map(user -> user.getRole() == Role.ADMIN)
                .orElse(false);
    }
*/

    private boolean isAdmin(String username) {
        return userRepository.findByUsername(username)
                .map(user -> user.getRoles().stream()
                        .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName())))
                .orElse(false);
    }

    //برای هر نقش دلخواه
    private boolean hasRole(String username, String roleName) {
        return userRepository.findByUsername(username)
                .map(user -> user.getRoles().stream()
                        .anyMatch(role -> roleName.equalsIgnoreCase(role.getName())))
                .orElse(false);
    }




    @Override
    @Transactional
    public ChatMessageDTO replyToMessage(UUID parentMessageId, ChatMessageDTO dto, String senderUsername) {
        ChatMessage parent = messageRepository.findById(parentMessageId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent message not found: " + parentMessageId));

        ChatMessage reply = mapper.fromDto(dto);
        reply.setRoom(parent.getRoom());
        reply.setParentMessage(parent);
        reply.setSender(userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + senderUsername)));
        reply.setTimestamp(Instant.now());

        messageRepository.save(reply);
        return mapper.toDto(reply);
    }


    @Override
    @Transactional
    public void addReaction(UUID messageId, String emoji, String username) {
        ChatMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));

        ChatUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (reactionRepository.findByMessage_Id(messageId).stream()
                .anyMatch(r -> r.getUser().equals(user) && r.getEmoji().equals(emoji))) return;

        MessageReaction reaction = MessageReaction.builder()
                .message(message)
                .user(user)
                .emoji(emoji)
                .timestamp(Instant.now())
                .build();

        reactionRepository.save(reaction);
    }

    @Override
    @Transactional
    public void removeReaction(UUID messageId, String emoji, String username) {
        ChatUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        reactionRepository.deleteByMessageAndUserAndEmoji(messageId, user.getId(), emoji);
    }

    @Override
    public List<MessageReactionDTO> getReactions(UUID messageId) {
        return reactionRepository.findByMessage_Id(messageId)
                .stream()
                .map(MessageReactionDTO::fromEntity)
                .collect(Collectors.toList());
    }






    @Override
    @Transactional
    public void reportMessage(UUID messageId, String reason, String reporterUsername) {
        ChatMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));

        ChatUser reporter = userRepository.findByUsername(reporterUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + reporterUsername));

        MessageReport report = MessageReport.builder()
                .message(message)
                .reporter(reporter)
                .reason(reason)
                .reportedAt(Instant.now())
                .build();

        reportRepository.save(report);
    }

    @Override
    @Transactional
    public void pinMessage(UUID messageId, String username) {
        ChatMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));

        ChatUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean alreadyPinned = pinRepository.findByMessage_Room_Id(message.getRoom().getId()).stream()
                .anyMatch(p -> p.getMessage().equals(message) && p.getUser().equals(user));
        if (alreadyPinned) return;

        MessagePin pin = MessagePin.builder()
                .message(message)
                .user(user)
                .pinnedAt(Instant.now())
                .build();

        pinRepository.save(pin);
    }
    @Override
    @Transactional
    public void unpinMessage(UUID messageId, String username) {
        ChatUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        pinRepository.deleteByMessage_IdAndUser_Id(messageId, user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getPinnedMessages(UUID roomId) {
        return pinRepository.findByMessage_Room_Id(roomId).stream()
                .map(p -> mapper.toDto(p.getMessage()))
                .collect(Collectors.toList());
    }



}
