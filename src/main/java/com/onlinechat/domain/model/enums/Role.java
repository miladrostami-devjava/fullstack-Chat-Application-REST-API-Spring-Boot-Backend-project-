package com.onlinechat.domain.model.enums;


public enum Role {
    USER,
    ADMIN,
    MODERATOR;

    public String getName() {
        return name(); // برمی‌گردونه "USER" یا "ADMIN" یا "MODERATOR"
    }
}
