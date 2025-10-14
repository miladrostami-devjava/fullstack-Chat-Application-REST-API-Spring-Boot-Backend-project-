package com.onlinechat.domain.dto;

import com.onlinechat.domain.model.enums.RoomType;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CreateRoomDTO {
    @NotBlank
    private String name;
    private RoomType type = RoomType.PUBLIC;
}
