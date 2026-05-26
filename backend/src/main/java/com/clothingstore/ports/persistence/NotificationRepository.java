package com.clothingstore.ports.persistence;

import com.clothingstore.domain.notification.Notification;
import com.clothingstore.domain.notification.NotificationType;

public interface NotificationRepository {
    Notification saveIfAbsent(Notification notification);

    boolean exists(Long orderId, NotificationType type);
}
