package org.example.service;

import org.example.dto.UserEvent;

public interface NotificationService {
    void sendUserNotification(UserEvent event);
    void sendEmail(String to, String subject, String message);
}