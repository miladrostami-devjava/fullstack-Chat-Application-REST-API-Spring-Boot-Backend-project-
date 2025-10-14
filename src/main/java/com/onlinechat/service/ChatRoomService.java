package com.onlinechat.service;

import com.onlinechat.domain.dto.ChatRoomDTO;
import com.onlinechat.domain.dto.ChatRoomDetailsDTO;
import com.onlinechat.domain.dto.CreateRoomDTO;
import com.onlinechat.domain.model.ChatUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface ChatRoomService {
    ChatRoomDTO createRoom(CreateRoomDTO dto, String creatorUsername);
    ChatRoomDetailsDTO getRoomDetails(UUID roomId);
    Page<ChatRoomDTO> listRooms(Pageable pageable);
    List<ChatRoomDTO> findPublicRooms();

    List<ChatRoomDTO> getRoomsForUserByUserId(UUID userId);

    List<ChatRoomDTO> getRoomsForUser(UUID userId);
    void joinRoom(UUID roomId, String username);
    void leaveRoom(UUID roomId, String username);
    long countParticipants(UUID roomId);
    void deleteRoom(UUID roomId);

    @Transactional(readOnly = true)
    List<ChatRoomDTO> findRoomsForUsername(String username);



    /**
     * بررسی می‌کند که آیا کاربر با نام کاربری مشخص در روم موردنظر عضو است یا خیر.
     * @param roomId شناسه روم
     * @param username نام کاربری
     * @return true اگر کاربر عضو روم باشد، false در غیر این صورت
     */
    boolean isParticipant(UUID roomId, String username);

    List<ChatUser> findOfflineParticipants(UUID roomId);

    List<String> getOnlineUsernames(UUID roomId);

}
