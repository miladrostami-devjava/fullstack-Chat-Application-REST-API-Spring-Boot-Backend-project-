package com.onlinechat.logging;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BusinessError {
    private String code;
    private String message;
    private List<String> messageDetails;
}
