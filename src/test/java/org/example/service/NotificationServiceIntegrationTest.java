package org.example.service;

import org.example.kafka_api.dto.UserEvent;
import org.example.kafka_api.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@Testcontainers
@SpringBootTest
class NotificationServiceIntegrationTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.3.0")
    );

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> 1025);
    }

    @Autowired
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @MockBean
    private JavaMailSender mailSender;

    @Autowired
    private NotificationService notificationService;

    @Test
    void shouldSendEmailOnCreateEvent() throws Exception {
        UserEvent createEvent = UserEvent.builder()
                .operation("CREATE")
                .email("test@example.com")
                .name("Test User")
                .build();

        kafkaTemplate.send("user-events", createEvent);

        verify(mailSender, timeout(5000)).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldSendEmailOnDeleteEvent() throws Exception {
        UserEvent deleteEvent = UserEvent.builder()
                .operation("DELETE")
                .email("test@example.com")
                .name("Test User")
                .build();

        kafkaTemplate.send("user-events", deleteEvent);

        verify(mailSender, timeout(5000)).send(any(SimpleMailMessage.class));
    }
}
