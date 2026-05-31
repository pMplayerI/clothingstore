package com.clothingstore.models.notification;

import java.time.LocalDateTime;

public record Notification(
        Long id,
        Long orderId,
        Long userId,
        NotificationType type,
        NotificationStatus status,
        String recipient,
        String subject,
        String body,
        LocalDateTime createdAt,
        LocalDateTime sentAt
) {
}


