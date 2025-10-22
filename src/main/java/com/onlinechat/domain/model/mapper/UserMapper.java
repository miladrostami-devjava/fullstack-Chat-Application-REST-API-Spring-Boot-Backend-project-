package com.onlinechat.domain.model.mapper;


import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.domain.dto.UserRegistrationDTO;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.UserStatus;
import com.onlinechat.exception.CustomException;
import com.onlinechat.exception.ErrorMessage;
import com.onlinechat.logging.ElkLogger;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;


@Mapper(componentModel = "spring")
public interface UserMapper {

    // Entity → DTO
/*
    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "roles", source = "roles")
    @Mapping(target = "status", source = "status")
    UserDTO toDto(ChatUser entity);
*/


    /**
     * نگاشت از Entity -> DTO
     * دقت: roles (Set<Role>) -> roles (Set<String>) با expression تبدیل می‌شود
     */
 /*   @Mapping(target = "roles",
            expression = "java(chatUser.getRoles() == null ? null : chatUser.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet()))")
    UserDTO toDto(ChatUser chatUser);*/


    @Mapping(target = "roles",qualifiedByName = "rolesToNames")
    UserDTO toDto(ChatUser chatUser);


    /**
     * اگر می‌خواهی MapStruct این متد را خودش تولید کند، uncomment کن؛
     * در حال حاضر تو یک متد استاتیک دستی برای تبدیل ثبت‌نام داری که پیچیده‌تر است،
     * بنابراین mapstruct نیازی به تولید toEntity ندارد.
     */
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
     ChatUser toEntity(UserRegistrationDTO dto);



/*

    // Registration DTO → Entity
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
    static ChatUser toEntity(UserRegistrationDTO dto) {
        if (dto == null) {
            return null;
        }

        ChatUser user = new ChatUser();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setGender(dto.getGender());
        user.setNationality(dto.getNationality());
        user.setCountry(dto.getCountry());
        user.setCity(dto.getCity());
        user.setState(dto.getState());
        try {
            user.setStatus(UserStatus.valueOf(dto.getStatus()));
        } catch (IllegalArgumentException e) {
            ElkLogger.get().error("this here is not valid UserStatus value status : {} , username : {}", dto.getState(), dto.getUsername(), e);
            throw new CustomException(ErrorMessage.INPUT_VALUE_IS_INVALID);
        }
        user.setPostalCode(dto.getPostalCode());
        user.setAddressLine1(dto.getAddressLine1());
        user.setAddressLine2(dto.getAddressLine2());
        user.setProfileImageUrl(dto.getProfileImageUrl());
        user.setBiography(dto.getBiography());
        user.setJobTitle(dto.getJobTitle());
        user.setCompany(dto.getCompany());
        user.setWebsite(dto.getWebsite());
        user.setSocialFacebook(dto.getSocialFacebook());
        user.setSocialTwitter(dto.getSocialTwitter());
        user.setSocialLinkedIn(dto.getSocialLinkedIn());
        user.setSocialInstagram(dto.getSocialInstagram());
        user.setLanguage(dto.getLanguage());
        user.setTimezone(dto.getTimezone());

        // فیلدهای role و status رو بعداً در سرویس ست می‌کنی
        return user;
    }
*/


    /**
     * متد دستی توی کد قبلی — اگر می‌خواهی از آن استفاده کنی، می‌توانی همین را نگه داری.
     * اما مراقب باش که اگر MapStruct بخواهد متد toEntity را خودش تولید کند، تداخلی ایجاد شود.
     * اینجا همان متد دستی که قبلاً داشتی را می‌توانی نگه داری (یا حذفش کنی).
     */
    static ChatUser toEntityManual(UserRegistrationDTO dto) {
        if (dto == null) {
            return null;
        }

        ChatUser user = new ChatUser();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setGender(dto.getGender());
        user.setNationality(dto.getNationality());
        user.setCountry(dto.getCountry());
        user.setCity(dto.getCity());
        user.setState(dto.getState());
        try {
            if (dto.getStatus() != null) {
                user.setStatus(UserStatus.valueOf(dto.getStatus()));
            }
        } catch (IllegalArgumentException e) {
            ElkLogger.get().error("Invalid UserStatus value status : {} , username : {}", dto.getState(), dto.getUsername(), e);
            throw new CustomException(ErrorMessage.INPUT_VALUE_IS_INVALID);
        }
        user.setPostalCode(dto.getPostalCode());
        user.setAddressLine1(dto.getAddressLine1());
        user.setAddressLine2(dto.getAddressLine2());
        user.setProfileImageUrl(dto.getProfileImageUrl());
        user.setBiography(dto.getBiography());
        user.setJobTitle(dto.getJobTitle());
        user.setCompany(dto.getCompany());
        user.setWebsite(dto.getWebsite());
        user.setSocialFacebook(dto.getSocialFacebook());
        user.setSocialTwitter(dto.getSocialTwitter());
        user.setSocialLinkedIn(dto.getSocialLinkedIn());
        user.setSocialInstagram(dto.getSocialInstagram());
        user.setLanguage(dto.getLanguage());
        user.setTimezone(dto.getTimezone());

        // roles و status معمولاً در سرویس ست می‌شوند، نه مستقیماً از DTO ثبت‌نام
        return user;
    }



    /*// برای آپدیت
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UserRegistrationDTO dto, @MappingTarget ChatUser entity);

    static UserDTO toUserDTO(ChatUser entity) {
        return UserDTO.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .role((Role) entity.getRoles())
                .status(entity.getStatus())
                .build();
    }*/


    /**
     * برای آپدیت (nullable fields ignored)
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UserRegistrationDTO dto, @MappingTarget ChatUser entity);



    static ChatUser fromRegistration(UserRegistrationDTO dto) {
        ChatUser user = new ChatUser();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        return user;
    }

    @Named("rolesToNames")
    default Set<String> rolesToNames(Set<com.onlinechat.domain.model.Role> roles) {
        if (roles == null) return null;
        return roles.stream().map(com.onlinechat.domain.model.Role::getName).collect(Collectors.toSet());
    }


}
