package com.clothingstore.repositories.persistence.notification;

import com.clothingstore.models.notification.Notification;
import com.clothingstore.models.notification.NotificationType;

public interface NotificationRepository {
    Notification saveIfAbsent(Notification notification);

    boolean exists(Long orderId, NotificationType type);
}


