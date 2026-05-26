package com.clothingstore.adapters.notification;

import com.clothingstore.domain.notification.Notification;
import com.clothingstore.domain.notification.NotificationStatus;
import com.clothingstore.ports.notification.NotificationSender;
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
