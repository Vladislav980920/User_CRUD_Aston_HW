package org.example.kafka_api.service;

import org.example.kafka_api.dto.UserEvent;

public interface NotificationService {
    void sendUserNotification(UserEvent event);
    void sendEmail(String to, String subject, String message);
}
