package com.onlinechat.domain.model.mapper;


import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.domain.dto.UserRegistrationDTO;
import com.onlinechat.domain.model.ChatUser;
import org.mapstruct.*;


@Mapper(componentModel = "spring")
public interface UserMapper {

    // Entity → DTO
    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "role", source = "role")
    @Mapping(target = "status", source = "status")
    UserDTO toDto(ChatUser entity);

    // Registration DTO → Entity
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "status", ignore = true)
    static ChatUser toEntity(UserRegistrationDTO dto) {
        if (dto == null) {
            return null;
        }

        ChatUser user = new ChatUser();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        // فیلدهای role و status رو بعداً در سرویس ست می‌کنی
        return user;
    }

    // برای آپدیت
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UserRegistrationDTO dto, @MappingTarget ChatUser entity);

     static UserDTO toUserDTO(ChatUser entity) {
        return UserDTO.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .role(entity.getRole())
                .status(entity.getStatus())
                .build();
    }

     static ChatUser fromRegistration(UserRegistrationDTO dto) {
        ChatUser user = new ChatUser();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        return user;
    }


}
