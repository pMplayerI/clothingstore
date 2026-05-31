package com.clothingstore.ports.notification;

import com.clothingstore.domain.notification.Notification;

public interface NotificationSender {
    Notification send(Notification notification);
}
