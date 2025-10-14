package com.onlinechat.service.impl;

import com.onlinechat.domain.dto.*;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.MessageType;
import com.onlinechat.domain.model.enums.RoomType;
import com.onlinechat.domain.model.mapper.ChatRoomMapper;
import com.onlinechat.exception.ConflictException;
import com.onlinechat.exception.ResourceNotFoundException;
import com.onlinechat.repository.*;
import com.onlinechat.service.ChatMessageService;
import com.onlinechat.service.ChatRoomService;
import com.onlinechat.service.UserService;
import com.onlinechat.service.UserSessionService;
import com.onlinechat.service.publish.RoomEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatRoomServiceImpl implements ChatRoomService {

    private final ChatRoomRepository roomRepository;
    private final ChatUserRepository userRepository;
    private final @Lazy ChatMessageService chatMessageService; // برای ساخت پیام JOIN/LEAVE و ارسال از طریق service
    private final ChatRoomMapper mapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatRoomMapper chatRoomMapper;
    private final ChatRoomRepository chatRoomRepository;
    private final @Lazy UserService userService;
    private final UserSessionService userSessionService;
    private final RoomEventPublisher roomEventPublisher;


    // در آینده می‌تونی اینو با Redis یا WebSocketSessionRegistry تقویت کنی
    private final Set<String> onlineUsers = new HashSet<>();

    @Override
    @PreAuthorize("isAuthenticated()")
    public ChatRoomDTO createRoom(CreateRoomDTO dto, String creatorUsername) {
        if (roomRepository.findByName(dto.getName()).isPresent()) {
            throw new ConflictException("Room name already exists");
        }

        ChatRoom room = ChatRoom.builder()
                .name(dto.getName())
                .type(dto.getType() == null ? RoomType.PUBLIC : dto.getType())
                .build();

        // اگر creatorUsername فراخوانده شده است، او را به عنوان اولین عضو اضافه کن
        if (creatorUsername != null) {
            userRepository.findByUsername(creatorUsername).ifPresent(u -> room.getParticipants().add(u));
        }

        ChatRoom saved = roomRepository.save(room);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ChatRoomDetailsDTO getRoomDetails(UUID roomId) {
        ChatRoom room = roomRepository.findWithParticipantsById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomId));
        return mapper.toDetailsDto(room);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChatRoomDTO> listRooms(Pageable pageable) {
        Page<ChatRoom> page = roomRepository.findAll(pageable);
        return page.map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatRoomDTO> findPublicRooms() {
        return roomRepository.findPublicRooms()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }



    @Override
    @PreAuthorize("isAuthenticated()")
    public void joinRoom(UUID roomId, String username) {
        ChatRoom room = roomRepository.findWithParticipantsById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomId));
        ChatUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // اگر قبلاً عضو نبوده اضافه کن
        if (room.getParticipants().stream().noneMatch(u -> u.getId().equals(user.getId()))) {
            room.getParticipants().add(user);
            // دوطرفه نگه دار (اختیاری، بهتر است برای consistency)
            user.getRooms().add(room);
            roomRepository.save(room);
        }

        // تولید یک پیام JOIN از طریق chatMessageService (که خودش پیام را ذخیره و publish می‌کند)
        ChatMessageDTO joinDto = ChatMessageDTO.builder()
                .roomId(room.getId())
                .content(user.getUsername() + " joined the room")
                .type(MessageType.JOIN)
                .timestamp(Instant.now())
                .build();

        // از username به عنوان sender استفاده می‌کنیم
        //chatMessageService.sendMessage(joinDto, user.getUsername());
        roomEventPublisher.publishJoin(room.getId(), user.getUsername());

    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public void leaveRoom(UUID roomId, String username) {
        ChatRoom room = roomRepository.findWithParticipantsById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomId));
        ChatUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean removed = room.getParticipants().removeIf(u -> u.getId().equals(user.getId()));
        if (removed) {
            user.getRooms().removeIf(r -> r.getId().equals(room.getId()));
            roomRepository.save(room);

            ChatMessageDTO leaveDto = ChatMessageDTO.builder()
                    .roomId(room.getId())
                    .content(user.getUsername() + " left the room")
                    .type(MessageType.LEAVE)
                    .timestamp(Instant.now())
                    .build();
           // chatMessageService.sendMessage(leaveDto, user.getUsername());
            roomEventPublisher.publishLeave(room.getId(), user.getUsername());

        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countParticipants(UUID roomId) {
        return roomRepository.countParticipants(roomId);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or @chatRoomService.isOwner(#roomId, principal.username)")
    public void deleteRoom(UUID roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Room not found: " + roomId);
        }
        // حذف cascade پیام‌ها به خاطر cascade = ALL در تعریف entity انجام می‌شود
        roomRepository.deleteById(roomId);

        // اطلاع‌رسانی عمومی (اختیاری): publish به topic عمومی
        messagingTemplate.convertAndSend("/topic/rooms", "room_deleted:" + roomId.toString());
    }


    @Override
    public List<ChatRoomDTO> getRoomsForUserByUserId(UUID userId) {
        List<ChatRoom> rooms = chatRoomRepository.findByParticipantId(userId);
        return rooms.stream().map(chatRoomMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatRoomDTO> getRoomsForUser(UUID userId) {
        return roomRepository.findByParticipantId(userId)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatRoomDTO> findRoomsForUsername(String username) {
        UUID userId = userService.getByUsername(username).getId();
        return getRoomsForUser(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isParticipant(UUID roomId, String username) {
        return roomRepository.findById(roomId)
                .map(room ->
                        room.getParticipants()
                                .stream()
                                .anyMatch(user -> user.getUsername().equalsIgnoreCase(username))
                )
                .orElse(false);
    }


    @Override
    public List<ChatUser> findOfflineParticipants(UUID roomId) {
        return chatRoomRepository.findParticipantsByRoomId(roomId)
                .stream()
                .filter(u -> !onlineUsers.contains(u.getUsername()))
                .collect(Collectors.toList());
    }


    @Override
    public List<String> getOnlineUsernames(UUID roomId) {
        return userSessionService.getOnlineUsernames(roomId);
    }



}
