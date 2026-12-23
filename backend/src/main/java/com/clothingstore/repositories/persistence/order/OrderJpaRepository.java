package com.clothingstore.repositories.persistence.order;


import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderJpaEntity;
import com.clothingstore.models.order.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, Long> {

    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findWithItemsById(Long id);

    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findByOrderCode(String orderCode);

    @EntityGraph(attributePaths = "items")
    List<OrderJpaEntity> findByUserIdOrderByIdDesc(Long userId);

    @EntityGraph(attributePaths = "items")
    List<OrderJpaEntity> findAllByOrderByIdDesc();

    List<OrderJpaEntity> findTop100ByStatusAndCreatedAtBetweenOrderByIdAsc(OrderStatus status, LocalDateTime from, LocalDateTime to);
}
