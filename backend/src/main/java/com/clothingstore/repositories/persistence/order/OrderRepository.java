package com.clothingstore.repositories.persistence.order;

import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);

    Optional<Order> findById(Long id);

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByUserId(Long userId);

    List<Order> findAll();

    List<Order> findPendingCreatedBetween(LocalDateTime from, LocalDateTime to);

    void updateStatus(Long id, OrderStatus status);
}
