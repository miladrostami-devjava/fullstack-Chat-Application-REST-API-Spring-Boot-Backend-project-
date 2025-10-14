package com.onlinechat.service;

import com.onlinechat.domain.dto.NotificationDTO;

public interface PushNotificationService {
    /**
     * Send push notification to the user (if push subscription exists).
     * Implementation may be a no-op (local/dev) or call FCM / WebPush.
     */
    void sendPushNotification(NotificationDTO dto);
}
