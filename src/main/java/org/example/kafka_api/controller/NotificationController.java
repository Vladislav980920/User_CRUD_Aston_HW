package org.example.kafka_api.controller;

import org.example.kafka_api.dto.EmailRequest;
import org.example.kafka_api.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification Management", description = "API for sending notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @Operation(summary = "Send email notification")
    @PostMapping("/email")
    @ResponseStatus(HttpStatus.OK)
    public void sendEmail(@Valid @RequestBody EmailRequest request) {
        notificationService.sendEmail(
                request.getEmail(),
                request.getSubject(),
                request.getMessage()
        );
    }
}