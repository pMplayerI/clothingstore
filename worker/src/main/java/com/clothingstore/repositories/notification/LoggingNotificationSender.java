package com.clothingstore.repositories.notification;

import com.clothingstore.models.notification.Notification;
import com.clothingstore.models.notification.NotificationStatus;
import com.clothingstore.repositories.notification.NotificationSender;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class LoggingNotificationSender implements NotificationSender {

    @Override
    public Notification send(Notification notification) {
        return new Notification(
                notification.id(),
                notification.orderId(),
                notification.userId(),
                notification.type(),
                NotificationStatus.SENT,
                notification.recipient(),
                notification.subject(),
                notification.body(),
                notification.createdAt(),
                LocalDateTime.now()
        );
    }
}


