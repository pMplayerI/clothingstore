package com.clothingstore.adapters.persistence.notification;

import com.clothingstore.domain.notification.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, Long> {
    boolean existsByOrderIdAndType(Long orderId, NotificationType type);

    Optional<NotificationJpaEntity> findByOrderIdAndType(Long orderId, NotificationType type);
}
