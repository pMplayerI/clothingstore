package com.clothingstore.repositories.persistence.notification;

import com.clothingstore.models.notification.Notification;
import com.clothingstore.models.notification.NotificationType;
import com.clothingstore.repositories.persistence.notification.NotificationRepository;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepositoryImpl implements NotificationRepository {

    private final NotificationJpaRepository notificationJpaRepository;

    public NotificationRepositoryImpl(NotificationJpaRepository notificationJpaRepository) {
        this.notificationJpaRepository = notificationJpaRepository;
    }

    @Override
    public Notification saveIfAbsent(Notification notification) {
        return notificationJpaRepository.findByOrderIdAndType(notification.orderId(), notification.type())
                .map(this::toDomain)
                .orElseGet(() -> toDomain(notificationJpaRepository.save(toEntity(notification))));
    }

    @Override
    public boolean exists(Long orderId, NotificationType type) {
        return notificationJpaRepository.existsByOrderIdAndType(orderId, type);
    }

    private Notification toDomain(NotificationJpaEntity entity) {
        return new Notification(
                entity.getId(),
                entity.getOrderId(),
                entity.getUserId(),
                entity.getType(),
                entity.getStatus(),
                entity.getRecipient(),
                entity.getSubject(),
                entity.getBody(),
                entity.getCreatedAt(),
                entity.getSentAt()
        );
    }

    private NotificationJpaEntity toEntity(Notification notification) {
        NotificationJpaEntity entity = new NotificationJpaEntity();
        entity.setId(notification.id());
        entity.setOrderId(notification.orderId());
        entity.setUserId(notification.userId());
        entity.setType(notification.type());
        entity.setStatus(notification.status());
        entity.setRecipient(notification.recipient());
        entity.setSubject(notification.subject());
        entity.setBody(notification.body());
        entity.setCreatedAt(notification.createdAt());
        entity.setSentAt(notification.sentAt());
        return entity;
    }
}


