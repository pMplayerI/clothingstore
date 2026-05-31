package com.clothingstore.ports.persistence;

import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.order.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);

    Optional<Order> findById(Long id);

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByUserId(Long userId);

    List<Order> findAll();

    void updateStatus(Long id, OrderStatus status);
}
