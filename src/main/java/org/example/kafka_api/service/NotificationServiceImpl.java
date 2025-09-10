package org.example.kafka_api.service;

import org.example.kafka_api.dto.UserEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final JavaMailSender mailSender;

    @Override
    public void sendUserNotification(UserEvent event) {
        String subject = "Уведомление о вашем аккаунте";
        String message;

        if ("CREATE".equals(event.getOperation())) {
            message = String.format("Здравствуйте, %s! Ваш аккаунт на сайте был успешно создан.",
                    event.getName());
        } else if ("DELETE".equals(event.getOperation())) {
            message = String.format("Здравствуйте, %s! Ваш аккаунт был удалён.",
                    event.getName());
        } else {
            log.warn("Unknown operation: {}", event.getOperation());
            return;
        }

        sendEmail(event.getEmail(), subject, message);
    }

    @Override
    public void sendEmail(String to, String subject, String message) {
        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setTo(to);
            email.setSubject(subject);
            email.setText(message);

            mailSender.send(email);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}, error: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
