package com.onlinechat.domain.model.mapper;

import com.onlinechat.domain.dto.ChatUserResponse;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Role;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ChatUserMapper {

    public ChatUserResponse toResponse(ChatUser user) {
        Set<String> roleNames = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        return new ChatUserResponse(user.getId(), user.getUsername(), user.getEmail(), roleNames);
    }
}
