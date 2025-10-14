package com.onlinechat.service.impl;


import com.onlinechat.domain.dto.NotificationDTO;
import com.onlinechat.service.PushNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NoopPushNotificationService implements PushNotificationService {

    @Override
    public void sendPushNotification(NotificationDTO dto) {
        // For now do nothing or log — later replace with FCM / WebPush implementation
        log.debug("PushNotificationService (noop) would send: {}", dto);
    }
}
