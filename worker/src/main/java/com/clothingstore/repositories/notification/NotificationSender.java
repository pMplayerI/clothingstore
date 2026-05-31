package com.clothingstore.repositories.notification;

import com.clothingstore.models.notification.Notification;

public interface NotificationSender {
    Notification send(Notification notification);
}


