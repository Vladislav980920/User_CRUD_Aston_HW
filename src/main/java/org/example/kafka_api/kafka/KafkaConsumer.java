package org.example.kafka_api.kafka;

import org.example.kafka_api.dto.UserEvent;
import org.example.kafka_api.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumer {
    private final NotificationService notificationService;

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void consume(UserEvent event) {
        log.info("Received user event: {}", event);
        try {
            notificationService.sendUserNotification(event);
            log.info("Successfully processed user event for: {}", event.getEmail());
        } catch (Exception e) {
            log.error("Error processing user event: {}", e.getMessage());
        }
    }
}
